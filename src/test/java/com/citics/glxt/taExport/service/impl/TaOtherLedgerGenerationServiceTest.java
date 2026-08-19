package com.citics.glxt.taExport.service.impl;

import com.citics.glxt.common.utils.redis.RedisUtils;
import com.citics.glxt.taExport.domain.TaExportGenRes;
import com.citics.glxt.taExport.model.dto.TaExportGenResDto;
import com.citics.glxt.taExport.model.dto.TaOtherRecordDto;
import com.citics.glxt.taExport.service.TaExportGenResService;
import com.citics.glxt.taExport.service.TaExportService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.concurrent.TimeUnit;

import static com.citics.glxt.common.constants.TaExportEnumConstant.TA_ASYNC_NO;
import static com.citics.glxt.common.constants.TaExportEnumConstant.TA_EXPORT_PARAM_GEN_ERROR;
import static com.citics.glxt.common.constants.TaExportEnumConstant.TA_EXPORT_PARAM_GEN_PROCESSING;
import static com.citics.glxt.common.constants.TaExportEnumConstant.TA_EXPORT_PARAM_GEN_SUCCESS;
import static com.citics.glxt.common.constants.TaExportEnumConstant.TA_OP_GEN;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TaOtherLedgerGenerationServiceTest {

    private static final Long TEMP_ID = 1001L;
    private static final Long USER_ID = 2001L;
    private static final Long RECORD_ID = 3001L;
    private static final String LOCK_KEY = "param:ta-other-gen-1001:wait";

    @Mock
    private TaExportService taExportService;
    @Mock
    private TaExportGenResService taExportGenResService;
    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    @Mock
    private ValueOperations<String, Object> valueOperations;

    private RedisUtils redisUtils;
    private TaExportEntryServiceImpl entryService;

    @Before
    public void setUp() {
        redisUtils = new RedisUtils();
        ReflectionTestUtils.setField(redisUtils, "redisTemplate", redisTemplate);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        entryService = new TaExportEntryServiceImpl();
        ReflectionTestUtils.setField(entryService, "taExportService", taExportService);
        ReflectionTestUtils.setField(entryService, "taExportGenResService", taExportGenResService);
        ReflectionTestUtils.setField(entryService, "redisUtils", redisUtils);
    }

    @Test
    public void generateShouldDelegateDirectlyForSynchronousRequest() {
        TaOtherRecordDto dto = dto(TA_ASYNC_NO);
        when(taExportService.fetchOtherData(dto)).thenReturn("同步生成结果");

        String result = entryService.generateTaOtherRecordData(dto);

        assertEquals("同步生成结果", result);
        verify(taExportService).fetchOtherData(dto);
        verifyZeroInteractions(taExportGenResService);
        verifyZeroInteractions(redisTemplate);
    }

    @Test
    public void generateShouldRejectAsyncRequestWhenLockAlreadyExists() {
        TaOtherRecordDto dto = dto(0);
        when(valueOperations.setIfAbsent(LOCK_KEY, "1", 600L, TimeUnit.SECONDS)).thenReturn(false);

        String result = entryService.generateTaOtherRecordData(dto);

        assertEquals("已有生成任务正在运行中，请稍后再试！", result);
        verify(valueOperations).setIfAbsent(LOCK_KEY, "1", 600L, TimeUnit.SECONDS);
        verifyZeroInteractions(taExportService, taExportGenResService);
    }

    @Test
    public void generateShouldCreateProcessingRecordAndSubmitAsyncTaskAfterLockAcquired() {
        TaOtherRecordDto dto = dto(0);
        when(valueOperations.setIfAbsent(LOCK_KEY, "1", 600L, TimeUnit.SECONDS)).thenReturn(true);
        doAnswer(invocation -> {
            TaExportGenRes record = invocation.getArgument(0);
            record.setId(RECORD_ID);
            return null;
        }).when(taExportGenResService).add(any(TaExportGenRes.class));

        String result = entryService.generateTaOtherRecordData(dto);

        assertNull(result);
        ArgumentCaptor<TaExportGenResDto> deleteCaptor = ArgumentCaptor.forClass(TaExportGenResDto.class);
        verify(taExportGenResService).delete(deleteCaptor.capture());
        assertEquals(TEMP_ID, deleteCaptor.getValue().getTempId());
        assertEquals(USER_ID, deleteCaptor.getValue().getCreateBy());
        assertEquals(TA_OP_GEN, deleteCaptor.getValue().getType());

        ArgumentCaptor<TaExportGenRes> recordCaptor = ArgumentCaptor.forClass(TaExportGenRes.class);
        verify(taExportGenResService).add(recordCaptor.capture());
        TaExportGenRes record = recordCaptor.getValue();
        assertEquals(TEMP_ID, record.getTempId());
        assertEquals(USER_ID, record.getCreateBy());
        assertEquals(TA_OP_GEN, record.getType());
        assertEquals(TA_EXPORT_PARAM_GEN_PROCESSING, record.getStatus());
        assertNotNull(record.getStartTime());
        verify(taExportGenResService).recordAndFetchData(same(dto), eq(RECORD_ID));
    }

    @Test
    public void asyncTaskShouldMarkSuccessAndReleaseTheSameLockKey() {
        TaOtherRecordDto dto = dto(0);
        TaExportGenResServiceImpl service = asyncResultService();
        when(taExportService.fetchOtherData(dto)).thenReturn(null);

        service.recordAndFetchData(dto, RECORD_ID);

        ArgumentCaptor<TaExportGenRes> recordCaptor = ArgumentCaptor.forClass(TaExportGenRes.class);
        verify(service).update(recordCaptor.capture());
        TaExportGenRes record = recordCaptor.getValue();
        assertEquals(RECORD_ID, record.getId());
        assertEquals(TA_EXPORT_PARAM_GEN_SUCCESS, record.getStatus());
        assertNull(record.getMsg());
        assertNotNull(record.getEndTime());
        verify(redisTemplate).delete(LOCK_KEY);
    }

    @Test
    public void asyncTaskShouldMarkFailureAndReleaseTheSameLockKey() {
        TaOtherRecordDto dto = dto(0);
        TaExportGenResServiceImpl service = asyncResultService();
        when(taExportService.fetchOtherData(dto)).thenThrow(new IllegalStateException("Oracle query failed"));

        service.recordAndFetchData(dto, RECORD_ID);

        ArgumentCaptor<TaExportGenRes> recordCaptor = ArgumentCaptor.forClass(TaExportGenRes.class);
        verify(service).update(recordCaptor.capture());
        TaExportGenRes record = recordCaptor.getValue();
        assertEquals(RECORD_ID, record.getId());
        assertEquals(TA_EXPORT_PARAM_GEN_ERROR, record.getStatus());
        assertTrue(record.getMsg().contains("Oracle query failed"));
        verify(redisTemplate).delete(LOCK_KEY);
    }

    @Test
    public void asyncTaskShouldReleaseLockEvenWhenStatusUpdateFails() {
        TaOtherRecordDto dto = dto(0);
        TaExportGenResServiceImpl service = asyncResultService();
        when(taExportService.fetchOtherData(dto)).thenReturn(null);
        doThrow(new IllegalStateException("status update failed")).when(service).update(any(TaExportGenRes.class));

        try {
            service.recordAndFetchData(dto, RECORD_ID);
            fail("状态更新异常应继续向上抛出");
        } catch (IllegalStateException e) {
            assertEquals("status update failed", e.getMessage());
        }

        verify(redisTemplate).delete(LOCK_KEY);
    }

    private TaExportGenResServiceImpl asyncResultService() {
        TaExportGenResServiceImpl service = spy(new TaExportGenResServiceImpl());
        ReflectionTestUtils.setField(service, "taExportService", taExportService);
        ReflectionTestUtils.setField(service, "redisUtils", redisUtils);
        doNothing().when(service).update(any(TaExportGenRes.class));
        return service;
    }

    private TaOtherRecordDto dto(Integer async) {
        TaOtherRecordDto dto = new TaOtherRecordDto();
        dto.setAsync(async);
        dto.setMbmc(TEMP_ID);
        dto.setCreateBy(USER_ID);
        dto.setYwrq(new Date());
        return dto;
    }
}

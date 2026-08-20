package com.citics.glxt.taExport.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.citics.glxt.common.json.JSON;
import com.citics.glxt.common.page.PageResult;
import com.citics.glxt.common.page.PageResultCommon;
import com.citics.glxt.common.service.CommonService;
import com.citics.glxt.taExport.domain.TaOtherRecord;
import com.citics.glxt.taExport.model.dto.TaOtherRecordDto;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TaOtherRecordDisplayPageServiceTest {

    @Mock
    private CommonService commonService;

    @Mock
    private BaseMapper<TaOtherRecord> baseMapper;

    private TaOtherRecordServiceImpl service;

    @Before
    public void setUp() {
        service = spy(new TaOtherRecordServiceImpl());
        ReflectionTestUtils.setField(service, "commonService", commonService);
        when(commonService.convertByDicExp("1", "TBZT")).thenReturn("待同步");
    }

    @Test
    public void displayPageShouldMergeSheetsFilterRowsAndCacheSyncStatus() throws Exception {
        TaOtherRecordDto dto = pageDto();
        dto.setCheckResultList(Arrays.asList("通过", "警告"));

        LinkedHashMap<String, List<LinkedHashMap<String, Object>>> firstContent = new LinkedHashMap<>();
        firstContent.put("Sheet1", new ArrayList<>(Arrays.asList(
                row("基金代码", "000001", "核对结果", "通过"),
                row("基金代码", "000002", "核对结果", "不通过"),
                row("基金代码", "000003"))));
        firstContent.put("Sheet2", new ArrayList<>(Arrays.asList(
                row("基金代码", "000004", "核对结果", "警告"))));

        LinkedHashMap<String, List<LinkedHashMap<String, Object>>> secondContent = new LinkedHashMap<>();
        secondContent.put("Sheet1", new ArrayList<>(Arrays.asList(
                row("基金代码", "000005", "核对结果", "通过"))));

        TaOtherRecord first = record(11L, firstContent);
        TaOtherRecord second = record(12L, secondContent);
        first.setContent2("invalid-content2-must-not-be-read");
        second.setContent2("invalid-content2-must-not-be-read");

        PageResult pageResult = pageResult(Arrays.asList(first, second));
        doReturn(pageResult).when(service).pageForDisplay(dto);

        PageResultCommon result = service.displayPage(dto);

        assertEquals(2, result.getPageNum());
        assertEquals(10, result.getPageSize());
        assertEquals(25L, result.getTotalSize());
        assertEquals(3, result.getTotalPages());

        LinkedHashMap<String, List<LinkedHashMap<String, Object>>> content =
                JSON.unmarshal(String.valueOf(result.getContent()), LinkedHashMap.class);
        List<LinkedHashMap<String, Object>> sheet1 = content.get("Sheet1");
        List<LinkedHashMap<String, Object>> sheet2 = content.get("Sheet2");

        assertEquals(3, sheet1.size());
        assertEquals("000001", sheet1.get(0).get("基金代码"));
        assertEquals("000003", sheet1.get(1).get("基金代码"));
        assertEquals("000005", sheet1.get(2).get("基金代码"));
        assertEquals(1, sheet2.size());
        assertEquals("待同步", sheet1.get(0).get("同步状态"));
        assertEquals(11, ((Number) sheet1.get(0).get("ID")).longValue());
        assertTrue(sheet1.get(0).containsKey("生成时间"));
        assertTrue(sheet1.get(0).containsKey("同步时间"));
        verify(commonService, times(1)).convertByDicExp("1", "TBZT");
    }

    @Test
    public void displayPageShouldKeepCheckResultRowsWhenFilterIsEmpty() throws Exception {
        TaOtherRecordDto dto = pageDto();
        dto.setCheckResultList(null);

        LinkedHashMap<String, List<LinkedHashMap<String, Object>>> recordContent = new LinkedHashMap<>();
        recordContent.put("Sheet1", new ArrayList<>(Arrays.asList(
                row("基金代码", "000001", "核对结果", "不通过"),
                row("基金代码", "000002"))));

        doReturn(pageResult(Arrays.asList(record(11L, recordContent)))).when(service).pageForDisplay(dto);

        PageResultCommon result = service.displayPage(dto);
        LinkedHashMap<String, List<LinkedHashMap<String, Object>>> content =
                JSON.unmarshal(String.valueOf(result.getContent()), LinkedHashMap.class);

        assertEquals(2, content.get("Sheet1").size());
        verify(commonService, times(1)).convertByDicExp("1", "TBZT");
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void pageShouldSelectOnlyDisplayPageColumns() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), TaOtherRecord.class);
        TaOtherRecordServiceImpl pageService = new TaOtherRecordServiceImpl();
        ReflectionTestUtils.setField(pageService, "baseMapper", baseMapper);
        doAnswer(invocation -> invocation.getArgument(0))
                .when(baseMapper).selectPage(any(IPage.class), any(Wrapper.class));

        pageService.pageForDisplay(pageDto());

        ArgumentCaptor<Wrapper> wrapperCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(baseMapper).selectPage(any(IPage.class), wrapperCaptor.capture());
        String sqlSelect = ((LambdaQueryWrapper<TaOtherRecord>) wrapperCaptor.getValue()).getSqlSelect();

        assertTrue(sqlSelect.contains("ID"));
        assertTrue(sqlSelect.contains("CONTENT"));
        assertTrue(sqlSelect.contains("SCSJ"));
        assertTrue(sqlSelect.contains("TBZT"));
        assertTrue(sqlSelect.contains("TBSJ"));
        assertFalse(sqlSelect.contains("CONTENT2"));
    }

    private TaOtherRecordDto pageDto() {
        TaOtherRecordDto dto = new TaOtherRecordDto();
        dto.setMbmc(1001L);
        dto.setPageNum(2);
        dto.setPageSize(10);
        return dto;
    }

    private PageResult pageResult(List<TaOtherRecord> records) {
        PageResult result = new PageResult();
        result.setPageNum(2);
        result.setPageSize(10);
        result.setTotalSize(25L);
        result.setTotalPages(3);
        result.setContent(records);
        return result;
    }

    private TaOtherRecord record(Long id,
                                 LinkedHashMap<String, List<LinkedHashMap<String, Object>>> content) throws Exception {
        TaOtherRecord record = new TaOtherRecord();
        record.setId(id);
        record.setTbzt(1L);
        record.setScsj(new Date(1787130000000L));
        record.setTbsj(new Date(1787130600000L));
        record.setContent(JSON.marshal(content));
        return record;
    }

    private LinkedHashMap<String, Object> row(Object... values) {
        LinkedHashMap<String, Object> row = new LinkedHashMap<>();
        for (int i = 0; i < values.length; i += 2) {
            row.put(String.valueOf(values[i]), values[i + 1]);
        }
        return row;
    }
}

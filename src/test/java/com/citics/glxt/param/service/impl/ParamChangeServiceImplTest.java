package com.citics.glxt.param.service.impl;

import com.citics.glxt.common.constants.CommonConstants;
import com.citics.glxt.common.result.ResultModel;
import com.citics.glxt.param.domain.ParamChange;
import com.citics.glxt.param.domain.ParamColumnConfig;
import com.citics.glxt.param.domain.TpifCslhpzb;
import com.citics.glxt.param.enums.ParamRevertStatusEnum;
import com.citics.glxt.param.mapper.CommonParamMapper;
import com.citics.glxt.param.mapper.ParamColumnConfigMapper;
import com.citics.glxt.param.mapper.TpifCslhpzbMapper;
import com.citics.glxt.param.mapper.TpifCsxjglbMapper;
import com.citics.glxt.param.mapper.TpifCsxgjlbMapper;
import com.citics.glxt.param.model.dto.ParamChangeDto;
import com.citics.glxt.param.model.vo.CheckCommonVo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.sql.rowset.serial.SerialClob;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ParamChangeServiceImplTest {

    private static final String ID_REQUIRED = "ID必填!";
    private static final String RECORD_NOT_EXISTS = "记录信息不存在";
    private static final String COLUMN_NOT_CONFIG = "还原字段未配置";
    private static final String NOT_LAST_UPDATE = "不是";
    private static final String NOT_EQUAL = "不相等";

    @InjectMocks
    private ParamChangeServiceImpl paramChangeService;

    @Mock
    private TpifCsxgjlbMapper tpifCsxgjlbMapper;
    @Mock
    private TpifCslhpzbMapper tpifCslhpzbMapper;
    @Mock
    private CommonParamMapper commonParamMapper;
    @Mock
    private ParamColumnConfigMapper paramColumnConfigMapper;

    @Test
    public void checkRevertParamShouldReturnErrorWhenIdsIsNull() {
        ResultModel<?> result = paramChangeService.checkRevertParam(new ParamChangeDto());

        assertFalse(result.isSuccess());
        assertEquals(CommonConstants.SERVER_FAIL, result.getCode().intValue());
        assertEquals(ID_REQUIRED, result.getMessage());
    }

    @Test
    public void checkRevertParamShouldReturnErrorWhenIdsIsEmpty() {
        ParamChangeDto dto = new ParamChangeDto();
        dto.setIds(Collections.emptyList());

        ResultModel<?> result = paramChangeService.checkRevertParam(dto);

        assertFalse(result.isSuccess());
        assertEquals(ID_REQUIRED, result.getMessage());
    }

    @Test
    public void checkRevertParamShouldReturnErrorWhenIdsOnlyContainsNull() {
        ResultModel<?> result = paramChangeService.checkRevertParam(dto(null, null));

        assertFalse(result.isSuccess());
        assertEquals(ID_REQUIRED, result.getMessage());
    }

    @Test
    public void checkRevertParamShouldReturnListWhenOnlyOneIdProvided() {
        stubMainCheck(1L, "AFTER", "AFTER", 0L);

        ResultModel<?> result = paramChangeService.checkRevertParam(dto(1L));

        assertTrue(result.isSuccess());
        List<CheckCommonVo> list = data(result);
        assertEquals(1, list.size());
        assertVo(list.get(0), 1L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
    }

    @Test
    public void checkRevertParamShouldFilterNullAndDuplicateIdsKeepingOrder() {
        stubMainCheck(1L, "A1", "A1", 0L);
        stubMainCheck(2L, "A2", "A2", 0L);

        ResultModel<?> result = paramChangeService.checkRevertParam(dto(1L, null, 1L, 2L));

        assertTrue(result.isSuccess());
        List<CheckCommonVo> list = data(result);
        assertEquals(2, list.size());
        assertVo(list.get(0), 1L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
        assertVo(list.get(1), 2L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
    }

    @Test
    public void checkRevertParamShouldReturnStatus2WhenRecordIsNotLastUpdate() {
        stubMainCheck(1L, "AFTER", "AFTER", 1L);

        ResultModel<?> result = paramChangeService.checkRevertParam(dto(1L));

        assertTrue(result.isSuccess());
        assertVo(data(result).get(0), 1L, ParamRevertStatusEnum.NEED_CONFIRM.getCode(), NOT_LAST_UPDATE);
    }

    @Test
    public void checkRevertParamShouldReturnStatus2WhenCurrentValueNotEqualsAfterValue() {
        stubMainCheck(1L, "AFTER", "CURRENT", 0L);

        ResultModel<?> result = paramChangeService.checkRevertParam(dto(1L));

        assertTrue(result.isSuccess());
        assertVo(data(result).get(0), 1L, ParamRevertStatusEnum.NEED_CONFIRM.getCode(), NOT_EQUAL);
    }

    @Test
    public void checkRevertParamShouldReturnStatus3ForMissingRecordAndContinueNextId() {
        stubMainCheck(1L, "A1", "A1", 0L);
        when(tpifCsxgjlbMapper.selectByPrimaryKey(2L)).thenReturn(null);
        stubMainCheck(3L, "A3", "A3", 0L);

        ResultModel<?> result = paramChangeService.checkRevertParam(dto(1L, 2L, 3L));

        assertTrue(result.isSuccess());
        List<CheckCommonVo> list = data(result);
        assertEquals(3, list.size());
        assertVo(list.get(0), 1L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
        assertVo(list.get(1), 2L, ParamRevertStatusEnum.CHECK_FAIL.getCode(), RECORD_NOT_EXISTS);
        assertVo(list.get(2), 3L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
        verify(tpifCsxgjlbMapper).selectByPrimaryKey(3L);
    }

    @Test
    public void checkRevertParamShouldReturnStatus3WhenColumnConfigMissing() {
        ParamChange change = mainChange(1L, "AFTER", "BEFORE");
        when(tpifCsxgjlbMapper.selectByPrimaryKey(1L)).thenReturn(change);
        when(tpifCsxgjlbMapper.checkLastUpdate(change)).thenReturn(0L);
        when(tpifCslhpzbMapper.selectByTableName("T_PARAM")).thenReturn(Collections.singletonList(mainConfig()));
        when(paramColumnConfigMapper.selectByColumn("T_PARAM", "COL")).thenReturn(null);

        ResultModel<?> result = paramChangeService.checkRevertParam(dto(1L));

        assertTrue(result.isSuccess());
        assertVo(data(result).get(0), 1L, ParamRevertStatusEnum.CHECK_FAIL.getCode(), COLUMN_NOT_CONFIG);
    }

    @Test
    public void checkRevertParamShouldReturnStatus1WhenSubTableValueEqualsSubAfterValue() throws Exception {
        stubSubTableCheck(1L, "SUB_AFTER", "SUB_AFTER");

        ResultModel<?> result = paramChangeService.checkRevertParam(dto(1L));

        assertTrue(result.isSuccess());
        assertVo(data(result).get(0), 1L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
    }

    @Test
    public void checkRevertParamShouldReturnStatus2WhenSubTableValueNotEqualsSubAfterValue() throws Exception {
        stubSubTableCheck(1L, "SUB_AFTER", "CURRENT");

        ResultModel<?> result = paramChangeService.checkRevertParam(dto(1L));

        assertTrue(result.isSuccess());
        assertVo(data(result).get(0), 1L, ParamRevertStatusEnum.NEED_CONFIRM.getCode(), NOT_EQUAL);
    }

    @Test
    public void batchRevertParamShouldReturnErrorWhenIdsIsEmpty() {
        ParamChangeDto dto = new ParamChangeDto();
        dto.setIds(Collections.emptyList());

        ResultModel<?> result = paramChangeService.batchRevertParam(dto);

        assertFalse(result.isSuccess());
        assertEquals(ID_REQUIRED, result.getMessage());
    }

    @Test
    public void batchRevertParamShouldReturnErrorWhenIdsIsNull() {
        ResultModel<?> result = paramChangeService.batchRevertParam(new ParamChangeDto());

        assertFalse(result.isSuccess());
        assertEquals(ID_REQUIRED, result.getMessage());
    }

    @Test
    public void batchRevertParamShouldReturnErrorWhenIdsOnlyContainsNull() {
        ResultModel<?> result = paramChangeService.batchRevertParam(dto(null, null));

        assertFalse(result.isSuccess());
        assertEquals(ID_REQUIRED, result.getMessage());
    }

    @Test
    public void batchRevertParamShouldFilterNullAndDuplicateIdsKeepingOrder() {
        stubMainRevert(1L, true, 1);
        stubMainRevert(2L, true, 1);

        ResultModel<?> result = paramChangeService.batchRevertParam(dto(1L, null, 1L, 2L));

        assertTrue(result.isSuccess());
        List<CheckCommonVo> list = data(result);
        assertEquals(2, list.size());
        assertVo(list.get(0), 1L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
        assertVo(list.get(1), 2L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
    }

    @Test
    public void batchRevertParamShouldReturnStatus1WhenSingleRevertSuccess() {
        stubMainRevert(1L, true, 1);

        ResultModel<?> result = paramChangeService.batchRevertParam(dto(1L));

        assertTrue(result.isSuccess());
        assertVo(data(result).get(0), 1L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
    }

    @Test
    public void batchRevertParamShouldReturnStatus3ForMissingRecordAndContinueNextId() {
        stubMainRevert(1L, true, 1);
        when(tpifCsxgjlbMapper.selectByPrimaryKey(2L)).thenReturn(null);
        stubMainRevert(3L, true, 1);

        ResultModel<?> result = paramChangeService.batchRevertParam(dto(1L, 2L, 3L));

        assertTrue(result.isSuccess());
        List<CheckCommonVo> list = data(result);
        assertEquals(3, list.size());
        assertVo(list.get(0), 1L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
        assertVo(list.get(1), 2L, ParamRevertStatusEnum.CHECK_FAIL.getCode(), RECORD_NOT_EXISTS);
        assertVo(list.get(2), 3L, ParamRevertStatusEnum.CHECK_PASS.getCode(), null);
        verify(tpifCsxgjlbMapper).selectByPrimaryKey(3L);
    }

    @Test
    public void batchRevertParamShouldReturnStatus3WhenColumnConfigMissing() {
        ParamChange change = mainChange(1L, "AFTER", "BEFORE");
        when(tpifCsxgjlbMapper.selectByPrimaryKey(1L)).thenReturn(change);
        when(tpifCslhpzbMapper.selectByTableName("T_PARAM")).thenReturn(Collections.singletonList(mainConfig()));
        stubLogId();
        when(paramColumnConfigMapper.selectByColumn("T_PARAM", "COL")).thenReturn(null);

        ResultModel<?> result = paramChangeService.batchRevertParam(dto(1L));

        assertTrue(result.isSuccess());
        assertVo(data(result).get(0), 1L, ParamRevertStatusEnum.CHECK_FAIL.getCode(), COLUMN_NOT_CONFIG);
    }

    @Test
    public void batchRevertParamShouldReturnStatus3WhenLogIdMissing() {
        ParamChange change = mainChange(1L, "AFTER", "BEFORE");
        when(tpifCsxgjlbMapper.selectByPrimaryKey(1L)).thenReturn(change);
        when(tpifCslhpzbMapper.selectByTableName("T_PARAM")).thenReturn(Collections.singletonList(mainConfig()));

        ResultModel<?> result = paramChangeService.batchRevertParam(dto(1L));

        assertTrue(result.isSuccess());
        assertVo(data(result).get(0), 1L, ParamRevertStatusEnum.CHECK_FAIL.getCode(), "LOGID");
    }

    @Test
    public void batchRevertParamShouldReturnStatus3WhenMainTableUpdateFails() {
        stubMainRevert(1L, true, 0);

        ResultModel<?> result = paramChangeService.batchRevertParam(dto(1L));

        assertTrue(result.isSuccess());
        CheckCommonVo vo = data(result).get(0);
        assertNotNull(vo);
        assertEquals(Long.valueOf(1L), vo.getId());
        assertEquals(ParamRevertStatusEnum.CHECK_FAIL.getCode(), vo.getStatus());
        assertNotNull(vo.getContent());
    }

    @Test
    public void revertParamShouldKeepOriginalSingleReturnStructure() {
        stubMainRevert(1L, true, 1);

        ResultModel<?> result = paramChangeService.revertParam(singleDto(1L));

        assertTrue(result.isSuccess());
        assertNull(result.getData());
    }

    private void stubMainCheck(Long id, String afterVal, String currentVal, Long lastUpdateCount) {
        ParamChange change = mainChange(id, afterVal, "BEFORE");
        when(tpifCsxgjlbMapper.selectByPrimaryKey(id)).thenReturn(change);
        when(tpifCsxgjlbMapper.checkLastUpdate(change)).thenReturn(lastUpdateCount);
        when(tpifCslhpzbMapper.selectByTableName("T_PARAM")).thenReturn(Collections.singletonList(mainConfig()));
        when(paramColumnConfigMapper.selectByColumn("T_PARAM", "COL")).thenReturn(columnConfig(null));
        when(commonParamMapper.selectParam("T_PARAM", "id", String.valueOf(id * 10), "COL")).thenReturn(currentVal);
    }

    private void stubSubTableCheck(Long id, String subAfterVal, String currentValue) throws Exception {
        ParamChange change = mainChange(id, "AFTER", "BEFORE");
        change.setTableName("T_SUB");
        change.setSubAfterVal(subAfterVal);
        when(tpifCsxgjlbMapper.selectByPrimaryKey(id)).thenReturn(change);
        when(tpifCsxgjlbMapper.checkLastUpdate(change)).thenReturn(0L);
        when(tpifCslhpzbMapper.selectByTableName("T_SUB")).thenReturn(Collections.singletonList(subConfig()));
        doAnswer(invocation -> {
            Map<String, Object> map = invocation.getArgument(0);
            map.put("val", new SerialClob(currentValue.toCharArray()));
            map.put("displayVal", new SerialClob(currentValue.toCharArray()));
            return null;
        }).when(commonParamMapper).getSubTableFormatVal(anyMap());
    }

    private void stubMainRevert(Long id, boolean hasLogId, int updateCount) {
        ParamChange change = mainChange(id, "AFTER", "BEFORE");
        when(tpifCsxgjlbMapper.selectByPrimaryKey(id)).thenReturn(change);
        when(tpifCslhpzbMapper.selectByTableName("T_PARAM")).thenReturn(Collections.singletonList(mainConfig()));
        if (hasLogId) {
            stubLogId();
        }
        when(paramColumnConfigMapper.selectByColumn("T_PARAM", "COL")).thenReturn(columnConfig(null));
        when(commonParamMapper.updateParams(eq("T_PARAM"), eq(id * 10), anyMap(), anyMap(), anyMap()))
                .thenReturn(updateCount);
    }

    private void stubLogId() {
        doAnswer(invocation -> {
            Map<String, Object> map = invocation.getArgument(0);
            map.put("logId", 1);
            return null;
        }).when(commonParamMapper).getLogId(anyMap());
    }

    private ParamChangeDto dto(Long... ids) {
        ParamChangeDto dto = new ParamChangeDto();
        dto.setIds(ids == null ? null : Arrays.asList(ids));
        dto.setUpdateBy(1L);
        return dto;
    }

    private ParamChangeDto singleDto(Long id) {
        ParamChangeDto dto = new ParamChangeDto();
        dto.setId(id);
        dto.setUpdateBy(1L);
        return dto;
    }

    private ParamChange mainChange(Long id, String afterVal, String beforeVal) {
        ParamChange change = new ParamChange();
        change.setId(id);
        change.setTableName("T_PARAM");
        change.setTableId(id * 10);
        change.setColumnName("COL");
        change.setAfterVal(afterVal);
        change.setBeforeVal(beforeVal);
        return change;
    }

    private TpifCslhpzb mainConfig() {
        TpifCslhpzb config = new TpifCslhpzb();
        config.setSjblx(1L);
        return config;
    }

    private TpifCslhpzb subConfig() {
        TpifCslhpzb config = new TpifCslhpzb();
        config.setSjblx(2L);
        config.setCbhzbsszbzjzd("MAIN_ID");
        return config;
    }

    private ParamColumnConfig columnConfig(String gldx) {
        ParamColumnConfig config = new ParamColumnConfig();
        config.setGldx(gldx);
        return config;
    }

    @SuppressWarnings("unchecked")
    private List<CheckCommonVo> data(ResultModel<?> result) {
        Object data = result.getData();
        assertNotNull(data);
        return (List<CheckCommonVo>) data;
    }

    private void assertVo(CheckCommonVo vo, Long id, Integer status, String contentContains) {
        assertNotNull(vo);
        assertEquals(id, vo.getId());
        assertEquals(status, vo.getStatus());
        if (contentContains == null) {
            assertNull(vo.getContent());
        } else {
            assertNotNull(vo.getContent());
            assertTrue(vo.getContent().contains(contentContains));
        }
    }
}

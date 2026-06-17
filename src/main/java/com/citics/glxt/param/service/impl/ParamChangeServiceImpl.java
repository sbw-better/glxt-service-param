package com.citics.glxt.param.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.citics.glxt.common.constants.ParamChangeLogConstant;
import com.citics.glxt.common.json.JSON;
import com.citics.glxt.common.page.PageResult;
import com.citics.glxt.common.result.ResultModel;
import com.citics.glxt.common.utils.date.DateUtils;
import com.citics.glxt.common.utils.page.PageUtils;
import com.citics.glxt.param.domain.ParamChange;
import com.citics.glxt.param.domain.ParamColumnConfig;
import com.citics.glxt.param.domain.TpifCslhpzb;
import com.citics.glxt.param.enums.ParamRevertStatusEnum;
import com.citics.glxt.param.mapper.*;
import com.citics.glxt.param.model.dto.ParamChangeDto;
import com.citics.glxt.param.model.vo.CheckCommonVo;
import com.citics.glxt.param.model.vo.ParamChangeVo;
import com.citics.glxt.param.service.ParamChangeService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.sql.Clob;
import java.sql.SQLException;
import java.util.*;

@Slf4j
@Service
public class ParamChangeServiceImpl implements ParamChangeService {
    @Value("${commom.glxt.url}")
    private String glxtUrl;

    @Resource
    private TpifCsxgjlbMapper tpifCsxgjlbMapper;
    @Resource
    private TpifCslhpzbMapper tpifCslhpzbMapper;
    @Resource
    private CommonParamMapper commonParamMapper;
    @Resource
    private ParamColumnConfigMapper paramColumnConfigMapper;
    @Resource
    private TpifCsxjglbMapper tpifCsxjglbMapper;

    @Override
    public ResultModel selectParamChangeList(ParamChangeDto dto) {
        PageHelper.startPage(dto.getPageNum(), dto.getPageSize());
        if (dto.getOperationStatus() != null && StringUtils.isEmpty(dto.getOperationStatusList()) && StringUtils.isEmpty(dto.getOperationStatusListNot())) {
            dto.setOperationStatusList(Arrays.asList(ParamChangeLogConstant.PARAM_CHANGE_LOG_OP_INVALID));
        }
        List<ParamChange> paramChangeList = tpifCsxjglbMapper.selectByDto(dto);
        List<ParamChangeVo> vos = new ArrayList<>();
        String compareVal = null;
        Integer colorNum = 0;
        for (ParamChange paramChange : paramChangeList) {
            ParamChangeVo vo = new ParamChangeVo();
            BeanUtils.copyProperties(paramChange, vo);
            if (paramChange.getInstId() != null) {
                vo.setWflink(glxtUrl + "ShowWorkflow?wfId=" + paramChange.getInstId());
            }
            // 设置颜色
            String paramType = paramChange.getParamType() == null ? "null" : String.valueOf(paramChange.getParamType());
            String prodId = paramChange.getProdId() == null ? "null" : String.valueOf(paramChange.getProdId());
            String managerId = paramChange.getManagerId() == null ? "null" : String.valueOf(paramChange.getManagerId());
            String institutionId = paramChange.getInstitutionId() == null ? "null" : String.valueOf(paramChange.getInstitutionId());
            String serviceType = StringUtils.isEmpty(paramChange.getServiceType()) ? "null" : paramChange.getServiceType();
            String keyParam = StringUtils.isEmpty(paramChange.getKeyParam()) ? "null" : paramChange.getKeyParam();
            String tmpVal = paramType + prodId + managerId + institutionId + serviceType + keyParam;
            if (compareVal == null || !compareVal.equals(tmpVal)) {
                colorNum = colorNum == 4 ? 1 : colorNum + 1;
            }
            compareVal = tmpVal;
            vo.setColor(colorNum);
            vos.add(vo);
        }
        PageResult pageResult = PageUtils.getPageResult(new PageInfo<>(paramChangeList), vos);
        return ResultModel.success(pageResult);
    }

    /**
     * 参数还原校验
     *
     * @param dto 信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultModel checkRevertParam(ParamChangeDto dto) {
        List<CheckCommonVo> resultList = new ArrayList<>();
        List<Long> ids = buildRevertIds(dto);
        if (ids.isEmpty()) {
            return ResultModel.error("ID必填!");
        }
        for (Long id : ids) {
            ResultModel result = checkSingleRevertParam(buildSingleDto(dto, id));
            if (!result.isSuccess()) {
                CheckCommonVo vo = new CheckCommonVo();
                vo.setId(id);
                vo.setStatus(ParamRevertStatusEnum.CHECK_FAIL.getCode());
                vo.setContent(result.getMessage());
                resultList.add(vo);
                continue;
            }
            CheckCommonVo vo = (CheckCommonVo) result.getData();
            if (vo != null) {
                vo.setId(id);
            }
            resultList.add(vo);
        }
        return ResultModel.success(resultList);
    }

    private ResultModel checkSingleRevertParam(ParamChangeDto dto) {
        if (dto.getId() == null) {
            return ResultModel.error("ID必填!");
        }
        ParamChange paramChange = tpifCsxgjlbMapper.selectByPrimaryKey(dto.getId());
        if (paramChange == null) {
            return ResultModel.error("记录信息不存在!");
        }
        CheckCommonVo vo = new CheckCommonVo();
        String content = "";
        // 校验参数为最新记录
        Long cnt = tpifCsxgjlbMapper.checkLastUpdate(paramChange);
        if (cnt > 0L) {
            content += "所选记录不是该字段最新修改记录！\n";
        }
        List<TpifCslhpzb> paramConfigList = tpifCslhpzbMapper.selectByTableName(paramChange.getTableName());
        if (!StringUtils.isEmpty(paramConfigList)) {
            TpifCslhpzb paramConfig = paramConfigList.get(0);
            // 子表
            if (paramConfig.getSjblx() != null && paramConfig.getSjblx() == 2L) {
                // 校验
                Map<String, Object> formatMap = new HashMap<>();
                formatMap.put("tableName", paramChange.getTableName());
                formatMap.put("columnId", paramChange.getTableId());
                formatMap.put("columnName", paramConfig.getCbhzbsszbzjzd());
                commonParamMapper.getSubTableFormatVal(formatMap);
                Clob clob = (Clob) formatMap.get("val");
                Clob displayClob = (Clob) formatMap.get("displayVal");
                String curData = null;
                String curDataDisplay = null;
                try {
                    curData = clob == null ? null : clob.getSubString(1, (int) clob.length());
                    curDataDisplay = displayClob == null ? null : displayClob.getSubString(1, (int) displayClob.length());
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                String selectDate = StringUtils.isEmpty(paramChange.getSubAfterVal()) ? null : paramChange.getSubAfterVal();
                if ((curData == null && selectDate != null) || (curData != null && selectDate == null)) {
                    log.warn("参数留痕-参数还原校验-修改后值与当前参数值不对等，id={}, 所选记录修改后={}, 当前值={}", dto.getId(), selectDate, curData);
                    content += "修改后值与当前参数值不相等，修改后=" + paramChange.getAfterVal() + "\n" + "当前值=" + curDataDisplay + "\n";
                } else if (curData != null && selectDate != null && !curData.equals(selectDate)) {
                    log.warn("参数留痕-参数还原校验-修改后值与当前参数值不相等，id={}, 所选记录修改后={}, 当前值={}", dto.getId(), selectDate, curData);
                    content += "修改后值与当前参数值不相等，修改后=" + paramChange.getAfterVal() + "\n" + "当前值=" + curDataDisplay + "\n";
                }
            } else {
                ParamColumnConfig columnConfig = paramColumnConfigMapper.selectByColumn(paramChange.getTableName(), paramChange.getColumnName());
                if (columnConfig == null) {
                    return ResultModel.error("还原字段未配置!");
                }
                String afterVal = !StringUtils.isEmpty(paramChange.getAfterValDic()) ? paramChange.getAfterValDic() : paramChange.getAfterVal();
                String currentVal = null;
                if ("DATE".equals(columnConfig.getGldx()) && !StringUtils.isEmpty(paramChange.getBeforeVal())) {
                    Date currentValDate = commonParamMapper.selectDateParam(paramChange.getTableName(), "id", String.valueOf(paramChange.getTableId()), paramChange.getColumnName());
                    currentVal = currentValDate == null ? null : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, currentValDate);
                } else {
                    // 校验修改后值为当前参数值，只校验主表，子表校验较为复杂
                    currentVal = commonParamMapper.selectParam(paramChange.getTableName(), "id", String.valueOf(paramChange.getTableId()), paramChange.getColumnName());
                }
                if ((currentVal == null && afterVal != null) || (currentVal != null && afterVal == null)) {
                    content += "修改后值与当前参数值不相等，所选记录修改后=" +
                            (!StringUtils.isEmpty(paramChange.getAfterValDic()) ? paramChange.getAfterValDic() : paramChange.getAfterVal()) +
                            "，" + "\n" + "当前值=" + currentVal + "\n";
                }
                if (currentVal != null && afterVal != null && !currentVal.equals(afterVal)) {
                    content += "修改后值与当前参数值不相等，所选记录修改后=" +
                            (!StringUtils.isEmpty(paramChange.getAfterValDic()) ? paramChange.getAfterValDic() : paramChange.getAfterVal()) +
                            "，" + "\n" + "当前值=" + currentVal + "\n";
                }
            }
        }
        if (StringUtils.isEmpty(content)) {
            vo.setStatus(ParamRevertStatusEnum.CHECK_PASS.getCode());
        } else {
            vo.setStatus(ParamRevertStatusEnum.NEED_CONFIRM.getCode());
            vo.setContent(content);
        }
        return ResultModel.success(vo);
    }

    /**
     * 批量参数还原
     *
     * @param dto 信息
     * @return 结果
     */
    @Override
    public ResultModel batchRevertParam(ParamChangeDto dto) {
        List<CheckCommonVo> resultList = new ArrayList<>();
        List<Long> ids = buildRevertIds(dto);
        if (ids.isEmpty()) {
            return ResultModel.error("ID必填!");
        }
        for (Long id : ids) {
            CheckCommonVo vo = new CheckCommonVo();
            vo.setId(id);
            try {
                ResultModel result = revertParam(buildSingleDto(dto, id));
                if (result.isSuccess()) {
                    vo.setStatus(ParamRevertStatusEnum.CHECK_PASS.getCode());
                } else {
                    vo.setStatus(ParamRevertStatusEnum.CHECK_FAIL.getCode());
                    vo.setContent(result.getMessage());
                }
            } catch (Exception e) {
                log.error("参数留痕-批量参数还原失败，id={}", id, e);
                vo.setStatus(ParamRevertStatusEnum.CHECK_FAIL.getCode());
                vo.setContent(StringUtils.isEmpty(e.getMessage()) ? "操作失败!" : e.getMessage());
            }
            resultList.add(vo);
        }
        return ResultModel.success(resultList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultModel revertParam(ParamChangeDto dto) {
        if (dto.getId() == null) {
            return ResultModel.error("ID必填!");
        }
        ParamChange paramChange = tpifCsxgjlbMapper.selectByPrimaryKey(dto.getId());
        if (paramChange == null) {
            return ResultModel.error("记录信息不存在!");
        }

        List<TpifCslhpzb> paramConfigList = tpifCslhpzbMapper.selectByTableName(paramChange.getTableName());
        TpifCslhpzb paramConfig = paramConfigList.get(0);

        // 增加日志业务留痕LOGID
        Map<String, Object> logMap = new HashMap<>();
        // 登录用户和管理系统用户转换
        logMap.put("user", dto.getUpdateBy() == 1L ? 0L : dto.getUpdateBy());
        commonParamMapper.getLogId(logMap);
        if (logMap.get("logId") == null) {
            return ResultModel.error("日志业务留痕LOGID生成失败，不可还原参数!");
        }
        Long logId = Long.valueOf((Integer) logMap.get("logId"));

        // 处理子表
        if (paramConfig.getSjblx() != null && paramConfig.getSjblx() == 2L) {
            // 删除子表记录
            int i = commonParamMapper.deleteParam(paramChange.getTableName(), paramConfig.getCbhzbsszbzjzd(),
                    String.valueOf(paramChange.getTableId()));
            if (i < 0) {
                try {
                    log.error("参数留痕-子表参数还原-子表删除失败，dto={}, tableName={}, Cbhzssbzbjzd={}, TableId={}",
                            JSON.marshal(dto), paramChange.getTableName(), paramConfig.getCbhzbsszbzjzd(),
                            String.valueOf(paramChange.getTableId()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return ResultModel.error();
            }

            // 子表新增，还原参数
            JSONArray jsonArray = null;
            if (!StringUtils.isEmpty(paramChange.getSubBeforeVal())) {
                jsonArray = com.alibaba.fastjson.JSON.parseArray(paramChange.getSubBeforeVal());
            }
            if (jsonArray != null && !jsonArray.isEmpty()) {
                for (int idx = 0; idx < jsonArray.size(); idx++) {
                    JSONObject jo = jsonArray.getJSONObject(idx);
                    Map<String, String> map = new HashMap<>();
                    Map<String, String> dateMap = new HashMap<>();
                    Map<String, String> date8Map = new HashMap<>();

                    for (String key : jo.keySet()) {
                        ParamColumnConfig columnConfig = paramColumnConfigMapper.selectByColumn(paramChange.getTableName(), key);
                        if (columnConfig == null) {
                            return ResultModel.error("还原字段未配置！" + paramChange.getTableName() + " " + key);
                        }

                        if ("DATE".equals(columnConfig.getGldx()) && !StringUtils.isEmpty(jo.getString(key))) {
                            if (jo.getString(key).contains("00:00:00")) {
                                String val = jo.getString(key) == null ? "" : jo.getString(key).replace("00:00:00", "");
                                date8Map.put(key, val);
                            } else {
                                date8Map.put(key, jo.getString(key) == null ? "" : jo.getString(key));
                            }
                        } else {
                            map.put(key, jo.getString(key) == null ? "" : jo.getString(key));
                        }
                    }

                    if (map.keySet().stream().noneMatch(x -> x.toUpperCase().equals(paramConfig.getCbhzbsszbzjzd().toUpperCase()))) {
                        try {
                            log.error("参数留痕-子表参数还原-子表关联主表字段未配置，dto={}", JSON.marshal(dto));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        return ResultModel.error("子表关联主表字段未配置，无法还原");
                    }

                    i = commonParamMapper.insertParam(paramChange.getTableName(), map, dateMap, date8Map);
                    if (i <= 0) {
                        try {
                            log.error("参数留痕-子表参数还原-子表新增失败，dto={}, tableName={}, map={}, dateMap={}, date8Map={}",
                                    JSON.marshal(dto), paramChange.getTableName(), JSON.marshal(map), JSON.marshal(dateMap), JSON.marshal(date8Map));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        return ResultModel.error();
                    }
                    jo.remove("ID");
                }
            }

            // 还原子表参数留痕
            Map<String, Object> recordMap = new HashMap<>();
            String json = "[{\"BM\":\"" + paramChange.getTableName() + "\"}]";
            recordMap.put("logId", logId);
            recordMap.put("id", paramChange.getRecordOriginId());
            recordMap.put("json", json);
            commonParamMapper.execSubTableRecord(recordMap);
        } else {
            // 处理主表
            Map<String, String> paramMap = new HashMap<>();
            Map<String, String> dateMap = new HashMap<>();
            Map<String, String> date8Map = new HashMap<>();

            ParamColumnConfig columnConfig = paramColumnConfigMapper.selectByColumn(paramChange.getTableName(), paramChange.getColumnName());
            if (columnConfig == null) {
                return ResultModel.error("还原字段未配置!");
            }

            if ("DATE".equals(columnConfig.getGldx()) && !StringUtils.isEmpty(paramChange.getBeforeVal())) {
                // 8位日期特殊处理不储存时分秒
                if (paramChange.getBeforeVal().contains("00:00:00")) {
                    String val = !StringUtils.isEmpty(paramChange.getBeforeValDic()) ? paramChange.getBeforeValDic() : paramChange.getBeforeVal();
                    val = val == null ? "" : val.replace("00:00:00", "");
                    date8Map.put(paramChange.getColumnName(), val);
                } else {
                    String val = !StringUtils.isEmpty(paramChange.getBeforeValDic()) ? paramChange.getBeforeValDic() : paramChange.getBeforeVal();
                    date8Map.put(paramChange.getColumnName(), val == null ? "" : val);
                }
            } else {
                String val = !StringUtils.isEmpty(paramChange.getBeforeValDic()) ? paramChange.getBeforeValDic() : paramChange.getBeforeVal();
                paramMap.put(paramChange.getColumnName(), val == null ? "" : val);
            }

            int i = commonParamMapper.updateParams(paramChange.getTableName(), paramChange.getTableId(), paramMap, dateMap, date8Map);
            if (i <= 0) {
                try {
                    log.error("参数留痕-主从表参数还原失败，dto={}, tableName={}, tableId={}, paramMap={}, dateMap={}, date8Map={}",
                            JSON.marshal(dto), paramChange.getTableName(), paramChange.getTableId(), JSON.marshal(paramMap),
                            JSON.marshal(dateMap), JSON.marshal(date8Map));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return ResultModel.error();
            }
        }

        return ResultModel.success();
    }

    private List<Long> buildRevertIds(ParamChangeDto dto) {
        Set<Long> idSet = new LinkedHashSet<>();
        if (!CollectionUtils.isEmpty(dto.getIds())) {
            for (Long id : dto.getIds()) {
                if (id != null) {
                    idSet.add(id);
                }
            }
        }
        return new ArrayList<>(idSet);
    }

    private ParamChangeDto buildSingleDto(ParamChangeDto dto, Long id) {
        ParamChangeDto singleDto = new ParamChangeDto();
        singleDto.setId(id);
        singleDto.setUpdateBy(dto.getUpdateBy());
        return singleDto;
    }
}

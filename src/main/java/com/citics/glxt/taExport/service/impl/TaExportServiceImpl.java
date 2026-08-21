package com.citics.glxt.taExport.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.citics.glxt.common.json.JSON;
import com.citics.glxt.common.mapper.CommonMapper;
import com.citics.glxt.common.mapper.WorkDayMapper;
import com.citics.glxt.common.sql.ApiStyleSqlExecutor;
import com.citics.glxt.common.utils.date.DateUtils;
import com.citics.glxt.taExport.domain.*;
import com.citics.glxt.taExport.entity.TaCommonRequest;
import com.citics.glxt.taExport.entity.TaExportTempAllConfig;
import com.citics.glxt.taExport.model.dto.*;
import com.citics.glxt.taExport.service.*;
import com.github.pagehelper.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.citics.glxt.common.constants.TaExportEnumConstant.*;

@Slf4j
@Service
public class TaExportServiceImpl implements TaExportService {
    private static final int GENERATE_BATCH_SIZE = 200;
    private static final long SLOW_GENERATE_BATCH_MS = 3000L;

   @Resource
   private TaOtherRecordService taOtherRecordService;
   @Resource
   private TaOtherRecordContentInterfaceService taOtherRecordContentInterfaceService;
   @Resource
   private TaOtherRecordContentExcelService taOtherRecordContentExcelService;
   @Resource
   private TaInterfaceService taInterfaceService;
   @Resource
   private CommonMapper commonMapper;
   @Resource
   private ApiStyleSqlExecutor apiStyleSqlExecutor;
   @Resource
   private TaExportTempNameConfigService taExportTempNameConfigService;
   @Resource
   private TaExportTemplateConfigService taExportTemplateConfigService;
   @Resource
   private TaExportFieldConfigService taExportFieldConfigService;
   @Resource
   private WorkDayMapper workDayMapper;


    @Override
    public <T> TaCommonRequest<T> constructTaRequest(String isOverWrite, T data, String function, String action, String effectiveDate, int env) {
        return null;
    }

    @Override
    public String sendTaHttpReq(TaCommonRequest body, int env) {
        return "";
    }

    @Override
    public Map<Long, Map<String, Map<Long, TaExportTempAllConfig>>> formatInterfaceExportConfig(Long tempType, Long paramType, Long tempId) {
        return null;
    }

    /**
     * 获取EXCEL格式化导出配置
     * 确定模板后，存储顺序为：
     * EXCEL文件名称 - EXCEL Sheet序号 - SQL块序号 - 具体配置
     */
    @Override
    public Map<String, Map<Long, Map<Long, TaExportTempAllConfig>>> formatExcelExportConfig(Long tempId, Long tempType) {
        Map<String, Map<Long, Map<Long, TaExportTempAllConfig>>> tempMap = new HashMap<>();
        // 查询模板名称配置表
        TaExportTempNameConfig tempName = taExportTempNameConfigService.getOne(tempId);
        if (StringUtils.isEmpty(tempName.getExwjmc())) {
            return tempMap;
        }

        // 查询对应类型的导出模板
        TaExportTemplateConfigDto tempDto = new TaExportTemplateConfigDto();
        tempDto.setMbmc(tempId);
        tempDto.setMblx(tempType);
        List<TaExportTemplateConfig> tempList = taExportTemplateConfigService.list(tempDto);

        for (TaExportTemplateConfig temp : tempList) {
            TaExportTempAllConfig allConf = getAllConfig(tempName, temp);

            Long exsheetsh = 0L;
            if (temp.getExsheetsh() != null) {
                exsheetsh = temp.getExsheetsh();
            }

            if (tempMap.containsKey(tempName.getExwjmc())) {
                Map<Long, Map<Long, TaExportTempAllConfig>> subTempMap = tempMap.get(tempName.getExwjmc());
                if (subTempMap.containsKey(exsheetsh)) {
                    Map<Long, TaExportTempAllConfig> sqlMap = subTempMap.get(exsheetsh);
                    if (sqlMap.containsKey(temp.getSqlkxh())) {
                        log.error("TA参数电子化EXCEL模板SQL块配置重复，模板={}, excel_name={}, excel_sheet序号={}", temp.getMbmc(), tempName.getExwjmc(), exsheetsh);
                        sqlMap.put((long) Math.abs(UUID.randomUUID().toString().hashCode()), allConf);
                    } else {
                        sqlMap.put(temp.getSqlkxh(), allConf);
                    }
                } else {
                    Map<Long, TaExportTempAllConfig> sqlMap = new LinkedHashMap<>();
                    sqlMap.put(temp.getSqlkxh(), allConf);
                    subTempMap.put(exsheetsh, sqlMap);
                }
            } else {
                Map<Long, Map<Long, TaExportTempAllConfig>> subTempMap = new LinkedHashMap<>();
                Map<Long, TaExportTempAllConfig> sqlMap = new LinkedHashMap<>();
                sqlMap.put(temp.getSqlkxh(), allConf);
                subTempMap.put(exsheetsh, sqlMap);
                tempMap.put(tempName.getExwjmc(), subTempMap);
            }
        }
        return tempMap;
    }

    private TaExportTempAllConfig getAllConfig(TaExportTempNameConfig tempName,
                                               TaExportTemplateConfig temp) {
        TaExportTempAllConfig allConf = new TaExportTempAllConfig();
        allConf.setId(temp.getId());
        allConf.setMblx(temp.getMblx());
        allConf.setCslx(tempName.getCslx());
        allConf.setMbid(temp.getMbmc());
        allConf.setMbmc(tempName.getMbmc());
        allConf.setZmbmc(temp.getZmbmc());
        allConf.setMbsx(tempName.getMbsx());
        allConf.setTambjkpzxx(tempName.getTambjkpzxx());
        allConf.setTazmbjkmc(temp.getTazmbjkmc());
        allConf.setExwjmc(tempName.getExwjmc());
        allConf.setExsheetmc(temp.getExsheetmc());
        allConf.setExsheetsh(temp.getExsheetsh());
        allConf.setMbsscd(temp.getMbsscd());
        allConf.setMbsqlyj(temp.getMbsqlyj());
        allConf.setQytj(temp.getQytj());
        allConf.setSqlkxh(temp.getSqlkxh());

        return allConf;
    }



    /*@Override
    public String fetchInitialOfferingData(TaInitialOfferingRecordDto dto) {
        return "";
    }

    @Override
    public String fetchParamChangeData(TaParamChangeRecordDto dto) {
        return "";
    }*/

    /**
     * TA其他类型台账-生成数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String fetchOtherData(TaOtherRecordDto dto) {
        long totalStart = System.currentTimeMillis();
        Long tempId = dto.getMbmc();
        Date bizDate = dto.getYwrq();
        Long syncType = dto.getTbfs();
        List<Long> clearTime = dto.getQspcList();

        if (tempId == null || bizDate == null) {
            return "模板名称、业务日期必填！";
        }

        /**
         * 重新生成状态的台账当日重新生成
         */
        TaOtherRecordDto deleteDto = new TaOtherRecordDto();
        deleteDto.setMbmc(tempId);
        deleteDto.setYwrq(bizDate);
        if (syncType != null) {
            deleteDto.setTbfs(syncType);
        }
        deleteDto.setTbztList(Arrays.asList(TA_EXPORT_SYNC_STATUS_REFETCH));
        log.info("TA其他台账耗时-生成开始, tempId={}, bizDate={}, syncType={}, clearTime={}",
                tempId, formatDateForLog(bizDate), syncType, clearTime);
        long deleteStart = System.currentTimeMillis();
        taOtherRecordService.delete(deleteDto);
        log.info("TA其他台账耗时-删除重新生成数据完成, tempId={}, costMs={}", tempId, costMs(deleteStart));

        String errMsg = null;
        // EXCEL生成
        long branchStart = System.currentTimeMillis();
        String err = execOtherDataExcelExport(tempId, bizDate, syncType, clearTime);
        log.info("TA其他台账耗时-EXCEL生成完成, tempId={}, costMs={}, err={}", tempId, costMs(branchStart), err);
        if (!StringUtil.isEmpty(err)) {
            errMsg = errMsg == null ? err : errMsg + err;
        }

        // 接口生成
        branchStart = System.currentTimeMillis();
        err = execOtherDataInterface(tempId, bizDate, syncType, clearTime);
        log.info("TA其他台账耗时-接口生成完成, tempId={}, costMs={}, err={}", tempId, costMs(branchStart), err);
        if (!StringUtil.isEmpty(err)) {
            errMsg = errMsg == null ? err : errMsg + err;
        }

        // EXCEL和接口生成
        branchStart = System.currentTimeMillis();
        err = execOtherDataExcelAndInterface(tempId, bizDate, syncType, clearTime);
        log.info("TA其他台账耗时-EXCEL和接口生成完成, tempId={}, costMs={}, err={}", tempId, costMs(branchStart), err);
        if (!StringUtil.isEmpty(err)) {
            errMsg = errMsg == null ? err : errMsg + err;
        }

        log.info("TA其他台账耗时-生成结束, tempId={}, bizDate={}, syncType={}, totalCostMs={}, errMsg={}",
                tempId, formatDateForLog(bizDate), syncType, costMs(totalStart), errMsg);
        return errMsg;
    }

    /**
     * TA其他台账生成‑EXCEL
     */
    private String execOtherDataExcelExport(Long tempId,
                                            Date bizDate,
                                            Long syncType,
                                            List<Long> clearTime) {

        if (syncType != null && !syncType.equals(TA_FILED_SYNC_TYPE_EXCEL)) {
            return null;
        }

        Map<String, Map<Long, Map<Long, TaExportTempAllConfig>>> excelTempMap = formatExcelExportConfig(tempId, TA_EXPORT_TEMP_TYPE_OTHER);
        if (StringUtils.isEmpty(excelTempMap)) {
            return null;
        }

        // 根据EXCEL文件名‑EXCELsheet页‑SQL块 三级处理
        // 目前一个模板应该只有一个EXCEL，暂时不考虑多EXCEL文件的情况
        if (excelTempMap.size() > 1) {
            log.error("同一模板有多个EXCEL文件配置! temp_name={}", tempId);
            return "同一模板有多个EXCEL文件配置！";
        }

        String excelName = null;
        for (String excelTempKey : excelTempMap.keySet()) {
            excelName = excelTempKey;
            break;
        }

        Long tempMenu = null;
        Map<Long, Map<Long, TaExportTempAllConfig>> sheetMap = excelTempMap.get(excelName);
        Map<String, String> excelNameMapping = new HashMap<>();
        // 唯一主键‑sheet名称‑数据集
        Map<String, Map<String, List<Map<String, Object>>>> dataMap = new LinkedHashMap<>();
        Map<String, List<Map<String, Object>>> usedFileds = new LinkedHashMap<>();
        Set<String> displayOnlyFileds = new HashSet<>();

        for (Long sheetNo : sheetMap.keySet()) {
            Map<Long, TaExportTempAllConfig> sqlMap = sheetMap.get(sheetNo);
            String sql = "";
            String sheetName = null;
            Set<String> uniqueKeys = new LinkedHashSet<>();

            for (Long sqlIdx : sqlMap.keySet()) {
                // 获取模板配置
                TaExportTempAllConfig conf = sqlMap.get(sqlIdx);
                sheetName = conf.getExsheetmc();
                tempMenu = conf.getMbsscd();

                // 获取模板配置对应的模板字段配置
                TaExportFieldConfigDto fieldConfigDto = new TaExportFieldConfigDto();
                fieldConfigDto.setMbpz(conf.getId());
                fieldConfigDto.setZdtbfs(TA_FILED_SYNC_TYPE_EXCEL);
                List<TaExportFieldConfig> fieldConfigList = taExportFieldConfigService.list(fieldConfigDto);

                if (StringUtils.isEmpty(fieldConfigList)) {
                    log.error("TA参数电子化EXCEL导出模板未配置对应字段, 模板配置id={}", conf.getId());
                    return "EXCEL导出模板未配置对应字段！";
                }

                // 判断启用条件是否满足
                if (!StringUtils.isEmpty(conf.getQytj())) {
                    Long cnt = selectLongByApiStyle(decodeOtherSql(conf.getQytj(), bizDate, clearTime));
                    if (cnt < 1L) {
                        continue;
                    }
                }

                String sqlCur = null;
                List<String> tmpList = new ArrayList<>();
                for (TaExportFieldConfig fieldConfig : fieldConfigList) {
                    if (StringUtils.isEmpty(fieldConfig.getTaxtzdm())) {
                        continue;
                    }

                    if (sqlCur == null) {
                        sqlCur = "SELECT " + fieldConfig.getQzbds() + " \"" + fieldConfig.getTaxtzdm() + "\"";
                    } else {
                        sqlCur += " , " + fieldConfig.getQzbds() + " \"" + fieldConfig.getTaxtzdm() + "\" ";
                    }

                    if (fieldConfig.getSfzjzd() != null && fieldConfig.getSfzjzd().equals(COMMON_YES)) {
                        uniqueKeys.add(fieldConfig.getTaxtzdm());
                    }

                    /**
                     * 储存需要导出EXCEL的字段
                     * 1. 空sheet补充全部字段导出
                     * 2. 无需导出但需要临时取用的字段去除
                     * 3. 某些字段mapping到EXCEL实际表头展示值上
                     */
                    if (!StringUtils.isEmpty(fieldConfig.getExcelzdmc())) {
                        excelNameMapping.put(fieldConfig.getTaxtzdm(), fieldConfig.getExcelzdmc());
                    }

                    if (fieldConfig.getSfgdtgta() == null || !fieldConfig.getSfgdtgta().equals(TA_PROVIDE_NO)) {
                        String displayName = null;
                        if (!StringUtils.isEmpty(fieldConfig.getExcelzdmc())) {
                            displayName = fieldConfig.getExcelzdmc();
                        } else {
                            displayName = fieldConfig.getTaxtzdm();
                        }
                        tmpList.add(displayName);

                        if (fieldConfig.getSfgdtgta() != null && fieldConfig.getSfgdtgta().equals(TA_PROVIDE_DISPLAY_ONLY)) {
                            displayOnlyFileds.add(displayName);
                        }
                    }
                }

                // 补充空sheet表头和sheet信息
                if (!usedFileds.containsKey(sheetName)) {
                    Map<String, Object> tmpMap = new LinkedHashMap<>();
                    for (String tmp : tmpList) {
                        tmpMap.put(tmp, "");
                    }
                    List<Map<String, Object>> tmpMapList = new ArrayList<>();
                    tmpMapList.add(tmpMap);
                    usedFileds.put(sheetName, tmpMapList);
                }

                // 关联主键不可为空
                if (StringUtils.isEmpty(uniqueKeys)) {
                    log.error("TA参数电子化EXCEL导出模板未配置唯一主键, 模板配置id={}", conf.getId());
                    return "EXCEL导出模板未配置唯一主键！";
                }

                if (!StringUtils.isEmpty(sqlCur) && !StringUtils.isEmpty(conf.getMbsqlyj())) {
                    // 处理多个SQL块的情况
                    if (!StringUtils.isEmpty(sql)) {
                        sql += " UNION ";
                    }
                    sqlCur = decodeOtherSql(sqlCur + " " + conf.getMbsqlyj(), bizDate, clearTime) + " ";
                    sql += sqlCur;
                }
            }

            // 执行SQL语句
            if (!StringUtils.isEmpty(sql)) {
                try {
                    long sqlStart = System.currentTimeMillis();
                    log.info("TA其他台账耗时-EXCEL SQL执行开始, tempId={}, excelName={}, sheetNo={}, sheetName={}, sqlBlockCount={}, sqlLength={}",
                            tempId, excelName, sheetNo, sheetName, sqlMap.size(), sql.length());
                    logDebugSql("TA其他台账耗时-EXCEL SQL内容", tempId, sql);
                    List<LinkedHashMap<String, Object>> mapList = selectArrayAscByApiStyle(sql);
                    long sqlCost = costMs(sqlStart);
                    long processStart = System.currentTimeMillis();
                    // 执行结果处理
                    for (Map<String, Object> map : mapList) {
                        Map<String, Object> tmpMap = new LinkedHashMap<>();
                        for (String key : map.keySet()) {
                            Object tmpVal = map.get(key);
                            String tmpKey = key;

                            if (excelNameMapping.containsKey(tmpKey)) {
                                tmpKey = excelNameMapping.get(tmpKey);
                            }
                            if (tmpVal == null) {
                                tmpVal = "";
                            }
                            tmpMap.put(tmpKey, tmpVal);
                        }

                        tmpMap.put("$$SQL$$", sql);
                        tmpMap.put("$$SHEETNO$$", sheetNo);
                        if (tmpMap.containsKey("TA批次")) {
                            tmpMap.put("$$TAPC$$", (String) tmpMap.get("TA批次"));
                        }

                        /**
                         * 设置主键
                         * 由于每次生成数据都需要和已有的数据进行对比，但每个模板可用于唯一标识的字段不一致
                         * 所以每个新增的导出方案都需要设置主键，根据主键进行匹配
                         */
                        String uniqueVal = null;
                        for (String uniqueKey : uniqueKeys) {
                            String uniqueValSub = tmpMap.get(uniqueKey) == null ? null : tmpMap.get(uniqueKey).toString();
                            if (uniqueValSub == null) {
                                log.error("TA参数电子化EXCEL导出数据中主键字段为空, 模板ID={}, excel_name={}, excel_sheet={}, sql={}, result={}",
                                        tempId, excelName, sheetNo, sql, mapList);
                                return "TA参数电子化EXCEL导出数据中主键字段为空！";
                            }
                            uniqueVal = uniqueVal == null ? uniqueValSub : uniqueVal + "-" + uniqueValSub;
                        }

                        if (dataMap.containsKey(uniqueVal)) {
                            Map<String, List<Map<String, Object>>> sheetDataMap = dataMap.get(uniqueVal);
                            if (sheetDataMap.containsKey(sheetName)) {
                                sheetDataMap.get(sheetName).add(tmpMap);
                            } else {
                                List<Map<String, Object>> rowMapList = new ArrayList<>();
                                rowMapList.add(tmpMap);
                                sheetDataMap.put(sheetName, rowMapList);
                            }
                        } else {
                            List<Map<String, Object>> rowMapList = new ArrayList<>();
                            rowMapList.add(tmpMap);
                            Map<String, List<Map<String, Object>>> sheetDataMap = new LinkedHashMap<>();
                            sheetDataMap.put(sheetName, rowMapList);
                            dataMap.put(uniqueVal, sheetDataMap);
                        }
                    }
                    log.info("TA其他台账耗时-EXCEL SQL执行处理完成, tempId={}, excelName={}, sheetNo={}, sheetName={}, sqlCostMs={}, rowCount={}, processCostMs={}, dataKeyCount={}",
                            tempId, excelName, sheetNo, sheetName, sqlCost, safeSize(mapList), costMs(processStart), dataMap.size());
                } catch (Exception e) {
                    e.printStackTrace();
                    log.error("TA其他台账EXCEL导出SQL执行异常, err={}, sql={}, 模板={}",
                            e.getMessage(), sql, tempId + "-" + sheetName);
                    throw new RuntimeException("TA其他台账EXCEL导出SQL执行异常！");
                }
            }
        }

        /**
         * 保存台账‑EXCEL
         */
        saveOtherDataExcel(
                tempId,
                bizDate,
                dataMap,
                excelName,
                tempMenu,
                usedFileds,
                displayOnlyFileds
        );
        return null;
    }

    /**
     * 保存台账
     */
    private void saveOtherDataExcel(Long tempId,
                                    Date bizDate,
                                    Map<String, Map<String, List<Map<String,Object>>>> dataMap,
                                    String excelName,
                                    Long tempMenu,
                                    Map<String, List<Map<String, Object>>> usedFileds,
                                    Set<String> displayOnlyFileds) {

        long totalStart = System.currentTimeMillis();
        log.info("TA其他台账耗时-EXCEL保存开始, tempId={}, bizDate={}, excelName={}, dataKeyCount={}, usedSheetCount={}",
                tempId, formatDateForLog(bizDate), excelName, safeSize(dataMap), safeSize(usedFileds));
        // 执行结果为空也进入，因为不删除数据，会有历史数据的判断
        Date timeNow = new Date();

        /**
         * 查询当日已存在的台账
         */
        TaOtherRecordDto searchDto = new TaOtherRecordDto();
        searchDto.setMbmc(tempId);
        searchDto.setYwrq(bizDate);
        searchDto.setTbfs(TA_FILED_SYNC_TYPE_EXCEL);
        long searchStart = System.currentTimeMillis();
        List<TaOtherRecord> searchDataList = taOtherRecordService.list(searchDto, true);
        boolean firstGeneration = searchDataList.isEmpty();
        int firstGenerationMainCount = 0;
        int firstGenerationExcelCount = 0;
        int firstGenerationBatchNo = 0;
        log.info("TA其他台账耗时-EXCEL保存查询历史完成, tempId={}, costMs={}, historyCount={}",
                tempId, costMs(searchStart), safeSize(searchDataList));

        long matchStart = System.currentTimeMillis();
        // 性能优化：原逻辑对每个新 uniqueKey 顺序扫描全部历史记录，复杂度为 O(新数据量 * 历史量)。
        // 此处按 ID 升序建立索引；重复 uniqueKey 仍取第一条，与原循环 break 的业务语义一致。
        Map<String, TaOtherRecord> historyByUniqueKey = new HashMap<>();
        for (TaOtherRecord searchData : searchDataList) {
            String searchDataKey = searchData.getUniqueKey() == null ? "" : searchData.getUniqueKey();
            if (!historyByUniqueKey.containsKey(searchDataKey)) {
                historyByUniqueKey.put(searchDataKey, searchData);
            }
        }
        Set<Long> matchedHistoryIds = new HashSet<>();

        // 储存后续Batch插入或更新
        List<TaOtherRecord> updatePoList = new ArrayList<>();
        List<TaOtherRecord> onlyUpdatePoList = new ArrayList<>();
        List<TaOtherRecord> insertPoList = new ArrayList<>();
        Map<String, List<TaOtherRecordContentExcel>> insertExcelMap = new LinkedHashMap<>();


        for (String uniqueVal : dataMap.keySet()) {
            Long taClearTime = null;
            // 初始同步状态设置
            Long initSyncStatus = null;
            Map<String, List<Map<String, Object>>> sheetMap = dataMap.get(uniqueVal);

            for (String usedSheet : usedFileds.keySet()) {
                // 空sheet补充sheet页和表头
                if (!sheetMap.containsKey(usedSheet)) {
                    sheetMap.put(usedSheet, usedFileds.get(usedSheet));
                } else {
                    // 无需导出的字段去除
                    for (Map<String,Object> columnMap : sheetMap.get(usedSheet)) {
                        for (String columnName : columnMap.keySet()) {
                            if ("$tbzt$".equals(columnName)) {
                                Object val = columnMap.get(columnName);
                                if (ObjectUtil.isNotNull(val)) {
                                    String valStr = (String) val;
                                    if (!StringUtils.isEmpty(valStr)) {
                                        initSyncStatus = Long.valueOf(valStr);
                                    }
                                }
                            }
                        }
                        columnMap.entrySet().removeIf(entry -> !"$$SQL$$".equals(entry.getKey()) && !"$$SHEETNO$$".equals(entry.getKey()) && !"$$TAPC$$".equals(entry.getKey()) &&
                                !usedFileds.get(usedSheet).get(0).containsKey(entry.getKey()));
                    }
                }
            }

            Map<String, List<Map<String,Object>>> sheetDisplayMap = new LinkedHashMap<>();
            for (String sheetName : sheetMap.keySet()) {
                List<Map<String,Object>> rowList = sheetMap.get(sheetName);
                List<Map<String,Object>> rowDisplayList = new ArrayList<>();
                for (Map<String,Object> columnMap : rowList) {
                    Map<String, Object> displayMap = new LinkedHashMap<>();
                    for (String columnName : columnMap.keySet()) {
                        Object val = columnMap.get(columnName);
                        if (!"$$SQL$$".equals(columnName) && !"$$SHEETNO$$".equals(columnName)) {
                            if ("$$TAPC$$".equals(columnName)) {
                                displayMap.put("TA批次", val);
                                if (taClearTime == null && ObjectUtil.isNotNull(val)) {
                                    String valStr = (String) val;
                                    if (!StringUtils.isEmpty(valStr)) {
                                        taClearTime = Long.valueOf(valStr);
                                    }
                                }
                            } else {
                                displayMap.put(columnName, val);
                            }
                        }
                    }
                    rowDisplayList.add(displayMap);
                }
                sheetDisplayMap.put(sheetName, rowDisplayList);
            }


            /**
             * 若存在已同步的记录，比较是否有内容、TA批次变化，有变化更新，没变化不变
             * 其他情况新增
             */
            Long id = null;
            int reGenFlag = 0;
            // Map 查询替代原 searchDataList 全量遍历，不改变台账内容、状态和更新判断。
            TaOtherRecord searchData = historyByUniqueKey.get(uniqueVal);
            if (searchData != null) {
                String searchDataKey = searchData.getUniqueKey() == null ? "" : searchData.getUniqueKey();
                matchedHistoryIds.add(searchData.getId());
                boolean needUpdatePo = false;
                    if (searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NO_HISTORY_RECORD)) {
                        // 历史未同步记录状态且匹配成功的台账修改为待同步状态
                        searchData.setTbzt(TA_EXPORT_SYNC_STATUS_NO);
                        needUpdatePo = true;
                    } else if (searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES_HISTORY_RECORD)) {
                        // 历史已同步记录状态且匹配成功的台账修改为已同步状态，后面根据比较结果再进一步确定是否已同步但有变化
                        searchData.setTbzt(TA_EXPORT_SYNC_STATUS_YES);
                        needUpdatePo = true;
                    }

                    // 将待同步状态进一步修改（对于已设置状态的）
                    if (initSyncStatus != null && searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NO)) {
                        searchData.setTbzt(initSyncStatus);
                    }

                    if ((searchData.getTaClearTime() == null && taClearTime != null ||
                            searchData.getTaClearTime() != null && taClearTime == null ||
                            searchData.getTaClearTime() != null && taClearTime != null && !searchData.getTaClearTime().equals(taClearTime))) {
                        searchData.setTaClearTime(taClearTime);
                        needUpdatePo = true;
                    }

                    id = searchData.getId();
                    LinkedHashMap<String, List<LinkedHashMap<String,Object>>> syncSubMap = new LinkedHashMap<>();
                    String newContent = null;
                    String oldContent = null;
                    try {
                        syncSubMap = JSON.unmarshal(searchData.getContent(), LinkedHashMap.class);
                        newContent = JSON.marshalCompact(sheetDisplayMap);
                        oldContent = JSON.marshalCompact(syncSubMap);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                if (!newContent.equals(oldContent)) {
                    // 性能优化：完整 JSON 仅在 debug 输出，避免大量变更记录占用 INFO 日志 I/O。
                    if (log.isDebugEnabled()) {
                        log.debug("TA其他台账内容变化, unique={}, new={}, old={}", searchDataKey, newContent, oldContent);
                    }
                        try {
                            searchData.setContent(JSON.marshalCompact(sheetDisplayMap));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES)) {
                            searchData.setTbzt(TA_EXPORT_SYNC_STATUS_YES_CHANGE);
                        }
                        searchData.setScsj(timeNow);
                        searchData.setTaClearTime(taClearTime);
                        updatePoList.add(searchData);
                        reGenFlag = 1;
                    } else if (needUpdatePo) {
                        onlyUpdatePoList.add(searchData);
                        reGenFlag = 3;
                    } else {
                        reGenFlag = 2;
                    }
            }

            if (reGenFlag == 2) {
                continue;
            } else if (reGenFlag == 0) {
                TaOtherRecord po = new TaOtherRecord();
                po.setMbsscd(tempMenu);
                po.setMbmc(tempId);
                po.setTbfs(TA_FILED_SYNC_TYPE_EXCEL);
                po.setYwrq(bizDate);
                try {
                    po.setContent(JSON.marshalCompact(sheetDisplayMap));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                po.setScsj(timeNow);
                // 若已设置状态，则新增为待同步状态
                if (initSyncStatus != null) {
                    po.setTbzt(initSyncStatus);
                } else {
                    po.setTbzt(TA_EXPORT_SYNC_STATUS_NO);
                }
                po.setUniqueKey(uniqueVal);
                po.setTaClearTime(taClearTime);
                insertPoList.add(po);
            }

            if (reGenFlag != 3) {
                List<TaOtherRecordContentExcel> insertExcelPoList = new ArrayList<>();
                for (String sheetName : sheetMap.keySet()) {
                    List<Map<String, Object>> rowList = sheetMap.get(sheetName);
                    String sql = String.valueOf(rowList.get(0).get("$$SQL$$"));
                    Long sheetNo = (Long) rowList.get(0).get("$$SHEETNO$$");
                    rowList.forEach(x -> x.remove("$$SQL$$"));
                    rowList.forEach(x -> x.remove("$$SHEETNO$$"));
                    rowList.forEach(x -> x.remove("$$TAPC$$"));

                    for (String displayOnlyFiled : displayOnlyFileds) {
                        if ("核对结果".equals(displayOnlyFiled)) {
                            rowList.forEach(x -> {
                                x.put("核对结果_readOnly", x.get("核对结果"));
                                x.remove(displayOnlyFiled);
                            });
                        } else {
                            rowList.forEach(x -> x.remove(displayOnlyFiled));
                        }
                    }

                    TaOtherRecordContentExcel subPo = new TaOtherRecordContentExcel();
                    subPo.setTempName(tempId);
                    try {
                        subPo.setContent(StringUtils.isEmpty(rowList) ? null : JSON.marshalCompact(rowList));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    subPo.setSql(sql);
                    subPo.setCreateTime(timeNow);
                    subPo.setExwjmc(excelName);
                    subPo.setExsheetmc(sheetName);
                    subPo.setExsheetsh(sheetNo);
                    subPo.setTpifQtlxtzId(id);
                    insertExcelPoList.add(subPo);
                }
                insertExcelMap.put(uniqueVal, insertExcelPoList);
            }

            if (firstGeneration && insertPoList.size() >= GENERATE_BATCH_SIZE) {
                int mainCount = insertPoList.size();
                int excelCount = flushExcelInsertBatch(tempId, ++firstGenerationBatchNo, insertPoList, insertExcelMap);
                firstGenerationMainCount += mainCount;
                firstGenerationExcelCount += excelCount;
            }
        }

        if (firstGeneration) {
            if (!insertPoList.isEmpty()) {
                int mainCount = insertPoList.size();
                int excelCount = flushExcelInsertBatch(tempId, ++firstGenerationBatchNo, insertPoList, insertExcelMap);
                firstGenerationMainCount += mainCount;
                firstGenerationExcelCount += excelCount;
            }
            log.info("TA其他台账耗时-EXCEL首次生成分批保存结束, tempId={}, costMs={}, batchCount={}, insertCount={}, insertExcelCount={}",
                    tempId, costMs(totalStart), firstGenerationBatchNo, firstGenerationMainCount, firstGenerationExcelCount);
            return;
        }

        // 保留原“未匹配历史记录转历史状态”的规则，改为一次性过滤，避免 ArrayList.remove 的重复搬移。
        List<TaOtherRecord> statusHistorySearchDataList = new ArrayList<>();
        for (TaOtherRecord searchData : searchDataList) {
            if (!matchedHistoryIds.contains(searchData.getId())) {
                statusHistorySearchDataList.add(searchData);
            }
        }
        log.info("TA其他台账耗时-EXCEL保存匹配完成, tempId={}, dataKeyCount={}, historyCount={}, matchedCount={}, historyRemainCount={}, costMs={}",
                tempId, safeSize(dataMap), safeSize(searchDataList), safeSize(matchedHistoryIds), safeSize(statusHistorySearchDataList), costMs(matchStart));

        /**
         * 处理statusHistorySearchDataList中剩余的台账
         * 待同步-更新为历史未同步数据
         * 已同步/已同步但有新变化-更新为历史已同步数据
         */
        if (!StringUtils.isEmpty(statusHistorySearchDataList)) {
            for (int i=0; i<statusHistorySearchDataList.size(); i+=200) {
                List<TaOtherRecord> statusNoSearchDataListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,statusHistorySearchDataList.size()); j++) {
                    TaOtherRecord taOtherRecordTemp = statusHistorySearchDataList.get(j);
                    if (taOtherRecordTemp.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NO)) {
                        taOtherRecordTemp.setTbzt(TA_EXPORT_SYNC_STATUS_NO_HISTORY_RECORD);
                        statusNoSearchDataListSub.add(taOtherRecordTemp);
                    } else if (taOtherRecordTemp.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES) || taOtherRecordTemp.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES_CHANGE)) {
                        taOtherRecordTemp.setTbzt(TA_EXPORT_SYNC_STATUS_YES_HISTORY_RECORD);
                        statusNoSearchDataListSub.add(taOtherRecordTemp);
                    }
                }
                taOtherRecordService.updateBatch(statusNoSearchDataListSub);
            }
        }


        if (!StringUtils.isEmpty(updatePoList)) {
            for (int i=0; i<updatePoList.size(); i+=200) {
                List<TaOtherRecord> updatePoListSub = new ArrayList<>();
                TaOtherRecordContentExcelDto deleteExcelDto = new TaOtherRecordContentExcelDto();
                List<Long> mainIds = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,updatePoList.size()); j++) {
                    updatePoListSub.add(updatePoList.get(j));
                    mainIds.add(updatePoList.get(j).getId());
                }
                taOtherRecordService.updateBatch(updatePoListSub);
                deleteExcelDto.setTpifQtlxtzIds(mainIds);
                taOtherRecordContentExcelService.deleteMapper(deleteExcelDto);
            }
        }

        if (!StringUtils.isEmpty(onlyUpdatePoList)) {
            for (int i=0; i<onlyUpdatePoList.size(); i+=200) {
                List<TaOtherRecord> onlyUpdatePoListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,onlyUpdatePoList.size()); j++) {
                    onlyUpdatePoListSub.add(onlyUpdatePoList.get(j));
                }
                taOtherRecordService.updateBatch(onlyUpdatePoListSub);
            }
        }

        if (!StringUtils.isEmpty(insertPoList)) {
            for (int i=0; i<insertPoList.size(); i+=200) {
                List<TaOtherRecord> insertPoListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,insertPoList.size()); j++) {
                    insertPoListSub.add(insertPoList.get(j));
                }
                taOtherRecordService.addBatch(insertPoListSub);
            }
        }

        // 性能优化：新增主记录 ID 回填子记录时按 uniqueKey 直接定位，替代双层循环。
        Map<String, TaOtherRecord> insertPoByUniqueKey = new HashMap<>();
        for (TaOtherRecord insertPo : insertPoList) {
            insertPoByUniqueKey.put(insertPo.getUniqueKey(), insertPo);
        }

        List<TaOtherRecordContentExcel> insertExcelPoList = new ArrayList<>();
        for (String ukey : insertExcelMap.keySet()) {
            List<TaOtherRecordContentExcel> insertExcelPoListSub = insertExcelMap.get(ukey);
            if (insertExcelPoListSub.get(0).getTpifQtlxtzId() != null) {
                insertExcelPoList.addAll(insertExcelPoListSub);
                continue;
            }
            TaOtherRecord insertPo = insertPoByUniqueKey.get(ukey);
            if (insertPo != null) {
                for (TaOtherRecordContentExcel insertExcelPoSub : insertExcelPoListSub) {
                    insertExcelPoSub.setTpifQtlxtzId(insertPo.getId());
                }
                insertExcelPoList.addAll(insertExcelPoListSub);
            }
        }

        if (!StringUtils.isEmpty(insertExcelPoList)) {
            for (int i=0; i<insertExcelPoList.size(); i+=200) {
                List<TaOtherRecordContentExcel> insertExcelPoListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,insertExcelPoList.size()); j++) {
                    insertExcelPoListSub.add(insertExcelPoList.get(j));
                }
                taOtherRecordContentExcelService.addBatch(insertExcelPoListSub);
            }
        }
        log.info("TA其他台账耗时-EXCEL保存结束, tempId={}, costMs={}, updateCount={}, onlyUpdateCount={}, insertCount={}, insertExcelCount={}, historyRemainCount={}",
                tempId, costMs(totalStart), safeSize(updatePoList), safeSize(onlyUpdatePoList), safeSize(insertPoList),
                safeSize(insertExcelPoList), safeSize(statusHistorySearchDataList));
    }

    /**
     * TA其他台账生成-接口
     */
    private String execOtherDataInterface(Long tempId,
                                          Date bizDate,
                                          Long syncType,
                                          List<Long> clearTime) {
        if (syncType != null && !syncType.equals(TA_FILED_SYNC_TYPE_INTERFACE)) {
            return null;
        }

        Map<Long, Map<String, Map<Long, TaExportTempAllConfig>>> interfaceTempMap = formatInterfaceExportConfig(TA_EXPORT_TEMP_TYPE_OTHER, null, tempId);
        if (StringUtils.isEmpty(interfaceTempMap)) {
            return null;
        }

        // 根据TA接口名-TA子接口-SQL块 三级处理
        // 目前一个模板应该只有一个TA接口
        if (interfaceTempMap.size() > 1) {
            log.error("同一模板有多个TA接口配置! temp_name={}", tempId);
            return "同一模板有多个TA接口配置! ";
        }

        Long tempMenu = null;
        String taInterface = null;
        Map<String, Map<Long, TaExportTempAllConfig>> taSubMap = interfaceTempMap.get(tempId);
        // 唯一主键-子模板名称-数据集
        Map<String, Map<String, List<Map<String, Object>>>> dataMap = new LinkedHashMap<>();
        Set<String> uselessKey = new HashSet<>();
        Map<String, String> fieldExchangeMap = new HashMap<>();
        Set<String> displayOnlyFiled = new HashSet<>();


        for (String taSubInterface : taSubMap.keySet()) {
            Map<Long, TaExportTempAllConfig> sqlMap = taSubMap.get(taSubInterface);
            Long taSubNo = null;
            String sql = "";
            Set<String> uniqueKeys = new LinkedHashSet<>();

            for (Long sqlIdx : sqlMap.keySet()) {
                // 获取模板配置
                TaExportTempAllConfig conf = sqlMap.get(sqlIdx);
                taInterface = conf.getTambjkpzxx();
                tempMenu = conf.getMbsscd();
                taSubNo = conf.getExsheetsh();
                fieldExchangeMap.put(conf.getTazmbjkmc(), StringUtils.isEmpty(conf.getZmbmc()) ? conf.getMbmc() : conf.getZmbmc());

                // 获取模板配置对应的模板字段配置
                TaExportFieldConfigDto fieldConfigDto = new TaExportFieldConfigDto();
                fieldConfigDto.setMbpz(conf.getId());
                fieldConfigDto.setZdtbfs(TA_FILED_SYNC_TYPE_INTERFACE);
                List<TaExportFieldConfig> fieldConfigList = taExportFieldConfigService.list(fieldConfigDto);

                if (StringUtils.isEmpty(fieldConfigList)) {
                    log.error("TA参数电子化接口导出模板未配置对应字段, 模板配置id={}", conf.getId());
                    return "接口导出模板未配置对应字段! ";
                }

                // 判断启用条件是否满足
                if (!StringUtils.isEmpty(conf.getQytj())) {
                    Long cnt = selectLongByApiStyle(decodeOtherSql(conf.getQytj(), bizDate, clearTime));
                    if (cnt < 1L) {
                        continue;
                    }
                }

                String sqlCur = null;
                for (TaExportFieldConfig fieldConfig : fieldConfigList) {
                    String fieldName = fieldConfig.getTaxtjkzdm();
                    if (StringUtils.isEmpty(fieldName)) {
                        continue;
                    }
                    String displayName = StringUtils.isEmpty(fieldConfig.getTaxtzdm()) ? fieldName : fieldConfig.getTaxtzdm();
                    fieldExchangeMap.put(fieldName, displayName);

                    if (sqlCur == null) {
                        sqlCur = "SELECT " + fieldConfig.getQzbds() + " \"" + fieldName + "\" ";
                    } else {
                        sqlCur += ", " + fieldConfig.getQzbds() + " \"" + fieldName + "\" ";
                    }

                    if (fieldConfig.getSfzjzd() != null && fieldConfig.getSfzjzd().equals(COMMON_YES)) {
                        uniqueKeys.add(fieldName);
                    }
                    if (fieldConfig.getSfgdtgta() != null && fieldConfig.getSfgdtgta().equals(TA_PROVIDE_NO)) {
                        uselessKey.add(fieldName);
                    }
                    if (fieldConfig.getSfgdtgta() != null && fieldConfig.getSfgdtgta().equals(TA_PROVIDE_DISPLAY_ONLY)) {
                        displayOnlyFiled.add(fieldName);
                    }
                }

                // 关联主键不可为空
                if (StringUtils.isEmpty(uniqueKeys)) {
                    log.error("TA参数电子化接口导出模板未配置唯一主键, 模板配置id={}", conf.getId());
                    return "接口导出模板未配置唯一主键! ";
                }

                if (!StringUtils.isEmpty(sqlCur) && !StringUtils.isEmpty(conf.getMbsqlyj())) {
                    // 处理多个SQL块的情况
                    if (!StringUtils.isEmpty(sql)) {
                        sql += " UNION ";
                    }
                    sqlCur = decodeOtherSql(sqlCur + conf.getMbsqlyj(), bizDate, clearTime) + " ";
                    sql += sqlCur;
                }
            }

            // 执行SQL语句
            if (!StringUtils.isEmpty(sql)) {
                try {
                    long sqlStart = System.currentTimeMillis();
                    log.info("TA其他台账耗时-接口 SQL执行开始, tempId={}, taInterface={}, taSubInterface={}, sqlBlockCount={}, sqlLength={}",
                            tempId, taInterface, taSubInterface, sqlMap.size(), sql.length());
                    logDebugSql("TA其他台账耗时-接口 SQL内容", tempId, sql);
                    List<LinkedHashMap<String, Object>> mapList = selectArrayAscByApiStyle(sql);
                    long sqlCost = costMs(sqlStart);

                    // 对于销售商需要特殊处理
                    if (tempId.equals(43L)) {
                        expelTaExistBroker(mapList, fieldExchangeMap);
                    }

                    long processStart = System.currentTimeMillis();
                    // 执行结果处理
                    for (Map<String, Object> map : mapList) {
                        map.put("$$SQL$$", sql);
                        map.put("$$SUBNO$$", taSubNo);
                        if (map.containsKey("TA批次")) {
                            map.put("$$TAPCS$$", (String) map.get("TA批次"));
                        }

                        String uniqueVal = null;
                        for (String uniqueKey : uniqueKeys) {
                            String uniqueValSub = map.get(uniqueKey) == null ? null : map.get(uniqueKey).toString();
                            if (uniqueValSub == null) {
                                log.error("TA参数电子化接口导出数据中主键字段为空, 模板ID={}, TA模板={}, TA子模板={}, sql={}, result={}", tempId, taInterface, taSubInterface, sql, mapList);
                                return "TA参数电子化接口导出数据中主键字段为空! ";
                            }
                            uniqueVal = uniqueVal == null ? uniqueValSub : uniqueVal + "-" + uniqueValSub;
                        }

                        if (dataMap.containsKey(uniqueVal)) {
                            Map<String, List<Map<String, Object>>> taSubDataMap = dataMap.get(uniqueVal);
                            if (taSubDataMap.containsKey(taSubInterface)) {
                                taSubDataMap.get(taSubInterface).add(map);
                            } else {
                                List<Map<String, Object>> rowMapList = new ArrayList<>();
                                rowMapList.add(map);
                                taSubDataMap.put(taSubInterface, rowMapList);
                            }
                        } else {
                            List<Map<String, Object>> rowMapList = new ArrayList<>();
                            rowMapList.add(map);
                            Map<String, List<Map<String, Object>>> taSubDataMap = new LinkedHashMap<>();
                            taSubDataMap.put(taSubInterface, rowMapList);
                            dataMap.put(uniqueVal, taSubDataMap);
                        }
                    }
                    log.info("TA其他台账耗时-接口 SQL执行处理完成, tempId={}, taInterface={}, taSubInterface={}, sqlCostMs={}, rowCount={}, processCostMs={}, dataKeyCount={}",
                            tempId, taInterface, taSubInterface, sqlCost, safeSize(mapList), costMs(processStart), dataMap.size());
                } catch (Exception e) {
                    e.printStackTrace();
                    log.error("TA其他台账接口导出SQL执行异常, err={}, sql={}, 模板={}", e.getMessage(), sql, tempId + "-" + taInterface + "-" + taSubInterface);
                    throw new RuntimeException("TA其他台账接口导出SQL执行异常!");
                }
            }
        }

        /**
         * 保存台账-接口
         */
        saveOtherDataInterface(
                tempId,
                bizDate,
                dataMap,
                taInterface,
                tempMenu,
                uselessKey,
                fieldExchangeMap,
                displayOnlyFiled
        );

        return null;
    }

    /**
     * 保存台账-接口
     */
    private void saveOtherDataInterface(Long tempId,
                                        Date bizDate,
                                        Map<String, Map<String, List<Map<String,Object>>>> dataMap,
                                        String taInterface,
                                        Long tempMenu,
                                        Set<String> uselessKey,
                                        Map<String, String> fieldExchangeMap,
                                        Set<String> displayOnlyFiled) {

        long totalStart = System.currentTimeMillis();
        log.info("TA其他台账耗时-接口保存开始, tempId={}, bizDate={}, taInterface={}, dataKeyCount={}",
                tempId, formatDateForLog(bizDate), taInterface, safeSize(dataMap));
        // 执行结果为空也进入，因为不删除数据，会有历史数据的判断
        Date timeNow = new Date();

        /**
         * 查询当日已存在的台账
         */
        TaOtherRecordDto searchDto = new TaOtherRecordDto();
        searchDto.setMbmc(tempId);
        searchDto.setYwrq(bizDate);
        searchDto.setTbfs(TA_FILED_SYNC_TYPE_INTERFACE);
        long searchStart = System.currentTimeMillis();
        List<TaOtherRecord> searchDataList = taOtherRecordService.list(searchDto, true);
        boolean firstGeneration = searchDataList.isEmpty();
        int firstGenerationMainCount = 0;
        int firstGenerationInterfaceCount = 0;
        int firstGenerationBatchNo = 0;
        log.info("TA其他台账耗时-接口保存查询历史完成, tempId={}, costMs={}, historyCount={}",
                tempId, costMs(searchStart), safeSize(searchDataList));

        long matchStart = System.currentTimeMillis();
        // 按 uniqueKey 建立历史索引，避免每条新数据都全量扫描历史记录。
        Map<String, TaOtherRecord> historyByUniqueKey = new HashMap<>();
        for (TaOtherRecord searchData : searchDataList) {
            String searchDataKey = searchData.getUniqueKey() == null ? "" : searchData.getUniqueKey();
            if (!historyByUniqueKey.containsKey(searchDataKey)) {
                historyByUniqueKey.put(searchDataKey, searchData);
            }
        }
        Set<Long> matchedHistoryIds = new HashSet<>();

        // 储存后续Batch插入或更新
        List<TaOtherRecord> updatePoList = new ArrayList<>();
        List<TaOtherRecord> onlyUpdatePoList = new ArrayList<>();
        List<TaOtherRecord> insertPoList = new ArrayList<>();
        Map<String, List<TaOtherRecordContentInterface>> insertInterfaceMap = new LinkedHashMap<>();


        for (String uniqueVal : dataMap.keySet()) {
            Long taClearTime = null;
            // 初始同步状态设置
            Long initSyncStatus = null;
            Map<String, List<Map<String, Object>>> taSubMap = dataMap.get(uniqueVal);
            // 无需导出的字段去除，迁移到循环中删除
        /*for (String taSubInterface : taSubMap.keySet()) {
            taSubMap.get(taSubInterface).forEach(x->x.entrySet().removeIf(entry -> !"$$SQL$$".equals(entry.getKey()) && !"$$SUBNO$$".equals(entry.getKey()) &&
                    !"$$TAPC$$".equals(entry.getKey()) && uselessKey.contains(entry.getKey())));
        }*/

            // 字段Key区分展示和接口名称
            Map<String, List<Map<String, Object>>> taSubSyncMap = new LinkedHashMap<>();
            Map<String, List<Map<String, Object>>> taSubDisplayMap = new LinkedHashMap<>();
            for (String taSubInterface : taSubMap.keySet()) {
                List<Map<String, Object>> taSubSyncRowList = new ArrayList<>();
                List<Map<String, Object>> taSubDisplayRowList = new ArrayList<>();
                for (Map<String, Object> columnMap : taSubMap.get(taSubInterface)) {
                    Map<String, Object> columnSyncMap = new LinkedHashMap<>();
                    Map<String, Object> columnDisplayMap = new LinkedHashMap<>();
                    for (String columnName : columnMap.keySet()) {
                        Object val = columnMap.get(columnName);
                        if ("$$SQL$$".equals(columnName)) {
                            columnSyncMap.put(columnName, val);
                        } else if ("$$SUBNO$$".equals(columnName)) {
                            columnSyncMap.put(columnName, val);
                        } else if ("$$TAPC$$".equals(columnName)) {
                            if (taClearTime == null && ObjectUtil.isNotNull(val)) {
                                String valStr = (String) val;
                                if (!StringUtils.isEmpty(valStr)) {
                                    taClearTime = Long.valueOf(valStr);
                                }
                            }
                        } else if (displayOnlyFiled.contains(columnName)) {
                            String displayName = fieldExchangeMap.getOrDefault(columnName, columnName);
                            columnDisplayMap.put(displayName, val);
                        } else if (uselessKey.contains(columnName)) {
                            if ("$tbzt$".equals(columnName) && ObjectUtil.isNotNull(val)) {
                                String valStr = (String) val;
                                if (!StringUtils.isEmpty(valStr)) {
                                    initSyncStatus = Long.valueOf(valStr);
                                }
                            }
                        } else {
                            String displayName = fieldExchangeMap.getOrDefault(columnName, columnName);
                            columnDisplayMap.put(displayName, val);
                            // 导出去除NULL数据，展示保留
                            if (!ObjectUtil.isNull(val)) {
                                columnSyncMap.put(columnName, val);
                            }
                        }
                    }
                    taSubSyncRowList.add(columnSyncMap);
                    taSubDisplayRowList.add(columnDisplayMap);
                }
                taSubSyncMap.put(taSubInterface, taSubSyncRowList);
                String taSubInterfaceDisplay = fieldExchangeMap.getOrDefault(taSubInterface, taSubInterface);
                taSubDisplayMap.put(taSubInterfaceDisplay, taSubDisplayRowList);
            }

            /**
             * 若存在已同步的记录，比较是否有内容变化，有变化更新，没变化不变
             * 其他情况新增
             */
            Long id = null;
            int reGenFlag = 0;

            TaOtherRecord searchData = historyByUniqueKey.get(uniqueVal);
            if (searchData != null) {
                String searchDataKey = searchData.getUniqueKey() == null ? "" : searchData.getUniqueKey();
                matchedHistoryIds.add(searchData.getId());
                boolean needUpdatePo = false;
                    if (searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NO_HISTORY_RECORD)) {
                        // 历史未同步记录状态且匹配成功的台账修改为待同步状态
                        searchData.setTbzt(TA_EXPORT_SYNC_STATUS_NO);
                        needUpdatePo = true;
                    } else if (searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES_HISTORY_RECORD)) {
                        // 历史已同步记录状态且匹配成功的台账修改为已同步状态，后面根据比较结果再进一步确定是否已同步但有变化
                        searchData.setTbzt(TA_EXPORT_SYNC_STATUS_YES);
                        needUpdatePo = true;
                    }

                    // 将待同步状态进一步修改（对于已设置状态的）
                    if (initSyncStatus != null && searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NO)) {
                        searchData.setTbzt(initSyncStatus);
                    }

                    if ((searchData.getTaClearTime() == null && taClearTime != null ||
                            searchData.getTaClearTime() != null && taClearTime == null ||
                            searchData.getTaClearTime() != null && taClearTime != null && !searchData.getTaClearTime().equals(taClearTime))) {
                        searchData.setTaClearTime(taClearTime);
                        needUpdatePo = true;
                    }

                    id = searchData.getId();
                    LinkedHashMap<String, List<LinkedHashMap<String, Object>>> syncSubMap = new LinkedHashMap<>();
                    String newContent = null;
                    String oldContent = null;

                    try {
                        syncSubMap = JSON.unmarshal(searchData.getContent(), LinkedHashMap.class);
                        newContent = JSON.marshalCompact(taSubDisplayMap);
                        oldContent = JSON.marshalCompact(syncSubMap);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (!newContent.equals(oldContent)) {
                        if (log.isDebugEnabled()) {
                            log.debug("TA其他台账接口内容变化, unique={}, new={}, old={}", searchDataKey, newContent, oldContent);
                        }
                        try {
                            searchData.setContent(JSON.marshalCompact(taSubDisplayMap));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        if (searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES)) {
                            searchData.setTbzt(TA_EXPORT_SYNC_STATUS_YES_CHANGE);
                        }
                        searchData.setScsj(timeNow);
                        searchData.setTaClearTime(taClearTime);
                        updatePoList.add(searchData);

                        reGenFlag = 1;
                    } else if (needUpdatePo) {
                        onlyUpdatePoList.add(searchData);
                        reGenFlag = 3;
                    } else {
                        reGenFlag = 2;
                    }
            }

            if (reGenFlag == 2) {
                continue;
            } else if (reGenFlag == 0) {
                TaOtherRecord po = new TaOtherRecord();
                po.setMbsscd(tempMenu);
                po.setMbmc(tempId);
                po.setTbfs(TA_FILED_SYNC_TYPE_INTERFACE);
                po.setYwrq(bizDate);
                try {
                    po.setContent(JSON.marshalCompact(taSubDisplayMap));
                } catch (Exception e) {
                    e.printStackTrace();
                }
                po.setScsj(timeNow);
                // 若已设置状态，则不新增为待同步状态
                if (initSyncStatus != null) {
                    po.setTbzt(initSyncStatus);
                } else {
                    po.setTbzt(TA_EXPORT_SYNC_STATUS_NO);
                }
                po.setUniqueKey(uniqueVal);
                po.setTaClearTime(taClearTime);
                insertPoList.add(po);
            }

            if (reGenFlag != 3) {
                List<TaOtherRecordContentInterface> insertInterfacePoList = new ArrayList<>();
                for (String taSubInterface : taSubSyncMap.keySet()) {
                    Map<String, List<Map<String, Object>>> mapList = new LinkedHashMap<>();
                    List<Map<String, Object>> rowList = taSubSyncMap.get(taSubInterface);
                    String sql = String.valueOf(rowList.get(0).get("$$SQL$$"));
                    Long subNo = (Long) rowList.get(0).get("$$SUBNO$$");
                    rowList.forEach(x -> x.remove("$$SQL$$"));
                    rowList.forEach(x -> x.remove("$$SUBNO$$"));
                    mapList.put(taSubInterface, rowList);

                    TaOtherRecordContentInterface subPo = new TaOtherRecordContentInterface();
                    subPo.setTempName(tempId);
                    subPo.setTaName(taInterface);
                    subPo.setTaSubName(taSubInterface);
                    subPo.setTaSubNo(subNo);

                    try {
                        subPo.setContent(StringUtils.isEmpty(mapList) ? null : JSON.marshalCompact(mapList));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    subPo.setSql(sql);
                    subPo.setCreateTime(timeNow);
                    subPo.setTpifQtlxtzId(id);
                    insertInterfacePoList.add(subPo);
                }
                insertInterfaceMap.put(uniqueVal, insertInterfacePoList);
            }

            if (firstGeneration && insertPoList.size() >= GENERATE_BATCH_SIZE) {
                int mainCount = insertPoList.size();
                int interfaceCount = flushInterfaceInsertBatch(tempId, ++firstGenerationBatchNo, insertPoList, insertInterfaceMap);
                firstGenerationMainCount += mainCount;
                firstGenerationInterfaceCount += interfaceCount;
            }
        }

        if (firstGeneration) {
            if (!insertPoList.isEmpty()) {
                int mainCount = insertPoList.size();
                int interfaceCount = flushInterfaceInsertBatch(tempId, ++firstGenerationBatchNo, insertPoList, insertInterfaceMap);
                firstGenerationMainCount += mainCount;
                firstGenerationInterfaceCount += interfaceCount;
            }
            log.info("TA其他台账耗时-接口首次生成分批保存结束, tempId={}, costMs={}, batchCount={}, insertCount={}, insertInterfaceCount={}",
                    tempId, costMs(totalStart), firstGenerationBatchNo, firstGenerationMainCount, firstGenerationInterfaceCount);
            return;
        }


        List<TaOtherRecord> statusHistorySearchDataList = new ArrayList<>();
        for (TaOtherRecord searchData : searchDataList) {
            if (!matchedHistoryIds.contains(searchData.getId())) {
                statusHistorySearchDataList.add(searchData);
            }
        }
        log.info("TA其他台账耗时-接口保存匹配完成, tempId={}, dataKeyCount={}, historyCount={}, matchedCount={}, historyRemainCount={}, costMs={}",
                tempId, safeSize(dataMap), safeSize(searchDataList), safeSize(matchedHistoryIds), safeSize(statusHistorySearchDataList), costMs(matchStart));

        /**
         * 处理statusHistorySearchDataList中剩余的台账
         * 待同步-更新为历史未同步数据
         * 已同步/已同步但有新变化-更新为历史已同步数据
         */
        if (!StringUtils.isEmpty(statusHistorySearchDataList)) {
            for (int i=0; i<statusHistorySearchDataList.size(); i+=200) {
                List<TaOtherRecord> statusNoSearchDataListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,statusHistorySearchDataList.size()); j++) {
                    TaOtherRecord taOtherRecordTemp = statusHistorySearchDataList.get(j);
                    if (taOtherRecordTemp.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NO)) {
                        taOtherRecordTemp.setTbzt(TA_EXPORT_SYNC_STATUS_NO_HISTORY_RECORD);
                        statusNoSearchDataListSub.add(taOtherRecordTemp);
                    } else if (taOtherRecordTemp.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES) || taOtherRecordTemp.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES_CHANGE)) {
                        taOtherRecordTemp.setTbzt(TA_EXPORT_SYNC_STATUS_YES_HISTORY_RECORD);
                        statusNoSearchDataListSub.add(taOtherRecordTemp);
                    }
                }
                taOtherRecordService.updateBatch(statusNoSearchDataListSub);
            }
        }


        if (!StringUtils.isEmpty(updatePoList)) {
            for (int i=0; i<updatePoList.size(); i+=200) {
                List<TaOtherRecord> updatePoListSub = new ArrayList<>();
                TaOtherRecordContentInterfaceDto deleteInterfaceDto = new TaOtherRecordContentInterfaceDto();
                List<Long> mainIds = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,updatePoList.size()); j++) {
                    updatePoListSub.add(updatePoList.get(j));
                    mainIds.add(updatePoList.get(j).getId());
                }
                taOtherRecordService.updateBatch(updatePoListSub);
                deleteInterfaceDto.setTpifQtlxtzIds(mainIds);
                taOtherRecordContentInterfaceService.deleteMapper(deleteInterfaceDto);
            }
        }

        if (!StringUtils.isEmpty(onlyUpdatePoList)) {
            for (int i=0; i<onlyUpdatePoList.size(); i+=200) {
                List<TaOtherRecord> onlyUpdatePoListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,onlyUpdatePoList.size()); j++) {
                    onlyUpdatePoListSub.add(onlyUpdatePoList.get(j));
                }
                taOtherRecordService.updateBatch(onlyUpdatePoListSub);
            }
        }

        if (!StringUtils.isEmpty(insertPoList)) {
            for (int i=0; i<insertPoList.size(); i+=200) {
                List<TaOtherRecord> insertPoListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,insertPoList.size()); j++) {
                    insertPoListSub.add(insertPoList.get(j));
                }
                taOtherRecordService.addBatch(insertPoListSub);
            }
        }

        Map<String, TaOtherRecord> insertPoByUniqueKey = new HashMap<>();
        for (TaOtherRecord insertPo : insertPoList) {
            insertPoByUniqueKey.put(insertPo.getUniqueKey(), insertPo);
        }

        List<TaOtherRecordContentInterface> insertInterfacePoList = new ArrayList<>();
        for (String ukey : insertInterfaceMap.keySet()) {
            List<TaOtherRecordContentInterface> insertInterfacePoListSub = insertInterfaceMap.get(ukey);
            if (insertInterfacePoListSub.get(0).getTpifQtlxtzId() != null) {
                insertInterfacePoList.addAll(insertInterfacePoListSub);
                continue;
            }
            TaOtherRecord insertPo = insertPoByUniqueKey.get(ukey);
            if (insertPo != null) {
                for (TaOtherRecordContentInterface insertInterfacePoSub : insertInterfacePoListSub) {
                    insertInterfacePoSub.setTpifQtlxtzId(insertPo.getId());
                }
                insertInterfacePoList.addAll(insertInterfacePoListSub);
            }
        }

        if (!StringUtils.isEmpty(insertInterfacePoList)) {
            for (int i=0; i<insertInterfacePoList.size(); i+=200) {
                List<TaOtherRecordContentInterface> insertInterfacePoListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,insertInterfacePoList.size()); j++) {
                    insertInterfacePoListSub.add(insertInterfacePoList.get(j));
                }
                taOtherRecordContentInterfaceService.addBatch(insertInterfacePoListSub);
            }
        }
        log.info("TA其他台账耗时-接口保存结束, tempId={}, costMs={}, updateCount={}, onlyUpdateCount={}, insertCount={}, insertInterfaceCount={}, historyRemainCount={}",
                tempId, costMs(totalStart), safeSize(updatePoList), safeSize(onlyUpdatePoList), safeSize(insertPoList),
                safeSize(insertInterfacePoList), safeSize(statusHistorySearchDataList));
    }

    /**
     * TA其他台账生成-EXCEL和接口
     */
    private String execOtherDataExcelAndInterface(Long tempId,
                                                  Date bizDate,
                                                  Long syncType,
                                                  List<Long> clearTime) {

        if (syncType != null && !syncType.equals(TA_FILED_SYNC_TYPE_INTERFACE_EXCEL)) {
            return null;
        }

        log.info("TA其他台账生成-execOtherDataExcelAndInterface入参，tempId={},bizDate={},syncType={},clearTime={}",
                tempId, bizDate.toString(), syncType, clearTime==null?"-":clearTime.toString());

        // 同时获取EXCEL和接口的模板配置
        Map<String, Map<Long, Map<Long, TaExportTempAllConfig>>> excelTempMap = formatExcelExportConfig(tempId, TA_EXPORT_TEMP_TYPE_OTHER);
        Map<Long, Map<String, Map<Long, TaExportTempAllConfig>>> interfaceTempMap = formatInterfaceExportConfig(TA_EXPORT_TEMP_TYPE_OTHER, null, tempId);
        if (StringUtils.isEmpty(excelTempMap) || StringUtils.isEmpty(interfaceTempMap)) {
            return null;
        }

        // 目前一个模板应该只有一个EXCEL/一个TA接口，暂时不考虑多的情况
        if (excelTempMap.size() > 1) {
            log.error("同一模板有多个EXCEL文件配置! temp_name={}", tempId);
            return "同一模板有多个EXCEL文件配置! ";
        }
        if (interfaceTempMap.size() > 1) {
            log.error("同一模板有多个TA接口配置! temp_name={}", tempId);
            return "同一模板有多个TA接口配置! ";
        }


        // 一、先处理EXCEL
        // 根据EXCEL文件名-EXCELsheet页-SQL块 三级处理
        String excelName = null;
        for (String excelTempKey : excelTempMap.keySet()) {
            excelName = excelTempKey;
            break;
        }
        // 菜单ID接口和excel一样，只定义一个即可
        Long tempMenu = null;
        Map<Long, Map<Long, TaExportTempAllConfig>> sheetMapExcel = excelTempMap.get(excelName);
        Map<String, String> excelNameMapping = new HashMap<>();
        // 唯一主键-sheet名称-数据集
        Map<String, Map<String, List<Map<String,Object>>>> dataMapExcel = new LinkedHashMap<>();
        Map<String, List<Map<String,Object>>> usedFiledsExcel = new LinkedHashMap<>();
        Set<String> displayOnlyFiledsExcel = new HashSet<>();

        for (Long sheetNoExcel : sheetMapExcel.keySet()) {
            Map<Long, TaExportTempAllConfig> sqlMapExcel = sheetMapExcel.get(sheetNoExcel);
            String sqlExcel = "";
            String sheetNameExcel = null;
            Set<String> uniqueKeysExcel = new LinkedHashSet<>();
            for (Long sqlIdxExcel : sqlMapExcel.keySet()) {
                // 获取模板配置，接口和excel的TaExportTempAllConfig是一样的
                TaExportTempAllConfig confExcel = sqlMapExcel.get(sqlIdxExcel);
                sheetNameExcel = confExcel.getExsheetmc();
                tempMenu = confExcel.getMbsscd();
                // 获取模板配置对应的模板字段配置
                TaExportFieldConfigDto fieldConfigDtoExcel = new TaExportFieldConfigDto();
                fieldConfigDtoExcel.setMbpz(confExcel.getId());
                fieldConfigDtoExcel.setZdtbfs(TA_FILED_SYNC_TYPE_INTERFACE_EXCEL);
                List<TaExportFieldConfig> fieldConfigListExcel = taExportFieldConfigService.list(fieldConfigDtoExcel);
                if (StringUtils.isEmpty(fieldConfigListExcel)) {
                    log.error("TA参数电子化EXCEL导出模板未配置对应字段，模板配置id={}", confExcel.getId());
                    return "EXCEL导出模板未配置对应字段! ";
                }

                // 判断启用条件是否满足
                if (!StringUtils.isEmpty(confExcel.getQytj())) {
                    Long cntExcel = selectLongByApiStyle(decodeOtherSql(confExcel.getQytj(), bizDate, clearTime));
                    if (cntExcel < 1L) {
                        continue;
                    }
                }

                String sqlCurExcel = null;
                List<String> tmpListExcel = new ArrayList<>();
                for (TaExportFieldConfig fieldConfigExcel : fieldConfigListExcel) {
                    if (StringUtils.isEmpty(fieldConfigExcel.getTaxtzdm())) {
                        continue;
                    }
                    if (sqlCurExcel == null) {
                        sqlCurExcel = " SELECT " + fieldConfigExcel.getQzbds() + " \"" + fieldConfigExcel.getTaxtzdm() + "\" ";
                    } else {
                        sqlCurExcel += ", " + fieldConfigExcel.getQzbds() + " \"" + fieldConfigExcel.getTaxtzdm() + "\" ";
                    }
                    if (fieldConfigExcel.getSfzjzd() != null && fieldConfigExcel.getSfzjzd().equals(COMMON_YES)) {
                        uniqueKeysExcel.add(fieldConfigExcel.getTaxtzdm());
                    }

                    if (!StringUtils.isEmpty(fieldConfigExcel.getExcelzdmc())) {
                        excelNameMapping.put(fieldConfigExcel.getTaxtzdm(), fieldConfigExcel.getExcelzdmc());
                    }
                    if (fieldConfigExcel.getSfgdtgta() == null || !fieldConfigExcel.getSfgdtgta().equals(TA_PROVIDE_NO)) {
                        String displayNameExcel = null;
                        if (!StringUtils.isEmpty(fieldConfigExcel.getExcelzdmc())) {
                            displayNameExcel = fieldConfigExcel.getExcelzdmc();
                        } else {
                            displayNameExcel = fieldConfigExcel.getTaxtzdm();
                        }
                        tmpListExcel.add(displayNameExcel);
                        if (fieldConfigExcel.getSfgdtgta() != null && fieldConfigExcel.getSfgdtgta().equals(TA_PROVIDE_DISPLAY_ONLY)) {
                            displayOnlyFiledsExcel.add(displayNameExcel);
                        }
                    }
                }

                // 补充空sheet表头和sheet信息
                if (!usedFiledsExcel.containsKey(sheetNameExcel)) {
                    Map<String, Object> tmpMapExcel = new LinkedHashMap<>();
                    for (String tmpExcel : tmpListExcel) {
                        tmpMapExcel.put(tmpExcel, "");
                    }
                    List<Map<String, Object>> tmpMapListExcel = new ArrayList<>();
                    tmpMapListExcel.add(tmpMapExcel);
                    usedFiledsExcel.put(sheetNameExcel, tmpMapListExcel);
                }
                // 关联主键不可为空
                if (StringUtils.isEmpty(uniqueKeysExcel)) {
                    log.error("TA参数电子化EXCEL导出模板未配置唯一主键，模板配置id={}", confExcel.getId());
                    return "EXCEL导出模板未配置唯一主键! ";
                }

                if (!StringUtils.isEmpty(sqlCurExcel) && !StringUtils.isEmpty(confExcel.getMbsqlyj())) {
                    // 处理多个SQL块的情况
                    if (!StringUtils.isEmpty(sqlExcel)) {
                        sqlExcel += " UNION ";
                    }
                    sqlCurExcel = decodeOtherSql(sqlCurExcel + confExcel.getMbsqlyj(), bizDate, clearTime) + " ";
                    sqlExcel += sqlCurExcel;
                }
            }

            // 执行SQL语句
            if (!StringUtils.isEmpty(sqlExcel)) {
                try {
                    long sqlStart = System.currentTimeMillis();
                    log.info("TA其他台账耗时-接口EXCEL-EXCEL SQL执行开始, tempId={}, excelName={}, sheetNo={}, sheetName={}, sqlBlockCount={}, sqlLength={}",
                            tempId, excelName, sheetNoExcel, sheetNameExcel, sqlMapExcel.size(), sqlExcel.length());
                    logDebugSql("TA其他台账耗时-接口EXCEL-EXCEL SQL内容", tempId, sqlExcel);
                    List<LinkedHashMap<String,Object>> mapListExcel = selectArrayAscByApiStyle(sqlExcel);
                    long sqlCost = costMs(sqlStart);
                    long processStart = System.currentTimeMillis();
                    // 执行结果处理
                    for (Map<String, Object> mapExcel : mapListExcel) {
                        Map<String, Object> tmpMapExcel = new LinkedHashMap<>();
                        for (String keyExcel : mapExcel.keySet()) {
                            Object tmpValExcel = mapExcel.get(keyExcel);
                            String tmpKeyExcel = keyExcel;
                            if (excelNameMapping.containsKey(tmpKeyExcel)) {
                                tmpKeyExcel = excelNameMapping.get(tmpKeyExcel);
                            }
                            if (tmpValExcel == null) {
                                tmpValExcel = "";
                            }
                            tmpMapExcel.put(tmpKeyExcel, tmpValExcel);
                        }
                        tmpMapExcel.put("$$SQL$$", sqlExcel);
                        tmpMapExcel.put("$$SHEETNO$$", sheetNoExcel);
                        if (tmpMapExcel.containsKey("TA批次")) {
                            tmpMapExcel.put("$$TAPCS$$", (String) tmpMapExcel.get("TA批次"));
                        }

                        /**
                         * 设置主键
                         * 由于每次生成数据都需要和已有的数据进行对比，但每个模板可用唯一标识的字段不一致
                         * 所以每个新的导出方案都需要设置主键，根据主键进行匹配
                         */
                        String uniqueValExcel = null;
                        for (String uniqueKeyExcel : uniqueKeysExcel) {
                            String uniqueValSubExcel = tmpMapExcel.get(uniqueKeyExcel) == null ? null : tmpMapExcel.get(uniqueKeyExcel).toString();
                            if (uniqueValSubExcel == null) {
                                log.error("TA参数电子化EXCEL导出数据中主键字段为空，模板ID={}, excel_name={}, excel_sheet={}, sql={}, result={}", tempId, excelName, sheetNoExcel, sqlExcel, mapListExcel);
                                return "TA参数电子化EXCEL导出数据中主键字段为空! ";
                            }
                            uniqueValExcel = uniqueValExcel == null ? uniqueValSubExcel : uniqueValExcel + "-" + uniqueValSubExcel;
                        }

                        if (dataMapExcel.containsKey(uniqueValExcel)) {
                            Map<String, List<Map<String,Object>>> sheetDataMapExcel = dataMapExcel.get(uniqueValExcel);
                            if (sheetDataMapExcel.containsKey(sheetNameExcel)) {
                                sheetDataMapExcel.get(sheetNameExcel).add(tmpMapExcel);
                            } else {
                                List<Map<String, Object>> rowMapListExcel = new ArrayList<>();
                                rowMapListExcel.add(tmpMapExcel);
                                sheetDataMapExcel.put(sheetNameExcel, rowMapListExcel);
                            }
                        } else {
                            List<Map<String, Object>> rowMapListExcel = new ArrayList<>();
                            rowMapListExcel.add(tmpMapExcel);
                            Map<String, List<Map<String,Object>>> sheetDataMapExcel = new LinkedHashMap<>();
                            sheetDataMapExcel.put(sheetNameExcel, rowMapListExcel);
                            dataMapExcel.put(uniqueValExcel, sheetDataMapExcel);
                        }
                    }
                    log.info("TA其他台账耗时-接口EXCEL-EXCEL SQL执行处理完成, tempId={}, excelName={}, sheetNo={}, sheetName={}, sqlCostMs={}, rowCount={}, processCostMs={}, dataKeyCount={}",
                            tempId, excelName, sheetNoExcel, sheetNameExcel, sqlCost, safeSize(mapListExcel), costMs(processStart), dataMapExcel.size());
                } catch (Exception e) {
                    e.printStackTrace();
                    log.error("TA其他台账EXCEL导出SQL执行异常，err={}, sql={}, 模板={}", e.getMessage(), sqlExcel, tempId+"-"+sheetNameExcel);
                    throw new RuntimeException("TA其他台账EXCEL导出SQL执行异常!");
                }
            }
        }


        // 二、再处理接口
        // 根据TA子接口名-TA子接口-SQL块 三级处理
        String taInterface = null;
        Map<String, Map<Long, TaExportTempAllConfig>> taSubMapInter = interfaceTempMap.get(tempId);
        // 唯一主键-子模板名称-数据集
        Map<String, Map<String, List<Map<String,Object>>>> dataMapInter = new LinkedHashMap<>();
        Set<String> uselessKeyInter = new HashSet<>();
        Map<String, String> fieldExchangeMapInter = new HashMap<>();
        Set<String> displayOnlyFiledsInter = new HashSet<>();

        for (String taSubInterface : taSubMapInter.keySet()) {
            Map<Long, TaExportTempAllConfig> sqlMapInter = taSubMapInter.get(taSubInterface);
            Long taSubNoInter = null;
            String sqlInter = "";
            Set<String> uniqueKeysInter = new LinkedHashSet<>();
            for (Long sqlIdxInter : sqlMapInter.keySet()) {
                // 获取模板配置
                TaExportTempAllConfig confInter = sqlMapInter.get(sqlIdxInter);
                taInterface = confInter.getTambjkpzxx();
                taSubNoInter = confInter.getExsheetsh();
                fieldExchangeMapInter.put(confInter.getTazmbjkmc(), StringUtils.isEmpty(confInter.getZmbmc()) ? confInter.getMbmc() : confInter.getZmbmc());
                // 获取模板配置对应的模板字段配置
                TaExportFieldConfigDto fieldConfigDtoInter = new TaExportFieldConfigDto();
                fieldConfigDtoInter.setMbpz(confInter.getId());
                fieldConfigDtoInter.setZdtbfs(TA_FILED_SYNC_TYPE_INTERFACE_EXCEL);
                List<TaExportFieldConfig> fieldConfigListInter = taExportFieldConfigService.list(fieldConfigDtoInter);
                if (StringUtils.isEmpty(fieldConfigListInter)) {
                    log.error("TA参数电子化接口导出模板未配置对应字段，模板配置id={}", confInter.getId());
                    return "接口导出模板未配置对应字段! ";
                }

                // 判断启用条件是否满足
                if (!StringUtils.isEmpty(confInter.getQytj())) {
                    Long cntInter = selectLongByApiStyle(decodeOtherSql(confInter.getQytj(), bizDate, clearTime));
                    if (cntInter < 1L) {
                        continue;
                    }
                }

                String sqlCurInter = null;
                for (TaExportFieldConfig fieldConfigInter : fieldConfigListInter) {
                    String fieldNameInter = fieldConfigInter.getTaxtjkzdm();
                    if (StringUtils.isEmpty(fieldNameInter)) {
                        continue;
                    }
                    String displayNameInter = StringUtils.isEmpty(fieldConfigInter.getTaxtzdm()) ? fieldNameInter : fieldConfigInter.getTaxtzdm();
                    fieldExchangeMapInter.put(fieldNameInter, displayNameInter);
                    if (sqlCurInter == null) {
                        sqlCurInter = " SELECT " + fieldConfigInter.getQzbds() + " \"" + fieldNameInter + "\" ";
                    } else {
                        sqlCurInter += ", " + fieldConfigInter.getQzbds() + " \"" + fieldNameInter + "\" ";
                    }
                    if (fieldConfigInter.getSfzjzd() != null && fieldConfigInter.getSfzjzd().equals(COMMON_YES)) {
                        uniqueKeysInter.add(fieldNameInter);
                    }
                    if (fieldConfigInter.getSfgdtgta() != null && fieldConfigInter.getSfgdtgta().equals(TA_PROVIDE_NO)) {
                        uselessKeyInter.add(fieldNameInter);
                    }
                    if (fieldConfigInter.getSfgdtgta() != null && fieldConfigInter.getSfgdtgta().equals(TA_PROVIDE_DISPLAY_ONLY)) {
                        displayOnlyFiledsInter.add(fieldNameInter);
                    }
                }

                // 关联主键不可为空
                if (StringUtils.isEmpty(uniqueKeysInter)) {
                    log.error("TA参数电子化接口导出模板未配置唯一主键，模板配置id={}", confInter.getId());
                    return "接口导出模板未配置唯一主键! ";
                }
                if (!StringUtils.isEmpty(sqlCurInter) && !StringUtils.isEmpty(confInter.getMbsqlyj())) {
                    // 处理多个SQL块的情况
                    if (!StringUtils.isEmpty(sqlInter)) {
                        sqlInter += " UNION ";
                    }
                    sqlCurInter = decodeOtherSql(sqlCurInter + confInter.getMbsqlyj(), bizDate, clearTime) + " ";
                    sqlInter += sqlCurInter;
                }
            }

            // 执行SQL语句
            if (!StringUtils.isEmpty(sqlInter)) {
                try {
                    long sqlStart = System.currentTimeMillis();
                    log.info("TA其他台账耗时-接口EXCEL-接口 SQL执行开始, tempId={}, taInterface={}, taSubInterface={}, sqlBlockCount={}, sqlLength={}",
                            tempId, taInterface, taSubInterface, sqlMapInter.size(), sqlInter.length());
                    logDebugSql("TA其他台账耗时-接口EXCEL-接口 SQL内容", tempId, sqlInter);
                    List<LinkedHashMap<String,Object>> mapListInter = selectArrayAscByApiStyle(sqlInter);
                    long sqlCost = costMs(sqlStart);
                    // 对于销售商需要特殊处理
                    if (tempId.equals(43L)) {
                        expelTaExistBroker(mapListInter, fieldExchangeMapInter);
                    }

                    long processStart = System.currentTimeMillis();
                    // 执行结果处理
                    for (Map<String, Object> mapInter : mapListInter) {
                        mapInter.put("$$SQL$$", sqlInter);
                        mapInter.put("$$SUBNO$$", taSubNoInter);
                        if (mapInter.containsKey("TA批次")) {
                            mapInter.put("$$TAPCS$$", (String) mapInter.get("TA批次"));
                        }

                        String uniqueValInter = null;
                        for (String uniqueKeyInter : uniqueKeysInter) {
                            String uniqueValSubInter = mapInter.get(uniqueKeyInter) == null ? null : mapInter.get(uniqueKeyInter).toString();
                            if (uniqueValSubInter == null) {
                                log.error("TA参数电子化接口导出数据中主键字段为空，模板ID={}, TA模板={}, TA子模板={}, sql={}, result={}", tempId, taInterface, taSubInterface, sqlInter, mapListInter);
                                return "TA参数电子化接口导出数据中主键字段为空! ";
                            }
                            uniqueValInter = uniqueValInter == null ? uniqueValSubInter : uniqueValInter + "-" + uniqueValSubInter;
                        }

                        if (dataMapInter.containsKey(uniqueValInter)) {
                            Map<String, List<Map<String,Object>>> taSubDataMapInter = dataMapInter.get(uniqueValInter);
                            if (taSubDataMapInter.containsKey(taSubInterface)) {
                                taSubDataMapInter.get(taSubInterface).add(mapInter);
                            } else {
                                List<Map<String, Object>> rowMapListInter = new ArrayList<>();
                                rowMapListInter.add(mapInter);
                                taSubDataMapInter.put(taSubInterface, rowMapListInter);
                            }
                        } else {
                            List<Map<String, Object>> rowMapListInter = new ArrayList<>();
                            rowMapListInter.add(mapInter);
                            Map<String, List<Map<String,Object>>> taSubDataMapInter = new LinkedHashMap<>();
                            taSubDataMapInter.put(taSubInterface, rowMapListInter);
                            dataMapInter.put(uniqueValInter, taSubDataMapInter);
                        }
                    }
                    log.info("TA其他台账耗时-接口EXCEL-接口 SQL执行处理完成, tempId={}, taInterface={}, taSubInterface={}, sqlCostMs={}, rowCount={}, processCostMs={}, dataKeyCount={}",
                            tempId, taInterface, taSubInterface, sqlCost, safeSize(mapListInter), costMs(processStart), dataMapInter.size());
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                    log.error("TA其他台账接口导出SQL执行异常，err={}, sql={}, 模板={}", e.getMessage(), sqlInter, tempId+"-"+taSubInterface);
                    throw new RuntimeException("TA其他台账接口导出SQL执行异常!");
                }
            }
        }

        /**
         * 保存台账-EXCEL和接口
         */
        saveOtherDataExcelAndInterface(
                tempId,
                bizDate,
                tempMenu,
                dataMapExcel,
                excelName,
                usedFiledsExcel,
                displayOnlyFiledsExcel,
                dataMapInter,
                taInterface,
                uselessKeyInter,
                fieldExchangeMapInter,
                displayOnlyFiledsInter
        );
        return null;
    }

    /**
     * 保存台账-EXCEL和接口
     * 执行结果为空也进入，因为不删除数据，会有历史数据的判断
     */
    private void saveOtherDataExcelAndInterface(Long tempId,
                                                Date bizDate,
                                                Long tempMenu,
                                                Map<String, Map<String, List<Map<String,Object>>>> dataMapExcel,
                                                String excelName,
                                                Map<String, List<Map<String, Object>>> usedFiledsExcel,
                                                Set<String> displayOnlyFiledsExcel,
                                                Map<String, Map<String, List<Map<String,Object>>>> dataMapInter,
                                                String taInterface,
                                                Set<String> uselessKeyInter,
                                                Map<String, String> fieldExchangeMapInter,
                                                Set<String> displayOnlyFiledsInter) {
        long totalStart = System.currentTimeMillis();
        log.info("TA其他台账耗时-接口EXCEL保存开始, tempId={}, bizDate={}, tempMenu={}, dataMapExcelCount={}, excelName={}, usedSheetCount={}, dataMapInterCount={}, taInterface={}",
                tempId, formatDateForLog(bizDate), tempMenu, safeSize(dataMapExcel), excelName, safeSize(usedFiledsExcel),
                safeSize(dataMapInter), taInterface);

        Date timeNow = new Date();

        // 查询当日该模板该同步方式存在的台账
        TaOtherRecordDto searchDto = new TaOtherRecordDto();
        searchDto.setMbmc(tempId);
        searchDto.setYwrq(bizDate);
        searchDto.setTbfs(TA_FILED_SYNC_TYPE_INTERFACE_EXCEL);
        long searchStart = System.currentTimeMillis();
        List<TaOtherRecord> searchDataList = taOtherRecordService.list(searchDto, true);
        boolean firstGeneration = searchDataList.isEmpty();
        int firstGenerationMainCount = 0;
        int firstGenerationInterfaceCount = 0;
        int firstGenerationExcelCount = 0;
        int firstGenerationBatchNo = 0;
        log.info("TA其他台账耗时-接口EXCEL保存查询历史完成, tempId={}, costMs={}, historyCount={}",
                tempId, costMs(searchStart), safeSize(searchDataList));

        long matchStart = System.currentTimeMillis();
        // 按 uniqueKey 建立历史索引，避免接口和 EXCEL 组合数据逐条扫描历史记录。
        Map<String, TaOtherRecord> historyByUniqueKey = new HashMap<>();
        for (TaOtherRecord searchData : searchDataList) {
            String searchDataKey = searchData.getUniqueKey() == null ? "" : searchData.getUniqueKey();
            if (!historyByUniqueKey.containsKey(searchDataKey)) {
                historyByUniqueKey.put(searchDataKey, searchData);
            }
        }
        Set<Long> matchedHistoryIds = new HashSet<>();

        // 储存后续Batch插入或更新
        List<TaOtherRecord> updatePoList = new ArrayList<>();
        List<TaOtherRecord> onlyUpdatePoList = new ArrayList<>();
        List<TaOtherRecord> insertPoList = new ArrayList<>();
        Map<String, List<TaOtherRecordContentInterface>> insertInterfaceMap = new LinkedHashMap<>();
        Map<String, List<TaOtherRecordContentExcel>> insertExcelMap = new LinkedHashMap<>();

        // 同时处理接口和excel，dataMapInter和dataMapExcel中的key是一样的，都是基金代码唯一标识
        for (String uniqueVal : dataMapInter.keySet()) {
            // 初始同步状态设置、TA批次，接口和excel一样，都在字段配置表中配置，仅定义一个即可
            // 但TA批次在字段配置表中可能接口对应字段名未配置，所以最终以excel的覆盖结果为准
            Long initSyncStatus = null;
            Long taClearTime = null;
            Map<String, List<Map<String,Object>>> taSubMapInter = dataMapInter.get(uniqueVal);
            Map<String, List<Map<String,Object>>> sheetMap = dataMapExcel.get(uniqueVal);

            // 先处理接口
            Map<String, List<Map<String,Object>>> taSubSyncMapInter = new LinkedHashMap<>();
            Map<String, List<Map<String,Object>>> taSubDisplayMapInter = new LinkedHashMap<>();
            for (String taSubInterface : taSubMapInter.keySet()) {
                List<Map<String,Object>> taSubSyncRowListInter = new ArrayList<>();
                List<Map<String,Object>> taSubDisplayRowListInter = new ArrayList<>();
                for (Map<String,Object> columnMapInter : taSubMapInter.get(taSubInterface)) {
                    Map<String,Object> columnSyncMapInter = new LinkedHashMap<>();
                    Map<String,Object> columnDisplayMapInter = new LinkedHashMap<>();
                    for (String columnNameInter : columnMapInter.keySet()) {
                        // 无需导出的字段去除
                        Object valInter = columnMapInter.get(columnNameInter);
                        if ("$$SQL$$".equals(columnNameInter)) {
                            columnSyncMapInter.put(columnNameInter, valInter);
                        }
                        else if ("$$SUBNO$$".equals(columnNameInter)) {
                            columnSyncMapInter.put(columnNameInter, valInter);
                        }
                        else if (displayOnlyFiledsInter.contains(columnNameInter)) {
                            String displayNameInter = fieldExchangeMapInter.getOrDefault(columnNameInter, columnNameInter);
                            columnDisplayMapInter.put(displayNameInter, valInter);
                        }
                        else if (uselessKeyInter.contains(columnNameInter)) {
                            if ("$tbzt$".equals(columnNameInter) && ObjectUtil.isNotNull(valInter)) {
                                String valStrInter = (String) valInter;
                                if (!StringUtils.isEmpty(valStrInter)) {
                                    initSyncStatus = Long.valueOf(valStrInter);
                                }
                            }
                        }
                        else {
                            String displayNameInter = fieldExchangeMapInter.getOrDefault(columnNameInter, columnNameInter);
                            columnDisplayMapInter.put(displayNameInter, valInter);
                            // 导出去除NULL数据，展示保留
                            if (!ObjectUtil.isNull(valInter)) {
                                columnSyncMapInter.put(columnNameInter, valInter);
                            }
                        }
                    }
                    taSubSyncRowListInter.add(columnSyncMapInter);
                    taSubDisplayRowListInter.add(columnDisplayMapInter);
                }
                taSubSyncMapInter.put(taSubInterface, taSubSyncRowListInter);
                String taSubInterfaceDisplay = fieldExchangeMapInter.getOrDefault(taSubInterface, taSubInterface);
                taSubDisplayMapInter.put(taSubInterfaceDisplay, taSubDisplayRowListInter);
            }

            // 再处理excel
            for (String usedSheet : usedFiledsExcel.keySet()) {
                // 空sheet补充sheet页和表头
                if (!sheetMap.containsKey(usedSheet)) {
                    sheetMap.put(usedSheet, usedFiledsExcel.get(usedSheet));
                }
                else {
                    for (Map<String,Object> columnMapExcel : sheetMap.get(usedSheet)) {
                        columnMapExcel.entrySet().removeIf(entry -> !"$$SQL$$".equals(entry.getKey()) && !"$$SHEETNO$$".equals(entry.getKey()) && !"$$TAPC$$".equals(entry.getKey()) &&
                                !usedFiledsExcel.get(usedSheet).get(0).containsKey(entry.getKey()));
                    }
                }
            }

            Map<String, List<Map<String,Object>>> sheetDisplayMap = new LinkedHashMap<>();
            for (String sheetName : sheetMap.keySet()) {
                List<Map<String,Object>> rowListExcel = sheetMap.get(sheetName);
                List<Map<String,Object>> rowDisplayListExcel = new ArrayList<>();
                for (Map<String,Object> columnMapExcel : rowListExcel) {
                    Map<String,Object> displayMapExcel = new LinkedHashMap<>();
                    for (String columnNameExcel : columnMapExcel.keySet()) {
                        Object valExcel = columnMapExcel.get(columnNameExcel);
                        if (!"$$SQL$$".equals(columnNameExcel) && !"$$SHEETNO$$".equals(columnNameExcel)) {
                            if ("$$TAPC$$".equals(columnNameExcel)) {
                                displayMapExcel.put("TA批次", valExcel);
                                if (taClearTime == null && ObjectUtil.isNotNull(valExcel)) {
                                    String valStrExcel = (String) valExcel;
                                    if (!StringUtils.isEmpty(valStrExcel)) {
                                        taClearTime = Long.valueOf(valStrExcel);
                                    }
                                }
                            }
                            else {
                                displayMapExcel.put(columnNameExcel, valExcel);
                            }
                        }
                    }
                    rowDisplayListExcel.add(displayMapExcel);
                }
                sheetDisplayMap.put(sheetName, rowDisplayListExcel);
            }

            /**
             * 若存在已同步的记录，比较是否有内容变化，有变化更新，没变化不变
             * 其他情况新增
             * reGenFlag: 0|新增; 1|台账主表和内容子表改改; 2|不需修改; 3|仅台账主表修改
             */
            Long id = null;
            int reGenFlag = 0;
            TaOtherRecord searchData = historyByUniqueKey.get(uniqueVal);
            if (searchData != null) {
                String searchDataKey = searchData.getUniqueKey() == null ? "" : searchData.getUniqueKey();
                matchedHistoryIds.add(searchData.getId());
                boolean needUpdatePo = false;
                    if (searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NO_HISTORY_RECORD)) {
                        // 历史未同步记录状态且匹配成功的台账修改为待同步状态
                        searchData.setTbzt(TA_EXPORT_SYNC_STATUS_NO);
                        needUpdatePo = true;
                    }
                    else if (searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES_HISTORY_RECORD)) {
                        // 历史已同步记录状态且匹配成功的台账修改为已同步状态，后面根据比较结果再进一步确定是否已同步但有变化
                        searchData.setTbzt(TA_EXPORT_SYNC_STATUS_YES);
                        needUpdatePo = true;
                    }
                    // 将待同步状态进一步修改（对于已设置状态的）
                    if (initSyncStatus != null && searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NO)) {
                        searchData.setTbzt(initSyncStatus);
                    }
                    if (searchData.getTaClearTime() == null && taClearTime != null ||
                            searchData.getTaClearTime() != null && taClearTime == null ||
                            searchData.getTaClearTime() != null && taClearTime != null && !searchData.getTaClearTime().equals(taClearTime)) {
                        searchData.setTaClearTime(taClearTime);
                        needUpdatePo = true;
                    }

                    id = searchData.getId();
                    LinkedHashMap<String, List<LinkedHashMap<String,Object>>> syncSubMap = new LinkedHashMap<>();
                    LinkedHashMap<String, List<LinkedHashMap<String,Object>>> syncSubMap2 = new LinkedHashMap<>();
                    // 同时支持接口和excel时，接口用展示内容字段，excel用展示内容2字段
                    String newContentInter = null;
                    String oldContentInter = null;
                    String newContentExcel = null;
                    String oldContentExcel = null;
                    try {
                        syncSubMap = JSON.unmarshal(searchData.getContent(), LinkedHashMap.class);
                        newContentInter = JSON.marshalCompact(taSubDisplayMapInter);
                        oldContentInter = JSON.marshalCompact(syncSubMap);
                        syncSubMap2 = JSON.unmarshal(searchData.getContent2(), LinkedHashMap.class);
                        newContentExcel = JSON.marshalCompact(sheetDisplayMap);
                        oldContentExcel = JSON.marshalCompact(syncSubMap2);
                    } catch (Exception e) {
                        e.printStackTrace();
                        log.error("TA其他台账接口和EXCEL保存台账，内容转JSON报错，err={}", e.getMessage());
                    }
                    if (!newContentInter.equals(oldContentInter) || !newContentExcel.equals(oldContentExcel)) {
                        if (log.isDebugEnabled()) {
                            log.debug("TA其他台账接口EXCEL内容变化, unique={}, newInter={}, oldInter={}, newExcel={}, oldExcel={}",
                                    searchDataKey, newContentInter, oldContentInter, newContentExcel, oldContentExcel);
                        }
                        try {
                            searchData.setContent(JSON.marshalCompact(taSubDisplayMapInter));
                            searchData.setContent2(JSON.marshalCompact(sheetDisplayMap));
                        } catch (Exception e) {
                            e.printStackTrace();
                            log.error("TA其他台账接口和EXCEL保存台账，searchData保存内容、内容2字段报错，err={}", e.getMessage());
                        }
                        if (searchData.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES)) {
                            searchData.setTbzt(TA_EXPORT_SYNC_STATUS_YES_CHANGE);
                        }
                        searchData.setScsj(timeNow);
                        searchData.setTaClearTime(taClearTime);
                        updatePoList.add(searchData);
                        reGenFlag = 1;
                    }
                    else if (needUpdatePo) {
                        onlyUpdatePoList.add(searchData);
                        reGenFlag = 3;
                    }
                    else {
                        reGenFlag = 2;
                    }
            }
            if (reGenFlag == 2) {
                continue;
            }
            else if (reGenFlag == 0) {
                TaOtherRecord po = new TaOtherRecord();
                po.setMbsscd(tempMenu);
                po.setMbmc(tempId);
                po.setTbfs(TA_FILED_SYNC_TYPE_INTERFACE_EXCEL);
                po.setYwrq(bizDate);
                try {
                    po.setContent(JSON.marshalCompact(taSubDisplayMapInter));
                    po.setContent2(JSON.marshalCompact(sheetDisplayMap));
                } catch (Exception e) {
                    e.printStackTrace();
                    log.error("TA其他台账接口和EXCEL保存台账，reGenFlag=0时保存内容、内容2字段报错，err={}", e.getMessage());
                }
                po.setScsj(timeNow);
                // 若已设置状态，则不新增为待同步状态
                if (initSyncStatus != null) {
                    po.setTbzt(initSyncStatus);
                }
                else {
                    po.setTbzt(TA_EXPORT_SYNC_STATUS_NO);
                }
                po.setUniqueKey(uniqueVal);
                po.setTaClearTime(taClearTime);
                insertPoList.add(po);
            }

            if (reGenFlag != 3) {

                // 接口内容子表
                List<TaOtherRecordContentInterface> insertInterfacePoList = new ArrayList<>();
                for (String taSubInterface : taSubSyncMapInter.keySet()) {
                    Map<String, List<Map<String, Object>>> mapList = new LinkedHashMap<>();
                    List<Map<String, Object>> rowList = taSubSyncMapInter.get(taSubInterface);
                    String sql = String.valueOf(rowList.get(0).get("$$SQL$$"));
                    Long subNo = (Long) rowList.get(0).get("$$SUBNO$$");
                    rowList.forEach(x -> x.remove( "$$SQL$$"));
                    rowList.forEach(x -> x.remove( "$$SUBNO$$"));
                    mapList.put(taSubInterface, rowList);

                    TaOtherRecordContentInterface subPo = new TaOtherRecordContentInterface();
                    subPo.setTempName(tempId);
                    subPo.setTaName(taInterface);
                    subPo.setTaSubName(taSubInterface);
                    subPo.setTaSubNo(subNo);

                    try {
                        subPo.setContent(StringUtils.isEmpty(mapList) ? null : JSON.marshalCompact(mapList));
                    } catch (Exception e) {
                        e.printStackTrace();
                        log.error("TA其他台账接口和EXCEL保存台账，reGenFlag!=3时保存接口内容子表报错，err={}", e.getMessage());
                    }
                    subPo.setSql(sql);
                    subPo.setCreateTime(timeNow);
                    subPo.setTpifQtlxtzId(id);
                    insertInterfacePoList.add(subPo);
                }
                insertInterfaceMap.put(uniqueVal, insertInterfacePoList);

                // excel内容子表
                List<TaOtherRecordContentExcel> insertExcelPoList = new ArrayList<>();
                for (String sheetName : sheetMap.keySet()) {
                    List<Map<String, Object>> rowList = sheetMap.get(sheetName);
                    String sql = String.valueOf(rowList.get(0).get("$$SQL$$"));
                    Long sheetNo = (Long) rowList.get(0).get("$$SHEETNO$$");
                    rowList.forEach(x -> x.remove( "$$SQL$$"));
                    rowList.forEach(x -> x.remove( "$$SHEETNO$$"));
                    rowList.forEach(x -> x.remove( "$$TAPC$$"));
                    for (String displayOnlyFiled : displayOnlyFiledsExcel) {
                        if ("核对结果".equals(displayOnlyFiled)) {
                            rowList.forEach(x -> {
                                x.put("核对结果_readOnly", x.get("核对结果"));
                                x.remove(displayOnlyFiled);
                            });
                        }
                        else {
                            rowList.forEach(x -> x.remove(displayOnlyFiled));
                        }
                    }

                    TaOtherRecordContentExcel subPo = new TaOtherRecordContentExcel();
                    subPo.setTempName(tempId);
                    try {
                        subPo.setContent(StringUtils.isEmpty(rowList) ? null : JSON.marshalCompact(rowList));
                    } catch (Exception e) {
                        e.printStackTrace();
                        log.error("TA其他台账接口和EXCEL保存台账，reGenFlag!=3时保存excel内容子表报错，err={}", e.getMessage());
                    }
                    subPo.setSql(sql);
                    subPo.setCreateTime(timeNow);
                    subPo.setExwjmc(excelName);
                    subPo.setExsheetmc(sheetName);
                    subPo.setExsheetsh(sheetNo);
                    subPo.setTpifQtlxtzId(id);
                    insertExcelPoList.add(subPo);
                }
                insertExcelMap.put(uniqueVal, insertExcelPoList);
            }

            if (firstGeneration && insertPoList.size() >= GENERATE_BATCH_SIZE) {
                int mainCount = insertPoList.size();
                int[] childCounts = flushMixedInsertBatch(tempId, ++firstGenerationBatchNo,
                        insertPoList, insertInterfaceMap, insertExcelMap);
                firstGenerationMainCount += mainCount;
                firstGenerationInterfaceCount += childCounts[0];
                firstGenerationExcelCount += childCounts[1];
            }
        }

        if (firstGeneration) {
            if (!insertPoList.isEmpty()) {
                int mainCount = insertPoList.size();
                int[] childCounts = flushMixedInsertBatch(tempId, ++firstGenerationBatchNo,
                        insertPoList, insertInterfaceMap, insertExcelMap);
                firstGenerationMainCount += mainCount;
                firstGenerationInterfaceCount += childCounts[0];
                firstGenerationExcelCount += childCounts[1];
            }
            log.info("TA其他台账耗时-接口EXCEL首次生成分批保存结束, tempId={}, costMs={}, batchCount={}, insertCount={}, insertInterfaceCount={}, insertExcelCount={}",
                    tempId, costMs(totalStart), firstGenerationBatchNo, firstGenerationMainCount,
                    firstGenerationInterfaceCount, firstGenerationExcelCount);
            return;
        }

        List<TaOtherRecord> statusHistorySearchDataList = new ArrayList<>();
        for (TaOtherRecord searchData : searchDataList) {
            if (!matchedHistoryIds.contains(searchData.getId())) {
                statusHistorySearchDataList.add(searchData);
            }
        }
        log.info("TA其他台账耗时-接口EXCEL保存匹配完成, tempId={}, dataKeyCount={}, historyCount={}, matchedCount={}, historyRemainCount={}, costMs={}",
                tempId, safeSize(dataMapInter), safeSize(searchDataList), safeSize(matchedHistoryIds), safeSize(statusHistorySearchDataList), costMs(matchStart));

        /**
         * 处理statusHistorySearchDataList中剩余的台账
         * 待同步-更新为历史未同步数据
         * 已同步/已同步但有新变化-更新为历史已同步数据
         */
        if (!StringUtils.isEmpty(statusHistorySearchDataList)) {
            for (int i=0; i<statusHistorySearchDataList.size(); i+=200) {
                List<TaOtherRecord> statusNoSearchDataListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,statusHistorySearchDataList.size()); j++) {
                    TaOtherRecord taOtherRecordTemp = statusHistorySearchDataList.get(j);
                    if (taOtherRecordTemp.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NO)) {
                        taOtherRecordTemp.setTbzt(TA_EXPORT_SYNC_STATUS_NO_HISTORY_RECORD);
                        statusNoSearchDataListSub.add(taOtherRecordTemp);
                    }
                    else if (taOtherRecordTemp.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES) || taOtherRecordTemp.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES_CHANGE)) {
                        taOtherRecordTemp.setTbzt(TA_EXPORT_SYNC_STATUS_YES_HISTORY_RECORD);
                        statusNoSearchDataListSub.add(taOtherRecordTemp);
                    }
                }
                taOtherRecordService.updateBatch(statusNoSearchDataListSub);
            }
        }

        if (!StringUtils.isEmpty(updatePoList)) {
            for (int i=0; i<updatePoList.size(); i+=200) {
                List<TaOtherRecord> updatePoListSub = new ArrayList<>();
                TaOtherRecordContentInterfaceDto deleteInterfaceDto = new TaOtherRecordContentInterfaceDto();
                TaOtherRecordContentExcelDto deleteExcelDto = new TaOtherRecordContentExcelDto();
                List<Long> mainIds = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,updatePoList.size()); j++) {
                    updatePoListSub.add(updatePoList.get(j));
                    mainIds.add(updatePoList.get(j).getId());
                }
                taOtherRecordService.updateBatch(updatePoListSub);
                deleteInterfaceDto.setTpifQtlxtzIds(mainIds);
                deleteExcelDto.setTpifQtlxtzIds(mainIds);
                taOtherRecordContentInterfaceService.deleteMapper(deleteInterfaceDto);
                taOtherRecordContentExcelService.deleteMapper(deleteExcelDto);
            }
        }
        if (!StringUtils.isEmpty(onlyUpdatePoList)) {
            for (int i=0; i<onlyUpdatePoList.size(); i+=200) {
                List<TaOtherRecord> onlyUpdatePoListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,onlyUpdatePoList.size()); j++) {
                    onlyUpdatePoListSub.add(onlyUpdatePoList.get(j));
                }
                taOtherRecordService.updateBatch(onlyUpdatePoListSub);
            }
        }

        if (!StringUtils.isEmpty(insertPoList)) {
            for (int i=0; i<insertPoList.size(); i+=200) {
                List<TaOtherRecord> insertPoListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,insertPoList.size()); j++) {
                    insertPoListSub.add(insertPoList.get(j));
                }
                taOtherRecordService.addBatch(insertPoListSub);
            }
        }

        Map<String, TaOtherRecord> insertPoByUniqueKey = new HashMap<>();
        for (TaOtherRecord insertPo : insertPoList) {
            insertPoByUniqueKey.put(insertPo.getUniqueKey(), insertPo);
        }

        List<TaOtherRecordContentInterface> insertInterfacePoList = new ArrayList<>();
        for (String ukey : insertInterfaceMap.keySet()) {
            List<TaOtherRecordContentInterface> insertInterfacePoListSub = insertInterfaceMap.get(ukey);
            if (insertInterfacePoListSub.get(0).getTpifQtlxtzId() != null) {
                insertInterfacePoList.addAll(insertInterfacePoListSub);
                continue;
            }
            TaOtherRecord insertPo = insertPoByUniqueKey.get(ukey);
            if (insertPo != null) {
                for (TaOtherRecordContentInterface insertInterfacePoSub : insertInterfacePoListSub) {
                    insertInterfacePoSub.setTpifQtlxtzId(insertPo.getId());
                }
                insertInterfacePoList.addAll(insertInterfacePoListSub);
            }
        }

        List<TaOtherRecordContentExcel> insertExcelPoList = new ArrayList<>();
        for (String ukey : insertExcelMap.keySet()) {
            List<TaOtherRecordContentExcel> insertExcelPoListSub = insertExcelMap.get(ukey);
            if (insertExcelPoListSub.get(0).getTpifQtlxtzId() != null) {
                insertExcelPoList.addAll(insertExcelPoListSub);
                continue;
            }
            TaOtherRecord insertPo = insertPoByUniqueKey.get(ukey);
            if (insertPo != null) {
                for (TaOtherRecordContentExcel insertExcelPoSub : insertExcelPoListSub) {
                    insertExcelPoSub.setTpifQtlxtzId(insertPo.getId());
                }
                insertExcelPoList.addAll(insertExcelPoListSub);
            }
        }

        if (!StringUtils.isEmpty(insertInterfacePoList)) {
            for (int i=0; i<insertInterfacePoList.size(); i+=200) {
                List<TaOtherRecordContentInterface> insertInterfacePoListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,insertInterfacePoList.size()); j++) {
                    insertInterfacePoListSub.add(insertInterfacePoList.get(j));
                }
                taOtherRecordContentInterfaceService.addBatch(insertInterfacePoListSub);
            }
        }

        if (!StringUtils.isEmpty(insertExcelPoList)) {
            for (int i=0; i<insertExcelPoList.size(); i+=200) {
                List<TaOtherRecordContentExcel> insertExcelPoListSub = new ArrayList<>();
                for (int j=i; j<Math.min(i+200,insertExcelPoList.size()); j++) {
                    insertExcelPoListSub.add(insertExcelPoList.get(j));
                }
                taOtherRecordContentExcelService.addBatch(insertExcelPoListSub);
            }
        }
        log.info("TA其他台账耗时-接口EXCEL保存结束, tempId={}, costMs={}, updateCount={}, onlyUpdateCount={}, insertCount={}, insertInterfaceCount={}, insertExcelCount={}, historyRemainCount={}",
                tempId, costMs(totalStart), safeSize(updatePoList), safeSize(onlyUpdatePoList), safeSize(insertPoList),
                safeSize(insertInterfacePoList), safeSize(insertExcelPoList), safeSize(statusHistorySearchDataList));
    }

    private int flushExcelInsertBatch(Long tempId,
                                      int batchNo,
                                      List<TaOtherRecord> mainRecords,
                                      Map<String, List<TaOtherRecordContentExcel>> excelContentByUniqueKey) {
        if (mainRecords.isEmpty()) {
            return 0;
        }

        long start = System.currentTimeMillis();
        long operationStart = System.currentTimeMillis();
        taOtherRecordService.addBatch(mainRecords);
        long mainInsertMs = costMs(operationStart);

        long prepareStart = System.currentTimeMillis();
        Map<String, TaOtherRecord> mainByUniqueKey = indexMainRecords(mainRecords);
        List<TaOtherRecordContentExcel> excelContents = new ArrayList<>();
        for (Map.Entry<String, List<TaOtherRecordContentExcel>> entry : excelContentByUniqueKey.entrySet()) {
            TaOtherRecord mainRecord = mainByUniqueKey.get(entry.getKey());
            if (mainRecord == null) {
                continue;
            }
            for (TaOtherRecordContentExcel excelContent : entry.getValue()) {
                excelContent.setTpifQtlxtzId(mainRecord.getId());
                excelContents.add(excelContent);
            }
        }
        long prepareMs = costMs(prepareStart);

        operationStart = System.currentTimeMillis();
        saveExcelContents(excelContents);
        long excelInsertMs = costMs(operationStart);
        int mainCount = mainRecords.size();
        int excelCount = excelContents.size();
        mainRecords.clear();
        excelContentByUniqueKey.clear();
        logFirstGenerationBatch("EXCEL", tempId, batchNo, mainCount, 0, excelCount,
                mainInsertMs, 0, excelInsertMs, prepareMs, costMs(start));
        return excelCount;
    }

    private int flushInterfaceInsertBatch(Long tempId,
                                          int batchNo,
                                          List<TaOtherRecord> mainRecords,
                                          Map<String, List<TaOtherRecordContentInterface>> interfaceContentByUniqueKey) {
        if (mainRecords.isEmpty()) {
            return 0;
        }

        long start = System.currentTimeMillis();
        long operationStart = System.currentTimeMillis();
        taOtherRecordService.addBatch(mainRecords);
        long mainInsertMs = costMs(operationStart);

        long prepareStart = System.currentTimeMillis();
        Map<String, TaOtherRecord> mainByUniqueKey = indexMainRecords(mainRecords);
        List<TaOtherRecordContentInterface> interfaceContents = new ArrayList<>();
        for (Map.Entry<String, List<TaOtherRecordContentInterface>> entry : interfaceContentByUniqueKey.entrySet()) {
            TaOtherRecord mainRecord = mainByUniqueKey.get(entry.getKey());
            if (mainRecord == null) {
                continue;
            }
            for (TaOtherRecordContentInterface interfaceContent : entry.getValue()) {
                interfaceContent.setTpifQtlxtzId(mainRecord.getId());
                interfaceContents.add(interfaceContent);
            }
        }
        long prepareMs = costMs(prepareStart);

        operationStart = System.currentTimeMillis();
        saveInterfaceContents(interfaceContents);
        long interfaceInsertMs = costMs(operationStart);
        int mainCount = mainRecords.size();
        int interfaceCount = interfaceContents.size();
        mainRecords.clear();
        interfaceContentByUniqueKey.clear();
        logFirstGenerationBatch("接口", tempId, batchNo, mainCount, interfaceCount, 0,
                mainInsertMs, interfaceInsertMs, 0, prepareMs, costMs(start));
        return interfaceCount;
    }

    private int[] flushMixedInsertBatch(Long tempId,
                                        int batchNo,
                                        List<TaOtherRecord> mainRecords,
                                        Map<String, List<TaOtherRecordContentInterface>> interfaceContentByUniqueKey,
                                        Map<String, List<TaOtherRecordContentExcel>> excelContentByUniqueKey) {
        if (mainRecords.isEmpty()) {
            return new int[]{0, 0};
        }

        long start = System.currentTimeMillis();
        long operationStart = System.currentTimeMillis();
        taOtherRecordService.addBatch(mainRecords);
        long mainInsertMs = costMs(operationStart);

        long prepareStart = System.currentTimeMillis();
        Map<String, TaOtherRecord> mainByUniqueKey = indexMainRecords(mainRecords);
        List<TaOtherRecordContentInterface> interfaceContents = new ArrayList<>();
        for (Map.Entry<String, List<TaOtherRecordContentInterface>> entry : interfaceContentByUniqueKey.entrySet()) {
            TaOtherRecord mainRecord = mainByUniqueKey.get(entry.getKey());
            if (mainRecord == null) {
                continue;
            }
            for (TaOtherRecordContentInterface interfaceContent : entry.getValue()) {
                interfaceContent.setTpifQtlxtzId(mainRecord.getId());
                interfaceContents.add(interfaceContent);
            }
        }

        List<TaOtherRecordContentExcel> excelContents = new ArrayList<>();
        for (Map.Entry<String, List<TaOtherRecordContentExcel>> entry : excelContentByUniqueKey.entrySet()) {
            TaOtherRecord mainRecord = mainByUniqueKey.get(entry.getKey());
            if (mainRecord == null) {
                continue;
            }
            for (TaOtherRecordContentExcel excelContent : entry.getValue()) {
                excelContent.setTpifQtlxtzId(mainRecord.getId());
                excelContents.add(excelContent);
            }
        }
        long prepareMs = costMs(prepareStart);

        operationStart = System.currentTimeMillis();
        saveInterfaceContents(interfaceContents);
        long interfaceInsertMs = costMs(operationStart);
        operationStart = System.currentTimeMillis();
        saveExcelContents(excelContents);
        long excelInsertMs = costMs(operationStart);
        int mainCount = mainRecords.size();
        int interfaceCount = interfaceContents.size();
        int excelCount = excelContents.size();
        mainRecords.clear();
        interfaceContentByUniqueKey.clear();
        excelContentByUniqueKey.clear();
        logFirstGenerationBatch("接口EXCEL", tempId, batchNo, mainCount, interfaceCount, excelCount,
                mainInsertMs, interfaceInsertMs, excelInsertMs, prepareMs, costMs(start));
        return new int[]{interfaceCount, excelCount};
    }

    private void logFirstGenerationBatch(String mode,
                                         Long tempId,
                                         int batchNo,
                                         int mainCount,
                                         int interfaceCount,
                                         int excelCount,
                                         long mainInsertMs,
                                         long interfaceInsertMs,
                                         long excelInsertMs,
                                         long prepareMs,
                                         long totalMs) {
        String message = "TA其他台账耗时-{}首次生成批次写入完成, tempId={}, batchNo={}, thread={}, "
                + "mainCount={}, interfaceCount={}, excelCount={}, mainInsertMs={}, interfaceInsertMs={}, "
                + "excelInsertMs={}, prepareMs={}, totalMs={}";
        Object[] args = new Object[]{mode, tempId, batchNo, Thread.currentThread().getName(),
                mainCount, interfaceCount, excelCount, mainInsertMs, interfaceInsertMs,
                excelInsertMs, prepareMs, totalMs};
        if (totalMs >= SLOW_GENERATE_BATCH_MS) {
            log.warn(message, args);
        } else {
            log.info(message, args);
        }
    }

    private Map<String, TaOtherRecord> indexMainRecords(List<TaOtherRecord> mainRecords) {
        Map<String, TaOtherRecord> mainByUniqueKey = new HashMap<>(mainRecords.size());
        for (TaOtherRecord mainRecord : mainRecords) {
            mainByUniqueKey.put(mainRecord.getUniqueKey(), mainRecord);
        }
        return mainByUniqueKey;
    }

    private void saveInterfaceContents(List<TaOtherRecordContentInterface> contents) {
        for (int i = 0; i < contents.size(); i += GENERATE_BATCH_SIZE) {
            taOtherRecordContentInterfaceService.addBatch(
                    new ArrayList<>(contents.subList(i, Math.min(i + GENERATE_BATCH_SIZE, contents.size()))));
        }
    }

    private void saveExcelContents(List<TaOtherRecordContentExcel> contents) {
        for (int i = 0; i < contents.size(); i += GENERATE_BATCH_SIZE) {
            taOtherRecordContentExcelService.addBatch(
                    new ArrayList<>(contents.subList(i, Math.min(i + GENERATE_BATCH_SIZE, contents.size()))));
        }
    }

    /**
     * 解码SQL
     */
    private String decodeOtherSql(String sql, Date ywrq, List<Long> clearTime) {
        if (ywrq != null) {
            Date workDay1After = workDayMapper.getWorkDay(ywrq, 1);
            Date workDay1before = workDayMapper.getWorkDay(ywrq, -1);
            String ywrqStr = DateUtils.parseDateToStr(DateUtils.YYYYMMDD, ywrq);

            sql = sql.replace( "@@YWRQ@@",  "'"+ywrqStr+"'");
            sql = sql.replace( "@@YWRQ+1@@", "'"+DateUtils.parseDateToStr(DateUtils.YYYYMMDD, workDay1After)+"'");
            sql = sql.replace( "@@YWRQ-1@@", "'"+DateUtils.parseDateToStr(DateUtils.YYYYMMDD, workDay1before)+"'");

            // 正则匹配 @tableAlias@ 得到 tableAlias
            Pattern pattern = Pattern.compile( "(?<=@\\$)(\\w+)(?=\\$@)");
            Matcher matcher = pattern.matcher(sql);
            while (matcher.find()) {
                String tableAliasInSql = matcher.group(0);
                String replaceSql = "to_char(" + tableAliasInSql + ".SXR, 'YYYYMMDD') <= '" + ywrqStr
                        + "' and '" + ywrqStr + "' <= to_char(" + tableAliasInSql + ".DQR, 'YYYYMMDD') ";
                sql = sql.replace( "@$"+tableAliasInSql+"$@", replaceSql);
            }
        }
        if (!StringUtils.isEmpty(clearTime)) {
            sql = sql.replace("@@TAPCQ@@",  "'"+clearTime.stream().map(String::valueOf).collect(Collectors.joining( ","))+"'");
        } else {
            sql = sql.replace("@@TAPCQ@@", "''");
        }
        return sql;
    }

    private long costMs(long startTime) {
        return System.currentTimeMillis() - startTime;
    }

    private int safeSize(Collection<?> collection) {
        return collection == null ? 0 : collection.size();
    }

    private int safeSize(Map<?, ?> map) {
        return map == null ? 0 : map.size();
    }

    private String formatDateForLog(Date date) {
        return date == null ? null : DateUtils.parseDateToStr(DateUtils.YYYYMMDD, date);
    }

    private void logDebugSql(String message, Long tempId, String sql) {
        if (log.isDebugEnabled()) {
            log.debug("{}, tempId={}, sql={}", message, tempId, sql);
        }
    }

    private List<LinkedHashMap<String, Object>> selectArrayAscByApiStyle(String sql) {
        return apiStyleSqlExecutor.selectArrayAsc(sql);
    }

    private Long selectLongByApiStyle(String sql) {
        return apiStyleSqlExecutor.selectLong(sql);
    }

    /**
     * 排出TA存在的销券商结果
     */
    private void expelTaExistBroker(List<LinkedHashMap<String, Object>> mapList, Map<String, String> fieldExchangeMap) {
        Set<String> sellerCodeSet = new HashSet<>();
        Set<String> sellerCodeNotNeedSet = new HashSet<>();
        Iterator<LinkedHashMap<String, Object>> it = mapList.iterator();
        while (it.hasNext()) {
            LinkedHashMap<String, Object> map = it.next();
            String sellerCode = null;
            for (String key : map.keySet()) {
                Object val = map.get(key);
                if ("销售商代码".equals(fieldExchangeMap.getOrDefault(key, key)) && ObjectUtil.isNotNull(val)) {
                    sellerCode = (String) val;
                    break;
                }
            }
            if (StringUtils.isEmpty(sellerCode)) {
                throw new RuntimeException("新增销售商未找到销售商代码配置！");
            }
            if (sellerCodeSet.contains(sellerCode)) {
                continue;
            } else if (sellerCodeNotNeedSet.contains(sellerCode)) {
                it.remove();
                continue;
            }
            JSONArray jsonArray = taInterfaceService.queryTa6DeptInfo(Arrays.asList(sellerCode), TA_QUALITY_CONTROL_DEPT_BROKER);
            if (!StringUtils.isEmpty(jsonArray) && !jsonArray.isEmpty()) {
                it.remove();
                sellerCodeNotNeedSet.add(sellerCode);
            } else {
                sellerCodeSet.add(sellerCode);
            }
        }
    }


}


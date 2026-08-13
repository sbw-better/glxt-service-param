package com.citics.glxt.taExport.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.citics.glxt.common.json.JSON;
import com.citics.glxt.common.mapper.CommonMapper;
import com.citics.glxt.common.poi.MultiExcelWithListUtil;
import com.citics.glxt.common.utils.date.DateUtils;
import com.citics.glxt.common.utils.file.ZipUtil;
import com.citics.glxt.common.utils.redis.RedisUtils;
import com.citics.glxt.taExport.domain.*;
import com.citics.glxt.taExport.entity.CommonRes;
import com.citics.glxt.taExport.entity.MasterfeederFundScheme;
import com.citics.glxt.taExport.entity.TaCommonRequest;
import com.citics.glxt.taExport.model.dto.*;
import com.citics.glxt.taExport.service.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.*;

import static com.citics.glxt.common.constants.TaExportEnumConstant.*;

@Slf4j
@Service
public class TaExportEntryServiceImpl implements TaExportEntryService {

    @Resource
    private TaExportService taExportService;
    @Resource
    private TaExportGenResService taExportGenResService;
    @Resource
    private TaOtherRecordService taOtherRecordService;
    @Resource
    private TaOtherRecordContentExcelService taOtherRecordContentExcelService;
    @Resource
    private TaExportTempNameConfigService taExportTempNameConfigService;
    @Resource
    private TaOtherRecordContentInterfaceService taOtherRecordContentInterfaceService;
    @Resource
    private TaExportTemplateConfigService taExportTemplateConfigService;
    @Resource
    private CommonMapper commonMapper;

    @Resource
    RedisUtils redisUtils;

    /**
     * TA其他台账-生成数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String generateTaOtherRecordData(TaOtherRecordDto dto) {

        Long tempId = dto.getMbmc();
        Date bizDate = dto.getYwrq();
        if (tempId == null || bizDate == null) {
            return "模板名称、业务日期必填！";
        }

        // 同步请求直接返回
        if (dto.getAsync() == null || dto.getAsync().equals(TA_ASYNC_NO)) {
            return taExportService.fetchOtherData(dto);
        }

        String redisKey = "param:ta-other-gen-" + tempId + ":wait";
        if (redisUtils.hasKey(redisKey)) {
            return "已有生成任务正在运行中，请稍后再试！";
        } else {
            try {
                // 加锁
                redisUtils.set(redisKey, "1", 60 * 10);
                log.info("TA其他类型台账‑生成数据，执行开始！dto={}", JSON.marshal(dto));

                // 去除该用户旧记录，新增该用户生成中记录
                TaExportGenResDto resDeleteDto = new TaExportGenResDto();
                resDeleteDto.setTempId(tempId);
                resDeleteDto.setType(TA_OP_GEN);
                resDeleteDto.setCreateBy(dto.getCreateBy());
                taExportGenResService.delete(resDeleteDto);

                TaExportGenRes res = new TaExportGenRes();
                res.setCreateBy(dto.getCreateBy());
                res.setTempId(tempId);
                res.setType(TA_OP_GEN);
                res.setParam(JSON.marshal(dto));
                res.setStatus(TA_EXPORT_PARAM_GEN_PROCESSING);
                res.setMsg(null);
                res.setStartTime(new Date());
                taExportGenResService.add(res);
                Long recordId = res.getId();

                // 异步运行
                taExportGenResService.recordAndFetchData(dto, recordId);

            } catch (Exception e) {
                // 释放锁
                redisUtils.delete(redisKey);
                try {
                    log.error("TA其他类型台账‑生成台账失败，dto={}, err={}", JSON.marshal(dto), e.getMessage());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                throw new RuntimeException(e.getMessage());
            }
            return null;
        }
    }


    /**
     * TA其他类型台账表‑导出EXCEL
     */
    @Override
    @Transactional(rollbackFor=Exception.class)
    public CommonRes exportTaOtherDataExcel(TaOtherRecordDto dto) {

        CommonRes commonRes = new CommonRes();
        List<Long> ids = dto.getIds();

        if (StringUtils.isEmpty(ids) && (dto.getMbmc() == null || dto.getYwrq() == null)) {
            commonRes.setMsg("ids必填，或模板名称与业务日期必填！");
            return commonRes;
        }

        /**
         * 全量导出时没传IDs，需要获取
         */
        if (StringUtils.isEmpty(ids)) {
            List<TaOtherRecord> poList = taOtherRecordService.list(dto, true);
            ids = new ArrayList<>();
            for (TaOtherRecord po : poList) {
                ids.add(po.getId());
            }
        }

        List<TaOtherRecordContentExcel> excelPoList = new ArrayList<>();
        for (int i=0; i<ids.size(); i+=200) {
            List<Long> idsSub = new ArrayList<>();
            for (int j=i; j<Math.min(i+200,ids.size()); j++) {
                idsSub.add(ids.get(j));
            }
            TaOtherRecordContentExcelDto excelDto = new TaOtherRecordContentExcelDto();
            excelDto.setTpifQtlxtzIds(idsSub);
            List<TaOtherRecordContentExcel> excelPoListSub = taOtherRecordContentExcelService.list(excelDto);
            excelPoList.addAll(excelPoListSub);
        }

        Long tempId = null;
        Map<String, Map<String, List<Map<String,Object>>>> excelGenMap = new HashMap<>();
        List<String> checkResultList = dto.getCheckResultList();

        for (TaOtherRecordContentExcel excelPo : excelPoList) {
            tempId = excelPo.getTempName();
            String excelName = excelPo.getExwjmc();
            String sheetName = excelPo.getExsheetmc();
            List<Map<String,Object>> columnGenList = new ArrayList<>();
            try {
                columnGenList = JSON.unmarshal(excelPo.getContent(), List.class);
            } catch (Exception e) {
                e.printStackTrace();
            }

            Iterator<Map<String,Object>> it = columnGenList.iterator();
            while (it.hasNext()) {
                Map<String,Object> columnMap = it.next();

                if (columnMap.containsKey("核对结果_readOnly")) {
                    String checkResultTmp = ObjectUtil.isEmpty(columnMap.get("核对结果_readOnly")) ? null : (String) columnMap.get("核对结果_readOnly");
                    if (StringUtils.isEmpty(checkResultTmp) || !StringUtils.isEmpty(checkResultList) && !checkResultList.contains(checkResultTmp)) {
                        it.remove();
                    } else {
                        columnMap.remove("核对结果_readOnly");
                    }
                }

                if (columnMap.containsKey("核对结果") && !StringUtils.isEmpty(checkResultList)) {
                    String checkResultTmp = ObjectUtil.isEmpty(columnMap.get("核对结果")) ? null : (String) columnMap.get("核对结果");
                    if (StringUtils.isEmpty(checkResultTmp) || !checkResultList.contains(checkResultTmp)) {
                        it.remove();
                    }
                }
            }

            if (excelGenMap.containsKey(excelName)) {
                Map<String, List<Map<String,Object>>> sheetGenMap = excelGenMap.get(excelName);
                if (sheetGenMap.containsKey(sheetName)) {
                    sheetGenMap.get(sheetName).addAll(columnGenList);
                } else {
                    sheetGenMap.put(sheetName, columnGenList);
                }
            } else {
                Map<String, List<Map<String,Object>>> sheetGenMap = new LinkedHashMap<>();
                sheetGenMap.put(sheetName, columnGenList);
                excelGenMap.put(excelName, sheetGenMap);
            }
        }

        if (StringUtils.isEmpty(excelGenMap)) {
            log.error("TA其他台账导出EXCEL内容为空，dto={}", dto);
            commonRes.setMsg("导出内容为空！");
            return commonRes;
        }

        List<String> fileNames = new ArrayList<>();
        for (String excelName : excelGenMap.keySet()) {
            Map<String, List<Map<String,Object>>> sheetGenMap = excelGenMap.get(excelName);
            MultiExcelWithListUtil excelUtil = MultiExcelWithListUtil.init();
            for (String sheetName : sheetGenMap.keySet()) {
                List<Map<String,Object>> rowGenList = sheetGenMap.get(sheetName);
                List<String> keys = new ArrayList<>();
                rowGenList.get(0).forEach((x,y)-> keys.add(x));
                excelUtil.createSheet(rowGenList, sheetName, keys);
            }
            fileNames.add(excelUtil.export(excelName));
        }

        if (fileNames.size() == 1) {
            commonRes.setData(fileNames.get(0));
        } else {
            fileNames.forEach(x->x=x.substring(x.indexOf("_") + 1));
            String outFileName = UUID.randomUUID().toString() + "_TA其他台账导出_模板" + tempId + ".rar";
            try {
                ZipUtil.zip(outFileName, fileNames);
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("TA其他台账EXCEL导出文件压缩失败！");
            }
            commonRes.setData(outFileName);
        }

        // 更新台账状态为已同步
        for (int i=0; i<ids.size(); i+=200) {
            List<Long> idsSub = new ArrayList<>();
            for (int j=i; j<Math.min(i+200,ids.size()); j++) {
                idsSub.add(ids.get(j));
            }
            taOtherRecordService.updateSyncStatus(idsSub, dto.getTbr());
        }

        return commonRes;
    }


    /**
     * TA其他类型台账表‑同步TA系统
     */
    @Override
    @Transactional(rollbackFor=Exception.class)
    public String exportTaOtherDataInterface(TaOtherRecordDto dto) {
        log.info("TA其他类型台账表‑同步TA系统,开始执行, dto:{}", dto.toString());

        List<Long> ids = dto.getIds();
        if (StringUtils.isEmpty(ids) && (dto.getMbmc() == null || dto.getYwrq() == null)) {
            return "ids必填，或模板名称与业务日期必填！";
        }

        List<TaOtherRecord> dataPoList = taOtherRecordService.list(dto, true);
        if (StringUtils.isEmpty(ids)) {
            ids = new ArrayList<>();
            for (TaOtherRecord dataPo : dataPoList) {
                ids.add(dataPo.getId());
            }
        }

        // 获取接口是新增还是修改
        String taAddOrEdit = "add";
        if (!StringUtils.isEmpty(dataPoList)) {
            TaExportTempNameConfig tempNameConf = taExportTempNameConfigService.getOne(dataPoList.get(0).getMbmc());
            if (tempNameConf != null && tempNameConf.getTajklx().equals(1L)) {
                taAddOrEdit = "edit";
            }
        }

        List<TaOtherRecordContentInterface> interfacePoList = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += 200) {
            List<Long> idsSub = new ArrayList<>();
            for (int j = i; j < Math.min(i + 200, ids.size()); j++) {
                idsSub.add(ids.get(j));
            }
            TaOtherRecordContentInterfaceDto interfaceDto = new TaOtherRecordContentInterfaceDto();
            interfaceDto.setTpifQtlxtzIds(idsSub);
            List<TaOtherRecordContentInterface> interfacePoListSub = taOtherRecordContentInterfaceService.list(interfaceDto);
            interfacePoList.addAll(interfacePoListSub);
        }

        Set<Long> errSyncIdList = new HashSet<>();
        // ta系统审核台账时，单次最多审核100条记录。当台账数量超过100时，将台账内容合并发送；不超过时仍按原来逻辑
        int size = interfacePoList.size();
        log.info("TA其他类型台账同步，台账数量：{}，台账接口内容子表数量：{}", ids.size(), size);

        if (size <= 100) {
            log.info("TA其他类型台账少于100，单条发送...");
            for (TaOtherRecordContentInterface interfacePo : interfacePoList) {
                String interfaceErrMsg = null;
                Date bizDate = new Date();
                for (TaOtherRecord dataPo : dataPoList) {
                    if (dataPo.getId().equals(interfacePo.getTpifQtlxtzId())) {
                        bizDate = dataPo.getYwrq();
                        break;
                    }
                }

                try {
                    // 导出内容为空的不发送请求
                    if (StringUtils.isEmpty(interfacePo.getContent())) {
                        continue;
                    }

                    TaCommonRequest body = taExportService.constructTaRequest(
                            "1",
                            JSON.unmarshal(interfacePo.getContent(), Map.class),
                            interfacePo.getTaName(),
                            taAddOrEdit,
                            DateUtils.parseDateToStr(DateUtils.YYYYMMDD, bizDate),
                            COMMON_ENV_PROD
                    );
                    // 发送HTTP请求
                    interfaceErrMsg = taExportService.sendTaHttpReq(body, COMMON_ENV_PROD);
                    if (!StringUtils.isEmpty(interfaceErrMsg)) {
                        log.error("TA其他台账模板同步失败 sub_id={}, content={}, err={}", interfacePo.getId(), interfacePo.getContent(), interfaceErrMsg);
                        errSyncIdList.add(interfacePo.getTpifQtlxtzId());
                        continue;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    log.error("TA其他台账模板同步失败 sub_id={}, content={}, exception={}", interfacePo.getId(), interfacePo.getContent(), e.getMessage());
                    errSyncIdList.add(interfacePo.getTpifQtlxtzId());
                    continue;
                } finally {
                    log.info("TA其他类型台账单条同步成功，sub_id={}", interfacePo.getId());
                }
            }
        } else {
            // collectMap聚合Map
            log.info("TA其他类型台账多于100，聚合发送...");
            Map<String, Map<Date, List<TaOtherRecordContentInterface>>> collectMap = new HashMap<>();
            for (TaOtherRecordContentInterface interfacePo : interfacePoList) {
                String taSubName = interfacePo.getTaSubName();
                Date bizDate = new Date();
                for (TaOtherRecord dataPo : dataPoList) {
                    if (dataPo.getId().equals(interfacePo.getTpifQtlxtzId())) {
                        bizDate = dataPo.getYwrq();
                        break;
                    }
                }
                // taSubName不存在
                if (!collectMap.containsKey(taSubName)) {
                    Map<Date, List<TaOtherRecordContentInterface>> bizDateListMap = new HashMap<>();
                    List<TaOtherRecordContentInterface> poList = new ArrayList<>();
                    poList.add(interfacePo);
                    bizDateListMap.put(bizDate, poList);
                    collectMap.put(taSubName, bizDateListMap);
                } else {
                    Map<Date, List<TaOtherRecordContentInterface>> bizDateListMap = collectMap.get(taSubName);
                    if (!bizDateListMap.containsKey(bizDate)) {
                        List<TaOtherRecordContentInterface> poList = new ArrayList<>();
                        poList.add(interfacePo);
                        collectMap.get(taSubName).put(bizDate, poList);
                    } else {
                        collectMap.get(taSubName).get(bizDate).add(interfacePo);
                    }
                }
            }

            // 循环发送http请求
            for (String taSubName : collectMap.keySet()) {
                Map<Date, List<TaOtherRecordContentInterface>> bizDateListMap = collectMap.get(taSubName);
                for (Date bizDate : bizDateListMap.keySet()) {
                    List<TaOtherRecordContentInterface> poList = collectMap.get(taSubName).get(bizDate);
                    int poBachSize = 100;
                    int poCount = 0;
                    Set<Long> errMainIds = new HashSet<>();      // 有错误的台账主对象ID
                    Set<Long> sendMainIds = new HashSet<>();     // 当前聚合批次中的台账主对象ID
                    List<Long> sendSubIds = new ArrayList<>();   // 当前聚合批次中的台账内容对象ID
                    String interfaceErrMsg = null;
                    String taName = null;
                    ObjectMapper objectMapper = new ObjectMapper();
                    ArrayNode mergedArray = objectMapper.createArrayNode();        // 合并JSON时使用
                    ObjectNode mergedResult = objectMapper.createObjectNode();

                    for (TaOtherRecordContentInterface po : poList) {
                        if (StringUtils.isEmpty(po.getContent())) {
                            continue;
                        }
                        Long poMainId = po.getTpifQtlxtzId();
                        Long poSubId = po.getId();
                        if (errMainIds.contains(poMainId)) {
                            log.error("TA其他台账聚合同步失败，台账有失败记录，该台账内容记录跳过聚合:台账内容id={},台账id={}", poSubId, poMainId);
                            continue;
                        }
                        if (!taSubName.equals(po.getTaSubName())) {
                            log.error("TA其他台账聚合同步失败，该台账内容的taSubName字段和聚合的taSubName不一致:台账内容id={},聚合aSubName={}", poSubId, taSubName);
                            errMainIds.add(poMainId);
                            continue;
                        }
                        if (taName == null || !taName.equals(po.getTaName())) {
                            if(taName != null){
                                log.error("TA其他台账聚合同步失败，该台账内容的taName字段为空或与其他台账内容的taName不一致:台账内容id={},其他taName={}", poSubId, taName);
                                errMainIds.add(poMainId);
                                continue;
                            }
                            taName = po.getTaName();
                        }

                        JsonNode poNode = null;
                        try {
                            poNode = objectMapper.readTree(po.getContent());
                        } catch (Exception e) {
                            e.printStackTrace();
                            log.error("TA其他台账聚合同步失败,readTree失败:台账内容id={},台账id={},exception={}", poSubId, poMainId, e.getMessage());
                            errMainIds.add(poMainId);
                            continue;
                        }
                        if (poNode == null) {
                            log.error("TA其他台账聚合同步失败，readTree结果为空:台账内容id={}", poSubId);
                            errMainIds.add(poMainId);
                            continue;
                        }
                        if (!poNode.has(taSubName)) {
                            log.error("TA其他台账聚合同步失败，该台账内容中不含taSubName:台账内容id={},taSubName={}", poSubId, taSubName);
                            errMainIds.add(poMainId);
                            continue;
                        }
                        JsonNode poTaSubNameNode = poNode.get(taSubName);
                        mergedArray.addAll((ArrayNode) poTaSubNameNode);
                        poCount++;
                        sendSubIds.add(poSubId);
                        sendMainIds.add(poMainId);

                        if (poCount >= poBachSize) {
                            // 发送http
                            try {
                                mergedResult.set(taSubName, mergedArray);
                                String mergedResultStr = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(mergedResult);
                                TaCommonRequest body = taExportService.constructTaRequest(
                                        "1",
                                        JSON.unmarshal(mergedResultStr, Map.class),
                                        taName,
                                        taAddOrEdit,
                                        DateUtils.parseDateToStr(DateUtils.YYYYMMDD, bizDate),
                                        COMMON_ENV_PROD
                                );
                                // 发送HTTP请求
                                interfaceErrMsg = taExportService.sendTaHttpReq(body, COMMON_ENV_PROD);
                                if (!StringUtils.isEmpty(interfaceErrMsg)) {
                                    log.error("TA其他台账聚合同步失败，http发送错误信息不为空:台账内容ids={},错误信息:{}", sendSubIds, interfaceErrMsg);
                                    errMainIds.addAll(sendMainIds);
                                    continue;
                                } else {
                                    log.info("TA其他类型台账聚合同步成功，sub_ids={}", sendSubIds);
                                }
                            } catch (Exception e) {
                                log.error("TA其他台账聚合同步失败，http发送失败:台账内容ids={},错误信息:{}", sendSubIds, e.getMessage());
                                errMainIds.addAll(sendMainIds);
                                continue;
                            } finally {
                                // 计数清零，对象清空
                                poCount = 0;
                                mergedArray = objectMapper.createArrayNode();
                                mergedResult = objectMapper.createObjectNode();
                                sendSubIds = new ArrayList<>();
                                sendMainIds = new HashSet<>();
                            }
                        }
                    }

                    // 有可能台账最后一个批次数量不足poBachSize，导致未在循环中发送
                    if (mergedArray.size() != 0) {
                        try {
                            mergedResult.set(taSubName, mergedArray);
                            String mergedResultStr = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(mergedResult);
                            TaCommonRequest body = taExportService.constructTaRequest(
                                    "1",
                                    JSON.unmarshal(mergedResultStr, Map.class),
                                    taName,
                                    taAddOrEdit,
                                    DateUtils.parseDateToStr(DateUtils.YYYYMMDD, bizDate),
                                    COMMON_ENV_PROD
                            );
                            // 发送HTTP请求
                            interfaceErrMsg = taExportService.sendTaHttpReq(body, COMMON_ENV_PROD);
                            if (!StringUtils.isEmpty(interfaceErrMsg)) {
                                log.error("TA其他台账聚合同步失败，http发送错误信息不为空:台账内容ids={},错误信息:{}", sendSubIds, interfaceErrMsg);
                                errMainIds.addAll(sendMainIds);
                                continue;
                            } else {
                                log.info("TA其他类型台账最后一个批次数量不足poBachSize，聚合同步成功，sub_ids={}", sendSubIds);
                            }
                        } catch (Exception e) {
                            log.error("TA其他台账聚合同步失败，http发送失败:台账内容ids={},错误信息:{}", sendSubIds, e.getMessage());
                            errMainIds.addAll(sendMainIds);
                            continue;
                        }
                    }
                    errSyncIdList.addAll(errMainIds);
                }
            }
        }

        // 更新台账状态为已同步（排除同步失败的）
        List<Long> syncIdList = ids;
        syncIdList.removeIf(x -> errSyncIdList.stream().anyMatch(y -> y.equals(x)));
        if (!StringUtils.isEmpty(syncIdList)) {
            for (int i = 0; i < syncIdList.size(); i += 200) {
                List<Long> syncIdListSub = new ArrayList<>();
                for (int j = i; j < Math.min(i + 200, syncIdList.size()); j++) {
                    syncIdListSub.add(syncIdList.get(j));
                }
                taOtherRecordService.updateSyncStatus(syncIdListSub, dto.getTbr());
            }
        }

        // 失败台账ID列表中有数据
        if (!errSyncIdList.isEmpty()) {
            return "部分ID的台账同步失败：ids=" + errSyncIdList;
        }
        return null;
    }


    /**
     * TA其他类型台账-变更状态
     */
    @Override
    @Transactional(rollbackFor=Exception.class)
    public String recoverStatus(TaOtherRecordDto dto) {

        Long tbzt = dto.getTbzt();
        if (StringUtils.isEmpty(dto.getIds()) || tbzt == null) {
            return "ids、同步状态必填！";
        }

        if (!tbzt.equals(TA_EXPORT_SYNC_STATUS_NOT_REQUIRED) && !tbzt.equals(TA_EXPORT_SYNC_STATUS_REFETCH) && !tbzt.equals(TA_EXPORT_SYNC_STATUS_YES)) {
            return "同步状态必须为无需同步、重新生成或已同步！";
        }

        TaOtherRecordDto searchDto = new TaOtherRecordDto();
        searchDto.setIds(dto.getIds());
        List<TaOtherRecord> poList = taOtherRecordService.list(searchDto, true);

        for (TaOtherRecord po : poList) {
            if (tbzt.equals(TA_EXPORT_SYNC_STATUS_NOT_REQUIRED) && !po.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NO)) {
                return "只有未同步记录才可修改为无需同步！";
            }

            if (tbzt.equals(TA_EXPORT_SYNC_STATUS_REFETCH) && !po.getTbzt().equals(TA_EXPORT_SYNC_STATUS_YES) &&
                    !po.getTbzt().equals(TA_EXPORT_SYNC_STATUS_NOT_REQUIRED)) {
                return "只有已同步、无需同步记录才可修改为重新生成！";
            }

            if (tbzt.equals(TA_EXPORT_SYNC_STATUS_YES) && po.getTbsj() == null) {
                return "修改为已同步必须曾经同步过！";
            }
        }

        //台账状态修改
        taOtherRecordService.recoverStatus(dto.getIds(), tbzt);

        return null;
    }


    @Override
    public List<MasterfeederFundScheme> fetchCheck(TaOtherRecordDto dto) throws Exception {
        List<MasterfeederFundScheme> res = new ArrayList<>();

        Long tempId = dto.getMbmc();
        Date bizDate = dto.getYwrq();
        if (tempId == null || bizDate == null) {
            throw new Exception("模板名称、业务日期必填！");
        }

        TaExportTemplateConfigDto taExportTemplateConfigDto = new TaExportTemplateConfigDto();
        taExportTemplateConfigDto.setMbmc(tempId);
        List<TaExportTemplateConfig> mblist = this.taExportTemplateConfigService.list(taExportTemplateConfigDto);
        if (mblist == null || mblist.size() == 0) {
            return null;
        }
        if (mblist.size() > 1) {
            throw new Exception("校验类模板应该唯一，请核对！");
        }
        String mbsql = mblist.get(0).getMbsqlyj();
        if (StringUtils.isEmpty(mbsql)) {
            return null;
        }

        // mbmc=56 方案类参数‑主从基金方案设置导入‑校验
        if (tempId == 56) {
            String ywrqStr = DateUtils.parseDateToStr(DateUtils.YYYYMMDD, bizDate);
            mbsql = mbsql.replace("@@YWRQQ@@", "'"+ywrqStr+"'");
            List<Map<String, Object>> maps = commonMapper.selectArray(mbsql);
            for (Map<String, Object> m : maps) {
                MasterfeederFundScheme temp = new MasterfeederFundScheme();
                temp.setValidDate(String.valueOf(m.get("有效起始日期")));
                temp.setMasterCode(String.valueOf(m.get("主基金代码")));
                temp.setFeederCode(String.valueOf(m.get("从基金代码")));
                temp.setRedemptionBinding(String.valueOf(m.get("赎回绑定是否包含业绩报酬")));
                temp.setDividendBinding(String.valueOf(m.get("分红绑定是否包含业绩报酬")));

                res.add(temp);
            }
        }
        return res;
    }

}

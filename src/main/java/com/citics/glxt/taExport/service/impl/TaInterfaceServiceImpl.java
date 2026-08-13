package com.citics.glxt.taExport.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.citics.glxt.common.utils.http.RestTemplateUtils;
import com.citics.glxt.taExport.entity.TaClearStatusInfo;
import com.citics.glxt.taExport.service.TaInterfaceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaInterfaceServiceImpl implements TaInterfaceService {

    @Value("${common.ta.taQualityControl.url}")
    private String url;

    /**
     * TA6产品清算状态查询
     * transDate: YYYYMMDD
     */
    @Override
    public List<TaClearStatusInfo> queryTa6ClearStatus(List<String> prodCodeList, String transDate) {
        List<TaClearStatusInfo> taClearStatusInfoList = new ArrayList<>();
        String interfaceId = "TA6_CLEAR_STATUS_GLXT";
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-type", "application/json; charset=utf-8");

        JSONObject bodyJo = new JSONObject();
        bodyJo.put("interfaceId", interfaceId);
        bodyJo.put("sysId", "glxt");

        for (int i = 0; i < prodCodeList.size(); i += 200) {
            int j = Math.min(i + 200, prodCodeList.size());
            List<String> paramList = prodCodeList.subList(i, j);

            JSONObject paramsJo = new JSONObject();
            paramsJo.put("prdCode", paramList.stream().filter(x -> !StringUtils.isEmpty(x)).collect(Collectors.joining(",")));
            paramsJo.put("transDate", transDate);
            bodyJo.put("paramsJson", paramsJo);

            String rs = queryTaQualityControl(bodyJo.toJSONString(), interfaceId);
            JSONObject jo = JSON.parseObject(rs);
            String code = jo.getString("code");
            String msg = jo.getString("msg");
            JSONArray rowsArr = jo.getJSONArray("rows");

            if (!"200".equals(code)) {
                log.error("调用TA质控查询TA6清算状态失败, prodCode={}, transDate={}, code={}, err={}",
                        paramList, transDate, code, msg);
                throw new RuntimeException(msg);
            }

            for (int k = 0; k < rowsArr.size(); k++) {
                JSONObject row = rowsArr.getJSONObject(k);
                if (row == null) {
                    continue;
                }
                TaClearStatusInfo taClearStatusInfo = new TaClearStatusInfo();
                taClearStatusInfo.setClearStatus(row.getString("CLEAR_STATUS"));
                taClearStatusInfo.setGroupKind(row.getString("GROUP_KIND"));
                taClearStatusInfo.setProdCode(row.getString("PRD_CODE"));
                taClearStatusInfo.setTransDate(row.getInteger("TRANS_DATE"));
                taClearStatusInfoList.add(taClearStatusInfo);
            }
        }
        return taClearStatusInfoList;
    }

    /**
     * TA6检测不存在的产品
     */
    @Override
    public List<String> checkTa6NotExistProd(List<String> prodCodeList) {
        List<String> notExistProdList = new ArrayList<>();
        Set<String> existProdList = new HashSet<>();
        JSONArray jsonArray = queryTa6ProdInfo(prodCodeList);

        for (int k = 0; k < jsonArray.size(); k++) {
            JSONObject row = jsonArray.getJSONObject(k);
            if (row == null) {
                continue;
            }
            existProdList.add(row.getString("PRD_CODE"));
        }

        for (String prodCode : prodCodeList) {
            if (!existProdList.contains(prodCode)) {
                notExistProdList.add(prodCode);
            }
        }
        return notExistProdList;
    }

    /**
     * TA6产品信息查询
     */
    @Override
    public JSONArray queryTa6ProdInfo(List<String> prodCodeList) {
        String interfaceId = "TA6_PRD_INFO_QRY_PUB";
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-type", "application/json; charset=utf-8");
        JSONObject bodyJo = new JSONObject();
        bodyJo.put("interfaceId", interfaceId);
        bodyJo.put("sysId", "glxt");
        JSONArray res = new JSONArray();

        for (int i = 0; i < prodCodeList.size(); i += 200) {
            int j = Math.min(i + 200, prodCodeList.size());
            List<String> paramList = prodCodeList.subList(i, j);
            JSONObject paramsJo = new JSONObject();
            paramsJo.put("prdCode", paramList.stream().filter(x -> !StringUtils.isEmpty(x)).collect(Collectors.joining(",")));
            bodyJo.put("paramsJson", paramsJo);

            String rs = queryTaQualityControl(bodyJo.toJSONString(), interfaceId);
            JSONObject jo = JSON.parseObject(rs);
            String code = jo.getString("code");
            String msg = jo.getString("msg");
            JSONArray rowsArr = jo.getJSONArray("rows");

            if (!"200".equals(code)) {
                log.error("调用TA质控查询TA6产品信息失败, prodCode={}, code={}, err={}",
                        paramList, code, msg);
                throw new RuntimeException(msg);
            }
            res.addAll(rowsArr);
        }
        return res;
    }

    /**
     * TA6检测不存在的机构
     */
    @Override
    public List<String> checkTa6NotExistDept(List<String> depCodeList, String depType) {
        List<String> notExistDeptList = new ArrayList<>();
        Set<String> existDeptList = new HashSet<>();
        JSONArray jsonArray = queryTa6DeptInfo(depCodeList, depType);

        for (int k = 0; k < jsonArray.size(); k++) {
            JSONObject row = jsonArray.getJSONObject(k);
            if (row == null) {
                continue;
            }
            existDeptList.add(row.getString("DEP_CODE"));
        }

        for (String deptCode : depCodeList) {
            if (!existDeptList.contains(deptCode)) {
                notExistDeptList.add(deptCode);
            }
        }
        return notExistDeptList;
    }

    /**
     * TA6检测存在的机构
     */
    @Override
    public List<String> checkTa6ExistDept(List<String> depCodeList, String depType) {
        Set<String> existDeptList = new HashSet<>();
        JSONArray jsonArray = queryTa6DeptInfo(depCodeList, depType);

        for (int k = 0; k < jsonArray.size(); k++) {
            JSONObject row = jsonArray.getJSONObject(k);
            if (row == null) {
                continue;
            }
            existDeptList.add(row.getString("DEP_CODE"));
        }
        return new ArrayList<>(existDeptList);
    }

    /**
     * TA6机构信息查询
     */
    @Override
    public JSONArray queryTa6DeptInfo(List<String> depCodeList, String depType) {
        String interfaceId = "TA6_DEP_INFO_QRY_PUB";
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-type", "application/json; charset=utf-8");
        JSONObject bodyJo = new JSONObject();
        bodyJo.put("interfaceId", interfaceId);
        bodyJo.put("sysId", "glxt");
        JSONArray res = new JSONArray();

        for (int i = 0; i < depCodeList.size(); i += 200) {
            int j = Math.min(i + 200, depCodeList.size());
            List<String> paramList = depCodeList.subList(i, j);
            JSONObject paramsJo = new JSONObject();
            paramsJo.put("depCode", paramList.stream().filter(x -> !StringUtils.isEmpty(x)).collect(Collectors.joining(",")));
            paramsJo.put("depType", depType);
            bodyJo.put("paramsJson", paramsJo);

            String rs = queryTaQualityControl(bodyJo.toJSONString(), interfaceId);
            JSONObject jo = JSON.parseObject(rs);
            String code = jo.getString("code");
            String msg = jo.getString("msg");
            JSONArray rowsArr = jo.getJSONArray("rows");

            if (!"200".equals(code)) {
                log.error("调用TA质控查询TA6机构信息失败, prodCode={}, code={}, err={}",
                        paramList, code, msg);
                throw new RuntimeException(msg);
            }
            res.addAll(rowsArr);
        }
        return res;
    }

    private String queryTaQualityControl(String body, String interfaceId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-type", "application/json; charset=utf-8");
        ResponseEntity<String> re = RestTemplateUtils
                .post(
                        url,
                        headers,
                        body,
                        String.class
                );
        if (re.getStatusCodeValue() != 200 || re.getBody() == null) {
            try {
                log.error("从TA质控获取" + interfaceId + "信息失败, code={}, msg={}, body={}",
                        re.getStatusCodeValue(),
                        re.getBody(),
                        body
                );
                return null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return re.getBody();
    }

}


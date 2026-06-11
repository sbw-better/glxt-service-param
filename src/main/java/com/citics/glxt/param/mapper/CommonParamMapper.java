package com.citics.glxt.param.mapper;

import java.util.Date;
import java.util.Map;

public interface CommonParamMapper {
    void getSubTableForMatVal(Map<String, Object> formatMap);

    void getLogId(Map<String, Object> logMap);

    Date selectDateParam(String tableName, String id, String s, String columnName);

    String selectParam(String tableName, String id, String s, String columnName);

    int deleteParam(String tableName, String cbhzbszbjzd, String s);

    int insertParam(String tableName, Map<String, String> map, Map<String, String> dateMap, Map<String, String> date8Map);

    int updateParams(String tableName, Long tableId, Map<String, String> paramMap, Map<String, String> dateMap, Map<String, String> date8Map);

    void execSubTableRecord(Map<String, Object> recordMap);
}

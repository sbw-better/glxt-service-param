package com.citics.glxt.common.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultType;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public interface CommonMapper {

    /**
     * 获取表Object字段
     */
    @Select("${sqlStr}")
    @ResultType(value = Map.class)
    Map<String,Object> selectObject(@Param(value = "sqlStr") String sqlStr);

    /**
     * 获取表Array字段
     */
    @Select("${sqlStr}")
    @ResultType(value = List.class)
    List<Map<String,Object>> selectArray(@Param(value = "sqlStr") String sqlStr);

    /**
     * 获取表Array字段
     */
    @Select("${sqlStr}")
    @ResultType(value = java.util.LinkedHashMap.class)
    List<LinkedHashMap<String,Object>> selectArrayAsc(@Param(value = "sqlStr") String sqlStr);

    /**
     * 获取Long
     */
    @Select("${sqlStr}")
    @ResultType(value = Long.class)
    Long selectLong(@Param(value = "sqlStr") String sqlStr);

    /**
     * 获取String
     */
    @Select("${sqlStr}")
    @ResultType(value = String.class)
    String selectString(@Param(value = "sqlStr") String sqlStr);

    /**
     * DDL全语句
     */
    @Update("${sqlStr}")
    void ddlSqlExecute(@Param(value = "sqlStr") String sqlStr);

    /**
     * DDL新增列
     */
    @Update("alter table ${tableName} add ${columnName} ${columnType}")
    void addColumn(@Param(value = "tableName") String tableName, @Param(value = "columnName") String columnName, @Param(value = "columnType") String columnType);

    /**
     * DDL修改列名
     */
    @Update("alter table ${tableName} rename column ${oldColumnName} to ${newColumnName}")
    void renameColumn(@Param(value = "tableName") String tableName, @Param(value = "oldColumnName") String oldColumnName,
                      @Param(value = "newColumnName") String newColumnName);

    /**
     * DDL修改列类型
     */
    @Update("alter table ${tableName} modify ${columnName} ${columnType}")
    void modifyColumn(@Param(value = "tableName") String tableName, @Param(value = "columnName") String columnName, @Param(value = "columnType") String columnType);

    /**
     * DDL删除列
     */
    @Update("alter table ${tableName} drop column ${columnName}")
    void dropColumn(@Param(value = "tableName") String tableName, @Param(value = "columnName") String columnName);

}


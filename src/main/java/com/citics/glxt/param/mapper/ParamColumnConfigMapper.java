package com.citics.glxt.param.mapper;

import com.citics.glxt.param.domain.ParamColumnConfig;

public interface ParamColumnConfigMapper {
    ParamColumnConfig selectByColumn(String tableName, String columnName);
}

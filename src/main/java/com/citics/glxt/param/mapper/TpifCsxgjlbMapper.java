package com.citics.glxt.param.mapper;

import com.citics.glxt.param.domain.ParamChange;

public interface TpifCsxgjlbMapper {
    ParamChange selectByPrimaryKey(Long id);

    Long checkLastUpdate(ParamChange paramChange);
}

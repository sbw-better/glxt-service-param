package com.citics.glxt.param.mapper;

import com.citics.glxt.param.domain.ParamChange;
import com.citics.glxt.param.model.dto.ParamChangeDto;

import java.util.List;

public interface TpifCsxjglbMapper {
    List<ParamChange> selectByDto(ParamChangeDto dto);
}

package com.citics.glxt.param.service;

import com.citics.glxt.common.result.ResultModel;
import com.citics.glxt.param.model.dto.ParamChangeDto;

public interface ParamChangeService {
    ResultModel<?> checkRevertParam(ParamChangeDto dto);

    ResultModel<?> revertParam(ParamChangeDto dto);
}

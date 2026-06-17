package com.citics.glxt.param.service;

import com.citics.glxt.common.result.ResultModel;
import com.citics.glxt.param.model.dto.ParamChangeDto;

public interface ParamChangeService {
    ResultModel<?> selectParamChangeList(ParamChangeDto dto);

    ResultModel<?> checkRevertParam(ParamChangeDto dto);

    ResultModel<?> revertParam(ParamChangeDto dto);

    ResultModel<?> batchRevertParam(ParamChangeDto dto);
}

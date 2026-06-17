package com.citics.glxt.param.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;


@Data
public class CheckCommonVo {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long id;
    private Integer status;
    private String content;
}

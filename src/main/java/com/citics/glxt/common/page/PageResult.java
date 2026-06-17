package com.citics.glxt.common.page;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回结果
 */
@Data
@ApiModel("分页查询结果")
public class PageResult implements Serializable {
    private int pageNum;
    private int pageSize;
    private Long totalSize;
    private int totalPages;
    private List<?> content;
}

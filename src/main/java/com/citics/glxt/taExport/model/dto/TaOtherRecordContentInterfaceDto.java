package com.citics.glxt.taExport.model.dto;

import com.citics.glxt.common.page.PageRequest;
import lombok.Data;

import java.util.List;

@Data
public class TaOtherRecordContentInterfaceDto extends PageRequest {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Long id;

    /**
     * IDs
     */
    private List<Long> ids;

    /**
     * tempName
     */
    private Long tempName;

    /**
     * 主表ID
     */
    private Long tpifQtlxtzId;

    /**
     * 主表IDs
     */
    private List<Long> tpifQtlxtzIds;

}


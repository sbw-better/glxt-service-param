package com.citics.glxt.taExport.model.dto;

import com.citics.glxt.common.page.PageRequest;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class TaOtherRecordDto extends PageRequest {

    private static final long serialVersionUID = 1L;

    /**
     * 是否异步
     */
    private Integer async;

    /**
     * ID
     */
    private Long id;

    /**
     * IDs
     */
    private List<Long> ids;

    /**
     * 模板所属菜单
     */
    private Long mbsscd;

    /**
     * 模板名称
     */
    private Long mbmc;

    /**
     * 同步方式
     */
    private Long tbfs;

    /**
     * 业务日期
     */
    private Date ywrq;

    /**
     * 展示内容
     */
    private String content;

    /**
     * 生成时间
     */
    private Date scsj;

    /**
     * 同步状态
     */
    private Long tbzt;

    /**
     * 同步状态
     */
    private List<Long> tbztList;

    /**
     * 同步状态
     */
    private List<Long> tbztNotIn;

    /**
     * 同步时间
     */
    private Date tbsj;

    /**
     * 同步人
     */
    private Long tbr;

    /**
     * 唯一ID
     */
    private String uniqueKey;

    /**
     * 清算批次List
     */
    private List<Long> qspcList;

    /**
     * 核对结果
     */
    private List<String> checkResultList;

    private Long createBy;

}

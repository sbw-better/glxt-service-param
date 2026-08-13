package com.citics.glxt.common.mapper;

import org.apache.ibatis.annotations.Select;
import java.util.Date;

public interface WorkDayMapper {

    /**
     * 查询间隔offset日的工作日（大陆）
     */
    @Select("SELECT FUNC_PIF_JYRL_QJGGZR(#{workday,mode=IN},#{offset,mode=IN},1) FROM DUAL")
    Date getWorkDay(Date workday, Integer offset);

    /**
     * 查询间隔offset日的工作日（香港）
     */
    @Select("SELECT FUNC_PIF_JYRL_QJGGZR(#{workday,mode=IN},#{offset,mode=IN},2) FROM DUAL")
    Date getOverseasWorkDay(Date workday, Integer offset);

    /**
     * 查询某日是否为节假日（大陆）
     */
    @Select("SELECT FUNC_PIF_JYRL_JJRPD(#{date,mode=IN}, 1) FROM DUAL")
    Integer checkWorkDay(Date date);

    /**
     * 查询某日是否为节假日（香港）
     */
    @Select("SELECT FUNC_PIF_JYRL_JJRPD(#{date,mode=IN}, 2) FROM DUAL")
    Integer checkOverseasWorkDay(Date date);

}


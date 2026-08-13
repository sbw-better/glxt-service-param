package com.citics.glxt.common.utils.service;

import com.citics.glxt.common.service.CommonService;
import lombok.extern.slf4j.Slf4j;
import javax.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

@Slf4j
@Component
public class ServiceUtil {

    @Resource
    private CommonService commonService;

    @Resource
    private static ServiceUtil serviceUtil;

    @PostConstruct
    public void init() {
        serviceUtil = this;
    }

    public static CommonService getCommonService() {
        return serviceUtil.commonService;
    }

}


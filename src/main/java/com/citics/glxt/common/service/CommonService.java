package com.citics.glxt.common.service;

import com.citics.glxt.common.domain.Dictionary;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

public interface CommonService {
    String convertByDicExp(String propertyValue, String converterExp);
    List<Dictionary> getDicList(Map<String,Object> param);

    /**
     * 内部对象解析
     */
    String convertByObjExp(String propertyValue, String converterExp);

    Boolean sftpUpload(String src, String dst, String encoding);
    Boolean sftpUpload(String src, String host, Integer port, String username, String password, String dst, String encoding);

}

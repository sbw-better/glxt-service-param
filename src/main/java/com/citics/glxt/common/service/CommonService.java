package com.citics.glxt.common.service;

import com.citics.glxt.common.domain.Dictionary;

import java.util.List;
import java.util.Map;

public interface CommonService {
    String convertByDicExp(String propertyValue, String converterExp);
    List<Dictionary> getDicList(Map<String,Object> param);
}

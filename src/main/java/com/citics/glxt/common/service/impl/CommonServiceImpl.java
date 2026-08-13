package com.citics.glxt.common.service.impl;

import com.citics.glxt.common.domain.Dictionary;
import com.citics.glxt.common.mapper.DictionaryMapper;
import com.citics.glxt.common.service.CommonService;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommonServiceImpl implements CommonService {

    @Resource
    private DictionaryMapper dictionaryMapper;

    /**
     * 根据FLDM解析字典值
     */
    @Override
    public String convertByDicExp(String propertyValue, String converterExp)
    {
        Map<String, Object> param = new HashMap<>();
        param.put("fldm", converterExp);
        String[] ibms = propertyValue.trim().split(";");
        if (StringUtils.isEmpty(ibms)) {
            return "";
        }
        param.put("ibm", ibms);
        List<Dictionary> dictionaryList = getDicList(param);
        Map<Integer, String> map = new HashMap<>();
        for (Dictionary dictionary : dictionaryList) {
            map.put(dictionary.getIbm(), dictionary.getNote());
        }
        StringBuilder result = new StringBuilder();
        for (String ibm : ibms) {
            if (result.length() > 0) {
                result.append(";");
            }
            if (StringUtils.isEmpty(ibm) || StringUtils.isEmpty(map.get(Integer.valueOf(ibm))))
            {
                result.append(ibm);
            }
            else
            {
                result.append(map.get(Integer.valueOf(ibm)));
            }
        }
        return StringUtils.isEmpty(result.toString()) ? "" : result.toString();
    }

    @Override
    public List<Dictionary> getDicList(Map<String, Object> param)
    {
        List<Dictionary> dictionaryList = dictionaryMapper.selectDictionary(param);
        return dictionaryList;
    }

}

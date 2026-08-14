package com.citics.glxt.common.service.impl;

import com.citics.glxt.common.domain.Dictionary;
import com.citics.glxt.common.mapper.DictionaryMapper;
import com.citics.glxt.common.service.CommonService;
import com.citics.glxt.common.utils.file.SftpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Slf4j
@Service
public class CommonServiceImpl implements CommonService {

    @Value("${common.file.common.ftp}")
    private String ftpCommonPath;

    @Value("${common.glxt.word2pdf_url}")
    private String word2pdfUrl;

    // 主要sftp地址
    @Value("${common.sftp.host1.host}")
    private String sftp1Host;

    @Value("${common.sftp.host1.port}")
    private String sftp1Port;

    @Value("${common.sftp.host1.username}")
    private String sftp1Username;

    @Value("${common.sftp.host1.password}")
    private String sftp1Password;

    // 备用sftp地址
    @Value("${common.sftp.host2.host}")
    private String sftp2Host;

    @Value("${common.sftp.host2.port}")
    private String sftp2Port;

    @Value("${common.sftp.host2.username}")
    private String sftp2Username;

    @Value("${common.sftp.host2.password}")
    private String sftp2Password;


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

    /**
     * 根据内部对象解析展示值
     */
    @Override
    public String convertByObjExp(String propertyValue, String converterExp)
    {
        String[] convertSource = converterExp.split(",");
        String tableName = "";
        String display = "";
        String displayMore = null;
        String key = "ID";
        String split = ";";
        for (String item : convertSource)
        {
            String[] itemArray = item.split(":");
            switch (itemArray[0])
            {
                case "table":
                    tableName = itemArray[1];
                    break;
                case "display":
                    display = itemArray[1];
                    break;
                case "displayMore":
                    displayMore = itemArray[1];
                    break;
                case "key":
                    key = itemArray[1];
                    break;
                case "split":
                    split = itemArray[1];
                    break;
            }
        }
        String[] keyVals = propertyValue.trim().split(",");
        if (StringUtils.isEmpty(keyVals)) {
            return "";
        }

        List<Dictionary> dictionaryList = dictionaryMapper.selectDisplayValueByKey(display, tableName, key, keyVals);
        List<Dictionary> dictionaryMoreList = null;
        if (!StringUtils.isEmpty(displayMore)) {
            dictionaryMoreList = dictionaryMapper.selectDisplayValueByKey(displayMore, tableName, key, keyVals);
        }
        Map<String, String> map = new HashMap<>();
        for (Dictionary dictionary : dictionaryList) {
            map.put(dictionary.getCbm(), dictionary.getNote());
            if (!StringUtils.isEmpty(displayMore)) {
                for (Dictionary dicMore : dictionaryMoreList) {
                    if (dicMore.getCbm().equals(dictionary.getCbm())) {
                        map.put(dictionary.getCbm(), dictionary.getNote()+" "+dicMore.getNote());
                    }
                }
            }
        }

        StringBuilder result = new StringBuilder();
        for (String keyVal : keyVals) {
            if (result.length() > 0) {
                result.append(split);
            }
            if (StringUtils.isEmpty(keyVal) || StringUtils.isEmpty(map.get(keyVal))) {
                result.append(keyVal);
            }
            else {
                result.append(map.get(keyVal));
            }
        }
        return StringUtils.isEmpty(result.toString()) ? "" : result.toString();
    }

    @Override
    public Boolean sftpUpload(String src, String dst, String encoding) {
        Integer ftpPort = Integer.valueOf(sftp1Port);
        Boolean uploadStatus = sftpUpload(src, sftp1Host, ftpPort, sftp1Username, sftp1Password, dst, encoding);
        if (!uploadStatus) {
            ftpPort = Integer.valueOf(sftp2Port);
            uploadStatus = sftpUpload(src, sftp2Host, ftpPort, sftp2Username, sftp2Password, dst, encoding);
        }
        return uploadStatus;
    }

    /**
     * 通用sftp上传
     */
    @Override
    public Boolean sftpUpload(String src, String host, Integer port, String username, String password, String dst, String encoding) {
        log.info("sftp connect, src={}, host={}, port={}, username={}, filepath={}, encoding={}", src, host, port, username, dst, encoding);
        if (StringUtils.isEmpty(host) || null == port || StringUtils.isEmpty(src) || StringUtils.isEmpty(dst)) {
            log.error("sftp通用上传未传入所有基本参数, host={}:{}, username={}, src={}, dst={}, encoding={}", host, port, username, src, dst, encoding);
            return false;
        }

        SftpUtil sftpUtil = null;
        try {
            sftpUtil = SftpUtil.create(host, port);
            sftpUtil.connect(username, password, encoding);
            dst = dst.replace("\\", "/");
            String parentPath = dst.substring(0, dst.lastIndexOf("/"));
            if (!sftpUtil.isDirExist(parentPath)) {
                sftpUtil.createDir(parentPath);
            }
            sftpUtil.upload(src, dst);
        } catch (Exception e) {
            log.error("sftp上传失败, err={}, host={}:{}, username={}, src={}, dst={}, encoding={}", e.getMessage(), host, port, username, src, dst, encoding);
            e.printStackTrace();
            return false;
        } finally {
            sftpUtil.disconnect();
        }
        return true;
    }
}

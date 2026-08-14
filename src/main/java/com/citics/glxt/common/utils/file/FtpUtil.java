package com.citics.glxt.common.utils.file;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Data
@Slf4j
public class FtpUtil {

    public static final int imageCutSize = 300;

    private String host;
    private int port;
    private String encoding;

    private FTPClient ftpClient = null;


    private FtpUtil(String host, int port, String encoding){
        this.host = host;
        this.port = port;
        this.encoding = encoding;
    }

    public static FtpUtil create(String host, int port, String encoding) {
        return new FtpUtil(host, port, encoding);
    }

    public Boolean connect(String userName, String password) {
        log.info("connect to ftp. host={}", host+":"+port);
        int reply;
        try {
            ftpClient = new FTPClient();
            ftpClient.connect(host, port);
            ftpClient.login(userName, password);
            reply = ftpClient.getReplyCode();
            System.out.println(reply+" "+ Arrays.toString(ftpClient.getReplyStrings()) + " "+ftpClient.getReplyString());
            if (!FTPReply.isPositiveCompletion(reply)) {
                ftpClient.disconnect();
                log.error("connectToServer FTP server refused connection. host={}, username={}", host+":"+port, userName);
                return false;
            }
            if (encoding == null || "".equals(encoding)) {
                encoding = FTP.DEFAULT_CONTROL_ENCODING;
            } else if ("GBK".equals(encoding) || "gbk".equals(encoding)) {
                encoding = "GBK";
            } else if ("UTF-8".equals(encoding)) {
                encoding = "UTF-8";
            }

            ftpClient.setControlEncoding(encoding);
            ftpClient.enterLocalPassiveMode();
            setFileType(FTP.BINARY_FILE_TYPE);

        } catch (FTPConnectionClosedException ex) {
            log.error("没有连接数! there are too many connected users,please try later. host={}, username={}, err={}", host+":"+port, userName, ex.getMessage());
            ex.printStackTrace();
            return false;
        } catch (Exception e) {
            log.error("登录ftp服务器失败. host={}, username={}, err={}", host+":"+port, userName, e.getMessage());
            e.printStackTrace();
            return false;
        }
        return true;
    }

    private void setFileType(int fileType) {
        try {
            ftpClient.setFileType(fileType);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("ftp设置传输文件的类型时失败！");
        }
    }

    //上传
    public boolean upload(String src, String dst) {
        boolean flag = true;
        InputStream is = null;
        try {
            int reply = ftpClient.getReplyCode();
            if (!FTPReply.isPositiveCompletion(reply)) {
                ftpClient.disconnect();
                throw new IOException("failed to connect to the FTP Server:" + host);
            }

            is = new FileInputStream(new File(src));
            File file = new File(dst);
            String dirname = file.getParent().replace("\\", "/");
            createDirectory(dirname);
            ftpClient.changeWorkingDirectory(dirname);
            flag = ftpClient.storeFile(new String(file.getName().getBytes(encoding), StandardCharsets.ISO_8859_1), is);
            is.close();

            // 输出操作结果信息
            if (flag) {
                log.info("uploadToFtp INFO: upload file to ftp : succeed. host={}", host+":"+port);
            } else {
                log.error("uploadToFtp INFO: upload file to ftp : failed. host={}", host+":"+port);
            }

        } catch (FTPConnectionClosedException e) {
            e.printStackTrace();
            log.error("ftp连接被关闭. host={}, err={}", host+":"+port, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            flag = false;
            log.error("ftp上传失败. host={}, err={}", host+":"+port, e.getMessage());
        }
        return flag;
    }

    //下载
    public Boolean download(String src, String dst) {
        Boolean flag = false;
        OutputStream os = null;
        try {
            int reply = ftpClient.getReplyCode();
            if (!FTPReply.isPositiveCompletion(reply)) {
                ftpClient.disconnect();
                throw new IOException("failed to connect to the FTP Server:" + host);
            }

            File file = new File(src);
            String dirname = file.getParent().replace("\\", "/");
            createDirectory(dirname);
            ftpClient.changeWorkingDirectory(dirname);
            FTPFile[] ftpFiles = ftpClient.listFiles();
            for (FTPFile ftpfile : ftpFiles) {
                if (file.getName().equals(ftpfile.getName())) {
                    File localFile = new File(dst);
                    if (!localFile.getParentFile().exists()) {
                        localFile.getParentFile().mkdirs();
                    }
                    os = new FileOutputStream(localFile);
                    ftpClient.retrieveFile(new String(file.getName().getBytes(encoding), StandardCharsets.ISO_8859_1), os);
                    flag = true;
                    os.close();
                }
            }

        } catch (FTPConnectionClosedException e) {
            e.printStackTrace();
            log.error("ftp连接被关闭. host={}, err={}", host+":"+port, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ftp下载失败. host={}, err={}", host+":"+port, e.getMessage());
            flag = false;
        }
        return flag;
    }

    public void closeConnect() {
        try {
            if (ftpClient != null) {
                ftpClient.logout();
                ftpClient.disconnect();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ftp连接关闭失败！ err={}", e.getMessage());
        }
    }

    public boolean existFile(String filePath) throws IOException {
        boolean flag = false;

        File file = new File(filePath);
        String dirname = file.getParent().replace("\\", "/");
        createDirectory(dirname);
        ftpClient.changeWorkingDirectory(dirname);

        FTPFile[] ftpFiles = ftpClient.listFiles();
        for (FTPFile ftpFile : ftpFiles) {
            if (file.getName().equals(ftpFile.getName())) {
                flag = true;
                break;
            }
        }
        return flag;
    }

    public void createDirectory(String pathName) throws IOException {
        pathName = new String(pathName.getBytes(), FTP.DEFAULT_CONTROL_ENCODING);
        if(!ftpClient.changeWorkingDirectory(pathName)) {
            String[] dirs = pathName.split("/");
            //创建目录
            if (!ftpClient.changeWorkingDirectory("/")) {
                throw new RuntimeException("进入主目录失败");
            }
            for (String dir : dirs) {
                if (null == dir || "".equals(dir)) continue;
                //判断是否存在目录
                if (!ftpClient.changeWorkingDirectory(dir)) {
                    log.info("不存在的FTP目录为：{}", dir);
                    //不存在则创建
                    if (!ftpClient.makeDirectory(dir)) {
                        throw new RuntimeException("子目录创建失败");
                    }
                    //进入新创建的目录
                    ftpClient.changeWorkingDirectory(dir);
                }
            }
        }
    }


}

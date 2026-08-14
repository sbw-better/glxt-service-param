package com.citics.glxt.common.poi;

import com.citics.glxt.common.utils.file.ToolUtil;

import java.io.*;
import java.util.List;
import java.util.UUID;

public class TxtUtil {

    /**
     * List列表写入TXT文件
     */
    public static String listToTxtByName(String fileName, List<String> messageList) throws IOException {
        String newFileName = encodingFilename(fileName);
        listToTxt(getAbsoluteFile(newFileName), messageList);
        return newFileName;
    }

    /**
     * 编码文件名
     */
    private static String encodingFilename(String filename) {
        filename = UUID.randomUUID().toString() + "_" + filename + ".txt";
        return filename;
    }

    /**
     * 获取下载路径
     *
     * @param filename 文件名称
     */
    private static String getAbsoluteFile(String filename) {
        String downloadPath = ToolUtil.getDownloadPath() + filename;
        File desc = new File(downloadPath);
        if (!desc.getParentFile().exists()) {
            desc.getParentFile().mkdirs();
        }
        return downloadPath;
    }

    /**
     * List列表写入TXT文件
     */
    public static void listToTxt(String filePath, List<String> messageList) throws IOException {
        FileOutputStream fos = null;
        PrintWriter pw = null;
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                file.createNewFile();
            }
            fos = new FileOutputStream(filePath);
            pw = new PrintWriter(fos);
            for (String message : messageList) {
                pw.println(message);
            }
        } catch (IOException e) {
            throw e;
        } finally {
            if (pw != null) {
                pw.close();
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        }
    }


    /**
     *文件内容查找
     * @param filePath  文件名称
     * @param matcher   匹配串
     */
    public static boolean findFileContent(String filePath, String matcher) {
        ///定义一个随机访问文件类的对象
        RandomAccessFile raf = null;
        try {
            //初始化对象，以"r"(读方式)访问文件
            raf = new RandomAccessFile(filePath, "r");
            //临时变量，存放每次读出来的文件内容
            String line = null;
            //循环读出文件内容
            while ((line = raf.readLine()) != null) {
                // 若存在内容
                if (line.contains(matcher)) {
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (raf != null) {
                try {
                    raf.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    /**
     *文件修改
     * @param filePath  文件名称
     * @param matcher   匹配串
     * @param op        操作  1|上一行整行替换 2|上一行插入 3|本行替换匹配串 4|本行替换整行 5|下一行整行替换 6|下一行插入
     * @param insertStr 插入串
     * 注意，临时文件夹是因为插入内容包含换行时会覆盖原有内容报错，所以需要将内容先保存再插到最后
     */
    public static void modifyFileContent(String filePath, String matcher, Integer op, String insertStr) {
        ///定义一个随机访问文件类的对象
        RandomAccessFile raf = null;
        try {
            //创建一个临时文件来保存插入点后的数据
            File tmp = File.createTempFile("tmp", null);
            FileOutputStream tmpOut = new FileOutputStream(tmp);
            FileInputStream tmpIn = new FileInputStream(tmp);

            //初始化对象，以"rw"(读写方式)访问文件
            raf = new RandomAccessFile(filePath, "rw");
            //临时变量，存放每次读出来的文件内容
            String line = null;
            // 记住上一次的偏移量
            long beforeLastPoint = 0;
            long lastPoint = 0;

            //循环读出文件内容
            while ((line = raf.readLine()) != null) {
                long point = raf.getFilePointer();
                // 若存在需要替换的内容
                if (line.contains(matcher)) {
                    String newStr = line;
                    // 文件当前偏移量 返回文件记录指针的当前位置
                    long insertPoint = point;
                    long tmpPoint = point;

                    if (op == 1) {
                        insertPoint = beforeLastPoint;
                        tmpPoint = lastPoint;
                        newStr = insertStr + "\n";
                    }
                    // 上一行插入
                    else if (op == 2) {
                        insertPoint = lastPoint;
                        tmpPoint = lastPoint;
                        newStr = insertStr + "\n";
                    }
                    // 本行替换匹配串
                    else if (op == 3) {
                        insertPoint = lastPoint;
                        newStr = line.replace(matcher, insertStr) + "\n";
                    }
                    // 本行替换整行
                    else if (op == 4) {
                        insertPoint = lastPoint;
                        newStr = insertStr + "\n";
                    }
                    // 下一行整行替换
                    else if (op == 5) {
                        line = raf.readLine();
                        point = raf.getFilePointer();
                        tmpPoint = point;
                        newStr = insertStr + "\n";
                    }
                    // 下一行插入
                    else if (op == 6) {
                        newStr = insertStr + "\n";
                    }
                    else if (op == 100) {
                        line = raf.readLine();
                        point = raf.getFilePointer();
                        String incrementedNumber = incrementNumber(line);
                        tmpPoint = point;
                        newStr = incrementedNumber + "\n";
                    }

                    //--------下面代码将插入点后的内容读入临时文件中保存--------
                    raf.seek(tmpPoint);
                    byte[] bbuf = new byte[64];
                    //用于保存实际读取的字节数
                    int hasRead = 0;
                    //使用循环方式读取插入点后的数据
                    while ((hasRead = raf.read(bbuf)) > 0) {
                        //将读取的数据写入临时文件
                        tmpOut.write(bbuf, 0, hasRead);
                    }

                    //--------下面代码插入内容--------
                    //把文件记录指针重新定位到pos位置
                    raf.seek(insertPoint);
                    //追加需要插入的内容
                    raf.writeBytes(newStr);
                    //追加临时文件中的内容
                    while ((hasRead = tmpIn.read(bbuf)) > 0) {
                        raf.write(bbuf, 0, hasRead);
                    }
                    // 截断文件
                    raf.setLength(raf.getFilePointer());
                }
                if (lastPoint > 0) {
                    beforeLastPoint = lastPoint;
                }
                lastPoint = point;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (raf != null) {
                try {
                    raf.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static String incrementNumber(String originalNumber) {
        // 1. 去掉前导零，将字符串转换为数值
        int number = Integer.parseInt(originalNumber);
        // 2. 数值加一
        number++;
        // 3. 确定原始字符串的长度
        int length = originalNumber.length();
        // 4. 将加一后的数值转换回字符串，并保持原来的位数
        // 创建格式化字符串
        String format = "%0" + length + "d";
        // 格式化输出
        return String.format(format, number);
    }

}

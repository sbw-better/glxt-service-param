package com.citics.glxt.common.utils.file;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;

import java.io.*;
import java.nio.charset.Charset;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


public class ZipUtil {

    private static final Charset DEFAULT_CHARSET = Charset.defaultCharset();


    /**
     * 判断压缩文件保存的路径是否为源文件路径的子文件夹，如果是，则抛出异常（防止无限递归压缩的发生）
     *
     * @param zipFile 压缩后的产生的文件路径
     * @param srcFiles 被压缩的文件或目录
     */
    private static void validateFiles(File zipFile, File... srcFiles) throws Exception {
        if (zipFile.isDirectory()) {
            throw new Exception(StrUtil.format("Zip file [{}] must not be a directory !", zipFile.getAbsoluteFile()));
        }

        for (File srcFile : srcFiles) {
            if (null == srcFile) {
                continue;
            }
            if (false == srcFile.exists()) {
                throw new Exception(StrUtil.format("File [{}] not exist!", srcFile.getAbsolutePath()));
            }

            try {
                final File parentFile = zipFile.getCanonicalFile().getParentFile();
                // 压缩文件不能位于被压缩的目录内
                if (srcFile.isDirectory() && parentFile.getCanonicalPath().contains(srcFile.getCanonicalPath())) {
                    throw new Exception(StrUtil.format("Zip file path [{}] must not be the child directory of [{}] !",
                            zipFile.getCanonicalPath(), srcFile.getCanonicalPath()));
                }
            } catch (IOException e) {
                throw new Exception(e);
            }
        }
    }

    /**
     * 获得 {@link ZipOutputStream}
     *
     * @param zipFile 压缩文件
     * @param charset 编码
     * @return {@link ZipOutputStream}
     */
    private static ZipOutputStream getZipOutputStream(File zipFile, Charset charset) throws FileNotFoundException {
        return getZipOutputStream(new BufferedOutputStream(new FileOutputStream(zipFile)), charset);
    }

    /**
     * 获得 {@link ZipOutputStream}
     *
     * @param out 压缩文件流
     * @param charset 编码
     * @return {@link ZipOutputStream}
     */
    private static ZipOutputStream getZipOutputStream(OutputStream out, Charset charset) {
        return new ZipOutputStream(out);
    }

    /**
     * 递归压缩文件夹<br>
     * srcRootDir 决定了路径截取的位置，例如：<br>
     * file的路径为d:/a/b/c/d.txt，srcRootDir为d:/a/b，则压缩后的文件与目录为结构为c/d.txt
     *
     * @param out 压缩文件存储对象
     * @param srcRootDir 被压缩的文件夹根目录
     * @param file 当前递归压缩的文件或目录对象
     * @param filter 文件过滤器，通过实现此接口，自定义要过滤的文件（过滤掉哪些文件或文件夹不加入压缩）
     * @throws Exception IO异常
     */
    private static void zip(File file, String srcRootDir, ZipOutputStream out, FileFilter filter) throws Exception {
        if (null == file || (null != filter && false == filter.accept(file))) {
            return;
        }

        final String subPath = subPath(srcRootDir, file);
        if (file.isDirectory()) {
            // 如果是目录，则压缩目录中的文件或子目录
            final File[] files = file.listFiles();
            if (ArrayUtil.isEmpty(files) && StrUtil.isNotEmpty(subPath)) {
                // 加入目录，只有空目录时才加入目录，非空时会在创建文件时自动添加父级目录
                addDir(subPath, out);
            }
            // 压缩目录下的子文件或目录
            for (File childFile : files) {
                zip(childFile, srcRootDir, out, filter);
            }
        } else {
            // 如果是文件或其它符号，则直接压缩该文件
            addFile(file, subPath, out);
        }
    }


    /**
     * 对文件或文件目录进行压缩<br>
     * 使用默认UTF‑8编码
     *
     * @param zipFile 生成的Zip文件，包括文件名。注意：zipPath不能是srcPath路径下的子文件夹
     * @param withSrcDir 是否包含被打包目录，只针对压缩目录有效。若为false，则只压缩目录下的文件或目录，为true则将本目录也压缩
     * @param srcFiles 要压缩的源文件或目录。
     * @return 压缩文件
     * @throws Exception IO异常
     */
    public static File zip(File zipFile, boolean withSrcDir, File... srcFiles) throws Exception {
        return zip(zipFile, DEFAULT_CHARSET, withSrcDir, srcFiles);
    }

    /**
     * 对文件或文件目录进行压缩
     *
     * @param zipFile 生成的Zip文件，包括文件名。注意：zipPath不能是srcPath路径下的子文件夹
     * @param charset 编码
     * @param withSrcDir 是否包含被打包目录，只针对压缩目录有效。若为false，则只压缩目录下的文件或目录，为true则将本目录也压缩
     * @param srcFiles 要压缩的源文件或目录。如果压缩一个文件，则为该文件的全路径；如果压缩一个目录，则为该目录的顶层目录路径
     * @return 压缩文件
     * @throws Exception IO异常
     */
    public static File zip(File zipFile, Charset charset, boolean withSrcDir, File... srcFiles) throws Exception {
        return zip(zipFile, charset, withSrcDir, null, srcFiles);
    }

    /**
     * 对文件或文件目录进行压缩
     *
     * @param zipFile 生成的Zip文件，包括文件名。注意：zipPath不能是srcPath路径下的子文件夹
     * @param charset 编码
     * @param withSrcDir 是否包含被打包目录，只针对压缩目录有效。若为false，则只压缩目录下的文件或目录，为true则将本目录也压缩
     * @param filter 文件过滤器，通过实现此接口，自定义要过滤的文件（过滤掉哪些文件或文件夹不加入压缩）
     * @param srcFiles 要压缩的源文件或目录。如果压缩一个文件，则为该文件的全路径；如果压缩一个目录，则为该目录的顶层目录路径
     * @return 压缩文件
     * @throws Exception IO异常
     * @since 4.6.5
     */
    public static File zip(File zipFile, Charset charset, boolean withSrcDir, FileFilter filter, File... srcFiles) throws Exception {
        validateFiles(zipFile, srcFiles);
        ZipOutputStream out = null;
        try{
            out = getZipOutputStream(zipFile, charset);
            String srcRootDir;
            for (File srcFile : srcFiles) {
                if (null == srcFile) {
                    continue;
                }
                // 如果只是压缩一个文件，则需要截取该文件的父目录
                srcRootDir = srcFile.getCanonicalPath();
                if (srcFile.isFile() || withSrcDir) {
                    // 若是文件，则将父目录完整路径都截取掉；若设置包含目录，则将上级目录全部截取掉，保留本目录名
                    srcRootDir = srcFile.getCanonicalFile().getParentFile().getCanonicalPath();
                }
                // 调用递归压缩方法进行目录或文件压缩
                zip(srcFile, srcRootDir, out, filter);
            }
        } catch (IOException e) {
            throw new Exception(e);
        } finally{
            if(null != out){
                try {
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return zipFile;
    }


    public static File zip(String zipFileName, List<String> fileNames) throws Exception {
        String filePath = ToolUtil.getDownloadPath();
        File zipFile = new File(filePath + zipFileName);
        File[] files = new File[20];
        for (int i = 0; i < fileNames.size(); i++) {
            String fileName = fileNames.get(i);
            File file = new File(filePath + fileName);
            files[i] = file;
        }
        return zip(zipFile, false, files);
    }

    /**
     * 获得相对子路径
     * <p>
     * 栗子：
     * <pre>
     * dirPath: d:/aaa/bbb    filePath: d:/aaa/bbb/ccc     =>    ccc
     * dirPath: d:/Aaa/bbb    filePath: d:/aaa/bbb/ccc.txt  =>    ccc.txt
     * </pre>
     *
     * @param rootDir 绝对父路径
     * @param file    文件
     * @return 相对子路径
     */
    public static String subPath(String rootDir, File file) {
        try {
            return subPath(rootDir, file.getCanonicalPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获得相对子路径，忽略大小写
     * <p>
     * 栗子：
     * <pre>
     * dirPath: d:/aaa/bbb    filePath: d:/aaa/bbb/ccc     =>    ccc
     * dirPath: d:/Aaa/bbb    filePath: d:/aaa/bbb/ccc.txt  =>    ccc.txt
     * dirPath: d:/Aaa/bbb    filePath: d:/aaa/bbb/         =>    ""
     * </pre>
     *
     * @param dirPath  父路径
     * @param filePath 文件路径
     * @return 相对子路径
     */
    public static String subPath(String dirPath, String filePath) {
        if (StrUtil.isNotEmpty(dirPath) && StrUtil.isNotEmpty(filePath)) {
            dirPath = StrUtil.removeSuffix(dirPath, "/");
            final String result = StrUtil.removePrefixIgnoreCase(filePath, dirPath);
            return StrUtil.removePrefix(result, "/");
        }
        return filePath;
    }

    /**
     * 添加文件到压缩包
     *
     * @param file 需要压缩的文件
     * @param path 在压缩文件中的路径
     * @param out  压缩文件存储对象
     * @throws Exception IO异常
     * @since 4.0.5
     */
    private static void addFile(File file, String path, ZipOutputStream out) throws Exception {
        addFile(new BufferedInputStream(new FileInputStream(file)), path, out);
    }

    /**
     * 添加文件流到压缩包，添加后关闭流
     *
     * @param in   需要压缩的输入流
     * @param path 压缩的路径
     * @param out  压缩文件存储对象
     * @throws Exception IO异常
     */
    private static void addFile(InputStream in, String path, ZipOutputStream out) throws Exception {
        if (null == in) {
            return;
        }
        try {
            out.putNextEntry(new ZipEntry(path));
            copy(in, out, 4096);
        } catch (IOException e) {
            throw new Exception(e);
        } finally {
            in.close();
            closeEntry(out);
        }
    }

    public static long copy(InputStream in, OutputStream out, int bufferSize) {
        Assert.notNull(in, "InputStream is null !");
        Assert.notNull(out, "OutputStream is null !");
        if (bufferSize <= 0) {
            bufferSize = 4096;
        }

        byte[] buffer = new byte[bufferSize];
        long size = 0;
        try {
            for (int readSize; (readSize = in.read(buffer)) != -1; ) {
                out.write(buffer, 0, readSize);
                size += readSize;
                out.flush();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return size;
    }

    /**
     * 在压缩包中新建目录
     *
     * @param path 压缩的路径
     * @param out  压缩文件存储对象
     * @throws Exception IO异常
     */
    private static void addDir(String path, ZipOutputStream out) throws Exception {
        path = StrUtil.addSuffixIfNot(path, StrUtil.SLASH);
        try {
            out.putNextEntry(new ZipEntry(path));
        } catch (IOException e) {
            throw new Exception(e);
        } finally {
            closeEntry(out);
        }
    }

    /**
     * 关闭当前Entry，继续下一个Entry
     *
     * @param out ZipOutputStream
     */
    private static void closeEntry(ZipOutputStream out) {
        try {
            out.closeEntry();
        } catch (IOException e) {
            // ignore
        }
    }

}

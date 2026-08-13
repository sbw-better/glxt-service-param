package com.citics.glxt.common.poi;

import com.citics.glxt.common.utils.file.ToolUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MultiExcelWithListUtil
{
    private static final Logger log = LoggerFactory.getLogger(MultiExcelWithListUtil.class);

    /**
     * 工作表名称
     */
    private String sheetName;

    /**
     * 导出类型 (1‑EXPORT:导出数据; 2‑IMPORT:导入模板)
     */
    private Integer type;

    /**
     * 工作簿对象
     */
    private Workbook wb;

    /**
     * 工作表对象
     */
    private Sheet sheet;

    /**
     * 工作表序号
     */
    private Integer sheetNo;

    /**
     * 导入导出数据列表
     */
    private List<Map<String, Object>> list;

    /**
     * 表头列表
     */
    private List<String> fields;

    /**
     * 列宽
     */
    private double width = 16;

    /**
     * 行高
     */
    private double height = 14;


    private MultiExcelWithListUtil() {
        createWorkbook();
    }

    public static MultiExcelWithListUtil init() {
        return new MultiExcelWithListUtil();
    }

    public void createSheet(List<Map<String, Object>> list, String sheetName, List<String> fields) {
        if (list == null)
        {
            list = new ArrayList<>();
        }
        this.list = list;
        this.sheetName = sheetName;
        this.fields = fields;
        this.sheetNo = this.sheetNo == null ? 0 : this.sheetNo+1;
        this.type = 1;
        fillExcel();
    }

    public String export(String workbookName) {
        OutputStream out = null;
        try {
            String filename = encodingFilename(workbookName);
            out = new FileOutputStream(getAbsoluteFile(filename));
            wb.write(out);
            return filename;
        }
        catch (Exception e)
        {
            log.error("导出Excel异常", e.getMessage());
            return null;
        }
        finally
        {
            if (wb != null)
            {
                try
                {
                    wb.close();
                }
                catch (IOException e1)
                {
                    e1.printStackTrace();
                }
            }
            if (out != null)
            {
                try
                {
                    out.close();
                }
                catch (IOException e1)
                {
                    e1.printStackTrace();
                }
            }
        }
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     */
    private void fillExcel()
    {
        this.sheet = wb.createSheet();
        // 设置工作表的名称
        wb.setSheetName(sheetNo, sheetName);

        Cell cell = null;
        Row row = sheet.createRow(0);

        // 写入各个字段的列头名称
        for (int i = 0; i < fields.size(); i++)
        {
            String field = fields.get(i);
            cell = row.createCell(i);
            cell.setCellType(CellType.STRING);
            CellStyle cellStyle = wb.createCellStyle();
            cellStyle.setAlignment(HorizontalAlignment.CENTER);
            cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            cellStyle.setBorderBottom(BorderStyle.THIN);
            cellStyle.setBorderLeft(BorderStyle.THIN);
            cellStyle.setBorderRight(BorderStyle.THIN);
            cellStyle.setBorderTop(BorderStyle.THIN);

            Font font = wb.createFont();
            font.setBold(true);
            cellStyle.setFont(font);
            cellStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cellStyle.setWrapText(true);

            sheet.setColumnWidth(i, (int) ((width + 0.72) * 256));
            row.setHeight((short) (height * 20));
            cell.setCellStyle(cellStyle);
            cell.setCellValue(field);
        }
        fillExcelData(row, cell);
    }

    /**
     * 填充excel数据
     * @param row 单元格行
     * @param cell 类型单元格
     */
    private void fillExcelData(Row row, Cell cell)
    {
        CellStyle cs = wb.createCellStyle();
        cs.setAlignment(HorizontalAlignment.CENTER);
        cs.setVerticalAlignment(VerticalAlignment.CENTER);
        cs.setBorderBottom(BorderStyle.THIN);
        cs.setBorderLeft(BorderStyle.THIN);
        cs.setBorderRight(BorderStyle.THIN);
        cs.setBorderTop(BorderStyle.THIN);

        for (int i = 0; i < list.size(); i++)
        {
            row = sheet.createRow(i + 1);
            Map<String, Object> voMap = list.get(i);
            for (int j = 0; j < fields.size(); j++)
            {
                String vo = String.valueOf(voMap.get(fields.get(j)));
                row.setHeight((short) (height * 20));
                cs.setWrapText(true);
                cell = row.createCell(j);
                cell.setCellStyle(cs);
                if (vo == null)
                {
                    cell.setCellValue("");
                    continue;
                }
                cell.setCellType(CellType.STRING);
                cell.setCellValue(vo);
            }
        }
    }

    /**
     * 编码文件名
     */
    private String encodingFilename(String filename)
    {
        filename = UUID.randomUUID().toString() + "_" + filename + ".xlsx";
        return filename;
    }

    /**
     * 获取下载路径
     * @param filename 文件名称
     */
    private String getAbsoluteFile(String filename)
    {
        String downloadPath = ToolUtil.getDownloadPath() + filename;
        File desc = new File(downloadPath);
        if (!desc.getParentFile().exists())
        {
            desc.getParentFile().mkdirs();
        }
        return downloadPath;
    }

    /**
     * 创建一个工作簿
     */
    private void createWorkbook() {
        this.wb = new SXSSFWorkbook(500);
    }
}


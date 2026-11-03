package com.library.seat.util;

import com.library.seat.vo.ReservationVO;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

public final class ExcelUtil {

    private static final String[] HEADERS = {
            "预约号", "学号", "姓名", "区域", "座位", "日期", "时段", "状态", "签到码", "创建时间", "签到时间", "取消时间"
    };

    private ExcelUtil() {
    }

    public static void writeReservations(List<ReservationVO> list, OutputStream out) throws IOException {
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("预约记录");
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle bodyStyle = createBodyStyle(workbook);

            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(24);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (ReservationVO r : list) {
                Row row = sheet.createRow(rowIndex++);
                row.setHeightInPoints(20);
                setCell(row, 0, String.valueOf(r.getId()), bodyStyle);
                setCell(row, 1, r.getStudentNo(), bodyStyle);
                setCell(row, 2, r.getUserName(), bodyStyle);
                setCell(row, 3, r.getAreaName(), bodyStyle);
                setCell(row, 4, r.getSeatNo(), bodyStyle);
                setCell(row, 5, TimeUtils.formatDate(r.getReserveDate()), bodyStyle);
                setCell(row, 6, r.getTimeRange(), bodyStyle);
                setCell(row, 7, r.getStatusText(), bodyStyle);
                setCell(row, 8, r.getCheckinCode(), bodyStyle);
                setCell(row, 9, TimeUtils.format(r.getCreateTime()), bodyStyle);
                setCell(row, 10, TimeUtils.format(r.getSignTime()), bodyStyle);
                setCell(row, 11, TimeUtils.format(r.getCancelTime()), bodyStyle);
            }

            int[] widths = {10, 14, 12, 18, 10, 12, 16, 10, 10, 18, 18, 18};
            for (int i = 0; i < widths.length; i++) {
                sheet.setColumnWidth(i, widths[i] * 256);
            }
            sheet.createFreezePane(0, 1);
            workbook.write(out);
        }
    }

    private static void setCell(Row row, int index, String value, CellStyle style) {
        Cell cell = row.createCell(index);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }

    private static CellStyle createHeaderStyle(SXSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_GREEN.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private static CellStyle createBodyStyle(SXSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
}

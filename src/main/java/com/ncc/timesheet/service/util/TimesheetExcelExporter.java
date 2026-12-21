package com.ncc.timesheet.service.util;

import com.ncc.timesheet.entity.TimesheetEntry;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Service
@RequiredArgsConstructor
public class TimesheetExcelExporter {
    final ObjectProvider<TimesheetExportJob> provider;

    static final String[] HEADERS = {
            "id", "user-email", "project-name", "task-name", "work-date", "work-time",
            "note", "working-type", "status", "submitted-at", "approved-by", "approved-at",
            "reject-reason", "created-at", "updated-at"
    };

    public void export(HttpServletResponse response, List<TimesheetEntry> entries, Integer month, Integer year) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            XSSFSheet sheet = workbook.createSheet("Timesheet Entry");
            CellStyle headerStyle = createStyle(workbook, true);
            CellStyle dataStyle = createStyle(workbook, false);

            Row header = sheet.createRow(0);
            for (int column = 0; column < HEADERS.length; column++) {
                createCell(header, column, HEADERS[column], headerStyle);
            }

            int rowNumber = 1;
            for (TimesheetEntry entry : entries) {
                Row row = sheet.createRow(rowNumber++);
                int column = 0;
                createCell(row, column++, entry.getId(), dataStyle);
                createCell(row, column++, entry.getUser() == null ? null : entry.getUser().getEmail(), dataStyle);
                createCell(row, column++, entry.getProject() == null ? null : entry.getProject().getName(), dataStyle);
                createCell(row, column++, entry.getTask() == null ? null : entry.getTask().getName(), dataStyle);
                createCell(row, column++, entry.getWorkDate(), dataStyle);
                createCell(row, column++, entry.getHours(), dataStyle);
                createCell(row, column++, entry.getNote(), dataStyle);
                createCell(row, column++, entry.getWorkingType(), dataStyle);
                createCell(row, column++, entry.getStatus(), dataStyle);
                createCell(row, column++, entry.getSubmittedAt(), dataStyle);
                createCell(row, column++, entry.getApprovedBy() == null ? null : entry.getApprovedBy().getEmail(), dataStyle);
                createCell(row, column++, entry.getApprovedAt(), dataStyle);
                createCell(row, column++, entry.getRejectReason(), dataStyle);
                createCell(row, column++, entry.getCreatedAt(), dataStyle);
                createCell(row, column, entry.getUpdatedAt(), dataStyle);
            }

            for (int column = 0; column < HEADERS.length; column++) {
                sheet.autoSizeColumn(column);
            }
            workbook.write(response.getOutputStream());
            TimesheetExportJob job = provider.getObject();
            job.configure(month, year);
            job.execute();
        }
    }

    private CellStyle createStyle(XSSFWorkbook workbook, boolean header) {
        CellStyle style = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setFontHeight(header ? 16 : 14);
        font.setBold(header);
        style.setFont(font);
        return style;
    }

    private void createCell(Row row, int column, Object value, CellStyle style) {
        Cell cell = row.createCell(column);
        if (value == null) {
            cell.setBlank();
        } else if (value instanceof Number number) {
            cell.setCellValue(number instanceof BigDecimal
                    ? ((BigDecimal) number).doubleValue()
                    : number.doubleValue());
        } else if (value instanceof Boolean booleanValue) {
            cell.setCellValue(booleanValue);
        } else if (value instanceof LocalDate || value instanceof LocalDateTime || value instanceof Enum<?>) {
            cell.setCellValue(value.toString());
        } else {
            cell.setCellValue(value.toString());
        }
        cell.setCellStyle(style);
    }
}

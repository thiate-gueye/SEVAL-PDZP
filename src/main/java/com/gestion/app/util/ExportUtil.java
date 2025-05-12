package com.gestion.app.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import com.opencsv.CSVWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.util.List;
import java.util.Map;

public class ExportUtil {

    // Export to Excel (XLSX)
    public static ByteArrayOutputStream exportToExcel(String sheetName, List<String> headers, List<List<Object>> data) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();

            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }
            
            // Create data rows
            for (int i = 0; i < data.size(); i++) {
                Row row = sheet.createRow(i + 1);
                List<Object> rowData = data.get(i);
                
                for (int j = 0; j < rowData.size(); j++) {
                    Cell cell = row.createCell(j);
                    Object value = rowData.get(j);
                    
                    if (value == null) {
                        cell.setCellValue("");
                    } else if (value instanceof String) {
                        cell.setCellValue((String) value);
                    } else if (value instanceof Number) {
                        cell.setCellValue(((Number) value).doubleValue());
                    } else if (value instanceof Boolean) {
                        cell.setCellValue((Boolean) value);
                    } else {
                        cell.setCellValue(value.toString());
                    }
                }
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }
            
            workbook.write(out);
        }
        
        return out;
    }
    
    // Export to CSV
    public static StringWriter exportToCsv(List<String[]> data) throws IOException {
        StringWriter writer = new StringWriter();
        
        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            for (String[] row : data) {
                csvWriter.writeNext(row, false);
            }
        }
        
        return writer;
    }

    // Export to Word
    public static ByteArrayOutputStream exportToWord(String title, List<String> headers, List<List<Object>> data) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        
        try (XWPFDocument document = new XWPFDocument()) {
            // Add title
            XWPFParagraph titleParagraph = document.createParagraph();
            titleParagraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = titleParagraph.createRun();
            titleRun.setText(title);
            titleRun.setBold(true);
            titleRun.setFontSize(16);
            titleRun.addBreak();
            
            // Create table
            XWPFTable table = document.createTable(data.size() + 1, headers.size());
            table.setWidth("100%");
            
            // Add header row
            XWPFTableRow headerRow = table.getRow(0);
            for (int i = 0; i < headers.size(); i++) {
                XWPFTableCell cell = headerRow.getCell(i);
                cell.setColor("3366FF");
                XWPFParagraph paragraph = cell.getParagraphs().get(0);
                paragraph.setAlignment(ParagraphAlignment.CENTER);
                XWPFRun run = paragraph.createRun();
                run.setText(headers.get(i));
                run.setBold(true);
                run.setColor("FFFFFF");
            }
            
            // Add data rows
            for (int i = 0; i < data.size(); i++) {
                XWPFTableRow row = table.getRow(i + 1);
                List<Object> rowData = data.get(i);
                
                for (int j = 0; j < rowData.size(); j++) {
                    Object value = rowData.get(j);
                    String text = (value != null) ? value.toString() : "";
                    
                    XWPFTableCell cell = row.getCell(j);
                    XWPFParagraph paragraph = cell.getParagraphs().get(0);
                    XWPFRun run = paragraph.createRun();
                    run.setText(text);
                }
            }
            document.write(out);
        }
        return out;
    }
}
package com.menko.rh.infrastructure.report;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.menko.rh.application.service.ReportRenderer;
import com.menko.rh.domain.exception.ReportGenerationException;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ReportRendererImpl implements ReportRenderer {

    @Override
    public byte[] renderCsv(List<String> headers, List<Map<String, Object>> rows) {
        StringBuilder sb = new StringBuilder("﻿"); // UTF-8 BOM for Excel compat
        sb.append(String.join(";", headers)).append("\r\n");
        for (Map<String, Object> row : rows) {
            List<String> values = new ArrayList<>();
            for (String header : headers) {
                Object val = row.get(header);
                String str = val == null ? "" : val.toString();
                if (str.contains(";") || str.contains("\"") || str.contains("\n")) {
                    str = "\"" + str.replace("\"", "\"\"") + "\"";
                }
                values.add(str);
            }
            sb.append(String.join(";", values)).append("\r\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public byte[] renderExcel(String title, List<String> headers, List<Map<String, Object>> rows) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            String sheetName = title.length() > 31 ? title.substring(0, 31) : title;
            Sheet sheet = workbook.createSheet(sheetName);

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            XSSFFont headerFont = (XSSFFont) workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerFont.setFontHeightInPoints((short) 10);
            headerStyle.setFont(headerFont);

            CellStyle altStyle = workbook.createCellStyle();
            altStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
            altStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
            }

            for (int r = 0; r < rows.size(); r++) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(r + 1);
                Map<String, Object> rowData = rows.get(r);
                for (int c = 0; c < headers.size(); c++) {
                    org.apache.poi.ss.usermodel.Cell cell = row.createCell(c);
                    Object val = rowData.get(headers.get(c));
                    if (val == null) {
                        cell.setCellValue("");
                    } else if (val instanceof Number n) {
                        cell.setCellValue(n.doubleValue());
                    } else {
                        cell.setCellValue(val.toString());
                    }
                    if (r % 2 == 1) {
                        cell.setCellStyle(altStyle);
                    }
                }
            }

            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();

        } catch (IOException e) {
            throw new ReportGenerationException("Erreur lors de la génération Excel", e);
        }
    }

    @Override
    public byte[] renderPdf(String title, List<String> headers, List<Map<String, Object>> rows) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Paragraph titlePara = new Paragraph(title, titleFont);
            titlePara.setAlignment(Element.ALIGN_CENTER);
            titlePara.setSpacingAfter(16f);
            document.add(titlePara);

            PdfPTable table = new PdfPTable(headers.size());
            table.setWidthPercentage(100f);
            table.setSpacingBefore(8f);

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.WHITE);
            Color headerBg = new Color(44, 62, 80);
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setBackgroundColor(headerBg);
                cell.setPadding(5f);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 7);
            Color altRowBg = new Color(236, 240, 241);
            for (int r = 0; r < rows.size(); r++) {
                Map<String, Object> rowData = rows.get(r);
                Color bg = (r % 2 == 0) ? Color.WHITE : altRowBg;
                for (String header : headers) {
                    Object val = rowData.get(header);
                    PdfPCell cell = new PdfPCell(new Phrase(val == null ? "" : val.toString(), dataFont));
                    cell.setBackgroundColor(bg);
                    cell.setPadding(4f);
                    table.addCell(cell);
                }
            }

            document.add(table);
            document.close();
            return out.toByteArray();

        } catch (DocumentException | IOException e) {
            throw new ReportGenerationException("Erreur lors de la génération PDF", e);
        }
    }
}

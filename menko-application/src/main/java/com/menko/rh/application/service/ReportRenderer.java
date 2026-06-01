package com.menko.rh.application.service;

import java.util.List;
import java.util.Map;

public interface ReportRenderer {
    byte[] renderCsv(List<String> headers, List<Map<String, Object>> rows);
    byte[] renderExcel(String title, List<String> headers, List<Map<String, Object>> rows);
    byte[] renderPdf(String title, List<String> headers, List<Map<String, Object>> rows);
}

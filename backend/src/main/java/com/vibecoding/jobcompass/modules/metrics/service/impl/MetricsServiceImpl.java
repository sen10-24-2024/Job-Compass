package com.vibecoding.jobcompass.modules.metrics.service.impl;

import com.vibecoding.jobcompass.common.exception.BusinessException;
import com.vibecoding.jobcompass.modules.metrics.mapper.MetricEventMapper;
import com.vibecoding.jobcompass.modules.metrics.service.MetricsService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Service
public class MetricsServiceImpl implements MetricsService {

    private final MetricEventMapper metricEventMapper;

    public MetricsServiceImpl(MetricEventMapper metricEventMapper) {
        this.metricEventMapper = metricEventMapper;
    }

    @Override
    public DiagnosisCompletionData diagnosisCompletion(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        LocalDateTime startTime = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime endTime = endDate == null ? null : endDate.atTime(LocalTime.MAX);

        long submittedCount = metricEventMapper.countByEventType("DIAGNOSIS_SUBMITTED", startTime, endTime);
        long completedCount = metricEventMapper.countByEventType("DIAGNOSIS_COMPLETED", startTime, endTime);
        BigDecimal completionRate = submittedCount <= 0
            ? BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP)
            : BigDecimal.valueOf(completedCount).divide(BigDecimal.valueOf(submittedCount), 4, RoundingMode.HALF_UP);

        return new DiagnosisCompletionData(
            startDate == null ? null : startDate.toString(),
            endDate == null ? null : endDate.toString(),
            submittedCount,
            completedCount,
            completionRate
        );
    }

    @Override
    public ExportResult export(LocalDate startDate, LocalDate endDate, String format) {
        validateDateRange(startDate, endDate);
        String exportFormat = StringUtils.hasText(format) ? format.trim().toLowerCase(Locale.ROOT) : "csv";
        if (!"csv".equals(exportFormat) && !"xlsx".equals(exportFormat)) {
            throw new BusinessException("A0400", "format 仅支持 csv 或 xlsx");
        }

        LocalDateTime startTime = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime endTime = endDate == null ? null : endDate.atTime(LocalTime.MAX);

        Map<String, long[]> dailyMap = new TreeMap<>();
        for (Map<String, Object> row : metricEventMapper.aggregateDailyDiagnosisEvents(startTime, endTime)) {
            String date = row.get("eventDate") == null ? "" : String.valueOf(row.get("eventDate"));
            String eventType = row.get("eventType") == null ? "" : String.valueOf(row.get("eventType"));
            long totalCount = parseLong(row.get("totalCount"));
            long[] values = dailyMap.computeIfAbsent(date, key -> new long[] {0L, 0L});
            if ("DIAGNOSIS_SUBMITTED".equals(eventType)) {
                values[0] = totalCount;
            } else if ("DIAGNOSIS_COMPLETED".equals(eventType)) {
                values[1] = totalCount;
            }
        }

        StringBuilder csv = new StringBuilder();
        csv.append("date,submitted_count,completed_count,completion_rate\n");
        long totalSubmitted = 0L;
        long totalCompleted = 0L;
        for (Map.Entry<String, long[]> entry : dailyMap.entrySet()) {
            long submitted = entry.getValue()[0];
            long completed = entry.getValue()[1];
            BigDecimal rate = submitted <= 0
                ? BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP)
                : BigDecimal.valueOf(completed).divide(BigDecimal.valueOf(submitted), 4, RoundingMode.HALF_UP);
            csv.append(entry.getKey()).append(",")
                .append(submitted).append(",")
                .append(completed).append(",")
                .append(rate).append("\n");
            totalSubmitted += submitted;
            totalCompleted += completed;
        }

        BigDecimal totalRate = totalSubmitted <= 0
            ? BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP)
            : BigDecimal.valueOf(totalCompleted).divide(BigDecimal.valueOf(totalSubmitted), 4, RoundingMode.HALF_UP);
        csv.append("TOTAL,")
            .append(totalSubmitted).append(",")
            .append(totalCompleted).append(",")
            .append(totalRate).append("\n");

        String timestamp = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());
        String fileName;
        String downloadUrl;
        if ("xlsx".equals(exportFormat)) {
            byte[] content = buildXlsxBytes(dailyMap, totalSubmitted, totalCompleted, totalRate);
            fileName = "metrics-" + timestamp + ".xlsx";
            downloadUrl = "data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,"
                + Base64.getEncoder().encodeToString(content);
        } else {
            fileName = "metrics-" + timestamp + ".csv";
            downloadUrl = "data:text/csv;base64," + Base64.getEncoder().encodeToString(csv.toString().getBytes(StandardCharsets.UTF_8));
        }

        return new ExportResult(
            startDate == null ? null : startDate.toString(),
            endDate == null ? null : endDate.toString(),
            exportFormat,
            fileName,
            downloadUrl
        );
    }

    private byte[] buildXlsxBytes(
        Map<String, long[]> dailyMap,
        long totalSubmitted,
        long totalCompleted,
        BigDecimal totalRate
    ) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("metrics");
            int rowNo = 0;
            Row header = sheet.createRow(rowNo++);
            header.createCell(0).setCellValue("date");
            header.createCell(1).setCellValue("submitted_count");
            header.createCell(2).setCellValue("completed_count");
            header.createCell(3).setCellValue("completion_rate");

            for (Map.Entry<String, long[]> entry : dailyMap.entrySet()) {
                long submitted = entry.getValue()[0];
                long completed = entry.getValue()[1];
                BigDecimal rate = submitted <= 0
                    ? BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP)
                    : BigDecimal.valueOf(completed).divide(BigDecimal.valueOf(submitted), 4, RoundingMode.HALF_UP);

                Row row = sheet.createRow(rowNo++);
                row.createCell(0).setCellValue(entry.getKey());
                row.createCell(1).setCellValue(submitted);
                row.createCell(2).setCellValue(completed);
                row.createCell(3).setCellValue(rate.doubleValue());
            }

            Row total = sheet.createRow(rowNo);
            total.createCell(0).setCellValue("TOTAL");
            total.createCell(1).setCellValue(totalSubmitted);
            total.createCell(2).setCellValue(totalCompleted);
            total.createCell(3).setCellValue(totalRate.doubleValue());

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);
            sheet.autoSizeColumn(2);
            sheet.autoSizeColumn(3);

            workbook.write(output);
            return output.toByteArray();
        } catch (IOException ex) {
            throw new BusinessException("S5000", "xlsx 导出失败");
        }
    }

    private long parseLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value == null) {
            return 0L;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return 0L;
        }
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException("A0400", "startDate 不能晚于 endDate");
        }
    }
}

package com.enrollment.service;

import com.enrollment.dto.EnrollmentResponse;
import com.enrollment.entity.EnrollRecord;
import com.enrollment.tool.EnrollmentProcessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class EnrollmentService {

  private static final Set<String> VALID_TYPES = Set.of("公共课", "专业课", "选修课");

  private static final List<EnrollRecord> SAMPLE_DATA =
      List.of(
          new EnrollRecord("S000001", "C000001", "Java程序设计", "专业课"),
          new EnrollRecord("S000001", "C000002", "大学英语", "公共课"),
          new EnrollRecord("S000002", "C000003", "计算机网络", "专业课"),
          new EnrollRecord("S000002", "C000004", "人工智能导论", "选修课"),
          new EnrollRecord("S000003", "C000001", "Java程序设计", "专业课"),
          new EnrollRecord("S000003", "C000005", "马克思主义基本原理", "公共课"));

  private final EnrollmentProcessor processor = new EnrollmentProcessor();
  private List<EnrollRecord> currentRecords = new ArrayList<>(SAMPLE_DATA);

  public EnrollmentResponse getSampleData() {
    return buildResponse(new ArrayList<>(SAMPLE_DATA), "样例数据加载成功");
  }

  public EnrollmentResponse importCsv(String csvData) {
    List<EnrollRecord> parsed = parseCsv(csvData);
    if (parsed.isEmpty()) {
      return new EnrollmentResponse(List.of(), Map.of(), "未解析到有效选课数据", 0);
    }

    List<EnrollRecord> merged = new ArrayList<>(currentRecords);
    merged.addAll(parsed);
    List<EnrollRecord> processed = processor.process(merged);
    currentRecords = new ArrayList<>(processed);
    return buildResponse(processed, "成功导入 " + parsed.size() + " 条记录，去重排序后共 " + processed.size() + " 条");
  }

  public EnrollmentResponse search(String keyword) {
    long start = System.currentTimeMillis();
    if (keyword == null || keyword.isBlank()) {
      return buildResponse(currentRecords, "请输入检索关键词");
    }

    String kw = keyword.trim().toLowerCase(Locale.ROOT);
    List<EnrollRecord> matched =
        currentRecords.stream()
            .filter(
                r ->
                    containsIgnoreCase(r.getStudentId(), kw)
                        || containsIgnoreCase(r.getCourseId(), kw)
                        || containsIgnoreCase(r.getCourseName(), kw)
                        || containsIgnoreCase(r.getCourseType(), kw))
            .collect(Collectors.toList());

    long elapsed = System.currentTimeMillis() - start;
    if (matched.isEmpty()) {
      return new EnrollmentResponse(List.of(), Map.of(), "无匹配选课记录", elapsed);
    }
    return buildResponse(matched, "检索到 " + matched.size() + " 条记录", elapsed);
  }

  public List<EnrollRecord> parseCsv(String csvData) {
    List<EnrollRecord> records = new ArrayList<>();
    if (csvData == null || csvData.isBlank()) {
      return records;
    }

    String[] lines = csvData.split("\\r?\\n");
    for (String line : lines) {
      String trimmed = line.trim();
      if (trimmed.isEmpty()) {
        continue;
      }
      String[] parts = trimmed.split("[,，;；]");
      if (parts.length < 3) {
        continue;
      }
      String studentId = parts[0].trim();
      String courseId = parts[1].trim();
      String courseName = parts[2].trim();
      String courseType = parts.length >= 4 ? parts[3].trim() : autoDetectCourseType(courseName);
      records.add(new EnrollRecord(studentId, courseId, courseName, normalizeCourseType(courseType)));
    }
    return records;
  }

  /** 自动识别课程类型（关键词匹配） */
  public String autoDetectCourseType(String courseName) {
    if (courseName == null || courseName.isBlank()) {
      return "选修课";
    }
    String name = courseName.toLowerCase(Locale.ROOT);
    if (name.contains("英语") || name.contains("体育") || name.contains("马克思") || name.contains("思想")) {
      return "公共课";
    }
    if (name.contains("java") || name.contains("网络") || name.contains("数据结构") || name.contains("算法")) {
      return "专业课";
    }
    return "选修课";
  }

  public String normalizeCourseType(String courseType) {
    if (courseType == null || courseType.isBlank()) {
      return "选修课";
    }
    String type = courseType.trim();
    if (VALID_TYPES.contains(type)) {
      return type;
    }
    return autoDetectCourseType(type);
  }

  public Map<String, List<EnrollRecord>> classify(List<EnrollRecord> records) {
    Map<String, List<EnrollRecord>> classified = new LinkedHashMap<>();
    for (String type : Arrays.asList("公共课", "专业课", "选修课")) {
      classified.put(type, new ArrayList<>());
    }
    for (EnrollRecord record : records) {
      String type = normalizeCourseType(record.getCourseType());
      record.setCourseType(type);
      classified.computeIfAbsent(type, k -> new ArrayList<>()).add(record);
    }
    return classified;
  }

  private EnrollmentResponse buildResponse(List<EnrollRecord> records, String message) {
    long start = System.currentTimeMillis();
    List<EnrollRecord> sorted = processor.process(new ArrayList<>(records));
    Map<String, List<EnrollRecord>> classified = classify(sorted);
    long elapsed = System.currentTimeMillis() - start;
    return new EnrollmentResponse(sorted, classified, message, elapsed);
  }

  private EnrollmentResponse buildResponse(List<EnrollRecord> records, String message, long elapsed) {
    List<EnrollRecord> sorted = processor.process(new ArrayList<>(records));
    Map<String, List<EnrollRecord>> classified = classify(sorted);
    return new EnrollmentResponse(sorted, classified, message, elapsed);
  }

  private boolean containsIgnoreCase(String value, String keyword) {
    return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
  }
}

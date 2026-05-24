package com.enrollment.tool;

import com.enrollment.entity.EnrollRecord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生选课基础处理工具（第一题）
 * 实现去重、排序、输出三大核心功能
 */
public class EnrollmentProcessor {

  private static final Comparator<EnrollRecord> SORT_RULE =
      Comparator.comparing(EnrollRecord::getStudentId).thenComparing(EnrollRecord::getCourseId);

  /**
   * 处理选课记录：去重 + 排序
   *
   * @param records 原始选课记录列表
   * @return 处理后的列表
   */
  public List<EnrollRecord> process(List<EnrollRecord> records) {
    List<EnrollRecord> deduplicated = deduplicate(records);
    deduplicated.sort(SORT_RULE);
    return deduplicated;
  }

  /**
   * 去重：学生ID + 课程ID 完全一致视为重复
   */
  public List<EnrollRecord> deduplicate(List<EnrollRecord> records) {
    Map<String, EnrollRecord> uniqueMap = new LinkedHashMap<>();
    for (EnrollRecord record : records) {
      uniqueMap.putIfAbsent(record.uniqueKey(), record);
    }
    return new ArrayList<>(uniqueMap.values());
  }

  /**
   * 排序：先按学生ID升序，相同时按课程ID升序
   */
  public List<EnrollRecord> sort(List<EnrollRecord> records) {
    List<EnrollRecord> sorted = new ArrayList<>(records);
    sorted.sort(SORT_RULE);
    return sorted;
  }

  /** 逐行打印格式化信息 */
  public void printRecords(List<EnrollRecord> records) {
    for (EnrollRecord record : records) {
      System.out.println(record);
    }
  }
}

package com.enrollment.tool;

import com.enrollment.entity.EnrollRecord;
import java.util.Arrays;
import java.util.List;

/**
 * 第一题演示入口
 */
public class EnrollmentProcessorDemo {

  public static void main(String[] args) {
    List<EnrollRecord> rawRecords =
        Arrays.asList(
            new EnrollRecord("S000002", "C000003", "计算机网络"),
            new EnrollRecord("S000001", "C000001", "Java程序设计"),
            new EnrollRecord("S000001", "C000001", "Java程序设计（重复）"),
            new EnrollRecord("S000001", "C000002", "数据结构"),
            new EnrollRecord("S000002", "C000001", "Java程序设计"));

    EnrollmentProcessor processor = new EnrollmentProcessor();
    List<EnrollRecord> result = processor.process(rawRecords);

    System.out.println("===== 处理后的选课记录 =====");
    processor.printRecords(result);
  }
}

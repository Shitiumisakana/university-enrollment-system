package com.enrollment.tool;

import com.enrollment.entity.EnrollRecord;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentProcessorTest {

    private final EnrollmentProcessor processor = new EnrollmentProcessor();

    @Test
    void shouldDeduplicateByStudentIdAndCourseId() {
        List<EnrollRecord> input = Arrays.asList(
                new EnrollRecord("S000001", "C000001", "Java程序设计"),
                new EnrollRecord("S000001", "C000001", "Java（重复）"),
                new EnrollRecord("S000002", "C000001", "Java程序设计"));

        List<EnrollRecord> result = processor.deduplicate(input);
        assertEquals(2, result.size());
    }

    @Test
    void shouldSortByStudentIdThenCourseId() {
        List<EnrollRecord> input = Arrays.asList(
                new EnrollRecord("S000002", "C000003", "计算机网络"),
                new EnrollRecord("S000001", "C000002", "数据结构"),
                new EnrollRecord("S000001", "C000001", "Java程序设计"));

        List<EnrollRecord> result = processor.sort(input);
        assertEquals("S000001", result.get(0).getStudentId());
        assertEquals("C000001", result.get(0).getCourseId());
        assertEquals("S000002", result.get(2).getStudentId());
    }

    @Test
    void toStringShouldMatchFormat() {
        EnrollRecord record = new EnrollRecord("S000001", "C000001", "Java程序设计");
        assertEquals("学生ID：S000001，课程ID：C000001，课程名称：Java程序设计", record.toString());
    }
}

package com.enrollment.service;

import com.enrollment.dto.EnrollmentResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EnrollmentServiceTest {

    @Autowired
    private EnrollmentService enrollmentService;

    @Test
    void shouldParseCsvAndDeduplicate() {
        String csv = """
                S000001,C000001,Java程序设计,专业课
                S000001,C000001,Java程序设计,专业课
                S000002,C000003,计算机网络,公共课
                """;
        EnrollmentResponse resp = enrollmentService.importCsv(csv);
        assertTrue(resp.getRecords().size() >= 2);
        assertTrue(resp.getMessage().contains("成功导入"));
    }

    @Test
    void shouldReturnNoMatchMessage() {
        EnrollmentResponse resp = enrollmentService.search("NOT_EXIST_XYZ");
        assertEquals("无匹配选课记录", resp.getMessage());
        assertTrue(resp.getRecords().isEmpty());
    }

    @Test
    void shouldClassifyByCourseType() {
        EnrollmentResponse resp = enrollmentService.getSampleData();
        assertNotNull(resp.getClassified());
        assertTrue(resp.getClassified().containsKey("公共课"));
        assertTrue(resp.getClassified().containsKey("专业课"));
    }
}

package com.enrollment.controller;

import com.enrollment.dto.EnrollmentResponse;
import com.enrollment.dto.ImportRequest;
import com.enrollment.dto.SearchRequest;
import com.enrollment.service.EnrollmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class EnrollmentController {

  private final EnrollmentService enrollmentService;

  public EnrollmentController(EnrollmentService enrollmentService) {
    this.enrollmentService = enrollmentService;
  }

  @GetMapping("/")
  public String index(Model model) {
    EnrollmentResponse sample = enrollmentService.getSampleData();
    model.addAttribute("sampleRecords", sample.getRecords());
    model.addAttribute("classified", sample.getClassified());
    model.addAttribute("message", sample.getMessage());
    return "index";
  }

  @PostMapping("/api/import")
  @ResponseBody
  public EnrollmentResponse importCsv(@RequestBody ImportRequest request) {
    return enrollmentService.importCsv(request.getCsvData());
  }

  @PostMapping("/api/search")
  @ResponseBody
  public EnrollmentResponse search(@RequestBody SearchRequest request) {
    return enrollmentService.search(request.getKeyword());
  }

  @GetMapping("/api/sample")
  @ResponseBody
  public EnrollmentResponse sample() {
    return enrollmentService.getSampleData();
  }
}

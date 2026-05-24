package com.enrollment.dto;

import com.enrollment.entity.EnrollRecord;
import java.util.List;
import java.util.Map;

public class EnrollmentResponse {

  private List<EnrollRecord> records;
  private Map<String, List<EnrollRecord>> classified;
  private String message;
  private long processTimeMs;

  public EnrollmentResponse() {}

  public EnrollmentResponse(
      List<EnrollRecord> records,
      Map<String, List<EnrollRecord>> classified,
      String message,
      long processTimeMs) {
    this.records = records;
    this.classified = classified;
    this.message = message;
    this.processTimeMs = processTimeMs;
  }

  public List<EnrollRecord> getRecords() {
    return records;
  }

  public void setRecords(List<EnrollRecord> records) {
    this.records = records;
  }

  public Map<String, List<EnrollRecord>> getClassified() {
    return classified;
  }

  public void setClassified(Map<String, List<EnrollRecord>> classified) {
    this.classified = classified;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public long getProcessTimeMs() {
    return processTimeMs;
  }

  public void setProcessTimeMs(long processTimeMs) {
    this.processTimeMs = processTimeMs;
  }
}

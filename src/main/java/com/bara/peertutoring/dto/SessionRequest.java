package com.bara.peertutoring.dto;

public record SessionRequest(Long tutorId, Long subjectId, String date, String start, String end) {
}

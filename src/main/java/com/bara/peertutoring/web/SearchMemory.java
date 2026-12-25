package com.bara.peertutoring.web;

import jakarta.enterprise.context.SessionScoped;
import java.io.Serializable;

@SessionScoped
public class SearchMemory implements Serializable {

    private static final long serialVersionUID = 1L;

    private String subjectId;
    private String day;

    public void remember(String subjectId, String day) {
        this.subjectId = subjectId;
        this.day = day;
    }

    public boolean isEmpty() {
        return subjectId == null;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public String getDay() {
        return day;
    }
}

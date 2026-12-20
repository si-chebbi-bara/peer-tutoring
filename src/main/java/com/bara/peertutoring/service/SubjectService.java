package com.bara.peertutoring.service;

import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.repository.SubjectRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;

@Stateless
public class SubjectService {

    @Inject
    private SubjectRepository subjectRepository;

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }
}
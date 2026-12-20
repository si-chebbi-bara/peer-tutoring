package com.bara.peertutoring.web;

import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.service.SubjectService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/subjects")
public class SubjectListServlet extends HttpServlet {

    @Inject
    private SubjectService subjectService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Subject> subjects = subjectService.getAllSubjects();
        req.setAttribute("subjects", subjects);
        req.getRequestDispatcher("/WEB-INF/views/subjects.jsp").forward(req, resp);
    }
}
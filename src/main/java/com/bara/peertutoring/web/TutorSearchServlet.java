package com.bara.peertutoring.web;

import com.bara.peertutoring.service.SubjectService;
import com.bara.peertutoring.service.TutorProfileService;
import com.bara.peertutoring.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.DayOfWeek;

@WebServlet("/student/search")
public class TutorSearchServlet extends HttpServlet {

    @Inject
    private TutorProfileService tutorProfileService;

    @Inject
    private SubjectService subjectService;

    @Inject
    private SearchMemory searchMemory;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String subjectId = req.getParameter("subjectId");
        String day = req.getParameter("day");

        if (subjectId != null) {
            searchMemory.remember(subjectId, day);
        } else if (!searchMemory.isEmpty()) {
            subjectId = searchMemory.getSubjectId();
            day = searchMemory.getDay();
        }
        req.setAttribute("selectedSubjectId", subjectId);
        req.setAttribute("selectedDay", day);

        if (subjectId != null) {
            try {
                req.setAttribute("results", tutorProfileService.search(subjectId, day));
            } catch (ValidationException e) {
                req.setAttribute("error", e.getMessage());
            }
        }
        req.setAttribute("subjects", subjectService.getAllSubjects());
        req.setAttribute("days", DayOfWeek.values());
        req.getRequestDispatcher("/WEB-INF/views/tutor-search.jsp").forward(req, resp);
    }
}

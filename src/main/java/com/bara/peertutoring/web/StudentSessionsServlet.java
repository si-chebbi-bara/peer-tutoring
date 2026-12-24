package com.bara.peertutoring.web;

import com.bara.peertutoring.service.ReviewService;
import com.bara.peertutoring.service.SessionService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/student/sessions")
public class StudentSessionsServlet extends HttpServlet {

    @Inject
    private SessionService sessionService;

    @Inject
    private ReviewService reviewService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long studentId = (Long) req.getSession().getAttribute("userId");
        req.setAttribute("sessions", sessionService.listForStudent(studentId));
        req.setAttribute("reviewedIds", reviewService.reviewedSessionIds(studentId));
        req.getRequestDispatcher("/WEB-INF/views/student-sessions.jsp").forward(req, resp);
    }
}
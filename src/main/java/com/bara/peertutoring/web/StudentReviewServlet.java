package com.bara.peertutoring.web;

import com.bara.peertutoring.service.ReviewService;
import com.bara.peertutoring.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/student/review")
public class StudentReviewServlet extends HttpServlet {

    @Inject
    private ReviewService reviewService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        showForm(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long studentId = (Long) req.getSession().getAttribute("userId");
        try {
            reviewService.create(studentId, parseId(req.getParameter("sessionId")),
                    req.getParameter("rating"), req.getParameter("comment"));
            resp.sendRedirect(req.getContextPath() + "/student/sessions?reviewed=1");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            showForm(req, resp);
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long studentId = (Long) req.getSession().getAttribute("userId");
        try {
            req.setAttribute("session",
                    reviewService.sessionToReview(studentId, parseId(req.getParameter("sessionId"))));
        } catch (ValidationException e) {
            if (req.getAttribute("error") == null) {
                req.setAttribute("error", e.getMessage());
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/review-form.jsp").forward(req, resp);
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
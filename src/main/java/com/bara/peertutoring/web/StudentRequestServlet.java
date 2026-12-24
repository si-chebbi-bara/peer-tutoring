package com.bara.peertutoring.web;

import com.bara.peertutoring.service.SessionService;
import com.bara.peertutoring.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/student/request")
public class StudentRequestServlet extends HttpServlet {

    @Inject
    private SessionService sessionService;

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
            sessionService.request(studentId, parseId(req.getParameter("tutorId")),
                    req.getParameter("subjectId"), req.getParameter("date"),
                    req.getParameter("start"), req.getParameter("end"));
            resp.sendRedirect(req.getContextPath() + "/student/sessions?requested=1");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            showForm(req, resp);
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long tutorId = parseId(req.getParameter("tutorId"));
        try {
            req.setAttribute("tutor", sessionService.tutorForBooking(tutorId));
            req.setAttribute("slots", sessionService.slotsOf(tutorId));
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/request-session.jsp").forward(req, resp);
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

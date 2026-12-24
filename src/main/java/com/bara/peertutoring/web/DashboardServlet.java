package com.bara.peertutoring.web;

import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.service.SessionService;
import com.bara.peertutoring.service.TutorProfileService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Inject
    private SessionService sessionService;

    @Inject
    private TutorProfileService tutorProfileService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long userId = (Long) req.getSession().getAttribute("userId");
        Role role = (Role) req.getSession().getAttribute("role");

        if (role == Role.STUDENT) {
            req.setAttribute("sessions", sessionService.listForStudent(userId));
        } else if (role == Role.TUTOR) {
            req.setAttribute("sessions", sessionService.listForTutor(userId));
        } else if (role == Role.ADMIN) {
            req.setAttribute("pendingCount", tutorProfileService.listPending().size());
        }
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
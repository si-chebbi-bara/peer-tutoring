package com.bara.peertutoring.web;

import com.bara.peertutoring.service.SessionService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/tutor/sessions")
public class TutorSessionsServlet extends HttpServlet {

    @Inject
    private SessionService sessionService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long tutorUserId = (Long) req.getSession().getAttribute("userId");
        req.setAttribute("sessions", sessionService.listForTutor(tutorUserId));
        req.getRequestDispatcher("/WEB-INF/views/tutor-sessions.jsp").forward(req, resp);
    }
}

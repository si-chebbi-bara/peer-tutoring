package com.bara.peertutoring.web;

import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.service.SessionService;
import com.bara.peertutoring.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/sessions/action")
public class SessionActionServlet extends HttpServlet {

    @Inject
    private SessionService sessionService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession httpSession = req.getSession();
        Long userId = (Long) httpSession.getAttribute("userId");
        String page = (httpSession.getAttribute("role") == Role.TUTOR) ? "/tutor/sessions" : "/student/sessions";

        String query;
        try {
            sessionService.changeStatus(userId, parseId(req.getParameter("id")), req.getParameter("action"));
            query = "?done=1";
        } catch (ValidationException e) {
            query = "?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
        resp.sendRedirect(req.getContextPath() + page + query);
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

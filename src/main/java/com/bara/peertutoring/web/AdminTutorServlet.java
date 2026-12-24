package com.bara.peertutoring.web;

import com.bara.peertutoring.service.TutorProfileService;
import com.bara.peertutoring.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/tutors")
public class AdminTutorServlet extends HttpServlet {

    @Inject
    private TutorProfileService tutorProfileService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        showPage(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long adminId = (Long) req.getSession().getAttribute("userId");
        try {
            tutorProfileService.approve(adminId, parseId(req.getParameter("id")));
            resp.sendRedirect(req.getContextPath() + "/admin/tutors?approved=1");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            showPage(req, resp);
        }
    }

    private void showPage(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("pending", tutorProfileService.listPending());
        req.getRequestDispatcher("/WEB-INF/views/admin-tutors.jsp").forward(req, resp);
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

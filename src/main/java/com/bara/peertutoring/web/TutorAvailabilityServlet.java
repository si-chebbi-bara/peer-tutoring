package com.bara.peertutoring.web;

import com.bara.peertutoring.service.AvailabilityService;
import com.bara.peertutoring.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.DayOfWeek;

@WebServlet("/tutor/availability")
public class TutorAvailabilityServlet extends HttpServlet {

    @Inject
    private AvailabilityService availabilityService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        showPage(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long userId = (Long) req.getSession().getAttribute("userId");
        try {
            if ("delete".equals(req.getParameter("action"))) {
                availabilityService.deleteSlot(userId, parseId(req.getParameter("id")));
            } else {
                availabilityService.addSlot(userId, req.getParameter("day"),
                        req.getParameter("start"), req.getParameter("end"));
            }
            resp.sendRedirect(req.getContextPath() + "/tutor/availability");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            showPage(req, resp);
        }
    }

    private void showPage(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long userId = (Long) req.getSession().getAttribute("userId");
        req.setAttribute("slots", availabilityService.listForUser(userId));
        req.setAttribute("days", DayOfWeek.values());
        req.getRequestDispatcher("/WEB-INF/views/tutor-availability.jsp").forward(req, resp);
    }

    private Long parseId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
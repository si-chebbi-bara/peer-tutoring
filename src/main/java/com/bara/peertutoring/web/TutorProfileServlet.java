package com.bara.peertutoring.web;

import com.bara.peertutoring.entity.Subject;
import com.bara.peertutoring.entity.TutorProfile;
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
import java.util.HashSet;
import java.util.Set;

@WebServlet("/tutor/profile")
public class TutorProfileServlet extends HttpServlet {

    @Inject
    private TutorProfileService tutorProfileService;

    @Inject
    private SubjectService subjectService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        TutorProfile profile = tutorProfileService.getForUser(currentUserId(req));
        Set<Long> selectedIds = new HashSet<>();
        if (profile != null) {
            req.setAttribute("hasProfile", true);
            req.setAttribute("approved", profile.isApproved());
            req.setAttribute("bio", profile.getBio());
            req.setAttribute("hourlyRate", profile.getHourlyRate());
            for (Subject subject : profile.getSubjects()) {
                selectedIds.add(subject.getId());
            }
        }
        req.setAttribute("selectedIds", selectedIds);
        showForm(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String bio = req.getParameter("bio");
        String hourlyRate = req.getParameter("hourlyRate");
        String[] subjectIds = req.getParameterValues("subjectIds");
        try {
            tutorProfileService.saveProfile(currentUserId(req), bio, hourlyRate, subjectIds);
            resp.sendRedirect(req.getContextPath() + "/tutor/profile?saved=1");
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("bio", bio);
            req.setAttribute("hourlyRate", hourlyRate);
            req.setAttribute("selectedIds", toIdSet(subjectIds));
            showForm(req, resp);
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("subjects", subjectService.getAllSubjects());
        req.getRequestDispatcher("/WEB-INF/views/tutor-profile.jsp").forward(req, resp);
    }

    private Long currentUserId(HttpServletRequest req) {
        return (Long) req.getSession().getAttribute("userId");
    }

    private Set<Long> toIdSet(String[] values) {
        Set<Long> ids = new HashSet<>();
        if (values != null) {
            for (String value : values) {
                try {
                    ids.add(Long.valueOf(value));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return ids;
    }
}
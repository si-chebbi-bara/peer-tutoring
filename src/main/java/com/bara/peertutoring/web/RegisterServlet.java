package com.bara.peertutoring.web;

import com.bara.peertutoring.dto.RegisterForm;
import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.service.AuthService;
import com.bara.peertutoring.service.FieldErrorsException;
import com.bara.peertutoring.service.InputChecker;
import com.bara.peertutoring.service.ValidationException;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Inject
    private AuthService authService;

    @Inject
    private InputChecker inputChecker;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String fullName = req.getParameter("fullName");
        Role role = parseRole(req.getParameter("role"));
        try {
            inputChecker.check(new RegisterForm(fullName, email, password, role));
            authService.register(email, password, fullName, role);
            resp.sendRedirect(req.getContextPath() + "/login?registered=1");
        } catch (FieldErrorsException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("fieldErrors", e.getErrors());
            req.setAttribute("email", email);
            req.setAttribute("fullName", fullName);
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("email", email);
            req.setAttribute("fullName", fullName);
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
        }
    }

    private Role parseRole(String value) {
        try {
            return Role.valueOf(value);
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }
}
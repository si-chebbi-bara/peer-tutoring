package com.bara.peertutoring.web;

import com.bara.peertutoring.entity.Role;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Set<String> PUBLIC_PATHS = Set.of("/login", "/register");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (PUBLIC_PATHS.contains(path) || path.startsWith("/css/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        Role role = (session == null) ? null : (Role) session.getAttribute("role");
        if (role == null && path.startsWith("/api/")) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"message\":\"Login required.\"}");
            return;
        }
        if (role == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (wrongRole(path, "/admin", Role.ADMIN, role)
                || wrongRole(path, "/tutor", Role.TUTOR, role)
                || wrongRole(path, "/student", Role.STUDENT, role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean wrongRole(String path, String prefix, Role needed, Role actual) {
        boolean inArea = path.equals(prefix) || path.startsWith(prefix + "/");
        return inArea && actual != needed;
    }
}
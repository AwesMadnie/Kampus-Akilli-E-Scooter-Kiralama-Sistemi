package com.kampus.scooter.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * HttpSession uzerinden giris ve rol bazli erisim kontrolu saglar.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_KULLANICI_ID = "OTURUM_KULLANICI_ID";
    public static final String SESSION_ROL = "OTURUM_ROL";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SESSION_KULLANICI_ID) == null) {
            response.sendRedirect("/login");
            return false;
        }

        String uri = request.getRequestURI();
        if (uri.startsWith("/admin")) {
            Object rol = session.getAttribute(SESSION_ROL);
            if (!"ADMIN".equals(rol)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.getRequestDispatcher("/yetkisiz").forward(request, response);
                return false;
            }
        }
        return true;
    }
}

package com.vikrant.payroll.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.UUID;

/**
 * Simple CSRF token utility.
 * Generates a per-session token and validates it on form submissions.
 */
public class CsrfUtil {

    private static final String CSRF_TOKEN_KEY = "csrfToken";

    // generate or retrieve existing token for the session
    public static String getToken(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(CSRF_TOKEN_KEY);
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute(CSRF_TOKEN_KEY, token);
        }
        return token;
    }

    // validate submitted token against session token
    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String sessionToken = (String) session.getAttribute(CSRF_TOKEN_KEY);
        String submittedToken = request.getParameter(CSRF_TOKEN_KEY);
        return sessionToken != null && sessionToken.equals(submittedToken);
    }
}

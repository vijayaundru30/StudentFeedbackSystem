package com.ucen.feedback.servlet;

import com.ucen.feedback.dao.AdminDAO;
import com.ucen.feedback.filter.AdminAuthFilter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/** GET /login shows the form; POST /login checks the administrator's username and password. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());
    private static final int MAX_FAILURES = 5;
    private static final long LOCK_MILLIS = 15 * 60 * 1000L;
    private static final int SESSION_SECONDS = 30 * 60;

    /** key = ip|username  ->  {failure count, locked-until time} (guards against password guessing) */
    private static final Map<String, long[]> ATTEMPTS = new ConcurrentHashMap<>();

    private final AdminDAO adminDao = new AdminDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(AdminAuthFilter.SESSION_KEY) != null) {
            resp.sendRedirect(req.getContextPath() + "/viewFeedback");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = trim(req.getParameter("username"));
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        if (username.isEmpty() || password.isEmpty()) {
            fail(req, resp, "Enter both username and password.");
            return;
        }

        String key = req.getRemoteAddr() + "|" + username.toLowerCase();
        long now = System.currentTimeMillis();
        long[] state = ATTEMPTS.get(key);
        if (state != null && state[1] > now) {
            long minutes = (state[1] - now) / 60000 + 1;
            fail(req, resp, "Too many failed attempts. Try again in " + minutes + " minute(s).");
            return;
        }

        try {
            if (adminDao.authenticate(username, password)) {
                ATTEMPTS.remove(key);

                // New session after login stops "session fixation" attacks.
                HttpSession old = req.getSession(false);
                if (old != null) {
                    old.invalidate();
                }
                HttpSession session = req.getSession(true);
                session.setAttribute(AdminAuthFilter.SESSION_KEY, username);
                session.setMaxInactiveInterval(SESSION_SECONDS);
                resp.sendRedirect(req.getContextPath() + "/viewFeedback");
                return;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Login check failed", e);
            fail(req, resp, "Login is not available right now. Please try again later.");
            return;
        }

        recordFailure(key, now);
        fail(req, resp, "Invalid username or password.");
    }

    private static void recordFailure(String key, long now) {
        if (ATTEMPTS.size() > 10_000) {
            ATTEMPTS.clear(); // keep memory bounded
        }
        ATTEMPTS.compute(key, (k, v) -> {
            if (v == null || (v[1] != 0 && v[1] <= now)) {
                v = new long[]{0, 0};
            }
            v[0]++;
            if (v[0] >= MAX_FAILURES) {
                v[1] = now + LOCK_MILLIS;
            }
            return v;
        });
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("error", message);
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}

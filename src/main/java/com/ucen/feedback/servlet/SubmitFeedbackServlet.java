package com.ucen.feedback.servlet;

import com.ucen.feedback.dao.FeedbackDAO;
import com.ucen.feedback.model.Feedback;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** POST /submitFeedback : validate, save, then show the confirmation (or error) page. */
@WebServlet("/submitFeedback")
public class SubmitFeedbackServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(SubmitFeedbackServlet.class.getName());
    private final FeedbackDAO dao = new FeedbackDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // The form must be POSTed; a direct visit goes back to the form.
        resp.sendRedirect(req.getContextPath() + "/index.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        // Field names here MUST match the name="" attributes in index.jsp (bug #2 in the report)
        Feedback fb = new Feedback(
                req.getParameter("rollNo"),
                req.getParameter("studentName"),
                req.getParameter("email"),
                req.getParameter("course"),
                req.getParameter("faculty"),
                toRating(req.getParameter("teaching")),
                toRating(req.getParameter("content")),
                toRating(req.getParameter("interaction")),
                toRating(req.getParameter("overall")),
                req.getParameter("comments"));

        // Server-side validation (bug #4: client-side checks alone are not enough)
        List<String> errors = fb.validate();
        if (!errors.isEmpty()) {
            showResult(req, resp, false, "Please correct the following and submit again.", errors);
            return;
        }

        try {
            boolean saved = dao.save(fb);
            if (saved) {
                req.setAttribute("feedback", fb);
                showResult(req, resp, true, "Thank you! Your feedback was saved successfully.", null);
            } else {
                showResult(req, resp, false,
                        "You have already submitted feedback for this course and faculty.", null);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Could not save feedback", e);
            showResult(req, resp, false,
                    "Sorry, the feedback could not be saved right now. Please try again later.", null);
        }
    }

    /** Non-numeric or missing input becomes 0, which validate() then rejects. */
    private static int toRating(String value) {
        try {
            return Integer.parseInt(value == null ? "" : value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void showResult(HttpServletRequest req, HttpServletResponse resp, boolean success,
                            String message, List<String> errors) throws ServletException, IOException {
        req.setAttribute("success", success);
        req.setAttribute("message", message);
        req.setAttribute("errors", errors == null ? new ArrayList<String>() : errors);
        req.getRequestDispatcher("/WEB-INF/views/success.jsp").forward(req, resp);
    }
}

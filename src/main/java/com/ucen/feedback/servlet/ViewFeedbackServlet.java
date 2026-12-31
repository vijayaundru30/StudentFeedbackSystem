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
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** GET /viewFeedback (admin only) : list all stored feedback; optional ?sort=date|course|rating. */
@WebServlet("/viewFeedback")
public class ViewFeedbackServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ViewFeedbackServlet.class.getName());
    private final FeedbackDAO dao = new FeedbackDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String sort = req.getParameter("sort");
        if (sort == null) {
            sort = "date";
        }

        try {
            List<Feedback> list = dao.findAll(); // already newest first

            // Collections sorting with Comparator (Week 5 topic)
            switch (sort) {
                case "course":
                    list.sort(Comparator.comparing(Feedback::getCourse, String.CASE_INSENSITIVE_ORDER)
                            .thenComparing(Feedback::getFaculty, String.CASE_INSENSITIVE_ORDER));
                    break;
                case "rating":
                    list.sort(Comparator.comparingDouble(Feedback::getAverageRating).reversed());
                    break;
                default:
                    sort = "date";
                    break;
            }

            req.setAttribute("feedbackList", list);
            req.setAttribute("sort", sort);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Could not load feedback", e);
            req.setAttribute("error", "Could not load feedback. Please check the database connection.");
        }
        req.getRequestDispatcher("/WEB-INF/views/viewFeedback.jsp").forward(req, resp);
    }
}

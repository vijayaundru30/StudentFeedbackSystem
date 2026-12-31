package com.ucen.feedback.servlet;

import com.ucen.feedback.dao.FeedbackDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** GET /summary (admin only) : average rating for every course and faculty. */
@WebServlet("/summary")
public class SummaryServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(SummaryServlet.class.getName());
    private final FeedbackDAO dao = new FeedbackDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("summaries", dao.getCourseSummaries());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Could not load summary", e);
            req.setAttribute("error", "Could not load the summary. Please check the database connection.");
        }
        req.getRequestDispatcher("/WEB-INF/views/summary.jsp").forward(req, resp);
    }
}

package com.ucen.feedback.servlet;

import com.ucen.feedback.dao.FeedbackDAO;
import com.ucen.feedback.model.Feedback;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** GET /exportCsv (admin only, protected by AdminAuthFilter): downloads all feedback as a CSV file. */
@WebServlet("/exportCsv")
public class ExportCsvServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ExportCsvServlet.class.getName());
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final FeedbackDAO dao = new FeedbackDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Feedback> list;
        try {
            list = dao.findAll();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "CSV export failed", e);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Could not export feedback. Please check the database connection.");
            return;
        }

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"feedback_" + LocalDate.now() + ".csv\"");

        PrintWriter out = resp.getWriter();
        out.write('﻿'); // byte-order mark so Excel opens UTF-8 correctly
        out.write("ID,Roll No,Name,Email,Course,Faculty,Teaching,Content,Interaction,Overall,Average,Comments,Submitted\r\n");
        for (Feedback f : list) {
            out.write(f.getFeedbackId() + ","
                    + text(f.getRollNo()) + ","
                    + text(f.getStudentName()) + ","
                    + text(f.getEmail()) + ","
                    + text(f.getCourse()) + ","
                    + text(f.getFaculty()) + ","
                    + f.getTeaching() + ","
                    + f.getContent() + ","
                    + f.getInteraction() + ","
                    + f.getOverall() + ","
                    + f.getAverageRating() + ","
                    + text(f.getComments()) + ","
                    + (f.getSubmittedOn() == null ? "" : f.getSubmittedOn().toLocalDateTime().format(STAMP))
                    + "\r\n");
        }
        out.flush();
    }

    /**
     * Makes a text value safe for CSV:
     *  - cells starting with = + - @ would be run as formulas by Excel, so a quote is put in front
     *  - values containing a comma, quote or line break are wrapped in quotes
     */
    static String text(String value) {
        if (value == null) {
            return "";
        }
        String v = value;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            v = "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}

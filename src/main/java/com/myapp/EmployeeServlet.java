package com.myapp;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.sql.*;

@WebServlet(urlPatterns = {"/employees", "/employees/*"})
public class EmployeeServlet extends HttpServlet {

    private static final String DB_URL  = "jdbc:postgresql://192.168.100.30:5432/mydb";
    private static final String DB_USER = "postgres";
    private static final String DB_PASS = "postgres";

    // READ — sab employees dikhao
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setContentType("text/html");
        PrintWriter out = res.getWriter();
        out.println("<html><body><h2>Employees</h2>");
        out.println("<table border='1'><tr><th>ID</th><th>Name</th><th>Dept</th><th>Salary</th></tr>");
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM employees ORDER BY id")) {
            while (r.next()) {
                out.println("<tr><td>" + r.getInt("id") + "</td><td>"
                    + r.getString("name") + "</td><td>"
                    + r.getString("department") + "</td><td>"
                    + r.getDouble("salary") + "</td></tr>");
            }
        } catch (SQLException e) {
            out.println("<tr><td colspan='4'>DB Error: " + e.getMessage() + "</td></tr>");
        }
        out.println("</table>");
        out.println("<h3>Add Employee</h3>");
        out.println("<form method='post' action='employees'>");
        out.println("Name: <input name='name'/> ");
        out.println("Dept: <input name='department'/> ");
        out.println("Salary: <input name='salary'/> ");
        out.println("<input type='submit' value='Add'/></form>");
        out.println("</body></html>");
    }

    // CREATE — naya employee add karo
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = c.prepareStatement(
                 "INSERT INTO employees (name, department, salary) VALUES (?,?,?)")) {
            ps.setString(1, req.getParameter("name"));
            ps.setString(2, req.getParameter("department"));
            ps.setDouble(3, Double.parseDouble(req.getParameter("salary")));
            ps.executeUpdate();
        } catch (SQLException e) {
            res.getWriter().println("Error: " + e.getMessage());
            return;
        }
        res.sendRedirect(req.getContextPath() + "/employees");
    }
}

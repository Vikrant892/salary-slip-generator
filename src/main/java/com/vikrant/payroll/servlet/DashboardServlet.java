package com.vikrant.payroll.servlet;

import com.vikrant.payroll.dao.EmployeeDAO;
import com.vikrant.payroll.model.Employee;
import com.vikrant.payroll.util.CsrfUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private EmployeeDAO employeeDAO;

    @Override
    public void init() throws ServletException {
        employeeDAO = new EmployeeDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // check if user is logged in
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect("login");
            return;
        }

        Employee currentUser = (Employee) session.getAttribute("loggedInUser");
        String role = currentUser.getRole();

        if ("admin".equals(role)) {
            // admin sees all employees
            List<Employee> allEmployees = employeeDAO.getAllEmployees();
            request.setAttribute("employees", allEmployees);
            request.setAttribute("isAdmin", true);
            System.out.println("Admin dashboard - loaded " + allEmployees.size() + " employees");
        } else {
            // regular employee just sees their own info
            Employee freshData = employeeDAO.getEmployeeById(currentUser.getId());
            request.setAttribute("employee", freshData);
            request.setAttribute("isAdmin", false);
        }

        // set csrf token for forms
        CsrfUtil.getToken(request);
        request.getRequestDispatcher("dashboard.jsp").forward(request, response);
    }

    // handle logout via POST
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // validate CSRF token on POST
        if (!CsrfUtil.isValid(request)) {
            response.sendRedirect("login");
            return;
        }

        String action = request.getParameter("action");

        if ("logout".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                System.out.println("User logging out");
                session.invalidate();
            }
            response.sendRedirect("login");
        } else {
            // just redirect back to dashboard for anything else
            doGet(request, response);
        }
    }
}

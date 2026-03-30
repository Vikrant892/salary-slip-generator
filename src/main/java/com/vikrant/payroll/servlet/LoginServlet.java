package com.vikrant.payroll.servlet;

import com.vikrant.payroll.dao.EmployeeDAO;
import com.vikrant.payroll.model.Employee;
import com.vikrant.payroll.util.CsrfUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private EmployeeDAO employeeDAO;

    @Override
    public void init() throws ServletException {
        employeeDAO = new EmployeeDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // set csrf token and show the login page
        CsrfUtil.getToken(request);
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // validate CSRF token
        if (!CsrfUtil.isValid(request)) {
            request.setAttribute("error", "Invalid form submission. Please try again.");
            CsrfUtil.getToken(request);
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // basic validation, nothing fancy
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Please enter both email and password");
            CsrfUtil.getToken(request);
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        // check credentials against db
        Employee emp = employeeDAO.authenticate(email.trim(), password.trim());

        if (emp != null) {
            // session stuff
            HttpSession session = request.getSession();
            session.setAttribute("loggedInUser", emp);
            session.setAttribute("userId", emp.getId());
            session.setAttribute("userRole", emp.getRole());
            session.setMaxInactiveInterval(30 * 60); // 30 min timeout

            System.out.println("User logged in: " + emp.getEmail() + " role: " + emp.getRole());

            response.sendRedirect("dashboard");
        } else {
            request.setAttribute("error", "Invalid email or password. Try again.");
            CsrfUtil.getToken(request);
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}

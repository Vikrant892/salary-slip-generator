package com.vikrant.payroll.dao;

import com.vikrant.payroll.model.Employee;
import com.vikrant.payroll.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    private Connection conn;

    public EmployeeDAO() {
        this.conn = DBConnection.getInstance().getConnection();
    }

    // authenticate user - returns employee object if valid
    public Employee authenticate(String email, String password) {
        Employee emp = null;
        try {
            String sql = "SELECT * FROM employees WHERE email = ? AND password = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);  // yeah i know, should hash this. maybe later

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                emp = mapResultSetToEmployee(rs);
                System.out.println("Login successful for: " + email);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error during authentication");
            e.printStackTrace();
        }
        return emp;
    }

    // get all employees - for admin dashboard
    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        try {
            String sql = "SELECT * FROM employees ORDER BY name";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Error fetching all employees");
            e.printStackTrace();
        }
        return employees;
    }

    // get single employee by id
    public Employee getEmployeeById(int id) {
        Employee emp = null;
        try {
            String sql = "SELECT * FROM employees WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                emp = mapResultSetToEmployee(rs);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Error getting employee by id: " + id);
            e.printStackTrace();
        }
        return emp;
    }

    // add new employee
    public boolean addEmployee(Employee emp) {
        try {
            String sql = "INSERT INTO employees (name, email, password, department, designation, basic_salary, role) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, emp.getName());
            ps.setString(2, emp.getEmail());
            ps.setString(3, emp.getPassword());
            ps.setString(4, emp.getDepartment());
            ps.setString(5, emp.getDesignation());
            ps.setDouble(6, emp.getBasicSalary());
            ps.setString(7, emp.getRole());

            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error adding employee: " + emp.getName());
            e.printStackTrace();
            return false;
        }
    }

    // update employee details
    public boolean updateEmployee(Employee emp) {
        try {
            String sql = "UPDATE employees SET name=?, email=?, department=?, designation=?, basic_salary=?, role=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, emp.getName());
            ps.setString(2, emp.getEmail());
            ps.setString(3, emp.getDepartment());
            ps.setString(4, emp.getDesignation());
            ps.setDouble(5, emp.getBasicSalary());
            ps.setString(6, emp.getRole());
            ps.setInt(7, emp.getId());

            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error updating employee id: " + emp.getId());
            e.printStackTrace();
            return false;
        }
    }

    // delete employee
    public boolean deleteEmployee(int id) {
        try {
            String sql = "DELETE FROM employees WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting employee id: " + id);
            e.printStackTrace();
            return false;
        }
    }

    // save salary slip to history
    public boolean saveSalaryHistory(int empId, String month, int year, double grossPay, double deductions, double netPay) {
        try {
            String sql = "INSERT INTO salary_history (employee_id, month, year, gross_pay, total_deductions, net_pay, generated_date) VALUES (?, ?, ?, ?, ?, ?, NOW())";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, empId);
            ps.setString(2, month);
            ps.setInt(3, year);
            ps.setDouble(4, grossPay);
            ps.setDouble(5, deductions);
            ps.setDouble(6, netPay);

            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("Error saving salary history");
            e.printStackTrace();
            return false;
        }
    }

    // helper to map resultset row to Employee object
    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setId(rs.getInt("id"));
        emp.setName(rs.getString("name"));
        emp.setEmail(rs.getString("email"));
        emp.setPassword(rs.getString("password"));
        emp.setDepartment(rs.getString("department"));
        emp.setDesignation(rs.getString("designation"));
        emp.setBasicSalary(rs.getDouble("basic_salary"));
        emp.setRole(rs.getString("role"));
        return emp;
    }
}

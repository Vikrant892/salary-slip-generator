package com.vikrant.payroll.model;

public class Employee {

    private int id;
    private String name;
    private String email;
    private String password;
    private String department;
    private String designation;
    private double basicSalary;
    private String role; // admin or employee

    public Employee() {
        // default constructor
    }

    public Employee(int id, String name, String email, String department,
                    String designation, double basicSalary, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.designation = designation;
        this.basicSalary = basicSalary;
        this.role = role;
    }

    // getters and setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public String toString() {
        return "Employee [id=" + id + ", name=" + name + ", dept=" + department + "]";
    }
}

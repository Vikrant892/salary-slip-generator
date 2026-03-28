package com.vikrant.payroll.model;

import java.util.HashMap;
import java.util.Map;

public class SalarySlip {

    private Employee employee;
    private String month;
    private int year;
    private Map<String, Double> earnings;
    private Map<String, Double> deductions;
    private double grossPay;
    private double netPay;

    public SalarySlip() {
        this.earnings = new HashMap<>();
        this.deductions = new HashMap<>();
    }

    public SalarySlip(Employee employee, String month, int year) {
        this.employee = employee;
        this.month = month;
        this.year = year;
        this.earnings = new HashMap<>();
        this.deductions = new HashMap<>();
    }

    // calculate everything based on basic salary
    public void calculate() {
        double basic = employee.getBasicSalary();

        // earnings
        earnings.put("Basic Salary", basic);
        earnings.put("HRA", basic * 0.40);          // 40% of basic
        earnings.put("Dearness Allowance", basic * 0.15); // 15% of basic

        double totalEarnings = 0;
        for (double val : earnings.values()) {
            totalEarnings += val;
        }
        this.grossPay = totalEarnings;

        // deductions
        deductions.put("Provident Fund", basic * 0.12);  // 12% of basic

        // tax only if gross > 50k
        if (grossPay > 50000) {
            deductions.put("Income Tax", grossPay * 0.10);
        } else {
            deductions.put("Income Tax", 0.0);
        }

        double totalDeductions = 0;
        for (double val : deductions.values()) {
            totalDeductions += val;
        }

        this.netPay = grossPay - totalDeductions;
    }

    // getters and setters

    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public Map<String, Double> getEarnings() { return earnings; }
    public void setEarnings(Map<String, Double> earnings) { this.earnings = earnings; }

    public Map<String, Double> getDeductions() { return deductions; }
    public void setDeductions(Map<String, Double> deductions) { this.deductions = deductions; }

    public double getGrossPay() { return grossPay; }
    public double getNetPay() { return netPay; }
    public void setNetPay(double netPay) { this.netPay = netPay; }
}

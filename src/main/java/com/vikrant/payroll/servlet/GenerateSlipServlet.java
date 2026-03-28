package com.vikrant.payroll.servlet;

import com.vikrant.payroll.dao.EmployeeDAO;
import com.vikrant.payroll.model.Employee;
import com.vikrant.payroll.model.SalarySlip;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;

@WebServlet("/generateSlip")
public class GenerateSlipServlet extends HttpServlet {

    private EmployeeDAO employeeDAO;

    @Override
    public void init() throws ServletException {
        employeeDAO = new EmployeeDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // check session first
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedInUser") == null) {
            response.sendRedirect("login");
            return;
        }

        String empIdStr = request.getParameter("empId");
        String month = request.getParameter("month");
        String yearStr = request.getParameter("year");
        String format = request.getParameter("format"); // "pdf" or "view"

        // basic validation
        if (empIdStr == null || month == null || yearStr == null) {
            response.sendRedirect("dashboard");
            return;
        }

        int empId = Integer.parseInt(empIdStr);
        int year = Integer.parseInt(yearStr);

        // security check - employees can only see their own slip
        Employee currentUser = (Employee) session.getAttribute("loggedInUser");
        if (!"admin".equals(currentUser.getRole()) && currentUser.getId() != empId) {
            System.out.println("WARN: user " + currentUser.getId() + " tried to access slip for " + empId);
            response.sendRedirect("dashboard");
            return;
        }

        Employee emp = employeeDAO.getEmployeeById(empId);
        if (emp == null) {
            request.setAttribute("error", "Employee not found");
            request.getRequestDispatcher("dashboard.jsp").forward(request, response);
            return;
        }

        // generate the salary slip
        SalarySlip slip = new SalarySlip(emp, month, year);
        slip.calculate();

        // save to history
        double totalDeductions = 0;
        for (double d : slip.getDeductions().values()) {
            totalDeductions += d;
        }
        employeeDAO.saveSalaryHistory(empId, month, year, slip.getGrossPay(), totalDeductions, slip.getNetPay());

        if ("pdf".equals(format)) {
            // generate pdf
            generatePDF(response, slip);
        } else {
            // just show on page
            request.setAttribute("slip", slip);
            request.getRequestDispatcher("dashboard.jsp").forward(request, response);
        }
    }

    private void generatePDF(HttpServletResponse response, SalarySlip slip) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=salary_slip_" + slip.getEmployee().getName().replace(" ", "_") + "_" + slip.getMonth() + "_" + slip.getYear() + ".pdf");

        try {
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            OutputStream out = response.getOutputStream();
            PdfWriter.getInstance(document, out);
            document.open();

            // title
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
            Paragraph title = new Paragraph("SALARY SLIP", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" ")); // spacer

            // month/year
            Font subFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);
            Paragraph period = new Paragraph("Month: " + slip.getMonth() + " " + slip.getYear(), subFont);
            period.setAlignment(Element.ALIGN_CENTER);
            document.add(period);

            document.add(new Paragraph(" "));

            // employee info table
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            addTableRow(infoTable, "Employee Name", slip.getEmployee().getName());
            addTableRow(infoTable, "Employee ID", String.valueOf(slip.getEmployee().getId()));
            addTableRow(infoTable, "Department", slip.getEmployee().getDepartment());
            addTableRow(infoTable, "Designation", slip.getEmployee().getDesignation());
            document.add(infoTable);

            document.add(new Paragraph(" "));

            // earnings table
            Font sectionFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);
            document.add(new Paragraph("Earnings", sectionFont));

            PdfPTable earningsTable = new PdfPTable(2);
            earningsTable.setWidthPercentage(100);
            for (Map.Entry<String, Double> entry : slip.getEarnings().entrySet()) {
                addTableRow(earningsTable, entry.getKey(), String.format("%.2f", entry.getValue()));
            }
            addTableRow(earningsTable, "Gross Pay", String.format("%.2f", slip.getGrossPay()));
            document.add(earningsTable);

            document.add(new Paragraph(" "));

            // deductions table
            document.add(new Paragraph("Deductions", sectionFont));

            PdfPTable deductionsTable = new PdfPTable(2);
            deductionsTable.setWidthPercentage(100);
            double totalDed = 0;
            for (Map.Entry<String, Double> entry : slip.getDeductions().entrySet()) {
                addTableRow(deductionsTable, entry.getKey(), String.format("%.2f", entry.getValue()));
                totalDed += entry.getValue();
            }
            addTableRow(deductionsTable, "Total Deductions", String.format("%.2f", totalDed));
            document.add(deductionsTable);

            document.add(new Paragraph(" "));

            // net pay
            Font netFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
            Paragraph netPay = new Paragraph("Net Pay: Rs. " + String.format("%.2f", slip.getNetPay()), netFont);
            netPay.setAlignment(Element.ALIGN_RIGHT);
            document.add(netPay);

            document.close();
            out.flush();

        } catch (DocumentException e) {
            System.out.println("Error generating PDF");
            e.printStackTrace();
            throw new IOException("PDF generation failed", e);
        }
    }

    // helper to add rows to pdf table
    private void addTableRow(PdfPTable table, String label, String value) {
        Font cellFont = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL);
        PdfPCell labelCell = new PdfPCell(new Phrase(label, cellFont));
        PdfPCell valueCell = new PdfPCell(new Phrase(value, cellFont));
        labelCell.setPadding(5);
        valueCell.setPadding(5);
        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}

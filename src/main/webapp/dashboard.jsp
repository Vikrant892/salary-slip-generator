<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.vikrant.payroll.model.Employee" %>
<%@ page import="com.vikrant.payroll.model.SalarySlip" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%!
    // XSS escape helper
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - Salary Slip Generator</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="css/style.css" rel="stylesheet">
</head>
<body class="bg-dark text-light">

    <!-- Navbar -->
    <nav class="navbar navbar-dark bg-dark border-bottom border-secondary">
        <div class="container-fluid">
            <span class="navbar-brand">Salary Slip Generator</span>
            <div class="d-flex align-items-center">
                <%
                    Employee loggedIn = (Employee) session.getAttribute("loggedInUser");
                    if (loggedIn != null) {
                %>
                    <span class="text-muted me-3">Welcome, <%= esc(loggedIn.getName()) %></span>
                <% } %>
                <form method="post" action="dashboard" class="d-inline">
                    <input type="hidden" name="action" value="logout">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <button type="submit" class="btn btn-outline-danger btn-sm">Logout</button>
                </form>
            </div>
        </div>
    </nav>

    <div class="container mt-4">

        <c:if test="${not empty error}">
            <div class="alert alert-danger"><c:out value="${error}" /></div>
        </c:if>

        <%-- Check if salary slip is being displayed --%>
        <% SalarySlip slip = (SalarySlip) request.getAttribute("slip"); %>
        <% if (slip != null) { %>
            <!-- Salary Slip Display -->
            <div class="card bg-dark border-secondary mb-4">
                <div class="card-header border-secondary">
                    <h4 class="mb-0">Salary Slip - <%= esc(slip.getMonth()) %> <%= slip.getYear() %></h4>
                </div>
                <div class="card-body">
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <p><strong>Name:</strong> <%= esc(slip.getEmployee().getName()) %></p>
                            <p><strong>Department:</strong> <%= esc(slip.getEmployee().getDepartment()) %></p>
                        </div>
                        <div class="col-md-6">
                            <p><strong>Designation:</strong> <%= esc(slip.getEmployee().getDesignation()) %></p>
                            <p><strong>Employee ID:</strong> <%= slip.getEmployee().getId() %></p>
                        </div>
                    </div>

                    <div class="row">
                        <div class="col-md-6">
                            <h5 class="text-success">Earnings</h5>
                            <table class="table table-dark table-bordered">
                                <% for (Map.Entry<String, Double> entry : slip.getEarnings().entrySet()) { %>
                                <tr>
                                    <td><%= esc(entry.getKey()) %></td>
                                    <td class="text-end">Rs. <%= String.format("%.2f", entry.getValue()) %></td>
                                </tr>
                                <% } %>
                                <tr class="table-secondary">
                                    <td><strong>Gross Pay</strong></td>
                                    <td class="text-end"><strong>Rs. <%= String.format("%.2f", slip.getGrossPay()) %></strong></td>
                                </tr>
                            </table>
                        </div>
                        <div class="col-md-6">
                            <h5 class="text-danger">Deductions</h5>
                            <table class="table table-dark table-bordered">
                                <% double totalDed = 0; %>
                                <% for (Map.Entry<String, Double> entry : slip.getDeductions().entrySet()) { %>
                                <tr>
                                    <td><%= esc(entry.getKey()) %></td>
                                    <td class="text-end">Rs. <%= String.format("%.2f", entry.getValue()) %></td>
                                </tr>
                                <% totalDed += entry.getValue(); %>
                                <% } %>
                                <tr class="table-secondary">
                                    <td><strong>Total Deductions</strong></td>
                                    <td class="text-end"><strong>Rs. <%= String.format("%.2f", totalDed) %></strong></td>
                                </tr>
                            </table>
                        </div>
                    </div>

                    <div class="text-end mt-3">
                        <h4>Net Pay: <span class="text-success">Rs. <%= String.format("%.2f", slip.getNetPay()) %></span></h4>
                    </div>

                    <div class="mt-3">
                        <a href="generateSlip?empId=<%= slip.getEmployee().getId() %>&month=<%= java.net.URLEncoder.encode(slip.getMonth(), "UTF-8") %>&year=<%= slip.getYear() %>&format=pdf"
                           class="btn btn-primary">Download PDF</a>
                        <a href="dashboard" class="btn btn-secondary">Back to Dashboard</a>
                    </div>
                </div>
            </div>
        <% } %>

        <%-- Admin view - show all employees --%>
        <% Boolean isAdmin = (Boolean) request.getAttribute("isAdmin"); %>
        <% if (isAdmin != null && isAdmin) { %>
            <div class="card bg-dark border-secondary mb-4">
                <div class="card-header border-secondary">
                    <h4 class="mb-0">All Employees</h4>
                </div>
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-dark table-hover table-bordered">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Name</th>
                                    <th>Email</th>
                                    <th>Department</th>
                                    <th>Designation</th>
                                    <th>Basic Salary</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <%
                                    List<Employee> employees = (List<Employee>) request.getAttribute("employees");
                                    if (employees != null) {
                                        for (Employee emp : employees) {
                                %>
                                <tr>
                                    <td><%= emp.getId() %></td>
                                    <td><%= esc(emp.getName()) %></td>
                                    <td><%= esc(emp.getEmail()) %></td>
                                    <td><%= esc(emp.getDepartment()) %></td>
                                    <td><%= esc(emp.getDesignation()) %></td>
                                    <td>Rs. <%= String.format("%.2f", emp.getBasicSalary()) %></td>
                                    <td>
                                        <button class="btn btn-sm btn-success" data-bs-toggle="modal"
                                                data-bs-target="#slipModal" data-empid="<%= emp.getId() %>">
                                            Generate Slip
                                        </button>
                                    </td>
                                </tr>
                                <%
                                        }
                                    }
                                %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

        <% } else if (isAdmin != null && !isAdmin) { %>
            <%-- Employee view - show own info --%>
            <%
                Employee emp = (Employee) request.getAttribute("employee");
                if (emp != null) {
            %>
            <div class="card bg-dark border-secondary mb-4">
                <div class="card-header border-secondary">
                    <h4 class="mb-0">My Profile</h4>
                </div>
                <div class="card-body">
                    <div class="row">
                        <div class="col-md-6">
                            <p><strong>Name:</strong> <%= esc(emp.getName()) %></p>
                            <p><strong>Email:</strong> <%= esc(emp.getEmail()) %></p>
                            <p><strong>Department:</strong> <%= esc(emp.getDepartment()) %></p>
                        </div>
                        <div class="col-md-6">
                            <p><strong>Designation:</strong> <%= esc(emp.getDesignation()) %></p>
                            <p><strong>Basic Salary:</strong> Rs. <%= String.format("%.2f", emp.getBasicSalary()) %></p>
                        </div>
                    </div>
                    <button class="btn btn-success mt-3" data-bs-toggle="modal"
                            data-bs-target="#slipModal" data-empid="<%= emp.getId() %>">
                        Generate My Salary Slip
                    </button>
                </div>
            </div>
            <% } %>
        <% } %>
    </div>

    <!-- Modal for selecting month/year -->
    <div class="modal fade" id="slipModal" tabindex="-1">
        <div class="modal-dialog">
            <div class="modal-content bg-dark text-light border-secondary">
                <div class="modal-header border-secondary">
                    <h5 class="modal-title">Generate Salary Slip</h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <form id="slipForm" method="get" action="generateSlip">
                    <div class="modal-body">
                        <input type="hidden" name="empId" id="modalEmpId">
                        <div class="mb-3">
                            <label for="month" class="form-label">Month</label>
                            <select name="month" id="month" class="form-select bg-secondary text-light border-0">
                                <option value="January">January</option>
                                <option value="February">February</option>
                                <option value="March">March</option>
                                <option value="April">April</option>
                                <option value="May">May</option>
                                <option value="June">June</option>
                                <option value="July">July</option>
                                <option value="August">August</option>
                                <option value="September">September</option>
                                <option value="October">October</option>
                                <option value="November">November</option>
                                <option value="December">December</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label for="year" class="form-label">Year</label>
                            <select name="year" id="year" class="form-select bg-secondary text-light border-0">
                                <option value="2024">2024</option>
                                <option value="2025">2025</option>
                                <option value="2026">2026</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Format</label>
                            <div>
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="format" value="view" id="viewRadio" checked>
                                    <label class="form-check-label" for="viewRadio">View on Page</label>
                                </div>
                                <div class="form-check form-check-inline">
                                    <input class="form-check-input" type="radio" name="format" value="pdf" id="pdfRadio">
                                    <label class="form-check-label" for="pdfRadio">Download PDF</label>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="modal-footer border-secondary">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-primary">Generate</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // set employee id when modal opens
        var slipModal = document.getElementById('slipModal');
        slipModal.addEventListener('show.bs.modal', function (event) {
            var button = event.relatedTarget;
            var empId = button.getAttribute('data-empid');
            document.getElementById('modalEmpId').value = empId;
        });
    </script>
</body>
</html>

# Salary Slip Generator

This is my final year mini project for the Java web development class. It is a simple employee payroll system that lets admins generate salary slips for employees and export them as PDFs.

I built this over a couple of weeks as part of my coursework. It is not production-ready or anything but it covers the basics of servlet-based web apps with database connectivity.

## Features

- Login system with session management (admin and employee roles)
- Admin dashboard to view all employees
- Employee dashboard to view own profile
- Salary slip generation with breakdown of earnings and deductions
- PDF export using iText library
- Salary calculation: HRA (40% of basic), DA (15%), PF (12%), Tax (10% if gross > 50k)
- Salary history stored in database
- Dark themed UI with Bootstrap 5

## Tech Stack

- Java 11 with Servlets and JSP
- MySQL for database
- Maven for build management
- Bootstrap 5 for frontend
- iText 5 for PDF generation
- Apache Tomcat 9 for deployment

## Setup Instructions

1. **Create the database**

   Open MySQL and run the schema file:
   ```sql
   source database/schema.sql
   ```
   This creates the `payroll` database with the required tables and inserts some sample data.

2. **Configure database connection**

   Edit `src/main/resources/db.properties` and set your MySQL password:
   ```
   db.url=jdbc:mysql://localhost:3306/payroll
   db.user=root
   db.password=your_actual_password_here
   ```

3. **Build the project**
   ```bash
   mvn clean package
   ```

4. **Deploy to Tomcat**

   Copy `target/salary-slip-generator.war` to your Tomcat webapps directory, or deploy through the Tomcat Manager.

5. **Access the application**

   Open `http://localhost:8080/salary-slip-generator/login`

## Default Login Credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@payroll.com | admin123 |
| Employee | rahul@payroll.com | pass123 |
| Employee | priya@payroll.com | pass123 |
| Employee | amit@payroll.com | pass123 |

## Project Structure

```
src/main/java/com/vikrant/payroll/
  servlet/     - LoginServlet, DashboardServlet, GenerateSlipServlet
  model/       - Employee, SalarySlip POJOs
  dao/         - EmployeeDAO for database operations
  util/        - DBConnection singleton

src/main/webapp/
  login.jsp      - Login page
  dashboard.jsp  - Main dashboard with salary slip display
  css/style.css  - Custom dark theme styles
  WEB-INF/web.xml - Servlet mappings
```

## Screenshots

(will add later when I get time to take them)

## Known Issues

- Passwords are stored in plain text (I know, I should hash them but ran out of time)
- The DB connection is a basic singleton, does not use connection pooling
- No input sanitization on some fields
- PDF styling could be better

## License

This is a college project, feel free to use it however you want.

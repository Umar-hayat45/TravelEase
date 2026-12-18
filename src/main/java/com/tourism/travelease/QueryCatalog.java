package com.tourism.travelease;

import java.util.List;
import java.util.Optional;

/**
 * Every SQL query that sits behind a button in the frontend.
 * The frontend asks QueryController for this list, shows the SQL text
 * and runs the query through MySQL when the button is clicked.
 * A "?" is a prepared-statement parameter filled from the input box.
 */
public final class QueryCatalog {

    /** paramType: null (no input), int, decimal, like, date or text */
    public record Q(String key, String category, String title, String sql,
                    String paramType, String paramLabel, String sample) {}

    public static final List<Q> ALL = List.of(
        new Q("dash-customers", "Dashboard", "Total customers",
            """
                SELECT COUNT(*) AS Total
                FROM Customer
                """,
            null, null, null),
        new Q("dash-destinations", "Dashboard", "Total destinations",
            """
                SELECT COUNT(*) AS Total
                FROM Destination
                """,
            null, null, null),
        new Q("dash-packages", "Dashboard", "Total packages",
            """
                SELECT COUNT(*) AS Total
                FROM Tour_Package
                """,
            null, null, null),
        new Q("dash-bookings", "Dashboard", "Total bookings",
            """
                SELECT COUNT(*) AS Total
                FROM Booking
                """,
            null, null, null),
        new Q("dash-revenue", "Dashboard", "Total revenue",
            """
                SELECT COALESCE(SUM(Amount), 0) AS Total
                FROM Payment
                """,
            null, null, null),
        new Q("dash-status", "Dashboard", "Bookings by status (GROUP BY)",
            """
                SELECT Booking_Status AS Status, COUNT(*) AS Total
                FROM Booking
                GROUP BY Booking_Status
                """,
            null, null, null),
        new Q("dash-recent", "Dashboard", "Recent bookings (VIEW)",
            """
                SELECT Booking_ID, Customer, Package, Booking_Date, Total_Amount, Status
                FROM vw_booking_details
                ORDER BY Booking_ID DESC
                LIMIT 5
                """,
            null, null, null),
        new Q("search-booking", "Search", "Booking by Booking ID (4-table JOIN)",
            """
                SELECT b.Booking_ID, c.Customer_ID, c.Name AS Customer, p.Package_ID, p.Package_Name AS Package,
                       d.Destination_Name AS Destination, b.Booking_Date, b.Number_of_People AS People,
                       b.Booking_Status AS Status
                FROM Booking b
                INNER JOIN Customer c      ON b.Customer_ID = c.Customer_ID
                INNER JOIN Tour_Package p  ON b.Package_ID  = p.Package_ID
                INNER JOIN Destination d   ON p.Destination_ID = d.Destination_ID
                WHERE b.Booking_ID = ?
                """,
            "int", "Booking ID, e.g. 1", "1"),
        new Q("search-customer", "Search", "Bookings of a Customer ID (JOIN)",
            """
                SELECT b.Booking_ID, c.Customer_ID, c.Name AS Customer, p.Package_ID, p.Package_Name AS Package,
                       d.Destination_Name AS Destination, b.Booking_Date, b.Number_of_People AS People,
                       b.Booking_Status AS Status
                FROM Booking b
                INNER JOIN Customer c      ON b.Customer_ID = c.Customer_ID
                INNER JOIN Tour_Package p  ON b.Package_ID  = p.Package_ID
                INNER JOIN Destination d   ON p.Destination_ID = d.Destination_ID
                WHERE c.Customer_ID = ?
                """,
            "int", "Customer ID, e.g. 1", "1"),
        new Q("search-package", "Search", "Bookings of a Package ID (JOIN)",
            """
                SELECT b.Booking_ID, c.Customer_ID, c.Name AS Customer, p.Package_ID, p.Package_Name AS Package,
                       d.Destination_Name AS Destination, b.Booking_Date, b.Number_of_People AS People,
                       b.Booking_Status AS Status
                FROM Booking b
                INNER JOIN Customer c      ON b.Customer_ID = c.Customer_ID
                INNER JOIN Tour_Package p  ON b.Package_ID  = p.Package_ID
                INNER JOIN Destination d   ON p.Destination_ID = d.Destination_ID
                WHERE p.Package_ID = ?
                """,
            "int", "Package ID, e.g. 1", "1"),
        new Q("search-customer-id", "Search", "Customer by Customer ID (SELECT)",
            """
                SELECT Customer_ID, Name, CNIC_Passport_No, Phone, Email, Address
                FROM Customer
                WHERE Customer_ID = ?
                """,
            "int", "Customer ID, e.g. 1", "1"),
        new Q("search-customer-name", "Search", "Customer by name (LIKE)",
            """
                SELECT Customer_ID, Name, CNIC_Passport_No, Phone, Email, Address
                FROM Customer
                WHERE Name LIKE ?
                ORDER BY Name
                """,
            "like", "Part of a name, e.g. Ali", "Ali"),
        new Q("search-destination", "Search", "Destination by name or city (LIKE + CONCAT)",
            """
                SELECT Destination_ID, Destination_Name, Country, City, Description
                FROM Destination
                WHERE CONCAT(Destination_Name, ' ', City) LIKE ?
                ORDER BY Destination_Name
                """,
            "like", "Name or city, e.g. Hunza", "Hunza"),
        new Q("filter-status", "Filter", "Bookings by status (WHERE, VIEW)",
            """
                SELECT Booking_ID, Customer, Package, Booking_Date, People, Total_Amount, Status
                FROM vw_booking_details
                WHERE Status = ?
                ORDER BY Booking_ID
                """,
            "text", "Pending, Confirmed or Cancelled", "Confirmed"),
        new Q("filter-fromdate", "Filter", "Bookings from a date (WHERE on DATE)",
            """
                SELECT Booking_ID, Customer, Package, Booking_Date, Status
                FROM vw_booking_details
                WHERE Booking_Date >= ?
                ORDER BY Booking_Date
                """,
            "date", "Date, e.g. 2026-11-01", "2026-11-01"),
        new Q("filter-maxprice", "Filter", "Packages up to a maximum price (JOIN, ORDER BY)",
            """
                SELECT p.Package_ID, p.Package_Name, d.Destination_Name AS Destination, p.Duration_Days, p.Price
                FROM Tour_Package p
                INNER JOIN Destination d ON p.Destination_ID = d.Destination_ID
                WHERE p.Price <= ?
                ORDER BY p.Price
                """,
            "decimal", "Maximum price, e.g. 40000", "40000"),
        new Q("filter-minrating", "Filter", "Hotels with a minimum rating (JOIN)",
            """
                SELECT h.Hotel_ID, h.Hotel_Name, d.Destination_Name AS Destination, h.Contact_No, h.Rating
                FROM Hotel h
                INNER JOIN Destination d ON h.Destination_ID = d.Destination_ID
                WHERE h.Rating >= ?
                ORDER BY h.Rating DESC, h.Hotel_Name
                """,
            "int", "Minimum rating 1-5", "4"),
        new Q("report-salary", "Report", "Monthly salary report by job title (GROUP BY)",
            """
                SELECT Job_Title, COUNT(*) AS Employees,
                       SUM(Salary) AS Monthly_Salary_Expense,
                       ROUND(AVG(Salary), 0) AS Average_Salary,
                       MIN(Salary) AS Lowest, MAX(Salary) AS Highest
                FROM Employee
                GROUP BY Job_Title
                ORDER BY Monthly_Salary_Expense DESC
                """,
            null, null, null),
        new Q("report-payroll", "Report", "Total monthly payroll",
            """
                SELECT COUNT(*) AS Employees,
                       SUM(Salary) AS Total_Monthly_Payroll,
                       ROUND(AVG(Salary), 0) AS Average_Salary
                FROM Employee
                """,
            null, null, null),
        new Q("report-revenue", "Report", "Monthly revenue report (DATE_FORMAT, GROUP BY)",
            """
                SELECT DATE_FORMAT(Payment_Date, '%Y-%m') AS Month,
                       COUNT(*) AS Payments,
                       SUM(Amount) AS Revenue
                FROM Payment
                GROUP BY DATE_FORMAT(Payment_Date, '%Y-%m')
                ORDER BY Month
                """,
            null, null, null),
        new Q("report-revenue-year", "Report", "Monthly revenue of a year (STORED PROCEDURE)",
            """
                CALL sp_monthly_revenue(?)
                """,
            "int", "Year, e.g. 2026", "2026"),
        new Q("report-popular", "Report", "Most popular packages (LEFT JOIN, COUNT)",
            """
                SELECT p.Package_ID, p.Package_Name,
                       COUNT(b.Booking_ID) AS Total_Bookings,
                       COALESCE(SUM(b.Number_of_People), 0) AS Total_Travellers
                FROM Tour_Package p
                LEFT JOIN Booking b ON p.Package_ID = b.Package_ID
                                   AND b.Booking_Status <> 'Cancelled'
                GROUP BY p.Package_ID, p.Package_Name
                ORDER BY Total_Bookings DESC, p.Package_Name
                """,
            null, null, null),
        new Q("report-balance", "Report", "Payment balance of every booking (VIEW)",
            """
                SELECT Booking_ID, Customer, Package, Status, Total_Amount, Total_Paid, Balance
                FROM vw_booking_balance
                ORDER BY Booking_ID
                """,
            null, null, null),
        new Q("report-rating", "Report", "Average rating of each destination (AVG, LEFT JOIN)",
            """
                SELECT d.Destination_Name AS Destination,
                       COUNT(r.Review_ID) AS Total_Reviews,
                       COALESCE(ROUND(AVG(r.Rating), 1), 0) AS Average_Rating
                FROM Destination d
                LEFT JOIN Review r ON d.Destination_ID = r.Destination_ID
                GROUP BY d.Destination_ID, d.Destination_Name
                ORDER BY Average_Rating DESC, Destination
                """,
            null, null, null),
        new Q("adv-sub-avg", "Advanced", "Packages above the average price (SUBQUERY)",
            """
                SELECT Package_Name, Price
                FROM Tour_Package
                WHERE Price > (SELECT AVG(Price) FROM Tour_Package)
                ORDER BY Price DESC
                """,
            null, null, null),
        new Q("adv-sub-nobooking", "Advanced", "Customers with no booking (SUBQUERY, NOT IN)",
            """
                SELECT Customer_ID, Name, Phone
                FROM Customer
                WHERE Customer_ID NOT IN (SELECT Customer_ID FROM Booking)
                """,
            null, null, null),
        new Q("adv-sub-dest", "Advanced", "Destinations having a package over 40000 (SUBQUERY, IN)",
            """
                SELECT Destination_ID, Destination_Name, City
                FROM Destination
                WHERE Destination_ID IN (SELECT Destination_ID FROM Tour_Package WHERE Price > 40000)
                """,
            null, null, null),
        new Q("adv-leftjoin", "Advanced", "All customers with booking count (LEFT JOIN)",
            """
                SELECT c.Customer_ID, c.Name, COUNT(b.Booking_ID) AS Total_Bookings
                FROM Customer c
                LEFT JOIN Booking b ON c.Customer_ID = b.Customer_ID
                GROUP BY c.Customer_ID, c.Name
                ORDER BY Total_Bookings DESC, c.Name
                """,
            null, null, null),
        new Q("adv-selfjoin", "Advanced", "Employees with their managers (SELF JOIN)",
            """
                SELECT e.Employee_ID, e.Name AS Employee, e.Job_Title, m.Name AS Manager
                FROM Employee e
                LEFT JOIN Employee m ON e.Manager_ID = m.Employee_ID
                ORDER BY e.Employee_ID
                """,
            null, null, null),
        new Q("adv-having", "Advanced", "Destinations with more than one package (HAVING)",
            """
                SELECT d.Destination_Name, COUNT(p.Package_ID) AS Total_Packages, AVG(p.Price) AS Average_Price
                FROM Destination d
                INNER JOIN Tour_Package p ON d.Destination_ID = p.Destination_ID
                GROUP BY d.Destination_ID, d.Destination_Name
                HAVING COUNT(p.Package_ID) > 1
                """,
            null, null, null),
        new Q("adv-char", "Advanced", "Character functions (UPPER, LOWER, LENGTH, MID, REPLACE)",
            """
                SELECT Customer_ID, UPPER(Name) AS Name_Upper, LOWER(Email) AS Email_Lower,
                       LENGTH(Name) AS Name_Length, MID(CNIC_Passport_No, 1, 5) AS CNIC_Prefix,
                       REPLACE(Address, ', Pakistan', '') AS City
                FROM Customer
                """,
            null, null, null),
        new Q("adv-date", "Advanced", "Date functions (YEAR, MONTHNAME, TIMESTAMPDIFF)",
            """
                SELECT Name, Hire_Date, YEAR(Hire_Date) AS Hire_Year, MONTHNAME(Hire_Date) AS Hire_Month,
                       TIMESTAMPDIFF(YEAR, Hire_Date, CURDATE()) AS Years_Of_Service
                FROM Employee
                ORDER BY Hire_Date
                """,
            null, null, null),
        new Q("adv-number", "Advanced", "Number function (ROUND) - price per day",
            """
                SELECT Package_Name, Price, Duration_Days, ROUND(Price / Duration_Days, 0) AS Price_Per_Day
                FROM Tour_Package
                ORDER BY Price_Per_Day DESC
                """,
            null, null, null),
        new Q("adv-view", "Advanced", "Booking details (VIEW)",
            """
                SELECT *
                FROM vw_booking_details
                ORDER BY Booking_ID
                """,
            null, null, null),
        new Q("adv-proc", "Advanced", "Customer booking history (STORED PROCEDURE)",
            """
                CALL sp_customer_history(?)
                """,
            "int", "Customer ID, e.g. 1", "1"),
        new Q("adv-guides", "Advanced", "Guides assigned to packages (4-table JOIN)",
            """
                SELECT p.Package_Name, e.Name AS Guide, tg.Experience_Years, pg.Assigned_Date
                FROM Package_Guide pg
                INNER JOIN Tour_Package p ON pg.Package_ID = p.Package_ID
                INNER JOIN Tour_Guide tg  ON pg.Guide_ID   = tg.Guide_ID
                INNER JOIN Employee e     ON tg.Employee_ID = e.Employee_ID
                ORDER BY p.Package_Name, e.Name
                """,
            null, null, null),
        new Q("adv-languages", "Advanced", "Languages spoken by each guide (GROUP_CONCAT)",
            """
                SELECT e.Name AS Guide, COUNT(gl.Language) AS Total_Languages,
                       GROUP_CONCAT(gl.Language ORDER BY gl.Language SEPARATOR ', ') AS Languages
                FROM Tour_Guide tg
                INNER JOIN Employee e        ON tg.Employee_ID = e.Employee_ID
                INNER JOIN Guide_Language gl ON tg.Guide_ID   = gl.Guide_ID
                GROUP BY tg.Guide_ID, e.Name
                """,
            null, null, null),
        new Q("adv-transport", "Advanced", "Transportation of each package (JOIN, ORDER BY)",
            """
                SELECT p.Package_Name, t.Transport_Type, t.Provider_Name, t.Departure, t.Arrival, t.Fare
                FROM Transportation t
                INNER JOIN Tour_Package p ON t.Package_ID = p.Package_ID
                ORDER BY t.Fare DESC
                """,
            null, null, null)
    );

    public static Optional<Q> find(String key) {
        return ALL.stream().filter(q -> q.key().equals(key)).findFirst();
    }

    private QueryCatalog() {}
}

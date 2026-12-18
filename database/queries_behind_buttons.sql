/* =====================================================================
   TravelEase - every SQL query that runs behind a frontend button
   Run TravelEase_setup.sql first. Select a query and press Ctrl+Enter.
   In the application a "?" is filled from the input box; here a sample
   value is written in its place so you can run it directly in Workbench.
   ===================================================================== */
USE TravelEaseDB;

/* ---------- MANAGE RECORDS page: Insert / Update / Delete buttons ----------
   (shown for Customer; the other 10 tables work the same way)            */

-- Insert button
INSERT INTO Customer (Name, CNIC_Passport_No, Phone, Email, Address)
VALUES ('Demo Customer', '4440000000001', '03001112223', 'demo@example.com', 'Lahore');

-- Table list (shown after every change)
SELECT * FROM Customer;

-- Update button
UPDATE Customer
SET Name = 'Demo Customer', CNIC_Passport_No = '4440000000001', Phone = '03001112223',
    Email = 'demo@example.com', Address = 'Karachi'
WHERE Customer_ID = (SELECT MAX(Customer_ID) FROM (SELECT Customer_ID FROM Customer) AS t);

-- Delete button
DELETE FROM Customer
WHERE CNIC_Passport_No = '4440000000001';

/* ---------- NEW BOOKING page: Create Booking button (one transaction) ---------- */
START TRANSACTION;
INSERT INTO Customer (Name, CNIC_Passport_No, Phone, Email, Address)
VALUES ('Booking Demo', '4440000000002', '03001112224', NULL, 'Multan');
INSERT INTO Booking (Customer_ID, Package_ID, Booking_Date, Number_of_People, Booking_Status)
VALUES (LAST_INSERT_ID(), 5, '2026-12-20', 2, 'Pending');
INSERT INTO Payment (Booking_ID, Payment_Date, Amount, Payment_Method)
VALUES (LAST_INSERT_ID(), '2026-12-07', 10000, 'Card');
SELECT * FROM vw_booking_balance ORDER BY Booking_ID DESC LIMIT 1;
ROLLBACK;   -- the application uses COMMIT; ROLLBACK here keeps your data unchanged


/* ======================= DASHBOARD page ======================= */

-- Total customers   [dash-customers]
SELECT COUNT(*) AS Total
FROM Customer;

-- Total destinations   [dash-destinations]
SELECT COUNT(*) AS Total
FROM Destination;

-- Total packages   [dash-packages]
SELECT COUNT(*) AS Total
FROM Tour_Package;

-- Total bookings   [dash-bookings]
SELECT COUNT(*) AS Total
FROM Booking;

-- Total revenue   [dash-revenue]
SELECT COALESCE(SUM(Amount), 0) AS Total
FROM Payment;

-- Bookings by status (GROUP BY)   [dash-status]
SELECT Booking_Status AS Status, COUNT(*) AS Total
FROM Booking
GROUP BY Booking_Status;

-- Recent bookings (VIEW)   [dash-recent]
SELECT Booking_ID, Customer, Package, Booking_Date, Total_Amount, Status
FROM vw_booking_details
ORDER BY Booking_ID DESC
LIMIT 5;


/* ======================= SEARCH page - search by ID / name ======================= */

-- Booking by Booking ID (4-table JOIN)   [search-booking]
SELECT b.Booking_ID, c.Customer_ID, c.Name AS Customer, p.Package_ID, p.Package_Name AS Package,
       d.Destination_Name AS Destination, b.Booking_Date, b.Number_of_People AS People,
       b.Booking_Status AS Status
FROM Booking b
INNER JOIN Customer c      ON b.Customer_ID = c.Customer_ID
INNER JOIN Tour_Package p  ON b.Package_ID  = p.Package_ID
INNER JOIN Destination d   ON p.Destination_ID = d.Destination_ID
WHERE b.Booking_ID = 1;

-- Bookings of a Customer ID (JOIN)   [search-customer]
SELECT b.Booking_ID, c.Customer_ID, c.Name AS Customer, p.Package_ID, p.Package_Name AS Package,
       d.Destination_Name AS Destination, b.Booking_Date, b.Number_of_People AS People,
       b.Booking_Status AS Status
FROM Booking b
INNER JOIN Customer c      ON b.Customer_ID = c.Customer_ID
INNER JOIN Tour_Package p  ON b.Package_ID  = p.Package_ID
INNER JOIN Destination d   ON p.Destination_ID = d.Destination_ID
WHERE c.Customer_ID = 1;

-- Bookings of a Package ID (JOIN)   [search-package]
SELECT b.Booking_ID, c.Customer_ID, c.Name AS Customer, p.Package_ID, p.Package_Name AS Package,
       d.Destination_Name AS Destination, b.Booking_Date, b.Number_of_People AS People,
       b.Booking_Status AS Status
FROM Booking b
INNER JOIN Customer c      ON b.Customer_ID = c.Customer_ID
INNER JOIN Tour_Package p  ON b.Package_ID  = p.Package_ID
INNER JOIN Destination d   ON p.Destination_ID = d.Destination_ID
WHERE p.Package_ID = 1;

-- Customer by Customer ID (SELECT)   [search-customer-id]
SELECT Customer_ID, Name, CNIC_Passport_No, Phone, Email, Address
FROM Customer
WHERE Customer_ID = 1;

-- Customer by name (LIKE)   [search-customer-name]
SELECT Customer_ID, Name, CNIC_Passport_No, Phone, Email, Address
FROM Customer
WHERE Name LIKE '%Ali%'
ORDER BY Name;

-- Destination by name or city (LIKE + CONCAT)   [search-destination]
SELECT Destination_ID, Destination_Name, Country, City, Description
FROM Destination
WHERE CONCAT(Destination_Name, ' ', City) LIKE '%Hunza%'
ORDER BY Destination_Name;


/* ======================= SEARCH page - filter ======================= */

-- Bookings by status (WHERE, VIEW)   [filter-status]
SELECT Booking_ID, Customer, Package, Booking_Date, People, Total_Amount, Status
FROM vw_booking_details
WHERE Status = 'Confirmed'
ORDER BY Booking_ID;

-- Bookings from a date (WHERE on DATE)   [filter-fromdate]
SELECT Booking_ID, Customer, Package, Booking_Date, Status
FROM vw_booking_details
WHERE Booking_Date >= '2026-11-01'
ORDER BY Booking_Date;

-- Packages up to a maximum price (JOIN, ORDER BY)   [filter-maxprice]
SELECT p.Package_ID, p.Package_Name, d.Destination_Name AS Destination, p.Duration_Days, p.Price
FROM Tour_Package p
INNER JOIN Destination d ON p.Destination_ID = d.Destination_ID
WHERE p.Price <= 40000
ORDER BY p.Price;

-- Hotels with a minimum rating (JOIN)   [filter-minrating]
SELECT h.Hotel_ID, h.Hotel_Name, d.Destination_Name AS Destination, h.Contact_No, h.Rating
FROM Hotel h
INNER JOIN Destination d ON h.Destination_ID = d.Destination_ID
WHERE h.Rating >= 4
ORDER BY h.Rating DESC, h.Hotel_Name;


/* ======================= REPORTS page ======================= */

-- Monthly salary report by job title (GROUP BY)   [report-salary]
SELECT Job_Title, COUNT(*) AS Employees,
       SUM(Salary) AS Monthly_Salary_Expense,
       ROUND(AVG(Salary), 0) AS Average_Salary,
       MIN(Salary) AS Lowest, MAX(Salary) AS Highest
FROM Employee
GROUP BY Job_Title
ORDER BY Monthly_Salary_Expense DESC;

-- Total monthly payroll   [report-payroll]
SELECT COUNT(*) AS Employees,
       SUM(Salary) AS Total_Monthly_Payroll,
       ROUND(AVG(Salary), 0) AS Average_Salary
FROM Employee;

-- Monthly revenue report (DATE_FORMAT, GROUP BY)   [report-revenue]
SELECT DATE_FORMAT(Payment_Date, '%Y-%m') AS Month,
       COUNT(*) AS Payments,
       SUM(Amount) AS Revenue
FROM Payment
GROUP BY DATE_FORMAT(Payment_Date, '%Y-%m')
ORDER BY Month;

-- Monthly revenue of a year (STORED PROCEDURE)   [report-revenue-year]
CALL sp_monthly_revenue(2026);

-- Most popular packages (LEFT JOIN, COUNT)   [report-popular]
SELECT p.Package_ID, p.Package_Name,
       COUNT(b.Booking_ID) AS Total_Bookings,
       COALESCE(SUM(b.Number_of_People), 0) AS Total_Travellers
FROM Tour_Package p
LEFT JOIN Booking b ON p.Package_ID = b.Package_ID
                   AND b.Booking_Status <> 'Cancelled'
GROUP BY p.Package_ID, p.Package_Name
ORDER BY Total_Bookings DESC, p.Package_Name;

-- Payment balance of every booking (VIEW)   [report-balance]
SELECT Booking_ID, Customer, Package, Status, Total_Amount, Total_Paid, Balance
FROM vw_booking_balance
ORDER BY Booking_ID;

-- Average rating of each destination (AVG, LEFT JOIN)   [report-rating]
SELECT d.Destination_Name AS Destination,
       COUNT(r.Review_ID) AS Total_Reviews,
       COALESCE(ROUND(AVG(r.Rating), 1), 0) AS Average_Rating
FROM Destination d
LEFT JOIN Review r ON d.Destination_ID = r.Destination_ID
GROUP BY d.Destination_ID, d.Destination_Name
ORDER BY Average_Rating DESC, Destination;


/* ======================= QUERIES page - joins, subqueries, views, procedures, functions ======================= */

-- Packages above the average price (SUBQUERY)   [adv-sub-avg]
SELECT Package_Name, Price
FROM Tour_Package
WHERE Price > (SELECT AVG(Price) FROM Tour_Package)
ORDER BY Price DESC;

-- Customers with no booking (SUBQUERY, NOT IN)   [adv-sub-nobooking]
SELECT Customer_ID, Name, Phone
FROM Customer
WHERE Customer_ID NOT IN (SELECT Customer_ID FROM Booking);

-- Destinations having a package over 40000 (SUBQUERY, IN)   [adv-sub-dest]
SELECT Destination_ID, Destination_Name, City
FROM Destination
WHERE Destination_ID IN (SELECT Destination_ID FROM Tour_Package WHERE Price > 40000);

-- All customers with booking count (LEFT JOIN)   [adv-leftjoin]
SELECT c.Customer_ID, c.Name, COUNT(b.Booking_ID) AS Total_Bookings
FROM Customer c
LEFT JOIN Booking b ON c.Customer_ID = b.Customer_ID
GROUP BY c.Customer_ID, c.Name
ORDER BY Total_Bookings DESC, c.Name;

-- Employees with their managers (SELF JOIN)   [adv-selfjoin]
SELECT e.Employee_ID, e.Name AS Employee, e.Job_Title, m.Name AS Manager
FROM Employee e
LEFT JOIN Employee m ON e.Manager_ID = m.Employee_ID
ORDER BY e.Employee_ID;

-- Destinations with more than one package (HAVING)   [adv-having]
SELECT d.Destination_Name, COUNT(p.Package_ID) AS Total_Packages, AVG(p.Price) AS Average_Price
FROM Destination d
INNER JOIN Tour_Package p ON d.Destination_ID = p.Destination_ID
GROUP BY d.Destination_ID, d.Destination_Name
HAVING COUNT(p.Package_ID) > 1;

-- Character functions (UPPER, LOWER, LENGTH, MID, REPLACE)   [adv-char]
SELECT Customer_ID, UPPER(Name) AS Name_Upper, LOWER(Email) AS Email_Lower,
       LENGTH(Name) AS Name_Length, MID(CNIC_Passport_No, 1, 5) AS CNIC_Prefix,
       REPLACE(Address, ', Pakistan', '') AS City
FROM Customer;

-- Date functions (YEAR, MONTHNAME, TIMESTAMPDIFF)   [adv-date]
SELECT Name, Hire_Date, YEAR(Hire_Date) AS Hire_Year, MONTHNAME(Hire_Date) AS Hire_Month,
       TIMESTAMPDIFF(YEAR, Hire_Date, CURDATE()) AS Years_Of_Service
FROM Employee
ORDER BY Hire_Date;

-- Number function (ROUND) - price per day   [adv-number]
SELECT Package_Name, Price, Duration_Days, ROUND(Price / Duration_Days, 0) AS Price_Per_Day
FROM Tour_Package
ORDER BY Price_Per_Day DESC;

-- Booking details (VIEW)   [adv-view]
SELECT *
FROM vw_booking_details
ORDER BY Booking_ID;

-- Customer booking history (STORED PROCEDURE)   [adv-proc]
CALL sp_customer_history(1);

-- Guides assigned to packages (4-table JOIN)   [adv-guides]
SELECT p.Package_Name, e.Name AS Guide, tg.Experience_Years, pg.Assigned_Date
FROM Package_Guide pg
INNER JOIN Tour_Package p ON pg.Package_ID = p.Package_ID
INNER JOIN Tour_Guide tg  ON pg.Guide_ID   = tg.Guide_ID
INNER JOIN Employee e     ON tg.Employee_ID = e.Employee_ID
ORDER BY p.Package_Name, e.Name;

-- Languages spoken by each guide (GROUP_CONCAT)   [adv-languages]
SELECT e.Name AS Guide, COUNT(gl.Language) AS Total_Languages,
       GROUP_CONCAT(gl.Language ORDER BY gl.Language SEPARATOR ', ') AS Languages
FROM Tour_Guide tg
INNER JOIN Employee e        ON tg.Employee_ID = e.Employee_ID
INNER JOIN Guide_Language gl ON tg.Guide_ID   = gl.Guide_ID
GROUP BY tg.Guide_ID, e.Name;

-- Transportation of each package (JOIN, ORDER BY)   [adv-transport]
SELECT p.Package_Name, t.Transport_Type, t.Provider_Name, t.Departure, t.Arrival, t.Fare
FROM Transportation t
INNER JOIN Tour_Package p ON t.Package_ID = p.Package_ID
ORDER BY t.Fare DESC;

# TravelEase: Database Project Notes

Use this file for the project report and for viva preparation.

## 1. The 12 tables and their relationships

| # | Table | Primary key | Foreign keys |
|---|---|---|---|
| 1 | Customer | Customer_ID | none |
| 2 | Destination | Destination_ID | none |
| 3 | Tour_Package | Package_ID | Destination_ID -> Destination |
| 4 | Hotel | Hotel_ID | Destination_ID -> Destination |
| 5 | Transportation | Transport_ID | Package_ID -> Tour_Package |
| 6 | Employee | Employee_ID | Manager_ID -> Employee (self reference) |
| 7 | Tour_Guide | Guide_ID | Employee_ID -> Employee (unique) |
| 8 | Guide_Language | (Guide_ID, Language) | Guide_ID -> Tour_Guide |
| 9 | Package_Guide | Assignment_ID, UNIQUE (Package_ID, Guide_ID) | Package_ID -> Tour_Package, Guide_ID -> Tour_Guide |
| 10 | Booking | Booking_ID | Customer_ID -> Customer, Package_ID -> Tour_Package |
| 11 | Payment | Payment_ID | Booking_ID -> Booking |
| 12 | Review | Review_ID | Customer_ID -> Customer, Destination_ID -> Destination |

(The project has 12 tables: the 11 main entities plus Guide_Language, which normalization created.)

**Relationships**
- One customer makes many bookings; one package has many bookings (one-to-many).
- One destination has many packages, hotels and reviews (one-to-many).
- One booking has many payments, so a customer can pay in installments (one-to-many).
- A package can have many guides and a guide can work on many packages (many-to-many, solved by Package_Guide).
- A guide can speak many languages (one-to-many, Guide_Language).
- A tour guide is an employee (one-to-one, Tour_Guide.Employee_ID is UNIQUE).
- An employee has one manager, who is also an employee (self reference).

## 2. Normalization

### Unnormalized starting point
One big sheet: `Booking_Sheet(Customer_Name, CNIC, Phone, Address, Package_Name, Destination_Name, Country, City, Price, Duration, People, Status, Payment_Dates_and_Amounts, Guide_Name, Guide_Languages, Guide_Salary)`.
Problems: customer and package data are repeated for every booking, "English, Urdu" is stored in one cell, and a change to a price must be made in many rows.

### First Normal Form (1NF): atomic values and a primary key in every table
- A cell holds one value only. The guide's languages "English, Urdu, Arabic" were split: the `Language` column was removed from `Tour_Guide` and a new table `Guide_Language(Guide_ID, Language)` was created, one row per language.
- Several payments of one booking are stored as separate rows in `Payment`, not as a list inside `Booking`.
- Every table has a primary key (see section 1).

### Second Normal Form (2NF): no partial dependency on a part of a composite key
In the big sheet the key would be (Customer, Package). Package data (name, price, duration) depends only on the package, which is a partial dependency. It was moved to `Tour_Package`. Customer data was moved to `Customer`, so `Booking` keeps only the booking facts (date, people, status).
- `Guide_Language` has a composite key (Guide_ID, Language) and no other column, so nothing can depend on only a part of the key.
- `Package_Guide` uses the key Assignment_ID with a UNIQUE (Package_ID, Guide_ID); `Assigned_Date` depends on the whole assignment.

### Third Normal Form (3NF): no transitive dependency (non-key column depending on another non-key column)
| Transitive dependency removed | Solution |
|---|---|
| Package_ID -> Destination_ID -> Country, City | Country and City are stored only in `Destination` |
| Guide_ID -> Employee_ID -> Name, Phone, Salary | Name, Phone, Salary are stored only in `Employee`; `Tour_Guide` keeps only Experience_Years |
| Booking_ID -> Package_ID -> Price (Total = Price x People) | The total is not stored. It is calculated in the view `vw_booking_details` |
| Booking_ID -> Customer_ID -> Name, Phone | Customer details are stored only in `Customer` |

### Functional dependencies of each table
| Table | Functional dependency |
|---|---|
| Customer | Customer_ID -> Name, CNIC_Passport_No, Phone, Email, Address |
| Destination | Destination_ID -> Destination_Name, Country, City, Description |
| Tour_Package | Package_ID -> Destination_ID, Package_Name, Duration_Days, Price |
| Hotel | Hotel_ID -> Destination_ID, Hotel_Name, Contact_No, Rating |
| Transportation | Transport_ID -> Package_ID, Transport_Type, Provider_Name, Departure, Arrival, Fare |
| Employee | Employee_ID -> Name, Job_Title, Phone, Hire_Date, Salary, Manager_ID |
| Tour_Guide | Guide_ID -> Employee_ID, Experience_Years |
| Guide_Language | (Guide_ID, Language) -> nothing else (all-key table) |
| Package_Guide | Assignment_ID -> Package_ID, Guide_ID, Assigned_Date |
| Booking | Booking_ID -> Customer_ID, Package_ID, Booking_Date, Number_of_People, Booking_Status |
| Payment | Payment_ID -> Booking_ID, Payment_Date, Amount, Payment_Method |
| Review | Review_ID -> Customer_ID, Destination_ID, Rating, Comments, Review_Date |

In each table the only determinant is the primary key (or the full composite key), so every table is in 3NF.

## 3. Constraints used

| Type | Where |
|---|---|
| PRIMARY KEY | every table |
| FOREIGN KEY | 16 relationships (no cascade, so referenced data cannot be deleted by mistake) |
| UNIQUE | Customer.CNIC_Passport_No, Customer.Email, Tour_Guide.Employee_ID, Package_Guide (Package_ID, Guide_ID) |
| NOT NULL | all required columns |
| DEFAULT | Booking.Number_of_People = 1, Booking.Booking_Status = 'Pending' |
| ENUM | Booking_Status, Payment_Method, Transport_Type |
| CHECK | positive price, fare, salary, amount, duration, people; rating 1-5; CNIC 13 digits; phone 11 digits; departure different from arrival; non-empty names |
| TRIGGER | `trg_payment_no_overpay_insert/update`: total payments of a booking cannot exceed its total amount |

The frontend checks data types first (messages under each field). The database checks everything again, so wrong data typed directly in MySQL Workbench is also rejected. Test it with `database/constraint_tests.sql`.

## 4. Views, procedures, subqueries

| Object | Purpose |
|---|---|
| View `vw_booking_details` | Booking + Customer + Package + Destination, with Total_Amount |
| View `vw_booking_balance` | Total, paid and remaining balance of each booking |
| Procedure `sp_customer_history(customer_id)` | All bookings of one customer |
| Procedure `sp_monthly_revenue(year)` | Revenue of each month of a year |
| Subqueries | Queries page: packages above average price, customers with no booking, destinations with an expensive package |

## 5. Which button runs which SQL

The frontend never contains SQL. Each button calls the Spring Boot backend, which runs the query on MySQL and sends back the rows and the SQL text. The SQL is displayed on each page ("Show the SQL behind this page"). The same queries, with sample values, are in `database/queries_behind_buttons.sql`, so the teacher can run them in MySQL Workbench.

| Page | Button | SQL |
|---|---|---|
| Manage Records | Insert / Update / Delete | `INSERT`, `UPDATE`, `DELETE` on the chosen table (shown on the page) |
| Manage Records | Table list, Filter box | `SELECT * FROM table`; the filter box narrows the loaded rows in the browser |
| New Booking | Create Booking | transaction of 3 INSERTs: Customer, Booking, Payment |
| Dashboard | (loads automatically) | COUNT, SUM, GROUP BY, view |
| Search | Search | search by ID (SELECT and 4-table JOIN), name search with LIKE |
| Search | Search (filter options) | WHERE filters by status, date, price, rating |
| Reports | Generate Report | GROUP BY reports, SUM, AVG, ROUND, MIN, MAX, DATE_FORMAT, view, stored procedure |
| Queries | Run Query | all queries including subqueries, joins, self join, HAVING, character, number and date functions |

### Full list of queries

### Dashboard page

**Total customers**
```sql
SELECT COUNT(*) AS Total
FROM Customer;
```

**Total destinations**
```sql
SELECT COUNT(*) AS Total
FROM Destination;
```

**Total packages**
```sql
SELECT COUNT(*) AS Total
FROM Tour_Package;
```

**Total bookings**
```sql
SELECT COUNT(*) AS Total
FROM Booking;
```

**Total revenue**
```sql
SELECT COALESCE(SUM(Amount), 0) AS Total
FROM Payment;
```

**Bookings by status (GROUP BY)**
```sql
SELECT Booking_Status AS Status, COUNT(*) AS Total
FROM Booking
GROUP BY Booking_Status;
```

**Recent bookings (VIEW)**
```sql
SELECT Booking_ID, Customer, Package, Booking_Date, Total_Amount, Status
FROM vw_booking_details
ORDER BY Booking_ID DESC
LIMIT 5;
```


### Search page: search by ID / name

**Booking by Booking ID (4-table JOIN)** (input: Booking ID, e.g. 1)
```sql
SELECT b.Booking_ID, c.Customer_ID, c.Name AS Customer, p.Package_ID, p.Package_Name AS Package,
       d.Destination_Name AS Destination, b.Booking_Date, b.Number_of_People AS People,
       b.Booking_Status AS Status
FROM Booking b
INNER JOIN Customer c      ON b.Customer_ID = c.Customer_ID
INNER JOIN Tour_Package p  ON b.Package_ID  = p.Package_ID
INNER JOIN Destination d   ON p.Destination_ID = d.Destination_ID
WHERE b.Booking_ID = ?;
```

**Bookings of a Customer ID (JOIN)** (input: Customer ID, e.g. 1)
```sql
SELECT b.Booking_ID, c.Customer_ID, c.Name AS Customer, p.Package_ID, p.Package_Name AS Package,
       d.Destination_Name AS Destination, b.Booking_Date, b.Number_of_People AS People,
       b.Booking_Status AS Status
FROM Booking b
INNER JOIN Customer c      ON b.Customer_ID = c.Customer_ID
INNER JOIN Tour_Package p  ON b.Package_ID  = p.Package_ID
INNER JOIN Destination d   ON p.Destination_ID = d.Destination_ID
WHERE c.Customer_ID = ?;
```

**Bookings of a Package ID (JOIN)** (input: Package ID, e.g. 1)
```sql
SELECT b.Booking_ID, c.Customer_ID, c.Name AS Customer, p.Package_ID, p.Package_Name AS Package,
       d.Destination_Name AS Destination, b.Booking_Date, b.Number_of_People AS People,
       b.Booking_Status AS Status
FROM Booking b
INNER JOIN Customer c      ON b.Customer_ID = c.Customer_ID
INNER JOIN Tour_Package p  ON b.Package_ID  = p.Package_ID
INNER JOIN Destination d   ON p.Destination_ID = d.Destination_ID
WHERE p.Package_ID = ?;
```

**Customer by Customer ID (SELECT)** (input: Customer ID, e.g. 1)
```sql
SELECT Customer_ID, Name, CNIC_Passport_No, Phone, Email, Address
FROM Customer
WHERE Customer_ID = ?;
```

**Customer by name (LIKE)** (input: Part of a name, e.g. Ali)
```sql
SELECT Customer_ID, Name, CNIC_Passport_No, Phone, Email, Address
FROM Customer
WHERE Name LIKE ?
ORDER BY Name;
```

**Destination by name or city (LIKE + CONCAT)** (input: Name or city, e.g. Hunza)
```sql
SELECT Destination_ID, Destination_Name, Country, City, Description
FROM Destination
WHERE CONCAT(Destination_Name, ' ', City) LIKE ?
ORDER BY Destination_Name;
```


### Search page: filter

**Bookings by status (WHERE, VIEW)** (input: Pending, Confirmed or Cancelled)
```sql
SELECT Booking_ID, Customer, Package, Booking_Date, People, Total_Amount, Status
FROM vw_booking_details
WHERE Status = ?
ORDER BY Booking_ID;
```

**Bookings from a date (WHERE on DATE)** (input: Date, e.g. 2026-11-01)
```sql
SELECT Booking_ID, Customer, Package, Booking_Date, Status
FROM vw_booking_details
WHERE Booking_Date >= ?
ORDER BY Booking_Date;
```

**Packages up to a maximum price (JOIN, ORDER BY)** (input: Maximum price, e.g. 40000)
```sql
SELECT p.Package_ID, p.Package_Name, d.Destination_Name AS Destination, p.Duration_Days, p.Price
FROM Tour_Package p
INNER JOIN Destination d ON p.Destination_ID = d.Destination_ID
WHERE p.Price <= ?
ORDER BY p.Price;
```

**Hotels with a minimum rating (JOIN)** (input: Minimum rating 1-5)
```sql
SELECT h.Hotel_ID, h.Hotel_Name, d.Destination_Name AS Destination, h.Contact_No, h.Rating
FROM Hotel h
INNER JOIN Destination d ON h.Destination_ID = d.Destination_ID
WHERE h.Rating >= ?
ORDER BY h.Rating DESC, h.Hotel_Name;
```


### Reports page

**Monthly salary report by job title (GROUP BY)**
```sql
SELECT Job_Title, COUNT(*) AS Employees,
       SUM(Salary) AS Monthly_Salary_Expense,
       ROUND(AVG(Salary), 0) AS Average_Salary,
       MIN(Salary) AS Lowest, MAX(Salary) AS Highest
FROM Employee
GROUP BY Job_Title
ORDER BY Monthly_Salary_Expense DESC;
```

**Total monthly payroll**
```sql
SELECT COUNT(*) AS Employees,
       SUM(Salary) AS Total_Monthly_Payroll,
       ROUND(AVG(Salary), 0) AS Average_Salary
FROM Employee;
```

**Monthly revenue report (DATE_FORMAT, GROUP BY)**
```sql
SELECT DATE_FORMAT(Payment_Date, '%Y-%m') AS Month,
       COUNT(*) AS Payments,
       SUM(Amount) AS Revenue
FROM Payment
GROUP BY DATE_FORMAT(Payment_Date, '%Y-%m')
ORDER BY Month;
```

**Monthly revenue of a year (STORED PROCEDURE)** (input: Year, e.g. 2026)
```sql
CALL sp_monthly_revenue(?);
```

**Most popular packages (LEFT JOIN, COUNT)**
```sql
SELECT p.Package_ID, p.Package_Name,
       COUNT(b.Booking_ID) AS Total_Bookings,
       COALESCE(SUM(b.Number_of_People), 0) AS Total_Travellers
FROM Tour_Package p
LEFT JOIN Booking b ON p.Package_ID = b.Package_ID
                   AND b.Booking_Status <> 'Cancelled'
GROUP BY p.Package_ID, p.Package_Name
ORDER BY Total_Bookings DESC, p.Package_Name;
```

**Payment balance of every booking (VIEW)**
```sql
SELECT Booking_ID, Customer, Package, Status, Total_Amount, Total_Paid, Balance
FROM vw_booking_balance
ORDER BY Booking_ID;
```

**Average rating of each destination (AVG, LEFT JOIN)**
```sql
SELECT d.Destination_Name AS Destination,
       COUNT(r.Review_ID) AS Total_Reviews,
       COALESCE(ROUND(AVG(r.Rating), 1), 0) AS Average_Rating
FROM Destination d
LEFT JOIN Review r ON d.Destination_ID = r.Destination_ID
GROUP BY d.Destination_ID, d.Destination_Name
ORDER BY Average_Rating DESC, Destination;
```


### Queries page: joins, subqueries, views, procedures, functions

**Packages above the average price (SUBQUERY)**
```sql
SELECT Package_Name, Price
FROM Tour_Package
WHERE Price > (SELECT AVG(Price) FROM Tour_Package)
ORDER BY Price DESC;
```

**Customers with no booking (SUBQUERY, NOT IN)**
```sql
SELECT Customer_ID, Name, Phone
FROM Customer
WHERE Customer_ID NOT IN (SELECT Customer_ID FROM Booking);
```

**Destinations having a package over 40000 (SUBQUERY, IN)**
```sql
SELECT Destination_ID, Destination_Name, City
FROM Destination
WHERE Destination_ID IN (SELECT Destination_ID FROM Tour_Package WHERE Price > 40000);
```

**All customers with booking count (LEFT JOIN)**
```sql
SELECT c.Customer_ID, c.Name, COUNT(b.Booking_ID) AS Total_Bookings
FROM Customer c
LEFT JOIN Booking b ON c.Customer_ID = b.Customer_ID
GROUP BY c.Customer_ID, c.Name
ORDER BY Total_Bookings DESC, c.Name;
```

**Employees with their managers (SELF JOIN)**
```sql
SELECT e.Employee_ID, e.Name AS Employee, e.Job_Title, m.Name AS Manager
FROM Employee e
LEFT JOIN Employee m ON e.Manager_ID = m.Employee_ID
ORDER BY e.Employee_ID;
```

**Destinations with more than one package (HAVING)**
```sql
SELECT d.Destination_Name, COUNT(p.Package_ID) AS Total_Packages, AVG(p.Price) AS Average_Price
FROM Destination d
INNER JOIN Tour_Package p ON d.Destination_ID = p.Destination_ID
GROUP BY d.Destination_ID, d.Destination_Name
HAVING COUNT(p.Package_ID) > 1;
```

**Character functions (UPPER, LOWER, LENGTH, MID, REPLACE)**
```sql
SELECT Customer_ID, UPPER(Name) AS Name_Upper, LOWER(Email) AS Email_Lower,
       LENGTH(Name) AS Name_Length, MID(CNIC_Passport_No, 1, 5) AS CNIC_Prefix,
       REPLACE(Address, ', Pakistan', '') AS City
FROM Customer;
```

**Date functions (YEAR, MONTHNAME, TIMESTAMPDIFF)**
```sql
SELECT Name, Hire_Date, YEAR(Hire_Date) AS Hire_Year, MONTHNAME(Hire_Date) AS Hire_Month,
       TIMESTAMPDIFF(YEAR, Hire_Date, CURDATE()) AS Years_Of_Service
FROM Employee
ORDER BY Hire_Date;
```

**Number function (ROUND) - price per day**
```sql
SELECT Package_Name, Price, Duration_Days, ROUND(Price / Duration_Days, 0) AS Price_Per_Day
FROM Tour_Package
ORDER BY Price_Per_Day DESC;
```

**Booking details (VIEW)**
```sql
SELECT *
FROM vw_booking_details
ORDER BY Booking_ID;
```

**Customer booking history (STORED PROCEDURE)** (input: Customer ID, e.g. 1)
```sql
CALL sp_customer_history(?);
```

**Guides assigned to packages (4-table JOIN)**
```sql
SELECT p.Package_Name, e.Name AS Guide, tg.Experience_Years, pg.Assigned_Date
FROM Package_Guide pg
INNER JOIN Tour_Package p ON pg.Package_ID = p.Package_ID
INNER JOIN Tour_Guide tg  ON pg.Guide_ID   = tg.Guide_ID
INNER JOIN Employee e     ON tg.Employee_ID = e.Employee_ID
ORDER BY p.Package_Name, e.Name;
```

**Languages spoken by each guide (GROUP_CONCAT)**
```sql
SELECT e.Name AS Guide, COUNT(gl.Language) AS Total_Languages,
       GROUP_CONCAT(gl.Language ORDER BY gl.Language SEPARATOR ', ') AS Languages
FROM Tour_Guide tg
INNER JOIN Employee e        ON tg.Employee_ID = e.Employee_ID
INNER JOIN Guide_Language gl ON tg.Guide_ID   = gl.Guide_ID
GROUP BY tg.Guide_ID, e.Name;
```

**Transportation of each package (JOIN, ORDER BY)**
```sql
SELECT p.Package_Name, t.Transport_Type, t.Provider_Name, t.Departure, t.Arrival, t.Fare
FROM Transportation t
INNER JOIN Tour_Package p ON t.Package_ID = p.Package_ID
ORDER BY t.Fare DESC;
```


## 6. Quick demonstration for the teacher

1. Open `database/TravelEase_setup.sql` in MySQL Workbench and run it. Show the tables and their data.
2. Open the application: Manage Records, choose Customer, insert a customer, update it, delete it.
3. Type a wrong phone number: the message appears. Delete a customer who has bookings: the foreign key blocks it.
4. New Booking: fill the form and save. Then run `SELECT * FROM Customer; SELECT * FROM Booking; SELECT * FROM Payment;` in Workbench to show 3 tables changed.
5. Search: search booking 1, then filter by status.
6. Reports: salary report, then monthly revenue. Click "Show the SQL" to show the query.
7. In Workbench, run statements from `constraint_tests.sql` to show constraints and the trigger.

## 7. Likely viva questions

- **What is normalization?** Organizing tables to remove repetition and update problems. We reached 3NF (section 2).
- **Where did you apply 1NF?** Guide languages: one row per language in Guide_Language.
- **Why is Total_Amount not stored?** It is Price x People. Storing it would be a transitive dependency and could become wrong, so a view calculates it.
- **INNER JOIN vs LEFT JOIN?** INNER returns only matching rows. LEFT also keeps unmatched rows of the left table (customers with no bookings).
- **WHERE vs HAVING?** WHERE filters rows before grouping, HAVING filters groups after GROUP BY.
- **What is a self join?** Employee joined with Employee to find each employee's manager.
- **What is a view?** A saved SELECT that behaves like a table. What is a procedure? Saved SQL that runs with CALL and can take parameters.
- **Why a transaction in the booking form?** Customer, Booking and Payment must all be saved or none, so the database never holds half a booking.
- **What does the trigger do?** Before a payment is saved it checks the booking total and rejects overpayment.

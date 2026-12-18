/* =====================================================================
   TravelEase - Tourism & Travel Management System
   MySQL 8.0 (MySQL Workbench)  |  Database Systems Project
   Run this whole file once (Ctrl+Shift+Enter). It can be re-run safely:
   it drops and re-creates the database.
   Sections: 1 Tables | 2 Sample data | 3 Views | 4 Procedures | 5 Trigger
   ===================================================================== */

DROP DATABASE IF EXISTS TravelEaseDB;
CREATE DATABASE TravelEaseDB;
USE TravelEaseDB;

/* ============================ 1. TABLES ============================ */

CREATE TABLE Customer (
    Customer_ID       INT AUTO_INCREMENT PRIMARY KEY,
    Name              VARCHAR(100) NOT NULL,
    CNIC_Passport_No  VARCHAR(25)  NOT NULL UNIQUE,
    Phone             VARCHAR(20)  NOT NULL,
    Email             VARCHAR(100) UNIQUE,
    Address           VARCHAR(255),
    CONSTRAINT chk_customer_name  CHECK (CHAR_LENGTH(TRIM(Name)) > 0),
    CONSTRAINT chk_customer_cnic  CHECK (CNIC_Passport_No REGEXP '^[0-9]{13}$'),
    CONSTRAINT chk_customer_phone CHECK (Phone REGEXP '^[0-9]{11}$')
);

CREATE TABLE Destination (
    Destination_ID    INT AUTO_INCREMENT PRIMARY KEY,
    Destination_Name  VARCHAR(100) NOT NULL,
    Country           VARCHAR(100) NOT NULL,
    City              VARCHAR(100) NOT NULL,
    Description       TEXT
);

CREATE TABLE Tour_Package (
    Package_ID      INT AUTO_INCREMENT PRIMARY KEY,
    Destination_ID  INT NOT NULL,
    Package_Name    VARCHAR(100) NOT NULL,
    Duration_Days   INT NOT NULL,
    Price           DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_package_destination FOREIGN KEY (Destination_ID)
        REFERENCES Destination(Destination_ID),
    CONSTRAINT chk_package_duration CHECK (Duration_Days > 0),
    CONSTRAINT chk_package_price    CHECK (Price > 0)
);

CREATE TABLE Hotel (
    Hotel_ID        INT AUTO_INCREMENT PRIMARY KEY,
    Destination_ID  INT NOT NULL,
    Hotel_Name      VARCHAR(100) NOT NULL,
    Contact_No      VARCHAR(20),
    Rating          INT,
    CONSTRAINT fk_hotel_destination FOREIGN KEY (Destination_ID)
        REFERENCES Destination(Destination_ID),
    CONSTRAINT chk_hotel_rating  CHECK (Rating BETWEEN 1 AND 5),
    CONSTRAINT chk_hotel_contact CHECK (Contact_No REGEXP '^[0-9]{11}$')
);

CREATE TABLE Transportation (
    Transport_ID    INT AUTO_INCREMENT PRIMARY KEY,
    Package_ID      INT NOT NULL,
    Transport_Type  ENUM('Bus','Coaster','Car','Flight','Train') NOT NULL,
    Provider_Name   VARCHAR(100) NOT NULL,
    Departure       VARCHAR(100) NOT NULL,
    Arrival         VARCHAR(100) NOT NULL,
    Fare            DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_transport_package FOREIGN KEY (Package_ID)
        REFERENCES Tour_Package(Package_ID),
    CONSTRAINT chk_transport_fare  CHECK (Fare > 0),
    CONSTRAINT chk_transport_route CHECK (Departure <> Arrival)
);

CREATE TABLE Employee (
    Employee_ID  INT AUTO_INCREMENT PRIMARY KEY,
    Name         VARCHAR(100) NOT NULL,
    Job_Title    VARCHAR(50)  NOT NULL,
    Phone        VARCHAR(20)  NOT NULL,
    Hire_Date    DATE NOT NULL,
    Salary       DECIMAL(10,2) NOT NULL,
    Manager_ID   INT,
    CONSTRAINT fk_employee_manager FOREIGN KEY (Manager_ID)
        REFERENCES Employee(Employee_ID),
    CONSTRAINT chk_employee_salary CHECK (Salary > 0),
    CONSTRAINT chk_employee_name   CHECK (CHAR_LENGTH(TRIM(Name)) > 0),
    CONSTRAINT chk_employee_phone  CHECK (Phone REGEXP '^[0-9]{11}$')
);

CREATE TABLE Tour_Guide (
    Guide_ID          INT AUTO_INCREMENT PRIMARY KEY,
    Employee_ID       INT NOT NULL UNIQUE,
    Experience_Years  INT NOT NULL,
    CONSTRAINT fk_guide_employee FOREIGN KEY (Employee_ID)
        REFERENCES Employee(Employee_ID),
    CONSTRAINT chk_guide_experience CHECK (Experience_Years >= 0)
);

/* One row per language: keeps every value atomic (1NF) */
CREATE TABLE Guide_Language (
    Guide_ID  INT NOT NULL,
    Language  VARCHAR(50) NOT NULL,
    PRIMARY KEY (Guide_ID, Language),
    CONSTRAINT fk_language_guide FOREIGN KEY (Guide_ID)
        REFERENCES Tour_Guide(Guide_ID)
);

/* Many-to-many link between packages and guides */
CREATE TABLE Package_Guide (
    Assignment_ID  INT AUTO_INCREMENT PRIMARY KEY,
    Package_ID     INT NOT NULL,
    Guide_ID       INT NOT NULL,
    Assigned_Date  DATE NOT NULL,
    CONSTRAINT fk_assignment_package FOREIGN KEY (Package_ID)
        REFERENCES Tour_Package(Package_ID),
    CONSTRAINT fk_assignment_guide FOREIGN KEY (Guide_ID)
        REFERENCES Tour_Guide(Guide_ID),
    CONSTRAINT uq_package_guide UNIQUE (Package_ID, Guide_ID)
);

CREATE TABLE Booking (
    Booking_ID        INT AUTO_INCREMENT PRIMARY KEY,
    Customer_ID       INT NOT NULL,
    Package_ID        INT NOT NULL,
    Booking_Date      DATE NOT NULL,
    Number_of_People  INT NOT NULL DEFAULT 1,
    Booking_Status    ENUM('Pending','Confirmed','Cancelled') NOT NULL DEFAULT 'Pending',
    CONSTRAINT fk_booking_customer FOREIGN KEY (Customer_ID)
        REFERENCES Customer(Customer_ID),
    CONSTRAINT fk_booking_package FOREIGN KEY (Package_ID)
        REFERENCES Tour_Package(Package_ID),
    CONSTRAINT chk_booking_people CHECK (Number_of_People > 0)
);

CREATE TABLE Payment (
    Payment_ID      INT AUTO_INCREMENT PRIMARY KEY,
    Booking_ID      INT NOT NULL,
    Payment_Date    DATE NOT NULL,
    Amount          DECIMAL(10,2) NOT NULL,
    Payment_Method  ENUM('Cash','Card','Bank Transfer') NOT NULL,
    CONSTRAINT fk_payment_booking FOREIGN KEY (Booking_ID)
        REFERENCES Booking(Booking_ID),
    CONSTRAINT chk_payment_amount CHECK (Amount > 0)
);

CREATE TABLE Review (
    Review_ID       INT AUTO_INCREMENT PRIMARY KEY,
    Customer_ID     INT NOT NULL,
    Destination_ID  INT NOT NULL,
    Rating          INT NOT NULL,
    Comments        TEXT,
    Review_Date     DATE NOT NULL,
    CONSTRAINT fk_review_customer FOREIGN KEY (Customer_ID)
        REFERENCES Customer(Customer_ID),
    CONSTRAINT fk_review_destination FOREIGN KEY (Destination_ID)
        REFERENCES Destination(Destination_ID),
    CONSTRAINT chk_review_rating CHECK (Rating BETWEEN 1 AND 5)
);

/* =========================== 2. SAMPLE DATA ========================= */

INSERT INTO Customer (Name, CNIC_Passport_No, Phone, Email, Address) VALUES
('Ali Ahmed',    '3520212345671', '03001234567', 'ali@example.com',    'Lahore, Pakistan'),
('Sara Khan',    '3520223456782', '03012345678', 'sara@example.com',   'Islamabad, Pakistan'),
('Usman Malik',  '3520234567893', '03023456789', 'usman@example.com',  'Karachi, Pakistan'),
('Ayesha Noor',  '3520245678904', '03034567890', 'ayesha@example.com', 'Rawalpindi, Pakistan'),
('Hamza Sheikh', '3520256789015', '03045678901', 'hamza@example.com',  'Faisalabad, Pakistan'),
('Fatima Iqbal', '3520267890126', '03056789012', 'fatima@example.com', 'Multan, Pakistan'),
('Zainab Rauf',  '3520278901237', '03067890123', 'zainab@example.com', 'Peshawar, Pakistan');

INSERT INTO Destination (Destination_Name, Country, City, Description) VALUES
('Hunza Valley',  'Pakistan', 'Gilgit',       'Mountain valley famous for scenic landscapes and historical forts'),
('Skardu',        'Pakistan', 'Skardu',       'Tourist destination known for lakes, mountains and trekking'),
('Murree',        'Pakistan', 'Murree',       'Hill station famous for pleasant weather and mountain views'),
('Swat Valley',   'Pakistan', 'Mingora',      'Valley known for rivers, forests and natural beauty'),
('Naran Kaghan',  'Pakistan', 'Naran',        'Popular destination known for lakes and mountain scenery'),
('Neelum Valley', 'Pakistan', 'Muzaffarabad', 'Beautiful valley known for rivers, forests and waterfalls');

INSERT INTO Tour_Package (Destination_ID, Package_Name, Duration_Days, Price) VALUES
(1, 'Hunza Adventure',          5, 45000.00),
(1, 'Hunza Family Tour',        4, 38000.00),
(2, 'Skardu Explorer',          6, 60000.00),
(2, 'Skardu Short Trip',        3, 32000.00),
(3, 'Murree Weekend',           2, 18000.00),
(4, 'Swat Nature Tour',         4, 35000.00),
(5, 'Naran Kaghan Escape',      5, 42000.00),
(6, 'Neelum Valley Discovery',  4, 39000.00);

INSERT INTO Hotel (Destination_ID, Hotel_Name, Contact_No, Rating) VALUES
(1, 'Hunza Serena Inn',         '03001112221', 5),
(1, 'Mountain View Hotel',      '03001112222', 4),
(2, 'Skardu Heights Hotel',     '03002223331', 5),
(3, 'Pearl Continental Murree', '03003334441', 5),
(4, 'Swat Continental Hotel',   '03004445551', 4),
(5, 'Naran Valley Resort',      '03005556661', 4);

INSERT INTO Transportation (Package_ID, Transport_Type, Provider_Name, Departure, Arrival, Fare) VALUES
(1, 'Coaster', 'Northern Travels',               'Islamabad',    'Hunza',         8500.00),
(2, 'Bus',     'Skyways',                        'Lahore',       'Hunza',         7000.00),
(3, 'Flight',  'Pakistan International Airlines','Islamabad',    'Skardu',       18000.00),
(4, 'Car',     'Mountain Transport',             'Skardu City',  'Shigar Valley', 5000.00),
(5, 'Bus',     'Faisal Movers',                  'Lahore',       'Murree',        2500.00),
(6, 'Coaster', 'Swat Express',                   'Islamabad',    'Swat',          4000.00),
(7, 'Car',     'Naran Tours',                    'Abbottabad',   'Naran',         6000.00),
(8, 'Bus',     'Neelum Transport',               'Muzaffarabad', 'Neelum Valley', 3500.00);

INSERT INTO Employee (Name, Job_Title, Phone, Hire_Date, Salary, Manager_ID) VALUES
('Ahmed Raza',  'General Manager',          '03011112222', '2022-01-15', 150000.00, NULL),
('Bilal Khan',  'Tour Operations Manager',  '03022223333', '2023-03-10',  90000.00, 1),
('Hassan Ali',  'Tour Guide',               '03033334444', '2024-02-20',  55000.00, 2),
('Zain Abbas',  'Tour Guide',               '03044445555', '2024-06-12',  50000.00, 2),
('Usman Tariq', 'Tour Guide',               '03055556666', '2025-01-05',  45000.00, 2),
('Nida Farooq', 'Customer Support Officer', '03066667777', '2025-03-18',  42000.00, 1);

INSERT INTO Tour_Guide (Employee_ID, Experience_Years) VALUES (3, 5), (4, 3), (5, 4);

INSERT INTO Guide_Language (Guide_ID, Language) VALUES
(1,'English'), (1,'Urdu'), (2,'Urdu'), (2,'Punjabi'),
(3,'English'), (3,'Urdu'), (3,'Arabic');

INSERT INTO Package_Guide (Package_ID, Guide_ID, Assigned_Date) VALUES
(1, 1, '2026-01-10'), (1, 2, '2026-01-10'), (2, 1, '2026-01-12'),
(3, 2, '2026-01-15'), (4, 3, '2026-01-18'), (6, 3, '2026-01-20');

INSERT INTO Booking (Customer_ID, Package_ID, Booking_Date, Number_of_People, Booking_Status) VALUES
(1, 1, '2026-10-05', 2, 'Confirmed'),
(2, 3, '2026-10-12', 4, 'Confirmed'),
(3, 5, '2026-10-18', 2, 'Pending'),
(4, 2, '2026-11-02', 3, 'Confirmed'),
(5, 6, '2026-11-10', 5, 'Cancelled'),
(6, 7, '2026-11-15', 2, 'Pending'),
(1, 4, '2026-11-20', 1, 'Confirmed'),
(3, 8, '2026-11-25', 3, 'Cancelled');

INSERT INTO Payment (Booking_ID, Payment_Date, Amount, Payment_Method) VALUES
(1, '2026-10-06',  30000.00, 'Cash'),
(1, '2026-10-10',  60000.00, 'Card'),
(2, '2026-10-13', 120000.00, 'Bank Transfer'),
(3, '2026-10-19',  10000.00, 'Cash'),
(4, '2026-11-03',  50000.00, 'Card'),
(6, '2026-11-16',  15000.00, 'Cash'),
(7, '2026-11-21',  32000.00, 'Bank Transfer');

INSERT INTO Review (Customer_ID, Destination_ID, Rating, Comments, Review_Date) VALUES
(1, 1, 5, 'Amazing Hunza experience and beautiful scenery.',  '2026-10-15'),
(2, 2, 5, 'Skardu was wonderful. Highly recommended.',        '2026-10-20'),
(3, 3, 4, 'Enjoyed the weather and hotel facilities.',        '2026-10-25'),
(4, 4, 4, 'Beautiful landscapes and friendly people.',        '2026-11-05'),
(5, 5, 3, 'Good trip, but transportation could improve.',     '2026-11-12'),
(6, 6, 5, 'Neelum Valley was absolutely beautiful.',          '2026-11-18'),
(1, 2, 4, 'Great experience exploring Skardu.',               '2026-11-22'),
(3, 1, 5, 'Loved the mountains and local culture.',           '2026-11-28');

/* ============================== 3. VIEWS ============================ */

/* Booking with customer, package, destination and the total amount */
CREATE VIEW vw_booking_details AS
SELECT b.Booking_ID,
       c.Customer_ID,
       c.Name              AS Customer,
       tp.Package_ID,
       tp.Package_Name     AS Package,
       d.Destination_Name  AS Destination,
       b.Booking_Date,
       b.Number_of_People  AS People,
       tp.Price * b.Number_of_People AS Total_Amount,
       b.Booking_Status    AS Status
FROM Booking b
INNER JOIN Customer c      ON b.Customer_ID = c.Customer_ID
INNER JOIN Tour_Package tp ON b.Package_ID  = tp.Package_ID
INNER JOIN Destination d   ON tp.Destination_ID = d.Destination_ID;

/* Total, paid and remaining balance of every booking */
CREATE VIEW vw_booking_balance AS
SELECT v.Booking_ID,
       v.Customer,
       v.Package,
       v.Status,
       v.Total_Amount,
       COALESCE(SUM(p.Amount), 0)                  AS Total_Paid,
       v.Total_Amount - COALESCE(SUM(p.Amount), 0) AS Balance
FROM vw_booking_details v
LEFT JOIN Payment p ON v.Booking_ID = p.Booking_ID
GROUP BY v.Booking_ID, v.Customer, v.Package, v.Status, v.Total_Amount;

/* ============================ 4. PROCEDURES ========================= */

DELIMITER $$

/* All bookings of one customer with the amount already paid */
CREATE PROCEDURE sp_customer_history(IN p_customer_id INT)
BEGIN
    SELECT Booking_ID, Package, Booking_Date, Status, Total_Amount, Total_Paid, Balance
    FROM (
        SELECT b.Booking_ID, b.Package, b.Booking_Date, b.Status,
               b.Total_Amount, bb.Total_Paid, bb.Balance, b.Customer_ID
        FROM vw_booking_details b
        INNER JOIN vw_booking_balance bb ON b.Booking_ID = bb.Booking_ID
    ) h
    WHERE h.Customer_ID = p_customer_id
    ORDER BY Booking_Date;
END$$

/* Monthly revenue of one year */
CREATE PROCEDURE sp_monthly_revenue(IN p_year INT)
BEGIN
    SELECT MONTH(Payment_Date)     AS Month_No,
           MONTHNAME(Payment_Date) AS Month_Name,
           COUNT(*)                AS Payments,
           SUM(Amount)             AS Revenue
    FROM Payment
    WHERE YEAR(Payment_Date) = p_year
    GROUP BY MONTH(Payment_Date), MONTHNAME(Payment_Date)
    ORDER BY Month_No;
END$$

/* ============================== 5. TRIGGERS ========================= */

/* A booking can never be paid more than its total amount */
CREATE TRIGGER trg_payment_no_overpay_insert
BEFORE INSERT ON Payment
FOR EACH ROW
BEGIN
    DECLARE v_total DECIMAL(12,2);
    DECLARE v_paid  DECIMAL(12,2);
    SELECT tp.Price * b.Number_of_People INTO v_total
    FROM Booking b INNER JOIN Tour_Package tp ON b.Package_ID = tp.Package_ID
    WHERE b.Booking_ID = NEW.Booking_ID;
    SELECT COALESCE(SUM(Amount), 0) INTO v_paid
    FROM Payment WHERE Booking_ID = NEW.Booking_ID;
    IF v_paid + NEW.Amount > v_total THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Payment rejected: total payments would exceed the booking amount.';
    END IF;
END$$

CREATE TRIGGER trg_payment_no_overpay_update
BEFORE UPDATE ON Payment
FOR EACH ROW
BEGIN
    DECLARE v_total DECIMAL(12,2);
    DECLARE v_paid  DECIMAL(12,2);
    SELECT tp.Price * b.Number_of_People INTO v_total
    FROM Booking b INNER JOIN Tour_Package tp ON b.Package_ID = tp.Package_ID
    WHERE b.Booking_ID = NEW.Booking_ID;
    SELECT COALESCE(SUM(Amount), 0) INTO v_paid
    FROM Payment WHERE Booking_ID = NEW.Booking_ID AND Payment_ID <> OLD.Payment_ID;
    IF v_paid + NEW.Amount > v_total THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Payment rejected: total payments would exceed the booking amount.';
    END IF;
END$$

DELIMITER ;

/* Quick check: number of rows in every table */
SELECT 'Customer' AS Table_Name, COUNT(*) AS Total_Records FROM Customer
UNION ALL SELECT 'Destination',    COUNT(*) FROM Destination
UNION ALL SELECT 'Tour_Package',   COUNT(*) FROM Tour_Package
UNION ALL SELECT 'Hotel',          COUNT(*) FROM Hotel
UNION ALL SELECT 'Transportation', COUNT(*) FROM Transportation
UNION ALL SELECT 'Employee',       COUNT(*) FROM Employee
UNION ALL SELECT 'Tour_Guide',     COUNT(*) FROM Tour_Guide
UNION ALL SELECT 'Guide_Language', COUNT(*) FROM Guide_Language
UNION ALL SELECT 'Package_Guide',  COUNT(*) FROM Package_Guide
UNION ALL SELECT 'Booking',        COUNT(*) FROM Booking
UNION ALL SELECT 'Payment',        COUNT(*) FROM Payment
UNION ALL SELECT 'Review',         COUNT(*) FROM Review;

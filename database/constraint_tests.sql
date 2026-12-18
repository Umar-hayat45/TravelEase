/* =====================================================================
   TravelEase - constraint and validation tests
   Every statement below is WRONG on purpose and MySQL must reject it.
   Run them ONE AT A TIME (select a statement, press Ctrl+Enter) and read
   the message in the Output panel. Run TravelEase_setup.sql first.
   ===================================================================== */
USE TravelEaseDB;

-- 1. CHECK: negative package price                  -> Error 3819 chk_package_price
INSERT INTO Tour_Package (Destination_ID, Package_Name, Duration_Days, Price)
VALUES (1, 'Invalid Package', 5, -1000);

-- 2. FOREIGN KEY: destination does not exist        -> Error 1452
INSERT INTO Tour_Package (Destination_ID, Package_Name, Duration_Days, Price)
VALUES (999, 'Invalid Destination Package', 5, 25000);

-- 3. UNIQUE: duplicate CNIC                         -> Error 1062
INSERT INTO Customer (Name, CNIC_Passport_No, Phone, Email, Address)
VALUES ('Duplicate Customer', '3520212345671', '03099999999', 'dup@example.com', 'Lahore');

-- 4. NOT NULL: customer name missing                -> Error 1364
INSERT INTO Customer (CNIC_Passport_No, Phone, Email, Address)
VALUES ('3520278901999', '03077777777', 'noname@example.com', 'Lahore');

-- 5. CHECK (REGEXP): CNIC is not 13 digits          -> Error 3819 chk_customer_cnic
INSERT INTO Customer (Name, CNIC_Passport_No, Phone) VALUES ('Short Cnic', '12345', '03001234000');

-- 6. CHECK (REGEXP): phone is not 11 digits         -> Error 3819 chk_customer_phone
INSERT INTO Customer (Name, CNIC_Passport_No, Phone) VALUES ('Short Phone', '3520299999999', '0300');

-- 7. ENUM: transport type not in the list           -> Error 1265 Data truncated
INSERT INTO Transportation (Package_ID, Transport_Type, Provider_Name, Departure, Arrival, Fare)
VALUES (1, 'Helicopter', 'Test Transport', 'Lahore', 'Hunza', 10000);

-- 8. CHECK: departure equals arrival                -> Error 3819 chk_transport_route
INSERT INTO Transportation (Package_ID, Transport_Type, Provider_Name, Departure, Arrival, Fare)
VALUES (1, 'Bus', 'Test Transport', 'Lahore', 'Lahore', 5000);

-- 9. UPDATE with a negative price                   -> Error 3819 chk_package_price
UPDATE Tour_Package SET Price = -5000 WHERE Package_ID = 1;

-- 10. DELETE of a customer that has bookings        -> Error 1451 (foreign key protects data)
DELETE FROM Customer WHERE Customer_ID = 1;

-- 11. CHECK: review rating above 5                  -> Error 3819 chk_review_rating
INSERT INTO Review (Customer_ID, Destination_ID, Rating, Comments, Review_Date)
VALUES (1, 1, 6, 'Invalid rating test', '2026-12-01');

-- 12. Composite UNIQUE: guide already on package    -> Error 1062 uq_package_guide
INSERT INTO Package_Guide (Package_ID, Guide_ID, Assigned_Date) VALUES (1, 1, '2026-12-01');

-- 13. CHECK: employee name only spaces              -> Error 3819 chk_employee_name
INSERT INTO Employee (Name, Job_Title, Phone, Hire_Date, Salary)
VALUES ('   ', 'Test Employee', '03099999999', '2026-12-01', 40000);

-- 14. CHECK: negative payment                       -> Error 3819 chk_payment_amount
INSERT INTO Payment (Booking_ID, Payment_Date, Amount, Payment_Method)
VALUES (1, '2026-12-01', -5000, 'Cash');

-- 15. TRIGGER: booking 1 is already fully paid      -> Error 1644 "Payment rejected..."
INSERT INTO Payment (Booking_ID, Payment_Date, Amount, Payment_Method)
VALUES (1, '2026-12-01', 5000, 'Cash');

-- 16. WRONG DATA TYPE: text in a number column      -> Error 1366 Incorrect integer value
INSERT INTO Booking (Customer_ID, Package_ID, Booking_Date, Number_of_People)
VALUES (1, 1, '2026-12-01', 'two');

-- 17. WRONG DATA TYPE: invalid date                 -> Error 1292 Incorrect date value
INSERT INTO Booking (Customer_ID, Package_ID, Booking_Date, Number_of_People)
VALUES (1, 1, '2026-13-45', 2);

-- 18. DEFAULT values: this one is VALID and shows the defaults (1 person, Pending), then undoes itself
START TRANSACTION;
INSERT INTO Booking (Customer_ID, Package_ID, Booking_Date) VALUES (1, 1, '2026-12-01');
SELECT * FROM Booking WHERE Booking_ID = LAST_INSERT_ID();
ROLLBACK;

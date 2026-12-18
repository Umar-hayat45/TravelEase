/* =====================================================================
   TravelEase - ALTER and DROP demonstration
   Works on a separate practice table (Demo_Tour), so your real tables
   are never touched. Run line by line and check with DESCRIBE.
   ===================================================================== */
USE TravelEaseDB;

CREATE TABLE Demo_Tour (
    Demo_ID INT AUTO_INCREMENT PRIMARY KEY,
    Title   VARCHAR(50) NOT NULL
);

-- ALTER TABLE: add a column
ALTER TABLE Demo_Tour ADD COLUMN Cost DECIMAL(10,2);
DESCRIBE Demo_Tour;

-- ALTER TABLE: change a column (length / type)
ALTER TABLE Demo_Tour MODIFY COLUMN Title VARCHAR(100) NOT NULL;

-- ALTER TABLE: rename a column
ALTER TABLE Demo_Tour CHANGE COLUMN Cost Tour_Cost DECIMAL(10,2);

-- Add constraints: CHECK, UNIQUE, FOREIGN KEY
ALTER TABLE Demo_Tour ADD CONSTRAINT chk_demo_cost CHECK (Tour_Cost > 0);
ALTER TABLE Demo_Tour ADD CONSTRAINT uq_demo_title UNIQUE (Title);
ALTER TABLE Demo_Tour ADD COLUMN Destination_ID INT;
ALTER TABLE Demo_Tour ADD CONSTRAINT fk_demo_destination
    FOREIGN KEY (Destination_ID) REFERENCES Destination(Destination_ID);
SHOW CREATE TABLE Demo_Tour;

-- The constraint works:
INSERT INTO Demo_Tour (Title, Tour_Cost) VALUES ('Test', -5);      -- rejected by chk_demo_cost

-- Drop constraints
ALTER TABLE Demo_Tour DROP CHECK chk_demo_cost;
ALTER TABLE Demo_Tour DROP FOREIGN KEY fk_demo_destination;
ALTER TABLE Demo_Tour DROP INDEX uq_demo_title;

-- Drop a column
ALTER TABLE Demo_Tour DROP COLUMN Destination_ID;
DESCRIBE Demo_Tour;

-- DROP TABLE (only the practice table)
DROP TABLE Demo_Tour;

-- DROP DATABASE would delete everything. It is NOT run here.
-- Run TravelEase_setup.sql again if you ever want a fresh database:
-- DROP DATABASE TravelEaseDB;

-- Run this statement while connected to the default postgres database.
CREATE DATABASE customer_feedback;

-- Optional: create a separate database ONLY if you want to run mvn test.
-- Run each CREATE DATABASE statement separately (not inside a transaction).
-- CREATE DATABASE customer_feedback_test;

-- Spring Boot/Hibernate creates the app_users and feedback tables automatically.

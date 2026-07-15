-- Departments (manager_id populated after employee seed below)
INSERT INTO departments (id, name, code) VALUES
    (1, 'Human Resources', 'HR'),
    (2, 'Engineering', 'ENG'),
    (3, 'Sales', 'SAL');

-- Users
-- Default password for admin: Admin@123
-- Default password for hr/manager/employee sample accounts: Password@123
-- CHANGE THESE IMMEDIATELY IN ANY NON-LOCAL ENVIRONMENT.
INSERT INTO users (id, username, email, password_hash, role, status) VALUES
    (1, 'admin', 'admin@hrms.local', '$2b$12$/xIu9z32HO9BBVcWkn6hQ.yb28txKIR2JpQW95oT3sX5xru33z24K', 'ADMIN', 'ACTIVE'),
    (2, 'hpatel', 'hr@hrms.local', '$2b$12$ku3Oux1zca.t3QWN2N54ReR.hJResV/8aTHveZHftEKvCQ9BT5IIy', 'HR', 'ACTIVE'),
    (3, 'mjohnson', 'manager@hrms.local', '$2b$12$ku3Oux1zca.t3QWN2N54ReR.hJResV/8aTHveZHftEKvCQ9BT5IIy', 'MANAGER', 'ACTIVE'),
    (4, 'jsmith', 'employee@hrms.local', '$2b$12$ku3Oux1zca.t3QWN2N54ReR.hJResV/8aTHveZHftEKvCQ9BT5IIy', 'EMPLOYEE', 'ACTIVE');

-- Employees
INSERT INTO employees (id, user_id, employee_code, first_name, last_name, gender, date_of_birth, phone, joining_date, department_id, designation, manager_id, employment_status) VALUES
    (1, 2, 'EMP-0001', 'Hina', 'Patel', 'FEMALE', '1988-04-12', '+1-555-0101', '2019-03-01', 1, 'HR Manager', NULL, 'ACTIVE'),
    (2, 3, 'EMP-0002', 'Mark', 'Johnson', 'MALE', '1985-11-23', '+1-555-0102', '2018-06-15', 2, 'Engineering Manager', NULL, 'ACTIVE'),
    (3, 4, 'EMP-0003', 'John', 'Smith', 'MALE', '1995-02-08', '+1-555-0103', '2022-01-10', 2, 'Software Engineer', 2, 'ACTIVE');

-- Wire up department managers now that employees exist
UPDATE departments SET manager_id = 1 WHERE id = 1;
UPDATE departments SET manager_id = 2 WHERE id = 2;

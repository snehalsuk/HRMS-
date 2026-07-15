CREATE TABLE leave_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    code VARCHAR(20) UNIQUE NOT NULL,
    accrual_type VARCHAR(20) NOT NULL DEFAULT 'ANNUAL', -- NONE, MONTHLY, ANNUAL
    accrual_rate DECIMAL(5,2) NOT NULL DEFAULT 0.00,     -- days credited per accrual period
    annual_cap DECIMAL(5,2) NOT NULL,                    -- max days per year
    carry_forward_cap DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    encashment_allowed BOOLEAN NOT NULL DEFAULT FALSE,
    requires_document BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
) ENGINE=InnoDB;

CREATE TABLE leave_balances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    leave_type_id BIGINT NOT NULL,
    year INT NOT NULL,
    allocated DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    used DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    carried_forward DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    last_accrued_at DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    CONSTRAINT fk_leave_balances_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT fk_leave_balances_leave_type FOREIGN KEY (leave_type_id) REFERENCES leave_types(id) ON DELETE CASCADE,
    CONSTRAINT uq_emp_type_year UNIQUE (employee_id, leave_type_id, year)
) ENGINE=InnoDB;

CREATE TABLE leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    leave_type_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_days DECIMAL(5,2) NOT NULL,
    reason TEXT NOT NULL,
    document_path VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED, CANCELLED
    approved_by BIGINT,
    comments TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    CONSTRAINT fk_leave_requests_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT fk_leave_requests_leave_type FOREIGN KEY (leave_type_id) REFERENCES leave_types(id) ON DELETE RESTRICT,
    CONSTRAINT fk_leave_requests_approver FOREIGN KEY (approved_by) REFERENCES employees(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_leave_balances_employee ON leave_balances(employee_id);
CREATE INDEX idx_leave_requests_employee ON leave_requests(employee_id);
CREATE INDEX idx_leave_requests_dates ON leave_requests(start_date, end_date);

-- Seed default leave types
INSERT INTO leave_types (name, code, accrual_type, accrual_rate, annual_cap, carry_forward_cap, encashment_allowed, requires_document) VALUES
    ('Sick Leave', 'SICK', 'MONTHLY', 1.00, 12.00, 0.00, FALSE, TRUE),
    ('Casual Leave', 'CASUAL', 'MONTHLY', 1.00, 12.00, 5.00, FALSE, FALSE),
    ('Earned Leave', 'EARNED', 'MONTHLY', 1.50, 18.00, 10.00, TRUE, FALSE),
    ('Maternity Leave', 'MATERNITY', 'NONE', 0.00, 182.00, 0.00, FALSE, TRUE),
    ('Paternity Leave', 'PATERNITY', 'NONE', 0.00, 15.00, 0.00, FALSE, TRUE);

-- Seed initial balances for existing demo employees (year 2026) so the UI has data to show immediately
INSERT INTO leave_balances (employee_id, leave_type_id, year, allocated, used, carried_forward, last_accrued_at)
SELECT e.id, lt.id, 2026, lt.accrual_rate * 6, 0.00, 0.00, '2026-06-01'
FROM employees e
CROSS JOIN leave_types lt
WHERE lt.code IN ('SICK', 'CASUAL', 'EARNED');

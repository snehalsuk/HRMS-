CREATE TABLE salary_structures (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT UNIQUE NOT NULL,
    basic_salary DECIMAL(12,2) NOT NULL,
    hra DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    special_allowance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    conveyance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    provident_fund DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    professional_tax DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    health_insurance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    effective_from DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    CONSTRAINT fk_salary_structures_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE payrolls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    pay_period VARCHAR(7) NOT NULL, -- YYYY-MM
    basic_salary DECIMAL(12,2) NOT NULL,
    allowances DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    deductions DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    tds_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    unpaid_leave_days DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    unpaid_leave_deduction DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    net_pay DECIMAL(12,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT', -- DRAFT, PAID, REJECTED
    processed_date DATE,
    payslip_path VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    CONSTRAINT fk_payrolls_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT uq_emp_period UNIQUE (employee_id, pay_period)
) ENGINE=InnoDB;

CREATE INDEX idx_payrolls_employee ON payrolls(employee_id);
CREATE INDEX idx_payrolls_period ON payrolls(pay_period);

-- Seed a starter salary structure for the demo employees
INSERT INTO salary_structures (employee_id, basic_salary, hra, special_allowance, conveyance, provident_fund, professional_tax, health_insurance, effective_from)
SELECT id, 60000.00, 24000.00, 10000.00, 3000.00, 7200.00, 200.00, 1500.00, '2026-01-01' FROM employees;

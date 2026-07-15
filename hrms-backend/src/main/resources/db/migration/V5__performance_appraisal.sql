CREATE TABLE appraisal_cycles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT', -- DRAFT, ACTIVE, CLOSED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
) ENGINE=InnoDB;

CREATE TABLE goals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    cycle_id BIGINT,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    weightage DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    target_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED', -- NOT_STARTED, IN_PROGRESS, COMPLETED, AT_RISK
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    CONSTRAINT fk_goals_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT fk_goals_cycle FOREIGN KEY (cycle_id) REFERENCES appraisal_cycles(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE key_results (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    goal_id BIGINT NOT NULL,
    description VARCHAR(255) NOT NULL,
    metric VARCHAR(50),
    target_value DECIMAL(12,2) NOT NULL,
    current_value DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    CONSTRAINT fk_key_results_goal FOREIGN KEY (goal_id) REFERENCES goals(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE appraisals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cycle_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    self_assessment TEXT,
    self_assessment_submitted_at TIMESTAMP NULL,
    manager_review TEXT,
    manager_score DECIMAL(4,2),
    manager_reviewed_at TIMESTAMP NULL,
    hr_calibration_comments TEXT,
    hr_score DECIMAL(4,2),
    hr_calibrated_at TIMESTAMP NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SELF_ASSESSMENT', -- SELF_ASSESSMENT, MANAGER_REVIEW, HR_CALIBRATION, COMPLETED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    CONSTRAINT fk_appraisals_cycle FOREIGN KEY (cycle_id) REFERENCES appraisal_cycles(id) ON DELETE CASCADE,
    CONSTRAINT fk_appraisals_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT uq_cycle_employee UNIQUE (cycle_id, employee_id)
) ENGINE=InnoDB;

CREATE TABLE feedback_notes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_employee_id BIGINT NOT NULL,
    to_employee_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL, -- PEER, MANAGER_1ON1
    message TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    CONSTRAINT fk_feedback_from FOREIGN KEY (from_employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT fk_feedback_to FOREIGN KEY (to_employee_id) REFERENCES employees(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_goals_employee ON goals(employee_id);
CREATE INDEX idx_appraisals_employee ON appraisals(employee_id);
CREATE INDEX idx_feedback_to ON feedback_notes(to_employee_id);

-- Phase 9 — Préparation Paie (module 19)

CREATE TABLE payroll_elements (
    id           UUID         NOT NULL DEFAULT gen_random_uuid(),
    employee_id  UUID         NOT NULL,
    filiale_id   UUID         NOT NULL,
    year         INT          NOT NULL,
    month        INT          NOT NULL,
    element_type VARCHAR(50)  NOT NULL,
    label        VARCHAR(200) NOT NULL,
    amount       DECIMAL(15,2) NOT NULL,
    description  TEXT,
    created_by   UUID,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT pk_payroll_elements PRIMARY KEY (id),
    CONSTRAINT fk_pe_employee FOREIGN KEY (employee_id) REFERENCES employees (id) ON DELETE CASCADE,
    CONSTRAINT fk_pe_filiale  FOREIGN KEY (filiale_id)  REFERENCES filiales  (id) ON DELETE CASCADE,
    CONSTRAINT fk_pe_creator  FOREIGN KEY (created_by)  REFERENCES users      (id) ON DELETE SET NULL,
    CONSTRAINT chk_pe_month   CHECK (month BETWEEN 1 AND 12),
    CONSTRAINT chk_pe_year    CHECK (year  >= 2000),
    CONSTRAINT chk_pe_amount  CHECK (amount != 0),
    CONSTRAINT chk_pe_type    CHECK (element_type IN ('BONUS','DEDUCTION','ADVANCE','ALLOWANCE','OTHER'))
);

CREATE INDEX idx_pe_filiale_period  ON payroll_elements (filiale_id, year, month);
CREATE INDEX idx_pe_employee_period ON payroll_elements (employee_id, year, month);
CREATE INDEX idx_pe_type            ON payroll_elements (element_type);

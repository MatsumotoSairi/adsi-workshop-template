CREATE TABLE overtime_requests (
    id BIGSERIAL PRIMARY KEY,
    applicant_id BIGINT NOT NULL REFERENCES employees(id),
    target_date DATE NOT NULL,
    expected_minutes INTEGER NOT NULL,
    reason VARCHAR(200) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
    approver_id BIGINT REFERENCES employees(id),
    rejection_comment VARCHAR(200),
    decided_at TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_ot_requests_applicant ON overtime_requests(applicant_id);
CREATE INDEX idx_ot_requests_status ON overtime_requests(status);

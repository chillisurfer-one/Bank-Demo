-- Online Banking Solution DDL
-- Derived from BPMN processes and vFunction domain insights (Clients, SavingsAccounts, Loans, Charges/GL)

CREATE TABLE offices (
    office_id            BIGSERIAL PRIMARY KEY,
    parent_office_id     BIGINT REFERENCES offices(office_id),
    name                 VARCHAR(120) NOT NULL,
    timezone             VARCHAR(64)  NOT NULL DEFAULT 'UTC',
    currency_code        CHAR(3)      NOT NULL,
    is_active            BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE staff (
    staff_id        BIGSERIAL PRIMARY KEY,
    office_id       BIGINT      NOT NULL REFERENCES offices(office_id),
    app_user_id     BIGINT,
    role_code       VARCHAR(64) NOT NULL,
    full_name       VARCHAR(160) NOT NULL,
    status          VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE app_users (
    app_user_id     BIGSERIAL PRIMARY KEY,
    username        VARCHAR(80)  UNIQUE NOT NULL,
    email           VARCHAR(160) UNIQUE NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    auth_scheme     VARCHAR(32)  NOT NULL DEFAULT 'BASIC',
    status          VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE',
    last_login_at   TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE clients (
    client_id           BIGSERIAL PRIMARY KEY,
    external_id         VARCHAR(64) UNIQUE,
    app_user_id         BIGINT REFERENCES app_users(app_user_id),
    office_id           BIGINT NOT NULL REFERENCES offices(office_id),
    primary_staff_id    BIGINT REFERENCES staff(staff_id),
    status              VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    risk_score          NUMERIC(5,2) NOT NULL DEFAULT 0.0,
    kyc_level           VARCHAR(32) NOT NULL DEFAULT 'BASIC',
    onboarding_channel  VARCHAR(32) NOT NULL,
    consent_signed_at   TIMESTAMP,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE client_documents (
    client_document_id  BIGSERIAL PRIMARY KEY,
    client_id           BIGINT      NOT NULL REFERENCES clients(client_id) ON DELETE CASCADE,
    document_type       VARCHAR(64) NOT NULL,
    file_uri            TEXT        NOT NULL,
    status              VARCHAR(32) NOT NULL DEFAULT 'SUBMITTED',
    verified_by         BIGINT REFERENCES staff(staff_id),
    verified_at         TIMESTAMP,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE client_collateral (
    client_collateral_id BIGSERIAL PRIMARY KEY,
    client_id            BIGINT NOT NULL REFERENCES clients(client_id) ON DELETE CASCADE,
    collateral_type      VARCHAR(64) NOT NULL,
    description          TEXT,
    valuation_amount     NUMERIC(18,2) NOT NULL,
    currency_code        CHAR(3) NOT NULL,
    last_valued_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE savings_accounts (
    savings_account_id BIGSERIAL PRIMARY KEY,
    client_id          BIGINT NOT NULL REFERENCES clients(client_id),
    account_no         VARCHAR(32) UNIQUE NOT NULL,
    product_code       VARCHAR(64) NOT NULL,
    status             VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    balance_amount     NUMERIC(18,2) NOT NULL DEFAULT 0.00,
    currency_code      CHAR(3) NOT NULL,
    interest_rate      NUMERIC(7,4) NOT NULL DEFAULT 0.0000,
    opened_at          TIMESTAMP,
    closed_at          TIMESTAMP,
    created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE savings_standing_instructions (
    instruction_id        BIGSERIAL PRIMARY KEY,
    savings_account_id    BIGINT NOT NULL REFERENCES savings_accounts(savings_account_id) ON DELETE CASCADE,
    target_account_type   VARCHAR(32) NOT NULL,
    target_account_id     BIGINT NOT NULL,
    schedule_type         VARCHAR(32) NOT NULL, -- DAILY / WEEKLY / MONTHLY etc.
    start_date            DATE    NOT NULL,
    next_run_date         DATE    NOT NULL,
    amount                NUMERIC(18,2) NOT NULL,
    currency_code         CHAR(3) NOT NULL,
    status                VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE savings_transactions (
    savings_transaction_id BIGSERIAL PRIMARY KEY,
    savings_account_id     BIGINT NOT NULL REFERENCES savings_accounts(savings_account_id) ON DELETE CASCADE,
    transaction_type       VARCHAR(32) NOT NULL,
    amount                 NUMERIC(18,2) NOT NULL,
    currency_code          CHAR(3) NOT NULL,
    value_date             TIMESTAMP NOT NULL,
    reference_no           VARCHAR(64) UNIQUE,
    initiated_by_user_id   BIGINT REFERENCES app_users(app_user_id),
    posted_gl_entry_id     BIGINT,
    created_at             TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE loan_accounts (
    loan_account_id    BIGSERIAL PRIMARY KEY,
    client_id          BIGINT NOT NULL REFERENCES clients(client_id),
    account_no         VARCHAR(32) UNIQUE NOT NULL,
    loan_product_code  VARCHAR(64) NOT NULL,
    principal_amount   NUMERIC(18,2) NOT NULL,
    currency_code      CHAR(3) NOT NULL,
    interest_rate      NUMERIC(7,4) NOT NULL,
    term_months        INTEGER NOT NULL,
    status             VARCHAR(32) NOT NULL DEFAULT 'APPLICATION',
    disbursed_on       DATE,
    maturity_date      DATE,
    created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE loan_schedules (
    schedule_id       BIGSERIAL PRIMARY KEY,
    loan_account_id   BIGINT NOT NULL REFERENCES loan_accounts(loan_account_id) ON DELETE CASCADE,
    installment_no    INTEGER NOT NULL,
    due_date          DATE    NOT NULL,
    principal_due     NUMERIC(18,2) NOT NULL,
    interest_due      NUMERIC(18,2) NOT NULL,
    fees_due          NUMERIC(18,2) NOT NULL DEFAULT 0.00,
    status            VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    UNIQUE (loan_account_id, installment_no)
);

CREATE TABLE loan_transactions (
    loan_transaction_id BIGSERIAL PRIMARY KEY,
    loan_account_id     BIGINT NOT NULL REFERENCES loan_accounts(loan_account_id) ON DELETE CASCADE,
    schedule_id         BIGINT REFERENCES loan_schedules(schedule_id),
    transaction_type    VARCHAR(32) NOT NULL, -- DISBURSEMENT / REPAYMENT / ADJUSTMENT
    amount              NUMERIC(18,2) NOT NULL,
    currency_code       CHAR(3) NOT NULL,
    value_date          TIMESTAMP NOT NULL,
    reference_no        VARCHAR(64) UNIQUE,
    initiated_by_user_id BIGINT REFERENCES app_users(app_user_id),
    posted_gl_entry_id  BIGINT,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE charges (
    charge_id          BIGSERIAL PRIMARY KEY,
    charge_code        VARCHAR(64) UNIQUE NOT NULL,
    name               VARCHAR(160) NOT NULL,
    applies_to         VARCHAR(32)  NOT NULL, -- CLIENT / LOAN / SAVINGS
    calculation_type   VARCHAR(32)  NOT NULL, -- FLAT / PERCENTAGE
    charge_time_type   VARCHAR(32)  NOT NULL, -- DISBURSEMENT / TRANSFER / OVERDUE
    percentage_rate    NUMERIC(9,6),
    flat_amount        NUMERIC(18,2),
    currency_code      CHAR(3) NOT NULL,
    is_penalty         BOOLEAN NOT NULL DEFAULT FALSE,
    is_active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE charge_applications (
    charge_application_id BIGSERIAL PRIMARY KEY,
    charge_id             BIGINT NOT NULL REFERENCES charges(charge_id),
    applied_to_type       VARCHAR(32) NOT NULL,
    applied_to_id         BIGINT NOT NULL,
    transaction_type      VARCHAR(32) NOT NULL,
    transaction_id        BIGINT,
    amount                NUMERIC(18,2) NOT NULL,
    currency_code         CHAR(3) NOT NULL,
    assessed_on           TIMESTAMP NOT NULL,
    settled_on            TIMESTAMP,
    status                VARCHAR(32) NOT NULL DEFAULT 'ASSESSED'
);

CREATE TABLE account_transfers (
    account_transfer_id BIGSERIAL PRIMARY KEY,
    source_account_type VARCHAR(32) NOT NULL,
    source_account_id   BIGINT     NOT NULL,
    target_account_type VARCHAR(32) NOT NULL,
    target_account_id   BIGINT     NOT NULL,
    transfer_type       VARCHAR(32) NOT NULL, -- INTERNAL / EXTERNAL / STANDING
    amount              NUMERIC(18,2) NOT NULL,
    currency_code       CHAR(3) NOT NULL,
    initiated_by_user_id BIGINT REFERENCES app_users(app_user_id),
    initiated_at        TIMESTAMP NOT NULL,
    status              VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    reference_no        VARCHAR(64) UNIQUE
);

CREATE TABLE accounting_entries (
    accounting_entry_id BIGSERIAL PRIMARY KEY,
    journal_batch_id    BIGINT NOT NULL,
    gl_account_no       VARCHAR(32) NOT NULL,
    entry_type          VARCHAR(8)  NOT NULL, -- DEBIT / CREDIT
    amount              NUMERIC(18,2) NOT NULL,
    currency_code       CHAR(3) NOT NULL,
    value_date          DATE NOT NULL,
    reference_type      VARCHAR(32) NOT NULL,
    reference_id        BIGINT NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE business_events (
    business_event_id BIGSERIAL PRIMARY KEY,
    event_type        VARCHAR(64) NOT NULL,
    entity_type       VARCHAR(64) NOT NULL,
    entity_id         BIGINT      NOT NULL,
    payload_json      JSONB       NOT NULL,
    occurred_at       TIMESTAMP   NOT NULL,
    processed_at      TIMESTAMP,
    status            VARCHAR(32) NOT NULL DEFAULT 'PENDING'
);

CREATE TABLE reports_run (
    report_run_id       BIGSERIAL PRIMARY KEY,
    report_name         VARCHAR(160) NOT NULL,
    run_parameters_json JSONB NOT NULL,
    generated_by_user_id BIGINT REFERENCES app_users(app_user_id),
    generated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    storage_uri         TEXT NOT NULL
);

-- Helpful indexes
CREATE INDEX idx_clients_status ON clients(status);
CREATE INDEX idx_savings_transactions_account ON savings_transactions(savings_account_id, value_date);
CREATE INDEX idx_loan_transactions_account ON loan_transactions(loan_account_id, value_date);
CREATE INDEX idx_charge_applications_target ON charge_applications(applied_to_type, applied_to_id);
CREATE INDEX idx_account_transfers_source ON account_transfers(source_account_type, source_account_id);
CREATE INDEX idx_accounting_entries_reference ON accounting_entries(reference_type, reference_id);
CREATE INDEX idx_business_events_type_status ON business_events(event_type, status);

-- ===========================================================
-- USER TABLE
-- ===========================================================
CREATE TABLE app_user (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ===========================================================
-- WALLET TABLE
-- ===========================================================
CREATE TABLE wallet (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_wallet_user
        FOREIGN KEY (user_id)
        REFERENCES app_user(id)
);

-- ===========================================================
-- TRANSACTION TABLE
-- ===========================================================
CREATE TABLE wallet_transaction (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    reference_id VARCHAR(100),
    idempotency_key VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_transaction_idempotency
        UNIQUE (idempotency_key)
);

-- ===========================================================
-- LEDGER ENTRY TABLE
-- ===========================================================
CREATE TABLE ledger_entry (
    id BIGSERIAL PRIMARY KEY,
    wallet_id BIGINT NOT NULL,
    transaction_id BIGINT NOT NULL,
    entry_type VARCHAR(10) NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ledger_wallet
        FOREIGN KEY (wallet_id)
        REFERENCES wallet(id),

    CONSTRAINT fk_ledger_transaction
        FOREIGN KEY (transaction_id)
        REFERENCES wallet_transaction(id)
);

-- ===========================================================
-- INDEXES
-- ===========================================================
CREATE INDEX idx_ledger_wallet ON ledger_entry(wallet_id);
CREATE INDEX idx_ledger_transaction ON ledger_entry(transaction_id);
CREATE INDEX idx_ledger_created_at ON ledger_entry(created_at);
CREATE INDEX idx_ledger_wallet_created_at ON ledger_entry(wallet_id, created_at);

CREATE TABLE IF NOT EXISTS teacher_account_balance (
    teacher_id BIGINT PRIMARY KEY REFERENCES usuarios(usuario_id) ON DELETE CASCADE,
    balance NUMERIC(18, 2) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO teacher_account_balance (teacher_id, balance, updated_at)
VALUES (1000, 15430.50, NOW())
ON CONFLICT (teacher_id)
    DO UPDATE SET balance = EXCLUDED.balance,
                  updated_at = EXCLUDED.updated_at;


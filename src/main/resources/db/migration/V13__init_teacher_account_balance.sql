-- Tabla de saldo por docente
CREATE TABLE IF NOT EXISTS teacher_account_balance (
    teacher_id BIGINT PRIMARY KEY,
    balance NUMERIC(12,2) NOT NULL DEFAULT 0
);

-- Seed para probar con X-Teacher-Id: 1000
INSERT INTO teacher_account_balance (teacher_id, balance)
VALUES (1000, 15430.50)
ON CONFLICT (teacher_id) DO UPDATE SET balance = EXCLUDED.balance;

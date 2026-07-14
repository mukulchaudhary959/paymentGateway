CREATE TABLE payments (
  id UUID PRIMARY KEY, merchant_id UUID NOT NULL, idempotency_key VARCHAR(100) NOT NULL,
  amount NUMERIC(19,2) NOT NULL CHECK (amount > 0), currency VARCHAR(3) NOT NULL,
  description VARCHAR(500) NOT NULL, payment_token VARCHAR(100) NOT NULL,
  refunded_amount NUMERIC(19,2) NOT NULL DEFAULT 0 CHECK (refunded_amount >= 0),
  status VARCHAR(30) NOT NULL, failure_reason VARCHAR(255), created_at TIMESTAMP WITH TIME ZONE NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE NOT NULL, UNIQUE (merchant_id, idempotency_key)
);
CREATE INDEX idx_payments_merchant_created ON payments(merchant_id, created_at DESC);
CREATE TABLE refunds (
  id UUID PRIMARY KEY, payment_id UUID NOT NULL REFERENCES payments(id), amount NUMERIC(19,2) NOT NULL CHECK (amount > 0),
  reason VARCHAR(500) NOT NULL, created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX idx_refunds_payment ON refunds(payment_id);

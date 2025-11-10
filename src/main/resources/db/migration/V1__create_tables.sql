CREATE TABLE accounts (
  account_id BIGINT PRIMARY KEY,
  balance numeric(20,8) NOT NULL
);

CREATE TABLE transaction_log (
  id BIGINT primary key,
  source_account_id BIGINT,
  destination_account_id BIGINT,
  amount numeric(20,8) not null,
  created_at timestamp with time zone default now()
);
-- Ensure the DB user can create replication slots for Debezium.
-- (POSTGRES_USER=leaves already owns the database.)
ALTER USER leaves WITH REPLICATION;

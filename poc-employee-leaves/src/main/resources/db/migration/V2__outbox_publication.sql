-- Logical replication publication for Debezium CDC on outbox inserts.
CREATE PUBLICATION poc_leaves_outbox FOR TABLE outbox;

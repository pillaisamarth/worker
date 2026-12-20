DROP TABLE IF EXISTS task;

CREATE TABLE task (
                      id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                      name VARCHAR(255) NOT NULL,
                      status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
);

INSERT INTO task (name, status)
SELECT 'Task ' || i, 'PENDING'
FROM generate_series(1, 50000) AS i;

ANALYZE task;
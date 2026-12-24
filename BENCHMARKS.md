## Benchmarks

**Setup:** Local Postgres 17 (Docker), 50k seeded `PENDING` rows.

| Change | Workers / Batch | Time | Throughput | Notes |
| :--- | :--- | :--- | :--- | :--- |
| Baseline (`SKIP LOCKED`) | 1 thread / 150 | 337s | 148/s | |

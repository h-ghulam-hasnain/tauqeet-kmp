# Performance Audit (`tauqeet-kmp`)

`tauqeet-kmp` is designed for low-memory, high-frequency environments (such as 60Hz/120Hz mobile UIs, AR Qibla compasses, and multi-threaded backend services).

## Key Optimizations
- **Zero-Allocation Hot Paths**: The ephemeris and solver loops avoid `Double?` autoboxing by using primitive `Double` values initialized to `Double.NaN` as sentinels. This eliminates transient heap allocations during VSOP87 evaluation.
- **Kahan Summation**: The VSOP87D series sums ~2,500 periodic terms using Kahan summation with a running compensation variable, preserving 64-bit floating-point precision without extra object allocations.
- **Inline Request DSL**: The `PrayerRequest` DSL builder is compiled inline, adding zero runtime overhead compared to direct parameter construction.
- **Epoch Millisecond Outputs**: Returning `Long` epoch milliseconds avoids intermediate string/date-object allocations and prevents floating-point ULP drift during serialization.
- **Stateless & Thread-Safe**: The `Tauqeet` facade holds no mutable shared state, allowing lock-free parallel execution across coroutines and threads.

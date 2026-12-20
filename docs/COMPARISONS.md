# Framework Comparisons: `tauqeet-js` vs `tauqeet-kmp`

Extensive validation scripts tested millions of geometric scenarios against the original `tauqeet-js` TypeScript implementation:
- **Absolute Maximum Diff**: `~1.14 seconds`
- **Median Diff**: `< 0.3 seconds`

Both engines execute identically mapped astronomical models (VSOP87D, Bennett's refraction, iterative hour-angle solvers, and WGS-84 Qibla geodesics). The minor variance comes from cross-language V8 vs JVM/Native trigonometric ULP differences over ~2,500 periodic terms and ISO string rounding in JavaScript environments.

## KMP-Specific Enhancements
- **Zero-Allocation Core**: Primitive `Double.NaN` sentinels instead of boxed `Double?` values.
- **Dual API**: Both Safe (`SafeResult<T>`) and Throwing (`TauqeetException`) entry points.
- **Explicit Public API**: Compiled with Kotlin `explicitApi()` for strict binary/API surface control.
- **Multiplatform Targets**: JVM, Android, iOS, macOS, Linux, Windows, JS, and Wasm.

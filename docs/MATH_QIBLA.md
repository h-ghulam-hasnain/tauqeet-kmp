# Qibla Geometry (`tauqeet-kmp`)

Qibla direction and distance are computed geodesically in `qibla/Qibla.kt` against the Kaaba coordinates on the WGS-84 ellipsoid.

- **Bearing**: Uses the **WGS-84 Vincenty inverse** geodesic formula (with spherical trigonometry fallback for antipodal/near-antipodal edge cases):

$$\tan(Q) = \frac{\sin(\lambda_k - \lambda)}{\cos(\phi)\tan(\phi_k) - \sin(\phi)\cos(\lambda_k - \lambda)}$$

Where:
- $\phi_k, \lambda_k$ = Latitude and Longitude of the Kaaba (Mecca).
- $\phi, \lambda$ = Observer coordinates.

- **Distance**: Computed via Haversine / geodesic distance in kilometers.
- **Output Bounds**: Bearings are normalized to `[0.0, 360.0)` degrees, and edge cases (standing at the Kaaba or its antipode) are handled gracefully without `NaN` propagation.

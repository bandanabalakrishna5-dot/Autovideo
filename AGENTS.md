# Project guidance

- Preserve the offline, no-database, session-only design.
- Never add `INTERNET`, analytics, ads, credential capture, broad media permissions, root access, or an attempt to bypass third-party app restrictions.
- Prefer accessibility selectors. Coordinate actions require user calibration and must verify the foreground package first.
- Restrict actions to PixelLab, InShot, and a user-approved system file picker. Fail safely on every other screen.
- Do not claim compatibility with a PixelLab/InShot release until it has been tested on that installed release.

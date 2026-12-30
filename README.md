# RxGuard Setu (FH-2 prototype)
Open in Android Studio (JDK 17, SDK 35), let it sync, run on a phone. If a Gradle wrapper is requested: `gradle wrapper --gradle-version 8.9`.
**Not yet built or run on Android.**
Demo: verify `Samplecet 500 mg Tablet` / `DEMO-A1023` (match), `DEMO-A1O23` (near), `XYZ999` (not listed).
Limits: built-in records are fictional; updates are manual CSV import (see demo_recalls.csv) and are not authenticated; OCR reads Latin script only; expiry is checked against the phone date; Hindi/Marathi cover main labels and verdicts and need native review; voice depends on the phone.

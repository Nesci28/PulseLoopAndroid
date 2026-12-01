# B11: step history from the bracelet

The B11 (MOY-I3W3-1.2.4) returns 48 step counts for a local day. PulseLoop can collect these at reunion with a phone. The historical clock belongs to the bracelet. The Android reader asks for today and yesterday on each CRP sync. It does not need any manufacturer SDK.

The independent netseye/smartring-mac project documents Da Rings historyStepsDetails(day) and the StepsSeries layout against an R19. On the tested B11, request group 2, command 18 returned a day offset and exactly 48 little-endian 16-bit counts. Slot 0 starts at local midnight. The B11 replied to both day offsets. RingProtocol/Sources/RingProtocol/RingCommand.swift and VitalsDecoders.swift in netseye/smartring-mac describe the wire format; this Kotlin implementation uses that format.

PulseLoop Minublox (`com.pulseloop.minublox`) writes one automatic StepsRecord for each completed, positive half-hour. Local slot boundaries determine both instants. It skips malformed days, future/open slots and ambiguous daylight-saving intervals. A second sync reuses the slot identity. It never sends a daily total or live increments alongside the historical records. Only the Steps permission is necessary. The bracelet must have been set to the correct local time. Crossing time zones while disconnected was not tested.

Scope in this fork: only the **Da Rings · B11** catalog model (`DaRingsB11.MODEL_ID`) reads the step history and writes half-hour records. The Colmi R11 and the R100 keep the upstream CRP behavior. Before version 97, a build flag (`B11_INTERVALS`) turned this on for every CRP model in the debug build.

Build: `./gradlew :app:assembleDebug -PappVersionCode=97 -PappVersionName=2.12.0-b11`. Install the arm64 debug APK on the test Pixel. Keep the B11 as the paired wearable. Enable Steps in Health Connect. Use `com.pulseloop.minublox` as the only authorized source on the Minublox test profile. Let the current half-hour finish before checking the latest slot.

Scope: Android. One bracelet per test installation. Today's and yesterday's history are requested; multi-day retention and an entire school day of battery life are not certified. No minutes within an individual half-hour can be inferred.

Hardware verification with the previous package (`com.pulseloop.b11test`), November 26, 2026 (Toronto local time): at 10:31 the B11 returned 74 in slot 19 and 25 in slot 20. At 10:35 it returned the same closed slots. The new version wrote two Health Connect records. The normal Minublox mobile sync delivered 74 for 09:30–10:00 and 25 for 10:00–10:30 to the isolated test profile. A second Minublox sync kept two records and 99 credited steps. The historical official-app daily total was a different, unselected source.

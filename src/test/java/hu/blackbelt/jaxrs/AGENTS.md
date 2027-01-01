# AGENTS.md — `src/test/java/hu/blackbelt/jaxrs`

Unit tests for the CXF application manager: header masking, CXF context features and server bundle handling.

| File | Purpose |
| --- | --- |
| `CxfContextTest.java` | Tests metrics and logging features on `CxfContext`. `loggingIsSwitchedOffWhileMetricsAreEnabled`, `loggingIsSwitchedOn`, `loggingIsNotAddedAgain`. `config` helper fakes the config proxy; boolean options other than metrics and logging are `false`. |
| `CxfServerManagerTest.java` | Tests which bundle owns the CXF bus. `usesBundleThatRegisteredTheApplication`, `usesBundleOfApplicationClassWhenServiceIsAlreadyUnregistered`, `keepsBundleOnRestart`. Uses a `ClassLoader` that redefines the test application class. |
| `HeaderMaskingEventSenderTest.java` | Tests `HeaderMaskingEventSender`. Sensitive headers are masked in any case. Other headers pass through. Events without headers are handled. The request headers map is not changed. |

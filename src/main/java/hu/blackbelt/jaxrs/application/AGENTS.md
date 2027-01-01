# AGENTS.md — `src/main/java/hu/blackbelt/jaxrs/application`

CXF `Application` implementation for one JAX-RS application, configured from OSGi properties.

| File | Purpose |
| --- | --- |
| `BasicApplication.java` | `BasicApplication extends Application`. `start` reads `jaxrs.resource.classes` and `jaxrs.resource.components`; `startResourceTracker` tracks resource services by filter. `CONTEXT_PROPERTY_KEY` is `cxf.context`. `setContext` and `unsetContext` bind the `CxfContext`. Invalid filters are logged and ignored. |

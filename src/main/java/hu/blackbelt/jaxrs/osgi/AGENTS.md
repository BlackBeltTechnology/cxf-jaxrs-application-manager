# AGENTS.md — `src/main/java/hu/blackbelt/jaxrs/osgi`

OSGi glue for CXF: bundle activator, extension discovery, HTTP service export and the class loader used by applications.

| File | Purpose |
| --- | --- |
| `BundleDelegatingClassLoader.java` | `ClassLoader` that delegates `findClass`, `findResource` and `findResources` to one `Bundle`. `getBundle` returns it. `findResources` returns an empty enumeration for a null result. |
| `CXFExtensionBundleListener.java` | Synchronous bundle listener. At start it registers CXF extensions of existing bundles in the `RESOLVED`, `STARTING`, `ACTIVE` or `STOPPING` state; later it registers on `RESOLVED` events. `shutdown` unregisters all. Skips its own bundle id. |
| `CxfOsgiActivator.java` | `BundleActivator`. `start` sets `RuntimeDelegateImpl`, registers `DestinationRegistry` and `HTTPTransportFactory`, then opens the `HttpService` tracker. `stop` closes the tracker and the listener. |
| `HttpServiceTrackerCust.java` | `ServiceTrackerCustomizer` for `HttpService`. `addingService` creates a `CXFNonSpringServlet` and registers a `ServletExporter` as `ManagedService` for `CXF_CONFIG_PID`. `removedService` unregisters it and calls `updated(null)`, ignoring `ConfigurationException`. |
| `ServletExporter.java` | `ManagedService` that registers the CXF servlet on `HttpService`. `updated` unregisters the previous alias and logs, without rethrowing, `IllegalArgumentException` (marked pax-web specific). `CXF_SERVLET_PREFIX` keys set the alias and init params; they are not copied through with the extra properties. |

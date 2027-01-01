# AGENTS.md — `src/main/java/hu/blackbelt/jaxrs`

Core of the CXF JAX-RS application manager: OSGi services that start, stop and restart JAX-RS applications and their providers.

| File | Purpose |
| --- | --- |
| `ApplicationManager.java` | OSGi component `ApplicationManager` wiring `ApplicationStore` and `SharedProviderStore` to `ServerManager`. `getApplicationProviders` with null ids uses all known application ids. `update` is empty. |
| `ApplicationStore.java` | Tracks `Application` services, reading their `jaxrs.provider.classes` and `jaxrs.provider.components` properties. `createProviderObject` loads providers with `Class.forName` and `newInstance`. `getCommaSeparatedList` splits on commas. Nested `Callback` reports add, remove, start, stop, restart and resource-update events. |
| `CxfContext.java` | Config-driven CXF bus component (`Config`, busId required). `start` opens `InterceptorTracker`s for IN, OUT and FAULT filters. `update` applies changed flags to the bus. `changedConfiguration` rewrites the configuration through `ConfigurationAdmin`. |
| `CxfServerManager.java` | `ServerManager` implementation for CXF. `ALIAS_VALUE` is `cxf`. `startApplication` stops an existing server for the id first. `stopApplication` returns the stopped `Application`. |
| `HeaderMaskingEventSender.java` | Log sender wrapper. Replaces `Authorization`, `Proxy-Authorization`, `Cookie`, `Set-Cookie` and `X-Token` values with `***`, case-insensitively. Copies the header map and never changes the request. |
| `ServerManager.java` | Package-private interface for application server lifecycle. `ALIAS_KEY` is `alias`. Methods: `startApplication`, `stopApplication`, `updateApplicationResources`, `restartApplications`, `restartAllApplications`, `shutdown`. |
| `SharedProviderStore.java` | Tracks `@Provider` services of bundles with header `X-JAXRS-Provider: true`; `applications.filter` picks applications, without it the provider is global. `addedSharedProvider` fans out to matching applications. `Callback` receives restart requests for affected applications (`null` means all). |

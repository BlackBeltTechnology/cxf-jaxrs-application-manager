## MODIFIED Requirements

### Requirement: Application auto-discovery
The system SHALL automatically discover and track `jakarta.ws.rs.core.Application` OSGi services as they are registered.

#### Scenario: New application registered
- **GIVEN** the `ApplicationManager` is active and `ApplicationStore` is started
- **WHEN** a new `jakarta.ws.rs.core.Application` service is registered in the OSGi registry
- **THEN** `ApplicationTracker.addingService()` SHALL detect the service and register it in the application maps (`applications`, `applicationPaths`, `applicationBundles`)

#### Scenario: Application unregistered
- **GIVEN** an application is tracked by `ApplicationStore`
- **WHEN** the application service is unregistered from the OSGi registry
- **THEN** `ApplicationTracker.removedService()` SHALL stop the application via the callback, clean up provider configurations, and remove all tracking state

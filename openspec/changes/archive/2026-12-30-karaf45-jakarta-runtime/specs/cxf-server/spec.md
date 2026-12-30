## ADDED Requirements

### Requirement: CXF integration with OSGi
The bundle SHALL provide the OSGi integration that CXF removed in version 4, so that CXF 4 works across bundles.

#### Scenario: Jakarta REST implementation
- **WHEN** the bundle is started
- **THEN** the CXF implementation SHALL be set as the `jakarta.ws.rs.ext.RuntimeDelegate`

#### Scenario: Bus extensions of other bundles
- **GIVEN** a bundle contains `META-INF/cxf/bus-extensions.txt`
- **WHEN** the bundle is resolved, before or after the start of this bundle
- **THEN** its extensions SHALL be added to the CXF `ExtensionRegistry`, and removed when it is unresolved or uninstalled

#### Scenario: CXF servlet
- **GIVEN** the Pax Web `HttpService` is available
- **WHEN** the configuration `org.apache.cxf.osgi` is read
- **THEN** the CXF servlet SHALL be registered under `org.apache.cxf.servlet.context`, or under `/cxf` when it is not set

### Requirement: Class loading from the application bundle
`CxfServerManager` SHALL load classes from the bundle that registered the application when the application has a `context` property with a `CxfContext`.

#### Scenario: Application service already unregistered
- **GIVEN** an application is replaced while its server starts, so its service has no bundle any more
- **WHEN** `startApplication(id, application, null, providers)` is called
- **THEN** the bundle of the application class SHALL be used

#### Scenario: Application restarted
- **GIVEN** a server is running for an application
- **WHEN** the application is restarted
- **THEN** the new server SHALL use the same bundle as before

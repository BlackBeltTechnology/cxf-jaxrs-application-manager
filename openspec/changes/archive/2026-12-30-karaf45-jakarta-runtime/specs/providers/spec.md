## MODIFIED Requirements

### Requirement: Custom ObjectMapper support
`JacksonProvider` SHALL support injection of a custom `ObjectMapper` via OSGi service reference.

#### Scenario: Custom ObjectMapper injected
- **GIVEN** `JacksonProvider` has `objectMapper.target=(custom=true)` and a matching `ObjectMapper` service is registered
- **WHEN** `JacksonProvider.configure()` is called
- **THEN** the `JacksonXmlBindJsonProvider` SHALL use the injected `ObjectMapper` instead of creating a new one

#### Scenario: Custom ObjectMapper modules
- **GIVEN** configuration with `jaxrs.provider.JacksonProvider.ObjectMapper.modules=com.example.MyModule`
- **WHEN** `JacksonProvider.configure()` is called
- **THEN** the `ObjectMapper` SHALL have `com.example.MyModule` registered

### Requirement: Extended ObjectMapper defaults
`ExtendedObjectMapperProvider` SHALL register a pre-configured `ObjectMapper` with standard Jackson modules.

#### Scenario: Default module registration
- **WHEN** `ExtendedObjectMapperProvider.activate()` is called
- **THEN** the created `ObjectMapper` SHALL include `JavaTimeModule`, `Jdk8Module`, `JSR353Module`, and `ParameterNamesModule`

#### Scenario: Jakarta XML Binding annotations
- **GIVEN** `ServiceLoader` finds the `JakartaXmlBindAnnotationModule`
- **WHEN** `ExtendedObjectMapperProvider.activate()` is called
- **THEN** the created `ObjectMapper` SHALL also include `JakartaXmlBindAnnotationModule`

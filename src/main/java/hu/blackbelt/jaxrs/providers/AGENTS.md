# AGENTS.md — `src/main/java/hu/blackbelt/jaxrs/providers`

JAX-RS providers: shared Jackson setup, the extended `ObjectMapper` service and a date parameter converter.

| File | Purpose |
| --- | --- |
| `ExtendedObjectMapperProvider.java` | `getExtendedObjectMapper` builds an `ObjectMapper` with JDK8, JavaTime, JSR353 and parameter-name modules, omitting nulls. `activate` registers it as `ObjectMapper` with `type=extended`. |
| `ISO8601DateParamHandler.java` | `ParamConverterProvider` for `Date` parameters. Default format is `yyyy-MM-dd`, not full ISO 8601. The static `DEFAULT_DATE_FORMAT` is a shared `SimpleDateFormat`, which is not thread-safe. Format is set by key `ISO8601DateParamHandler.DATE_FORMAT` in `configure`. |
| `JacksonProvider.java` | Registers a `JacksonXmlBindJsonProvider` built on the optional `ObjectMapper`. `configure` turns off `INDENT_OUTPUT` and `WRITE_DATES_AS_TIMESTAMPS`. `SerializationFeature.*` config keys are applied. Contains a warm-up `writeTo` call marked as a hack. |

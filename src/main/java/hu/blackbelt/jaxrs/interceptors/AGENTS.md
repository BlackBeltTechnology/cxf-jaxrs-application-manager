# AGENTS.md — `src/main/java/hu/blackbelt/jaxrs/interceptors`

CXF interceptors that assign an exchange id to each request and echo it in the response.

| File | Purpose |
| --- | --- |
| `ExchangeIdDecorator.java` | Receive-phase interceptor. `createExchangeId` keeps a `KEY_EXCHANGE_ID` (`exchangeId`) on the exchange or creates a UUID. Puts the id in MDC as `RequestExchangeId`. Does not remove the MDC entry. |
| `ExchangeIdResponseWriter.java` | Post-logical-phase interceptor. Writes `X-Exchange-Id` into the protocol headers when the exchange has an id. `handleFault` delegates to `handleMessage`. Uses raw `Map<String, List>` headers. |

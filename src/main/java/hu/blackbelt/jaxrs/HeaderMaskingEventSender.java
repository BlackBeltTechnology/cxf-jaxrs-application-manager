package hu.blackbelt.jaxrs;

/*-
 * #%L
 * CXF JAX-RS application manager
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import org.apache.cxf.ext.logging.LoggingFeature;
import org.apache.cxf.ext.logging.event.LogEvent;
import org.apache.cxf.ext.logging.event.LogEventSender;
import org.apache.cxf.ext.logging.slf4j.Slf4jVerboseEventSender;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Logs requests and responses without the values of the headers that identify the user. The names of the headers are
 * compared without case: {@link LoggingFeature#setSensitiveProtocolHeaderNames} finds only the exact case, but proxies
 * and HTTP/2 send the names in lower case. See change: JNG-6566.
 */
final class HeaderMaskingEventSender implements LogEventSender {

    private static final String MASK = "***";
    private static final Set<String> SENSITIVE_HEADERS = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    static {
        SENSITIVE_HEADERS.addAll(Set.of("Authorization", "Proxy-Authorization", "Cookie", "Set-Cookie", "X-Token"));
    }

    private final LogEventSender next;

    HeaderMaskingEventSender(final LogEventSender next) {
        this.next = next;
    }

    static LoggingFeature loggingFeature() {
        final LoggingFeature feature = new LoggingFeature();
        feature.setSender(new HeaderMaskingEventSender(new Slf4jVerboseEventSender()));
        return feature;
    }

    @Override
    public void send(final LogEvent event) {
        if (event.getHeaders() != null) {
            final Map<String, String> headers = new TreeMap<>(event.getHeaders());
            headers.replaceAll((name, value) -> SENSITIVE_HEADERS.contains(name) ? MASK : value);
            event.setHeaders(headers);
        }
        next.send(event);
    }
}

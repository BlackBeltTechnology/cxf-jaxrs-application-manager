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

import org.apache.cxf.ext.logging.event.DefaultLogEventMapper;
import org.apache.cxf.ext.logging.event.LogEvent;
import org.apache.cxf.message.ExchangeImpl;
import org.apache.cxf.message.Message;
import org.apache.cxf.message.MessageImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class HeaderMaskingEventSenderTest {

    private final List<LogEvent> sent = new ArrayList<>();
    private final HeaderMaskingEventSender sender = new HeaderMaskingEventSender(sent::add);

    @Test
    public void valuesOfSensitiveHeadersAreMasked() {
        for (final String name : List.of("Authorization", "Proxy-Authorization", "Cookie", "Set-Cookie", "X-Token")) {
            for (final String sentAs : List.of(name, name.toLowerCase(), name.toUpperCase())) {
                assertEquals(sentAs, "***", log(sentAs, "secret").get(sentAs));
            }
        }
    }

    @Test
    public void otherHeadersAreLogged() {
        assertEquals("application/json", log("Content-Type", "application/json").get("Content-Type"));
    }

    @Test
    public void eventWithoutHeaders() {
        sender.send(new LogEvent());

        assertNull(sent.get(0).getHeaders());
    }

    @Test
    public void requestIsNotChanged() {
        final Map<String, List<String>> headers = new TreeMap<>();
        headers.put("authorization", Collections.singletonList("Bearer secret"));

        send(headers);

        assertEquals(Collections.singletonList("Bearer secret"), headers.get("authorization"));
    }

    private Map<String, String> log(final String name, final String value) {
        send(Collections.singletonMap(name, Collections.singletonList(value)));
        return sent.get(sent.size() - 1).getHeaders();
    }

    private void send(final Map<String, List<String>> headers) {
        final Message message = new MessageImpl();
        message.setExchange(new ExchangeImpl());
        message.put(Message.PROTOCOL_HEADERS, headers);
        sender.send(new DefaultLogEventMapper().map(message, Collections.emptySet()));
    }
}

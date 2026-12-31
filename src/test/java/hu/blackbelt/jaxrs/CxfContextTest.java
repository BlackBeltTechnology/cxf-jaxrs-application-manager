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

import org.apache.cxf.Bus;
import org.apache.cxf.ext.logging.LoggingFeature;
import org.junit.After;
import org.junit.Test;
import org.osgi.framework.BundleContext;

import java.lang.reflect.Proxy;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class CxfContextTest {

    private final CxfContext cxfContext = new CxfContext();
    private Bus bus;

    private final BundleContext bundleContext = (BundleContext) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[] {BundleContext.class}, (proxy, method, args) -> {
                if ("registerService".equals(method.getName())) {
                    bus = (Bus) args[1];
                }
                return null;
            });

    @After
    public void stop() {
        cxfContext.stop();
    }

    @Test
    public void loggingIsSwitchedOffWhileMetricsAreEnabled() {
        start(true, true);
        cxfContext.update(bundleContext, config(true, false));

        assertEquals(0, loggingFeatures());
    }

    @Test
    public void loggingIsSwitchedOn() {
        start(false, false);
        cxfContext.update(bundleContext, config(false, true));

        assertEquals(1, loggingFeatures());
    }

    @Test
    public void loggingIsNotAddedAgain() {
        start(false, true);
        cxfContext.update(bundleContext, config(false, true));

        assertEquals(1, loggingFeatures());
    }

    private void start(final boolean metrics, final boolean logging) {
        cxfContext.start(bundleContext, config(metrics, logging), Collections.emptyMap());
    }

    private long loggingFeatures() {
        return bus.getFeatures().stream().filter(f -> f instanceof LoggingFeature).count();
    }

    private static CxfContext.Config config(final boolean metrics, final boolean logging) {
        return (CxfContext.Config) Proxy.newProxyInstance(CxfContextTest.class.getClassLoader(), new Class<?>[] {CxfContext.Config.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "busId": return "test";
                        case "metrics_enabled": return metrics;
                        case "logging_enabled": return logging;
                        default: return method.getReturnType() == boolean.class ? (Object) false : null;
                    }
                });
    }
}

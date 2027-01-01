/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package hu.blackbelt.jaxrs.osgi;

import jakarta.ws.rs.ext.RuntimeDelegate;

import org.apache.cxf.jaxrs.impl.RuntimeDelegateImpl;
import org.apache.cxf.transport.http.DestinationRegistry;
import org.apache.cxf.transport.http.DestinationRegistryImpl;
import org.apache.cxf.transport.http.HTTPTransportFactory;
import org.ops4j.pax.web.service.http.HttpService;
import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;
import org.osgi.util.tracker.ServiceTracker;

/**
 * Connects CXF to OSGi. Based on CXFActivator and HTTPTransportActivator of Apache CXF 3.6, which CXF removed in
 * version 4.
 */
public class CxfOsgiActivator implements BundleActivator {
    private CXFExtensionBundleListener listener;
    private ServiceTracker<HttpService, HttpService> tracker;

    @Override
    public void start(BundleContext context) {
        // The REST API finds its implementation with ServiceLoader, which does not work across bundles
        RuntimeDelegate.setInstance(new RuntimeDelegateImpl());

        DestinationRegistry registry = new DestinationRegistryImpl();
        context.registerService(DestinationRegistry.class, registry, null);
        context.registerService(HTTPTransportFactory.class, new HTTPTransportFactory(registry), null);

        listener = new CXFExtensionBundleListener(context.getBundle().getBundleId());
        context.addBundleListener(listener);
        listener.registerExistingBundles(context);

        tracker = new ServiceTracker<>(context, HttpService.class, new HttpServiceTrackerCust(registry, context));
        tracker.open();
    }

    @Override
    public void stop(BundleContext context) {
        tracker.close();
        context.removeBundleListener(listener);
        listener.shutdown();
    }
}

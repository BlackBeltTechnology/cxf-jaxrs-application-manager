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

import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

import org.apache.cxf.Bus;
import org.apache.cxf.bus.extension.Extension;
import org.apache.cxf.bus.extension.ExtensionException;
import org.apache.cxf.bus.extension.ExtensionRegistry;
import org.apache.cxf.bus.extension.TextExtensionFragmentParser;
import org.apache.cxf.common.i18n.Message;
import org.apache.cxf.common.logging.LogUtils;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.BundleEvent;
import org.osgi.framework.ServiceReference;
import org.osgi.framework.SynchronousBundleListener;

/**
 * Registers the bus extensions (META-INF/cxf/bus-extensions.txt) of every resolved bundle.
 * Copied from Apache CXF 3.6, which removed it in version 4. Changed: extension services may also be
 * registered by the bundle of this listener.
 */
class CXFExtensionBundleListener implements SynchronousBundleListener {
    private static final Logger LOG = LogUtils.getL7dLogger(CXFExtensionBundleListener.class);
    private final long id;
    private final ConcurrentMap<Long, List<OSGiExtension>> extensions = new ConcurrentHashMap<>();

    CXFExtensionBundleListener(long bundleId) {
        this.id = bundleId;
    }

    void registerExistingBundles(BundleContext context) {
        for (Bundle bundle : context.getBundles()) {
            if ((bundle.getState() == Bundle.RESOLVED
                || bundle.getState() == Bundle.STARTING
                || bundle.getState() == Bundle.ACTIVE
                || bundle.getState() == Bundle.STOPPING)
                && bundle.getBundleId() != id) {
                register(bundle);
            }
        }
    }

    @Override
    public void bundleChanged(BundleEvent event) {
        if (event.getType() == BundleEvent.RESOLVED && id != event.getBundle().getBundleId()) {
            register(event.getBundle());
        } else if (event.getType() == BundleEvent.UNRESOLVED || event.getType() == BundleEvent.UNINSTALLED) {
            unregister(event.getBundle().getBundleId());
        }
    }

    private void register(Bundle bundle) {
        Enumeration<URL> e = bundle.findEntries("META-INF/cxf/", "bus-extensions.txt", false);
        while (e != null && e.hasMoreElements()) {
            addExtensions(bundle, new TextExtensionFragmentParser(null).getExtensions(e.nextElement()));
        }
    }

    private void addExtensions(Bundle bundle, List<Extension> orig) {
        if (orig.isEmpty()) {
            return;
        }

        List<String> names = new ArrayList<>(orig.size());
        for (Extension ext : orig) {
            names.add(ext.getName());
        }
        LOG.info("Adding the extensions from bundle " + bundle.getSymbolicName()
                 + " (" + bundle.getBundleId() + ") " + names);
        List<OSGiExtension> list = extensions.computeIfAbsent(bundle.getBundleId(), k -> new CopyOnWriteArrayList<>());
        for (Extension ext : orig) {
            list.add(new OSGiExtension(ext, bundle));
        }
        ExtensionRegistry.addExtensions(list);
    }

    private void unregister(long bundleId) {
        List<OSGiExtension> list = extensions.remove(bundleId);
        if (list != null) {
            LOG.info("Removing the extensions for bundle " + bundleId);
            ExtensionRegistry.removeExtensions(list);
        }
    }

    void shutdown() {
        while (!extensions.isEmpty()) {
            unregister(extensions.keySet().iterator().next());
        }
    }

    private class OSGiExtension extends Extension {
        private final Bundle bundle;
        private Object serviceObject;

        OSGiExtension(Extension e, Bundle b) {
            super(e);
            bundle = b;
        }

        @Override
        public Object load(ClassLoader cl, Bus b) {
            if (interfaceName == null && bundle.getBundleContext() != null) {
                ServiceReference<?> ref = bundle.getBundleContext().getServiceReference(className);
                Bundle owner = ref == null ? null : ref.getBundle();
                if (owner != null && (owner.getBundleId() == bundle.getBundleId() || owner.getBundleId() == id)) {
                    serviceObject = bundle.getBundleContext().getService(ref);
                    obj = serviceObject;
                    return obj;
                }
            }
            return super.load(cl, b);
        }

        @Override
        protected Class<?> tryClass(String name, ClassLoader cl) {
            try {
                return bundle.loadClass(className);
            } catch (Throwable origExc) {
                try {
                    return super.tryClass(name, cl);
                } catch (ExtensionException ee) {
                    throw new ExtensionException(new Message("PROBLEM_LOADING_EXTENSION_CLASS",
                                                             Extension.LOG, name),
                                                 origExc);
                }
            }
        }

        @Override
        public Extension cloneNoObject() {
            OSGiExtension ext = new OSGiExtension(this, bundle);
            ext.obj = serviceObject;
            return ext;
        }
    }
}

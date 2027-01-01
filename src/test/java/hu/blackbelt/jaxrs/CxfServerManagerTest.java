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

import hu.blackbelt.jaxrs.osgi.BundleDelegatingClassLoader;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Application;
import org.apache.cxf.Bus;
import org.apache.cxf.BusFactory;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleReference;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.util.*;

import static org.junit.Assert.assertSame;

public class CxfServerManagerTest {

    private static final Long ID = 42L;

    private final Bundle registeringBundle = bundle();
    private final Bundle classBundle = bundle();
    private final CxfServerManager manager = new CxfServerManager();
    private Bus bus;
    private Application application;

    @Before
    public void setUp() throws Exception {
        bus = BusFactory.newInstance().createBus();
        final CxfContext context = new CxfContext() {
            @Override
            public Bus getBus() {
                return bus;
            }
        };
        application = (Application) new ApplicationClassLoader(classBundle).loadClass(TestApplication.class.getName())
                .getConstructor(Map.class).newInstance(Map.of("applicationPath", "/test", CxfServerManager.CONTEXT_KEY, context));
    }

    @After
    public void tearDown() {
        manager.shutdown();
        bus.shutdown(true);
    }

    @Test
    public void usesBundleThatRegisteredTheApplication() {
        manager.startApplication(ID, application, registeringBundle, Collections.emptyList());

        assertSame(registeringBundle, bundleOfBus());
    }

    @Test
    public void usesBundleOfApplicationClassWhenServiceIsAlreadyUnregistered() {
        manager.startApplication(ID, application, null, Collections.emptyList());

        assertSame(classBundle, bundleOfBus());
    }

    @Test
    public void keepsBundleOnRestart() {
        manager.startApplication(ID, application, registeringBundle, Collections.emptyList());

        manager.restartApplications(Collections.singleton(ID), null);

        assertSame(registeringBundle, bundleOfBus());
    }

    private Bundle bundleOfBus() {
        return ((BundleDelegatingClassLoader) bus.getExtension(ClassLoader.class)).getBundle();
    }

    private static Bundle bundle() {
        return (Bundle) Proxy.newProxyInstance(CxfServerManagerTest.class.getClassLoader(), new Class<?>[]{Bundle.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "loadClass":
                            return Class.forName((String) args[0]);
                        case "getBundleId":
                            return 1L;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                });
    }

    public static class TestApplication extends Application {
        private final Map<String, Object> properties;

        public TestApplication(final Map<String, Object> properties) {
            this.properties = properties;
        }

        @Override
        public Set<Class<?>> getClasses() {
            return Collections.singleton(TestResource.class);
        }

        @Override
        public Map<String, Object> getProperties() {
            return properties;
        }
    }

    @Path("/")
    public static class TestResource {
        @GET
        public String get() {
            return "test";
        }
    }

    /** Defines the application class again, so that FrameworkUtil finds a bundle for it. */
    private static class ApplicationClassLoader extends ClassLoader implements BundleReference {
        private final Bundle bundle;

        ApplicationClassLoader(final Bundle bundle) {
            super(CxfServerManagerTest.class.getClassLoader());
            this.bundle = bundle;
        }

        @Override
        public Bundle getBundle() {
            return bundle;
        }

        @Override
        protected Class<?> loadClass(final String name, final boolean resolve) throws ClassNotFoundException {
            if (!name.equals(TestApplication.class.getName())) {
                return super.loadClass(name, resolve);
            }
            try (InputStream in = getParent().getResourceAsStream(name.replace('.', '/') + ".class")) {
                final byte[] bytes = in.readAllBytes();
                return defineClass(name, bytes, 0, bytes.length);
            } catch (IOException ex) {
                throw new ClassNotFoundException(name, ex);
            }
        }
    }
}

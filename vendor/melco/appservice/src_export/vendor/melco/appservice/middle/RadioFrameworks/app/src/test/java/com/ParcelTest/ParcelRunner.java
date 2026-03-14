
package com.ParcelTest;

import org.junit.runners.model.InitializationError;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.internal.bytecode.InstrumentationConfiguration;

public class ParcelRunner extends RobolectricTestRunner {
    /**
     * Creates a runner to run {@code testClass}. Use the {@link Config} annotation to configure.
     *
     * @param testClass the test class to be run
     * @throws InitializationError if junit says so
     */

    public ParcelRunner(Class<?> testClass) throws InitializationError {
        super(testClass);
    }

    public InstrumentationConfiguration createClassLoaderConfig() {
        return InstrumentationConfiguration.newBuilder()
                .addInstrumentedClass(ParcelRunner.class.getName())
                .build();
    }
}

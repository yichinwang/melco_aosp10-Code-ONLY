package org.mockito.configuration;

public class MockitoConfiguration extends DefaultMockitoConfiguration {

    /**
     * Deny objenesis to cache classes.
     * Full documentation:
     * https://javadoc.io/doc/org.mockito/mockito-core/2.2.7/org/mockito/configuration/DefaultMockitoConfiguration.html
     */
    @Override
    public boolean enableClassCache() {
        return false;
    }
}

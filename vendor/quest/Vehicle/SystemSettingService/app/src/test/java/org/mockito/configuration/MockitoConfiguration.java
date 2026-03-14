package org.mockito.configuration;

import org.mockito.configuration.DefaultMockitoConfiguration;

/**
 * @brief This class for redefine the default MockitoConfiguration.
 */
public class MockitoConfiguration extends DefaultMockitoConfiguration {

    /**
     * @brief This Method to disable the class cache .
     */
    @Override
    public boolean enableClassCache() {
        return false;
    }
}

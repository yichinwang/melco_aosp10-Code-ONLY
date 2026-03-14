/**
 * @file       MockitoConfiguration.java
 * @brief      This file contains implementation for redefing the default MockitoConfiguration.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sumesh S.S
 */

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

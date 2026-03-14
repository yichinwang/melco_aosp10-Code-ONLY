/**
 * @file       IpcManagerServiceTest.java
 * @brief      Test class for IpcManagerService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @biref Junit test class for the IpcManagerService.
 */
@RunWith(PowerMockRunner.class)
public class IpcManagerServiceTest {

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to check IpcManagerService instantiation.
     */
    @Test
    public void testOnCreate() throws Exception {
        IpcManagerService result
                = PowerMockito.mock(IpcManagerService.class, Mockito.CALLS_REAL_METHODS);
        Assert.assertNotNull(result);
    }



}
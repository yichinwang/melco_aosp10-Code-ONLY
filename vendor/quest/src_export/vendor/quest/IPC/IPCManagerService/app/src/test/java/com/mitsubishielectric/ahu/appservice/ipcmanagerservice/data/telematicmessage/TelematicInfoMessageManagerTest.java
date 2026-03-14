/**
 * @file       TelematicInfoMessageManagerTest.java
 * @brief      Test class for TelematicInfoMessageManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit test class for the TelematicInfoMessageManager.
 */
@RunWith(PowerMockRunner.class)
public class TelematicInfoMessageManagerTest {

    @InjectMocks
    TelematicInfoMessageManager telematicInfoMessageManager;

    @Mock
    IpcRequestData ipcRequestData;
    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to check TelematicInfoMessageManager instantiation.
     */
    @Test
    public void test_instance() throws Exception {
        TelematicInfoMessageManager result
                = PowerMockito.mock(TelematicInfoMessageManager.class, Mockito.CALLS_REAL_METHODS);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check TelematicInfoMessageManager instantiation.
     */
    @Test
    public void test_prepareAudioClusterButtonInfoCodeRequest() throws Exception {
        telematicInfoMessageManager.prepareClusterButtonInfoCode(ipcRequestData);
    }

    /**
     * @brief Method to check TelematicInfoMessageManager instantiation.
     */
    @Test
    public void test_vehicleConfigServiceBinderReceived() throws Exception {
        telematicInfoMessageManager.vehicleConfigServiceBinderReceived();
    }
}

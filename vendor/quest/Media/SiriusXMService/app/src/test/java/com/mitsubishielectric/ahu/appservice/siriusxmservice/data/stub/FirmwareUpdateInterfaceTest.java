/*
 * @file      FirmwareUpdateInterfaceTest.java
 * @brief     SiriusXM testing class file for FirmwareUpdateInterface.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.stub;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateInterface;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        FirmwareUpdateInterface.class,
        SiriusxmServiceManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class FirmwareUpdateInterfaceTest {

    /**
     * Variable to store SiriusxmServiceManager instance.
     */
    @Mock
    SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Variable to store FirmwareUpdateInterface instance.
     */
    FirmwareUpdateInterface firmwareUpdateInterface;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to test requestSiriusUpdate.
     */
    @Test
    public void testRequestSiriusUpdate() throws Exception {
        firmwareUpdateInterface = new FirmwareUpdateInterface();
        when(mSiriusxmServiceManager.requestSiriusUpdate(anyString(), any())).thenReturn(0);
        int result = firmwareUpdateInterface.requestSiriusUpdate("firmwareFilePath", null);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test unregisterListener.
     */
    @Test
    public void testUnregisterListener() throws Exception {
        firmwareUpdateInterface = new FirmwareUpdateInterface();
        when(mSiriusxmServiceManager.unregisterListener(any())).thenReturn(0);

        int result = firmwareUpdateInterface.unregisterListener(null);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test asInterface.
     */
    @Test
    public void testAsInterface() throws Exception {
        firmwareUpdateInterface = new FirmwareUpdateInterface();
        ISiriusxmFirmwareUpdateInterface result = FirmwareUpdateInterface.asInterface(null);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test asBinder.
     */
    @Test
    public void testAsBinder() throws Exception {
        firmwareUpdateInterface = new FirmwareUpdateInterface();
        IBinder result = firmwareUpdateInterface.asBinder();
        Assert.assertEquals(firmwareUpdateInterface, result);
    }

    /**
     * @brief Method to test onTransact.
     */
    @Test
    public void testOnTransact() throws Exception {
        firmwareUpdateInterface = new FirmwareUpdateInterface();
        boolean result = firmwareUpdateInterface.onTransact(0, null, null, 0);
        Assert.assertEquals(false, result);
    }
}

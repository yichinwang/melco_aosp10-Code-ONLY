/**
 * @file      MtpDeviceManagerTest.java
 * @brief     This file contains the Junit test cases for MtpDeviceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen P G
 */
package com.mitsubishielectric.ahu.appservice.mtpservice;

import com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient.MtpServiceClient;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mtpserviceinterface.MtpDeviceStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;

import java.util.ArrayList;
import java.util.List;

/** 
 * @brief Class contains the JUnit test cases for MtpDeviceManager class.
 * All the test cases for methods in the MtpDeviceManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class})
public class MtpDeviceManagerTest {

    /**
     * Variable store mock object of MtpDeviceManager
     */
    MtpDeviceManager mMtpDeviceManager;

    /**
     * Variable store mock object of IMtpServiceNotification
     */
    @Mock
    IMtpServiceNotification mIMtpServiceNotification;

    /**
     * Variable store mock object of MtpServiceClient
     */
    MtpServiceClient mMtpServiceClient;

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mMtpServiceClient = mock(MtpServiceClient.class);
        mMtpDeviceManager = new MtpDeviceManager(mIMtpServiceNotification);
        Whitebox.setInternalState(mMtpDeviceManager, "mMtpServiceClient", mMtpServiceClient);
    }

    /**
     * Method for testing getMtpDeviceStatus.
     */
    @Test
    public void test_getMtpDeviceStatus(){
        MtpDeviceStatus mtpDeviceStatus = mMtpDeviceManager.getMtpDeviceStatus(Constants.SourceType.USB1 ,"");
    }

    /**
     * Method for testing onConnected.
     */
    @Test
    public void test_onConnected(){
        mMtpDeviceManager.onConnected();
    }

    /**
     * Method for testing onDisconnected.
     */
    @Test
    public void test_onDisconnected(){
        mMtpDeviceManager.onDisconnected();
    }

    /**
     * Method for testing getConnectionStatus.
     */
    @Test
    public void test_getConnectionStatus() {
        mMtpDeviceManager.getConnectionStatus();
        //TODO: To be implemented
    }

    /**
     * Method for testing onDeviceScan.
     */
    @Test
    public void test_onDeviceScan(){
        mMtpDeviceManager.onDeviceScan();
        //TODO: To be implemented
    }

    /**
     * Method for testing deInitDeviceService.
     */
    @Test
    public void test_deInitDeviceService(){
        mMtpDeviceManager.deInitDeviceService();
        //TODO: To be implemented
    }

    /**
     * Method for testing mtpDeviceConnectionStatus.
     */
    @Test
    public void test_mtpDeviceConnectionStatus(){
        mMtpDeviceManager.mtpDeviceConnectionStatus(false);
        Assert.assertEquals(0,mMtpDeviceManager.getConnectionStatus());
    }

    /**
     * Method for testing mtpDeviceConnectionStatus.
     */
    @Test
    public void test_usbSourceChanged(){
        mMtpDeviceManager.usbSourceChanged(1,"1");
    }

    /**
     * Method for testing setUsbPortList.
     */
    @Test
    public void test_setUsbPortList(){
        List<String> usbPortList = new ArrayList<>();
        usbPortList.add("usb1");
        mMtpDeviceManager.setUsbPortList(usbPortList, 2);
    }
}
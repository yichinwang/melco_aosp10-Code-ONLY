/**
 * @file        DeviceManagerDataTest.java
 * @brief       This file is for JUNIT testcases of DeviceManagerData
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.os.Bundle;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Mockito.*;

/*
 *@brief   This class is for JUNIT test cases of  DeviceManagerData.
 */

public class DeviceManagerDataTest {

    /**
     * Instance of DeviceManagerData
     */
    @InjectMocks
    DeviceManagerData deviceManagerData;

    /**
     * Instance of DeviceManagerData
     */
    @Mock
    DeviceInformation mDeviceInformation;

    /**
     * Instance of DeviceData
     */
    DeviceData mDeviceData;

    /**
     * @brief This method will run to
     * initialise the member variables berfore running test
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

    }

    /**
     * @brief Test case for SetCallbackDatas()
     */
    @Test
    public void test_setCallbackDatas() throws Exception {
        deviceManagerData.setCallbackDatas(0, null);
    }

    /**
     * @brief Test case for SetSupportedProfiles()
     */
    @Test
    public void test_setSupportedProfiles() throws Exception {
        deviceManagerData.setSupportedProfiles("deviceId", Arrays.asList(Integer.valueOf(0)));
    }

    /**
     * @brief Test case for SetSupportedProfiles() with  supportedProfiles null
     */
    @Test
    public void test_setSupportedProfiles_SupportedProfiles_Null() throws Exception {
        deviceManagerData.setSupportedProfiles("deviceId", null);
    }

    /**
     * @brief Test case for SetDndAutoReplyStatus()
     */
    @Test
    public void test_setDndAutoReplyStatus() throws Exception {
        deviceManagerData.setDndAutoReplyStatus("deviceId", true);
    }

    /**
     * @brief Test case for SetDndAutoReplyMsgOption()
     */
    @Test
    public void test_setDndAutoReplyMsgOption() throws Exception {
        deviceManagerData.setDndAutoReplyMsgOption("deviceId", 0);
    }

    /**
     * @brief Test case for SetDndCustomAutoReplyMessage()
     */
    @Test
    public void test_setDndCustomAutoReplyMessage() throws Exception {
        deviceManagerData.setDndCustomAutoReplyMessage("deviceId", "customAutoReplyMessage");
    }

    /**
     * @brief Test case for SetDndAutoReplyOption()
     */
    @Test
    public void test_setDndAutoReplyOption() throws Exception {
        deviceManagerData.setDndAutoReplyOption("deviceId", 0);
    }

    /**
     * @brief Test case for SetProfileEnableStatus()
     */
    @Test
    public void test_setProfileEnableStatus() throws Exception {
        deviceManagerData.setProfileEnableStatus("deviceId", new HashMap<Integer, Boolean>() {{
            put(Integer.valueOf(0), Boolean.TRUE);
        }});
    }

    /**
     * @brief Test case for SetConnectionManagerDevId()
     */
    @Test
    public void test_setConnectionManagerDevId() throws Exception {
        deviceManagerData.setConnectionManagerDevId("deviceId", 0);
    }

    /**
     * @brief Test case for SetRequestProjectionWraper()
     */
    @Test
    public void test_setRequestProjectionWraper() throws Exception {
        deviceManagerData.setRequestProjectionWraper(0, 0, null);
    }

    /**
     * @brief Test case for SetUsbDeviceAttachAndDisattach()
     */
    @Test
    public void test_setUsbDeviceAttachAndDisattach() throws Exception {
        deviceManagerData.setUsbDeviceAttachAndDisattach(0, null, true, 0);
    }

    /**
     * @brief Test case for SetChangedDeviceStatus()
     */
    @Test
    public void test_setChangedDeviceStatus() throws Exception {
        deviceManagerData.setChangedDeviceStatus(0, 0, mDeviceInformation);
    }

    /**
     * @brief Test case for SetRequestCapabilitiesUpdate()
     */
    @Test
    public void test_setRequestCapabilitiesUpdate() throws Exception {
        deviceManagerData.setRequestCapabilitiesUpdate(0, null);
    }

    /**
     * @brief Test case for SetRequestCapabilitiesUpdateDone()
     */
    @Test
    public void test_setRequestCapabilitiesUpdateDone() throws Exception {
        deviceManagerData.setRequestCapabilitiesUpdateDone(0, 0);
    }

    /**
     * @brief Test case for GetSupportedProfiles()
     */
    @Test
    public void test_getSupportedProfiles() throws Exception {
        List<Integer> result = deviceManagerData.getSupportedProfiles();
    }

    /**
     * @brief Test case for getCallbackBundle()
     */
    @Test
    public void test_getCallbackBundle() throws Exception {
        Bundle result = deviceManagerData.getCallbackBundle();
    }

    /**
     * @brief Test case for getDeviceId()
     */
    @Test
    public void test_getDeviceId() throws Exception {
        String result = deviceManagerData.getDeviceId();
    }

    /**
     * @brief Test case for getProfileEnableStatus()
     */
    @Test
    public void test_getProfileEnableStatus() throws Exception {
        HashMap result = deviceManagerData.getProfileEnableStatus();
    }

    /**
     * @brief Test case for getConnectionManagerDevId()
     */
    @Test
    public void test_getConnectionManagerDevId() throws Exception {
        int result = deviceManagerData.getConnectionManagerDevId();
    }

    /**
     * @brief Test case for getProjectionOperation()
     */
    @Test
    public void test_getProjectionOperation() throws Exception {
        int result = deviceManagerData.getProjectionOperation();
    }

    /**
     * @brief Test case for getProjectionCallback()
     */
    @Test
    public void test_getProjectionCallback() throws Exception {
        IConnectionManagementServiceCallback projectionWraperCallback
                = deviceManagerData.getProjectionCallback();
    }

    /**
     * @brief Test case for getDndAutoReplyStatus()
     */
    @Test
    public void test_getDndAutoReplyStatus() throws Exception {
        boolean result = deviceManagerData.getDndAutoReplyStatus();
    }

    /**
     * @brief Test case for getDndAutoReplyMessageOption()
     */
    @Test
    public void test_getDndAutoReplyMessageOption() throws Exception {
        int result = deviceManagerData.getDndAutoReplyMessageOption();
    }

    /**
     * @brief Test case for getDndCustomAutoReplyMessage()
     */
    @Test
    public void test_getDndCustomAutoReplyMessage() throws Exception {
        String result = deviceManagerData.getDndCustomAutoReplyMessage();
    }

    /**
     * @brief Test case for getDeviceIdInt()
     */
    @Test
    public void test_getDeviceIdInt() throws Exception {
        int result = deviceManagerData.getDeviceIdInt();
    }

    /**
     * @brief Test case for getStatus()
     */
    @Test
    public void test_getStatus() throws Exception {
        int result = deviceManagerData.getStatus();
    }

    /**
     * @brief Test case for getReason()
     */
    @Test
    public void test_getReason() throws Exception {
        int result = deviceManagerData.getReason();
    }

    /**
     * @brief Test case for getUsbDevice()
     */
    @Test
    public void test_getUsbDevice() throws Exception {
        UsbDevice usbDevice = deviceManagerData.getUsbDevice();
    }

    /**
     * @brief Test case for getRoleType()
     */
    @Test
    public void test_getRoleType() throws Exception {
        boolean result = deviceManagerData.getRoleType();
    }

    /**
     * @brief Test case for getPortNumber()
     */
    @Test
    public void test_getPortNumber() throws Exception {
        int result = deviceManagerData.getPortNumber();
    }

    /**
     * @brief Test case for getDndAutoReplyOption
     */
    @Test
    public void test_getDndAutoReplyOption() throws Exception {
        int result = deviceManagerData.getDndAutoReplyOption();
    }

    /**
     * @brief Test case for getCallbackNotificationType
     */
    @Test
    public void test_getCallbackNotificationType() throws Exception {
        int result = deviceManagerData.getCallbackNotificationType();
    }

    /**
     * @brief Test case for EnableStatus
     */
    @Test
    public void test_isEnableStatus() throws Exception {

        deviceManagerData.isEnableStatus();

    }

    /**
     * @brief Test case for isFromSettings
     */
    @Test
    public void test_isFromSettings() throws Exception {
        deviceManagerData.isFromSettings();
    }

    /**
     * @brief Test case for isManualChange
     */
    @Test
    public void test_isManualChange() throws Exception {
        deviceManagerData.isManualChange();
    }

    /**
     * @brief Test case for getConnectionStatus
     */
    @Test
    public void test_getConnectionStatus() throws Exception {
        deviceManagerData.getConnectionStatus();
    }

    /**
     * @brief Test case for getDeviceData
     */
    @Test
    public void test_getDeviceData() throws Exception {
        deviceManagerData.getDeviceData();
    }

    /**
     * @brief Test case for getDeviceIdToDisconnect
     */
    @Test
    public void test_getDeviceIdToDisconnect() throws Exception {
        deviceManagerData.getDeviceIdToDisconnect();
    }

    /**
     * @brief Test case for setActivePhone
     */
    @Test
    public void test_setActivePhone() throws Exception {
        deviceManagerData.setActivePhone("deviceid");
    }

    /**
     * @brief Test case for getMultiPhoneSupport
     */
    @Test
    public void test_getMultiPhoneSupport() throws Exception {
        deviceManagerData.getMultiPhoneSupport();

    }
    /**
     * @brief Test case forset MultiPhoneSupport
     */
    @Test
    public void test_setMultiPhoneSupport() throws Exception {
        deviceManagerData.setMultiPhoneSupport(true);
    }

    /**
     * @brief Test case for setComMode
     */
    @Test
    public void test_setComMode() throws Exception {
        deviceManagerData.setComMode("deviceid", true);
    }

    /**
     * @brief Test case for setDeviceConnectionState
     */
    @Test
    public void test_setDeviceConnectionState() throws Exception {
        deviceManagerData.setDeviceConnectionState("deviceid", true);

    }

    /**
     * @brief Test case for getStartId
     */
    @Test
    public void test_getStartId() throws Exception {
        deviceManagerData.getStartId();

    }

    /**
     * @brief Test case for getStartCommandFlag
     */
    @Test
    public void test_getStartCommandFlag() throws Exception {
        deviceManagerData.getStartCommandFlag();

    }

    /**
     * @brief Test case for getFavoriteIndex
     */
    @Test
    public void test_getFavoriteIndex() throws Exception {
        deviceManagerData.getFavoriteIndex();

    }

    /**
     * @brief Test case for getFunctionState
     */
    @Test
    public void test_getFunctionState() throws Exception {
        deviceManagerData.getFunctionState();

    }

    /**
     * @brief Test case for getProfileType
     */
    @Test
    public void test_getProfileType() throws Exception {
        deviceManagerData.getProfileType();

    }

    /**
     * @brief Test case for setStartCommandValues
     */
    @Test
    public void test_setStartCommandValues() throws Exception {
        Intent intent = mock(Intent.class);
        deviceManagerData.setStartCommandValues(intent, 2, 2);

    }

    /**
     * @brief Test case for setCustomAutoReplyMessage
     */
    @Test
    public void test_setCustomAutoReplyMessage() throws Exception {
        deviceManagerData.setCustomAutoReplyMessage(mDeviceData);

    }

    /**
     * @brief Test case for getDeviceIdToConnect
     */
    @Test
    public void test_getDeviceIdToConnect() throws Exception {
        deviceManagerData.getDeviceIdToConnect();

    }

    /**
     * @brief Test case for getComStatus
     */
    @Test
    public void test_getComStatus() throws Exception {
        deviceManagerData.getComStatus();
    }

    /**
     * @brief Test case for setDeviceFavorite
     */
    @Test
    public void test_setDeviceFavorite() throws Exception {
        deviceManagerData.setDeviceFavorite("deviceid",2);
    }


    /**
     * @brief Test case for getComEntry method
     */
    @Test
    public void test_getComEntry() {
        deviceManagerData.getComEntry();
    }

    /**
     * @brief Test case for getIntent method
     */
    @Test
    public void test_getIntent() {
        deviceManagerData.getIntent();
    }

    /**
     * @brief Test case for getDeviceInfo method
     */
    @Test
    public void test_getDeviceInfo() {
        deviceManagerData.getDeviceInfo();
    }
}


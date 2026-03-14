/**
 * @file      PhoneDataTest.java
 * @brief     Test class for PhoneData
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;

/**
 * @brief This class is a test class used for PhoneData.
 */
@RunWith(PowerMockRunner.class)
@Config(manifest = Config.NONE)
public class PhoneDataTest {

    /**
     * Instance of phoneData
     */
    @InjectMocks
    private PhoneData phoneData = new PhoneData();

    @Mock
    Context mContext;

    /**
     * Connected device id.
     */
    private String mDeviceId = "";

    /**
     * Connected device data details
     */
    private DeviceData mDeviceData;

    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method used for test SetPairingDetails
     */
    @Test
    public void testSetPairingDetails() throws Exception {
        phoneData.setPairingDetails(0, new DeviceData(null, null, Arrays.<String>asList("String")));
    }
    /**
     * @brief Method used for test SetPairingRequestDetails
     */
    @Test
    public void testSetPairingRequestDetails() throws Exception {
        phoneData.setPairingRequestDetails(0, new DeviceData(null, null, Arrays.<String>asList
                ("String")));
    }
    /**
     * @brief Method used for test SetCallAudioTransferDetails
     */
    @Test
    public void testSetCallAudioTransferDetails() throws Exception {
        phoneData.setCallAudioTransferDetails("deviceId", 0);
    }
    /**
     * @brief Method used for
     */
    @Test
    public void testSetCallDurationDetails() throws Exception {
        phoneData.setCallDurationDetails(0, 0L);
    }
    /**
     * @brief Method used for test SetContactsListDetails
     */
    @Test
    public void testSetContactsListDetails() throws Exception {
        phoneData.setContactsListDetails("deviceId", 0);
    }
    /**
     * @brief Method used for test SetRecentsListDetails
     */
    @Test
    public void testSetRecentsListDetails() throws Exception {
        phoneData.setRecentsListDetails("deviceId", 0);
    }
    /**
     * @brief Method used for test SetProfileStatus
     */
    @Test
    public void testSetProfileStatus() throws Exception {
        phoneData.setProfileStatus("deviceId", 0, 0);
    }
    /**
     * @brief Method used for test SetSearchDetails
     */
    @Test
    public void testSetSearchDetails() throws Exception {
        phoneData.setSearchDetails("deviceId", "searchText", 0, 0);
    }
    /**
     * @brief Method used for test setPhoneBroadcastReceiverData
     */
    @Test
    public void testSetPhoneBroadcastReceiverData() throws Exception {
        Intent intent = new Intent();
        phoneData.setPhoneBroadcastReceiverData(mContext,intent);
    }

    /**
     * @brief Method used for test getDownloadState
     */
    @Test
    public void testGetDownloadState() throws Exception {
        int result = phoneData.getDownloadState();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getContextPhoneBroadcastReceiver
     */
    @Test
    public void getContextPhoneBroadcastReceiver() throws Exception {
        phoneData.getContextPhoneBroadcastReceiver();
    }

    /**
     * @brief Method used for test getIntentPhoneBroadcastReceiver
     */
    @Test
    public void testgetIntentPhoneBroadcastReceiver() throws Exception {
        phoneData.getIntentPhoneBroadcastReceiver();
    }

    /**
     * @brief Method used for test SetDownloadState
     */
    @Test
    public void testSetDownloadState() throws Exception {
        phoneData.setDownloadState("deviceId", 0);
    }

    /**
     * @brief Method used for test getDeviceData
     */
    @Test
    public void testGetDeviceData() throws Exception {
        DeviceData mdevicedata = phoneData.getDeviceData();
        assertEquals(null, mdevicedata);
    }
    /**
     * @brief Method used for test getDeviceConnectionStatus
     */
    @Test
    public void testGetDeviceConnectionStatus() throws Exception {
        int result = phoneData.getDeviceConnectionStatus();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getPairRequestCode
     */
    @Test
    public void testGetPairRequestCode() throws Exception {
        int result = phoneData.getPairRequestCode();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getAudioState
     */
    @Test
    public void testGetAudioState() throws Exception {
        int result = phoneData.getAudioState();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getCallId
     */
    @Test
    public void testGetCallId() throws Exception {
        int result = phoneData.getCallId();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getCallDuration
     */
    @Test
    public void testGetCallDuration() throws Exception {
        long result = phoneData.getCallDuration();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getSearchText
     */
    @Test
    public void testGetSearchText() throws Exception {
        String result = phoneData.getSearchText();
        assertEquals(null, result);

    }

    /**
     * @brief Method used for test getSearchResultCount
     */
    @Test
    public void testGetSearchResultCount() throws Exception {
        int result = phoneData.getSearchResultCount();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getSearchType
     */
    @Test
    public void testGetSearchType() throws Exception {
        int result = phoneData.getSearchType();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getLeastUsedDevice
     */
    @Test
    public void testGetLeastUsedDevice() throws Exception {

        boolean result = phoneData.getLeastUsedDevice();
        assertEquals(false, result);
    }

    /**
     * @brief Method used for test getDeviceId
     */
    @Test
    public void testGetDeviceId() throws Exception {
        String result = phoneData.getDeviceId();
        assertEquals("", result);
    }

    /**
     * @brief Method used for test getGlobalDndStatus
     */
    @Test
    public void testGetGlobalDndStatus() throws Exception {
        Boolean result = phoneData.getGlobalDndStatus();
        assertEquals(false, result);
    }

    /**
     * @brief Method used for test getMultiPhoneStatus
     */
    @Test
    public void testGetMultiPhoneStatus() throws Exception {
        Boolean result = phoneData.getMultiPhoneStatus();
        assertEquals(false, result);
    }

    /**
     * @brief Method used for test getProfileStatus
     */
    @Test
    public void testGetProfileStatus() throws Exception {
        int result = phoneData.getProfileStatus();
        assertEquals(-1, result);
    }

    /**
     * @brief Method used for test getProfileType
     */
    @Test
    public void testGetProfileType() throws Exception {
        int result = phoneData.getProfileType();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getContactsListSize
     */
    @Test
    public void testGetContactsListSize() throws Exception {
        int result = phoneData.getContactsListSize();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test getRecentsListSize
     */
    @Test
    public void testGetRecentsListSize() throws Exception {
        int result = phoneData.getRecentsListSize();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for test setGlobalDndStatus
     */
    @Test
    public void testSetGlobalDndStatus() throws Exception {
        phoneData.setGlobalDndStatus(false);
    }

    /**
     * @brief Method used for test setMultiPhoneSupportStatus
     */
    @Test
    public void testSetMultiPhoneSupportStatus() throws Exception {
        phoneData.setMultiPhoneSupportStatus(false);
    }

    /**
     * @brief Method used for test setDeletedDeviceDetails
     */
    @Test
    public void testSetDeletedDeviceDetails() throws Exception {
        phoneData.setDeletedDeviceDetails("deviceId", false, mDeviceData);
    }
}






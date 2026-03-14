/**
 * @file PhoneHandlerDataTest.java
 * @brief Test class for PhoneHandlerData
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Sumesh S S
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.net.Uri;
import android.os.Bundle;
import android.telecom.Call;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * @brief This class includes JUNIT testcase for PhoneHandlerData
 *         and all its related methods
 */
public class PhoneHandlerDataTest {
    /**
     * instance of Uri
     */
    @Mock
    Uri mPhoneUri;
    /**
     * instance of PhoneHandlerData
     */
    @InjectMocks
    PhoneHandlerData phoneHandlerData;

    /**
     * @brief Method that run before @Test method
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Testcase that test setDialHandleBundleExtras method
     */
    @Test
    public void test_setDialHandleBundleExtras() throws Exception {
        phoneHandlerData.setDialHandleBundleExtras(null, null);
    }

    /**
     * @brief Testcase that test setAcceptIncomingCall method
     */
    @Test
    public void test_setAcceptIncomingCall() throws Exception {
        phoneHandlerData.setAcceptIncomingCall(null, 0);
    }

    /**
     * @brief Testcase that test setConferenceCall method
     */
    @Test
    public void test_setConferenceCall() throws Exception {
        phoneHandlerData.setConferenceCall(null, null);
    }

    /**
     * @brief Testcase that test setCallbackDatas method
     */
    @Test
    public void test_setCallbackDatas() throws Exception {
        phoneHandlerData.setCallbackDatas(0, null);
    }

    /**
     * @brief Testcase that test setEmergencyNumbersData method
     */
    @Test
    public void test_setEmergencyNumbersData() throws Exception {
        phoneHandlerData.setEmergencyNumbersData(0, "changeNumber");
    }

    /**
     * @brief Testcase that test setRequestSearchData method
     */
    @Test
    public void test_setRequestSearchData() throws Exception {
        phoneHandlerData.setRequestSearchData("deviceId", "searchText", 0);
    }

    /**
     * @brief Testcase that test setUserConnectedDevicesData method
     */
    @Test
    public void test_setUserConnectedDevicesData() throws Exception {
        phoneHandlerData.setUserConnectedDevicesData("deviceId", true);
    }

    /**
     * @brief Testcase that test setStartStopInterrupt method.
     */
    @Test
    public void test_setStartStopInterrupt() throws Exception {
        PhoneAudioManager.InterruptCallback interruptCallback = mock(PhoneAudioManager.InterruptCallback.class);
        phoneHandlerData.setStartStopInterrupt(1, interruptCallback);
    }

    /**
     * @brief Testcase that test getSourceId method.
     */
    @Test
    public void test_getSourceId() throws Exception {
        PhoneAudioManager.InterruptCallback interruptCallback = mock(PhoneAudioManager.InterruptCallback.class);
        phoneHandlerData.setStartStopInterrupt(1, interruptCallback);
        Assert.assertEquals(1, phoneHandlerData.getSourceId());
    }

    /**
     * @brief Testcase that test getInterruptCallback method.
     */
    @Test
    public void test_getInterruptCallback() throws Exception {
        PhoneAudioManager.InterruptCallback interruptCallback = mock(PhoneAudioManager.InterruptCallback.class);
        phoneHandlerData.setStartStopInterrupt(1, interruptCallback);
        Assert.assertEquals(interruptCallback, phoneHandlerData.getInterruptCallback());
    }

    /**
     * @brief Testcase that test getPhoneUri method.
     */
    @Test
    public void test_getPhoneUri() throws Exception {
        Uri uri = mock(Uri.class);
        Bundle bundle = mock(Bundle.class);
        phoneHandlerData.setDialHandleBundleExtras(uri, bundle);
        Assert.assertEquals(uri, phoneHandlerData.getPhoneUri());
    }

    /**
     * @brief Testcase that test getDialExtras method.
     */
    @Test
    public void test_getDialExtras() throws Exception {
        Uri uri = mock(Uri.class);
        Bundle bundle = mock(Bundle.class);
        phoneHandlerData.setDialHandleBundleExtras(uri, bundle);
        Assert.assertEquals(bundle, phoneHandlerData.getDialExtras());
    }

    /**
     * @brief Testcase that test getIncomingCall method.
     */
    @Test
    public void test_getIncomingCall() throws Exception {
        Call call = mock(Call.class);
        phoneHandlerData.setAcceptIncomingCall(call, 1);
        Assert.assertEquals(call, phoneHandlerData.getIncomingCall());
    }

    /**
     * @brief Testcase that test getAcceptVideoState method.
     */
    @Test
    public void test_getAcceptVideoState() throws Exception {
        Call call = mock(Call.class);
        phoneHandlerData.setAcceptIncomingCall(call, 1);
        Assert.assertEquals(1, phoneHandlerData.getAcceptVideoState());
    }

    /**
     * @brief Testcase that test getParentCall method.
     */
    @Test
    public void test_getParentCall() throws Exception {
        Call parentCall = mock(Call.class);
        Call childCall = mock(Call.class);
        phoneHandlerData.setConferenceCall(parentCall, childCall);
        Assert.assertEquals(parentCall, phoneHandlerData.getParentCall());
    }

    /**
     * @brief Testcase that test getChildCall method.
     */
    @Test
    public void test_getChildCall() throws Exception {
        Call parentCall = mock(Call.class);
        Call childCall = mock(Call.class);
        phoneHandlerData.setConferenceCall(parentCall, childCall);
        Assert.assertEquals(childCall, phoneHandlerData.getChildCall());
    }

    /**
     * @brief Testcase that test getNotificationType method.
     */
    @Test
    public void test_getNotificationType() throws Exception {
        Bundle bundle = mock(Bundle.class);
        phoneHandlerData.setCallbackDatas(0, bundle);
        Assert.assertEquals(0, phoneHandlerData.getNotificationType());
    }

    /**
     * @brief Testcase that test getNotificationBundle method.
     */
    @Test
    public void test_getNotificationBundle() throws Exception {
        Bundle bundle = mock(Bundle.class);
        phoneHandlerData.setCallbackDatas(0, bundle);
        Assert.assertEquals(bundle, phoneHandlerData.getNotificationBundle());
    }

    /**
     * @brief Testcase that test getEmergencyType method.
     */
    @Test
    public void test_getEmergencyType() throws Exception {
        phoneHandlerData.setEmergencyNumbersData(0, "changeNumber");
        Assert.assertEquals(0, phoneHandlerData.getEmergencyType());
    }

    /**
     * @brief Testcase that test getEmergencyType method.
     */
    @Test
    public void test_getNewEmergencyNumber() throws Exception {
        phoneHandlerData.setEmergencyNumbersData(0, "changeNumber");
        Assert.assertEquals("changeNumber", phoneHandlerData.getNewEmergencyNumber());
    }

    /**
     * @brief Testcase that test getSearchText method.
     */
    @Test
    public void test_getSearchText() throws Exception {
        phoneHandlerData.setRequestSearchData("deviceId", "searchText", 0);
        Assert.assertEquals("searchText", phoneHandlerData.getSearchText());
    }

    /**
     * @brief Testcase that test getSearchType method.
     */
    @Test
    public void test_getSearchType() throws Exception {
        phoneHandlerData.setRequestSearchData("deviceId", "searchText", 0);
        Assert.assertEquals(0, phoneHandlerData.getSearchType());
    }

    /**
     * @brief Testcase that test getConnectedDevicesStatus method.
     */
    @Test
    public void test_getConnectedDevicesStatus() throws Exception {
        phoneHandlerData.setUserConnectedDevicesData("deviceId", true);
        Assert.assertTrue(phoneHandlerData.getConnectedDevicesStatus());
    }

    /**
     * @brief Testcase that test getDeviceId method.
     */
    @Test
    public void test_getDeviceId() throws Exception {
        phoneHandlerData.setUserConnectedDevicesData("deviceId", true);
        Assert.assertEquals("deviceId", phoneHandlerData.getDeviceId());
    }

}
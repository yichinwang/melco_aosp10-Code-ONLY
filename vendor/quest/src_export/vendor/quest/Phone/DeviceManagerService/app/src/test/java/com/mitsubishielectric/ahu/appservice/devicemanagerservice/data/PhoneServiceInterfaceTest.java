/**
 * @file        PhoneServiceInterfaceTest.java
 * @brief       This file is for JUNIT test cases of PhoneServiceInterface
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.content.Context;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/*
 *@brief   This class is for JUNIT test cases of PhoneServiceInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneServiceEventHandler.class, PhoneServiceEventListener.class})
public class PhoneServiceInterfaceTest {

    /**
     *  Instance of IPhoneService
     */
    @Mock
    IPhoneService mPhoneService;

    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;

    /**
     *  Instance of PhoneServiceInterface
     */
    @Mock
    PhoneServiceInterface phoneServiceInterface;

    /**
     *  Instance of Context
     */
    @Mock
    Context mContext;

    /**
     *  Instance of CallWaitListener
     */
    @Mock
    CallWaitListener callWaitListener;

    /**
     *  Instance of ConnectionPolicyManager
     */
    @Mock
    ConnectionPolicyManager mConnectionPolicyManager;

    /**
     *  Instance of PhoneCallbackManagerModel
     */
    @Mock
    PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * @brief This method will run to
     *         initialise the member variables berfore running test
     */
    @Before
    public void setUp() throws NoSuchFieldException {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(PhoneServiceEventHandler.class));
        suppress(constructor(PhoneServiceEventListener.class));
        phoneServiceInterface = new PhoneServiceInterface(mContext,mConnectionPolicyManager);
        Field filed = phoneServiceInterface.getClass().getDeclaredField("mPhoneServiceConnection");
    }

    /**
     * @brief Test case for RegisterCallWaitListener()
     */
    @Test
    public void test_registerCallWaitListener() throws Exception {
        phoneServiceInterface.registerCallWaitListener(callWaitListener);
    }

    /**
     * @brief Test case for GetCurrentCallList()
     */
    @Test
    public void test_getCurrentCallList() throws Exception {
        Field field = phoneServiceInterface.getClass()
                .getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(phoneServiceInterface,mPhoneService);
        when(mPhoneService.getCurrentCalls()).thenReturn(Arrays.<CallData>asList(new CallData(0, "callNumber", 0, "deviceId", "telecomCallId", true, true, true, true)));
        List<CallData> result = phoneServiceInterface.getCurrentCallList();
    }

    /**
     * @brief Test case for GetMarketType()
     */
    @Test
    public void test_getMarketType() throws Exception {
        when(mPhoneService.getMarketArea()).thenReturn(0);
        Field field = phoneServiceInterface.getClass()
                .getDeclaredField("mPhoneService");
        field.setAccessible(true);
        field.set(phoneServiceInterface,mPhoneService);
        int result = phoneServiceInterface.getMarketType();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case for notifyUserInitiatedConnectionStatus
     */
    @Test
    public void test_notifyUserInitiatedConnectionStatus() throws Exception {
        int status = DeviceConstants.SUCCESS;
        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("45788");
        phoneServiceInterface.notifyUserInitiatedConnectionStatus(mDeviceData, status);
    }

    /**
     * @brief Test case for AddListener()
     */
    @Test
    public void test_addListener() throws Exception {
        phoneServiceInterface.addListener();
    }

    /**
     * @brief Test case for RemoveListener()
     */
    @Test
    public void test_removeListener() throws Exception {
        phoneServiceInterface.removeListener();
    }

    /**
     * @brief Test case for OnDestroy()
     */
    @Test
    public void test_onDestroy() throws Exception {
        phoneServiceInterface.onDestroy();
    }

    /**
     * @brief Test case for CallStatusChanged()
     */
    @Test
    public void test_callStatusChanged() throws Exception {
        CallData callData =  new CallData();
        callData.setCallId(24);
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(0,callData);
        phoneServiceInterface.callStatusChanged(callDataList);
    }

    /**
     * @brief Test case for notifyCallDetailsChanged()
     */
    @Test
    public void test_notifyCallDetailsChanged() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Field field = phoneServiceInterface.getClass()
                .getDeclaredField("mCallWaitListener");
        field.setAccessible(true);
        field.set(phoneServiceInterface,callWaitListener);
        phoneServiceInterface.notifyCallDetailsChanged(callDataList);
    }

    /**
     * @brief Test case for notifyCallDetailsChanged() with ConnectionPolicyManager not null
     */
    @Test
    public void test_notifyCallDetailsChanged_connectionPolicyManagerNotNull() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        Field field = phoneServiceInterface.getClass()
                .getDeclaredField("mConnectionPolicyManager");
        field.setAccessible(true);
        field.set(phoneServiceInterface,mConnectionPolicyManager);
        phoneServiceInterface.notifyCallDetailsChanged(callDataList);
    }

    /**
     * @brief Test case for bindService()
     */
    @Test
    public void test_bindService() {
        phoneServiceInterface.bindService();
    }

    /**
     * @brief Test case for unRegisterCallWaitListener()
     */
    @Test
    public void test_unRegisterCallWaitListener() throws Exception {
        phoneServiceInterface.unRegisterCallWaitListener();
    }
}


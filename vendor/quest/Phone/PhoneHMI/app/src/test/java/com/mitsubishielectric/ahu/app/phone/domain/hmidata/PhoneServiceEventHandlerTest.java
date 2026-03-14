/**
 * @file      PhoneServiceEventHandlerTest.java
 * @brief     Test class for PhoneServiceEventHandlerTest class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.os.Message;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Mockito.*;
/*
 *@brief   This class is for JUNIT testcases of  PhoneServiceEventHandler.
 */
@RunWith(RobolectricTestRunner.class)
public class PhoneServiceEventHandlerTest {

    /**
     * Instance of PhoneServiceEventHandler class.
     */
    @InjectMocks
    PhoneServiceEventHandler phoneServiceEventHandler;

    /**
     * Instance of PhoneCallbackManagerModel
     */
    @Mock
    PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test function used to test HandleMessage
     */
    @Test
    public void testHandleMessage() throws Exception {
        phoneServiceEventHandler = new PhoneServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = 4;
        phoneServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief Test function used to test HandleMessage with paramter as default
     */
    @Test
    public void testHandleMessageDefault() throws Exception {
        phoneServiceEventHandler = new PhoneServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = -1;
        phoneServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief Test case for HandleMessage with parameter NULL
     */
    @Test
    public void testHandleMessageNull() throws Exception {
        phoneServiceEventHandler = new PhoneServiceEventHandler(null);
        Message msg = new Message();
        msg.what = 4;
        phoneServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief Test function used to test handleMessage with type service rebind complete
     */
    @Test
    public void testHandleMessageTypeServiceRebindComplete() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        phoneServiceEventHandler = new PhoneServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_SERVICE_REBIND_COMPLETE;
        phoneServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief Test function used to test handleMessage with type service rebind complete and context as null
     */
    @Test
    public void testHandleMessageTypeServiceRebindCompleteNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        phoneServiceEventHandler = new PhoneServiceEventHandler(null);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_SERVICE_REBIND_COMPLETE;
        phoneServiceEventHandler.handleMessage(null);

    }

    /**
     * @brief Test case for HandleMessage CallStatusAppRestart with parameter NULL
     */
    @Test
    public void test_handleMessageCallStatusAppRestart() throws Exception {
        phoneServiceEventHandler = new PhoneServiceEventHandler(null);
        Message msg = new Message();
        msg.what = 54;
        phoneServiceEventHandler.handleMessage(null);
    }

    /**
     * @brief Test function used to test handleMessage with type service rebind complete
     */
    @Test
    public void test_handleMessageTypeCallStatusAppRestart() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        phoneServiceEventHandler = new PhoneServiceEventHandler(mPhoneCallbackManagerModel);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_CALL_STATUS_APP_RESTART;
        phoneServiceEventHandler.handleMessage(msg);
    }

    /**
     * @brief Test function used to test handleMessage with type service rebind complete and context as null
     */
    @Test
    public void test_handleMessageTypeCallStatusAppRestartNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        phoneServiceEventHandler = new PhoneServiceEventHandler(null);
        Message msg = new Message();
        msg.what = PhoneHmiConstants.TYPE_CALL_STATUS_APP_RESTART;
        phoneServiceEventHandler.handleMessage(null);

    }

    /**
     * @brief Test function used to test UpdateDataOnCallStatusChange when call data list is null
     */
    @Test
    public void testUpdateDataOnCallStatusChangeNull() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap hashMap = new HashMap();
        Method method = phoneServiceEventHandler.getClass().getDeclaredMethod(
                "updateDataOnCallStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(phoneServiceEventHandler, hashMap);
    }

    /**
     * @brief Test function used to test UpdateDataOnCallStatusChange
     */
    @Test
    public void testUpdateDataOnCallStatusChange() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallId(0);
        callData.setCallNumber("1232354654");
        callDataList.add(callData);
        hashMap.put(PhoneHmiConstants.KEY_CALL_STATUS_DATA, callDataList);
        Method method = phoneServiceEventHandler.getClass().getDeclaredMethod(
                "updateDataOnCallStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(phoneServiceEventHandler, hashMap);
    }

    /**
     * @brief Test function used to test resetEndCallTimerOnCallStatusChange when call data list is null
     */
    @Test
    public void test_resetEndCallTimerOnCallStatusChangeNull() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap hashMap = new HashMap();
        Method method = phoneServiceEventHandler.getClass().getDeclaredMethod(
                "resetEndCallTimerOnCallStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(phoneServiceEventHandler, hashMap);
    }

    /**
     * @brief Test function used to test resetEndCallTimerOnCallStatusChange
     */
    @Test
    public void test_resetEndCallTimerOnCallStatusChange() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallId(0);
        callData.setCallNumber("1232354654");
        callDataList.add(callData);
        hashMap.put(PhoneHmiConstants.KEY_CALL_STATUS_DATA, callDataList);
        Method method = phoneServiceEventHandler.getClass().getDeclaredMethod(
                "resetEndCallTimerOnCallStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(phoneServiceEventHandler, hashMap);
    }

    /**
     * @brief Test function used to test startTimerOnCallListEmpty when call data list is null
     */
    @Test
    public void test_startTimerOnCallListEmptyNull() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap hashMap = new HashMap();
        Method method = phoneServiceEventHandler.getClass().getDeclaredMethod(
                "startTimerOnCallListEmpty", HashMap.class);
        method.setAccessible(true);
        method.invoke(phoneServiceEventHandler, hashMap);
    }

    /**
     * @brief Test function used to test startTimerOnCallListEmpty
     */
    @Test
    public void test_startTimerOnCallListEmpty() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallId(0);
        callData.setCallNumber("1232354654");
        callDataList.add(callData);
        hashMap.put(PhoneHmiConstants.KEY_CALL_STATUS_DATA, callDataList);
        Method method = phoneServiceEventHandler.getClass().getDeclaredMethod(
                "startTimerOnCallListEmpty", HashMap.class);
        method.setAccessible(true);
        method.invoke(phoneServiceEventHandler, hashMap);
    }


    /**
     * @brief Test function used to test resetEndCallTimerOnCallStatusChange on else case
     */

    @Test
    public void test_resetEndCallTimerOnCallStatusChangeElse() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallId(0);
        callData.setCallNumber("1232354654");
        hashMap.put(PhoneHmiConstants.KEY_CALL_STATUS_DATA, callDataList);
        Method method = phoneServiceEventHandler.getClass().getDeclaredMethod(
                "resetEndCallTimerOnCallStatusChange", HashMap.class);
        method.setAccessible(true);
        method.invoke(phoneServiceEventHandler, hashMap);

    }

    /**
     * @brief Test function used to test startTimerOnCallListEmpty else case
     */
    @Test
    public void test_startTimerOnCallListEmptyElse() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        HashMap<String, List<CallData>> hashMap = new HashMap<>();
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallId(0);
        callData.setCallNumber("1232354654");
        hashMap.put(PhoneHmiConstants.KEY_CALL_STATUS_DATA, callDataList);
        Method method = phoneServiceEventHandler.getClass().getDeclaredMethod(
                "startTimerOnCallListEmpty", HashMap.class);
        method.setAccessible(true);
        method.invoke(phoneServiceEventHandler, hashMap);
    }

}
/*
 * @file      PhoneManagerTest.java
 * @brief     SiriusXM testing class file for PhoneManagerTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief SiriusXM testing class file for PhoneManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PhoneManager.class, SiriusxmServiceManager
        .class, SiriusxmFactoryResetManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class PhoneManagerTest {

    /**
     * Member variable to keep class context.
     */
    @Mock
    Context mContext;

    /**
     * Member variable to keep instance of SiriusxmServiceManager class.
     */
    @Mock
    SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable to keep instance of IPhoneService class.
     */
    @Mock
    IPhoneService mPhoneService;

    /**
     * Member variable to keep instance of IBinder class.
     */
    @Mock
    private IBinder mIBinder;

    /**
     * Member variable to keep instance of ComponentName class.
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * Member variable to keep instance of PhoneManager.IPhoneServiceListener class.
     */
    @Mock
    PhoneManager.IPhoneServiceListener mPhoneServiceListener;

    /**
     * Member variable to keep instance of SiriusxmNotifications class.
     */
    @Mock
    SiriusxmNotifications mSiriusxmNotifications;

    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    private SiriusxmNotifications mSourceNotifications;

    /**
     * Member variable to keep instance of PhoneManager.IPhoneServiceListener class.
     */
    @Mock
    private PhoneManager.IPhoneServiceListener mPhoneListener;

    /**
     * Member variable to keep instance of PhoneManager class.
     */
    PhoneManager phoneManager;

    /**
     * Member variable to keep instance of ServiceConnection class.
     */
    @Mock
    private ServiceConnection mImsConnection;

    /**
     * @brief Method which initializes mocks.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmFactoryResetManager.class);
        SiriusxmFactoryResetManager siriusxmFactoryResetManager = mock
                (SiriusxmFactoryResetManager.class);
        when(SiriusxmFactoryResetManager.getInstance()).thenReturn(siriusxmFactoryResetManager);
        phoneManager = new PhoneManager(mContext, mSiriusxmNotifications);

    }

    /**
     * @brief Private method to create Object for  InnerClass of Phone Manager.
     * @param innerClassName : Inner class name.
     * @return : Object of inner class.
     * @throws Exception : Exception thrown.
     */
    private Object createInnerClassobject(String innerClassName) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone" +
                ".PhoneManager$" + innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(phoneManager);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method
     */
    @Test
    public void notifyProfileStatusChanged() throws Exception {
        Object saveCallLogDataTask=createInnerClassobject("PhoneServiceConnection");
        Method privateMethod = null;
        ComponentName name = mock(ComponentName.class);
        IBinder service = mock(IBinder.class);
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("onServiceConnected"
                , ComponentName.class, IBinder.class);
        privateMethod.setAccessible(true);
        TestUtils.setFieldValue("mPhoneService", phoneManager, mPhoneService);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method
     */
    @Test
    public void IPhoneServicelistener() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        CallData callData = new CallData();
        callData.setCallStatus(CallData.CALL_STATE_TERMINATED);
        List<CallData> datalist= new ArrayList<>();
        datalist.add(callData);
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyCallStatusChanged"
                , List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,datalist);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method
     */
    @Test
    public void IPhoneServicelistener_callInactive() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        CallData callData = new CallData();
        callData.setCallStatus(CallData.CALL_STATE_DIALING);
        List<CallData> datalist= new ArrayList<>();
        datalist.add(callData);
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyCallStatusChanged"
                , List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,datalist);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method
     */
    @Test
    public void IPhoneServicelistener_notifyCallDuration() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;

        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyCallDurationChanged"
                , int.class, long.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,1,2);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyMuteStatusChanged method
     */
    @Test
    public void IPhoneServicelistener_notifyMuteStatusChanged() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyMuteStatusChanged");
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyMicMuteStatusChanged method
     */
    @Test
    public void IPhoneServicelistener_notifyMicMuteStatusChanged() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyMicMuteStatusChanged", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask, 1);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyContactsListSizeChanged method
     */
    @Test
    public void IPhoneServicelistener_notifyContactsListSizeChanged() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyContactsListSizeChanged",
                String.class,int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask, "s", 2);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyRecentsListSizeChanged method
     */
    @Test
    public void IPhoneServicelistener_notifyRecentsListSizeChanged() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyRecentsListSizeChanged",
                String.class,int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask, "s", 2);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyRecentsListSizeChanged method
     */
    @Test
    public void IPhoneServicelistener_notifyVoiceRecognitionStatusChange() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyVoiceRecognitionStatusChange",
                int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask, 2);
    }


    /**
     * @brief Testcase for test IPhoneServicelistener_notifyFavoriteUpdated method
     */
    @Test
    public void IPhoneServicelistener_notifyFavoriteUpdated() throws Exception {
        List<FavoriteContactData> favoriteContactData = new ArrayList<>();
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyFavoriteUpdated",
                String.class, List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask, "list", favoriteContactData);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifySearchFinished method
     */
    @Test
    public void IPhoneServicelistener_notifySearchFinished() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifySearchFinished",
                String.class, String.class, int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask, "list", "string" ,2 , 4);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyERestrictionStateChanged method
     */
    @Test
    public void IPhoneServicelistener_notifyERestrictionStateChanged() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyERestrictionStateChanged",
                int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask, 2 , 4);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyTuneKnobScrollRight method
     */
    @Test
    public void IPhoneServicelistener_notifyTuneKnobScrollRight() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyTuneKnobScrollRight",
                int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask, 2 );
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyTuneKnobScrollLeft method
     */
    @Test
    public void IPhoneServicelistener_notifyTuneKnobScrollLeft() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyTuneKnobScrollLeft",
                int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask, 2 );
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyTuneKnobBrowseEnter method
     */
    @Test
    public void IPhoneServicelistener_notifyTuneKnobBrowseEnter() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyTuneKnobBrowseEnter");
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyVehiclePowerStatus method
     */
    @Test
    public void IPhoneServicelistener_notifyVehiclePowerStatus() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyVehiclePowerStatus", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,3);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyZeroRecentList method
     */
    @Test
    public void IPhoneServicelistener_notifyZeroRecentList() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyZeroRecentList",
                String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,"string");
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyZeroRecentList method
     */
    @Test
    public void IPhoneServicelistener_notifyEmergencyNumberChanged() throws Exception {
        List<String> favoriteContactData = new ArrayList<>();
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyEmergencyNumberChanged",
                List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,favoriteContactData);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyMissedCallsMessageStatus method
     */
    @Test
    public void IPhoneServicelistener_notifyMissedCallsMessageStatus() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyMissedCallsMessageStatus", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,true);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyMarketTypeChanged method
     */
    @Test
    public void IPhoneServicelistener_notifyMarketTypeChanged() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyMarketTypeChanged", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,3);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyCpRecentListChanged method
     */
    @Test
    public void IPhoneServicelistener_notifyCpRecentListChanged() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyCpRecentListChanged");
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyCpFavoriteListChanged method
     */
    @Test
    public void IPhoneServicelistener_notifyCpFavoriteListChanged() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyCpFavoriteListChanged");
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyScreenOffStatus method
     */
    @Test
    public void IPhoneServicelistener_notifyScreenOffStatus() throws Exception {
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyScreenOffStatus",int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,3);
    }

    /**
     * @brief Testcase for test IPhoneServicelistener_notifyCallStatusAppRestarted method
     */
    @Test
    public void IPhoneServicelistener_notifyCallStatusAppRestarted() throws Exception {
        List<String> callList = new ArrayList<>();
        Object saveCallLogDataTask = createInnerClassobject("IPhoneServiceListener");
        Method privateMethod = null;
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("notifyCallStatusAppRestarted",
                List.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(saveCallLogDataTask,callList);
    }

    /**
     * @brief Testcase for test onServiceConnected method
     */
    @Test
    public void onServiceConnected() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("PhoneServiceConnection");
        Method privateMethod = null;
        ComponentName name = mock(ComponentName.class);
        IBinder service = mock(IBinder.class);
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("onServiceConnected"
                , ComponentName.class, IBinder.class);
        privateMethod.setAccessible(true);
        TestUtils.setFieldValue("mPhoneService", phoneManager, mPhoneService);
        privateMethod.invoke(saveCallLogDataTask, name, service);
    }

    /**
     * @brief Testcase for test notifyProfileStatusChanged method
     */
    @Test
    public void onServiceDisconnected() throws Exception {

        Object saveCallLogDataTask=createInnerClassobject("PhoneServiceConnection");
        Method privateMethod = null;
        ComponentName name = mock(ComponentName.class);
        IBinder service = mock(IBinder.class);
        privateMethod = saveCallLogDataTask.getClass().getDeclaredMethod("onServiceDisconnected"
                , ComponentName.class);
        privateMethod.setAccessible(true);
        TestUtils.setFieldValue("mPhoneService", phoneManager, mPhoneService);
        privateMethod.invoke(saveCallLogDataTask, name);
    }

    /**
     * @brief Testcase for test onServiceConnected method
     */
    @Test
    public void test_serviceConnected() throws RemoteException {
        mImsConnection.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Method which binds service.
     */
    @Test
    public void testBindService() {
        phoneManager.bindService();
    }

    /**
     * @brief Method to test phone call.
     */
    @Test
    public void testDial() {
        TestUtils.setFieldValue("mPhoneService", phoneManager, mPhoneService);
        phoneManager.dial("number", "deviceId");
    }

    /**
     * @brief Method to check for available active call.
     * @throws Exception Throws exception.
     */
    @Test
    public void testIsActiveCallAvailable() throws Exception {
        TestUtils.setFieldValue("mPhoneService", phoneManager, mPhoneService);
        when(mPhoneService.isActiveCallAvailable()).thenReturn(true);

        boolean result = phoneManager.isActiveCallAvailable();
        Assert.assertTrue(result);
    }
}
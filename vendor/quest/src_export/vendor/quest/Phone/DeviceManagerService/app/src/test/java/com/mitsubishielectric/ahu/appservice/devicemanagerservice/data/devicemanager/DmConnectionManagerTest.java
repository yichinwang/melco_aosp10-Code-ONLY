/**
 * @file        DmConnectionManagerTest.java
 * @brief       This file is for JUNIT test cases of DmConnectionManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceImpl;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.LastModeTimer;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.PhoneServiceEventListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class includes JUNIT testcase for DmConnectionManager.
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, DmConnectionManager.class, LogUtility.class})
public class DmConnectionManagerTest {
    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of DmConnectionManager.
     */

    DmConnectionManager dmConnectionManager;

    /**
     * @brief This method will run to
     *         initialise the member variables before running test.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        /*PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(mLogUtility);*/

        dmConnectionManager=new DmConnectionManager(mContext);
    }

    /**
     * @brief test case for BindService Method.
     */
    @Test
    public void test_bindService() throws Exception {
        DevicePowerManager devicePowerManager = mock(DevicePowerManager.class);
        setPrivateField("mDevicePowerManager",devicePowerManager);
        when(devicePowerManager.isDmmServiceStarted()).thenReturn(true);
        dmConnectionManager.bindService();
    }

    /**
     * @brief test case for BindService Method.
     */
    @Test
    public void test_bindService_nullDevicePowerManager() throws Exception {
        setPrivateField("mDevicePowerManager", null);
        dmConnectionManager.bindService();
    }

    /**
     * @brief test case for BindService Method.
     */
    @Test
    public void test_bindService_nullContext() throws Exception {
        setPrivateField("mContext", null);
        dmConnectionManager.bindService();
    }

    /**
     * @brief test case for unbindService Method.
     */
    @Test
    public void test_unbindService() throws Exception {
        dmConnectionManager.unbindService(mContext);
    }

    /**
     * @brief test case for ShowMirrorHmi Method.
     */
    @Test
    public void test_showMirrorHmi() throws Exception {
        setPrivateField("mDeviceMirrorManager",mock(DeviceMirrorManager.class));
        for(int i=0;i<6;i++) {
            dmConnectionManager.showMirrorHmi(i);
        }
    }

    /**
     * @brief test case for ShowMirrorHmi Method.
     */
    @Test
    public void test_showMirrorHmi_nullDeviceMirrorManager() throws Exception {
        setPrivateField("mDeviceMirrorManager", null);
        dmConnectionManager.showMirrorHmi(0);
    }

    /**
     * @brief test case for notifySwitchPopupClick.
     */
    @Test
    public void test_notifySwitchPopupClick_nullDeviceMirrorManager() throws Exception{
        dmConnectionManager.notifySwitchPopupClick(3);

    }

    /**
     * @brief test case for notifySwitchPopupClick.
     */
    @Test
    public void test_notifySwitchPopupClick() throws Exception {
        setPrivateField("mDeviceMirrorManager",mock(DeviceMirrorManager.class));
        dmConnectionManager.notifySwitchPopupClick(3);

    }

    /**
     * @brief test case for notifyChangeFavorite Method.
     */
    @Test
    public void test_notifyChangeFavorite() throws Exception {
        setPrivateField("mDeviceMirrorManager",mock(DeviceMirrorManager.class));
        dmConnectionManager.notifyChangeFavorite();
    }

    /**
     * @brief test case for notifyChangeFavorite Method.
     */
    @Test
    public void test_notifyChangeFavorite_mDeviceMirrorManagerNull(){
        dmConnectionManager.notifyChangeFavorite();
    }

    /**
     * @brief test case for notifyBtSupport Method.
     */
    @Test
    public void test_notifyBtSupport_invalidCase() {
        dmConnectionManager.notifyBtSupport(DeviceServiceConstants.INVALID_CONNECTION_MANAGER_ID, null);
    }

    /**
     * @brief test case for notifyBtSupport Method.
     */
    @Test
    public void test_notifyBtSupport() throws Exception {
        List<Integer> supportingProfiles = new ArrayList<>();
        supportingProfiles.add(DeviceConstants.PROFILE_HFP);
        setPrivateField("mDeviceMirrorManager",mock(DeviceMirrorManager.class));
        dmConnectionManager.notifyBtSupport(0, supportingProfiles);
    }

    /**
     * @brief test case for notifyBtSupport Method.
     */
    @Test
    public void test_notifyCallStateToDmm() throws Exception {
        setPrivateField("mDeviceMirrorManager",mock(DeviceMirrorManager.class));
        dmConnectionManager.notifyCallStateToDmm(true);
    }

    /**
     * @brief test case for notifyBtSupport Method.
     */
    @Test
    public void test_notifyCallStateToDmm_mDeviceMirrorManagerNull() throws Exception {
        dmConnectionManager.notifyCallStateToDmm(true);
    }

    /**
     * @brief Test case to check run() method in DMMConnectionTimerRunnable inner class
     */
    @Test
    public void test_dMMConnectionTimerRunnable() throws Exception {
        Object dMMConnectionTimerRunnable = innerClassCreation_dMMConnectionTimerRunnable();
        Method mMethod = dMMConnectionTimerRunnable.getClass().getDeclaredMethod("run");
        mMethod.setAccessible(true);
        mMethod.invoke(dMMConnectionTimerRunnable);
    }

    /**
     * @brief   inner class creation for avrcpEventReceiver
     */
    private Object innerClassCreation_dMMConnectionTimerRunnable() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DmConnectionManager$DmmConnectionTimerRunnable");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DmConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(dmConnectionManager);
    }

    /**
     * @brief   Test case to invoked the onServiceDisconnected method .
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {

        Object fieldValue = DeviceMirrorManagerServiceConnection_creation();
        Method mMethod = fieldValue.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        mMethod.invoke(fieldValue, mock(ComponentName.class));
    }


    /**
     * @brief Private method to create innerclass object for DeviceMirrorManagerServiceConnection
     */
    private Object DeviceMirrorManagerServiceConnection_creation() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.DmConnectionManager$DeviceMirrorManagerServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DmConnectionManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(dmConnectionManager);

    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in DmConnectionManagerTest class
     */

    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = dmConnectionManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(dmConnectionManager, value);


    }

}


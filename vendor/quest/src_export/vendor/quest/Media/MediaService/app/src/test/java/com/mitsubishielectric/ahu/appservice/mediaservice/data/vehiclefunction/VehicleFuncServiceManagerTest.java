/**
 * @file VehicleFuncServiceManagerTest.java
 * @brief This file contains the Junit test cases for VehicleFuncServiceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.vehiclefunction;

import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief Class contains the JUnit test cases for VehicleFuncServiceManager class.
 * All the test cases for methods in the VehicleFuncServiceManager is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, AudioModeManager.VolumeInfo.class, ISystemSettingServiceInterface.Stub.class,
        AudioModeManager.AudioSettings.class, PersonalAccountManager.class,
        ISystemSettingServiceListener.Stub.class, SystemSettingsServiceListener.class})
public class VehicleFuncServiceManagerTest {

    /**
     * Instance of VehicleFuncServiceManager.
     */
    @Mock
    VehicleFuncServiceManager VF_SETTINGS_MANAGER;

    /**
     * Instance of ISystemSettingServiceInterface.
     */
    @Mock
    ISystemSettingServiceInterface mSystemSettingServiceInterface;

    /**
     * Instance of VehicleFuncServiceManager.
     */
    @Mock
    VehicleFuncServiceManager.IVehicleFuncListener mVehicleFuncListener;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of PackageManager
     */
    @Mock
    PackageManager mPackageManager;
    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of VehicleFuncServiceManager.
     */
    VehicleFuncServiceManager mVehicleFuncServiceManager;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(SystemSettingsServiceListener.class);
        PowerMockito.mockStatic(ISystemSettingServiceListener.Stub.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(ISystemSettingServiceListener.Stub.class));
        PowerMockito.suppress(MemberMatcher.constructor(ISystemSettingServiceListener.Stub.class));
        PersonalAccountManager mPersonalAccountManager = mock(PersonalAccountManager.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(PersonalAccountManager.getInstance()).thenReturn(mPersonalAccountManager);
        mVehicleFuncServiceManager = VehicleFuncServiceManager.getInstance();
        Whitebox.setInternalState(mVehicleFuncServiceManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        Whitebox.setInternalState(mVehicleFuncServiceManager, "mVehicleFuncListener", mVehicleFuncListener);
        Whitebox.setInternalState(mVehicleFuncServiceManager, "mContext", mContext);
    }

    /**
     * @brief Test case for getInstance method
     */
    @Test
    public void testGetInstance() throws Exception {
        VehicleFuncServiceManager result = VehicleFuncServiceManager.getInstance();
        Assert.assertNotNull(null, result);
    }

    /**
     * @brief Test case for init method
     */
    @Test
    public void testInit() throws Exception {
        mVehicleFuncServiceManager.init(mContext, mVehicleFuncListener);
        Field mSystemSettingServiceInterface = mVehicleFuncServiceManager.getClass().getDeclaredField("mSystemSettingServiceInterface");
        mSystemSettingServiceInterface.setAccessible(true);
        mSystemSettingServiceInterface.set(mVehicleFuncServiceManager, null);
        mVehicleFuncServiceManager.init(mContext, mVehicleFuncListener);
    }

    /**
     * @brief Test case for initVfSettings method
     */
    @Test
    public void test_initVfSettings() throws RemoteException {
        mVehicleFuncServiceManager.initVfSettings();
    }

    /**
     * @brief Test case for setRadioOffWithDoorSettings method
     */
    @Test
    public void test_setRadioOffWithDoorSettings() throws Exception {
        mVehicleFuncServiceManager.setRadioOffWithDoorSettings(1);
        Whitebox.setInternalState(mVehicleFuncServiceManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).setStatus(SysInterfaceConstant.Kind.RADIO_OFF_WITH_DOOR, 1);
        mVehicleFuncServiceManager.setRadioOffWithDoorSettings(1);
    }

    /**
     * @brief Test case for notifyRadioOffWithDoorSettings method
     */
    @Test
    public void test_notifyRadioOffWithDoorSettings() throws Exception {
        mVehicleFuncServiceManager.notifyRadioOffWithDoorSettings(1);
    }

    /**
     * @brief Test case for setAutoOnRadioSettings method
     */
    @Test
    public void test_setAutoOnRadioSettings() throws Exception {
        mVehicleFuncServiceManager.setAutoOnRadioSettings(1);
        Whitebox.setInternalState(mVehicleFuncServiceManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).setStatus(SysInterfaceConstant.Kind.AUTO_ON_RADIO, 1);
        mVehicleFuncServiceManager.setAutoOnRadioSettings(1);
    }

    @Test
    public void test_getRadioOffWithDoorSettings() throws Exception {
        mVehicleFuncServiceManager.getRadioOffWithDoorSettings();
        Whitebox.setInternalState(mVehicleFuncServiceManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).getStatus(SysInterfaceConstant.Kind.RADIO_OFF_WITH_DOOR);
        mVehicleFuncServiceManager.getRadioOffWithDoorSettings();
    }

    /**
     * @brief Test case for getAutoOnRadioSettings method
     */
    @Test
    public void test_getAutoOnRadioSettings() throws Exception {
        when(mSystemSettingServiceInterface.getStatus(
                SysInterfaceConstant.Kind.AUTO_ON_RADIO)).thenReturn(1);
        int result = mVehicleFuncServiceManager.getAutoOnRadioSettings();
        Assert.assertEquals(result, 1);
        mVehicleFuncServiceManager.getAutoOnRadioSettings();
        Whitebox.setInternalState(mVehicleFuncServiceManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).getStatus(SysInterfaceConstant.Kind.AUTO_ON_RADIO);
        mVehicleFuncServiceManager.getAutoOnRadioSettings();
    }

    /**
     * @brief Test case for notifyAutoRadioOnSettings method
     */
    @Test
    public void test_notifyAutoRadioOnSettings() throws Exception {
        mVehicleFuncServiceManager.notifyAutoRadioOnSettings(1);
    }

    /**
     * @brief Test case for unSubscribeSettingsListeners method
     */
    @Test
    public void test_unSubscribeSettingsListeners() throws Exception {
        mVehicleFuncServiceManager.unSubscribeSettingsListeners();
        setPrivateField(mVehicleFuncServiceManager, "mSystemSettingServiceInterface", null);
        mVehicleFuncServiceManager.unSubscribeSettingsListeners();
    }

    /**
     * @brief Test case for onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Field mServiceConnection = mVehicleFuncServiceManager.getClass().getDeclaredField("mServiceConnection");
        mServiceConnection.setAccessible(true);
        Object obj = mServiceConnection.get(mVehicleFuncServiceManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        PowerMockito.mockStatic(ISystemSettingServiceInterface.Stub.class);
        PowerMockito.when(ISystemSettingServiceInterface.Stub.asInterface(iBinder))
                .thenReturn(mSystemSettingServiceInterface);
        onServiceConnected.invoke(obj, null, iBinder);
    }

    /**
     * @brief Test case for onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        Field mServiceConnection = mVehicleFuncServiceManager.getClass().getDeclaredField("mServiceConnection");
        mServiceConnection.setAccessible(true);
        Object obj = mServiceConnection.get(mVehicleFuncServiceManager);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        IBinder iBinder = mock(IBinder.class);
        onServiceConnected.setAccessible(true);
        ComponentName componentName = mock(ComponentName.class);
        onServiceConnected.invoke(obj, componentName);
    }

    /**
     * @brief Test case for notifyStatus method
     */
    @Test
    public void test_notifyStatus() throws Exception {
        SystemSettingsServiceListener.ISystemSettingServiceListener serviceListener = mock(SystemSettingsServiceListener.ISystemSettingServiceListener.class);
        Whitebox.setInternalState(mVehicleFuncServiceManager,
                "mISystemSettingServiceListener", serviceListener);
        serviceListener.notifyStatus(193, 1);
        serviceListener.notifyStatus(194, 1);
        serviceListener.notifyStatus(195, 1);
        serviceListener.notifyStatus(243, 1);
    }

    /**
     * @brief Method to test setSiriusxmSettings
     */
    @Test
    public void test_setSiriusxmSettings() throws Exception {
        mVehicleFuncServiceManager.setSiriusxmSettings(1);
        Whitebox.setInternalState(mVehicleFuncServiceManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).setStatus(
                SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS_AVAILABILITY, 1);
        mVehicleFuncServiceManager.setSiriusxmSettings(1);
    }

    /**
     * @brief Private Method used to initialize the data members in DatabaseManager class
     * @param mVehicleFuncServiceManager
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(VehicleFuncServiceManager mVehicleFuncServiceManager, String fieldName, Object value) throws Exception {
        Field privateField = this.mVehicleFuncServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(this.mVehicleFuncServiceManager, value);
    }
}
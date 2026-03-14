package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.setting;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor.MessageProcessor;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;


@RunWith(PowerMockRunner.class)
@PrepareForTest({ISystemSettingServiceListener.class, ISystemSettingServiceListener.Stub.class,
        SystemSettingManager.class, ComponentName.class, Util.class})
public class SystemSettingManagerTest {

    /**
     * Member variable to hold the instance of SystemSettingManager
     */
    SystemSettingManager mSystemSettingManager;


    /**
     * Member variable to hold the instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable to hold the instance of ISystemSettingServiceInterface
     */
    @Mock
    ISystemSettingServiceInterface mSystemSettingServiceInterface;

    /**
     * Member variable to hold the instance of ISystemSettingServiceListener
     */
    @Mock
    ISystemSettingServiceListener mSystemSettingServiceListener;

    /**
     * Member variable to hold the instance of MessageProcessor
     */
    @Mock
    MessageProcessor messageProcessor;

    /**
     * Member variable to hold the instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Member variable to hold the instance of ComponentName
     */
    @Mock
    ComponentName mComponentName;

    /**
     * Member variable to hold the instance of Ibinder
     */
    @Mock
    IBinder mIBinder;

    /**
     * Member variable to hold the instance of Util
     */
    @Mock
    Util mUtil;

    /**
     * Member variable to hold the instance of mSystemSettingServiceListener
     */
    Object mSystemSettingServiceListenerObject;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        PowerMockito.when(Util.getInstance()).thenReturn(mUtil);
        mSystemSettingManager = SystemSettingManager.getInstance();
        Whitebox.setInternalState(mSystemSettingManager, "mLogUtility", mLogUtility);
    }

    /**
     * @brief Method to check bindSystemSettingsService.
     */
    @Test
    public void test_bindSystemSettingsService() {
        mSystemSettingManager.bindSystemSettingsService(mContext);
    }

    /**
     * @brief Method to check bindSystemSettingsService.
     */
    @Test
    public void test_bindSystemSettingsService_contextNull() {
        mSystemSettingManager.bindSystemSettingsService(null);
    }

    /**
     * @brief Method to check setSystemSettingManagerBinder.
     */
    @Test
    public void test_setSystemSettingManagerBinder() throws Exception {
        Whitebox.invokeMethod(mSystemSettingManager, "setSystemSettingManagerBinder", mIBinder);
        Whitebox.invokeMethod(mSystemSettingManager, "subscribingPhoneRepetitionListener");
        Whitebox.invokeMethod(mSystemSettingManager, "subscribingNavRepetitionListener");

    }

    /**
     * @brief Method to check subscribingPhoneRepetitionListener.
     */
    @Test
    public void test_subscribingPhoneRepetitionListener() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).subscribeSystemSettingsListener(SysInterfaceConstant
                .Kind.DISPLAY_PHONE_REPETITION, mSystemSettingServiceListener);
        Whitebox.invokeMethod(mSystemSettingManager, "subscribingPhoneRepetitionListener");
    }

    /**
     * @brief Method to check subscribingPhoneRepetitionListener.
     */
    @Test
    public void test_subscribingPhoneRepetitionListener_null() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", (Object[]) null);
        Whitebox.invokeMethod(mSystemSettingManager, "subscribingPhoneRepetitionListener");
    }

    /**
     * @brief Method to check getPhoneStatus.
     */
    @Test
    public void test_getPhoneStatus() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        when(mSystemSettingServiceInterface.getStatus(SysInterfaceConstant
                .Kind.DISPLAY_PHONE_REPETITION)).thenReturn(1);
        Whitebox.invokeMethod(mSystemSettingManager, "getPhoneStatus");

    }

    /**
     * @brief Method to check getPhoneStatus.
     */
    @Test
    public void test_getPhoneStatus_catch() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).getStatus(SysInterfaceConstant
                .Kind.DISPLAY_PHONE_REPETITION);
        Whitebox.invokeMethod(mSystemSettingManager, "getPhoneStatus");

    }

    /**
     * @brief Method to check getPhoneStatus.
     */
    @Test
    public void test_getPhoneStatus_null() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", (Object[]) null);
        Whitebox.invokeMethod(mSystemSettingManager, "getPhoneStatus");
    }

    /**
     * @brief Method to check verifyStatuss.
     */
    @Test
    public void test_verifyStatuss() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mPhoneRepetition", true);
        Whitebox.invokeMethod(mSystemSettingManager, "verifyStatus", 0);
    }

    /**
     * @brief Method to check subscribingNavRepetitionListener.
     */
    @Test
    public void test_subscribingNavRepetitionListener() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        Whitebox.invokeMethod(mSystemSettingManager, "subscribingNavRepetitionListener");
    }

    /**
     * @brief Method to check subscribingNavRepetitionListener.
     */
    @Test
    public void test_subscribingNavRepetitionListener_catch() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", (Object[]) null);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).subscribeSystemSettingsListener(SysInterfaceConstant
                .Kind.DISPLAY_NAV_TURN_BY_TURN, null);
        Whitebox.invokeMethod(mSystemSettingManager, "subscribingNavRepetitionListener");
    }

    /**
     * @brief Method to check getNavigationStatus.
     */
    @Test
    public void test_getNavigationStatus() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        Whitebox.invokeMethod(mSystemSettingManager, "getNavigationStatus");
    }

    /**
     * @brief Method to check verifyNavigationStatus.
     */
    @Test
    public void test_getNavigationStatus_catch() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).getStatus(SysInterfaceConstant
                .Kind.DISPLAY_NAV_TURN_BY_TURN);
        Whitebox.invokeMethod(mSystemSettingManager, "getNavigationStatus");
    }

    /**
     * @brief Method to check verifyNavigationStatus.
     */
    @Test
    public void test_getNavigationStatus_null() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", (Object[]) null);
        Whitebox.invokeMethod(mSystemSettingManager, "getNavigationStatus");
    }

    /**
     * @brief Method to check verifyNavigationStatus.
     */
    @Test
    public void test_verifyNavigationStatus() throws Exception {
        Whitebox.invokeMethod(mSystemSettingManager, "verifyNavigationStatus", 1);
        Whitebox.invokeMethod(mSystemSettingManager, "verifyNavigationStatus", 0);
    }

    /**
     * @brief Method to check addClearCommand.
     */
    @Test
    public void test_addClearCommand_notValidVehicleModel() throws Exception {
        Whitebox.invokeMethod(mSystemSettingManager, "addClearCommand");
    }

    /**
     * @brief Method to check addClearCommand.
     */
    @Test
    public void test_addClearCommand() throws Exception {
        when(mUtil.isVehicleToro()).thenReturn(true);
        when(mUtil.isVehicleStrada()).thenReturn(true);
        when(mUtil.isVehicleRenegade()).thenReturn(true);
        when(mUtil.isVehicleToroMca()).thenReturn(true);
        when(mUtil.isVehicle363()).thenReturn(true);
        when(mUtil.isVehicle376()).thenReturn(true);
        when(mUtil.getMessageProcessorInstance()).thenReturn(messageProcessor);
        Whitebox.invokeMethod(mSystemSettingManager, "addClearCommand");
    }

    /**
     * @brief Method to check unsubscribeSystemSetting.
     */
    @Test
    public void test_unsubscribeSystemSetting() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).unsubscribeSystemSettingsListener(SysInterfaceConstant
                .Kind.DISPLAY_PHONE_REPETITION, mSystemSettingServiceListener);
        Whitebox.invokeMethod(mSystemSettingManager, "unsubscribeSystemSetting");
    }

    /**
     * @brief Method to check unsubscribeSystemSetting.
     */
    @Test
    public void test_unsubscribeSystemSetting_null() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", (Object[]) null);
        Whitebox.invokeMethod(mSystemSettingManager, "unsubscribeSystemSetting");
    }

    /**
     * @brief Method to check getPhoneRepetitionStatus.
     */
    @Test
    public void test_getPhoneRepetitionStatus() {
        mSystemSettingManager.getPhoneRepetitionStatus();
    }

    /**
     * @brief Method to check getNavRepetitionStatus.
     */
    @Test
    public void test_getNavRepetitionStatus() {
        mSystemSettingManager.getNavRepetitionStatus();
    }


    /**
     * @brief Method to check getStatus.
     */
    @Test
    public void test_getStatus() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        mSystemSettingManager.getStatus(0);
    }

    /**
     * @brief Method to check getStatus.
     */
    @Test
    public void test_getStatus_catch() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).getStatus(0);
        mSystemSettingManager.getStatus(0);
    }

    /**
     * @brief Method to check getStatus.
     */
    @Test
    public void test_getStatus_null() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", (Object[]) null);
        mSystemSettingManager.getStatus(0);
    }

    /**
     * @brief Method to check onServiceConnected.
     */
    @Test
    public void test_onServiceConnected() {
        mSystemSettingManager.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Method to check onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() {
        Whitebox.setInternalState(mSystemSettingManager, "mContext", mContext);
        mSystemSettingManager.onServiceDisconnected(mComponentName);
    }

    /**
     * @brief Method to check getSystemSettingsFeatureValues.
     */
    @Test
    public void test_getSystemSettingsFeatureValues() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        mSystemSettingManager.getSystemSettingsFeatureValues(IpcManagerConstants.Kind.TIME_AND_DATE);
    }

    /**
     * @brief Method to check getSystemSettingsFeatureValues.
     */
    @Test
    public void test_getSystemSettingsFeatureValues_catch() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        doThrow(RemoteException.class).when(mSystemSettingServiceInterface).getStatusInByteArray(IpcManagerConstants.Kind.TIME_AND_DATE);
        mSystemSettingManager.getSystemSettingsFeatureValues(IpcManagerConstants.Kind.TIME_AND_DATE);
    }

    /**
     * @brief Method to check getSystemSettingsFeatureValues.
     */
    @Test
    public void test_getSystemSettingsFeatureValues_null() throws Exception {
        Whitebox.setInternalState(mSystemSettingManager, "mSystemSettingServiceInterface", (Object[]) null);
        mSystemSettingManager.getSystemSettingsFeatureValues(IpcManagerConstants.Kind.TIME_AND_DATE);
    }

    /**
     * @brief Method to check notifyStatus.
     */
    @Test
    public void test_notifyStatus() throws Exception {
        Field privateField = mSystemSettingManager.getClass().getDeclaredField("mSystemSettingServiceListener");
        privateField.setAccessible(true);
        mSystemSettingServiceListenerObject = privateField.get(mSystemSettingManager);
        Whitebox.invokeMethod(mSystemSettingServiceListenerObject, "notifyStatus", SysInterfaceConstant.Kind.DISPLAY_PHONE_REPETITION, 1);
        Whitebox.invokeMethod(mSystemSettingServiceListenerObject, "notifyStatus", SysInterfaceConstant.Kind.DISPLAY_NAV_TURN_BY_TURN, 1);
        Whitebox.invokeMethod(mSystemSettingServiceListenerObject, "notifyStatus", SysInterfaceConstant.Kind.DISPLAY, 1);
    }

}
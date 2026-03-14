package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.ismmanager;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IACallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IClusterStatus;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IInfotainmentStateManagerService.class, EISState.class, ComponentName.class, Util.class,
        EECallStatus.class, EACallStatus.class, ESystemState.class, EISState.class})
public class IpcIsmManagerTest {

    IpcIsmManager mIpcIsmManager;

    @Mock
    IInfotainmentStateManagerService mInfotainmentStateManagerService;

    @Mock
    IACallStatusListener mEaCallStatusListener;

    @Mock
    ISystemStateListener mISystemStateListener;

    @Mock
    ComponentName mComponentName;
    @Mock
    IBinder mIBinder;
    @Mock
    LogUtility mLogUtility;
    @Mock
    Context mContext;

    @Mock
    Intent mIntent;

    @Mock
    ServiceConnection mServiceConnection;

    @Mock
    Util mUtil;

    @Mock
    IClusterStatus mClusterStatus;

    @Mock
    EECallStatus mEeCallStatus;

    @Mock
    EACallStatus mEaCallStatus;

    @Mock
    ESystemState mESystemState;

    @Mock
    EISState mEisState;

    Object mISystemStateListenerObject;
    Object mEaCallStatusListenerObject;
    Object mECallStatusListenerObject;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        PowerMockito.when(Util.getInstance()).thenReturn(mUtil);
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        PowerMockito.when(IInfotainmentStateManagerService.Stub.asInterface(mIBinder)).thenReturn(mInfotainmentStateManagerService);
        mIpcIsmManager = IpcIsmManager.getInstance();
        Whitebox.setInternalState(mIpcIsmManager, "mLogUtility", mLogUtility);
        Whitebox.setInternalState(mIpcIsmManager, "mContext", mContext);
        Whitebox.setInternalState(mIpcIsmManager, "mClusterStatus", mClusterStatus);
        Whitebox.setInternalState(mIpcIsmManager, "mInfotainmentStateManagerService", mInfotainmentStateManagerService);
        PowerMockito.whenNew(Intent.class).withArguments(IpcServiceManagerConstants
                .IsmServiceInfo.PACKAGE_NAME).thenReturn(mIntent);
        PowerMockito.when(mContext.getApplicationContext()).thenReturn(mContext);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField(String field) throws Exception {
        Field privateField = mIpcIsmManager.getClass().getDeclaredField(field);
        privateField.setAccessible(true);
        return privateField.get(mIpcIsmManager);
    }

    @Test
    public void test_getInstance() {
        Assert.assertNotNull(mIpcIsmManager);
    }

    @Test
    public void test_isAudioOff() {
        mIpcIsmManager.isAudioOff();
    }

    @Test
    public void test_isEaCall() {
        mIpcIsmManager.isEaCall();
    }

    @Test
    public void test_isHuLockActive() {
        mIpcIsmManager.isHuLockActive();
    }

    @Test
    public void test_onServiceDisconnected() throws Exception {
        mIpcIsmManager.onServiceDisconnected(mComponentName);
    }

    @Test
    public void test_onServiceConnected() {
        mIpcIsmManager.onServiceConnected(mComponentName, mIBinder);
    }

    @Test
    public void test_bindIsmService() {
        mIpcIsmManager.bindIsmService(mContext);
    }

    @Test
    public void test_bindIsmService_notBinded() {
        mIpcIsmManager.bindIsmService(mContext);
    }

    @Test
    public void test_bindIsmService_null() {
        mIpcIsmManager.bindIsmService(null);
    }

    @Test
    public void test_setListener() {
        mIpcIsmManager.setListener(mClusterStatus);
    }

    @Test
    public void test_setIsmManagerBinder() throws Exception {
        Whitebox.invokeMethod(mIpcIsmManager, "setIsmManagerBinder", mIBinder);
    }

    @Test
    public void test_onISStateChange() throws Exception {
        PowerMockito.when(mUtil.isAudioOffSupport()).thenReturn(true);
        Whitebox.setInternalState(mIpcIsmManager, "mIsActive", true);
        mIpcIsmManager.onISStateChange(mEisState);
    }

    @Test
    public void test_onISStateChangeNotAusioOff() throws Exception {
        PowerMockito.when(mUtil.isAudioOffSupport()).thenReturn(false);
        mIpcIsmManager.onISStateChange(mEisState);
    }

    @Test
    public void test_unsubscribeSystemStateListenerAudioMode() throws Exception {
        Mockito.doThrow(RemoteException.class).when(mInfotainmentStateManagerService).unsubscribeSystemState(mISystemStateListener);
        Whitebox.invokeMethod(mIpcIsmManager, "unsubscribeSystemStateListenerAudioMode");
    }

    @Test
    public void test_unsubscribeSystemStateListenerAudioMode_null() throws Exception {
        Whitebox.setInternalState(mIpcIsmManager, "mInfotainmentStateManagerService", (Object[]) null);
        Whitebox.invokeMethod(mIpcIsmManager, "unsubscribeSystemStateListenerAudioMode");
    }

    @Test
    public void test_unsubscribeSStateListenerHuLocked() throws Exception {
        Mockito.doThrow(RemoteException.class).when(mInfotainmentStateManagerService).unsubscribeSMState(mIpcIsmManager);
        Whitebox.invokeMethod(mIpcIsmManager, "unsubscribeSStateListenerHuLocked");
    }

    @Test
    public void test_unsubscribeSStateListenerHuLocked_null() throws Exception {
        Whitebox.setInternalState(mIpcIsmManager, "mInfotainmentStateManagerService", (Object[]) null);
        Whitebox.invokeMethod(mIpcIsmManager, "unsubscribeSStateListenerHuLocked");
    }

    @Test
    public void test_unsubscribeEaCallStateListenerAudioMode() throws Exception {

        Mockito.doThrow(RemoteException.class).when(mInfotainmentStateManagerService).unsubscribeACallStatus(mEaCallStatusListener);
        Whitebox.invokeMethod(mIpcIsmManager, "unsubscribeEaCallStateListenerAudioMode");
    }

    @Test
    public void test_unsubscribeEaCallStateListenerAudioMode_null() throws Exception {
        Whitebox.setInternalState(mIpcIsmManager, "mInfotainmentStateManagerService", (Object[]) null);
        Whitebox.invokeMethod(mIpcIsmManager, "unsubscribeEaCallStateListenerAudioMode");
    }

    @Test
    public void test_unsubscribeEaCallStateListenerAudioMode_catch() throws Exception {
        Whitebox.invokeMethod(mIpcIsmManager, "unsubscribeEaCallStateListenerAudioMode");
        Mockito.doThrow(RemoteException.class).when(mInfotainmentStateManagerService).unsubscribeACallStatus(mEaCallStatusListener);
        Whitebox.invokeMethod(mIpcIsmManager, "unsubscribeEaCallStateListenerAudioMode");
    }

    @Test
    public void test_addSysStateListenerHuLocked() throws Exception {
        Mockito.doThrow(RemoteException.class).when(mInfotainmentStateManagerService).subscribeSMState(mIpcIsmManager);
        Whitebox.invokeMethod(mIpcIsmManager, "addSysStateListenerHuLocked");
    }

    @Test
    public void test_addSysStateListenerHuLocked_null() throws Exception {
        Whitebox.setInternalState(mIpcIsmManager, "mInfotainmentStateManagerService", (Object[]) null);
        Whitebox.invokeMethod(mIpcIsmManager, "addSysStateListenerHuLocked");
    }

    @Test
    public void test_addSystemStateListenerAudioOff() throws Exception {
        Mockito.doThrow(RemoteException.class).when(mInfotainmentStateManagerService).subscribeSystemState(mISystemStateListener);
        Whitebox.invokeMethod(mIpcIsmManager, "addSystemStateListenerAudioOff");
    }

    @Test
    public void test_addSystemStateListenerAudioOff_null() throws Exception {
        Whitebox.setInternalState(mIpcIsmManager, "mInfotainmentStateManagerService", (Object[]) null);
        Whitebox.invokeMethod(mIpcIsmManager, "addSystemStateListenerAudioOff");
    }

    @Test
    public void test_addEaCallStateListener() throws Exception {
        Mockito.doThrow(RemoteException.class).when(mInfotainmentStateManagerService).subscribeACallStatus(mEaCallStatusListener);
        Whitebox.setInternalState(mIpcIsmManager, "mInfotainmentStateManagerService", mInfotainmentStateManagerService);
        Whitebox.invokeMethod(mIpcIsmManager, "addEaCallStateListener");
    }

    @Test
    public void test_notifyEaCallStatus() throws Exception {
        Whitebox.setInternalState(mIpcIsmManager, "mIsEaCall", true);
        Whitebox.invokeMethod(mIpcIsmManager, "notifyEaCallStatus");
    }

    @Test
    public void test_notifyEaCallStatus_false() throws Exception {
        Whitebox.setInternalState(mIpcIsmManager, "mIsEaCall", false);
        Whitebox.invokeMethod(mIpcIsmManager, "notifyEaCallStatus");
    }

    @Test
    public void test_onSystemStateChange() throws Exception {
        mISystemStateListenerObject = setField("mISystemStateListener");
        Whitebox.invokeMethod(mISystemStateListenerObject, "onSystemStateChange", mESystemState);
    }

    @Test
    public void test_onACallStatusChanged() throws Exception {
        mEaCallStatusListenerObject = setField("mEaCallStatusListener");
        Whitebox.invokeMethod(mEaCallStatusListenerObject, "onACallStatusChanged", mEaCallStatus);
    }

    @Test
    public void test_onECallStatusChanged() throws Exception {
        mECallStatusListenerObject = setField("mECallStatusListener");
        Whitebox.invokeMethod(mECallStatusListenerObject, "onECallStatusChanged", mEeCallStatus);
    }
}
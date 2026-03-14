package com.mitsubishielectric.ahu.app.climate.domain.model;


import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.ScreenConfig;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;

import org.junit.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ComponentName.class, IBinder.class, ScreenConfig.class, ExternalInputKeyManager.class,
        ExtSrvManager.class, ExternalInputKeyServiceInterfaceManager.class, ClimatePropertyPool.class})
public class ExternalInputKeyServiceInterfaceManagerTest {

    @Mock
    ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager;

    /**
     * Instance of ScreenConfig.
     */
    @Mock
    ScreenConfig mScreenConfig;


    @Mock
    ClimatePropertyPool mClimatePropertyPool;

    @Mock
    IBinder mIBinder;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    @Mock
    ComponentName mComponentName;

    @Mock
    ExtSrvManager mExtSrvManager;

    @Mock
    ExternalInputKeyManager mExtKeyManager;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mExternalKeyInput;

    @Mock
    ServiceConnection mServiceConnection;
    
    @Before
    public void test_setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ClimatePropertyPool.class);
        Mockito.when(ClimatePropertyPool.getInstance()).thenReturn(mClimatePropertyPool);
        PowerMockito.mockStatic(ScreenConfig.class);
        Mockito.when(ScreenConfig.getInstance()).thenReturn(mScreenConfig);
        PowerMockito.mockStatic(ExtSrvManager.class);
        Mockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);

        suppress(constructor(IExternalInputKeyServiceListener.Stub.class));
        mExternalInputKeyServiceInterfaceManager = ExternalInputKeyServiceInterfaceManager.getInstance();
    }

    @Test
    public void test_getInstance() {
        Assert.assertNotNull(mExternalInputKeyServiceInterfaceManager);
    }

    @Test
    public void test_bindService() throws Exception {
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        mExternalInputKeyServiceInterfaceManager.bindService(mContext);
    }

    @Test
    public void test_bindService_null() throws Exception {
        Whitebox.setInternalState(mExternalInputKeyServiceInterfaceManager, "mExtSrvManager", mExtSrvManager);
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        when(mScreenConfig.isBackHkAllowed()).thenReturn(true);
        mExternalInputKeyServiceInterfaceManager.bindService(mContext);
    }

    @Test
    public void test_unSubscribeExternalKeyPress() {
        Whitebox.setInternalState(mExternalInputKeyServiceInterfaceManager, "mExtKeyManager", mExtKeyManager);
        mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
    }

    @Test
    public void test_subscribeExternalKeyPress() {
        Whitebox.setInternalState(mExternalInputKeyServiceInterfaceManager, "mExtKeyManager", mExtKeyManager);
        when(mScreenConfig.isBackHkAllowed()).thenReturn(true);
        mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
        Whitebox.setInternalState(mExternalInputKeyServiceInterfaceManager, "mExtKeyManager", (Object[]) null);
        mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
    }

    @Test
    public void test_onServiceConnected_null() {
        mExternalInputKeyServiceInterfaceManager.onServiceConnected(mComponentName, mIBinder);
    }
    
    @Test
    public void test_onServiceConnected() {
        Whitebox.setInternalState(mExternalInputKeyServiceInterfaceManager, "mExtKeyManager", mExtKeyManager);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        Mockito.when(ExternalInputKeyManager.getInstance()).thenReturn(mExtKeyManager);
        when(mScreenConfig.isBackHkAllowed()).thenReturn(true);
        when(mExtSrvManager.getService(Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(mIBinder);
        mExternalInputKeyServiceInterfaceManager.onServiceConnected(mComponentName, mIBinder);
    }

    @Test
    public void test_onServiceDisconnected() {
        mExternalInputKeyServiceInterfaceManager.onServiceDisconnected(mComponentName);
    }

    @Test
    public void test_onKeyCB() throws Exception {
        mExternalInputKeyServiceInterfaceManager.onKeyCB(1, 1, 1);
        mExternalInputKeyServiceInterfaceManager.onKeyCB(14, 1, 1);
    }

    @Test
    public void test_onKeyLongPressCB() throws Exception {
        mExternalInputKeyServiceInterfaceManager.onKeyLongPressCB(1);
    }

    @Test
    public void test_onKeyShortPressCB() throws Exception {
        mExternalInputKeyServiceInterfaceManager.onKeyShortPressCB(1);
    }

    @Test
    public void test_unBindService() {
        Whitebox.setInternalState(mExternalInputKeyServiceInterfaceManager, "mContext", mContext);
        Whitebox.setInternalState(mExternalInputKeyServiceInterfaceManager, "mExtServiceBindStatus", true);
        mExternalInputKeyServiceInterfaceManager.unBindService();
    }

    @Test
    public void test_handleBackKey() {
        Whitebox.setInternalState(mExternalInputKeyServiceInterfaceManager, "mExternalKeyInput", mExternalKeyInput);
        mExternalInputKeyServiceInterfaceManager.handleBackKey(2);
        mExternalInputKeyServiceInterfaceManager.handleBackKey(0);
    }
}
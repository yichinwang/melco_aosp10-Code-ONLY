/**
 * @file       ExternalInputKeyServiceInterfaceManagerTest.java
 * @brief      This file contains test implementation of ExternalInputKeyServiceInterfaceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Sumesh
 */
package com.mitsubishielectric.ahu.app.vehicle.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut.VehicleControlsShortcutModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({VehicleMainModel.class, LogUtility.class, VehicleTripServiceInterfaceManager.class,
        ExtSrvManager.class, KeyPriorityPair.class, IExternalInputKeyServiceListener.Stub.class,
        SystemSettingsInterfaceManager.class, VsmServiceInterfaceManager.class,
        ExternalInputKeyServiceInterfaceManager.class,VehicleSettingsPropertyPool.class,ScreenResolution.class})
public class ExternalInputKeyServiceInterfaceManagerTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();

    /**
     * Variable to store the LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to store the ExternalInputKeyManager.
     */
    @Mock
    ExternalInputKeyManager mExtKeyManager;

    /**
     * Variable to store the mVehicleSettingsPropertyPool.
     */
    @Mock
    VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * Variable to store the VehicleTripPropertyPool.
     */
    @Mock
    VehicleTripPropertyPool mVehicleTripPropertyPool;

    /**
     * Variable to store the VehicleSettingsProperty.
     */
    @Mock
    VehicleSettingsProperty mExternalInputKey;

    /**
     * Variable to store the VehicleTripProperty.
     */
    @Mock
    VehicleTripProperty mTripExternalInputKey;

    /**
     * Variable to store the VehicleMainModel.
     */
    @Mock
    VehicleMainModel mVehicleMainModel;

    /**
     * Variable to store the VehicleMainModel.
     */
    @Mock
    Context mContext;

    /**
     * Variable to store the ExtSrvManager.
     */
    @Mock
    ExtSrvManager mExtSrvManager;

    @Mock
    KeyPriorityPair mKeyPriorityPair;

    /**
     * Instance of VehicleControlsShortcutModel.
     */
    @Mock
    VehicleControlsShortcutModel mVehicleControlsShortcutModel;

    /**
     * Variable to store the ExternalInputKeyServiceInterfaceManager.
     */
    ExternalInputKeyServiceInterfaceManager externalInputKeyServiceInterfaceManager;



    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = externalInputKeyServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(externalInputKeyServiceInterfaceManager, value);
    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        suppress(constructor(IExternalInputKeyServiceListener.Stub.class));
        PowerMockito.whenNew(KeyPriorityPair.class).withAnyArguments().thenReturn(mKeyPriorityPair);


        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
            .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(SystemSettingsInterfaceManager.class);
        SystemSettingsInterfaceManager mSystemSettingsInterfaceManager=PowerMockito.mock(SystemSettingsInterfaceManager.class);
        PowerMockito.when(SystemSettingsInterfaceManager.getInstance())
            .thenAnswer((Answer<SystemSettingsInterfaceManager>) invocation
                -> mSystemSettingsInterfaceManager);

        externalInputKeyServiceInterfaceManager= ExternalInputKeyServiceInterfaceManager.getInstance();

    }

    @Test
    public void testBindService() throws Exception {
        externalInputKeyServiceInterfaceManager.bindService(mContext);
    }

    /**
     * @brief Method to test bindService with ExtSrvManager not null.
     */
    @Test
    public void test_bindService_extSrvManagerNotNull() throws Exception {
        setPrivateField("mExtSrvManager", mExtSrvManager);
        externalInputKeyServiceInterfaceManager.bindService(mContext);
    }

    /**
     * @brief Method to test bindService with VehicleControlShortcutModel not null.
     */
    @Test
    public void test_bindService_vehicleControlShortcutModelNotNull() throws Exception {
        setPrivateField("mVehicleControlShortcutModel", mVehicleControlsShortcutModel);
        externalInputKeyServiceInterfaceManager.bindService(mContext);
    }

    /**
     * @brief Method to test unSubscribeExternalKeyPress.
     */
    @Test
    public void test_unSubscribeExternalKeyPress() throws Exception {
        setPrivateField("mExtKeyManager", mExtKeyManager);
        externalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
    }

    /**
     * @brief Method to test unSubscribeExternalKeyPress.
     */
    @Test
    public void test_unSubscribeExternalKeyPress_extKeyManagerNull() throws Exception {
        externalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
    }

    /**
     * @brief Method to test subscribeExternalKeyPress.
     */
    @Test
    public void test_subscribeExternalKeyPress() throws Exception {
        Field ExtKeyManager=externalInputKeyServiceInterfaceManager.getClass().getDeclaredField("mExtKeyManager");
        ExtKeyManager.setAccessible(true);
        ExtKeyManager.set(externalInputKeyServiceInterfaceManager,mExtKeyManager);
        setPrivateField("mTuneKnobSubscribed", false);
        setPrivateField("mPageSelected",  0);
        externalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
    }

    /**
     * @brief Method to test onServiceConnected.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        when(mVehicleMainModel.isVehicleHmiOpen()).thenReturn(true);


        PowerMockito.when(ExtSrvManager.getInstance())
            .thenAnswer((Answer<ExtSrvManager>) invocation
                -> mExtSrvManager);
        externalInputKeyServiceInterfaceManager.onServiceConnected(null, null);
    }

    /**
     * @brief Method to test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        externalInputKeyServiceInterfaceManager.onServiceDisconnected(null);
    }

    /**
     * @brief Method to test onKeyCB.
     */
    @Test
    public void test_onKeyCB() throws Exception {
        setPrivateField("mScreenSelected", 33);
        int key[] = {0, 2, 2, 14, 14};
        int tuneKnobScrollOffset [] = {1, 2, -1, 2, 6};
        for (int i = 0; i < key.length; i++) {
            externalInputKeyServiceInterfaceManager.onKeyCB(key[i], tuneKnobScrollOffset[i], 0);
        }
    }

    /**
     * @brief Method to test onKeyLongPressCB.
     */
    @Test
    public void test_onKeyLongPressCB() throws Exception {
        externalInputKeyServiceInterfaceManager.onKeyLongPressCB(0);
    }

    /**
     * @brief Method to test unBindService.
     */
    @Test
    public void test_unBindService() throws Exception {
        setPrivateField("mExtServiceBindStatus",true);
        externalInputKeyServiceInterfaceManager.unBindService(mContext);
    }

    /**
     * @brief Method to test onKeyShortPressCB method.
     */
    @Test
    public void test_onKeyShortPressCB() throws Exception {
        externalInputKeyServiceInterfaceManager.onKeyShortPressCB(1);
    }

    /**
     * @brief Method to test setPageSelected method.
     */
    @Test
    public void test_setPageSelected() throws Exception {
        externalInputKeyServiceInterfaceManager.setPageSelected(1);
    }

    /**
     * @brief Method to test setHardKeyBackPress method.
     */
    @Test
    public void test_setHardKeyBackPress() throws Exception {
        externalInputKeyServiceInterfaceManager.setHardKeyBackPress(1);
    }

    /**
     * @brief Method to test subscribeBackKeyPress method.
     */
    @Test
    public void test_subscribeBackKeyPress() throws Exception {
        setPrivateField("mContext", mContext);

        PowerMockito.mockStatic(ScreenResolution.class);
        ScreenResolution screenResolution= PowerMockito.mock(ScreenResolution.class);
        //setPrivateField("screenResolution", screenResolution);
       // whenNew(ScreenResolution.class).withAnyArguments().thenReturn(screenResolution);
        //when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        PowerMockito.when(ScreenResolution.getInstance(mContext))
            .thenAnswer((Answer<ScreenResolution>) invocation
                -> screenResolution);
        externalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
    }

    /**
     * @brief Method to test getScreenSize method.
     */
    @Test
    public void test_getScreenSize() throws Exception {
    }

    /**
     * @brief Method to test unSubScribeBackPress method.
     */
    @Test
    public void test_unSubScribeBackPress() throws Exception {
        externalInputKeyServiceInterfaceManager.unSubScribeBackPress();
    }

    /**
     * @brief Method to test unSubScribeBackPress method ExtKeyManager not null.
     */
    @Test
    public void test_unSubScribeBackPress_extKeyManagerNotNull() throws Exception {
        setPrivateField("mExtKeyManager", mExtKeyManager);
        externalInputKeyServiceInterfaceManager.unSubScribeBackPress();
    }

    /**
     * @brief Method to test addMainModelNotifyListener method.
     */
    @Test
    public void test_addMainModelNotifyListener() throws Exception {
        externalInputKeyServiceInterfaceManager.addMainModelNotifyListener(mVehicleControlsShortcutModel);
    }

    /**
     * @brief Method to test addMainModelNotifyListener method.
     */
    @Test
    public void test_addMainModelNotifyListener_with_parameter_vehicleMainModel() throws Exception {
        externalInputKeyServiceInterfaceManager.addMainModelNotifyListener(mVehicleMainModel);
    }
}

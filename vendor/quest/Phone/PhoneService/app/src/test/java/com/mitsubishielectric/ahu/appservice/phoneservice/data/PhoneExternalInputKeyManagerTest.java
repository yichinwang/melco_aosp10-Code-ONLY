/**
 * @file      PhoneExternalInputKeyManagerTest.java
 * @brief     Test class for PhoneExternalInputKeyManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.Context;
import android.os.Message;

import com.fca.uconnectservice.IRestoreStatusCallback;
import com.mitsubishielectric.ahu.appservice.phoneservice.PhoneService;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.NotNull;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.notNull;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

/**
 * @brief This class includes JUNIT testcase for PhoneExternalInputKeyManager
 *         and all its related methods
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({ PhoneExternalInputKeyManager.class, ExternalInputKeyManager.class, PhoneServiceUtilities.class,
        KeyPriorityPair.class, EKey.class, MLog.class, PhoneServiceManager.class, VehicleConfigManager.class})
@Config(manifest= Config.NONE)
public class PhoneExternalInputKeyManagerTest {

    /**
     * Instance of PowerMockRule.
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of the PhoneExternalInputKeyManager
     */
    @Mock
    PhoneExternalInputKeyManager sInstance;

    /**
     * Instance of the KeyPriorityPair
     */
    @Mock
    KeyPriorityPair mKeyPriorityPair;

    /**
     * Instance of the KeyPriorityPair
     */
    @Mock
    EKey mEKey;

    @Mock
    MLog mLog;

    /**
     * Instance of Context class.
     */
    @Mock
    Context mContext;

    /**
     * Instance of the LogUtility
     */
    @Mock
    LogUtility mLogerInstance;

    /**
     * Instance of the IHardKeyListener
     */
    @Mock
    PhoneExternalInputKeyManager.IHardKeyListener mListener;

    /**
     * Instance of the ExternalInputKeyManager
     */
    @Mock
    ExternalInputKeyManager mInstance;

    /**
     * Instance of the PhoneHardkeySubscribeManager
     */
    @Mock
    PhoneHardkeySubscribeManager mPhoneHardkeySubscribeManager;

    /**
     * Instance of the List DeviceData
     */
    @Mock
    List<DeviceData> mConnectedDeviceList = new ArrayList<>();

    @Mock
    PhoneServiceManager mPhoneServiceManager;

    /**
     * Instance of the PhoneExternalInputKeyManager
     */
    @InjectMocks
    PhoneExternalInputKeyManager phoneExternalInputKeyManager;

    /**
     * Instance of VehicleConfigManager class.
     */
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Object of the PhoneHardkeyState
     */
    Object mPhoneHardkeyState;

    /**
     * Object of the ExternalInputKeyListener
     */
    Object mExternalInputKeyListener;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data." +
                "PhoneExternalInputKeyManager$ExternalInputKeyListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneExternalInputKeyManager.class);
        constructor.setAccessible(true);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mVehicleConfigManager = mock(VehicleConfigManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);


        //"TODO: To be checked whether this logic is required for any test-cases."
        //IExternalInputKeyServiceListener.Stub innerClass1 = (IExternalInputKeyServiceListener.Stub) Mockito.mock(
        //Class.forName(PhoneExternalInputKeyManager.class.getName() + "$ExternalInputKeyListener"));
        PowerMockito.mockStatic(PhoneServiceManager.class);
        Mockito.when(PhoneServiceManager.getInstance(mContext)).thenReturn(mPhoneServiceManager);
        PowerMockito.whenNew(innerClass).withNoArguments().thenReturn(null);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        when(ExternalInputKeyManager.getInstance()).thenReturn(mInstance);
        PowerMockito.whenNew(ExternalInputKeyManager.class).withAnyArguments().thenReturn(mInstance);
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        phoneExternalInputKeyManager = PhoneExternalInputKeyManager.getInstance(mContext);
        mPhoneHardkeyState = createInnerClassobject("PhoneHardkeyState");
        mInstance = mock(ExternalInputKeyManager.class);
        Field instance = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        instance.setAccessible(true);
        instance.set(phoneExternalInputKeyManager, mInstance);

    }

    /**
     * @brief Test case for GetInstance
     */
    @Test
    public void test_getInstance() throws Exception {
        PhoneExternalInputKeyManager result = PhoneExternalInputKeyManager.getInstance(mContext);
        Assert.assertEquals(phoneExternalInputKeyManager, result);
    }

    /**
     * @brief Test case for setHardKeyListener
     * @throws Exception
     */
    @Test
    public void test_setHardKeyListener() throws Exception {
        phoneExternalInputKeyManager.setHardKeyListener(mListener);
    }

    /**
     * @brief Test case for registerHardKeyInputs
     * @throws Exception
     */
    @Test
    public void test_registerHardKeyInputs() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.WL;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);
        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);
        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        phoneExternalInputKeyManager.registerHardKeyInputs();
    }

    /**
     * @brief Test case for registerHardKeyInputs with Instance null.
     * @throws Exception
     */
    @Test
    public void test_registerHardKeyInputs_instancenull() throws Exception {
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, null);
        phoneExternalInputKeyManager.registerHardKeyInputs();
    }

    /**
     * @brief Test case for unregisterHardKeyInputs
     * @throws Exception
     */
    @Test
    public void test_unregisterHardKeyInputs() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.WL;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);
        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);
        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        phoneExternalInputKeyManager.unregisterHardKeyInputs();
    }

    /**
     * @brief Test case for unregisterHardKeyInputs with Instance null.
     * @throws Exception
     */
    @Test
    public void test_unregisterHardKeyInputs_instancenull() throws Exception {
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, null);
        phoneExternalInputKeyManager.unregisterHardKeyInputs();
    }

    /**
     * @brief Test case for unregisterTelKeyInputs
     * @throws Exception
     */
    @Test
    public void test_unregisterTelKeyInputs() throws Exception {
        phoneExternalInputKeyManager.unregisterTelKeyInputs();
    }

    /**
     * @brief Test case for unregisterTelKeyInputs with Instance not null
     * @throws Exception
     */
    @Test
    public void test_unregisterTelKeyInputs_instanceNotnull() throws Exception {
        ExternalInputKeyManager externalInputKeyManager = mock(ExternalInputKeyManager.class);
        when(ExternalInputKeyManager.getInstance()).thenReturn(externalInputKeyManager);
        phoneExternalInputKeyManager.unregisterTelKeyInputs();
    }

    /**
     * @brief Test case for subscribeBackButtonHk
     * @throws Exception
     */
    @Test
    public void test_subscribeBackButtonHk() throws Exception {
        KeyPriorityPair keyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(keyPriorityPair);
        phoneExternalInputKeyManager.subscribeBackButtonHk();
    }

    /**
     * @brief Test case for subscribeBackButtonHk with Instance null
     * @throws Exception
     */
    @Test
    public void test_subscribeBackButtonHk_instanceNull() throws Exception {
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, null);
        phoneExternalInputKeyManager.subscribeBackButtonHk();
    }

    /**
     * @brief Test case for unSubscribeButtonHk
     * @throws Exception
     */
    @Test
    public void test_unSubscribeButtonHk() throws Exception {
        phoneExternalInputKeyManager.unSubscribeButtonHk();
    }

    /**
     * @brief Test case for unSubscribeButtonHk with Instance null
     * @throws Exception
     */
    @Test
    public void test_unSubscribeButtonHk_instanceNull() throws Exception {
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, null);
        phoneExternalInputKeyManager.unSubscribeButtonHk();
    }

    /**
     * @brief Test case for setCallVrActiveStatus
     * @throws Exception
     */
    @Test
    public void test_setCallVrActiveStatus() throws Exception {
        phoneExternalInputKeyManager.setCallVrActiveStatus(true);
    }

    /**
     * @brief Test case for unregisterTuneKnobScroll when priority is not Phone or Call
     * @throws Exception
     */
    @Test
    public void test_unregisterTuneKnobScroll_priorityNotPhoneOrCall() throws Exception {
        ExternalInputKeyManager externalInputKeyManager = mock(ExternalInputKeyManager.class);
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, externalInputKeyManager);
        phoneExternalInputKeyManager.unregisterTuneKnobScroll(51);
    }

    /**
     * @brief Test case for unregisterTuneKnobScroll with Instance null.
     * @throws Exception
     */
    @Test
    public void test_unregisterTuneKnobScroll_instancenull() throws Exception {
        int priority = PhoneServiceConstants.TUNE_KNOB_PHONE_PRIORITY;
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, null);
        phoneExternalInputKeyManager.unregisterTuneKnobScroll(priority);
    }

    /**
     * @brief Test case for registerVrLongPress
     * @throws Exception
     */
    @Test
    public void test_registerVrLongPress() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.RENEGADE;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        Method privateMethod = null;
        privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod("registerVrLongPress");
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager);
    }

    /**
     * @brief Test case for registerVrLongPress Instance null.
     * @throws Exception
     */
    @Test
    public void test_registerVrLongPress_instancenull() throws Exception {
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, null);

        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod("registerVrLongPress");
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager);
    }

    /**
     * @brief Test case for unregisterVrLongPress
     * @throws Exception
     */
    @Test
    public void test_unregisterVrLongPress() throws Exception {
        /*String vehicleModel = PhoneServiceConstants.VehicleModel.RENEGADE;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);*/

        Method privateMethod = null;
        privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod("unregisterVrLongPress");
        privateMethod.setAccessible(true);
        /*VCString vehicleModelValue = new VCString();
        Mockito.when(VehicleConfigManager.getInstance().getString(PhoneServiceConstants.PROXY_VEHICLE_MODEL,
                vehicleModelValue)).thenReturn(0);*/
        privateMethod.invoke(phoneExternalInputKeyManager);
    }

    /**
     * @brief Test case for unregisterVrLongPress with Instance null
     * @throws Exception
     */
    @Test
    public void test_unregisterVrLongPress_instancenull() throws Exception {
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, null);

        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod("unregisterVrLongPress");
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager);
    }

    /**
     * @brief Test case for subscribeMediaSwcKeys
     * @throws Exception
     */
    @Test
    public void test_subscribeMediaSwcKeys() throws Exception {
        KeyPriorityPair keyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(keyPriorityPair);
        phoneExternalInputKeyManager.subscribeMediaSwcKeys();
    }

    /**
     * @brief Test case for unsubscribeMediaSwcKeys
     * @throws Exception
     */
    @Test
    public void test_unsubscribeMediaSwcKeys() throws Exception {
        phoneExternalInputKeyManager.unsubscribeMediaSwcKeys();
    }

    /**
     * @brief Test case for unsubscribePhoneVrKeys
     * @throws Exception
     */
    @Test
    public void test_unsubscribePhoneVrKeys() throws Exception {
        phoneExternalInputKeyManager.unsubscribePhoneVrKeys();
    }

    /**
     * @brief Test case for unsubscribePhoneVrKeys
     * @throws Exception
     */
    @Test
    public void test_subscribePhoneVrKeys() throws Exception {
        phoneExternalInputKeyManager.subscribePhoneVrKeys();
    }

    /**
     * @brief Test case for unsubscribePhonePickUpKeys
     * @throws Exception
     */
    @Test
    public void test_unsubscribePhonePickUpKeys() throws Exception {
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(mContext)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.isCallAvailable()).thenReturn(false);
        when(PhoneServiceUtilities.isDtOrHdccHybridAlexaVariant(mContext)).thenReturn(true);
        when(PhoneServiceUtilities.isDt25AlexaVariant(mContext)).thenReturn(true);
        phoneExternalInputKeyManager.unsubscribePhonePickUpKeys();
    }

    /**
     * @brief Test case for registerMediaHardKeyInputs
     * @throws Exception
     */
    @Test
    public void test_registerMediaHardKeyInputs() throws Exception {
        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);
        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        phoneExternalInputKeyManager.registerMediaHardKeyInputs();
    }

    /**
     * @brief Test case for registerMediaHardKeyInputs with Instance null
     * @throws Exception
     */
    @Test
    public void test_registerMediaHardKeyInputs_instancenull() throws Exception {
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, null);
        phoneExternalInputKeyManager.registerMediaHardKeyInputs();
    }

    /**
     * @brief Test case for updateVrLongPressSubscription
     * @throws Exception
     */
    @Test
    public void test_updateVrLongPressSubscription() throws Exception {
        Field field = PhoneExternalInputKeyManager.class.getDeclaredField("mIsAnyProjectionActive");
        field.setAccessible(true);
        field.set(phoneExternalInputKeyManager, false);
        phoneExternalInputKeyManager.updateVrLongPressSubscription();
    }

    /**
     * @brief Test case for updateVrLongPressSubscription when mIsAnyProjectionActive is true
     * @throws Exception
     */
    @Test
    public void test_updateVrLongPressSubscription_mIsAnyProjectionActiveTrue() throws Exception {
        Field field = PhoneExternalInputKeyManager.class.getDeclaredField("mIsAnyProjectionActive");
        field.setAccessible(true);
        field.set(phoneExternalInputKeyManager, true);
        phoneExternalInputKeyManager.updateVrLongPressSubscription();
    }


    /**
     * @brief Private method to create Object for  InnerClass of IpcPhoneServiceManager
     */
    private Object createInnerClassobject(String innerClassName) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice." +
                "phoneservice.data.PhoneExternalInputKeyManager$"+innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneExternalInputKeyManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(phoneExternalInputKeyManager);
    }

    /**
     * @brief Test case for getVrSubscriptionPriority
     * @throws Exception
     */
    @Test
    public void test_getVrSubscriptionPriority() throws Exception {
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("getVrSubscriptionPriority");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState);
    }

    /**
     * @brief Test case for getPhoneSubscriptionPriority
     * @throws Exception
     */
    @Test
    public void test_getPhoneSubscriptionPriority() throws Exception {
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("getPhoneSubscriptionPriority");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState);
    }

    /**
     * @brief Test case for setPhoneSubscriptionPriority
     * @throws Exception
     */
    @Test
    public void test_setPhoneSubscriptionPriority() throws Exception {
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("setPhoneSubscriptionPriority", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, 1);
    }

    /**
     * @brief Test case for setVrSubscriptionPriority
     * @throws Exception
     */
    @Test
    public void test_setVrSubscriptionPriority() throws Exception {
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("setVrSubscriptionPriority",
                int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, 0);
    }

    /**
     * @brief  test case for setProxiNaviPresenceEnabled.
     */
    @Test
    public void test_setProxiNaviPresenceEnabled() throws Exception {
        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod("setProxiNaviPresenceEnabled", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager, true);
    }

    /**
     * @brief  test case for isProxiNaviPresenceEnabled.
     */
    @Test
    public void test_isProxiNaviPresenceEnabled() throws Exception {
        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod("isProxiNaviPresenceEnabled");
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager);
    }

    /**
     * @brief  test case for getConnectedDeviceList.
     */
    @Test
    public void test_getConnectedDeviceList() throws Exception {
        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod("getConnectedDeviceList");
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager);
        privateMethod.invoke(phoneExternalInputKeyManager);
    }

    /**
     * @brief  test case for notifyVehicleInfo.
     */
    @Test
    public void test_notifyVehicleInfo() throws Exception {
        phoneExternalInputKeyManager.notifyVehicleInfo();
    }

    /**
     * @brief Test case for getTelSubscriptionPriority
     * @throws Exception
     */
    @Test
    public void test_getTelSubscriptionPriority() throws Exception {
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("getTelSubscriptionPriority");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState);
    }

    /**
     * @brief Test case for setTelSubscriptionPriority
     * @throws Exception
     */
    @Test
    public void test_setTelSubscriptionPriority() throws Exception {
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("setTelSubscriptionPriority", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, 0);
    }

    /**
     * @brief Test case for getPickUpHybridSubscriptionPriority
     * @throws Exception
     */
    @Test
    public void test_getPickUpHybridSubscriptionPriority() throws Exception {
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("getPickUpHybridSubscriptionPriority");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState);
    }

    /**
     * @brief Test case for setPickUpHybridSubscriptionPriority
     * @throws Exception
     */
    @Test
    public void test_setPickUpHybridSubscriptionPriority() throws Exception {
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("setPickUpHybridSubscriptionPriority", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, 1);
    }

    /**
     * @brief Test case for getMediaKeySubscriptionPriority
     * @throws Exception
     */
    @Test
    public void test_getMediaKeySubscriptionPriority() throws Exception {
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("getMediaKeySubscriptionPriority");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState);
    }

    /**
     * @brief Test case for setMediaKeySubscriptionPriority
     * @throws Exception
     */
    @Test
    public void test_setMediaKeySubscriptionPriority() throws Exception {
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("setMediaKeySubscriptionPriority",
                int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, 0);
    }

    /**
     * @brief Test case for subscribe
     * @throws Exception
     */
    @Test
    public void test_subscribe() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.RENEGADE;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(EKey.class).withNoArguments().thenReturn(mEKey);
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("subscribe", int.class, int.class);
        privateMethod.setAccessible(true);
        /*int[]arr = {PhoneServiceConstants.KEY_TYPE_TEL, PhoneServiceConstants.KEY_TYPE_VR,
                PhoneServiceConstants.KEY_TYPE_MEDIA};*/
        /*VCString vehicleModelValue = new VCString();
        Mockito.when(VehicleConfigManager.getInstance().getString(PhoneServiceConstants.PROXY_VEHICLE_MODEL,
                vehicleModelValue)).thenReturn(0);*/

        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_TEL, 0);
    }

    /**
     * @brief Test case for subscribe with key type VR with  STRADA vehicle model.
     * @throws Exception
     */
    @Test
    public void test_subscribe_withKeyTypeVRNotRenagade() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.STRADA;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        Field isAnyProjectionActiveField = phoneExternalInputKeyManager.getClass().getDeclaredField("mIsAnyProjectionActive");
        isAnyProjectionActiveField.setAccessible(true);
        isAnyProjectionActiveField.set(phoneExternalInputKeyManager, false);

        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(EKey.class).withNoArguments().thenReturn(mEKey);
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("subscribe", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_VR, 0);

    }

    /**
     * @brief Test case for subscribe with key type VR and Renegade vehicle model
     * @throws Exception
     */
    @Test
    public void test_subscribe_withKeyTypeVRRenagade() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.RENEGADE;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        Field isAnyProjectionActiveField = phoneExternalInputKeyManager.getClass().getDeclaredField("mIsAnyProjectionActive");
        isAnyProjectionActiveField.setAccessible(true);
        isAnyProjectionActiveField.set(phoneExternalInputKeyManager, false);

        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);

        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(EKey.class).withNoArguments().thenReturn(mEKey);
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("subscribe", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_VR, 0);

    }

    /**
     * @brief Test case for subscribe with key type Media and Renegade vehicle model
     * @throws Exception
     */
    @Test
    public void test_subscribe_withKeyTypeMediaRenagade() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.RENEGADE;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        Field isAnyProjectionActiveField = phoneExternalInputKeyManager.getClass().getDeclaredField("mIsAnyProjectionActive");
        isAnyProjectionActiveField.setAccessible(true);
        isAnyProjectionActiveField.set(phoneExternalInputKeyManager, false);

        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);

        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(EKey.class).withNoArguments().thenReturn(mEKey);
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("subscribe", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_MEDIA_SWC, 0);

    }

    /**
     * @brief Test case for subscribe with key type Media
     * @throws Exception
     */
    @Test
    public void test_subscribe_withKeyTypeMedia() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.RENEGADE;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        Field isAnyProjectionActiveField = phoneExternalInputKeyManager.getClass().getDeclaredField("mIsAnyProjectionActive");
        isAnyProjectionActiveField.setAccessible(true);
        isAnyProjectionActiveField.set(phoneExternalInputKeyManager, false);

        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);

        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(EKey.class).withNoArguments().thenReturn(mEKey);
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("subscribe", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_MEDIA, 0);
    }

    /**
     * @brief Test case for subscribe with key type Back HK
     * @throws Exception
     */
    @Test
    public void test_subscribe_withKeyTypeBackHk() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.RENEGADE;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        Field isAnyProjectionActiveField = phoneExternalInputKeyManager.getClass().getDeclaredField("mIsAnyProjectionActive");
        isAnyProjectionActiveField.setAccessible(true);
        isAnyProjectionActiveField.set(phoneExternalInputKeyManager, false);

        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);

        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(EKey.class).withNoArguments().thenReturn(mEKey);
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("subscribe", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_BACK_HK, 0);
    }

    /**
     * @brief Test case for subscribe with key type Back HK
     * @throws Exception
     */
    @Test
    public void test_subscribe_withKeyTypePhone() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.RENEGADE;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        Field isAnyProjectionActiveField = phoneExternalInputKeyManager.getClass().getDeclaredField("mIsAnyProjectionActive");
        isAnyProjectionActiveField.setAccessible(true);
        isAnyProjectionActiveField.set(phoneExternalInputKeyManager, false);

        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);

        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(EKey.class).withNoArguments().thenReturn(mEKey);
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("subscribe", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_PHONE, 0);
    }

    /**
     * @brief Test case for unsubscribe.
     * @throws Exception
     */
    @Test
    public void test_unsubscribe() throws Exception {
        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        String vehicleModel = PhoneServiceConstants.VehicleModel.WL;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);
        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);
        Method privateMethod = null;
        privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("unsubscribe", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_TEL);
    }

    /**
     * @brief Test case for unsubscribe with key type VR
     * @throws Exception
     */
    @Test
    public void test_unsubscribe_withKeyTypeVR()throws Exception {
        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        String vehicleModel = PhoneServiceConstants.VehicleModel.WL;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);
        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);
        Method privateMethod = null;
        privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("unsubscribe", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_VR);
    }

    /**
     * @brief Test case for unsubscribe with key type Media
     * @throws Exception
     */
    @Test
    public void test_unsubscribe_withKeyTypeMedia()throws Exception {
        Method privateMethod = null;
        privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("unsubscribe", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_MEDIA);
    }

    /**
     * @brief Test case for unsubscribe with key type Media SWC
     * @throws Exception
     */
    @Test
    public void test_unsubscribe_withKeyTypeMediaSwc()throws Exception {
        Method privateMethod = null;
        privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("unsubscribe", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_MEDIA_SWC);
    }

    /**
     * @brief Test case for unsubscribe with key type Back HK
     * @throws Exception
     */
    @Test
    public void test_unsubscribe_withKeyTypeBackHK()throws Exception {
        Method privateMethod = null;
        privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("unsubscribe", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_BACK_HK);
    }

    /**
     * @brief Test case for unsubscribe with key type Phone
     * @throws Exception
     */
    @Test
    public void test_unsubscribe_withKeyTypePhone()throws Exception {
        Method privateMethod = null;
        privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("unsubscribe", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_PHONE);
    }

    /**
     * @brief Test case for unregisterMediaHardKeyInputs.
     * @throws Exception
     */
    @Test
    public void test_unregisterMediaHardKeyInputs() throws Exception {
        ExternalInputKeyManager externalInputKeyManager = mock(ExternalInputKeyManager.class);
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, externalInputKeyManager);
        phoneExternalInputKeyManager.unregisterMediaHardKeyInputs();
    }

    /**
     * @brief Test case for unregisterMediaHardKeyInputs with Instance null.
     * @throws Exception
     */
    @Test
    public void test_unregisterMediaHardKeyInputs_instancenull() throws Exception {
        Field externalInputManagerField = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        externalInputManagerField.setAccessible(true);
        externalInputManagerField.set(phoneExternalInputKeyManager, null);
        phoneExternalInputKeyManager.unregisterMediaHardKeyInputs();
    }

    /**
     * @brief Test case for setActiveProjectionStatus.
     * @throws Exception
     */
    @Test
    public void test_setActiveProjectionStatus() throws Exception {
        phoneExternalInputKeyManager.setActiveProjectionStatus(true);
    }

    /**
     * @brief Test case for setTuneSubscriptionPriority.
     * @throws Exception
     */
    @Test
    public void test_setTuneSubscriptionPriority() throws Exception {
        phoneExternalInputKeyManager.setTuneSubscriptionPriority(1);
    }

    /**
     * @brief Test case for getTuneSubscriptionPriority.
     * @throws Exception
     */
    @Test
    public void test_getTuneSubscriptionPriority() throws Exception {
        phoneExternalInputKeyManager.getTuneSubscriptionPriority();
    }

    /**
     * @brief Test case for unSubscribeVrKey.
     * @throws Exception
     */
    @Test
    public void test_unSubscribeVrKey() throws Exception {
        phoneExternalInputKeyManager.unSubscribeVrKey();
    }

    /**
     * @brief Test case for unSubscribePickUpKey.
     * @throws Exception
     */
    @Test
    public void test_unSubscribePickUpKey() throws Exception {
        phoneExternalInputKeyManager.unSubscribePickUpKey();
    }

    /**
     * @brief Test case for subscribeAnswerKey.
     * @throws Exception
     */
    @Test
    public void test_subscribeKey() throws Exception {
        KeyPriorityPair keyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(keyPriorityPair);
        phoneExternalInputKeyManager.subscribeKey(5, 0);
    }

    /**
     * @brief Test case for subscribeSharedKey.
     * @throws Exception
     */
    @Test
    public void test_subscribeSharedKey() throws Exception {
        phoneExternalInputKeyManager.subscribeSharedKey(5, 0);
    }

    /**
     * @brief Test case for subscribeSharedKey with Key Type VR.
     * @throws Exception
     */
    @Test
    public void test_subscribeSharedKey_withKeyTypeVr() throws Exception {
        phoneExternalInputKeyManager.subscribeSharedKey(2, 0);
    }

    /**
     * @brief Test case for subscribeSharedKey with Key Type VR and priority 120.
     * @throws Exception
     */
    @Test
    public void test_subscribeSharedKey_withKeyTypeVrPriority() throws Exception {
        KeyPriorityPair keyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(keyPriorityPair);
        phoneExternalInputKeyManager.subscribeSharedKey(2, 120);
    }

    /**
     * @brief Test case for subscribeSharedKey with Key Type Tel.
     * @throws Exception
     */
    @Test
    public void test_subscribeSharedKey_withKeyTypeTel() throws Exception {
        phoneExternalInputKeyManager.subscribeSharedKey(1, 0);

    }

    /**
     * @brief Test case for subscribeSharedKey with Key Type Tel and priority 120.
     * @throws Exception
     */
    @Test
    public void test_subscribeSharedKey_withKeyTypeTelPriority() throws Exception {
        KeyPriorityPair keyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(keyPriorityPair);
        phoneExternalInputKeyManager.subscribeSharedKey(1, 120);
    }

    /**
     * @brief Test case for unsubscribeSharedKey.
     * @throws Exception
     */
    @Test
    public void test_unsubscribeSharedKey() throws Exception {
        phoneExternalInputKeyManager.unsubscribeSharedKey(0);
    }

    /**
     * @brief Test case for unsubscribeSharedKey with Key type VR.
     * @throws Exception
     */
    @Test
    public void test_unsubscribeSharedKey_withKeyTypeVr() throws Exception {
        phoneExternalInputKeyManager.unsubscribeSharedKey(2);
    }

    /**
     * @brief Test case for unsubscribeSharedKey with Key type TEL.
     * @throws Exception
     */
    @Test
    public void test_unsubscribeSharedKey_withKeyTypeTel() throws Exception {
        phoneExternalInputKeyManager.unsubscribeSharedKey(1);
    }

    /**
     * @brief Test case for unsubscribeKey.
     * @throws Exception
     */
    @Test
    public void test_unsubscribeKey() throws Exception {
        phoneExternalInputKeyManager.unsubscribeKey(1);
    }

    /**
     * @brief Test case for setConnectedDeviceList.
     * @throws Exception
     */
    @Test
    public void test_setConnectedDeviceList() throws Exception {
        phoneExternalInputKeyManager.setConnectedDeviceList(mConnectedDeviceList);
    }

    /**
     * @brief Test case for subscribe with key type ANSWER with  WL vehicle model.
     * @throws Exception
     */
    @Test
    public void test_subscribe_withKeyTypeAnswerWL() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.WL;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(EKey.class).withNoArguments().thenReturn(mEKey);
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("subscribe", int.class, int.class);
        privateMethod.setAccessible(true);
        VCString vehicleModelValue = new VCString();
        Mockito.when(VehicleConfigManager.getInstance().getString(PhoneServiceConstants.PROXY_VEHICLE_MODEL,
                vehicleModelValue)).thenReturn(0);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_TEL, 0);

    }

    /**
     * @brief Test case for subscribe with key type ANSWER with  other vehicle model.
     * @throws Exception
     */
    @Test
    public void test_subscribe_withKeyTypeAnswerNotWL() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.BEV;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        VCString vehicleModelValue = new VCString();
        Mockito.when(VehicleConfigManager.getInstance().getString(PhoneServiceConstants.PROXY_VEHICLE_MODEL,
                vehicleModelValue)).thenReturn(0);

        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(EKey.class).withNoArguments().thenReturn(mEKey);
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("subscribe", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_TEL, 0);

    }

    /**
     * @brief Test case for subscribe with key type VR and Renegade vehicle model
     * @throws Exception
     */
    @Test
    public void test_subscribe_withKeyTypeVR500BEV() throws Exception {
        String vehicleModel = PhoneServiceConstants.VehicleModel.BEV;
        Field vehicleModelField = phoneExternalInputKeyManager.getClass().getDeclaredField("mVehicleModel");
        vehicleModelField.setAccessible(true);
        vehicleModelField.set(phoneExternalInputKeyManager, vehicleModel);

        Field isAnyProjectionActiveField = phoneExternalInputKeyManager.getClass().getDeclaredField("mIsAnyProjectionActive");
        isAnyProjectionActiveField.setAccessible(true);
        isAnyProjectionActiveField.set(phoneExternalInputKeyManager, false);

        PowerMockito.whenNew(PhoneHardkeySubscribeManager.class).withNoArguments().thenReturn(mPhoneHardkeySubscribeManager);

        mKeyPriorityPair = mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(EKey.class).withNoArguments().thenReturn(mEKey);
        Method privateMethod = mPhoneHardkeyState.getClass().getDeclaredMethod("subscribe", int.class, int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneHardkeyState, PhoneServiceConstants.KEY_TYPE_VR, 0);

    }

    /**
     * @brief Test case for removeLongPressHardKeyRetry
     * @throws Exception
     */
    @Test
    public void test_removeLongPressHardKeyRetry() throws Exception {
        HardKeyData hardKeyData = Mockito.mock(HardKeyData.class);
        HashMap<Integer, HardKeyData> longPressHardKeyRunableHashMap = new HashMap<>();
        longPressHardKeyRunableHashMap.put(12,hardKeyData);

        Field field = phoneExternalInputKeyManager.getClass().getDeclaredField(
                "mLongPressHardKeyRunableHashMap");
        field.setAccessible(true);
        field.set(phoneExternalInputKeyManager, longPressHardKeyRunableHashMap);

        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod(
                "removeLongPressHardKeyRetry", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager, 12);
    }

    /**
     * @brief Test case for removeLongPressHardKeyRetry with hardKeyData null
     * @throws Exception
     */
    @Test
    public void test_removeLongPressHardKeyRetry_hardKeyDataNull() throws Exception {
        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod(
                "removeLongPressHardKeyRetry", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager, 12);
    }


    /**
     * @brief Test case for setLongPressHardKeyPressRunnable
     * @throws Exception
     */
    @Test
    public void test_setLongPressHardKeyPressRunnable() throws Exception {
        HardKeyData hardKeyData = Mockito.mock(HardKeyData.class);
        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod(
                "setLongPressHardKeyPressRunnable", HardKeyData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager, hardKeyData);
    }

    /**
     * @brief Test case for setLongPressHardKeyPressRunnable with hardKeyData null
     * @throws Exception
     */
    @Test
    public void test_setLongPressHardKeyPressRunnable_hardKeyDataNull() throws Exception {
        HardKeyData hardKeyData = null;
        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod(
                "setLongPressHardKeyPressRunnable", HardKeyData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager, hardKeyData);
    }

    /**
     * @brief Test case for removeShortHardKeyPressRunnable
     * @throws Exception
     */
    @Test
    public void test_removeShortHardKeyPressRunnable() throws Exception {
        HardKeyData hardKeyData = Mockito.mock(HardKeyData.class);
        HashMap<Integer, HardKeyData> shortPressHardKeyRunableHashMap = new HashMap<>();
        shortPressHardKeyRunableHashMap.put(12,hardKeyData);

        Field field = phoneExternalInputKeyManager.getClass().getDeclaredField(
                "mShortPressHardKeyRunableHashMap");
        field.setAccessible(true);
        field.set(phoneExternalInputKeyManager, shortPressHardKeyRunableHashMap);

        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod(
                "removeShortHardKeyPressRunnable", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager, 12);
    }

    /**
     * @brief Test case for setShortHardKeyPressRunnable with hardKeyData null
     * @throws Exception
     */
    @Test
    public void test_setShortHardKeyPressRunnable() throws Exception {
        HardKeyData hardKeyData = Mockito.mock(HardKeyData.class);
        HashMap<Integer, HardKeyData> shortPressHardKeyRunableHashMap = new HashMap<>();
        shortPressHardKeyRunableHashMap.put(12,hardKeyData);

        Field field = phoneExternalInputKeyManager.getClass().getDeclaredField(
                "mShortPressHardKeyRunableHashMap");
        field.setAccessible(true);
        field.set(phoneExternalInputKeyManager, shortPressHardKeyRunableHashMap);
        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod(
                "setShortHardKeyPressRunnable", HardKeyData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager, hardKeyData);
    }

    /**
     * @brief Test case for setShortHardKeyPressRunnable with hardKeyData null
     * @throws Exception
     */
    @Test
    public void test_setShortHardKeyPressRunnable_hardKeyDataNull() throws Exception {
        HardKeyData hardKeyData = null;
        Method privateMethod = phoneExternalInputKeyManager.getClass().getDeclaredMethod(
                "setShortHardKeyPressRunnable", HardKeyData.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(phoneExternalInputKeyManager, hardKeyData);
    }
}

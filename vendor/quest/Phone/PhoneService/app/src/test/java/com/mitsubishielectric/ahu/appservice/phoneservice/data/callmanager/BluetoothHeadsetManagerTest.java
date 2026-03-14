/**
 * @file BluetoothHeadsetManagerTest.java
 * @brief This file handles Voice recognition initiation.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Reshma C R
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.app.Application;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.IPersonalAccountCallBacks;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneExternalInputKeyManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


/**
 * @brief This class used to test Voice recognition initiation.
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({PhoneAudioManager.class, BluetoothHeadsetManager.class, PhoneServiceConstants.class, PhoneExternalInputKeyManager.class,
        ExternalInputKeyManager.class, PhoneServiceUtilities.class, PhoneServiceManager.class, KeyPriorityPair.class, PersonalAccountManager.class,
        SystemSettingsInterfaceManager.class, VehicleConfigManager.class})
public class BluetoothHeadsetManagerTest {


    /**
     * Instance of BluetoothHeadsetManager.
     */
    @InjectMocks
    BluetoothHeadsetManager mBluetoothHeadsetManager;

    /**
     * Instance of BluetoothDevice.
     */
    @Mock
    BluetoothDevice mBluetoothDevice;

    /**
     * Instance of Intent.
     */
    @Mock
    private Intent mIntent;
    /**
     * Instance of Bundle.
     */
    @Mock
    private Bundle mBundle;
    /**
     * Instance of Context.
     */
    @Mock
    private Context mContext;
    /**
     * Instance of IDeviceManagerServiceStatus.
     */
    @Mock
    IDeviceManagerServiceStatus mIDeviceServiceStatus;

    /**
     * Instance of DeviceConnectionListener
     */
    @Mock
    IDeviceManagerServiceStatus mDeviceConnectionListener;

    /**
     * Instance of BluetoothProfile.
     */
    @Mock
    private BluetoothProfile mBluetoothProfile;

    /**
     * Instance of IVrStatusTransfer.
     */
    @Mock
    private BluetoothHeadsetManager.IVrStatusTransfer mIVrStatusTransfer ;

    /**
     * Variable for VR status.
     */
    private int mVrStatus;
    /**
     * Application instance
     */
    private Application mApplication;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Instance of the ExternalInputKeyManager
     */
    @Mock
    ExternalInputKeyManager mInstance;

    /**
     * Instance of the PhoneExternalInputKeyManager
     */
    @InjectMocks
    PhoneExternalInputKeyManager phoneExternalInputKeyManager;

    /**
     * Object of the PhoneHardkeyState
     */
    Object mPhoneHardkeyState;

    /**
     * Instance of the KeyPriorityPair
     */
    @Mock
    KeyPriorityPair mKeyPriorityPair;

    /**
     * Instance of VehicleConfigManager class.
     */
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Instance of PowerMockRule.git add
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of PhoneServiceManager
     */
    @Mock
    private PhoneServiceManager mPhoneServiceManager;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception{
        mIVrStatusTransfer = PowerMockito.mock(BluetoothHeadsetManager.IVrStatusTransfer.class);
        mIDeviceServiceStatus = PowerMockito.mock(IDeviceManagerServiceStatus.class);
        mBluetoothDevice = PowerMockito.mock(BluetoothDevice.class);
        mApplication = RuntimeEnvironment.application;
        mContext = mApplication.getApplicationContext();

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data." +
                "PhoneExternalInputKeyManager$ExternalInputKeyListener");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneExternalInputKeyManager.class);
        constructor.setAccessible(true);
        PowerMockito.whenNew(innerClass).withNoArguments().thenReturn(null);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.when(ExternalInputKeyManager.getInstance()).thenReturn(mInstance);
        PowerMockito.whenNew(ExternalInputKeyManager.class).withAnyArguments().thenReturn(mInstance);
        PowerMockito.mockStatic(PhoneServiceUtilities.class);
        phoneExternalInputKeyManager = PhoneExternalInputKeyManager.getInstance(mContext);
        mPhoneHardkeyState = createInnerClassobject("PhoneHardkeyState");
        mInstance = PowerMockito.mock(ExternalInputKeyManager.class);
        Field instance = phoneExternalInputKeyManager.getClass().getDeclaredField("mInstance");
        instance.setAccessible(true);
        instance.set(phoneExternalInputKeyManager, mInstance);


        mBluetoothHeadsetManager = BluetoothHeadsetManager.getInstance(mApplication.getApplicationContext(), mIDeviceServiceStatus );
        Field BtDevice = BluetoothHeadsetManager.class.getDeclaredField("mBluetoothDevice");
        BtDevice.setAccessible(true);
        BtDevice.set(mBluetoothHeadsetManager, mBluetoothDevice);
        setBluetoothProfile();
        Field VrProxy = BluetoothHeadsetManager.class.getDeclaredField("mVrProxy");
        VrProxy.setAccessible(true);
        VrProxy.set(mBluetoothHeadsetManager, mBluetoothProfile);
        mVrStatus = PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED;
        Field vrStatus = BluetoothHeadsetManager.class.getDeclaredField("mVrStatus");
        vrStatus.setAccessible(true);
        vrStatus.set(mBluetoothHeadsetManager, mVrStatus);
        Field ivrStatusTransferField = BluetoothHeadsetManager.class.getDeclaredField("mIVrStatusTransfer");
        ivrStatusTransferField.setAccessible(true);
        ivrStatusTransferField.set(mBluetoothHeadsetManager, mIVrStatusTransfer);
        Field deviceServiceStatus = BluetoothHeadsetManager.class.getDeclaredField("mIDeviceServiceStatus");
        deviceServiceStatus.setAccessible(true);
        deviceServiceStatus.set(mBluetoothHeadsetManager, mIDeviceServiceStatus);
        PowerMockito.mockStatic(PhoneAudioManager.class);
        PhoneAudioManager phoneAudioManager = Mockito.mock(PhoneAudioManager.class);
        when(PhoneAudioManager.getInstance()).thenReturn(phoneAudioManager);
        when(mBluetoothDevice.getAddress()).thenReturn("deviceId");
        mIntent = new Intent();
        mKeyPriorityPair = PowerMockito.mock(KeyPriorityPair.class);
        PowerMockito.whenNew(KeyPriorityPair.class).withNoArguments().thenReturn(mKeyPriorityPair);
        suppress(constructor(IPersonalAccountListener.Stub.class));
        suppress(constructor(ISystemSettingServiceListener.Stub.class));

        PowerMockito.mockStatic(VehicleConfigManager.class);
        mVehicleConfigManager = PowerMockito.mock(VehicleConfigManager.class);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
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
     * @brief Method to test notifyVrChange.
     */
    @Test
    public void test_notifyVrChange() throws Exception{
        PhoneExternalInputKeyManager phoneExternalInputKeyManager = Mockito
                .mock(PhoneExternalInputKeyManager.class);
        Field field = mBluetoothHeadsetManager.getClass().getDeclaredField("mPhoneExternalInputKeyManager");
        field.setAccessible(true);
        field.set(mBluetoothHeadsetManager, phoneExternalInputKeyManager);
        mIntent.putExtra(PhoneServiceConstants.EXTRA_VOICE_RECOGNITION,
                 PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED);
        Intent intent = mock(Intent.class);
        BluetoothDevice device = mock(BluetoothDevice.class);
        when(intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)).thenReturn(device);
        Field field1 = mBluetoothHeadsetManager.getClass().getDeclaredField("mVrStatus");
        field1.setAccessible(true);
        field1.set(mBluetoothHeadsetManager, 1);
        when(intent.getIntExtra(PhoneServiceConstants
                .EXTRA_VOICE_RECOGNITION, PhoneServiceConstants.INVALID_AG_EVENT_STATUS)).thenReturn(1);
        Bundle bundle = mock(Bundle.class);
        when(intent.getExtras()).thenReturn(bundle);
        when(intent.getExtras().toString()).thenReturn("AAA");
        when(device.getAddress()).thenReturn("AA");
        mBluetoothHeadsetManager.notifyVrChange(intent);
    }

    /**
     * @brief Method to test notifyVrChange with Intent object null.
     */
    @Test
    public void test_notifyVrChange_withIntentnull() throws Exception{
        mIntent.putExtra(PhoneServiceConstants.EXTRA_VOICE_RECOGNITION,
                PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED);
        mBluetoothHeadsetManager.notifyVrChange(null);
    }

    /**
     * @brief Method to test notifyVrChange with voice neither connected nor disconnected.
     */
    @Test
    public void test_notifyVrChange_withVrStatusNotZeroOrOne() throws Exception{
        mIntent.putExtra(PhoneServiceConstants.EXTRA_VOICE_RECOGNITION,
                PhoneServiceConstants.FAVORITE_CONTACTS_MAX_COUNT);

        PhoneServiceManager mPhoneServiceManager = mock(PhoneServiceManager.class);
        mPhoneServiceManager = PhoneServiceManager.getInstance(mContext);
        Field field = mPhoneServiceManager.getClass().getDeclaredField("mPhoneExternalInputKeyManager");
        field.setAccessible(true);
        PhoneExternalInputKeyManager mPhoneExternalInputKeyManager = mock(PhoneExternalInputKeyManager.class);
        field.set(mPhoneServiceManager, mPhoneExternalInputKeyManager);
        mBluetoothHeadsetManager.notifyVrChange(mIntent);
    }

    /**
     * @brief Method to test notifyVrChange with VoiceDisconnected.
     */
    @Test
    public void test_notifyVrChange_voiceDisconnected() throws Exception{
        mIntent.putExtra(PhoneServiceConstants.EXTRA_VOICE_RECOGNITION,
                 PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED);
        mBluetoothHeadsetManager.notifyVrChange(mIntent);
    }

    /**
     * @brief Method to test setCallActive
     */
    @Test
    public void test_setCallActive(){
        mBluetoothHeadsetManager.setCallActive(true);
    }

    /**
     * @brief Method to test setCallActive status not active
     */
    @Test
    public void test_setCallNotActive(){
        mBluetoothHeadsetManager.setCallActive(false);
    }

    /**
     * @brief Method to test Media SWC key subscription and unsubscription based on call and VR active status
     */
    @Test
    public void test_checkCallOrVrActive() throws Exception{
        mBluetoothHeadsetManager.checkCallOrVrActive();
    }

    /**
     * @brief Method to test checkCallOrVrActive method with call and VR active status true.
     */
    @Test
    public void test_checkCallOrVrActive_withCall() throws Exception{
        Field field = BluetoothHeadsetManager.class.getDeclaredField("mIsCallActive");
        field.setAccessible(true);
        field.set(mBluetoothHeadsetManager, true);
        Field field1 = BluetoothHeadsetManager.class.getDeclaredField("mIsVrOnGoing");
        field1.setAccessible(true);
        field1.set(mBluetoothHeadsetManager, true);
        mBluetoothHeadsetManager.checkCallOrVrActive();
    }

    /**
     * @brief Method to test notifyVrChange with invalid AG event Status.
     */
    @Test
    public void test_notifyVrChange_invalidAGStatus() throws Exception{
        mIntent.putExtra(PhoneServiceConstants.EXTRA_VOICE_RECOGNITION,
                PhoneServiceConstants.INVALID_AG_EVENT_STATUS);
        mBluetoothHeadsetManager.notifyVrChange(mIntent);
    }

    /**
     * @brief Method to test registerReceiver
     */
    @Test
    public void test_registerReceiver() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mBluetoothHeadsetManager.getClass().
                getDeclaredMethod("registerReceiver");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mBluetoothHeadsetManager);
    }

    /**
     * @brief Method to test getProfileProxy.
     */
    @Test
    public void test_getProfileProxy() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method privateMethod = mBluetoothHeadsetManager.getClass().
                getDeclaredMethod("getProfileProxy");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mBluetoothHeadsetManager);
    }

    /**
     * @brief Method to test startVoiceRecognition.
     */
    @Test
    public void test_startVoiceRecognition() throws Exception{
        boolean result = mBluetoothHeadsetManager.startVoiceRecognition(mBluetoothDevice);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Method to test startVoiceRecognition with BluetoothDevice null.
     */
    @Test
    public void test_startVoiceRecognition_withBluetoothDevicenull() throws Exception{
        boolean result = mBluetoothHeadsetManager.startVoiceRecognition(null);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Method to test StopVoiceRecognition.
     */
    @Test
    public void test_stopVoiceRecognition() throws Exception{
        boolean result = mBluetoothHeadsetManager.stopVoiceRecognition();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Method to test StopVoiceRecognition with mBluetoothDevice and mVrProxy null
     */
    @Test
    public void test_stopVoiceRecognition_withBluetoothDevicenull() throws Exception {
        Field field = mBluetoothHeadsetManager.getClass().getDeclaredField("mBluetoothDevice");
        field.setAccessible(true);
        field.set(mBluetoothHeadsetManager, null);
        Field field1 = mBluetoothHeadsetManager.getClass().getDeclaredField("mVrProxy");
        field1.setAccessible(true);
        field1.set(mBluetoothHeadsetManager, null);
        boolean result = mBluetoothHeadsetManager.stopVoiceRecognition();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Method to test getVrStatus.
     */
    @Test
    public void test_getVrStatus() {
        mock(BluetoothHeadsetManager.class);
        boolean result = mBluetoothHeadsetManager.getVrStatus();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test sendDtmf.
     */
    @Test
    public void test_sendDtmf()  {
        boolean result = mBluetoothHeadsetManager.sendDtmf(mBluetoothDevice, (byte)2);
        result = mBluetoothHeadsetManager.sendDtmf(null, (byte)2);
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Method to test getAudioState.
     */
    @Test
    public void test_getAudioState()  {
        int result = mBluetoothHeadsetManager.getAudioState(mBluetoothDevice);
        Assert.assertNotEquals(0, result);
    }

    /**
     * @brief Method to test getAudioState with Object to get BluetoothProfile object null.
     */
    @Test
    public void test_getAudioState_withVrProxynull() throws Exception {
        Field field = mBluetoothHeadsetManager.getClass().getDeclaredField("mVrProxy");
        field.setAccessible(true);
        field.set(mBluetoothHeadsetManager, null);
        int result = mBluetoothHeadsetManager.getAudioState(mBluetoothDevice);
        Assert.assertNotEquals(0, result);
    }

    /**
     * @brief Method to test SendVrBroadcast.
     */
    @Test
    public void test_sendVrBroadcast() throws Exception {
        Method privateMethod = mBluetoothHeadsetManager.getClass().
                getDeclaredMethod("sendVrBroadcast", boolean.class, String.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mBluetoothHeadsetManager, true, mDeviceId);
    }

    /**
     * @brief Method to test onServiceConnected in sub class BluetoothHeadsetServiceConnection.
     *
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.BluetoothHeadsetManager$BluetoothHeadsetServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(BluetoothHeadsetManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mBluetoothHeadsetManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("onServiceConnected", int.class, BluetoothProfile.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, 2, mBluetoothProfile);
    }

    /**
     * @brief Method to test onServiceDisconnected in sub class BluetoothHeadsetServiceConnection.
     *
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.BluetoothHeadsetManager$BluetoothHeadsetServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(BluetoothHeadsetManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mBluetoothHeadsetManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("onServiceDisconnected", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, 2);
    }

    /**
     * @brief Method to test onReceive in sub class VrEventReceiver.
     *
     */
    @Test
    public void test_onReceive() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice." +
                "data.callmanager.BluetoothHeadsetManager$VrEventReceiver");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(BluetoothHeadsetManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mBluetoothHeadsetManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, mContext, mIntent);
    }

    /**
     * @brief Method to test onReceive in sub class VrEventReceiver with action not null.
     *
     */
    @Test
    public void test_onReceive_withAction() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice." +
                "data.callmanager.BluetoothHeadsetManager$VrEventReceiver");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(BluetoothHeadsetManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mBluetoothHeadsetManager);
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn(PhoneServiceConstants.ACTION_AG_EVENT);

        Method privateMethod = obj.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, mContext, intent);
    }

    /**
     * @brief Method to test onReceive in sub class VrEventReceiver with context and intent null.
     *
     */
    @Test
    public void test_onReceive_withContextnull() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice." +
                "data.callmanager.BluetoothHeadsetManager$VrEventReceiver");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(BluetoothHeadsetManager.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mBluetoothHeadsetManager);

        Method privateMethod = obj.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, null, null);
    }

    /**
     * @brief Method to intialize BluetoothProfile
     */
    private void setBluetoothProfile() {
        mBluetoothProfile = new BluetoothProfile() {
            /**
             * @brief Method to get connected devices.
             */
            @Override
            public List<BluetoothDevice> getConnectedDevices() {
                return null;
            }

            /**
             * @brief Method to get matching connection states of devices.
             */
            @Override
            public List<BluetoothDevice> getDevicesMatchingConnectionStates(int[] states) {
                return null;
            }

            /**
             * @brief Method to get connection state of device.
             */
            @Override
            public int getConnectionState(BluetoothDevice device) {
                return 0;
            }
        };
    }

    /**
     * @brief Method to test handleVoiceRecognitionOnBtDisconnect.
     */
    @Test
    public void test_handleVoiceRecognitionOnBtDisconnect() throws Exception {
        Field field = mBluetoothHeadsetManager.getClass().getDeclaredField("mPhoneExternalInputKeyManager");
        field.setAccessible(true);
        PhoneExternalInputKeyManager mPhoneExternalInputKeyManager = mock(PhoneExternalInputKeyManager.class);
        field.set(mBluetoothHeadsetManager, mPhoneExternalInputKeyManager);
        when(mPhoneExternalInputKeyManager.notifyVehicleInfo()).thenReturn("598");
        mBluetoothHeadsetManager.handleVoiceRecognitionOnBtDisconnect("deviceId");
    }

    /**
     * @brief Method to test checkVrActiveStatus.
     */
    @Test
    public void test_checkVrActiveStatus() throws Exception {
        Field field = mBluetoothHeadsetManager.getClass().getDeclaredField("mVrStatus");
        field.setAccessible(true);
        field.set(mBluetoothHeadsetManager, 1);
        when(mBluetoothDevice.getAddress()).thenReturn("abc");
        mBluetoothHeadsetManager.checkVrActiveStatus("deviceId");
    }

    /**
     * @brief Method to test checkVrActiveStatus with BluetoothDevice instance null.
     */
    @Test
    public void test_checkVrActiveStatus_withBluetoothDeviceInstancenull() throws Exception {
        Field field = mBluetoothHeadsetManager.getClass().getDeclaredField("mBluetoothDevice");
        field.setAccessible(true);
        field.set(mBluetoothHeadsetManager, null);
        mBluetoothHeadsetManager.checkVrActiveStatus("deviceId");
    }

    /**
     * @brief Method to test broadCastVrStatus.
     */
    @Test
    public void test_broadCastVrStatus() throws Exception {
        mBluetoothHeadsetManager.broadCastVrStatus(true,"deviceId");
    }

    /**
     * @brief Method to test broadCastVrStatus with VrStatusTransfer instance null.
     */
    @Test
    public void test_broadCastVrStatus_withVrStatusTransferInstancenull() throws Exception {
        Field field = mBluetoothHeadsetManager.getClass().getDeclaredField("mIVrStatusTransfer");
        field.setAccessible(true);
        field.set(mBluetoothHeadsetManager, null);
        mBluetoothHeadsetManager.broadCastVrStatus(true, "deviceId");
    }

    /**
     * @brief Method to test broadCastVrStatus disconnected.
     */
    @Test
    public void test_broadCastVrStatus_disconnected() throws Exception {
        mBluetoothHeadsetManager.broadCastVrStatus(false, "deviceId");
    }

    /**
     * @brief Method to test broadCastVrStatus disconnected with VrStatusTransfer instance null.
     */
    @Test
    public void test_broadCastVrStatus_disconnectedwithVrStatusTransferInstancenull() throws Exception {
        Field field = mBluetoothHeadsetManager.getClass().getDeclaredField("mIVrStatusTransfer");
        field.setAccessible(true);
        field.set(mBluetoothHeadsetManager, null);
        mBluetoothHeadsetManager.broadCastVrStatus(false, "deviceId");
    }

    /**
     * @brief Method to test checkAndUnSubscribeVrKeys.
     */
    @Test
    public void test_checkAndUnSubscribeVrKeys() throws Exception {
        Method method = BluetoothHeadsetManager.class.getDeclaredMethod("checkAndUnSubscribeVrKeys", boolean.class, String.class);
        method.setAccessible(true);
        method.invoke(mBluetoothHeadsetManager, true, "AAAA");
    }

    /**
     * @brief Method to test setPhoneMangerInstance.
     */
    @Test
    public void test_setPhoneMangerInstance() throws Exception {
        mBluetoothHeadsetManager.setPhoneMangerInstance(mIVrStatusTransfer);
    }

}
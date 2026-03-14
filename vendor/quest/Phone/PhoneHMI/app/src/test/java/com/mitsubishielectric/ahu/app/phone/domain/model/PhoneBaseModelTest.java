/**
 * @file PhoneBaseModelTest.java
 * @brief Test class for PhoneBaseModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Karthika K S
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceEventHandler;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceEventListener;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PersonalAccountServiceEventHandler;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PersonalAccountServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class is a test class used to handle service connection process.
 */
@RunWith(PowerMockRunner.class)
@Config(manifest = Config.NONE)
@PrepareForTest({PhoneBaseModel.class, PhoneShortcutManager.class, PersonalAccountServiceInterface.class, PhoneServiceInterface.class, PersonalAccountServiceInterface.class, DeviceServiceEventListener.class, DeviceServiceInterface.class, DeviceServiceEventHandler.class, PhoneCallbackManagerModel.class})
public class PhoneBaseModelTest {
    /*@Rule
    public PowerMockRule rule = new PowerMockRule();*/

    /**
     * Key for holding normal argument value.PhoneServiceInterface
     */
    private static final int ARGS_VALUE = 1;

    /**
     * Key for holding default value.
     */
    private static final int DEFAULT_VALUE = 0;

    /**
     * Key for holding call duration value.
     */
    private static final long CALL_DURATION = 120;

    /**
     * Key for holding call Id value.
     */
    private static final int CALL_ID = 115;

    /**
     * Key for holding normal pair-code value.
     */
    private static final int PAIR_CODE_NORMAL = 658296;
    /**
     * PrepareForTest
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";
    /**
     * Variable used for storing device id.
     */
    private static final int mAudioState = 0;
    /**
     * Static instance of PhoneBaseModel
     */
    private static PhoneBaseModel sInstance;
    /**
     * Represents the PhoneService.
     */
    private final String mService = "mPhoneServiceInterface";
    /**
     * Represents the Device manager Service.
     */
    private final String mDeviceService = "mDeviceServiceInterface";
    /**
     * Represents the Phone CallBacks.
     */
    private final String mPhoneCallback = "mPhoneCallbackManagerModel";
    /**
     * Instance of PhoneBaseModel
     */
    @Mock
    PhoneBaseModel mPhoneBaseModel;
    /**
     * Instance of PersonalAccountServiceInterface class.
     */
    @Mock
    PersonalAccountServiceInterface mPersonalAccountServiceInterface;
    /**
     * Instance of PersonalAccountServiceEventHandler class.
     */
    @Mock
    PersonalAccountServiceEventHandler mPersonalAccountServiceEventHandler;
    @Mock
    IPhoneModel iPhoneModel;

    /*
     */
    @Mock
    DeviceServiceEventHandler deviceServiceEventHandler;
    @Mock
    DeviceServiceInterface deviceServiceInterface;
    @Mock
    PersonalAccountServiceInterface personalAccountServiceInterface;

    /*
     */
/**
 * Instance of Message
 *//*

    @Mock
    private Message mMessage;
*/
    /**
     * Instance of ComponentName
     *//*

    @Mock
    private ComponentName mComponentName;
*/
    @Mock
    IDeviceDataStatusObserver iDeviceDataStatusObserver;
    @Mock
    IVrStatusObserver iVrStatusObserver;
    @Mock
    IProjectionScreenShowingObserver iProjectionScreenShowingObserver;
    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;
    /**
     * Instance of Context
     */
    @Mock
    private CallData mCallData;
    /**
     * Instance of CallData list
     */
    @Mock
    private List<CallData> mCallDataList;
    /**
     * Interface instance of IInitializeFinished to get the bind success
     */
    @Mock
    private IPhoneModel.IInitializeFinished mModelListener;
    /**
     * Instance of PhoneCallbackManagerModel
     */
    @Mock
    private PhoneCallbackManagerModel mPhoneCallbackManagerModel;
    /**
     * Instance of PhoneServiceInterface
     */
    @Mock
    private PhoneServiceInterface mPhoneServiceInterface;
    /**
     * Instance of DeviceServiceInterface
     */
    @Mock
    private DeviceServiceInterface mDeviceServiceInterface;
    /**
     * Instance of IBinder
     */
    @Mock
    private Context mcontext;
    /**
     * Interface instance of ISwitchPhoneTab.
     */
    @Mock
    private IPhoneModel.ISwitchPhoneTab mSwitchPhoneTabListener;
    /**
     * Interface instance of IConnectionChange.
     */
    @Mock
    private IPhoneModel.IConnectionChange mConnectionChangeListener;
    /**
     * Interface instance of IVoiceRecognitionChange.
     */
    @Mock
    private IPhoneModel.IVoiceRecognitionChange mVrChangeListener;
    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        suppress(constructor(DeviceServiceEventHandler.class));
        suppress(constructor(DeviceServiceEventListener.class));
        suppress(constructor(PersonalAccountServiceInterface.class));

        mockStatic(PhoneShortcutManager.class);
        mockStatic(DeviceServiceInterface.class);
        mockStatic(PhoneServiceInterface.class);
        mockStatic(PersonalAccountServiceInterface.class);
        MockitoAnnotations.initMocks(this);
//        when(PersonalAccountServiceInterface.getInstance()).thenReturn(personalAccountServiceInterface);
        when(DeviceServiceInterface.getInstance()).thenReturn(deviceServiceInterface);
        when(PhoneServiceInterface.getInstance()).thenReturn(mPhoneServiceInterface);
        when(PersonalAccountServiceInterface.getInstance()).thenReturn(mPersonalAccountServiceInterface);
        iPhoneModel = PhoneBaseModel.getInstance();
        iDeviceDataStatusObserver = (IDeviceDataStatusObserver) PhoneBaseModel.getInstance();
        mModelListener = (IPhoneModel.IInitializeFinished) PhoneBaseModel.getInstance();
        iVrStatusObserver = (IVrStatusObserver) PhoneBaseModel.getInstance();
        iProjectionScreenShowingObserver = (IProjectionScreenShowingObserver) PhoneBaseModel.getInstance();
/*        Field phoneBaseModel = iPhoneModel.getClass().getDeclaredField(mService);
        phoneBaseModel.setAccessible(true);
        phoneBaseModel.set(mPhoneBaseModel, phoneBaseModel);
        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        Field field = mDeviceServiceInterface.getClass().getDeclaredField("mDeviceService");
        field.setAccessible(true);
        field.set(mDeviceServiceInterface, mDeviceService);
        Field privateFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceManagerServiceConnection");
        privateFeild.setAccessible(true);
        mPhoneBaseModel = (PhoneBaseModel) mPhoneBaseModel.getInstance();
        mPhoneBaseModel.initialize(mContext);
        Field phoneService = mPhoneBaseModel.getClass().getDeclaredField(mService);
        phoneService.setAccessible(true);
        phoneService.set(mPhoneBaseModel, mPhoneServiceInterface);
        Field personalAccountServiceInterface = mPersonalAccountServiceInterface.getClass().getDeclaredField(mService);
        phoneService.setAccessible(true);
        phoneService.set(mPhoneBaseModel, personalAccountServiceInterface);

        Field personalAccountServiceEventHandler = mPersonalAccountServiceEventHandler.getClass().getDeclaredField(mService);
        phoneService.setAccessible(true);
        phoneService.set(mPhoneBaseModel, personalAccountServiceEventHandler);

        Field deviceService = mPhoneBaseModel.getClass().getDeclaredField(mDeviceService);
        deviceService.setAccessible(true);
        deviceService.set(mPhoneBaseModel, mDeviceServiceInterface);

        Field phoneCallBack = mPhoneBaseModel.getClass().getDeclaredField(mPhoneCallback);
        phoneCallBack.setAccessible(true);
        phoneCallBack.set(mPhoneBaseModel, mPhoneCallbackManagerModel);*/
    }

    /**
     * @brief Test function used to check PhoneCallbackManagerModel instance is not null.
     */
    @Test
    public void test_initialize() {
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        assertNotNull(mPhoneCallbackManagerModel);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = PhoneBaseModel.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mPhoneBaseModel);
    }

    /**
     * @brief Test method used to check PhoneBaseModel instance is not null.
     */
    @Test
    public void test_getInstance() {
        PhoneBaseModelTest phoneBaseModelTest = new PhoneBaseModelTest();
        sInstance = (PhoneBaseModel) PhoneBaseModel.getInstance();

        assertNotNull(sInstance);
    }

    /**
     * @brief Test method used to bind the services.
     */
    @Test
    public void test_initailize() {
        mPhoneBaseModel.initialize(mContext);
        assertNotNull(mPhoneBaseModel);
    }

    /**
     * @brief Test method used to unbind the services.
     */
    @Test
    public void test_deInitailize() {
        iPhoneModel.deInitialize(mContext);
        assertNotNull(mPhoneBaseModel);
    }

    @Test
    public void test_deInitailizePhoneIfOne() throws Exception {
//        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        when(PhoneServiceInterface.getPhoneServiceConnected()).thenReturn(true);
        when(DeviceServiceInterface.getDeviceServiceConnected()).thenReturn(true);
        when(PersonalAccountServiceInterface.getPersonalAccountServiceConnected()).thenReturn(true);
        iPhoneModel.deInitialize(mContext);
        assertNotNull(mPhoneBaseModel);
    }

    @Test
    public void testSetPopupList_else() throws Exception {
        iPhoneModel.setPopupList(null);
    }

    /**
     * @brief Test method used to add listener of CallbackManager.
     */
    @Test
    public void test_addListener() {
        iPhoneModel.addListener();

    }

    /**
     * @brief Test method used to remove listener of CallbackManager.
     */
    @Test
    public void test_removeListener() {
        iPhoneModel.removeListener();

    }

    /**
     * @throws NoSuchFieldException:   Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @brief Test method used to  set the ISwitchPhoneTab listener.
     */
    @Test
    public void test_setPhonePresenter() throws IllegalAccessException, NoSuchFieldException {

        Field field = iPhoneModel.getClass().getDeclaredField("mSwitchPhoneTabListener");
        field.setAccessible(true);
        field.set(iPhoneModel, mSwitchPhoneTabListener);
        iPhoneModel.setPhonePresenter(mSwitchPhoneTabListener);
    }

    /**
     * @throws NoSuchFieldException:   Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @brief Test method used to  set the IDeviceConnectionStatus listener
     */
    @Test
    public void test_setDeviceDataStatusChangeListener() throws IllegalAccessException, NoSuchFieldException {

        Field field = iPhoneModel.getClass().getDeclaredField("mConnectionChangeListener");
        field.setAccessible(true);
        field.set(iPhoneModel, mConnectionChangeListener);
        iPhoneModel.setDeviceDataStatusChangeListener(mConnectionChangeListener);
    }

    /**
     * @throws NoSuchFieldException:   Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @brief Test method used to set the IVoiceRecognitionChange listener.
     */
    @Test
    public void test_setVrStatusChangeListener() throws IllegalAccessException,
            NoSuchFieldException {

        Field field = iPhoneModel.getClass().getDeclaredField("mVrChangeListener");
        field.setAccessible(true);
        field.set(iPhoneModel, mVrChangeListener);
        iPhoneModel.setVrStatusChangeListener(mVrChangeListener);
    }


    /**
     * @throws NoSuchFieldException:   Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @brief Test method used to notify voice recognition status.
     */
    @Test
    public void test_voiceRecognitionStatusChanged() throws NoSuchFieldException,
            IllegalAccessException {
        int vrStatus = 1;
        Field field = iPhoneModel.getClass().getDeclaredField("mVrChangeListener");
        field.setAccessible(true);
        field.set(iPhoneModel, mVrChangeListener);
        mPhoneBaseModel.voiceRecognitionStatusChanged(vrStatus);
    }

    /**
     * @throws NoSuchFieldException:   Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @brief Test method used to reset the phone tab.
     */
    @Test
    public void test_resetPhoneTab() throws NoSuchFieldException, IllegalAccessException {
        Field field = iPhoneModel.getClass().getDeclaredField("mSwitchPhoneTabListener");
        field.setAccessible(true);
        field.set(iPhoneModel, null);
        iPhoneModel.resetPhoneTab();
    }

    /**
     * @throws NoSuchFieldException:   Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @brief Test method used to switch to call tab.
     */
    @Test
    public void test_switchToCallTab() throws NoSuchFieldException, IllegalAccessException {
        List<CallData> callDataList = new ArrayList<>();
        Field field = iPhoneModel.getClass().getDeclaredField("mSwitchPhoneTabListener");
        field.setAccessible(true);
        field.set(iPhoneModel, mSwitchPhoneTabListener);
        iPhoneModel.switchToCallTab(callDataList);
    }

    /**
     * @throws NoSuchFieldException:   Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @brief Test method used to  send incoming call status to the view.
     */
    @Test
    public void test_incomingCallStatusChanged() throws NoSuchFieldException,
            IllegalAccessException {
        CallData callData = new CallData();
        Field field = iPhoneModel.getClass().getDeclaredField("mSwitchPhoneTabListener");
        field.setAccessible(true);
        field.set(iPhoneModel, mSwitchPhoneTabListener);
        iPhoneModel.incomingCallStatusChanged(callData, true);
    }

    /**
     * @brief Test method used to set call status change listener object.
     */
    @Test
    public void test_setInitializeFinishedListener() {
        iPhoneModel.setInitializeFinishedListener(mModelListener);
    }

    /**
     * @brief Test method used to test SetInitializeFinishedListener.
     */
    @Test
    public void testSetInitializeFinishedListener() throws Exception {
        iPhoneModel.setInitializeFinishedListener(null);
    }

    /**
     * @brief Test method test Initialize.
     */
    @Test
    public void testInitialize() throws Exception {
        iPhoneModel.initialize(mContext);
    }

    /**
     * @brief Test method used to test DeInitialize.
     */
    @Test
    public void testDeInitialize() throws Exception {


        mPhoneBaseModel.deInitialize(mContext);
    }

    /**
     * @brief Test method used to test GetContext.
     */
    @Test
    public void testGetContext() throws Exception {


        iPhoneModel.getContext();
    }

    /**
     * @brief Test method used to test AddListener.
     */
    @Test
    public void testAddListener() throws Exception {
        mPhoneBaseModel.addListener();
    }

    /**
     * @brief Test method used to test RegisterTuneScrollKnobKey.
     */
    @Test
    public void testRegisterTuneScrollKnobKey() throws Exception {
        iPhoneModel.registerTuneScrollKnobKey();
    }

    /**
     * @brief Test method used to test UnregisterTuneScrollKnobKey.
     */
    @Test
    public void testUnregisterTuneScrollKnobKey() throws Exception {
        iPhoneModel.unregisterTuneScrollKnobKey();
    }

    @Test
    public void testOnRebindSuccess() throws Exception {
        mPhoneBaseModel.onRebindSuccess();
    }

    @Test
    public void testRebindSuccessDeviceManager() throws Exception {
        iDeviceDataStatusObserver.rebindSuccessDeviceManager();
    }


    @Test
    public void test_onRebindSuccess() throws Exception {
        mModelListener.onRebindSuccess();
    }


    @Test
    public void test_setShortcutActivityStatus() throws Exception {
        iPhoneModel.setShortcutActivityStatus(true);
    }



//    /**
//     * @brief Test method used to invoked when HFP connection status change is received.
//     * @throws NoSuchFieldException: Represents NoSuchFieldException.
//     * @throws IllegalAccessException: Represents IllegalAccessException.
//     */
//    @Test
//    public void test_onHfpConnectionStatusChanged_onConnected() throws NoSuchFieldException,
//            IllegalAccessException {
//        Field field = iPhoneModel.getClass().getDeclaredField("mConnectionChangeListener");
//        field.setAccessible(true);
//        field.set(iPhoneModel, mConnectionChangeListener);
//        sInstance.onHfpConnectionStatusChanged(mDeviceId, PhoneHmiConstants.FUNCTION_STATE_CONNECT);
////        iDeviceDataStatusObserver.onHfpConnectionStatusChanged(mDeviceId, PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
////        iDeviceDataStatusObserver.onHfpConnectionStatusChanged(mDeviceId, PhoneHmiConstants.FUNCTION_STATE_DISCONNECTING);
//    }
//
//
//    /**
//     * @brief Test method used to invoked when HFP connection status change is received.
//     * @throws NoSuchFieldException: Represents NoSuchFieldException.
//     * @throws IllegalAccessException: Represents IllegalAccessException.
//     */
//    @Test
//    public void test_onHfpConnectionStatusChanged_disConnected() throws NoSuchFieldException,
//            IllegalAccessException {
//        Field field = iPhoneModel.getClass().getDeclaredField("mConnectionChangeListener");
//        field.setAccessible(true);
//        field.set(iPhoneModel, mConnectionChangeListener);
//        sInstance.onHfpConnectionStatusChanged(mDeviceId,
//                PhoneHmiConstants.FUNCTION_STATE_DISCONNECT);
//    }

    /**
     * @brief Test method used to test StopVoiceRecognition.
     */
    @Test
    public void testStopVoiceRecognition() throws Exception {
        iPhoneModel.stopVoiceRecognition();
    }

    /**
     * @brief Test method used to test RemoveListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        mPhoneBaseModel.removeListener();
    }

    /**
     * @brief Test method used to test SetPhonePresenter.
     */

    @Test
    public void testSetPhonePresenter() throws Exception {
        mPhoneBaseModel.setPhonePresenter(null);
    }

    /**
     * @brief Test method used to test SetDeviceDataStatusChangeListener.
     */
    @Test
    public void testSetDeviceDataStatusChangeListener() throws Exception {
        mPhoneBaseModel.setDeviceDataStatusChangeListener(null);
    }

    /**
     * @brief Test method used to test SetVrStatusChangeListener.
     */
    @Test
    public void testSetVrStatusChangeListener() throws Exception {
        mPhoneBaseModel.setVrStatusChangeListener(null);
    }

    /**
     * @brief Test method used to test OnDeviceDataStatusChanged.
     */
    @Test
    public void testOnDeviceDataStatusChanged() throws Exception {
        iDeviceDataStatusObserver.onDeviceDataStatusChanged(mDeviceData);
    }

    /**
     * @brief Test method used to test OnSupportedProfileListChanged.
     */
    @Test
    public void testOnSupportedProfileListChanged() throws Exception {
        iDeviceDataStatusObserver.onSupportedProfileListChanged(mDeviceData);
    }

    /**
     * @brief Test method used to test OnActivePhoneChanged.
     */
    @Test
    public void testOnActivePhoneChanged() throws Exception {
        iDeviceDataStatusObserver.onActivePhoneChanged("deviceId");
    }

    /**
     * @brief Test method used to test OnAudioGatewayStateChanged.
     */
    @Test
    public void testOnAudioGatewayStateChanged() throws Exception {
        iDeviceDataStatusObserver.onAudioGatewayStateChanged(mDeviceData);
    }

    /**
     * @brief Test method used to test OnHfpConnectionStatusChanged.
     */
    @Test
    public void testOnHfpConnectionStatusChanged() throws Exception {
        mPhoneBaseModel.onHfpConnectionStatusChanged("deviceId", 0);
    }

    /**
     * @brief Test method used to test OnPbapConnectionStatusChanged.
     */
    @Test
    public void testOnPbapConnectionStatusChanged() throws Exception {
        iDeviceDataStatusObserver.onPbapConnectionStatusChanged("deviceId", 0);
    }

    @Test
    public void testSetDmScreenActiveStatus() throws Exception {
        iPhoneModel.setDmScreenActiveStatus(true);
    }

    @Test
    public void testGetDmScreenActiveStatus() throws Exception {
        iPhoneModel.getDmScreenActiveStatus();
    }

    @Test
    public void testSetPhoneModuleActiveStatus() throws Exception {
        iPhoneModel.setPhoneModuleActiveStatus(true);
    }

    @Test
    public void testSetPhoneDisplayStatus_if() throws Exception {
        iPhoneModel.setPhoneDisplayStatus(0);
    }

    /**
     * @brief Test method used to test OnA2dpConnectionStatusChanged.
     */
    @Test
    public void testOnA2dpConnectionStatusChanged() throws Exception {
        iDeviceDataStatusObserver.onA2dpConnectionStatusChanged("deviceId", 0);
    }

    @Test
    public void testOnAvrcpConnectionStatusChanged() throws Exception {
        iDeviceDataStatusObserver.onAvrcpConnectionStatusChanged("deviceId", 0);
    }

    /**
     * @brief Test method used to  test OnProjectionConnectionStatusChanged.
     */
    @Test
    public void testOnProjectionConnectionStatusChanged() throws Exception {
        iDeviceDataStatusObserver.onProjectionConnectionStatusChanged("deviceId", 0, 0);
    }

    /**
     * @brief Test method used to test OnDeviceDeletion.
     */
    @Test
    public void testOnDeviceDeletion() throws Exception {
        iDeviceDataStatusObserver.onDeviceDeletion("deviceId", true, mDeviceData);
    }

    /**
     * @brief Test method used to test OnBtDeviceCapabilitiesChanged.
     */
    @Test
    public void testOnBtDeviceCapabilitiesChanged() throws Exception {
        iDeviceDataStatusObserver.onBtDeviceCapabilitiesChanged("deviceId");
    }

    @Test
    public void test_onBtDeviceCapabilitiesChanged() {
        iDeviceDataStatusObserver.notifyTbmCallStateChanged(1);
    }


    @Test
    public void testSetProductEnabledStatus() throws Exception {
        iPhoneModel.setProductEnabledStatus(true);
    }

    @Test
    public void testPackageNameOnTopActivityChanged() throws Exception {
        iDeviceDataStatusObserver.packageNameOnTopActivityChanged("xalda");
//        iPhoneModel.packageNameOnTopActivityChanged("true");
    }


    @Test
    public void testIsShortcutEnable() throws Exception {
        iPhoneModel.isShortcutEnable("deviceId");
    }


    /**
     * @brief Test method used to test IncomingCallStatusChanged.
     */
    @Test
    public void testIncomingCallStatusChanged() throws Exception {
        mPhoneBaseModel.incomingCallStatusChanged(mCallData, true);
    }

    /**
     * @brief Test method used to test VoiceRecognitionStatusChanged
     */
    @Test
    public void testVoiceRecognitionStatusChanged_if() throws Exception {
        iVrStatusObserver.voiceRecognitionStatusChanged(1);
    }


    /**
     * @brief Test method used test SetPopupList.
     */
    @Test
    public void testSetPopupList_if() throws Exception {
        iPhoneModel.setPopupList(new ConcurrentHashMap<Integer, Integer>() {{
            put(Integer.valueOf(0), Integer.valueOf(0));
        }});
    }


    /**
     * @brief Test method used test GetPopupList.
     */
    @Test
    public void testGetPopupList_else() throws Exception {
        iPhoneModel.setPopupList(null);
        ConcurrentHashMap<Integer, Integer> result = iPhoneModel.getPopupList();

    }

    /**
     * @brief Test method used test GetPopupList.
     */
    @Test
    public void testGetPopupList_if() throws Exception {
        iPhoneModel.setPopupList(new ConcurrentHashMap<Integer, Integer>() {{
            put(Integer.valueOf(0), Integer.valueOf(0));
        }});
        ConcurrentHashMap<Integer, Integer> result = iPhoneModel.getPopupList();

    }

    @Test
    public void test_getShortcutActivityStatus() throws Exception {
        iPhoneModel.getShortcutActivityStatus();
    }

    /**
     * @brief Test method used to test ClearPopupId.
     */
    @Test
    public void testClearPopupId() throws Exception {
        iPhoneModel.clearPopupId(0, 0);
    }

    @Test
    public void test_resetAutoConnection() throws Exception {
        iPhoneModel.resetAutoConnection();
    }

    @Test
    public void test_setLastViewedTab() throws Exception {
        iPhoneModel.setLastViewedTab(1);
    }

    @Test
    public void test_getLastViewedTab() throws Exception {
        iPhoneModel.getLastViewedTab();
    }

    @Test
    public void test_getRegion() throws Exception {
        iPhoneModel.getRegion();
    }

    @Test
    public void test_getVehicleVariant() throws Exception {
        iPhoneModel.getVehicleVariant();
    }

    @Test
    public void test_onProjectionScreenShowing() throws Exception {
        iProjectionScreenShowingObserver.onProjectionScreenShowing(true);
    }

    @Test
    public void test_getVariantCountryCode() throws Exception {
        iPhoneModel.getVariantCountryCode();
    }


    @Test
    public void test_onHfpConnectionStatusChanged_connected() throws Exception {
        when(PhoneShortcutManager.getInstance()).thenReturn(mock(PhoneShortcutManager.class));
        sInstance = (PhoneBaseModel) PhoneBaseModel.getInstance();
        sInstance.onHfpConnectionStatusChanged("device", 2);
    }


    @Test
    public void test_onHfpConnectionStatusChanged_disconnected() throws Exception {
        when(PhoneShortcutManager.getInstance()).thenReturn(mock(PhoneShortcutManager.class));
        sInstance = (PhoneBaseModel) PhoneBaseModel.getInstance();
        sInstance.onHfpConnectionStatusChanged("device", 0);
    }


    @Test
    public void test_onHfpConnectionStatusChanged_else() throws Exception {
        when(PhoneShortcutManager.getInstance()).thenReturn(mock(PhoneShortcutManager.class));
        sInstance = (PhoneBaseModel) PhoneBaseModel.getInstance();
        sInstance.onHfpConnectionStatusChanged("device", -1);
    }

    @Test
    public void testVoiceRecognitionStatusChanged_else() throws Exception {
        Field field = sInstance.getClass().getDeclaredField("mVrChangeListener");
        field.setAccessible(true);
        field.set(sInstance, null);
        iVrStatusObserver.voiceRecognitionStatusChanged(1);
    }

    @Test
    public void test_getProductEnabledStatus() throws Exception {
        iPhoneModel.getProductEnabledStatus();
    }

    /**
     * @brief Test method used to test ResetPhoneTab.
     */
    @Test
    public void testResetPhoneTab() throws Exception {
        Field field = iPhoneModel.getClass().getDeclaredField("mSwitchPhoneTabListener");
        field.setAccessible(true);
        field.set(iPhoneModel, mock(IPhoneModel.ISwitchPhoneTab.class));
        iPhoneModel.resetPhoneTab();
    }

    @Test
    public void test_getPhoneModuleActiveStatus() throws Exception {
        iPhoneModel.getPhoneModuleActiveStatus();
    }



    @Test
    public void testSetPhoneDisplayStatus_else() throws Exception {
        sInstance = (PhoneBaseModel) PhoneBaseModel.getInstance();
        Field field = sInstance.getClass().getDeclaredField("mPhoneServiceInterface");
        field.setAccessible(true);
        field.set(sInstance, null);
        sInstance.setPhoneDisplayStatus(0);
    }



    @Test
    public void testOnBindSuccess() throws Exception {
        PhoneBaseModel instance;
        instance = (PhoneBaseModel) PhoneBaseModel.getInstance();
        instance.onBindSuccess();
    }

}
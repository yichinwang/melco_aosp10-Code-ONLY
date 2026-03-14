/**
 * @file      CallDetailsModelTest.java
 * @brief     Test class for Call details model
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;
import android.os.Handler;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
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
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNotNull;
import static junit.framework.Assert.assertNotSame;
import static junit.framework.Assert.fail;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief This class is a test class used to handle call process.
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({PhoneUtilities.class, LogUtility.class, PopupManager.class, PhoneBaseModel.class, PhoneShortcutManager.class})
@RunWith(RobolectricTestRunner.class)
public class CallDetailsModelTest {
    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Listener instance of ICallStatusChange
     */
    @Mock
    private ICallDetailsModel.ICallStatusChange mCallStatusChangeListener;

    /**
     * Listener instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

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
     * Represents the PhoneService.
     */
    private String mService = "mPhoneServiceInterface";

    /**
     * Represents the Device manager Service.
     */
    private String mDeviceService = "mDeviceServiceInterface";

    /**
     * Represents the Phone CallBacks.
     */
    private String mPhoneCallback = "mPhoneCallbackManagerModel";

    /**
     * Instance of PhoneCallbackManagerModel
     */
    @Mock
    private PhoneCallbackManagerModel mPhoneCallbackManagerModel;


    /**
     * Instance of CallDetailsModel
     */
    @InjectMocks
    private CallDetailsModel mCallDetailsModel;

    /**
     * variable to store list of current calls
     */
    private List<CallData> mCallDataList = new ArrayList<>();

    /**
     * Instance of CallData
     */
    @Mock
    private CallData mCallData;

    /**
     * Instance of CallDataTwo
     */
    @Mock
    private CallData mCallDataTwo;

    /**
     * Constant indicates audio disconnected state.
     *
     */
    public static final int STATE_AUDIO_DISCONNECTED = 0;

    /**
     * Constant indicates audio connecting state.
     *
     */
    public static final int STATE_AUDIO_CONNECTING = 1;

    /**
     * Constant indicates audio connected state.
     *
     */
    public static final int STATE_AUDIO_CONNECTED = 2;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    private static final String mDuration = "11";

    /**
     * Time handler for call termination
     */
    @Mock
    private Handler mCallTerminateTimeHandler;

    /**
     * Time handler for call termination
     */
    private Handler mCallTerminateTimeHandlerNull = null;

    @Mock
    IncomingCallModel mIncomingCallModel;

    /**
     * @brief Method to set value to private fields in CallDetailsModel
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @param fieldName: Name of the field
     * @param value: Value for the field
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mCallDetailsModel.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mCallDetailsModel, value);
    }

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setup()throws  Exception{
        MockitoAnnotations.initMocks(this);
        mCallDetailsModel = (CallDetailsModel) mCallDetailsModel.getInstance();
        Field phoneService = mCallDetailsModel.getClass().getDeclaredField(mService);
        phoneService.setAccessible(true);
        phoneService.set(mCallDetailsModel, mPhoneServiceInterface);
        Field deviceService = mCallDetailsModel.getClass().getDeclaredField(mDeviceService);
        deviceService.setAccessible(true);
        deviceService.set(mCallDetailsModel, mDeviceServiceInterface);
        Field phoneCallBack = mCallDetailsModel.getClass().getDeclaredField(mPhoneCallback);
        phoneCallBack.setAccessible(true);
        phoneCallBack.set(mCallDetailsModel, mPhoneCallbackManagerModel);
        Field callStatusListener = mCallDetailsModel.getClass().
                getDeclaredField("mCallStatusChangeListener");
        callStatusListener.setAccessible(true);
        callStatusListener.set(mCallDetailsModel, mCallStatusChangeListener);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(PhoneUtilities.class);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = CallDetailsModel.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mCallDetailsModel);
    }

    /**
     * @brief Test function used to notify the call duration changes with zero.
     */
    @Test
    public void test_callDurationChanged_empty() {
        long callDuration = 0;
        int callId = 1;
        mCallDetailsModel.callDurationChanged(callId, callDuration);
        verify(mCallStatusChangeListener, atLeastOnce()).callDurationChanged(callId, callDuration);
    }

    /**
     * @brief Test case to run getCallDataStatus method
     */
    @Test
    public void test_isCheckCallExistOnPU0047() throws Exception {
        CallData callData = Mockito.mock(CallData.class);
        callData.setDeviceId("58:CB:52:5C:9F:FC");
        callData.setCallStatus(CallData.CALL_STATE_ACTIVE);
        callData.setCallId(3);
        List<CallData> mCallDataList = new ArrayList<>();
        mCallDataList.add(callData);
        setPrivateField("mCallDataList", mCallDataList);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod("isCheckCallExistOnPU0047", List.class);
        method.setAccessible(true);
        boolean status = (boolean)method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief To test Incoming Call Fragment for disconnecting calls in the other device.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_getCallsToTerminateForIncomingFragment_deviceIdNull() throws NoSuchFieldException,
            IllegalAccessException {
        CallData callData = new CallData(2,"8787665544",
                4,null,"91",true,
                true,true,true);
        Field deviceService = mCallDetailsModel.getClass().getDeclaredField( "mCallDataList");
        deviceService.setAccessible(true);
        deviceService.set(mCallDetailsModel, mCallDataList);
        mCallDataList.add(callData);
        mCallDataList  = mCallDetailsModel.getCallsToTerminateForIncomingFragment(null);
    }

    /**
     * @brief To test Incoming Call Fragment for disconnecting calls in the other device.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_getCallsToTerminateForIncomingFragment_callDataNull() throws NoSuchFieldException,
            IllegalAccessException {
        Field deviceService = mCallDetailsModel.getClass().getDeclaredField( "mCallDataList");
        deviceService.setAccessible(true);
        deviceService.set(mCallDetailsModel, mCallDataList);
        mCallDataList.add(null);
        mCallDataList  = mCallDetailsModel.getCallsToTerminateForIncomingFragment(null);
        assertNotNull(mCallDataList);
    }

    /**
     * @brief To test Incoming Call Fragment for disconnecting calls in the other device.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_getCallsToTerminateForIncomingFragment_callDataListNull() throws NoSuchFieldException,
            IllegalAccessException {
        Field deviceService = mCallDetailsModel.getClass().getDeclaredField( "mCallDataList");
        deviceService.setAccessible(true);
        deviceService.set(mCallDetailsModel, null);
        mCallDataList.add(null);
        mCallDataList  = mCallDetailsModel.getCallsToTerminateForIncomingFragment(null);
    }

    /**
     * @brief To test Incoming Call Fragment for disconnecting calls in the other device.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_getCallsToTerminate() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        CallData callData = new CallData(2,"8787665544",
                4,"5","91",true,
                true,true,true);
        Field deviceService = mCallDetailsModel.getClass().getDeclaredField( "mCallDataList");
        deviceService.setAccessible(true);
        deviceService.set(mCallDetailsModel, mCallDataList);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "getCallsToTerminate",String.class, List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mDeviceId, mCallDataList);
    }

    /**
     * @brief To test Incoming Call Fragment for disconnecting calls in the other device when device id is null.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_getCallsToTerminateDeviceIdNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        CallData callData = new CallData(2,"8787665544",
                4,null,"91",true,
                true,true,true);
        Field deviceService = mCallDetailsModel.getClass().getDeclaredField( "mCallDataList");
        deviceService.setAccessible(true);
        deviceService.set(mCallDetailsModel, mCallDataList);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "getCallsToTerminate",String.class, List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mDeviceId, mCallDataList);
    }

    /**
     * @brief To test Incoming Call Fragment for disconnecting calls in the other device when call data is null.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_getCallsToTerminateCallDataNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field deviceService = mCallDetailsModel.getClass().getDeclaredField( "mCallDataList");
        deviceService.setAccessible(true);
        deviceService.set(mCallDetailsModel, null);
        mCallDataList.add(null);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "getCallsToTerminate",String.class, List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, null, mCallDataList);
    }

    /**
     * @brief To test Incoming Call Fragment for disconnecting calls in the other device when call data list is null .
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_getCallsToTerminateCallDataListNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        CallData callData = new CallData(2,"8787665544",
                4,null,"91",true,
                true,true,true);
        Field deviceService = mCallDetailsModel.getClass().getDeclaredField( "mCallDataList");
        deviceService.setAccessible(true);
        deviceService.set(mCallDetailsModel, mCallDataList);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "getCallsToTerminate",String.class, List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, null, null);
    }

    /**
     * @brief Test function used to notify the call duration changes with less than one hour value.
     */
    @Test
    public void test_callDurationChanged_lessThanOneHour() {
        long callDuration = 3590000;
        int callId = 1;
        mCallDetailsModel.callDurationChanged(callId, callDuration);
        verify(mCallStatusChangeListener, atLeastOnce()).callDurationChanged(callId, callDuration);
    }

    /**
     * @brief Test function used to notify the call duration changes with more than one hour value.
     */
    @Test
    public void test_callDurationChanged_moreThanOneHour() {
        long callDuration = 3605000;
        int callId = 1;
        mCallDetailsModel.callDurationChanged(callId, callDuration);
        verify(mCallStatusChangeListener, atLeastOnce()).callDurationChanged(callId, callDuration);
    }

    /**
     * @brief Test function used to notify the call duration changes for first minute.
     */
    @Test
    public void test_callDurationChanged_firstMinute() {
        long callDuration = 55000;
        int callId = 1;
        mCallDetailsModel.callDurationChanged(callId, callDuration);
        verify(mCallStatusChangeListener, atLeastOnce()).callDurationChanged(callId, callDuration);
    }

    /**
     * @brief Test function used to notify the call duration changes for second minute.
     */
    @Test
    public void test_callDurationChanged_secondMinute() {
        long callDuration = 65000;
        int callId = 1;
        mCallDetailsModel.callDurationChanged(callId, callDuration);
        verify(mCallStatusChangeListener, atLeastOnce()).callDurationChanged(callId, callDuration);
    }

    /**
     * @brief Test function used to notify the call audio transfer changes for audio disconnected
     *        state.
     */
    @Test
    public void test_callAudioTransferStatusChanged_disconnectedState() {
        String deviceIdTest = "1234";
        mCallDetailsModel.callAudioTransferStatusChanged(deviceIdTest, STATE_AUDIO_DISCONNECTED);
    }

    /**
     * @brief Test function used to notify the call audio transfer changes for audio connecting
     *        state.
     */
    @Test
    public void test_callAudioTransferStatusChanged_connectingState() {
        String deviceIdTest = "1234";
        mCallDetailsModel.callAudioTransferStatusChanged(deviceIdTest, STATE_AUDIO_CONNECTING);
    }

    /**
     * @brief Test function used to notify the call audio transfer changes for audio connected
     * state.
     *
     */
    @Test
    public void test_callAudioTransferStatusChanged_connectedState() {
        String deviceIdTest = "1234";
        mCallDetailsModel.callAudioTransferStatusChanged(deviceIdTest, STATE_AUDIO_CONNECTED);
    }

    /**
     * @brief Test function used to notify the call audio transfer changes for audio connected
     * state with device Id null.
     *
     */
    @Test
    public void test_callAudioTransferStatusChanged_deviceId_null() throws NoSuchFieldException, IllegalAccessException {
        ConcurrentHashMap<String, Handler> mEndCallDuration = new ConcurrentHashMap<>();
        mEndCallDuration.put("deviceId", new Handler());

        setPrivateField("mEndCallDuration", mEndCallDuration);
        String deviceIdTest = "deviceId";
        mCallDetailsModel.callAudioTransferStatusChanged(deviceIdTest, STATE_AUDIO_CONNECTED);
    }

    /**
     * @brief Test function used to notify the call mute status changes.
     *
     */
    @Test
    public void test_callMuteStatusChanged() {
        mCallDetailsModel.callMuteStatusChanged(anyInt());
        verify(mCallStatusChangeListener, atLeastOnce()).callMuteStatusChanged(anyInt());
    }

    /**
     * @brief Test function used to dial the phone number
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_dial() throws Exception {
        String phoneNumber = "1234567890";
        String deviceId = "1234";
        mCallDetailsModel.dial(phoneNumber, deviceId);
        verify(mPhoneServiceInterface, atLeastOnce()).dial(phoneNumber, deviceId);
    }

    /**
     * @brief Test function used to get the current call details.
     */
    @Test
    public void test_getCurrentCalls() {
        when(mPhoneServiceInterface.getCurrentCalls()).thenReturn(Arrays.<CallData>asList(new CallData(0,
                "callNumber", 0, "deviceId", "telecomCallId", true, true, true, true)));

        List<CallData> result = mPhoneServiceInterface.getCurrentCalls();
    }

    /**
     * @brief Test function used to terminate the active call.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_terminateCall() throws Exception {
        mCallData.setCallId(1234);
        mCallDetailsModel.terminateCall(mCallData);
        verify(mPhoneServiceInterface, atLeastOnce()).terminateCall(mCallData);
    }

    /**
     * @brief Test function used to terminate the active call with call data null.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_terminateCall_null() throws Exception {
        mCallDetailsModel.terminateCall(null);
    }

    /**
     * @brief Test function used to hold an active call.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_holdCall() throws Exception {
        mCallData.setCallId(1234);
        mCallDetailsModel.holdCall(mCallData);
        verify(mPhoneServiceInterface, atLeastOnce()).holdCall(mCallData);
    }

    /**
     * @brief Test function used to hold an active call with call data null.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_holdCall_null() throws Exception {
        mCallDetailsModel.holdCall(null);
    }

    /**
     * @brief Test function used to unHold an active call.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_unHoldCall() throws Exception {
        mCallData.setCallId(1234);
        mCallDetailsModel.unHoldCall(mCallData);
        verify(mPhoneServiceInterface, atLeastOnce()).unHoldCall(mCallData);
    }

    /**
     * @brief Test function used to unHold an active call with call data null.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_unHoldCall_null() throws Exception {
        mCallDetailsModel.unHoldCall(null);
    }

    /**
     * @brief Test function used to merge two calls to make a conference.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_makeConference() throws Exception {
        mCallData.setCallId(1234);
        mCallDataTwo.setCallId(4567);
        mCallDetailsModel.makeConference(mCallData, mCallDataTwo);
        verify(mPhoneServiceInterface, atLeastOnce()).makeConference(mCallData, mCallDataTwo);
    }

    /**
     * @brief Test function used to merge two calls to make a conference with callData2 null.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_makeConference_null() throws Exception {
        mCallDataTwo.setCallId(1234);
        mCallDetailsModel.makeConference(null, mCallDataTwo);
    }

    /**
     * @brief Test function used to test resetEndCallTimer
     */
    @Test
    public void test_resetEndCallTimer() throws Exception {
        mCallDetailsModel.resetEndCallTimer();
    }

    /**
     * @brief Test function used to set mute status as true an active call.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_setMuteStatus_true() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.DEV_MGR_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        setPrivateField("mLogUtility", mLogUtility);
        setPrivateField("mMuteStatus", true);
        mCallData.setCallId(1234);
        mCallDetailsModel.setMuteStatus(true);
    }

    /**
     * @brief Test function used to set mute status as false an active call.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_setMuteStatus_false() throws Exception {
        mCallData.setCallId(1234);
        mCallDetailsModel.setMuteStatus(false);
    }

    /**
     * @brief Test function used to get the mute status as true
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getMuteStatus_true() throws Exception {
        when(mPhoneServiceInterface.getMuteStatus()).thenReturn(true);
        assertEquals(false, mCallDetailsModel.getMuteStatus());
    }

    /**
     * @brief Test function used to get the mute status as false.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getMuteStatus_false() throws Exception {
        when(mPhoneServiceInterface.getMuteStatus()).thenReturn(false);
        assertEquals(false, mCallDetailsModel.getMuteStatus());
    }

    /**
     * @brief Test function used to get the audio state as connecting.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getAudioState_connecting() throws Exception {
        when(mDeviceServiceInterface.getAudioState(mDeviceId)).thenReturn(STATE_AUDIO_CONNECTING);
        assertEquals(STATE_AUDIO_CONNECTING, mCallDetailsModel.getAudioState(mDeviceId));
        verify(mDeviceServiceInterface, atLeastOnce()).getAudioState(mDeviceId);
    }

    /**
     * @brief Test function used to get the audio state as connected.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getAudioState_connected() throws Exception {
        when(mDeviceServiceInterface.getAudioState(mDeviceId)).thenReturn(STATE_AUDIO_CONNECTED);
        assertEquals(STATE_AUDIO_CONNECTED, mCallDetailsModel.getAudioState(mDeviceId));
        verify(mDeviceServiceInterface, atLeastOnce()).getAudioState(mDeviceId);
    }

    /**
     * @brief Test function used to get the audio state as connecting and deviceId null.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_getAudioState_connecting_deviceId_null() throws Exception {
        when(mDeviceServiceInterface.getAudioState(null))
                .thenReturn(STATE_AUDIO_CONNECTING);
        assertEquals(STATE_AUDIO_CONNECTING, mCallDetailsModel.getAudioState(null));
        verify(mDeviceServiceInterface, atLeastOnce()).getAudioState(null);
    }

    /**
     * @brief Test function used to test setVisibleCallData.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_setVisibleCallData() throws Exception {
        mCallData.setCallId(1234);
        mCallDetailsModel.setVisibleCallData(mCallData);
    }

    /**
     * @brief Test function used to test setVisibleCallData with call data null.
     */
    @Test
    public void test_setVisibleCallDataNull() throws Exception {
        mCallDetailsModel.setVisibleCallData(null);
    }
    /**
     * @brief Test case to  rebindSuccessPhoneService
     */
    @Test
    public void test_rebindSuccessPhoneService() throws Exception {
        mCallDetailsModel.rebindSuccessPhoneService();
    }

    /**
     * @brief Test case to  setEndCallPopupIsShowing
     */
    @Test
    public void test_setEndCallPopupIsShowing() throws Exception {
        mCallDetailsModel.setEndCallPopupIsShowing(true);
    }

    /**
     * @brief Test case to  getEndCallPopupIsShowing
     */
    @Test
    public void test_getEndCallPopupIsShowing() throws Exception {
        boolean result = mCallDetailsModel.getEndCallPopupIsShowing();
        assertEquals(true, result);
    }

    /**
     * @brief Test case to  dismissEndAndDialPopup
     */
    @Test
    public void test_dismissEndAndDialPopup() throws Exception {
        mCallDetailsModel.dismissEndAndDialPopup();
    }

    /**
     * @brief Test function used to disconnect the speaker audio and transfer audio to phone.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_disconnectAudio_success() throws Exception {
        String deviceId = "1234";
        when(mDeviceServiceInterface.disconnectAudio(deviceId)).thenReturn(true);
        assertEquals(true, mCallDetailsModel.disconnectAudio(deviceId));
        verify(mDeviceServiceInterface, atLeastOnce()).disconnectAudio(deviceId);
    }

    /**
     * @brief Test function used to check the failure case of disconnectAudio.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_disconnectAudio_fail() throws Exception {
        String deviceId = "1234";
        when(mDeviceServiceInterface.disconnectAudio(deviceId)).thenReturn(false);
//        when(mCallDetailsModel.disconnectAudio(deviceId)).thenReturn(false);
        assertEquals(false, mCallDetailsModel.disconnectAudio(deviceId));
        verify(mDeviceServiceInterface, atLeastOnce()).disconnectAudio(deviceId);
    }

    /**
     * @brief Test function used to disconnect the speaker audio with null value of deviceId.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_disconnectAudio_deviceId_null() throws Exception {
//        when(mCallDetailsModel.disconnectAudio(null)).thenReturn(false);
        assertEquals(false, mCallDetailsModel.disconnectAudio(null));
        verify(mDeviceServiceInterface, atLeastOnce()).disconnectAudio(null);
    }

    /**
     * @brief Test function used to disconnect the phone audio and transfer audio to device.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_connectAudio_success() throws Exception {
        String deviceId = "1234";
        when(mDeviceServiceInterface.connectAudio(deviceId)).thenReturn(true);
//        when(mCallDetailsModel.connectAudio(deviceId)).thenReturn(true);
        assertEquals(true, mCallDetailsModel.connectAudio(deviceId));
        verify(mDeviceServiceInterface, atLeastOnce()).connectAudio(deviceId);
    }

    /**
     * @brief Test function used to check the failure case of connectAudio.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_connectAudio_fail() throws Exception {
        String deviceId = "1234";
        when(mDeviceServiceInterface.connectAudio(deviceId)).thenReturn(false);
//        when(mCallDetailsModel.connectAudio(deviceId)).thenReturn(false);
        assertEquals(false, mCallDetailsModel.connectAudio(deviceId));
        verify(mDeviceServiceInterface, atLeastOnce()).connectAudio(deviceId);
    }

    /**
     * @brief Test function used to disconnect the phone audio with null value of deviceId.
     * @exception Exception: Handle unhandled exception
     */
    @Test
    public void test_connectAudio_deviceId_null() throws Exception {
//        when(mCallDetailsModel.connectAudio(null)).thenReturn(false);
        assertEquals(false, mCallDetailsModel.connectAudio(null));
        verify(mDeviceServiceInterface, atLeastOnce()).connectAudio(null);
    }

    /**
     * @brief Test function used to add listener of CallbackManager.
     */
    @Test
    public void test_addListener() {
        mCallDetailsModel.addListener();
    }

    /**
     * @brief Test function used to remove listener of CallbackManager.
     */
    @Test
    public void test_removeListener() {
        mCallDetailsModel.removeListener();
    }

    /**
     * @brief To test playDtmfTone with call data as null
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_playDtmfTone_calldata_null() throws NoSuchFieldException {
        char digit = '1';
        CallData callData = null;
        mCallDetailsModel.playDtmfTone(callData, digit);
    }

    /**
     * @brief To test playDtmfTone with invalid digit
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_playDtmfTone_invalid_digit() throws NoSuchFieldException {
        char digit = ' ';
        mCallDetailsModel.playDtmfTone(mCallData, digit);
        verify(mPhoneServiceInterface, atLeastOnce()).playDtmfTone(mCallData, digit);
    }

    /**
     * @brief To test playDtmfTone with call status as HOLD
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     */
    @Test
    public void test_playDtmfTone_callstatus_hold() throws NoSuchFieldException {
        mCallData.setCallStatus(CallData.CALL_STATE_HOLD);
        char digit = '1';
        mCallDetailsModel.playDtmfTone(mCallData, digit);
        verify(mPhoneServiceInterface, atLeastOnce()).playDtmfTone(mCallData, digit);
    }

    /**
     * @brief To test playDtmfTone with valid digit and callData
     * @throws NoSuchFieldException: Represents NoSuchFieldException
     */
    @Test
    public void test_playDtmfTone_normal() throws NoSuchFieldException {
        char digit = '5';
        mCallDetailsModel.playDtmfTone(mCallData, digit);
        verify(mPhoneServiceInterface, atLeastOnce()).playDtmfTone(mCallData, digit);
    }

    /**
     * @brief To test Incoming Call Fragment for disconnecting calls in the other device.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     */
    @Test
    public void test_getCallsToTerminateForIncomingFragment() throws NoSuchFieldException,
            IllegalAccessException {
        CallData callData = new CallData(2,"8787665544",
                4,"5","91",true,
                true,true,true);
        Field deviceService = mCallDetailsModel.getClass().getDeclaredField( "mCallDataList");
        deviceService.setAccessible(true);
        deviceService.set(mCallDetailsModel, mCallDataList);
        mCallDataList.add(callData);
        mCallDataList  = mCallDetailsModel.getCallsToTerminateForIncomingFragment(mDeviceId);
        assertNotNull(mCallDataList);
    }

    /**
     * @brief To test checking dialing call when call available on two phones.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws  NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_getDeviceIdOfDialingCall() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        String result;
        CallData callData = new CallData(2,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "getDeviceIdOfDialingCall",List.class);
        method.setAccessible(true);
        result = (String) method.invoke(mCallDetailsModel, mCallDataList);
        assertEquals(mDeviceId, result);
    }

    /**
     * @brief To test checking dialing call when call available on two phones when call data is null.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws  NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_getDeviceIdOfDialingCallCallDataNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        String result;
        mCallDataList.add(null);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "getDeviceIdOfDialingCall",List.class);
        method.setAccessible(true);
        result = (String) method.invoke(mCallDetailsModel, mCallDataList);
        assertEquals(null, result);
    }

    /**
     * @brief To test for starting the timer for call terminate.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws  NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_startCallTerminateTimer_handlerNotNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        Field fieldCallDataList = mCallDetailsModel.getClass().getDeclaredField(
                "mCallDataList");
        fieldCallDataList.setAccessible(true);
        fieldCallDataList.set(mCallDetailsModel, mCallDataList);
        mCallDataList.add(callData);

        Field field = mCallDetailsModel.getClass().getDeclaredField(
                "mCallTerminateTimeHandler");
        field.setAccessible(true);
        field.set(mCallDetailsModel, mCallTerminateTimeHandler);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startCallTerminateTimer", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief To test for starting the timer for call terminate.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws  NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_startCallTerminateTimer_handler_Null() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);

        Field field = mCallDetailsModel.getClass().getDeclaredField(
                "mCallTerminateTimeHandler");
        field.setAccessible(true);
        field.set(mCallDetailsModel, mCallTerminateTimeHandlerNull);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startCallTerminateTimer", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief To test for starting  the timer for multi call terminate.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws  NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_startMultiCallTerminateTimer_handlerNotNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);

        Field field = mCallDetailsModel.getClass().getDeclaredField(
                "mCallTerminateTimeHandler");
        field.setAccessible(true);
        field.set(mCallDetailsModel, mCallTerminateTimeHandler);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startMultiCallTerminateTimer", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief To test for starting  the timer for multi call terminate.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws  NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_startMultiCallTerminateTimer_handler_Null() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);

        Field field = mCallDetailsModel.getClass().getDeclaredField(
                "mCallTerminateTimeHandler");
        field.setAccessible(true);
        field.set(mCallDetailsModel, mCallTerminateTimeHandlerNull);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startMultiCallTerminateTimer", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief Test function used to update the current call details.
     */
    @Test
    public void test_updateCurrentCalls() {
        mCallDetailsModel.updateCurrentCalls(mCallDataList);
    }

    /**
     *  @brief Test function used to update the audio state of active call when state is connected.
     */
    @Test
    public void test_updateAudioState_connected() {
        mCallDetailsModel.updateAudioState(mDeviceId, STATE_AUDIO_CONNECTED);
    }

    /**
     *  @brief Test function used to update the audio state of active call when state is connecting.
     */
    @Test
    public void test_updateAudioState_connecting() {
        mCallDetailsModel.updateAudioState(mDeviceId, STATE_AUDIO_CONNECTING);
    }

    /**
     *  @brief Test function used to update the audio state of active call when state is disconnected.
     */
    @Test
    public void test_updateAudioState_disconnected() {
        mCallDetailsModel.updateAudioState(mDeviceId, STATE_AUDIO_DISCONNECTED);
    }

    /**
     * @brief Test function used to notify the call duration changes with zero.
     */
    @Test
    public void test_setCallStatusChangeListener() throws Exception {
        mCallDetailsModel.setCallStatusChangeListener(null);
    }

    /**
     * @brief Test case to  SetCallScreenVisibleStatus
     */
    @Test
    public void test_setCallScreenVisibleStatus() throws Exception {
        mCallDetailsModel.setCallScreenVisibleStatus(true);
    }

    /**
     * @brief Test case to  SetCallScreenVisibleStatusfails
     */
    @Test
    public void test_setCallScreenVisibleStatusfails() throws Exception {
        mCallDetailsModel.setCallScreenVisibleStatus(false);
    }

    /**
     * @brief Test case to  GetCallScreenVisibleStatus
     */
    @Test
    public void test_getCallScreenVisibleStatus() throws Exception {
        mCallDetailsModel.getCallScreenVisibleStatus();
    }

    /**
     * @brief Test case to  ShowCallEndPopup
     */
    @Test
    public void test_showCallEndPopup() throws Exception {
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);

        when(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.EndCallAndDial.MESSAGE)).thenReturn("phone_end_call_and_dial_textview_message");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(8);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        mCallDetailsModel.showCallEndPopup(mContext, mCallData, "123145678", mDeviceId);
    }

    /**
     * @brief Test case to  CallDurationChanged
     */
    @Test
    public void test_callDurationChanged() throws Exception {
        mCallDetailsModel.callDurationChanged(0, 0L);
    }

    /**
     * @brief Test case to  SetCallDuration
     */
    @Test
    public void test_setCallDuration() throws Exception {
        mCallDetailsModel.setCallDuration("duration");
    }

    /**
     * @brief Test case to  GetCallDuration
     */
    @Test
    public void test_getCallDuration() throws Exception {
        String result = mCallDetailsModel.getCallDuration();
        Assert.assertNotEquals("duration", result);
    }

    /**
     * @brief Test case to  CallAudioTransferStatusChanged
     */
    @Test
    public void test_callAudioTransferStatusChanged() throws Exception {
        mCallDetailsModel.callAudioTransferStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test case to  SetPU0047PopupReceiptNumber
     */
    @Test
    public void test_setPU0047PopupReceiptNumber() throws Exception {
        mCallDetailsModel.setPU0047PopupReceiptNumber(0, "deviceId");
    }

    /**
     * @brief Test case to  SetMuteStatus
     */
    @Test
    public void test_setMuteStatus() throws Exception {
        mCallDetailsModel.setMuteStatus(true);
    }

    /**
     * @brief Test case to  GetMuteStatus
     */
    @Test
    public void test_getMuteStatus() throws Exception {
        when(mPhoneServiceInterface.getMuteStatus()).thenReturn(true);
        boolean result = mCallDetailsModel.getMuteStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case to  terminateAllCalls
     */
    @Test
    public void test_terminateAllCallsCallStateNotActive() throws Exception {
        CallData callData = new CallData(1, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.add(callData);
        setPrivateField("mCallDataList",mCallDataList);
        mCallDetailsModel.terminateAllCalls(callData, "8787665544", mDeviceId);
    }

    /**
     * @brief Test case to  terminateAllCalls when call data list is null
     */
    @Test
    public void test_terminateAllCallsCallDataListNull() throws Exception {
        CallData callData = new CallData(0, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        mCallDetailsModel.terminateAllCalls(callData, "8787665544", mDeviceId);
    }

    /**
     * @brief Test case to  endCallandDial when call Id linked list is null
     */
    @Test
    public void test_endCallandDial_callIdLinkedListNull() throws Exception {
        CallData callData = new CallData(0,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "endCallandDial", List.class);
        method.setAccessible(true);
        List<Integer> mCallIdsToTerminate = new ArrayList<>();
        setPrivateField("mCallIdsToTerminate",mCallIdsToTerminate);
        LinkedList<CallData> mCallIdLinkedList = new LinkedList<>();
        mCallIdLinkedList.add(callData);
        setPrivateField("mCallIdLinkedList",null);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief Test case to  terminateAllCalls when call data is null
     */
    @Test
    public void test_terminateAllCallsNull() throws Exception {
        mCallDetailsModel.terminateAllCalls(null, "8787665544", mDeviceId);
    }

    /**
     * @brief Test case to  GetAudioState
     */
    @Test
    public void test_getAudioState() throws Exception {
        when(mDeviceServiceInterface.getAudioState(anyString())).thenReturn(0);
        int result = mCallDetailsModel.getAudioState("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case to  UpdateAudioState
     */
    @Test
    public void test_updateAudioState() throws Exception {
        mCallDetailsModel.updateAudioState("deviceId", 0);
    }

    /**
     * @brief Test case to  DisconnectAudio
     */
    @Test
    public void test_disconnectAudio() throws Exception {
        when(mDeviceServiceInterface.disconnectAudio(anyString())).thenReturn(true);
        boolean result = mCallDetailsModel.disconnectAudio("deviceId");
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case to  ConnectAudio
     */
    @Test
    public void test_connectAudio() throws Exception {
        when(mDeviceServiceInterface.connectAudio(anyString())).thenReturn(true);
        boolean result = mCallDetailsModel.connectAudio("deviceId");
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case to  PlayDtmfTone
     */
    @Test
    public void test_playDtmfTone() throws Exception {
        mCallDetailsModel.playDtmfTone(new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true), 'a');
    }

    /**
     * @brief Test case to  CallStatusChanged
     */
    @Test
    public void test_callStatusChanged() throws Exception {
        when(mPhoneServiceInterface.getMuteStatus()).thenReturn(true);
        when(mIncomingCallModel.getActiveStatus()).thenReturn(true);
        when(mIncomingCallModel.getIncomingCallData()).thenReturn(new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true));

        CallData callData = new CallData(0,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "endCallandDial", List.class);
        method.setAccessible(true);
        List<Integer> mCallIdsToTerminate = new ArrayList<>();
        setPrivateField("mCallIdsToTerminate",mCallIdsToTerminate);
        LinkedList<CallData> mCallIdLinkedList = new LinkedList<>();
        mCallIdLinkedList.add(callData);
        setPrivateField("mCallIdLinkedList",mCallIdLinkedList);

        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);

        mCallDetailsModel.callStatusChanged(Arrays.<CallData>asList( new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true)));
    }

    /**
     * @brief Test case to  CallStatusChanged when device id is null
     */
    @Test
    public void test_callStatusChanged_deviceIdNull() throws Exception {
        when(mPhoneServiceInterface.getMuteStatus()).thenReturn(true);
        when(mIncomingCallModel.getActiveStatus()).thenReturn(true);
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        PhoneShortcutManager phoneShortcutManager=mock(PhoneShortcutManager.class);
        PowerMockito.mockStatic(PhoneShortcutManager.class);
        when(PhoneShortcutManager.getInstance()).thenReturn(phoneShortcutManager);
        mCallDetailsModel.callStatusChanged(Arrays.<CallData>asList( new CallData(0,"8787665544",
                4,null,"91",true,
                true,true,true)));
    }

    /**
     * @brief Test case to  SwitchToCallTab
     */
    @Test
    public void test_switchToCallTab() throws Exception {
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        mCallDetailsModel.switchToCallTab(Arrays.<CallData>asList(new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true)));
    }

    /**
     * @brief Test case to  SwitchToCallTab when there is multicall
     */
    @Test
    public void test_switchToCallTabMulticall() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        CallData callDataSecond = new CallData(7,"8787665566",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        mCallDataList.add(callDataSecond);
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        mCallDetailsModel.switchToCallTab(mCallDataList);
    }

    /**
     * @brief Test case to  SwitchToCallTab when call data list is null
     */
    @Test
    public void test_switchToCallTabNull() throws Exception {
        mCallDetailsModel.switchToCallTab(null);
    }

    /**
     * @brief Test case to  IsCallAvailableOnTwoPhones
     */
    @Test
    public void test_isCallAvailableOnTwoPhones() throws Exception {
        boolean result = mCallDetailsModel.isCallAvailableOnTwoPhones(Arrays.<CallData>asList(new CallData(0, "callNumber", 0, "deviceId", "telecomCallId", true, true, true, true)));
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case to  CheckIsFavoriteContact
     */
    @Test
    public void test_checkIsFavoriteContact() throws Exception {
        boolean result = mCallDetailsModel.checkIsFavoriteContact(0, 0, mDeviceId);
        Assert.assertEquals(false, mCallDetailsModel.checkIsFavoriteContact(0, 0, mDeviceId));
    }

    /**
     * @brief Test case to  AddFavoriteContact
     */
    @Test
    public void test_addFavoriteContact() throws Exception {
        boolean result = mCallDetailsModel.addFavoriteContact(new FavoriteContactData());
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case to  RemoveFavoriteContact
     */
    @Test
    public void test_removeFavoriteContact() throws Exception {
        FavoriteContactData mFavoriteContactData = new FavoriteContactData();
        mCallDetailsModel.removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief Test case to  GetFilteredCallList
     */
    @Test
    public void test_getFilteredCallList() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "getFilteredCallList", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief Test case to  getFilteredCallListForIncomingFragment
     */
    @Test
    public void test_getFilteredCallListForIncomingFragment() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "getFilteredCallListForIncomingFragment", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief Test case to  startCallTerminateTimer
     */
    @Test
    public void test_startCallTerminateTimer() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startCallTerminateTimer", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief Test case to  getCallCount
     */
    @Test
    public void test_getCallCount() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "getCallCount", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief Test case to  getCallCount when call data is null
     */
    @Test
    public void test_getCallCountCallDataNull() throws Exception {
        mCallDataList.add(null);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "getCallCount", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief Test case to  startMultiCallTerminateTimer
     */
    @Test
    public void test_startMultiCallTerminateTimer() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startMultiCallTerminateTimer", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief Test case to  terminateAllCalls
     */
    @Test
    public void test_terminateAllCalls() throws Exception {
        CallData callData = new CallData(0, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        mCallDataList.add(callData);
        setPrivateField("mCallDataList",mCallDataList);
        mCallDetailsModel.terminateAllCalls(callData, "8787665544", mDeviceId);
    }

    /**
     * @brief Test case to  getAllCurrentCalls
     */
    @Test
    public void test_getAllCurrentCalls() throws Exception {
        CallData callData = mock(CallData.class);
        mCallDataList.add(callData);
        setPrivateField("mCallDataList",null);
        mCallDetailsModel.getAllCurrentCalls();
        setPrivateField("mCallDataList",mCallDataList);
        assertEquals(mCallDataList, mCallDetailsModel.getAllCurrentCalls());
    }

    /**
     * @brief Test case to  endCallandDial
     */
    @Test
    public void test_endCallandDial() throws Exception {
        CallData callData = new CallData(0,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "endCallandDial", List.class);
        method.setAccessible(true);
        List<Integer> mCallIdsToTerminate = new ArrayList<>();
        setPrivateField("mCallIdsToTerminate",mCallIdsToTerminate);
        LinkedList<CallData> mCallIdLinkedList = new LinkedList<>();
        mCallIdLinkedList.add(callData);
        setPrivateField("mCallIdLinkedList",mCallIdLinkedList);
        method.invoke(mCallDetailsModel, mCallDataList);
        mCallIdsToTerminate.add(0);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief Test case to  setCallEndNotificationActiveStatus
     */
    @Test
    public void test_setCallEndNotificationActiveStatus() throws Exception {
        mCallDetailsModel.setCallEndNotificationActiveStatus(true);
    }

    /**
     * @brief Test case to  getCallEndNotificationActiveStatus
     */
    @Test
    public void test_getCallEndNotificationActiveStatus() throws Exception {
        mCallDetailsModel.getCallEndNotificationActiveStatus();
    }

    /**
     * @brief Test case to  getTimerRunningStatus()
     */
    @Test
    public void test_getTimerRunningStatus() throws Exception {
        mCallDetailsModel.getTimerRunningStatus();
    }

    /**
     * @brief Test case to  getEndTimerRunningStatus()
     */
    @Test
    public void test_getEndTimerRunningStatus() throws Exception {
        mCallDetailsModel.getEndTimerRunningStatus();
    }

    /**
     * @brief Test case to  setEndCallDialPopupCurrentCall
     */
    @Test
    public void test_setEndCallDialPopupCurrentCall() throws Exception {
        mCallDetailsModel.setEndCallDialPopupCurrentCall(mCallData);
    }

    /**
     * @brief Test case to  onDeviceDeletion
     */
    @Test
    public void test_onDeviceDeletion() throws Exception {
        DeviceData deviceData = new DeviceData();
        mCallDetailsModel.onDeviceDeletion("ID",true, deviceData);
    }

    /**
     * @brief Test case to  terminateCarPlayCall
     */
    @Test
    public void test_terminateCarPlayCall() throws Exception {
        DeviceData deviceData = new DeviceData();
        mCallDetailsModel.terminateCarPlayCall(1);
    }

    /**
     * @brief Test case to  muteCarPlayCall
     */
    @Test
    public void test_muteCarPlayCall() throws Exception {
        DeviceData deviceData = new DeviceData();
        mCallDetailsModel.muteCarPlayCall(1);
    }

    /**
     * @brief Test case to  unHoldCarPlayCall
     */
    @Test
    public void test_unHoldCarPlayCall() throws Exception {
        mCallDetailsModel.unHoldCarPlayCall(mCallData,1);
    }

    /**
     * @brief Test case to  holdCarPlayCall
     */
    @Test
    public void test_holdCarPlayCall() throws Exception {
        mCallDetailsModel.holdCarPlayCall(mCallData,1);
    }

    /**
     * @brief Test case to  isIncomingCallAvailable
     */
    @Test
    public void test_isIncomingCallAvailable() throws Exception {
        CallData callData = new CallData(4,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        Field fieldCallDataList = mCallDetailsModel.getClass().getDeclaredField("mCallDataList");
        fieldCallDataList.setAccessible(true);
        fieldCallDataList.set(mCallDetailsModel, mCallDataList);
        mCallDataList.add(callData);
        mCallDetailsModel.isIncomingCallAvailable();
    }

    /**
     * @brief Test case to  startNewCall
     */
    @Test
    public void test_startNewCallDeviceIdNull() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,null,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startNewCall");
        method.setAccessible(true);
        method.invoke(mCallDetailsModel);
    }
    /**
     * @brief Test case to  isIncomingCallAvailable when call data list is null
     */
    @Test
    public void test_isIncomingCallAvailableNull() throws Exception {
        Field field = mCallDetailsModel.getClass().getDeclaredField("mCallDataList");
        field.setAccessible(true);
        field.set(mCallDetailsModel, null);
        boolean result = mCallDetailsModel.isIncomingCallAvailable();
        assertEquals(result, false);
    }

    /**
     * @brief Test case to  checkAndNotifyCallScreenShowStatusToService
     */
    @Test
    public void test_checkAndNotifyCallScreenShowStatusToService() throws Exception {
        mCallDetailsModel.checkAndNotifyCallScreenShowStatusToService( true);
    }

    /**
     * @brief Test case to  startNewCall
     */
    @Test
    public void test_startNewCall() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startNewCall");
        method.setAccessible(true);
        method.invoke(mCallDetailsModel);
    }

    /**
     * @brief Test case to  closeIncomingCallPopup
     */
    @Test
    public void test_closeIncomingCallPopup() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "closeIncomingCallPopup", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel,mCallDataList);
    }

    /**
     * @brief Test case to  isEnableShortcutCall
     */
    @Test
    public void test_isEnableShortcutCall() throws Exception {
        CallData callData = new CallData(0,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "isEnableShortcutCall", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel,mCallDataList);
    }

    /**
     * @brief Test case to  isEnableShortcutCall when call status is incoming
     */
    @Test
    public void test_isEnableShortcutCall_callStatusIncoming() throws Exception {
        CallData callData = new CallData(4,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "isEnableShortcutCall", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel,mCallDataList);
    }

    /**
     * @brief Test case to  isEnableShortcutCall when call data list is null
     */
    @Test
    public void test_isEnableShortcutCall_callDataListNull() throws Exception {
        Field field = mCallDetailsModel.getClass().getDeclaredField("mCallDataList");
        field.setAccessible(true);
        field.set(mCallDetailsModel, null);
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "isEnableShortcutCall", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel,mCallDataList);
    }

    /**
     * @brief Test case to  closeEndCallAndDialPopup when call data is null
     */
    @Test
    public void test_closeEndCallAndDialPopup_callDataNull() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(null);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "closeEndCallAndDialPopup", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }

    /**
     * @brief Test case to  closeEndCallAndDialPopup
     */
    @Test
    public void test_closeEndCallAndDialPopup() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "closeEndCallAndDialPopup", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel,mCallDataList);
    }

    /**
     * @brief Test case to  clearIncomingCallData
     */
    @Test
    public void test_clearIncomingCallData() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "clearIncomingCallData", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel,mCallDataList);
    }

    /**
     * @brief  Method to create innerclass object for SingleCallTerminateDuration
     */
    @Test
    public void test_singleCallTerminateDuration() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.domain.model.CallDetailsModel$SingleCallTerminateDuration");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(CallDetailsModel.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mCallDetailsModel);
        Method privateMethod = null;
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief  Method to create innerclass object for MultiCallTerminateDuration
     */
    @Test
    public void test_multiCallTerminateDuration() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.domain.model.CallDetailsModel$MultiCallTerminateDuration");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(CallDetailsModel.class);
        constructor.setAccessible(true);
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        Object obj = constructor.newInstance(mCallDetailsModel);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief  Method to create innerclass object for EndCallDuration
     */
    @Test
    public void test_endCallDuration() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.domain.model.CallDetailsModel$EndCallDuration");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(CallDetailsModel.class, String.class, int.class);
        constructor.setAccessible(true);
        Object obj = constructor.newInstance(mCallDetailsModel, "deviceId", 1);
        Method privateMethod = null;
        privateMethod = obj.getClass().getDeclaredMethod("run");
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj);
    }

    /**
     * @brief To test for starting the timer for empty call.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws  NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_startEmptyCallTimer() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startEmptyCallTimer");
        method.setAccessible(true);
        method.invoke(mCallDetailsModel);
    }

    /**
     * @brief To test for starting the timer for call.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws  NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_startCallTimer_handlerNotNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        Field fieldCallDataList = mCallDetailsModel.getClass().getDeclaredField(
                "mCallDataList");
        fieldCallDataList.setAccessible(true);
        fieldCallDataList.set(mCallDetailsModel, mCallDataList);
        mCallDataList.add(callData);

        Field field = mCallDetailsModel.getClass().getDeclaredField(
                "mCallTerminateTimeHandler");
        field.setAccessible(true);
        field.set(mCallDetailsModel, mCallTerminateTimeHandler);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startCallTimer");
        method.setAccessible(true);
        method.invoke(mCallDetailsModel);
    }

    /**
     * @brief To test for starting the timer for call.
     * @throws NoSuchFieldException: Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @throws  NoSuchMethodException : Represents NoSuchMethodException.
     * @throws InvocationTargetException : Represents  InvocationTargetException.
     */
    @Test
    public void test_startCallTimer_handler_Null() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);

        Field field = mCallDetailsModel.getClass().getDeclaredField(
                "mCallTerminateTimeHandler");
        field.setAccessible(true);
        field.set(mCallDetailsModel, mCallTerminateTimeHandlerNull);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "startCallTimer");
        method.setAccessible(true);
        method.invoke(mCallDetailsModel);
    }


    /**
     * @brief Test case to  updateIncomingCallsInfo
     */
    @Test
    public void test_updateIncomingCallsInfo() throws Exception {
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        mCallDataList.add(callData);
        Method method = mCallDetailsModel.getClass().getDeclaredMethod(
                "updateIncomingCallsInfo", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsModel, mCallDataList);
    }
}

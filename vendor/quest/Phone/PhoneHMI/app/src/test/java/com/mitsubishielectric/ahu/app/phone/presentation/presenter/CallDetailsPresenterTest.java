/**
 * @file CallDetailsPresenterTest.java
 * @brief Test class for Call details presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author M Ganesh
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.phone.domain.model.CallDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.ICallDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICallDetailsView;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief This class is a test class used to pass call details to views.
 */
@RunWith(PowerMockRunner.class)
@Config(manifest = Config.NONE)
@PrepareForTest({CallDetailsModel.class, DeviceDetailsPresenter.class, PhoneBaseModel.class})
public class CallDetailsPresenterTest {

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";
    /**
     * List instance of CallData
     */

    private final List<CallData> mCallDataList = new ArrayList<>();
    @Mock
    IDeviceDetailsPresenter mDeviceDetailsPresenter;
    /**
     * Instance of ICallDetailsModel
     */
    @Mock
    ICallDetailsModel mCallDetailsModel;
    @Mock
    IPhoneModel mPhoneBaseModel;
    /**
     * Presenter instance of Call
     */
//    @Mock
    private CallDetailsPresenter mCallDetailsPresenter;
    /**
     * View instance of Call
     */
    @Mock
    private ICallDetailsView mCallDetailsView;
    /**
     * Model instance of callpresenter interface.
     */

    private CallDetailsPresenter mICallDetailsPresenter;
    /**
     * Instance of CallData
     */
    @Mock
    private CallData mCallData;
    /**
     * Instance of Context
     */
    @Mock
    private Context mContext;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);


        PowerMockito.mockStatic(CallDetailsModel.class);
        PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);


        when(CallDetailsModel.getInstance()).thenReturn(mCallDetailsModel);
        when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);
        when(PhoneBaseModel.getInstance()).thenReturn(mPhoneBaseModel);

        mCallDetailsPresenter = (CallDetailsPresenter) CallDetailsPresenter.getInstance();

    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = CallDetailsPresenter.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter);
    }

    /**
     * @brief Test function used to notify the call duration changes with zero.
     */
    @Test
    public void test_callDurationChanged_empty() {
        long callDuration = 0;
        int callId = 1;
        mCallDetailsPresenter.addView(null);
        mCallDetailsPresenter.callDurationChanged(callId, callDuration);
    }

    /**
     * @brief Test function used to notify the call duration changes with less than one hour value.
     */
    @Test
    public void test_callDurationChanged_lessThanOneHour() throws Exception {

        List<ICallDetailsView> mCallDetailViews = new ArrayList<>();
        mCallDetailViews.add(mock(ICallDetailsView.class));
        mCallDetailViews.add(null);
        Field field_mCallDetailViews = mCallDetailsPresenter.getClass().getDeclaredField("mCallDetailViews");
        field_mCallDetailViews.setAccessible(true);
        field_mCallDetailViews.set(mCallDetailsPresenter, mCallDetailViews);

        long callDuration = 3590000;
        int callId = 1;
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.callDurationChanged(callId, callDuration);
    }

    /**
     * @brief Test function used to notify the call duration changes with more than one hour value.
     */
    @Test
    public void test_callDurationChanged_moreThanOneHour() {
        long callDuration = 3605000;
        int callId = 1;
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.callDurationChanged(callId, callDuration);
    }

    /**
     * @brief Test function used to notify the call duration changes for first minute.
     */
    @Test
    public void test_callDurationChanged_firstMinute() {
        long callDuration = 55000;
        int callId = 1;
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.callDurationChanged(callId, callDuration);
    }

    /**
     * @brief Test function used to notify the call duration changes for second minute.
     */
    @Test
    public void test_callDurationChanged_secondMinute() {
        long callDuration = 65000;
        int callId = 1;
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.callDurationChanged(callId, callDuration);
    }


    /**
     * @brief Test function used to dial the phone number
     */
    @Test
    public void test_callStatusChanged() throws Exception{
        List<ICallDetailsView> mCallDetailViews = new ArrayList<>();
        mCallDetailViews.add(mock(ICallDetailsView.class));
        mCallDetailViews.add(null);

        Field field_mCallDetailViews = mCallDetailsPresenter.getClass().getDeclaredField("mCallDetailViews");
        field_mCallDetailViews.setAccessible(true);
        field_mCallDetailViews.set(mCallDetailsPresenter,mCallDetailViews);
        mCallDetailsPresenter.callStatusChanged(mCallDataList);
    }

    /**
     * @brief Test function used to dial the phone number empty
     */
    @Test
    public void test_callStatusChanged_empty() {
        List<CallData> callDataList = new ArrayList<>();
        mCallDetailsPresenter.callStatusChanged(callDataList);
    }

    /**
     * @brief Test function used to dial the phone number with null value
     */
    @Test
    public void test_callStatusChanged_null() {
        mCallDetailsPresenter.callStatusChanged(null);
    }

    /**
     * @brief Test function used to notify the call status changes.
     */
    @Test
    public void test_getCurrentCalls_notnull() {
        mCallDataList.add(mCallData);
        when(mCallDetailsModel.getCurrentCalls()).thenReturn(mCallDataList);
        mCallDetailsPresenter.getCurrentCalls();
    }

    /**
     * @brief Test function used to notify the call status changes with null value.
     */
    @Test
    public void test_getCurrentCalls_null() {
        when(mCallDetailsModel.getCurrentCalls()).thenReturn(null);
        mCallDetailsPresenter.getCurrentCalls();
    }

    /**
     * @brief Test function used to remove listener of CallbackManager.
     */
    @Test
    public void test_removeListener() {
        mCallDetailsPresenter.removeListener();
    }

    /**
     * @brief to test if the view is not null.
     */
    @Test
    public void test_addView_notnull() {
        mCallDetailsPresenter.addView(mCallDetailsView);
    }

    /**
     * @brief to test if the view is null.
     */
    @Test
    public void test_addView_null() {
        mCallDetailsPresenter.addView(null);
    }

    /**
     * @brief to test whether the audio transfer status changed to connected.
     */
    @Test
    public void test_callAudioTransferStatusChanged_connected() throws Exception{
        List<ICallDetailsView> mCallDetailViews = new ArrayList<>();
        mCallDetailViews.add(mock(ICallDetailsView.class));
        mCallDetailViews.add(null);

        Field field_mCallDetailViews = mCallDetailsPresenter.getClass().getDeclaredField("mCallDetailViews");
        field_mCallDetailViews.setAccessible(true);
        field_mCallDetailViews.set(mCallDetailsPresenter,mCallDetailViews);

        String deviceId = "1234";
        int state = 1;
        mCallDetailsPresenter.callAudioTransferStatusChanged(deviceId, state);
    }

    /**
     * @brief to test whether the audio transfer status changed to connected.
     */
    @Test
    public void test_callAudioTransferStatusChanged_disconnected() {
        String deviceId = "1234";
        int state = 1;
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.callAudioTransferStatusChanged(deviceId, state);
    }

    /**
     * @brief to test whether the call mute status changed.
     */
    @Test
    public void test_callMuteStatusChanged() {
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.callMuteStatusChanged(anyInt());
    }

    /**
     * @brief to test whether the call mute status changed when call details view is nul
     */
    @Test
    public void test_callMuteStatusChangedNull() throws IllegalAccessException, NoSuchFieldException {
        List<ICallDetailsView> deviceDetailsViewList = new ArrayList<>();
        deviceDetailsViewList.add(mCallDetailsView);
        ICallDetailsView callDetailsView = null;
        mCallDetailsPresenter.addView(callDetailsView);
        mCallDetailsPresenter.callMuteStatusChanged(anyInt());
    }

    /**
     * @brief to test whether the view contains a value while removed.
     */
    @Test
    public void test_removeView_notnull() {
        mCallDetailsPresenter.removeView(mCallDetailsView);
    }

    /**
     * @brief to test whether the view contains a null value while removed.
     */
    @Test
    public void test_removeView_null() {
        mCallDetailsPresenter.removeView(null);
    }

    /**
     * @brief to test whether the call is terminated.
     */
    @Test
    public void test_terminateCall_notNull() {
        mCallDetailsPresenter.terminateCall(mCallData);
    }

    /**
     * @brief to test whether the call is terminated and mCallData is null.
     */

    @Test
    public void test_terminateCall_null() {
        mCallDetailsPresenter.terminateCall(null);
    }

    /**
     * @brief to test if the add listener method invoked.
     */
    @Test
    public void test_addListener() {
        mCallDetailsPresenter.addListener();
    }

    /**
     * @brief to test whether the call is in hold mode.
     */
    @Test
    public void test_holdCall_notNull() {
        mCallDetailsPresenter.holdCall(mCallData);
    }

    /**
     * @brief to test whether the call is in hold mode and callData object is null.
     */
    @Test
    public void test_holdCall_null() {
        mCallDetailsPresenter.holdCall(null);
    }

    /**
     * @brief to test whether the call is in unHold mode.
     */
    @Test
    public void test_UnHoldCall() {
        mCallDetailsPresenter.unHoldCall(mCallData);
    }

    /**
     * @brief to test whether the call is in conference mode.
     */
    @Test
    public void test_makeConference() {
        CallData mCallData1 = mock(CallData.class);
        mCallDetailsPresenter.makeConference(mCallData, mCallData1);

    }

    /**
     * @brief to test whether the call is in mute.
     */
    @Test
    public void test_setMuteStatus_true() {
        boolean status = true;
        mCallDetailsModel.setMuteStatus(status);
        mCallDetailsPresenter.setMuteStatus(status);

    }

    /**
     * @brief to test whether the call is not in mute.
     */
    @Test
    public void test_setMuteStatus_false() {
        boolean status = false;
        mCallDetailsModel.setMuteStatus(status);
        mCallDetailsPresenter.setMuteStatus(status);

    }

    /**
     * @brief to test the if the mute status is false.
     */
    @Test
    public void test_getMuteStatus_false() {
        boolean status = false;
        assertEquals(status, mCallDetailsPresenter.getMuteStatus());

    }

    /**
     * @brief to test whether the audio is disconnected when device id is not null.
     */
    @Test
    public void test_disconnectAudio_not_null() throws Exception {
        String deviceId = "1234";
        boolean status = true;
        when(mCallDetailsModel.disconnectAudio(deviceId)).thenReturn(status);
        mCallDetailsPresenter.disconnectAudio(deviceId);
    }

    /**
     * @brief to test playDtmfTone with call data.
     */
    @Test
    public void test_playDtmfTone() {
        CallData mCallData = new CallData();
        char digit = 'c';
        mCallDetailsPresenter.playDtmfTone(mCallData, digit);
    }

    /**
     * @brief To test playDtmfTone with call data as null
     */
    @Test
    public void test_playDtmfTone_calldata_null() {
        char digit = '1';
        CallData callData = null;
        mCallDetailsPresenter.playDtmfTone(callData, digit);
    }

    /**
     * @brief To test playDtmfTone with invalid digit
     */
    @Test
    public void test_playDtmfTone_invalid_digit() {
        char digit = ' ';
        mCallDetailsPresenter.playDtmfTone(mCallData, digit);
    }

    /**
     * @brief To test playDtmfTone with call status as HOLD
     */
    @Test
    public void test_playDtmfTone_callstatus_hold() {
        mCallData.setCallStatus(CallData.CALL_STATE_HOLD);
        char digit = '1';
        mCallDetailsPresenter.playDtmfTone(mCallData, digit);
    }

    /**
     * @brief To test playDtmfTone with valid digit and callData.
     */
    @Test
    public void test_playDtmfTone_normal() {
        char digit = '5';
        mCallDetailsPresenter.playDtmfTone(mCallData, digit);
    }

    /**
     * @brief To test for checking call available on two phones.
     */
    @Test
    public void test_isCallAvailableOnTwoPhones() {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData(4, "8787665544",
                4, "12:34:AD:55", "91", true,
                true, true, true);
        callDataList.add(callData);
        mCallDetailsPresenter.isCallAvailableOnTwoPhones(callDataList);
    }

    /**
     * @brief Test to remove the view.
     */
    @Test
    public void test_removeMultiCallScreen() {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData(4, "8787665544",
                4, "12:34:AD:55", "91", true,
                true, true, true);
        callDataList.add(callData);
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.removeMultiCallScreen(callDataList);
    }

    /**
     * @brief Test to remove the view.
     */
    @Test
    public void test_removeMultiCallScreenNull() {
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.removeMultiCallScreen(null);
    }

    /**
     * @brief To test SetCallScreenVisibleStatus.
     */
    @Test
    public void test_setCallScreenVisibleStatus() throws Exception {
        mCallDetailsPresenter.setCallScreenVisibleStatus(true);
    }

    /**
     * @brief To test SetCallEndNotificationActiveStatus.
     */
    @Test
    public void test_setCallEndNotificationActiveStatus() throws Exception {
        mCallDetailsPresenter.setCallEndNotificationActiveStatus(true);
    }

    /**
     * @brief To test GetCallEndNotificationActiveStatus.
     */
    @Test
    public void test_getCallEndNotificationActiveStatus() throws Exception {
        when(mCallDetailsModel.getCallEndNotificationActiveStatus()).thenReturn(true);
        mCallDetailsPresenter.getCallEndNotificationActiveStatus();

    }

    /**
     * @brief To test GetCallScreenVisibleStatus.
     */
    @Test
    public void test_getCallScreenVisibleStatus() throws Exception {
        when(mCallDetailsModel.getCallScreenVisibleStatus()).thenReturn(true);
        mCallDetailsPresenter.getCallScreenVisibleStatus();
    }

    /**
     * @brief To test fSetPU0047PopupReceiptNumber.
     */
    @Test
    public void test_setPU0047PopupReceiptNumber() throws Exception {
        mCallDetailsPresenter.setPU0047PopupReceiptNumber(0, "deviceId");
    }

    /**
     * @brief To test CallDurationChanged.
     */
    @Test
    public void test_callDurationChanged() throws Exception {
        mCallDetailsPresenter.callDurationChanged(0, 0L);
    }

    /**
     * @brief To test CallAudioTransferStatusChanged.
     */
    @Test
    public void test_callAudioTransferStatusChanged() throws Exception {
        mCallDetailsPresenter.callAudioTransferStatusChanged("deviceId", 0);
    }

    /**
     * @brief To test for showCallEndPopup.
     */
    @Test
    public void test_showCallEndPopup() throws Exception {
        mCallDetailsPresenter.showCallEndPopup(mContext, mCallData, "phoneNumber", "deviceId");
    }

    /**
     * @brief To test ProcessDial.
     */
    @Test
    public void test_processDial_ifElse() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData(4, "8787665544",
                4, "12:34:AD:55", "91", true,
                true, true, true);
        callDataList.add(callData);
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(callDataList);
        mCallDetailsPresenter.processDial(mContext, "deviceId", "dialNumber");
    }

    @Test
    public void test_processDial_ifIf() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData(4, "8787665544",
                4, "12:34:AD:55", "91", true,
                true, true, true);
        callDataList.add(callData);
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(callDataList);
        mCallDetailsPresenter.processDial(mContext, "", "dialNumber");
    }

    @Test
    public void test_processDial_else() throws Exception {
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(null);
        mCallDetailsPresenter.processDial(mContext, "deviceId", "dialNumber");
    }

    /**
     * @brief To test ProcessDial.
     */
    @Test
    public void test_processDialNull() throws Exception {
        mCallDetailsPresenter.processDial(null, "deviceId", "dialNumber");
    }

    /**
     * @brief To test GetCallDuration.
     */
    @Test
    public void test_getCallDuration() throws Exception {
        mCallDetailsPresenter.getCallDuration();

    }

    /**
     * @brief To test   SetCallDuration.
     */
    @Test
    public void test_setCallDuration() throws Exception {
        mCallDetailsPresenter.setCallDuration("duration");
    }

    /**
     * @brief To test  IsCallExist.
     */
    @Test
    public void test_isCallExist() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData(4, "8787665544",
                4, "12:34:AD:55", "91", true,
                true, true, true);
        callDataList.add(callData);
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(callDataList);
        boolean result = mCallDetailsPresenter.isCallExist();
        Assert.assertNotEquals(false, result);
    }

    /**
     * @brief To test  AddView.
     */
    @Test
    public void test_addView() throws Exception {
        mCallDetailsPresenter.addView(null);
    }

    /**
     * @brief To  test ClosePU0047Popup.
     */
    @Test
    public void test_closePU0047Popup() throws Exception {
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.closePU0047Popup();
    }

    /**
     * @brief To test for  RemoveView.
     */
    @Test
    public void test_removeView() throws Exception {
        mCallDetailsPresenter.removeView(null);
    }

    /**
     * @brief To test  GetCurrentCalls.
     */
    @Test
    public void test_getCurrentCalls() throws Exception {
        mCallDetailsPresenter.getCurrentCalls();
    }

    /**
     * @brief To test for  IsDialFeatureEnable.
     */
    @Test
    public void test_isDialFeatureEnable() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData(8, "8787665544",
                4, "12:34:AD:55", "91", true,
                true, true, true);
        callDataList.add(callData);
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(callDataList);
        boolean result = mCallDetailsPresenter.isDialFeatureEnable();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief To test for  IsDialFeatureEnable when call data is null
     */
    @Test
    public void test_isDialFeatureEnableCallDataNull() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        callDataList.add(null);
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(callDataList);
        boolean result = mCallDetailsPresenter.isDialFeatureEnable();
        Assert.assertNotEquals(false, result);

    }

    /**
     * @brief To test for  IsDialFeatureEnable when call data list is null
     */
    @Test
    public void test_isDialFeatureEnableNull() throws Exception {
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(null);
        boolean result = mCallDetailsPresenter.isDialFeatureEnable();
        Assert.assertNotEquals(false, result);

    }

    /**
     * @brief To test for  TerminateCall.
     */
    @Test
    public void test_terminateCall() throws Exception {
        mCallDetailsPresenter.terminateCall(mCallData);
    }

    /**
     * @brief To test for  HoldCall.
     */
    @Test
    public void test_holdCall() throws Exception {
        mCallDetailsPresenter.holdCall(mCallData);
    }

    /**
     * @brief To test for  UnHoldCall.
     */
    @Test
    public void test_unHoldCall() throws Exception {
        mCallDetailsPresenter.unHoldCall(mCallData);
    }

    /**
     * @brief To test for  SetMuteStatus.
     */
    @Test
    public void test_setMuteStatus() throws Exception {
        mCallDetailsPresenter.setMuteStatus(true);
    }

    /**
     * @brief To test for  GetMuteStatus.
     */
    @Test
    public void test_getMuteStatus() throws Exception {
        when(mCallDetailsModel.getMuteStatus()).thenReturn(true);
        mCallDetailsPresenter.getMuteStatus();

    }

    /**
     * @brief To   test GetAudioState.
     */
    @Test
    public void test_getAudioState() throws Exception {
        when(mCallDetailsModel.getAudioState(anyString())).thenReturn(0);
        int result = mCallDetailsPresenter.getAudioState("deviceId");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief To   test DisconnectAudio.
     */
    @Test
    public void test_disconnectAudio() throws Exception {


        mCallDetailsPresenter.disconnectAudio("deviceId");
    }

    /**
     * @brief To  test ConnectAudio.
     */
    @Test
    public void test_connectAudio() throws Exception {

        Field field = mCallDetailsPresenter.getClass().getDeclaredField("mTransferRequestStatus");
        field.setAccessible(true);
        field.set(mCallDetailsPresenter, false);
        mCallDetailsPresenter.connectAudio("deviceId");

    }

    /**
     * @brief To test RemoveFavoriteContact.
     */
    @Test
    public void test_removeFavoriteContact() throws Exception {
        FavoriteContactData mFavoriteContactData = new FavoriteContactData();
        mCallDetailsPresenter.removeFavoriteContact(mFavoriteContactData);
    }

    /**
     * @brief To test getCallData
     */
    @Test
    public void test_getCallData() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData(4, "8787665544",
                4, "12:34:AD:55", "91", true,
                true, true, true);
        callDataList.add(callData);
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(callDataList);
        Method method = CallDetailsPresenter.class.getDeclaredMethod("getCallData", String.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter, "testdevice");
    }



    @Test
    public void test_getCallData_ifIfIfElse() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setDeviceId("");
        callDataList.add(callData);
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(callDataList);
        Method method = mCallDetailsPresenter.getClass().getDeclaredMethod("getCallData", String.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter, "testdevice");
    }

    @Test
    public void test_getCallData_else() throws Exception {
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(null);
        Method method = CallDetailsPresenter.class.getDeclaredMethod("getCallData", String.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter, "testdevice");
    }
    /*
     * @brief To test getCallData with call data as null
     */
    @Test
    public void test_getCallDataNull() throws Exception {
        Method method = CallDetailsPresenter.class.getDeclaredMethod("getCallData", String.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter, "testdevice");
    }

    /**
     * @brief To test getCallData with device id as null
     */
    @Test
    public void test_getCallDataNullDeviceidNull() throws Exception {
        String deviceId = null;
        Method method = CallDetailsPresenter.class.getDeclaredMethod("getCallData", String.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter, deviceId);
    }

    /**
     * @brief To test terminateAllCalls.
     */
    @Test
    public void test_terminateAllCalls() throws Exception {
        mCallDetailsPresenter.terminateAllCalls(mCallData, "phonenumber", "testdevice");
    }

    /**
     * @brief To test setEndCallDialPopupCurrentCall.
     */
    @Test
    public void test_setEndCallDialPopupCurrentCall() throws Exception {
        mCallDetailsPresenter.setEndCallDialPopupCurrentCall(mCallData);
    }

    /**
     * @brief To test dismissEndAndDialPopup.
     */
    @Test
    public void test_dismissEndAndDialPopup() throws Exception {
        mCallDetailsPresenter.dismissEndAndDialPopup();
    }

    /**
     * @brief To test setEndCallPopupIsShowing.
     */
    @Test
    public void test_setEndCallPopupIsShowing() throws Exception {
        mCallDetailsPresenter.setEndCallPopupIsShowing(true);
    }

    /**
     * @brief To test getEndCallPopupIsShowing.
     */
    @Test
    public void test_getEndCallPopupIsShowing() throws Exception {
        boolean result = mCallDetailsPresenter.getEndCallPopupIsShowing();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief To test for  getAllCurrentCalls.
     */
    @Test
    public void test_getAllCurrentCalls_if() throws Exception {
        List<CallData> callList = new ArrayList<>();
        callList.add(mock(CallData.class));
        when(mCallDetailsModel.getAllCurrentCalls()).thenReturn(callList);
        Field field = mCallDetailsPresenter.getClass().getDeclaredField("mCallDetailsModel");
        field.setAccessible(true);
        field.set(mCallDetailsPresenter, mCallDetailsModel);
        mCallDetailsPresenter.getAllCurrentCalls();
    }

    @Test
    public void test_getAllCurrentCalls_else() throws Exception {
        List<CallData> callList = null;
        when(mCallDetailsModel.getAllCurrentCalls()).thenReturn(callList);
        Field field = mCallDetailsPresenter.getClass().getDeclaredField("mCallDetailsModel");
        field.setAccessible(true);
        field.set(mCallDetailsPresenter, mCallDetailsModel);
        mCallDetailsPresenter.getAllCurrentCalls();
    }

    /**
     * @brief To test for  dismissEndCallAndDialPopup.
     */
    @Test
    public void test_dismissEndCallAndDialPopup() throws Exception {
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.dismissEndCallAndDialPopup();
    }

    /**
     * @brief To test for  closeEndCallAndDialPopup.
     */
    @Test
    public void test_closeEndCallAndDialPopup() throws Exception {
        mCallDetailsPresenter.addView(mCallDetailsView);
        mCallDetailsPresenter.closeEndCallAndDialPopup();
    }


    /**
     * @brief To  test checkIsFavoriteContact.
     */
    @Test
    public void test_checkIsFavoriteContact() throws Exception {
        boolean result = mCallDetailsPresenter.checkIsFavoriteContact(0, 0,
                "testdevice");
        Assert.assertEquals(false, result);
    }

    /**
     * @brief To  test addFavoriteContact.
     */
    @Test
    public void test_addFavoriteContact() throws Exception {
        Assert.assertEquals(false, mCallDetailsPresenter.addFavoriteContact(null));
    }

    /**
     * @brief To  test isIncomingCallAvailable.
     */
    @Test
    public void test_isIncomingCallAvailable() throws Exception {
        Assert.assertEquals(false, mCallDetailsPresenter.isIncomingCallAvailable());
    }

    /**
     * @brief To  test terminateCarPlayCall.
     */
    @Test
    public void test_terminateCarPlayCall() throws Exception {
        mCallDetailsPresenter.terminateCarPlayCall(0);
    }

    /**
     * @brief To  test muteCarPlayCall.
     */
    @Test
    public void test_muteCarPlayCall() throws Exception {
        mCallDetailsPresenter.muteCarPlayCall(0);
    }

    /**
     * @brief To  test checkForMicMute.
     */
    @Test
    public void test_checkForMicMute_if() throws Exception {

        Field field = mCallDetailsPresenter.getClass().getDeclaredField("mIncomingCallId");
        field.setAccessible(true);
        field.set(mCallDetailsPresenter, 4);
        List<CallData> callDataList = new ArrayList<>();

        CallData callData = new CallData(8, "8787665544",
                4, mDeviceId, "91", true,
                true, true, true);
        callDataList.add(callData);
        when(mCallDetailsPresenter.getMuteStatus()).thenReturn(true);
        mCallDetailsPresenter.addView(mCallDetailsView);
        Method method = CallDetailsPresenter.class.getDeclaredMethod("checkForMicMute", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter, callDataList);
    }

    @Test
    public void test_checkForMicMute_else() throws Exception {

        Field field = mCallDetailsPresenter.getClass().getDeclaredField("mIncomingCallId");
        field.setAccessible(true);
        field.set(mCallDetailsPresenter, 4);
        List<CallData> callDataList = new ArrayList<>();

        callDataList.add(null);
        when(mCallDetailsPresenter.getMuteStatus()).thenReturn(true);
        mCallDetailsPresenter.addView(mCallDetailsView);
        Method method = CallDetailsPresenter.class.getDeclaredMethod("checkForMicMute", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter, callDataList);
    }

    /**
     * @brief To  test unHoldCarPlayCall.
     */
    @Test
    public void test_unHoldCarPlayCall() throws Exception {
        mCallDetailsPresenter.unHoldCarPlayCall(mCallData, 0);
    }

    /**
     * @brief To  test holdCarPlayCall.
     */
    @Test
    public void test_holdCarPlayCall() throws Exception {
        mCallDetailsPresenter.holdCarPlayCall(mCallData, 0);
    }

    /**
     * @brief To  test setIncomingCallDisplayStatus.
     */
    @Test
    public void test_setIncomingCallDisplayStatus() throws Exception {
        mCallDetailsPresenter.setIncomingCallDisplayStatus(0);
    }

    /**
     * @brief To  test setActiveStatus.
     */
    @Test
    public void test_setActiveStatus() throws Exception {
        mCallDetailsPresenter.setActiveStatus(false);
    }

    /**
     * @brief To  test setIncomingCallId.
     */
    @Test
    public void test_setIncomingCallId() throws Exception {
        mCallDetailsPresenter.setIncomingCallId(0);
    }

    /**
     * @brief To  test setVisibleCallData.
     */
    @Test
    public void test_setVisibleCallData() throws Exception {
        mCallDetailsPresenter.setVisibleCallData(mCallData);
    }

    /**
     * @brief To  test checkAndNotifyCallScreenShowStatusToService.
     */
    @Test
    public void test_checkAndNotifyCallScreenShowStatusToService() throws Exception {
        mCallDetailsPresenter.checkAndNotifyCallScreenShowStatusToService(false);
    }

    /**
     * @brief To  test getIncomingCallDisplayStatus.
     */
    @Test
    public void test_getIncomingCallDisplayStatus() throws Exception {
        mCallDetailsPresenter.getIncomingCallDisplayStatus();

    }

    /**
     * @brief To  test getTimerRunningStatus.
     */
    @Test
    public void test_getTimerRunningStatus() throws Exception {
        boolean result = mCallDetailsPresenter.getTimerRunningStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief To  test getEndTimerRunningStatus.
     */
    @Test
    public void test_getEndTimerRunningStatus() throws Exception {
        boolean result = mCallDetailsPresenter.getEndTimerRunningStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief To  test getVisibleCallData.
     */
    @Test
    public void test_getVisibleCallData() throws Exception {
        Assert.assertEquals(null, mCallDetailsPresenter.getVisibleCallData());
    }

    /**
     * @brief To  test getIncomingCallId.
     */
    @Test
    public void test_getIncomingCallId() throws Exception {
         mCallDetailsPresenter.getIncomingCallId();
    }

    /**
     * @brief To  test getActiveStatus.
     */
    @Test
    public void test_getActiveStatus() throws Exception {
        boolean result = mCallDetailsPresenter.getActiveStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief To  test checkActiveCallIsInProgress.
     */
    @Test
    public void test_checkActiveCallIsInProgress() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallStatus(CallData.CALL_STATE_ACTIVE);
        callDataList.add(callData);
        when(mCallDetailsPresenter.getCurrentCalls()).thenReturn(callDataList);
        boolean result = mCallDetailsPresenter.checkActiveCallIsInProgress();
        Assert.assertEquals(true, result);
    }

    /**
     * @breif To test set theme change in incoming call
     */
    @Test
    public void test_setThemeChangeStatus() {
        mCallDetailsPresenter.setThemeChangeStatus(true);
    }

    /**
     * @breif To test get theme change in incoming call
     */
    @Test
    public void test_getThemeChangeStatus() {
        mCallDetailsPresenter.getThemeChangeStatus();
    }

    @Test
    public void test_getCurrentCallsFromMap() throws Exception {
        mCallDetailsPresenter.getCurrentCallsFromMap();
    }

    @Test
    public void test_isCheckIncomingCallAvailable_if() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallStatus(4);
        callDataList.add(callData);
        callDataList.add(null);
        when(mCallDetailsModel.getAllCurrentCalls()).thenReturn(callDataList);

        Field field = mCallDetailsPresenter.getClass().getDeclaredField("mCallDetailsModel");
        field.setAccessible(true);
        field.set(mCallDetailsPresenter, mCallDetailsModel);

        Method method = mCallDetailsPresenter.getClass().getDeclaredMethod("isCheckIncomingCallAvailable");
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter);
    }

    @Test
    public void test_isCheckIncomingCallAvailable_ifElse() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallStatus(0);
        callDataList.add(callData);
        callDataList.add(null);
        when(mCallDetailsModel.getAllCurrentCalls()).thenReturn(callDataList);

        Field field = mCallDetailsPresenter.getClass().getDeclaredField("mCallDetailsModel");
        field.setAccessible(true);
        field.set(mCallDetailsPresenter, mCallDetailsModel);

        Method method = mCallDetailsPresenter.getClass().getDeclaredMethod("isCheckIncomingCallAvailable");
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter);
    }

    @Test
    public void test_isCheckIncomingCallAvailable_else() throws Exception {
        when(mCallDetailsModel.getAllCurrentCalls()).thenReturn(null);

        Field field = mCallDetailsPresenter.getClass().getDeclaredField("mCallDetailsModel");
        field.setAccessible(true);
        field.set(mCallDetailsPresenter, mCallDetailsModel);

        Method method = mCallDetailsPresenter.getClass().getDeclaredMethod("isCheckIncomingCallAvailable");
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter);
    }


    @Test
    public void test_isIncomingCallAvailableOnAnyPhone() throws Exception {
        mCallDetailsPresenter.isIncomingCallAvailableOnAnyPhone();
    }

    @Test
    public void test_incomingCallCount() throws Exception {
        List<CallData> callDataList = new ArrayList<>();
        CallData callData = new CallData();
        callData.setCallStatus(4);
        callDataList.add(callData);
        Method method = mCallDetailsPresenter.getClass().getDeclaredMethod("incomingCallCount", List.class);
        method.setAccessible(true);
        method.invoke(mCallDetailsPresenter, callDataList);
    }

    /**
     * @brief Test method for checkForReplacePopupDuringPairing.
     */
    @Test
    public void test_checkForReplacePopupDuringPairing() throws Exception {
        mCallDetailsPresenter.checkForReplacePopupDuringPairing();
    }
}
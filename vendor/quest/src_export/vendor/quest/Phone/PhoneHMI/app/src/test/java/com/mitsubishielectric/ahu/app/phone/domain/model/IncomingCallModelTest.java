/**
 * @file      IncomingCallModelTest.java
 * @brief     Test class for incoming call functionalities.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;


import android.os.Bundle;

import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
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
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief This is the test class used to handle the IncomingCall details.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({PopupManager.class, PhoneBaseModel.class})
@Config(manifest = Config.NONE)
public class IncomingCallModelTest {

    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of IncomingCallModel
     */
    @Mock
    IncomingCallModel sIncomingCallModel;

    /**
     * Represents the PhoneService.
     */
    private String mService = "mPhoneServiceInterface";

    /**
     * Represents the Device manager Service.
     */
    private String mDeviceService = "mDeviceServiceInterface";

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
     * Instance of CallData
     */
    @Mock
    private CallData mCallData;

    /**
     * Instance of IncomingCallModel
     */
    @InjectMocks
    private IncomingCallModel mIncomingCallModel;

    /**
     * Variable used for storing device id.
     */
    private static final String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Incoming callData instance
     */
    private CallData mIncomingCallData;

    /**
     * @brief Method to set value to private fields in IncomingCallModel
     * @param fieldName: Name of the field
     * @param value: Value for the field
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mIncomingCallModel.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mIncomingCallModel, value);

    }

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        mIncomingCallModel = (IncomingCallModel) mIncomingCallModel.getInstance();
        Field phoneService = mIncomingCallModel.getClass().getDeclaredField(mService);
        phoneService.setAccessible(true);
        phoneService.set(mIncomingCallModel, mPhoneServiceInterface);

        Field deviceService = mIncomingCallModel.getClass().getDeclaredField(mDeviceService);
        deviceService.setAccessible(true);
        deviceService.set(mIncomingCallModel, mDeviceServiceInterface);
    }

    /**
     * @brief Test for incoming call accept functionality
     */
    @Test
    public void test_incomingCallAccept() throws Exception {
        mCallData.setCallId(12);
        mCallData.setDeviceId("1234");
        mIncomingCallModel.incomingCallAccept(mCallData);
        verify(mPhoneServiceInterface, atLeastOnce()).acceptIncomingCall(mCallData);

    }

    /**
     * @brief Test for incoming call Reject functionality
     */
    @Test
    public void test_incomingCallReject() throws Exception {
        mCallData.setCallId(12);
        mCallData.setDeviceId("1234");
        mIncomingCallModel.incomingCallReject(mCallData);
        verify(mPhoneServiceInterface, atLeastOnce()).rejectIncomingCall(mCallData);
    }

    /**
     * @brief Test function used sets screen active status as true
     */
    @Test
    public void test_setActiveStatus_true() {
        mIncomingCallModel.setActiveStatus(true);
    }

    /**
     * @brief Test function used get screen active status true
     */
    @Test
    public void test_getActiveStatus_true() {
        mIncomingCallModel.setActiveStatus(true);
        assertEquals(true, mIncomingCallModel.getActiveStatus());
    }
    /**
     * @brief Test function used for setOtherCallAvailableStatus.
     */
    @Test
    public void test_setOtherCallAvailableStatus() throws Exception {
        List<CallData> callDataList=new ArrayList<>();
        CallData callData = new CallData(8,"8787665544",
                0,mDeviceId,"91",true,
                true,true,true);
        callDataList.add(callData);
        Method method = IncomingCallModel.class.getDeclaredMethod("setOtherCallAvailableStatus", List.class);
        method.setAccessible(true);
        method.invoke(mIncomingCallModel, callDataList);
    }
    /**
     * @brief Test function used sets screen active status as false
     */
    @Test
    public void test_setActiveStatus_false() {
        mIncomingCallModel.setActiveStatus(false);
    }

    /**
     * @brief Test function used get screen active status false
     */
    @Test
    public void test_getActiveStatus_false() {
        mIncomingCallModel.setActiveStatus(false);
        assertEquals(false, mIncomingCallModel.getActiveStatus());
    }

    /**
     * @brief Test function used to set the incoming calldata instance to Model
     */
    @Test
    public void test_setIncomingCallData_withValue() {
        mCallData = new CallData(2, "8787665544", 4,
                                 "5", "91", true,
                                 true, true, true);
        mIncomingCallModel.setIncomingCallData(mCallData);
    }

    /**
     * @brief Test function returns the instance of incoming calldata.
     */
    @Test
    public void test_getIncomingCallData_withValue() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        List<CallData> mCallDataList = null;
        Method method = IncomingCallModel.class.getDeclaredMethod("getIncomingCallData", List.class);
        method.setAccessible(true);
        method.invoke(mIncomingCallModel, mCallDataList );
    }

    /**
     * @brief Test function used to set the incoming calldata with null value
     */
    @Test
    public void test_setIncomingCallData_null() {
        mCallData = null;
        mIncomingCallModel.setIncomingCallData(mCallData);
    }

    /**
     * @brief Test function used to sets screen transfer status as true
     */
    @Test
    public void test_setTransferStatus_true() {
        mIncomingCallModel.setTransferStatus(true);
    }

    /**
     * @brief Test function for get screen transfer status true
     */
    @Test
    public void test_getTransferStatus_true() {
        mIncomingCallModel.setTransferStatus(true);
        assertEquals(true, mIncomingCallModel.getTransferStatus());
    }

    /**
     * @brief Test function used to sets screen transfer status as false
     */
    @Test
    public void test_setTransferStatus_false() {
        mIncomingCallModel.setTransferStatus(false);
    }

    /**
     * @brief Test function for get screen transfer status false
     */
    @Test
    public void test_getTransferStatus_false() {
        mIncomingCallModel.setTransferStatus(false);
        assertEquals(false, mIncomingCallModel.getTransferStatus());
    }

    /**
     * @brief Test for incoming call Transfer functionality
     */
    @Test
    public void test_incomingCallTransfer() throws Exception {
        mCallData.setCallId(12);
        mCallData.setDeviceId("1234");
        IncomingCallModel.getInstance();
        mIncomingCallModel.incomingCallTransfer(mCallData);
        verify(mPhoneServiceInterface, atLeastOnce()).acceptIncomingCall(mCallData);
        mIncomingCallModel.setTransferStatus(true);
    }

    /**
     * @brief Test for incoming call Transfer functionality after call status active
     */
    @Test
    public void test_transfer() throws Exception {
        mCallData.setDeviceId("1234");
        String deviceId = mCallData.getDeviceId();
        IncomingCallModel.getInstance();
        mIncomingCallModel.transfer(mCallData);
        verify(mDeviceServiceInterface, atLeastOnce()).disconnectAudio(deviceId);
    }

    /**
     * @brief To test sending call details to service when multi call is accepted.
     */
    @Test
    public void test_acceptMultiPhoneIncomingCall() {

        List<CallData> mCallDataList = new ArrayList<>();
        CallData callData = new CallData(8, "8787665544",
                                         4, mDeviceId, "91", true,
                                         true, true, true);
        mCallDataList.add(callData);
        ICallDetailsModel callDetailsModelInstance = mock(CallDetailsModel.class);
        when(callDetailsModelInstance.getCallsToTerminateForIncomingFragment(mDeviceId))
                .thenReturn(mCallDataList);
        mIncomingCallModel.acceptMultiPhoneIncomingCall(callData);
        verify(mPhoneServiceInterface, atLeastOnce()).acceptIncomingCall(callData);
    }
    /**
     * @brief To test sending call details to service when multi call is accepted.
     */
    @Test
    public void test_acceptMultiPhoneIncomingCallNull() {
        mIncomingCallModel.acceptMultiPhoneIncomingCall(null);

    }

    /**
     * @throws NoSuchFieldException:   Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @brief To test closing of  incoming call notification
     */
    @Test
    public void test_closeIncomingCall() throws NoSuchFieldException, IllegalAccessException {

        List<CallData> mCallDataList = new ArrayList<>();
        CallData callData = new CallData(7, "8787665544",
                                         4, mDeviceId, "91", true,
                                         true, true, true);
        mCallDataList.add(callData);
        Field field = mIncomingCallModel.getClass().getDeclaredField("mIncomingCallData");
        field.setAccessible(true);
        field.set(mIncomingCallModel, mIncomingCallData);
        mIncomingCallModel.setIncomingCallData(mCallData);
        mIncomingCallModel.closeIncomingCall(callData);
    }

    /**
     * @throws NoSuchFieldException:   Represents NoSuchFieldException.
     * @throws IllegalAccessException: Represents IllegalAccessException.
     * @brief To test for transferring incoming call notification
     */
    @Test
    public void test_incomingCallTransferCheck() throws NoSuchFieldException,
                                                        IllegalAccessException {
        boolean transferStatus = true;
        CallData callData = new CallData(0, "8787665544",
                                         4, mDeviceId, "91", true,
                                         true, true, true);
        Field field = mIncomingCallModel.getClass().getDeclaredField("mIncomingCallData");
        field.setAccessible(true);
        field.set(mIncomingCallModel, mIncomingCallData);
        Field booleanField = mIncomingCallModel.getClass().getDeclaredField("mIsTransfer");
        booleanField.setAccessible(true);
        mIncomingCallModel.setTransferStatus(transferStatus);
        mIncomingCallModel.setIncomingCallData(callData);
        mIncomingCallModel.incomingCallTransferCheck(callData);
    }

    /**
     * @brief Test to check incoming call status.
     */
    @Test
    public void test_incomingCallStatusCheck() {
        List<CallData> mCallDataList = new ArrayList<>();
        CallData callData = new CallData(4, "8787665544",
                                         4, mDeviceId, "91", true,
                                         true, true, true);
        mCallDataList.add(callData);
        CallData callDataResult = mIncomingCallModel.incomingCallStatusCheck(mCallDataList);
        assertEquals(mCallData, callDataResult);
    }
    /**
     * @brief Test to check SetIIncomingStatusChangeListener.
     */
    @Test
    public void testSetIIncomingStatusChangeListener() throws Exception {
        mIncomingCallModel.setIIncomingStatusChangeListener(null);
    }
    /**
     * @brief Test to check IncomingCallAccept.
     */
    @Test
    public void testIncomingCallAccept() throws Exception {

        mIncomingCallModel.incomingCallAccept(new CallData(7, "8787665544",
                                                           4, mDeviceId, "91", true,
                                                           true, true, true));
    }
    /**
     * @brief Test to check AcceptMultiPhoneIncomingCall.
     */
    @Test
    public void testAcceptMultiPhoneIncomingCall() throws Exception {

        mIncomingCallModel.acceptMultiPhoneIncomingCall(new CallData(7, "8787665544",
                                                                     4, mDeviceId, "91", true,
                                                                     true, true, true));
    }
    /**
     * @brief Test to check GetReceiptNumber.
     */
    @Test
    public void testGetReceiptNumber() throws Exception {
        int result = mIncomingCallModel.getReceiptNumber();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test to check getIsCallOnTwoPhones.
     */
    @Test
    public void testGetIsCallOnTwoPhones() throws Exception {
        boolean result = mIncomingCallModel.getIsCallOnTwoPhones();
        Assert.assertEquals(true, result);
    }
    /**
     * @brief Test to check IncomingCallReject.
     */

    @Test
    public void testIncomingCallReject() throws Exception {

        mIncomingCallModel.incomingCallReject(new CallData(0, "callNumber", 0, "deviceId",
                                                           "telecomCallId", true, true, true, true));
    }
    /**
     * @brief Test to check IncomingCallTransfer.
     */
    @Test
    public void testIncomingCallTransfer() throws Exception {

        mIncomingCallModel.incomingCallTransfer(new CallData(0, "callNumber", 0, "deviceId",
                                                             "telecomCallId", true, true, true,
                                                             true));
    }
    /**
     * @brief Test to check Transfer.
     */
    @Test
    public void testTransfer() throws Exception {

        mIncomingCallModel.transfer(new CallData(0, "callNumber", 0, "deviceId", "telecomCallId",
                                                 true, true, true, true));
    }
    /**
     * @brief Test to check GetTransferStatus.
     */
    @Test
    public void testGetTransferStatus() throws Exception {
        boolean result = mIncomingCallModel.getTransferStatus();
        Assert.assertEquals(true, result);
    }
    /**
     * @brief Test to check SetTransferStatus.
     */
    @Test
    public void testSetTransferStatus() throws Exception {
        mIncomingCallModel.setTransferStatus(true);
    }

    /**
     * @brief Test to check rebindSuccessPhoneService.
     */
    @Test
    public void testRebindSuccessPhoneService() throws Exception {
        mIncomingCallModel.rebindSuccessPhoneService();
    }

    /**
     * @brief Test to check GetCallWaitingForAudioTransfer.
     */
    @Test
    public void testGetCallWaitingForAudioTransfer() throws Exception {
        CallData result = mIncomingCallModel.getCallWaitingForAudioTransfer();

    }
    /**
     * @brief Test to check SetCallWaitingForAudioTransfer.
     */
    @Test
    public void testSetCallWaitingForAudioTransfer() throws Exception {
        mIncomingCallModel.setCallWaitingForAudioTransfer(new CallData(0, "callNumber", 0,
                                                                       "deviceId",
                                                                       "telecomCallId", true,
                                                                       true, true, true));
    }
    /**
     * @brief Test to check SetIsCallOnTwoPhones.
     */
    @Test
    public void testSetIsCallOnTwoPhones() throws Exception {
        when(sIncomingCallModel.getActiveStatus()).thenReturn(true);

        mIncomingCallModel.setIsCallOnTwoPhones(true);
    }
    /**
     * @brief Test to check CloseIncomingCallSucess.
     */
    @Test
    public void testCloseIncomingCall() throws Exception {
        mIncomingCallModel.closeIncomingCall(new CallData(0, "callNumber", 0, "deviceId",
                                                          "telecomCallId", true, true, true, true));
    }

    /**
     * @brief Test to check CloseIncomingCallSucess.
     */
    @Test
    public void testCloseIncomingCallNull() throws Exception {
        mIncomingCallModel.closeIncomingCall(null);
    }
    /**
     * @brief Test to check closeIncomingCallPopupBroadcast.
     */
    @Test
    public void testCloseIncomingCallPopupBroadcast() throws Exception {
        PopupManager popupManager=mock(PopupManager.class);
        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        Bundle bundle=mock(Bundle.class);
        mIncomingCallModel.closeIncomingCallPopupBroadcast(bundle);
    }
    /**
     * @brief Test to check CloseIncomingCallSucess.
     */
    @Test
    public void testCloseIncomingCallSucess() throws Exception {
        mIncomingCallModel.closeIncomingCall(new CallData(0, "callNumber", 0, "deviceId",
                                                          "telecomCallId", true, true, true, true));

    }

    /**
     * @brief Test function used for rebindSuccessDeviceManager
     */
    @Test
    public void testRebindSuccessDeviceManager() {
        mIncomingCallModel.rebindSuccessDeviceManager();
    }

    /**
     * @brief Test function used for getIncomingCallData.
     */
    @Test
    public void testGetIncomingCallData() throws Exception {

        List<CallData> callDataList=new ArrayList<>();
        CallData callData = new CallData(4,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);


        callDataList.add(callData);
        Method method = IncomingCallModel.class.getDeclaredMethod("getIncomingCallData", List.class);
        method.setAccessible(true);
        method.invoke(mIncomingCallModel, callDataList);
    }

    /**
     * @brief Test function used for isIncomingInSameDevice.
     */
    @Test
    public void testIsIncomingInSameDevice() throws Exception {
        List<CallData> callDataList=new ArrayList<>();
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);


        callDataList.add(callData);
        Method method = IncomingCallModel.class.getDeclaredMethod("isIncomingInSameDevice", List.class);
        method.setAccessible(true);
        method.invoke(mIncomingCallModel, callDataList);
    }

    /**
     * @brief Test function used for checkIncomingCallAndShowPopup.
     */
    @Test
    public void testCheckIncomingCallAndShowPopup() throws Exception {
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        Method method = IncomingCallModel.class.getDeclaredMethod("checkIncomingCallAndShowPopup");
        method.setAccessible(true);
        method.invoke(mIncomingCallModel);
    }

    /**
     * @brief Test to check CloseIncomingCallPopup.
     */
    @Test
    public void testCloseIncomingCallPopup() throws Exception {
        PopupManager popupManager=mock(PopupManager.class);
        PowerMockito.mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        mIncomingCallModel.closeIncomingCallPopup();
    }

    /**
     * @brief Test to check setIncomingCallDisplayStatus.
     */
    @Test
    public void testSetIncomingCallDisplayStatus_true() throws Exception {
        mIncomingCallModel.setIncomingCallDisplayStatus(true);
    }

    /**
     * @brief Test to check setIncomingCallDisplayStatus.
     */
    @Test
    public void testSetIncomingCallDisplayStatus_false() throws Exception {
        mIncomingCallModel.setIncomingCallDisplayStatus(false);
    }
    /**
     * @brief Test to check IncomingCallStatusCheckSucess.
     */
    @Test
    public void testIncomingCallTransferCheckSucess(){
        mIncomingCallModel.incomingCallTransferCheck(new CallData(0, "callNumber", 0, "deviceId",
                                                                  "telecomCallId", true, true,
                                                                  true, true));
}
    /**
     * @brief Test to check IncomingCallStatusCheckSucess with call data as null.
     */
    @Test
    public void testIncomingCallTransferCheckSucessNull(){
        mIncomingCallModel.incomingCallTransferCheck(null);
    }
    /**
     * @brief Test to check IncomingCallStatusCheckSucess.
     */
    @Test
    public void testIncomingCallStatusCheckSucess() throws Exception {

 mIncomingCallModel.incomingCallStatusCheck(Arrays.<CallData>asList(new CallData(0, "callNumber", 0, "deviceId", "telecomCallId", true, true, true, true)));
    }

    /**
     * @brief Test to check IncomingCallStatusCheckSuccess.
     */
    @Test
    public void testIncomingCallStatusCheckSuccess() throws Exception {
        mIncomingCallModel.incomingCallStatusCheck(Arrays.<CallData>asList(new CallData(0, "callNumber", 0, "deviceId", "telecomCallId", true, true, true, true)));
    }
    /**
     * @brief Test to check ChangeRingtoneMuteStatus.
     */
    @Test
    public void testChangeRingtoneMuteStatus() throws Exception {
        mIncomingCallModel.changeRingtoneMuteStatus();
    }

    /**
     * @brief Test to check packageNameOnTopActivityChanged.
     */
    @Test
    public void test_packageNameOnTopActivityChanged() throws Exception {
        mIncomingCallModel.packageNameOnTopActivityChanged(null);
    }

    /**
     * @brief Test to check GetRingtoneMuteStatus.
     */
    @Test
    public void testGetRingtoneMuteStatus() throws Exception {
        when(mPhoneServiceInterface.getRingtoneMuteStatus()).thenReturn(true);

        boolean result = mIncomingCallModel.getRingtoneMuteStatus();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test to check UnMuteRingtone.
     */
    @Test
    public void testUnMuteRingtone() throws Exception {


        mIncomingCallModel.unMuteRingtone();
    }

    /**
     * @brief Test to check getValidCallListSize.
     */
    @Test
    public void testGetValidCallListSize() throws Exception {

        List<CallData> callDataList=new ArrayList<>();
        mIncomingCallModel.callStatusChanged(callDataList);
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);


        callDataList.add(callData);
        mIncomingCallModel.getValidCallListSize(callDataList);
    }

    /**
     * @brief Test to check updateRingtoneMuteStatus.
     */
    @Test
    public void testupdateRingtoneMuteStatus() throws Exception {
        IIncomingCallModel.IIncomingStatusChange mIncomingStatusChangeListener=mock(IIncomingCallModel.IIncomingStatusChange.class);
        setPrivateField("mIncomingStatusChangeListener",mIncomingStatusChangeListener);
        mIncomingCallModel.updateRingtoneMuteStatus(true);
    }

    /**
     * @brief Test to check updateRingtoneMuteStatus when Incoming Status Change Listener is null.
     */
    @Test
    public void testupdateRingtoneMuteStatusNull() throws Exception {
        IIncomingCallModel.IIncomingStatusChange mIncomingStatusChangeListener=mock(IIncomingCallModel.IIncomingStatusChange.class);
        setPrivateField("mIncomingStatusChangeListener",null);
        mIncomingCallModel.updateRingtoneMuteStatus(true);
    }
    /**
     * @brief Test to check callStatusChanged.
     */
    @Test
    public void testCallStatusChanged() throws Exception {

        List<CallData> callDataList=new ArrayList<>();
        mIncomingCallModel.callStatusChanged(callDataList);
        CallData callData = new CallData(7,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);


        callDataList.add(callData);

        setPrivateField("mCallDataWaitingAudio",callData);
        mIncomingCallModel.callStatusChanged(callDataList);
        List<Integer>  mCallIdsToTerminate=new ArrayList<>();
        mCallIdsToTerminate.add(91);
        setPrivateField("mCallIdsToTerminate",mCallIdsToTerminate);
        mIncomingCallModel.callStatusChanged(callDataList);
    }
    /**
     * @brief Test to check callStatusChanged when call data list is null
     */
    @Test
    public void testCallStatusChangedNull() throws Exception {
        mIncomingCallModel.callStatusChanged(null);
    }

    /**
     * @brief Test to check incomingcallAcceptCheck.
     */
    @Test
    public void testincomingcallAcceptCheck() throws Exception {

        List<CallData> callDataList=new ArrayList<>();
        mIncomingCallModel.callStatusChanged(callDataList);
        CallData callData = new CallData(0,"8787665544",
                4,mDeviceId,"91",true,
                true,true,true);
        setPrivateField("mIncomingCallData",callData);
        setPrivateField("mIsActive",true);
        callDataList.add(callData);
        IIncomingCallModel.IIncomingStatusChange mIncomingStatusChangeListener=mock(IIncomingCallModel.IIncomingStatusChange.class);
        setPrivateField("mIncomingStatusChangeListener",mIncomingStatusChangeListener);
        Method method = IncomingCallModel.class.getDeclaredMethod("incomingcallAcceptCheck", CallData.class);
        method.setAccessible(true);
        method.invoke(mIncomingCallModel, callData);
    }


    /**
     * @brief Private method to create innerclass object for FetchSearchList
     */

    private Object phoneBookModel_InnerClass(String innerclass) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.domain.model.IncomingCallModel$"+innerclass);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(IncomingCallModel.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mIncomingCallModel);

    }

    /**
     * @brief Test method used to test onPostExecute() in innerclass FetchSearchList.
     */
    @Test
    public void testFetchSearchList_onPostExecute() throws Exception {
        Object IncomingCallTransferDuration = phoneBookModel_InnerClass("IncomingCallTransferDuration");
        Method mMethod = IncomingCallTransferDuration.getClass().getDeclaredMethod("run");
        String[] strings=new String[]{"Sample"};
        mMethod.invoke(IncomingCallTransferDuration);

    }

    /**
     * @brief Test to check callDurationChanged.
     */
    @Test
    public void testCallDurationChanged() throws Exception {
        mIncomingCallModel.callDurationChanged(1, 0);
    }
    /**
     * @brief Test to check setIncomingCallReceiptNumber.
     */
    @Test
    public void testSetIncomingCallReceiptNumber() throws Exception {
        mIncomingCallModel.setIncomingCallReceiptNumber(1);
    }
    /**
     * @brief Test to check callAudioTransferStatusChanged.
     */
    @Test
    public void testCallAudioTransferStatusChanged() throws Exception {
        mIncomingCallModel.callAudioTransferStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test to check callMuteStatusChanged.
     */
    @Test
    public void testCallMuteStatusChanged() throws Exception {
        mIncomingCallModel.callMuteStatusChanged(0);
    }

    /**
     * @brief Test to check onDeviceDataStatusChanged.
     */
    @Test
    public void testOnDeviceDataStatusChanged() throws Exception {
        DeviceData deviceData = new DeviceData();
        mIncomingCallModel.onDeviceDataStatusChanged(deviceData);
    }

    /**
     * @brief Test to check onAudioGatewayStateChanged.
     */
    @Test
    public void testOnAudioGatewayStateChanged() throws Exception {
        DeviceData deviceData = new DeviceData();
        mIncomingCallModel.onAudioGatewayStateChanged(deviceData);
    }

    /**
     * @brief Test to check onSupportedProfileListChanged.
     */
    @Test
    public void testOnSupportedProfileListChanged() throws Exception {
        DeviceData deviceData = new DeviceData();
        mIncomingCallModel.onSupportedProfileListChanged(deviceData);
    }

    /**
     * @brief Test to check onActivePhoneChanged.
     */
    @Test
    public void testOnActivePhoneChanged() throws Exception {
        mIncomingCallModel.onActivePhoneChanged(mDeviceId);
    }

    /**
     * @brief Test to check onHfpConnectionStatusChanged.
     */
    @Test
    public void testOnHfpConnectionStatusChanged() throws Exception {
        mIncomingCallModel.onHfpConnectionStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test to check onPbapConnectionStatusChanged.
     */
    @Test
    public void testOnPbapConnectionStatusChanged() throws Exception {
        mIncomingCallModel.onPbapConnectionStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test to check onA2dpConnectionStatusChanged.
     */
    @Test
    public void testOnA2dpConnectionStatusChanged() throws Exception {
        mIncomingCallModel.onA2dpConnectionStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test to check onAvrcpConnectionStatusChanged.
     */
    @Test
    public void testOnAvrcpConnectionStatusChanged() throws Exception {
        mIncomingCallModel.onAvrcpConnectionStatusChanged(mDeviceId, 0);
    }

    /**
     * @brief Test to check onProjectionConnectionStatusChanged.
     */
    @Test
    public void testOnProjectionConnectionStatusChanged() throws Exception {
        mIncomingCallModel.onProjectionConnectionStatusChanged(mDeviceId, 0, 0);
    }

    /**
     * @brief Test to check onDeviceDeletion.
     */
    @Test
    public void testOnDeviceDeletion() throws Exception {
        DeviceData deviceData = new DeviceData();
        mIncomingCallModel.onDeviceDeletion(mDeviceId, true, deviceData);
    }

    /**
     * @brief Test to check onBtDeviceCapabilitiesChanged.
     */
    @Test
    public void testOnBtDeviceCapabilitiesChanged() throws Exception {
        mIncomingCallModel.onBtDeviceCapabilitiesChanged(mDeviceId);
    }

    /**
     * @brief Test to check onProjectionScreenShowing.
     */
    @Test
    public void testOnProjectionScreenShowing() throws Exception {
        mIncomingCallModel.onProjectionScreenShowing(true);
    }

    /**
     * @brief Test to check notifyTbmCallStateChanged.
     */
    @Test
    public void testNotifyTbmCallStateChanged() throws Exception {
        mIncomingCallModel.notifyTbmCallStateChanged(0);
    }

    /**
     * @brief Test to check isAnyOtherCallAvailable.
     */
    @Test
    public void testIsAnyOtherCallAvailable() throws Exception {
        boolean result = mIncomingCallModel.isAnyOtherCallAvailable();
        assertEquals(false, result);
    }
}
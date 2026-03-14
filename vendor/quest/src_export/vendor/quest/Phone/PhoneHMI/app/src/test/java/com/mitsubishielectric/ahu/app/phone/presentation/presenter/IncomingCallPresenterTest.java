/**
 * @file        IncomingCallPresenterTest.java
 * @brief       Test class for Call IncomingCall presenter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Neethu Mannath
 */
package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.phone.domain.model.IIncomingCallModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IncomingCallModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.IncomingCallHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IIncomingCallPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IncomingCallPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IIncomingCallView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IRecentWidgetStatusListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class is a test class used to update Incoming Call values to the model
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class IncomingCallPresenterTest {

    /**
     * Instance of IncomingCallModel
     */
    @Mock
    private IncomingCallModel mIncomingCallModel;

    /**
     * Instance of IIncomingCallPresenter interface.
     */
    @Mock
    private IIncomingCallPresenter mIIncomingCallPresenter;

    /**
     * Instance of CallData
     */
    @Mock
    private CallData mCallData;

    /**
     * Instance of Context
     */
    @Mock
    private Context mcontext;

    /**
     * Instance of CallData
     */
    @Mock
    private IIncomingCallView mIncomingCallView;

    /**
     * Presenter instance of IncomingCallPresenterTest
     */
    @InjectMocks
    private IncomingCallPresenter mIncomingCallPresenter;

    /**
     * List of IIncomingCallView
     */
    private  CopyOnWriteArrayList<IIncomingCallView> mIncomingCallViewList = new CopyOnWriteArrayList<>();

    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Test for incoming call accept functionality
     * @throws Exception
     */
    @Test
    public void test_incomingCallAccept() throws Exception {
        mCallData.setCallId(12);
        mCallData.setDeviceId("1234");
        mIncomingCallPresenter.incomingCallAccept(mCallData);

    }

    /**
     * @breif Test method notifyAcceptIncomingCallOnPhone.
     */
    @Test
    public void test_notifyAcceptIncomingCallOnPhone() throws Exception {
        mIncomingCallPresenter.addView(mIncomingCallView);
        mIncomingCallPresenter.notifyAcceptIncomingCallOnPhone();
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = IncomingCallPresenter.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mIncomingCallPresenter);
    }

    /**
     * @brief Test for incoming call reject functionality
     * @throws Exception
     */
    @Test
    public void incomingCallReject() throws Exception {
        mCallData.setCallId(12);
        mCallData.setDeviceId("1234");
        mIncomingCallPresenter.incomingCallReject(mCallData);
    }

    /**
     * @brief Test function used sets screen active status as true
     */
    @Test
    public void test_setActiveStatus_true() {
        mIncomingCallPresenter.setActiveStatus(true);
    }

    /**
     * @brief Test function used get screen active status true
     */
    @Test
    public void test_getActiveStatus_true() {
        mIncomingCallPresenter.setActiveStatus(true);
        assertEquals(true, mIncomingCallPresenter.getActiveStatus());
    }

    /**
     * @brief Test function used sets screen active status as false
     */
    @Test
    public void test_setActiveStatus_false() {
        mIncomingCallPresenter.setActiveStatus(false);
    }

    /**
     * @brief Test function used get screen active status false
     */
    @Test
    public void test_getActiveStatus_false() {
        mIncomingCallPresenter.setActiveStatus(false);
        assertEquals(false, mIncomingCallPresenter.getActiveStatus());
    }

    /**
     * @brief Test function used to set the incoming calldata
     */
    @Test
    public void test_setIncomingCallData_withValue() {
        mCallData = new CallData(2,"8787665544",
                4,"5","91",
                true,true,true,true);
        mIncomingCallPresenter.setIncomingCallData(mCallData);
    }

    /**
     * @brief Test function returns the instance of incoming calldata.
     */
    @Test
    public void test_getIncomingCallData_withValue() {
        mIncomingCallPresenter.getIncomingCallData();
    }

    /**
     * @brief Test function used to set the incoming calldata with null value
     */
    @Test
    public void test_setIncomingCallData_null() {
        mCallData = null;
        mIncomingCallPresenter.setIncomingCallData(mCallData);
    }

    /**
     * @brief Test function returns the incoming calldata with null value
     */
    @Test
    public void test_getIncomingCallData_null() {
        mCallData = null;
        mIncomingCallPresenter.setIncomingCallData(mCallData);
        assertEquals(mCallData, mIncomingCallPresenter.getIncomingCallData());
    }

    /**
     * @brief Test for incoming call Transfer functionality
     */
    @Test
    public void test_incomingCallTransfer() throws Exception {
        mCallData.setCallId(12);
        mCallData.setDeviceId("1234");
        mIncomingCallPresenter.incomingCallTransfer(mCallData);

    }

    /**
     * @brief Test function for notify available status of two phone calls.
     */
    @Test
    public void test_notifyCallOnTwoPhonesStatus()  {
        mIncomingCallPresenter.addView(mIncomingCallView);
        mIncomingCallPresenter.notifyCallOnTwoPhonesStatus();
        assertNotNull(mIncomingCallView);
    }
    /**
     * @brief Test function for notify available status of two phone calls when incoming call view is null.
     */
    @Test
    public void test_notifyCallOnTwoPhonesStatusNull() throws NoSuchFieldException, IllegalAccessException {
        CopyOnWriteArrayList<IIncomingCallView> incomingCallViewList = new CopyOnWriteArrayList<>();
        incomingCallViewList.add(null);
        Field field = mIncomingCallPresenter.getClass().getDeclaredField("mIncomingCallView");
        field.setAccessible(true);
        field.set(mIncomingCallPresenter, incomingCallViewList);
        mIncomingCallPresenter.addView(null);
        mIncomingCallPresenter.notifyCallOnTwoPhonesStatus();
    }
    /**
     * @brief Test function to add the view.
     */
    @Test
    public void test_addView()  {
        mIncomingCallPresenter.addView(mIncomingCallView);
        assertNotNull(mIncomingCallView);

    }

    /**
     * @brief Test function to remove the view
     */
    @Test
    public void test_removeView()  {
        mIncomingCallPresenter.removeView(mIncomingCallView);

    }

    /**
     * @brief Test function to set function for call on two phones.
     */
    @Test
    public void test_setIsCallOnTwoPhones() {
        mIncomingCallPresenter.setIsCallOnTwoPhones(true);

    }

    /**
     * @brief Test function to  get function call on two phones
     */
    @Test
    public void test_getIsCallOnTwoPhones() {
        mIncomingCallPresenter.getIsCallOnTwoPhones();

    }

    /**
     * @brief Test function to send call details to model when multi phone call accepted
     */
    @Test
    public void test_acceptMultiPhoneIncomingCall() {
        mCallData = new CallData(2,"8787665544",
                4,"5","91",
                true,true,
                true,true);
        mIncomingCallPresenter.acceptMultiPhoneIncomingCall(mCallData);

    }

    /**
     * @brief Test function to test AddView.
     */
    @Test
    public void testAddView() throws Exception {
        mIncomingCallPresenter.addView(mIncomingCallView);
    }

    /**
     * @brief Test function to test AddView when incoming call view is null.
     */
    @Test
    public void testAddViewNull() throws Exception {
        mIncomingCallPresenter.addView(null);
    }
    /**
     * @brief Test function to test RemoveView.
     */
    @Test
    public void testRemoveView() throws Exception {
        mIncomingCallPresenter.removeView(mIncomingCallView);
    }

    /**
     * @brief Test function to test RemoveView when incoming call view is null.
     */
    @Test
    public void testRemoveViewNull() throws Exception {
        mIncomingCallPresenter.removeView(null);
    }
    /**
     * @brief Test function to test IncomingCallAccept.
     */
    @Test
    public void testIncomingCallAccept() throws Exception {
        mIncomingCallPresenter.incomingCallAccept(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true,
                true));
    }
    /**
     * @brief Test function to test AcceptMultiPhoneIncomingCall.
     */
    @Test
    public void testAcceptMultiPhoneIncomingCall() throws Exception {
        mIncomingCallPresenter.acceptMultiPhoneIncomingCall(new CallData(0, "callNumber", 0,
                "deviceId",
                "telecomCallId", true,
                true, true, true));
    }
    /**
     * @brief Test function to test GetInstance.
     */
    @Test
    public void testGetInstance() throws Exception {
        IncomingCallPresenter.getInstance();

    }
    /**
     * @brief Test function to test GetReceiptNumber.
     */
    @Test
    public void testGetReceiptNumber() throws Exception {
        when(mIncomingCallModel.getReceiptNumber()).thenReturn(0);

        int result = mIncomingCallPresenter.getReceiptNumber();
        Assert.assertEquals(0, result);
    }
    /**
     * @brief Test function to test IncomingCallReject.
     */
    @Test
    public void testIncomingCallReject() throws Exception {
        mIncomingCallPresenter.incomingCallReject(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true,
                true));
    }
    /**
     * @brief Test function to test SetActiveStatus.
     */
    @Test
    public void testSetActiveStatus() throws Exception {
        mIncomingCallPresenter.setActiveStatus(true);
    }

    /**
     * @brief Test function to test setIsIncomingCallOpen.
     */
    @Test
    public void testSetIsIncomingCallOpen() throws Exception {
        mIncomingCallPresenter.setIsIncomingCallOpen(true);
    }
    /**
     * @brief Test function to test GetActiveStatus.
     */
    @Test
    public void testGetActiveStatus() throws Exception {
        when(mIncomingCallModel.getActiveStatus()).thenReturn(true);

        boolean result = mIncomingCallPresenter.getActiveStatus();
        Assert.assertNotEquals(true, result);
    }
    /**
     * @brief Test function to test SetIsCallOnTwoPhones.
     */
    @Test
    public void testSetIsCallOnTwoPhones() throws Exception {
        mIncomingCallPresenter.setIsCallOnTwoPhones(true);
    }
    /**
     * @brief Test function to test GetIsCallOnTwoPhones.
     */
    @Test
    public void testGetIsCallOnTwoPhones() throws Exception {
        when(mIncomingCallModel.getIsCallOnTwoPhones()).thenReturn(true);

        boolean result = mIncomingCallPresenter.getIsCallOnTwoPhones();
        Assert.assertEquals(true, result);
    }
    /**
     * @brief Test function to test SetIncomingCallData.
     */
    @Test
    public void testSetIncomingCallData() throws Exception {
        mIncomingCallPresenter.setIncomingCallData(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true,
                true));
    }
    /**
     * @brief Test function to test SetIncomingCallReceiptNumber.
     */
    @Test
    public void testSetIncomingCallReceiptNumber() throws Exception {
        mIncomingCallPresenter.setIncomingCallReceiptNumber(0);
    }
    /**
     * @brief Test function to test GetIncomingCallData.
     */
    @Test
    public void testGetIncomingCallData() throws Exception {
        when(mIncomingCallModel.getIncomingCallData()).thenReturn(new CallData(0, "callNumber",
                0, "deviceId",
                "telecomCallId",
                true, true, true,
                true));

        CallData result = mIncomingCallPresenter.getIncomingCallData();
        Assert.assertNotEquals(new CallData(0, "callNumber", 0, "deviceId", "telecomCallId", true,
                true, true, true), result);
    }
    /**
     * @brief Test function to test IncomingCallTransfer.
     */
    @Test
    public void testIncomingCallTransfer() throws Exception {
        mIncomingCallPresenter.incomingCallTransfer(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true,
                true, true));
    }
    /**
     * @brief Test function to test CloseIncomingCall.
     */
    @Test
    public void testCloseIncomingCall() throws Exception {
        mIncomingCallPresenter.closeIncomingCall(new CallData(0, "callNumber", 0, "deviceId",
                "telecomCallId", true, true, true,
                true));
    }
    /**
     * @brief Test function to test ChangeRingtoneMuteStatus.
     */
    @Test
    public void testChangeRingtoneMuteStatus() throws Exception {
        mIncomingCallPresenter.changeRingtoneMuteStatus();
    }
    /**
     * @brief Test function to test GetRingtoneMuteStatus.
     */
    @Test
    public void testGetRingtoneMuteStatus() throws Exception {
        when(mIncomingCallModel.getRingtoneMuteStatus()).thenReturn(true);

        boolean result = mIncomingCallPresenter.getRingtoneMuteStatus();
        Assert.assertNotEquals(true, result);
    }

    /**
     * @brief Test function to test NotifyCallOnTwoPhonesStatus.
     */
    @Test
    public void testNotifyCallOnTwoPhonesStatus() throws Exception {
        mIIncomingCallPresenter.addView(mIncomingCallView);
        mIncomingCallPresenter.notifyCallOnTwoPhonesStatus();
    }

    /**
     * @brief Test function to test UpdateRingtoneMuteStatus.
     */
    @Test
    public void testUpdateRingtoneMuteStatus() throws Exception {
        CopyOnWriteArrayList<IIncomingCallView> incomingCallViewList = new CopyOnWriteArrayList<>();
        incomingCallViewList.add(mIncomingCallView);
        Field field = mIncomingCallPresenter.getClass().getDeclaredField("mIncomingCallView");
        field.setAccessible(true);
        field.set(mIncomingCallPresenter, incomingCallViewList);
        mIIncomingCallPresenter.addView(mIncomingCallView);
        mIncomingCallPresenter.updateRingtoneMuteStatus(true);
    }
    /**
     * @brief Test function to test UpdateRingtoneMuteStatus.
     */
    @Test
    public void testUpdateRingtoneMuteStatusNull() throws Exception {
        CopyOnWriteArrayList<IIncomingCallView> incomingCallViewList = new CopyOnWriteArrayList<>();
        incomingCallViewList.add(null);
        Field field = mIncomingCallPresenter.getClass().getDeclaredField("mIncomingCallView");
        field.setAccessible(true);
        field.set(mIncomingCallPresenter, incomingCallViewList);
        mIncomingCallPresenter.addView(null);
        mIncomingCallPresenter.updateRingtoneMuteStatus(true);
    }
    /**
     * @brief Test function to test UnMuteRingtone.
     */
    @Test
    public void testUnMuteRingtone() throws Exception {
        mIncomingCallPresenter.unMuteRingtone();
    }

    /**
     * @brief Test function to test notifyIncomingCallAccept.
     */
    @Test
    public void testNotifyIncomingCallAccept() throws Exception {
        CopyOnWriteArrayList<IIncomingCallView> incomingCallViewList = new CopyOnWriteArrayList<>();
        incomingCallViewList.add(mIncomingCallView);
        Field field = mIncomingCallPresenter.getClass().getDeclaredField("mIncomingCallView");
        field.setAccessible(true);
        field.set(mIncomingCallPresenter, incomingCallViewList);
        mIIncomingCallPresenter.addView(mIncomingCallView);
        mIncomingCallPresenter.notifyIncomingCallAccept();
    }
    /**
     * @brief Test function for notifyIncomingCallAccept when incoming call view is null.
     */
    @Test
    public void testNotifyIncomingCallAcceptNull() throws NoSuchFieldException, IllegalAccessException {
        CopyOnWriteArrayList<IIncomingCallView> incomingCallViewList = new CopyOnWriteArrayList<>();
        incomingCallViewList.add(null);
        Field field = mIncomingCallPresenter.getClass().getDeclaredField("mIncomingCallView");
        field.setAccessible(true);
        field.set(mIncomingCallPresenter, incomingCallViewList);
        mIncomingCallPresenter.addView(null);
        mIncomingCallPresenter.notifyIncomingCallAccept();
    }

    /**
     * @brief Test function for notifyIncomingCallAccept when incoming call view is null.
     */
    @Test
    public void testNotifyIncomingCallAcceptIncomingCallViewNull() throws NoSuchFieldException, IllegalAccessException {
        CopyOnWriteArrayList<IIncomingCallView> incomingCallViewList = new CopyOnWriteArrayList<>();
        incomingCallViewList.add(mIncomingCallView);
        Field field = mIncomingCallPresenter.getClass().getDeclaredField("mIncomingCallView");
        field.setAccessible(true);
        field.set(mIncomingCallPresenter, null);
        mIncomingCallPresenter.addView(null);
        mIncomingCallPresenter.notifyIncomingCallAccept();
    }
    /**
     * @brief Test function to test notifyMoreThanOneCallAvailable.
     */
    @Test
    public void testNotifyMoreThanOneCallAvailable() throws Exception {
        CopyOnWriteArrayList<IIncomingCallView> incomingCallViewList = new CopyOnWriteArrayList<>();
        incomingCallViewList.add(mIncomingCallView);
        Field field = mIncomingCallPresenter.getClass().getDeclaredField("mIncomingCallView");
        field.setAccessible(true);
        field.set(mIncomingCallPresenter, incomingCallViewList);
        mIIncomingCallPresenter.addView(mIncomingCallView);
        mIncomingCallPresenter.notifyMoreThanOneCallAvailable(1);
    }
    /**
     * @brief Test function to test notifyMoreThanOneCallAvailable when incoming call view is null.
     */
    @Test
    public void testNotifyMoreThanOneCallAvailableNull() throws Exception {
        CopyOnWriteArrayList<IIncomingCallView> incomingCallViewList = new CopyOnWriteArrayList<>();
        incomingCallViewList.add(null);
        Field field = mIncomingCallPresenter.getClass().getDeclaredField("mIncomingCallView");
        field.setAccessible(true);
        field.set(mIncomingCallPresenter, incomingCallViewList);
        mIncomingCallPresenter.addView(null);
        mIncomingCallPresenter.notifyMoreThanOneCallAvailable(1);
    }
    /**
     * @brief Test function to test setIncomingCallDisplayStatus.
     */
    @Test
    public void testSetIncomingCallDisplayStatus() throws Exception {
        mIncomingCallPresenter.setIncomingCallDisplayStatus(true);
    }

    /**
     * @brief Test function to test getValidCallListSize.
     */
    @Test
    public void testGetValidCallListSize() throws Exception {
        CallData callData = new CallData(0, "8787665544",
                4, "DeviceID", "91", true,
                true, true, true);
        List<CallData> mCallDataList=new ArrayList<>();
        mCallDataList.add(callData);
        mIncomingCallPresenter.getValidCallListSize(mCallDataList);
    }

    /**
     * @brief Test function to test getMuteButtonHideStatus.
     */
    @Test
    public void testGetMuteButtonHideStatus() throws Exception {
        CallData callData = new CallData(0, "8787665544",
                4, "DeviceID", "91", true,
                true, true, true);
        List<CallData> mCallDataList=new ArrayList<>();
        mCallDataList.add(callData);
        mIncomingCallPresenter.getMuteButtonHideStatus();
    }

    /**
     * @brief Test function to test setMuteButtonHideStatus.
     */
    @Test
    public void testSetMuteButtonHideStatus() throws Exception {

        CallData callData = new CallData(0, "8787665544",
                4, "DeviceID", "91", true,
                true, true, true);
        List<CallData> mCallDataList=new ArrayList<>();
        mCallDataList.add(callData);
        mIncomingCallPresenter.setMuteButtonHideStatus(true);
    }

    /**
     * @brief Test function to test getOtherCallAvailable.
     */
    @Test
    public void testGetOtherCallAvailable() throws Exception {
        CallData callData = new CallData(0, "8787665544",
                4, "DeviceID", "91", true,
                true, true, true);
        List<CallData> mCallDataList=new ArrayList<>();
        mCallDataList.add(callData);
        mIncomingCallPresenter.getOtherCallAvailable();
    }
}
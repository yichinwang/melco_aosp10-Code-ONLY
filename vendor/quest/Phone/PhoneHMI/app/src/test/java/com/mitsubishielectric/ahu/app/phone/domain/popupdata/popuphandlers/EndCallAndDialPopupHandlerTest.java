/**
 * @file EndCallAndDialPopupHandlerTest.java
 * @brief Test class for NoProjectionDevicePopupHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shanooj P P
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, CallDetailsPresenter.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class})
public class EndCallAndDialPopupHandlerTest {

    EndCallAndDialPopupHandler mEndCallAndDialPopupHandler;

    EndCallAndDialPopupHandler.EndCallAndDialPopupReceiver mEndCallAndDialPopupReceiver;

    @Mock
    Context mContext;

    @Mock
    PopupServiceModel mPopupServiceModel;

    @Mock
    PhoneUtilities mPhoneUtilities;

    @Mock
    PopupManager mPopupManager;

    @Mock
    Intent mIntent;

    @Mock
    IPhonePresenter mPhoneFragmentPresenter;

    @Mock
    IPopupServicePresenter mPopupServicePresenter;

    @Mock
    IDeviceDetailsPresenter mDeviceDetailsPresenter;

    @Mock
    IPhoneBookPresenter mPhoneBookPresenter;

    @Mock
    IDeviceSettingsPresenter mDeviceSettingsPresenter;

    @Mock
    ICallDetailsPresenter mCallDetailsPresenter;

    CallData mCallData;

    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(PendingIntent.class));


        PowerMockito.mockStatic(PopupServiceModel.class);
        mPopupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(mPopupServiceModel);

        PowerMockito.mockStatic(PhoneUtilities.class);
        mPhoneUtilities = PowerMockito.mock(PhoneUtilities.class);


        PowerMockito.mockStatic(PopupManager.class);
        mPopupManager = PowerMockito.mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        mPhoneFragmentPresenter = PowerMockito.mock(PhoneFragmentPresenter.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);

        PowerMockito.mockStatic(PhoneBookPresenter.class);
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        when(PhoneBookPresenter.getInstance()).thenReturn(mPhoneBookPresenter);

        PowerMockito.mockStatic(DeviceSettingsPresenter.class);
        mDeviceSettingsPresenter = PowerMockito.mock(DeviceSettingsPresenter.class);
        when(DeviceSettingsPresenter.getInstance(mContext)).thenReturn(mDeviceSettingsPresenter);

        PowerMockito.mockStatic(CallDetailsPresenter.class);
        mCallDetailsPresenter = PowerMockito.mock(CallDetailsPresenter.class);
        when(CallDetailsPresenter.getInstance()).thenReturn(mCallDetailsPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        mCallData = new CallData(2, "8787665544",
                4, "5", "91", true,
                true, true, true);

        MockitoAnnotations.openMocks(this);

        mEndCallAndDialPopupHandler = new EndCallAndDialPopupHandler(mContext, mCallData, "8787665544", "AA");
        mEndCallAndDialPopupReceiver = new EndCallAndDialPopupHandler.EndCallAndDialPopupReceiver();
    }

    @Test
    public void test_showPopup() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getResourceString(mContext, "phone_end_call_and_dial_textview_message"))
                .thenReturn("aa");

        mEndCallAndDialPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_10_1_p() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field fields = mEndCallAndDialPopupHandler.getClass().getDeclaredField("mScreenSize");
        fields.setAccessible(true);
        fields.set(mEndCallAndDialPopupHandler, 8);

        when(PhoneUtilities.getResourceString(mContext, "phone_end_call_and_dial_textview_message"))
                .thenReturn("aa");

        mEndCallAndDialPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_popupPresenter_null() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field fields = mEndCallAndDialPopupHandler.getClass().getDeclaredField("mScreenSize");
        fields.setAccessible(true);
        fields.set(mEndCallAndDialPopupHandler, 8);

        Field pp = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pp.setAccessible(true);
        pp.set(mEndCallAndDialPopupHandler, null);

        when(PhoneUtilities.getResourceString(mContext, "phone_end_call_and_dial_textview_message"))
                .thenReturn("aa");

        mEndCallAndDialPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_Context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field contxt = mEndCallAndDialPopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mEndCallAndDialPopupHandler, null);

        mEndCallAndDialPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_onListViewGetView() {
        mEndCallAndDialPopupHandler.onListViewGetView(1, 123, 3);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mEndCallAndDialPopupHandler.onSeekBarProgressChanged(1,1,1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mEndCallAndDialPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mEndCallAndDialPopupHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mEndCallAndDialPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mEndCallAndDialPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mEndCallAndDialPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mEndCallAndDialPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() throws Exception {
        mEndCallAndDialPopupHandler.onStateChanged(6, 1, 123);
    }

    @Test
    public void test_onPopupShowComplete() {
        mEndCallAndDialPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_callStatusChanged() {
        List<CallData> callData = new ArrayList<>();
        mEndCallAndDialPopupHandler.callStatusChanged(callData);
    }

    @Test
    public void test_updateCallDuration() {
        mEndCallAndDialPopupHandler.updateCallDuration(1,1);
    }

    @Test
    public void test_callAudioTransferStatusChanged() {
        mEndCallAndDialPopupHandler.callAudioTransferStatusChanged("aa",1);
    }

    @Test
    public void test_callMuteStatusChanged() {
        mEndCallAndDialPopupHandler.callMuteStatusChanged(1);
    }

    @Test
    public void test_removeMultiCallScreen() {
        List<CallData> callData = new ArrayList<>();
        mEndCallAndDialPopupHandler.removeMultiCallScreen(callData);
    }

    @Test
    public void test_closePU0047Popup() {
        mEndCallAndDialPopupHandler.closePU0047Popup();
    }

    @Test
    public void test_closeEndCallAndDialPopup() {
        mEndCallAndDialPopupHandler.closeEndCallAndDialPopup();
    }

    @Test
    public void test_dismissEndCallAndDialPopup() {
        mEndCallAndDialPopupHandler.dismissEndCallAndDialPopup();
    }

    @Test
    public void test_dismissEndCallAndDialPopup_notInvalid() throws Exception {

        Field sReceiptNumber = mEndCallAndDialPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEndCallAndDialPopupHandler, 5);

        mEndCallAndDialPopupHandler.dismissEndCallAndDialPopup();
    }

    @Test
    public void test_handleClickYes() {
        mEndCallAndDialPopupHandler.handleClickYes();
    }

    @Test
    public void test_handleClickYes_no() throws Exception {

        Field sActionYesSelected = mEndCallAndDialPopupHandler.getClass().getDeclaredField("sActionYesSelected");
        sActionYesSelected.setAccessible(true);
        sActionYesSelected.set(mEndCallAndDialPopupHandler, false);

        Field sReceiptNumber = mEndCallAndDialPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEndCallAndDialPopupHandler, 5);

        mEndCallAndDialPopupHandler.handleClickYes();
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mEndCallAndDialPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEndCallAndDialPopupHandler, 5);

        mEndCallAndDialPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close_invalid_receipt() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mEndCallAndDialPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEndCallAndDialPopupHandler, -1);

        mEndCallAndDialPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        HashMap<Integer, EndCallAndDialPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(1, mEndCallAndDialPopupHandler);

        Field rcm = mEndCallAndDialPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mEndCallAndDialPopupHandler, sReceiptInstanceMap);

        Field sReceiptNumber = mEndCallAndDialPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEndCallAndDialPopupHandler, 1);

        mEndCallAndDialPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes_1() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        HashMap<Integer, EndCallAndDialPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(1, mEndCallAndDialPopupHandler);

        Field rcm = mEndCallAndDialPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mEndCallAndDialPopupHandler, sReceiptInstanceMap);

        Field sReceiptNumber = mEndCallAndDialPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEndCallAndDialPopupHandler, 5);

        mEndCallAndDialPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        mEndCallAndDialPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_null() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");
        mEndCallAndDialPopupReceiver.onReceive(mContext, null);
    }

    @Test
    public void test_cancelPopup_popupManger_null() throws Exception {
        Method method = mEndCallAndDialPopupHandler.getClass().getDeclaredMethod("cancelPopup");
        method.setAccessible(true);

        when(PopupManager.getInstance()).thenReturn(null);
        method.invoke(mEndCallAndDialPopupHandler);
    }


    @Test
    public void test_setRemoteViewButton_popupManger_null() throws Exception {
        Method method = mEndCallAndDialPopupHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);

        when(PopupManager.getInstance()).thenReturn(null);
        RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.popup_two_button);
        method.invoke(mEndCallAndDialPopupHandler, "",1,"",views);
    }

    @Test
    public void test_setRemoteViewText_remoteview_null() throws Exception {
        Method method = mEndCallAndDialPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);

        when(PopupManager.getInstance()).thenReturn(null);
        RemoteViews views = null;
        method.invoke(mEndCallAndDialPopupHandler,views);
    }

}
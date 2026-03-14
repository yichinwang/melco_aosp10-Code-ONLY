/**
 * @file PreviousConnectionLostHandlerTest.java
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

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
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
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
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
import java.util.HashMap;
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
public class PreviousConnectionLostHandlerTest {

    PreviousConnectionLostHandler mPreviousConnectionLostHandler;

    PreviousConnectionLostHandler.PreviousConnectionLostReceiver mPreviousConnectionLostReceiver;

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

        MockitoAnnotations.openMocks(this);

        mPreviousConnectionLostHandler = new PreviousConnectionLostHandler(mContext);
        mPreviousConnectionLostReceiver = new PreviousConnectionLostHandler.PreviousConnectionLostReceiver();

    }

    @Test
    public void test_showPopup_phone() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putString(DeviceConstants.BUNDLE_CONNECTED_PHONE_TYPE, "PHONE");
        bundle.putString(DeviceConstants.BUNDLE_CONNECTED_PHONE_NAME, "device");
        bundle.putString(DeviceConstants.BUNDLE_DISCONNECTED_NAME, "2nd device");

        when(PhoneUtilities.checkDeviceName(mContext, "device")).thenReturn("new");
        when(PhoneUtilities.checkDeviceName(mContext, "2nd device")).thenReturn("old");

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DeviceErrorPopup.CONNECTION_LOST_PHONE))
                .thenReturn("aa");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPreviousConnectionLostHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_audio() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putString(DeviceConstants.BUNDLE_CONNECTED_PHONE_TYPE, "AUDIO");
        bundle.putString(DeviceConstants.BUNDLE_CONNECTED_PHONE_NAME, "device");
        bundle.putString(DeviceConstants.BUNDLE_DISCONNECTED_NAME, "2nd device");

        when(PhoneUtilities.checkDeviceName(mContext, "device")).thenReturn("new");
        when(PhoneUtilities.checkDeviceName(mContext, "2nd device")).thenReturn("old");

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DeviceErrorPopup.CONNECTION_LOST_AUDIO))
                .thenReturn("aa");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPreviousConnectionLostHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_phoneandaudio() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putString(DeviceConstants.BUNDLE_CONNECTED_PHONE_TYPE, "PHONEANDAUDIO");
        bundle.putString(DeviceConstants.BUNDLE_CONNECTED_PHONE_NAME, "device");
        bundle.putString(DeviceConstants.BUNDLE_DISCONNECTED_NAME, "2nd device");

        when(PhoneUtilities.checkDeviceName(mContext, "device")).thenReturn("new");
        when(PhoneUtilities.checkDeviceName(mContext, "2nd device")).thenReturn("old");

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DeviceErrorPopup.CONNECTION_LOST_PHONE_AND_AUDIO))
                .thenReturn("aa");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPreviousConnectionLostHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_default() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putString(DeviceConstants.BUNDLE_CONNECTED_PHONE_TYPE, "PHOAUDIO");
        bundle.putString(DeviceConstants.BUNDLE_CONNECTED_PHONE_NAME, "device");
        bundle.putString(DeviceConstants.BUNDLE_DISCONNECTED_NAME, "2nd device");

        when(PhoneUtilities.checkDeviceName(mContext, "device")).thenReturn("new");
        when(PhoneUtilities.checkDeviceName(mContext, "2nd device")).thenReturn("old");

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.DeviceErrorPopup.CONNECTION_LOST_PHONE_AND_AUDIO))
                .thenReturn("aa");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPreviousConnectionLostHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_Context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field contxt = mPreviousConnectionLostHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mPreviousConnectionLostHandler, null);

        mPreviousConnectionLostHandler.showPopup(bundle);
    }

    @Test
    public void test_onPopupShowComplete() {
        mPreviousConnectionLostHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_setReceiptNumber() {
        mPreviousConnectionLostHandler.setReceiptNumber(123, mPreviousConnectionLostHandler);
    }

    @Test
    public void test_onListViewGetView() {
        mPreviousConnectionLostHandler.onListViewGetView(1, 123, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mPreviousConnectionLostHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mPreviousConnectionLostHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mPreviousConnectionLostHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mPreviousConnectionLostHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mPreviousConnectionLostHandler.onStateChanged(0, 1, 123);

    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mPreviousConnectionLostHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mPreviousConnectionLostHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mPreviousConnectionLostHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mPreviousConnectionLostHandler.onStateChanged(2, 1, 123);

    }

    @Test
    public void test_onStateChanged_invalid() throws Exception {

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mPreviousConnectionLostHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mPreviousConnectionLostHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mPreviousConnectionLostHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mPreviousConnectionLostHandler.onStateChanged(6, 1, 123);

    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mPreviousConnectionLostHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mPreviousConnectionLostHandler, 5);

        mPreviousConnectionLostReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close_invalid_receipt() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mPreviousConnectionLostHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mPreviousConnectionLostHandler, -1);

        mPreviousConnectionLostReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mPreviousConnectionLostHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mPreviousConnectionLostHandler, 5);

        mPreviousConnectionLostReceiver.onReceive(mContext, intent);
    }

}
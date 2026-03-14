/**
 * @file MaximumPairedDevicePopupHandlerTest.java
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
public class MaximumPairedDevicePopupHandlerTest {

    MaximumPairedDevicePopupHandler mMaximumPairedDevicePopupHandler;

    MaximumPairedDevicePopupHandler.MaximiumPairedDevicePopupReceiver mMaximiumPairedDevicePopupReceiver;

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

        mMaximumPairedDevicePopupHandler = new MaximumPairedDevicePopupHandler(mContext);
        mMaximiumPairedDevicePopupReceiver = new MaximumPairedDevicePopupHandler.MaximiumPairedDevicePopupReceiver();
    }

    @Test
    public void test_showPopup() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, MaximumPairedDevicePopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(1, mMaximumPairedDevicePopupHandler);

        Field dsp = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        dsp.setAccessible(true);
        dsp.set(mMaximumPairedDevicePopupHandler, sReceiptInstanceMap);

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .MaximumPairedPopup.MAX_PAIRED_DEVICE_TITLE2_TEXT))
                .thenReturn("aa");

        mMaximumPairedDevicePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_context_null() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field contxt = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mMaximumPairedDevicePopupHandler, null);

        mMaximumPairedDevicePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_getBundle() {
        mMaximumPairedDevicePopupHandler.getBundle();
    }

    @Test
    public void test_onPopupShowComplete() {
        mMaximumPairedDevicePopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_setPopupUserAction() {
        mMaximumPairedDevicePopupHandler.setPopupUserAction(true);
    }

    @Test
    public void test_setReceiptNumber() {
        mMaximumPairedDevicePopupHandler.setReceiptNumber(123, mMaximumPairedDevicePopupHandler);
    }

    @Test
    public void test_cancelPopup() {
        mMaximumPairedDevicePopupHandler.cancelPopup(123);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mMaximumPairedDevicePopupHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mMaximumPairedDevicePopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        Field ddp = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mMaximumPairedDevicePopupHandler, mDeviceDetailsPresenter);

        mMaximumPairedDevicePopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mMaximumPairedDevicePopupHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mMaximumPairedDevicePopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        Field ddp = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mMaximumPairedDevicePopupHandler, mDeviceDetailsPresenter);

        mMaximumPairedDevicePopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_isAlreadyShown() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        mMaximumPairedDevicePopupHandler.isAlreadyShown(bundle);
    }

    @Test
    public void test_getReceiptInstanceMap() {
        mMaximumPairedDevicePopupHandler.getReceiptInstanceMap();
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        ConcurrentHashMap<Integer, MaximumPairedDevicePopupHandler> sReceiptInstanceMap = new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(11, mMaximumPairedDevicePopupHandler);

        Field rcm = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mMaximumPairedDevicePopupHandler, sReceiptInstanceMap);

        Field deviceId = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("sNewDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(mMaximumPairedDevicePopupHandler, "aaa");

        Field ddp = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mMaximumPairedDevicePopupHandler, mDeviceDetailsPresenter);

        mMaximiumPairedDevicePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes_nill_deviceid() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        ConcurrentHashMap<Integer, MaximumPairedDevicePopupHandler> sReceiptInstanceMap = new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(11, mMaximumPairedDevicePopupHandler);

        Field rcm = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mMaximumPairedDevicePopupHandler, sReceiptInstanceMap);

        Field ddp = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mMaximumPairedDevicePopupHandler, mDeviceDetailsPresenter);

        mMaximiumPairedDevicePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_no() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.no");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        ConcurrentHashMap<Integer, MaximumPairedDevicePopupHandler> sReceiptInstanceMap = new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(11, mMaximumPairedDevicePopupHandler);

        Field rcm = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mMaximumPairedDevicePopupHandler, sReceiptInstanceMap);

        Field deviceId = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("sNewDeviceId");
        deviceId.setAccessible(true);
        deviceId.set(mMaximumPairedDevicePopupHandler, "aaa");

        Field ddp = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mMaximumPairedDevicePopupHandler, mDeviceDetailsPresenter);

        mMaximiumPairedDevicePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        ConcurrentHashMap<Integer, MaximumPairedDevicePopupHandler> sReceiptInstanceMap = new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(11, mMaximumPairedDevicePopupHandler);

        Field rcm = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mMaximumPairedDevicePopupHandler, sReceiptInstanceMap);


        mMaximiumPairedDevicePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_receipt_notequal() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(1);

        ConcurrentHashMap<Integer, MaximumPairedDevicePopupHandler> sReceiptInstanceMap = new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(11, mMaximumPairedDevicePopupHandler);

        Field rcm = mMaximumPairedDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mMaximumPairedDevicePopupHandler, sReceiptInstanceMap);


        mMaximiumPairedDevicePopupReceiver.onReceive(mContext, intent);
    }
}
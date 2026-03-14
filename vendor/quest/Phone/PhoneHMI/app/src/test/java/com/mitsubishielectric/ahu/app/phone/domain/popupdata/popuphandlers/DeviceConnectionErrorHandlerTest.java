/**
 * @file DeviceConnectionErrorHandlerTest.java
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
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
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
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class})
public class DeviceConnectionErrorHandlerTest {

    DeviceConnectionErrorHandler mDeviceConnectionErrorHandler;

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

    DeviceConnectionErrorHandler.DeviceConnectionErrorReceiver mDeviceConnectionErrorReceiver;

    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(PendingIntent.class));

        PowerMockito.mockStatic(PopupServiceModel.class);
        mPopupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(mPopupServiceModel);

        PowerMockito.mockStatic(PhoneUtilities.class);
        mPhoneUtilities = PowerMockito.mock(PhoneUtilities.class);
        when(mPhoneUtilities.getScreenSize(mContext)).thenReturn(1);

        PowerMockito.mockStatic(PopupManager.class);
        mPopupManager = PowerMockito.mock(PopupManager.class);
        //when(PopupManager.getInstance()).thenReturn(mPopupManager);

        mPhoneFragmentPresenter = PowerMockito.mock(PhoneFragmentPresenter.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);


        MockitoAnnotations.openMocks(this);
        mDeviceConnectionErrorHandler = new DeviceConnectionErrorHandler(mContext);
        mDeviceConnectionErrorReceiver = new DeviceConnectionErrorHandler.DeviceConnectionErrorReceiver();
    }

    @Test
    public void test_showPopup() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getResourceString(mContext, "phone_device_error"))
                .thenReturn("aa");

        mDeviceConnectionErrorHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_10_1_p() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getResourceString(mContext, "phone_device_error"))
                .thenReturn("aa");

        Field screenSize = mDeviceConnectionErrorHandler.getClass().getDeclaredField("mScreenSize");
        screenSize.setAccessible(true);
        screenSize.set(mDeviceConnectionErrorHandler, 8);

        mDeviceConnectionErrorHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field fieldContext = mDeviceConnectionErrorHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeviceConnectionErrorHandler, null);

        mDeviceConnectionErrorHandler.showPopup(bundle);
    }

    @Test
    public void test_onPopupShowComplete() throws Exception {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.registerIntent(mIntent, 11)).thenReturn(true);

        HashMap<Integer, DeviceConnectionErrorHandler> sReceiptInstanceMap = new HashMap<>();

        Field fieldContext = mDeviceConnectionErrorHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeviceConnectionErrorHandler, sReceiptInstanceMap);

        mDeviceConnectionErrorHandler.onPopupShowComplete(11);
    }

    @Test
    public void test_setReceiptNumber() {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.registerIntent(mIntent, 11)).thenReturn(true);
        mDeviceConnectionErrorHandler.setReceiptNumber(11, mDeviceConnectionErrorHandler);
    }

    @Test
    public void test_onListViewGetView() {
        mDeviceConnectionErrorHandler.onListViewGetView(1, 11, 123);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mDeviceConnectionErrorHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mDeviceConnectionErrorHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        HashMap<Integer, DeviceConnectionErrorHandler> sReceiptInstanceMap = new HashMap<>();

        Field fieldContext = mDeviceConnectionErrorHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeviceConnectionErrorHandler, sReceiptInstanceMap);

        mDeviceConnectionErrorHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_show() {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);
        mDeviceConnectionErrorHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);
        mDeviceConnectionErrorHandler.onStateChanged(4, 1, 123);
    }

    @Test
    public void test_isAlreadyShown() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        mDeviceConnectionErrorHandler.isAlreadyShown(bundle);
    }

    @Test
    public void test_onReceive_action_ok() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.ok");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        mDeviceConnectionErrorReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        mDeviceConnectionErrorReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_receipt_null() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.ok");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field fieldContext = mDeviceConnectionErrorHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeviceConnectionErrorHandler, null);

        mDeviceConnectionErrorReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_null() throws Exception {
        mDeviceConnectionErrorReceiver.onReceive(mContext, null);
    }
}
/**
 * @file DeviceManagerInfoPopupHandlerTest.java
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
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
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class})
public class DeviceManagerInfoPopupHandlerTest {

    DeviceManagerInfoPopupHandler mDeviceManagerInfoPopupHandler;

    DeviceManagerInfoPopupHandler.DeviceManagerInfoPopupReceiver mDeviceManagerInfoPopupReceiver;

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
    IDeviceSettingsPresenter mDeviceSettingsPresenter;

    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(PendingIntent.class));

        PowerMockito.mockStatic(PopupServiceModel.class);
        mPopupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(mPopupServiceModel);

        PowerMockito.mockStatic(DeviceSettingsPresenter.class);
        mDeviceSettingsPresenter = PowerMockito.mock(DeviceSettingsPresenter.class);
        when(DeviceSettingsPresenter.getInstance(mContext)).thenReturn(mDeviceSettingsPresenter);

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
        mDeviceManagerInfoPopupHandler = new DeviceManagerInfoPopupHandler(mContext);
        mDeviceManagerInfoPopupReceiver = new DeviceManagerInfoPopupHandler.DeviceManagerInfoPopupReceiver();

    }

    @Test
    public void test_showPopup() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field dsp = mDeviceManagerInfoPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mDeviceManagerInfoPopupHandler, mDeviceSettingsPresenter);

        mDeviceManagerInfoPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field fieldContext = mDeviceManagerInfoPopupHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeviceManagerInfoPopupHandler, null);

        mDeviceManagerInfoPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_popupPresenter() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field dsp = mDeviceManagerInfoPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mDeviceManagerInfoPopupHandler, mDeviceSettingsPresenter);

        Field pp = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pp.setAccessible(true);
        pp.set(mDeviceManagerInfoPopupHandler, null);

        mDeviceManagerInfoPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_onPopupShowComplete() {
        mDeviceManagerInfoPopupHandler.onPopupShowComplete(11);
    }



    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field fieldContext = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeviceManagerInfoPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mDeviceManagerInfoPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mDeviceManagerInfoPopupHandler, sReceiptCancelMap);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        mDeviceManagerInfoPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mDeviceManagerInfoPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        Field dsp = mDeviceManagerInfoPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mDeviceManagerInfoPopupHandler, mDeviceSettingsPresenter);

        mDeviceManagerInfoPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_closeInfoPopup() {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mDeviceManagerInfoPopupHandler.closeInfoPopup();
    }

    @Test
    public void test_onReceive_action_ok() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.ok");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        mDeviceManagerInfoPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        mDeviceManagerInfoPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_ok_null_recept() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.ok");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field fieldContext = mDeviceManagerInfoPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeviceManagerInfoPopupHandler, -1);

        mDeviceManagerInfoPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_null() throws Exception {
        mDeviceManagerInfoPopupReceiver.onReceive(mContext, null);
    }
}
/**
 * @file EditEmergencyTowingPopupHandlerTest.java
 * @brief Test class for NoProjectionDevicePopupHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shanooj P P
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.RemoteException;
import android.text.BidiFormatter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class})
public class EditEmergencyTowingPopupHandlerTest {

    EditEmergencyTowingPopupHandler mEditEmergencyTowingPopupHandler;

    EditEmergencyTowingPopupHandler.EditEmergencyTowingPopupReceiver mEditEmergencyTowingPopupReceiver;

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

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        MockitoAnnotations.openMocks(this);

        mEditEmergencyTowingPopupHandler = new EditEmergencyTowingPopupHandler(mContext, 1, "123");
        mEditEmergencyTowingPopupReceiver = new EditEmergencyTowingPopupHandler.EditEmergencyTowingPopupReceiver();

    }

    @Test
    public void test_showPopup_towing() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field pbp = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sIPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mEditEmergencyTowingPopupHandler, mPhoneBookPresenter);

        when(mPhoneBookPresenter.getDefaultTowingAssistanceNumber()).thenReturn("111");
        when(mPhoneBookPresenter.getUpdatedTowingNumber()).thenReturn("111");

        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getInteger(anyInt())).thenReturn(1);

        mEditEmergencyTowingPopupHandler.showPopup(bundle);
    }


    @Test
    public void test_showPopup_towing_reset() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field pbp = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sIPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mEditEmergencyTowingPopupHandler, mPhoneBookPresenter);

        when(mPhoneBookPresenter.getDefaultTowingAssistanceNumber()).thenReturn("111");
        when(mPhoneBookPresenter.getUpdatedTowingNumber()).thenReturn("1113");

        mEditEmergencyTowingPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_emergency() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field pbp = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sIPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mEditEmergencyTowingPopupHandler, mPhoneBookPresenter);

        Field sCallType = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sCallType");
        sCallType.setAccessible(true);
        sCallType.set(mEditEmergencyTowingPopupHandler, 0);

        mEditEmergencyTowingPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_emergency_popupPresenter_null() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field pbp = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sIPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mEditEmergencyTowingPopupHandler, mPhoneBookPresenter);

        Field sCallType = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sCallType");
        sCallType.setAccessible(true);
        sCallType.set(mEditEmergencyTowingPopupHandler, 0);

        Field fieldmDisplayStatus = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        fieldmDisplayStatus.setAccessible(true);
        fieldmDisplayStatus.set(mEditEmergencyTowingPopupHandler, null);

        mEditEmergencyTowingPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_emergency_context_null() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field sCallType = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sContext");
        sCallType.setAccessible(true);
        sCallType.set(mEditEmergencyTowingPopupHandler, null);

        mEditEmergencyTowingPopupHandler.showPopup(bundle);
    }


    @Test
    public void test_setDisplayPosition() {
        mEditEmergencyTowingPopupHandler.setDisplayPosition();
    }

    @Test
    public void test_onListViewGetView() {
        mEditEmergencyTowingPopupHandler.onListViewGetView(1, 123, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mEditEmergencyTowingPopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pbp = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sIPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mEditEmergencyTowingPopupHandler, mPhoneBookPresenter);

        Field ddp = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mEditEmergencyTowingPopupHandler, mDeviceDetailsPresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mEditEmergencyTowingPopupHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mEditEmergencyTowingPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mEditEmergencyTowingPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pbp = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sIPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mEditEmergencyTowingPopupHandler, mPhoneBookPresenter);

        Field ddp = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mEditEmergencyTowingPopupHandler, mDeviceDetailsPresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mEditEmergencyTowingPopupHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mEditEmergencyTowingPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mEditEmergencyTowingPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() throws Exception {
      mEditEmergencyTowingPopupHandler.onStateChanged(3, 1, 123);
    }

    @Test
    public void test_onPopupShowComplete() {
        mEditEmergencyTowingPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_onHfpConnectionStatusChanged() {
        mEditEmergencyTowingPopupHandler.onHfpConnectionStatusChanged("123", 0);
    }

    @Test
    public void test_onHfpConnectionStatusChanged_else() {
        mEditEmergencyTowingPopupHandler.onHfpConnectionStatusChanged("123", 6);
    }

    @Test
    public void test_onHfpStatusChanged() {
        mEditEmergencyTowingPopupHandler.onHfpStatusChanged("123", 1);
    }

    @Test
    public void test_onA2dpStatusChanged() {
        mEditEmergencyTowingPopupHandler.onA2dpStatusChanged("123", 1);
    }

    @Test
    public void test_onAvrcpStatusChanged() {
        mEditEmergencyTowingPopupHandler.onAvrcpStatusChanged("123", 1);
    }

    @Test
    public void test_onProjectionStatusChanged() {
        mEditEmergencyTowingPopupHandler.onProjectionStatusChanged("123", 2, 1);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEditEmergencyTowingPopupHandler, 1);

        mEditEmergencyTowingPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close_invalid_recept() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEditEmergencyTowingPopupHandler, -1);

        mEditEmergencyTowingPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_edit() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.edit");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEditEmergencyTowingPopupHandler, 1);

        Field pbp = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sIPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mEditEmergencyTowingPopupHandler, mPhoneBookPresenter);

        mEditEmergencyTowingPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_edit_invalid_recept() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.edit");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEditEmergencyTowingPopupHandler, -1);

        mEditEmergencyTowingPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_reset() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.reset");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEditEmergencyTowingPopupHandler, 1);

        Field pbp = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sIPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mEditEmergencyTowingPopupHandler, mPhoneBookPresenter);

        mEditEmergencyTowingPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_reset_invalid_recept() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.reset");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mEditEmergencyTowingPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mEditEmergencyTowingPopupHandler, -1);

        mEditEmergencyTowingPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.e");

        mEditEmergencyTowingPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_setRemoteViewText_null() throws Exception {
        Method method = mEditEmergencyTowingPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        RemoteViews remoteViews = null;
        method.invoke(mEditEmergencyTowingPopupHandler, remoteViews);
    }

    @Test
    public void test_cancel_throw_exception() throws Exception {
        Method method = mEditEmergencyTowingPopupHandler.getClass().getDeclaredMethod("cancelPopup");
        method.setAccessible(true);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(PopupManager.getInstance().cancel(123,true)).thenThrow(new RemoteException());
        method.invoke(mEditEmergencyTowingPopupHandler);
    }


}
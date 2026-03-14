/**
 * @file NoPhoneConnectedPopupHandlerTest.java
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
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
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class, DriverDistractionPresenter.class,DriverDistractionLockPopupHandler.class})
public class NoPhoneConnectedPopupHandlerTest {

    NoPhoneConnectedPopupHandler mNoPhoneConnectedPopupHandler;

    NoPhoneConnectedPopupHandler.NoPhoneConnectedPopupHandlerReceiver mNoPhoneConnectedPopupHandlerReceiver;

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

    @Mock
    IDriverDistractionPresenter mDriverDistractionPresenter;


    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(PendingIntent.class));
        suppress(methodsDeclaredIn(DriverDistractionLockPopupHandler.class));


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

        PowerMockito.mockStatic(DriverDistractionPresenter.class);
        mDriverDistractionPresenter = PowerMockito.mock(DriverDistractionPresenter.class);
        when(DriverDistractionPresenter.getInstance()).thenReturn(mDriverDistractionPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        MockitoAnnotations.openMocks(this);
        mNoPhoneConnectedPopupHandler = new NoPhoneConnectedPopupHandler(mContext);
        mNoPhoneConnectedPopupHandlerReceiver = new NoPhoneConnectedPopupHandler.NoPhoneConnectedPopupHandlerReceiver();
    }

    @Test
    public void test_showPopup() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putString(PhoneHmiConstants.KEY_POPUP_TYPE, "1");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(mPhoneUtilities.getScreenSize(mContext)).thenReturn(1);

        mNoPhoneConnectedPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_10_1_p() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putString(PhoneHmiConstants.KEY_POPUP_TYPE, "1");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(mPhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        mNoPhoneConnectedPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_popupPresenter_null() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putString(PhoneHmiConstants.KEY_POPUP_TYPE, "1");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field pp = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pp.setAccessible(true);
        pp.set(mNoPhoneConnectedPopupHandler, null);

        mNoPhoneConnectedPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_Context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field contxt = mNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mNoPhoneConnectedPopupHandler, null);

        mNoPhoneConnectedPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_getReceiptInstanceMap() {
        mNoPhoneConnectedPopupHandler.getReceiptInstanceMap();
    }

    @Test
    public void test_onListViewGetView() {
        mNoPhoneConnectedPopupHandler.onListViewGetView(1, 123, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mNoPhoneConnectedPopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field ddp = mNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mNoPhoneConnectedPopupHandler, mDeviceDetailsPresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mNoPhoneConnectedPopupHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mNoPhoneConnectedPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mNoPhoneConnectedPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field ddp = mNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mNoPhoneConnectedPopupHandler, mDeviceDetailsPresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mNoPhoneConnectedPopupHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mNoPhoneConnectedPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mNoPhoneConnectedPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalis() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        mNoPhoneConnectedPopupHandler.onStateChanged(5, 1, 123);
    }

    @Test
    public void test_onPopupShowComplete() {
        mNoPhoneConnectedPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_cancelPopup() {
        mNoPhoneConnectedPopupHandler.cancelPopup();
    }

    @Test
    public void test_onDdStateChanged() throws Exception {
        Field ddp = mNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mNoPhoneConnectedPopupHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getSwcEventStatus()).thenReturn(true);

        mNoPhoneConnectedPopupHandler.onDdStateChanged(PhoneConstants.JudgmentType.TYPE_4, PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED);
    }

    @Test
    public void test_onDdStateChanged_swcEvent_false() throws Exception {
        Field ddp = mNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mNoPhoneConnectedPopupHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getSwcEventStatus()).thenReturn(false);

        mNoPhoneConnectedPopupHandler.onDdStateChanged(PhoneConstants.JudgmentType.TYPE_4, PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field sReceiptNumber = mNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mNoPhoneConnectedPopupHandler, 5);

        mNoPhoneConnectedPopupHandlerReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close_popup_instance_null() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(null);

        Field sReceiptNumber = mNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mNoPhoneConnectedPopupHandler, 5);

        mNoPhoneConnectedPopupHandlerReceiver.onReceive(mContext, intent);
    }
}
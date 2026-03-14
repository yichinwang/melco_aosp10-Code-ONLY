/**
 * @file ProjectionNoPhoneConnectedPopupHandlerTest.java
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
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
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
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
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
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import static junit.framework.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class, DriverDistractionPresenter.class,
        BidiFormatter.class, DriverDistractionLockPopupHandler.class})
public class ProjectionNoPhoneConnectedPopupHandlerTest {

    ProjectionNoPhoneConnectedPopupHandler mProjectionNoPhoneConnectedPopupHandler;

    ProjectionNoPhoneConnectedPopupHandler.ProjectionNoPhoneConnectedPopupHandlerReceiver mProjectionNoPhoneConnectedPopupHandlerReceiver;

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
    IDriverDistractionPresenter mDriverDistractionPresenter;

    DeviceData mDeviceData;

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

        PowerMockito.mockStatic(DriverDistractionPresenter.class);
        mDriverDistractionPresenter = PowerMockito.mock(DriverDistractionPresenter.class);
        when(DriverDistractionPresenter.getInstance()).thenReturn(mDriverDistractionPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        BidiFormatter bidiFormatter = Mockito.mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");

        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("45788");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_AVRCP_PROFILE, 8);
        profileMap.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE, 4);
        profileMap.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE, 5);
        profileMap.put(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE, 6);
        mDeviceData.setProfileMap(profileMap);

        MockitoAnnotations.openMocks(this);

        mProjectionNoPhoneConnectedPopupHandler = new ProjectionNoPhoneConnectedPopupHandler(mContext);
        mProjectionNoPhoneConnectedPopupHandlerReceiver = new ProjectionNoPhoneConnectedPopupHandler.ProjectionNoPhoneConnectedPopupHandlerReceiver();
    }

    @Test
    public void showPopup_7() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(1);

        mProjectionNoPhoneConnectedPopupHandler.showPopup(bundle);
    }

    @Test
    public void showPopup_10_25() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(5);

        mProjectionNoPhoneConnectedPopupHandler.showPopup(bundle);
    }

    @Test
    public void showPopup_10_1() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        mProjectionNoPhoneConnectedPopupHandler.showPopup(bundle);
    }

    @Test
    public void showPopup_null_context() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field contxt = mProjectionNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mProjectionNoPhoneConnectedPopupHandler, null);

        mProjectionNoPhoneConnectedPopupHandler.showPopup(bundle);
    }

    @Test
    public void showPopup_null_presenter() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        Field pp = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pp.setAccessible(true);
        pp.set(mProjectionNoPhoneConnectedPopupHandler, null);

        mProjectionNoPhoneConnectedPopupHandler.showPopup(bundle);
    }


    @Test
    public void getReceiptInstanceMap() throws Exception {
        HashMap<Integer, ProjectionNoPhoneConnectedPopupHandler> receiptInstanceMap = new HashMap<>();
        HashMap<Integer, ProjectionNoPhoneConnectedPopupHandler> value = new HashMap<>();
        receiptInstanceMap.put(123, mProjectionNoPhoneConnectedPopupHandler);

        Field sReceiptNumber = mProjectionNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mProjectionNoPhoneConnectedPopupHandler, receiptInstanceMap);

        value = mProjectionNoPhoneConnectedPopupHandler.getReceiptInstanceMap();
        assertEquals(value, receiptInstanceMap);

    }

    @Test
    public void onListViewGetView() {
        mProjectionNoPhoneConnectedPopupHandler.onListViewGetView(1, 123, 3);
    }

    @Test
    public void onSeekBarProgressChanged() {
        mProjectionNoPhoneConnectedPopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mProjectionNoPhoneConnectedPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mProjectionNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mProjectionNoPhoneConnectedPopupHandler, sReceiptCancelMap);

        mProjectionNoPhoneConnectedPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mProjectionNoPhoneConnectedPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mProjectionNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mProjectionNoPhoneConnectedPopupHandler, sReceiptCancelMap);

        Field ddp = mProjectionNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mProjectionNoPhoneConnectedPopupHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getSwcEventStatus()).thenReturn(true);

        mProjectionNoPhoneConnectedPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        mProjectionNoPhoneConnectedPopupHandler.onStateChanged(5, 1, 123);
    }

    @Test
    public void onPopupShowComplete() {
        mProjectionNoPhoneConnectedPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void cancelPopup() {
        mProjectionNoPhoneConnectedPopupHandler.cancelPopup();
    }

    @Test
    public void onDdStateChanged() throws Exception {
        Field ddp = mProjectionNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mProjectionNoPhoneConnectedPopupHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getSwcEventStatus()).thenReturn(true);

        mProjectionNoPhoneConnectedPopupHandler.onDdStateChanged(PhoneConstants.JudgmentType.TYPE_4,
                PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED);
    }

    @Test
    public void onDdStateChanged_swc() throws Exception {
        Field ddp = mProjectionNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mProjectionNoPhoneConnectedPopupHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getSwcEventStatus()).thenReturn(false);

        mProjectionNoPhoneConnectedPopupHandler.onDdStateChanged(PhoneConstants.JudgmentType.TYPE_4,
                PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED);
    }

    @Test
    public void test_onReceive_action_ok() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.ok");

        mProjectionNoPhoneConnectedPopupHandlerReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        mProjectionNoPhoneConnectedPopupHandlerReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_device_manager() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.device_manager");

        Field receiptNumber = mProjectionNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        receiptNumber.setAccessible(true);
        receiptNumber.set(mProjectionNoPhoneConnectedPopupHandler, 1);

        mProjectionNoPhoneConnectedPopupHandlerReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_device_manager_receipt_invalid() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.device_manager");

        Field receiptNumber = mProjectionNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        receiptNumber.setAccessible(true);
        receiptNumber.set(mProjectionNoPhoneConnectedPopupHandler, -1);

        mProjectionNoPhoneConnectedPopupHandlerReceiver.onReceive(mContext, intent);
    }
}
/**
 * @file PairingCompleteHandlerTest.java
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
        BidiFormatter.class, DriverDistractionLockPopupHandler.class, SiriRecognizePopupHandler.class})
public class PairingCompleteHandlerTest {

    PairingCompleteHandler mPairingCompleteHandler;

    PairingCompleteHandler.PairingCompleteReceiver mPairingCompleteReceiver;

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
        suppress(methodsDeclaredIn(SiriRecognizePopupHandler.class));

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

        mPairingCompleteHandler = new PairingCompleteHandler(mContext);
        mPairingCompleteReceiver = new PairingCompleteHandler.PairingCompleteReceiver();
    }

    @Test
    public void test_showPopup() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(mPhoneUtilities.getScreenSize(mContext)).thenReturn(1);

        mPairingCompleteHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_10_1_p() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        Field contxt = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        contxt.setAccessible(true);
        contxt.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getProfileSupportingStatus(
                mDeviceData, PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(true);

        when(mDeviceDetailsPresenter.getCurrentPairedDeviceData()).thenReturn(mDeviceData);

        mPairingCompleteHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_hfp_bta() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        Field contxt = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        contxt.setAccessible(true);
        contxt.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getProfileSupportingStatus(
                mDeviceData, PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(true);
        when(mDeviceDetailsPresenter.getProfileSupportingStatus(
                mDeviceData, PhoneHmiConstants.KEY_A2DP_PROFILE)).thenReturn(true);

        when(mDeviceDetailsPresenter.getCurrentPairedDeviceData()).thenReturn(mDeviceData);

        mPairingCompleteHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_bta() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        Field contxt = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        contxt.setAccessible(true);
        contxt.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getProfileSupportingStatus(
                mDeviceData, PhoneHmiConstants.KEY_A2DP_PROFILE)).thenReturn(true);

        when(mDeviceDetailsPresenter.getCurrentPairedDeviceData()).thenReturn(mDeviceData);

        mPairingCompleteHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_10_1_p_null_devciedata() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        Field contxt = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        contxt.setAccessible(true);
        contxt.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        mPairingCompleteHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_Context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field contxt = mPairingCompleteHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mPairingCompleteHandler, null);

        mPairingCompleteHandler.showPopup(bundle);
    }

    @Test
    public void test_onPopupShowComplete() {
        mPairingCompleteHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_setReceiptNumber() {
        mPairingCompleteHandler.setReceiptNumber(123, mPairingCompleteHandler);
    }

    @Test
    public void test_onListViewGetView() {
        mPairingCompleteHandler.onListViewGetView(1, 123, 3);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mPairingCompleteHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field ddp = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mPairingCompleteHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mPairingCompleteHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mPairingCompleteHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mPairingCompleteHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field ddp = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mPairingCompleteHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mPairingCompleteHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mPairingCompleteHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mPairingCompleteHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onDdStateChanged() {
        mPairingCompleteHandler.onDdStateChanged(1, PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED);
    }

    @Test
    public void test_setPopupUserAction() {
        mPairingCompleteHandler.setPopupUserAction(true);
    }

    @Test
    public void test_onReceive_action_ok() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.ok");

        mDeviceData.setSiriAvailableOrNot(1);


        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(PopupManager.getInstance().getReceiptNumber(intent)).thenReturn(123);

        HashMap<Integer, PairingCompleteHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123, mPairingCompleteHandler);

        Field sReceiptNumber = mPairingCompleteHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mPairingCompleteHandler, receiptInstanceMap);

        Field ddp = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        when(mDeviceDetailsPresenter.getDeviceDataFromDeviceId(mDeviceData.getDeviceId())).thenReturn(mDeviceData);

        mPairingCompleteReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_back() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.back");

        mDeviceData.setSiriAvailableOrNot(1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(PopupManager.getInstance().getReceiptNumber(intent)).thenReturn(123);

        HashMap<Integer, PairingCompleteHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123, mPairingCompleteHandler);

        Field sReceiptNumber = mPairingCompleteHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mPairingCompleteHandler, receiptInstanceMap);

        Field ddp = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        when(mDeviceDetailsPresenter.getDeviceDataFromDeviceId(mDeviceData.getDeviceId())).thenReturn(mDeviceData);

        mPairingCompleteReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        mDeviceData.setSiriAvailableOrNot(1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(PopupManager.getInstance().getReceiptNumber(intent)).thenReturn(123);

        HashMap<Integer, PairingCompleteHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123, mPairingCompleteHandler);

        Field sReceiptNumber = mPairingCompleteHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mPairingCompleteHandler, receiptInstanceMap);

        Field ddp = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        when(mDeviceDetailsPresenter.getDeviceDataFromDeviceId(mDeviceData.getDeviceId())).thenReturn(mDeviceData);

        mPairingCompleteReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_invalid_receipt() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");


        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(PopupManager.getInstance().getReceiptNumber(intent)).thenReturn(123);

        HashMap<Integer, PairingCompleteHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(126, mPairingCompleteHandler);

        Field sReceiptNumber = mPairingCompleteHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mPairingCompleteHandler, receiptInstanceMap);

        Field ddp = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        when(mDeviceDetailsPresenter.getDeviceDataFromDeviceId(mDeviceData.getDeviceId())).thenReturn(mDeviceData);

        mPairingCompleteReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_siri_invalid() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        mDeviceData.setSiriAvailableOrNot(2);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(PopupManager.getInstance().getReceiptNumber(intent)).thenReturn(123);

        HashMap<Integer, PairingCompleteHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(126, mPairingCompleteHandler);

        Field sReceiptNumber = mPairingCompleteHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mPairingCompleteHandler, receiptInstanceMap);

        Field ddp = mPairingCompleteHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mPairingCompleteHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getCurrentPairedDeviceData()).thenReturn(mDeviceData);
        when(mDeviceDetailsPresenter.getDeviceDataFromDeviceId(mDeviceData.getDeviceId())).thenReturn(mDeviceData);

        mPairingCompleteReceiver.onReceive(mContext, intent);
    }
}
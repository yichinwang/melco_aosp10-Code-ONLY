/**
 * @file DeviceDiscoveryHandlerTest.java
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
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
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, DriverDistractionPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, BidiFormatter.class})
public class DeviceDiscoveryHandlerTest {

    DeviceDiscoveryHandler mDeviceDiscoveryHandler;

    DeviceDiscoveryHandler.DeviceDiscoveryReceiver mDeviceDiscoveryReceiver;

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
    IDriverDistractionPresenter mDriverDistractionPresenter;

    private DeviceData mDeviceData;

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

        PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);

        mDriverDistractionPresenter = mock(DriverDistractionPresenter.class);
        PowerMockito.mockStatic(DriverDistractionPresenter.class);
        when(DriverDistractionPresenter.getInstance()).thenReturn(mDriverDistractionPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);


        MockitoAnnotations.openMocks(this);
        mDeviceDiscoveryHandler = new DeviceDiscoveryHandler(mContext);
        mDeviceDiscoveryReceiver = new DeviceDiscoveryHandler.DeviceDiscoveryReceiver();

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
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 0);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, 7);
        profileMap.put(PhoneHmiConstants.KEY_AVRCP_PROFILE, 8);
        profileMap.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE, 4);
        profileMap.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE, 5);
        profileMap.put(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE, 6);
        mDeviceData.setProfileMap(profileMap);
    }

    @Test
    public void test_showPopup() throws Exception {
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, DeviceDiscoveryHandler> sReceiptInstanceMap
                = new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(11, mDeviceDiscoveryHandler);

        Field filField = mDeviceDiscoveryHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        filField.setAccessible(true);
        filField.set(mDeviceDiscoveryHandler, sReceiptInstanceMap);

        Field ddp = mDeviceDiscoveryHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mDeviceDiscoveryHandler, mDeviceDetailsPresenter);
        when(mDeviceDetailsPresenter.getVehicleModel()).thenReturn(53);

        when(PhoneUtilities.getResourceString(mContext, "phone_textview_ssp_pairing_vehicle_device_name_label_text"))
                .thenReturn("aa");

        mDeviceDiscoveryHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_non_torro() throws Exception {
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, DeviceDiscoveryHandler> sReceiptInstanceMap
                = new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(11, mDeviceDiscoveryHandler);

        Field filField = mDeviceDiscoveryHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        filField.setAccessible(true);
        filField.set(mDeviceDiscoveryHandler, sReceiptInstanceMap);

        Field ddp = mDeviceDiscoveryHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mDeviceDiscoveryHandler, mDeviceDetailsPresenter);
        when(mDeviceDetailsPresenter.getVehicleModel()).thenReturn(2);

        when(PhoneUtilities.getResourceString(mContext, "phone_textview_ssp_pairing_vehicle_device_name_label_text"))
                .thenReturn("aa");

        mDeviceDiscoveryHandler.showPopup(bundle);
    }

    @Test
    public void test_test_showPopup_null_context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field fieldContext = mDeviceDiscoveryHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeviceDiscoveryHandler, null);

        mDeviceDiscoveryHandler.showPopup(bundle);
    }

    @Test
    public void test_onPopupShowComplete() {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.registerIntent(mIntent, 11)).thenReturn(true);
        mDeviceDiscoveryHandler.onPopupShowComplete(11);
    }

    @Test
    public void test_setReceiptNumber() {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.registerIntent(mIntent, 11)).thenReturn(true);
        mDeviceDiscoveryHandler.setReceiptNumber(11, mDeviceDiscoveryHandler);
    }

    @Test
    public void test_onListViewGetView() {
        mDeviceDiscoveryHandler.onListViewGetView(1, 11, 123);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mDeviceDiscoveryHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        Field filField = mDeviceDiscoveryHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        filField.setAccessible(true);
        filField.set(mDeviceDiscoveryHandler, mDeviceDetailsPresenter);

        mDeviceDiscoveryHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        Field filField = mDeviceDiscoveryHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        filField.setAccessible(true);
        filField.set(mDeviceDiscoveryHandler, mDeviceDetailsPresenter);

        mDeviceDiscoveryHandler.onStateChanged(0, 1, 123);
    }


    @Test
    public void test_onDdStateChanged() throws Exception {
        Field filField = mDeviceDiscoveryHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        filField.setAccessible(true);
        filField.set(mDeviceDiscoveryHandler, mDeviceDetailsPresenter);
        when(mDeviceDetailsPresenter.getDisplayStatus()).thenReturn(true);

        mDeviceDiscoveryHandler.onDdStateChanged(1, 1);
    }

    @Test
    public void test_onChangeScreen() {
        mDeviceDiscoveryHandler.onChangeScreen(1);
    }

    @Test
    public void test_onDeviceDataStatusChanged() {
        mDeviceDiscoveryHandler.onDeviceDataStatusChanged(mDeviceData);
    }

    @Test
    public void test_getReceiptInstanceMap() {
        mDeviceDiscoveryHandler.getReceiptInstanceMap();
    }

    @Test
    public void test_isPopupShowing() {
        mDeviceDiscoveryHandler.isPopupShowing();
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        mDeviceDiscoveryReceiver.onReceive(mContext, intent);
    }

/*    @Test
    public void test_onReceive_action_search() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.search");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);



        mDeviceDiscoveryReceiver.onReceive(mContext, intent);
    }*/

    @Test
    public void test_onReceive_null() throws Exception {
        mDeviceDiscoveryReceiver.onReceive(mContext, null);
    }
}
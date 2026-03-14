/**
 * @file DndFeatureNotSupportPopupHandlerTest.java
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
import android.os.RemoteException;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, BidiFormatter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class})
public class DndFeatureNotSupportPopupHandlerTest {

    DndFeatureNotSupportPopupHandler mDndFeatureNotSupportPopupHandler;

    DndFeatureNotSupportPopupHandler.DndFeatureNotSupportPopupReceiver mDndFeatureNotSupportPopupReceiver;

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

    DeviceData mDeviceData;

    @Mock
    IDeviceDetailsPresenter mDeviceDetailsPresenter;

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

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);


        BidiFormatter bidiFormatter = Mockito.mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");

        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("123");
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


        MockitoAnnotations.openMocks(this);

        mDndFeatureNotSupportPopupHandler = new DndFeatureNotSupportPopupHandler(mContext, mDeviceData);
        mDndFeatureNotSupportPopupReceiver = new DndFeatureNotSupportPopupHandler.DndFeatureNotSupportPopupReceiver();
    }

    @Test
    public void test_showPopup() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(mDeviceData);

        Field ddp = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mDndFeatureNotSupportPopupHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(deviceDataList);

        mDndFeatureNotSupportPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_10_1_p() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        DeviceData deviceData1 = new DeviceData();
        deviceData1.setDeviceId("AA:BB:CC:DD");

        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(mDeviceData);
        deviceDataList.add(deviceData1);

        Field ddp = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mDndFeatureNotSupportPopupHandler, mDeviceDetailsPresenter);

        Field screenSize = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mScreenSize");
        screenSize.setAccessible(true);
        screenSize.set(mDndFeatureNotSupportPopupHandler, 8);

        Field deviceData = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mDeviceData");
        deviceData.setAccessible(true);
        deviceData.set(mDndFeatureNotSupportPopupHandler, mDeviceData);

        when(mDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(deviceDataList);

        when(PhoneUtilities.getResourceString(mContext, "phone_textview_dnd_message_multidevice"))
                .thenReturn("aa");

        mDndFeatureNotSupportPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field fieldContext = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDndFeatureNotSupportPopupHandler, null);

        mDndFeatureNotSupportPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_onListViewGetView() {
        mDndFeatureNotSupportPopupHandler.onListViewGetView(1, 123, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mDndFeatureNotSupportPopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mDndFeatureNotSupportPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mDndFeatureNotSupportPopupHandler, sReceiptCancelMap);

        mDndFeatureNotSupportPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        Field fieldContext = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        fieldContext.setAccessible(true);
        fieldContext.set(mDndFeatureNotSupportPopupHandler, mDeviceDetailsPresenter);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mDndFeatureNotSupportPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mDndFeatureNotSupportPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() throws Exception {
        Field fieldContext = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        fieldContext.setAccessible(true);
        fieldContext.set(mDndFeatureNotSupportPopupHandler, mDeviceDetailsPresenter);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mDndFeatureNotSupportPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mDndFeatureNotSupportPopupHandler.onStateChanged(5, 1, 123);
    }

    @Test
    public void test_onPopupShowComplete() {
        mDndFeatureNotSupportPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_onHfpStatusChanged() throws Exception {
        Field deviceData = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mDeviceData");
        deviceData.setAccessible(true);
        deviceData.set(mDndFeatureNotSupportPopupHandler, mDeviceData);

        Field mIsPopupOpen = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mIsPopupOpen");
        mIsPopupOpen.setAccessible(true);
        mIsPopupOpen.set(mDndFeatureNotSupportPopupHandler, true);

        mDndFeatureNotSupportPopupHandler.onHfpStatusChanged("123", 0);
    }

    @Test
    public void test_onHfpStatusChanged_catch_block() throws Exception {
        Field deviceData = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mDeviceData");
        deviceData.setAccessible(true);
        deviceData.set(mDndFeatureNotSupportPopupHandler, mDeviceData);

        Field mIsPopupOpen = mDndFeatureNotSupportPopupHandler.getClass().getDeclaredField("mIsPopupOpen");
        mIsPopupOpen.setAccessible(true);
        mIsPopupOpen.set(mDndFeatureNotSupportPopupHandler, true);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        doThrow(RemoteException.class).when(mPopupManager).cancel(123, true);
        //when(PopupManager.getInstance().cancel(123, true)).thenThrow(new RemoteException());

        mDndFeatureNotSupportPopupHandler.onHfpStatusChanged("123", 0);
    }

    @Test
    public void test_onReceive_action_ok() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.ok");

        mDndFeatureNotSupportPopupReceiver.onReceive(mContext, intent);
    }


    @Test
    public void test_onReceive_null() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");
        mDndFeatureNotSupportPopupReceiver.onReceive(mContext, intent);
    }

}
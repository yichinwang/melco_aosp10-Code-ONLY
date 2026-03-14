/**
 * @file DownloadDataPopupHandlerTest.java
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
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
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
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, BidiFormatter.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class})
public class DownloadDataPopupHandlerTest {

    DownloadDataPopupHandler mDownloadDataPopupHandler;

    DownloadDataPopupHandler.DownloadDataPopupReceiver mDownloadDataPopupReceiver;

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

    @Mock
    ExtPopupNotificationListener mExtPopupNotificationListener;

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

        mDownloadDataPopupHandler = new DownloadDataPopupHandler(mContext, mExtPopupNotificationListener, "123");
        mDownloadDataPopupReceiver = new DownloadDataPopupHandler.DownloadDataPopupReceiver();

    }

    @Test
    public void test_showPopup() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field dsp = mDownloadDataPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mDownloadDataPopupHandler, mDeviceSettingsPresenter);

        mDownloadDataPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field dsp = mDownloadDataPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mDownloadDataPopupHandler, mDeviceSettingsPresenter);

        Field pp = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pp.setAccessible(true);
        pp.set(mDownloadDataPopupHandler, null);

        mDownloadDataPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_Context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field contxt = mDownloadDataPopupHandler.getClass().getDeclaredField("sContext");
        contxt.setAccessible(true);
        contxt.set(mDownloadDataPopupHandler, null);

        mDownloadDataPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_onListViewGetView() {
        mDownloadDataPopupHandler.onListViewGetView(1, 123, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mDownloadDataPopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mDownloadDataPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mDownloadDataPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mDownloadDataPopupHandler, sReceiptCancelMap);

        mDownloadDataPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        Field pbp = mDownloadDataPopupHandler.getClass().getDeclaredField("sPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mDownloadDataPopupHandler, mPhoneBookPresenter);

        Field ddp = mDownloadDataPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mDownloadDataPopupHandler, mDeviceDetailsPresenter);

        Field dsp = mDownloadDataPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mDownloadDataPopupHandler, mDeviceSettingsPresenter);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mDownloadDataPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mDownloadDataPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() throws Exception {
        mDownloadDataPopupHandler.onStateChanged(5, 1, 123);
    }

    @Test
    public void test_onPopupShowComplete() {
        mDownloadDataPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_onDeviceDataStatusChanged() throws Exception {

        Field dsp = mDownloadDataPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mDownloadDataPopupHandler, mDeviceSettingsPresenter);

        Field mIsPopupOpen = mDownloadDataPopupHandler.getClass().getDeclaredField("mIsPopupOpen");
        mIsPopupOpen.setAccessible(true);
        mIsPopupOpen.set(mDownloadDataPopupHandler, true);

        ListData mListData = new ListData(1, "3", 4, true);
        mListData.setDeviceData(mDeviceData);
        when(mDeviceSettingsPresenter.getSelectedDevice()).thenReturn(mListData);

        mDownloadDataPopupHandler.onDeviceDataStatusChanged(mDeviceData);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        mDownloadDataPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close_invalid_receiptNumber() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mDownloadDataPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mDownloadDataPopupHandler, -1);

        mDownloadDataPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        Field pbp = mDownloadDataPopupHandler.getClass().getDeclaredField("sPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mDownloadDataPopupHandler, mPhoneBookPresenter);

        mDownloadDataPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes_invalid_receiptNumber() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        Field pbp = mDownloadDataPopupHandler.getClass().getDeclaredField("sPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mDownloadDataPopupHandler, mPhoneBookPresenter);

        Field sReceiptNumber = mDownloadDataPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mDownloadDataPopupHandler, 1);

        mDownloadDataPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_null() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");
        mDownloadDataPopupReceiver.onReceive(mContext, intent);
    }
}
/**
 * @file PreviousConnectionLostHandlerTest.java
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
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, CallDetailsPresenter.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class, BidiFormatter.class})
public class ShortcutPopupHandlerTest {

    ShortcutPopupHandler mShortcutPopupHandler;

    ShortcutPopupHandler.ShortcutPopupReceiver mShortcutPopupReceiver;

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

    DeviceData mDeviceData;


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
        mPhoneBookPresenter = mock(PhoneBookPresenter.class);
        when(PhoneBookPresenter.getInstance()).thenReturn(mPhoneBookPresenter);
        when(mPhoneBookPresenter.getMarketArea()).thenReturn(3);


        PowerMockito.mockStatic(DeviceSettingsPresenter.class);
        mDeviceSettingsPresenter = PowerMockito.mock(DeviceSettingsPresenter.class);
        when(DeviceSettingsPresenter.getInstance(mContext)).thenReturn(mDeviceSettingsPresenter);

        PowerMockito.mockStatic(CallDetailsPresenter.class);
        mCallDetailsPresenter = PowerMockito.mock(CallDetailsPresenter.class);
        when(CallDetailsPresenter.getInstance()).thenReturn(mCallDetailsPresenter);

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
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 0);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, 7);
        profileMap.put(PhoneHmiConstants.KEY_AVRCP_PROFILE, 8);
        profileMap.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE, 4);
        profileMap.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE, 5);
        profileMap.put(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE, 6);
        mDeviceData.setProfileMap(profileMap);

        MockitoAnnotations.openMocks(this);

        mShortcutPopupHandler = new ShortcutPopupHandler(mContext);
        mShortcutPopupReceiver = new ShortcutPopupHandler.ShortcutPopupReceiver();

    }

    @Test
    public void test_showPopup() throws Exception {
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDeviceId("12345");
        favoriteContactData.setDisplayName("sample name");

        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putString(PhoneHmiConstants.KEY_SHORTCUT_ID, "shortcut");

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.MakeACallShortcut.POPUP_TEXT))
                .thenReturn("aa");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field pbp = mShortcutPopupHandler.getClass().getDeclaredField("mPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mShortcutPopupHandler, mPhoneBookPresenter);

        Field ddp = mShortcutPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mShortcutPopupHandler, mDeviceDetailsPresenter);

        when(mPhoneBookPresenter.getShortcut("shortcut")).thenReturn(favoriteContactData);
        when(mDeviceDetailsPresenter.getConnectedDeviceDetails(favoriteContactData.getDeviceId())).thenReturn(mDeviceData);
        when(PhoneUtilities.checkDeviceName(mContext,
                mDeviceData.getDeviceName())).thenReturn("aa");
        when(PhoneUtilities.getContactNameFromRegion(
                3, "sample name")).thenReturn("Sample name");

        mShortcutPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_10_1_p() throws Exception {
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDeviceId("12345");
        favoriteContactData.setDisplayName("sample name");

        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putString(PhoneHmiConstants.KEY_SHORTCUT_ID, "shortcut");

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.MakeACallShortcut.POPUP_TEXT))
                .thenReturn("aa");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field pbp = mShortcutPopupHandler.getClass().getDeclaredField("mPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mShortcutPopupHandler, mPhoneBookPresenter);

        Field ddp = mShortcutPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mShortcutPopupHandler, mDeviceDetailsPresenter);

        Field screensize = mShortcutPopupHandler.getClass().getDeclaredField("mScreenSize");
        screensize.setAccessible(true);
        screensize.set(mShortcutPopupHandler, 8);

        when(mPhoneBookPresenter.getShortcut("shortcut")).thenReturn(favoriteContactData);
        when(mDeviceDetailsPresenter.getConnectedDeviceDetails(favoriteContactData.getDeviceId())).thenReturn(mDeviceData);
        when(PhoneUtilities.checkDeviceName(mContext,
                mDeviceData.getDeviceName())).thenReturn("aa");
        when(PhoneUtilities.getContactNameFromRegion(
                3, "sample name")).thenReturn("Sample name");

        mShortcutPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_popupmanager_null() throws Exception {
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDeviceId("12345");
        favoriteContactData.setDisplayName("sample name");

        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putString(PhoneHmiConstants.KEY_SHORTCUT_ID, "shortcut");

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.MakeACallShortcut.POPUP_TEXT))
                .thenReturn("aa");

        when(PopupManager.getInstance()).thenReturn(null);

        Field pbp = mShortcutPopupHandler.getClass().getDeclaredField("mPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mShortcutPopupHandler, mPhoneBookPresenter);

        Field ddp = mShortcutPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mShortcutPopupHandler, mDeviceDetailsPresenter);

        Field screensize = mShortcutPopupHandler.getClass().getDeclaredField("mScreenSize");
        screensize.setAccessible(true);
        screensize.set(mShortcutPopupHandler, 8);


        when(mPhoneBookPresenter.getShortcut("shortcut")).thenReturn(favoriteContactData);
        when(mDeviceDetailsPresenter.getConnectedDeviceDetails(favoriteContactData.getDeviceId())).thenReturn(mDeviceData);
        when(PhoneUtilities.checkDeviceName(mContext,
                mDeviceData.getDeviceName())).thenReturn("aa");
        when(PhoneUtilities.getContactNameFromRegion(
                3, "sample name")).thenReturn("Sample name");

        mShortcutPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_onListViewGetView() {
        mShortcutPopupHandler.onListViewGetView(1, 123, 3);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mShortcutPopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mShortcutPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mShortcutPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mShortcutPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mShortcutPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mShortcutPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mShortcutPopupHandler.onStateChanged(6, 1, 123);
    }

    @Test
    public void test_onPopupShowComplete() {
        mShortcutPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_onReceive_action_cancel() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_CANCEL);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mShortcutPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mShortcutPopupHandler, 5);

        mShortcutPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_cancel_invalid_receipt() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_CANCEL);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mShortcutPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mShortcutPopupHandler, -1);

        mShortcutPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_cancel_invalid_popupmgr() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_CANCEL);

        when(PopupManager.getInstance()).thenReturn(null);

        mShortcutPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_CLOSE);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mShortcutPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mShortcutPopupHandler, 5);

        mShortcutPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_ok() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_OK);
        intent.putExtra(PhoneHmiConstants.KEY_SHORTCUT_ID, "aa");
        intent.putExtra(PhoneHmiConstants.KEY_SHORTCUT_ID, "shortcut");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mShortcutPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mShortcutPopupHandler, 5);

        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDeviceId("12345");
        favoriteContactData.setDisplayName("sample name");

        Field pbp = mShortcutPopupReceiver.getClass().getDeclaredField("mPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mShortcutPopupReceiver, mPhoneBookPresenter);

        Field ddp = mShortcutPopupReceiver.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mShortcutPopupReceiver, mDeviceDetailsPresenter);

        when(mPhoneBookPresenter.getShortcut("shortcut")).thenReturn(favoriteContactData);

        mShortcutPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_ok_data_null() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_OK);
        intent.putExtra(PhoneHmiConstants.KEY_SHORTCUT_ID, "aa");
        intent.putExtra(PhoneHmiConstants.KEY_SHORTCUT_ID, "shortcut");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mShortcutPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mShortcutPopupHandler, 5);

        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDeviceId("12345");
        favoriteContactData.setDisplayName("sample name");

        Field pbp = mShortcutPopupReceiver.getClass().getDeclaredField("mPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mShortcutPopupReceiver, mPhoneBookPresenter);

        Field ddp = mShortcutPopupReceiver.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mShortcutPopupReceiver, mDeviceDetailsPresenter);

        mShortcutPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_ok_popupmanager_null() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.ACTION_SHORTCUT_BUTTON_CLICK_OK);
        intent.putExtra(PhoneHmiConstants.KEY_SHORTCUT_ID, "aa");
        intent.putExtra(PhoneHmiConstants.KEY_SHORTCUT_ID, "shortcut");

        when(PopupManager.getInstance()).thenReturn(null);

        Field sReceiptNumber = mShortcutPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mShortcutPopupHandler, 5);

        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDeviceId("12345");
        favoriteContactData.setDisplayName("sample name");

        Field pbp = mShortcutPopupReceiver.getClass().getDeclaredField("mPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mShortcutPopupReceiver, mPhoneBookPresenter);

        Field ddp = mShortcutPopupReceiver.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mShortcutPopupReceiver, mDeviceDetailsPresenter);

        mShortcutPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("asdsd");
        intent.putExtra(PhoneHmiConstants.KEY_SHORTCUT_ID, "aa");
        intent.putExtra(PhoneHmiConstants.KEY_SHORTCUT_ID, "shortcut");

        when(PopupManager.getInstance()).thenReturn(null);

        Field sReceiptNumber = mShortcutPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mShortcutPopupHandler, 5);

        FavoriteContactData favoriteContactData = new FavoriteContactData();
        favoriteContactData.setDeviceId("12345");
        favoriteContactData.setDisplayName("sample name");

        Field pbp = mShortcutPopupReceiver.getClass().getDeclaredField("mPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mShortcutPopupReceiver, mPhoneBookPresenter);

        Field ddp = mShortcutPopupReceiver.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mShortcutPopupReceiver, mDeviceDetailsPresenter);

        mShortcutPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_intent_null() throws Exception {
        Intent intent = null;

        when(PopupManager.getInstance()).thenReturn(null);

        mShortcutPopupReceiver.onReceive(mContext, intent);
    }
}
/**
 * @file DeleteDeviceHandlerTest.java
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ISettingDialogCloseListener;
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
import java.lang.reflect.Method;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, DeviceDetailsPresenter.class, PhoneUtilities.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class, PhoneFragmentPresenter.class, DeviceDetailsPresenter.class})
public class DeleteDeviceHandlerTest {

    DeleteDeviceHandler mDeleteDeviceHandler;

    @Mock
    Context mContext;

    @Mock
    ISettingDialogCloseListener mSettingDialogCloseListener;

    @Mock
    PopupManager mPopupManager;

    @Mock
    PopupServiceModel mPopupServiceModel;

    @Mock
    PhoneUtilities mPhoneUtilities;


    IDeviceSettingsPresenter mDeviceSettingsPresenter;

    @Mock
    private Intent mIntent;

    @Mock
    LogUtility mLogUtility;

    @Mock
    IPopupServicePresenter mPopupServicePresenter;

    DeviceData mDeviceData;

    @Mock
    IPhonePresenter mPhoneFragmentPresenter;

    DeleteDeviceHandler.DeleteDeviceReceiver mDeleteDeviceReceiver;

    @Mock
    IDeviceDetailsPresenter mDeviceDetailsPresenter;

    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(DeviceDetailsPresenter.class));
        suppress(methodsDeclaredIn(PendingIntent.class));


        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);

        PowerMockito.mockStatic(PhoneUtilities.class);
        mPhoneUtilities = PowerMockito.mock(PhoneUtilities.class);


        mDeviceSettingsPresenter = PowerMockito.mock(DeviceSettingsPresenter.class);
        PowerMockito.mockStatic(DeviceSettingsPresenter.class);
        when(DeviceSettingsPresenter.getInstance(any())).thenReturn(mDeviceSettingsPresenter);


        // PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        // when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);

        mPhoneFragmentPresenter = PowerMockito.mock(PhoneFragmentPresenter.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);


        PowerMockito.mockStatic(PopupManager.class);
        mPopupManager = PowerMockito.mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        PowerMockito.mockStatic(PopupServiceModel.class);
        mPopupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(mPopupServiceModel);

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

        mDeleteDeviceHandler = new DeleteDeviceHandler(mContext, mSettingDialogCloseListener);
        mDeleteDeviceReceiver = new DeleteDeviceHandler.DeleteDeviceReceiver();

        Field field = mDeleteDeviceHandler.getClass().getDeclaredField("mDeviceSettingsPresenter");
        field.setAccessible(true);
        field.set(mDeleteDeviceHandler, mDeviceSettingsPresenter);

        Field fieldLog = mDeleteDeviceHandler.getClass().getDeclaredField("mLogUtility");
        fieldLog.setAccessible(true);
        fieldLog.set(mDeleteDeviceHandler, mLogUtility);

        Field fieldContext = mDeleteDeviceHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeleteDeviceHandler, mContext);

    }

    @Test
    public void test_showPopup() throws Exception {
        when(mPhoneUtilities.getResourceString(mContext, "phone_textview_delete_device_msg_text")).thenReturn("aa");
        when(mPhoneUtilities.getResourceString(mContext, "phone_textview_delete_device_sub_text")).thenReturn("aa");

        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mDeleteDeviceHandler, mPopupServicePresenter);

        Field deviceData = mDeleteDeviceHandler.getClass().getDeclaredField("mDeviceData");
        deviceData.setAccessible(true);
        deviceData.set(mDeleteDeviceHandler, mDeviceData);

        Field fieldContext = mDeleteDeviceHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeleteDeviceHandler, mContext);


        mDeleteDeviceHandler.showPopup(bundle);

    }

    @Test
    public void test_showPopup_2() throws Exception {


        when(mPhoneUtilities.getResourceString(mContext, "phone_textview_delete_device_msg_text")).thenReturn("aa");
        when(mPhoneUtilities.getResourceString(mContext, "phone_textview_delete_device_sub_text")).thenReturn("aa");
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mDeleteDeviceHandler, mPopupServicePresenter);

        HashMap<Integer, Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE, 2);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE, 1);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE, 2);
        profileMap.put(PhoneHmiConstants.KEY_AVRCP_PROFILE, 8);
        profileMap.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE, 4);
        profileMap.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE, 5);
        profileMap.put(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE, 6);
        mDeviceData.setProfileMap(profileMap);

        Field deviceData = mDeleteDeviceHandler.getClass().getDeclaredField("mDeviceData");
        deviceData.setAccessible(true);
        deviceData.set(mDeleteDeviceHandler, mDeviceData);

        Field fieldContext = mDeleteDeviceHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeleteDeviceHandler, mContext);

        mDeleteDeviceHandler.showPopup(bundle);

    }

    @Test
    public void test_showPopup_context_null() throws Exception {

        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field fieldContext = mDeleteDeviceHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeleteDeviceHandler, null);

        mDeleteDeviceHandler.showPopup(bundle);

    }

    @Test
    public void test_getConnectionStatusForDeleteReq() {
        mDeleteDeviceHandler.getConnectionStatusForDeleteReq(mDeviceData, 1);
    }

    @Test
    public void test_onPopupShowComplete() {
        mDeleteDeviceHandler.onPopupShowComplete(11);
    }

    @Test
    public void test_setReceiptNumber() {
        mDeleteDeviceHandler.setReceiptNumber(11, mDeleteDeviceHandler);
    }

    @Test
    public void test_onListViewGetView() {
        mDeleteDeviceHandler.onListViewGetView(1, 11, 123);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mDeleteDeviceHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged() {
        mDeleteDeviceHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onChangeScreen() {
        mDeleteDeviceHandler.onChangeScreen(1);
    }

    @Test
    public void test_onDeviceDataStatusChanged() throws Exception {

        Field deviceData = mDeleteDeviceHandler.getClass().getDeclaredField("mDeviceData");
        deviceData.setAccessible(true);
        deviceData.set(mDeleteDeviceHandler, mDeviceData);

        ListData mListData = new ListData(1, "3", 4, true);
        mListData.setDeviceData(mDeviceData);
        when(mDeviceSettingsPresenter.getSelectedDevice()).thenReturn(mListData);

        mDeleteDeviceHandler.onDeviceDataStatusChanged(mDeviceData);
    }


    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        HashMap<Integer, DeleteDeviceHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(11, mDeleteDeviceHandler);

        Field field = mDeleteDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mDeleteDeviceHandler, receiptInstanceMap);

        Field field1 = mDeleteDeviceHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        field1.setAccessible(true);
        field1.set(mDeleteDeviceHandler, mDeviceDetailsPresenter);

        Field field2 = mDeleteDeviceHandler.getClass().getDeclaredField("mISettingDialogCloseListener");
        field2.setAccessible(true);
        field2.set(mDeleteDeviceHandler, mSettingDialogCloseListener);

        ListData mListData = new ListData(1, "3", 4, true);
        mListData.setDeviceData(mDeviceData);
        when(mDeviceSettingsPresenter.getSelectedDevice()).thenReturn(mListData);

        mDeleteDeviceReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_checkForLastViewedScreen() throws Exception {
        Method method = mDeleteDeviceHandler.getClass().getDeclaredMethod("checkForLastViewedScreen");
        method.setAccessible(true);

        Field field1 = mDeleteDeviceHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        field1.setAccessible(true);
        field1.set(mDeleteDeviceHandler, mDeviceDetailsPresenter);

        when(mDeviceDetailsPresenter.getPreviousViewedScreen()).thenReturn(14);

        method.invoke(mDeleteDeviceHandler);
    }

    @Test
    public void test_isShowing() throws Exception{
        Method method = mDeleteDeviceHandler.getClass().getDeclaredMethod("isShowing");
        method.setAccessible(true);
        method.invoke(mDeleteDeviceHandler);
    }

}
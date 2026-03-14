/**
 * @file DeleteDataPopupHandlerTest.java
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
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
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupServiceModel.class, DeviceSettingsPresenter.class, PhoneUtilities.class, PopupManager.class, PendingIntent.class, PopupServiceModel.class,
        PhoneFragmentPresenter.class, BidiFormatter.class})
public class DeleteDataPopupHandlerTest {

    DeleteDataPopupHandler mDeleteDataPopupHandler;

    @Mock
    Context mContext;

    @Mock
    ExtPopupNotificationListener mExtPopupNotificationListener;

    @Mock
    PopupServiceModel popupServiceModel;

    @Mock
    IDeviceSettingsPresenter mDeviceSettingsPresenter;

    @Mock
    PhoneUtilities mPhoneUtilities;

    @Mock
    PopupManager mPopupManager;

    @Mock
    private Intent mIntent;

    @Mock
    IPopupServicePresenter mPopupServicePresenter;

    @Mock
    IPhonePresenter mPhoneFragmentPresenter;

    DeviceData mDeviceData;

    DeleteDataPopupHandler.DeleteDataPopupReceiver mDeleteDataPopupReceiver;


    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(PendingIntent.class));

        PowerMockito.mockStatic(PhoneUtilities.class);

        PowerMockito.mockStatic(PopupManager.class);
        mPopupManager = PowerMockito.mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        PowerMockito.mockStatic(PopupServiceModel.class);
        popupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(popupServiceModel);

        mDeviceSettingsPresenter = mock(DeviceSettingsPresenter.class);
        PowerMockito.mockStatic(DeviceSettingsPresenter.class);
        when(DeviceSettingsPresenter.getInstance(mContext)).thenReturn(mDeviceSettingsPresenter);

        mPhoneFragmentPresenter = mock(PhoneFragmentPresenter.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);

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

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        MockitoAnnotations.openMocks(this);
        mDeleteDataPopupHandler = new DeleteDataPopupHandler(mContext, mExtPopupNotificationListener, "deviceID");
        mDeleteDataPopupReceiver = new DeleteDataPopupHandler.DeleteDataPopupReceiver();
    }

    @Test
    public void test_showPopup() throws Exception {
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mDeleteDataPopupHandler, mPopupServicePresenter);

        Field field = mDeleteDataPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        field.setAccessible(true);
        field.set(mDeleteDataPopupHandler, mDeviceSettingsPresenter);

        mDeleteDataPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_context_null() throws Exception {
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field field = mDeleteDataPopupHandler.getClass().getDeclaredField("sContext");
        field.setAccessible(true);
        field.set(mDeleteDataPopupHandler, null);

        mDeleteDataPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_onListViewGetView() {
        mDeleteDataPopupHandler.onListViewGetView(1, 1, 1);
    }


    @Test
    public void test_onStateChanged_shown() {

        mDeleteDataPopupHandler.onStateChanged(0, 1, 1);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        Field field = mDeleteDataPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        field.setAccessible(true);
        field.set(mDeleteDataPopupHandler, mDeviceSettingsPresenter);
        mDeleteDataPopupHandler.onStateChanged(2, 1, 1);
    }

    @Test
    public void test_onPopupShowComplete() {
        mDeleteDataPopupHandler.onPopupShowComplete(1);
    }

    @Test
    public void test_onChangeScreen() {
        mDeleteDataPopupHandler.onChangeScreen(1);
    }

    @Test
    public void test_onDeviceDataStatusChanged() throws Exception {
        Field field = mDeleteDataPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        field.setAccessible(true);
        field.set(mDeleteDataPopupHandler, mDeviceSettingsPresenter);

        ListData mListData = new ListData(1, "3", 4, true);
        mListData.setDeviceData(mDeviceData);
        when(mDeviceSettingsPresenter.getSelectedDevice()).thenReturn(mListData);

        Field field1 = mDeleteDataPopupHandler.getClass().getDeclaredField("mIsPopupOpen");
        field1.setAccessible(true);
        field1.set(mDeleteDataPopupHandler, true);

        mDeleteDataPopupHandler.onDeviceDataStatusChanged(mDeviceData);
    }

    @Test
    public void test_cancle_popup() throws Exception {
        Method method = mDeleteDataPopupHandler.getClass().getDeclaredMethod("cancelPopup");
        method.setAccessible(true);
        method.invoke(mDeleteDataPopupHandler);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");
        mDeleteDataPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        Field field = mDeleteDataPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        field.setAccessible(true);
        field.set(mDeleteDataPopupHandler, 1);

        Field field1 = mDeleteDataPopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        field1.setAccessible(true);
        field1.set(mDeleteDataPopupHandler, mDeviceSettingsPresenter);

        ListData mListData = new ListData(1, "3", 4, true);
        mListData.setDeviceData(mDeviceData);
        when(mDeviceSettingsPresenter.getSelectedDevice()).thenReturn(mListData);

        mDeleteDataPopupReceiver.onReceive(mContext, intent);
        field.setAccessible(true);
        field.set(mDeleteDataPopupHandler, -1);
        mDeleteDataPopupReceiver.onReceive(mContext, intent);

    }

}
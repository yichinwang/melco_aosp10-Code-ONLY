/**
 * @file DisableChargeOnlyModePopupHandlerTest.java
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
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.ProjectionDetailsModel;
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
import java.lang.reflect.Method;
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
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, DeviceSettingsPresenter.class, BidiFormatter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, ProjectionDetailsPresenter.class})
public class DisableChargeOnlyModePopupHandlerTest {

    DisableChargeOnlyModePopupHandler mDisableChargeOnlyModePopupHandler;

    DisableChargeOnlyModePopupHandler.DisableChargeOnlyModePopupReceiver mDisableChargeOnlyModePopupReceiver;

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
    IDeviceSettingsPresenter mDeviceSettingsPresenter;

    @Mock
    ExtPopupNotificationListener mExtPopupNotificationListener;

    DeviceData mDeviceData;

    @Mock
    IDeviceDetailsPresenter mDeviceDetailsPresenter;

    @Mock
    IProjectionDetailsPresenter mProjectionDetailsPresenter;

    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(PendingIntent.class));


        PowerMockito.mockStatic(PopupServiceModel.class);
        mPopupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(mPopupServiceModel);

        PowerMockito.mockStatic(DeviceSettingsPresenter.class);
        mDeviceSettingsPresenter = PowerMockito.mock(DeviceSettingsPresenter.class);
        when(DeviceSettingsPresenter.getInstance(mContext)).thenReturn(mDeviceSettingsPresenter);

        PowerMockito.mockStatic(PhoneUtilities.class);
        mPhoneUtilities = PowerMockito.mock(PhoneUtilities.class);


        PowerMockito.mockStatic(PopupManager.class);
        mPopupManager = PowerMockito.mock(PopupManager.class);
        //when(PopupManager.getInstance()).thenReturn(mPopupManager);

        mPhoneFragmentPresenter = PowerMockito.mock(PhoneFragmentPresenter.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        mProjectionDetailsPresenter = PowerMockito.mock(ProjectionDetailsPresenter.class);
        PowerMockito.mockStatic(ProjectionDetailsPresenter.class);
        when(ProjectionDetailsPresenter.getInstance()).thenReturn(mProjectionDetailsPresenter);

        PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);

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
        mDisableChargeOnlyModePopupHandler = new DisableChargeOnlyModePopupHandler(mContext, mExtPopupNotificationListener, mDeviceData, 0);
        mDisableChargeOnlyModePopupReceiver = new DisableChargeOnlyModePopupHandler.DisableChargeOnlyModePopupReceiver();

    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mDisableChargeOnlyModePopupHandler, sReceiptCancelMap);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field fieldContext = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        fieldContext.setAccessible(true);
        fieldContext.set(mDisableChargeOnlyModePopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mDisableChargeOnlyModePopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field fieldContext = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        fieldContext.setAccessible(true);
        fieldContext.set(mDisableChargeOnlyModePopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);


        mDisableChargeOnlyModePopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);
        mDisableChargeOnlyModePopupHandler.onStateChanged(5, 1, 123);
    }

    @Test
    public void test_onListViewGetView() {
        mDisableChargeOnlyModePopupHandler.onListViewGetView(1, 123, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mDisableChargeOnlyModePopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_showPopup() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mDisableChargeOnlyModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_10_1_p() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(mPhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mDisableChargeOnlyModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field fieldContext = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDisableChargeOnlyModePopupHandler, null);

        mDisableChargeOnlyModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup__null_popupPresenter() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(mPhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Field fieldContext = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        fieldContext.setAccessible(true);
        fieldContext.set(mDisableChargeOnlyModePopupHandler, null);

        mDisableChargeOnlyModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_setRemoteViewText() throws Exception {
        RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.popup_two_button);
        Method method = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);

        Field fType = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sFunctionType");
        fType.setAccessible(true);

        fType.set(mDisableChargeOnlyModePopupHandler, 0);
        method.invoke(mDisableChargeOnlyModePopupHandler, views);

        fType.set(mDisableChargeOnlyModePopupHandler, 7);
        method.invoke(mDisableChargeOnlyModePopupHandler, views);

        fType.set(mDisableChargeOnlyModePopupHandler, 4);
        method.invoke(mDisableChargeOnlyModePopupHandler, views);

        fType.set(mDisableChargeOnlyModePopupHandler, 5);
        method.invoke(mDisableChargeOnlyModePopupHandler, views);

        fType.set(mDisableChargeOnlyModePopupHandler, 0);
        method.invoke(mDisableChargeOnlyModePopupHandler, views);

    }

    @Test
    public void test_setRemoteViewText_2() throws Exception {
        RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.popup_two_button);
        Method method = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);

        when(mPhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        Field fType = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sFunctionType");
        fType.setAccessible(true);

        fType.set(mDisableChargeOnlyModePopupHandler, 0);
        method.invoke(mDisableChargeOnlyModePopupHandler, views);

        fType.set(mDisableChargeOnlyModePopupHandler, 7);
        method.invoke(mDisableChargeOnlyModePopupHandler, views);

        fType.set(mDisableChargeOnlyModePopupHandler, 4);
        method.invoke(mDisableChargeOnlyModePopupHandler, views);

        fType.set(mDisableChargeOnlyModePopupHandler, 5);
        method.invoke(mDisableChargeOnlyModePopupHandler, views);

        fType.set(mDisableChargeOnlyModePopupHandler, 0);
        method.invoke(mDisableChargeOnlyModePopupHandler, views);

    }

    @Test
    public void test_onPopupShowComplete() {
        mDisableChargeOnlyModePopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        mDisableChargeOnlyModePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field device = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sDeviceData");
        device.setAccessible(true);
        device.set(mDisableChargeOnlyModePopupHandler, mDeviceData);

        Field ddp = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mDisableChargeOnlyModePopupHandler, mDeviceDetailsPresenter);

        Field dsp = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mDisableChargeOnlyModePopupHandler, mDeviceSettingsPresenter);

        mDisableChargeOnlyModePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes_connectAudio() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field fType = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sFunctionType");
        fType.setAccessible(true);
        fType.set(mDisableChargeOnlyModePopupHandler, 7);

        Field device = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sDeviceData");
        device.setAccessible(true);
        device.set(mDisableChargeOnlyModePopupHandler, mDeviceData);

        Field ddp = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mDisableChargeOnlyModePopupHandler, mDeviceDetailsPresenter);

        Field dsp = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mDisableChargeOnlyModePopupHandler, mDeviceSettingsPresenter);

        mDisableChargeOnlyModePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes_connectProjection() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field fType = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sFunctionType");
        fType.setAccessible(true);
        fType.set(mDisableChargeOnlyModePopupHandler, 5);

        Field device = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sDeviceData");
        device.setAccessible(true);
        device.set(mDisableChargeOnlyModePopupHandler, mDeviceData);

        Field ddp = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mDisableChargeOnlyModePopupHandler, mDeviceDetailsPresenter);

        Field dsp = mDisableChargeOnlyModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mDisableChargeOnlyModePopupHandler, mDeviceSettingsPresenter);

        mDisableChargeOnlyModePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_no() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.no");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        mDisableChargeOnlyModePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_ok_null_recept() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.ok");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

       /* Field fieldContext = mDeviceManagerInfoPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeviceManagerInfoPopupHandler, -1);*/

        mDisableChargeOnlyModePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_null() throws Exception {
        mDisableChargeOnlyModePopupReceiver.onReceive(mContext, null);
    }
}
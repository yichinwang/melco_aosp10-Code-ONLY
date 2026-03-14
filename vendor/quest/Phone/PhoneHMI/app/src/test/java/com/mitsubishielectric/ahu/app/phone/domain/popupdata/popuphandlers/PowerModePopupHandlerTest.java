/**
 * @file PowerModePopupHandlerTest.java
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPowerModePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PowerModePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, CallDetailsPresenter.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class, PowerModePresenter.class})
public class PowerModePopupHandlerTest {

    PowerModePopupHandler mPowerModePopupHandler;

    PowerModePopupHandler.PowerModePopupReceiver mPowerModePopupReceiver;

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
    IPowerModePresenter mPowerModePresenter;

    CallData mCallData;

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

        PowerMockito.mockStatic(CallDetailsPresenter.class);
        mCallDetailsPresenter = PowerMockito.mock(CallDetailsPresenter.class);
        when(CallDetailsPresenter.getInstance()).thenReturn(mCallDetailsPresenter);

        PowerMockito.mockStatic(PowerModePresenter.class);
        mPowerModePresenter = PowerMockito.mock(PowerModePresenter.class);
        when(PowerModePresenter.getInstance()).thenReturn(mPowerModePresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        mCallData = new CallData(7, "8787665544",
                4, "5", "91", true,
                true, true, true);

        MockitoAnnotations.openMocks(this);

        mPowerModePopupHandler = PowerModePopupHandler.getInstance(mContext);
        mPowerModePopupReceiver = new PowerModePopupHandler.PowerModePopupReceiver();

    }

    @Test
    public void test_showPopup_power_off_10_1() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(PhoneConstants.KEY_POWER_MODE_EVENT_TYPE,
                PhoneConstants.PowerModePopupType.POWER_OFF);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, String> sReceiptShowMap = new ConcurrentHashMap<>();
        sReceiptShowMap.put(1, "string");

        Field rm = mPowerModePopupHandler.getClass().getDeclaredField("sReceiptShowMap");
        rm.setAccessible(true);
        rm.set(mPowerModePopupHandler, sReceiptShowMap);

        Field dsp = mPowerModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mPowerModePopupHandler, mDeviceSettingsPresenter);

        Field contxt = mPowerModePopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mPowerModePopupHandler, mContext);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        mPowerModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_power_off() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(PhoneConstants.KEY_POWER_MODE_EVENT_TYPE,
                PhoneConstants.PowerModePopupType.POWER_OFF);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, String> sReceiptShowMap = new ConcurrentHashMap<>();
        sReceiptShowMap.put(1, "string");

        Field rm = mPowerModePopupHandler.getClass().getDeclaredField("sReceiptShowMap");
        rm.setAccessible(true);
        rm.set(mPowerModePopupHandler, sReceiptShowMap);

        Field dsp = mPowerModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mPowerModePopupHandler, mDeviceSettingsPresenter);

        Field contxt = mPowerModePopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mPowerModePopupHandler, mContext);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(5);

        mPowerModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_power_off_null_context() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(PhoneConstants.KEY_POWER_MODE_EVENT_TYPE,
                PhoneConstants.PowerModePopupType.POWER_OFF);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, String> sReceiptShowMap = new ConcurrentHashMap<>();
        sReceiptShowMap.put(1, "string");

        Field rm = mPowerModePopupHandler.getClass().getDeclaredField("sReceiptShowMap");
        rm.setAccessible(true);
        rm.set(mPowerModePopupHandler, sReceiptShowMap);

        Field dsp = mPowerModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mPowerModePopupHandler, mDeviceSettingsPresenter);

        Field contxt = mPowerModePopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mPowerModePopupHandler, null);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        mPowerModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_cant_power_off_10_1() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(PhoneConstants.KEY_POWER_MODE_EVENT_TYPE,
                PhoneConstants.PowerModePopupType.CANT_POWER_OFF);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, String> sReceiptShowMap = new ConcurrentHashMap<>();
        sReceiptShowMap.put(1, "string");

        Field contxt = mPowerModePopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mPowerModePopupHandler, mContext);

        Field rm = mPowerModePopupHandler.getClass().getDeclaredField("sReceiptShowMap");
        rm.setAccessible(true);
        rm.set(mPowerModePopupHandler, sReceiptShowMap);

        Field dsp = mPowerModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mPowerModePopupHandler, mDeviceSettingsPresenter);
        when(mDeviceSettingsPresenter.isProjectionScreenShown()).thenReturn(true);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(8);

        mPowerModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_cant_power_off() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(PhoneConstants.KEY_POWER_MODE_EVENT_TYPE,
                PhoneConstants.PowerModePopupType.CANT_POWER_OFF);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, String> sReceiptShowMap = new ConcurrentHashMap<>();
        sReceiptShowMap.put(1, "string");

        Field contxt = mPowerModePopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mPowerModePopupHandler, mContext);

        Field rm = mPowerModePopupHandler.getClass().getDeclaredField("sReceiptShowMap");
        rm.setAccessible(true);
        rm.set(mPowerModePopupHandler, sReceiptShowMap);

        Field dsp = mPowerModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mPowerModePopupHandler, mDeviceSettingsPresenter);
        when(mDeviceSettingsPresenter.isProjectionScreenShown()).thenReturn(true);

        mPowerModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_cant_power_off_null_context() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(PhoneConstants.KEY_POWER_MODE_EVENT_TYPE,
                PhoneConstants.PowerModePopupType.CANT_POWER_OFF);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, String> sReceiptShowMap = new ConcurrentHashMap<>();
        sReceiptShowMap.put(1, "string");

        Field contxt = mPowerModePopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mPowerModePopupHandler, null);

        Field rm = mPowerModePopupHandler.getClass().getDeclaredField("sReceiptShowMap");
        rm.setAccessible(true);
        rm.set(mPowerModePopupHandler, sReceiptShowMap);

        Field dsp = mPowerModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mPowerModePopupHandler, mDeviceSettingsPresenter);
        when(mDeviceSettingsPresenter.isProjectionScreenShown()).thenReturn(true);

        mPowerModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_poer_mode_else_cases() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, String> sReceiptShowMap = new ConcurrentHashMap<>();
        sReceiptShowMap.put(1, "string");

        Field rm = mPowerModePopupHandler.getClass().getDeclaredField("sReceiptShowMap");
        rm.setAccessible(true);
        rm.set(mPowerModePopupHandler, sReceiptShowMap);

        Field dsp = mPowerModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mPowerModePopupHandler, mDeviceSettingsPresenter);
        when(mDeviceSettingsPresenter.isProjectionScreenShown()).thenReturn(true);

        mPowerModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_popupPresenter_null() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);


        Field dsp = mPowerModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mPowerModePopupHandler, mDeviceSettingsPresenter);

        Field pp = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pp.setAccessible(true);
        pp.set(mPowerModePopupHandler, null);

        mPowerModePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_onListViewGetView() {
        mPowerModePopupHandler.onListViewGetView(1, 123, 3);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mPowerModePopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mPowerModePopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mPowerModePopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mPowerModePopupHandler, sReceiptCancelMap);

        mPowerModePopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mPowerModePopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        Field stps = mPowerModePopupHandler.getClass().getDeclaredField("sSwitchToProjectionScreen");
        stps.setAccessible(true);
        stps.set(mPowerModePopupHandler, true);

        Field dsp = mPowerModePopupHandler.getClass().getDeclaredField("sDeviceSettingsPresenter");
        dsp.setAccessible(true);
        dsp.set(mPowerModePopupHandler, mDeviceSettingsPresenter);

        mPowerModePopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose_projectionScreen() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mPowerModePopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        Field stps = mPowerModePopupHandler.getClass().getDeclaredField("sSwitchToProjectionScreen");
        stps.setAccessible(true);
        stps.set(mPowerModePopupHandler, false);

        mPowerModePopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() throws Exception {
        mPowerModePopupHandler.onStateChanged(6, 1, 123);
    }

    @Test
    public void test_isAlreadyShown() throws Exception {

        Field stps = mPowerModePopupHandler.getClass().getDeclaredField("sReceiptNumber");
        stps.setAccessible(true);
        stps.set(mPowerModePopupHandler, 1);

        mPowerModePopupHandler.isAlreadyShown();
    }

    @Test
    public void test_onPopupShowComplete() {
        mPowerModePopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_callStatusChanged() {
        List<CallData> callData = new ArrayList<>();
        callData.add(mCallData);
        mPowerModePopupHandler.callStatusChanged(callData);
    }

    @Test
    public void test_callStatusChanged_not_terminated() {
        List<CallData> callData = new ArrayList<>();
        mCallData = new CallData(2, "8787665544",
                4, "5", "91", true,
                true, true, true);
        callData.add(mCallData);
        mPowerModePopupHandler.callStatusChanged(callData);
    }

    @Test
    public void test_callStatusChanged_empty_calllist() {
        List<CallData> callData = new ArrayList<>();
        mPowerModePopupHandler.callStatusChanged(callData);
    }

    @Test
    public void test_updateCallDuration() {
        mPowerModePopupHandler.updateCallDuration(1, 12);
    }

    @Test
    public void test_callAudioTransferStatusChanged() {
        mPowerModePopupHandler.callAudioTransferStatusChanged("123", 1);
    }

    @Test
    public void test_callMuteStatusChanged() {
        mPowerModePopupHandler.callMuteStatusChanged(1);
    }

    @Test
    public void test_removeMultiCallScreen() {
        List<CallData> callData = new ArrayList<>();
        callData.add(mCallData);
        mPowerModePopupHandler.removeMultiCallScreen(callData);
    }

    @Test
    public void test_closePU0047Popup() {
        mPowerModePopupHandler.closePU0047Popup();
    }

    @Test
    public void test_closeEndCallAndDialPopup() {
        mPowerModePopupHandler.closeEndCallAndDialPopup();
    }

    @Test
    public void test_dismissEndCallAndDialPopup() {
        mPowerModePopupHandler.dismissEndCallAndDialPopup();
    }

    @Test
    public void test_onProjectionScreenShowing() {
        mPowerModePopupHandler.onProjectionScreenShowing(true);
    }

    @Test
    public void test_packageNameOnTopActivityChanged() {
        mPowerModePopupHandler.packageNameOnTopActivityChanged("package");
    }

    @Test
    public void test_onReceive_action_ok() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.ok");
        mPowerModePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");
        mPowerModePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_no() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.no");
        mPowerModePopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");
        mPowerModePopupReceiver.onReceive(mContext, intent);
    }
}
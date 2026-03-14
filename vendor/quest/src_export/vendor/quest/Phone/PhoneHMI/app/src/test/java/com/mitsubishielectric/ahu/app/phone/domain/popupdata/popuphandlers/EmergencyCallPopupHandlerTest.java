/**
 * @file EmergencyCallPopupHandlerTest.java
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
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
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
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, BidiFormatter.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class})
public class EmergencyCallPopupHandlerTest {

    EmergencyCallPopupHandler mEmergencyCallPopupHandler;

    EmergencyCallPopupHandler.EmergencyCallPopupHandlerPopupReceiver mEmergencyCallPopupHandlerPopupReceiver;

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

        MockitoAnnotations.openMocks(this);

        mEmergencyCallPopupHandler = new EmergencyCallPopupHandler(mContext);
        mEmergencyCallPopupHandlerPopupReceiver = new EmergencyCallPopupHandler.EmergencyCallPopupHandlerPopupReceiver();
    }

    @Test
    public void test_showPopup_eCall_help() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_MESSAGE, 1);
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_MESSAGE_PROXY, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, EmergencyCallPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(1, mEmergencyCallPopupHandler);

        Field dsp = mEmergencyCallPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        dsp.setAccessible(true);
        dsp.set(mEmergencyCallPopupHandler, sReceiptInstanceMap);

        mEmergencyCallPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_eCall_sos() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_MESSAGE, 1);
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_MESSAGE_PROXY, 0);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, EmergencyCallPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(1, mEmergencyCallPopupHandler);

        Field dsp = mEmergencyCallPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        dsp.setAccessible(true);
        dsp.set(mEmergencyCallPopupHandler, sReceiptInstanceMap);

        mEmergencyCallPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_eCall_no_msg() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_MESSAGE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, EmergencyCallPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(1, mEmergencyCallPopupHandler);

        Field dsp = mEmergencyCallPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        dsp.setAccessible(true);
        dsp.set(mEmergencyCallPopupHandler, sReceiptInstanceMap);

        mEmergencyCallPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_assisit_call() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_MESSAGE, 2);
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_MESSAGE_PROXY, 0);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, EmergencyCallPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(1, mEmergencyCallPopupHandler);

        Field dsp = mEmergencyCallPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        dsp.setAccessible(true);
        dsp.set(mEmergencyCallPopupHandler, sReceiptInstanceMap);

        mEmergencyCallPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_no_call() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(DeviceConstants.BUNDLE_POPUP_MESSAGE, 6);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, EmergencyCallPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(1, mEmergencyCallPopupHandler);

        Field dsp = mEmergencyCallPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        dsp.setAccessible(true);
        dsp.set(mEmergencyCallPopupHandler, sReceiptInstanceMap);

        mEmergencyCallPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_no_msg() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        ConcurrentHashMap<Integer, EmergencyCallPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(1, mEmergencyCallPopupHandler);

        Field dsp = mEmergencyCallPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        dsp.setAccessible(true);
        dsp.set(mEmergencyCallPopupHandler, sReceiptInstanceMap);

        mEmergencyCallPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field dsp = mEmergencyCallPopupHandler.getClass().getDeclaredField("mContext");
        dsp.setAccessible(true);
        dsp.set(mEmergencyCallPopupHandler, null);

        mEmergencyCallPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_onPopupShowComplete() {
        mEmergencyCallPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_setReceiptNumber() {
        mEmergencyCallPopupHandler.setReceiptNumber(123, mEmergencyCallPopupHandler);
    }

    @Test
    public void test_cancelPopup() {
        mEmergencyCallPopupHandler.cancelPopup(123);
    }

    @Test
    public void test_onStateChanged_show() {

        mEmergencyCallPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() {

        mEmergencyCallPopupHandler.onStateChanged(2, 1, 123);
    }
    @Test
    public void test_getReceiptInstanceMap() {
        mEmergencyCallPopupHandler.getReceiptInstanceMap();
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        ConcurrentHashMap<Integer, EmergencyCallPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(123, mEmergencyCallPopupHandler);

        Field dsp = mEmergencyCallPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        dsp.setAccessible(true);
        dsp.set(mEmergencyCallPopupHandler, sReceiptInstanceMap);

        mEmergencyCallPopupHandlerPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_ok() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.ok");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        ConcurrentHashMap<Integer, EmergencyCallPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(123, mEmergencyCallPopupHandler);

        Field dsp = mEmergencyCallPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        dsp.setAccessible(true);
        dsp.set(mEmergencyCallPopupHandler, sReceiptInstanceMap);

        mEmergencyCallPopupHandlerPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_invalid() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        mEmergencyCallPopupHandlerPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_invalid_receipt() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(1);

        mEmergencyCallPopupHandlerPopupReceiver.onReceive(mContext, intent);
    }

}
/**
 * @file CarlifeNoPhoneConnectedPopupHandlerTest.java
 * @brief Test class for CarlifeNoPhoneConnectedPopupHandler class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sandhya V K
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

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
import java.util.Arrays;
import java.util.HashMap;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.constructorsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({DeviceDetailsPresenter.class, PopupBaseHandler.class, PopupServicePresenter.class, PhoneUtilities.class, Handler.class,
        PopupManager.class, Intent.class, PhoneBaseModel.class, Handler.class, PopupServiceModel.class, PendingIntent.class, DeviceDetailsPresenter.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
public class CarlifeNoPhoneConnectedPopupHandlerTest {


    /**
     * Instance of CarlifeNoPhoneConnectedPopupHandler
     */
    CarlifeNoPhoneConnectedPopupHandler mCarlifeNoPhoneConnectedPopupHandler;

    CarlifeNoPhoneConnectedPopupHandler.CarlifeNoPhoneConnectedReceiver mCarlifeNoPhoneConnectedReceiver;


    /**
     * Instance of Context
     */
    @Mock
    Context mContext;


    @Mock
    IDeviceDetailsPresenter deviceDetailsPresenter;

    @Mock
    IPopupServicePresenter mPopupPresenter;

    @Mock
    PhoneUtilities phoneUtilities;

    @Mock
    IDeviceDetailsPresenter mDeviceDetailsPresenter;

    @Mock
    Intent mIntent;

    @Mock
    Handler mHandler;

    PopupManager popupManager;
    PopupServiceModel popupServiceModel;


    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);
        suppress(methodsDeclaredIn(PhoneBaseModel.class));
        suppress(methodsDeclaredIn(PendingIntent.class));
        suppress(methodsDeclaredIn(Handler.class));
        suppress(constructorsDeclaredIn(Handler.class));

        PowerMockito.mockStatic(PhoneUtilities.class);
        PowerMockito.mockStatic(PopupServiceModel.class);
        popupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(popupServiceModel);

        mPopupPresenter = PopupServicePresenter.getInstance(mContext);

        PowerMockito.mockStatic(PopupManager.class);
        popupManager = PowerMockito.mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);

        PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        mDeviceDetailsPresenter = mock(DeviceDetailsPresenter.class);
        when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);

        MockitoAnnotations.openMocks(this);
        mCarlifeNoPhoneConnectedPopupHandler = new CarlifeNoPhoneConnectedPopupHandler(mContext);
        mCarlifeNoPhoneConnectedReceiver = new CarlifeNoPhoneConnectedPopupHandler.CarlifeNoPhoneConnectedReceiver();

    }

    /**
     * @brief Test function used to test SowPopup
     */
    @Test
    public void testSowPopup() throws Exception {
        when(phoneUtilities.getResourceString(mContext, "anyString")).thenReturn("aa");
        PowerMockito.mockStatic(Intent.class);
        Intent value = mock(Intent.class);
        PowerMockito.when(popupManager.createIntent()).thenReturn(value);

        Bundle bundle = Mockito.mock(Bundle.class);

        //PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(bundle);

        //Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        mCarlifeNoPhoneConnectedPopupHandler.showPopup(bundle);
    }

    /**
     * @brief Test function used to test OnPopupShowComplete
     */
    @Test
    public void testOnPopupShowComplete() throws Exception {
        mCarlifeNoPhoneConnectedPopupHandler.onPopupShowComplete(1);
    }

    /**
     * @brief Test function used to test SetReceiptNumber
     */
    @Test
    public void testSetReceiptNumber() throws Exception {
        mCarlifeNoPhoneConnectedPopupHandler.setReceiptNumber(1, mCarlifeNoPhoneConnectedPopupHandler);
    }

    /**
     * @brief Test function used to test OnStateChanged
     */
    @Test
    public void testOnStateChanged() throws Exception {

        mCarlifeNoPhoneConnectedPopupHandler.onStateChanged(2, 1, 1);
    }

    @Test
    public void testOnStateChanged_show() throws Exception {

        HashMap<Integer, String> receiptCancelMap = new HashMap<>();
        receiptCancelMap.put(1, "mCarlifeHelpPopupHandler");

        Field receiptMap = mCarlifeNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        receiptMap.setAccessible(true);
        receiptMap.set(mCarlifeNoPhoneConnectedPopupHandler, receiptCancelMap);


        mCarlifeNoPhoneConnectedPopupHandler.onStateChanged(0, 1, 1);
    }

    @Test
    public void test_onReceive_action_exit() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.exit");

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.getReceiptNumber(intent)).thenReturn(1);

        HashMap<Integer, CarlifeNoPhoneConnectedPopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(1, mCarlifeNoPhoneConnectedPopupHandler);

        Field receiptMap = mCarlifeNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        receiptMap.setAccessible(true);
        receiptMap.set(mCarlifeNoPhoneConnectedPopupHandler, receiptInstanceMap);

        mCarlifeNoPhoneConnectedReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_reconnect() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.reconnect");

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.getReceiptNumber(intent)).thenReturn(1);

        HashMap<Integer, CarlifeNoPhoneConnectedPopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(1, mCarlifeNoPhoneConnectedPopupHandler);

        Field receiptMap = mCarlifeNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        receiptMap.setAccessible(true);
        receiptMap.set(mCarlifeNoPhoneConnectedPopupHandler, receiptInstanceMap);

        Field ddp = mCarlifeNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mCarlifeNoPhoneConnectedPopupHandler, mDeviceDetailsPresenter);

        DeviceData deviceData = new DeviceData();

        when(mDeviceDetailsPresenter.getCarLifeSupportedDevices()).thenReturn(Arrays.<DeviceData>asList(deviceData));

        mCarlifeNoPhoneConnectedReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_reconnect_devicedata_null() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.reconnect");

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.getReceiptNumber(intent)).thenReturn(1);

        HashMap<Integer, CarlifeNoPhoneConnectedPopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(1, mCarlifeNoPhoneConnectedPopupHandler);

        Field receiptMap = mCarlifeNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        receiptMap.setAccessible(true);
        receiptMap.set(mCarlifeNoPhoneConnectedPopupHandler, receiptInstanceMap);

        Field ddp = mCarlifeNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mCarlifeNoPhoneConnectedPopupHandler, mDeviceDetailsPresenter);

        mCarlifeNoPhoneConnectedReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_help() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.help");

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.getReceiptNumber(intent)).thenReturn(1);

        HashMap<Integer, CarlifeNoPhoneConnectedPopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(1, mCarlifeNoPhoneConnectedPopupHandler);

        Field receiptMap = mCarlifeNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        receiptMap.setAccessible(true);
        receiptMap.set(mCarlifeNoPhoneConnectedPopupHandler, receiptInstanceMap);

        Field ddp = mCarlifeNoPhoneConnectedPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        ddp.setAccessible(true);
        ddp.set(mCarlifeNoPhoneConnectedPopupHandler, mDeviceDetailsPresenter);

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.createIntent()).thenReturn(mIntent);

        mCarlifeNoPhoneConnectedReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.getReceiptNumber(intent)).thenReturn(1);


        mCarlifeNoPhoneConnectedReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_handler_null() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.help");

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.getReceiptNumber(intent)).thenReturn(1);

        HashMap<Integer, CarlifeNoPhoneConnectedPopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(1, null);

        Field receiptMap = mCarlifeNoPhoneConnectedPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        receiptMap.setAccessible(true);
        receiptMap.set(mCarlifeNoPhoneConnectedPopupHandler, receiptInstanceMap);

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.createIntent()).thenReturn(mIntent);

        mCarlifeNoPhoneConnectedReceiver.onReceive(mContext, intent);
    }
}


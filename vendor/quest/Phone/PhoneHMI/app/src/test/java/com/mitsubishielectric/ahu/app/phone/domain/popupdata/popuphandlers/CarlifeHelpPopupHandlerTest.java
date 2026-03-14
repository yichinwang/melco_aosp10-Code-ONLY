/**
 * @file CarlifeHelpPopupHandlerTest.java
 * @brief Test class for CarlifeHelpPopupHandler class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sandhya V K
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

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

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/*
 *@brief   This class is for JUNIT test cases of  CarlifeHelpPopupHandler.
 */
@PrepareForTest({PopupBaseHandler.class, DeviceServiceInterface.class, PhoneServiceInterface.class, PendingIntent.class, PhoneUtilities.class,
        PopupServiceModel.class, DeviceDetailsPresenter.class, PopupManager.class, PopupServicePresenter.class})
@PowerMockIgnore({"jdk.internal.reflect.*"})
@RunWith(PowerMockRunner.class)

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})

public class CarlifeHelpPopupHandlerTest {

    /**
     * Instance of CarlifeHelpPopupHandler
     */
    CarlifeHelpPopupHandler mCarlifeHelpPopupHandler;

    CarlifeHelpPopupHandler.CarlifeHelpReceiver mCarlifeHelpReceiver;

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;
    @Mock
    PopupManager popupManager;

    PopupServiceModel popupServiceModel;

    @Mock
    IPopupServicePresenter iPopupServicePresenter;

    @Mock
    private Intent mIntent;

    @Mock
    PhoneUtilities phoneUtilities;

    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() throws Exception {
        suppress(methodsDeclaredIn(DeviceServiceInterface.class));
        suppress(methodsDeclaredIn(PhoneServiceInterface.class));
        suppress(methodsDeclaredIn(PendingIntent.class));

        suppress(methodsDeclaredIn(DeviceDetailsPresenter.class));

        PowerMockito.mockStatic(PopupServiceModel.class);
        popupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(popupServiceModel);

        PowerMockito.mockStatic(PopupManager.class);
        popupManager = PowerMockito.mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);

        PowerMockito.mockStatic(PhoneUtilities.class);


        iPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        MockitoAnnotations.openMocks(this);
        mCarlifeHelpPopupHandler = new CarlifeHelpPopupHandler(mContext);
        mCarlifeHelpReceiver = new CarlifeHelpPopupHandler.CarlifeHelpReceiver();
    }

    /**
     * @brief Test function used to test ShowPopup
     */
    @Test
    public void testShowPopup() throws Exception {
        Field fieldmDisplayStatus = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        fieldmDisplayStatus.setAccessible(true);
        fieldmDisplayStatus.set(mCarlifeHelpPopupHandler, iPopupServicePresenter);

        when(phoneUtilities.getResourceString(mContext, "anyString")).thenReturn("aa");

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.createIntent()).thenReturn(mIntent);

        Bundle bundle = Mockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        HashMap<Integer, CarlifeHelpPopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(1, mCarlifeHelpPopupHandler);

        Field receiptMap = mCarlifeHelpPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        receiptMap.setAccessible(true);
        receiptMap.set(mCarlifeHelpPopupHandler, receiptInstanceMap);

        mCarlifeHelpPopupHandler.showPopup(bundle);
    }

    /**
     * @brief Test function used to test OnPopupShowComplete
     */
    @Test
    public void testOnPopupShowComplete() throws Exception {
        mCarlifeHelpPopupHandler.setReceiptNumber(1, mCarlifeHelpPopupHandler);
        mCarlifeHelpPopupHandler.onPopupShowComplete(1);
    }

    /**
     * @brief Test function used to test SetReceiptNumber
     */
    @Test
    public void testSetReceiptNumber() throws Exception {
        mCarlifeHelpPopupHandler.setReceiptNumber(1, mCarlifeHelpPopupHandler);
    }

    /**
     * @brief Test function used to test OnStateChanged
     */
    @Test
    public void testOnStateChanged() throws Exception {
        mCarlifeHelpPopupHandler.onStateChanged(2, 1, 1);
    }

    @Test
    public void testOnStateChanged_show() throws Exception {
        HashMap<Integer, String> receiptCancelMap = new HashMap<>();
        receiptCancelMap.put(1, "mCarlifeHelpPopupHandler");

        Field receiptMap = mCarlifeHelpPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        receiptMap.setAccessible(true);
        receiptMap.set(mCarlifeHelpPopupHandler, receiptCancelMap);

        mCarlifeHelpPopupHandler.onStateChanged(0, 1, 1);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.getReceiptNumber(intent)).thenReturn(1);

        HashMap<Integer, CarlifeHelpPopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(1, mCarlifeHelpPopupHandler);

        Field receiptMap = mCarlifeHelpPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        receiptMap.setAccessible(true);
        receiptMap.set(mCarlifeHelpPopupHandler, receiptInstanceMap);

        mCarlifeHelpReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.getReceiptNumber(intent)).thenReturn(1);

        HashMap<Integer, CarlifeHelpPopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(1, mCarlifeHelpPopupHandler);

        Field receiptMap = mCarlifeHelpPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        receiptMap.setAccessible(true);
        receiptMap.set(mCarlifeHelpPopupHandler, receiptInstanceMap);

        mCarlifeHelpReceiver.onReceive(mContext, intent);
    }
}
/**
 * @file ConnectedSecondHandlerTest.java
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
import android.os.Handler;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;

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
import java.lang.reflect.Method;

import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({DeviceDetailsPresenter.class, PopupBaseHandler.class, PopupServicePresenter.class, PendingIntent.class, PhoneUtilities.class,
        PopupManager.class, PhoneBaseModel.class, DriverDistractionPresenter.class, PopupServiceModel.class, DriverDistractionLockPopupHandler.class,
        IDriverDistractionPresenter.class, PhoneFragmentPresenter.class, PhoneUtilities.class, ScreenResolution.class, RemoteViews.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
public class ConnectedSecondHandlerTest {


    ConnectedSecondHandler mConnectedSecondHandler;

    @Mock
    Context mContext;

    @Mock
    IPhonePresenter mPhoneFragmentPresenter;

    PopupManager popupManager;
    PopupServiceModel popupServiceModel;

    @Mock
    PhoneUtilities phoneUtilities;

    @Mock
    private Intent mIntent;

    @Mock
    Bundle bundle;


    @Mock
    IDriverDistractionPresenter mDriverDistractionPresenter;

    IPopupServicePresenter iPopupServicePresenter;

    @Before
    public void setUp() throws Exception {
        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(DeviceDetailsPresenter.class));
        suppress(methodsDeclaredIn(PhoneBaseModel.class));
        suppress(methodsDeclaredIn(ScreenResolution.class));
        suppress(methodsDeclaredIn(PendingIntent.class));
        //suppress(methodsDeclaredIn(PhoneUtilities.class));
        suppress(methodsDeclaredIn(DriverDistractionLockPopupHandler.class));
        //suppress(methodsDeclaredIn(IPopupServiceModel.class));
        //suppress(methodsDeclaredIn(PopupServicePresenter.class));
        PowerMockito.mockStatic(PhoneUtilities.class);


        PowerMockito.mockStatic(PopupServiceModel.class);
        popupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(popupServiceModel);


        iPopupServicePresenter = PopupServicePresenter.getInstance(mContext);


        mPhoneFragmentPresenter = mock(PhoneFragmentPresenter.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPhoneModuleActiveStatus()).thenReturn(true);

        PowerMockito.mockStatic(PopupManager.class);
        popupManager = PowerMockito.mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);

        PowerMockito.mockStatic(RemoteViews.class);
        PowerMockito.mockStatic(DriverDistractionPresenter.class);
        // mDriverDistractionPresenter = PowerMockito.mock(DriverDistractionPresenter.class);
        when(DriverDistractionPresenter.getInstance()).thenReturn(mDriverDistractionPresenter);


        MockitoAnnotations.openMocks(this);
        mConnectedSecondHandler = new ConnectedSecondHandler(mContext);
    }

    @Test
    public void test_showPopup() throws Exception {
        when(phoneUtilities.getResourceString(mContext, "anyString")).thenReturn("aa");
        Field fieldmDisplayStatus = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        fieldmDisplayStatus.setAccessible(true);
        fieldmDisplayStatus.set(mConnectedSecondHandler, iPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.createIntent()).thenReturn(mIntent);

        when(mContext.getPackageName()).thenReturn("");
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mConnectedSecondHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_10_1_P() throws Exception {
        phoneUtilities = mock(PhoneUtilities.class);
        when(phoneUtilities.getScreenSize(mContext)).thenReturn(8);
        Field field = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        field.setAccessible(true);
        field.set(mConnectedSecondHandler, iPopupServicePresenter);
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.createIntent()).thenReturn(mIntent);
        Bundle bundle = mock(Bundle.class);
        when(mContext.getPackageName()).thenReturn("");
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mConnectedSecondHandler.showPopup(bundle);
    }


    @Test
    public void test_showPopup_null_context() throws Exception {
        phoneUtilities = mock(PhoneUtilities.class);
        Field fieldmDisplayStatus = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        fieldmDisplayStatus.setAccessible(true);
        fieldmDisplayStatus.set(mConnectedSecondHandler, iPopupServicePresenter);

        Field fieldContext = mConnectedSecondHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mConnectedSecondHandler, null);

        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.createIntent()).thenReturn(mIntent);
        Bundle bundle = mock(Bundle.class);
        when(mContext.getPackageName()).thenReturn("");
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mConnectedSecondHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_7_inch() throws Exception {
        phoneUtilities = mock(PhoneUtilities.class);
        when(phoneUtilities.getScreenSize(mContext)).thenReturn(1);
        Field field = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        field.setAccessible(true);
        field.set(mConnectedSecondHandler, iPopupServicePresenter);
        mockStatic(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(popupManager);
        when(popupManager.createIntent()).thenReturn(mIntent);
        Bundle bundle = mock(Bundle.class);
        when(mContext.getPackageName()).thenReturn("");
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mConnectedSecondHandler.showPopup(bundle);
    }

    @Test
    public void test_onPopupShowComplete() {
        mConnectedSecondHandler.onPopupShowComplete(1);
    }

    @Test
    public void test_setReceiptNumber() {
        mConnectedSecondHandler.setReceiptNumber(1, mConnectedSecondHandler);
    }

    @Test
    public void test_onListViewGetView() {
        mConnectedSecondHandler.onListViewGetView(12, 12, 12);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mConnectedSecondHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged() {
        mConnectedSecondHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onDdStateChanged() {
        mConnectedSecondHandler.onDdStateChanged(2, 1);
    }

    @Test
    public void test_stopPairingStatus() throws Exception {
        Method method = mConnectedSecondHandler.getClass().getDeclaredMethod("stopPairingStatus", int.class);
        Field fieldmDisplayStatus = mConnectedSecondHandler.getClass().getDeclaredField("mDisplayStatus");
        fieldmDisplayStatus.setAccessible(true);
        fieldmDisplayStatus.set(mConnectedSecondHandler, 1);
        method.setAccessible(true);
        method.invoke(mConnectedSecondHandler, 1);

    }

    @Test
    public void test_stopPairingStatus_one() throws Exception {
        Method method = mConnectedSecondHandler.getClass().getDeclaredMethod("stopPairingStatus", int.class);
        Field fieldmDisplayStatus = mConnectedSecondHandler.getClass().getDeclaredField("mDisplayStatus");
        fieldmDisplayStatus.setAccessible(true);
        fieldmDisplayStatus.set(mConnectedSecondHandler, 2);
        method.setAccessible(true);
        method.invoke(mConnectedSecondHandler, 2);

    }
}
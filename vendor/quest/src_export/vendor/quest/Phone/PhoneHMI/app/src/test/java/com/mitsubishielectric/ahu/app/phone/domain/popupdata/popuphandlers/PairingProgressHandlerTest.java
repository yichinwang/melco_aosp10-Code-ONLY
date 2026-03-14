/**
 * @file      PairingProgressHandlerTest.java
 * @brief     Test class for PairingProgressHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Subin Suresh
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.BidiFormatter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceSettingsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.RecentsModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

import org.apache.tools.ant.taskdefs.EchoXML;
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
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PhoneBaseModel.class, PopupServiceModel.class, DeviceDetailsPresenter.class, ProjectionDetailsPresenter.class, DriverDistractionPresenter.class,
        PhoneFragmentPresenter.class, DeviceSettingsModel.class, PhoneBookModel.class, DeviceSettingsPresenter.class, DeviceDetailsModel.class, RecentsModel.class,
        PhoneUtilities.class, PopupManager.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class,DriverDistractionLockPopupHandler.class})
public class PairingProgressHandlerTest {

    PairingProgressHandler mPairingProgressHandler;

    @Mock
    Context mContext;

    @Mock
    PopupServiceModel popupServiceModel;

    @Mock
    IPhonePresenter mPhoneFragmentPresenter;

    @Mock
    IDeviceSettingsPresenter mDeviceSettingsPresenter;

    @Mock
    IDeviceDetailsModel mDeviceDetailsModel;

    @Mock
    IDeviceDetailsPresenter mDeviceDetailsPresenter;

    @Mock
    PhoneUtilities mPhoneUtilities;

    @Mock
    PopupManager mPopupManager;

    @Mock
    private Intent mIntent;

    @Mock
    IProjectionDetailsPresenter mProjectionDetailsPresenter;

    @Mock
    IDriverDistractionPresenter mDriverDistractionPresenter;

    @Mock
    IPopupServicePresenter mPopupServicePresenter;

    @Mock
    DriverDistractionLockPopupHandler driverDistractionLockPopupHandler;

    private DeviceData mDeviceData;

    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(PhoneBaseModel.class));
        suppress(methodsDeclaredIn(DeviceSettingsModel.class));
        suppress(methodsDeclaredIn(PhoneBookModel.class));
        suppress(methodsDeclaredIn(RecentsModel.class));
        suppress(methodsDeclaredIn(PendingIntent.class));
        suppress(methodsDeclaredIn(DriverDistractionLockPopupHandler.class));



        PowerMockito.mockStatic(PhoneUtilities.class);

        PowerMockito.mockStatic(PopupManager.class);
        mPopupManager = PowerMockito.mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);


        PowerMockito.mockStatic(PopupServiceModel.class);
        popupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(popupServiceModel);

        mPhoneFragmentPresenter = mock(PhoneFragmentPresenter.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        // when(mPhoneFragmentPresenter.getPhoneModuleActiveStatus()).thenReturn(true);

        mDeviceSettingsPresenter = mock(DeviceSettingsPresenter.class);
        PowerMockito.mockStatic(DeviceSettingsPresenter.class);
        when(DeviceSettingsPresenter.getInstance(mContext)).thenReturn(mDeviceSettingsPresenter);

        mDeviceDetailsModel = mock(DeviceDetailsModel.class);
        PowerMockito.mockStatic(DeviceDetailsModel.class);
        when(DeviceDetailsModel.getInstance()).thenReturn(mDeviceDetailsModel);

        mDeviceDetailsPresenter = mock(DeviceDetailsPresenter.class);
        PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);
        when(mDeviceDetailsPresenter.getCurrentPairedDeviceData()).thenReturn(new DeviceData());

        mProjectionDetailsPresenter = mock(ProjectionDetailsPresenter.class);
        PowerMockito.mockStatic(ProjectionDetailsPresenter.class);
        when(ProjectionDetailsPresenter.getInstance()).thenReturn(mProjectionDetailsPresenter);

        mDriverDistractionPresenter = mock(DriverDistractionPresenter.class);
        PowerMockito.mockStatic(DriverDistractionPresenter.class);
        when(DriverDistractionPresenter.getInstance()).thenReturn(mDriverDistractionPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        PowerMockito.mockStatic(DriverDistractionLockPopupHandler.class);

        MockitoAnnotations.openMocks(this);
        mPairingProgressHandler = new PairingProgressHandler(mContext);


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
    }


    @Test
    public void test_showPopup_ifIf() throws Exception {
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPairingProgressHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPairingProgressHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_ifElse() throws Exception {
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPairingProgressHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPairingProgressHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        mPairingProgressHandler = new PairingProgressHandler(null);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPairingProgressHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPairingProgressHandler.showPopup(bundle);
    }

    @Test
    public void test_setRemoteViewText_if() throws Exception{
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        Method method = mPairingProgressHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPairingProgressHandler,mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteViewText_else() throws Exception{
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mPairingProgressHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPairingProgressHandler,mock(RemoteViews.class));
    }

    @Test
    public void test_onPopupShowComplete() {
        mPairingProgressHandler.onPopupShowComplete(1);
    }

    @Test
    public void test_setReceiptNumber() {
        mPairingProgressHandler.setReceiptNumber(1, mPairingProgressHandler);
    }

    @Test
    public void test_onListViewGetView() {
        mPairingProgressHandler.onListViewGetView(1, 10, 123);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mPairingProgressHandler.onSeekBarProgressChanged(1, 10, 123);
    }

    @Test
    public void test_onStateChanged_firstIf() {
        mPairingProgressHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_secondIf() throws Exception{
        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123,"test");
        Field field = mPairingProgressHandler.getClass().getDeclaredField("sReceiptCancelMap");
        field.setAccessible(true);
        field.set(mPairingProgressHandler,sReceiptCancelMap);
        mPairingProgressHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onDdStateChanged() {
        mPairingProgressHandler.onDdStateChanged(2, 1);
    }

    @Test
    public void test_stopPairingStatus_if() throws Exception{
        Whitebox.setInternalState(mPairingProgressHandler,"mPhoneFragmentPresenter", mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPhoneModuleActiveStatus()).thenReturn(true);
        Whitebox.invokeMethod(mPairingProgressHandler,"stopPairingStatus",1);

    }

    @Test
    public void test_checkIfPopupCurrentlyShowing_if() throws Exception{
        Method method = mPairingProgressHandler.getClass().getDeclaredMethod("checkIfPopupCurrentlyShowing");
        method.setAccessible(true);
        method.invoke(mPairingProgressHandler);
    }

    @Test
    public void test_checkIfPopupCurrentlyShowing_else() throws Exception{
        Whitebox.setInternalState(mPairingProgressHandler,"mDisplayStatus", PopupConstants.DISPLAY_STATUS_DISPOSE);
        Method method = mPairingProgressHandler.getClass().getDeclaredMethod("checkIfPopupCurrentlyShowing");
        method.setAccessible(true);
        method.invoke(mPairingProgressHandler);
    }

    @Test
    public void test_cancelPopup_if() throws Exception{
        Whitebox.invokeMethod(mPairingProgressHandler,"cancelPopup",1);
    }

    @Test
    public void test_cancelPopup_else() throws Exception{
        Whitebox.setInternalState(mPairingProgressHandler,"mPopupPresenter", (Object[]) null);
        Whitebox.invokeMethod(mPairingProgressHandler,"cancelPopup",1);
    }

    @Test
    public void test_stopPairingAndCancelBonding_if() throws Exception{
        Whitebox.invokeMethod(mPairingProgressHandler,"stopPairingAndCancelBonding");
    }

    @Test
    public void test_stopPairingAndCancelBonding_else() throws Exception{
        Whitebox.setInternalState(mPairingProgressHandler,"mDeviceDetailsPresenter", (Object[]) null);
        Whitebox.invokeMethod(mPairingProgressHandler,"stopPairingAndCancelBonding");
    }

    @Test
    public void test_stopDiscovery_if() throws Exception{
        Whitebox.invokeMethod(mPairingProgressHandler,"stopDiscovery", true);
    }

    @Test
    public void test_stopDiscovery_else() throws Exception{
        Whitebox.setInternalState(mPairingProgressHandler,"mDeviceDetailsPresenter", (Object[]) null);
        Whitebox.invokeMethod(mPairingProgressHandler,"stopDiscovery", true);
    }

    @Test
    public void test_onReceive_inner_ifCase1() throws Exception{
        HashMap<Integer, PairingProgressHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mock(PairingProgressHandler.class));

        Field field = mPairingProgressHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mPairingProgressHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.back");
        PairingProgressHandler.PairProgressReceiver pairProgressReceiver = new PairingProgressHandler.PairProgressReceiver();
        pairProgressReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifCase2() throws Exception{
        HashMap<Integer, PairingProgressHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mock(PairingProgressHandler.class));

        Field field = mPairingProgressHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mPairingProgressHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.cancel");
        PairingProgressHandler.PairProgressReceiver pairProgressReceiver = new PairingProgressHandler.PairProgressReceiver();
        pairProgressReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifCaseDefault() throws Exception{
        HashMap<Integer, PairingProgressHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mock(PairingProgressHandler.class));

        Field field = mPairingProgressHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mPairingProgressHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        PairingProgressHandler.PairProgressReceiver pairProgressReceiver = new PairingProgressHandler.PairProgressReceiver();
        pairProgressReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_else() throws Exception{
        HashMap<Integer, PairingProgressHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(2,mock(PairingProgressHandler.class));

        Field field = mPairingProgressHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mPairingProgressHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        PairingProgressHandler.PairProgressReceiver pairProgressReceiver = new PairingProgressHandler.PairProgressReceiver();
        pairProgressReceiver.onReceive(mock(Context.class), intent);
    }

}
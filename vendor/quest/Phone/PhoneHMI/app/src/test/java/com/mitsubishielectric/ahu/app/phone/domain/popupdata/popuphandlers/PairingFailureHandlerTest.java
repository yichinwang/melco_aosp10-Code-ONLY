/**
 * @file      PairingFailureHandlerTest.java
 * @brief     Test class for PairingFailureHandler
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
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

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

import static org.mockito.ArgumentMatchers.anyString;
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
public class PairingFailureHandlerTest extends TestCase {

    PairingFailureHandler mpairingFailureHandler;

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
        mpairingFailureHandler = new PairingFailureHandler(mContext);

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
        filField.set(mpairingFailureHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mpairingFailureHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_ifElse() throws Exception {
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);



        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mpairingFailureHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field filField = mpairingFailureHandler.getClass().getDeclaredField("mContext");
        filField.setAccessible(true);
        filField.set(mpairingFailureHandler, null);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mpairingFailureHandler.showPopup(bundle);
    }

    @Test
    public void test_setRemoteViewText_ifIf() throws Exception{

        Field field = mpairingFailureHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        field.setAccessible(true);
        field.set(mpairingFailureHandler,mDeviceDetailsPresenter);
        when(mDeviceDetailsPresenter.getVehicleVariant()).thenReturn(PhoneConstants.NAFTA);

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        Method method = mpairingFailureHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mpairingFailureHandler,mock(RemoteViews.class));
    }
    @Test
    public void test_setRemoteViewText_if() throws Exception{
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        Method method = mpairingFailureHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mpairingFailureHandler,mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteViewText_else() throws Exception{
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mpairingFailureHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mpairingFailureHandler,mock(RemoteViews.class));
    }

    @Test
    public void test_onPopupShowComplete() {
        mpairingFailureHandler.onPopupShowComplete(1);
    }

    @Test
    public void test_setReceiptNumber() {
        mpairingFailureHandler.setReceiptNumber(1, mpairingFailureHandler);
    }

    @Test
    public void test_onListViewGetView() {
        mpairingFailureHandler.onListViewGetView(1, 10, 123);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mpairingFailureHandler.onSeekBarProgressChanged(1, 10, 123);
    }

    @Test
    public void test_onStateChanged_firstIf() {
        mpairingFailureHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_secondIf() throws Exception{
        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123,"test");
        Field field = mpairingFailureHandler.getClass().getDeclaredField("sReceiptCancelMap");
        field.setAccessible(true);
        field.set(mpairingFailureHandler,sReceiptCancelMap);
        mpairingFailureHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onDdStateChanged() {
        mpairingFailureHandler.onDdStateChanged(2, 1);
    }

    @Test
    public void test_stopPairingStatus_if() throws Exception{
        Whitebox.setInternalState(mpairingFailureHandler,"mPhoneFragmentPresenter", mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPhoneModuleActiveStatus()).thenReturn(true);
        Whitebox.invokeMethod(mpairingFailureHandler,"stopPairingStatus",1);

    }

    @Test
    public void test_checkIfPopupCurrentlyShowing_if() throws Exception{
        Method method = mpairingFailureHandler.getClass().getDeclaredMethod("checkIfPopupCurrentlyShowing");
        method.setAccessible(true);
        method.invoke(mpairingFailureHandler);
    }

    @Test
    public void test_checkIfPopupCurrentlyShowing_else() throws Exception{
        Whitebox.setInternalState(mpairingFailureHandler,"mDisplayStatus", PopupConstants.DISPLAY_STATUS_DISPOSE);
        Method method = mpairingFailureHandler.getClass().getDeclaredMethod("checkIfPopupCurrentlyShowing");
        method.setAccessible(true);
        method.invoke(mpairingFailureHandler);
    }

    @Test
    public void test_cancelPopup_if() throws Exception{
        Whitebox.invokeMethod(mpairingFailureHandler,"cancelPopup",1);
    }

    @Test
    public void test_onReceive_inner_ifCase1() throws Exception{

        HashMap<Integer, PairingFailureHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mpairingFailureHandler);



        Field field = mpairingFailureHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mpairingFailureHandler,sReceiptInstanceMap);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mpairingFailureHandler, mPopupServicePresenter);



        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.back");

        PairingFailureHandler.PairingFailureReceiver pairingFailureReceiver = new PairingFailureHandler.PairingFailureReceiver();
        pairingFailureReceiver.onReceive(mock(Context.class), intent);
    }



    @Test
    public void test_onReceive_inner_ifCaseDefault() throws Exception{
        HashMap<Integer, PairingFailureHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mock(PairingFailureHandler.class));

        Field field = mpairingFailureHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mpairingFailureHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        PairingFailureHandler.PairingFailureReceiver pairingFailureReceiver = new PairingFailureHandler.PairingFailureReceiver();
        pairingFailureReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_else() throws Exception{
        HashMap<Integer, PairingFailureHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(2,mock(PairingFailureHandler.class));

        Field field = mpairingFailureHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mpairingFailureHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        PairingFailureHandler.PairingFailureReceiver pairingFailureReceiver = new PairingFailureHandler.PairingFailureReceiver();
        pairingFailureReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void test_stopDiscoveryMode() throws Exception{
        Method method = mpairingFailureHandler.getClass().getDeclaredMethod("stopDiscoveryMode");
        method.setAccessible(true);
        method.invoke(mpairingFailureHandler);
    }

    @Test
    public void test_startDiscoveryMode() throws Exception{
        Method method = mpairingFailureHandler.getClass().getDeclaredMethod("startDiscoveryMode");
        method.setAccessible(true);
        method.invoke(mpairingFailureHandler);
    }
}
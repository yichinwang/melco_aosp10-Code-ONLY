/**
 * @file SspPairingHandlerTest.java
 * @brief Test class for SspPairingHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.PhoneMenuBarSupport;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceSettingsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.RecentsModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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
        PhoneUtilities.class, CallDetailsPresenter.class, PopupManager.class, IPopupServicePresenter.class, PhoneMenuBarSupport.class,
        PhoneBookDownloadCompleteHandler.PhoneBookDownloadCompletePopupReceiver.class, ScreenResolution.class, PendingIntent.class,
        PopupServicePresenter.class, BidiFormatter.class, DriverDistractionLockPopupHandler.class})
public class SspPairingHandlerTest {

    SspPairingHandler mSspPairingHandler;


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
    IProjectionDetailsPresenter mProjectionDetailsPresenter;
    @Mock
    IDriverDistractionPresenter mDriverDistractionPresenter;
    @Mock
    IPopupServicePresenter mPopupServicePresenter;
    @Mock
    DriverDistractionLockPopupHandler driverDistractionLockPopupHandler;
    @Mock
    ScreenResolution screenResolution;
    @Mock
    PopupServicePresenter mPopupPresenter;
    @Mock
    PhoneMenuBarSupport phoneMenuBarSupport;
    @Mock
    ICallDetailsPresenter callDetailsPresenter;
    @Mock
    Bundle bundle;
    @Mock
    private Intent mIntent;
    private DeviceData mDeviceData;

    private void setPrivateField(String field, Object value) throws Exception {
        Field classField = mSspPairingHandler.getClass().getDeclaredField(field);
        classField.setAccessible(true);
        classField.set(mSspPairingHandler, value);
    }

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

        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);

        PowerMockito.mockStatic(PopupServicePresenter.class);
        when(PopupServicePresenter.getInstance(mContext)).thenReturn(mPopupPresenter);

        PowerMockito.mockStatic(PhoneBookDownloadCompleteHandler.PhoneBookDownloadCompletePopupReceiver.class);
        PowerMockito.mockStatic(DriverDistractionLockPopupHandler.class);
        PowerMockito.mockStatic(PhoneMenuBarSupport.class);

        PowerMockito.mockStatic(IPopupServicePresenter.class);

//        when(PhoneMenuBarSupport.getInstance(mContext)).thenReturn(phoneMenuBarSupport);

        PowerMockito.mockStatic(CallDetailsPresenter.class);
        when(CallDetailsPresenter.getInstance()).thenReturn(callDetailsPresenter);

        MockitoAnnotations.openMocks(this);
        mSspPairingHandler = new SspPairingHandler(mContext);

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

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mSspPairingHandler, mPopupServicePresenter);
    }


    @Test
    public void test_showPopup_if() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SspPairingScreen.SSP_PAIRING_VEHICLE_DEVICE_NAME_LABEL_TEXT)).thenReturn("test");

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SspPairingScreen.SSP_PAIRING_NO)).thenReturn("test");

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                .SspPairingScreen.SSP_PAIRING_PIN_TEXT)).thenReturn("test");
        setPrivateField("mContext", mContext);
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mSspPairingHandler, mPopupServicePresenter);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mSspPairingHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        setPrivateField("mContext", null);
        mSspPairingHandler.showPopup(bundle);
    }

    @Test
    public void test_onPopupShowComplete() throws Exception {
        mSspPairingHandler.onPopupShowComplete(1);
    }


    @Test
    public void test_isUserInteracted() throws Exception {
        Method method = mSspPairingHandler.getClass().getDeclaredMethod("isUserInteracted");
        method.setAccessible(true);
        Assert.assertEquals(false, method.invoke(mSspPairingHandler));
    }

    @Test
    public void test_onListViewGetView() throws Exception {
        mSspPairingHandler.onListViewGetView(1, 1, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() throws Exception {
        mSspPairingHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onDdStateChanged() throws Exception {
        mSspPairingHandler.onDdStateChanged(1, 1);
    }

    @Test
    public void test_stopPairingStatus() throws Exception {
        Method method = mSspPairingHandler.getClass().getDeclaredMethod("stopPairingStatus", int.class);
        method.setAccessible(true);
        method.invoke(mSspPairingHandler, -1);
    }

    @Test
    public void test_checkIfPopupCurrentlyShowing() throws Exception {
        setPrivateField("mDisplayStatus", -1);
        Method method = mSspPairingHandler.getClass().getDeclaredMethod("checkIfPopupCurrentlyShowing");
        method.setAccessible(true);
        method.invoke(mSspPairingHandler);
    }

    @Test
    public void test_onStateChanged_firstIf() throws Exception {
        mSspPairingHandler.onStateChanged(2, 1, 1);
    }

    @Test
    public void test_onStateChanged_secondIf() throws Exception {
        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(1, "test");

        setPrivateField("sReceiptCancelMap", sReceiptCancelMap);
        mSspPairingHandler.onStateChanged(0, 1, 1);
    }

    @Test
    public void test_onReceive_case1() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mSspPairingHandler, mPopupServicePresenter);

        Intent intent = mock(Intent.class);
        HashMap<Integer, SspPairingHandler> sReceiptInstanceMap = new HashMap<>();

        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.yes");
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(1);
        sReceiptInstanceMap.put(1, mSspPairingHandler);
        setPrivateField("sReceiptInstanceMap", sReceiptInstanceMap);

        SspPairingHandler.SspPairingReceiver sspPairingReceiver = new SspPairingHandler.SspPairingReceiver();
        sspPairingReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_case2() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mSspPairingHandler, mPopupServicePresenter);

        Intent intent = mock(Intent.class);
        HashMap<Integer, SspPairingHandler> sReceiptInstanceMap = new HashMap<>();

        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.close");
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(1);
        sReceiptInstanceMap.put(1, mSspPairingHandler);
        setPrivateField("sReceiptInstanceMap", sReceiptInstanceMap);

        SspPairingHandler.SspPairingReceiver sspPairingReceiver = new SspPairingHandler.SspPairingReceiver();
        sspPairingReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_caseDefault() throws Exception {

        Intent intent = mock(Intent.class);
        HashMap<Integer, SspPairingHandler> sReceiptInstanceMap = new HashMap<>();

        when(intent.getAction()).thenReturn("default");
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(1);
        sReceiptInstanceMap.put(1, mSspPairingHandler);
        setPrivateField("sReceiptInstanceMap", sReceiptInstanceMap);

        SspPairingHandler.SspPairingReceiver sspPairingReceiver = new SspPairingHandler.SspPairingReceiver();
        sspPairingReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_else() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");

        SspPairingHandler.SspPairingReceiver sspPairingReceiver = new SspPairingHandler.SspPairingReceiver();
        sspPairingReceiver.onReceive(mContext, intent);
    }


}
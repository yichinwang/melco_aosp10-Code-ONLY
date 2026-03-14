/**
 * @file PU0047PopupHandlerTest.java
 * @brief Test class for PU0047PopupHandler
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
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
@PrepareForTest({LogUtility.class, PhoneBaseModel.class, PopupServiceModel.class, DeviceDetailsPresenter.class, ProjectionDetailsPresenter.class, DriverDistractionPresenter.class,
        PhoneFragmentPresenter.class, DeviceSettingsModel.class, PhoneBookModel.class, DeviceSettingsPresenter.class, DeviceDetailsModel.class, RecentsModel.class,
        PhoneUtilities.class, CallDetailsPresenter.class, PopupManager.class, IPopupServicePresenter.class, PhoneBookDownloadCompleteHandler.PhoneBookDownloadCompletePopupReceiver.class, ScreenResolution.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class, DriverDistractionLockPopupHandler.class})

public class PU0047PopupHandlerTest {


    PU0047PopupHandler mPu0047PopupHandler;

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
    PopupManager mPopupManager;
    @Mock
    IProjectionDetailsPresenter mProjectionDetailsPresenter;
    @Mock
    IDriverDistractionPresenter mDriverDistractionPresenter;
    @Mock
    IPopupServicePresenter mPopupServicePresenter;

    @Mock
    ScreenResolution screenResolution;
    @Mock
    PopupServicePresenter mPopupPresenter;

    @Mock
    ICallDetailsPresenter callDetailsPresenter;
    @Mock
    Bundle bundle;
    @Mock
    private Intent mIntent;
    private DeviceData mDeviceData;

    private void setPrivateField(String field, Object value) throws Exception {
        Field classField = mPu0047PopupHandler.getClass().getDeclaredField(field);
        classField.setAccessible(true);
        classField.set(mPu0047PopupHandler, value);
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

        PowerMockito.mockStatic(IPopupServicePresenter.class);

//        when(PhoneMenuBarSupport.getInstance(mContext)).thenReturn(phoneMenuBarSupport);

        PowerMockito.mockStatic(CallDetailsPresenter.class);
        when(CallDetailsPresenter.getInstance()).thenReturn(callDetailsPresenter);

        MockitoAnnotations.openMocks(this);
        mPu0047PopupHandler = new PU0047PopupHandler(mContext);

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
        filField.set(mPu0047PopupHandler, mPopupServicePresenter);
    }

    @Test
    public void test_showPopup_ifIf_if() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        setPrivateField("mContext", mContext);
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPu0047PopupHandler, mPopupServicePresenter);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mPu0047PopupHandler.showPopup(bundle);
    }



    @Test
    public void test_showPopup_ifElse() throws Exception {

        setPrivateField("mContext", null);

        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_INCH);
        mPu0047PopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_INCH);
        mPu0047PopupHandler.showPopup(null);
    }

    @Test
    public void test_setDisplayPosition() throws Exception {
        Method method = mPu0047PopupHandler.getClass().getDeclaredMethod("setDisplayPosition");
        method.setAccessible(true);
        method.invoke(mPu0047PopupHandler);
    }

    @Test
    public void test_onListViewGetView() throws Exception {
        Assert.assertEquals(null, mPu0047PopupHandler.onListViewGetView(1, 1, 1));
    }

    @Test
    public void test_onSeekBarProgressChanged() throws Exception {
        mPu0047PopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_if() throws Exception {

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPu0047PopupHandler, mPopupServicePresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(1, "test");

        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        sReceiptCancelMap.put(1, "test");

        setPrivateField("sReceiptCancelMap", sReceiptCancelMap);

        CallData callData = new CallData();
        callData.setDeviceId("device");

        setPrivateField("sCallData", callData);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(1234, 123);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        ICallDetailsPresenter iCallDetailsPresenter = mock(ICallDetailsPresenter.class);
        when(iCallDetailsPresenter.getAudioState(anyString())).thenReturn(PhoneHmiConstants.STATE_AUDIO_CONNECTED);

        setPrivateField("sCallDetailsPresenter", iCallDetailsPresenter);

        mPu0047PopupHandler.onStateChanged(0, 1, 1);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception {

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPu0047PopupHandler, mPopupServicePresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(1, "test");

        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        sReceiptCancelMap.put(1, "test");

        setPrivateField("sReceiptCancelMap", sReceiptCancelMap);

        CallData callData = new CallData();
        callData.setDeviceId("device");

        setPrivateField("sCallData", callData);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(1234, 123);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        ICallDetailsPresenter iCallDetailsPresenter = mock(ICallDetailsPresenter.class);
        when(iCallDetailsPresenter.getAudioState(anyString())).thenReturn(PhoneHmiConstants.STATE_AUDIO_CONNECTED);

        setPrivateField("sCallDetailsPresenter", iCallDetailsPresenter);

        mPu0047PopupHandler.onStateChanged(2, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPu0047PopupHandler, mPopupServicePresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(1, "test");

        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        sReceiptCancelMap.put(1, "test");

        setPrivateField("sReceiptCancelMap", sReceiptCancelMap);

        CallData callData = new CallData();
        callData.setDeviceId("device");

        setPrivateField("sCallData", callData);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(1234, 123);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        ICallDetailsPresenter iCallDetailsPresenter = mock(ICallDetailsPresenter.class);
        when(iCallDetailsPresenter.getAudioState(anyString())).thenReturn(PhoneHmiConstants.STATE_AUDIO_CONNECTED);

        setPrivateField("sCallDetailsPresenter", iCallDetailsPresenter);

        mPu0047PopupHandler.onStateChanged(-1, 1, 1);
    }

    @Test
    public void test_onPopupShowComplete() {
        mPu0047PopupHandler.onPopupShowComplete(1);
    }

    @Test
    public void test_callStatusChanged() {
        List<CallData> callDataList = new ArrayList<>();
        mPu0047PopupHandler.callStatusChanged(callDataList);
    }

    @Test
    public void test_updateCallDuration() {
        mPu0047PopupHandler.updateCallDuration(1, 1);
    }

    @Test
    public void test_callMuteStatusChanged() {
        mPu0047PopupHandler.callMuteStatusChanged(1);
    }

    @Test
    public void test_removeMultiCallScreen() {
        List<CallData> callDataList = new ArrayList<>();
        mPu0047PopupHandler.removeMultiCallScreen(callDataList);
    }

    @Test
    public void test_closeEndCallAndDialPopup() {
        mPu0047PopupHandler.closeEndCallAndDialPopup();
    }

    @Test
    public void test_dismissEndCallAndDialPopup() {
        mPu0047PopupHandler.dismissEndCallAndDialPopup();
    }

    @Test
    public void test_callAudioTransferStatusChanged_if() throws Exception {

        ICallDetailsPresenter iCallDetailsPresenter = mock(ICallDetailsPresenter.class);
        setPrivateField("sCallDetailsPresenter", iCallDetailsPresenter);

        CallData callData = new CallData();
        callData.setDeviceId("device");

        setPrivateField("sCallData", callData);
        mPu0047PopupHandler.callAudioTransferStatusChanged("device", PhoneHmiConstants.STATE_AUDIO_CONNECTED);
    }

    @Test
    public void test_callAudioTransferStatusChanged_else() throws Exception {

        ICallDetailsPresenter iCallDetailsPresenter = mock(ICallDetailsPresenter.class);
        setPrivateField("sCallDetailsPresenter", iCallDetailsPresenter);

        CallData callData = new CallData();
        callData.setDeviceId("device");

        setPrivateField("sCallData", callData);
        mPu0047PopupHandler.callAudioTransferStatusChanged("device", 1);
    }


    @Test
    public void test_closePU0047Popup_if() throws Exception {
        setPrivateField("sReceiptNumber", 1);
        mPu0047PopupHandler.closePU0047Popup();
    }

    @Test
    public void test_closePU0047Popup_else() throws Exception {
        setPrivateField("sReceiptNumber", -1);
        mPu0047PopupHandler.closePU0047Popup();
    }

    @Test
    public void test_onReceive_handleClickYes_ifIf() throws Exception {

        ICallDetailsPresenter iCallDetailsPresenter = mock(ICallDetailsPresenter.class);
        setPrivateField("sCallDetailsPresenter", iCallDetailsPresenter);

        CallData callData = new CallData();
        callData.setDeviceId("device");
        setPrivateField("sCallData", callData);

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.yes");

        setPrivateField("sReceiptNumber", 1);
        PU0047PopupHandler.PU0047PopupReceiver pu0047PopupReceiver = new PU0047PopupHandler.PU0047PopupReceiver();
        pu0047PopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_handleClickYes_ifelse() throws Exception {
        setPrivateField("sCallDetailsPresenter", null);

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.yes");

        setPrivateField("sReceiptNumber", 1);
        PU0047PopupHandler.PU0047PopupReceiver pu0047PopupReceiver = new PU0047PopupHandler.PU0047PopupReceiver();
        pu0047PopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_handleClickYes_else() throws Exception {

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.yes");

        setPrivateField("sReceiptNumber", -1);
        PU0047PopupHandler.PU0047PopupReceiver pu0047PopupReceiver = new PU0047PopupHandler.PU0047PopupReceiver();
        pu0047PopupReceiver.onReceive(mContext, intent);
    }


    @Test
    public void test_onReceive_handleClickNo_ifIfIf() throws Exception {

        CallData callData = new CallData();
        callData.setDeviceId("device");
        setPrivateField("sCallData", callData);

        ICallDetailsPresenter iCallDetailsPresenter = mock(ICallDetailsPresenter.class);
        setPrivateField("sCallDetailsPresenter", iCallDetailsPresenter);

        when(iCallDetailsPresenter.getAudioState(anyString())).thenReturn(PhoneHmiConstants.STATE_AUDIO_CONNECTED);
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.no");

        setPrivateField("sReceiptNumber", 1);
        PU0047PopupHandler.PU0047PopupReceiver pu0047PopupReceiver = new PU0047PopupHandler.PU0047PopupReceiver();
        pu0047PopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_handleClickNo_ifIfElse() throws Exception {

        CallData callData = new CallData();
        callData.setDeviceId("device");
        setPrivateField("sCallData", callData);

        ICallDetailsPresenter iCallDetailsPresenter = mock(ICallDetailsPresenter.class);
        setPrivateField("sCallDetailsPresenter", iCallDetailsPresenter);

        when(iCallDetailsPresenter.getAudioState(anyString())).thenReturn(PhoneHmiConstants.STATE_AUDIO_CONNECTING);
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.no");

        setPrivateField("sReceiptNumber", 1);
        PU0047PopupHandler.PU0047PopupReceiver pu0047PopupReceiver = new PU0047PopupHandler.PU0047PopupReceiver();
        pu0047PopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_handleClickNo_ifElse() throws Exception {

        setPrivateField("sCallDetailsPresenter", null);

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.no");

        setPrivateField("sReceiptNumber", 1);
        PU0047PopupHandler.PU0047PopupReceiver pu0047PopupReceiver = new PU0047PopupHandler.PU0047PopupReceiver();
        pu0047PopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_handleClickNo_else() throws Exception {

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.no");

        setPrivateField("sReceiptNumber", -1);
        PU0047PopupHandler.PU0047PopupReceiver pu0047PopupReceiver = new PU0047PopupHandler.PU0047PopupReceiver();
        pu0047PopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_cancelPopup() throws Exception {

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.close");

        setPrivateField("sReceiptNumber", -1);
        PU0047PopupHandler.PU0047PopupReceiver pu0047PopupReceiver = new PU0047PopupHandler.PU0047PopupReceiver();
        pu0047PopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_default() throws Exception {

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");

        PU0047PopupHandler.PU0047PopupReceiver pu0047PopupReceiver = new PU0047PopupHandler.PU0047PopupReceiver();
        pu0047PopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_else() throws Exception {

        PU0047PopupHandler.PU0047PopupReceiver pu0047PopupReceiver = new PU0047PopupHandler.PU0047PopupReceiver();
        pu0047PopupReceiver.onReceive(mContext, null);
    }

    @Test
    public void test_setRemoteViewText() throws Exception{
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.SEVEN_INCH);

        Method method = mPu0047PopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPu0047PopupHandler, mock(RemoteViews.class));
    }

    @Test
    public void test_showPopup_ifIf_else() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.SEVEN_INCH);


        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPu0047PopupHandler, mPopupServicePresenter);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mPu0047PopupHandler.showPopup(bundle);
    }
}
/**
 * @file      ReplaceConnectedDeviceHandlerTest.java
 * @brief     Test class for ReplaceConnectedDeviceHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Tineesha J
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.BidiFormatter;
import android.widget.RemoteViews;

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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
        PhoneUtilities.class, PopupManager.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class,DriverDistractionLockPopupHandler.class})


public class ReplaceConnectedDeviceHandlerTest extends TestCase {

    ReplaceConnectedDeviceHandler mReplaceConnectedDeviceHandler;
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
    PopupServicePresenter mPopupPresenter;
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



    private void setPrivateField(String fieldName, Object value) throws Exception{
        Field field = mReplaceConnectedDeviceHandler.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mReplaceConnectedDeviceHandler,value);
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

        PowerMockito.mockStatic(PopupServicePresenter.class);
        when(PopupServicePresenter.getInstance(mContext)).thenReturn(mPopupPresenter);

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
        //super.setUp();
        mReplaceConnectedDeviceHandler= new ReplaceConnectedDeviceHandler(mContext);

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
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);
    }

    @Test
    public void test_showPopup_ifIfElse() throws Exception {
        setPrivateField("mScreenId",PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES);
        setPrivateField("mScreenSize",CommonControlConstants.ScreenSize.SEVEN_INCH);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123,mock(ReplaceConnectedDeviceHandler.class));
        Field field_sReceiptInstanceMap = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mReplaceConnectedDeviceHandler, sReceiptInstanceMap);
        Field field_mContext = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mReplaceConnectedDeviceHandler,mContext);
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mReplaceConnectedDeviceHandler.showPopup(bundle);
    }


    @Test
    public void test_showPopup_if_elseIf_if() throws Exception {
        setPrivateField("mScreenId",PhoneHmiConstants.SCREEN_ID_REPLACE_ONE_DEVICE_WHILE_PAIRING);
        setPrivateField("mScreenSize",CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123,mock(ReplaceConnectedDeviceHandler.class));
        Field field_sReceiptInstanceMap = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mReplaceConnectedDeviceHandler, sReceiptInstanceMap);
        Field field_mContext = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mReplaceConnectedDeviceHandler,mContext);
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mReplaceConnectedDeviceHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_if_elseIf_else() throws Exception {
        setPrivateField("mScreenId",PhoneHmiConstants.SCREEN_ID_REPLACE_ONE_DEVICE_WHILE_PAIRING);
        setPrivateField("mScreenSize",CommonControlConstants.ScreenSize.SEVEN_INCH);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123,mock(ReplaceConnectedDeviceHandler.class));
        Field field_sReceiptInstanceMap = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mReplaceConnectedDeviceHandler, sReceiptInstanceMap);
        Field field_mContext = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mReplaceConnectedDeviceHandler,mContext);
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mReplaceConnectedDeviceHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_if_else() throws Exception {
        List<String> sortedConnectedDeviceListIds = new ArrayList<>();
        Map<String, DeviceData> pairedDeviceListMap = new HashMap<>();

        sortedConnectedDeviceListIds.add("test");
        pairedDeviceListMap.put("test", mDeviceData);

        mDeviceDetailsPresenter = mock(DeviceDetailsPresenter.class);
        when(mDeviceDetailsPresenter.getSortedConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(sortedConnectedDeviceListIds);
        when(mDeviceDetailsPresenter.getPairedDevicesListMap()).thenReturn(pairedDeviceListMap);
        setPrivateField("mDeviceDetailsPresenter",mDeviceDetailsPresenter);
        setPrivateField("mDeviceData", mDeviceData);


        setPrivateField("mScreenId",PhoneHmiConstants.STATE_AUDIO_CONNECTING);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123,mock(ReplaceConnectedDeviceHandler.class));
        Field field_sReceiptInstanceMap = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mReplaceConnectedDeviceHandler, sReceiptInstanceMap);
        Field field_mContext = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mReplaceConnectedDeviceHandler,mContext);
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mReplaceConnectedDeviceHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_ifIfIf() throws Exception {
        setPrivateField("mScreenId",PhoneHmiConstants.SCREEN_ID_REPLACE_TWO_DEVICES);
        setPrivateField("mScreenSize",CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123,mock(ReplaceConnectedDeviceHandler.class));
        Field field_sReceiptInstanceMap = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mReplaceConnectedDeviceHandler, sReceiptInstanceMap);
        Field field_mContext = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mReplaceConnectedDeviceHandler,mContext);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mReplaceConnectedDeviceHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        Field field = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mReplaceConnectedDeviceHandler, null);
        mReplaceConnectedDeviceHandler.showPopup(mock(Bundle.class));
    }
    @Test
    public void test_showPopup_elseif() throws Exception {
        Field field = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("mScreenId");
        field.setAccessible(true);
        field.set(mReplaceConnectedDeviceHandler, 24);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mReplaceConnectedDeviceHandler.showPopup(mock(Bundle.class));
    }



    @Test
    public void testGetScreenId() {
        mReplaceConnectedDeviceHandler.getScreenId();
    }

    @Test
    public void testSetScreenId() {
        mReplaceConnectedDeviceHandler.setScreenId(2);
    }

    @Test
    public void testOnPopupShowComplete() {
        mReplaceConnectedDeviceHandler.onPopupShowComplete(2);
    }

    @Test
    public void testSetReceiptNumber() {
        mReplaceConnectedDeviceHandler.setReceiptNumber(2, mReplaceConnectedDeviceHandler);
    }

    @Test
    public void testOnListViewGetView() {
        mReplaceConnectedDeviceHandler.onListViewGetView(2,6,8);
    }

    @Test
    public void testOnSeekBarProgressChanged() {
        mReplaceConnectedDeviceHandler.onSeekBarProgressChanged(3,7,9);
    }

    @Test
    public void test_OnStateChanged() {
    }

    @Test
    public void test_OnChangeScreen() {
        mReplaceConnectedDeviceHandler.onChangeScreen(3);
    }

    @Test
    public void test_onBluetoothDiscoveryFinished() {
        mReplaceConnectedDeviceHandler.onBluetoothDiscoveryFinished(null);
    }

    @Test
    public void test_onBluetoothDeviceFound() {
        mReplaceConnectedDeviceHandler.onBluetoothDeviceFound(null);
    }

    @Test
    public void test_onDeviceDataStatusChanged_ifIf() throws Exception {
        setPrivateField("mDeviceData",mDeviceData);

        mReplaceConnectedDeviceHandler.onDeviceDataStatusChanged(mDeviceData);
    }
    @Test
    public void test_onDeviceDataStatusChanged_ifElse() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("123");
        setPrivateField("mDeviceData",mDeviceData);

        mReplaceConnectedDeviceHandler.onDeviceDataStatusChanged(deviceData);
    }


    @Test
    public void test_onDeviceDataStatusChanged_else() throws Exception {
        mReplaceConnectedDeviceHandler.onDeviceDataStatusChanged(null);
    }
    @Test
    public void test_stopPairingStatus_if() throws Exception {
        IPhonePresenter iPhonePresenter = mock(IPhonePresenter.class);
        setPrivateField("mPhoneFragmentPresenter", iPhonePresenter);
        setPrivateField("mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        when(iPhonePresenter.getPhoneModuleActiveStatus()).thenReturn(true);


        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("stopPairingStatus", int.class);
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler, 1);
    }

    @Test
    public void test_stopPairingStatus_else() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("stopPairingStatus", int.class);
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler, 2);
    }

    @Test
    public void test_checkIfPopupCurrentlyShowing() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("checkIfPopupCurrentlyShowing");
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler);
    }
    @Test
    public void test_checkIfPopupCurrentlyShowingElse() throws Exception {
        setPrivateField("mDisplayStatus",2);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("checkIfPopupCurrentlyShowing");
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler);
    }


    @Test
    public void test_setRemoteViewText_ifIf() throws Exception {
        Field field_mContext = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mReplaceConnectedDeviceHandler,mContext);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
/*        Field field_sLaunchAction = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sLaunchAction");
        field_sLaunchAction.setAccessible(true);
        field_sLaunchAction.set(mReplaceConnectedDeviceHandler,PhoneHmiConstants.ProjectionLaunchAction.AA_SHORTCUT);*/
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class, int.class);
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler, mock(RemoteViews.class),1);
    }

    @Test
    public void test_setRemoteViewButton_if_If() throws Exception {
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        Field field_mContext = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mReplaceConnectedDeviceHandler,mContext);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler, "test", 1, "test", mock(RemoteViews.class));
    }

    @Test
    public void test_onStateChanged_firstIf() throws NoSuchFieldException, IllegalAccessException {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);
        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "test");
        Field field = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptCancelMap");
        field.setAccessible(true);
        field.set(mReplaceConnectedDeviceHandler, sReceiptCancelMap);
        mReplaceConnectedDeviceHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);
        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PopupServicePresenter.getInstance(mock(Context.class))).thenReturn(mPopupPresenter);
        when(mPopupPresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        mReplaceConnectedDeviceHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);
        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mReplaceConnectedDeviceHandler.onStateChanged(4, 1, 123);
    }

    @Test
    public void test_onStateChanged_lastIf() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);
        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mReplaceConnectedDeviceHandler.onStateChanged(1, 1, 123);
    }
    @Test
    public void test_onMultiPhoneStatusChanged() {
        mReplaceConnectedDeviceHandler.onMultiPhoneStatusChanged(true);
    }
    @Test
    public void test_onDiscoveryFinished() {
        mReplaceConnectedDeviceHandler.onDiscoveryFinished(true);
    }
    @Test
    public void test_onAudioGatewayStateChanged() {
        mReplaceConnectedDeviceHandler.onAudioGatewayStateChanged(mDeviceData);
    }
    @Test
    public void test_onPersonalAccountStatusChanged() {
        mReplaceConnectedDeviceHandler.onPersonalAccountStatusChanged(1);
    }
    @Test
    public void test_onAddDeviceButtonStateChanged() {
        mReplaceConnectedDeviceHandler.onAddDeviceButtonStateChanged(true);
    }
    @Test
    public void test_switchToMultiPagerFragment() {
        mReplaceConnectedDeviceHandler.switchToMultiPagerFragment();
    }

    @Test
    public void test_onDdStateChanged() throws Exception{
        setPrivateField("mIsPairing", true);
        mReplaceConnectedDeviceHandler.onDdStateChanged(2,8);
    }


    @Test
    public void test_isUserInteracted() throws Exception{
    }

    @Test
    public void test_onReceive_inner_ifCase1() throws Exception{
        Intent intent = mock(Intent.class);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);

        HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mReplaceConnectedDeviceHandler);

        setPrivateField("mIsPairing",true);

        Field field = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mReplaceConnectedDeviceHandler,sReceiptInstanceMap);


        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.replace_first");
        ReplaceConnectedDeviceHandler.ReplaceConnectedDeviceReceiver replaceConnectedDeviceReceiver= new
                ReplaceConnectedDeviceHandler.ReplaceConnectedDeviceReceiver();
        replaceConnectedDeviceReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifCase2() throws Exception{
        Intent intent = mock(Intent.class);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);

        HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mReplaceConnectedDeviceHandler);

        setPrivateField("mIsPairing",true);

        Field field = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mReplaceConnectedDeviceHandler,sReceiptInstanceMap);


        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.replace_second");
        ReplaceConnectedDeviceHandler.ReplaceConnectedDeviceReceiver replaceConnectedDeviceReceiver= new
                ReplaceConnectedDeviceHandler.ReplaceConnectedDeviceReceiver();
        replaceConnectedDeviceReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifCase3() throws Exception{
        Intent intent = mock(Intent.class);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);

        HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mReplaceConnectedDeviceHandler);

        setPrivateField("mIsPairing",true);

        Field field = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mReplaceConnectedDeviceHandler,sReceiptInstanceMap);


        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.cancel");
        ReplaceConnectedDeviceHandler.ReplaceConnectedDeviceReceiver replaceConnectedDeviceReceiver= new
                ReplaceConnectedDeviceHandler.ReplaceConnectedDeviceReceiver();
        replaceConnectedDeviceReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifCaseDefault() throws Exception{
        Intent intent = mock(Intent.class);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);

        HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mReplaceConnectedDeviceHandler);

        setPrivateField("mIsPairing",true);

        Field field = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mReplaceConnectedDeviceHandler,sReceiptInstanceMap);


        when(intent.getAction()).thenReturn("default");
        ReplaceConnectedDeviceHandler.ReplaceConnectedDeviceReceiver replaceConnectedDeviceReceiver= new
                ReplaceConnectedDeviceHandler.ReplaceConnectedDeviceReceiver();
        replaceConnectedDeviceReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void test_onReceive_inner_else() throws Exception{
        Intent intent = mock(Intent.class);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(1234);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);

        HashMap<Integer, ReplaceConnectedDeviceHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mReplaceConnectedDeviceHandler);

        setPrivateField("mIsPairing",true);

        Field field = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mReplaceConnectedDeviceHandler,sReceiptInstanceMap);


        when(intent.getAction()).thenReturn("default");
        ReplaceConnectedDeviceHandler.ReplaceConnectedDeviceReceiver replaceConnectedDeviceReceiver= new
                ReplaceConnectedDeviceHandler.ReplaceConnectedDeviceReceiver();
        replaceConnectedDeviceReceiver.onReceive(mock(Context.class), intent);
    }



    @Test
    public void test_cancelPopup() throws Exception{
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mReplaceConnectedDeviceHandler, mPopupServicePresenter);
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("cancelPopup", int.class);
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler, 1);
    }

    @Test
    public void test_onClickDeviceConnectionCancel() throws Exception{

        mDeviceDetailsPresenter = mock(DeviceDetailsPresenter.class);
        PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);
        setPrivateField("mDeviceDetailsPresenter",mDeviceDetailsPresenter);
        setPrivateField("mDeviceData",mDeviceData);
        setPrivateField("mIsPairing",true);
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("onClickDeviceConnectionCancel", boolean.class);
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler, false);
    }
    @Test
    public void test_checkConnectionStatus_if() throws Exception{
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("checkConnectionStatus");
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler);
    }


    @Test
    public void test_getConnectedDevicesFromSortedList_ifIfIf() throws Exception{
        List<String> sortedConnectedDeviceListIds = new ArrayList<>();
        Map<String, DeviceData> pairedDeviceListMap = new HashMap<>();

        sortedConnectedDeviceListIds.add("test");
        pairedDeviceListMap.put("test", mDeviceData);

        mDeviceDetailsPresenter = mock(DeviceDetailsPresenter.class);
        when(mDeviceDetailsPresenter.getSortedConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(sortedConnectedDeviceListIds);
        when(mDeviceDetailsPresenter.getPairedDevicesListMap()).thenReturn(pairedDeviceListMap);
        setPrivateField("mDeviceDetailsPresenter",mDeviceDetailsPresenter);
        setPrivateField("mDeviceData", mDeviceData);

        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("getConnectedDevicesFromSortedList");
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler);
    }

    @Test
    public void test_getConnectedDevicesFromSortedList_ifIfElse() throws Exception{
        List<String> sortedConnectedDeviceListIds = new ArrayList<>();
        Map<String, DeviceData> pairedDeviceListMap = new HashMap<>();

        sortedConnectedDeviceListIds.add("test");
        pairedDeviceListMap.put("nottest", mDeviceData);

        mDeviceDetailsPresenter = mock(DeviceDetailsPresenter.class);
        when(mDeviceDetailsPresenter.getSortedConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(sortedConnectedDeviceListIds);
        when(mDeviceDetailsPresenter.getPairedDevicesListMap()).thenReturn(pairedDeviceListMap);
        setPrivateField("mDeviceDetailsPresenter",mDeviceDetailsPresenter);
        setPrivateField("mDeviceData", mDeviceData);

        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("getConnectedDevicesFromSortedList");
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler);
    }

    @Test
    public void test_getConnectedDevicesFromSortedList_ifElse() throws Exception{
        List<String> sortedConnectedDeviceListIds = new ArrayList<>();
        Map<String, DeviceData> pairedDeviceListMap = new HashMap<>();

        sortedConnectedDeviceListIds.add("45788");
        pairedDeviceListMap.put("test", mDeviceData);

        mDeviceDetailsPresenter = mock(DeviceDetailsPresenter.class);
        when(mDeviceDetailsPresenter.getSortedConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(sortedConnectedDeviceListIds);
        when(mDeviceDetailsPresenter.getPairedDevicesListMap()).thenReturn(pairedDeviceListMap);
        setPrivateField("mDeviceDetailsPresenter",mDeviceDetailsPresenter);
        setPrivateField("mDeviceData", mDeviceData);

        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("getConnectedDevicesFromSortedList");
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler);
    }

    @Test
    public void test_showDownloadPopUp() throws Exception{
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("showDownloadPopUp");
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler);
    }

    @Test
    public void test_showDownloadPopUpIF() throws Exception{
        when(mDeviceDetailsPresenter.getMarketArea()).thenReturn(1);
        Field field_mContext = mReplaceConnectedDeviceHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        field_mContext.setAccessible(true);
        field_mContext.set(mReplaceConnectedDeviceHandler,mDeviceDetailsPresenter);
        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("showDownloadPopUp");
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler);
    }

    @Test
    public void test_replaceConnectedDevice_if() throws Exception{

        mDeviceDetailsPresenter = mock(DeviceDetailsPresenter.class);

        setPrivateField("mDeviceDetailsPresenter",mDeviceDetailsPresenter);
        setPrivateField("mDeviceData",mDeviceData);

        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("replaceConnectedDevice", String.class);
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler, "Hello");
    }

    @Test
    public void test_replaceConnectedDevice_else() throws Exception{

        mDeviceDetailsPresenter = mock(DeviceDetailsPresenter.class);

        setPrivateField("mDeviceDetailsPresenter",mDeviceDetailsPresenter);
        setPrivateField("mDeviceData",null);

        Method method = mReplaceConnectedDeviceHandler.getClass().getDeclaredMethod("replaceConnectedDevice", String.class);
        method.setAccessible(true);
        method.invoke(mReplaceConnectedDeviceHandler, "Hello");
    }


    @Test
    public void test_onPairedDeviceListChanged() throws Exception{
        mReplaceConnectedDeviceHandler.onPairedDeviceListChanged(null);
    }

    @Test
    public void test_onSortedDeviceListChanged() throws Exception{
        mReplaceConnectedDeviceHandler.onSortedDeviceListChanged(null);
    }

    @Test
    public void testSetIsPopupDuringCall() {
        mReplaceConnectedDeviceHandler.setIsPopupDuringCall(false);
    }
}
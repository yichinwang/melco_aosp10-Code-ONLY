/**
 * @file      ProjectionSwitchNotificationHandlerTest.java
 * @brief     Test class for ProjectionSwitchNotificationHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Tineesha J
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.BidiFormatter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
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
        PhoneUtilities.class, ScreenResolution.class, PopupManager.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class,DriverDistractionLockPopupHandler.class})


public class ProjectionSwitchNotificationHandlerTest extends TestCase {

    ProjectionSwitchNotificationHandler mProjectionSwitchNotificationHandler;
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

    @Mock
    ScreenResolution screenResolution;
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

        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);

        PowerMockito.mockStatic(PopupServicePresenter.class);
        when(PopupServicePresenter.getInstance(mContext)).thenReturn(mPopupServicePresenter);

        mDriverDistractionPresenter = mock(DriverDistractionPresenter.class);
        PowerMockito.mockStatic(DriverDistractionPresenter.class);
        when(DriverDistractionPresenter.getInstance()).thenReturn(mDriverDistractionPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        PowerMockito.mockStatic(DriverDistractionLockPopupHandler.class);

        MockitoAnnotations.openMocks(this);
        //super.setUp();

        mProjectionSwitchNotificationHandler = new ProjectionSwitchNotificationHandler(mContext);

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
    public void test_showPopup_ifIfElse() throws Exception {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        HashMap<Integer, ProjectionSwitchNotificationHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123,mock(ProjectionSwitchNotificationHandler.class));
        Field field_sReceiptInstanceMap = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSwitchNotificationHandler, sReceiptInstanceMap);
        Field field_mContext = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSwitchNotificationHandler,mContext);
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSwitchNotificationHandler, mPopupServicePresenter);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE)).thenReturn("test");
        mProjectionSwitchNotificationHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        Field field = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mProjectionSwitchNotificationHandler, null);
        mProjectionSwitchNotificationHandler.showPopup(mock(Bundle.class));
    }

    @Test
    public void test_showPopup_ifIfIf() throws Exception {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        HashMap<Integer, ProjectionSwitchNotificationHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123,mock(ProjectionSwitchNotificationHandler.class));
        Field field_sReceiptInstanceMap = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSwitchNotificationHandler, sReceiptInstanceMap);
        Field field_mContext = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSwitchNotificationHandler,mContext);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE)).thenReturn("test");

        mProjectionSwitchNotificationHandler.showPopup(bundle);
    }

    @Test
    public void test_OnPopupShowComplete() {
        mProjectionSwitchNotificationHandler.onPopupShowComplete(1);
    }

    @Test
    public void testSetReceiptNumber() {
        mProjectionSwitchNotificationHandler.setReceiptNumber(2, mProjectionSwitchNotificationHandler);
    }

    @Test
    public void testSetDisplayPosition_ifIf() throws Exception{
        Field field = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("mScreenResolution");
        field.setAccessible(true);
        field.set(mProjectionSwitchNotificationHandler, screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.SEVEN_INCH);
        mProjectionSwitchNotificationHandler.setDisplayPosition();
    }

    public void testSetDisplayPosition_ifElseIf() throws Exception{
        Field field = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("mScreenResolution");
        field.setAccessible(true);
        field.set(mProjectionSwitchNotificationHandler, screenResolution);
        when(mContext.getResources()).thenReturn(mock(Resources.class));

        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        mProjectionSwitchNotificationHandler.setDisplayPosition();
    }

    public void testSetDisplayPosition_ifElse() throws Exception{
        Field field = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("mScreenResolution");
        field.setAccessible(true);
        field.set(mProjectionSwitchNotificationHandler, screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        mProjectionSwitchNotificationHandler.setDisplayPosition();
    }


    @Test
    public void testOnStateChanged() throws NoSuchFieldException, IllegalAccessException {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSwitchNotificationHandler, mPopupServicePresenter);
        mProjectionSwitchNotificationHandler.onStateChanged(1,3,4);
    }
    @Test
    public void test_onStateChanged_firstIf() throws NoSuchFieldException, IllegalAccessException {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSwitchNotificationHandler, mPopupServicePresenter);
        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "test");
        Field field = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("sReceiptCancelMap");
        field.setAccessible(true);
        field.set(mProjectionSwitchNotificationHandler, sReceiptCancelMap);
        mProjectionSwitchNotificationHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSwitchNotificationHandler, mPopupServicePresenter);
        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PopupServicePresenter.getInstance(mock(Context.class))).thenReturn(mPopupServicePresenter);
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        mProjectionSwitchNotificationHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSwitchNotificationHandler, mPopupServicePresenter);
        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mProjectionSwitchNotificationHandler.onStateChanged(4, 1, 123);
    }

    @Test
    public void test_onStateChanged_lastIf() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSwitchNotificationHandler, mPopupServicePresenter);
        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mProjectionSwitchNotificationHandler.onStateChanged(1, 1, 123);
    }


    @Test
    public void test_onReceive_inner_case1() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.close");
        PhoneBookDownloadPopupHandler.PhoneBookDownloadPopupReceiver phoneBookDownloadPopupReceiver = new PhoneBookDownloadPopupHandler.PhoneBookDownloadPopupReceiver();
        ProjectionSwitchNotificationHandler.ProjectionSwitchNotificationPopupReceiver projectionSwitchNotificationPopupReceiver = new ProjectionSwitchNotificationHandler.ProjectionSwitchNotificationPopupReceiver();
        projectionSwitchNotificationPopupReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifElse() throws Exception {
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getLaunchIntentForPackage(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION)).thenReturn(mock(Intent.class));
        List<ResolveInfo> resolveInfoList = new ArrayList<>();
        ResolveInfo resolveInfo = new ResolveInfo();
        resolveInfoList.add(resolveInfo);
        when(packageManager.queryBroadcastReceivers(mIntent, PhoneHmiConstants.DEFAULT_INDEX_ZERO)).thenReturn(resolveInfoList);
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.yes");
        ProjectionSwitchNotificationHandler.ProjectionSwitchNotificationPopupReceiver projectionSwitchNotificationPopupReceiver = new ProjectionSwitchNotificationHandler.ProjectionSwitchNotificationPopupReceiver();
        projectionSwitchNotificationPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_inner_else() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        ProjectionSwitchNotificationHandler.ProjectionSwitchNotificationPopupReceiver projectionSwitchNotificationPopupReceiver = new ProjectionSwitchNotificationHandler.ProjectionSwitchNotificationPopupReceiver();
        projectionSwitchNotificationPopupReceiver.onReceive(mContext, intent);
    }


    @Test
    public void testSetUserInteraction() {
    }

    @Test
    public void testGetBundle() {
        mProjectionSwitchNotificationHandler.getBundle();
    }

    @Test
    public void testGetReceiptInstanceMap() {
    }
    @Test
    public void test_setRemoteImageBackground_if() throws Exception {
        when(PhoneUtilities.getDrawableResource(mContext, PhoneDrawableConstants.Popup.IC_PHONE_GREY_80)).thenReturn(mock(Drawable.class));
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mProjectionSwitchNotificationHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class);
        method.setAccessible(true);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        method.invoke(mProjectionSwitchNotificationHandler, mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteImageBackground_else() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mProjectionSwitchNotificationHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mProjectionSwitchNotificationHandler, (Object) null);
    }

    @Test
    public void test_setRemoteViewButton_if_If() throws Exception {
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        Field field_mContext = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSwitchNotificationHandler,mContext);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Method method = mProjectionSwitchNotificationHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mProjectionSwitchNotificationHandler, "test", 1, "test", mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteViewText_ifIf() throws Exception {
        Field field_mContext = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSwitchNotificationHandler,mContext);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        //Field field_sLaunchAction = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("sLaunchAction");
        //field_sLaunchAction.setAccessible(true);
        //field_sLaunchAction.set(mProjectionSwitchNotificationHandler,PhoneHmiConstants.ProjectionLaunchAction.AA_SHORTCUT);
        Method method = mProjectionSwitchNotificationHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE)).thenReturn("test");


        method.invoke(mProjectionSwitchNotificationHandler, mock(RemoteViews.class), mock(Bundle.class));
    }

    @Test
    public void test_setRemoteViewText_if_elseIf() throws Exception {
        Field field_mContext = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSwitchNotificationHandler,mContext);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE)).thenReturn("test");

        Method method = mProjectionSwitchNotificationHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSwitchNotificationHandler, mock(RemoteViews.class), mock(Bundle.class));
    }
    @Test
    public void test_getReceiptInstanceMap() throws Exception{
        ProjectionSwitchNotificationHandler.getReceiptInstanceMap();
    }

    @Test
    public void test_setRemoteViewText_else() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mProjectionSwitchNotificationHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSwitchNotificationHandler, (Object) null, (Object) null);
    }

    @Test
    public void test_getDeviceName() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mProjectionSwitchNotificationHandler.getClass().getDeclaredMethod("getDeviceName");
        method.setAccessible(true);
        method.invoke(mProjectionSwitchNotificationHandler);
    }
    @Test
    public void test_getDeviceNameIf() throws Exception {
        Bundle bundle = mock(Bundle.class);
        Field filField = mProjectionSwitchNotificationHandler.getClass().getDeclaredField("mBundle");
        filField.setAccessible(true);
        filField.set(mProjectionSwitchNotificationHandler, bundle);
        when(bundle.containsKey(DeviceConstants.BUNDLE_DEVICE_DATA)).thenReturn(true);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mProjectionSwitchNotificationHandler.getClass().getDeclaredMethod("getDeviceName");
        method.setAccessible(true);
        method.invoke(mProjectionSwitchNotificationHandler);
    }
//    @Test
//    public void test_notifyClickAction() throws Exception {
//        HashMap<Integer, ProjectionSwitchNotificationHandler> receiptInstanceMap = new HashMap<>();
//        receiptInstanceMap.put(123, mProjectionSwitchNotificationHandler);
//        when(ProjectionSwitchNotificationHandler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);
//        Method method = mProjectionSwitchNotificationHandler.getClass().getDeclaredMethod("notifyClickAction", int.class, int.class);
//        method.setAccessible(true);
//        method.invoke(mProjectionSwitchNotificationHandler, 1, 2);
//    }
//    @Test
//    public void test_dismissPopup() throws Exception {
//        Field filField = PopupBaseHandler.class.getDeclaredField("sPopupInstance");
//        filField.setAccessible(true);
//        filField.set(mProjectionSwitchNotificationHandler, null);
//        Method method = mProjectionSwitchNotificationHandler.getClass().getDeclaredMethod("dismissPopup", int.class);
//        method.setAccessible(true);
//        method.invoke(mProjectionSwitchNotificationHandler, 1);
//    }




}
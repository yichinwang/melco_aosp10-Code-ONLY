/**
 * @file ProjectionSecondaryPopupHandlerTest.java
 * @brief Test class for ProjectionSecondaryPopupHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.BidiFormatter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.PhoneMenuBarSupport;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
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
        PhoneUtilities.class, PopupManager.class, IPopupServicePresenter.class, PhoneMenuBarSupport.class, PhoneBookDownloadCompleteHandler.PhoneBookDownloadCompletePopupReceiver.class, ScreenResolution.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class, DriverDistractionLockPopupHandler.class})

public class ProjectionSecondaryPopupHandlerTest {

    @Mock
    ProjectionSecondaryPopupHandler mProjectionSecondaryPopupHandler;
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
    private Intent mIntent;
    private DeviceData mDeviceData;

    @Mock
    Bundle bundle;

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

        MockitoAnnotations.openMocks(this);
        mProjectionSecondaryPopupHandler = new ProjectionSecondaryPopupHandler(mContext);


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
    public void test_isShowing_if() throws Exception {
        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();

        sReceiptInstanceMap.put(123, mock(NoProjectionDevicePopupHandler.class));

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);

        NoProjectionDevicePopupHandler.isShowing();
    }


    @Test
    public void test_isShowing_else() throws Exception {
        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);
        NoProjectionDevicePopupHandler.isShowing();
    }

    @Test
    public void test_isShowing_ifIf() throws Exception {
        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();

        sReceiptInstanceMap.put(-1, mock(NoProjectionDevicePopupHandler.class));

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);

        NoProjectionDevicePopupHandler.isShowing();
    }

    @Test
    public void test_showPopup_ifIfElse() throws Exception {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));

        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mock(NoProjectionDevicePopupHandler.class));

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);

        Field field_mContext = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSecondaryPopupHandler, mContext);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSecondaryPopupHandler, mPopupServicePresenter);

        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mProjectionSecondaryPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_ifIf() throws Exception {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));

        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mock(NoProjectionDevicePopupHandler.class));

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);

        Field field_mContext = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSecondaryPopupHandler, mContext);

        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mProjectionSecondaryPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_ifI_elseIf() throws Exception {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));

        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mock(NoProjectionDevicePopupHandler.class));

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);

        Field field_mContext = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSecondaryPopupHandler, mContext);

        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mProjectionSecondaryPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        Field field = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mProjectionSecondaryPopupHandler, null);
        mProjectionSecondaryPopupHandler.showPopup(mock(Bundle.class));
    }

    @Test
    public void test_setRemoteViewText_if_If() throws Exception {
        Bundle bundle = mock(Bundle.class);
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(DeviceConstants.PROFILE_ANDROID_AUTO);
        Field field_mContext = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSecondaryPopupHandler, mContext);

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");

        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler, mock(RemoteViews.class), bundle);
    }

    @Test
    public void test_setRemoteViewText_if_elseIf() throws Exception {
        Bundle bundle = mock(Bundle.class);
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(DeviceConstants.PROFILE_CAR_PLAY);
        Field field_mContext = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSecondaryPopupHandler, mContext);

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");

        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler, mock(RemoteViews.class), bundle);
    }


    @Test
    public void test_setRemoteViewText_else() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler, (Object) null, mock(Bundle.class));
    }


    @Test
    public void test_setRemoteViewButton_if_If() throws Exception {

        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        Field field_mContext = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSecondaryPopupHandler, mContext);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler, "test", 1, "test", mock(RemoteViews.class));
    }


    @Test
    public void test_onPopupShowComplete() {
        mProjectionSecondaryPopupHandler.onPopupShowComplete(1);
    }


    @Test
    public void test_onListViewGetView() {
        mProjectionSecondaryPopupHandler.onListViewGetView(1, 10, 123);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mProjectionSecondaryPopupHandler.onSeekBarProgressChanged(1, 10, 123);
    }


    @Test
    public void test_dismissPopup_if() throws Exception {

        Field field_sPopupInstance = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field_sPopupInstance.setAccessible(true);
        field_sPopupInstance.set(mProjectionSecondaryPopupHandler, mPopupManager);


        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("dismissPopup", int.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler, 1);
    }

    @Test
    public void test_dismissPopup_else() throws Exception {

        Field field_sPopupInstance = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field_sPopupInstance.setAccessible(true);
        field_sPopupInstance.set(mProjectionSecondaryPopupHandler, null);


        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("dismissPopup", int.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler, 1);
    }

    @Test
    public void test_handleDeviceManagerClick() throws Exception {
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("handleDeviceManagerClick");
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler);
    }


    @Test
    public void test_handleProjectionClick_else() throws Exception {
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("handleProjectionClick");
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler);
    }


    @Test
    public void test_handleProjectionClick_if() throws Exception {

        when(DeviceSettingsPresenter.getInstance(mContext)).thenReturn(mDeviceSettingsPresenter);

        Bundle bundle = mock(Bundle.class);
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);

        when(bundle.get(DeviceConstants.BUNDLE_DEVICE_DATA)).thenReturn(mDeviceData);

        Field field_mBundle = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("mBundle");
        field_mBundle.setAccessible(true);
        field_mBundle.set(mProjectionSecondaryPopupHandler, bundle);

        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("handleProjectionClick");
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler);
    }


    @Test
    public void test_getPopupExitReason() throws Exception {
        Field field_sExitInfoValue = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sExitInfoValue");
        field_sExitInfoValue.setAccessible(true);
        field_sExitInfoValue.set(mProjectionSecondaryPopupHandler, 1);

        int result = ProjectionSecondaryPopupHandler.getPopupExitReason();
        Assert.assertEquals(1, result);

    }

    @Test
    public void test_getPopupDisplayStatus() throws Exception {
        Field field_sDisplayStatusValue = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sDisplayStatusValue");
        field_sDisplayStatusValue.setAccessible(true);
        field_sDisplayStatusValue.set(mProjectionSecondaryPopupHandler, 1);

        int result = ProjectionSecondaryPopupHandler.getPopupDisplayStatus();
        Assert.assertEquals(1, result);

    }


    @Test
    public void test_cancelPopupIfAlreadyShowing_if() throws Exception{

        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();

        sReceiptInstanceMap.put(123, mock(NoProjectionDevicePopupHandler.class));

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);
        ProjectionSecondaryPopupHandler.cancelPopupIfAlreadyShowing();

    }

    @Test
    public void test_cancelPopupIfAlreadyShowing_else() throws Exception{
        Field field_sPopupInstance = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field_sPopupInstance.setAccessible(true);
        field_sPopupInstance.set(mProjectionSecondaryPopupHandler, null);
        ProjectionSecondaryPopupHandler.cancelPopupIfAlreadyShowing();

    }

    @Test
    public void test_setRemoteImageBackground_if_if_if() throws Exception{
        Bundle bundle = mock(Bundle.class);
        Resources resources = mock(Resources.class);
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(DeviceConstants.PROFILE_ANDROID_AUTO);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Popup.ANDROID_AUTO_56,
                PhoneUtilities.DEFAULT_DRAWABLE, PhoneUtilities.STRING_HMI_COMMON_RESOURCE)).thenReturn(1);
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler,mock(RemoteViews.class), bundle);
    }

    @Test
    public void test_setRemoteImageBackground_if_if_elseIf() throws Exception{
        Bundle bundle = mock(Bundle.class);
        Resources resources = mock(Resources.class);
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(DeviceConstants.PROFILE_ANDROID_AUTO);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Popup.ANDROID_AUTO_56,
                PhoneUtilities.DEFAULT_DRAWABLE, PhoneUtilities.STRING_HMI_COMMON_RESOURCE)).thenReturn(1);
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler,mock(RemoteViews.class), bundle);
    }

    @Test
    public void test_setRemoteImageBackground_if_if_else() throws Exception{
        Bundle bundle = mock(Bundle.class);
        Resources resources = mock(Resources.class);
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(DeviceConstants.PROFILE_ANDROID_AUTO);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.NINE_INCH);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Popup.ANDROID_AUTO_56,
                PhoneUtilities.DEFAULT_DRAWABLE, PhoneUtilities.STRING_HMI_COMMON_RESOURCE)).thenReturn(1);
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler,mock(RemoteViews.class), bundle);
    }

    @Test
    public void test_setRemoteImageBackground_if_elseIf_if() throws Exception{
        Bundle bundle = mock(Bundle.class);
        Resources resources = mock(Resources.class);
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(DeviceConstants.PROFILE_CAR_PLAY);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Popup.ANDROID_AUTO_56,
                PhoneUtilities.DEFAULT_DRAWABLE, PhoneUtilities.STRING_HMI_COMMON_RESOURCE)).thenReturn(1);
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler,mock(RemoteViews.class), bundle);
    }

    @Test
    public void test_setRemoteImageBackground_if_elseIf_elseIf() throws Exception{
        Bundle bundle = mock(Bundle.class);
        Resources resources = mock(Resources.class);
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(DeviceConstants.PROFILE_CAR_PLAY);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Popup.ANDROID_AUTO_56,
                PhoneUtilities.DEFAULT_DRAWABLE, PhoneUtilities.STRING_HMI_COMMON_RESOURCE)).thenReturn(1);
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler,mock(RemoteViews.class), bundle);
    }

    @Test
    public void test_setRemoteImageBackground_if_elseIf_else() throws Exception{
        Bundle bundle = mock(Bundle.class);
        Resources resources = mock(Resources.class);
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(DeviceConstants.PROFILE_CAR_PLAY);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.NINE_INCH);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Popup.ANDROID_AUTO_56,
                PhoneUtilities.DEFAULT_DRAWABLE, PhoneUtilities.STRING_HMI_COMMON_RESOURCE)).thenReturn(1);
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler,mock(RemoteViews.class), bundle);
    }

    @Test
    public void test_setRemoteImageBackground_else() throws Exception{
        Bundle bundle = mock(Bundle.class);
        Field field_mContext = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionSecondaryPopupHandler, null);
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler,mock(RemoteViews.class), bundle);
    }


    @Test
    public void test_onStateChanged_ifIf() throws NoSuchFieldException, IllegalAccessException {
        when(PhoneMenuBarSupport.getInstance(mContext)).thenReturn(phoneMenuBarSupport);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSecondaryPopupHandler, mPopupServicePresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "test");
        mProjectionSecondaryPopupHandler.onStateChanged(2, 3, 123);
    }

    @Test
    public void test_onStateChanged_ifIf_if() throws NoSuchFieldException, IllegalAccessException {
        when(PhoneMenuBarSupport.getInstance(mContext)).thenReturn(phoneMenuBarSupport);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSecondaryPopupHandler, mPopupServicePresenter);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "test");
        mProjectionSecondaryPopupHandler.onStateChanged(0, 3, 123);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception {
        when(PhoneMenuBarSupport.getInstance(mContext)).thenReturn(phoneMenuBarSupport);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSecondaryPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");

        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        when(PopupServicePresenter.getInstance(mock(Context.class))).thenReturn(mPopupPresenter);
        when(mPopupPresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);


        mProjectionSecondaryPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSecondaryPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mProjectionSecondaryPopupHandler.onStateChanged(4, 1, 123);
    }


    @Test
    public void test_onReceive_inner_case1() throws Exception {
        Intent intent = mock(Intent.class);

        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.device_manager");
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);
        HashMap<Integer, ProjectionSecondaryPopupHandler> sReceiptInstanceMap = new HashMap<>();

        sReceiptInstanceMap.put(123, mock(ProjectionSecondaryPopupHandler.class));

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);


        ProjectionSecondaryPopupHandler.ProjectionSecondaryPopupReceiver projectionSecondaryPopupReceiver = new ProjectionSecondaryPopupHandler.ProjectionSecondaryPopupReceiver();
        projectionSecondaryPopupReceiver.onReceive(mock(Context.class), intent);

    }

    @Test
    public void test_onReceive_inner_case2() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.launch_projection");
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);
        HashMap<Integer, ProjectionSecondaryPopupHandler> sReceiptInstanceMap = new HashMap<>();

        sReceiptInstanceMap.put(123, mProjectionSecondaryPopupHandler);

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);

        ProjectionSecondaryPopupHandler.ProjectionSecondaryPopupReceiver projectionSecondaryPopupReceiver = new ProjectionSecondaryPopupHandler.ProjectionSecondaryPopupReceiver();
        projectionSecondaryPopupReceiver.onReceive(mock(Context.class), intent);

    }

    @Test
    public void test_onReceive_inner_caseDefault() throws Exception {
        Intent intent = mock(Intent.class);

        when(intent.getAction()).thenReturn("default");
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);
        HashMap<Integer, ProjectionSecondaryPopupHandler> sReceiptInstanceMap = new HashMap<>();

        sReceiptInstanceMap.put(123, mock(ProjectionSecondaryPopupHandler.class));

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);


        ProjectionSecondaryPopupHandler.ProjectionSecondaryPopupReceiver projectionSecondaryPopupReceiver = new ProjectionSecondaryPopupHandler.ProjectionSecondaryPopupReceiver();
        projectionSecondaryPopupReceiver.onReceive(mock(Context.class), intent);

    }




    @Test
    public void test_onReceive_inner_else() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("dsfs");
        HashMap<Integer, ProjectionSecondaryPopupHandler> sReceiptInstanceMap = new HashMap<>();

//        sReceiptInstanceMap.put(123, mock(ProjectionSecondaryPopupHandler.class));

        Field field_sReceiptInstanceMap = mProjectionSecondaryPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionSecondaryPopupHandler, sReceiptInstanceMap);

        ProjectionSecondaryPopupHandler.ProjectionSecondaryPopupReceiver projectionSecondaryPopupReceiver = new ProjectionSecondaryPopupHandler.ProjectionSecondaryPopupReceiver();
        projectionSecondaryPopupReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void test_getReceiptInstanceMap() throws Exception {
        ProjectionSecondaryPopupHandler.getReceiptInstanceMap();
    }

    @Test
    public void test_setPopupPosition() throws Exception {
        Method method = mProjectionSecondaryPopupHandler.getClass().getDeclaredMethod("setPopupPosition", int.class, int.class);
        method.setAccessible(true);
        method.invoke(mProjectionSecondaryPopupHandler, 1, 1);
    }




}
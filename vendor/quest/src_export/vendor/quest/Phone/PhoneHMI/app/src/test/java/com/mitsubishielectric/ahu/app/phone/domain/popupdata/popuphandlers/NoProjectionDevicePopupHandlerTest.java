/**
 * @file NoProjectionDevicePopupHandlerTest.java
 * @brief Test class for NoProjectionDevicePopupHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.BidiFormatter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.R;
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

import org.apache.tools.ant.taskdefs.EchoXML;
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
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PhoneBaseModel.class, PopupServiceModel.class, DeviceDetailsPresenter.class, ProjectionDetailsPresenter.class, DriverDistractionPresenter.class,
        PhoneFragmentPresenter.class, DeviceSettingsModel.class, PhoneBookModel.class, DeviceSettingsPresenter.class, DeviceDetailsModel.class, RecentsModel.class,
        PhoneUtilities.class, PopupManager.class, IPopupServicePresenter.class,PhoneBookDownloadCompleteHandler.PhoneBookDownloadCompletePopupReceiver.class, ScreenResolution.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class, DriverDistractionLockPopupHandler.class})
public class NoProjectionDevicePopupHandlerTest extends TestCase {



    @Mock
    NoProjectionDevicePopupHandler mNoProjectionDevicePopupHandler;
    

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
    private Intent mIntent;
    private DeviceData mDeviceData;

    private String launchAction = "launchAction";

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


        MockitoAnnotations.openMocks(this);
        mNoProjectionDevicePopupHandler = new NoProjectionDevicePopupHandler(mContext, launchAction);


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
    public void test_isShowing_if() throws Exception{
        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();

        sReceiptInstanceMap.put(123, mock(NoProjectionDevicePopupHandler.class));

        Field field_sReceiptInstanceMap = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mNoProjectionDevicePopupHandler,sReceiptInstanceMap);

        NoProjectionDevicePopupHandler.isShowing();
    }


    @Test
    public void test_isShowing_else() throws Exception{
        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();

        Field field_sReceiptInstanceMap = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mNoProjectionDevicePopupHandler,sReceiptInstanceMap);
        NoProjectionDevicePopupHandler.isShowing();
    }

    @Test
    public void test_isShowing_ifIf() throws Exception{
        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();

        sReceiptInstanceMap.put(-1, mock(NoProjectionDevicePopupHandler.class));

        Field field_sReceiptInstanceMap = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mNoProjectionDevicePopupHandler,sReceiptInstanceMap);

        NoProjectionDevicePopupHandler.isShowing();
    }


    //TODO : ERROR IN STRING.FORMAT
    @Test
    public void test_showPopup_ifIfElse() throws Exception {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));

        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123,mock(NoProjectionDevicePopupHandler.class));

        Field field_sReceiptInstanceMap = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mNoProjectionDevicePopupHandler, sReceiptInstanceMap);

        Field field_mContext = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mNoProjectionDevicePopupHandler,mContext);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mNoProjectionDevicePopupHandler, mPopupServicePresenter);

        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mNoProjectionDevicePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_ifIfIf() throws Exception {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));

        HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123,mock(NoProjectionDevicePopupHandler.class));

        Field field_sReceiptInstanceMap = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mNoProjectionDevicePopupHandler, sReceiptInstanceMap);

        Field field_mContext = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mNoProjectionDevicePopupHandler,mContext);

        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mNoProjectionDevicePopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        Field field = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mNoProjectionDevicePopupHandler, null);
        mNoProjectionDevicePopupHandler.showPopup(mock(Bundle.class));
    }

    @Test
    public void test_setRemoteViewText_ifIf() throws Exception {

        Field field_mContext = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mNoProjectionDevicePopupHandler,mContext);

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");

        Field field_sLaunchAction = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sLaunchAction");
        field_sLaunchAction.setAccessible(true);
        field_sLaunchAction.set(mNoProjectionDevicePopupHandler,PhoneHmiConstants.ProjectionLaunchAction.AA_SHORTCUT);

        Method method = mNoProjectionDevicePopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mNoProjectionDevicePopupHandler, mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteViewText_if_elseIf() throws Exception {

        Field field_mContext = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mNoProjectionDevicePopupHandler,mContext);

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");

        Field field_sLaunchAction = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sLaunchAction");
        field_sLaunchAction.setAccessible(true);
        field_sLaunchAction.set(mNoProjectionDevicePopupHandler,PhoneHmiConstants.ProjectionLaunchAction.CP_SHORTCUT);

        Method method = mNoProjectionDevicePopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mNoProjectionDevicePopupHandler, mock(RemoteViews.class));
    }


    @Test
    public void test_setRemoteViewText_else() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mNoProjectionDevicePopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mNoProjectionDevicePopupHandler, (Object) null);
    }


    @Test
    public void test_setRemoteViewButton_if_If() throws Exception {

        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        Field field_mContext = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mNoProjectionDevicePopupHandler,mContext);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Method method = mNoProjectionDevicePopupHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mNoProjectionDevicePopupHandler, "test", 1, "test", mock(RemoteViews.class));
    }



    @Test
    public void test_onPopupShowComplete() {
        mNoProjectionDevicePopupHandler.onPopupShowComplete(1);
    }


    @Test
    public void test_onListViewGetView() {
        mNoProjectionDevicePopupHandler.onListViewGetView(1, 10, 123);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mNoProjectionDevicePopupHandler.onSeekBarProgressChanged(1, 10, 123);
    }

    @Test
    public void test_onStateChanged_firstIf() throws NoSuchFieldException, IllegalAccessException {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mNoProjectionDevicePopupHandler, mPopupServicePresenter);


        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "test");
        Field field = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        field.setAccessible(true);
        field.set(mNoProjectionDevicePopupHandler, sReceiptCancelMap);
        mNoProjectionDevicePopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception {

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mNoProjectionDevicePopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");

        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        when(PopupServicePresenter.getInstance(mock(Context.class))).thenReturn(mPopupPresenter);
        when(mPopupPresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);


        mNoProjectionDevicePopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mNoProjectionDevicePopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mNoProjectionDevicePopupHandler.onStateChanged(4, 1, 123);
    }

    @Test
    public void test_onStateChanged_lastIf() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mNoProjectionDevicePopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mNoProjectionDevicePopupHandler.onStateChanged(1, 1, 123);
    }


    @Test
    public void test_onReceive_inner_case1() throws Exception {

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.close");
        PhoneBookDownloadPopupHandler.PhoneBookDownloadPopupReceiver phoneBookDownloadPopupReceiver = new PhoneBookDownloadPopupHandler.PhoneBookDownloadPopupReceiver();

        NoProjectionDevicePopupHandler.NoProjectionDevicePopupReceiver  noProjectionDevicePopupReceiver = new NoProjectionDevicePopupHandler.NoProjectionDevicePopupReceiver();
        noProjectionDevicePopupReceiver.onReceive(mock(Context.class), intent);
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
        NoProjectionDevicePopupHandler.NoProjectionDevicePopupReceiver  noProjectionDevicePopupReceiver = new NoProjectionDevicePopupHandler.NoProjectionDevicePopupReceiver();
        noProjectionDevicePopupReceiver.onReceive(mContext, intent);
    }


    @Test
    public void test_onReceive_inner_else() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        NoProjectionDevicePopupHandler.NoProjectionDevicePopupReceiver  noProjectionDevicePopupReceiver = new NoProjectionDevicePopupHandler.NoProjectionDevicePopupReceiver();
        noProjectionDevicePopupReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void test_dismissPopup() throws Exception{

        Field field_sPopupInstance = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sPopupInstance");
        field_sPopupInstance.setAccessible(true);
        field_sPopupInstance.set(mNoProjectionDevicePopupHandler,null);


        Method method = mNoProjectionDevicePopupHandler.getClass().getDeclaredMethod("dismissPopup", int.class);
        method.setAccessible(true);
        method.invoke(mNoProjectionDevicePopupHandler, 1);
    }

    @Test
    public void test_launchActivity_if() throws Exception{
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getLaunchIntentForPackage(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION)).thenReturn(mock(Intent.class));
        mNoProjectionDevicePopupHandler.launchActivity(mContext, "test",mock(Bundle.class));
    }

    @Test
    public void test_launchActivity_else() throws Exception{
        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getLaunchIntentForPackage(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION)).thenReturn(null);
        mNoProjectionDevicePopupHandler.launchActivity(mContext, "test",mock(Bundle.class));
    }


    @Test
    public void test_createExplicitFromImplicitIntent() throws Exception{
        List<ResolveInfo> resolveInfoList = new ArrayList<>();

        ResolveInfo resolveInfo = new ResolveInfo();
        ActivityInfo activityInfo = mock(ActivityInfo.class);
        ApplicationInfo applicationInfo = mock(ApplicationInfo.class);

        resolveInfo.activityInfo = activityInfo;
        activityInfo.applicationInfo = applicationInfo;
        applicationInfo.packageName = "test";
        activityInfo.name = "test";
        resolveInfoList.add(resolveInfo);

        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.queryBroadcastReceivers(mIntent, PhoneHmiConstants.DEFAULT_INDEX_ZERO)).thenReturn(resolveInfoList);

        mNoProjectionDevicePopupHandler.createExplicitFromImplicitIntent(mContext, mIntent,mock(Bundle.class));
    }

    @Test
    public void test_getReceiptInstanceMap() throws Exception{
        NoProjectionDevicePopupHandler.getReceiptInstanceMap();
    }

    @Test
    public void test_invokePhone_if() throws Exception{

        Field field_sLaunchAction = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sLaunchAction");
        field_sLaunchAction.setAccessible(true);
        field_sLaunchAction.set(mNoProjectionDevicePopupHandler,PhoneHmiConstants.ProjectionLaunchAction.AA_SHORTCUT);

        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getLaunchIntentForPackage(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION)).thenReturn(mock(Intent.class));

        Method method = mNoProjectionDevicePopupHandler.getClass().getDeclaredMethod("invokePhone", Context.class);
        method.setAccessible(true);
        method.invoke(mNoProjectionDevicePopupHandler,mContext);
    }

    @Test
    public void test_invokePhone_elseIf() throws Exception{

        Field field_sLaunchAction = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sLaunchAction");
        field_sLaunchAction.setAccessible(true);
        field_sLaunchAction.set(mNoProjectionDevicePopupHandler,PhoneHmiConstants.ProjectionLaunchAction.CP_SHORTCUT);

        PackageManager packageManager = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getLaunchIntentForPackage(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION)).thenReturn(mock(Intent.class));

        Method method = mNoProjectionDevicePopupHandler.getClass().getDeclaredMethod("invokePhone", Context.class);
        method.setAccessible(true);
        method.invoke(mNoProjectionDevicePopupHandler,mContext);
    }


@Test
    public void test_getBundle() throws Exception{
        Bundle bundle = mock(Bundle.class);
        Field field_mBundle = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("mBundle");
        field_mBundle.setAccessible(true);
        field_mBundle.set(mNoProjectionDevicePopupHandler,bundle);

        Bundle result_bundle = mNoProjectionDevicePopupHandler.getBundle();
        Assert.assertEquals(bundle,result_bundle);
}




}
/**
 * @file PhoneBookDownloadPopupHandlerTest.java
 * @brief Test class for PhoneBookDownloadPopupHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.BidiFormatter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.R;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
        PhoneUtilities.class, PopupManager.class, IPopupServicePresenter.class, PhoneBookDownloadCompleteHandler.PhoneBookDownloadCompletePopupReceiver.class, ScreenResolution.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class, DriverDistractionLockPopupHandler.class})
public class PhoneBookDownloadPopupHandlerTest {

    PhoneBookDownloadPopupHandler mPhoneBookDownloadPopupHandler;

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
        mPhoneBookDownloadPopupHandler = new PhoneBookDownloadPopupHandler(mContext);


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

        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookDownloadPopupHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPhoneBookDownloadPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_ifElse() throws Exception {

        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookDownloadPopupHandler, null);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPhoneBookDownloadPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, null);
        mPhoneBookDownloadPopupHandler.showPopup(mock(Bundle.class));
    }

    @Test
    public void test_setRemoteViewText_ifIf() throws Exception {
        Whitebox.setInternalState(mPhoneBookDownloadPopupHandler, "mPopupType", DeviceConstants.PopupType.DOWNLOADING_PHONEBOOK);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        Method method = mPhoneBookDownloadPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookDownloadPopupHandler, mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteViewText_if() throws Exception {
        Whitebox.setInternalState(mPhoneBookDownloadPopupHandler, "mPopupType", DeviceConstants.PopupType.UPDATING_PHONEBOOK);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        Method method = mPhoneBookDownloadPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookDownloadPopupHandler, mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteViewText_else() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mPhoneBookDownloadPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookDownloadPopupHandler, (Object) null);
    }


    @Test
    public void test_setRemoteImageBackground_if() throws Exception {
        Method method = mPhoneBookDownloadPopupHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookDownloadPopupHandler, mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteImageBackground_else() throws Exception {
        Method method = mPhoneBookDownloadPopupHandler.getClass().getDeclaredMethod("setRemoteImageBackground", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookDownloadPopupHandler, (Object) null);
    }

    @Test
    public void test_setRemoteViewButton_if_If() throws Exception {
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Method method = mPhoneBookDownloadPopupHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookDownloadPopupHandler, "test", 1, "test", mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteViewButton_ifElse() throws Exception {
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Method method = mPhoneBookDownloadPopupHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookDownloadPopupHandler, "test", 1, "test", null);
    }

    @Test
    public void test_setRemoteViewButton_else() throws Exception {
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, null);
        Method method = mPhoneBookDownloadPopupHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookDownloadPopupHandler, "test", 1, "test", null);
    }

    @Test
    public void test_onPopupShowComplete() {
        mPhoneBookDownloadPopupHandler.onPopupShowComplete(1);
    }


    @Test
    public void test_onListViewGetView() {
        mPhoneBookDownloadPopupHandler.onListViewGetView(1, 10, 123);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mPhoneBookDownloadPopupHandler.onSeekBarProgressChanged(1, 10, 123);
    }

    @Test
    public void test_onStateChanged_firstIf() throws NoSuchFieldException, IllegalAccessException {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookDownloadPopupHandler, mPopupServicePresenter);


        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "test");
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, sReceiptCancelMap);
        mPhoneBookDownloadPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception {

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookDownloadPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");

        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        when(PopupServicePresenter.getInstance(mock(Context.class))).thenReturn(mPopupPresenter);
        when(mPopupPresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);


        mPhoneBookDownloadPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookDownloadPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mPhoneBookDownloadPopupHandler.onStateChanged(4, 1, 123);
    }

    @Test
    public void test_onStateChanged_lastIf() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookDownloadPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mPhoneBookDownloadPopupHandler.onStateChanged(1, 1, 123);
    }


    @Test
    public void test_onReceive_inner_ifIf() throws Exception {

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.close");
        PhoneBookDownloadPopupHandler.PhoneBookDownloadPopupReceiver phoneBookDownloadPopupReceiver = new PhoneBookDownloadPopupHandler.PhoneBookDownloadPopupReceiver();
        phoneBookDownloadPopupReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifElse() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.cancel");
        PhoneBookDownloadPopupHandler.PhoneBookDownloadPopupReceiver phoneBookDownloadPopupReceiver = new PhoneBookDownloadPopupHandler.PhoneBookDownloadPopupReceiver();
        phoneBookDownloadPopupReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void test_onReceive_inner_else() throws Exception {
        PhoneBookDownloadPopupHandler.PhoneBookDownloadPopupReceiver phoneBookDownloadPopupReceiver = new PhoneBookDownloadPopupHandler.PhoneBookDownloadPopupReceiver();
        phoneBookDownloadPopupReceiver.onReceive(mock(Context.class), null);
    }

    @Test
    public void test_dismissPopup_ifIfIf() throws Exception {
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, PhoneHmiConstants.INITIAL_VALUE);
        Method method = mPhoneBookDownloadPopupHandler.getClass().getDeclaredMethod("dismissPopup");
        method.setAccessible(true);
        method.invoke(mPhoneBookDownloadPopupHandler);
    }

    @Test
    public void test_dismissPopup_ifElse() throws Exception {
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, PhoneHmiConstants.INITIAL_VALUE);


        Field field1 = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field1.setAccessible(true);
        field1.set(mPhoneBookDownloadPopupHandler, null);


        Method method = mPhoneBookDownloadPopupHandler.getClass().getDeclaredMethod("dismissPopup");
        method.setAccessible(true);
        method.invoke(mPhoneBookDownloadPopupHandler);
    }

    @Test
    public void test_setDisplayPosition_ifIf() throws Exception {
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("mScreenResolution");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.SEVEN_INCH);
        mPhoneBookDownloadPopupHandler.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_if_elseIf() throws Exception {
        Resources resources = mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getInteger(R.integer.popup_xpos)).thenReturn(1);
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("mScreenResolution");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        mPhoneBookDownloadPopupHandler.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_if_else() throws Exception {
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("mScreenResolution");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(CommonControlConstants.ScreenSize.NINE_INCH);
        mPhoneBookDownloadPopupHandler.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_else() throws Exception {
        Field field = mPhoneBookDownloadPopupHandler.getClass().getDeclaredField("mScreenResolution");
        field.setAccessible(true);
        field.set(mPhoneBookDownloadPopupHandler, null);
        mPhoneBookDownloadPopupHandler.setDisplayPosition();
    }


}
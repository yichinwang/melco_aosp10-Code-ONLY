/**
 * @file      PhoneBookMaxLimitPopupHandlerTest.java
 * @brief     Test class for PhoneBookMaxLimitPopupHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Subin Suresh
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
public class PhoneBookMaxLimitPopupHandlerTest {

    PhoneBookMaxLimitPopupHandler mPhoneBookMaxLimitPopupHandler;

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
        mPhoneBookMaxLimitPopupHandler = new PhoneBookMaxLimitPopupHandler(mContext);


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

        Field field = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredField("mScreenSize");
        field.setAccessible(true);
        field.set(mPhoneBookMaxLimitPopupHandler, CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        Field field1 = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field1.setAccessible(true);
        field1.set(mPhoneBookMaxLimitPopupHandler, mPopupManager);


        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookMaxLimitPopupHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPhoneBookMaxLimitPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_ifElse() throws Exception {

        Field field = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field.setAccessible(true);
        field.set(mPhoneBookMaxLimitPopupHandler, mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookMaxLimitPopupHandler, null);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mPhoneBookMaxLimitPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        Field field = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mPhoneBookMaxLimitPopupHandler, null);
        mPhoneBookMaxLimitPopupHandler.showPopup(mock(Bundle.class));
    }

    @Test
    public void test_setRemoteViewButton_if_If() throws Exception {
        Field field = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field.setAccessible(true);
        field.set(mPhoneBookMaxLimitPopupHandler, mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Method method = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookMaxLimitPopupHandler, "test", 1, "test", mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteViewButton_ifElse() throws Exception {
        Field field = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredField("sPopupInstance");
        field.setAccessible(true);
        field.set(mPhoneBookMaxLimitPopupHandler, mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Method method = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookMaxLimitPopupHandler, "test", 1, "test", null);
    }

    @Test
    public void test_onPopupShowComplete() {
        mPhoneBookMaxLimitPopupHandler.onPopupShowComplete(1);
    }


    @Test
    public void test_onListViewGetView() {
        mPhoneBookMaxLimitPopupHandler.onListViewGetView(1, 10, 123);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mPhoneBookMaxLimitPopupHandler.onSeekBarProgressChanged(1, 10, 123);
    }

    @Test
    public void test_onStateChanged_firstIf() throws NoSuchFieldException, IllegalAccessException {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookMaxLimitPopupHandler, mPopupServicePresenter);


        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "test");
        Field field = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        field.setAccessible(true);
        field.set(mPhoneBookMaxLimitPopupHandler, sReceiptCancelMap);
        mPhoneBookMaxLimitPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception {

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookMaxLimitPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");

        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        when(PopupServicePresenter.getInstance(mock(Context.class))).thenReturn(mPopupPresenter);
        when(mPopupPresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);


        mPhoneBookMaxLimitPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookMaxLimitPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mPhoneBookMaxLimitPopupHandler.onStateChanged(4, 1, 123);
    }

    @Test
    public void test_onStateChanged_lastIf() throws Exception {
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mPhoneBookMaxLimitPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "123");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123, 123);
        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(popupList);
        mPhoneBookMaxLimitPopupHandler.onStateChanged(1, 1, 123);
    }

    @Test
    public void test_onReceive_inner_ifIf_handlePopupCancel_if() throws Exception {
        Field field = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        field.setAccessible(true);
        field.set(mPhoneBookMaxLimitPopupHandler, PhoneHmiConstants.INVALID_VALUE);
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.close");
        PhoneBookMaxLimitPopupHandler.PhoneBookMaxLimitPopupReceiver phoneBookMaxLimitPopupReceiver = new PhoneBookMaxLimitPopupHandler.PhoneBookMaxLimitPopupReceiver();
        phoneBookMaxLimitPopupReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifIf_handlePopupCancel_else() throws Exception {
        Field field = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        field.setAccessible(true);
        field.set(mPhoneBookMaxLimitPopupHandler, PhoneHmiConstants.INITIAL_VALUE);

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.close");
        PhoneBookMaxLimitPopupHandler.PhoneBookMaxLimitPopupReceiver phoneBookMaxLimitPopupReceiver = new PhoneBookMaxLimitPopupHandler.PhoneBookMaxLimitPopupReceiver();
        phoneBookMaxLimitPopupReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void test_onReceive_inner_ifElse() throws Exception {

        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.cancel");
        PhoneBookMaxLimitPopupHandler.PhoneBookMaxLimitPopupReceiver phoneBookMaxLimitPopupReceiver = new PhoneBookMaxLimitPopupHandler.PhoneBookMaxLimitPopupReceiver();
        phoneBookMaxLimitPopupReceiver.onReceive(mock(Context.class), intent);
    }


    @Test
    public void test_onReceive_inner_else() throws Exception {
        PhoneBookMaxLimitPopupHandler.PhoneBookMaxLimitPopupReceiver phoneBookMaxLimitPopupReceiver = new PhoneBookMaxLimitPopupHandler.PhoneBookMaxLimitPopupReceiver();
        phoneBookMaxLimitPopupReceiver.onReceive(mock(Context.class), null);
    }

    @Test
    public void test_setDisplayPosition() throws Exception{
        Method method = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredMethod("setDisplayPosition");
        method.setAccessible(true);
        method.invoke(mPhoneBookMaxLimitPopupHandler);
    }

    @Test
    public void test_setRemoteViewText() throws Exception{
        Method method = mPhoneBookMaxLimitPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mPhoneBookMaxLimitPopupHandler, (Object) null);
    }
}
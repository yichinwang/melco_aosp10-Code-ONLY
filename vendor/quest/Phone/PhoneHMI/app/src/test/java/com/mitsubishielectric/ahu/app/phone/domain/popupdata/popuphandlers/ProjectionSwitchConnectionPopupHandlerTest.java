/**
 * @file ProjectionSwitchConnectionPopupHandlerTest.java
 * @brief Test class for ProjectionSwitchConnectionPopupHandler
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
        PhoneUtilities.class, PopupManager.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class, DriverDistractionLockPopupHandler.class})
public class ProjectionSwitchConnectionPopupHandlerTest {


    ProjectionSwitchConnectionPopupHandler mProjectionSwitchConnectionPopupHandler;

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
    ProjectionSwitchConnectionPopupHandler.ProjectionSwitchInterface projectionSwitchInterface;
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

        PowerMockito.mockStatic(DriverDistractionLockPopupHandler.class);

        MockitoAnnotations.openMocks(this);
        mProjectionSwitchConnectionPopupHandler = new ProjectionSwitchConnectionPopupHandler(mContext, projectionSwitchInterface);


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

        ConcurrentHashMap<Integer, ProjectionSwitchConnectionPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(1, mock(ProjectionSwitchConnectionPopupHandler.class));

        Field field = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mProjectionSwitchConnectionPopupHandler, sReceiptInstanceMap);

        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSwitchConnectionPopupHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mProjectionSwitchConnectionPopupHandler.showPopup(bundle);
    }


    @Test
    public void test_showPopup_else() throws Exception {

        Field field = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mProjectionSwitchConnectionPopupHandler, null);

        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionSwitchConnectionPopupHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mProjectionSwitchConnectionPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_setOkEventStatus() {
        mProjectionSwitchConnectionPopupHandler.setOkEventStatus(1);
    }

    @Test
    public void test_setRemoteViewText() throws Exception {
        Method method = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class, Bundle.class);
        method.setAccessible(true);
        method.invoke(mProjectionSwitchConnectionPopupHandler, mock(RemoteViews.class), mock(Bundle.class));
    }

    @Test
    public void test_setRemoteViewButton() throws Exception {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Method method = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mProjectionSwitchConnectionPopupHandler, "string", 1, "String", mock(RemoteViews.class));
    }


    @Test
    public void test_onPopupShowComplete() {
        mProjectionSwitchConnectionPopupHandler.onPopupShowComplete(1);
    }

    @Test
    public void test_setReceiptNumber() {
        mProjectionSwitchConnectionPopupHandler.setReceiptNumber(1, mProjectionSwitchConnectionPopupHandler);
    }

    @Test
    public void test_onListViewGetView() {
        mProjectionSwitchConnectionPopupHandler.onListViewGetView(1, 10, 123);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mProjectionSwitchConnectionPopupHandler.onSeekBarProgressChanged(1, 10, 123);
    }

    @Test
    public void test_onStateChanged_firstIf() {
        mProjectionSwitchConnectionPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_secondIf() throws Exception {
        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "test");
        Field field = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        field.setAccessible(true);
        field.set(mProjectionSwitchConnectionPopupHandler, sReceiptCancelMap);
        mProjectionSwitchConnectionPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_getBundle() throws Exception {

        Bundle bundle = mock(Bundle.class);
        Field field_bundle = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredField("mBundle");
        field_bundle.setAccessible(true);
        field_bundle.set(mProjectionSwitchConnectionPopupHandler, bundle);

        Bundle result_bundle = mProjectionSwitchConnectionPopupHandler.getBundle();
        Assert.assertEquals(bundle, result_bundle);
    }

    @Test
    public void test_onDdStateChanged() {
        mProjectionSwitchConnectionPopupHandler.onDdStateChanged(2, 1);
    }


    @Test
    public void test_cancelPopup_if() throws Exception {
        Whitebox.invokeMethod(mProjectionSwitchConnectionPopupHandler, "cancelPopup", 1);
    }


    @Test
    public void test_onReceive_inner_ifCase1() throws Exception {
        ConcurrentHashMap<Integer, ProjectionSwitchConnectionPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(0, mock(ProjectionSwitchConnectionPopupHandler.class));

        Field field = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mProjectionSwitchConnectionPopupHandler, sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.cancel");
        ProjectionSwitchConnectionPopupHandler.ProjectionSwitchConnectionPopupReceiver projectionSwitchConnectionPopupReceiver = new ProjectionSwitchConnectionPopupHandler.ProjectionSwitchConnectionPopupReceiver();
        projectionSwitchConnectionPopupReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifCase2() throws Exception {
        ConcurrentHashMap<Integer, ProjectionSwitchConnectionPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(0, mock(ProjectionSwitchConnectionPopupHandler.class));

        Field field = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mProjectionSwitchConnectionPopupHandler, sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.ok");
        ProjectionSwitchConnectionPopupHandler.ProjectionSwitchConnectionPopupReceiver projectionSwitchConnectionPopupReceiver = new ProjectionSwitchConnectionPopupHandler.ProjectionSwitchConnectionPopupReceiver();
        projectionSwitchConnectionPopupReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifCaseDefault() throws Exception {
        ConcurrentHashMap<Integer, ProjectionSwitchConnectionPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();
        sReceiptInstanceMap.put(0, mock(ProjectionSwitchConnectionPopupHandler.class));

        Field field = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mProjectionSwitchConnectionPopupHandler, sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        ProjectionSwitchConnectionPopupHandler.ProjectionSwitchConnectionPopupReceiver projectionSwitchConnectionPopupReceiver = new ProjectionSwitchConnectionPopupHandler.ProjectionSwitchConnectionPopupReceiver();
        projectionSwitchConnectionPopupReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_else() throws Exception {
        ConcurrentHashMap<Integer, ProjectionSwitchConnectionPopupHandler> sReceiptInstanceMap =
                new ConcurrentHashMap<>();

        Field field = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mProjectionSwitchConnectionPopupHandler, sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        ProjectionSwitchConnectionPopupHandler.ProjectionSwitchConnectionPopupReceiver projectionSwitchConnectionPopupReceiver = new ProjectionSwitchConnectionPopupHandler.ProjectionSwitchConnectionPopupReceiver();
        projectionSwitchConnectionPopupReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_notifyClickOk_if() throws Exception {
        Method method = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredMethod("notifyClickOk");
        method.setAccessible(true);
        method.invoke(mProjectionSwitchConnectionPopupHandler);
    }

    @Test
    public void test_notifyClickOk_else() throws Exception {

        Field field = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredField("mProjectionSwitchInterface");
        field.setAccessible(true);
        field.set(mProjectionSwitchConnectionPopupHandler, null);

        Method method = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredMethod("notifyClickOk");
        method.setAccessible(true);
        method.invoke(mProjectionSwitchConnectionPopupHandler);
    }


    @Test
    public void test_notifyClickNo_if() throws Exception {
        Method method = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredMethod("notifyClickNo");
        method.setAccessible(true);
        method.invoke(mProjectionSwitchConnectionPopupHandler);
    }

    @Test
    public void test_notifyClickNo_else() throws Exception {

        Field field = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredField("mProjectionSwitchInterface");
        field.setAccessible(true);
        field.set(mProjectionSwitchConnectionPopupHandler, null);

        Method method = mProjectionSwitchConnectionPopupHandler.getClass().getDeclaredMethod("notifyClickNo");
        method.setAccessible(true);
        method.invoke(mProjectionSwitchConnectionPopupHandler);
    }

    @Test
    public void test_getReceiptInstanceMap() throws Exception{
        ProjectionSwitchConnectionPopupHandler.getReceiptInstanceMap();

    }

}
/**
 * @file      StartProjectionPopupHandlerTest.java
 * @brief     Test class for StartProjectionPopupHandler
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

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

public class StartProjectionPopupHandlerTest extends TestCase {

    StartProjectionPopupHandler mStartProjectionPopupHandler;

    @Mock
    Context mContext;

    @Mock
    PopupServiceModel popupServiceModel;

    @Mock
    PhoneFragmentPresenter phoneFragmentPresenter;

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
        mStartProjectionPopupHandler = new StartProjectionPopupHandler(mContext);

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
    public void test_GetReceiptInstanceMap() {


    }

    @Test
    public void test_GetBundle() {
        mStartProjectionPopupHandler.getBundle();
    }

    @Test
    public void test_SetReceiptNumber() {
        mStartProjectionPopupHandler.setReceiptNumber(4, mStartProjectionPopupHandler);
    }

    @Test
    public void test_ShowPopupifIF() throws Exception{
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mStartProjectionPopupHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mStartProjectionPopupHandler.showPopup(bundle);


    }
    @Test
    public void test_showPopup_ifElse() throws Exception {
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mStartProjectionPopupHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mStartProjectionPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        mStartProjectionPopupHandler = new StartProjectionPopupHandler(null);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mStartProjectionPopupHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mStartProjectionPopupHandler.showPopup(bundle);
    }




    @Test
    public void test_OnListViewGetView() {
        mStartProjectionPopupHandler.onListViewGetView(4,2,87);
    }

    @Test
    public void test_OnSeekBarProgressChanged() {
        mStartProjectionPopupHandler.onSeekBarProgressChanged(1,6,7);
    }


    @Test
    public void test_onStateChanged_firstIf() {
        mStartProjectionPopupHandler.onStateChanged(2, 1, 123);
    }




    @Test
    public void test_OnPopupShowComplete() {
        mStartProjectionPopupHandler.onPopupShowComplete(4);
    }

    @Test
    public void test_OnProjectionPopupOkEventTriggered() {
        mStartProjectionPopupHandler.onProjectionPopupOkEventTriggered(1);
    }

    @Test
    public void test_onReceive_inner_ifCase1() throws Exception{
        HashMap<Integer, StartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mock(StartProjectionPopupHandler.class));

        Field field = mStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mStartProjectionPopupHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.back");
        StartProjectionPopupHandler.StartPopupReceiver startPopupReceiver = new StartProjectionPopupHandler.StartPopupReceiver();
        startPopupReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifCase2() throws Exception{
        HashMap<Integer, StartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mock(StartProjectionPopupHandler.class));

        Field field = mStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mStartProjectionPopupHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.cancel");
        StartProjectionPopupHandler.StartPopupReceiver startPopupReceiver = new StartProjectionPopupHandler.StartPopupReceiver();
        startPopupReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_ifCaseDefault() throws Exception{
        HashMap<Integer, StartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mock(StartProjectionPopupHandler.class));

        Field field = mStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mStartProjectionPopupHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        StartProjectionPopupHandler.StartPopupReceiver startPopupReceiver = new StartProjectionPopupHandler.StartPopupReceiver();
        startPopupReceiver.onReceive(mock(Context.class), intent);
    }

    @Test
    public void test_onReceive_inner_else() throws Exception{
        HashMap<Integer, StartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(2,mock(StartProjectionPopupHandler.class));

        Field field = mStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mStartProjectionPopupHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        StartProjectionPopupHandler.StartPopupReceiver startPopupReceiver = new StartProjectionPopupHandler.StartPopupReceiver();
        startPopupReceiver.onReceive(mock(Context.class), intent);
    }
    @Test
    public void test_getReceiptInstanceMap() throws Exception{
        mStartProjectionPopupHandler.getReceiptInstanceMap();
    }

    @Test
    public void test_onReceive_inner_CaseOk() throws Exception{
        HashMap<Integer, StartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mStartProjectionPopupHandler);

        Field field = mStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mStartProjectionPopupHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.ok");
        StartProjectionPopupHandler.StartPopupReceiver startPopupReceiver = new StartProjectionPopupHandler.StartPopupReceiver();
        startPopupReceiver.onReceive(mock(Context.class), intent);
    }
    @Test
    public void test_onReceive_inner_CaseNotNow() throws Exception{
        HashMap<Integer, StartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mock(StartProjectionPopupHandler.class));

        Field field = mStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mStartProjectionPopupHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.notnow");
        StartProjectionPopupHandler.StartPopupReceiver startPopupReceiver = new StartProjectionPopupHandler.StartPopupReceiver();
        startPopupReceiver.onReceive(mock(Context.class), intent);
    }
    @Test
    public void test_setDisplayPosition() throws Exception{
        Method method = mStartProjectionPopupHandler.getClass().getDeclaredMethod("setDisplayPosition");
        method.setAccessible(true);
        method.invoke(mStartProjectionPopupHandler);
    }

    @Test
    public void test_handleSuccess() throws Exception{
        Method method = mStartProjectionPopupHandler.getClass().getDeclaredMethod("handleSuccess");
        method.setAccessible(true);
        method.invoke(mStartProjectionPopupHandler);
    }

    @Test
    public void test_handleSuccessElse() throws Exception{
        Field field = mStartProjectionPopupHandler.getClass().getDeclaredField("mDeviceDetailsPresenter");
        field.setAccessible(true);
        field.set(mStartProjectionPopupHandler, null);
        Method method = mStartProjectionPopupHandler.getClass().getDeclaredMethod("handleSuccess");
        method.setAccessible(true);
        method.invoke(mStartProjectionPopupHandler);
    }

    @Test
    public void test_setRemoteViewText() throws Exception {
        when(PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)).thenReturn(true);
        Method method = mStartProjectionPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mStartProjectionPopupHandler, mock(RemoteViews.class));
    }

    @Test
    public void test_handleClickYes() throws Exception{
        Whitebox.invokeMethod(mStartProjectionPopupHandler,"handleClickYes", 1);
    }

    @Test
    public void test_onProjectionPopupNoEventTriggered() {
        mStartProjectionPopupHandler.onProjectionPopupOkEventTriggered(2);
    }

    @Test
    public void test_startProjectionForUsbDevice() throws Exception{
//        Field field_sPopupInstance = mNoProjectionDevicePopupHandler.getClass().getDeclaredField("sPopupInstance");
//        field_sPopupInstance.setAccessible(true);
//        field_sPopupInstance.set(mNoProjectionDevicePopupHandler,null);
        Method method = mStartProjectionPopupHandler.getClass().getDeclaredMethod("startProjectionForUsbDevice", int.class);
        method.setAccessible(true);
        method.invoke(mStartProjectionPopupHandler, 1);
    }
    @Test
    public void test_checkActiveProjection() throws Exception{
        when((mProjectionDetailsPresenter.getActiveProjectionProfile())).thenReturn(6);
        Method method = mStartProjectionPopupHandler.getClass().getDeclaredMethod("checkActiveProjection", int.class);
        method.setAccessible(true);
        method.invoke(mStartProjectionPopupHandler, 1);
    }

}
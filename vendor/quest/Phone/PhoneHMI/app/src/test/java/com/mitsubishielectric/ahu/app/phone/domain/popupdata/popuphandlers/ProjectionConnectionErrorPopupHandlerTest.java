/**
 * @file      ProjectionConnectionErrorPopupHandlerTest.java
 * @brief     Test class for ProjectionConnectionErrorPopupHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Tineesha J
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Message;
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
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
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
        PhoneUtilities.class, PopupManager.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class,DriverDistractionLockPopupHandler.class})


public class ProjectionConnectionErrorPopupHandlerTest extends TestCase {

    @Mock
    ProjectionConnectionErrorPopupHandler mProjectionConnectionErrorPopupHandler;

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
        //super.setUp();
        mProjectionConnectionErrorPopupHandler = new ProjectionConnectionErrorPopupHandler(mContext);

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
    public void test_ShowPopup_ifIF() throws Exception{
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES)).thenReturn("test");
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH);
        when(mContext.getApplicationContext()).thenReturn(mock(Context.class));
        HashMap<Integer, ProjectionConnectionErrorPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123,mock(ProjectionConnectionErrorPopupHandler.class));
        Field field_sReceiptInstanceMap = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field_sReceiptInstanceMap.setAccessible(true);
        field_sReceiptInstanceMap.set(mProjectionConnectionErrorPopupHandler, sReceiptInstanceMap);
        Field field_mContext = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredField("mContext");
        field_mContext.setAccessible(true);
        field_mContext.set(mProjectionConnectionErrorPopupHandler,mContext);
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionConnectionErrorPopupHandler, mPopupServicePresenter);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        mProjectionConnectionErrorPopupHandler.showPopup(mock(Bundle.class));

    }

    @Test
    public void test_showPopup_else() throws Exception {
        mProjectionConnectionErrorPopupHandler = new ProjectionConnectionErrorPopupHandler(null);
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionConnectionErrorPopupHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mProjectionConnectionErrorPopupHandler.showPopup(bundle);
    }
    @Test
    public void test_ShowPopup_ifElse() throws Exception{
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionConnectionErrorPopupHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mProjectionConnectionErrorPopupHandler.showPopup(null);

    }
    @Test
    public void test_ShowPopup_SecondIf() throws Exception{
        Bundle bundle = mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionConnectionErrorPopupHandler, mPopupServicePresenter);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(4);

        mProjectionConnectionErrorPopupHandler.showPopup(bundle);

    }
    @Test
    public void test_getReceiptInstanceMap() throws Exception{
        mProjectionConnectionErrorPopupHandler.getReceiptInstanceMap();
    }




    @Test
    public void test_OnPopupShowComplete() {
        mProjectionConnectionErrorPopupHandler.onPopupShowComplete(2);
    }

    @Test
    public void test_SetReceiptNumber() {
        mProjectionConnectionErrorPopupHandler.setReceiptNumber(2 , mProjectionConnectionErrorPopupHandler);
    }

    @Test
    public void test_OnListViewGetView() {
        mProjectionConnectionErrorPopupHandler.onListViewGetView(1,5, 4);
    }

    @Test
    public void testOnSeekBarProgressChanged() {
        mProjectionConnectionErrorPopupHandler.onSeekBarProgressChanged(2,4,3);

    }

    @Test
    public void test_onStateChanged_thirdIf() throws Exception{
        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123,"test");
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionConnectionErrorPopupHandler, mPopupServicePresenter);
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mProjectionConnectionErrorPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_secondIf() throws Exception{
        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123,"test");
        Field field = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        field.setAccessible(true);
        field.set(mProjectionConnectionErrorPopupHandler,sReceiptCancelMap);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123,"test");
        Field filField = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        filField.setAccessible(true);
        filField.set(mProjectionConnectionErrorPopupHandler, mPopupServicePresenter);
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        IPhonePresenter iPhonePresenter = mock(IPhonePresenter.class);
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123,123) ;
        when(PhoneFragmentPresenter.getInstance()).thenReturn(iPhonePresenter);
        when(iPhonePresenter.getPopupList()).thenReturn(popupList);
        mProjectionConnectionErrorPopupHandler.onStateChanged(1, 1, 123);
    }

    @Test
    public void test_onStateChanged() throws Exception{
        mProjectionConnectionErrorPopupHandler.onStateChanged(-1,1,123);
    }

    @Test
    public void test_onStateChanged_if() throws Exception{
        IPhonePresenter iPhonePresenter = mock(IPhonePresenter.class);
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123,123) ;
        when(PhoneFragmentPresenter.getInstance()).thenReturn(iPhonePresenter);
        when(iPhonePresenter.getPopupList()).thenReturn(popupList);
        mProjectionConnectionErrorPopupHandler.onStateChanged(0, 1, 123);
    }


    @Test
    public void testGetBundle() {
        mProjectionConnectionErrorPopupHandler.getBundle();
    }


    @Test
    public void test_setRemoteViewButton_ifElse() throws Exception {
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Method method = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredMethod("setRemoteViewButton", String.class, int.class, String.class, RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mProjectionConnectionErrorPopupHandler, "test", 1, "test", mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteViewText() throws Exception{
        Bundle bundle = mock(Bundle.class);
        Field field = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mProjectionConnectionErrorPopupHandler,bundle);

        when(PhoneUtilities.getResourceString(mContext,PhoneStringConstants.ProjectionConnectionErrorPopup
                .POPUP_CARPLAY)).thenReturn("string");
        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(5);
        Method method = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mProjectionConnectionErrorPopupHandler, mock(RemoteViews.class));
    }

    @Test
    public void test_setRemoteViewText_else() throws Exception{
        Bundle bundle = mock(Bundle.class);
        Field field = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mProjectionConnectionErrorPopupHandler,bundle);


        when(bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE)).thenReturn(-1);
        Method method = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);
        method.invoke(mProjectionConnectionErrorPopupHandler, mock(RemoteViews.class));
    }

    @Test
    public void test_setDisplayPosition() throws Exception{
        Method method = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredMethod("setDisplayPosition");
        method.setAccessible(true);
        method.invoke(mProjectionConnectionErrorPopupHandler);
    }
    @Test
    public void test_isShowing() throws Exception{
        Method method = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredMethod("isShowing");
        method.setAccessible(true);
        method.invoke(mProjectionConnectionErrorPopupHandler);
    }





    @Test
    public void test_CancelPopup_else() throws Exception {
        Field field = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        field.setAccessible(true);
        field.set(mProjectionConnectionErrorPopupHandler,-1);

        Method method = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredMethod("cancelPopup");
        method.setAccessible(true);
        method.invoke(mProjectionConnectionErrorPopupHandler);    }

    @Test
    public void test_onReceive_inner_ifCase1() throws Exception{
        HashMap<Integer, ProjectionConnectionErrorPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mock(ProjectionConnectionErrorPopupHandler.class));

        Field field = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mProjectionConnectionErrorPopupHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.close");
        ProjectionConnectionErrorPopupHandler.ProjectionConnectionErrorPopupReceiver projectionConnectionErrorPopupReceiver= new
                ProjectionConnectionErrorPopupHandler.ProjectionConnectionErrorPopupReceiver();
        projectionConnectionErrorPopupReceiver.onReceive(mock(Context.class), intent);
    }
    @Test
    public void test_onReceive_inner_Else() throws Exception{
        HashMap<Integer, ProjectionConnectionErrorPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(0,mock(ProjectionConnectionErrorPopupHandler.class));

        Field field = mProjectionConnectionErrorPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        field.setAccessible(true);
        field.set(mProjectionConnectionErrorPopupHandler,sReceiptInstanceMap);


        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.back");
        ProjectionConnectionErrorPopupHandler.ProjectionConnectionErrorPopupReceiver projectionConnectionErrorPopupReceiver= new
                ProjectionConnectionErrorPopupHandler.ProjectionConnectionErrorPopupReceiver();
        projectionConnectionErrorPopupReceiver.onReceive(mock(Context.class), intent);
    }

}
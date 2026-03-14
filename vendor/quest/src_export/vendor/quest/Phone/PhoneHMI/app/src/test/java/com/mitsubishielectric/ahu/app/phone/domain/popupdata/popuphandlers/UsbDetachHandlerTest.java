/**
 * @file UsbDetachHandlerTest.java
 * @brief Test class for UsbDetachHandler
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

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceSettingsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.RecentsModel;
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
        PhoneUtilities.class, PopupManager.class, PendingIntent.class, PopupServicePresenter.class, BidiFormatter.class,
        DriverDistractionLockPopupHandler.class,ProjectionSwitchNotificationHandler.class,TransferAndStartProjectionPopupHandler.class,MaximumPairedDevicePopupHandler.class})
public class UsbDetachHandlerTest {


    UsbDetachHandler mUsbDetachHandler;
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

    @Mock
    ProjectionSwitchNotificationHandler projectionSwitchNotificationHandler;

    @Mock
    TransferAndStartProjectionPopupHandler transferAndStartProjectionPopupHandler;

    @Mock
    MaximumPairedDevicePopupHandler maximumPairedDevicePopupHandler;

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
        PowerMockito.mockStatic(ProjectionSwitchNotificationHandler.class);
        PowerMockito.mockStatic(TransferAndStartProjectionPopupHandler.class);
        PowerMockito.mockStatic(MaximumPairedDevicePopupHandler.class);

        MockitoAnnotations.openMocks(this);
        mUsbDetachHandler = new UsbDetachHandler();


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
    public void test_handleUsbDetach_if(){
        Bundle bundle = mock(Bundle.class);
        when(bundle.containsKey(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)).thenReturn(true);
        mUsbDetachHandler.handleUsbDetach(bundle);
    }

    @Test
    public void test_handleUsbDetach_else(){
        mUsbDetachHandler.handleUsbDetach(null);
    }

    @Test
    public void test_checkSwitchNotificationPopups_if() throws Exception{
        Bundle bundle = mock(Bundle.class);
        when(projectionSwitchNotificationHandler.getBundle()).thenReturn(bundle);
        when(bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)).thenReturn(1);
        HashMap<Integer, ProjectionSwitchNotificationHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123,projectionSwitchNotificationHandler);
        when(ProjectionSwitchNotificationHandler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);
        Method method = mUsbDetachHandler.getClass().getDeclaredMethod("checkSwitchNotificationPopups", int.class);
        method.setAccessible(true);
        method.invoke(mUsbDetachHandler,1);
    }

    @Test
    public void test_checkSwitchNotificationPopups_else() throws Exception{
        HashMap<Integer, ProjectionSwitchNotificationHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123,projectionSwitchNotificationHandler);
        when(ProjectionSwitchNotificationHandler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);
        Method method = mUsbDetachHandler.getClass().getDeclaredMethod("checkSwitchNotificationPopups", int.class);
        method.setAccessible(true);
        method.invoke(mUsbDetachHandler,1);
    }


    @Test
    public void test_checkTransferPopups_if() throws Exception{
        Bundle bundle = mock(Bundle.class);
        when(transferAndStartProjectionPopupHandler.getBundle()).thenReturn(bundle);
        when(bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)).thenReturn(1);
        HashMap<Integer, TransferAndStartProjectionPopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123,transferAndStartProjectionPopupHandler);
        when(TransferAndStartProjectionPopupHandler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);
        Method method = mUsbDetachHandler.getClass().getDeclaredMethod("checkTransferPopups", int.class);
        method.setAccessible(true);
        method.invoke(mUsbDetachHandler,1);
    }

    @Test
    public void test_checkTransferPopups_else() throws Exception{
        HashMap<Integer, TransferAndStartProjectionPopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123,transferAndStartProjectionPopupHandler);
        when(TransferAndStartProjectionPopupHandler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);
        Method method = mUsbDetachHandler.getClass().getDeclaredMethod("checkTransferPopups", int.class);
        method.setAccessible(true);
        method.invoke(mUsbDetachHandler,1);
    }


    @Test
    public void test_closeMaximumPairedDevicePopup_ifIfIf() throws Exception{
        Bundle bundle = mock(Bundle.class);
        when(maximumPairedDevicePopupHandler.getBundle()).thenReturn(bundle);
        when(bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)).thenReturn(1);
        when(bundle.getBoolean(DeviceConstants.BUNDLE_CHECK_IS_WIRED)).thenReturn(true);
        when(bundle.getString(DeviceConstants.BUNDLE_NEWLY_CONNECTED_DEVICE_ID)).thenReturn("1");
        HashMap<Integer, MaximumPairedDevicePopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123,maximumPairedDevicePopupHandler);
        when(MaximumPairedDevicePopupHandler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);
        Method method = mUsbDetachHandler.getClass().getDeclaredMethod("closeMaximumPairedDevicePopup", int.class);
        method.setAccessible(true);
        method.invoke(mUsbDetachHandler,1);
    }

    @Test
    public void test_closeMaximumPairedDevicePopup_ifIfElse() throws Exception{
        Bundle bundle = mock(Bundle.class);
        when(maximumPairedDevicePopupHandler.getBundle()).thenReturn(bundle);
        when(bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)).thenReturn(1);
        when(bundle.getBoolean(DeviceConstants.BUNDLE_CHECK_IS_WIRED)).thenReturn(true);
        when(bundle.getString(DeviceConstants.BUNDLE_NEWLY_CONNECTED_DEVICE_ID)).thenReturn("12");
        HashMap<Integer, MaximumPairedDevicePopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123,maximumPairedDevicePopupHandler);
        when(MaximumPairedDevicePopupHandler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);
        Method method = mUsbDetachHandler.getClass().getDeclaredMethod("closeMaximumPairedDevicePopup", int.class);
        method.setAccessible(true);
        method.invoke(mUsbDetachHandler,1);
    }

    @Test
    public void test_closeMaximumPairedDevicePopup_ifElse() throws Exception{
        Bundle bundle = mock(Bundle.class);
        when(maximumPairedDevicePopupHandler.getBundle()).thenReturn(bundle);
        when(bundle.getInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID)).thenReturn(1);
        when(bundle.getBoolean(DeviceConstants.BUNDLE_CHECK_IS_WIRED)).thenReturn(false);
        when(bundle.getString(DeviceConstants.BUNDLE_NEWLY_CONNECTED_DEVICE_ID)).thenReturn("12");
        HashMap<Integer, MaximumPairedDevicePopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123,maximumPairedDevicePopupHandler);
        when(MaximumPairedDevicePopupHandler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);
        Method method = mUsbDetachHandler.getClass().getDeclaredMethod("closeMaximumPairedDevicePopup", int.class);
        method.setAccessible(true);
        method.invoke(mUsbDetachHandler,1);
    }

    @Test
    public void test_closeMaximumPairedDevicePopup_else() throws Exception{
        HashMap<Integer, MaximumPairedDevicePopupHandler> receiptInstanceMap = new HashMap<>();
        receiptInstanceMap.put(123,maximumPairedDevicePopupHandler);
        when(MaximumPairedDevicePopupHandler.getReceiptInstanceMap()).thenReturn(receiptInstanceMap);
        Method method = mUsbDetachHandler.getClass().getDeclaredMethod("closeMaximumPairedDevicePopup", int.class);
        method.setAccessible(true);
        method.invoke(mUsbDetachHandler,1);
    }
}
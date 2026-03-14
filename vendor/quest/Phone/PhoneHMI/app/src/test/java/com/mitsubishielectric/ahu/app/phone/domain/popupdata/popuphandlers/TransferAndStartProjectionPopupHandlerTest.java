/**
 * @file TransferAndStartProjectionPopupHandlerTest.java
 * @brief Test class for NoProjectionDevicePopupHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shanooj P P
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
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

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, CallDetailsPresenter.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class, ScreenResolution.class, ProjectionDetailsPresenter.class})
public class TransferAndStartProjectionPopupHandlerTest {

    TransferAndStartProjectionPopupHandler mTransferAndStartProjectionPopupHandler;

    TransferAndStartProjectionPopupHandler.TransferPopupReceiver mTransferPopupReceiver;

    @Mock
    Context mContext;

    @Mock
    PopupServiceModel mPopupServiceModel;

    @Mock
    PhoneUtilities mPhoneUtilities;

    @Mock
    PopupManager mPopupManager;

    @Mock
    Intent mIntent;

    @Mock
    IPhonePresenter mPhoneFragmentPresenter;

    @Mock
    IPopupServicePresenter mPopupServicePresenter;

    @Mock
    IDeviceDetailsPresenter mDeviceDetailsPresenter;

    @Mock
    IPhoneBookPresenter mPhoneBookPresenter;

    @Mock
    IDeviceSettingsPresenter mDeviceSettingsPresenter;

    @Mock
    ICallDetailsPresenter mCallDetailsPresenter;

    @Mock
    ScreenResolution mScreenResolution;

    @Mock
    IProjectionDetailsPresenter mProjectionDetailsPresenter;

    CallData mCallData;


    @Before
    public void setUp() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(PendingIntent.class));

        PowerMockito.mockStatic(PopupServiceModel.class);
        mPopupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(mPopupServiceModel);

        PowerMockito.mockStatic(PhoneUtilities.class);
        mPhoneUtilities = PowerMockito.mock(PhoneUtilities.class);

        PowerMockito.mockStatic(PopupManager.class);
        mPopupManager = PowerMockito.mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        mPhoneFragmentPresenter = PowerMockito.mock(PhoneFragmentPresenter.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        PowerMockito.mockStatic(DeviceDetailsPresenter.class);
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);

        PowerMockito.mockStatic(PhoneBookPresenter.class);
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        when(PhoneBookPresenter.getInstance()).thenReturn(mPhoneBookPresenter);

        PowerMockito.mockStatic(DeviceSettingsPresenter.class);
        mDeviceSettingsPresenter = PowerMockito.mock(DeviceSettingsPresenter.class);
        when(DeviceSettingsPresenter.getInstance(mContext)).thenReturn(mDeviceSettingsPresenter);

        PowerMockito.mockStatic(CallDetailsPresenter.class);
        mCallDetailsPresenter = PowerMockito.mock(CallDetailsPresenter.class);
        when(CallDetailsPresenter.getInstance()).thenReturn(mCallDetailsPresenter);

        PowerMockito.mockStatic(ScreenResolution.class);
        mScreenResolution = PowerMockito.mock(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);

        PowerMockito.mockStatic(ProjectionDetailsPresenter.class);
        mProjectionDetailsPresenter = PowerMockito.mock(ProjectionDetailsPresenter.class);
        when(ProjectionDetailsPresenter.getInstance()).thenReturn(mProjectionDetailsPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        mCallData = new CallData(2, "8787665544",
                4, "5", "91", true,
                true, true, true);

        MockitoAnnotations.openMocks(this);

        mTransferAndStartProjectionPopupHandler = new TransferAndStartProjectionPopupHandler(mContext);
        mTransferPopupReceiver = new TransferAndStartProjectionPopupHandler.TransferPopupReceiver();

    }

    @Test
    public void test_getReceiptInstanceMap() {
        mTransferAndStartProjectionPopupHandler.getReceiptInstanceMap();
    }

    @Test
    public void test_showPopup() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mTransferAndStartProjectionPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null() {
        Bundle bundle = null;

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mTransferAndStartProjectionPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_AA() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(DeviceConstants.BUNDLE_PROFILE_TYPE, 4);

        when(mPhoneUtilities.getResourceString(mContext, "phone_transfer_popup_launch_aa_notification")).thenReturn("aa");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mTransferAndStartProjectionPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_CP() {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putInt(DeviceConstants.BUNDLE_PROFILE_TYPE, 5);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mTransferAndStartProjectionPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_Context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field contxt = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mTransferAndStartProjectionPopupHandler, null);

        mTransferAndStartProjectionPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_showing_call_popup() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field contxt = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mCallDetailsPresenter");
        contxt.setAccessible(true);
        contxt.set(mTransferAndStartProjectionPopupHandler, mCallDetailsPresenter);

        when(mCallDetailsPresenter.getEndCallPopupIsShowing()).thenReturn(true);

        mTransferAndStartProjectionPopupHandler.showPopup(bundle);
    }


    @Test
    public void test_setReceiptNumber() {
        mTransferAndStartProjectionPopupHandler.setReceiptNumber(123, mTransferAndStartProjectionPopupHandler);
    }

    @Test
    public void test_cancelPopupAndStartProjection() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_PROFILE_TYPE, 1);
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);

        Field field = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mTransferAndStartProjectionPopupHandler, bundle);

        mTransferAndStartProjectionPopupHandler.cancelPopupAndStartProjection(123);
    }

    @Test
    public void test_onListViewGetView() {
        mTransferAndStartProjectionPopupHandler.onListViewGetView(1, 123, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mTransferAndStartProjectionPopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mTransferAndStartProjectionPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mTransferAndStartProjectionPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putParcelable(DeviceConstants.BUNDLE_CALL_DATA, mCallData);

        Field field = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mTransferAndStartProjectionPopupHandler, bundle);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mTransferAndStartProjectionPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mTransferAndStartProjectionPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() {
        mTransferAndStartProjectionPopupHandler.onStateChanged(6, 1, 123);
    }

    @Test
    public void test_onPopupShowComplete() {
        mTransferAndStartProjectionPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_setDisplayPosition_7inch() throws Exception {
        Field field = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mScreenResolution");
        field.setAccessible(true);
        field.set(mTransferAndStartProjectionPopupHandler, mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(1);

        mTransferAndStartProjectionPopupHandler.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_10_25_inch() throws Exception {
        Field field = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mScreenResolution");
        field.setAccessible(true);
        field.set(mTransferAndStartProjectionPopupHandler, mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(5);

        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getInteger(anyInt())).thenReturn(1);

        mTransferAndStartProjectionPopupHandler.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition() throws Exception {
        Field field = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mScreenResolution");
        field.setAccessible(true);
        field.set(mTransferAndStartProjectionPopupHandler, mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(10);

        mTransferAndStartProjectionPopupHandler.setDisplayPosition();
    }

    @Test
    public void test_setUserInteraction() {
        mTransferAndStartProjectionPopupHandler.setUserInteraction(true);
    }

    @Test
    public void test_getBundle() {
        mTransferAndStartProjectionPopupHandler.getBundle();
    }

    @Test
    public void test_onReceive_action_close_receipt() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        bundle.putParcelable(DeviceConstants.BUNDLE_CALL_DATA, mCallData);

        Field field = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mTransferAndStartProjectionPopupHandler, bundle);

        HashMap<Integer, TransferAndStartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mTransferAndStartProjectionPopupHandler);

        Field rcm = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mTransferAndStartProjectionPopupHandler, sReceiptInstanceMap);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        mTransferPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close_receipt_invalid_deviceId() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, -1);
        bundle.putParcelable(DeviceConstants.BUNDLE_CALL_DATA, mCallData);

        Field field = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mTransferAndStartProjectionPopupHandler, bundle);

        HashMap<Integer, TransferAndStartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mTransferAndStartProjectionPopupHandler);

        Field rcm = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mTransferAndStartProjectionPopupHandler, sReceiptInstanceMap);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        mTransferPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close_invalid_receipt() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        Bundle bundle = null;

        Field field = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mTransferAndStartProjectionPopupHandler, bundle);

        HashMap<Integer, TransferAndStartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mTransferAndStartProjectionPopupHandler);

        Field rcm = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mTransferAndStartProjectionPopupHandler, sReceiptInstanceMap);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(-1);

        mTransferPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        mTransferPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        mTransferPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes_valid_receipt() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, 1);
        bundle.putParcelable(DeviceConstants.BUNDLE_CALL_DATA, mCallData);

        Field field = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mTransferAndStartProjectionPopupHandler, bundle);

        HashMap<Integer, TransferAndStartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mTransferAndStartProjectionPopupHandler);

        Field rcm = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mTransferAndStartProjectionPopupHandler, sReceiptInstanceMap);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        mTransferPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_yes_invalid_deviceId() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        Bundle bundle = new Bundle();
        bundle.putInt(DeviceConstants.BUNDLE_CONNECTION_MANAGER_ID, -1);
        bundle.putParcelable(DeviceConstants.BUNDLE_CALL_DATA, mCallData);

        Field field = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("mBundle");
        field.setAccessible(true);
        field.set(mTransferAndStartProjectionPopupHandler, bundle);

        HashMap<Integer, TransferAndStartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(123, mTransferAndStartProjectionPopupHandler);

        Field rcm = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mTransferAndStartProjectionPopupHandler, sReceiptInstanceMap);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        mTransferPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        mTransferPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_null() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(123);

        HashMap<Integer, TransferAndStartProjectionPopupHandler> sReceiptInstanceMap = new HashMap<>();
        sReceiptInstanceMap.put(1, null);

        Field rcm = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredField("sReceiptInstanceMap");
        rcm.setAccessible(true);
        rcm.set(mTransferAndStartProjectionPopupHandler, sReceiptInstanceMap);

        mTransferPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_cancel_throw_exception() throws Exception {
        Method method = mTransferAndStartProjectionPopupHandler.getClass().getDeclaredMethod("cancelPopup", int.class);
        method.setAccessible(true);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        when(PopupManager.getInstance().cancel(123,true)).thenThrow(new RemoteException());

        method.invoke(mTransferAndStartProjectionPopupHandler, 123);
    }

}
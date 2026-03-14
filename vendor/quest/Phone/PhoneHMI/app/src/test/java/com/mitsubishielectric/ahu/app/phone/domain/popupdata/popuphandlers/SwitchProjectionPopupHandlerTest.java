/**
 * @file      SwitchProjectionPopupHandlerTest.java
 * @brief     Test class for SwitchProjectionPopupHandler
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
import android.os.Bundle;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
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
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, CallDetailsPresenter.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, ProjectionDetailsPresenter.class,PhoneFragmentPresenter.class, PhoneBookPresenter.class})

public class SwitchProjectionPopupHandlerTest extends TestCase {

    SwitchProjectionPopupHandler mSwitchProjectionPopupHandler;

    SwitchProjectionPopupHandler.SwitchPopupReceiver mSwitchPopupReceiver;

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

    DeviceData mDeviceData;

    @Mock
    IDeviceDetailsPresenter mDeviceDetailsPresenter;

    @Mock
    IPhoneBookPresenter mPhoneBookPresenter;

    @Mock
    IDeviceSettingsPresenter mDeviceSettingsPresenter;

    @Mock
    ICallDetailsPresenter mCallDetailsPresenter;

    CallData mCallData;

    @Mock
    ProjectionDetailsPresenter projectionDetailsPresenter;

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

        PowerMockito.mockStatic(ProjectionDetailsPresenter.class);
        when(ProjectionDetailsPresenter.getInstance()).thenReturn(projectionDetailsPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        mCallData = new CallData(2, "8787665544",
                4, "5", "91", true,
                true, true, true);

        MockitoAnnotations.openMocks(this);
        //super.setUp();
        mSwitchProjectionPopupHandler = new SwitchProjectionPopupHandler(mContext);
        mSwitchPopupReceiver = new SwitchProjectionPopupHandler.SwitchPopupReceiver();
    }

    public void test_GetReceiptInstanceMap() {
    }

    public void test_GetBundle() {
        mSwitchProjectionPopupHandler.getBundle();
    }

    public void test_SetReceiptNumber() {
        mSwitchProjectionPopupHandler.setReceiptNumber( 2, mSwitchProjectionPopupHandler);
    }
    ///not passed need to check///////////////
    public void test_ShowPopup_if() throws Exception{
        Context context = mock(Context.class);
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getResourceString(mContext, "phone_end_call_and_dial_textview_message"))
                .thenReturn("aa");

        Field contxt = mSwitchProjectionPopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mSwitchProjectionPopupHandler, context);
        when(PhoneUtilities.getScreenSize(context)).thenReturn(CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        mSwitchProjectionPopupHandler.showPopup(null);
    }

    public void test_ShowPopup_else() throws Exception{
        Context context = mock(Context.class);
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        when(PhoneUtilities.getResourceString(mContext, "phone_end_call_and_dial_textview_message"))
                .thenReturn("aa");

        Field contxt = mSwitchProjectionPopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mSwitchProjectionPopupHandler, context);
        when(PhoneUtilities.getScreenSize(context)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        mSwitchProjectionPopupHandler.showPopup(null);
    }

    @Test
    public void test_showPopup_null_Context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field contxt = mSwitchProjectionPopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mSwitchProjectionPopupHandler, null);

        mSwitchProjectionPopupHandler.showPopup(bundle);
    }


    public void test_OnListViewGetView() {
        mSwitchProjectionPopupHandler.onListViewGetView(2,5,8);
    }

    public void test_OnSeekBarProgressChanged() {
        mSwitchProjectionPopupHandler.onSeekBarProgressChanged(3,5,7);
    }

    @Test
    public void onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mSwitchProjectionPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mSwitchProjectionPopupHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mSwitchProjectionPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mSwitchProjectionPopupHandler.onStateChanged(0, 1, 123);
    }
    @Test
    public void onStateChanged_dispose() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mSwitchProjectionPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mSwitchProjectionPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void onStateChanged_invalid() throws Exception {
        mSwitchProjectionPopupHandler.onStateChanged(6, 1, 123);
    }
    @Test
    public void test_getReceiptInstanceMap() throws Exception{
        mSwitchProjectionPopupHandler.getReceiptInstanceMap();
    }


//    @Test
//    public void test_onReceive_action_close_invalid_receipt() throws Exception {
//        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");
//
//        when(PopupManager.getInstance()).thenReturn(mPopupManager);
//        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);
//
//        Field sReceiptNumber = mSwitchProjectionPopupHandler.getClass().getDeclaredField("sReceiptNumber");
//        sReceiptNumber.setAccessible(true);
//        sReceiptNumber.set(mSwitchProjectionPopupHandler, -1);
//       SwitchProjectionPopupHandler.SwitchPopupReceiver switchPopupReceiver =  mSwitchProjectionPopupHandler.SwitchPopupReceiver();
//
//        SwitchProjectionPopupHandler.SwitchPopupReceiver.onReceive(mContext, intent);
//    }


    @Test
    public void test_SetPopupUserAction() {
        mSwitchProjectionPopupHandler.setPopupUserAction(true);
    }

    @Test
    public void test_OnPopupShowComplete() {
        mSwitchProjectionPopupHandler.onPopupShowComplete(6);
    }

    @Test
    public void test_getMessageString() throws Exception {
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE_SUB_NEW))
                .thenReturn("aa");

        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mSwitchProjectionPopupHandler.getClass().getDeclaredMethod("getMessageString");
        method.setAccessible(true);
        method.invoke(mSwitchProjectionPopupHandler);
    }
    @Test
    public void test_getMessageStringif() throws Exception {
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE_SUB_NEW))
                .thenReturn("aa");

        when(ProjectionDetailsPresenter.getInstance().getActiveProjectionProfile()).thenReturn(DeviceConstants.PROFILE_CAR_PLAY);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mSwitchProjectionPopupHandler.getClass().getDeclaredMethod("getMessageString");
        method.setAccessible(true);
        method.invoke(mSwitchProjectionPopupHandler);
    }
    @Test
    public void test_getMessageStringElseif() throws Exception {
        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE_SUB_NEW))
                .thenReturn("aa");

        when(ProjectionDetailsPresenter.getInstance().getActiveProjectionProfile()).thenReturn(DeviceConstants.PROFILE_ANDROID_AUTO);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mSwitchProjectionPopupHandler.getClass().getDeclaredMethod("getMessageString");
        method.setAccessible(true);
        method.invoke(mSwitchProjectionPopupHandler);
    }

    @Test
    public void test_getMessageStringElseif2() throws Exception {
        when(ProjectionDetailsPresenter.getInstance().getActiveProjectionProfile()).thenReturn(DeviceConstants.PROFILE_CAR_LIFE);
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mSwitchProjectionPopupHandler.getClass().getDeclaredMethod("getMessageString");
        method.setAccessible(true);

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE_SUB_NEW))
                .thenReturn("aa");

        method.invoke(mSwitchProjectionPopupHandler);
    }

    @Test
    public void test_handleClickYes() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mSwitchProjectionPopupHandler.getClass().getDeclaredMethod("handleClickYes", int.class);
        method.setAccessible(true);
        method.invoke(mSwitchProjectionPopupHandler, 1);
    }

    @Test
    public void test_handleClickNo() throws Exception {
        when(PhoneUtilities.getScreenSize(mContext)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_INCH);
        Method method = mSwitchProjectionPopupHandler.getClass().getDeclaredMethod("handleClickNo", int.class);
        method.setAccessible(true);
        method.invoke(mSwitchProjectionPopupHandler, 1);
    }

    @Test
    public void test_onReceive_inner_case1() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("com.mitsubishielectric.ahu.app.phone.close");
        SwitchProjectionPopupHandler.SwitchPopupReceiver switchPopupReceiver = new SwitchProjectionPopupHandler.SwitchPopupReceiver();
        switchPopupReceiver.onReceive(mock(Context.class), intent);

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
        SwitchProjectionPopupHandler.SwitchPopupReceiver switchPopupReceiver = new SwitchProjectionPopupHandler.SwitchPopupReceiver();
        switchPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_inner_else() throws Exception {
        Intent intent = mock(Intent.class);
        when(intent.getAction()).thenReturn("default");
        SwitchProjectionPopupHandler.SwitchPopupReceiver switchPopupReceiver = new SwitchProjectionPopupHandler.SwitchPopupReceiver();
        switchPopupReceiver.onReceive(mock(Context.class), intent);
    }



//    @Test
//    public void test_getMessageString() throws Exception {
//        mContext = mock(Context.class);
//        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE_SUB_NEW)).thenReturn("aa");
//        Method method = mSwitchProjectionPopupHandler.getClass().getDeclaredMethod("getMessageString");
//        method.setAccessible(true);
//        method.invoke(mSwitchProjectionPopupHandler);
//    }
//    @Test
//    public void test_getMessageStringIf() throws Exception {
//        mContext = mock(Context.class);
//        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.SwitchPopup.MESSAGE_SUB_NEW)).thenReturn("aa");
//        Method method = mSwitchProjectionPopupHandler.getClass().getDeclaredMethod("getMessageString");
//        method.setAccessible(true);
//        for (int i=4; i<=6; i++){
//            when(ProjectionDetailsPresenter.getInstance().getActiveProjectionProfile()).thenReturn(i);
//            method.invoke(mSwitchProjectionPopupHandler);
//        }

//    }



}
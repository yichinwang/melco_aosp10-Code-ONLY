/**
 * @file IncomingCallHandlerTest.java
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
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.BidiFormatter;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IIncomingCallPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IncomingCallPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IncomingCallGrayOut;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactName;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, DeviceDetailsPresenter.class, CallDetailsPresenter.class, DeviceSettingsPresenter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class, ScreenResolution.class, IncomingCallPresenter.class, PhoneBaseModel.class,
        BidiFormatter.class})
public class IncomingCallHandlerTest {

    IncomingCallHandler mIncomingCallHandler;

    IncomingCallHandler.IncomingCallPopupReceiver mIncomingCallPopupReceiver;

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
    IIncomingCallPresenter mIncomingCallPresenter;

    @Mock
    IPhoneModel mPhoneModel;

    @Mock
    IncomingCallGrayOut mIncomingCallGrayOut;

    CallData mCallData;

    DeviceData mDeviceData;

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
        mPhoneBookPresenter = mock(PhoneBookPresenter.class);
        when(PhoneBookPresenter.getInstance()).thenReturn(mPhoneBookPresenter);

        PowerMockito.mockStatic(PhoneBaseModel.class);
        mPhoneModel = mock(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(mPhoneModel);

        PowerMockito.mockStatic(DeviceSettingsPresenter.class);
        mDeviceSettingsPresenter = PowerMockito.mock(DeviceSettingsPresenter.class);
        when(DeviceSettingsPresenter.getInstance(mContext)).thenReturn(mDeviceSettingsPresenter);

        PowerMockito.mockStatic(CallDetailsPresenter.class);
        mCallDetailsPresenter = PowerMockito.mock(CallDetailsPresenter.class);
        when(CallDetailsPresenter.getInstance()).thenReturn(mCallDetailsPresenter);

        PowerMockito.mockStatic(ScreenResolution.class);
        mScreenResolution = PowerMockito.mock(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);

        PowerMockito.mockStatic(IncomingCallPresenter.class);
        mIncomingCallPresenter = PowerMockito.mock(IncomingCallPresenter.class);
        when(IncomingCallPresenter.getInstance()).thenReturn(mIncomingCallPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        BidiFormatter bidiFormatter = Mockito.mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");

        mDeviceData = new DeviceData();
        mDeviceData.setDeviceId("123");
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


        mCallData = new CallData(4, "8787665544",
                4, "123", "91", true,
                true, true, true);


        MockitoAnnotations.openMocks(this);

        mIncomingCallHandler = new IncomingCallHandler(mContext);
        mIncomingCallPopupReceiver = new IncomingCallHandler.IncomingCallPopupReceiver();

    }

    @Test
    public void test_isShowing() {
        mIncomingCallHandler.isShowing();
    }

    @Test
    public void test_setCallback() {
        mIncomingCallHandler.setCallback(mIncomingCallGrayOut);
    }

    @Test
    public void test_showPopup() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field fields = mIncomingCallHandler.getClass().getDeclaredField("mScreenResolution");
        fields.setAccessible(true);
        fields.set(mIncomingCallHandler, mScreenResolution);

        mIncomingCallHandler.showPopup(bundle);
    }


    @Test
    public void test_showPopup_10_1() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putParcelable(PhoneConstants.IncomingCall.KEY_INCOMINGCALL_DATA, mCallData);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Drawable drawable = PowerMockito.mock(Drawable.class);

        when(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Call.IC_CALL_REJECT)).thenReturn(drawable);

        when(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Call.IC_PHONE_TRANSFER_64)).thenReturn(drawable);

        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Call
                        .IC_PHONE_TRANSFER_64,
                "drawable",
                "hmi.common.resources")).thenReturn(1);

        Field fields = mIncomingCallHandler.getClass().getDeclaredField("mScreenResolution");
        fields.setAccessible(true);
        fields.set(mIncomingCallHandler, mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(7);


        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, mIncomingCallPresenter);
        when(mIncomingCallPresenter.getIncomingCallData()).thenReturn(mCallData);
        when(DeviceDetailsPresenter.getInstance()).thenReturn(mDeviceDetailsPresenter);

        List<DeviceData> deviceDataList = new ArrayList<>();
        deviceDataList.add(mDeviceData);


        when(mDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE)).thenReturn(deviceDataList);

        ContactName contactName = new ContactName();
        ContactEntry contactEntry = new ContactEntry();
        contactEntry.setContactName(contactName);
        contactEntry.setContactId(2);
        contactEntry.setContactHashCode(2);

        Field pbp = mIncomingCallHandler.getClass().getDeclaredField("sPhoneBookPresenter");
        pbp.setAccessible(true);
        pbp.set(mIncomingCallHandler, mPhoneBookPresenter);

        when(mPhoneBookPresenter.getContactEntryFromNumber(mCallData.getDeviceId(), mCallData.getCallNumber())).thenReturn(contactEntry);

        mIncomingCallHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_8_4() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putParcelable(PhoneConstants.IncomingCall.KEY_INCOMINGCALL_DATA, mCallData);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Drawable drawable = PowerMockito.mock(Drawable.class);
        when(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Call.IC_CALL_REJECT)).thenReturn(drawable);

        when(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Call.IC_PHONE_TRANSFER_40)).thenReturn(drawable);

        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Call.IC_PHONE_TRANSFER_40,
                "drawable",
                "hmi.common.resources")).thenReturn(11);

        Field sPopUpUpdateStatus = mIncomingCallHandler.getClass().getDeclaredField("sPopUpUpdateStatus");
        sPopUpUpdateStatus.setAccessible(true);
        sPopUpUpdateStatus.set(mIncomingCallHandler, false);

        Field fields = mIncomingCallHandler.getClass().getDeclaredField("mScreenResolution");
        fields.setAccessible(true);
        fields.set(mIncomingCallHandler, mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(6);

        mIncomingCallHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_screen_varient_invalid() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putParcelable(PhoneConstants.IncomingCall.KEY_INCOMINGCALL_DATA, mCallData);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field fields = mIncomingCallHandler.getClass().getDeclaredField("mScreenResolution");
        fields.setAccessible(true);
        fields.set(mIncomingCallHandler, mScreenResolution);

        when(mScreenResolution.getScreenSize()).thenReturn(11);

        Drawable drawable = PowerMockito.mock(Drawable.class);
        when(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Call.IC_CALL_REJECT)).thenReturn(drawable);

        when(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Call.IC_CALL_TRANSFER)).thenReturn(drawable);

        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Call
                        .IC_CALL_TRANSFER,
                "drawable",
                "hmi.common.resources")).thenReturn(1);

        when(PhoneUtilities.getResourceString(mContext, PhoneStringConstants.IncomingCallScreen.INCOMING_CALL_ON_TEXT_ELSE))
                .thenReturn("aa");

        mIncomingCallHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null() throws Exception {
        Bundle bundle = null;
        mIncomingCallHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_context() throws Exception {
        Bundle bundle = new Bundle();
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);
        bundle.putParcelable(PhoneConstants.IncomingCall.KEY_INCOMINGCALL_DATA, mCallData);

        Field contxt = mIncomingCallHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mIncomingCallHandler, null);

        mIncomingCallHandler.showPopup(bundle);
    }

    @Test
    public void test_setDisplayPosition() throws Exception {
        Field fields = mIncomingCallHandler.getClass().getDeclaredField("mScreenResolution");
        fields.setAccessible(true);
        fields.set(mIncomingCallHandler, mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(5);

        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getInteger(anyInt())).thenReturn(1);

        mIncomingCallHandler.setDisplayPosition();
    }

    @Test
    public void test_setDisplayPosition_screenresolution_null() throws Exception {
        Field fields = mIncomingCallHandler.getClass().getDeclaredField("mScreenResolution");
        fields.setAccessible(true);
        fields.set(mIncomingCallHandler, null);

        mIncomingCallHandler.setDisplayPosition();
    }

    @Test
    public void test_showTransferBtn() {
        mIncomingCallHandler.showTransferBtn(true);
    }

    @Test
    public void test_showTransferBtn_false() throws Exception {
        RemoteViews view = mock(RemoteViews.class);
        Field field = mIncomingCallHandler.getClass().getDeclaredField("mViews");
        field.setAccessible(true);
        field.set(mIncomingCallHandler, view);

        mIncomingCallHandler.showTransferBtn(false);
    }

    @Test
    public void test_setMuteTransferBackground() throws Exception {
        RemoteViews view = mock(RemoteViews.class);
        Field field = mIncomingCallHandler.getClass().getDeclaredField("mViews");
        field.setAccessible(true);
        field.set(mIncomingCallHandler, view);

        mIncomingCallHandler.setMuteTransferBackground();
    }

    @Test
    public void test_onListViewGetView() {
        mIncomingCallHandler.onListViewGetView(1, 123, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mIncomingCallHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        Field field = mIncomingCallHandler.getClass().getDeclaredField("mCallback");
        field.setAccessible(true);
        field.set(mIncomingCallHandler, mIncomingCallGrayOut);

        mIncomingCallHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_show_callback_null() {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        mIncomingCallHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        Field field = mIncomingCallHandler.getClass().getDeclaredField("mCallback");
        field.setAccessible(true);
        field.set(mIncomingCallHandler, mIncomingCallGrayOut);

        mIncomingCallHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose_callback_null() throws Exception {
        mIncomingCallHandler.onStateChanged(2, 1, 123);
    }


    @Test
    public void test_onStateChanged_invalid() throws Exception {
        mIncomingCallHandler.onStateChanged(6, 1, 123);
    }

    @Test
    public void test_notifyCallOnTwoPhonesStatus() {
        mIncomingCallHandler.notifyCallOnTwoPhonesStatus();
    }

    @Test
    public void test_notifyIncomingCallAccept() {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        popupList.put(123,1);
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        mIncomingCallHandler.notifyIncomingCallAccept();
    }

    @Test
    public void test_acceptIncomingCallOnPhoneButton() throws Exception {
        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, mIncomingCallPresenter);
        when(mIncomingCallPresenter.getIncomingCallData()).thenReturn(mCallData);
        mIncomingCallHandler.acceptIncomingCallOnPhoneButton();
    }

    @Test
    public void test_notifyMoreThanOneCallAvailable() throws Exception {

        Field fields = mIncomingCallHandler.getClass().getDeclaredField("mScreenResolution");
        fields.setAccessible(true);
        fields.set(mIncomingCallHandler, mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(6);

        RemoteViews view = mock(RemoteViews.class);
        Field field = mIncomingCallHandler.getClass().getDeclaredField("mViews");
        field.setAccessible(true);
        field.set(mIncomingCallHandler, view);

        mIncomingCallHandler.notifyMoreThanOneCallAvailable(2);
    }

    @Test
    public void test_updateBtnSpeaker() throws Exception {
        Field fields = mIncomingCallHandler.getClass().getDeclaredField("mScreenResolution");
        fields.setAccessible(true);
        fields.set(mIncomingCallHandler, mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(6);

        RemoteViews view = mock(RemoteViews.class);
        Field field = mIncomingCallHandler.getClass().getDeclaredField("mViews");
        field.setAccessible(true);
        field.set(mIncomingCallHandler, view);

        Field contxt = mIncomingCallHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mIncomingCallHandler, mContext);

        Field sr = mIncomingCallHandler.getClass().getDeclaredField("mScreenResolution");
        sr.setAccessible(true);
        sr.set(mIncomingCallHandler, mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(6);

        Drawable drawable = PowerMockito.mock(Drawable.class);

        /*when(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Call.IC_SPEAKER_OFF_SELECTED_40)).thenReturn(drawable);
        when(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Call.IC_SPEAKER_OFF_BACKGROUND_PRIMARY_40)).thenReturn(drawable);*/

        mIncomingCallHandler.updateBtnSpeaker(true);
    }

    @Test
    public void test_onPopupShowComplete() {
        mIncomingCallHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_onReceive_action_accept() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.IncomingCallPopupButtons.ACCEPT);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, mIncomingCallPresenter);
        when(mIncomingCallPresenter.getIncomingCallData()).thenReturn(mCallData);
        when(mIncomingCallPresenter.getIsCallOnTwoPhones()).thenReturn(true);

        mIncomingCallPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_accept_single_phone() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.IncomingCallPopupButtons.ACCEPT);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, mIncomingCallPresenter);

        when(mIncomingCallPresenter.getIncomingCallData()).thenReturn(mCallData);

        when(mIncomingCallPresenter.getIsCallOnTwoPhones()).thenReturn(false);

        mIncomingCallPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_accept_call_presenter_null() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.IncomingCallPopupButtons.ACCEPT);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, null);

        mIncomingCallPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_reject() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.IncomingCallPopupButtons.REJECT);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, mIncomingCallPresenter);
        when(mIncomingCallPresenter.getIncomingCallData()).thenReturn(mCallData);
        when(mIncomingCallPresenter.getIsCallOnTwoPhones()).thenReturn(true);

        mIncomingCallPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_reject_call_presenter_null() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.IncomingCallPopupButtons.REJECT);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, null);

        mIncomingCallPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_transfer() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.IncomingCallPopupButtons.TRANSFER);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, mIncomingCallPresenter);
        when(mIncomingCallPresenter.getIncomingCallData()).thenReturn(mCallData);
        when(mIncomingCallPresenter.getIsCallOnTwoPhones()).thenReturn(true);

        mIncomingCallPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_transfer_call_presenter_null() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.IncomingCallPopupButtons.TRANSFER);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, null);

        mIncomingCallPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_mute() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.IncomingCallPopupButtons.MUTE);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, mIncomingCallPresenter);
        when(mIncomingCallPresenter.getIncomingCallData()).thenReturn(mCallData);
        when(mIncomingCallPresenter.getIsCallOnTwoPhones()).thenReturn(true);

        mIncomingCallPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_mute_call_presenter_null() throws Exception {
        Intent intent = new Intent(PhoneHmiConstants.IncomingCallPopupButtons.MUTE);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field icp = mIncomingCallHandler.getClass().getDeclaredField("sIncomingCallPresenter");
        icp.setAccessible(true);
        icp.set(mIncomingCallHandler, null);

        mIncomingCallPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("");
        mIncomingCallPopupReceiver.onReceive(mContext, intent);
    }
}
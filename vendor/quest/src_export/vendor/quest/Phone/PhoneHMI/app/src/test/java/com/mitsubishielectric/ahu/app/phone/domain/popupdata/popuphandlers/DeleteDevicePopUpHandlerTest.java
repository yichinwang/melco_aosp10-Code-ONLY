/**
 * @file DeleteDevicePopUpHandlerTest.java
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

import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;

import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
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
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, ScreenResolution.class})
public class DeleteDevicePopUpHandlerTest {

    DeleteDevicePopUpHandler mDeleteDevicePopUpHandler;

    @Mock
    Context mContext;

    @Mock
    IPopupServicePresenter mPopupServicePresenter;

    @Mock
    PopupServiceModel mPopupServiceModel;

    @Mock
    PhoneUtilities mPhoneUtilities;

    @Mock
    ScreenResolution mScreenResolution;

    @Mock
    PopupManager mPopupManager;

    @Mock
    Intent mIntent;

    @Mock
    IPhonePresenter mPhoneFragmentPresenter;

    DeleteDevicePopUpHandler.DeleteDevicePopUpReceiver mDeleteDevicePopUpReceiver;

    @Before
    public void setup() throws Exception {

        mContext = PowerMockito.mock(Context.class);

        suppress(methodsDeclaredIn(PendingIntent.class));

        PowerMockito.mockStatic(PopupServiceModel.class);
        mPopupServiceModel = PowerMockito.mock(PopupServiceModel.class);
        when(PopupServiceModel.getInstance(mContext)).thenReturn(mPopupServiceModel);

        PowerMockito.mockStatic(PhoneUtilities.class);
        mPhoneUtilities = PowerMockito.mock(PhoneUtilities.class);
        when(mPhoneUtilities.getScreenSize(mContext)).thenReturn(1);

        PowerMockito.mockStatic(ScreenResolution.class);
        mScreenResolution = PowerMockito.mock(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);

        PowerMockito.mockStatic(PopupManager.class);
        mPopupManager = PowerMockito.mock(PopupManager.class);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        mPhoneFragmentPresenter = PowerMockito.mock(PhoneFragmentPresenter.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        MockitoAnnotations.openMocks(this);
        mDeleteDevicePopUpHandler = new DeleteDevicePopUpHandler(mContext);
        mDeleteDevicePopUpReceiver = new DeleteDevicePopUpHandler.DeleteDevicePopUpReceiver();
    }

    @Test
    public void setLeastUsedDevice() {
        mDeleteDevicePopUpHandler.setLeastUsedDevice(true, "device");
    }

    @Test
    public void setLeastUsedDevice_null() {
        mDeleteDevicePopUpHandler.setLeastUsedDevice(true, null);
    }

    @Test
    public void showPopup() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field field = mDeleteDevicePopUpHandler.getClass().getDeclaredField("sPopupInstance");
        field.setAccessible(true);
        field.set(mDeleteDevicePopUpHandler, mPopupManager);



        Field fieldContext = mDeleteDevicePopUpHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeleteDevicePopUpHandler, mContext);

        Drawable drawable = PowerMockito.mock(Drawable.class);
        when(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Popup.IC_PHONE_GREY_80)).thenReturn(drawable);

        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Popup.IC_PHONE_GREY_80,
                "drawable",
                "hmi.common.resources")).thenReturn(1);

        mDeleteDevicePopUpHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_10_1_p() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);

        Field field = mDeleteDevicePopUpHandler.getClass().getDeclaredField("sPopupInstance");
        field.setAccessible(true);
        field.set(mDeleteDevicePopUpHandler, mPopupManager);

        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field fieldContext = mDeleteDevicePopUpHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeleteDevicePopUpHandler, mContext);

        Field fields = mDeleteDevicePopUpHandler.getClass().getDeclaredField("mScreenSize");
        fields.setAccessible(true);
        fields.set(mDeleteDevicePopUpHandler, 8);

        Drawable drawable = PowerMockito.mock(Drawable.class);
        when(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Popup.IC_PHONE_GREY_80)).thenReturn(drawable);

        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getIdentifier(PhoneDrawableConstants.Popup.IC_PHONE_GREY_80,
                "drawable",
                "hmi.common.resources")).thenReturn(1);

        Field fieldsmIsLeastUsedDevice = mDeleteDevicePopUpHandler.getClass().getDeclaredField("mIsLeastUsedDevice");
        fieldsmIsLeastUsedDevice.setAccessible(true);
        fieldsmIsLeastUsedDevice.set(mDeleteDevicePopUpHandler, true);

        when(PhoneUtilities.getResourceString(mContext, "phone_textview_delete_max_reached_device_popup_msg_text"))
                .thenReturn("aa");

        mDeleteDevicePopUpHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        Field fieldContext = mDeleteDevicePopUpHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeleteDevicePopUpHandler, null);

        mDeleteDevicePopUpHandler.showPopup(bundle);
    }

    @Test
    public void setDisplayPosition() throws Exception {
        Field fields = mDeleteDevicePopUpHandler.getClass().getDeclaredField("mScreenResolution");
        fields.setAccessible(true);
        fields.set(mDeleteDevicePopUpHandler, mScreenResolution);
        when(mScreenResolution.getScreenSize()).thenReturn(5);

        Field fieldContext = mDeleteDevicePopUpHandler.getClass().getDeclaredField("mContext");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeleteDevicePopUpHandler, mContext);

        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getInteger(anyInt())).thenReturn(1);

        mDeleteDevicePopUpHandler.setDisplayPosition();
    }

    @Test
    public void onListViewGetView() {
        mDeleteDevicePopUpHandler.onListViewGetView(1, 11, 1);
    }

    @Test
    public void onSeekBarProgressChanged() {
        mDeleteDevicePopUpHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void onStateChanged_show() {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);
        mDeleteDevicePopUpHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void onStateChanged() {
        mDeleteDevicePopUpHandler.onStateChanged(2, 1, 123);
    }


    @Test
    public void onPopupShowComplete() {
        mDeleteDevicePopUpHandler.onPopupShowComplete(11);
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.yes");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        mDeleteDevicePopUpReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field fieldContext = mDeleteDevicePopUpHandler.getClass().getDeclaredField("sReceiptNumber");
        fieldContext.setAccessible(true);
        fieldContext.set(mDeleteDevicePopUpHandler, 1);

        mDeleteDevicePopUpReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_null() throws Exception {
        mDeleteDevicePopUpReceiver.onReceive(mContext, null);
    }
}
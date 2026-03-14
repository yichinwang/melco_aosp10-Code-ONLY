/**
 * @file MaxFavoriteLimitPopupHandlerTest.java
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
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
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
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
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
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class})
public class MaxFavoriteLimitPopupHandlerTest {

    MaxFavoriteLimitPopupHandler mMaxFavoriteLimitPopupHandler;

    MaxFavoriteLimitPopupHandler.MaxFavoriteLimitPopupReceiver mMaxFavoriteLimitPopupReceiver;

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

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        mCallData = new CallData(2, "8787665544",
                4, "5", "91", true,
                true, true, true);

        MockitoAnnotations.openMocks(this);
        mMaxFavoriteLimitPopupHandler = new MaxFavoriteLimitPopupHandler(mContext);
        mMaxFavoriteLimitPopupReceiver = new MaxFavoriteLimitPopupHandler.MaxFavoriteLimitPopupReceiver();
    }

    @Test
    public void test_showPopup() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mMaxFavoriteLimitPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_8_4() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field fields = mMaxFavoriteLimitPopupHandler.getClass().getDeclaredField("mScreenSize");
        fields.setAccessible(true);
        fields.set(mMaxFavoriteLimitPopupHandler, 6);

        mMaxFavoriteLimitPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_popupPresenter_null() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field pp = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pp.setAccessible(true);
        pp.set(mMaxFavoriteLimitPopupHandler, null);

        Field fields = mMaxFavoriteLimitPopupHandler.getClass().getDeclaredField("mScreenSize");
        fields.setAccessible(true);
        fields.set(mMaxFavoriteLimitPopupHandler, 5);

        Resources resources = PowerMockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(resources);
        when(resources.getInteger(anyInt())).thenReturn(1);

        mMaxFavoriteLimitPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_Context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field contxt = mMaxFavoriteLimitPopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mMaxFavoriteLimitPopupHandler, null);

        mMaxFavoriteLimitPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_onPopupShowComplete() {
        mMaxFavoriteLimitPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_onListViewGetView() {
        mMaxFavoriteLimitPopupHandler.onListViewGetView(1,123,1);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mMaxFavoriteLimitPopupHandler.onSeekBarProgressChanged(1,1,1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mMaxFavoriteLimitPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mMaxFavoriteLimitPopupHandler, sReceiptCancelMap);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mMaxFavoriteLimitPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);


        mMaxFavoriteLimitPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {
        Field sReceiptNumber = mMaxFavoriteLimitPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mMaxFavoriteLimitPopupHandler, 5);

        Field pm = PopupBaseHandler.class.getDeclaredField("mPopupPresenter");
        pm.setAccessible(true);
        pm.set(mMaxFavoriteLimitPopupHandler, mPopupServicePresenter);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mMaxFavoriteLimitPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() throws Exception {
        mMaxFavoriteLimitPopupHandler.onStateChanged(6, 1, 123);
    }

    @Test
    public void test_onReceive_action_close() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mMaxFavoriteLimitPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mMaxFavoriteLimitPopupHandler, 5);

        mMaxFavoriteLimitPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_close_invalid_receipt() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone.close");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mMaxFavoriteLimitPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mMaxFavoriteLimitPopupHandler, -1);

        mMaxFavoriteLimitPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_action_default() throws Exception {
        Intent intent = new Intent("com.mitsubishielectric.ahu.app.phone");

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.getReceiptNumber(intent)).thenReturn(11);

        Field sReceiptNumber = mMaxFavoriteLimitPopupHandler.getClass().getDeclaredField("sReceiptNumber");
        sReceiptNumber.setAccessible(true);
        sReceiptNumber.set(mMaxFavoriteLimitPopupHandler, 5);

        mMaxFavoriteLimitPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_onReceive_null() throws Exception {
        Intent intent = null;

        mMaxFavoriteLimitPopupReceiver.onReceive(mContext, intent);
    }

    @Test
    public void test_private_method_dismissPopup() throws Exception {
        Method method = mMaxFavoriteLimitPopupHandler.getClass().getDeclaredMethod("dismissPopup");
        method.setAccessible(true);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(PopupManager.getInstance().cancel(123, true)).thenThrow(new RemoteException());
        method.invoke(mMaxFavoriteLimitPopupHandler);
    }

    @Test
    public void test_private_method_setRemoteViewText() throws Exception {
        Method method = mMaxFavoriteLimitPopupHandler.getClass().getDeclaredMethod("setRemoteViewText", RemoteViews.class);
        method.setAccessible(true);

        RemoteViews remoteViews = null;
        method.invoke(mMaxFavoriteLimitPopupHandler, remoteViews);
    }
}
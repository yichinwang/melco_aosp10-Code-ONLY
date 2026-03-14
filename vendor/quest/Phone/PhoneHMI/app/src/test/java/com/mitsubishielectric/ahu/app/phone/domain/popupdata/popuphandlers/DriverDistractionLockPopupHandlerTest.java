/**
 * @file DriverDistractionLockPopupHandlerTest.java
 * @brief Test class for NoProjectionDevicePopupHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Shanooj P P
 */
package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ISearchFragmentView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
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
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic", "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants",
        "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData", "android.os.Bundle"})
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({LogUtility.class, PopupManager.class, PopupServiceModel.class, PhoneUtilities.class, BidiFormatter.class,
        PendingIntent.class, PopupServicePresenter.class, PhoneFragmentPresenter.class, PhoneBookPresenter.class, DriverDistractionPresenter.class})
public class DriverDistractionLockPopupHandlerTest {

    DriverDistractionLockPopupHandler mDriverDistractionLockPopupHandler;

    DriverDistractionLockPopupHandler.DdlPopupReceiver mDdlPopupReceiver;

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
    IPhoneBookPresenter mPhoneBookPresenter;

    @Mock
    IDriverDistractionPresenter mDriverDistractionPresenter;

    @Mock
    ISearchFragmentView mSearchFragmentView;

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

        PowerMockito.mockStatic(PhoneBookPresenter.class);
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        when(PhoneBookPresenter.getInstance()).thenReturn(mPhoneBookPresenter);

        PowerMockito.mockStatic(DriverDistractionPresenter.class);
        mDriverDistractionPresenter = PowerMockito.mock(DriverDistractionPresenter.class);
        when(DriverDistractionPresenter.getInstance()).thenReturn(mDriverDistractionPresenter);

        mPopupServicePresenter = PopupServicePresenter.getInstance(mContext);

        mDriverDistractionLockPopupHandler = new DriverDistractionLockPopupHandler(mContext);
        mDdlPopupReceiver = new DriverDistractionLockPopupHandler.DdlPopupReceiver();
    }

    @Test
    public void test_showPopup() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mDriverDistractionLockPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_7_inch() {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(mPhoneUtilities.getScreenSize(mContext)).thenReturn(1);

        mDriverDistractionLockPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_context() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field contxt = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("mContext");
        contxt.setAccessible(true);
        contxt.set(mDriverDistractionLockPopupHandler, null);

        mDriverDistractionLockPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_showPopup_null_popupManager() throws Exception {
        Bundle bundle = PowerMockito.mock(Bundle.class);
        bundle.putInt(PhoneHmiConstants.KEY_POPUP_TYPE, 1);

        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Field contxt = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sPopupManager");
        contxt.setAccessible(true);
        contxt.set(mDriverDistractionLockPopupHandler, null);

        mDriverDistractionLockPopupHandler.showPopup(bundle);
    }

    @Test
    public void test_onListViewGetView() {
        mDriverDistractionLockPopupHandler.onListViewGetView(1, 1, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() {
        mDriverDistractionLockPopupHandler.onSeekBarProgressChanged(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_show() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mDriverDistractionLockPopupHandler, sReceiptCancelMap);

        Field sSource = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sSource");
        sSource.setAccessible(true);
        sSource.set(mDriverDistractionLockPopupHandler, "DDL_POPUP_FROM_SEARCH_FRAGMENT");

        Field sIsRestricted = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sIsRestricted");
        sIsRestricted.setAccessible(true);
        sIsRestricted.set(mDriverDistractionLockPopupHandler, true);

        Field sSearchDismissListener = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sSearchDismissListener");
        sSearchDismissListener.setAccessible(true);
        sSearchDismissListener.set(mDriverDistractionLockPopupHandler, mSearchFragmentView);

        mDriverDistractionLockPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_show_sSource() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mDriverDistractionLockPopupHandler, sReceiptCancelMap);

        Field sSource = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sSource");
        sSource.setAccessible(true);
        sSource.set(mDriverDistractionLockPopupHandler, "DDL_POPUP_FROM_SEARCH_FRAGMENT");

        Field sIsRestricted = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sIsRestricted");
        sIsRestricted.setAccessible(true);
        sIsRestricted.set(mDriverDistractionLockPopupHandler, false);

        mDriverDistractionLockPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_show_not_ddlp() throws Exception {
        ConcurrentHashMap<Integer, Integer> popupList = new ConcurrentHashMap<>();
        when(PhoneFragmentPresenter.getInstance().getPopupList()).thenReturn(popupList);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();
        sReceiptCancelMap.put(123, "abcd");
        Field rcm = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sReceiptCancelMap");
        rcm.setAccessible(true);
        rcm.set(mDriverDistractionLockPopupHandler, sReceiptCancelMap);

        Field sSource = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sSource");
        sSource.setAccessible(true);
        sSource.set(mDriverDistractionLockPopupHandler, "not ddlp");

        mDriverDistractionLockPopupHandler.onStateChanged(0, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose() throws Exception {

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mDriverDistractionLockPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose_ddl_popup() throws Exception {

        Field sSource = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sSource");
        sSource.setAccessible(true);
        sSource.set(mDriverDistractionLockPopupHandler, "DDL_POPUP_FROM_SEARCH_FRAGMENT");

        Field sIsRestricted = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sIsRestricted");
        sIsRestricted.setAccessible(true);
        sIsRestricted.set(mDriverDistractionLockPopupHandler, true);

        Field sSearchDismissListener = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sSearchDismissListener");
        sSearchDismissListener.setAccessible(true);
        sSearchDismissListener.set(mDriverDistractionLockPopupHandler, mSearchFragmentView);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mDriverDistractionLockPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_dispose_ddl_popup_null() throws Exception {

        Field sSource = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sSource");
        sSource.setAccessible(true);
        sSource.set(mDriverDistractionLockPopupHandler, "DDL_POPUP_FROM_SEARCH_FRAGMENT");

        Field sIsRestricted = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sIsRestricted");
        sIsRestricted.setAccessible(true);
        sIsRestricted.set(mDriverDistractionLockPopupHandler, false);

        Field sSearchDismissListener = mDriverDistractionLockPopupHandler.getClass().getDeclaredField("sSearchDismissListener");
        sSearchDismissListener.setAccessible(true);
        sSearchDismissListener.set(mDriverDistractionLockPopupHandler, mSearchFragmentView);

        ConcurrentHashMap<Integer, String> receiptCancelMap = new ConcurrentHashMap<>();
        receiptCancelMap.put(123, "abcd");
        when(mPopupServicePresenter.getReceiptCancelMapList()).thenReturn(receiptCancelMap);

        mDriverDistractionLockPopupHandler.onStateChanged(2, 1, 123);
    }

    @Test
    public void test_onStateChanged_invalid() throws Exception {


        mDriverDistractionLockPopupHandler.onStateChanged(4, 1, 123);
    }

    @Test
    public void test_onPopupShowComplete() {
        mDriverDistractionLockPopupHandler.onPopupShowComplete(123);
    }

    @Test
    public void test_onDdStateChanged() {
        mDriverDistractionLockPopupHandler.onDdStateChanged(1, 1);
    }

    @Test
    public void test_onDdStateChanged_not_restricted() {
        mDriverDistractionLockPopupHandler.onDdStateChanged(1, 0);
    }

    @Test
    public void test_onReceive_action_yes() throws Exception {
        Intent intent = new Intent("ACTION_DDL_BUTTON_CLICK_OK");

        mDdlPopupReceiver.onReceive(mContext, intent);
    }
}
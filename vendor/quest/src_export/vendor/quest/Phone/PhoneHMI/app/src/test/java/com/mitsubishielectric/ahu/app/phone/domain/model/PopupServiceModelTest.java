/**
 * @file      PopupServiceModelTest.java
 * @brief     Test class for PopupServiceModel class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chinchu Jose A
 */
package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;

/*
 *@brief   This class is for JUNIT testcases of  PopupServiceModel.
 */
@Config(manifest = Config.NONE)
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({PhoneFragmentPresenter.class, PhoneBaseModel.class,ExtSrvManager.class, PopupManager.class, PopupServiceModel.class})
public class PopupServiceModelTest {

//    /**
//     * Instance of PowerMockRule.
//     */
//    @Rule
//    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of mPopupServiceModel
     */

    private IPopupServiceModel mPopupServiceModel;

    /**
     * Instance of mPopupServiceModel
     */
    private PhoneBaseModel mPhoneBaseModel;

    /**
     * Instance of PopupManager
     */
    private PopupManager mPopupManager;

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of intent
     */

    private Intent mIntent;

    /**
     * List of pending Popup requests.
     */
    private CopyOnWriteArrayList<PopupObject> mPopupRequestList = new CopyOnWriteArrayList<>();

    /**
     * Instance of PopupManager
     */
    PopupObject mPopupObject;

    /**
     * Instance of ExtSrvManager
     */
    ExtSrvManager mExtSrvManager;

    /**
     * Instance of collection of popupList
     */
    ConcurrentHashMap<Integer, Integer> mPopupList=new ConcurrentHashMap<>();

    /**
     * Represents the device id.
     */
    private String mDeviceId = "TestDeviceId";

    /**
     * Instance of collection of PhoneFragmentPresenter
     */
    @Mock
    PhoneFragmentPresenter mPhoneFragmentPresenter;

    /**
     * @brief Method to set value to private fields in PopupServiceModel
     * @param fieldName: Name of the field
     * @param value: Value for the field
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mPopupServiceModel.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mPopupServiceModel, value);

    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = PopupServiceModel.class.getDeclaredMethod("setListener", Context.class);
        method.setAccessible(true);
        method.invoke(mPopupServiceModel, mock(Context.class));
    }
    /**
     * @brief method used to set all object
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.suppress(constructor(PopupServiceModel.class));
        MockitoAnnotations.initMocks(this);
        mPopupObject = mock(PopupObject.class);
        mPhoneFragmentPresenter = mock(PhoneFragmentPresenter.class);
        PowerMockito.mockStatic(PhoneFragmentPresenter.class);
        when(PhoneFragmentPresenter.getInstance()).thenReturn(mPhoneFragmentPresenter);
        mExtSrvManager = mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        mPopupManager = mock(PopupManager.class);
//        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(mPopupList);
//        when(mPopupObject.getPopupId()).thenReturn(1);
        PopupHandlerListener popupHandlerListener = mock(PopupHandlerListener.class);
//        when(mPopupObject.getPopupHandlerLister()).thenReturn(popupHandlerListener);
        mPhoneBaseModel = mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(mPhoneBaseModel);
        mPopupServiceModel = PopupServiceModel.getInstance(mContext);
        setPrivateField("mPopupManager", mPopupManager);
        mIntent = new Intent();
    }

    /**
     * @brief Test function used to  test getReceiptCancelMapList
     */
    @Test
    public void test_getReceiptCancelMapList() throws Exception {
        mPopupServiceModel.getReceiptCancelMapList();
    }

    /**
     * @brief Test function used to  test setReceiptCancelMapList
     */
    @Test
    public void test_setReceiptCancelMapList() throws Exception {
        mPopupServiceModel.setReceiptCancelMapList(null);
    }

    /**
     * @brief Test function used to  test clearPairingPopupId
     */
    @Test
    public void test_clearPairingPopupId() throws Exception {
        mPopupList.put(1, 1);
        setPrivateField("mPairingPopupStatusList",mPopupList);
        mPopupServiceModel.clearPairingPopupId(1,1);
    }

    /**
     * @brief Test function used to test setPopupServiceBinder method.
     */
    @Test
    public void test_setPopupServiceBinder() throws Exception {
        PowerMockito.mockStatic(PopupManager.class);
        IBinder binder = mock(IBinder.class);
//        PowerMockito.doNothing().when(PopupManager.setBinder(binder));
        mPopupServiceModel.setPopupServiceBinder(mContext, binder);
    }

    /**
     * @brief Test function used to test setPopupServiceBinder method when binder is null
     */
    @Test
    public void test_setPopupServiceBinderNull() throws Exception {
        mPopupServiceModel.setPopupServiceBinder(mContext, null);
    }
    /**
     * @brief Test function used to  test CancelPopup
     */
    @Test
    public void test_cancelPopup() throws Exception {
        boolean result = mPopupServiceModel.cancelPopup(0);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to  test cancelAllPairingPopups
     */
    @Test
    public void test_cancelAllPairingPopups() throws Exception {
        mPopupList.put(1, 1);
        setPrivateField("mPairingPopupStatusList",mPopupList);
//        when(mPopupManager.cancel(1,true)).thenReturn(true);
        boolean result = mPopupServiceModel.cancelAllPairingPopups();
        Assert.assertEquals(false,result);

    }

    /**
     * @brief Test function used to  test cancelAllPopups
     */
    @Test
    public void test_cancelAllPopups() throws Exception {
        mPopupList.put(1, 1);
        setPrivateField("mPopupStatusList",mPopupList);
//        when(mPopupManager.cancel(1,true)).thenReturn(true);
        mPopupServiceModel.cancelAllPopups();
    }

    /**
     * @brief Test function used to  test CancelPopup
     */
    @Test
    public void test_showPopup() throws Exception {
        mPopupRequestList.add(mPopupObject);
        setPrivateField("mPopupRequestList",mPopupRequestList);
        int result = mPopupServiceModel.showPopup(mPopupObject);
        setPrivateField("mPopupBindStatus", true);
        mPopupServiceModel.showPopup(mPopupObject);
        mPopupList.put(1, 1);
//        when(mPhoneFragmentPresenter.getPopupList()).thenReturn(mPopupList);
        mPopupServiceModel.showPopup(mPopupObject);
        setPrivateField("mPairingPopupStatusList",mPopupList);
//        when(mPopupObject.getPairingSequencePopupStatus()).thenReturn(true);
        mPopupServiceModel.showPopup(mPopupObject);

    }

    /**
     * @brief Test function used to test UpdatePopup
     */
    @Test
    public void test_updatePopup() throws Exception {
        setPrivateField("mPopupManager", null);
        ExtPopupUpdateInfo extPopupUpdateInfo = mock(ExtPopupUpdateInfo.class);
//        when(mPopupManager.update(0, extPopupUpdateInfo)).thenReturn(true);
        boolean result = mPopupServiceModel.updatePopup(0, extPopupUpdateInfo);
        setPrivateField("mPopupManager", mPopupManager);
        result = mPopupServiceModel.updatePopup(0, extPopupUpdateInfo);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to get status of pairing popup with popup list empty.
     */
    @Test
    public void test_getPairingPopupShowStatusListEmpty() {
        mPopupServiceModel.getPairingPopupShowStatus();
    }

    /**
     * @brief Test function used to get status of pairing popup with popup list not empty.
     */
    @Test
    public void test_getPairingPopupShowStatusListNotEmpty() throws Exception {
        mPopupList.put(1, 1);
        setPrivateField("mPairingPopupStatusList",mPopupList);
        mPopupServiceModel.getPairingPopupShowStatus();
    }

    /**
     * @brief Private method to create innerclass object for PopupServiceModel
     */

    private Object PopupServiceModel_PopupServiceConnection() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.domain.model.PopupServiceModel$PopupServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PopupServiceModel.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPopupServiceModel);
    }


    /**
     * @brief Test case to invoked the onServiceconnected method f
     */

    @Test

    public void test_serviceConnected() throws Exception {
        Object popupServiceConnection = PopupServiceModel_PopupServiceConnection();
        Method mMethod = popupServiceConnection.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        IBinder iBinder = mock(IBinder.class);
        mMethod.invoke(popupServiceConnection, null, iBinder);

    }


    /**
     * @brief   Test case to invoked the onServiceDisconnected method .
     */

    @Test
    public void test_serviceDisconnected() throws Exception {
        Object popupServiceConnection = PopupServiceModel_PopupServiceConnection();
        Method mMethod = popupServiceConnection.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        ComponentName componentName = ComponentName.createRelative("com.mitsubishielectric.ahu.app.phone","PopupServiceConnection");
        mMethod.invoke(popupServiceConnection, componentName);

    }


    /**
     * @brief   Test case to invoked the checkPendingPopups method .
     */

    @Test
    public void test_checkPendingPopups() throws Exception {
        mPopupRequestList.add(mPopupObject);
        setPrivateField("mPopupRequestList",mPopupRequestList);
        Object popupServiceConnection = PopupServiceModel_PopupServiceConnection();
        Method mMethod = popupServiceConnection.getClass().getDeclaredMethod("checkPendingPopups");
        mMethod.setAccessible(true);
        mMethod.invoke(popupServiceConnection);

    }

    /**
     * @brief Test function used to  test setShownDeviceDataMapList method .
     */
    @Test
    public void test_setShownDeviceDataMapList() throws Exception {
        mPopupServiceModel.setShownDeviceDataMapList(mDeviceId, "s");
    }

    /**
     * @brief Test function used to  test removeShownDeviceDataMapList method .
     */
    @Test
    public void test_removeShownDeviceDataMapList() throws Exception {
        mPopupServiceModel.removeShownDeviceDataMapList(mDeviceId);
    }

    /**
     * @brief Test method used  test isSamePopupShown method .
     */
    @Test
    public void test_isSamePopupShown() throws Exception {
        Bundle bundle = new Bundle();
        mPopupServiceModel.isSamePopupShown(bundle);
    }

    /**
     * @brief Testcase that test registerEsmFwReceiver method.
     */
    @Test
    public void test_registerEsmFwReceiver() throws Exception {
        Method privateMethod = mPopupServiceModel.getClass().
                getDeclaredMethod("registerEsmFwReceiver");
        privateMethod.setAccessible(true);
        setPrivateField("mContext", mContext);
        privateMethod.invoke(mPopupServiceModel);
    }

    /**
     * @brief Testcase that test unRegisterEsmFwReceiver method.
     */
    @Test
    public void test_unRegisterEsmFwReceiver() throws Exception {
        Method privateMethod = mPopupServiceModel.getClass().
                getDeclaredMethod("unRegisterEsmFwReceiver");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPopupServiceModel);
    }

    /**
     * @brief Testcase that test fwServiceCrashReceiver method.
     */
    @Test
    public void test_fwServiceCrashReceiver() throws Exception {
        Method privateMethod = mPopupServiceModel.getClass().
                getDeclaredMethod("fwServiceCrashReceiver", Intent.class);
        privateMethod.setAccessible(true);
        mIntent.putExtra("com.mitsubishielectric.ahu.fw.popupservice", "");
        privateMethod.invoke(mPopupServiceModel, mIntent);
    }

    /**
     * @brief Testcase that test onReceive of mEsmBroadcastReceiver.
     */
    @Test
    public void test_onReceive_esmBroadcastReceiver() throws Exception {
        Field privateField = mPopupServiceModel.getClass()
                .getDeclaredField("mEsmBroadcastReceiver");
        privateField.setAccessible(true);
        privateField.set(mPhoneBaseModel, mock(BroadcastReceiver.class));
        Object fieldValue = privateField.get(mPopupServiceModel);
        Method mMethod = fieldValue.getClass().getDeclaredMethod("onReceive", Context.class,
                Intent.class);
        mIntent.putExtra("com.mitsubishielectric.ahu.fw.popupservice", "");
        mMethod.invoke(fieldValue, mContext, mIntent);
    }
}


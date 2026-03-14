/**
 * @file EngModeListModelTest.java
 * @brief This file contains test implementation of EngModeListModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static junit.framework.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Handler;
import android.os.Looper;

import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.components.UsbBroadcastManager;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeDataSource;
import com.mitsubishielectric.ahu.app.engmode.presentation.presenter.EngModeListPresenter;
import com.mitsubishielectric.ahu.app.engmode.presentation.view.EngModeListFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.reflect.Whitebox;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;

/**
 * @brief Test for EngModeListModel class.
 */
@RunWith(RobolectricTestRunner.class)
@PrepareForTest({EngModeListModel.class, EngModeDataSource.class,
        UsbBroadcastManager.class, LogUtility.class})
public class EngModeListModelTest {

    /**
     * Variable to hold invalid engMode index.
     */
    private static final int INVALID_LIST_INDEX = -1;
    /**
     * Variable to hold invalid engMode index.
     */
    private static final int VALID_LIST_INDEX = 1;
    /**
     * variable to store mock object of EngModeListModel.
     * variable to store mock object of EngModeListModel.
     */
    @Mock
    EngModeListModel mEngModeListModel;
    /**
     * Instance to store mock object of EngModeDataStub.
     */
    @Mock
    EngModeDataSource mEngModeDataStub;
    /**
     * Instance to store mock object of EngModePropertyPool.
     */
    @Mock
    EngModePropertyPool mEngModePropertyPool;
    @Mock
    LogUtility mlogUtility;
    /**
     * Instance to store mock object of EngModeProperty.
     */
    @Mock
    EngModeProperty mChangedEngModeId;
    /**
     * Instance of IEngModeListModelNotify denoting EngModeMainPresenter.
     */
    @Mock
    IEngModeListModelNotify mEngModeMainPresenter;
    /**
     * Instance of UsbBroadcastManager
     */
    @Mock
    UsbBroadcastManager mUsbBroadcastManager;

    /**
     * Instance of FragmentActivity
     */
    @Mock
    FragmentActivity mFragmentActivity;

    /**
     * Instance of Handler
     */
    @Mock
    Handler mHandler;

    /**
     * Instance of TimerToWait
     */
    Object mTimerToWaitObject;
    /**
     * Instance of EngModeProperty denoting EngMode View.
     */
    @Mock
    private EngModeProperty mEngModeView;
    /**
     * Instance of EngModeProperty denoting EngMode ID.
     */
    @Mock
    private EngModeProperty mEngModeId;
    /**
     * Variable to hold invalid engMode index.
     */
    private boolean mUsbDetachedStatus = false;

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mEngModeListModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mEngModeListModel, value);
    }

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {

        MockitoAnnotations.initMocks(this);
        suppress(constructor(EngModeDataSource.class));
        mHandler = new Handler(Looper.getMainLooper());
        mEngModeListModel = new EngModeListModel(mFragmentActivity);
        mTimerToWaitObject = setField("mTimerToWait");
        Whitebox.setInternalState(mEngModeListModel, "mEngModeView", mEngModeView);
        Whitebox.setInternalState(mEngModeListModel, "mUsbBroadcastManager", mUsbBroadcastManager);
        Whitebox.setInternalState(mEngModeListModel, "mEngModeMainPresenter", mEngModeMainPresenter);

    }

    /**
     * Method to setField.
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = mEngModeListModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mEngModeListModel);
    }

    /**
     * Method to setPrivateMethod.
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mEngModeListModel.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mEngModeView = null;
        mEngModeListModel = null;
        mEngModeDataStub = null;
        mEngModeId = null;
    }

    /**
     * Method to test updateEngModeDetails.
     */
    @Test
    public void test_updateEngModeDetails_valid() throws NoSuchFieldException, IllegalAccessException {
        int index = VALID_LIST_INDEX;
        mEngModeListModel = new EngModeListModel(null);
        Field field3 = mEngModeListModel.getClass().getDeclaredField("mEngModeView");
        field3.setAccessible(true);
        field3.set(mEngModeListModel, mEngModeView);
        mEngModeListModel.updateEngModeDetails(index);
        verify(mEngModeView, times(1)).setPropertyData(EngModeHmiConstants
                .EngModeViewId.ENG_MODE_DETAIL_LIST_VIEW);
    }

    /**
     * Method to test updateEngModeDetails.
     */
    @Test
    public void test_updateEngModeDetails_invalid() throws NoSuchFieldException, IllegalAccessException {
        int index = INVALID_LIST_INDEX;
        mEngModeListModel.updateEngModeDetails(index);

    }

    /**
     * Method to test getActiveEngModeId.
     */
    @Test
    public void test_getActiveEngModeId() throws NoSuchFieldException, IllegalAccessException {
        mEngModeListModel = new EngModeListModel(null);
        Field field1 = mEngModeListModel.getClass().getDeclaredField("mChangedEngModeId");
        field1.setAccessible(true);
        field1.set(mEngModeListModel, mChangedEngModeId);
        Field field2 = mEngModeListModel.getClass().getDeclaredField("mEngModeId");
        field2.setAccessible(true);
        field2.set(mEngModeListModel, mEngModeId);
        Field field3 = mEngModeListModel.getClass().getDeclaredField("mEngModeView");
        field3.setAccessible(true);
        field3.set(mEngModeListModel, mEngModeView);
        when(mEngModeView.getPropertyData()).thenReturn(0);
        when(mEngModeId.getPropertyData()).thenReturn(0);
        when(mChangedEngModeId.getPropertyData()).thenReturn(0);
        int result = mEngModeListModel.getActiveEngModeId();
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test getEngModeMainList.
     */
    @Test
    public void test_getEngModeMainList() throws NoSuchFieldException, IllegalAccessException {
        suppress(constructor(EngModeDataSource.class));
        mEngModeListModel = new EngModeListModel(null);
        Field field3 = mEngModeListModel.getClass().getDeclaredField("mEngModeDataStub");
        field3.setAccessible(true);
        field3.set(mEngModeListModel, mEngModeDataStub);
        assertNotNull(mEngModeListModel.getEngModeMainList());
        verify(mEngModeDataStub, times(1))
                .getEngModeMainList();
    }

    /**
     * Method to test isUsbAvailable.
     */
    @Test
    public void test_isUsbAvailable() throws Exception {
        suppress(constructor(EngModeDataSource.class));
        mEngModeListModel = new EngModeListModel(null);
        Field field3 = mEngModeListModel.getClass().getDeclaredField("mUsbBroadcastManager");
        field3.setAccessible(true);
        field3.set(mEngModeListModel, mUsbBroadcastManager);
        when(mUsbBroadcastManager.isUsbAvailable(any())).thenReturn(true);
        boolean result = mEngModeListModel.isUsbAvailable();
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test startObserving.
     */
    @Test
    public void test_startObserving() throws Exception {
        suppress(constructor(EngModeDataSource.class));
        mEngModeListModel = new EngModeListModel(null);
        Field field3 = mEngModeListModel.getClass().getDeclaredField("mEngModeView");
        field3.setAccessible(true);
        field3.set(mEngModeListModel, mEngModeView);
        when(mEngModeView.registerObserver(any())).thenReturn(true);
        when(mEngModeId.registerObserver(any())).thenReturn(true);
        when(mChangedEngModeId.registerObserver(any())).thenReturn(true);
        mEngModeListModel.startObserving();
    }

    /**
     * Method to test stopObserving.
     */
    @Test
    public void test_stopObserving() throws Exception {
        suppress(constructor(EngModeDataSource.class));
        mEngModeListModel = new EngModeListModel(null);
        Field field3 = mEngModeListModel.getClass().getDeclaredField("mEngModeView");
        field3.setAccessible(true);
        field3.set(mEngModeListModel, mEngModeView);
        when(mEngModeView.unRegisterObserver(any())).thenReturn(true);
        when(mEngModeId.unRegisterObserver(any())).thenReturn(true);
        when(mChangedEngModeId.unRegisterObserver(any())).thenReturn(true);
        mEngModeListModel.stopObserving();
    }

    /**
     * Method to test addPresenterListener.
     */
    @Test
    public void test_addPresenterListener() throws Exception {
        mEngModeListModel.addPresenterListener(new EngModeListPresenter(new EngModeListFragment(), null));
    }

    /**
     * Method to test addPresenterListener with null.
     */
    @Test
    public void test_addPresenterListener_null() throws Exception {
        mEngModeListModel.addPresenterListener(null);
    }

    /**
     * Method to test registerUsbreceiver.
     */
    @Test
    public void test_registerUsbreceiver() {
        suppress(PowerMockito.method(UsbBroadcastManager.class,
                "registerUsbDettachReceiver"));
        suppress(PowerMockito.method(UsbBroadcastManager.class,
                "registerUsbAttachReceiver"));
        mEngModeListModel.registerUsbreceiver();
    }

    /**
     * Method to test unregisterUsbreceiver.
     */
    @Test
    public void test_unregisterUsbreceiver() throws Exception {
        mEngModeListModel.unregisterUsbreceiver();
    }

    /**
     * Method to test notifyUsbStatus.
     */
    @Test
    public void test_notifyUsbStatus() throws Exception {
        boolean usbDetachedStatus = true;
        Whitebox.setInternalState(mEngModeListModel, "mUsbBroadcastManager", mUsbBroadcastManager);
        Whitebox.setInternalState(mEngModeListModel, "mEngModeMainPresenter", mEngModeMainPresenter);
        int propertyUsbCeId = EngModeHmiConstants.EngModeMainList.USB_INFORMATION_DEVICE_STATUS;
        when(mEngModePropertyPool.getEngModeDetailList()).thenReturn(Collections.<EngModeListItem>singletonList(null));
        when(mUsbBroadcastManager.getUsbDeviceInfo(any()))
                .thenReturn(Arrays.<EngModeAppListItem>asList(new EngModeAppListItem("mPropertyName",
                        "mPropertyValue")));
        mEngModeListModel.notifyUsbStatus(usbDetachedStatus);
    }

    /**
     * Method to test notifyUsbStatus.
     */
    @Test
    public void test_notifyUsbStatus_else() {
        Whitebox.setInternalState(mEngModeListModel, "mUsbBroadcastManager", mUsbBroadcastManager);
        Whitebox.setInternalState(mEngModeListModel, "mUsbDetachedStatus", false);
        mEngModeListModel.notifyUsbStatus(false);

    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        mEngModeListModel.notifyPropertyChange(0, 0);
    }

    /**
     * Method to test downloadOrRestoreDataToUsb.
     */
    @Test
    public void test_downloadOrRestoreDataToUsb_download_userdata() throws Exception {
        Whitebox.setInternalState(mEngModeListModel, "mEngModeMainPresenter", mEngModeMainPresenter);
        int propertyId = EngModeHmiConstants.EngModeMainList.DOWNLOAD_USER_DATA;
        mEngModeListModel.downloadOrRestoreDataToUsb(propertyId, "propertyValue");
    }

    /**
     * Method to test downloadOrRestoreDataToUsb.
     */
    @Test
    public void test_downloadOrRestoreDataToUsb_default() throws Exception {
        Whitebox.setInternalState(mEngModeListModel, "mEngModeMainPresenter", mEngModeMainPresenter);
        int propertyId = EngModeHmiConstants.EngModeMainList.USB_INFORMATION;
        mEngModeListModel.downloadOrRestoreDataToUsb(propertyId, "propertyValue");
    }

    /**
     * Method to test downloadOrRestoreDataToUsb.
     */
    @Test
    public void test_downloadOrRestoreDataToUsb_restore_user_data() throws Exception {
        int propertyId = EngModeHmiConstants.EngModeMainList.RESTORE_USER_DATA;
        EngModeListModel engModeDetailModel = new EngModeListModel(new FragmentActivity());
        EngModeListModel spy = PowerMockito.spy(engModeDetailModel);
        spy.downloadOrRestoreDataToUsb(propertyId, "propertyValue");
    }

    /**
     * Method to test downloadOrRestoreDataToUsb.
     */
    @Test
    public void test_downloadOrRestoreDataToUsb_default_() throws Exception {
        int propertyId = -1;
        mEngModeListModel.downloadOrRestoreDataToUsb(propertyId, "propertyValue");
    }

    /**
     * Method to test updateDisplayToast.
     */
    @Test
    public void test_updateDisplayToast() throws Exception {
        suppress(PowerMockito.method(mEngModeListModel.getClass(), "unregisterUsbreceiver"));
        mEngModeListModel.addPresenterListener(mEngModeMainPresenter);

        Field field3 = mEngModeListModel.getClass().getDeclaredField("mNextWriteStatus");
        field3.setAccessible(true);
        field3.setInt(mEngModeListModel, EngModeHmiConstants.WriteStatus.WRITE_USER_PROFILE);
        mEngModeListModel.updateDisplayToast();
        verify(mEngModeMainPresenter, times(1))
                .displayToast(EngModeHmiConstants.USER_DATA_MSG
                        + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
    }

    /**
     * Method to test updateDisplayToast.
     */
    @Test
    public void test_updateDisplayToast_restore_user_setting_data() throws Exception {
        suppress(PowerMockito.method(mEngModeListModel.getClass(), "unregisterUsbreceiver"));
        mEngModeListModel.addPresenterListener(mEngModeMainPresenter);
        Field field3 = mEngModeListModel.getClass().getDeclaredField("mNextWriteStatus");
        field3.setAccessible(true);
        field3.setInt(mEngModeListModel, EngModeHmiConstants.WriteStatus.RESTORE_USER_SETTING_DATA);
        mEngModeListModel.updateDisplayToast();
        verify(mEngModeMainPresenter, times(1))
                .displayToast(EngModeHmiConstants.USER_DATA_MSG
                        + EngModeHmiConstants.ENGMODE_RESTORE_FAILED);
    }

    /**
     * Method to test readUserDataFromUsb.
     */
    @Test
    public void test_readUserDataFromUsb() throws Exception {
        String result = mEngModeListModel.readUserDataFromUsb("downloadUserdataString");
        Assert.assertEquals("no file found", result);
    }

    /**
     * Method to test updateData.
     */
    @Test
    public void test_updateData() throws Exception {
        Whitebox.invokeMethod(mEngModeListModel, "updateData",
                EngModeHmiConstants.EngModeMainList.USB_INFORMATION_DEVICE_STATUS,
                EngModeHmiConstants.ENGMODE_STATUS_CONNECTED);
    }

    /**
     * Method to test restoreDataAfterDelay.
     */
    @Test
    public void test_restoreDataAfterDelay() throws Exception {
        Whitebox.setInternalState(mEngModeListModel, "mEngModeMainPresenter", mEngModeMainPresenter);
        Whitebox.setInternalState(mEngModeListModel, "mUsbDetachedStatus", false);
        Whitebox.invokeMethod(mEngModeListModel, "restoreDataAfterDelay");
    }

    /**
     * Method to test createFileAnWriteData.
     */
    @Test
    public void test_createFileAnWriteData() throws Exception {
        Whitebox.invokeMethod(mEngModeListModel, "createFileAnWriteData", "file", "msg");
    }

    /**
     * Method to test createFileForUserProfileData.
     */
    @Test
    public void test_createFileForUserProfileData() throws Exception {
        Whitebox.setInternalState(mEngModeListModel, "mUsbDetachedStatus", false);
        Whitebox.setInternalState(mEngModeListModel, "mEngModeMainPresenter", mEngModeMainPresenter);
        Whitebox.invokeMethod(mEngModeListModel, "createFileForUserProfileData");
    }

    /**
     * Method to test createFileForUserSettingsData.
     */
    @Test
    public void test_createFileForUserSettingsData() throws Exception {
        Whitebox.setInternalState(mEngModeListModel, "mEngModeMainPresenter", mEngModeMainPresenter);
        Whitebox.invokeMethod(mEngModeListModel, "createFileForUserSettingsData");
    }

    /**
     * Method to test run.
     */
    @Test
    public void test_run() throws Exception {
        Whitebox.setInternalState(mEngModeListModel, "mUsbDetachedStatus", false);
        int[] i = new int[]{
                EngModeHmiConstants.WriteStatus.WRITE_USER_PROFILE,
                EngModeHmiConstants.WriteStatus.WRITE_USER_SETTING,
        };
        for (int in : i) {
            Whitebox.setInternalState(mEngModeListModel, "mNextWriteStatus", in);
            Whitebox.setInternalState(mEngModeListModel, "mEngModeMainPresenter", mEngModeMainPresenter);
            Whitebox.invokeMethod(mEngModeListModel, "createFileForUserSettingsData");
            Whitebox.invokeMethod(mTimerToWaitObject, "run");
        }
    }

}
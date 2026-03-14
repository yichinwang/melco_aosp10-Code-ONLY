/**
 * @file EngModeDetailModelTest.java
 * @brief This file contains test implementation of EngModeDetailModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import com.android.internal.app.LocalePicker;
import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.components.UsbBroadcastManager;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeDataSource;
import com.mitsubishielectric.ahu.app.engmode.external.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.engmode.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.ENetPath;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

/**
 * @brief Test for EngModeDetailModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({EngModeInterfaceManager.class, EngModeDetailModel.class, EngModeDataSource.class,
        ExternalInputKeyServiceInterfaceManager.class, IsmManager.class, Looper.class, Bundle.class, Message.class})
public class EngModeDetailModelTest {

    /**
     * Variable to hold invalid engMode Id.
     */
    private static final int INVALID_ENGMODE_ID = -1;

    /**
     * Variable for valid engMode id.
     */
    private static final int VALID_ENGMODE_ID = EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION;

    /**
     * Variable to hold usb folder
     */
    private final String mUsbFolder = "";

    /**
     * variable to store mock object of EngModeDetailModel.
     */
    EngModeDetailModel mEngModeDetailModel;

    @Mock
    EngModeDataSource engModeDataSource;
    /**
     * variable to store mock object of EngModeProperty.
     */

    @Mock
    EngModeProperty mEngModeView;

    /**
     * variable to store mock object of EngModeProperty.
     */
    @Mock
    EngModeProperty mEngModeId;

    /**
     * variable to store mock object of EngModeProperty.
     */
    @Mock
    EngModeProperty mChangedEngModeId;

    /**
     * variable to store mock object of EngModeInterfaceManager.
     */
    EngModeInterfaceManager mEngModeInterfaceManager;

    /**
     * variable to store mock object of IEngModeDetailModelNotify.
     */
    @Mock
    IEngModeDetailModelNotify mEngModeDetailPresenter;

    /**
     * variable to store mock object of UsbBroadcastManager.
     */
    @Mock
    UsbBroadcastManager mUsbBroadcastManager;

    /**
     * variable to store mock object of EngModeDataSource.
     */
    @Mock
    EngModeDataSource mEngModeDataStub;

    /**
     * variable to store mock object of AvailabilityChangeListener.
     */
    Object mAvailabilityChangeListenerObject;

    /**
     * variable to store mock object of EAvailabilityType.
     */
    EAvailabilityType eAvailabilityType;

    /**
     * variable to store mock object of TimerToWait.
     */
    Object mTimerToWaitObject;

    /**
     * Variable for ENetPath
     */
    ENetPath eNetPath;

    /**
     * Variable for Looper
     */
    @Mock
    Looper mLooper;

    /**
     * Variable for Context
     */
    @Mock
    private Context mContext;

    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.suppress(MemberMatcher.constructor(EngModeInterfaceManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(EngModeDataSource.class));
        PowerMockito.mockStatic(Looper.class);
        when(Looper.getMainLooper()).thenReturn(mLooper);
        mEngModeDetailModel = new EngModeDetailModel();
        mEngModeInterfaceManager = EngModeInterfaceManager.getInstance();
        mAvailabilityChangeListenerObject = setField("mAvailabilityChangeListener");
        mTimerToWaitObject = setField("mTimerToWait");
        Whitebox.setInternalState(mEngModeDetailModel, "mUsbBroadcastManager", mUsbBroadcastManager);
        Whitebox.setInternalState(mEngModeDetailModel, "mEngModeDetailPresenter", mEngModeDetailPresenter);
        Whitebox.setInternalState(mEngModeDetailModel, "mChangedEngModeId", mChangedEngModeId);
        Whitebox.setInternalState(mEngModeDetailModel, "mEngModeView", mEngModeView);
        Whitebox.setInternalState(mEngModeDetailModel, "mEngModeDataStub", mEngModeDataStub);
        Whitebox.setInternalState(mEngModeDetailModel, "mUsbBroadcastManager", mUsbBroadcastManager);
    }

    /**
     * Method to startObserving.
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = mEngModeDetailModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mEngModeDetailModel);
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mEngModeView = null;
        mEngModeDetailModel = null;
        mEngModeId = null;
        mChangedEngModeId = null;
        mEngModeDetailPresenter = null;
    }

    /**
     * Method to test startObserving.
     */
    @Test
    public void test_startObserving() throws Exception {
        ExternalInputKeyServiceInterfaceManager externalInputKeyServiceInterfaceManager
                = mock(ExternalInputKeyServiceInterfaceManager.class);
        PowerMockito.whenNew(ExternalInputKeyServiceInterfaceManager.class).withNoArguments()
                .thenReturn(externalInputKeyServiceInterfaceManager);
        IsmManager ismManager = mock(IsmManager.class);
        mEngModeDetailModel.startObserving();
        verify(mChangedEngModeId, times(1)).
                registerObserver(mEngModeDetailModel);
    }

    /**
     * Method to test stopObserving.
     */
    @Test
    public void test_stopObserving() {
        mEngModeDetailModel.stopObserving();
        verify(mChangedEngModeId, times(1)).
                unRegisterObserver(mEngModeDetailModel);
    }

    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener() {
        mEngModeDetailModel.addPresenterListener(mEngModeDetailPresenter);
    }

    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener_null() {
        mEngModeDetailModel.addPresenterListener(null);
    }

    /**
     * Method to test getEngModeDetailList.
     */
    @Test
    public void test_getEngModeDetailList() throws Exception {
        mEngModeDetailModel.getEngModeDetailList(EngModeHmiConstants.EngModeMainList.MAIN_SETTINGS,
                null);
    }

    /**
     * Method to test getActiveEngModeDetailId.
     */
    @Test
    public void test_getActiveEngModeDetailId() throws Exception {
        mEngModeDetailModel.getActiveEngModeDetailId();
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_valid() throws Exception {
        int propertyType = EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION;
        int data = EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION;
        when(mChangedEngModeId.getPropertyType()).thenReturn(propertyType);
        mEngModeDetailModel.notifyPropertyChange(propertyType, data);
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_invalid() {
        int propertyType = -1;
        int data = EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION;
        mEngModeDetailModel.notifyPropertyChange(propertyType, data);
    }

    /**
     * Method to test setEngModeToggleStatus for true condition.
     */
    @Test
    public void test_setEngModeToggleStatus_true() {
        PowerMockito.suppress(PowerMockito.method(EngModeDataSource.class, "setEngModeToggleStatus"));
        int propertyId = EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION;
        boolean isChecked = true;
        mEngModeDetailModel.setEngModeToggleStatus(propertyId, isChecked);
    }

    /**
     * Method to test setEngModeToggleStatus for false condition.
     */
    @Test
    public void test_setEngModeToggleStatus_false() {
        PowerMockito.suppress(PowerMockito.method(EngModeDataSource.class, "setEngModeToggleStatus"));
        int propertyId = EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION;
        boolean isChecked = false;
        mEngModeDetailModel.setEngModeToggleStatus(propertyId, isChecked);
    }

    /**
     * Method to test setEngModeToggleStatus for false condition.
     */
    @Test
    public void test_setEngModeToggleStatus_invalid() {
        int propertyId = -1;
        boolean isChecked = false;
        mEngModeDetailModel.setEngModeToggleStatus(propertyId, isChecked);
    }

    /**
     * Method to test EngMode Data to Property id.
     */
    @Test
    public void test_setEngModeData_valid() {
        mEngModeDetailModel.setEngModeData(VALID_ENGMODE_ID);
    }

    /**
     * Method to test EngMode Data to Property id.
     */
    @Test
    public void test_setEngModeData_invalid() {
        mEngModeDetailModel.setEngModeData(INVALID_ENGMODE_ID);
        verify(mEngModeId, times(0)).setPropertyData(INVALID_ENGMODE_ID);
    }

    /**
     * Method to test EngMode ActiveViewId.
     */
    @Test
    public void test_getActiveViewId() {
        when(mEngModeView.getPropertyData()).thenReturn(20);
        Assert.assertEquals(20, mEngModeDetailModel.getActiveViewId());
    }

    /**
     * Method to test EngMode updateEngModeView.
     */
    @Test
    public void test_updateEngModeView_detailview() {
        mEngModeDetailModel.updateEngModeView(EngModeHmiConstants
                .EngModeViewId.ENG_MODE_DETAIL_LIST_VIEW);
        verify(mEngModeView, times(1))
                .setPropertyData(EngModeHmiConstants.EngModeViewId.ENG_MODE_DETAIL_LIST_VIEW);
    }

    /**
     * Method to test EngMode updateEngModeView.
     */
    @Test
    public void test_updateEngModeView_listView() {
        mEngModeDetailModel.updateEngModeView(EngModeHmiConstants
                .EngModeViewId.ENG_MODE_LIST_VIEW);
        verify(mEngModeView, times(1))
                .setPropertyData(EngModeHmiConstants.EngModeViewId.ENG_MODE_LIST_VIEW);
    }

    /**
     * Method to test EngMode updateEngModeView.
     */
    @Test
    public void test_updateEngModeView_invalid() {
        mEngModeDetailModel.updateEngModeView(-1);
        verify(mEngModeView, times(0))
                .setPropertyData(-1);
    }

    /**
     * Method to test setEngModeThemesStatus.
     */
    @Test
    public void test_setEngModeThemesStatus() throws Exception {
        mEngModeDetailModel.setEngModeThemesStatus(0, 0);
    }

    /**
     * Method to test setEngModeRadioGroupData.
     */
    @Test
    public void test_setEngModeRadioGroupData() throws Exception {
        mEngModeDetailModel.setEngModeRadioGroupData(EngModeHmiConstants.EngModeMainList
                .USB_CONTROLLER_OPTIONS, 0);
    }

    /**
     * Method to test setEngModeRadioGroupData.
     */
    @Test
    public void test_setEngModeRadioGroupData_invalid() throws Exception {
        mEngModeDetailModel.setEngModeRadioGroupData(-1, 0);

    }


    /**
     * Method to test notifyDtcData.
     */
    @Test
    public void test_notifyDtcData_data_recieve() throws Exception {
        PowerMockito.suppress(MemberMatcher.method(UsbBroadcastManager.class,
                "unRegisterReceiver"));

        String value = "abcdgfgfgfgfgffggfegiegifygweiufieggi jhjhfhfhewh kjfebjebfff " +
                "kehbdebkwbfkjbkjsbjkbfbcbkjedjbvjbvdsuvkjdsvkbkjvkjskbalbabkjbdvkjkjdbk";

        mEngModeDetailModel.notifyDtcData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_DATA_RECEIVE, value);
        verify(mEngModeDetailPresenter, Mockito.times(1)).dismissDialog();
    }

    /**
     * Method to test notifyDtcData.
     */
    @Test
    public void test_notifyDtcData_data_end() throws Exception {
        String value = "abcdgfgfgfgfgffggfegiegifygweiufieggi jhjhfhfhewh kjfebjebfff " +
                "kehbdebkwbfkjbkjsbjkbfbcbkjedjbvjbvdsuvkjdsvkbkjvkjskbalbabkjbdvkjkjdbk";
        Field privateFiled = mEngModeDetailModel
                .getClass().getDeclaredField("mUsbBroadcastManager");
        privateFiled.setAccessible(true);
        privateFiled.set(mEngModeDetailModel, mUsbBroadcastManager);
        EngModeDetailModel engModeDetailModel = new EngModeDetailModel();
        mEngModeDetailModel.notifyDtcData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_DATA_END, value);
        verify(mEngModeDetailPresenter, Mockito.times(1)).dismissDialog();

    }

    /**
     * Method to test notifyDtcData.
     */
    @Test
    public void test_notifyDtcData_error_data() throws Exception {
        String value = "abcdgfgfgfgfgffggfegiegifygweiufieggi jhjhfhfhewh kjfebjebfff " +
                "kehbdebkwbfkjbkjsbjkbfbcbkjedjbvjbvdsuvkjdsvkbkjvkjskbalbabkjbdvkjkjdbk";
        EngModeDetailModel engModeDetailModel = new EngModeDetailModel();
        mEngModeDetailModel.notifyDtcData(EngModeServiceInterfaceConstants
                .EngModeKindId.DTC_ERROR_DATA, value);
        verify(mEngModeDetailPresenter, Mockito.times(1)).dismissDialog();
    }

    /**
     * Method to test notifyDtcData.
     */
    @Test
    public void test_notifyDtcData_notifyerror_data() throws Exception {
        mEngModeDetailModel.notifyDtcData(EngModeServiceInterfaceConstants.EngModeKindId.DTC_NOTIFY_ERROR_DATA, "");
        verify(mEngModeDetailPresenter, times(1)).dismissDialog();
        verify(mEngModeDetailPresenter, times(1))
                .displayToast(EngModeHmiConstants.DEVLOG + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
    }

    /**
     * Method to test notifyDtcData.
     */
    @Test
    public void test_notifyDtcData_timeout() throws Exception {
        mEngModeDetailModel.notifyDtcData(EngModeServiceInterfaceConstants.EngModeKindId.DTC_TIME_OUT, "");
        verify(mEngModeDetailPresenter, times(1)).dismissDialog();
        verify(mEngModeDetailPresenter, times(1))
                .displayToast(EngModeHmiConstants.DEVLOG + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
    }

    /**
     * Method to test notifyDtcData.
     */
    @Test
    public void test_notifyDtcData_data_count() throws Exception {
        mEngModeDetailModel.notifyDtcData(EngModeServiceInterfaceConstants.EngModeKindId.DTC_DATA_COUNT, "");
    }

    /**
     * Method to test notifyDtcData.
     */
    @Test
    public void test_notifyDtcData_else() throws Exception {
        mEngModeDetailModel.notifyDtcData(EngModeServiceInterfaceConstants.EngModeKindId.SERIAL_LOG, "");
    }

    /**
     * Method to test downloadOrRestoreDataToUsb.
     */
    @Test
    public void test_downloadOrRestoreDataToUsb_default() throws Exception {
        mEngModeDetailModel.downloadOrRestoreDataToUsb(0, "propertyValue");
    }

    /**
     * Method to test downloadOrRestoreDataToUsb.
     */
    @Test
    public void test_downloadOrRestoreDataToUsb_download_proxy() throws Exception {
        PowerMockito.suppress(PowerMockito.method(UsbBroadcastManager.class, "registerUsbAttachReceiver"));
        PowerMockito.suppress(PowerMockito.method(UsbBroadcastManager.class, "registerUsbDettachReceiver"));
        PowerMockito.suppress(PowerMockito.method(UsbBroadcastManager.class, "unRegisterReceiver"));
        mEngModeDetailModel.downloadOrRestoreDataToUsb(EngModeServiceInterfaceConstants
                .EngModeKindId.VEHICLE_DATA_DOWNLOAD_PROXY, "propertyValue");
    }

    /**
     * Method to test downloadOrRestoreDataToUsb.
     */
    @Test
    public void test_downloadOrRestoreDataToUsb_devLog() throws Exception {
        PowerMockito.suppress(PowerMockito.method(UsbBroadcastManager.class, "registerUsbAttachReceiver"));
        PowerMockito.suppress(PowerMockito.method(UsbBroadcastManager.class, "registerUsbDettachReceiver"));
        PowerMockito.suppress(PowerMockito.method(UsbBroadcastManager.class, "unRegisterReceiver"));
        mEngModeDetailModel.downloadOrRestoreDataToUsb(EngModeHmiConstants
                .EngModeMainList.VEHICLE_DATA_DOWNLOAD_DEVLOG, "propertyValue");
    }

    /**
     * Method to test downloadOrRestoreDataToUsb.
     */
    @Test
    public void test_downloadOrRestoreDataToUsb_settings() throws Exception {
        PowerMockito.suppress(PowerMockito.method(UsbBroadcastManager.class, "registerUsbAttachReceiver"));
        PowerMockito.suppress(PowerMockito.method(UsbBroadcastManager.class, "registerUsbDettachReceiver"));
        PowerMockito.suppress(PowerMockito.method(UsbBroadcastManager.class, "unRegisterReceiver"));
        mEngModeDetailModel.downloadOrRestoreDataToUsb(EngModeHmiConstants
                .EngModeMainList.DOWNLOAD_SETTINGS, "propertyValue");
    }

    /**
     * Method to test downloadOrRestoreDataToUsb.
     */
    @Test
    public void test_downloadOrRestoreDataToUsb_restoresettings() throws Exception {
        mEngModeDetailModel.downloadOrRestoreDataToUsb(EngModeHmiConstants
                .EngModeMainList.RESTORE_SETTINGS, "propertyValue");
    }

    /**
     * Method to test downloadOrRestoreDataToUsb.
     */
    @Test
    public void test_downloadOrRestoreDataToUsb_restoreVehicleProxy() throws Exception {
        mEngModeDetailModel.downloadOrRestoreDataToUsb(EngModeHmiConstants
                .EngModeMainList.VEHICLE_DATA_RESTORE_PROXY, "propertyValue");
    }


    /**
     * Method to test readEngModeSettingsDataFromUsb.
     */
    @Test
    public void test_readEngModeSettingsDataFromUsb_user_account() throws Exception {
        String result = mEngModeDetailModel.readEngModeSettingsDataFromUsb(EngModeHmiConstants.FILE_USER_ACCOUNT_DATA, "messageHeader");
        Assert.assertEquals("no file found", result);
    }

    /**
     * Method to test readEngModeSettingsDataFromUsb.
     */
    @Test
    public void test_readEngModeSettingsDataFromUsb_valid() throws Exception {
        String result = mEngModeDetailModel.readEngModeSettingsDataFromUsb(EngModeHmiConstants.FILE_USER_ACCOUNT_DATA, "messageHeader");
        Assert.assertEquals("no file found", result);
    }

    /**
     * Method to test setEngModeLanguageStatus.
     */
    @Test
    public void test_setEngModeLanguageStatus() throws Exception {
        PowerMockito.suppress(MemberMatcher.method(LocalePicker.class, "updateLocale"));
        mEngModeDetailModel.setEngModeLanguageStatus(0);
    }

    /**
     * Method to test updateDisplayToast.
     */
    @Test
    public void test_updateDisplayToast() throws Exception {
        mEngModeDetailModel.updateDisplayToast();
    }

    /**
     * Method to test updateDisplayToast.
     */
    @Test
    public void test_updateDisplayToast_verification() throws Exception {
        Whitebox.setInternalState(mEngModeDetailModel, "mNextWriteStatus", EngModeHmiConstants.WriteStatus.WRITE_USER_PROXY);
        mEngModeDetailModel.updateDisplayToast();
        verify(mEngModeDetailPresenter, times(1)).displayToast(EngModeHmiConstants.PROXI
                + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
    }

    @Test
    public void test_updateDisplayToast_engmodesettings() throws Exception {
        Whitebox.setInternalState(mEngModeDetailModel, "mNextWriteStatus", EngModeHmiConstants.WriteStatus.WRITE_ENGMODESETTINGS);
        mEngModeDetailModel.updateDisplayToast();
        verify(mEngModeDetailPresenter, times(1)).displayToast(EngModeHmiConstants.ENGMODESETTINGS
                + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
    }

    @Test
    public void test_updateDisplayToast_devlog() throws Exception {
        Whitebox.setInternalState(mEngModeDetailModel, "mNextWriteStatus", EngModeHmiConstants.WriteStatus.WRITE_DEVLOG);
        mEngModeDetailModel.updateDisplayToast();
        verify(mEngModeDetailPresenter, times(1)).displayToast(EngModeHmiConstants.DEVLOG
                + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
    }

    @Test
    public void test_updateDisplayToast_restore_user_setting_data() throws Exception {
        Whitebox.setInternalState(mEngModeDetailModel, "mNextWriteStatus", EngModeHmiConstants.WriteStatus.RESTORE_USER_SETTING_DATA);
        mEngModeDetailModel.updateDisplayToast();
        verify(mEngModeDetailPresenter, times(1)).displayToast(EngModeHmiConstants.USER_DATA_MSG
                + EngModeHmiConstants.ENGMODE_RESTORE_FAILED);
    }

    /**
     * Method to test updateDisplayToast.
     */
    @Test
    public void test_formattingDtcData() throws Exception {
        String value = "avdgdhdhehdbdggdgdgdggdgdgdgdgdgdgdggdgdgdgdgdggdgdgdggdgdgdgndndddhdhdhdhdhhdhh" +
                "djjdjdjdjjdjdjdjjdjdjjdjdjdjdjdjdjdjdjdjjdjdjdjd";

        String result = Whitebox.invokeMethod(mEngModeDetailModel, "formattingDtcData",
                value);
        Assert.assertNotNull(result);

    }

    /**
     * Method to test sendDevlogCmd.
     */
    @Test
    public void test_sendDevlogCmd() throws Exception {
        mEngModeDetailModel.sendDevlogCmd();
    }

    /**
     * Method to test sendDevlogCmd.
     */
    @Test
    public void test_sendDevlogCmd_false() throws Exception {
        mEngModeDetailModel.sendDevlogCmd();
        verify(mEngModeDetailPresenter, times(1)).dismissDialog();
        verify(mEngModeDetailPresenter, times(1)).displayToast(EngModeHmiConstants.DEVLOG
                + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
    }

    /**
     * Method to test isUsbAvailable.
     */
    @Test
    public void test_isUsbAvailable() {
        mEngModeDetailModel.isUsbAvailable();
    }

    /**
     * Method to test notifyUsbStatus.
     */
    @Test
    public void test_notifyUsbStatus() {
        mEngModeDetailModel.notifyUsbStatus(true);
        verify(mEngModeDetailPresenter, times(1)).dismissDialog();
    }

    /**
     * Method to test unregisterUsbreceiver.
     */
    @Test
    public void test_unregisterUsbreceiver() throws Exception {
        mEngModeDetailModel.unregisterUsbreceiver();
    }

    /**
     * Method to test notifyBaselineResetComplete.
     */
    @Test
    public void test_notifyBaselineResetComplete() throws Exception {
        mEngModeDetailModel.notifyBaselineResetComplete(true);
    }

    /**
     * Method to test notifyResetIvsm.
     */
    @Test
    public void test_notifyResetIvsm() throws Exception {
        mEngModeDetailModel.notifyResetIvsm(true);
    }

    /**
     * Method to test sendHuResetCommand.
     */
    @Test
    public void test_sendHuResetCommand() {
        mEngModeDetailModel.sendHuResetCommand(1);
    }

    /**
     * Method to test sendIvsmResetSiriusxm.
     */
    @Test
    public void test_sendIvsmResetSiriusxm() throws Exception {
        mEngModeDetailModel.sendIvsmResetSiriusxm();
    }

    /**
     * Method to test sendBaselineResetSiriusxm.
     */
    @Test
    public void test_sendBaselineResetSiriusxm() throws Exception {
        mEngModeDetailModel.sendBaselineResetSiriusxm();
    }

    /**
     * Method to test createFileForUserSettingsData.
     */
    @Test
    public void test_createFileForUserSettingsData() throws Exception {
        Whitebox.invokeMethod(mEngModeDetailModel, "createFileForUserSettingsData");
    }

    /**
     * Method to test restoreEngModeSettings.
     */
    @Test
    public void test_restoreEngModeSettings() throws Exception {
        Whitebox.invokeMethod(mEngModeDetailModel, "restoreEngModeSettings", "file", "msg");
    }

    /**
     * Method to test readVehicleProxyDataFromUsb.
     */
    @Test
    public void test_readVehicleProxyDataFromUsb() throws Exception {
        Whitebox.invokeMethod(mEngModeDetailModel, "readVehicleProxyDataFromUsb", "file");

    }

    /**
     * Method to test createFile.
     */
    @Test
    public void test_createFile() throws Exception {
        Whitebox.invokeMethod(mEngModeDetailModel, "createFile", "null");
    }

    /**
     * Method to test setNetworkPath.
     */
    @Test
    public void test_setNetworkPath() throws Exception {
        mEngModeDetailModel.setNetworkPath(eNetPath);
    }

    /**
     * Method to test onAvailabilityChange.
     */
    @Test
    public void test_onAvailabilityChange() throws Exception {
        Whitebox.invokeMethod(mAvailabilityChangeListenerObject, "onAvailabilityChange", eAvailabilityType, true);
    }

    /**
     * Method to test run.
     */
    @Test
    public void test_run() throws Exception {
        Whitebox.setInternalState(mEngModeDetailModel, "mUsbDetachedStatus", false);
        int[] i = new int[]{
                EngModeHmiConstants.WriteStatus.WRITE_USER_PROFILE,
                EngModeHmiConstants.WriteStatus.WRITE_USER_SETTING,
                EngModeHmiConstants.WriteStatus.WRITE_USER_PROXY,
                EngModeHmiConstants.WriteStatus.WRITE_ENGMODESETTINGS,
                EngModeHmiConstants.WriteStatus.WRITE_DEVLOG
        };
        for (int in : i) {
            Whitebox.setInternalState(mEngModeDetailModel, "mNextWriteStatus", in);
            Whitebox.invokeMethod(mTimerToWaitObject, "run");
        }

    }

    /**
     * Method to test appendData.
     */
    @Test
    public void test_appendData() throws Exception {
        Whitebox.invokeMethod(mEngModeDetailModel, "appendData", "null");
    }

    /**
     * Method to test restoreVehicleProxy.
     */
    @Test
    public void test_restoreVehicleProxy() throws Exception {
        Whitebox.invokeMethod(mEngModeDetailModel, "restoreVehicleProxy", "null","null");
    }

    /**
     * Method to test writeProxyData.
     */
    @Test
    public void test_writeProxyData() throws Exception {
        Whitebox.invokeMethod(mEngModeDetailModel, "writeProxyData", "null","null");
    }

    /**
     * Method to test writeEngSettingData.
     */
    @Test
    public void test_writeEngSettingData() throws Exception {
        Whitebox.invokeMethod(mEngModeDetailModel, "writeEngSettingData", "null","null");
    }

    /**
     * Method to test isValidFolderFound.
     */
    @Test
    public void test_isValidFolderFound() throws Exception {
        Whitebox.invokeMethod(mEngModeDetailModel, "isValidFolderFound");
    }

}
/**
 * @file DealerModeListModelTest.java
 * @brief This file contains test implementation of DealerModeListModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import androidx.fragment.app.FragmentActivity;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.hardware.usb.UsbManager;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.components.IDealerModePropertyObserver;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.data.DealerModeDataSource;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.app.dealermode.presentation.presenter.DealerModeListPresenter;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;


import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;


import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static junit.framework.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * @brief Test for DealerModeListModel class.
 */
@RunWith(PowerMockRunner.class)
public class DealerModeListModelTest {

    /**
     * Constants to denote DATA VALUE ZERO.
     */
    public static final int DATA_VALUE_ZERO = 0;

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_ONE = 1;

    /**
     * Constants to denote DATA VALUE TWO.
     */
    public static final int DATA_VALUE_TWO = 2;

    /**
     * Constants to denote DATA VALUE THIRTEEN.
     */
    public static final int DATA_VALUE_THIRTEEN = 13;

    /**
     * variable to store mock object of DealerModeListModel.
     */
    @InjectMocks
    DealerModeListModel mDealerModeListModel;

    /**
     * Instance to store mock object of IDealerModeListModelNotify.
     */
    @Mock
    private DealerModeListPresenter mDealerModeListPresenter;

    @Mock
    private IDealerModeListModelNotify mDealerModePresenter;

    /**
     * Instance to store mock object of DealerModeDataStub.
     */
    @Mock
    DealerModeDataSource mDealerModeDataStub;

    /**
     * Instance to store mock object of DealerModeDataStub.
     */
    @Mock
    FragmentActivity mContext;

    /**
     * Instance of DealerModeProperty denoting DealerMode View.
     */
    @Mock
    private DealerModeProperty mDealerModeView;

    /**
     * Instance of DealerModeProperty denoting DealerMode ID.
     */
    @Mock
    private DealerModeProperty mDealerModeId;

    @Mock
    private DealerModeInterfaceManager mDealerModeInterfaceManager;

    /**
     * Variable to hold invalid dealerMode index.
     */
    private static final int INVALID_LIST_INDEX = -1;

    /**
     * Variable to hold invalid dealerMode index.
     */
    private static final int VALID_LIST_INDEX = 1;


    @Mock
    IDealerModePropertyObserver mIDealerModePropertyObserver;

    /**
     * Instance to store mock object of PersonalAccountInterfaceManager.
     */
    @Mock
    PersonalAccountInterfaceManager mPersonalAccountInterfaceManager;

    /**
     * Instance of BroadcastReceiver.
     */
    BroadcastReceiver mUsbReceiver;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mDealerModeView = null;
        mDealerModeListModel = null;
        mDealerModeDataStub = null;
        mDealerModeId = null;
    }

    /**
     * Method to test updateDealerModeDetails.
     */
    @Test
    public void test_updateDealerModeDetails() {
        int index = VALID_LIST_INDEX;
        mDealerModeListModel.updateDealerModeDetails(index);
        verify(mDealerModeView, times(DATA_VALUE_ONE)).setPropertyData(DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW);
        verify(mDealerModeId, times(DATA_VALUE_ONE)).setPropertyData(index);
    }

    /**
     * Method to test updateDealerModeDetails.
     */
    @Test
    public void test_updateDealerModeDetails_invalid() {
        int index = INVALID_LIST_INDEX;
        mDealerModeListModel.updateDealerModeDetails(index);
        verify(mDealerModeView, times(DATA_VALUE_ZERO)).setPropertyData(DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW);
        verify(mDealerModeId, times(DATA_VALUE_ZERO)).setPropertyData(index);
    }


    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener() {
        try {
            mDealerModeListModel.addPresenterListener(mDealerModeListPresenter);
            Field dealerModeListModelField = DealerModeListModel.class
                    .getDeclaredField("mDealerModeListPresenter");
            dealerModeListModelField.setAccessible(true);
            mDealerModePresenter =
                    (IDealerModeListModelNotify) dealerModeListModelField
                            .get(mDealerModeListModel);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        } catch (IllegalAccessException exception) {
            exceptionLog("access exception", exception);
        }
    }

    /**
     * Method to test getActiveDealerModeId.
     */
    @Test
    public void test_getActiveDealerModeId() {
        assertNotNull(mDealerModeListModel.getActiveDealerModeId());
    }

    /**
     * Method to test getDealerModeMainList.
     */
    @Test
    public void test_getDealerModeMainList() {
        assertNotNull(mDealerModeListModel.getDealerModeMainList(mContext));
        verify(mDealerModeDataStub, times(DATA_VALUE_ONE))
                .getDealerModeMainList();
    }

    /**
     * Method to test send download EQ command.
     */
    @Test
    public void test_SendDownloadEqCommand() {
        try {
            mDealerModeListModel.sendDownloadEqCommand();
            PowerMockito.when(mDealerModeListModel, "createFile", "");
            verify(mDealerModePresenter, times(DATA_VALUE_ONE))
                    .notifyResult(DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_ERROR_DATA,
                            DealerModeHmiConstants.EQ_SETTING_DOWNLOAD_FAILED_MSG);
        } catch (Exception e) {
            Log.i(DealerModeHmiConstants.TAG, e.getMessage());
        }
    }

    /**
     * Method to test Write notifyResult
     */

    @Test
    public void test_notifyResult()throws Exception{
        for (int i = DATA_VALUE_ONE; i <= DATA_VALUE_THIRTEEN; i++) {
            mDealerModeListModel.notifyResult(i, "");
        }
    }

    /**
     * Method to test Write EQsettings Data Success
     */
    @Test
    public void test_writeEqSettingData() {
        try {
            Field dealerModeListModelField = DealerModeListModel.class
                    .getDeclaredField("mUsbDetachedStatus");
            dealerModeListModelField.setAccessible(true);
            PowerMockito.when(mDealerModeListModel, "writeEqSettingData", anyInt(), anyString());
            PowerMockito.verifyPrivate(mDealerModeListModel, times(DATA_VALUE_ONE))
                    .invoke("formattingEqData", anyString());
            PowerMockito.when(mDealerModeListModel, "appendData", "");
            verify(mDealerModeInterfaceManager, times(DATA_VALUE_ONE))
                    .setStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.DOWNLOAD_EQ_SETTINGS_NEXT_DATA, DATA_VALUE_ZERO);
        } catch (Exception e) {
            Log.i(DealerModeHmiConstants.TAG, e.getMessage());
        }
    }


    /**
     * Method to test Write EQsettings End Success
     */
    @Test
    public void test_writeEqSettingEndData() {
        try {
            Field dealerModeListModelField = DealerModeListModel.class
                    .getDeclaredField("mUsbDetachedStatus");
            dealerModeListModelField.setAccessible(true);
            PowerMockito.when(mDealerModeListModel, "writeEqSettingEndData", anyInt(), anyString());
            PowerMockito.verifyPrivate(mDealerModeListModel, times(DATA_VALUE_ONE))
                    .invoke("formattingEqData", anyString());
        } catch (Exception e) {
            Log.i(DealerModeHmiConstants.TAG, e.getMessage());
        }
    }

    /**
     * Method to test Write EQsettings Data Failed
     */
    @Test
    public void test_writeEqSettingEndDataFailed() {
        try {
            mDealerModeListModel.addPresenterListener(mDealerModeListPresenter);
            Field dealerModeListModelField = DealerModeListModel.class
                    .getDeclaredField("mDealerModeListPresenter");
            dealerModeListModelField.setAccessible(true);
            mDealerModePresenter =
                    (IDealerModeListModelNotify) dealerModeListModelField
                            .get(mDealerModeListModel);

            PowerMockito.when(mDealerModeListModel, "writeEqSettingErrorData", anyInt(), anyString());
            PowerMockito.verifyPrivate(mDealerModeListModel, times(DATA_VALUE_ONE))
                    .invoke("formattingEqData", anyString());
        } catch (Exception e) {
            Log.i(DealerModeHmiConstants.TAG, e.getMessage());
        }
    }


    /**
     * Method to test farmating data.
     */
    @Test
    public void test_formattingData() {
        String value = "000000000000000000000000000000000000000000000000000000000000000000";
        int lEqSettingCount = DATA_VALUE_ONE;
        StringBuilder lWriteData = new StringBuilder();
        String lData = "Data No. : " + value.substring(DealerModeServiceConstants.EQ_SETTING_DATA_NO_START_INDEX,
                DealerModeServiceConstants.EQ_SETTING_DATA_NO_END_INDEX) + "\n";
        lWriteData.append(lData);
        for (int i = DealerModeServiceConstants.EQ_SETTING_DATA_START_INDEX; i < value.length(); i = i + DATA_VALUE_TWO) {
            lData = "Equalizer data #" + lEqSettingCount + " - " + value.substring(i, i + DATA_VALUE_TWO) + "\n";
            lWriteData.append(lData);
            lEqSettingCount++;
        }
        lWriteData.append("\n\n");
    }


    /**
     * Method to test createFileForUserProfileData.
     */
    @Test
    public void test_createFileForUserProfileData() {
        try {
            mDealerModeListModel.createFileForUserProfileData();
            PowerMockito.when(mDealerModeListModel, "isValidFolderFound");
            verify(mDealerModePresenter, times(DATA_VALUE_ONE))
                    .notifyResult(DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_COPY_USER_DATA,
                            DealerModeHmiConstants.USER_DATA_COPY_FAILED_MSG);
            PowerMockito.verifyPrivate(mDealerModeListModel, times(DATA_VALUE_ONE))
                    .invoke("unRegisterReceiver");
        } catch (Exception e) {
            Log.i(DealerModeHmiConstants.TAG, e.getMessage());
        }
    }
    /**
     * Method to test restore user data.
     */
    @Test
    public void test_restoreDataAfterDelayNull() {
        try {
            PowerMockito.when(mDealerModeListModel, "restoreDataAfterDelay");
            PowerMockito.when(mDealerModeListModel, "readAccountDataFromFile", DealerModeHmiConstants.FILE_USER_PROFILE).thenReturn(null);
            verify(mDealerModePresenter, times(DATA_VALUE_ONE))
                    .notifyResult(DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA,
                            DealerModeHmiConstants.COMPATIBLE_FILE_NOT_FOUND_MSG);
            PowerMockito.verifyPrivate(mDealerModeListModel, times(DATA_VALUE_ONE))
                    .invoke("unRegisterReceiver");
        } catch (Exception e) {
            Log.i(DealerModeHmiConstants.TAG, e.getMessage());
        }
    }
    /**
     * Method to test restore user data.
     */
    @Test
    public void test_restoreDataAfterDelayEmpty() {
        try {
            PowerMockito.when(mDealerModeListModel, "restoreDataAfterDelay");
            PowerMockito.when(mDealerModeListModel, "readAccountDataFromFile", DealerModeHmiConstants.FILE_USER_PROFILE).thenReturn("");
            verify(mDealerModePresenter, times(DATA_VALUE_ONE))
                    .notifyResult(DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA,
                            DealerModeHmiConstants.USER_DATA_RESTORE_FAILED_MSG);
            PowerMockito.verifyPrivate(mDealerModeListModel, times(DATA_VALUE_ONE))
                    .invoke("unRegisterReceiver");
        } catch (Exception e) {
            Log.i(DealerModeHmiConstants.TAG, e.getMessage());
        }
    }
    /**
     * Method to test restore user data.
     */
    @Test
    public void test_restoreDataAfterDelayData() {
        try {
            PowerMockito.when(mDealerModeListModel, "restoreDataAfterDelay");
            PowerMockito.when(mDealerModeListModel, "readAccountDataFromFile", DealerModeHmiConstants.FILE_USER_PROFILE).thenReturn("data");
            verify(mPersonalAccountInterfaceManager, times(DATA_VALUE_ONE))
                    .restoreUserAccountData("data");
        } catch (Exception e) {
            Log.i(DealerModeHmiConstants.TAG, e.getMessage());
        }
    }

    /**
     * Method to test startObserving.
     */
    @Test
    public void test_startObserving(){
        mDealerModeListModel.startObserving();
    }

    /**
     * Method to test stopObserving.
     */
    @Test
    public void test_stopObserving() {
        mDealerModeListModel.stopObserving();
    }

    /**
     * Method to test getActiveViewId.
     */
    @Test
    public void test_getActiveViewId(){
        mDealerModeListModel.getActiveViewId();
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception{
            mDealerModeListModel.notifyPropertyChange(DATA_VALUE_ZERO, DATA_VALUE_ZERO);
            Field dealerModeListPresenter = DealerModeListModel.class
                    .getDeclaredField("mDealerModeDataStub");
            dealerModeListPresenter.setAccessible(true);
    }

    @Test
    public void test_registerReceiver() {
        IntentFilter filter = new IntentFilter();
        mContext.registerReceiver(mUsbReceiver,filter);

    }

    @Test
    public void test_unRegisterReceiver()throws Exception{
        mContext.unregisterReceiver(mUsbReceiver);
    }

    @Test
    public void test_createFile() throws Exception {
        Whitebox.invokeMethod(mDealerModeListModel, "createFileAnWriteData", "kgjg", "jjgkfd");
    }
}

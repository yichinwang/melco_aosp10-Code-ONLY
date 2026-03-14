/**
 * @file        DealerModeListModel.java
 * @brief       DealerModeListModel This class provides data to DealerModeListFragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbManager;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.util.Log;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.dealermode.common.components.DealerModeProperty;
import com.mitsubishielectric.ahu.app.dealermode.common.components.IDealerModePropertyObserver;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.DealerModeDataSource;

import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.app.dealermode.presentation.presenter.DealerModeListPresenter;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;


/**
 * @brief DealerModeListModel class provides data to DealerModeListFragment.
 */
public class DealerModeListModel implements IDealerModeListModel, IDealerModePropertyObserver {

    /**
     * Instance variable for PersonalAccountInterfaceManager.
     */
    private static PersonalAccountInterfaceManager sPersonalAccountInterfaceManager =
            PersonalAccountInterfaceManager.getInstance();

    /**
     * Instance variable for DealerModeInterfaceManager.
     */
    private static DealerModeInterfaceManager sDealerModeInterfaceManager
            = DealerModeInterfaceManager.getInstance();

    /**
     * Variable to hold mount folder
     */
    private static final String MOUNT_FOLDER = "/mnt/media_rw/";


    /**
     * Instance of DealerModeDataStub.
     */
    private DealerModeDataSource mDealerModeDataStub;

    /**
     * Instance of DealerModePropertyPool.
     */
    private DealerModePropertyPool mDealerModePropertyPool;

    /**
     * Instance of DealerModeProperty denoting DealerMode View.
     */
    private DealerModeProperty mDealerModeView;

    /**
     * Instance of DealerModeProperty denoting DealerMode ID.
     */
    private DealerModeProperty mDealerModeId;

    /**
     * Instance of DealerMode Container Model notify interface.
     */
    private IDealerModeListModelNotify mDealerModeListPresenter;

    /**
     * Instance of DealerModeProperty denoting Changed DealerMode ID.
     */
    private DealerModeProperty mChangedDealerModeId;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of Handler.
     */
    private final Handler mHandler = new Handler(Looper.getMainLooper());


    private int mNextWriteStatus = 0;

    private boolean mUsbDetachedStatus = false;

    /**
     * Instance of File.
     */
    private File mFile;

    /**
     * Variable to hold usb folder
     */
    private String mUsbFolder = "";

    private int mEqSettingsCount = 1;

    /**
     * Variable to hold context of FragmentActivity.
     */
    private FragmentActivity mContext;

    /**
     * Variable to hold mFileWriteError message.
     */
    private String mFileWriteError = "writeToFile : ";

    /**
     * Variable to hold Runnable instance
     */
    private final Runnable mTimerToWait = new Runnable() {
        @Override
        public void run() {
            switch (mNextWriteStatus) {
                case DealerModeHmiConstants.WriteStatus.WRITE_USER_PROFILE_DATA:
                    if (!mUsbDetachedStatus) {
                        unRegisterReceiver();
                        mDealerModeListPresenter.notifyResult(
                                DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_COPY_USER_DATA,
                                DealerModeHmiConstants.USER_DATA_DOWNLOAD_COMPLETE_MSG);
                    }
                    break;
                case DealerModeHmiConstants.WriteStatus.WRITE_DOWNLOAD_EQ_SETTINGS:
                    if (!mUsbDetachedStatus) {
                        mDealerModeListPresenter
                                .notifyResult(DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_END_DATA,
                                        DealerModeHmiConstants.EQ_SETTING_DOWNLOAD_COMPLETE_MSG);
                        unRegisterReceiver();
                    }
                    break;
                default:
                    break;
            }
        }
    };

    BroadcastReceiver mUsbReceiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                mLogerInstance.info(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_ON_RECEIVE_USB_DISCONNECT);
                switch (mNextWriteStatus) {
                    case DealerModeHmiConstants.WriteStatus.WRITE_USER_PROFILE_DATA:
                        mDealerModeListPresenter.notifyResult(
                                DealerModeServiceInterfaceConstants.DealerModeKindId.USB_EJECT,
                                DealerModeHmiConstants.USER_DATA_COPY_FAILED_MSG);
                        break;
                    case DealerModeHmiConstants.WriteStatus.WRITE_DOWNLOAD_EQ_SETTINGS:
                        mDealerModeListPresenter.notifyResult(
                                DealerModeServiceInterfaceConstants.DealerModeKindId.USB_EJECT,
                                DealerModeHmiConstants.EQ_SETTING_DOWNLOAD_FAILED_MSG);
                        break;
                    case DealerModeHmiConstants.WriteStatus.RESTORE_USER_SETTING_DATA:
                        mDealerModeListPresenter.notifyResult(
                                DealerModeServiceInterfaceConstants.DealerModeKindId.USB_EJECT,
                                DealerModeHmiConstants.USER_DATA_RESTORE_FAILED_MSG);
                        break;
                    default:
                        break;
                }
                mUsbDetachedStatus = true;
                unRegisterReceiver();
            }
        }
    };

    /**
     * @brief Constructor of DealerModeListModel class.
     */
    public DealerModeListModel() {
        TraceLog.entryLog();

        mDealerModePropertyPool = DealerModePropertyPool.getInstance();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
        sDealerModeInterfaceManager.addListModelNotifyListener(DealerModeListModel.this);
        //Get all observable properties for DealerMode front
        if (mDealerModePropertyPool != null) {
            mDealerModeView = mDealerModePropertyPool.getObservable(
                    DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_VIEW);
            mDealerModeId = mDealerModePropertyPool.getObservable(
                    DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_ID);
            mChangedDealerModeId = mDealerModePropertyPool.getObservable(
                    DealerModeHmiConstants.DealerModePropertyId.DEALER_MODE_CHANGED_ID);
        }
        mDealerModeDataStub = DealerModeDataSource.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update DealerMode details.
     * @param position : DealerMode Details item position.
     */
    @Override
    public void updateDealerModeDetails(int position) {
        TraceLog.entryLog();

        if (position >= 0) {
            mDealerModeView.setPropertyData(
                    DealerModeHmiConstants.DealerModeViewId.DEALER_MODE_DETAIL_LIST_VIEW);
            mDealerModeId.setPropertyData(position);
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_UPDATE_DEALER_MODE_DETAILS, position);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Active view Id.
     * @return int: Property Id.
     */
    @Override
    public int getActiveDealerModeId() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDealerModeId.getPropertyData();
    }

    @Override
    public void addPresenterListener(DealerModeListPresenter dealerModeListPresenter) {
        TraceLog.entryLog();
        if (dealerModeListPresenter != null) {
            mDealerModeListPresenter = dealerModeListPresenter;
        } else {
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_NOTIFY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get DealerMode item list.
     * @return ArrayList : DealerModeListItem .
     */
    @Override
    public ArrayList<DealerModeListItem> getDealerModeMainList(FragmentActivity context) {
        TraceLog.entryLog();
        this.mContext = context;
        TraceLog.exitLog();
        ArrayList<DealerModeListItem> dealerModeListItems = mDealerModeDataStub.getDealerModeMainList();
        mDealerModePropertyPool.setDealerModeDetailList(dealerModeListItems);
        return dealerModeListItems;
    }

    /**
     * @brief Method to send Download Eq SettingsCommand.
     */
    public void sendDownloadEqCommand() {
        TraceLog.entryLog();
        registerReceiver();
        mUsbDetachedStatus = false;
        mNextWriteStatus = DealerModeHmiConstants.WriteStatus.WRITE_DOWNLOAD_EQ_SETTINGS;
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_SEND_DOWNLOAD_DATA);
        mEqSettingsCount = 1;
        boolean isFileCreated = createFile(DealerModeHmiConstants.FILE_EQ_SETTINGS);
        if (isFileCreated) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!mUsbDetachedStatus) {
                        sDealerModeInterfaceManager.setStatus(DealerModeServiceInterfaceConstants
                                .DealerModeKindId.DOWNLOAD_EQ_SETTINGS, 0);
                    }
                }
            }, DealerModeHmiConstants.USB_FILE_WRITE_TIME);
        } else {
            mDealerModeListPresenter
                    .notifyResult(DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_ERROR_DATA,
                            DealerModeHmiConstants.EQ_SETTING_DOWNLOAD_FAILED_MSG);
            unRegisterReceiver();
        }
        TraceLog.exitLog();
    }



    /**
     * @brief Method to notify the Download Eq Settings data.
     */
    public void notifyResult(int kind, String value) {
        TraceLog.entryLog();
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_NOTIFY_EQ_SETTINGS, kind);
        switch (kind) {
            case DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_DATA:
                writeEqSettingData(kind, value);
                break;
            case DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_END_DATA:
                writeEqSettingEndData(kind, value);
                break;
            case DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_ERROR_DATA:
                writeEqSettingErrorData(kind, value);
                mLogerInstance.warn(DealerModeLogIds.DEALER_MODE_EQ_SETTING_ERROR_MESSAGE, value);
                break;
            case DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_TIME_OUT:
                mDealerModeListPresenter.notifyResult(kind, DealerModeHmiConstants.EQ_SETTING_DOWNLOAD_FAILED_MSG);
                unRegisterReceiver();
                break;
            case DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_DATA_COUNT:
                mDealerModeListPresenter.notifyResult(kind, value);
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to write EQ settings data
     */
    private void writeEqSettingData(int kind, String value) {
        if (!mUsbDetachedStatus) {
            String formattedVal = formattingEqData(value);
            boolean appendRes = appendData(formattedVal);
            if (appendRes) {
                sDealerModeInterfaceManager.setStatus(DealerModeServiceInterfaceConstants
                        .DealerModeKindId.DOWNLOAD_EQ_SETTINGS_NEXT_DATA, 0);
            } else {
                mDealerModeListPresenter.notifyResult(kind,
                        DealerModeHmiConstants.EQ_SETTING_DOWNLOAD_FAILED_MSG);
                unRegisterReceiver();
            }
        }
    }

    /**
     * @brief Method to write EQ settings end data
     */
    private void writeEqSettingEndData(int kind, String value) {
        if (!mUsbDetachedStatus) {
            String formattedVal = formattingEqData(value);
            boolean appendRes = appendData(formattedVal);
            if (appendRes) {
                mNextWriteStatus = DealerModeHmiConstants.WriteStatus.WRITE_DOWNLOAD_EQ_SETTINGS;
                mHandler.removeCallbacks(mTimerToWait);
                mHandler.postDelayed(mTimerToWait, DealerModeHmiConstants.USB_WRITING_WAIT_TIME);
            } else {
                mDealerModeListPresenter.notifyResult(kind,
                        DealerModeHmiConstants.EQ_SETTING_DOWNLOAD_FAILED_MSG);
                unRegisterReceiver();
            }
        }
    }

    /**
     * @brief Method to write EQ settings end data
     */
    private void writeEqSettingErrorData(int kind, String value) {
        if (!mUsbDetachedStatus) {
            boolean appendRes = appendData(value);
            if (appendRes) {
                mNextWriteStatus = DealerModeHmiConstants.WriteStatus.WRITE_DOWNLOAD_EQ_SETTINGS;
                mHandler.removeCallbacks(mTimerToWait);
                mHandler.postDelayed(mTimerToWait, DealerModeHmiConstants.USB_WRITING_WAIT_TIME);
            } else {
                mDealerModeListPresenter.notifyResult(kind,
                        DealerModeHmiConstants.EQ_SETTING_DOWNLOAD_FAILED_MSG);
                unRegisterReceiver();
            }
        }
    }


    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        TraceLog.entryLog();
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_START_OBSERVING);
        mChangedDealerModeId.registerObserver(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        TraceLog.entryLog();
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_STOP_OBSERVING);
        mChangedDealerModeId.unRegisterObserver(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method Formatting EQ Data.
     */
    private String formattingEqData(String value) {
        TraceLog.entryLog();

        StringBuilder stringBuilder = new StringBuilder();
        String strEqData;
        for (int i = DealerModeServiceConstants.EQ_SETTING_DATA_START_INDEX; i < value.length(); i = i + 2) {
            strEqData =  "Equalizer data #" + mEqSettingsCount + " - " + value.substring(i, i + 2) + "\n";
            stringBuilder.append(strEqData);
            mEqSettingsCount++;
        }
        TraceLog.exitLog();
        return stringBuilder.toString();
    }


    /**
     * @brief Method used to toCreate File.
     * @param fileName : String fileName
     * @return boolean : isFileCreated
     */
    private boolean createFile(String fileName) {
        TraceLog.entryLog();
        boolean fileCreated = false;
        if (isValidFolderFound()) {
            try {
                StatFs stat = new StatFs(MOUNT_FOLDER + mUsbFolder);
                long freeSpace = stat.getFreeBlocksLong() * stat.getBlockSizeLong();
                if (freeSpace > 0) {
                    mFile = new File(MOUNT_FOLDER + mUsbFolder + File.separator + fileName);
                    if (mFile.exists()) {
                        boolean deleteValue = mFile.delete();
                        mLogerInstance.info(DealerModeLogIds.DEALER_MODE_FILE_DELETE_STATUS, deleteValue);
                    }
                    fileCreated = mFile.createNewFile();
                }
            } catch (IOException e) {
                TraceLog.exceptionLog(DealerModeHmiConstants.TAG, e);
                mLogerInstance.error(DealerModeLogIds.DEALER_MODE_CREATE_FILE_EX, e.toString());
            }
        }
        mLogerInstance.info(DealerModeLogIds.DEALER_MODE_CREATE_FILE_STATUS, fileCreated);
        TraceLog.exitLog();
        return fileCreated;
    }

    /**
     * @brief Method used to toCreate File.
     * @param value : String value
     * @return boolean : isFileCreated
     */
    private boolean appendData(String value) {
        TraceLog.entryLog();
        boolean appendResult = false;
        BufferedWriter bufferedWriter = null;
        FileWriter writer = null;
        if (mFile != null && mFile.exists()) {
            try {
                writer = new FileWriter(mFile, true);
                bufferedWriter = new BufferedWriter(writer);
                bufferedWriter.append(value);
                bufferedWriter.flush();
                appendResult = true;
            } catch (IOException e) {
                mLogerInstance.error(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_APPEND_DATA_ERROR, e.toString());
                TraceLog.exceptionLog(DealerModeHmiConstants.TAG + mFileWriteError,
                        e);
            } finally {
                try {
                    if (bufferedWriter != null) {
                        bufferedWriter.close();
                    }
                    if (writer != null) {
                        writer.close();
                    }
                } catch (IOException ex) {
                    mLogerInstance.error(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_APPEND_DATA_ERROR, ex.toString());
                    TraceLog.exceptionLog(DealerModeHmiConstants.TAG + mFileWriteError,
                            ex);
                }
            }
        } else {
            mLogerInstance.info(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_APPEND_FILE_NOT_FOUND);
        }
        mLogerInstance.info(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_APPEND_DATA_RESULT, appendResult);
        TraceLog.exitLog();
        return appendResult;
    }

    /**
     * @brief  Method to check if valid folder is available
     * @return boolean : validFolderFound
     */
    private boolean isValidFolderFound() {
        boolean validFolderFound = false;
        File directory = new File(MOUNT_FOLDER);
        mLogerInstance.info(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_USB_CAN_READ, directory.canRead());
        mLogerInstance.info(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_USB_CAN_WRITE, directory.canWrite());
        File[] files = directory.listFiles();
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                if (!(files[i].getName().startsWith("..")) && !(files[i].getName().startsWith("."))
                        && !(files[i].isFile()) && (files[i].isDirectory()) && (files[i].exists())) {
                    mUsbFolder = files[i].getName();
                    mLogerInstance.info(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_USB_FOLDER_NAME,
                            mUsbFolder);
                    validFolderFound = true;
                    break;
                }
            }
        } else {
            mLogerInstance.info(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_USB_GET_FILE_LIST_NULL);
        }
        TraceLog.exitLog();
        return validFolderFound;
    }


    /**
     * @brief Method to register receiver for USB device detached
     */
    private void registerReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);
        mContext.registerReceiver(mUsbReceiver, filter);
    }

    /**
     * @brief Method to unregister receiver for USB device detached
     */
    private void unRegisterReceiver() {
        try {
            mContext.unregisterReceiver(mUsbReceiver);
        } catch (IllegalArgumentException ex) {
            TraceLog.exceptionLog(DealerModeHmiConstants.TAG + "IllegalArgumentException ",
                    ex);
            mLogerInstance.info(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_UNREGISTER_REC_EXCEPTION,
                    ex.toString());
        }
    }

    /**
     * @brief Method to get Active view Id.
     * @return int: Property Id.
     */
    public int getActiveViewId() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDealerModeView.getPropertyData();
    }

    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        TraceLog.entryLog();
        if (data != DealerModeHmiConstants.BACK_KEY_PRESS) {
            if (propertyType == mChangedDealerModeId.getPropertyType()) {
                mDealerModeListPresenter.onDealerModePropertyChanged(mDealerModePropertyPool
                        .getDealerModeDetailList());
            } else {
                mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_NOTIFY_PROP_CHANGE,
                        new Integer[]{propertyType, data});
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to download user settings data.
     */
    public void createFileForUserProfileData() {
        TraceLog.entryLog();
        registerReceiver();
        mUsbDetachedStatus = false;
        if (!isValidFolderFound()) {
            unRegisterReceiver();
            mDealerModeListPresenter.notifyResult(
                    DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_COPY_USER_DATA,
                    DealerModeHmiConstants.USER_DATA_COPY_FAILED_MSG);
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                String profileData = sPersonalAccountInterfaceManager.getUserAccountData();
                String filePath = MOUNT_FOLDER + mUsbFolder + File.separator + DealerModeHmiConstants.FILE_USER_PROFILE;
                if (createFileAnWriteData(filePath, profileData)) {
                    mNextWriteStatus = DealerModeHmiConstants.WriteStatus.WRITE_USER_PROFILE_DATA;
                    mHandler.removeCallbacks(mTimerToWait);
                    mHandler.postDelayed(mTimerToWait, DealerModeHmiConstants.USB_WRITING_WAIT_TIME);
                } else {
                    if (!mUsbDetachedStatus) {
                        unRegisterReceiver();
                        mDealerModeListPresenter.notifyResult(
                                DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_COPY_USER_DATA,
                                DealerModeHmiConstants.USER_DATA_COPY_FAILED_MSG);
                    }
                }
            }
        }).start();
    }

    /**
     * @param filePath      filePath to crate file.
     * @param propertyValue vale to be written in file.
     * @return boolean : status of data write;
     * @brief Method to create file and write data to the file.
     */
    private boolean createFileAnWriteData(String filePath, String propertyValue) {
        boolean fileWriteStatus;
        FileWriter writer = null;
        BufferedWriter bufferedWriter = null;
        try {
            Log.i(DealerModeHmiConstants.TAG, "filePath : " + filePath + " propertyValue  : " + propertyValue);
            mLogerInstance.info(DealerModeLogIds.DEALER_MODE_CREATE_AND_WRITE_FILE_PATH, filePath);
            mLogerInstance.info(DealerModeLogIds.DEALER_MODE_CREATE_AND_WRITE_DATA_LENGTH, propertyValue.length());
            File file = new File(filePath);
            if (file.exists()) {
                boolean status = file.delete();
                Log.i(DealerModeHmiConstants.TAG, "delete success" + status);
                mLogerInstance.info(DealerModeLogIds.DEALER_MODE_CREATE_AND_WRITE_DELETE_STATUS, status);
            }
            if (file.createNewFile()) {
                writer = new FileWriter(file);
                bufferedWriter = new BufferedWriter(writer);
                bufferedWriter.write(propertyValue);
                bufferedWriter.flush();
                fileWriteStatus = true;
            } else {
                fileWriteStatus = false;
            }
        } catch (IOException e) {
            TraceLog.exceptionLog(DealerModeHmiConstants.TAG + mFileWriteError,
                    e);
            mLogerInstance.error(DealerModeLogIds.DEALER_MODE_CREATE_AND_WRITE_IO_EX, e.getMessage());
            fileWriteStatus = false;
        } finally {
            try {
                if (bufferedWriter != null) {
                    bufferedWriter.close();
                }
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException ex) {
                TraceLog.exceptionLog(DealerModeHmiConstants.TAG + mFileWriteError,
                        ex);
                mLogerInstance.error(DealerModeLogIds.DEALER_MODE_CREATE_AND_WRITE_IO_EX, ex.getMessage());
            }
        }
        Log.i(DealerModeHmiConstants.TAG, "write status : " + fileWriteStatus);
        mLogerInstance.info(DealerModeLogIds.DEALER_MODE_DETAIL_MODEL_FILE_WRITE_STATUS, fileWriteStatus);
        return fileWriteStatus;
    }

    /**
     * @brief Method restore User Data.
     */
    public void restoreUserData() {
        TraceLog.entryLog();
        registerReceiver();
        mUsbDetachedStatus = false;
        mNextWriteStatus = DealerModeHmiConstants.WriteStatus.RESTORE_USER_SETTING_DATA;
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                restoreDataAfterDelay();
            }
        });
        thread.start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method restore User Data after delay.
     */
    private void restoreDataAfterDelay() {
        String accountData = readAccountDataFromFile(DealerModeHmiConstants.FILE_USER_PROFILE);
        mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_RESTORE_VALUE, accountData);
        if (accountData == null) {
            if (!mUsbDetachedStatus) {
                unRegisterReceiver();
                mDealerModeListPresenter.notifyResult(
                        DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA,
                        DealerModeHmiConstants.COMPATIBLE_FILE_NOT_FOUND_MSG);
            }
        } else if (accountData.isEmpty()) {
            if (!mUsbDetachedStatus) {
                unRegisterReceiver();
                mDealerModeListPresenter.notifyResult(
                        DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA,
                        DealerModeHmiConstants.USER_DATA_RESTORE_FAILED_MSG);
            }
        } else {
            String userAccDataRestoreResult = sPersonalAccountInterfaceManager
                    .restoreUserAccountData(accountData);
            mLogerInstance.debug(DealerModeLogIds.DEALER_MODE_RESTORE_USER_ACCOUNT_DATA_RESULT,
                    userAccDataRestoreResult);
            if (userAccDataRestoreResult == null) {
                if (!mUsbDetachedStatus) {
                    unRegisterReceiver();
                    mDealerModeListPresenter.notifyResult(
                            DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA,
                            DealerModeHmiConstants.USER_DATA_RESTORE_FAILED_MSG);
                }
            } else {
                if (!mUsbDetachedStatus) {
                    unRegisterReceiver();
                    mDealerModeListPresenter.notifyResult(
                            DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA,
                            DealerModeHmiConstants.USER_DATA_RESTORE_COMPLETED_MEG);
                }
            }
        }
    }

    /**
     * @brief Method used to read the obtained data from personal account service.
     * @return dataFromFile : if success, returns content read from file else return error
     */
    private String readAccountDataFromFile(String fileName) {
        TraceLog.entryLog();
        String dataFromFile = null;
        if (isValidFolderFound()) {
            File lFile = new File(MOUNT_FOLDER + mUsbFolder + File.separator + fileName);
            StringBuilder text = new StringBuilder();
            if (!lFile.exists()) {
                dataFromFile = null;
            }
            try (FileReader fileReader = new FileReader(lFile);
                 BufferedReader bufferedReader = new BufferedReader(fileReader)) {
                String line;
                while ((line = bufferedReader.readLine()) != null) {
                    text.append(line);
                    text.append('\n');
                }
                dataFromFile = text.toString();
            } catch (IOException e) {
                TraceLog.exceptionLog(DealerModeHmiConstants.TAG + "readFromFile: IO exception",
                        e);
                mLogerInstance.error(DealerModeLogIds.DEALER_MODE_READ_FILE_ID_EX, e.toString());
                dataFromFile = null;
            }
        }
        TraceLog.exitLog();
        return dataFromFile;
    }
}

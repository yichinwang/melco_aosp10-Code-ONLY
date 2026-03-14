/**
 * @file       EngModeListModel.java
 * @brief      EngModeListModel This class provides data to EngModeListFragment.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.MOUNT_FOLDER;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.NO_FILE_FOUND;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.READ_FROM_FILE_IO_EXCEPTION;
import static com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants.WRITE_TO_FILE_IO_EXCEPTION;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;

import com.mitsubishielectric.ahu.app.engmode.common.components.IEngModePropertyObserver;
import com.mitsubishielectric.ahu.app.engmode.common.components.UsbBroadcastManager;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.EngModeDataSource;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * @brief EngModeListModel class provides data to EngModeListFragment.
 */
public class EngModeListModel implements IEngModePropertyObserver, IEngModeListModel {

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of EngModeDataStub.
     */
    private EngModeDataSource mEngModeDataStub;

    /**
     * Instance of EngineeringPropertyPool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngineeringProperty denoting EngMode View.
     */
    private EngModeProperty mEngModeView;

    /**
     * Instance of IEngModeListModelNotify denoting EngModeMainPresenter.
     */
    private IEngModeListModelNotify mEngModeMainPresenter;

    /**
     * Instance of EngineeringProperty denoting EngMode ID.
     */
    private EngModeProperty mEngModeId;

    /**
     * Instance of EngineeringProperty denoting Changed EngMode ID.
     */
    private EngModeProperty mChangedEngModeId;

    /**
     * Instance of FragmentActivity.
     */
    private FragmentActivity mContext;

    /**
     * Instance of Handler.
     */
    private final Handler mHandler = new Handler(Looper.getMainLooper());


    private int mNextWriteStatus = 0;

    private boolean mUsbDetachedStatus = false;

    private UsbBroadcastManager mUsbBroadcastManager = new UsbBroadcastManager();

    /**
     * Instance variable for PersonalAccountInterfaceManager.
     */
    private PersonalAcctInterfaceManager mPersonalAccountInterfaceManager =
            PersonalAcctInterfaceManager.getInstance();

    /**
     * Variable to hold usb folder
     */
    private String mUsbFolder = "";

    /**
     * Variable to hold Runnable instance
     */
    private final Runnable mTimerToWait = new Runnable() {
        @Override
        public void run() {
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_LIST_WAIT_TIMER_STATUS, mNextWriteStatus);
            switch (mNextWriteStatus) {
                case EngModeHmiConstants.WriteStatus.WRITE_USER_PROFILE:
                    if (!mUsbDetachedStatus) {
                        createFileForUserSettingsData();
                    }
                    break;
                case EngModeHmiConstants.WriteStatus.WRITE_USER_SETTING:
                    if (!mUsbDetachedStatus) {
                        unregisterUsbreceiver();
                        mEngModeMainPresenter.dismissDialog();
                        mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                                + EngModeHmiConstants.ENGMODE_DOWNLOAD_COMPLETED);
                    }
                    break;
                default:
                    break;
            }
        }
    };

    /**
     * @brief Constructor of EngModeListModel class.
     * @param context : context of FragmentActivity
     */
    public EngModeListModel(FragmentActivity context) {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mContext = context;
        mEngModePropertyPool = EngModePropertyPool.getInstance();
        mUsbBroadcastManager.addListModelNotifyListener(EngModeListModel.this);
        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mEngModeView = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_VIEW);
            mEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants.EngModePropertyId
                    .ENG_MODE_ID);
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        }
        mEngModeDataStub = EngModeDataSource.getInstance();
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to startObserver observer.
     */
    public void startObserving() {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_DETAIL_MODEL_REGISTER_OBSERVER);
        mChangedEngModeId.registerObserver(this);
    }

    /**
     * @brief Method used to stopObserver observer.
     */
    public void stopObserving() {
        mLogerInstance.info(EngModeLogIds.ENG_MODE_DETAIL_MODEL_UNREGISTER_OBSERVER);
        mChangedEngModeId.unRegisterObserver(this);
    }

    /**
     * @brief Method for adding Presenter Listener.
     * @param presenterListener : object of IEngModeDetailModelNotify.
     */
    public void addPresenterListener(IEngModeListModelNotify presenterListener) {
        if (presenterListener != null) {
            mEngModeMainPresenter = presenterListener;
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_PRESENTER_LISTENER_NULL);
        }
    }

    /**
     * @brief Method to update EngMode details.
     * @param position : EngMode Details item position.
     */
    @Override
    public void updateEngModeDetails(int position) {
        TraceLog.entryLog();
        if (position >= 0) {
            mEngModeView.setPropertyData(EngModeHmiConstants
                    .EngModeViewId.ENG_MODE_DETAIL_LIST_VIEW);
            mEngModeId.setPropertyData(position);
        } else {
            mLogerInstance.info(EngModeLogIds.ENG_MODE_LIST_MODEL_UPDATE_ENGMODE_INDEX_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Active view Id.
     * @return  int: Property Id.
     */
    @Override
    public int getActiveEngModeId() {
        return mEngModeId.getPropertyData();
    }


    /**
     * @brief Method to get EngMode item list.
     * @return EngModeListItem: ArrayList.
     */
    @Override
    public List<EngModeListItem> getEngModeMainList() {
        return mEngModeDataStub.getEngModeMainList();
    }

    /**
     * @brief Method to register receiver for USB device detached or attach
     */
    public void registerUsbreceiver() {
        mUsbBroadcastManager.registerUsbDettachReceiver(mContext);
        mUsbBroadcastManager.registerUsbAttachReceiver(mContext);
    }

    /**
     * @brief Method to unregister receiver for USB device detached or attach
     */
    public void unregisterUsbreceiver() {
        mUsbBroadcastManager.unRegisterReceiver(mContext);
    }


    /**
     * @brief method to update usb information.
     */
    public void notifyUsbStatus(boolean usbDetachedStatus) {
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_LIST_NOTIFY_USB_DETACHED, usbDetachedStatus);
        mUsbDetachedStatus = usbDetachedStatus;
        int propertyUsbStatus = EngModeHmiConstants.EngModeMainList.USB_INFORMATION_DEVICE_STATUS;
        int propertyUsbCeId = EngModeHmiConstants.EngModeMainList.USB_INFORMATION_CE_DEVICE_ID;
        List<EngModeAppListItem> mUsbDevicelist = mUsbBroadcastManager.getUsbDeviceInfo(mContext);

        if (!mUsbDetachedStatus) {
            updateData(propertyUsbStatus, EngModeHmiConstants.ENGMODE_STATUS_CONNECTED);
            final int max = mUsbDevicelist.size();
            for (int i = 0; i < max; i++) {
                updateData(propertyUsbCeId, mUsbDevicelist.get(i).getPropertyValue());
            }
        } else {
            mEngModeMainPresenter.dismissDialog();
            updateData(propertyUsbStatus, EngModeHmiConstants.NO_CONNECTED_DEVICE);
            updateData(propertyUsbCeId, EngModeHmiConstants.CE_DEVICE_ID);
        }

    }

    /**
     * @brief method to update Data to the property pool.
     */
    private void updateData(int propertyName, String propertyValue) {
        List<EngModeListItem> detailList = mEngModePropertyPool
                .getEngModeDetailList();
        for (int i = 0; i < detailList.size(); i++) {
            if (detailList.get(i).getPropertyId() == propertyName) {
                detailList.get(i).setPropertyValue(propertyValue);
                break;
            }
        }
        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(propertyName);
    }

    /**
     * @brief method to update Data to the property pool.
     * @param propertyType : property type
     * @param data : data
     */
    @Override
    public void notifyPropertyChange(int propertyType, int data) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief method to update Data to the property pool.
     * @param propertyId : property id
     * @param propertyValue : property Value
     */
    public void downloadOrRestoreDataToUsb(int propertyId, String propertyValue) {
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_DETAIL_LIST_DOWNLOAD_OR_RESTORE_KIND, propertyId);
        switch (propertyId) {
            case EngModeHmiConstants.EngModeMainList.DOWNLOAD_USER_DATA:
                mUsbDetachedStatus = false;
                registerUsbreceiver();
                createFileForUserProfileData();
                break;
            case EngModeHmiConstants.EngModeMainList.RESTORE_USER_DATA:
                mUsbDetachedStatus = false;
                mNextWriteStatus = EngModeHmiConstants.WriteStatus.RESTORE_USER_SETTING_DATA;
                registerUsbreceiver();
                restoreUserData();
                break;
            default:
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_INVALID_DOWNLOAD_RESTORE);

                break;
        }
    }

    /**
     * @brief method to update Data to the property pool.
     */
    public void updateDisplayToast() {
        switch (mNextWriteStatus) {
            case EngModeHmiConstants.WriteStatus.WRITE_USER_PROFILE:
            case EngModeHmiConstants.WriteStatus.WRITE_USER_SETTING:
                mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                        + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                unregisterUsbreceiver();
                break;
            case EngModeHmiConstants.WriteStatus.RESTORE_USER_SETTING_DATA:
                mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                        + EngModeHmiConstants.ENGMODE_RESTORE_FAILED);
                unregisterUsbreceiver();
                mNextWriteStatus = 0;
                break;
            default:
                break;
        }
    }


    /**
     * @brief Method to download user settings data.
     */
    private void createFileForUserProfileData() {
        TraceLog.entryLog();
        if (!isValidFolderFound()) {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_USER_DATA_FOLDER_NOT_FOUND);
            unregisterUsbreceiver();
            mEngModeMainPresenter.dismissDialog();
            mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
            return;
        }

        new Thread(() -> {
            String profileData = PersonalAcctInterfaceManager.getInstance().getPersonalAccountData();
            String filePath = MOUNT_FOLDER + mUsbFolder + File.separator
                    + EngModeHmiConstants.FILE_USER_ACCOUNT_DATA;

            if (createFileAnWriteData(filePath, profileData)) {
                mNextWriteStatus = EngModeHmiConstants.WriteStatus.WRITE_USER_PROFILE;
                mHandler.removeCallbacks(mTimerToWait);
                mHandler.postDelayed(mTimerToWait, EngModeHmiConstants.USB_WRITING_WAIT_TIME);
            } else {
                if (!mUsbDetachedStatus) {
                    mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_USER_SETTINGS_FILE_WRITE_ERROR);
                    unregisterUsbreceiver();
                    mEngModeMainPresenter.dismissDialog();
                    mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                            + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                }
            }
        }).start();
    }

    /**
     * @brief Method to download user profile data.
     */
    private void createFileForUserSettingsData() {
        TraceLog.entryLog();
        if (!isValidFolderFound()) {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_USER_SETTING_DATA_FOLDER_NOT_FOUND);
            unregisterUsbreceiver();
            mEngModeMainPresenter.dismissDialog();
            mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
            return;
        }
        String settingsData = PersonalAcctInterfaceManager.getInstance().getPersonalSettingsData();
        String filePath = MOUNT_FOLDER + mUsbFolder + File.separator + EngModeHmiConstants.FILE_USER_SETTINGS_DATA;

        try {
            File file = new File(filePath);
            if (file.exists()) {
                boolean status = file.delete();
                Log.i(EngModeHmiConstants.TAG, "delete success" + status);
            }
            if (file.createNewFile()) {
                new Handler().postDelayed(() -> {
                    BufferedWriter bufferedWriter = null;
                    FileWriter writer = null;
                    try {
                        writer = new FileWriter(file);
                        bufferedWriter = new BufferedWriter(writer);
                        bufferedWriter.write(settingsData);
                        bufferedWriter.flush();
                        mNextWriteStatus = EngModeHmiConstants.WriteStatus.WRITE_USER_SETTING;
                        mHandler.removeCallbacks(mTimerToWait);
                        mHandler.postDelayed(mTimerToWait, EngModeHmiConstants.USB_WRITING_WAIT_TIME);
                    } catch (IOException ex) {
                        TraceLog.exceptionLog(EngModeHmiConstants.TAG, ex);
                        mLogerInstance.warn(EngModeLogIds.ENG_MODE_USER_SETTING_DATA_ERROR, ex.getMessage());
                        if (!mUsbDetachedStatus) {
                            unregisterUsbreceiver();
                            mEngModeMainPresenter.dismissDialog();
                            mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                        }
                    } finally {
                        try {
                            if (bufferedWriter != null) {
                                bufferedWriter.close();
                            }
                            if (writer != null) {
                                writer.close();
                            }

                        } catch (IOException e) {
                            TraceLog.exceptionLog(EngModeHmiConstants.TAG + WRITE_TO_FILE_IO_EXCEPTION, e);
                            mLogerInstance.warn(EngModeLogIds.ENG_MODE_USER_SETTING_DATA_ERROR, e.getMessage());
                        }
                    }

                }, EngModeHmiConstants.USB_FILE_WRITE_TIME);

            } else {
                if (!mUsbDetachedStatus) {
                    mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_USER_PROFILE_FILE_CREATE_ERROR);
                    unregisterUsbreceiver();
                    mEngModeMainPresenter.dismissDialog();
                    mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                            + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
                }
            }
        } catch (IOException e) {
            TraceLog.exceptionLog(EngModeHmiConstants.TAG + WRITE_TO_FILE_IO_EXCEPTION,
                   e);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_IO_EXCEPTION_WRITE_TO_FILE);
            unregisterUsbreceiver();
            mEngModeMainPresenter.dismissDialog();
            mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                    + EngModeHmiConstants.ENGMODE_DOWNLOAD_FAILED);
        }
    }

    /**
     * @brief Method to create file and write data to the file.
     * @param filePath      filePath to crate file.
     * @param propertyValue vale to be written in file.
     * @return boolean : status of data write;
     */
    private boolean createFileAnWriteData(String filePath, String propertyValue) {
        boolean fileWriteStatus;
        FileWriter writer = null;
        BufferedWriter bufferedWriter = null;
        try {
            Log.i(EngModeHmiConstants.TAG, "filePath : " + filePath + " propertyValue  : " + propertyValue);
            File file = new File(filePath);
            if (file.exists()) {
                boolean status = file.delete();
                Log.i(EngModeHmiConstants.TAG, "delete success" + status);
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
            TraceLog.exceptionLog(EngModeHmiConstants.TAG + WRITE_TO_FILE_IO_EXCEPTION, e);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_IO_EXCEPTION_WRITE_TO_FILE);
            fileWriteStatus = false;
        } finally {
            try {
                if (bufferedWriter != null) {
                    bufferedWriter.close();
                }
                if (writer != null) {
                    writer.close();
                }

            } catch (IOException e) {
                TraceLog.exceptionLog(EngModeHmiConstants.TAG + WRITE_TO_FILE_IO_EXCEPTION, e);
            }
        }

        Log.i(EngModeHmiConstants.TAG, "write status : " + fileWriteStatus);
        return fileWriteStatus;
    }

    /**
     * @brief Method to check if valid folder is available inside USB
     * @return boolean  : validFolderFound.
     */
    private boolean isValidFolderFound() {
        boolean validFolderFound = false;
        File directory = new File(MOUNT_FOLDER);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_LIST_MODEL_USB_CAN_READ, directory.canRead());
        mLogerInstance.info(EngModeLogIds.ENG_MODE_LIST_MODEL_USB_CAN_WRITE, directory.canWrite());

        File[] files = directory.listFiles();
        if (files != null) {

            for (int i = 0; i < files.length; i++) {
                if (!(files[i].getName().startsWith("..")) && !(files[i].getName().startsWith("."))
                        && !(files[i].isFile()) && (files[i].isDirectory()) && (files[i].exists())) {
                    mUsbFolder = files[i].getName();
                    validFolderFound = true;
                    break;
                }
            }
        } else {
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_FILE_NULL);
        }

        TraceLog.exitLog();
        return validFolderFound;
    }

    /**
     * @brief Method to restore user data.
     */
    private void restoreUserData() {
        TraceLog.entryLog();
        Thread thread = new Thread(() -> restoreDataAfterDelay());
        thread.start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method restore User Data.
     */
    private void restoreDataAfterDelay() {
        String accountDataRestored;
        String settingsDataRestored;
        String userAccountData = readUserDataFromUsb(EngModeHmiConstants.FILE_USER_ACCOUNT_DATA);
        String userSettingsData = readUserDataFromUsb(EngModeHmiConstants.FILE_USER_SETTINGS_DATA);
        if (userAccountData == null || userSettingsData == null) {
            if (!mUsbDetachedStatus) {
                unregisterUsbreceiver();
                mEngModeMainPresenter.dismissDialog();
                mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                        + EngModeHmiConstants.ENGMODE_RESTORE_FAILED);
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTORE_USERDATA_DATA_IS_NULL);
            }
        } else if (userAccountData.equals(NO_FILE_FOUND) || userSettingsData.equals(NO_FILE_FOUND)) {
            if (!mUsbDetachedStatus) {
                unregisterUsbreceiver();
                mEngModeMainPresenter.dismissDialog();
                mEngModeMainPresenter.displayToast(EngModeHmiConstants.ENGMODE_NO_COMPATIBLE_FILE_FOUND);
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTORE_USERDATA_FILE_NOT_FOUND);
            }
        } else if (userAccountData.isEmpty() || userSettingsData.isEmpty()) {
            if (!mUsbDetachedStatus) {
                unregisterUsbreceiver();
                mEngModeMainPresenter.dismissDialog();
                mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                        + EngModeHmiConstants.ENGMODE_RESTORE_FAILED);
                mLogerInstance.warn(EngModeLogIds.ENG_MODE_RESTORE_SETTINGS_DATA_IS_NULL);
            }
        } else {
            accountDataRestored = mPersonalAccountInterfaceManager
                    .restoreUserAccountData(userAccountData);
            if (accountDataRestored != null) {
                settingsDataRestored = mPersonalAccountInterfaceManager
                        .restoreUserSettingsData(userSettingsData);
                if (settingsDataRestored != null) {
                    if (!mUsbDetachedStatus) {
                        unregisterUsbreceiver();
                        mEngModeMainPresenter.dismissDialog();
                        mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                                + EngModeHmiConstants.ENGMODE_RESTORE_COMPLETED);
                    }
                } else {
                    if (!mUsbDetachedStatus) {
                        unregisterUsbreceiver();
                        mEngModeMainPresenter.dismissDialog();
                        mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                                + EngModeHmiConstants.ENGMODE_RESTORE_FAILED);
                        mLogerInstance.warn(EngModeLogIds.ENG_MODE_PERSONAL_ACCOUNT_INTERFACE_MANAGER_IS_NULL);
                    }
                }
            } else {
                if (!mUsbDetachedStatus) {
                    unregisterUsbreceiver();
                    mEngModeMainPresenter.dismissDialog();
                    mEngModeMainPresenter.displayToast(EngModeHmiConstants.USER_DATA_MSG
                            + EngModeHmiConstants.ENGMODE_RESTORE_FAILED);
                    mLogerInstance.warn(EngModeLogIds.ENG_MODE_PERSONAL_ACCOUNT_INTERFACE_MANAGER_IS_NULL);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Read User data from USB/SD Card.
     * @param downloadUserdataString : file name.
     * @return dataFromFile : if success, returns content read from file else return error
     */
    public String readUserDataFromUsb(String downloadUserdataString) {
        TraceLog.entryLog();

        String dataFromFile = NO_FILE_FOUND;

        if (isValidFolderFound()) {
            String filename = MOUNT_FOLDER + mUsbFolder;
            File file = new File(filename, downloadUserdataString);
            StringBuilder text = new StringBuilder();
            BufferedReader bufferedReader = null;
            FileReader fileReader = null;
            if (file.exists()) {
                try {
                    fileReader = new FileReader(file);
                    bufferedReader = new BufferedReader(fileReader);
                    String line;
                    while ((line = bufferedReader.readLine()) != null) {
                        text.append(line);
                        text.append('\n');
                    }
                    dataFromFile = String.valueOf(text);
                } catch (IOException e) {
                    TraceLog.exceptionLog(EngModeHmiConstants.TAG + READ_FROM_FILE_IO_EXCEPTION,
                            e);
                    mLogerInstance.warn(EngModeLogIds.ENG_MODE_IO_EXCEPTION_READ_TO_FILE);
                    dataFromFile = null;
                } finally {
                    try {
                        if (bufferedReader != null) {
                            bufferedReader.close();
                        }
                        if (fileReader != null) {
                            fileReader.close();
                        }

                    } catch (IOException e) {
                        TraceLog.exceptionLog(EngModeHmiConstants.TAG
                                + "Error while closing the stream.", e);
                    }

                }
            } else {
                dataFromFile = NO_FILE_FOUND;
            }
        }

        TraceLog.exitLog();
        return dataFromFile;
    }

    /**
     * @brief Method to check usb availability.
     */
    public boolean isUsbAvailable() {
        return mUsbBroadcastManager.isUsbAvailable(mContext);
    }
}

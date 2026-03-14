/**
 * @file        DecryptContactTask.java
 * @brief       This class is used to handle contact decryption operation from Android DB
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Akhil Kailas H
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.File;

/**
 * @brief Async task used to handle decryption fetch operations
 */
public class DecryptContactTask extends AsyncTask<Boolean, Void, Boolean> {

    /**
     * Listener instance to decryption status fetch events
     */
    private  IDecryptionContactListener mListener;

    /**
     * Instance of EncryptionUtils
     */
    private EncryptionUtils mEncryptionUtils;

    /**
     * Instance of Log dog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance to store Application context
     */
    private Context mContext;

    /**
     * @brief Constructor
     * @param context : Context Instance
     * @param listener : Contacts decryption fetch event listener
     */
    DecryptContactTask(Context context, IDecryptionContactListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        mContext = context;
        mEncryptionUtils = new EncryptionUtils();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method invoked when contact db decryption is started
     */
    @Override
    protected void onPreExecute() {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onDecryptionStarted();
        }
        TraceLog.exitLog();
        super.onPreExecute();
    }

    /**
     * @brief Overridden method for handling the contacts fetch operation
     * @param booleans : Represents boolean information required for decryption operation
     */
    @Override
    protected Boolean doInBackground(Boolean[] booleans) {
        TraceLog.entryLog();
        boolean decryptionStatus = false;
        boolean encryptedFileExistingStatus = EncryptionUtils.isFileExists(
                PhoneServiceConstants.PHONE_DB_ENCRYPTED_FILE_NAME);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "encryptedFileExistingStatus:"
                + encryptedFileExistingStatus);
        mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_ENC_FILE_STATUS,
                encryptedFileExistingStatus);
        if (encryptedFileExistingStatus) {
            decryptionStatus = mEncryptionUtils.decryptDatabase(PhoneServiceConstants.PATH_TO_ENC_PHONE_DB,
                    PhoneServiceConstants.PATH_TO_TEMP_PHONE_DB);
            // CACDF-76509 : Database instances/files will be refreshed only when decryption status is true
            // else, db refresh or phonebook_db files will not be replaced.
            if (decryptionStatus) {
                File tempFile = new File(PhoneServiceConstants.PATH_TO_TEMP_PHONE_DB);
                File phoneDbFile = new File(PhoneServiceConstants.PATH_TO_PHONE_DB);
                boolean deleteStatus = mContext.deleteDatabase(PhoneServiceConstants.PHONE_DB_FILE_NAME);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_PH_DB_DEL_STATUS,
                        deleteStatus);
                boolean renameStatus = tempFile.renameTo(phoneDbFile);
                mLoggerInstance.info(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_RENAME_STATUS,
                        renameStatus);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Rename status:" + renameStatus);
                if (renameStatus) {
                    EncryptionUtils.deleteDatabase(PhoneServiceConstants.PHONE_DB_TEMP_FILE_NAME);
                }
            } else {
                mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_TEMPFILE_DBFILE_NULL,
                        String.valueOf(decryptionStatus));
            }
        } else {
            /*CACDF-117945:When no encrypted DB scenario(first time after flashing), decryptionStatus
            will be false. Which may affect the working of ShortcutManager functionalities. To fix
            this scenario, when no encrypted DB available, enabling decryptionStatus as true*/
            decryptionStatus = true;
            mLoggerInstance.warn(PhoneServiceLogIds.PS_CONTACT_MGR_NOTIF_VEH_PWR_STS_ENC_FILE_NOT_FOUND);
        }
        TraceLog.exitLog();
        return decryptionStatus;
    }

    /**
     * @brief Overridden method invoked when contact fetch is completed.
     * @param status : Boolean variable to store the decryption status.
     */
    @Override
    protected void onPostExecute(Boolean status) {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onDecryptionCompleted(status);
        }
        TraceLog.exitLog();
        super.onPostExecute(status);
    }

    /**
     * @brief Overridden method invoked when decryption is cancelled.
     */
    @Override
    protected void onCancelled() {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.onDecryptionCancelled();
        }
        TraceLog.exitLog();
        super.onCancelled();
    }

    /**
     * @brief Inteface to notify decryption status events
     */
    interface IDecryptionContactListener {

        /**
         * @brief Method to update decryption starts
         */
        void onDecryptionStarted();

        /**
         * @brief Method to update decryption completion status
         */
        void onDecryptionCompleted(boolean status);

        /**
         * @brief Method to update decryption cancelled status
         */
        void onDecryptionCancelled();
    }
}
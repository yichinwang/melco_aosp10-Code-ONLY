/**
 * @file        PersonalAccountServiceInterfaceManager.java
 * @brief       PersonalAccountServiceInterfaceManager provides service communication.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import static com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants.DATA_VALUE_ZERO;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.personalaccount.common.constant.LogUtilityConstants;
import com.mitsubishielectric.ahu.app.personalaccount.common.constant.UiConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceConnectionLog;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountKeyCallback;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAvatarData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief PersonalAccountServiceInterfaceManager is a common interface to other models to communicate
 *          with the service.
 */
public class PersonalAccountServiceInterfaceManager {

    /**
     * Instance of MvpServiceInterfaceManager
     */
    private static PersonalAccountServiceInterfaceManager sInstance
            = new PersonalAccountServiceInterfaceManager();

    /**
     * Instance of PersonalAccountKeyCallbackListener.
     */
    private final PersonalAccountKeyCallbackListener mPersonalAccountKeyCallbackListener = new
            PersonalAccountKeyCallbackListener();

    /**
     * Instance of PersonalAccountPropertyListener.
     */
    private final PersonalAccountPropertyListener mPersonalAccountPropertyListener = new
            PersonalAccountPropertyListener();

    /**
     * Instance of PersonalAccountServiceConnection.
     */
    private final PersonalAccountServiceConnection mPersonalAccountServiceConnection = new
            PersonalAccountServiceConnection();

    /**
     * Instance of IPersonalAccountServiceInterface.
     */
    private IPersonalAccountServiceInterface mPersonalAccountServiceInterface = null;

    /**
     * Instance of IPersonalAccountServiceCallback.
     */
    private IPersonalAccountServiceCallback mPersonalAccountServiceCallback = null;

    /**
     * Instance of PersonalAccountData.
     */
    private  PersonalAccountData mPersonalAccountData = null;

    /**
     * Status of PersonalAccountService Connection.
     */
    private boolean mIsServiceConnected = false;

    /**
     * Status of service Connection request.
     */
    private boolean mIsPopupRequest = false;

    /**
     * Instance of Log utility
     */
    private final LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PA_HMI_FUNCTION_ID);

    /**
     * Variable to represent full screen status
     */
    private boolean mFullScreenStatus = false;

    /**
     * Variable to represent restriction status
     */
    private boolean mRestrictionStatus = false;

    /**
     * Variable to represent application context
     */
    private Context mContext;

    /**
     * @brief Method to get the singleton instance of PersonalAccountServiceInterfaceManager class.
     * @return PersonalAccountServiceInterfaceManager: Service interface manager instance.
     */
    public static PersonalAccountServiceInterfaceManager getInstance() {
        return sInstance;
    }

    /**
     * @param context : Current context.
     * @brief Method to bind with personal account service.
     */
    public void bindServices(Context context) {
        if (mPersonalAccountServiceInterface == null && !isServiceConnected()) {
            Intent personalAccountServiceIntent = new Intent();
            personalAccountServiceIntent.setClassName(UiConstants.PA_SERVICE_PACKAGE_NAME,
                    UiConstants.PA_SERVICE_PACKAGE_NAME
                            + UiConstants.PA_SERVICE_CLASS_NAME);
            personalAccountServiceIntent.putExtra(UiConstants.ACCOUNT_BINDER_TYPE, UiConstants.HMI_BINDER_TYPE);
            if (context.bindService(personalAccountServiceIntent, mPersonalAccountServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_BINDING_SUCCESS);
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_BINDING_FAILURE);
            }
        }
    }

    /**
     * @brief Method to get all Account property
     * @return List&lt;PersonalAccountData&gt; : List of account data class.
     */
    public List<PersonalAccountData> getAllAccounts() {
        List<PersonalAccountData> allAccountData = new ArrayList<>();
        if (mPersonalAccountServiceInterface != null) {
            try {
                allAccountData = mPersonalAccountServiceInterface.getAllAccounts();
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ACCOUNTS_SIZE,
                        allAccountData.size());
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_SERVICE_EXCEPTION, remoteException.getMessage());
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SERVICE_NULL);
        }
        return allAccountData;
    }

    /**
     * @brief method to get memory seat feature availability
     * @param vehicleModel : The Vehicle Model
     * @return memory seat availability
     */
    public boolean isMemorySeatApplicable(int vehicleModel) {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_MEMORY_SEAT_VEHICLE_MODEL, vehicleModel);
        boolean status = false;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface.getMemorySeatProxiAvailability(vehicleModel);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_MEMORY_SEAT_APPLICABLE_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_MEMORY_SEAT_APPLICABLE_NULL_OBJECT);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_MEMORY_SEAT_STATUS, status);
        return status;
    }

    /**
     * @brief Method to switch account.
     * @param accountId : id of account.
     * @return int : status of operation, 1 for failure, 0 for success.
     */
    public int switchAccount(int accountId) {
        setRestrictionStatus(true);
        updateValueToProfilePropertyPool(PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE, 1);
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SWITCH_ACCOUNT_ID, accountId);
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface.setActiveAccount(accountId);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SWITCH_ACCOUNT_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SWITCH_ACCOUNT_NULL_OBJECT);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SWITCH_ACCOUNT_STATUS, status);
        return status;
    }

    /**
     * @brief Method to get personal account data for the given account id while account switching.
     * @param accountId : Id of switching account.
     * @return PersonalAccountData : Instance of personal account data
     */
    public PersonalAccountData onAccountSwitching(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ON_ACCOUNT_SWITCHING_ID, accountId);
        if (mPersonalAccountServiceInterface != null) {
            try {
                List<PersonalAccountData> list = mPersonalAccountServiceInterface.getAllAccounts();
                for (PersonalAccountData personalAccountData : list) {
                    if (accountId == personalAccountData.getId()) {
                        mPersonalAccountData = personalAccountData;
                        break;
                    }
                }
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_PA_DATA_REMOTE_EXCEPTION);
            }
        }
        return mPersonalAccountData;
    }

    /**
     * @brief Method to get available avatar data instance list.
     * @return List&lt;PersonalAvatarData&gt; : List of available avatar data instance.
     */
    public List<PersonalAvatarData> getAvailableAvatar() {
        List<PersonalAvatarData> personalAvatarDataList = new ArrayList<>();
        if (mPersonalAccountServiceInterface != null) {
            try {
                personalAvatarDataList = mPersonalAccountServiceInterface.getAvailableAvatars();
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_PA_DATA_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_AVAILABLE_AVATAR_NULL_OBJECT);
        }
        return personalAvatarDataList;
    }

    /**
     * @brief Method to get available avatar data instance list.
     * @return List&lt;PersonalAvatarData&gt; : List of available avatar data instance.
     */
    public List<PersonalAvatarData> getAvatarByCategory(String category) {
        List<PersonalAvatarData> personalAvatarDataList = new ArrayList<>();
        if (mPersonalAccountServiceInterface != null) {
            try {
                personalAvatarDataList = mPersonalAccountServiceInterface.getAvatarByCategory(category);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_GET_AVATAR_BYCATEGORY_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_AVAILABLE_AVATAR_NULL_OBJECT);
        }
        return personalAvatarDataList;
    }

    /**
     * @brief Method to get available avatar data instance list.
     * @param editAvatarFlag flag
     * @return List&lt;PersonalAvatarData&gt; : List of available avatar data instance.
     */
    public List<PersonalAvatarData> getAvailableAvatarCategory(boolean editAvatarFlag, int selectedAvatarId) {
        List<PersonalAvatarData> personalAvatarDataList = new ArrayList<>();
        if (mPersonalAccountServiceInterface != null) {
            try {
                personalAvatarDataList = mPersonalAccountServiceInterface
                        .getAvatarCategories(editAvatarFlag, selectedAvatarId);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_GET_AVAILABLE_AVATAR_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_AVAILABLE_AVATAR_NULL_OBJECT);
        }
        return personalAvatarDataList;
    }

    /**
     * @brief Method to add new account.
     * @param accountName : account name.
     * @param avatar : Account avatar.
     * @param restorePreference : Preference status.
     * @return int: Account creation status, 1 for failure, 0 for success.
     */
    /*public int addAccount(String accountName, int avatar, int restorePreference) {
        TraceLog.entryLog();
        updateValueToProfilePropertyPool(PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE, 1);
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNT_NAME, accountName);
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNT_AVATAR, avatar);
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNT_PREFERENCES, restorePreference);
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface.addAccount(accountName, avatar,
                        restorePreference);
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("addAccount remoteException", remoteException);
            }
        } else {
            TraceLog.log(Log.WARN, UiConstants.TAG, "addAccount null object ");
        }
        TraceLog.log(Log.INFO, UiConstants.TAG, "addAccount status = " + status);
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNT_STATUS, status);
        TraceLog.exitLog();
        return status;
    }*/

    /**
     * @brief Method to add new account.
     * @param accountName : account name.
     * @param avatar : Account avatar.
     * @return int: Account creation status, -1 for ADD_PROFILE_FAILED,
     *              greater than zero for success, -2 for ADD_PROFILE_FAILURE_MAX_REACHED.
     */
    public int addAccount(String accountName, int avatar, int cloudAccountStatus) {
        updateValueToProfilePropertyPool(PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE, 1);
        int status = PersonalAccountConstants.OperationStatus.ADD_PROFILE_FAILED;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface.addAccounts(accountName, avatar, cloudAccountStatus);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACC_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACC_NULL_OBJECT);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNTS_STATUS, status);
        return status;
    }

    /**
     * @brief Method to add new account.
     * @param accountId : account id.
     * @param preference : Preference status.
     * @return int: Account creation status, 1 for failure, 0 for success.
     */
    public int addKeepCurrentRestoreDefaultDetails(int accountId, int preference) {
        updateValueToProfilePropertyPool(PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE, 1);
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNT_PREFERENCES, preference);
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface
                        .addKeepCurrentRestoreDefaultDetails(accountId, preference);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACC_REMOTE_EXCEPTION);

            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACC_NULL_OBJECT);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ADD_ACCOUNT_STATUS, status);
        return status;
    }


    /**
     * @brief Method to get active account.
     * @return PersonalAccountData : Active Personal account data instance.
     */
    public PersonalAccountData getActiveAccount() {
        PersonalAccountData accountData = new PersonalAccountData();
        if (mPersonalAccountServiceInterface != null) {
            try {
                accountData = mPersonalAccountServiceInterface.getActiveAccount();
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_ACTIVE_ACC_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_ACTIVE_ACC_NULL_OBJECT);
        }
        return accountData;
    }

    /**
     * @brief Method to set new account name.
     * @param accountId : id of account.
     * @param newName : New account name.
     * @return int : Status of account name set operation, 1 for failure, 0 for success.
     */
    public int setAccountName(int accountId, String newName) {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_NAME_ACCOUNT_ID, accountId);
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface.setAccountName(accountId, newName);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants
                                .PA_SERVICE_INTERFACE_MANAGER_SET_ACC_NME_REMOTE_EXCEPTION,
                        remoteException.getMessage());
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACC_NME_NULL_OBJECT);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_NAME_STATUS, status);
        return status;
    }

    /**
     * @brief Method to set popup size.
     * @param accountId : id of account.
     * @param size : Popup size need to set.
     * @return int : Status of popup size set operation, 1 for failure, 0 for success.
     */
    public int setAccountPopupSize(int accountId, int size) {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_POPUP_ACCOUNT_ID, accountId);
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_POPUP_NEW_SIZE, size);
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface.setAccountPopupSize(accountId, size);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACC_POPUO_SIZE_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACC_POPUO_SIZE_NULL_OBJECT);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACCOUNT_POPUP_STATUS, status);
        return status;
    }

    /**
     * @brief Method to set the memory seat number.
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     * @return int : Status of memory seat change operation, 1 for failure, 0 for success.
     */
    public int setAccountMemorySeat(int accountId, int memorySeatNumber) {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_MEMORY_SEAT_ACCOUNT_ID, accountId);
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_MEMORY_SEAT_NUMBER, memorySeatNumber);
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface.setAccountMemorySeat(accountId,
                        memorySeatNumber);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACC_MEMORY_SEAT_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACC_MEMORY_SEAT_NULL_OBJECT);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_MEMORY_SEAT_STATUS, status);
        return status;
    }

    /**
     * @brief Method to set the memory seat number.
     * @param accountId : id of account.
     * @param memorySeatNumber : Memory seat number.
     */
    public void changeAccountMemorySeat(int accountId, int memorySeatNumber) {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_MEMORY_SEAT_ACCOUNT_ID, accountId);
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_MEMORY_SEAT_NUMBER, memorySeatNumber);
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        if (mPersonalAccountServiceInterface != null) {
            try {
                mPersonalAccountServiceInterface.changeAccountMemorySeat(accountId,
                        memorySeatNumber);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_CHNG_ACTV_MEMORY_SEAT_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_SERVICE_INTERFACE_MANAGER_CHNG_ACTC_MEMORY_SEAT_NULL_OBJECT);
        }
        mLogUtility.info(LogUtilityConstants
                .PA_SERVICE_INTERFACE_MANAGER_SET_MEMORY_SEAT_STATUS, status);
    }



    /**
     * @brief change memory seat of current account using hard key
     * @param accountId : Id of account.
     * @param selectedMemorySeat : selectedMemorySeat
     * @return int : Status of memory seat change operation, 1 for failure, 0 for success.
     */
    public int setHardKeyMemorySeatToAccount(int accountId, int selectedMemorySeat) {
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface.setHardKeyMemorySeatToAccount(accountId,
                        selectedMemorySeat);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_SET_HARDKEY_MEMORY_SEAT_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants
                    .PA_SERVICE_INTERFACE_MANAGER_SET_HARDKEY_MEMORY_SEAT_NULL_OBJECT);
        }
        return status;
    }

    /**
     * @brief Method to set account avatar.
     * @param accountId : Id of account.
     * @param avatar : New avatar id.
     * @return int : Status of avatar set operation, 1 for failure, 0 for success.
     */
    public int setAccountAvatar(int accountId, int avatar) {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_AVATAR_ACCOUNT_ID, accountId);
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_AVATAR_ID, avatar);
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface.setAccountAvatar(accountId, avatar);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACC_AVATAR_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_ACC_AVATAR_NULL_OBJECT);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_AVATAR_STATUS, status);
        return status;
    }

    /**
     * @brief Method to set account order
     * @param accountOrder : Account List.
     * @return int : Status of account reorder.
     */
    public int setProfileOrder(List<String> accountOrder) {
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        if (mPersonalAccountServiceInterface != null) {
            try {
                status = mPersonalAccountServiceInterface.setAccountOrder(accountOrder);
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_PROFILE_RECODER_REMOTE_EXCEPTION);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_PROFILE_RECODER_NULL_OBJECT);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_PROFILE_ORDER_STATUS, status);
        return status;
    }

    /**
     * @brief Method to delete currently selected account.
     * @param accountId : Id of currently selected account.
     * @return int : Status of account deletion.
     */
    public int deleteAccount(int accountId) {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_DELETE_ACCOUNT_ID, accountId);
        setRestrictionStatus(true);
        updateValueToProfilePropertyPool(PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE, 1);
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        try {
            if (mPersonalAccountServiceInterface != null) {
                status = mPersonalAccountServiceInterface.deleteAccount(accountId);
            } else {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_DELETE_ACC_FAILED);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_DELETE_ACC_REMOTE_EXCEPTION);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_DELETE_ACCOUNT_STATUS, status);
        return status;
    }

    /**
     * @brief Method to switch to last active account.
     * @return int : Status of switch to last active account.
     */
    public int switchToLastActiveAccount() {
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        try {
            if (mPersonalAccountServiceInterface != null) {
                status = mPersonalAccountServiceInterface.switchToLastActiveAccount();
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_SWITCH_TO_LAST_ACTIVE_ACCOUNT_DELETION_FAILED);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants
                    .PA_SERVICE_INTERFACE_MANAGER_SWITCH_TO_LAST_ACTIVE_ACC_REMOTE_EXCEPTION);

        }
        mLogUtility.info(LogUtilityConstants
                .PA_SERVICE_INTERFACE_MANAGER_SWITCH_TO_LAST_ACTIVE_ACCOUNT_STATUS, status);
        return status;
    }

    /**
     * @brief Method to get value of Driver Distraction status.
     * @return int : Distraction status; 0 for not restricted state, 1 for restricted state.
     */
    public int getDistractionJudgementState() {
        int status = PersonalAccountConstants.JudgmentState.NOT_RESTRICTED;
        try {
            if (mPersonalAccountServiceInterface != null) {
                status = mPersonalAccountServiceInterface.getDriverDistractionState();
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_GET_DD_JUDGMENT_STATE_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_DD_JUDGMENT_REMOTE_EXCEPTION);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_DD_JUDGMENT_STATUS, status);
        return status;
    }

    /**g
     * @brief Method to play bonk tone for driver distraction
     */
    public void playBonkTone() {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_PLAY_BONK_TONE_ENTRY);
        try {
            if (mPersonalAccountServiceInterface != null) {
                mPersonalAccountServiceInterface.playBonkTone();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_PLAY_BONK_TONE_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_PLAY_BONK_TONE_REMOTE_EXCEPTION);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_PLAY_BONK_TONE_EXIT);
    }

    /**
     * @brief This method request to play confirm tone after a key press.
     */
    public void playKeyPressTone() {
        try {
            if (mPersonalAccountServiceInterface != null) {
                mPersonalAccountServiceInterface.playKeyPressTone();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_PLAY_KEY_PRESS_TONE_NULL_INSTANCE);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_PLAY_KEY_PRESS_TONE_REMOTE_EXCEPTION);
        }
    }

    /**
     * @brief Method to get vehicle model
     * @return int : vehicle model
     */
    public int getVehicleModel() {
        int vehicleModel = PersonalAccountConstants.INVALID_VEHICLE_CONFIGURATION;
        try {
            if (mPersonalAccountServiceInterface != null) {
                vehicleModel = mPersonalAccountServiceInterface.getVehicleModel();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_VEHICLE_MODEL_NULL_INSTANCE);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_VEHICLE_MODEL_REMOTE_EXCEPTION);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_VEHICLE_MODEL, vehicleModel);
        return vehicleModel;
    }

    /**
     * @brief Method for notify event notification about add new account.
     */
    public String getCurrentCpaAccountName() {
        String sCloudAccountName = "";
        try {
            sCloudAccountName = mPersonalAccountServiceInterface.getCurrentCpaAccountName();
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_CURRENT_ACC_NME_REMOTE_EXCEPTION);
        }
        return sCloudAccountName;
    }

    /**
     * @brief Method to notify an event top service
     * @param eventType : Event type
     */
    public void notifyAppEvent(int eventType) {
        try {
            mPersonalAccountServiceInterface.notifyAppEvent(eventType);
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_NOTIFY_APP_EVENT_REMOTE_EXCEPTION);
        }
    }

    /**
     * @brief Method to set valet mode pin number
     * @param pinNumber : valet mode pin number
     */
    public void setValetModePinNumber(String pinNumber) {
        try {
            if (mPersonalAccountServiceInterface != null) {
                mPersonalAccountServiceInterface.setValetModePinNumber(pinNumber);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_SET_VALET_MODE_PIN_NMBR_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants
                    .PA_SERVICE_INTERFACE_MANAGER_SET_VALET_MODE_PIN_NMBR_REMOTE_EXCEPTION);
        }
    }

    /**
     * @brief Method to getLastActiveProfileScreen
     * @return int : lastActiveProfileScreen
     */
    public int getLastActiveProfileScreen() {
        int lastActiveProfileScreen = DATA_VALUE_ZERO;
        try {
            if (mPersonalAccountServiceInterface != null) {
                lastActiveProfileScreen = mPersonalAccountServiceInterface.getLastActiveProfileScreen();
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_LAST_ACTIVE_PROFILE_SCREEN_ID,
                        lastActiveProfileScreen);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_GET_LAST_ACTIVE_PROFILE_SCREEN_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants
                    .PA_SERVICE_INTERFACE_MANAGER_GET_LAST_ACTIVE_PROFILE_SCREEN_REMOTE_EXCEPTION);
        }
        return lastActiveProfileScreen;
    }

    /**
     * @brief Method to set lastActiveProfileScreen id
     * @param lastActiveProfileScreen : lastActiveProfileScreen
     */
    public void setLastActiveProfileScreen(int lastActiveProfileScreen) {
        try {
            if (mPersonalAccountServiceInterface != null) {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SET_LAST_ACTIVE_PROFILE_SCREEN_ID,
                        lastActiveProfileScreen);
                mPersonalAccountServiceInterface.setLastActiveProfileScreen(lastActiveProfileScreen);
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_SET_LAST_ACTIVE_PROFILE_SCREEN_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants
                    .PA_SERVICE_INTERFACE_MANAGER_SET_LAST_ACTIVE_PROFILE_SCREEN_REMOTE_EXCEPTION);
        }
    }



    /**
     * @brief Method to activate valet mode
     * @return int : status of operation
     */
    public int activateValetMode() {
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        setRestrictionStatus(true);
        updateValueToProfilePropertyPool(PersonalAccountConstants.Property.TAB_RESTRICTION_STATE_CHANGE, 1);
        try {
            if (mPersonalAccountServiceInterface != null) {
                status = mPersonalAccountServiceInterface.activateValetMode();
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_ACTIVATE_VALET_MODE_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_ACTIVATE_VALET_MODE_REMOTE_EXCEPTION);
        }
        return status;
    }

    /**
     * @brief Method to get valet mode pin number
     * @return String : Valet mode pin number
     */
    public String getValetModePinNumber() {
        String valetModePinNumber = null;
        try {
            if (mPersonalAccountServiceInterface != null) {
                valetModePinNumber = mPersonalAccountServiceInterface.getValetModePinNumber();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_VALET_MODE_PIN_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_VALET_MODE_PIN_REMOTE_EXCEPTION);
        }
        return valetModePinNumber;
    }

    /**
     * @brief Method to deactivate valet mode
     * @return int : status of operation
     */
    public int deactivateValetMode() {
        int status = PersonalAccountConstants.OperationStatus.FAILURE;
        try {
            if (mPersonalAccountServiceInterface != null) {
                status = mPersonalAccountServiceInterface.deactivateValetMode();
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_DEACTIVATE_VALET_MODE_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants
                    .PA_SERVICE_INTERFACE_MANAGER_DEACTIVATE_VALET_MODE_REMOTE_EXCEPTION);
        }
        return status;
    }

    /**
     * @brief Method to get valet mode status
     * @return int : status of valet mode
     */
    public int getValetModeStatus() {
        int status = PersonalAccountConstants.VALET_MODE_NOT_ACTIVE;
        try {
            if (mPersonalAccountServiceInterface != null) {
                status = mPersonalAccountServiceInterface.valetModeStatus();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_VALET_MODE_STATUS_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_VALET_MODE_STATUS_REMOTE_EXCEPTION);
        }
        return status;
    }

    /**
     * @brief Method to get valet mode status
     * @return int : status of valet mode
     */
    public boolean getCloudConnectionStatus() {
        boolean status = false;
        try {
            if (mPersonalAccountServiceInterface != null) {
                status = mPersonalAccountServiceInterface.getCloudConnectionStatus();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_CLOUD_CNCTN_STATUS_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_CLOUD_CNTN_STATUS_REMOTE_EXCEPTION);
        }
        return status;
    }


    /**
     * @brief Method to get account switch status
     * @return int : status of account switch
     */
    public int getAccountSwitchStatus() {
        int status = PersonalAccountConstants.ACCOUNT_SWITCH_NOT_COMPLETED;
        try {
            if (mPersonalAccountServiceInterface != null) {
                status = mPersonalAccountServiceInterface.accountSwitchStatus();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_ACC_SWITCH_STATUS_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_ACC_SWITCH_STATUS_REMOTE_EXCEPTION);
        }
        return status;
    }

    /**
     * @brief Method to start timer
     */
    public void startTimer() {
        try {
            if (mPersonalAccountServiceInterface != null) {
                mPersonalAccountServiceInterface.startTimer();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_START_TIMER_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_START_TIMER_REMOTE_EXCEPTION);
        }
    }

    /**
     * @brief Method to get timer running status
     * @return int : Timer running status
     */
    public int getTimerRunningStatus() {
        int timerRunningStatus = PersonalAccountConstants.TIMER_STOPPED;
        try {
            if (mPersonalAccountServiceInterface != null) {
                timerRunningStatus = mPersonalAccountServiceInterface.getTimerRunningStatus();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_TIMER_RUNNING_STATUS_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants
                    .PA_SERVICE_INTERFACE_MANAGER_GET_TIMER_RUNNING_STATUS_REMOTE_EXCEPTION);
        }
        return timerRunningStatus;
    }

    /**
     * @brief Method to get top activity
     * @return String : Top activity name
     */
    public String getTopActivity() {
        String topActivityName = null;
        try {
            if (mPersonalAccountServiceInterface != null) {
                topActivityName = mPersonalAccountServiceInterface.getTopActivity();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_TOP_ACTIVITY_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_GET_TOP_ACTIVITY_REMOTE_EXCEPTION);
        }
        return topActivityName;
    }

    /**
     * @brief Interface to register tune knob service.
     */
    public void tuneKnobRegisterService() throws RemoteException {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_REGISTER_ENTRY);
        if (mPersonalAccountServiceInterface != null) {
            mPersonalAccountServiceInterface.tuneKnobRegisterService();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_REGISTER_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_REGISTER_EXIT);
    }

    /**
     * @brief Interface to unregister tune knob service.
     */
    public void tuneKnobUnRegisterService() throws RemoteException {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_UNREGISTER_ENTRY);
        if (mPersonalAccountServiceInterface != null) {
            mLogUtility.info(LogUtilityConstants.PA_SERVC_INTRFC_MNGR_TUNEKNB_RGSTR_SRV_INTRFC_NOT_NULL);
            if (isServiceConnected()) {
                mPersonalAccountServiceInterface.tuneKnobUnRegisterService();
            } else {
                serviceBindRequest(mContext.getApplicationContext(), false);
            }
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_UNREGISTER_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_UNREGISTER_EXIT);
    }

    /**
     * @brief Interface to register back key service.
     */
    public void backKeyRegisterService() throws RemoteException {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_REGISTER_ENTRY);
        if (mPersonalAccountServiceInterface != null) {
            mPersonalAccountServiceInterface.backKeyRegisterService();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_REGISTER_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_REGISTER_EXIT);
    }

    /**
     * @brief Interface to unregister back key service.
     */
    public void backKeyUnRegisterService() throws RemoteException {
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_UNREGISTER_ENTRY);
        if (mPersonalAccountServiceInterface != null) {
            mPersonalAccountServiceInterface.backKeyUnRegisterService();
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_UNREGISTER_NULL);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_UNREGISTER_EXIT);
    }

    /**
     * @brief Method to set full screen status
     * @param status : status of full screen visibility
     */
    public void setFullScreenStatus(boolean status) {
        mFullScreenStatus = status;
    }

    /**
     * @brief Method to get full screen status
     * @return boolean : full screen status
     */
    public boolean getFullScreenStatus() {
        return mFullScreenStatus;
    }

    /**
     * @brief Method to set restriction status
     * @param status : loading status
     */
    public void setRestrictionStatus(boolean status) {
        mRestrictionStatus = status;
    }

    /**
     * @brief Method to get restriction status
     * @return boolean : loading status
     */
    public boolean getRestrictionStatus() {
        return mRestrictionStatus;
    }

    /**
     * @brief Method to set data to Profile property pool
     * @param property : Profile property name.
     * @param value : value to set.
     */
    private void updateValueToProfilePropertyPool(int property, int value) {
        String updatePoolStatus = "Property" + property + "value" + value;
        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_UPDATE_POOL_PROPERTY, updatePoolStatus);
        PersonalAccountPropertyPool instance = PersonalAccountPropertyPool.getInstance();
        instance.getObservable(property).setData(value);
    }

    /**
     * @brief Method to set unbind the Personal Account service.
     * @param context instance of Context
     */
    public void unBindServices(Context context) {
        if (isServiceConnected() && context != null) {
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_UNBIND_SUCCESS);
            mPersonalAccountServiceInterface = null;
            context.unbindService(mPersonalAccountServiceConnection);
            mIsServiceConnected = false;
        } else {
            String info = "mPersonalAccountServiceConnection null or serviceConnect:" + isServiceConnected();
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_UNBIND_FAILED, info);
        }
    }

    /**
     * @brief Method to get the status of service connection
     */
    public boolean isServiceConnected() {
        return mIsServiceConnected;
    }

    /**
     *
     * @param appContext Instance of Context
     * @param isPopupRequest type of bind request whether from HMI or Welcome popup
     */
    public void serviceBindRequest(Context appContext, boolean isPopupRequest) {
        this.mIsPopupRequest = isPopupRequest;
        this.mContext = appContext;
        if (!isServiceConnected()) {
            mLogUtility.info(LogUtilityConstants.PA_SERV_INTRFC_MNGR_BIND_REQ_SERV_CNCTD);
            bindServices(appContext);
        } else {
            mLogUtility.info(LogUtilityConstants.PA_SERV_INTRFC_MNGR_BIND_REQ_SERV_NOT_CNCTD);
            if (!isPopupRequest) {
                updateValueToProfilePropertyPool(PersonalAccountConstants.Property
                        .PROFILE_SERVICE_CONNECTION, UiConstants.SERVICE_CONNECTION_SUCCESS);
            }
        }

    }

    /**
     * @brief Interface to get avatar shape.
     */
    public boolean isAvatarShapeSquare() {
        boolean isSquare = false;
        try {
            if (mPersonalAccountServiceInterface != null) {
                isSquare = mPersonalAccountServiceInterface.isAvatarShapeSquare();
            } else {
                mLogUtility.info(LogUtilityConstants.PA_SERV_INTERFACE_MNGR_IS_AVATAR_SHAPE_SQUARE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLogUtility.warn(LogUtilityConstants.PA_SERV_INTERFACE_MNGR_IS_AVATAR_SHAPE_SQUARE_REMOTE_EXCEPTION);
        }
        mLogUtility.info(LogUtilityConstants.PA_SERV_INTERFACE_MNGR_IS_AVATAR_SHAPE, isSquare);
        return isSquare;
    }

    /**
     * method to clear instance.
     */
    public void nullifyActivityContext() {
        mContext = null;
    }

    /**
     * Interface implementation for Personal account ServiceConnection.
     */
    private class PersonalAccountServiceConnection implements ServiceConnection {

        /**
         * Instance of ServiceConnectionLog
         */
        private final ServiceConnectionLog mServiceConnectionLog = new ServiceConnectionLog(LogUtility
                .PA_HMI_FUNCTION_ID, PersonalAccountServiceConnection.class.getName());

        /**
         * @brief Method invokes when service is connected.
         * @param name : Component name.
         * @param service : Service object.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mServiceConnectionLog.logOnServiceConnected();
            if (service != null) {
                mLogUtility.info(LogUtilityConstants.PA_SERV_INTRFC_MNGR_ONSRV_CNCTD_SRVC_CNCTD);
                try {
                    addDeathRecipient(service);
                    mPersonalAccountServiceCallback = IPersonalAccountServiceCallback.Stub.asInterface(service);
                    mLogUtility.info(LogUtilityConstants.PA_SERV_INTRFC_MNGR_ONSRV_CNCTD_SRVC_CALL_BACK);
                    if (mPersonalAccountServiceCallback != null) {
                        mLogUtility.info(LogUtilityConstants.PA_SERV_INTRFC_MNGR_ONSRV_CNCTD_SRVC_CALL_BACK_NOTNULL);
                        mPersonalAccountServiceInterface = mPersonalAccountServiceCallback
                                .registerSyncConnection();
                        mPersonalAccountServiceCallback.registerCallback(mPersonalAccountPropertyListener);
                        mPersonalAccountServiceCallback
                                .addExternalInputKeyCallback(mPersonalAccountKeyCallbackListener);
                        if (mPersonalAccountServiceInterface != null) {
                            mPersonalAccountServiceInterface.setHmiIsConnected(true);
                            mLogUtility.info(LogUtilityConstants
                                    .PA_SERV_INTRFC_MNGR_ONSRV_CNCTD_SRVC_INTERFACE_NOTNULL);
                            mIsServiceConnected = true;
                        } else {
                            mLogUtility.info(LogUtilityConstants
                                    .PA_SERVICE_INTERFACE_MANAGER_SERVICE_CONNECTED_NULL);
                        }
                        if (mIsPopupRequest) {
                            PersonalAccountData activeAccount = getActiveAccount();
                            if (activeAccount != null) {
                                setAccountPopupSize(activeAccount.getId(), UiConstants.POPUP_SIZE_OFF);
                            } else {
                                mLogUtility.info(LogUtilityConstants
                                        .PA_SERVICE_INTERFACE_MANAGER_SERVICE_CONNECTED_ACC_DATA_NULL);

                            }
                        } else {
                            mLogUtility.info(LogUtilityConstants
                                    .PA_SERVICE_INTERFACE_MANAGER_SERVICE_CONNECTED_NOT_CONNECTED);
                        }
                        updateValueToProfilePropertyPool(PersonalAccountConstants.Property
                                .PROFILE_SERVICE_CONNECTION, UiConstants.SERVICE_CONNECTION_SUCCESS);
                        mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SERVICE_CONNECTED);
                    } else {
                        retryServiceBind();
                    }
                } catch (IllegalStateException illegalStateException) {
                    mLogUtility.warn(LogUtilityConstants
                            .PA_SERV_INTRFC_MNGR_SERV_CNCTD_ILLEGAL_STATE_EXCPTN, illegalStateException.getMessage());
                    retryServiceBind();
                } catch (RemoteException remoteException) {
                    mLogUtility.warn(LogUtilityConstants
                            .PA_SERV_INTRFC_MNGR_SERV_CNCTD_REMOTE_EXCPTN, remoteException.getMessage());
                    retryServiceBind();
                }
            } else {
                mLogUtility.info(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_SERVICE_CONNECTED_IBINDER_NULL);
            }
        }

        /**
         * @brief Method invokes when service is disconnected.
         * @param name : Component Name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mServiceConnectionLog.logOnServiceDisconnected();
            try {
                mPersonalAccountServiceInterface.setHmiIsConnected(false);
                mPersonalAccountServiceCallback.unRegisterCallback(mPersonalAccountPropertyListener);
                mPersonalAccountServiceCallback
                        .removeExternalInputKeyCallback(mPersonalAccountKeyCallbackListener);
                mIsServiceConnected = false;
                mPersonalAccountServiceInterface = null;
                mPersonalAccountServiceCallback = null;
                tuneKnobUnRegisterService();
            } catch (RemoteException remoteException) {
                mLogUtility.warn(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SERVICE_DISCONNECTED);
            }
            updateValueToProfilePropertyPool(PersonalAccountConstants.Property
                    .PROFILE_SERVICE_CONNECTION, UiConstants.SERVICE_CONNECTION_FAILED);
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_SERVICE_DISCONNECTED);
        }

        /**
         * Method for adding DeathRecipient
         * @param service instance of binder
         */
        private void addDeathRecipient(IBinder service) {
            try {
                service.linkToDeath(new IBinder.DeathRecipient() {
                    @Override
                    public void binderDied() {
                        if (mContext != null) {
                            serviceBindRequest(mContext.getApplicationContext(), mIsPopupRequest);
                        }
                    }
                }, 0);
            } catch (RemoteException e) {
                mLogUtility.warn(LogUtilityConstants
                        .PA_SERVICE_INTERFACE_MANAGER_ADD_DEATH_RECIPIENT_REMOTE_EXCEPTION);
            }
        }

        /**
         * @brief Method to retry service connection.
         */
        private void retryServiceBind() {
            mIsServiceConnected = false;
            mPersonalAccountServiceInterface = null;
            if (mContext != null) {
                mContext.unbindService(mPersonalAccountServiceConnection);
            }
            bindServices(mContext);
        }
    }

    /**
     * @brief Interface implementation of IExternalInputKeyCallback.
     */
    private class PersonalAccountKeyCallbackListener extends IPersonalAccountKeyCallback.Stub {

        /**
         * @brief Tune method to change the selected list item selection.
         */
        @Override
        public void onTuneKnobBrowseEnter() {
            updateValueToProfilePropertyPool(PersonalAccountConstants.Property.TUNE_KNOB_BROWSE_ENTER,
                    UiConstants.TUNE_KNOB_BROWSE_ENTER);
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_BROWSE_ENTER);
        }

        /**
         * @brief Tune method to change the selected list item position down.
         */
        @Override
        public void onTuneKnobScrollRight(int stepSize) {
            updateValueToProfilePropertyPool(PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_RIGHT, stepSize);
            mLogUtility.info(LogUtilityConstants
                    .PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_SCROLL_RIGHT_STEP_SIZE, stepSize);
        }

        /**
         * @brief Tune method to change the selected list item position down.
         */
        @Override
        public void onTuneKnobScrollLeft(int stepSize) {
            updateValueToProfilePropertyPool(PersonalAccountConstants.Property.TUNE_KNOB_SCROLL_LEFT, stepSize);
            mLogUtility.info(LogUtilityConstants
                    .PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_SCROLL_LEFT_STEP_SIZE, stepSize);
        }

        /**
         * @brief This callback is notified when Screen off event occur.
         */
        @Override
        public void onScreenOffEvent() {
            updateValueToProfilePropertyPool(PersonalAccountConstants.Property.SCREEN_OFF,
                    UiConstants.SCREEN_OFF_EVENT);
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_TUNE_KNOB_SCREEN_OFF_EVENT);
        }

        /**
         * @brief This callback is notified when eis state change event occur
         */
        @Override
        public void onEisStateChangeEvent() {
            updateValueToProfilePropertyPool(PersonalAccountConstants.Property.RVC_STATE_CHANGED,
                    UiConstants.CAMERA_EVENT);
        }

        /**
         * @brief This callback is notified when back button is pressed.
         */
        @Override
        public void onBackPress() {
            updateValueToProfilePropertyPool(PersonalAccountConstants.Property.BACK_BUTTON,
                    UiConstants.BACK_PRESS);
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_BACK_KEY_PRESS);
        }

        @Override
        public void onBlackScreen() throws RemoteException {
            updateValueToProfilePropertyPool(PersonalAccountConstants.Property.BLACK_SCREEN,
                    UiConstants.BLACK_SCREEN_VAL);
            mLogUtility.info(LogUtilityConstants.PA_SERVICE_INTERFACE_MANAGER_BLACK_SCREEN);
        }
    }

    /**
     * Interface implementation for IPersonalAccountListener.
     */
    private class PersonalAccountPropertyListener extends IPersonalAccountListener.Stub {

        /**
         * @breif Method to notify profile property change from service.
         * @param profilePropertyName : name of property.
         * @param value : value type.
         * @param accountId : id of account.
         */
        @Override
        public void notifyProfilePropertyChange(int profilePropertyName, int value, int
                accountId) {
            mLogUtility.info(LogUtilityConstants
                    .PA_SERV_INTRFC_MNGR_NOTIFY_PROFILE_PROPTY_NME, profilePropertyName);
            mLogUtility.info(LogUtilityConstants
                    .PA_SERV_INTRFC_MNGR_NOTIFY_PROFILE_PROPTY_CHNG_VALUE, value);
            mLogUtility.info(LogUtilityConstants
                    .PA_SERV_INTRFC_MNGR_NOTIFY_PROFILE_PROPRTY_CHNG_ACCID, accountId);
            if ((profilePropertyName == PersonalAccountConstants.Property.VALET_MODE_STATUS_CHANGES)
                    || (profilePropertyName == PersonalAccountConstants.Property.EVENT_CPA)
                    || (profilePropertyName == PersonalAccountConstants.Property.MAYBE_LATER)) {
                updateValueToProfilePropertyPool(profilePropertyName, value);
            } else {
                updateValueToProfilePropertyPool(profilePropertyName, accountId);
                mLogUtility.info(LogUtilityConstants
                        .PA_SERV_INTRFC_MNGR_NOTIFY_PROFILE_PROPTY_NME, profilePropertyName);
                mLogUtility.info(LogUtilityConstants
                        .PA_SERV_INTRFC_MNGR_NOTIFY_PROFILE_PROPRTY_CHNG_ACCID, accountId);
            }
        }

        /**
         * @breif Method to notify driver distraction state change from service.
         * @param judgmentType : judgment type of driver distraction.
         * @param restrictionState : restriction state of driver distraction.
         */
        @Override
        public void notifyRestrictionStateChange(int judgmentType, int restrictionState) {
            updateValueToProfilePropertyPool(PersonalAccountConstants.Property.DRIVER_DISTRACTION, restrictionState);
            String state = "judgmentType" + judgmentType + "restrictionState" + restrictionState;
            mLogUtility.info(LogUtilityConstants
                            .PA_SERVICE_INTERFACE_MANAGER_RESTRICTION_STATE_CHANGE_JUDGMENT_TYPE,
                    state);
        }
    }
}

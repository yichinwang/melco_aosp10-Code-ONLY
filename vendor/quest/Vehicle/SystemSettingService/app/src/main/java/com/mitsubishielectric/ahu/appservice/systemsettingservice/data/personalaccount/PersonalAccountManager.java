/**
 * @file PersonalAccountManager.java
 * @brief Helps to get the data from PersonalAccount Db and update in to CAN and
 * take the latest data after getting notify from CAN and update same in PersonalAccount Db.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount;

import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_DELETE_ALL;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.VALET_MODE_ACTIVATED;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.VALET_MODE_DEACTIVATED;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.PropertyCmdConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.normalrvc.NormalRvcServiceManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount.constant.PersonalAccountSettingConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingsFormatter;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.DisplayModeSetRequestCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.TelematicsVehicleSettingRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.ThemeSpecialPackageVehicleSettingRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.theme.ThemeManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.vsm.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.thememanager.MeaaTheme;

import java.util.Arrays;
import java.util.HashMap;

/**
 * @brief Helps to get the data from PersonalAccount Db and update in to CAN and
take the latest data after getting notify from CAN and update same in PersonalAccount Db.
 */
public class PersonalAccountManager extends IPersonalAccountListener.Stub
        implements ServiceConnection, IPersonalAccountManager {

    /**
     * Member variable to hold the static instance of PersonalAccountManager.
     */
    private static final PersonalAccountManager PERSONAL_ACCOUNT_MANAGER = new
            PersonalAccountManager();

    /**
     * Constant to hold the message getLanguageIds.
     */
    private static final String GET_LANGUAGE_IDS = "getLanguageIds";

    /**
     *  Member variable to check battery reset received
     */
    private static boolean sBatterResetReceived = false;

    /**
     * Member variable to hold the status whether account changed or not..
     */
    public boolean mIsAccountChanged = false;

    /**
     * Member variable to hold the status whether account changed or not..
     */
    public boolean mIsChangedByClearPersonalData = false;

    /**
     * Member variable to hold the status whether account changed or not..
     */
    public boolean mProfileChangedStatus = false;

    /**
     * Member variable to hold the instance on IPersonalAccountListenerService.
     */
    private IPersonalAccountListenerService mIPersonalAccountListenerService = null;

    /**
     * Member variable to hold the instance on IPersonalAccountVehicleInterface.
     */
    private IPersonalAccountVehicleInterface mIPersonalAccountVehicleInterface = null;

    /**
     * Member variable to hold the instance of PropertyValueConstant.
     */
    private HashMap<Integer, Integer> mMap = new HashMap<>();

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */
    private final VehicleCpuComManager mVehicleCpuComManager = VehicleCpuComManager.getInstance();

    /**
     * Member variable to store instance of IpcInterfaceManager.
     */
    private final IpcInterfaceManager mIpcInterfaceManager = IpcInterfaceManager.getInstance();

    /**
     * Member variable to store instance of SystemSettingManager.
     */
    private SystemSettingManager mSystemSettingManager = SystemSettingManager.getInstance();

    /**
     * Member variable to store instance of PersonalAccountConnectedProfileManager.
     */
    private PersonalAccountConnectedProfileManager mPersonalAccountConnectedProfileManager
        = PersonalAccountConnectedProfileManager.getInstance();

    /**
     * Member variable holds list of mapping data between property name and corresponding sub
     * command value
     */
    private HashMap<Integer, Integer> mSubCmdMap = new PropertyCmdConstant()
            .propertyCmdMapConstant();

    /**
     * Member variable to hold instance of Context
     */
    private Context mContext = null;

    /**
     * Member variable to hold initial language received from personal account;
     */
    private int mInitialLanguageIdFromPersonalAccount;

    /**
     * Member variable to hold status to update language in locale on response received.
     */
    private boolean mUpdateLanguageResponseStatus = false;

    /**
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Handler variable to implement ThemeMode logic during profileSwitch.
     */
    private Handler mThemeModeHandler;

    /**
     * Member to hold runnable reference for ThemeMode Settings.
     */
    private Runnable mThemeModeRunnable;

    /**
     * Integer value to store Current ThemeMode
     */
    private int mCurrentThemeMode = 0;

    /**
     * Instance of Language Ids.
     */
    private int[] mLanguageIds = new int[SystemSettingServiceConstant.DEFAULT_INT_VALUE];

    /**
     * Instance of Additional Language Ids.
     */
    private int[] mAdditionalLanguageIds  = new int[SystemSettingServiceConstant.DEFAULT_INT_VALUE];

    /**
     * Member variable to hold instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     *  Member variable to store account name
     */
    private String mAccountName = "";

    /**
     * Member variable to store Valet Mode Status value.
     */
    private int mValetModeStatus = VsmServiceInterfaceConstants.ValetModeStatus.NOT_ACTIVE;

    /**
     * Member variable to store Languageset value.
     */
    private int mLanguageSet = VsmServiceInterfaceConstants.INITIAL_VALUE;

    /**
     *  Member variable to check initial account is loaded
     */
    private boolean mCheckAccountLoaded = false;

    /**
     * Member variable to hold the status that the notification has been received by reset.
     */
    private boolean mIsChangedByReset = false;

    /**
     * Member variable to hold the status of language set.
     */
    private boolean mIsLanguageSetStatus = false;

    /**
     * Member variable to store Language fetch try count.
     */
    private int mLanguageFetchTrial = SystemSettingServiceConstant.DEFAULT_INT_VALUE;

    /**
     * Member variable to hold the instance of timer
     */
    private Timer mLanguageTimer = new Timer(SystemSettingServiceConstant.FETCH_LANGUAGE_TIME_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            mLanguageTimer.stop();
            final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
            if (mContext != null) {
                ContentResolver contentResolver = mContext.getContentResolver();
                if (contentResolver != null) {
                    Cursor c = contentResolver.query(contentUri, null, null,
                            new String[]{String.valueOf(VsmServiceInterfaceConstants.Kind.LANGUAGE)}, null);
                    if (c != null) {
                        if (c.getCount() < 1) {
                            mLanguageFetchTrial++;
                            Log.d("PA_APP", "mLanguageFetchTrial : " + mLanguageFetchTrial);
                            if (mLanguageFetchTrial <= 2) {
                                mLanguageTimer.start();
                            } else {
                                mIpcInterfaceManager.switchtoDefalutLanguage(getDefaultLanguageIds());
                                updateLanguage();
                            }
                        } else {
                            Log.d("PA_APP", "NOT EXPECTED VALUE");
                        }
                    } else {
                        Log.d("PA_APP", "Cursor is NULL");
                    }
                    if (c != null) {
                        c.close();
                    }
                } else {
                    Log.d("PA_APP", "contentResolver is NULL");
                }
            } else {
                Log.d("PA_APP", "mContext is NULL");
            }
        }
    };

    /**
     * Member variable to store instance of IPersonalAccount Vehicle Listener.
     */
    private IPersonalAccountVehicleListener mPersonalAccountVehicleListener =
            new IPersonalAccountVehicleListener.Stub() {

            /**
             * @brief Method to notify RestoreSettingsToDefault Status.
             * @param restoreStatus : integer status
             */
            @Override
            public void notifyRestoreSettingsToDefaultStatus(int restoreStatus) {

                mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_RESTORE_DEFAULT, restoreStatus);

                if (restoreStatus == PersonalAccountListenerConstants.RESTORE_ACCOUNT_TO_DEFAULT_STATUS_SUCCESS) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PA_RRSD_REST_KIND,
                            mSystemSettingManager.mResetKind);
                    if (mSystemSettingManager.mResetKind
                            == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION) {
                        String popUpTitle = "";
                        String popUpContent = "";

                        popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.RESTORE_SETTING_DEFAULT_SUCCESS_CONTENT);

                        if (ScreenResolution.getInstance(mContext).getScreenSize()
                                == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                            mSystemSettingManager.showPopup(SystemSettingServiceConstant.PopUpId
                                            .RESTORE_SETTING_DEFAULT_SUCCESS,
                                    popUpTitle, popUpContent, SystemSettingServiceConstant.PopupType
                                            .BANNER_TYPE_POPUP_PORTRAT,
                                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2,
                                    SystemSettingServiceConstant.POPUP_TIMEOUT,
                                    SystemSettingServiceConstant.INITIAL_VALUE);
                        } else {
                            mSystemSettingManager.showPopup(SystemSettingServiceConstant.PopUpId
                                            .RESTORE_SETTING_DEFAULT_SUCCESS,
                                    popUpTitle, popUpContent, SystemSettingServiceConstant.PopupType.BASIC_POPUP,
                                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2,
                                    SystemSettingServiceConstant.POPUP_TIMEOUT,
                                    SystemSettingServiceConstant.INITIAL_VALUE);
                        }
                        mSystemSettingManager.mResetKind = SystemSettingServiceConstant.INVALID_INT_VALUE;
                        mSystemSettingManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_3);
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                                SysInterfaceConstant.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ACK
                                        + ", value : " + VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                        mSystemSettingManager.notifyStatus(SysInterfaceConstant.Kind
                                        .RESET_RESTORE_SETTINGS_TO_DEFAULT_ACK,
                                VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                    }

                } else if (restoreStatus == PersonalAccountListenerConstants
                        .RESTORE_ACCOUNT_TO_DEFAULT_STATUS_FAILURE) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                            SysInterfaceConstant.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ERR
                                    + ", value : " + VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_FALSE);
                    mSystemSettingManager.notifyStatus(SysInterfaceConstant.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_ERR,
                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_FALSE);
                    mSystemSettingManager.showTbmErrorPopup();
                } else {
                    TraceLog.log("notifyRestoreSettingsToDefaultStatus restore status unhandled " + restoreStatus);
                }
            }

            /**
             * @brief Method to notify ClearPersonalAccountData Status.
             * @param clearStatus : integer status
             */
            @Override
            public void notifyClearPersonalAccountDataStatus(int clearStatus) {

                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA,
                            clearStatus);


                if (clearStatus == PersonalAccountListenerConstants.CLEAR_PERSONAL_ACCOUNT_DATA_SUCCESS) {
                    TraceLog.log(Log.INFO, "RRSD",
                            "mSystemSettingManager.mResetKind : " + mSystemSettingManager.mResetKind
                                    + "DISPLAY_SET_THEME clear: "
                                    + mMap.get(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME));
                    mMap = PropertyValueConstant.getInstance().propertyValueMapContant();
                    mMap.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME,
                            SystemSettingServiceConstant.INVALID_INT_VALUE);
                    if (mSystemSettingManager.mResetKind
                            == VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION) {
                        String popUpTitle = "";
                        String popUpContent = "";

                        popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.CLEAR_PERSONAL_DATA_SUCCESS_CONTENT);

                        mSystemSettingManager.showPopup(SystemSettingServiceConstant
                                        .PopUpId.CLEAR_PERSONAL_DATA_SUCCESS,
                                popUpTitle, popUpContent, SystemSettingServiceConstant.PopupType.BASIC_POPUP,
                                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2,
                                SystemSettingServiceConstant.POPUP_TIMEOUT, SystemSettingServiceConstant.INITIAL_VALUE);
                        mSystemSettingManager.mResetKind = SystemSettingServiceConstant.INVALID_INT_VALUE;
                        mSystemSettingManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_3);
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                                 SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA_ACK
                                         + ", value : " + VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                        mSystemSettingManager.notifyStatus(SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA_ACK,
                                VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                    }
                    //Store default PhoneRepetition setting value fo MX
                    if (SystemSettingsFormatter.getInstance().getVehicleModel()
                            .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)) {
                        mSystemSettingManager.setDisplayPhoneRepetition(SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                    } else {
                        mSystemSettingManager.setDisplayPhoneRepetition(SystemSettingServiceConstant.INITIAL_VALUE);
                    }
                    // To notify VF when reset personal data
                    mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind
                                    .RESET_SHORTCUTS_CLEAR_PERSONAL_DATA,
                            mSystemSettingManager.mResetKind);
                } else if (clearStatus == PersonalAccountListenerConstants
                        .CLEAR_PERSONAL_ACCOUNT_DATA_FAILURE) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                            SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA_ERR
                                    + ", value : " + VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_FALSE);
                    mSystemSettingManager.notifyStatus(SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA_ERR,
                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_FALSE);
                    mSystemSettingManager.showTbmErrorPopup();
                } else {
                    TraceLog.log("notifyClearPersonalAccountDataStatus clear status unhandled " + clearStatus);
                }
            }

            /**
             * @brief Method to handle Account Name Changed from Personal account.
             * @param newName : Variable to indicate profile name.
             * @throws RemoteException : exception.
             */
            @Override
            public void onAccountNameChanged(String newName) throws RemoteException {
                mAccountName = newName;
            }
    };

    /**
     * @brief Default constructor
     */
    private PersonalAccountManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }


    /**
     * @param context : instance of Context
     * @brief Method to bind PersonalAccountService.
     */
    public void bindPersonalAccountService(Context context) {
        entryLog();
        mContext = context;
        mThemeModeHandler = new Handler(Looper.getMainLooper());
        mThemeModeRunnable = () -> {
            ThemeManager.getInstance().setThemeMode(mCurrentThemeMode);
        };
        Intent profileServiceIntent = new Intent();
        profileServiceIntent.setAction(PersonalAccountListenerConstants.SERVICE_BIND_ACTION);
        profileServiceIntent.setClassName(
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME,
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                        + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);
        profileServiceIntent.putExtra(PersonalAccountListenerConstants.BINDER_TYPE,
                PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE);
        boolean bRet = context.bindService(profileServiceIntent,
                this, Context.BIND_AUTO_CREATE);
        if (bRet) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ONBIND);
            log(SystemSettingServiceConstant.TAG, "Personal Account Service binding successful");

        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ONBIND_FAILED);
            log(SystemSettingServiceConstant.TAG, "Personal Account Service binding failed");


        }
        exitLog();
    }

    /**
     * @return PersonalAccountManager : Instance of PersonalAccountManager.
     * @brief Method to get static instance of PersonalAccountManager.
     */
    public static PersonalAccountManager getInstance() {
        entryLog();
        exitLog();
        return PERSONAL_ACCOUNT_MANAGER;
    }


    /**
     * @brief Method to return the language list ids received from Personal Account.
     * @return array of language id's
     */
    public int[] getLanguageIds() {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYS_PERSONAL_GET_LANGUAGE_ID_ARRAY, Arrays.toString(mLanguageIds));
        if (mLanguageIds.length == SystemSettingServiceConstant.DEFAULT_INT_VALUE
                && mIPersonalAccountVehicleInterface != null) {
            try {
                mIPersonalAccountListenerService.registerCallBackForVehicleModule(mPersonalAccountVehicleListener);

                mLanguageIds = mIPersonalAccountVehicleInterface.getTextLanguagetSet();
                log(SystemSettingServiceConstant.TAG, "Text languages list" + Arrays.toString(mLanguageIds));

                mAdditionalLanguageIds = mIPersonalAccountVehicleInterface.getAdditionalLanguagetSet();

                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ADDITIONAL_LANGUAGE_LIST,
                        Arrays.toString(mAdditionalLanguageIds));

                mInitialLanguageIdFromPersonalAccount = mIPersonalAccountVehicleInterface.getDefaultTextLanguage();
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYSTEM_SETTING_SERVICE_DEFAULT_LANGUAGE, mInitialLanguageIdFromPersonalAccount);

            } catch (RemoteException exception) {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYS_PERSONAL_GET_LANGUAGE_ID_EXCEPTION);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .SYS_PERSONAL_GET_LANGUAGE_ID_PA_INTERFACE_NULL, "IPersonalAccountVehicleInterface "
                    + mIPersonalAccountVehicleInterface);
        }
        exitLog();
        return mLanguageIds.clone();
    }

    /**
     * @brief Method to return default language.
     * @return default language id.
     */
    public int getDefaultLanguageIds() {
        entryLog();

        try {
            mInitialLanguageIdFromPersonalAccount = mIPersonalAccountVehicleInterface.getDefaultTextLanguage();

        } catch (RemoteException exception) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .SYS_PERSONAL_GET_LANGUAGE_ID_EXCEPTION, exception.getMessage());
        }
        exitLog();
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_SERVICE_INITIAL_LANGUAGE, mInitialLanguageIdFromPersonalAccount);
        return mInitialLanguageIdFromPersonalAccount;
    }

    /**
     * @brief Method to return the additional language list ids received from Personal Account.
     * @return array of additional language id's
     */
    public int[] getmAdditionalLanguageIds() {
        entryLog();
        exitLog();
        return mAdditionalLanguageIds.clone();
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        mIPersonalAccountListenerService = IPersonalAccountListenerService.Stub
                .asInterface(service);
        try {
            if (mContext != null) {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "register cloud called from personal account manager called");
                mPersonalAccountConnectedProfileManager.registerCloudProfileDataCallback(mContext);
            }
            mIPersonalAccountVehicleInterface
                    = mIPersonalAccountListenerService.registerVehicleInterface();
            mIPersonalAccountListenerService.registerCallBack(this);
            mIPersonalAccountListenerService.registerCallBackForVehicleModule(mPersonalAccountVehicleListener);
            getLanguageIds();
            mUpdateLanguageResponseStatus = true;
            mVehicleCpuComManager.sendCommand(new TelematicsVehicleSettingRequest());
            mAccountName = mIPersonalAccountVehicleInterface.getAccountName();
            mValetModeStatus = mIPersonalAccountVehicleInterface.getValetModeStatus();
            mLanguageSet = mIPersonalAccountVehicleInterface.getCurrentLanguageSet();
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_PERSONAL_ACCOUNT_VALET_MODE_STATUS, mValetModeStatus);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_PERSONAL_ACCOUNT_LANGUAGE_SET_STATUS, mLanguageSet);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_PERSONAL_ACCOUNT_ONSERVICE_CONNECTED_CALLED);
            updateCanOnAccountChange(true);
            mIsAccountChanged = false;
            defaultLanguageSwitchHandling();
            if (mIsLanguageSetStatus) {
                mSystemSettingManager.changeLocalFromPa();
                mIsLanguageSetStatus = false;
            }
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_PERSONAL_ACCOUNT_CONNECTED);
        } catch (RemoteException exception) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .SYS_PERSONAL_CONNECETED_ACCOUNT_LISTENER_EXCEPTION, exception.getMessage());
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        mPersonalAccountConnectedProfileManager.unregisterCloudProfileDataCallback();
        mIPersonalAccountListenerService = null;
        if (mContext != null) {
            bindPersonalAccountService(mContext);
        }
    }

    @Override
    public void notifyPersonalAccountChange(int updateStatus) {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_PROFILE_CHANGE_NOTIFY, updateStatus);

        if (updateStatus == ACCOUNT_CHANGED_VIA_DELETE_ALL) {
            mIsChangedByClearPersonalData = true;
        }

        if (updateStatus == ACCOUNT_DATA_LOADED || updateStatus == ACCOUNT_LOADED) {
            if (updateStatus == ACCOUNT_DATA_LOADED) {
                mIsAccountChanged = true;
            }
            updateCanOnAccountChange(false);
        } else if (updateStatus == VALET_MODE_ACTIVATED) {
            mValetModeStatus = VsmServiceInterfaceConstants.ValetModeStatus.ACTIVE;
            mSystemSettingManager.notifyStatus(VsmServiceInterfaceConstants.Kind.VALET_MODE, mValetModeStatus);
        } else if (updateStatus == VALET_MODE_DEACTIVATED) {
            mValetModeStatus = VsmServiceInterfaceConstants.ValetModeStatus.NOT_ACTIVE;
            mSystemSettingManager.notifyStatus(VsmServiceInterfaceConstants.Kind.VALET_MODE, mValetModeStatus);
        } else if (updateStatus == ACCOUNT_CHANGED_VIA_RESET) {
            mIsChangedByReset = true;
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .SYS_PA_PROFILE_CHANGE_NOTIFY_UPDATE_NOT_HANDLED, updateStatus);
        }
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_PROFILE_VALET_MODE_NOTIFY, mValetModeStatus);
        try {
            mAccountName = mIPersonalAccountVehicleInterface.getAccountName();
        } catch (RemoteException exception) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .SYS_PERSONAL_CONNECETED_ACCOUNT_LISTENER_EXCEPTION, exception.getMessage());
        }
        exitLog();
    }

    /**
     * @brief Update setting value in CAN when there is a account switched.
     * @param mIsFromInitialAccountLoaded : Is the method called after reboot
     */
    public void updateCanOnAccountChange(boolean mIsFromInitialAccountLoaded) {
        entryLog();
        if (!mIsChangedByReset) {
            mSystemSettingManager = SystemSettingManager.getInstance();

            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PA_CLEAR_PERSONAL_DATA_STATUS,
                    "updateCanOnAccountChange() mIsChangedByClearPersonalData: "
                            + mIsChangedByClearPersonalData);
            if (mIsChangedByClearPersonalData && mIsAccountChanged) {
                setProfileChangedStatus(false);
                mIsChangedByClearPersonalData = false;
            } else {
                setProfileChangedStatus(true);
            }

            final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
            mMap = PropertyValueConstant.getInstance().propertyValueMapContant();
            int kind;
            mMap.put(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS, mSystemSettingManager
                    .getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS));
            mMap.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT, mSystemSettingManager
                    .getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT));
            for (HashMap.Entry<Integer, Integer> settingEntry : mMap.entrySet()) {
                kind = settingEntry.getKey();

                if (kind == SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS) {
                    int value = NormalRvcServiceManager.getInstance().getTrailerSvcConnectionStatus();
                    mSystemSettingManager.notifyStatus(
                            SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS, value);
                } else if (kind == SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS) {
                    int value = NormalRvcServiceManager.getInstance().getTrailerSvcSettingsProgramStatus();
                    mSystemSettingManager.notifyStatus(
                            SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS, value);
                }

                Cursor c = mContext.getContentResolver().query(contentUri, null, null,
                        new String[]{settingEntry.getKey().toString()}, null);
                if (c != null) {
                    if (c.getCount() < 1) {
                        if (kind == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                            mLoggerInstance.info(SystemSettingServiceLogId
                                            .SYSTEM_SETTING_SERVICE_INITIAL_LANGUAGE_FROM_PA,
                                    mInitialLanguageIdFromPersonalAccount);
                            mLoggerInstance.info(SystemSettingServiceLogId
                                            .SYSTEM_SETTING_SERVICE_INITIAL_LANGUAGE_FROM_PA_AFTER_CONVERT,
                                    mUtil.getVehicleServicePropertyConstantForLanguage(
                                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                            (byte) mInitialLanguageIdFromPersonalAccount));

                            if (mUtil.isPNetArchitecture()) {
                                mMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                        mUtil.getVehicleServicePropertyConstantForLanguageFromProfile(
                                        VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                        (byte) mInitialLanguageIdFromPersonalAccount));
                            } else {
                                mMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                        mUtil.getVehicleServicePropertyConstantForLanguage(
                                        VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                        (byte) mInitialLanguageIdFromPersonalAccount));
                            }
                        }

                        setDataToPersonalAccountDb(kind, mMap.get(kind));
                        if (kind == VsmServiceInterfaceConstants.Kind.THEME_MODE) {
                            mSystemSettingManager.setStatus(
                                    VsmServiceInterfaceConstants.Kind.THEME_MODE, mMap.get(kind));
                        } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
                            setTheme(mMap.get(kind), false);
                        } else if (kind == VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS) {
                            Settings.Global.putInt(mContext.getContentResolver(), Settings.Global.AUTO_TIME,
                                    mMap.get(kind));
                        }

                        if (mSubCmdMap.containsKey(kind)) {
                            switch (mSubCmdMap.get(kind)) {
                                case VCpuCommands.SUBCMD_DISPLAY_MODE_SET_REQUEST:
                                    if (kind == SysInterfaceConstant.Kind.DISPLAY_MODE) {
                                        mVehicleCpuComManager.sendCommand(new DisplayModeSetRequestCommand(
                                                mMap.get(kind)));
                                        if (mUtil.isDT25()) {
                                            setDataToPersonalAccountDb(SysInterfaceConstant.Kind
                                                            .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
                                                    mMap.get(SysInterfaceConstant.Kind
                                                            .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON));
                                            setDataToPersonalAccountDb(SysInterfaceConstant.Kind
                                                            .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                                                    mMap.get(SysInterfaceConstant.Kind
                                                            .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF));
                                        }
                                    }
                                    break;
                                case VCpuCommands.SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST:
                                    mSystemSettingManager.sendManualDisplayModeData(kind, mMap.get(kind));
                                    break;
                                default:
                                    mLoggerInstance.info(SystemSettingServiceLogId
                                            .SYS_UNHANDLE_SUB_CMD_FIRST_PROFILE, mSubCmdMap.get(kind));

                                    break;
                            }
                        } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION) {
                            if (mUtil.isDT25()) {
                                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                        "DISPLAY_PHONE_REPETITION value " + mMap.get(kind));
                            } else {
                                mSystemSettingManager.getPropertyValueMap().put(kind, mMap.get(kind));
                                mSystemSettingManager.notifyStatus(kind, mMap.get(kind));
                                mSystemSettingManager.notifyStatus(VsmServiceInterfaceConstants.Kind
                                        .PHONE_POP_UPS_DISPLAY_IN_CLUSTER, mMap.get(kind));
                                if (SystemSettingsFormatter.getInstance().getVehicleModel()
                                        .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)) {
                                    mSystemSettingManager.setDisplayPhoneRepetition(
                                            SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                                } else {
                                    mSystemSettingManager.setDisplayPhoneRepetition(
                                            SystemSettingServiceConstant.INITIAL_VALUE);
                                }
                            }
                        } else if (kind == VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION) {
                            mSystemSettingManager.getPropertyValueMap().put(kind, mMap.get(kind));
                            mSystemSettingManager.notifyStatus(SysInterfaceConstant
                                    .Kind.DISPLAY_NAV_TURN_BY_TURN, mMap.get(kind));
                        } else if (kind == VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND) {
                            mSystemSettingManager.getPropertyValueMap().put(kind, mMap.get(kind));
                            mSystemSettingManager.notifyStatus(
                                    VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND, mMap.get(kind));
                        } else if (mSystemSettingManager.isMainStatusNotificationKind(kind)) {
                            mSystemSettingManager.sendInteractionStatusRequest(kind, mMap.get(kind));
                        } else if (kind == VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24
                                && mUtil.isPNetArchitecture()) {
                            mSystemSettingManager.setStatus(
                                    VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, mMap.get(kind));
                        } else if (kind == SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS) {
                            int value = NormalRvcServiceManager.getInstance().getTrailerSvcConnectionStatus();
                            mSystemSettingManager.notifyStatus(
                                    SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS, value);
                        } else if (kind == SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS) {
                            int value = NormalRvcServiceManager.getInstance().getTrailerSvcSettingsProgramStatus();
                            mSystemSettingManager.notifyStatus(
                                    SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS, value);
                        } else {

                            if (kind != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3
                                    && kind != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                                    && kind != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1
                                    && kind != VsmServiceInterfaceConstants.Kind.PROXIMITY_WU
                                    && kind != VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF) {
                                mSystemSettingManager.getPropertyValueMap().put(kind, mMap.get(kind));
                            } else {
                                if (kind == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3
                                    || kind == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                                    || kind == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1
                                    || kind == VsmServiceInterfaceConstants.Kind.PROXIMITY_WU
                                    || kind == VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF) {
                                    mMap.put(kind, mSystemSettingManager.getPropertyValueMap().get(kind));
                                } else {
                                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "kind " + kind);
                                }
                                mSystemSettingManager.getPropertyValueMap().put(kind, mMap.get(kind));
                            }
                            if (mUtil.isPNetArchitecture() && kind
                                    == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION) {
                                mSystemSettingManager.notifyStatus(kind, mMap.get(kind));
                                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_PROFILE_CHANGE_NEW_NOTIFY,
                                        new Integer[]{kind, mMap.get(kind)});
                            } else if (kind != VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER
                                    && kind != VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS
                                    && kind != VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION
                                    && kind != VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION
                                    && kind != VsmServiceInterfaceConstants.Kind.NOTIFY_TIME_SETTING_COMPLETION
                                    && kind != VsmServiceInterfaceConstants.Kind.PROXIMITY_WU
                                    && kind != VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF
                                    && kind != VsmServiceInterfaceConstants.Kind
                                    .PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES
                                    && kind != VsmServiceInterfaceConstants.Kind
                                    .PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES) {
                                if (kind == VsmServiceInterfaceConstants.Kind
                                        .FUEL_SAVER_DISPLAY_IN_CLUSTER && mUtil.isDT25()) {
                                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                            "Not calling notify");
                                } else {
                                    mSystemSettingManager.notifyStatus(kind, mMap.get(kind));
                                }
                                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_PROFILE_CHANGE_NEW_NOTIFY,
                                        new Integer[]{kind, mMap.get(kind)});
                            } else {
                                TraceLog.log("", "updateCanOnAccountChange kind " + kind);
                            }
                        }
                    } else if (c.moveToFirst()) {
                        do {
                            int value;
                            boolean isValueValid = false;

                            try {
                                value = Integer.parseInt(c.getString(c.getColumnIndex(
                                        PersonalAccountListenerConstants.COLUMN_DATA_VALUE)));
                                switch (kind) {
                                    case VsmServiceInterfaceConstants.Kind.THEME_MODE:
                                        mCurrentThemeMode = value;
                                        setThemeMode();
                                        break;
                                    case VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME:
                                        if (value == SystemSettingServiceConstant.INVALID_INT_VALUE
                                                || SystemSettingServiceConstant.INVALID_INT_VALUE
                                                == mMap.get(kind)) {
                                            mMap.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME,
                                                    SystemSettingServiceConstant.INITIAL_VALUE);
                                            isValueValid = false;
                                            TraceLog.log(Log.INFO, "THEME_PROXI_636 : ", "value : "
                                                    + value + ", Kind : " + kind
                                                    + ", isvalid : " + isValueValid);
                                        } else {
                                            isValueValid = true;
                                            TraceLog.log(Log.INFO, "THEME_PROXI_640 : ", "value : "
                                                    + value + ", Kind : " + kind
                                                    + ", isvalid : " + isValueValid);
                                        }
                                        setTheme(value, isValueValid);
                                        break;
                                    case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
                                        isValueValid = true;
                                        break;
                                    default:
                                        TraceLog.log(Log.INFO, "Kind", "default case" + kind + "value : " + value);
                                        break;
                                }

                            } catch (NullPointerException e) {
                                mLoggerInstance.info(SystemSettingServiceLogId.SYS_PA_TIME_FORMAT_EXCEPTION);
                                value = SystemSettingServiceConstant.INITIAL_VALUE;
                            }
                            if (kind == VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT) {
                                TraceLog.log("", "Kind is Auto on comfort " + kind);
                                continue;
                            }

                            if (mSubCmdMap.containsKey(kind)) {
                                switch (mSubCmdMap.get(kind)) {
                                    case VCpuCommands.SUBCMD_DISPLAY_MODE_SET_REQUEST:
                                        if (kind == SysInterfaceConstant.Kind.DISPLAY_MODE) {
                                            mVehicleCpuComManager.sendCommand(new
                                                    DisplayModeSetRequestCommand(value));
                                        }
                                        break;
                                    case VCpuCommands.SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST:
                                        mSystemSettingManager.sendManualDisplayModeData(kind, value);
                                        break;
                                    default:
                                        mLoggerInstance.info(SystemSettingServiceLogId
                                                .SYS_UNHANDLE_SUB_CMD_ALREADY_PROFILE, mSubCmdMap.get(kind));

                                        break;
                                }
                            } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION) {
                                if (mUtil.isDT25()) {
                                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                            "DISPLAY_PHONE_REPETITION value " + value);
                                } else {
                                    mSystemSettingManager.notifyStatus(kind, value);
                                    mSystemSettingManager.notifyStatus(VsmServiceInterfaceConstants
                                            .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER, value);
                                    mSystemSettingManager.getPropertyValueMap().put(kind, value);
                                    mSystemSettingManager.setDisplayPhoneRepetition(value);
                                }
                            } else if (kind == VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION) {
                                mSystemSettingManager.notifyStatus(
                                        SysInterfaceConstant.Kind.DISPLAY_NAV_TURN_BY_TURN, value);
                                mSystemSettingManager.getPropertyValueMap().put(kind, value);
                            } else if (mSystemSettingManager.isMainStatusNotificationKind(kind)) {
                                mSystemSettingManager.sendInteractionStatusRequest(kind, value);
                            }  else if (kind == VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND) {
                                mSystemSettingManager.getPropertyValueMap().put(kind, value);
                                mSystemSettingManager.notifyStatus(
                                        VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND, value);
                            } else if (kind == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY) {
                                mLoggerInstance.info(SystemSettingServiceLogId
                                        .SYS_PA_RADIO_OFF_DELAY_REBOOT_VALUE, value);
                                mSystemSettingManager.setStatus(
                                        VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY, value);
                            } else if (kind == VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24
                                    && mUtil.isPNetArchitecture() && !mIsFromInitialAccountLoaded) {
                                if (isValueValid) {
                                    mSystemSettingManager.setStatus(
                                            VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, value);
                                    mLoggerInstance.info(SystemSettingServiceLogId
                                            .SYS_PA_SETSTATUS_VALUE, value);

                                } else {
                                    mSystemSettingManager.setStatus(
                                            VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                                            mSystemSettingManager.getPropertyValueMap().get(kind));
                                    mLoggerInstance.info(SystemSettingServiceLogId
                                            .SYS_PA_SETSTATUS_VALUE_ELSE_CASE,
                                            mSystemSettingManager.getPropertyValueMap().get(kind));
                                }
                            } else if (kind == SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS) {
                                value = NormalRvcServiceManager.getInstance().getTrailerSvcConnectionStatus();
                                mSystemSettingManager.notifyStatus(
                                        SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS, value);
                            } else if (kind == SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS) {
                                value = NormalRvcServiceManager.getInstance().getTrailerSvcSettingsProgramStatus();
                                mSystemSettingManager.notifyStatus(
                                        SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS, value);
                            } else if (kind == VsmServiceInterfaceConstants.Kind
                                    .FUEL_SAVER_DISPLAY_IN_CLUSTER && mIsAccountChanged && !mUtil.isDT25()) {
                                if (FeatureSetServiceManager.getInstance()
                                        .isVsmFeatureAvailable(
                                                VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)) {
                                    mSystemSettingManager.setStatus(
                                            VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER, value);
                                }
                            } else if (kind == VsmServiceInterfaceConstants.Kind.LANGUAGE
                                    && mUtil.isPNetArchitecture()) {
                                mLoggerInstance.info(SystemSettingServiceLogId
                                        .SYSTEM_SETTING_SERVICE_PROXI_COUNTRY_CODE_UPDATE_CAN_ON_ACCOUNT_CHANGE, value);
                                mSystemSettingManager.setStatus(
                                        VsmServiceInterfaceConstants.Kind.LANGUAGE, value);
                            } else if (kind == VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE) {
                                mLoggerInstance.info(SystemSettingServiceLogId
                                                .SYSTEM_SETTING_SERVICE_PROXI_COUNTRY_CODE,
                                        mSystemSettingManager.getStatus(
                                                VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE));
                                if (value != mSystemSettingManager
                                        .getStatus(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE)) {
                                    if (new Util().isPNetArchitecture()) {
                                        mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                                new Util().getVehicleLanguageConstantValue(
                                                        VsmServiceInterfaceConstants.Kind.LANGUAGE, ((byte) (new Util()
                                                                .getDefaultLanguageToPnet(getDefaultLanguageIds())))));
                                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                                "PROXI_COUNTRY_CODE_Value"
                                                        + new Util().getVehicleLanguageConstantValue(
                                                                VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                                        ((byte) (new Util()
                                                                .getDefaultLanguageToPnet(getDefaultLanguageIds())))));
                                    } else {
                                        mIpcInterfaceManager.switchtoDefalutLanguage(getDefaultLanguageIds());
                                    }
                                }
                            } else {
                                if (!isProfileSupportedKind(kind)) {
                                    if (kind != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3
                                            && kind != VsmServiceInterfaceConstants.Kind
                                            .DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                                            && kind != VsmServiceInterfaceConstants.Kind
                                            .DRIVER_DISTRACTION_JUDGEMENT_TYPE_1
                                            && kind != VsmServiceInterfaceConstants.Kind
                                            .PROXIMITY_WU
                                            && kind != VsmServiceInterfaceConstants.Kind
                                            .SHOW_TIME_AND_DATE_DURING_SCREEN_OFF) {
                                        mSystemSettingManager.getPropertyValueMap().put(kind, value);
                                    }
                                    if (mUtil.isPNetArchitecture() && kind
                                            == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION) {
                                        mSystemSettingManager.setStatus(
                                                VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, value);
                                        mSystemSettingManager.notifyStatus(kind, value);
                                        mLoggerInstance.info(SystemSettingServiceLogId
                                                        .SYS_MNG_PROFILE_CHANGE_EXISTING_NOTIFY,
                                                new Integer[]{kind, value});
                                    } else if (kind != VsmServiceInterfaceConstants
                                            .Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER
                                            && kind != VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS
                                            && kind != VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION
                                            && kind != VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION
                                            && kind != VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT
                                            && kind != VsmServiceInterfaceConstants.Kind.PROXIMITY_WU
                                            && kind != VsmServiceInterfaceConstants
                                            .Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF
                                            && kind != VsmServiceInterfaceConstants
                                            .Kind.NOTIFY_TIME_SETTING_COMPLETION
                                            && kind != VsmServiceInterfaceConstants.Kind
                                            .DRIVER_DISTRACTION_JUDGEMENT_TYPE_3
                                            && kind != VsmServiceInterfaceConstants.Kind
                                            .DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                                            && kind != VsmServiceInterfaceConstants.Kind
                                            .DRIVER_DISTRACTION_JUDGEMENT_TYPE_1) {
                                        if (kind == VsmServiceInterfaceConstants.Kind
                                                .FUEL_SAVER_DISPLAY_IN_CLUSTER && mUtil.isDT25()) {
                                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                                    "Not calling notify");
                                        } else {
                                            mSystemSettingManager.notifyStatus(kind, value);
                                        }
                                    } else {
                                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_PA_KIND_VALUE, kind);
                                    }
                                }
                            }
                        } while (c.moveToNext());
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_PROFILE_NOT_EXPECTED_VALUE, kind);
                    }
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_PROFILE_CURSOR_NULL, kind);
                }

                if (c != null) {
                    c.close();
                }
            }

            if (mIsFromInitialAccountLoaded) {
                mCheckAccountLoaded = true;
            }
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_PERSONAL_ACCOUNT_TIMERESET_INITIALTIME_STATUS,
                    mSystemSettingManager.getInitialDateAndTimeSetStatus());
            if (!mSystemSettingManager.getInitialDateAndTimeSetStatus()) {
                mSystemSettingManager.rtcDiffTimeCalculation();
            }

            checkTouchScreenBeepStatus(mSystemSettingManager.getPropertyValueMap().get(
                    VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP));


            mLoggerInstance.warn(SystemSettingServiceLogId.SYS_PERSONAL_ACCOUNT_LOADED);
            mSystemSettingManager.handleGpsEnabled(false);
            mIsAccountChanged = false;
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_PA_DB_CHANGE_BY_RESET);
            mIsChangedByReset = false;
            HashMap<Integer, Integer> defaultValue = PropertyValueConstant.getInstance().propertyValueMapContant();
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_MODE,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.DISPLAY_MODE));
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON));
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF));
            mSystemSettingManager.getPropertyValueMap().put(
                    VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP));
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR));
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND));
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT));
            checkTouchScreenBeepStatus(mSystemSettingManager.getPropertyValueMap().get(
                    VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP));
            if (! mSystemSettingManager.checkGpsEnabled()) {
                mSystemSettingManager.setDefaultDateTime();
                mSystemSettingManager.sendTelematicTimeDate();
                mSystemSettingManager.setVehicleTimeSet(true);
                mSystemSettingManager.setRtcDiffTimeCalculated(true);
                mSystemSettingManager.mRtcSaveTimeFlag = true;
                mSystemSettingManager.sendOutsideRtcRequest();
                mSystemSettingManager.saveCurrentTime();
                mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS,
                        defaultValue.get(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS));
            }
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY));
            TraceLog.log(SystemSettingServiceConstant.TAG, "ThemeSpecial default DISPLAY_SET_THEME=: "
                    + defaultValue.get(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME));
            if (!mUtil.isPNetArchitecture()) {
                mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME,
                        defaultValue.get(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME));
            } else {
                setTheme(defaultValue.get(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME), false);
            }
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                    getDefaultLanguageIds());
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS));
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.THEME_MODE,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.THEME_MODE));
            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                    defaultValue.get(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION));
        }
        mIsAccountChanged = false;
        exitLog();
    }

    /**
     * @brief set theme based on kind
     * @param value map kind value
     */
    private void setTheme(int value, boolean isValid) {
        String vehicleModelString = SystemSettingsFormatter.getInstance().getVehicleModel();
        int brand = mSystemSettingManager.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2);
        if (value == SystemSettingServiceConstant.INVALID_INT_VALUE) {
            value = SystemSettingServiceConstant.INITIAL_VALUE;
            TraceLog.log(Log.INFO, "THEME_PROXI_823 : ", "value : "
                    + value + ", isvalid : " + isValid + ", PA Name : " + getAccountName());
        }
        if (ThemeManager.getInstance().getAllThemesForVehicleModel(
                SystemSettingsFormatter.getInstance().getVehicleModel(),
                mSystemSettingManager.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2))
                .size() > SystemSettingServiceConstant.MIN_NO_THEMES_COUNT) {
            ThemeManager.getInstance().enableTheme(value,
                    SystemSettingsFormatter.getInstance().getVehicleModel(),
                    mSystemSettingManager
                            .getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2),
                    mSystemSettingManager
                            .getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.PROXI_SPECIAL_PACKAGES), isValid);

        }

        if (ThemeManager.getInstance().getAllThemesForVehicleModel(
                SystemSettingsFormatter.getInstance().getVehicleModel(),
                mSystemSettingManager.getPropertyValueMap().get(
                        VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2))
                .size() > SysInterfaceConstant.INITIAL_VALUE) {
            MeaaTheme meaaTheme = ThemeManager.getInstance()
                    .getAllThemesForVehicleModel(vehicleModelString, brand).get(value);
            if (meaaTheme != null) {
                mVehicleCpuComManager.sendCommand(new ThemeSpecialPackageVehicleSettingRequest(meaaTheme));
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PA_SET_THEME, meaaTheme.getName());

            }
        }
    }

    /**
     * @brief set theme mode
     */
    private void setThemeMode() {
        ThemeManager.getInstance().setThemeMode(mCurrentThemeMode);
    }

    /**
     * @brief Method to check whether the Kind is supported for profile data
     * @param kind : Setting Id.
     * @return boolean Control feature or not
     */
    private boolean isProfileSupportedKind(int kind) {
        boolean mBoolReturnvalue = false;

        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.GEOLOCATION:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME:
            {
                mBoolReturnvalue = true;
            }
                break;
            default:
            {
                mBoolReturnvalue = false;
            }
        }
        return mBoolReturnvalue;
    }

    /**
     * @brief Update Unit Default to Db.
     */
    public void updateUnitDefaultToDb() {
        entryLog();
        final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
        int kind = VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS;

        if (mContext != null) {
            ContentResolver contentResolver = mContext.getContentResolver();
            if (contentResolver != null) {
                Cursor c = contentResolver.query(contentUri, null, null,
                        new String[]{String.valueOf(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS)}, null);
                if (c != null) {
                    if (c.getCount() < 1) {
                        //do nothing
                    } else if (c.moveToFirst()) {
                        do {
                            int value = Integer.parseInt(c.getString(c.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE)));

                            if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS && value
                                    == SystemSettingServiceConstant.INITIAL_VALUE) {
                                VsmServiceInterfaceManager.getInstance().setStatus(VsmServiceInterfaceConstants.Kind
                                        .DISPLAY_UNITS, mSystemSettingManager.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS));
                            }

                        } while (c.moveToNext());
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PA_NOT_EXPECTED_VALUE);
                    }
                }

                if (c != null) {
                    c.close();
                }
            }
        }
        exitLog();
    }

    /**
     * @brief Update Language Default to Db.
     */
    public boolean updateLanguageDefaultvalueToDb() {
        entryLog();
        boolean returnvalue = false;
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYS_PA_UPDATE_DEFAULT_LANGUAGE, getDefaultLanguageIds());

        final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
        if (mContext != null) {
            ContentResolver contentResolver = mContext.getContentResolver();
            if (contentResolver != null) {
                Cursor c = contentResolver.query(contentUri, null, null,
                        new String[]{String.valueOf(VsmServiceInterfaceConstants.Kind.LANGUAGE)}, null);
                if (c != null) {
                    if (c.getCount() < 1) {
                        returnvalue = true;
                        if (new Util().isPNetArchitecture()) {

                            mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                    new Util().getVehicleLanguageConstantValue(
                                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                            ((byte) (new Util().getDefaultLanguageToPnet(getDefaultLanguageIds())))));
                            TraceLog.log("Lang_Utils",
                                    "PA_updateLanguageDefaultvalueToDb getVehicleLanguageConstantValueFromProfile");

                        } else {
                            mLanguageFetchTrial++;
                            Log.d("PA_APP", "mLanguageFetchTrial 1 : " + mLanguageFetchTrial);
                            mLanguageTimer.start();
                        }
                    } else {
                        Log.d("PA_APP", "NOT EXPECTED VALUE");
                    }
                } else {
                    Log.d("PA_APP", "Cursor is null");
                }
                if (c != null) {
                    c.close();
                }
            } else {
                Log.d("PA_APP", "contentResolver is NULL");
            }
        } else {
            Log.d("PA_APP", "mContext is NULL");
        }
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_SERVICE_UPDATE_LANGUAGE_DEFAULT_VALUE_TO_DB, getDefaultLanguageIds());
        exitLog();
        return returnvalue;
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief When setting value change, it will update to personal account database after
    getting notify from CAN
     */
    public void setDataToPersonalAccountDb(int settingId, int settingValue) {
        entryLog();

        if (settingId == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PA_SDTPA_SETTING_ID, settingId);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PA_SDTPA_SETTING_VALUE, settingValue);
        }
        if (settingId < 300 || settingId == VsmServiceInterfaceConstants.Kind.THEME_MODE
                || settingId == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
            insertDataIntoDb(settingId, settingValue);
        }
        exitLog();
    }

    /**
     * @brief Method to get status of the account is loaded.
     * @return boolean : Status of the account is loaded.
     */
    @Override
    public boolean checkAccountIsLoaded() {
        entryLog();
        exitLog();
        mLoggerInstance.info(SystemSettingServiceLogId.PA_ACCOUNT_LOADED, mCheckAccountLoaded);
        return mCheckAccountLoaded;
    }

    /**
     * @brief Method to set Valet Modes Status value based on PA
     * @return int : Valet Mode value
     */
    @Override
    public int getValetModeStatus() {
        return mValetModeStatus;
    }

    /**
     * @brief Method to   getCurrentLanguageSet Status value based on PA
     * @return int : Language set value
     */
    public int getCurrentLanguageSet() {
        TraceLog.log(Log.WARN, SystemSettingServiceConstant.TAG, "getCurrentLanguageSet" + mLanguageSet);
        if (mLanguageSet == SystemSettingServiceConstant.INVALID_INT_VALUE) {
            try {
                mLanguageSet = mIPersonalAccountVehicleInterface.getCurrentLanguageSet();
            } catch (RemoteException exception) {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "RemoteException");
            }
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Valid language " + mLanguageSet);
        }
        return mLanguageSet;
    }

    /**
     * @param settingId    : Property Id
     * @param settingValue : Property Value
     * @brief Method to store data in DB.
     */
    public void insertDataIntoDb(int settingId, int settingValue) {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "insertDataIntoDb settingId : "
                + settingId + " settingValue : " + settingValue);
        boolean canUpdate = true;
        if (settingId == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
            mLanguageFetchTrial = 0;
            if (mLanguageTimer.isRunning()) {
                mLanguageTimer.stop();
            }
            if (updateLanguageDefaultvalueToDb()) {
                TraceLog.log(SystemSettingServiceConstant.TAG,
                        "PA_insertDataIntoDb getDefaultLanguageIds(): " + (byte) getDefaultLanguageIds());

                if (mUtil.isPNetArchitecture()) {
                    settingValue = mUtil.getVehicleServicePropertyConstantForLanguageFromProfile(
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            (byte) getDefaultLanguageIds());
                } else {
                    Log.d("PA_APP", "No need of update in DB");
                    canUpdate = false;
                }
                TraceLog.log(SystemSettingServiceConstant.TAG,
                        "insertDataIntoDb afterMapping settingValue: " + settingValue);
            }
            if (mIPersonalAccountVehicleInterface != null) {
                try {
                    mIPersonalAccountListenerService
                            .registerCallBackForVehicleModule(mPersonalAccountVehicleListener);
                    mIPersonalAccountVehicleInterface.onLanguageChangedFromVehicle(settingValue);
                } catch (RemoteException remoteException) {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .SYS_PERSONAL_GET_LANGUAGE_ID_EXCEPTION, remoteException.getMessage());
                }
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYS_PERSONAL_GET_LANGUAGE_ID_PA_INTERFACE_NULL, "IPersonalAccountVehicleInterface "
                        + mIPersonalAccountVehicleInterface);
            }
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_PA_PROXI_COUNTRY_CODE_SETTING_ID, settingId);
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_PA_PROXI_COUNTRY_CODE_SETTING_VALUE, settingValue);
        }

        if (settingId == VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24) {
            TraceLog.log(Log.INFO, "TIME_FORMAT", "insertDataIntoDb settingValue : "
                    + settingValue);
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_PA_TIME_FORMAT_SETTING_VALUE, settingValue);
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_PA_TIME_FORMAT_SETTING_ACCOUNT_NAME, getAccountName());

        }

        if (canUpdate) {

            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_PERSONAL_DB_URL, PersonalAccountSettingConstants.URI);

            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_PERSONAL_ACCOUNT_SETTING_ID, settingId);

            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_PERSONAL_ACCOUNT_SETTING_VALUE, settingValue);

            final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
            ContentValues contentValues = new ContentValues();
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                    String.valueOf(settingId));
            contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE,
                    String.valueOf(settingValue));

            if (mContext != null) {
                int retValue = mContext.getContentResolver().update(contentUri, contentValues,
                        null, null);
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYS_PERSONAL_ACCOUNT_UPDATE_STATUS, retValue);
            }
        }
        exitLog();
    }

    /**
     * @param settingValue : setting value
     * @brief Enable or disable TouchScreenBeep based on status
     */
    private void checkTouchScreenBeepStatus(int settingValue) {
        entryLog();
        if (settingValue == SystemSettingServiceConstant.TouchScreenBeep.OFF) {
            Settings.System.putInt(mContext.getContentResolver(), Settings.System
                    .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.OFF);
        } else if (settingValue == SystemSettingServiceConstant.TouchScreenBeep.ON) {
            Settings.System.putInt(mContext.getContentResolver(), Settings.System
                    .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.ON);
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PA_TSBP_NOT_EXPECTED_VALUE);
        }
        mSystemSettingManager.notifyStatus(VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP,
                settingValue);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PA_TSBP_SETTING_VALUE,
                settingValue);
        exitLog();
    }


    /**
     * @brief Method to get the Language Response Status
     */
    public boolean getUpdateLanguageResponseStatus() {
        return mUpdateLanguageResponseStatus;
    }

    /**
     * @brief Method to get the Personal Account Listener
     */
    public IPersonalAccountListenerService getIPersonalAccountListenerService() {
        return mIPersonalAccountListenerService;
    }

    /**
     * @brief Method to return the Account Name received from Personal Account.
     * @return account name
     */
    public String getAccountName() {
        String accountName = "";
        if (null != mIPersonalAccountVehicleInterface) {
            try {
                accountName = mIPersonalAccountVehicleInterface.getAccountName();
                mLoggerInstance.info(SystemSettingServiceLogId
                                .SYS_PERSONAL_ACCOUNT_VEHICLE_INTERFACE_GETACCOUNTNAME,
                        mIPersonalAccountVehicleInterface.getAccountName());

            } catch (RemoteException exception) {
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYS_PERSONAL_CONNECETED_ACCOUNT_LISTENER_EXCEPTION, exception.getMessage());
            }
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_PERSONAL_ACCOUNT_VEHICLE_INTERFACE_NULL);
        }

        if (accountName.equalsIgnoreCase("")) {
            accountName = Utils.getStringResource(mContext, SystemSettingServiceConstant.PopupConstant
                    .PROFILE_DEFAULT_ACCOUNT_NAME);
        }
        return accountName;
    }

    /**
     * @brief Switch default language based on Country code
     */
    public void defaultLanguageSwitchHandling() {
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYS_PERSONAL_ACCOUNT_UPDATE_COUNTRY_CODE,
                mSystemSettingManager.getStatus(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE));

        insertDataIntoDb(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE,
                mSystemSettingManager.getStatus(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE));

        if (sBatterResetReceived) {
            if (new Util().isPNetArchitecture()) {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "defaultLanguageSwitchHandling"
                        + mUtil.getVehicleServicePropertyConstantForLanguageFromProfile(
                                VsmServiceInterfaceConstants.Kind.LANGUAGE, (byte) getDefaultLanguageIds()));
                mSystemSettingManager.setStatus(VsmServiceInterfaceConstants
                        .Kind.LANGUAGE, mUtil.getVehicleServicePropertyConstantForLanguageFromProfile(
                        VsmServiceInterfaceConstants.Kind.LANGUAGE, (byte) getDefaultLanguageIds()));

            } else {
                mIpcInterfaceManager.switchtoDefalutLanguage(getDefaultLanguageIds());

            }
            sBatterResetReceived = false;
        }


    }

    /**
     * @brief This method handled the battery reset case
     * @param mBatteryReset Battery reset value.
     */
    public void batteryResethandling(byte mBatteryReset) {
        if (mBatteryReset == SystemSettingServiceConstant.BATTERY_RESET) {
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_PERSONAL_ACCOUNT_BATTERY_RESET, getDefaultLanguageIds());
            if (mIPersonalAccountVehicleInterface != null) {
                if (new Util().isPNetArchitecture()) {
                    if (Util.isIsDefualtYearSet()) {
                        mSystemSettingManager.setDefaultDateTime();
                    }
                    mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            mUtil.getVehicleServicePropertyConstantForLanguageFromProfile(
                            VsmServiceInterfaceConstants.Kind.LANGUAGE, (byte) getDefaultLanguageIds()));

                    mSystemSettingManager.setStatus(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE);
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYS_PERSONAL_ACCOUNT_LANGUAGE_TIME_FORMAT_DEFAULT_SET);
                } else {
                    mIpcInterfaceManager.switchtoDefalutLanguage(getDefaultLanguageIds());
                }
            } else {
                sBatterResetReceived = true;
            }
        }
    }

    /**
     * @brief  Method to get the particular kind
     * @param  kind : Kind
     * @return int: return kind value from DB.
     */
    public int getParticularKindValue(int kind) {
        int kindValue = SystemSettingServiceConstant.INVALID_INT_VALUE;
        if (mContext != null) {
            final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
            Cursor c = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{String.valueOf(kind)}, null);
            if (c != null) {
                if ((c.moveToFirst())) {
                    do {
                        int value = Integer.parseInt(c.getString(c.getColumnIndex(
                                PersonalAccountListenerConstants.COLUMN_DATA_VALUE)));
                        int key = Integer.parseInt(c.getString(c.getColumnIndex(
                                PersonalAccountListenerConstants.COLUMN_DATA_KEY)));
                        if (key == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION) {
                            kindValue = value;
                        }
                    } while (c.moveToNext());
                }
            }
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PA_MCONTEXT_NULL);
        }
        if (kindValue == SystemSettingServiceConstant.INVALID_INT_VALUE) {
            if (SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)) {
                kindValue = SystemSettingServiceConstant.INITIAL_VALUE_ONE;
            } else {
                kindValue = SystemSettingServiceConstant.INITIAL_VALUE;
            }
            mUtil.getPropertyValueMap().put(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, kindValue);
            insertDataIntoDb(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                    kindValue);

        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, " getParticularKindValue: setting ID : "
                + kind + " kindValue : "
                + kindValue);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_GET_PARTICULAR_KIND_VALUE,
                kindValue);
        return kindValue;
    }

    /**
     * @brief This method sets date format based on Profile Changed Status
     * @return  Boolean : Profile Changed Status
     */
    public boolean getProfileChangedStatus() {
        return mProfileChangedStatus;
    }

    public void setProfileChangedStatus(boolean mProfileChangedStatus) {
        this.mProfileChangedStatus = mProfileChangedStatus;
    }

    /**
     * @brief This method sets date format based on Country Code
     * @return  Boolean : Country Code Value
     */
    public boolean getLanguageSetStatus() {
        return mIsLanguageSetStatus;
    }

    /**
     * @brief This method sets the status of language set.
     * @param languageSetStatus : Lanuguage set status
     */
    public void setLanguageSetStatus(boolean languageSetStatus) {
        mIsLanguageSetStatus = languageSetStatus;
    }

    /**
     * @brief Method to update the language setting value in DB.
     */
    private void updateLanguage() {
        entryLog();
        int settingValue = mUtil.getVehicleServicePropertyConstantForLanguage(
                VsmServiceInterfaceConstants.Kind.LANGUAGE,
                (byte) getDefaultLanguageIds());
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANGUAGE_UPDATE,
                settingValue);
        Log.d("PA_APP", "updateLanguage : " + settingValue);
        final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                String.valueOf(VsmServiceInterfaceConstants.Kind.LANGUAGE));
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE,
                String.valueOf(settingValue));

        if (mContext != null) {
            int retValue = mContext.getContentResolver().update(contentUri, contentValues,
                    null, null);
            Log.d("PA_APP", "updateLanguage DB status: " + retValue);
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_PERSONAL_ACCOUNT_UPDATE_STATUS, retValue);
        }
        exitLog();
    }

}

/*
 * @file      Account.java
 * @brief     This class is used to categorize the apis used for Accounts.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.EN;
import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.FR;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.INDEX_ONE;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.INDEX_TWO;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.content.res.Configuration;
import android.os.LocaleList;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.model.ProfileData;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.model.ProfileSetting;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.AsyncResult;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.Counter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ILogBase;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.Artist;
import com.siriusxm.emma.generated.ArtistAndSongAlert;
import com.siriusxm.emma.generated.ArtistAndSongAlerts;
import com.siriusxm.emma.generated.AsyncStatus;
import com.siriusxm.emma.generated.Bool;
import com.siriusxm.emma.generated.Cut;
import com.siriusxm.emma.generated.Diagnostics;
import com.siriusxm.emma.generated.IClientInformation;
import com.siriusxm.emma.generated.IConversionService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.LiveChannel;
import com.siriusxm.emma.generated.Presets;
import com.siriusxm.emma.generated.SATSubscriptionStatus;
import com.siriusxm.emma.generated.SatDiagnostics;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.SportsAlertItem;
import com.siriusxm.emma.generated.SportsAlerts;
import com.siriusxm.emma.generated.SportsTeam;
import com.siriusxm.emma.generated.Status;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.StringType;
import com.siriusxm.emma.generated.SupportConfig;
import com.siriusxm.emma.generated.URLConfig;
import com.siriusxm.emma.generated.UserData;
import com.siriusxm.emma.generated.UserSettingBool;
import com.siriusxm.emma.generated.V1UserSettings;
import com.siriusxm.emma.generated.VectorArtistAndSongAlert;
import com.siriusxm.emma.generated.VectorSportsFavoriteItem;
import com.siriusxm.emma.generated.VectorStringType;
import com.siriusxm.emma.platform.clientinfo.ClientInfo;

import java.util.Locale;

/**
 * @brief This class is used to categorize the apis used for Accounts.
 */
public class Account extends FwBase implements ILogBase {


    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of service manager.
     */
    private ServiceManager mServiceManager;

    /**
     * Member variable for keep current job for executing after profile switch is completed.
     */
    private Runnable mKeepCurrentSetting;

    /**
     * @brief Parameterized constructor for the class.
     * @param serviceManager : The instance of service manager.
     */
    public Account(ServiceManager serviceManager) {
        super(serviceManager);
        mServiceManager = serviceManager;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief  This method is called to get the subscription status.
     * @return Integer : The subscription status will be returned.
     */
    public int getSubscriptionStatus() {
        SATSubscriptionStatus status;
        status = getSubscriptionStatusFromEmma();
        mLogUtility.info(SiriusServiceLogIds.ACCOUNT_SUBSCRIPTION_STATUS,
                (status != null ? status.toString() : "null"));
        return SiriusxmObjectConverter.getInstance().getSubscriptionStatus(status);
    }

    /**
     * @brief  Method used for getting subscription status from emma.
     * @return SATSubscriptionStatus : Subscription string
     *                                 {@link com.siriusxm.emma.generated.SATSubscriptionStatus}.
     */
    private SATSubscriptionStatus getSubscriptionStatusFromEmma() {
        SatDiagnostics satDiagnostics = new SatDiagnostics();
        SATSubscriptionStatus status = null;
        if (new Diagnostics().getSatDiagnostics(satDiagnostics) == Status.OK) {
            status = satDiagnostics.getSubscriptionStatus().get();
        }
        String message = "getSubscriptionStatus : " + (status != null ? status.toString() : "null");
        TraceLog.log(Log.INFO, TAG, message);
        mLogUtility.info(SiriusServiceLogIds.ACCOUNT_SUBSCRIPTION_STATUS, message);
        return status;
    }

    /**
     * @brief  This method is called to get currently free to air period state or not.
     * @return Boolean : Currently in free to air period state or not.
     */
    public boolean getFreeToAirPeriodState() {
        return new UserData().getFreeToAirPeriodState();
    }

    /**
     * @brief  This method is called to get trial days remaining.
     * @return Integer : The trail days remaining.
     */
    public int getTrialDaysRemaining() {
        return new UserData().getTrialDaysRemaining();
    }

    /**
     * @brief  This method is called to get is free to air channel outside subscription package.
     * @return Boolean : Is there any free to air channel outside subscription package.
     */
    public boolean getIsSubscribedChannelFta() {
        return false;
    }

    /**
     * @brief  This method is called to is radio active or not.
     * @return Boolean : Is radio active or not.
     */
    public boolean getRadioActive() {
        TraceLog.entryLog();
        String status;
        boolean result = false;
        SATSubscriptionStatus subStatus = getSubscriptionStatusFromEmma();
        status = (subStatus != null ? subStatus.toString() : "");
        if (!TextUtils.isEmpty(status)
                && (status.equalsIgnoreCase(SATSubscriptionStatus.Subscribed.toString())
                || status.equalsIgnoreCase(SATSubscriptionStatus.SuspendAlert.toString()))) {
            result = true;
        }
        mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_GET_RADIO_ACTIVE_STATUS,
                (status != null ? status : "null"));
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to get block explicit is enabled or not.
     * @return Integer : The api status success or failure.
     */
    public int getBlockExplicit() {
        TraceLog.entryLog();
        int apiStatus;
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        V1UserSettings userSettings = getUserSettingsForFamilySafe();
        apiStatus = userDataService.getUserSettingsAsync(userSettings).isSuccessful()
                ? SiriusxmConstants.ApiResult.RESULT_SUCCESS
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
        String message = "getUserSettingsAsync api : "
                + (apiStatus == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
        mLogUtility.info(SiriusServiceLogIds.ACCOUNT_IS_BLOCK_EXPLICIT, message);
        TraceLog.exitLog();
        return apiStatus;
    }

    /**
     * @brief  This method is called to set block explicit is enabled or not.
     * @param  familySafeEnable : Boolean block explicit is to be enabled to disabled.
     * @return Integer : The api status success or failure.
     */
    public int setBlockExplicit(boolean familySafeEnable) {
        TraceLog.entryLog();
        int apiStatus;
        SiriusxmCommonInfo.getInstance().setIsBlockExplicit(familySafeEnable);
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        V1UserSettings userSettings = getUserSettingsForFamilySafe();
        apiStatus = userDataService
                .setFamilySafeAsync(new Bool(familySafeEnable), userSettings).isSuccessful()
                ? SiriusxmConstants.ApiResult.RESULT_SUCCESS
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (apiStatus == SiriusxmConstants.ApiResult.RESULT_FAIL) {
            SiriusxmCommonInfo.getInstance().setIsBlockExplicit(!familySafeEnable);
        }
        String message = "setFamilySafeAsync api: "
                + (apiStatus == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
        mLogUtility.info(SiriusServiceLogIds.ACCOUNT_IS_BLOCK_EXPLICIT, message);
        TraceLog.exitLog();
        return apiStatus;
    }

    /**
     * @brief  This method is used to get user setting for family safe boolean.
     *         This will notify family safe value to the HMI.
     * @return V1UserSettings : EMMA object for user setting.
     */
    @NonNull
    private V1UserSettings getUserSettingsForFamilySafe() {
        return new V1UserSettings() {
            @Override
            public void onResult() {
                super.onResult();
                String familySafeString;
                UserSettingBool familySafe = new UserSettingBool();
                if (getFamilySafe(familySafe) == Status.OK) {
                    familySafeString = "ProfileSetting getFamilySafe: " + (familySafe.value()
                            ? SiriusxmConstants.API_RESULT_ENABLED : SiriusxmConstants.API_RESULT_DISABLED);
                    SiriusxmCommonInfo.getInstance().setIsBlockExplicit(familySafe.value());
                    SiriusxmServiceManager.getInstance()
                            .getSiriusxmNotifications().onNotifyFamilySafeValue(familySafe.value());
                } else {
                    familySafeString = "ProfileSetting getFamilySafe: failed";
                }
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, familySafeString);
                mLogUtility.info(SiriusServiceLogIds.ACCOUNT_IS_BLOCK_EXPLICIT, familySafeString);
            }
        };
    }

    /**
     * @brief  This method is called to get the tune start flag.
     * @return Integer : The api status success or failure.
     */
    public int getTuneStart() {
        TraceLog.entryLog();
        int apiStatus;
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        V1UserSettings userSettings = getOrSetTuneStartFlag();
        apiStatus = userDataService.getUserSettingsAsync(userSettings).isSuccessful()
                ? SiriusxmConstants.ApiResult.RESULT_SUCCESS
                : SiriusxmConstants.ApiResult.RESULT_FAIL;

        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getUserSettingsAsync api: "
                        + (apiStatus == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_GET_TUNE_START_STATUS,
                "getUserSettingsAsync api: "
                        + (apiStatus == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return apiStatus;
    }

    /**
     * @brief  This method is called to set the tune start flag.
     * @param  tuneStartEnable : Boolean tune start is to be enabled to disabled.
     * @return Integer : The api status success or failure.
     */
    public int setTuneStart(boolean tuneStartEnable) {
        TraceLog.entryLog();
        int apiStatus;
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        V1UserSettings userSettings = getOrSetTuneStartFlag();
        apiStatus = userDataService.setTuneStartAsync(new Bool(tuneStartEnable), userSettings).isSuccessful()
                ? SiriusxmConstants.ApiResult.RESULT_SUCCESS
                : SiriusxmConstants.ApiResult.RESULT_FAIL;

        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "setTuneStartAsync api: "
                        + (apiStatus == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_SET_TUNE_START_STATUS,
                "setTuneStartAsync api: "
                        + (apiStatus == SiriusxmConstants.ApiResult.RESULT_FAIL
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS));
        TraceLog.exitLog();
        return apiStatus;
    }

    /**
     * @brief  This method is called to set or get the tune start flag.
     * @return V1UserSettings : Object for the V1UserSettings class.
     */
    private V1UserSettings getOrSetTuneStartFlag() {
        return new V1UserSettings() {
            @Override
            public void onResult() {
                super.onResult();
                String tuneStartString;
                UserSettingBool tuneStart = new UserSettingBool();
                if (getTuneStart(tuneStart) == Status.OK) {
                    tuneStartString = "ProfileSetting getTuneStart: " + (tuneStart.value()
                            ? SiriusxmConstants.API_RESULT_ENABLED : SiriusxmConstants.API_RESULT_DISABLED);
                    SiriusxmServiceManager.getInstance()
                            .getSiriusxmNotifications().onNotifyTuneStartValue(tuneStart.value());
                } else {
                    tuneStartString = "ProfileSetting getTuneStart: failed.";
                }
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, tuneStartString);
                mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_SET_TUNE_START_STATUS,
                        "getOrSetTuneStartFlag()" + tuneStartString);
            }
        };
    }

    /**
     * @brief  This method is called to get the radio id.
     * @return radioId : The result of the api.
     */
    public String getRadioId() {
        TraceLog.entryLog();
        String radioId = new UserData().SAT_getRadioID();
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Radio ID : " + radioId);
        mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_GET_RADIO_ID, radioId);
        TraceLog.exitLog();
        return radioId;
    }

    /**
     * @brief  This method is called to get support contact number.
     * @return Integer : The api status success or failure.
     */
    public int getContactPhoneNumber() {
        TraceLog.entryLog();
        int apiStatus;
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        SupportConfig supportConfig = new SupportConfig() {
            @Override
            public void onResult() {
                super.onResult();
                String contactPhoneNumber = null;
                String onResultMessage = "getSupportConfigAsync() onResult : "
                        + (status() == AsyncStatus.OK
                        ? SiriusxmConstants.API_RESULT_SUCCESS : SiriusxmConstants.API_RESULT_FAIL);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, onResultMessage);
                mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_GET_CONTACT_PHONE_NO, onResultMessage);
                if (status() == AsyncStatus.OK && !isNull()) {
                    contactPhoneNumber = contactPhoneNumber();
                    String message = "Contact phone number : " + contactPhoneNumber;
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
                    mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_GET_CONTACT_PHONE_NO, message);
                }
                SiriusxmServiceManager.getInstance()
                        .getSiriusxmNotifications()
                        .notifyContactPhoneNumber(contactPhoneNumber);
            }
        };
        apiStatus = userDataService.getSupportConfigAsync(supportConfig).isSuccessful()
                ? SiriusxmConstants.ApiResult.RESULT_SUCCESS
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
        String message = "getSupportConfigAsync api: "
                + (apiStatus == SiriusxmConstants.ApiResult.RESULT_FAIL
                ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
        mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_GET_CONTACT_PHONE_NO, message);
        TraceLog.exitLog();
        return apiStatus;
    }

    /**
     * @brief This method is called to create user profile.
     * @param oemId : Current oemId.
     * @param asyncResult : Async call back object.
     */
    private void switchProfileUsingOemId(String oemId, AsyncResult<Boolean> asyncResult) {
        TraceLog.entryLog();
        ClientInfo.INSTANCE.setOemid(oemId);
        ClientInfo.INSTANCE.update();
        String message = "Current oemId: " + ClientInfo.INSTANCE.oemid();
        mLogUtility.info(SiriusServiceLogIds.ACCOUNT_PROFILE_CREATED, message);
        boolean isProfileCreated = SiriusxmCommonInfo.getInstance().isProfileCreated();
        String logMessage = "isProfileCreated: " + isProfileCreated;
        mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT,
                "switchProfileUsingOemId :" + logMessage);
        if (isProfileCreated) {
            SiriusxmCommonInfo.getInstance().setProfileCreated(false);
            SiriusxmServiceManager.getInstance().tuneToDefaultChannel();
        } else {
            SiriusxmServiceManager.getInstance().tuneChannelBasedProfile();
        }
        asyncResult.success(true);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to help switching profile.
     */
    public void  onProfileChanged() {
        TraceLog.entryLog();
        ProfileManager profileManager = SiriusxmServiceManager.getInstance().getProfileManager();
        if ((profileManager != null) && !(SiriusxmCommonInfo.getInstance().isOnAppStop())) {
            String oemId = profileManager.getOemId();
            String logMessage = String.format(Locale.ENGLISH,
                    "oemId form PA:%s", oemId);
            mLogUtility.info(SiriusServiceLogIds.PROFILE_MANAGER_PERSONAL_ACCOUNT, "onProfileChanged:" + logMessage);
            if (TextUtils.isEmpty(oemId) || oemId == null) {
                oemId = profileManager.generateOemId();
                boolean keepCurrent = profileManager.isKeepCurrent();
                keepCurrentLog("keepCurrent:" + keepCurrent);
                if (keepCurrent) {
                    Counter counter = new Counter(SxmConstants.FOUR); //expecting 3 async callbacks.
                    String finalOemId = oemId;
                    getProfileSettings(new AsyncResult<ProfileData>() {
                        @Override
                        public void success(ProfileData profileData) {
                            counter.incrementCount();
                            if (counter.isLimitReached()) {
                                keepCurrentLog("Content: " + profileData.toString());
                                mKeepCurrentSetting = () -> copySettings(profileData);
                                keepCurrentLog("finalOemId: " + finalOemId);
                                changeProfile(finalOemId);
                            } else {
                                keepCurrentLog("Content limit reached");
                            }
                        }
                    });
                } else {
                    changeProfile(oemId);
                }
            } else {
                changeProfile(oemId);
            }
            mLogUtility.info(SiriusServiceLogIds.ACCOUNT_ADD_PROFILE, "onProfileChanged");
        } else {
            mLogUtility.info(SiriusServiceLogIds.ACCOUNT_ADD_PROFILE, "Not expected.. mProfileManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to get support customer care web address.
     * @return int : The api status success or failure.
     */
    public int getSupportWebAddress() {
        TraceLog.entryLog();
        int apiStatus;
        IConversionService conversionService = ServiceUtil.getConversionService(getServiceManager());
        URLConfig urlConfig = new URLConfig() {
            @Override
            public void onResult() {
                super.onResult();
                String webAddress = null;
                String message = "getContactWebAddress:getURLConfigAsync() onResult : "
                        + (status() == AsyncStatus.OK
                        ? SiriusxmConstants.API_RESULT_FAIL : SiriusxmConstants.API_RESULT_SUCCESS);
                if (status() == AsyncStatus.OK && !isNull()) {
                    webAddress = OACUrl();
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "Customer care web address : " + webAddress);
                    message += webAddress;
                }
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, message);
                mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_WEB_ADDRESS, message);
                SiriusxmServiceManager.getInstance()
                        .getSiriusxmNotifications()
                        .notifySupportWebAddress(webAddress);
            }
        };
        apiStatus = conversionService.getURLConfigAsync(urlConfig).isSuccessful()
                ? SiriusxmConstants.ApiResult.RESULT_SUCCESS
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
        mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_WEB_ADDRESS, "apiStatus:" + apiStatus);
        TraceLog.exitLog();
        return apiStatus;
    }

    /**
     * @brief  This method is called to reset the user settings to default on reset.
     */
    public void resetSettingsOnReset() {
        TraceLog.entryLog();
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        if (userDataService != null) {
            StatusCode statusCode = userDataService.resetUserSettingsToDefaults();
            StatusCode statusCode1 = userDataService.clearPresets();
            Preset.clearPreset();
            mLogUtility.info(SiriusServiceLogIds.SXM_ACCOUNT_RESET_SETTING,
                    "resetUserSettingsToDefault: " + statusCode.isSuccessful()
                            + " clearPresets:" + statusCode1.isSuccessful());

        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "userDataService");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to create profile with previous profile setting.
     * @param oemId : Current oemId.
     */
    private void changeProfile(String oemId) {
        TraceLog.entryLog();
        switchProfileUsingOemId(oemId, new AsyncResult<Boolean>() {
            @Override
            public void success(Boolean status) {
                keepCurrentLog("Profile created " + status);
                SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                        .notifyProfileSwitchOrCreate(
                                SiriusxmConstants.ProfileState.CREATE_PROFILE,
                                SiriusxmConstants.ApiResult.RESULT_SUCCESS);

            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to save the profile settings.
     * @param asyncResult : Async result for saving profile data.
     */
    private void getProfileSettings(AsyncResult<ProfileData> asyncResult) {
        TraceLog.entryLog();
        keepCurrentLog("saving profile settings");
        ProfileData profile = new ProfileData();
        ProfileSetting setting = profile.getProfileSetting();
        getUserSettings(new AsyncResult<V1UserSettings>() {
            @Override
            public void success(V1UserSettings value) {
                if (value != null) {
                    UserSettingBool tuneStart = new UserSettingBool();
                    value.getTuneStart(tuneStart);
                    setting.setTuneStart(tuneStart.value());
                    UserSettingBool familySafe = new UserSettingBool();
                    value.getFamilySafe(familySafe);
                    setting.setFamilySafe(familySafe.value());
                    UserSettingBool artistAndSongAlert = new UserSettingBool();
                    value.getArtistSongNotifications(artistAndSongAlert);
                    keepCurrentLog("artistAndSongAlert:" + artistAndSongAlert.value());
                    UserSettingBool sportsAlert = new UserSettingBool();
                    value.getSportsReminders(sportsAlert);
                    setting.setSportsAlert(sportsAlert.value());
                    UserSettingBool allAlert = new UserSettingBool();
                    value.getTurnOffAllNotifications(allAlert);
                    setting.setAllNotification(!allAlert.value());
                } else {
                    keepCurrentLog("Profile setting is null");
                }
                asyncResult.success(profile);
            }
        });
        getSportsAlerts(new AsyncResult<VectorSportsFavoriteItem>() {
            @Override
            public void success(VectorSportsFavoriteItem value) {
                profile.setVectorSportsFavoriteItem(value);
                asyncResult.success(profile);
            }
        });
        getArtistAndSongAlert(new AsyncResult<ArtistAndSongAlerts>() {
            @Override
            public void success(ArtistAndSongAlerts value) {
                if (value != null) {
                    setting.setArtistSongNotification(value.areAlertsEnabled());
                    VectorArtistAndSongAlert alerts = new VectorArtistAndSongAlert();
                    Status status = value.getAlerts(alerts);
                    keepCurrentLog("ArtistAndSongAlerts.getAlerts " + status.toString());
                    if (status == Status.OK) {
                        profile.setArtistAndSongAlert(alerts);
                    } else {
                        keepCurrentLog("getAlerts is failed");
                    }
                } else {
                    keepCurrentLog("ArtistAndSongAlerts is null");
                }
                asyncResult.success(profile);
            }
        });
        getPresets(new AsyncResult<Presets>() {
            @Override
            public void success(Presets value) {
                profile.setPresets(value);
                asyncResult.success(profile);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief This method will fetch artist and song alert.
     * @param asyncResult : Async result object for artist and song alerts.
     */
    private void getArtistAndSongAlert(AsyncResult<ArtistAndSongAlerts> asyncResult) {
        TraceLog.entryLog();
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        ArtistAndSongAlerts alerts = new ArtistAndSongAlerts();
        boolean getAlert = userDataService.getArtistAndSongAlerts(alerts).isSuccessful();
        keepCurrentLog("getArtistAndSongAlerts.isSuccessful " + getAlert);
        if (getAlert) {
            asyncResult.success(alerts);
        } else {
            asyncResult.success(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will fetch the presets.
     * @param asyncResult : Async callback with result preset to callee.
     */
    private void getPresets(AsyncResult<Presets> asyncResult) {
        TraceLog.entryLog();
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        Presets presets = new Presets();
        boolean apiStatus = userDataService.getPresets(presets).isSuccessful();
        keepCurrentLog("getPresets.isSuccessful " + apiStatus);
        if (apiStatus) {
            asyncResult.success(presets);
        } else {
            asyncResult.success(null);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method will fetch the sports alert list.
     * @param asyncResult : Async callback with sports alert list.
     */
    private void getSportsAlerts(AsyncResult<VectorSportsFavoriteItem> asyncResult) {
        TraceLog.entryLog();
        VectorSportsFavoriteItem vectorSportsFavoriteItem = new VectorSportsFavoriteItem();
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        SportsAlerts sportsAlerts = new SportsAlerts() {
            @Override
            public void onResult() {
                super.onResult();
                Status getFavoritesStatus = getFavorites(vectorSportsFavoriteItem);
                keepCurrentLog("getSportsFavoritesAsync " + status().toString()
                        + ",getFavorites " + getFavoritesStatus.toString());
                if (status() == AsyncStatus.OK && getFavoritesStatus == Status.OK) {
                    asyncResult.success(vectorSportsFavoriteItem);
                } else {
                    asyncResult.success(null);
                }
            }
        };
        boolean apiStatus = userDataService.getSportsFavoritesAsync(sportsAlerts).isSuccessful();
        keepCurrentLog("getSportsFavoritesAsync.isSuccessful " + apiStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will fetch the user settings.
     * @param asyncResult : Async callback with user settings.
     */
    private void getUserSettings(@NonNull AsyncResult<V1UserSettings> asyncResult) {
        TraceLog.entryLog();
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        V1UserSettings userSettings = new V1UserSettings() {
            @Override
            public void onResult() {
                super.onResult();
                keepCurrentLog("V1UserSettings " + status().toString());
                if (status() == AsyncStatus.OK) {
                    asyncResult.success(this);
                } else {
                    asyncResult.success(null);
                }
            }
        };
        boolean apiStatus = userDataService.getUserSettingsAsync(userSettings).isSuccessful();
        keepCurrentLog("getUserSettingsAsync " + apiStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will copy the user settings to new profile.
     * @param profileData : Profile data to be copied.
     */
    private void copySettings(@NonNull ProfileData profileData) {
        TraceLog.entryLog();
        keepCurrentLog("copySettings " + profileData.toString());
        IUserDataService userDataService = ServiceUtil.getUserDataService(getServiceManager());
        ProfileSetting profileSetting = profileData.getProfileSetting();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("api status ");
        copyFamilySafe(userDataService, profileSetting, stringBuilder);
        copyTuneStart(userDataService, profileSetting, stringBuilder);
        ArtistAndSongAlerts currentProfileAlert = new ArtistAndSongAlerts();
        StatusCode statusCode = userDataService.getArtistAndSongAlerts(currentProfileAlert);
        copyArtistAndSongAlertStatus(profileSetting, stringBuilder, currentProfileAlert, statusCode);
        copySportsAlertStatus(userDataService, profileSetting, stringBuilder);
        copyAllAlertStatus(userDataService, profileSetting, stringBuilder);
        keepCurrentLog(stringBuilder.toString());
        copyArtistAndSongAlerts(profileData, currentProfileAlert, statusCode);
        copySportsAlerts(profileData, userDataService);
        copyPresets(profileData, userDataService);
        getUserSettings(new AsyncResult<V1UserSettings>() {
            @Override
            public void success(V1UserSettings value) {
                UserSettingBool artistAndSongAlert = new UserSettingBool();
                value.getArtistSongNotifications(artistAndSongAlert);
                keepCurrentLog("artistAndSongAlert:" + artistAndSongAlert.value());
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief This method will copy family safe to new profile.
     * @param userDataService : User data service object.
     * @param profileSetting  : Object containing profile settings.
     * @param stringBuilder   : String builder object for logs.
     */
    private void copyFamilySafe(IUserDataService userDataService,
                                ProfileSetting profileSetting,
                                StringBuilder stringBuilder) {
        TraceLog.entryLog();
        if (profileSetting.isValidFamilySafe()) {
            boolean familySafeStatus = userDataService.setFamilySafe(
                    new Bool(profileSetting.getFamilySafe())).isSuccessful();
            stringBuilder.append(",FS:").append(familySafeStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will copy tune start status to new profile
     * @param userDataService : User data service object.
     * @param profileSetting  : Object containing profile settings.
     * @param stringBuilder   : String builder object for logs.
     */
    private void copyTuneStart(IUserDataService userDataService,
                               ProfileSetting profileSetting,
                               StringBuilder stringBuilder) {
        TraceLog.entryLog();
        if (profileSetting.isValidTuneStart()) {
            boolean tuneStartStatus = userDataService.setTuneStart(
                    new Bool(profileSetting.getTuneStart())).isSuccessful();
            stringBuilder.append(",TS:").append(tuneStartStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will copy artist and song alert status to new profile.
     * @param profileSetting      : Object containing profile status.
     * @param stringBuilder       : String builder object for logs.
     * @param currentProfileAlert : Current artist and song alert emma object.
     * @param statusCode          : Status code of api to get alert and song object.
     */
    private void copyArtistAndSongAlertStatus(ProfileSetting profileSetting,
                                              StringBuilder stringBuilder,
                                              ArtistAndSongAlerts currentProfileAlert,
                                              StatusCode statusCode) {
        TraceLog.entryLog();
        if (statusCode.isSuccessful()) {
            if (profileSetting.isValidArtistSongAlert()) {
                Status status;
                if (profileSetting.getArtistSongNotification()) {
                    status = currentProfileAlert.enableAlerts();
                } else {
                    status = currentProfileAlert.disableAlerts();
                }
                stringBuilder.append(",A&SA:").append(status.toString());
            }
        } else {
            stringBuilder.append(",A&SA get failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will copy sports alert status.
     * @param userDataService : User data service object.
     * @param profileSetting  : Object containing profile settings.
     * @param stringBuilder   : String builder object for logs.
     */
    private void copySportsAlertStatus(IUserDataService userDataService,
                                       ProfileSetting profileSetting,
                                       StringBuilder stringBuilder) {
        TraceLog.entryLog();
        if (profileSetting.isValidSportsAlert()) {
            boolean sportAlertStatus = userDataService.setSportsNotifications(
                    new Bool(profileSetting.getSportsAlert())).isSuccessful();
            stringBuilder.append(",SA:").append(sportAlertStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will copy all alert enable or disable status to new profile.
     * @param userDataService : User data service object.
     * @param profileSetting  : Object containing profile settings.
     * @param stringBuilder   : String builder object for logs.
     */
    private void copyAllAlertStatus(IUserDataService userDataService,
                                    ProfileSetting profileSetting,
                                    StringBuilder stringBuilder) {
        TraceLog.entryLog();
        if (profileSetting.isValidAllAlerts()) {
            boolean allNotificationStatus = userDataService.setAllNotifications(
                    new Bool(!profileSetting.getAllNotification())).isSuccessful();
            stringBuilder.append(",All:").append(allNotificationStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will copy artist and song alert to new profile.
     * @param profileData         : Object containing the artist and song alert.
     * @param currentProfileAlert : Emma artist and song alert object.
     * @param statusCode          : Status code og artist and song alert api.
     */
    private void copyArtistAndSongAlerts(ProfileData profileData,
                                         ArtistAndSongAlerts currentProfileAlert,
                                         StatusCode statusCode) {
        TraceLog.entryLog();
        if (statusCode.isSuccessful()) {
            VectorArtistAndSongAlert alerts = profileData.getArtistAndSongAlert();
            if (alerts != null && !alerts.isNull() && !alerts.empty()) {
                for (int i = 0; i < alerts.size(); i++) {
                    ArtistAndSongAlert item = alerts.at(i);
                    ArtistAndSongAlerts.Alert type = item.getType().get();
                    StringBuilder builder = new StringBuilder();
                    builder.append(type.toString()).append(":");
                    if (type == ArtistAndSongAlerts.Alert.Artist) {
                        Artist art = new Artist();
                        item.getArtist(art);
                        builder.append(art.name());
                    } else if (type == ArtistAndSongAlerts.Alert.Song) {
                        Cut cut = new Cut();
                        item.getSong(cut);
                        builder.append(cut.title());
                    } else {
                        builder.append("not expected");
                    }
                    Status status = currentProfileAlert.addAlert(item);
                    keepCurrentLog("A&SA[" + i + "] " + builder.toString() + ":" + status.toString());
                }
            } else {
                keepCurrentLog("A&SA empty");
            }
        } else {
            keepCurrentLog("A&SA get failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will copy the sports alert to new profile.
     * @param profileData     : Object containing sports alerts.
     * @param userDataService : User data service object.
     */
    private void copySportsAlerts(ProfileData profileData, IUserDataService userDataService) {
        TraceLog.entryLog();
        VectorSportsFavoriteItem favoriteItemList = profileData.getVectorSportsFavoriteItem();
        if (favoriteItemList != null && !favoriteItemList.isNull() && !favoriteItemList.empty()) {
            for (int i = 0; i < favoriteItemList.size(); i++) {
                int finalI = i;
                SportsAlerts sportsAlerts = new SportsAlerts() {
                    @Override
                    public void onResult() {
                        super.onResult();
                        keepCurrentLog("SA[" + finalI + "]:" + status().toString());
                    }
                };
                SportsAlertItem item = favoriteItemList.at(i);
                SportsTeam team = new SportsTeam();
                item.getSportsTeam(team);
                boolean status = userDataService.addSportsFavoriteItemAsync(
                        item, sportsAlerts).isSuccessful();
                keepCurrentLog("SA[" + finalI + "] name:" + team.name() + ",id:" + team.teamId()
                        + ",league:" + team.leagueId() + ", isSuccessful:" + status);
            }
        } else {
            keepCurrentLog("SA empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will copy the preset to new profile.
     * @param profileData : Saved profile data for keep current feature.
     * @param userDataService : User data service object.
     */
    private void copyPresets(ProfileData profileData, IUserDataService userDataService) {
        TraceLog.entryLog();
        Presets presets = profileData.getPresets();
        if (presets != null && !presets.isNull()
                && presets.count() > SiriusxmConstants.ZERO_VALUE) {
            VectorStringType keys = presets.getKeys();
            for (int i = 0; i < keys.size(); i++) {
                StringType key = keys.at(i);
                StringBuilder builder = new StringBuilder();
                builder.append("key:").append(key.get());
                Presets.Preset type = presets.getType(key).get();
                builder.append(",type:").append(type.toString());
                boolean status = false;
                StringType newKey = new StringType(createNewKey(key));
                if (type == Presets.Preset.LiveChannel) {
                    LiveChannel liveChannel = new LiveChannel();
                    presets.getLiveChannel(key, liveChannel);
                    builder.append(",ch_no:").append(liveChannel.channelNumber());
                    status = userDataService.setPreset(newKey, liveChannel).isSuccessful();
                    Preset.setPreset(newKey);
                } else if (type == Presets.Preset.SportsTeam) {
                    SportsTeam team = new SportsTeam();
                    presets.getSportsTeam(key, team);
                    builder.append("name:").append(team.name()).append(",id:")
                            .append(team.teamId()).append(",league:").append(team.leagueId());
                    status = userDataService.setPreset(newKey, team).isSuccessful();
                    Preset.setPreset(newKey);
                } else {
                    builder.append("not expected");
                }
                keepCurrentLog("Preset[" + i + "]" + builder.toString() + ":isSuccessful" + status);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to log.
     * @param message : Log message.
     */
    private void keepCurrentLog(String message) {
        log(SiriusxmConstants.PROFILE_TAG, message, SiriusServiceLogIds.SXM_PROFILE_KEEP_CURRENT);
    }

    /**
     * @brief  This method is used to create new key using current profile.
     * @param  key : Key of the current preset item
     * @return String : Newly created key.
     */
    private String createNewKey(StringType key) {
        int keyIndex = SiriusxmConstants.INVALID_INDEX;
        if (key != null) {
            String[] parsedKey = TextUtils.split(key.get(), "-");
            if (parsedKey.length >= INDEX_TWO) {
                keyIndex = Integer.parseInt(parsedKey[INDEX_ONE]);
            }
        }
        String newKey = SiriusxmCommonInfo.getInstance().getAccountId() + "-" + keyIndex;
        TraceLog.log(Log.INFO, TAG, "New key is " + newKey);
        return newKey;
    }

    /**
     * @brief This method will be called when account is loaded.
     */
    public void onAccountLoaded() {
        if (mKeepCurrentSetting != null) {
            mKeepCurrentSetting.run();
            mKeepCurrentSetting = null;
        }
    }

    /**
     * @brief This is used to invoke on language changes to update language to EMMA.
     * @param newConfig : New system configuration.
     */
    public void updateLanguageToEmma(Configuration newConfig) {
        TraceLog.entryLog();
        // fr, en
        if (newConfig == null) {
            mLogUtility.info(SiriusServiceLogIds.EMMA_LANGUAGE_UPDATE, "updateLanguageToEmma : newConfig is null");
            return;
        }
        LocaleList list = newConfig.getLocales();
        int size = list.size();
        IClientInformation.LanguageType newLanguage = IClientInformation.LanguageType.English;
        StringBuilder log = new StringBuilder("srch[");
        String englishLocale = new Locale(EN).getLanguage();
        String frenchLocale = new Locale(FR).getLanguage();
        log.append(englishLocale).append(",").append(frenchLocale);
        log.append("] priority[");
        for (int i = 0; i < size; i++) {
            String language = list.get(i).getLanguage();
            log.append(language);
            boolean english = englishLocale.equals(language);
            boolean french = frenchLocale.equals(language);
            if (english || french) {
                if (french) {
                    newLanguage = IClientInformation.LanguageType.French;
                }
                log.append("]");
                break;
            }
            log.append("|");
        }
        ClientInfo clientInfo = ClientInfo.INSTANCE;
        int languageInEmma = clientInfo.language();
        boolean needUpdate = languageInEmma != newLanguage.swigValue();
        if (needUpdate) {
            clientInfo.setLanguage(newLanguage);
            clientInfo.update();
        }
        String message = log.toString()
                + " -> " + newLanguage.toString()
                + ", inEmma[" + languageInEmma
                + "] updating: " + needUpdate;
        TraceLog.log(Log.INFO, TAG, message);
        mLogUtility.info(SiriusServiceLogIds.EMMA_LANGUAGE_UPDATE, message);
        TraceLog.exitLog();
    }
}

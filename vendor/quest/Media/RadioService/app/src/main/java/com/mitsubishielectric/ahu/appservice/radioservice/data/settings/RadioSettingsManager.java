package com.mitsubishielectric.ahu.appservice.radioservice.data.settings;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.DAB_ANNOUNCEMENT_DISABLE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.DAB_ANNOUNCEMENT_DISABLE_BACK_BUTTON;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.DAB_ANNOUNCEMENT_ENABLE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.DAB_ANNOUNCEMENT_ENABLE_BACK_BUTTON;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ONE_VALUE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.TRAFFIC_DISABLE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.TRAFFIC_ENABLE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ZERO_VALUE;

import android.content.Context;
import android.os.RemoteException;
import android.util.ArrayMap;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.ProfileManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SettingsValueConstants;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;




public class RadioSettingsManager {

    /**
     * Member variable for keeping the instance of RadioSettingsManager
     */
    private static RadioSettingsManager sRadioSettingsManager;

    /**
     * Member variable for keeping the instance of String Entry1
     */
    private static final String LOG_CONSTANT_ENTRY = "Entry1";

    /**
     * Member variable for keeping the instance of String Entry2
     */
    private static final String LOG_CONSTANT_ENTRY_TWO = "Entry2";

    /**
     * Member variable for keeping the instance of String Entry3
     */
    private static final String LOG_CONSTANT_ENTRY_THREE = "Entry3";

    /**
     * Member variable for keeping the instance of String Entry4
     */
    private static final String LOG_CONSTANT_ENTRY_FOUR = "Entry4";

    /**
     * Member variable for keeping the instance of VehicleFuncServiceManager
     */
    private VehicleFuncServiceManager mVehicleFuncServiceManager = VehicleFuncServiceManager.getInstance();

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    private RadioFrameworkInterface mRadioFrameWorkInterface;

    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    private SourceNotifications mSourceNotifications;


    /**
     * Member variable for keeping the instance of ProfileManager class.
     */
    private ProfileManager mProfileManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for RadioSettingsManager.
     */
    private RadioSettingsManager() {
        mRadioFrameWorkInterface = RadioFrameworkInterface.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static synchronized RadioSettingsManager getRadioSettingsManager() {
        TraceLog.entryLog();
        if (sRadioSettingsManager == null) {
            sRadioSettingsManager = new RadioSettingsManager();
        }
        TraceLog.exitLog();
        return sRadioSettingsManager;
    }

    /**
     * @brief Initialize the class during start up
     * @param context : Application context
     */
    public void init(Context context) {
        TraceLog.entryLog();
        Context mContext;
        if (mLogUtility != null) {
            mLogUtility.info(RadioServiceDabLogIds.RSM_INIT);
        }
        mVehicleFuncServiceManager.initVfSettings();
        mProfileManager = ProfileManager.getProfileManagerInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio traffic announcement clicked status
     * @param status    : Checked status
     */
    public void setRadioTrafficAnnouncement(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_TRAFFIC_ANNOUNCEMENT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioTrafficAnnouncement to VF: " + status);
        mVehicleFuncServiceManager.setRadioTrafficAnnouncement(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab announcement clicked status
     * @param status Checked status
     */
    public void setRadioDabAnnouncement(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_DAB_ANNOUNCEMENT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabAnnouncement to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabAnnouncement(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Alternative frequency clicked status
     * @param status Checked status
     */
    public void setRadioAlternativeFrequency(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_ALTERNATIVE_FREQUENCY,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioAlternativeFrequency to VF: " + status);
        mVehicleFuncServiceManager.setRadioAlternativeFrequency(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Regional clicked status
     * @param status Checked status
     */
    public void setRadioRegional(int status)  {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_REGIONAL,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioRegional to VF: " + status);
        mVehicleFuncServiceManager.setRadioRegional(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Alarm status
     * @param status Checked status
     */
    public void setRadioDabAlarm(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_DAB_ALARM,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabAlarm to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabAlarm(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Event Announcement status
     * @param status Checked status
     */
    public void setRadioDabEventAnnouncement(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_DAB_EVENT_ANNOUNCEMENT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabEventAnnouncement to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabEventAnnouncement(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Financial Report status
     * @param status Checked status
     */
    public void setRadioDabFinancialReport(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_FINANCIAL_REPORT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabFinancialReport to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabFinancialReport(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab News Flash status
     * @param status Checked status
     */
    public void setRadioDabNewsFlash(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_NEWS_FLASH,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabNewsFlash to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabNewsFlash(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Program Information status
     * @param status Checked status
     */
    public void setRadioDabProgramInformation(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_PROGRAM_INFO,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabProgramInformation to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabProgramInformation(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set radioSetup
     */
    public void setRadioSetup() throws RemoteException {
        TraceLog.entryLog();
        mVehicleFuncServiceManager.setRadioSetupListItem();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Special Event status
     * @param status Checked status
     */
    public void setRadioDabSpecialEvent(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_SPECIAL_EVENT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabSpecialEvent to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabSpecialEvent(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Sport Report status
     * @param status Checked status
     */
    public void setRadioDabSportReport(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_SPORT_REPORT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabSportReport to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabSportReport(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Transport Flash status
     * @param status Checked status
     */
    public void setRadioDabTransportFlash(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_TRANSPORT_FLASH,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabTransportFlash to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabTransportFlash(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Warning Announcement status
     * @param status Checked status
     */
    public void setRadioDabWarningAnnouncement(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_WARNING_ANNOUNCEMENT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabWarningAnnouncement to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabWarningAnnouncement(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Weather Flash status
     * @param status Checked status
     */
    public void setRadioDabWeatherFlash(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_WEATHER_FLASH,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabWeatherFlash to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabWeatherFlash(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Road Traffic Flash status
     * @param status Checked status
     */
    public void setRadioDabRoadTrafficFlash(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_ROADTRAFFIC_FLASH,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabRoadTrafficFlash to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabTrafficFlashFlash(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set radio emergency alarm status.
     * @param status Checked status
     */
    public void setRadioEmergencyAlarm(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_EMERGENCY_ALARM,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioEmergencyAlarm to VF: " + status);
        mVehicleFuncServiceManager.setRadioEmergencyAlarm(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Select All status
     * @param status Checked status
     */
    public void setRadioDabSelectAll(int status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_SELECT_ALL,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabSelectAll to VF: " + status);
        mVehicleFuncServiceManager.setRadioDabSelectAll(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update traffic announcement status
     * @param value Checked status
     */
    public void updateTrafficAnnouncementStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_UPDATE_TRAFFIC_ANNOUNCEMENT,
                value);
        TraceLog.log(Log.INFO, TAG, "updateTrafficAnnouncementStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
                        RadioConstants.ONE_VALUE);
        AnnouncementSettingInfo settingInfoDabAllAnnouncement = new AnnouncementSettingInfo();
        settingInfoDabAllAnnouncement.setType(RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT);
        settingInfoDabAllAnnouncement.setAutoInterrupt(false);
        AnnouncementSettingInfo settingInfoTrafficAnnouncement = new AnnouncementSettingInfo();
        settingInfoTrafficAnnouncement.setType(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
        settingInfoTrafficAnnouncement.setAutoInterrupt(false);
        if (SettingsValueConstants.getInstance().getSettings()
                .get(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES) == ONE_VALUE) {
            settingInfoDabAllAnnouncement.setPriority(DAB_ANNOUNCEMENT_ENABLE);
        } else if (SettingsValueConstants.getInstance().getSettings()
                .get(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES) == ZERO_VALUE) {
            settingInfoDabAllAnnouncement.setPriority(DAB_ANNOUNCEMENT_DISABLE);
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "In else case,invalid type");
        }
        if (value == ONE_VALUE) {
            settingInfoTrafficAnnouncement.setPriority(TRAFFIC_ENABLE);
        } else {
            settingInfoTrafficAnnouncement.setPriority(TRAFFIC_DISABLE);
        }
        List<AnnouncementSettingInfo> settingInfoList = new ArrayList<>();
        settingInfoList.add(settingInfoDabAllAnnouncement);
        settingInfoList.add(settingInfoTrafficAnnouncement);
        try {
            RadioServiceManager.getRadioServiceManagerInstance().setAnnouncementType(settingInfoList, ZERO_VALUE);
            setRadioTrafficAnnouncement(value);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateTrafficAnnouncementStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear all announcement based on status value.
     * @param value Checked status
     */
    public void clearAnnouncement(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_CLEAR_ANNOUNCEMENT,
                value);
        TraceLog.log(Log.INFO, TAG, "clearAnnouncement value " + value);
        if (value == ZERO_VALUE) {
            AnnouncementSettingInfo settingInfoDabAllAnnouncement = new AnnouncementSettingInfo();
            settingInfoDabAllAnnouncement.setType(RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT);
            settingInfoDabAllAnnouncement.setAutoInterrupt(false);
            AnnouncementSettingInfo settingInfoTrafficAnnouncement = new AnnouncementSettingInfo();
            settingInfoTrafficAnnouncement.setType(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
            settingInfoTrafficAnnouncement.setAutoInterrupt(false);
            if (SettingsValueConstants.getInstance().getSettings()
                    .get(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES) == ONE_VALUE) {
                settingInfoDabAllAnnouncement.setPriority(DAB_ANNOUNCEMENT_ENABLE_BACK_BUTTON);
            } else if (SettingsValueConstants.getInstance().getSettings()
                    .get(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES) == ZERO_VALUE) {
                settingInfoDabAllAnnouncement.setPriority(DAB_ANNOUNCEMENT_DISABLE_BACK_BUTTON);
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL,
                        "In else case,invalid settings value");
            }
            if (SettingsValueConstants.getInstance().getSettings()
                    .get(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES) == ONE_VALUE) {
                settingInfoTrafficAnnouncement.setPriority(TRAFFIC_ENABLE);
            } else {
                settingInfoTrafficAnnouncement.setPriority(TRAFFIC_DISABLE);
            }
            List<AnnouncementSettingInfo> settingInfoList = new ArrayList<>();
            settingInfoList.add(settingInfoDabAllAnnouncement);
            settingInfoList.add(settingInfoTrafficAnnouncement);
            RadioServiceManager.getRadioServiceManagerInstance().setAnnouncementType(settingInfoList, ONE_VALUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Dab announcement status
     * @param value Checked status
     */
    public void updateDabAnnouncementStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_DAB_ANNOUNCEMENT,
                value);
        TraceLog.log(Log.INFO, TAG, "updateDabAnnouncementStatus " + value);
        AnnouncementSettingInfo settingInfoDabAllAnnouncement = new AnnouncementSettingInfo();
        settingInfoDabAllAnnouncement.setType(RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT);
        settingInfoDabAllAnnouncement.setAutoInterrupt(false);
        AnnouncementSettingInfo settingInfoTrafficAnnouncement = new AnnouncementSettingInfo();
        settingInfoTrafficAnnouncement.setType(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
        settingInfoTrafficAnnouncement.setAutoInterrupt(false);
        if (value == ONE_VALUE) {
            settingInfoDabAllAnnouncement.setPriority(DAB_ANNOUNCEMENT_ENABLE);
        } else if (value == ZERO_VALUE) {
            settingInfoDabAllAnnouncement.setPriority(DAB_ANNOUNCEMENT_DISABLE);
        } else {
            mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL,
                    "In else case,invalid settings value");
        }
        if (SettingsValueConstants.getInstance().getSettings()
                .get(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES) == ONE_VALUE) {
            settingInfoTrafficAnnouncement.setPriority(TRAFFIC_ENABLE);
        } else {
            settingInfoTrafficAnnouncement.setPriority(TRAFFIC_DISABLE);
        }
        List<AnnouncementSettingInfo> settingInfoList = new ArrayList<>();
        settingInfoList.add(settingInfoDabAllAnnouncement);
        settingInfoList.add(settingInfoTrafficAnnouncement);
        try {
            RadioServiceManager.getRadioServiceManagerInstance().setAnnouncementType(settingInfoList, ONE_VALUE);
            setRadioDabAnnouncement(value);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateDabAnnouncementStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Alternative Frequency status
     * @param value Checked status
     */
    public void updateAlternativeFrequencyStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_ALTERNATIVE_FREQUENCY,
                value);
        TraceLog.log(Log.INFO, TAG, "updateAlternativeFrequencyStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY, value);
        updateProfile();

        int resultAf = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        int resultRegional = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioFrameWorkInterface != null) {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                    "Cache :" + SettingsValueConstants.getInstance().getSettings());
            ArrayMap<Integer, Integer> settingsCashItems = SettingsValueConstants.getInstance().getSettings();
            if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_DISABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_DISABLE) {
                mLogUtility.info(RadioServiceDabLogIds.RSM_ALTERNATIVE_FREQUENCY_ENTRY,
                        LOG_CONSTANT_ENTRY);
                TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_ENTRY);
                resultAf = mRadioFrameWorkInterface.setAf(RadioConstants.AfType.AF_TYPE_OFF);
                resultRegional = mRadioFrameWorkInterface.setServiceFollowing(RadioConstants.ServiceLinkType
                        .SERVICELINK_TYPE_OFF);
            } else if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_ENABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_DISABLE) {
                mLogUtility.info(RadioServiceDabLogIds.RSM_ALTERNATIVE_FREQUENCY_ENTRY,
                        LOG_CONSTANT_ENTRY_TWO);
                TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_ENTRY_TWO);
                resultAf = mRadioFrameWorkInterface.setAf(RadioConstants.AfType.AF_TYPE_AF);
                resultRegional = mRadioFrameWorkInterface.setServiceFollowing(RadioConstants.ServiceLinkType
                        .SERVICELINK_TYPE_ON);
            } else if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_DISABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_ENABLE) {
                mLogUtility.info(RadioServiceDabLogIds.RSM_ALTERNATIVE_FREQUENCY_ENTRY,
                        LOG_CONSTANT_ENTRY_THREE);
                TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_ENTRY_THREE);
                resultAf = mRadioFrameWorkInterface.setAf(RadioConstants.AfType.AF_TYPE_REGION);
                resultRegional = mRadioFrameWorkInterface.setServiceFollowing(RadioConstants.ServiceLinkType
                        .SERVICELINK_TYPE_OFF);
            } else if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_ENABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_ENABLE) {
                mLogUtility.info(RadioServiceDabLogIds.RSM_ALTERNATIVE_FREQUENCY_ENTRY,
                        LOG_CONSTANT_ENTRY_FOUR);
                TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_ENTRY_FOUR);
                resultAf = mRadioFrameWorkInterface.setAf(RadioConstants.AfType.AF_TYPE_ON);
                resultRegional = mRadioFrameWorkInterface.setServiceFollowing(RadioConstants.ServiceLinkType
                        .SERVICELINK_TYPE_ON);
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL,
                        "In else,invalid settingsCashItems");
            }
            if (resultAf == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS
                    && resultRegional == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                mLogUtility.info(RadioServiceDabLogIds.RSM_ALTERNATIVE_FREQUENCY_ENTRY,
                        "SUCCESS");
                try {
                    TraceLog.log(Log.INFO, TAG, "VEHICLE NOTIFY  " + value);
                    setRadioAlternativeFrequency(value);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("updateAlternativeFrequencyStatus RemoteException", e);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Regional status
     * @param value Checked status
     */
    public void updateRegionalStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_REGIONAL,
                value);
        TraceLog.log(Log.INFO, TAG, "updateRegionalStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY, value);
        updateProfile();

        int resultAf = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        int resultRegional = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioFrameWorkInterface != null) {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG,
                    "Cache :" + SettingsValueConstants.getInstance().getSettings());
            ArrayMap<Integer, Integer> settingsCashItems = SettingsValueConstants.getInstance().getSettings();
            if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_DISABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_DISABLE) {
                mLogUtility.info(RadioServiceDabLogIds.RSM_REGIONAL_ENTRY,
                        LOG_CONSTANT_ENTRY);
                TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_ENTRY);
                resultAf = mRadioFrameWorkInterface.setAf(RadioConstants.AfType.AF_TYPE_OFF);
                resultRegional = mRadioFrameWorkInterface.setServiceFollowing(RadioConstants.ServiceLinkType
                        .SERVICELINK_TYPE_OFF);
            } else if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_ENABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_DISABLE) {
                mLogUtility.info(RadioServiceDabLogIds.RSM_REGIONAL_ENTRY,
                        LOG_CONSTANT_ENTRY_TWO);
                TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_ENTRY_TWO);
                resultAf = mRadioFrameWorkInterface.setAf(RadioConstants.AfType.AF_TYPE_AF);
                resultRegional = mRadioFrameWorkInterface.setServiceFollowing(RadioConstants.ServiceLinkType
                        .SERVICELINK_TYPE_ON);
            } else if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_DISABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_ENABLE) {
                mLogUtility.info(RadioServiceDabLogIds.RSM_REGIONAL_ENTRY,
                        LOG_CONSTANT_ENTRY_THREE);
                TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_ENTRY_THREE);
                resultAf = mRadioFrameWorkInterface.setAf(RadioConstants.AfType.AF_TYPE_REGION);
                resultRegional = mRadioFrameWorkInterface.setServiceFollowing(RadioConstants.ServiceLinkType
                        .SERVICELINK_TYPE_OFF);
            } else if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_ENABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_ENABLE) {
                mLogUtility.info(RadioServiceDabLogIds.RSM_REGIONAL_ENTRY,
                        LOG_CONSTANT_ENTRY_FOUR);
                TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_ENTRY_FOUR);
                resultAf = mRadioFrameWorkInterface.setAf(RadioConstants.AfType.AF_TYPE_ON);
                resultRegional = mRadioFrameWorkInterface.setServiceFollowing(RadioConstants.ServiceLinkType
                        .SERVICELINK_TYPE_ON);
            } else {
                mLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "Invalid settingsCashItems");
            }
            if (resultAf == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS
                    && resultRegional == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                mLogUtility.info(RadioServiceDabLogIds.RSM_REGIONAL_ENTRY,
                        "SUCCESS");
                TraceLog.log(Log.INFO, TAG, "VEHICLE NOTIFY  " + value);
                setRadioRegional(value);

            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update emergency alarm category
     * @param value Emergency alarm category value
     */
    public void updateEmergencyAlarmStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SET_UPDATE_EMERGENCY_ALARM,
                value);
        TraceLog.log(Log.INFO, TAG, "updateEmergencyAlarmStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES, value);
        List<AnnouncementSettingInfo> announcementSettingInfos
                = RadioServiceManager.getRadioServiceManagerInstance().getAnnouncementStatusFromCache(true);
        RadioServiceManager.getRadioServiceManagerInstance()
                .setAnnouncementType(announcementSettingInfos, RadioConstants.ONE_VALUE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Dab Alarm status
     * @param value Checked status
     */
    public void updateDabAlarmStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_DAB_ALARM,
                value);
        TraceLog.log(Log.INFO, TAG, "updateDabAlarmStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabAlarm(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateEventAnnouncementStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Event Announcement status
     * @param value Checked status
     */
    public void updateEventAnnouncementStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_EVENT_ANNOUNCEMENT,
                value);
        TraceLog.log(Log.INFO, TAG, "updateEventAnnouncementStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabEventAnnouncement(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateEventAnnouncementStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Financial Report status
     * @param value Checked status
     */
    public void updateFinancialReportStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_FINANCIAL_REPORT,
                value);
        TraceLog.log(Log.INFO, TAG, "updateFinancialReportStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabFinancialReport(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateFinancialReportStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update News Flash status
     * @param value Checked status
     */
    public void updateNewsFlashStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_NEWS_FLASH,
                value);
        TraceLog.log(Log.INFO, TAG, "updateNewsFlashStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabNewsFlash(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateNewsFlashStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Program Information status
     * @param value Checked status
     */
    public void updateDabProgramInformationStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_PROGRAM_INFO,
                value);
        TraceLog.log(Log.INFO, TAG, "updateDabProgramInformationStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabProgramInformation(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateDabProgramInformationStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Special Event status
     * @param value Checked status
     */
    public void updateDabSpecialEventStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_SPECIAL_EVENT,
                value);
        TraceLog.log(Log.INFO, TAG, "updateDabSpecialEventStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabSpecialEvent(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateDabSpecialEventStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method is used to update Profile Db.
     */
    public void updateProfile() {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_PROFILE);
        if (mProfileManager != null) {
            try {
                String radioSettingSting = mProfileManager.createRadioSettingsJsonData(SettingsValueConstants
                        .getInstance().getSettings());
                TraceLog.log(Log.INFO, TAG, "radioSettingSting " + radioSettingSting);
                TraceLog.log(Log.INFO, TAG, "CACHE " + SettingsValueConstants.getInstance().getSettings());
                if (radioSettingSting != null) {
                    mProfileManager.saveRadioSettingsData(radioSettingSting);
                }
            } catch (JSONException e) {
                TraceLog.exceptionLog("updateDabSpecialEventStatus JSONException", e);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updateProfile  mProfileManager is NULL ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Sports Report status
     * @param value Checked status
     */
    public void updateSportsReportStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_SPORT_REPORT,
                value);
        TraceLog.log(Log.INFO, TAG, "updateSportsReportStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabSportReport(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateSportsReportStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Transport flash status
     * @param value Checked status
     */
    public void updateTransportFlashStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_TRANSPORT_FLASH,
                value);
        TraceLog.log(Log.INFO, TAG, "updateTransportFlashStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabTransportFlash(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateTransportFlashStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Weather Flash status
     * @param value Checked status
     */
    public void updateWeatherFlashStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_WEATHER_FLASH,
                value);
        TraceLog.log(Log.INFO, TAG, "updateWeatherFlashStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabWeatherFlash(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateWeatherFlashStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update SlideShow settings
     * @param type Slide show settings type
     */
    public void setDisplayImageType(int type) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_DAB_SLIDE_SHOW_SETTINGS_TYPE,
                type);
        TraceLog.log(Log.INFO, TAG, "RSM setDisplayImageType " + type);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES, type);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_AVAILABILITY, ONE_VALUE);
        try {
            updateProfile();
            setDabSlideShowSettingStatus(type);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateRoadTrafficFlashStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Road Traffic Flash status
     * @param value Checked status
     */
    public void updateRoadTrafficFlashStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_ROAD_TRAFFIC_FLASH,
                value);
        TraceLog.log(Log.INFO, TAG, "updateRoadTrafficFlashStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabRoadTrafficFlash(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateRoadTrafficFlashStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Update settings listItem state
     * @param value Checked status
     */
    public void updateSettingsListItemState(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_SETTING_LIST_STATE,
                value);
        TraceLog.log(Log.INFO, TAG, "updateSelectButtonStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY, RadioConstants.ONE_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY, RadioConstants.ONE_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY, RadioConstants.ONE_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY, RadioConstants.ONE_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY, RadioConstants.ONE_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);
        try {
            updateProfile();
            setRadioDabSelectAll(value);
            setRadioDabAlarm(value);
            setRadioDabEventAnnouncement(value);
            setRadioDabFinancialReport(value);
            setRadioDabNewsFlash(value);
            setRadioDabProgramInformation(value);
            setRadioDabSpecialEvent(value);
            setRadioDabSportReport(value);
            setRadioDabTransportFlash(value);
            setRadioDabWarningAnnouncement(value);
            setRadioDabWeatherFlash(value);
            setRadioDabRoadTrafficFlash(value);
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateSelectButtonStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update Warning announcement status
     * @param value Checked status
     */
    public void updateWarningAnnouncementStatus(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_WARNING_ANNOUNCEMENT,
                value);
        TraceLog.log(Log.INFO, TAG, "updateWarningAnnouncementStatus " + value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES, value);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY, value);
        try {
            updateProfile();
            setRadioDabWarningAnnouncement(value);
            setSelectAll();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("updateWarningAnnouncementStatus RemoteException", e);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set status of Select all in vehicle.
     */
    public void setSelectAll() {
        TraceLog.entryLog();
        ArrayMap<Integer, Integer> cacheData = SettingsValueConstants.getInstance().getSettings();
        int count = ONE_VALUE;

        if (cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES) == ZERO_VALUE
                || cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES) == ZERO_VALUE
                || cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES) == ZERO_VALUE
                || cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES) == ZERO_VALUE
                || cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES) == ZERO_VALUE
                || cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES) == ZERO_VALUE
                || cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES) == ZERO_VALUE
                || cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES) == ZERO_VALUE
                || cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES) == ZERO_VALUE
                || cacheData.get(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES) == ZERO_VALUE) {
            count = ZERO_VALUE;
        }
        mLogUtility.info(RadioServiceDabLogIds.RSM_SELECT_ALL,
                count);
        if (count == ZERO_VALUE) {
            SettingsValueConstants.getInstance().getSettings().put(SysInterfaceConstant.Kind
                    .RADIO_DAB_SELECT_ALL_RES, ZERO_VALUE);
            mVehicleFuncServiceManager.setRadioDabSelectAll(ZERO_VALUE);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Select all value : " + count);
        } else {
            SettingsValueConstants.getInstance().getSettings().put(SysInterfaceConstant.Kind
                    .RADIO_DAB_SELECT_ALL_RES, ONE_VALUE);
            mVehicleFuncServiceManager.setRadioDabSelectAll(ONE_VALUE);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Select all value : " + count);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update on dab announcement category
     * @param value Dab announcement category value
     */
    public void updateDabAnnouncemntCategory(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_DAB_ANNOUNCEMENT_CATEGORY,
                value);
        TraceLog.log(Log.INFO, TAG, "updateDabAnnouncemntCategory " + value);
        if (value == RadioConstants.ZERO_VALUE) {
            RadioServiceManager.getRadioServiceManagerInstance().notifyFrameworkRadioSettings();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the time format.
     * @param timeFormat : time format.
     */
    public void updateTimeFormat(int timeFormat) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_UPDATE_TIME_FORMAT, timeFormat);
        RadioCommonInfo.getInstance().setTimeFormat(timeFormat);
        mSourceNotifications.onTimeFormatChanged(timeFormat);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to set sourceNotifications
     * @param  sourceNotifications : instance of SourceNotifications
     */
    public void setSourceNotifications(SourceNotifications sourceNotifications) {
        mSourceNotifications = sourceNotifications;
    }

    /**
     * @brief  This method is to set alternative frequency type
     * @param  afType : Integer value representing alternative frequency type (ON/OFF)
     */
    public void setAfStatusForHmi(int afType) {
        TraceLog.entryLog();
        mSourceNotifications.onAfStatusChanged(afType);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is to set Slide show settings type
     * @param  type : Integer value representing Slide show settings
     */
    public void notifySlideShowSettingsToHmi(int type) {
        TraceLog.entryLog();
        mSourceNotifications.onDisplayImageTypeChanged(type);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Slide show Settings status
     * @param type Checked status
     */
    public void setDabSlideShowSettingStatus(int type) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.RSM_DAB_SLIDE_SHOW_SETTINGS_TYPE_PASS_TO_VF,
                type);
        TraceLog.log(Log.INFO, TAG, "setDabSlideShowSettingStatus to VF: " + type);
        mVehicleFuncServiceManager.setDisplayImageTypeToVf(type);
        TraceLog.exitLog();
    }
}

/**
 * @file        VehicleFuncServiceManager.java
 * @brief       This class handle the communication with vehicle function service
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction;

import static com.mitsubishielectric.ahu.appservice.radioservice.data.settings.RadioSettingsManager.getRadioSettingsManager;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceDabLogIds;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.IpcRadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SettingsValueConstants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class is responsible for communication with vehicle function service.
 */
public class VehicleFuncServiceManager {

    /**
     * Member variable for keeping the instance of VehicleFuncServiceManager
     */
    private static VehicleFuncServiceManager sVhServiceManager;

    /**
     * Instance of ISystemSettingServiceInterface
     */
    private ISystemSettingServiceInterface mSystemSettingServiceInterface = null;

    /**
     * Member variable for keeping the context
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for storing IVehicleFuncListener object.
     */
    private IVehicleFuncListener mVehicleFuncListener;

    /**
     * Member variable to store object of IProjectionDeviceManagerCallbacks stub
     */
    private ISystemSettingServiceListener mSystemSettingServiceListener =
            new ISystemSettingServiceListener.Stub() {
        /**
         * @brief Device manager notification for audio settings
         * @param kind  : settings kind
         * @param value : settings value
         */
        @Override
        public void notifyStatus(int kind, int value) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_NOTIFY_STATUS,
                    value);
            mLogUtility.info(RadioServiceDabLogIds.DAB_VF_KIND_CONSTANT,
                    kind);
            switch (kind) {
                case SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ:
                    notifyRadioTrafficAnnouncementSettings(value);
                    IpcRadioServiceManager.getInstance().notifyAudioStatustoIpc();
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_REQ:
                    notifyDabAnnouncementSettings(value);
                    IpcRadioServiceManager.getInstance().notifyAudioStatustoIpc();
                    break;
                case SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ:
                    notifyAlternativefrequencySettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_REGIONAL_REQ:
                    notifyRegionalSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_ALARM_REQ:
                    notifyDabAlarm(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ:
                    notifyEventAnnouncementSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_REQ:
                    notifyFinancialReportSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_REQ:
                    notifyNewsFlashSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ:
                    notifyProgramInformationSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_REQ:
                    notifySpecialEventSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_REQ:
                    notifySportsReportSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_REQ:
                    notifyTransportFlashSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ:
                    notifyWarningAnnouncementSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_REQ:
                    notifyWeatherFlashSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ:
                    notifyRoadTrafficFlashSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ:
                    notifySelectAllSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES:
                    notifyDabAnnouncementCategory(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_SET_UP:
                    notifyRadioSetup(value);
                    break;
                case SysInterfaceConstant.Kind.FORMAT_12_24:
                    notifyTimeFormat(value);
                    break;
                case SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY:
                    mLogUtility.info(RadioServiceDabLogIds.DAB_VF_NOTIFY_READY_STATUS,
                            "Ready status");
                    setRadioSetupListItem();
                    RadioServiceManager.getRadioServiceManagerInstance().notifyVehicleModule();
                    break;
                case SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_REQ:
                    notifyEmergencyAlarmSettings(value);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_REQ:
                    notifySlideShowSettings(value);
                    break;
                default:
                    TraceLog.log(Log.INFO, RadioConstants.TAG, "Default execution ");
                    break;
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Service connected callback
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {
        /**
         * @brief Method used for service connection
         * @param name : component name.
         * @param service : IBinder  Service instance.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            mSystemSettingServiceInterface = ISystemSettingServiceInterface.Stub.asInterface(service);
            if (mVehicleFuncListener != null) {
                mVehicleFuncListener.notifyServiceConnected();
                if (mLogUtility != null) {
                    mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SERVICE_CONNECTED);
                }
            }
            setRadioSetupListItem();
            RadioServiceManager.getRadioServiceManagerInstance().notifyVehicleModule();
            TraceLog.exitLog();
        }

        /**
         * Method used for service disconnection
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            try {
                if (mSystemSettingServiceInterface != null) {
                    int[] kindValues = RadioCommonInfo.getInstance().radioSettingsKindConstants();
                    for (int kindConstant : kindValues) {
                        TraceLog.log(Log.INFO, TAG, "radio_setting_unsubscribe_kind_const" + kindConstant);
                        mSystemSettingServiceInterface.unsubscribeSystemSettingsListener(
                                kindConstant, mSystemSettingServiceListener);
                    }
                    mSystemSettingServiceInterface = null;
                    if (mLogUtility != null) {
                        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SERVICE_DISCONNECTED);
                        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SETTINGS_UNSUBSCRIBED);
                    }
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("Service interface not found", remoteException);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief private constructor for initialization.
     */
    public VehicleFuncServiceManager() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Select All status
     * @param value : Select all status
     */
    public void notifySelectAllSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_SELECT_ALL_STATUS,
                value);
        TraceLog.log(Log.INFO, TAG, "notifySelectAllSettings " + value);
        getRadioSettingsManager().updateSettingsListItemState(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify dab announcement clicked
     * @param value : Dab announcement category value
     */
    public void notifyDabAnnouncementCategory(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_DAB_ANNOUNCEMENT_CATEGORY,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyDabAnnouncementCategory " + value);
        getRadioSettingsManager().updateDabAnnouncemntCategory(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Weather Flash status
     * @param value : Weather flash status
     */
    public void notifyWeatherFlashSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_WEATHER_FLASH,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyWeatherFlashSettings " + value);
        getRadioSettingsManager().updateWeatherFlashStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Road Traffic Flash status
     * @param value : Road Traffic flash status
     */
    public void notifyRoadTrafficFlashSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_TRAFFIC_FLASH,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyRoadTrafficFlashSettings " + value);
        getRadioSettingsManager().updateRoadTrafficFlashStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Warning Announcement status
     * @param value : Warning Announcement status
     */
    public void notifyWarningAnnouncementSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_WARNING_ANNOUNCEMENT,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyWarningAnnouncementSettings " + value);
        getRadioSettingsManager().updateWarningAnnouncementStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Transport Flash status
     * @param value : Transport flash status
     */
    public void notifyTransportFlashSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_TRANSPORT_FLASH,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyTransportFlashSettings " + value);
        getRadioSettingsManager().updateTransportFlashStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Sports Report status
     * @param value : Sports Report status
     */
    public void notifySportsReportSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_SPORTS_REPORT,
                value);
        TraceLog.log(Log.INFO, TAG, "notifySportsReportSettings " + value);
        getRadioSettingsManager().updateSportsReportStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Special Event status
     * @param value : Special Event status
     */
    public void notifySpecialEventSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_SPECIAL_EVENT,
                value);
        TraceLog.log(Log.INFO, TAG, "notifySpecialEventSettings " + value);
        getRadioSettingsManager().updateDabSpecialEventStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Program Information status
     * @param value : Program Information status
     */
    public void notifyProgramInformationSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_PROGRAM_INFORMATION,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyProgramInformationSettings " + value);
        getRadioSettingsManager().updateDabProgramInformationStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save News Flash status
     * @param value : News Flash status
     */
    public void notifyNewsFlashSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_NEWS_FLASH,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyNewsFlashSettings " + value);
        getRadioSettingsManager().updateNewsFlashStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Financial Report status
     * @param value : Financial Report status
     */
    public void notifyFinancialReportSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_FINANCIAL_REPORT,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyFinancialReportSettings " + value);
        getRadioSettingsManager().updateFinancialReportStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Dab Alarm status
     * @param value : Dab Alarm status
     */
    public void notifyDabAlarm(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_DAB_ALARM,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyDabAlarm " + value);
        getRadioSettingsManager().updateDabAlarmStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Event Announcement status
     * @param value : Event Announcement status
     */
    public void notifyEventAnnouncementSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_EVENT_ANNOUNCEMENT,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyEventAnnouncementSettings " + value);
        getRadioSettingsManager().updateEventAnnouncementStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Regional status
     * @param value : Regional status
     */
    public void notifyRegionalSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_REGIONAL,
                value);
        getRadioSettingsManager().updateRegionalStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save AlternativeFrequency status
     * @param value : AlternativeFrequency status
     */
    public void notifyAlternativefrequencySettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_ALTERNATIVE_FREQUENCY,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyAlternativefrequencySettings " + value);
        getRadioSettingsManager().setAfStatusForHmi(value);
        getRadioSettingsManager().updateAlternativeFrequencyStatus(value);
        RadioFrameworkInterface.getInstance().onStationListUpdated();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Traffic announcement status
     * @param value : Traffic announcement status
     */
    public void notifyRadioTrafficAnnouncementSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_TRAFFIC_ANNOUNCEMENT,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyRadioTrafficAnnouncementSettings " + value);
        getRadioSettingsManager().updateTrafficAnnouncementStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save Dab announcement status
     * @param value : Traffic announcement status
     */
    public void notifyDabAnnouncementSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_DAB_ANNOUNCEMENT,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyDabAnnouncementSettings " + value);
        getRadioSettingsManager().updateDabAnnouncementStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save emergency alarm status.
     * @param value : Emergency alarm status.
     */
    public void notifyEmergencyAlarmSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_EMERGENCY_ALARM,
                value);
        TraceLog.log(Log.INFO, TAG, "notifyEmergencyAlarmSettings " + value);
        getRadioSettingsManager().updateEmergencyAlarmStatus(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to SlideShow Display Type.
     * @param value : SlideShow Display Type..
     */
    public void notifySlideShowSettings(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.DAB_SLIDE_SHOW_SETTINGS_TYPE,
                value);
        TraceLog.log(Log.INFO, TAG, "notifySlideShowSettings " + value);
        getRadioSettingsManager().notifySlideShowSettingsToHmi(value);
        getRadioSettingsManager().setDisplayImageType(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method get called when exit from Radio setup from VH.
     * @param value : Status value from VH
     */
    public void notifyRadioSetup(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_RADIO_SETUP,
                value);
        getRadioSettingsManager().clearAnnouncement(value);
        TraceLog.exitLog();
    }

    /**
     * @brief Method get called when time format changes from VH.
     * @param value : time format value from VH.
     */
    public void notifyTimeFormat(int value) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VF_RADIO_TIME_FORMAT, value);
        getRadioSettingsManager().updateTimeFormat(value);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get time format from Vf service.
     * @return int : time format.
     */
    public int getTimeFormat() {
        TraceLog.entryLog();
        int timeFormat = RadioConstants.TimeFormat.TIME_FORMAT_12;
        try {
            timeFormat = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.FORMAT_12_24);
            RadioCommonInfo.getInstance().setTimeFormat(timeFormat);
            TraceLog.log(Log.INFO, TAG, "getTimeFormat from VF: " + timeFormat);
            mLogUtility.info(RadioServiceDabLogIds.VF_RADIO_GET_TIME_FORMAT, timeFormat);
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("VF radio getTimeFormat RemoteException", remoteException);
            mLogUtility.warn(RadioServiceDabLogIds.VF_RADIO_GET_TIME_FORMAT_EXCEPTION,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
        return timeFormat;
    }

    /**
     * @brief Method to return object for singleton class
     * @return Class object
     */
    public static synchronized VehicleFuncServiceManager getInstance() {
        TraceLog.entryLog();
        if (sVhServiceManager == null) {
            sVhServiceManager = new VehicleFuncServiceManager();
        }
        TraceLog.exitLog();
        return sVhServiceManager;
    }

    /**
     * @brief Initialize the class during start up
     * @param context : Application context
     */
    public void init(Context context, IVehicleFuncListener vfListener) {
        TraceLog.entryLog();
        if (mLogUtility != null) {
            mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_INIT);
        }
        mContext = context;
        mVehicleFuncListener = vfListener;
        bindService();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize Vehicle function related settings
     */
    public void initVfSettings() {
        TraceLog.entryLog();
        try {
            if (mLogUtility != null) {
                mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SETTING);
            }
            int[] kindValues = RadioCommonInfo.getInstance().radioSettingsKindConstants();
            for (int kindConstant : kindValues) {
                TraceLog.log(Log.INFO, TAG, "radio_setting_subscribe_kind_const" + kindConstant);
                mSystemSettingServiceInterface.subscribeSystemSettingsListener(
                        kindConstant, mSystemSettingServiceListener);
            }
            if (mLogUtility != null) {
                mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SETTINGS_SUBSCRIBED);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("Service interface not found", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio traffic announcement clicked status
     * @param status Checked status
     */
    public void setRadioTrafficAnnouncement(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_TRAFFIC_ANNOUNCEMENT,
                status);
        try {
            if (mSystemSettingServiceInterface != null) {
                TraceLog.log(Log.INFO, TAG, "setRadioTrafficAnnouncement to VF: " + status);
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_TRAFFIC_ANNOUNCEMENT_RES, status);
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioTrafficAnnouncement RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab announcement clicked status
     * @param status Checked status
     */
    public void setRadioDabAnnouncement(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_DAB_ANNOUNCEMENT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabAnnouncement to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_ANNOUNCEMENT_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    TraceLog.log(Log.INFO, TAG, "setRadioDabAnnouncement WITH DAB ANNOUNCEMENT");
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    TraceLog.log(Log.INFO, TAG, "setRadioDabAnnouncement NO DAB ANNOUNCEMENT");
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabAnnouncement RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Alternative frequency clicked status
     * @param status : Checked status
     */
    public void setRadioAlternativeFrequency(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_ALTERNATIVE_FREQUENCY,
                status);
        try {
            if (mSystemSettingServiceInterface != null) {
                TraceLog.log(Log.INFO, TAG, "setRadioAlternativeFrequency to VF: " + status);
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_ALTERNATIVE_FREQUENCY_RES, status);
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY, RadioConstants.ONE_VALUE);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioAlternativeFrequency RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Regional clicked status
     * @param status Checked status
     */
    public void setRadioRegional(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_REGIONAL,
                status);
        try {
            if (mSystemSettingServiceInterface != null) {
                TraceLog.log(Log.INFO, TAG, "setRadioRegional to VF: " + status);
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_REGIONAL_RES, status);
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_REGIONAL_AVAILABILITY, RadioConstants.ONE_VALUE);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioRegional RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Event Announcement status
     * @param status Checked status
     */
    public void setRadioDabEventAnnouncement(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_DAB_EVENT_ANNOUNCEMENT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabEventAnnouncement to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_EVENT_ANNOUNCEMENT_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabEventAnnouncement RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Alarm status
     * @param status Checked status
     */
    public void setRadioDabAlarm(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_DAB_ALARM,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabAlarm to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_ALARM_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_ALARM_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_ALARM_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabAlarm RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Financial Report status
     * @param status Checked status
     */
    public void setRadioDabFinancialReport(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_DAB_FINANCIAL_REPORT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabFinancialReport to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_FINANCIAL_REPORT_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabFinancialReport RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab News Flash status
     * @param status Checked status
     */
    public void setRadioDabNewsFlash(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_DAB_NEWS_FLASH,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabNewsFlash to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_NEWS_FLASH_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_NEWS_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_NEWS_FLASH_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabNewsFlash RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Program Information status
     * @param status Checked status
     */
    public void setRadioDabProgramInformation(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_PROGRAM_INFORMATION,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabProgramInformation to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_PROGRAM_INFORMATION_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabProgramInformation RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Special Event status
     * @param status Checked status
     */
    public void setRadioDabSpecialEvent(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_SPECIAL_EVENT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabSpecialEvent to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_SPECIAL_EVENT_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_SPECIAL_EVENT_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_SPECIAL_EVENT_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabSpecialEvent RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Sport Report status
     * @param status Checked status
     */
    public void setRadioDabSportReport(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_SPORT_REPORT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabSportReport to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_SPORT_REPORT_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_SPORT_REPORT_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_SPORT_REPORT_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabSportReport RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Transport Flash status
     * @param status Checked status
     */
    public void setRadioDabTransportFlash(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_TRANSPORT_FLASH,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabTransportFlash to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_TRANSPORT_FLASH_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabTransportFlash RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Warning Announcement status
     * @param status Checked status
     */
    public void setRadioDabWarningAnnouncement(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_WARNING_ANNOUNCEMENT,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabWarningAnnouncement to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_WARNING_ANNOUNCEMENT_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabWarningAnnouncement RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Weather Flash status
     * @param status Checked status
     */
    public void setRadioDabWeatherFlash(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_WEATHER_FLASH,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabWeatherFlash to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_WEATHER_FLASH_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_WEATHER_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_WEATHER_FLASH_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabWeatherFlash RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Radio Traffic Flash status
     * @param status Checked status
     */
    public void setRadioDabTrafficFlashFlash(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_TRAFFIC_FLASH,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabTrafficFlashFlash to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_ROAD_TRAFFIC_FLASH_RES, status);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabTrafficFlashFlash RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set radio emergency alarm status.
     * @param status Checked status.
     */
    public void setRadioEmergencyAlarm(int status) {
        TraceLog.entryLog();
        int availability = SettingsValueConstants.getInstance()
                .getSettings().get(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY);
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_EMERGENCY_ALARM_STATUS_AVAILABILITY,
                new Integer[]{status, availability});
        TraceLog.log(Log.INFO, TAG, "setRadioEmergencyAlarm to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_EMERGENCY_ALARM_RES, status);
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_EMERGENCY_ALARM_AVAILABILITY, availability);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioEmergencyAlarm RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Dab Select All status
     * @param status Checked status
     */
    public void setRadioDabSelectAll(int status) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_SET_SELECT_ALL,
                status);
        TraceLog.log(Log.INFO, TAG, "setRadioDabSelectAll to VF: " + status);
        try {
            if (mSystemSettingServiceInterface != null) {
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_SELECT_ALL_RES, status);
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setRadioDabSelectAll RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Slide Show Settings type
     * @param type  : Checked settings type
     */
    public void setDisplayImageTypeToVf(int type) {
        TraceLog.entryLog();
        mLogUtility.info(RadioServiceDabLogIds.VFSM_DAB_SLIDE_SHOW_SETTINGS_TYPE_PASS_TO_VF,
                type);
        try {
            if (mSystemSettingServiceInterface != null) {
                TraceLog.log(Log.INFO, TAG, "setDisplayImageType to VF: " + type);
                mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                        .RADIO_DAB_SLIDESHOW_RES, type);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_SLIDESHOW_AVAILABILITY, RadioConstants.ONE_VALUE);
                } else {
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_DAB_SLIDESHOW_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            }
        } catch (RemoteException remoteException) {
            TraceLog.exceptionLog("setDisplayImageTypeToVF RemoteException", remoteException);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Radio Setup status.
     */
    public void setRadioSetupListItem() {
        TraceLog.entryLog();
        if (RadioCommonInfo.getInstance().getIsRadioSetupSupported()) {
            try {
                TraceLog.log(Log.INFO, TAG, "mSystemSettingServiceInterface" + mSystemSettingServiceInterface);
                if (mSystemSettingServiceInterface != null) {
                    mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_LIST_ID,
                            RadioConstants.ONE_VALUE);
                    TraceLog.log(Log.INFO, TAG, "setRadioSetupListItem to VF: Europe");
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_SET_UP_AVAILABILITY, RadioConstants.ONE_VALUE);
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("setRadioSetupListItem RemoteException", remoteException);
            }
        } else {
            try {
                TraceLog.log(Log.INFO, TAG, "mSystemSettingServiceInterface" + mSystemSettingServiceInterface);
                if (mSystemSettingServiceInterface != null) {
                    mLogUtility.info(RadioServiceDabLogIds.VHCL_RADIO_SETUP_LIST_ID,
                            RadioConstants.ZERO_VALUE);
                    TraceLog.log(Log.INFO, TAG, "setRadioSetupListItem to VF: Not Europe");
                    mSystemSettingServiceInterface.setStatus(SysInterfaceConstant.Kind
                            .RADIO_SET_UP_AVAILABILITY, RadioConstants.ZERO_VALUE);
                }
            } catch (RemoteException remoteException) {
                TraceLog.exceptionLog("setRadioSetupListItem RemoteException", remoteException);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method for binding Vehicle Function service.
     */
    private void bindService() {
        TraceLog.entryLog();
        if (mContext != null) {
            mLogUtility.info(RadioServiceDabLogIds.VHCL_VF_BIND_SERVICE);
            Intent vehicleServiceIntent = new Intent();
            vehicleServiceIntent.setClassName(SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME,
                    SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_PACKAGE_NAME
                            + SysInterfaceConstant.SYSTEM_SETTINGS_SERVICE_CLASS_NAME);
            if (mContext.bindService(vehicleServiceIntent, mServiceConnection, Context
                    .BIND_AUTO_CREATE)) {
                TraceLog.log(Log.DEBUG, Constants.TAG, "VF service binding success");
            } else {
                TraceLog.log(Log.DEBUG, Constants.TAG, "VF service binding failed");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * Listener interface to be implemented for onState change notifications
     */
    public interface IVehicleFuncListener {
        /**
         * @brief Function which will be invoked when service is connected
         */
        void notifyServiceConnected();
    }
}

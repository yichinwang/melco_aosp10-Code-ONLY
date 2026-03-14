/**
 * @file      PropertyCmdConstant.java
 * @brief     Contains property name corresponding with sub command .
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.provider.Settings;
import android.text.format.DateFormat;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * @brief  Contains property name corresponding with sub command
 */
public class PropertyCmdConstant implements IPropertyCmdConstant {

    /**
     * @brief Contains property name corresponding with sub command
     * @return HashMap: map list od property command.
     */
    @Override
    public HashMap<Integer, Integer> propertyCmdMapConstant() {

        entryLog();

        /**
         * @brief Member variable holds list of mapping data between property name and
         *        corresponding subcommand value
         */
        LinkedHashMap<Integer, Integer> map = new LinkedHashMap<>();

        map.put(SysInterfaceConstant.Kind.DISPLAY_MODE,
                VCpuCommands.SUBCMD_DISPLAY_MODE_SET_REQUEST);
        map.put(SysInterfaceConstant.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
                VCpuCommands.SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST);
        map.put(SysInterfaceConstant.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                VCpuCommands.SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST);
        map.put(SysInterfaceConstant.Kind.GEOLOCATION,
                VCpuCommands.CMD_TELEMATIC_SERVICE_SETUP_REQUEST);
        exitLog();
        return map;
    }


    /**
     * @brief Method to set the current time and hours to map with properties.
     * @param context : Reference to context.
     * @return dateTimeMap : Reference to Date and time map.
     */
    @Override
    public HashMap<Integer, Integer> dateAndTimeListConstant(Context context) {
        entryLog();

        HashMap<Integer, Integer> mDateTimeMap = new HashMap();

        Calendar calendar = Calendar.getInstance();
        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES,
                calendar.get(Calendar.MINUTE));
        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY,
                calendar.get(Calendar.DATE));
        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH,
                calendar.get(Calendar.MONTH));
        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR,
                calendar.get(Calendar.YEAR));
        if (DateFormat.is24HourFormat(context)) {
            mDateTimeMap.put(SysInterfaceConstant.Kind.FORMAT_12_24,
                    SysInterfaceConstant.DEFAULT_SETTING_VALUE_INDEX_SECOND);
            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS,
                    calendar.get(Calendar.HOUR_OF_DAY));
        } else {
            mDateTimeMap.put(SysInterfaceConstant.Kind.FORMAT_12_24,
                    SysInterfaceConstant.DEFAULT_SETTING_VALUE_INDEX_FIRST);
            if (calendar.get(Calendar.HOUR) == SysInterfaceConstant.INITIAL_VALUE) {
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS,
                        SysInterfaceConstant.TWELVE_HOURS_VALUE);
            } else {
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS,
                        calendar.get(Calendar.HOUR));
            }
        }
        mDateTimeMap.put(SysInterfaceConstant.Kind.TIME_CONVERSION,
                calendar.get(Calendar.AM_PM));
        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_SECONDS,
                calendar.get(Calendar.SECOND));
        mDateTimeMap.put(SysInterfaceConstant.Kind.SYNC_TIME_WITH_GPS,
                Settings.Global.getInt(context.getContentResolver(), Settings.Global.AUTO_TIME,
                        SystemSettingServiceConstant.INITIAL_VALUE_ONE));
        exitLog();
        return mDateTimeMap;
    }

    /**
     * @brief Method to get the phoneBluetooth setting list.
     * @return ArrayList : list of phoneBluetoothList.
     */
    @Override
    public ArrayList<Integer> phoneBluetoothConstant() {
        entryLog();
        ArrayList<Integer> mPhoneBluetoothList = new ArrayList<>();
        mPhoneBluetoothList.add(VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL);
        mPhoneBluetoothList.add(VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_MODE);
        mPhoneBluetoothList.add(VsmServiceInterfaceConstants.Kind.ENABLE_TWO_ACTIVE_PHONES);
        mPhoneBluetoothList.add(VsmServiceInterfaceConstants.Kind.SETTING_ECALL_STATUS);
        mPhoneBluetoothList.add(VsmServiceInterfaceConstants.Kind.SETTING_ECALL_NOT_AVAILABLE_POPUP);
        exitLog();
        return mPhoneBluetoothList;
    }

    /**
     * @brief Method to get the Audio setting list.
     * @return ArrayList : list of audioSettingsList.
     */
    @Override
    public ArrayList<Integer> audioSettingsConstant() {
        entryLog();
        ArrayList<Integer> mAudioSettingsList = new ArrayList<>();
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.BALANCE_FADE);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.EQUALIZER);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.SURROUND_SOUND);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.LOUDNESS);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.AUTO_PLAY);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE_AXIS_POINT);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE_AXIS_POINT);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.PROXI_AUX_AVAILABILITY);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.VOLUME_PHONE);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.VOLUME_VOICE);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.BALANCE);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.FADE);
        mAudioSettingsList.add(VsmServiceInterfaceConstants.Kind.SURROUND_SOUND_AVAILABILITY);
        exitLog();
        return mAudioSettingsList;
    }

    /**
     * @brief Method to get the Camera setting list.
     * @return ArrayList : list of mCameraSettingsList.
     */
    @Override
    public ArrayList<Integer> cameraSettingsConstant() {
        entryLog();
        ArrayList<Integer> mCameraSettingsList = new ArrayList<>();
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.SVC_DELAY);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL);
        mCameraSettingsList.add(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_REAR_DOOR);


        exitLog();
        return mCameraSettingsList;
    }

    /**
     * @brief Method to get the Radio Setup list.
     * @return ArrayList : list of mRadioSetupList.
     */
    public ArrayList<Integer> radioSetupConstant() {
        entryLog();
        ArrayList<Integer> mRadioSetupList = new ArrayList<>();
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_REGIONAL_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_SET_UP);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_REQ);
        exitLog();
        return mRadioSetupList;
    }

    /**
     * @brief Method to get the Radio Setup response list.
     * @return ArrayList : list of mRadioSetupList.
     */
    public ArrayList<Integer> radioSetupResponseConstant() {
        entryLog();
        ArrayList<Integer> mRadioSetupList = new ArrayList<>();
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES);
        mRadioSetupList.add(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES);
        exitLog();
        return mRadioSetupList;
    }

    /**
     * @brief Method to to hold the properties for System time and date.
     * @return dateTimeMap : Reference to Date and time map.
     */
    public HashMap<Integer, Integer> getSystemTimeDateConstant() {
        entryLog();

        HashMap<Integer, Integer> mGpsDateTimeMap = new HashMap();
        mGpsDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY,
                (int) SystemSettingServiceConstant.DEFAULT_DAY);
        mGpsDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH,
                SystemSettingServiceConstant.DEFAULT_MONTH + SystemSettingServiceConstant.INITIAL_VALUE_ONE);
        mGpsDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR,
                Util.getDefaultYear());
        mGpsDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS,
                SystemSettingServiceConstant.DEFAULT_HOUR);
        mGpsDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES,
                (int) SystemSettingServiceConstant.DEFAULT_MINUTE);
        mGpsDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_SECONDS,
                SystemSettingServiceConstant.DEFAULT_INT_VALUE);
        exitLog();
        return mGpsDateTimeMap;
    }
}

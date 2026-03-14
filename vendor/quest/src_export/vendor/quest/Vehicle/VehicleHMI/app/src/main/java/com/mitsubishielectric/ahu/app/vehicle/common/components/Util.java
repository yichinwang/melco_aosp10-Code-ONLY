/**
 * @file Util.java
 * @brief Util class provides general functionality.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan and Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.common.components;

import static android.content.ContentValues.TAG;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.DEFAULT_STRING_VALUE;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.INVALID_INT_VALUE;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH;
import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH_DT25;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.CAMERA_AUX;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.CAMERA_TRAILER;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.CAMERA_VEHICLE;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA;
import static com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;

import android.os.Handler;
import android.text.BidiFormatter;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlShortcutOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.text.DateFormatSymbols;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

/**
 * @brief Util class provides general functionality.
 */
public class Util implements IUtil {

    /**
     * String constant hmi resources project.
     */
    public static final String PACKAGE_NAME = "hmi.common.resources";

    /**
     * Variable to get the String from the Checkbox value
     */
    private static final HashMap<Integer, String> CHECKBOX_TO_STRING = new LinkedHashMap<>();

    /**
     * Variable to get the Language for selected position.
     */
    private static final HashMap<Integer, String> LANGUAGE_MAP = new LinkedHashMap<>();

    /**
     * Variable to get the audio setting list.
     */
    private static final ArrayList<Integer> AUDIO_LIST = new ArrayList<>();

    /**
     * Variable to get the audio setting list.
     */
    private static final ArrayList<Integer> LICENSE_LIST = new ArrayList<>();

    /**
     * Variable to get the String header from the property value
     */
    private static final HashMap<Integer, String> PROPERTY_TO_STRING_HEADER_MAP
            = new LinkedHashMap<>();

    /**
     * Variable to get the String from the property value
     */
    private static final HashMap<Integer, String> PROPERTY_TO_STRING_MAP = new LinkedHashMap<>();

    private static boolean sCameraAvailableStat = false;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store Aux1 availability
     */
    private boolean mAuxAvailable = false;

    /**
     * Variable to check Pnet architecture
     */
    private boolean mPnetArchitecture = false;

    /**
     * Instance of Data.
     */
    private Data mData = Data.getInstance();

    /**
     * Instance of VehicleTripServiceInterfaceManager
     */
    private VsmServiceInterfaceManager mVsmServiceInterfaceManager
            = VsmServiceInterfaceManager.getInstance();
    /**
     * Instance of System Setting Service Manager
     */
    private SystemSettingsInterfaceManager mSystemSettingInterfaceManager
            = SystemSettingsInterfaceManager.getInstance();

    /**
     * Instance of VehicleTripPropertyPool.
     */
    private VehicleTripProperty mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
            VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE);

    /**
     * Variable to store vehicle Line.
     */
    private int mVehicleLineConfigValue;

    /**
     * @brief Constructor for util class.
     */
    public Util() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
    }

    /**
     * @param settingValue      : value of setting
     * @param settingsListItems : array list of settings items
     * @return int : position of the item
     * @brief Method to get the position from the List
     */
    public static int getPositionOfItemFromList(int settingValue,
                                                List<SettingsListItem> settingsListItems) {
        TraceLog.entryLog();

        int itemIndex = INVALID_INT_VALUE;
        if (settingsListItems != null && !settingsListItems.isEmpty()) {
            for (int itemCount = 0; itemCount < settingsListItems.size(); itemCount++) {
                SettingsListItem settingsListItem = settingsListItems.get(itemCount);
                if (settingValue == settingsListItem.getSettingId()) {
                    itemIndex = itemCount;
                    break;
                }
            }
        }

        TraceLog.exitLog();
        return itemIndex;
    }

    /**
     * @param normalString : string to format.
     * @return String: unicode wrapped string.
     * @brief Method to get unicode wrapped string.
     */
    public static String unicodeWrap(String normalString) {
        TraceLog.entryLog();
        String unicodeString = BidiFormatter.getInstance().unicodeWrap(normalString);
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "unicodeWrap string : " + unicodeString);
        TraceLog.exitLog();
        return unicodeString;
    }


    /**
     * @param context : context of the class
     * @param value   checkbox state
     * @return string: Name of the constant.
     * @brief Method to get the name of the given seat position.
     */
    @Override
    public String checkBoxToString(@NonNull Context context, int value) {
        TraceLog.entryLog();

        if (CHECKBOX_TO_STRING.isEmpty()) {

            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.CommonUnit.ON, UiResourceConstant.ON);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.CommonUnit.OFF, UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.CommonUnit.AUTO, UiResourceConstant.AUTO);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SoundRemoteDoorUnlockUnit.DRIVER,
                    UiResourceConstant.DRIVER);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SoundRemoteDoorUnlockUnit.ALL,
                    UiResourceConstant.ALL);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.DISTANCE_MI,
                    UiResourceConstant.DISTANCE_MI);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.KPH,
                    UiResourceConstant.SPEED_KPH);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.MPH,
                    UiResourceConstant.SPEED_MPH);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.DISTANCE_KM,
                    UiResourceConstant.DISTANCE_KM);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.FUEL_MPG_US,
                    UiResourceConstant.FUEL_MPG_US);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.FUEL_MPGE,
                    UiResourceConstant.FUEL_MPG);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.FUEL_MPG_UK,
                    UiResourceConstant.FUEL_MPG_UK);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.FUEL_MPG_UK,
                    UiResourceConstant.FUEL_MPG);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.FUEL_LITRE_PER_HUNDRED_KM,
                    UiResourceConstant.FUEL_LITRE_PER_HUNDRED_KM);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.FUEL_KM_PER_LITRE,
                    UiResourceConstant.FUEL_KM_PER_LITRE);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.PRESSURE_PSI,
                    UiResourceConstant.PRESSURE_PSI);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.PRESSURE_KPA,
                    UiResourceConstant.PRESSURE_KPA);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.PRESSURE_BAR,
                    UiResourceConstant.PRESSURE_BAR);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.TEMPERATURE_CELSIUS,
                    UiResourceConstant.TEMPERATURE_CELSIUS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.TEMPERATURE_FAHRENHEIT,
                    UiResourceConstant.TEMPERATURE_FAHRENHEIT);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.BlindSpotAlertUnit.LIGHTS,
                    UiResourceConstant.LIGHTS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.BlindSpotAlertUnit.BSA_OFF,
                    UiResourceConstant.BSA_OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.BlindSpotAlertUnit.LIGHTS_AND_CHIME,
                    UiResourceConstant.LIGHTS_AND_CHIME);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneSenseWarningUnit.EARLY,
                    UiResourceConstant.EARLY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneSenseWarningUnit.MED,
                    UiResourceConstant.MED);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneSenseWarningUnit.LATE,
                    UiResourceConstant.LATE);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneSenseStrength
                    .LANE_SENSE_STRENGTH_LOW, UiResourceConstant.LOW);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneSenseStrength
                    .LANE_SENSE_STRENGTH_MED, UiResourceConstant.MED);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneSenseStrength
                    .LANE_SENSE_STRENGTH_HIGH, UiResourceConstant.HIGH);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SideDistanceWarningUnit.SDA_OFF,
                    UiResourceConstant.SDA_OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SideDistanceWarningUnit.SOUND,
                    UiResourceConstant.SOUND);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SideDistanceWarningUnit.SOUND_AND_DISPLAY,
                    UiResourceConstant.SOUND_AND_DISPLAY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SdwChimeVolume.LOW,
                    UiResourceConstant.LOW);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SdwChimeVolume.MEDIUM,
                    UiResourceConstant.MEDIUM);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SdwChimeVolume.HIGH,
                    UiResourceConstant.HIGH);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SoundHornWithLockUnit.SHL_OFF,
                    UiResourceConstant.SHL_OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SoundHornWithLockUnit.FIRST_PRESS,
                    UiResourceConstant.FIRST_PRESS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SoundHornWithLockUnit.SECOND_PRESS,
                    UiResourceConstant.SECOND_PRESS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Display.DISPLAY_DISPLAY_MODE_AUTO,
                    UiResourceConstant.DISPLAY_DISPLAY_MODE_AUTO);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Display.DISPLAY_DISPLAY_MODE_MANUAL,
                    UiResourceConstant.DISPLAY_DISPLAY_MODE_MANUAL);
            CHECKBOX_TO_STRING.put(SysInterfaceConstant.ThemeMode.LIGHT,
                    UiResourceConstant.DISPLAY_THEME_MODE_LIGHT);
            CHECKBOX_TO_STRING.put(SysInterfaceConstant.ThemeMode.DARK,
                    UiResourceConstant.DISPLAY_THEME_MODE_DARK);
            CHECKBOX_TO_STRING.put(SysInterfaceConstant.ThemeMode.AUTO,
                    UiResourceConstant.DISPLAY_THEME_MODE_AUTO);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DisplayUntisUnit.US,
                    UiResourceConstant.US);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DisplayUntisUnit.METRIC,
                    UiResourceConstant.METRIC);
            CHECKBOX_TO_STRING.put(SysInterfaceConstant.DisplayUntisUnit.IMPERIAL,
                    UiResourceConstant.IMPERIAL);
            CHECKBOX_TO_STRING.put(SysInterfaceConstant.DisplayUntisUnit.STANDARD,
                    UiResourceConstant.STANDARD);
            CHECKBOX_TO_STRING.put(SysInterfaceConstant.DisplayUntisUnit.CUSTOM,
                    UiResourceConstant.CUSTOM);
            CHECKBOX_TO_STRING.put(SysInterfaceConstant.DisplayUntisUnit.METRIC_A,
                    UiResourceConstant.METRIC_A);
            CHECKBOX_TO_STRING.put(SysInterfaceConstant.DisplayUntisUnit.METRIC_B,
                    UiResourceConstant.METRIC_B);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SystemTextSizeUnit.STANDARD,
                    UiResourceConstant.STANDARD);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SystemTextSizeUnit.LARGE,
                    UiResourceConstant.LARGE);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SystemTextSizeUnit.TALLER,
                    UiResourceConstant.TALLER);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_12_HRS,
                    UiResourceConstant.CLOCK_AND_DATE_TIME_12_HRS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_24_HRS,
                    UiResourceConstant.CLOCK_AND_DATE_TIME_24_HRS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_AM,
                    UiResourceConstant.CLOCK_AND_DATE_TIME_AM);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ClockAndDate.CLOCK_AND_DATE_TIME_PM,
                    UiResourceConstant.CLOCK_AND_DATE_TIME_PM);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MPH,
                    UiResourceConstant.KEYSENSE_MPH);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneManagement.STEERING_ASSIST,
                    UiResourceConstant.STEERING_ASSIST);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneManagement.VIBRATION,
                    UiResourceConstant.VIBRATION);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneManagement.VIBRATION_STEERING_ASSIST,
                    UiResourceConstant.VIBRATION_STEERING_ASSIST);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneManagementStrength.LOW,
                    UiResourceConstant.LOW);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneManagementStrength.MED,
                    UiResourceConstant.MEDIUM);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.LaneManagementStrength.HIGH,
                    UiResourceConstant.HIGH);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.PowerSideStep.AUTO,
                    UiResourceConstant.AUTO);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.PowerSideStep.STORE,
                    UiResourceConstant.STORE);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ActiveParkSenseMode.FULL_AUTO,
                    UiResourceConstant.FULL_AUTO);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ActiveParkSenseMode.STEERING_ONLY,
                    UiResourceConstant.STEERING_ONLY);

            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ForwardCollisionHC1.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ForwardCollisionHC1.ONLY_WARNING,
                    UiResourceConstant.ONLY_WARNING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ForwardCollisionHC1.WARNINGACTIVEBRAKING,
                    UiResourceConstant.WARNINGACTIVEBRAKING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ForwardCollisionHC2.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ForwardCollisionHC2.ONLY_ACTIVE_WARNING,
                    UiResourceConstant.ONLY_ACTIVE_WARNING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ForwardCollisionHC2.WARNINGACTIVEBRAKING,
                    UiResourceConstant.WARNINGACTIVEBRAKING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ForwardCollisionwoHC2.NEAR,
                    UiResourceConstant.NEAR);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ForwardCollisionwoHC2.MED,
                    UiResourceConstant.MED);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ForwardCollisionwoHC2.FAR,
                    UiResourceConstant.FAR);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.TrafficSignAssistWarning.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.TrafficSignAssistWarning.VISUAL,
                    UiResourceConstant.VISUAL);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.TrafficSignAssistWarning.VISUAL_PLUS_CHIME,
                    UiResourceConstant.VISUAL_PLUS_CHIME);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ElectricPowerSteeringDefault.NORMAL,
                    UiResourceConstant.NORMAL);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ElectricPowerSteeringDefault.SPORTS,
                    UiResourceConstant.SPORTS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ElectricPowerSteeringDefault.COMFORT,
                    UiResourceConstant.COMFORT);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.NewSpeedZoneIndication.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.NewSpeedZoneIndication.VISUAL,
                    UiResourceConstant.VISUAL);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.NewSpeedZoneIndication.VISUAL_CHIME,
                    UiResourceConstant.VISUAL_CHIME);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SeatBeltPull.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SeatBeltPull.LESS_FIRM,
                    UiResourceConstant.LESS_FIRM);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SeatBeltPull.FIRM,
                    UiResourceConstant.FIRM);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ParkSense.WARNING,
                    UiResourceConstant.WARNING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ParkSense.WARNING_BRAKING_ASSIST,
                    UiResourceConstant.WARNING_BRAKING_ASSIST);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_LOW,
                    UiResourceConstant.LOW);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_MED,
                    UiResourceConstant.MED);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ParkSenseStrength.PARK_SENSE_STRENGTH_HIGH,
                    UiResourceConstant.HIGH);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.BSA_LIGHTS,
                    UiResourceConstant.BSA_LIGHTS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.BSA_OFF,
                    UiResourceConstant.BSA_OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.BSA_LIGHTS_AND_CHIME,
                    UiResourceConstant.BSA_LIGHTS_AND_CHIME);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.LSW_EARLY,
                    UiResourceConstant.LSW_EARLY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.LSW_MED,
                    UiResourceConstant.LSW_MED);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SafetyAndDrivingAssistance.LSW_LATE,
                    UiResourceConstant.LSW_LATE);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SideDistanceWarning.SDA_OFF,
                    UiResourceConstant.SDA_OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SideDistanceWarning.SDA_SOUND,
                    UiResourceConstant.SDA_SOUND);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SideDistanceWarning.SDA_SOUND_AND_DISPLAY,
                    UiResourceConstant.SDA_SOUND_AND_DISPLAY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SignCaptureMode.CONFIRMATION,
                    UiResourceConstant.INTELLIGENT_SPEED_LIMITER_CONFIRMATION);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SignCaptureMode.AUTOMATIC,
                    UiResourceConstant.INTELLIGENT_SPEED_LIMITER_AUTOMATIC);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.IntelligentSpeedLimiter.ON,
                    UiResourceConstant.ON);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.IntelligentSpeedLimiter.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.AUTO,
                    UiResourceConstant.AUTO);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.MAX1,
                    UiResourceConstant.MAX1);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.TrailerLengthforBlindSpotAlert.MAX2,
                    UiResourceConstant.MAX2);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ChimeVolume.SDA_LOW,
                    UiResourceConstant.SDA_LOW);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ChimeVolume.SDA_MEDIUM,
                    UiResourceConstant.SDA_MEDIUM);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ChimeVolume.SDA_HIGH,
                    UiResourceConstant.SDA_HIGH);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.SOUND_HORN_WITH_LOCK_SHL_OFF,
                    UiResourceConstant.SOUND_HORN_WITH_LOCK_SHL_OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.SOUND_HORN_WITH_LOCK_FIRST_PRESS,
                    UiResourceConstant.SOUND_HORN_WITH_LOCK_FIRST_PRESS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.SOUND_HORN_WITH_LOCK_SECOND_PRESS,
                    UiResourceConstant.SOUND_HORN_WITH_LOCK_SECOND_PRESS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.SOUND_REMOTE_DOOR_UNLOCK_DRIVER,
                    UiResourceConstant.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_DRIVER_DOOR);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.SOUND_REMOTE_DOOR_UNLOCK_ALL,
                    UiResourceConstant.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks
                            .FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_DRIVER_DOOR,
                    UiResourceConstant.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_DRIVER_DOOR);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS,
                    UiResourceConstant.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.PASSIVE_ENTRY_UNLOCK_APPROACH_DOOR,
                    UiResourceConstant.PASSIVE_ENTRY_UNLOCK_APPROACH_DOOR);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.PASSIVE_ENTRY_UNLOCK_FRONT_DOORS,
                    UiResourceConstant.PASSIVE_ENTRY_UNLOCK_FRONT_DOORS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.PASSIVE_ENTRY_SELECTION_OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.PASSIVE_ENTRY_SELECTION_APPROACH_DOOR,
                    UiResourceConstant.PASSIVE_ENTRY_UNLOCK_APPROACH_DOOR);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DoorsAndLocks.PASSIVE_ENTRY_SELECTION_ALL_DOORS,
                    UiResourceConstant.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Suspension.DISPLAY_SUSPENSION_MESSAGES_ALL,
                    UiResourceConstant.DISPLAY_SUSPENSION_MESSAGES_ALL);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Suspension.DISPLAY_SUSPENSION_MESSAGES_WARNING,
                    UiResourceConstant.DISPLAY_SUSPENSION_MESSAGES_WARNING_ONLY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Suspension.AUXILIARY_MODE_OFF,
                    UiResourceConstant.AUXILIARY_MODE_OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Suspension.AUXILIARY_MODE_TRANSPORT_MODE,
                    UiResourceConstant.AUXILIARY_MODE_TRANSPORT_MODE);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Suspension.AUXILIARY_MODE_WHEEL_ALIGNMENT,
                    UiResourceConstant.AUXILIARY_MODE_WHEEL_ALIGNMENT);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Suspension.RIDE_HEIGHT_NORMAL,
                    UiResourceConstant.DEFAULT_RIDE_HEIGHT_NORMAL);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Suspension.RIDE_HEIGHT_AERO,
                    UiResourceConstant.DEFAULT_RIDE_HEIGHT_AERO);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_ZERO_MIN,
                    UiResourceConstant.RADIO_OFF_DELAY_ZERO_MIN);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_TWENTY_MIN,
                    UiResourceConstant.RADIO_OFF_DELAY_TWENTY_MIN);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_SIXTY_MIN,
                    UiResourceConstant.RADIO_OFF_DELAY_SIXTY_MIN);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_ONE_EIGHTY_MIN,
                    UiResourceConstant.RADIO_OFF_DELAY_ONE_EIGHTY_MIN);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_ONLY_WARNING,
                    UiResourceConstant.ONLY_ACTIVE_WARNING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_WARNING_PLUS_ACTIVE_BRAKING,
                    UiResourceConstant.WARNINGACTIVEBRAKING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_NEAR,
                    UiResourceConstant.KEYSENSE_NEAR);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
                    UiResourceConstant.KEYSENSE_MED);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_FAR,
                    UiResourceConstant.KEYSENSE_FAR);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_HIGH,
                    UiResourceConstant.KEYSENSE_HIGH);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_LOW,
                    UiResourceConstant.KEYSENSE_LOW);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_SOUND,
                    UiResourceConstant.KEYSENSE_SOUND);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_SOUND_AND_DISPLAY,
                    UiResourceConstant.KEYSENSE_SOUND_AND_DISPLAY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_LIGHTS,
                    UiResourceConstant.KEYSENSE_LIGHTS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_LIGHTS_AND_CHIME,
                    UiResourceConstant.KEYSENSE_LIGHTS_AND_CHIME);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ParkSenseWithoutHc1AndHc2Unit.SOUND_DISPLAY,
                    UiResourceConstant.PARK_SENSE_SOUND_AND_DISPLAY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.ParkSenseWithoutHc1AndHc2Unit.SOUND,
                    UiResourceConstant.SOUND);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SafetyPaddleShifters.DISABLE,
                    UiResourceConstant.SAFETY_PADDLE_SHIFTERS_DISABLE);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SafetyPaddleShifters.ENABLE,
                    UiResourceConstant.SAFETY_PADDLE_SHIFTERS_ENABLE);

            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AutoOnComfort.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AutoOnComfort.ON,
                    UiResourceConstant.ON);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AutoOnComfort.REMOTE_START,
                    UiResourceConstant.AUTO_ON_DRIVER_REMOTE_START);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AutoOnComfort.ALL_STARTS,
                    UiResourceConstant.AUTO_ON_DRIVER_ALL_STARTS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.REMOTE_AND_NORMAL_START,
                    UiResourceConstant.AUTO_ON_DRIVER_REMOTE_AND_NORMAL_START);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.REMOTE_START_ONLY,
                    UiResourceConstant.AUTO_ON_DRIVER_REMOTE_START);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AutoOnDriverComfortCompass.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants
                            .AutoOnDriverComfortCompass.NORMAL_START_ONLY,
                    UiResourceConstant.AUTO_ON_DRIVER_NORMAL_START);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants
                    .SettingDetailOption.THIRD_ROW_POWER_OFF, UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants
                            .SettingDetailOption.THIRD_ROW_POWER_LCK_ON_IGN,
                    UiResourceConstant.SEATS_COMFORT_THIRD_ROW_LOCK_ON_IGN);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants
                            .SettingDetailOption.THIRD_ROW_POWER_ALW_LKD,
                    UiResourceConstant.SEATS_COMFORT_THIRD_ROW_ALW_LCKD);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants
                            .ForwardCollisionWarning.OFF,
                    UiResourceConstant.WARNING_OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants
                            .ForwardCollisionWarning.ONLY_WARNING,
                    UiResourceConstant.ONLY_WARNING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants
                            .ForwardCollisionWarning.ONLY_BRAKE,
                    UiResourceConstant.FORWARD_COLLISION_WARNING_ACTIVE_BRAKING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants
                            .ForwardCollisionWarning.WARNING_AND_BRAKE,
                    UiResourceConstant.WARNINGACTIVEBRAKING);

            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.PedestrianEmgBreaking.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.PedestrianEmgBreaking.WARNING_AND_BRAKE,
                    UiResourceConstant.WARNINGACTIVEBRAKING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.RkeLinkedMemory.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.RkeLinkedMemory.ON,
                    UiResourceConstant.ON);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DispalyAutoShowOff.OFF,
                    UiResourceConstant.OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DispalyAutoShowOff.FORWARD_FACING_CAMERA,
                    UiResourceConstant.FORWARD_FACING_CAMERA);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.DispalyAutoShowOff.OFF_ROAD_PAGES,
                    UiResourceConstant.OFF_ROAD_PAGES);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ALWAYS,
                    UiResourceConstant.ALWAYS);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ONCE_A_DAY,
                    UiResourceConstant.ONCE_A_DAY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_NEVER,
                    UiResourceConstant.NEVER);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SteeringFeel.NORMAL,
                    UiResourceConstant.STEEL_FEEL_NORMAL);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SteeringFeel.SPORT,
                    UiResourceConstant.STEEL_FEEL_SPORT);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.SteeringFeel.COMFORT,
                    UiResourceConstant.STEEL_FEEL_COMFORT);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.IntelligentSpeedLimit.CONFIRMATION,
                    UiResourceConstant.INTELLIGENT_SPEED_LIMITER_CONFIRMATION);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.IntelligentSpeedLimit.AUTOMATIC,
                    UiResourceConstant.INTELLIGENT_SPEED_LIMITER_AUTOMATIC);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants
                            .RemoteDoorUnlock.SOUND_REMOTE_DOOR_UNLOCK_DRIVER,
                    UiResourceConstant.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_DRIVER_DOOR);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants
                            .RemoteDoorUnlock.SOUND_REMOTE_DOOR_UNLOCK_ALL,
                    UiResourceConstant.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS);

            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.LB_FT,
                    UiResourceConstant.LB_FT);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.Units.NM,
                    UiResourceConstant.NM);

            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.TrailerReverseGuidance.OFF,
                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE_OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.TrailerReverseGuidance.DISPLAY_ONLY,
                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE_DISPLAY_ONLY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.TrailerReverseGuidance.DISPLAY_PLUS_SOUND,
                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE_DISPLAY_PLUS_SOUND);

            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.RainSensorSensibility
                    .RAIN_SENSOR_SENSIBILITY_OFF, UiResourceConstant.VF_TEXT_RAIN_SENSIBILITY_OFF);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.RainSensorSensibility
                    .RAIN_SENSOR_SENSIBILITY_AUTO_1, UiResourceConstant.VF_TEXT_RAIN_SENSIBILITY_AUTO_1);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.RainSensorSensibility
                    .RAIN_SENSOR_SENSIBILITY_AUTO_2, UiResourceConstant.VF_TEXT_RAIN_SENSIBILITY_AUTO_2);

            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AuxSwitchType.LATCHING,
                    UiResourceConstant.AUX_TYPE_LATCHING);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AuxSwitchType.MOMENTARY,
                    UiResourceConstant.AUX_TYPE_MOMENTARY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AuxSwitchPowerSource.BATTERY,
                    UiResourceConstant.AUX_POWER_SOURCE_BATTERY);
            CHECKBOX_TO_STRING.put(VsmServiceInterfaceConstants.AuxSwitchPowerSource.IGNITION,
                    UiResourceConstant.AUX_POWER_SOURCE_IGNITION);

        } else {
            TraceLog.log("Checkbox to string not found");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_CHECKBOX_TO_STRING_NOT_FOUND);
        }
        TraceLog.log("RAIN_SENSOR Settings list item ", "text : "
                + getStringResource(context, CHECKBOX_TO_STRING.get(value)));
        TraceLog.exitLog();

        return getStringResource(context, CHECKBOX_TO_STRING.get(value));
    }

    /**
     * @param context : Reference to the Context.
     * @param value   :  Property value
     * @return string : Name of the constant.
     * @brief Method to get the header name of the given.
     */
    @Override
    public String propertyToStringHeader(@NonNull Context context, int value) {
        TraceLog.entryLog();
        if (PROPERTY_TO_STRING_HEADER_MAP.isEmpty()) {
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                    UiResourceConstant.UNITS_FUEL_CONSUMPTION);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHTS,
                    UiResourceConstant.SETTINGS_LIGHTS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS,
                    UiResourceConstant.SETTINGS_UNITS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.MIRRORS,
                    UiResourceConstant.SETTINGS_MIRRORS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                    UiResourceConstant.SETTINGS_DOORS_AND_LOCK);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    UiResourceConstant.SETTINGS_SAFETY_AND_ASSISTANCE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                    UiResourceConstant.SETTINGS_KEY_SENSE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                    UiResourceConstant.SETTINGS_LANGUAGE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                    UiResourceConstant.SETTINGS_GEOLOCATION);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT,
                    UiResourceConstant.SETTINGS_SAFETY_ACTIVE_LANE_MANAGEMENT);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING,
                    UiResourceConstant.SETTINGS_SAFETY_SIDE_DISTANCE_WARNING);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    UiResourceConstant.SAFETY_AUTOMATIC_EMERGENCY_BRAKING);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY,
                    UiResourceConstant.SETTINGS_DISPLAY);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.RESET,
                    UiResourceConstant.SETTINGS_RESET);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION,
                    UiResourceConstant.SETTINGS_SUSPENSION);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION,
                    UiResourceConstant.SETTINGS_NOTIFICATION);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.DNA_MESSAGE_MAIN,
                    UiResourceConstant.SETTINGS_DNA_MESSAGE_MAIN);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES,
                    UiResourceConstant.SETTINGS_SOFTWARE_UPDATES);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                    UiResourceConstant.SETTINGS_KEY_OFF_OPTIONS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE,
                    UiResourceConstant.SETTINGS_CLOCK_AND_DATE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS,
                    UiResourceConstant.CLOCK_SETTINGS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME,
                    UiResourceConstant.SETTINGS_DISPLAY_SET_THEME);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                    UiResourceConstant.SETTINGS_TIME_FORMAT);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SET_DATE,
                    UiResourceConstant.SETTINGS_SET_DATE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.ACCESSIBILITY_SETTINGS,
                    UiResourceConstant.SETTINGS_ACCESSIBILITY_SETTINGS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.BRAKES,
                    UiResourceConstant.SETTINGS_BRAKES);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
                    UiResourceConstant.SETTINGS_KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH,
                    UiResourceConstant.SETTINGS_PHONE_BLUETOOTH);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.AUDIO,
                    UiResourceConstant.SETTINGS_AUDIO);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.CAMERA,
                    UiResourceConstant.SETTINGS_CAMERA);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                    UiResourceConstant.SETTINGS_MY_PROFILE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.MY_PROFILE_LANGUAGE,
                    UiResourceConstant.SETTINGS_MY_PROFILE_LANGUAGE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.MY_PROFILE_SET_THEME,
                    UiResourceConstant.SETTINGS_MY_PROFILE_SET_THEME);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.MY_PROFILE_TIME_FORMAT,
                    UiResourceConstant.SETTINGS_MY_PROFILE_TIME_FORMAT);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.MY_PROFILE_AUDIO,
                    UiResourceConstant.SETTINGS_MY_PROFILE_AUDIO);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.MY_PROFILE_NAVIGATION_SETTINGS,
                    UiResourceConstant.SETTINGS_MY_PROFILE_NAVIGATION);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.MY_PROFILE_UNITS,
                    UiResourceConstant.UNITS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.HIGHWAY_ASSIST,
                    UiResourceConstant.HIGHWAY_ASSIST);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE,
                    UiResourceConstant.SETTING_SAFETY_LANE_SENSE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT,
                    UiResourceConstant.VOLUME_ADJUSTMENT);
            PROPERTY_TO_STRING_HEADER_MAP.put(SysInterfaceConstant.Kind.RADIO_SET_UP,
                    UiResourceConstant.SETTINGS_RADIO_SETUP);
            PROPERTY_TO_STRING_HEADER_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES,
                    UiResourceConstant.SETTINGS_RADIO_SETUP_DAB_CATEGORIES);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                    UiResourceConstant.SEATS_COMFORT_SETUP);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION,
                    UiResourceConstant.SETTINGS_SYSTEM_INFORMATION);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS,
                    UiResourceConstant.SETTINGS_SYSTEM_ENCRYPTION_AND_CREDENTIALS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO,
                    UiResourceConstant.SETTINGS_SYSTEM_VERSION_INFO);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_OPENING_LINKS,
                    UiResourceConstant.SETTINGS_SYSTEM_OPENING_LINKS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_LICENSE_INFO,
                    UiResourceConstant.SYSTEM_LICENSE_INFO);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS,
                    UiResourceConstant.USER_CREDENTIALS);
            PROPERTY_TO_STRING_HEADER_MAP.put(SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS,
                    UiResourceConstant.SIRIUS_XM_SETTINGS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                    UiResourceConstant.DOORS_SOUND_HORN_WITH_LOCK);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                    UiResourceConstant.DISPLAY_AUTO_SHOW_OFF);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND,
                    UiResourceConstant.WELCOME_ONBOARD_SOUND);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                    UiResourceConstant.SUSPENSION_AUXILIARY_MODE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind
                            .ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
                    UiResourceConstant.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind
                            .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                    UiResourceConstant.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
                    UiResourceConstant.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                    UiResourceConstant.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    UiResourceConstant.SAFETY_BLIND_SPOT_ALERT);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    UiResourceConstant.SAFETY_LANE_SENSE_WARNING);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    UiResourceConstant.SAFETY_LANE_SENSE_STRENGTH);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                    UiResourceConstant.SAFETY_NEW_SPEED_ZONE_INDICATION);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                    UiResourceConstant.SETTINGS_SEATS_COMFORT_AUTO_ON_GC_COMFORT);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
                    UiResourceConstant.SETTINGS_SEATS_COMFORT_THIRD_ROW_LOCK);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                    UiResourceConstant.UNITS_PRESSURE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                    UiResourceConstant.UNITS_FUEL_CONSUMPTION);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                    UiResourceConstant.HP_UNITS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    UiResourceConstant.KEYSENSE_FORWARD_COLLISION_WARNING);

            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    UiResourceConstant.KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    UiResourceConstant.PEDESTRIAN_EMERGENCY_BREAKING);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
                    UiResourceConstant.POWER_LEVEL);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                    UiResourceConstant.TRAILER_SETTING);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA,
                    UiResourceConstant.TRAILER_SURROUND_CAMERA);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.TRAILER_SETTING_CURRENT_TRAILER,
                    UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                    UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                    UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                    UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                    UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                    UiResourceConstant.TRAILER_SETTING_TRAILER_NAME);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                    UiResourceConstant.TRAILER_SETTING_BRAKING);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV,
                    UiResourceConstant.TRAILER_SETTING_TOW_NAV);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                            .Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                    UiResourceConstant.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);

            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                    UiResourceConstant.MIRROR_RAIN_SENSOR);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_REVERSE_GUIDANCE,
                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.STEER_FEEL,
                    UiResourceConstant.SAFETY_STEERING_FELL);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                    UiResourceConstant.SAFETY_INTELLIGENT_SPEED_LIMITER);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                    UiResourceConstant.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
                    UiResourceConstant.DOORS_PASSIVE_ENTRY);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_ONE,
                    UiResourceConstant.AUX_ONE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_TWO,
                    UiResourceConstant.AUX_TWO);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_THREE,
                    UiResourceConstant.AUX_THREE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_FOUR,
                    UiResourceConstant.AUX_FOUR);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_FIVE,
                    UiResourceConstant.AUX_FIVE);
            PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_SIX,
                    UiResourceConstant.AUX_SIX);
            int brancName = VehicleSettingsPropertyPool.getInstance().getVehicleBrandConfig();

            if (brancName == VehicleHmiConstants.BrandConfig.FIAT
                    || brancName == VehicleHmiConstants.BrandConfig.FIAT_PROFESSIONAL) {
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                                .Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                        UiResourceConstant.FIAT_SAFETY_TRAFFIC_SIGN_ASSIST_WARNING);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                        UiResourceConstant.FIAT_SAFETY_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                        UiResourceConstant.FIAT_SAFETY_FRONT_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                        UiResourceConstant.FIAT_SAFETY_REAR_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE,
                        UiResourceConstant.FIAT_SAFETY_LANE_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                        UiResourceConstant.FIAT_SAFETY_LANE_SENSE_WARNING);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                        UiResourceConstant.FIAT_SAFETY_LANE_SENSE_STRENGTH);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind
                                .SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                        UiResourceConstant.FIAT_SAFETY_AUTOMATIC_EMERGENCY_BRAKING);

                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                        UiResourceConstant.FIAT_SAFETY_BLIND_SPOT_ALERT);

                if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                            UiResourceConstant.FIAT_FORWARD_COLLISION_WARNING_ACTIVE_BRAKING_NEW);
                    PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                            UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_SENSITIVITY_NEW);
                } else {
                    PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                            UiResourceConstant.FIAT_AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING);
                    PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                            UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
                }

            } else if (brancName == VehicleHmiConstants.BrandConfig.CHRYSLER
                    || brancName == VehicleHmiConstants.BrandConfig.JEEP
                    || brancName == VehicleHmiConstants.BrandConfig.RAM
                    || brancName == VehicleHmiConstants.BrandConfig.DODGE
                    || isPnetArchitecture()) {
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                        UiResourceConstant.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                        UiResourceConstant.SAFETY_AUTOMATIC_EMERGENCY_BRAKING);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                        UiResourceConstant.SAFETY_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                        UiResourceConstant.SAFETY_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                        UiResourceConstant.SAFETY_FRONT_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                        UiResourceConstant.SAFETY_REAR_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE,
                        UiResourceConstant.SAFETY_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                        UiResourceConstant.SAFETY_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                        UiResourceConstant.SAFETY_FRONT_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                        UiResourceConstant.SAFETY_REAR_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE,
                        UiResourceConstant.SAFETY_LANE_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                        UiResourceConstant.SAFETY_LANE_SENSE_WARNING);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                        UiResourceConstant.SAFETY_LANE_SENSE_STRENGTH);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants
                                .Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                        UiResourceConstant.KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
            } else if (brancName == VehicleHmiConstants.BrandConfig.MASERATI) {

                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                        UiResourceConstant.MASERATI_SAFETY_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                        UiResourceConstant.MASERATI_SAFETY_FRONT_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                        UiResourceConstant.MASERATI_SAFETY_REAR_PARK_SENSE);
            } else {
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                        UiResourceConstant.FIAT_SAFETY_TRAFFIC_SIGN_ASSIST_WARNING);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                        UiResourceConstant.FIAT_SAFETY_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                        UiResourceConstant.FIAT_SAFETY_FRONT_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                        UiResourceConstant.FIAT_SAFETY_REAR_PARK_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE,
                        UiResourceConstant.FIAT_SAFETY_LANE_SENSE);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                        UiResourceConstant.FIAT_SAFETY_LANE_SENSE_WARNING);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                        UiResourceConstant.FIAT_SAFETY_LANE_SENSE_STRENGTH);
                PROPERTY_TO_STRING_HEADER_MAP.put(VsmServiceInterfaceConstants.Kind
                                .SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                        UiResourceConstant.FIAT_SAFETY_AUTOMATIC_EMERGENCY_BRAKING);
            }
        } else {
            TraceLog.log("Property to string header not found");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_PROPERT_TO_STRING_NOT_FOUND);
        }

        TraceLog.exitLog();
        String resourceHeader = "";
        if (PROPERTY_TO_STRING_HEADER_MAP.get(value) != null) {
            resourceHeader = getStringResource(context, PROPERTY_TO_STRING_HEADER_MAP.get(value));
        }
        return resourceHeader;
    }

    /**
     * @param settingId : setting Id
     * @return string: Name of the constant.
     * @brief Method to get the name of the given seat position.
     */
    @Override
    public String propertyToString(@NonNull Context context, int settingId) {
        TraceLog.entryLog();
        if (PROPERTY_TO_STRING_MAP.isEmpty()) {
            mPnetArchitecture = isPnetArchitecture();
            propertyToStringForMainSettings();
            propertyToStringForKeySense();
            propertyToStringClockAndDate();
            propertyToStringDisplay();
            propertyToStringLights();
            propertyToStringSafetyAssistance();
            propertyToStringDoorsAndLocks();
            propertyToStringMirrorsAndWipers();
            propertyToStringAccessibilitySettings();
            propertyToStringUnits();
            propertyToStringSuspension();
            propertyToStringKeyOffOptions();
            propertyToStringNotification();
            propertyToStringTirePressure();
            propertyToStringDnaMessages();
            propertyToStringReset();
            propertyToStringSoftwareUpdates();
            propertyToStringBrakes();
            propertyToStringLanguage();
            propertyToStringPhoneBluetooth();
            propertyToStringAudio();
            propertyToStringCamera();
            propertyToStringVolumeAdjustment();
            propertyToStringMyProfile();
            propertyToStringRadioSetup();
            propertyToStringDabCategories();
            propertyToStringSystemInfo();
            propertyToStringSeatsComfort();
            propertyToStringPowerLevel();
            propertyToStringFuelConsumption();
            propertyToStringSiriusXmSettings();
            propertyToStringNavigation();
            propertyToStringForTrailerSettings();
            propertyToStringForTrailerOneSettings();
            propertyToStringForTrailerTwoSettings();
            propertyToStringForTrailerThreeSettings();
            propertyToStringForTrailerFourSettings();
            propertyToStringForTrailerSettingsNames();
            propertyToStringForTrailerSettingsBraking();
            propertyToStringForTrailerSettingsTowNav();
            propertyToStringForCameraMainSettings();
            //propertyToStringForCurrentTrailerSettings();
            propertyToStringAuxSwitch();
        }

        TraceLog.exitLog();
        String name = VehicleHmiConstants.BLANK_STRING_VALUE;
        if ((getStringResource(context, PROPERTY_TO_STRING_MAP.get(settingId)) != null)
                && (!(getStringResource(context, PROPERTY_TO_STRING_MAP.get(settingId)).isEmpty()))) {
            name = getStringResource(context, PROPERTY_TO_STRING_MAP.get(settingId));
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "empty name");
        }
        TraceLog.log("RAIN_SENSOR", "setting list item : " + name);
        return name;
    }

    /**
     * @brief Property to string Fuel consumption.
     */
    private void propertyToStringFuelConsumption() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_KM_PER_KWH,
                UiResourceConstant.FUEL_KM_PER_KWH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_KWH_PER_HUNDRED_KM,
                UiResourceConstant.FUEL_KWH_PER_HUNDRED_KM);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_MILES_PER_KWH,
                UiResourceConstant.FUEL_MILES_PER_KWH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_KWH_PER_MILES,
                UiResourceConstant.FUEL_KWH_PER_MILES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_MPGE,
                UiResourceConstant.FUEL_MPGE);
    }

    /**
     * @brief Property to string SiriusXM
     */
    private void propertyToStringSiriusXmSettings() {
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.SIRIUS_XM_ACCOUNT_PROFILE_SETTINGS,
                UiResourceConstant.SETTINGS_SIRIUS_XM_PROFILE_SETTINGS);
    }


    /**
     * @brief Property to string Navigation
     */
    private void propertyToStringNavigation() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SHOW,
                UiResourceConstant.SETTINGS_SYSTEM_NAVIGATION_SHOW);

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MAPVIEW,
                UiResourceConstant.SETTINGS_SYSTEM_NAVIGATION_MAPVIEW);

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ROUTING,
                UiResourceConstant.SETTINGS_SYSTEM_NAVIGATION_ROUTING);

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SOUND,
                UiResourceConstant.SETTINGS_SYSTEM_NAVIGATION_SOUND);

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.GENERAL,
                UiResourceConstant.SETTINGS_SYSTEM_NAVIGATION_GENERAL);
    }


    /**
     * @brief Property to string Power Level
     */
    private void propertyToStringPowerLevel() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.POWER_LEVEL_ONE,
                UiResourceConstant.POWER_LEVEL_ONE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.POWER_LEVEL_TWO,
                UiResourceConstant.POWER_LEVEL_TWO);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.POWER_LEVEL_THREE,
                UiResourceConstant.POWER_LEVEL_THREE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.POWER_LEVEL_FOUR,
                UiResourceConstant.POWER_LEVEL_FOUR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.POWER_LEVEL_FIVE,
                UiResourceConstant.POWER_LEVEL_FIVE);
    }

    /**
     * @brief Property to string Suspension
     */
    private void propertyToStringSuspension() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                UiResourceConstant.SUSPENSION_SOUND_HORN_WITH_LOWER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                UiResourceConstant.SUSPENSION_FLASH_LIGHTS_WITH_LOWER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                UiResourceConstant.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                UiResourceConstant.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE,
                UiResourceConstant.SUSPENSION_AERO_MODE);
        if (mVsmServiceInterfaceManager.isDT25()) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                    UiResourceConstant.SUSPENSION_SERVICE_MODE);
        } else {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                    UiResourceConstant.SUSPENSION_TIRE_JACK_MODE);
        }
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                UiResourceConstant.SUSPENSION_AUXILIARY_MODE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
                UiResourceConstant.SUSPENSION_TRANSPORT_MODE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
                UiResourceConstant.SUSPENSION_WHEEL_ALIGNMENT_MODE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                .SUSPENSION_AUXILIARY_MODE_OFF, UiResourceConstant.AUXILIARY_MODE_OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                        .SUSPENSION_AUXILIARY_MODE_TRANSPORT_MODE,
                UiResourceConstant.AUXILIARY_MODE_TRANSPORT_MODE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                        .SUSPENSION_AUXILIARY_MODE_WHEEL_ALIGNMENT,
                UiResourceConstant.AUXILIARY_MODE_WHEEL_ALIGNMENT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT,
                UiResourceConstant.SUSPENSION_DEFAULT_RIDE_HEIGHT);

    }

    /**
     * @brief Property to string Units
     */
    private void propertyToStringUnits() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                UiResourceConstant.UNITS_DISTANCE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                UiResourceConstant.UNITS_TEMPERATURE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                UiResourceConstant.UNITS_FUEL_CONSUMPTION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                UiResourceConstant.HP_UNITS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                UiResourceConstant.UNITS_PRESSURE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                UiResourceConstant.UNITS_SPEED);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                UiResourceConstant.TORQUE_SETUP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                UiResourceConstant.EASY_EXIT_DRIVER_SETUP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_PSI,
                UiResourceConstant.PRESSURE_PSI);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_KPA,
                UiResourceConstant.PRESSURE_KPA);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_BAR,
                UiResourceConstant.PRESSURE_BAR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FUEL_MPG_US,
                UiResourceConstant.FUEL_MPG_US);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FUEL_MPG_UK,
                UiResourceConstant.FUEL_MPG_UK);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FUEL_LITRE_PER_HUNDRED_KM,
                UiResourceConstant.FUEL_LITRE_PER_HUNDRED_KM);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FUEL_KM_PER_LITRE,
                UiResourceConstant.FUEL_KM_PER_LITRE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.POWER_HP,
                UiResourceConstant.POWER_HP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.POWER_PS,
                UiResourceConstant.POWER_PS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.POWER_KW,
                UiResourceConstant.POWER_KW);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.POWER_HP_US,
                UiResourceConstant.POWER_HP_US);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.POWER_HP_UK,
                UiResourceConstant.POWER_HP_UK);
    }

    /**
     * @brief Property to string Key Off Options
     */
    private void propertyToStringKeyOffOptions() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT,
                UiResourceConstant.KEY_OFF_OPTIONS_EASY_EXIT_SEAT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                isPnetArchitecture() ? UiResourceConstant.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY
                        : UiResourceConstant.KEY_OFF_OPTIONS_RADIO_OFF_DELAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY,
                UiResourceConstant.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY,
                UiResourceConstant.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY,
                UiResourceConstant.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION,
                UiResourceConstant.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                UiResourceConstant.KEY_OFF_OPTIONS_RADIO_OFF_DELAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR,
                UiResourceConstant.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                UiResourceConstant.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB);
    }

    /**
     * @brief Property to string Notification
     */
    private void propertyToStringNotification() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_SOUND,
                UiResourceConstant.NOTIFICATION_SOUND);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS,
                UiResourceConstant.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS,
                UiResourceConstant.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NEW_TEXT_MSG_POPUP,
                UiResourceConstant.NOTIFICATION_NEW_TEXT_MSG_POPUP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE,
                UiResourceConstant.NOTIFICATION_MISSED_CALLS_MESSAGE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_NAVIGATION_POPUP,
                UiResourceConstant.NOTIFICATION_NAVIGATION_POPUP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT,
                UiResourceConstant.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT);
    }

    /**
     * @brief Property to string Tire Pressure
     */
    private void propertyToStringTirePressure() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES,
                UiResourceConstant.SETUP_ALL_TIRES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE,
                UiResourceConstant.REPLACE_SINGLE_TIRE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE,
                UiResourceConstant.SET_TARGET_TIRE_PRESSURE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS,
                UiResourceConstant.DELETE_TIRE_SETTINGS);
    }

    /**
     * @brief Property to string DNA Messages
     */
    private void propertyToStringDnaMessages() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DNA_MESSAGE,
                UiResourceConstant.DNA_MESSAGE);
    }

    /**
     * @brief Property to string Software Updates
     */
    private void propertyToStringSoftwareUpdates() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI,
                UiResourceConstant.SOFTWARE_DOWNLOADS_OVER_WIFI);

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.CHECK_FOR_SOFTWARE_UPDATES,
                UiResourceConstant.CHECK_FOR_SOFTWARE_UPDATES);
    }

    /**
     * @brief Property to string Language
     */
    private void propertyToStringLanguage() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.ENGLISH,
                UiResourceConstant.LANGUAGE_ENGLISH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.ITALIAN,
                UiResourceConstant.LANGUAGE_ITALIAN);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.DEUTSCH,
                UiResourceConstant.LANGUAGE_DEUTSCH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.ESPANOL,
                UiResourceConstant.LANGUAGE_ESPANOL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.FRANCAIS,
                UiResourceConstant.LANGUAGE_FRANCAIS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.PORTUGUES,
                UiResourceConstant.LANGUAGE_PORTUGUES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.POLISH,
                UiResourceConstant.LANGUAGE_POLISH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.DUTCH,
                UiResourceConstant.LANGUAGE_DUTCH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.BRAZILIAN,
                UiResourceConstant.LANGUAGE_BRAZILIAN);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.TURKISH,
                UiResourceConstant.LANGUAGE_TURKISH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.MEXICAN,
                UiResourceConstant.LANGUAGE_MEXICAN);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.ENGLISH_US,
                UiResourceConstant.LANGUAGE_ENGLISH_US);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.CANADIAN,
                UiResourceConstant.LANGUAGE_CANADIAN);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.RUSSIAN,
                UiResourceConstant.LANGUAGE_RUSSIAN);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.CHINESE,
                UiResourceConstant.LANGUAGE_CHINESE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.JAPANESE,
                UiResourceConstant.LANGUAGE_JAPANESE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.KOREAN,
                UiResourceConstant.LANGUAGE_KOREAN);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.ARABIC,
                UiResourceConstant.LANGUAGE_ARABIC);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.CZECH,
                UiResourceConstant.LANGUAGE_CZECH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.SLOVAK,
                UiResourceConstant.LANGUAGE_SLOVAK);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.LanguageId.HUNGARIAN,
                UiResourceConstant.LANGUAGE_HUNGARIAN);
    }

    /**
     * @brief Property to string Brakes
     */
    private void propertyToStringBrakes() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                UiResourceConstant.BRAKES_AUTO_PARK_BRAKE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO,
                UiResourceConstant.BRAKES_HOLD_N_GO);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE,
                UiResourceConstant.BRAKES_BRAKE_SERVICE);
    }

    /**
     * @brief Property to string Phone/Bluetooth
     */
    private void propertyToStringPhoneBluetooth() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER,
                UiResourceConstant.DEVICE_MANAGER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL,
                UiResourceConstant.DO_NOT_DISTURB_ALL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ENABLE_TWO_ACTIVE_PHONES,
                UiResourceConstant.ENABLE_TWO_ACTIVE_PHONES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER,
                UiResourceConstant.PHONE_POPUPS_DISPLAYED_IN_CLUSTER);
    }

    /**
     * @brief Property to string Audio
     */
    private void propertyToStringAudio() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.BALANCE_FADE,
                UiResourceConstant.BALANCE_FADE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.EQUALIZER,
                UiResourceConstant.EQUALIZER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME,
                UiResourceConstant.SPEED_ADJUSTED_VOLUME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SURROUND_SOUND,
                UiResourceConstant.SURROUND_SOUND);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LOUDNESS,
                UiResourceConstant.LOUDNESS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET,
                UiResourceConstant.AUX_VOLUME_OFFSET);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUTO_PLAY,
                UiResourceConstant.AUTO_PLAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO,
                UiResourceConstant.AUTO_ON_RADIO);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR,
                UiResourceConstant.RADIO_OFF_WITH_DOOR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT,
                UiResourceConstant.VOLUME_ADJUSTMENT);
    }

    /**
     * @brief Property to string Reset
     */
    private void propertyToStringReset() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION,
                UiResourceConstant.RESET_CLEAR_PERSONAL_DATA);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER,
                UiResourceConstant.RESET_APP_DRAWER_TO_DEFAULT_ORDER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION,
                UiResourceConstant.RESET_RESTORE_APPS_USER_ACTION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION,
                UiResourceConstant.RESET_RESTORE_SETTINGS_TO_DEFAULT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.RESET_WIFI_PASSWORD_PROJECTION,
                UiResourceConstant.RESET_WIFI_PASS_PROJECTION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET,
                UiResourceConstant.RESET_FACTORY_RESET);
    }

    /**
     * @brief Property to string Camera.
     */
    private void propertyToStringCamera() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SVC_DELAY,
                UiResourceConstant.SETTINGS_SVC_DELAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
                UiResourceConstant.SETTINGS_SVC_GUIDELINES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY,
                UiResourceConstant.SETTINGS_PARK_VIEW_CAMERA_DELAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES,
                UiResourceConstant.SETTINGS_PARK_VIEW_CAMERA_GUIDELINES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES,
                UiResourceConstant.SETTINGS_PARK_VIEW_CAMERA_GUIDELINES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES,
                UiResourceConstant.SETTINGS_PARK_VIEW_CAMERA_GUIDELINES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES,
                UiResourceConstant.SETTINGS_PARK_VIEW_CAMERA_FIXED_GUIDELINES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_REAR_DOOR,
                UiResourceConstant.SETTINGS_PARK_VIEW_CAMERA_REAR_DOOR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE,
                UiResourceConstant.SETTINGS_CAMERA_CHMSL_DYNAMIC_CENTERLINE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE,
                UiResourceConstant.SETTINGS_CAMERA_CHMSL_GUIDEANCELINE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL,
                UiResourceConstant.SETTINGS_VIRTUAL_WALL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                UiResourceConstant.SETTINGS_FORWARD_CAMERA_GUIDELINES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_REVERSE_GUIDANCE,
                UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA,
                UiResourceConstant.TRAILER_SURROUND_CAMERA);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.TrailerReverseGuidance.OFF,
                UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE_OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.TrailerReverseGuidance.DISPLAY_ONLY,
                UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE_DISPLAY_ONLY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.TrailerReverseGuidance.DISPLAY_PLUS_SOUND,
                UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE_DISPLAY_PLUS_SOUND);


    }

    /**
     * @brief Property to string Accessibility Settings
     */
    private void propertyToStringAccessibilitySettings() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VIDEO_BUTTON_PLAYBACK,
                UiResourceConstant.VIDEO_BUTTON_PLAYBACK);
    }

    /**
     * @brief Property to string Mirrors and Wipers
     */
    private void propertyToStringMirrorsAndWipers() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                UiResourceConstant.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                UiResourceConstant.MIRROR_AUTO_FOLDING_SIDE_MIRRORS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MIRROR_HEADLIGHTS_WITH_WIPERS,
                UiResourceConstant.MIRROR_HEADLIGHTS_WITH_WIPERS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.RainSensorSensibility
                .RAIN_SENSOR_SENSIBILITY_OFF, UiResourceConstant.VF_TEXT_RAIN_SENSIBILITY_OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.RainSensorSensibility
                .RAIN_SENSOR_SENSIBILITY_AUTO_1, UiResourceConstant.VF_TEXT_RAIN_SENSIBILITY_AUTO_1);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.RainSensorSensibility
                .RAIN_SENSOR_SENSIBILITY_AUTO_2, UiResourceConstant.VF_TEXT_RAIN_SENSIBILITY_AUTO_2);
        int brandName = VehicleSettingsPropertyPool.getInstance().getVehicleBrandConfig();
        if (brandName == VehicleHmiConstants.BrandConfig.FIAT
                || brandName == VehicleHmiConstants.BrandConfig.FIAT_PROFESSIONAL) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                    UiResourceConstant.FIAT_MIRROR_RAIN_SENSOR);
        } else if (brandName == VehicleHmiConstants.BrandConfig.CHRYSLER
                || brandName == VehicleHmiConstants.BrandConfig.JEEP
                || brandName == VehicleHmiConstants.BrandConfig.RAM
                || brandName == VehicleHmiConstants.BrandConfig.DODGE
                || mPnetArchitecture) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                    UiResourceConstant.MIRROR_RAIN_SENSOR);
        } else {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                    UiResourceConstant.FIAT_MIRROR_RAIN_SENSOR);
        }
    }

    /**
     * @brief Property to string Doors and locks
     */
    private void propertyToStringDoorsAndLocks() {

        int vehicleModel = mVsmServiceInterfaceManager
                .getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                UiResourceConstant.DOORS_SOUND_HORN_WITH_LOCK);
        if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.RENEGADE
                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                    UiResourceConstant.DOORS_SOUND_HORN_WITH_LOCK);
        } else {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                    UiResourceConstant.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK);
        }
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                UiResourceConstant.DOORS_AUTO_UNLOCK_ON_EXIT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                UiResourceConstant.DOORS_AUTO_DOOR_LOCKS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,
                UiResourceConstant.DOORS_FLASH_LIGHTS_WITH_LOCK);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                UiResourceConstant.DOORS_SOUND_HORN_WITH_REMOTE_START);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                UiResourceConstant.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS,
                UiResourceConstant.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB,
                UiResourceConstant.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                UiResourceConstant.DOORS_POWER_LIFT_GATE_ALERT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT,
                UiResourceConstant.DOORS_SLIDING_DOOR_ALERT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                UiResourceConstant.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                UiResourceConstant.DOORS_HANDS_FREE_POWER_LIFT_GATE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR,
                UiResourceConstant.DOORS_HANDS_FREE_POWER_SLIDING_DOOR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE,
                UiResourceConstant.TARGET_BATTERY_LEVEL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.SOUND_HORN_WITH_LOCK_OFF,
                UiResourceConstant.SOUND_HORN_WITH_LOCK_SHL_OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.SOUND_HORN_WITH_LOCK_FIRST_PRESS,
                UiResourceConstant.SOUND_HORN_WITH_LOCK_FIRST_PRESS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.SOUND_HORN_WITH_LOCK_SECOND_PRESS,
                UiResourceConstant.SOUND_HORN_WITH_LOCK_SECOND_PRESS);

        int brandName = VehicleSettingsPropertyPool.getInstance().getVehicleBrandConfig();
        if (brandName == VehicleHmiConstants.BrandConfig.FIAT
                || brandName == VehicleHmiConstants.BrandConfig.FIAT_PROFESSIONAL) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK,
                    UiResourceConstant.FIAT_DOORS_PASSIVE_ENTRY_UNLOCK);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                    UiResourceConstant.FIAT_DOORS_PASSIVE_ENTRY);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
                    UiResourceConstant.FIAT_DOORS_PASSIVE_ENTRY);
        } else if (brandName == VehicleHmiConstants.BrandConfig.CHRYSLER
                || brandName == VehicleHmiConstants.BrandConfig.JEEP
                || brandName == VehicleHmiConstants.BrandConfig.RAM
                || brandName == VehicleHmiConstants.BrandConfig.DODGE
                || mPnetArchitecture) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK,
                    UiResourceConstant.DOORS_PASSIVE_ENTRY_UNLOCK);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                    UiResourceConstant.DOORS_PASSIVE_ENTRY);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
                    UiResourceConstant.DOORS_PASSIVE_ENTRY);
        } else {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK,
                    UiResourceConstant.DOORS_PASSIVE_ENTRY_UNLOCK);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                    UiResourceConstant.DOORS_PASSIVE_ENTRY);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
                    UiResourceConstant.DOORS_PASSIVE_ENTRY);
        }
    }

    /**
     * @brief Property to string Safety and Assistance
     */
    private void propertyToStringSafetyAssistance() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT,
                UiResourceConstant.SAFETY_ACTIVE_LANE_MANAGEMENT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE,
                UiResourceConstant.SAFETY_ACTIVE_PARK_MODE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                UiResourceConstant.SAFETY_ACTIVE_PARK_PROX_CHIME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT,
                UiResourceConstant.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                UiResourceConstant.SAFETY_PADDLE_SHIFTERS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                UiResourceConstant.SAFETY_POWER_SIDE_STEP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                UiResourceConstant.SAFETY_HILL_START_ASSIST);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                UiResourceConstant.SAFETY_TIRE_FILL_ASSIST);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_CHIME_VOLUME,
                UiResourceConstant.SAFETY_CHIME_VOLUME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME,
                UiResourceConstant.SDW_CHIME_VOLUME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                UiResourceConstant.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING,
                UiResourceConstant.SAFETY_SIDE_DISTANCE_WARNING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
                UiResourceConstant.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
                UiResourceConstant.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                UiResourceConstant.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                UiResourceConstant.REAR_SEAT_ALERT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23,
                UiResourceConstant.REAR_SEAT_ALERT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23,
                UiResourceConstant.TRAFFIC_SIGN_ASSIST_OFFSET);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23,
                UiResourceConstant.TRAFFIC_SIGN_ASSIST_OFFSET);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.NIGHT_VISION,
                UiResourceConstant.NIGHT_VISION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                UiResourceConstant.SDW_SETTING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SEAT_BELT_PULL,
                UiResourceConstant.SEAT_BELT_PULL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
                UiResourceConstant.STEERING_WHEEL_VIBRATION);

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                UiResourceConstant.PEDESTRIAN_EMERGENCY_BREAKING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PEDESTRIAN_EMERGENCY_BRAKING,
                UiResourceConstant.PEDESTRIAN_EMERGENCY_BREAKING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                UiResourceConstant.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.STEER_FEEL,
                UiResourceConstant.SAFETY_STEERING_FELL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
                UiResourceConstant.POWER_LEVEL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                UiResourceConstant.UNITS_FUEL_CONSUMPTION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                UiResourceConstant.HP_UNITS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_OFF,
                UiResourceConstant.OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_VISUAL,
                UiResourceConstant.VISUAL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                .TRAFFIC_SIGN_ASSIST_WARNING_VISUAL_PLUS_CHIME, UiResourceConstant.VISUAL_PLUS_CHIME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LM_STEERING_ASSIST,
                UiResourceConstant.STEERING_ASSIST);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LM_VIBRATION,
                UiResourceConstant.VIBRATION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LM_VIBRATION_STEERING_ASSIST,
                UiResourceConstant.VIBRATION_STEERING_ASSIST);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LMS_LOW,
                UiResourceConstant.LOW);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LMS_MED,
                UiResourceConstant.MEDIUM);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LMS_HIGH,
                UiResourceConstant.HIGH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LSW_EARLY,
                UiResourceConstant.EARLY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LSW_MED,
                UiResourceConstant.MEDIUM);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LSW_LATE,
                UiResourceConstant.LATE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.BSA_LIGHTS,
                UiResourceConstant.BSA_LIGHTS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.BSA_OFF,
                UiResourceConstant.BSA_OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.BSA_LIGHTS_AND_CHIME,
                UiResourceConstant.BSA_LIGHTS_AND_CHIME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_WARNING_EARLY,
                UiResourceConstant.LSW_EARLY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_WARNING_MED,
                UiResourceConstant.LSW_MED);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_WARNING_LATE,
                UiResourceConstant.LSW_LATE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                .LANE_SENSE_STRENGTH_LOW, UiResourceConstant.LOW);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                .LANE_SENSE_STRENGTH_MED, UiResourceConstant.MED);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                .LANE_SENSE_STRENGTH_HIGH, UiResourceConstant.HIGH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.NEW_SPEED_ZONE_INDICATION_OFF,
                UiResourceConstant.OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.NEW_SPEED_ZONE_INDICATION_VISUAL,
                UiResourceConstant.VISUAL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                .NEW_SPEED_ZONE_INDICATION_VISUAL_CHIME, UiResourceConstant.VISUAL_CHIME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_LOW,
                UiResourceConstant.LOW);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_MED,
                UiResourceConstant.MED);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_HIGH,
                UiResourceConstant.HIGH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FCS_NEAR,
                UiResourceConstant.KEYSENSE_NEAR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FCS_MED,
                UiResourceConstant.KEYSENSE_MED);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FCS_FAR,
                UiResourceConstant.KEYSENSE_FAR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FCW_OFF,
                UiResourceConstant.WARNING_OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FCW_ONLY_WARNING,
                UiResourceConstant.ONLY_WARNING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FCW_ONLY_BRAKE,
                UiResourceConstant.FORWARD_COLLISION_WARNING_ACTIVE_BRAKING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.FCW_WARNING_AND_BRAKE,
                UiResourceConstant.WARNINGACTIVEBRAKING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PED_WARNING_AND_BRAKE,
                UiResourceConstant.WARNINGACTIVEBRAKING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PED_EM_OFF,
                UiResourceConstant.OFF);

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                UiResourceConstant.SAFETY_NEW_SPEED_ZONE_INDICATION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                UiResourceConstant.SAFETY_TRAFFIC_SIGN_ASSIST);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                UiResourceConstant.SAFETY_INTELLIGENT_SPEED_LIMITER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                        .SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION,
                UiResourceConstant.SAFETY_INTELLIGENT_SPEED_LIMITER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SteeringFeel
                .NORMAL, UiResourceConstant.STEEL_FEEL_NORMAL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SteeringFeel
                .SPORT, UiResourceConstant.STEEL_FEEL_SPORT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SteeringFeel
                .COMFORT, UiResourceConstant.STEEL_FEEL_COMFORT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.IntelligentSpeedLimit
                .CONFIRMATION, UiResourceConstant.INTELLIGENT_SPEED_LIMITER_CONFIRMATION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.IntelligentSpeedLimit
                .AUTOMATIC, UiResourceConstant.INTELLIGENT_SPEED_LIMITER_AUTOMATIC);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.RemoteDoorUnlock
                        .SOUND_REMOTE_DOOR_UNLOCK_DRIVER,
                UiResourceConstant.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_DRIVER_DOOR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.RemoteDoorUnlock
                        .SOUND_REMOTE_DOOR_UNLOCK_ALL,
                UiResourceConstant.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                        .PASSIVE_ENTRY_SELECTION_OFF,
                UiResourceConstant.OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                        .PASSIVE_ENTRY_SELECTION_APPROACH_DOOR,
                UiResourceConstant.PASSIVE_ENTRY_UNLOCK_APPROACH_DOOR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption
                        .PASSIVE_ENTRY_SELECTION_ALL_DOORS,
                UiResourceConstant.FIRST_PRESS_OFF_KEY_FOB_UNLOCKS_ALL_DOORS);

        int brancName = VehicleSettingsPropertyPool.getInstance().getVehicleBrandConfig();
        if (brancName == VehicleHmiConstants.BrandConfig.FIAT
                || brancName == VehicleHmiConstants.BrandConfig.FIAT_PROFESSIONAL) {

            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    UiResourceConstant.FIAT_SAFETY_AUTOMATIC_EMERGENCY_BRAKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                    UiResourceConstant.FIAT_SAFETY_TRAFFIC_SIGN_ASSIST);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    UiResourceConstant.FIAT_SAFETY_TRAFFIC_SIGN_ASSIST_WARNING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    UiResourceConstant.FIAT_SAFETY_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    UiResourceConstant.FIAT_SAFETY_FRONT_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    UiResourceConstant.FIAT_SAFETY_REAR_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE,
                    UiResourceConstant.FIAT_SAFETY_LANE_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    UiResourceConstant.FIAT_SAFETY_LANE_SENSE_WARNING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    UiResourceConstant.FIAT_SAFETY_LANE_SENSE_STRENGTH);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                    UiResourceConstant.FIAT_DROWSY_DRIVER_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    UiResourceConstant.FIAT_SAFETY_BLIND_SPOT_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                    UiResourceConstant.FIAT_SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_POST_COLLISION_BRAKING,
                    UiResourceConstant.SAFETY_POST_COLLISION_BRAKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.HIGHWAY_ASSIST,
                    UiResourceConstant.FIAT_HIGHWAY_ASSIST);

            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING,
                        UiResourceConstant.FIAT_FORWARD_COLLISION_WARNING_ACTIVE_BRAKING_NEW);
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
                        UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_SENSITIVITY_NEW);
            } else {
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING,
                        UiResourceConstant.FIAT_AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING);
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
                        UiResourceConstant.FIAT_AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITVTY);
            }
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING,
                    UiResourceConstant.FIAT_AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WNING_ACTV_BRKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING,
                    UiResourceConstant.FIAT_AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING);
        } else if (brancName == VehicleHmiConstants.BrandConfig.CHRYSLER
                || brancName == VehicleHmiConstants.BrandConfig.JEEP
                || brancName == VehicleHmiConstants.BrandConfig.RAM
                || brancName == VehicleHmiConstants.BrandConfig.DODGE
                || mPnetArchitecture) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    UiResourceConstant.SAFETY_AUTOMATIC_EMERGENCY_BRAKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                    UiResourceConstant.SAFETY_TRAFFIC_SIGN_ASSIST);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    UiResourceConstant.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    UiResourceConstant.SAFETY_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                    UiResourceConstant.SAFETY_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    UiResourceConstant.SAFETY_FRONT_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    UiResourceConstant.SAFETY_REAR_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE,
                    UiResourceConstant.SAFETY_LANE_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    UiResourceConstant.SAFETY_LANE_SENSE_WARNING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    UiResourceConstant.SAFETY_LANE_SENSE_STRENGTH);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                    UiResourceConstant.DROWSY_DRIVER_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    UiResourceConstant.SAFETY_BLIND_SPOT_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                    UiResourceConstant.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.HIGHWAY_ASSIST,
                    UiResourceConstant.HIGHWAY_ASSIST);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING,
                    UiResourceConstant.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
                    UiResourceConstant.AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITVTY);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING,
                    UiResourceConstant.AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WNING_ACTV_BRKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING,
                    UiResourceConstant.AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING);
        } else if (brancName == VehicleHmiConstants.BrandConfig.MASERATI) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    UiResourceConstant.MASERATI_SAFETY_AUTOMATIC_EMERGENCY_BRAKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    UiResourceConstant.MASERATI_SAFETY_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    UiResourceConstant.MASERATI_SAFETY_FRONT_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    UiResourceConstant.MASERATI_SAFETY_REAR_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                    UiResourceConstant.SAFETY_INTELLIGENT_SPEED_LIMITER_OPTIONS);
        } else {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING,
                    UiResourceConstant.FIAT_SAFETY_AUTOMATIC_EMERGENCY_BRAKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                    UiResourceConstant.FIAT_SAFETY_TRAFFIC_SIGN_ASSIST);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    UiResourceConstant.FIAT_SAFETY_TRAFFIC_SIGN_ASSIST_WARNING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    UiResourceConstant.FIAT_SAFETY_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    UiResourceConstant.FIAT_SAFETY_FRONT_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    UiResourceConstant.FIAT_SAFETY_REAR_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE,
                    UiResourceConstant.FIAT_SAFETY_LANE_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    UiResourceConstant.FIAT_SAFETY_LANE_SENSE_WARNING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    UiResourceConstant.FIAT_SAFETY_LANE_SENSE_STRENGTH);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                    UiResourceConstant.FIAT_DROWSY_DRIVER_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    UiResourceConstant.FIAT_SAFETY_BLIND_SPOT_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                    UiResourceConstant.FIAT_SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.HIGHWAY_ASSIST,
                    UiResourceConstant.FIAT_HIGHWAY_ASSIST);
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING,
                        UiResourceConstant.FIAT_FORWARD_COLLISION_WARNING_ACTIVE_BRAKING_NEW);
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
                        UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_SENSITIVITY_NEW);

            } else {
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING,
                        UiResourceConstant.FIAT_AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING);
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
                        UiResourceConstant.FIAT_AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITVTY);

            }
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING,
                    UiResourceConstant.FIAT_AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WNING_ACTV_BRKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING,
                    UiResourceConstant.FIAT_AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING);
        }
    }

    /**
     * @brief Property to string Display
     */
    private void propertyToStringLights() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                UiResourceConstant.LIGHT_CORNERING_LIGHTS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                UiResourceConstant.LIGHT_HEADLIGHT_OFF_DELAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS,
                UiResourceConstant.LIGHT_GREETING_LIGHTS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
                UiResourceConstant.LIGHT_GREETING_LIGHTS);

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                UiResourceConstant.LIGHT_DAYTIME_RUNNING_LIGHTS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                UiResourceConstant.LIGHT_INTERIOR_AMBIENT_LIGHTING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                UiResourceConstant.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                UiResourceConstant.LIGHT_HEADLIGHTS_WITH_WIPERS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_STEERING_DIRECTED_LIGHTS,
                UiResourceConstant.LIGHT_STEERING_DIRECTED_LIGHTS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP,
                UiResourceConstant.LIGHT_HEADLIGHT_DIP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                UiResourceConstant.LIGHT_FLASH_LIGHTS_WITH_LOCK);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                UiResourceConstant.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                UiResourceConstant.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                UiResourceConstant.LIGHT_INTERIOR_ACCENT_LIGHTING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU,
                UiResourceConstant.PROXIMITY_WAKEUP);
        int brandName = VehicleSettingsPropertyPool.getInstance().getVehicleBrandConfig();
        if (brandName == VehicleHmiConstants.BrandConfig.FIAT
                || brandName == VehicleHmiConstants.BrandConfig.FIAT_PROFESSIONAL) {

            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                    UiResourceConstant.FIAT_LIGHT_HEADLIGHT_SENSITIVITY);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    UiResourceConstant.FIAT_LIGHT_AUTO_DIM_HIGH_BEAMS);
        } else if (brandName == VehicleHmiConstants.BrandConfig.CHRYSLER
                || brandName == VehicleHmiConstants.BrandConfig.JEEP
                || brandName == VehicleHmiConstants.BrandConfig.RAM
                || brandName == VehicleHmiConstants.BrandConfig.DODGE
                || mPnetArchitecture) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                    UiResourceConstant.LIGHT_HEADLIGHT_SENSITIVITY);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    UiResourceConstant.LIGHT_AUTO_DIM_HIGH_BEAMS);
        } else {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                    UiResourceConstant.LIGHT_HEADLIGHT_SENSITIVITY);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    UiResourceConstant.LIGHT_AUTO_DIM_HIGH_BEAMS);
        }
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS,
                UiResourceConstant.LIGHT_ADAPTIVE_FRONT_LIGHTS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING,
                UiResourceConstant.LIGHT_SIGNATURE_LIGHTING);
    }

    /**
     * @brief Property to string Display
     */
    private void propertyToStringDisplay() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_MODE,
                UiResourceConstant.DISPLAY_MODE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
                UiResourceConstant.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                UiResourceConstant.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SELEC_TERRAIN_THEME,
                UiResourceConstant.DISPLAY_SELEC_TERRAIN_THEME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_1,
                UiResourceConstant.DISPLAY_JEEP_1);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_2,
                UiResourceConstant.DISPLAY_JEEP_2);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_3,
                UiResourceConstant.DISPLAY_JEEP_3);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_4,
                UiResourceConstant.DISPLAY_JEEP_4);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SELEC_TRACK_THEME,
                UiResourceConstant.DISPLAY_SELEC_TRACK_THEME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_1,
                UiResourceConstant.DISPLAY_FIAT_1);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_2,
                UiResourceConstant.DISPLAY_FIAT_2);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_3,
                UiResourceConstant.DISPLAY_FIAT_3);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_4,
                UiResourceConstant.DISPLAY_FIAT_4);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP,
                UiResourceConstant.READY_TO_DRIVE_POP_UP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                UiResourceConstant.PHONE_POP_UPS_DISPLAY_IN_CLUSTER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                UiResourceConstant.FUEL_SAVER_DISPLAY_IN_CLUSTER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_TEXT_SIZE,
                UiResourceConstant.SYSTEM_TEXT_SIZE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS,
                UiResourceConstant.SHOW_MAIN_CATEGORY_BAR_LABELS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP,
                UiResourceConstant.TOUCH_SCREEN_BEEP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND,
                UiResourceConstant.WELCOME_ONBOARD_SOUND);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS,
                UiResourceConstant.DISPLAY_UNITS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.UNIT_SET,
                UiResourceConstant.UNITS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME,
                UiResourceConstant.DISPLAY_SET_THEME);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.THEME_MODE,
                UiResourceConstant.THEME_MODE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                UiResourceConstant.DISPLAY_PHONE_REPETITION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN,
                UiResourceConstant.DISPLAY_NAV_TURN_BY_TURN);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                UiResourceConstant.DISPLAY_AUTO_SHOW_OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS,
                UiResourceConstant.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.AUTO_SHOW_OFF,
                UiResourceConstant.OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.AUTO_SHOW_FORWARD_FACING_CAMERA,
                UiResourceConstant.FORWARD_FACING_CAMERA);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.AUTO_SHOW_OFF_ROAD_PAGES,
                UiResourceConstant.OFF_ROAD_PAGES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ALWAYS,
                UiResourceConstant.ALWAYS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ONCE_A_DAY,
                UiResourceConstant.ONCE_A_DAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_NEVER,
                UiResourceConstant.NEVER);
    }

    /**
     * @brief Property to string Clock and Date
     */
    private void propertyToStringClockAndDate() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TIME_CONVERSION,
                UiResourceConstant.TIME_CONVERSION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SET_DATE,
                UiResourceConstant.SET_DATE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SET_DATE_DAY,
                UiResourceConstant.SET_DATE_DAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH,
                UiResourceConstant.SET_DATE_MONTH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR,
                UiResourceConstant.SET_DATE_YEAR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS,
                UiResourceConstant.SYNC_TIME_WITH_GPS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS,
                UiResourceConstant.SET_TIME_HOURS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SET_TIME_MINUTES,
                UiResourceConstant.SET_TIME_MINUTES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                UiResourceConstant.TIME_FORMAT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR,
                UiResourceConstant.SHOW_TIME_IN_STATUS_BAR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DATE_DD_MM_YY,
                UiResourceConstant.DATE_DD_MM_YY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DATE_MM_DD_YY,
                UiResourceConstant.DATE_MM_DD_YY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DATE_YY_MM_DD,
                UiResourceConstant.DATE_YY_DD_MM);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SHOW_TIME_DURING_SCREEN_OFF,
                UiResourceConstant.SHOW_TIME_DURING_SCREEN_OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF,
                UiResourceConstant.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF);
    }

    /**
     * @brief Property to string Key Sense
     */
    private void propertyToStringForKeySense() {
        Log.e("propertyToStringForKeySense", "PARK_SENSE_STRENGTH_LOW");

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                UiResourceConstant.KEYSENSE_MAXIMUM_VEHICLE_SPEED);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                UiResourceConstant.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                UiResourceConstant.KEYSENSE_EARLIER_LOW_FUEL_ALERT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_NEAR,
                UiResourceConstant.KEYSENSE_NEAR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED,
                UiResourceConstant.KEYSENSE_MED);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_FAR,
                UiResourceConstant.KEYSENSE_FAR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_LOW,
                UiResourceConstant.LOW);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_MED,
                UiResourceConstant.MED);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_HIGH,
                UiResourceConstant.HIGH);

        int brandName = VehicleSettingsPropertyPool.getInstance().getVehicleBrandConfig();
        if (brandName == VehicleHmiConstants.BrandConfig.FIAT
                || brandName == VehicleHmiConstants.BrandConfig.FIAT_PROFESSIONAL) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
                    UiResourceConstant.FIAT_KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    UiResourceConstant.FIAT_KEYSENSE_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    UiResourceConstant.FIAT_KEYSENSE_FRONT_PARKSENSE_VOLUME);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    UiResourceConstant.FIAT_KEYSENSE_REAR_PARKSENSE_VOLUME);
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                        UiResourceConstant.FIAT_FORWARD_COLLISION_WARNING_ACTIVE_BRAKING_NEW);
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                        UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_SENSITIVITY_NEW);
            } else {
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                        UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_WARNING);
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                        UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
            }

            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                    UiResourceConstant.FIAT_KEYSENSE_BLIND_SPOT_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING,
                    UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING);
        } else if (brandName == VehicleHmiConstants.BrandConfig.CHRYSLER
                || brandName == VehicleHmiConstants.BrandConfig.JEEP
                || brandName == VehicleHmiConstants.BrandConfig.RAM
                || brandName == VehicleHmiConstants.BrandConfig.DODGE
                || mPnetArchitecture) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
                    UiResourceConstant.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    UiResourceConstant.KEYSENSE_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                    UiResourceConstant.KEYSENSE_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    UiResourceConstant.KEYSENSE_FRONT_PARKSENSE_VOLUME);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    UiResourceConstant.KEYSENSE_REAR_PARKSENSE_VOLUME);

            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE,
                    UiResourceConstant.KEYSENSE_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                    UiResourceConstant.KEYSENSE_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                    UiResourceConstant.KEYSENSE_FRONT_PARKSENSE_VOLUME);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                    UiResourceConstant.SAFETY_REAR_PARK_SENSE);

            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                    UiResourceConstant.KEYSENSE_BLIND_SPOT_ALERT);

            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
                    UiResourceConstant.KEYSENSE_FORWARD_COLLISION_WARNING);

            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    UiResourceConstant.KEYSENSE_FORWARD_COLLISION_WARNING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                    UiResourceConstant.KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    UiResourceConstant.KEYSENSE_FORWARD_COLLISION_WARNING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    UiResourceConstant.KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING,
                    UiResourceConstant.KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING);
        } else if (brandName == VehicleHmiConstants.BrandConfig.MASERATI) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
                    UiResourceConstant.MASERATI_KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    UiResourceConstant.FIAT_KEYSENSE_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                    UiResourceConstant.KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    UiResourceConstant.FIAT_KEYSENSE_FRONT_PARKSENSE_VOLUME);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    UiResourceConstant.FIAT_KEYSENSE_REAR_PARKSENSE_VOLUME);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING,
                    UiResourceConstant.MASERATI_KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING);
        } else {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING,
                    UiResourceConstant.FIAT_KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    UiResourceConstant.FIAT_KEYSENSE_PARK_SENSE);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    UiResourceConstant.FIAT_KEYSENSE_FRONT_PARKSENSE_VOLUME);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    UiResourceConstant.FIAT_KEYSENSE_REAR_PARKSENSE_VOLUME);
            if (mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                        UiResourceConstant.FIAT_FORWARD_COLLISION_WARNING_ACTIVE_BRAKING_NEW);
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                        UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_SENSITIVITY_NEW);
            } else {
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                        UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_WARNING);
                PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                        UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
            }

            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                    UiResourceConstant.FIAT_KEYSENSE_BLIND_SPOT_ALERT);
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                            .KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING,
                    UiResourceConstant.FIAT_KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING);
        }
    }

    /**
     * @brief Property to string Trailer Settings
     */
    private void propertyToStringForTrailerSettings() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA,
                UiResourceConstant.TRAILER_SETTING_TRAILER_SURROUND_CAMERA);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4);

    }

    /**
     * @brief Property to string Trailer current Settings
     */
    private void propertyToStringForTrailerOneSettings() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                UiResourceConstant.TRAILER_SETTING_BRAKING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                UiResourceConstant.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV,
                UiResourceConstant.TRAILER_SETTING_TOW_NAV);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING,
                UiResourceConstant.TRAILER_SETTING_TRAILER_REVERSE_STREEING);
    }

    /**
     * @brief Property to string Trailer current Settings
     */
    private void propertyToStringForTrailerTwoSettings() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                UiResourceConstant.TRAILER_SETTING_BRAKING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                UiResourceConstant.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV,
                UiResourceConstant.TRAILER_SETTING_TOW_NAV);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING,
                UiResourceConstant.TRAILER_SETTING_TRAILER_REVERSE_STREEING);

    }

    /**
     * @brief Property to string Trailer current Settings
     */
    private void propertyToStringForTrailerThreeSettings() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                UiResourceConstant.TRAILER_SETTING_BRAKING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                UiResourceConstant.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV,
                UiResourceConstant.TRAILER_SETTING_TOW_NAV);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING,
                UiResourceConstant.TRAILER_SETTING_TRAILER_REVERSE_STREEING);

    }

    /**
     * @brief Property to string Trailer current Settings
     */
    private void propertyToStringForTrailerFourSettings() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                UiResourceConstant.TRAILER_SETTING_BRAKING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                UiResourceConstant.TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV,
                UiResourceConstant.TRAILER_SETTING_TOW_NAV);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING,
                UiResourceConstant.TRAILER_SETTING_TRAILER_REVERSE_STREEING);

    }

    /**
     * @brief Property to string Trailer Braking Settings
     */
    private void propertyToStringForTrailerSettingsBraking() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_L_E_O_H,
                UiResourceConstant.TRAILER_SETTING_BRAKING_L_E_O_H);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_HEAVY_ELECTRIC,
                UiResourceConstant.TRAILER_SETTING_BRAKING_HEAVY_ELECTRIC);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_L_E_S_N,
                UiResourceConstant.TRAILER_SETTING_BRAKING_L_E_S_N);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_H_E_O_H,
                UiResourceConstant.TRAILER_SETTING_BRAKING_H_E_O_H);
    }

    /**
     * @brief Property to string Trailer Tow Nav Settings
     */
    private void propertyToStringForTrailerSettingsTowNav() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV,
                UiResourceConstant.TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT,
                UiResourceConstant.TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_TRAILER_INFO,
                UiResourceConstant.TRAILER_SETTING_TOW_NAV_TRAILER_INFO);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO,
                UiResourceConstant.TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO,
                UiResourceConstant.TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO);
    }

    /**
     * @brief Property to string Trailer name Settings
     */
    private void propertyToStringForTrailerSettingsNames() {

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_BOAT,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_BOAT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_CAR,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_CAR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_CARGO,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_CARGO);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_DUMP,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_DUMP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_EQUIPMENT,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_EQUIP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_FLATBED,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_FLATBED);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_GOOSENECK,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_GOOSENECK);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_HORSE,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_HORSE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_TRAVEL,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_TRAVEL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_UTILITY,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_UTILITY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL,
                UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL);
    }

    /**
     * @brief Property to string Main Settings
     */
    private void propertyToStringForCameraMainSettings() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.CAMERA_FAVORITE,
                UiResourceConstant.CAMERA_FAVORITE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.CAMERA_VEHICLE,
                UiResourceConstant.CAMERA_VEHICLE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.CAMERA_TRAILER,
                UiResourceConstant.CAMERA_TRAILER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.CAMERA_AUX,
                UiResourceConstant.CAMERA_AUX);
    }

    /**
     * @brief Property to string AuxSwitch Settings.
     */
    private void propertyToStringAuxSwitch() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_ONE,
                UiResourceConstant.AUX_ONE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE,
                UiResourceConstant.AUX_TYPE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE,
                UiResourceConstant.AUX_POWER_SOURCE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                        .AUX_ONE_RECALL_LAST_STATE,
                UiResourceConstant.AUX_RECALL_LAST_STATE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_TWO,
                UiResourceConstant.AUX_TWO);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE,
                UiResourceConstant.AUX_TYPE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE,
                UiResourceConstant.AUX_POWER_SOURCE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                UiResourceConstant.AUX_RECALL_LAST_STATE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_THREE,
                UiResourceConstant.AUX_THREE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE,
                UiResourceConstant.AUX_TYPE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE,
                UiResourceConstant.AUX_POWER_SOURCE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                UiResourceConstant.AUX_RECALL_LAST_STATE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_FOUR,
                UiResourceConstant.AUX_FOUR);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE,
                UiResourceConstant.AUX_TYPE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE,
                UiResourceConstant.AUX_POWER_SOURCE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                UiResourceConstant.AUX_RECALL_LAST_STATE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_FIVE,
                UiResourceConstant.AUX_FIVE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE,
                UiResourceConstant.AUX_TYPE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE,
                UiResourceConstant.AUX_POWER_SOURCE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                        .AUX_FIVE_RECALL_LAST_STATE,
                UiResourceConstant.AUX_RECALL_LAST_STATE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_SIX,
                UiResourceConstant.AUX_SIX);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE,
                UiResourceConstant.AUX_TYPE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE,
                UiResourceConstant.AUX_POWER_SOURCE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind
                        .AUX_SIX_RECALL_LAST_STATE,
                UiResourceConstant.AUX_RECALL_LAST_STATE);
    }



    /**
     * @brief Property to string Main Settings
     */
    private void propertyToStringForMainSettings() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                UiResourceConstant.KEY_SENSE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                UiResourceConstant.LANGUAGE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DISPLAY,
                UiResourceConstant.DISPLAY);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ACCESSIBILITY_SETTINGS,
                UiResourceConstant.ACCESSIBILITY_SETTINGS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE,
                UiResourceConstant.CLOCK_AND_DATE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.CLOCK_SETTINGS,
                UiResourceConstant.CLOCK_SETTINGS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                UiResourceConstant.GEOLOCATION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LIGHTS,
                UiResourceConstant.LIGHTS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.UNITS,
                UiResourceConstant.UNITS);

        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MIRRORS,
                    UiResourceConstant.SETTINGS_MIRRORS_8_4);
        } else {

            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MIRRORS,
                    UiResourceConstant.MIRRORS);
        }
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                UiResourceConstant.DOORS_AND_LOCK);
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    UiResourceConstant.SETTINGS_SAFETY_AND_ASSISTANCE_8_4);
        } else {

            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    UiResourceConstant.SAFETY_AND_ASSISTANCE);
        }
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SUSPENSION,
                UiResourceConstant.SUSPENSION);
        if (mScreenSize.getData() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize.getData() == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                    UiResourceConstant.SETTINGS_KEY_OFF_OPTIONS_8_4);
        } else {
            PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                    UiResourceConstant.KEY_OFF_OPTIONS);

        }
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.NOTIFICATION,
                UiResourceConstant.NOTIFICATION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DNA_MESSAGE_MAIN,
                UiResourceConstant.DNA_MESSAGE_MAIN);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.RESET,
                UiResourceConstant.RESET);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SOFTWARE_UPDATES,
                UiResourceConstant.SOFTWARE_UPDATES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.BRAKES,
                UiResourceConstant.BRAKES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ENGINEERING_MODE,
                UiResourceConstant.ENGINEERING_MODE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DEALER_MODE,
                UiResourceConstant.DEALER_MODE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ANTI_THEFT,
                UiResourceConstant.ANTI_THEFT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.COMPASS,
                UiResourceConstant.COMPASS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.PHONE_BLUETOOTH,
                UiResourceConstant.PHONE_BLUETOOTH);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUDIO,
                UiResourceConstant.AUDIO);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.CAMERA,
                UiResourceConstant.CAMERA);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MY_PROFILE,
                UiResourceConstant.MY_PROFILE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SIRIUS_XM_SETTINGS,
                UiResourceConstant.SIRIUS_XM_SETTINGS);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_SET_UP,
                UiResourceConstant.RADIO_SETUP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                UiResourceConstant.SETTINGS_SEATS_COMFORT_SETUP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_INFORMATION,
                UiResourceConstant.SYSTEM_INFORMATION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.NAVIGATION,
                UiResourceConstant.SETTINGS_SYSTEM_NAVIGATION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                UiResourceConstant.TRAILER_SETTING);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUX_SWITCHES,
                UiResourceConstant.AUX_SWITCHES);
    }

    /**
     * @brief Property to string VolumeAdjustment
     */
    private void propertyToStringVolumeAdjustment() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA,
                UiResourceConstant.CONST_VOLUME_ADJ_MEDIA_TEXT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION,
                UiResourceConstant.CONST_VOLUME_ADJ_NAVIGATION_TEXT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VOLUME_PHONE,
                UiResourceConstant.CONST_VOLUME_ADJ_PHONE_TEXT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VOLUME_VOICE,
                UiResourceConstant.CONST_VOLUME_ADJ_VOICE_TEXT);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE,
                UiResourceConstant.CONST_VOLUME_ADJ_RINGTONE_TEXT);
    }

    /**
     * @brief Property to string MyProfile
     */
    private void propertyToStringMyProfile() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MY_PROFILE_MORE_OPTIONS,
                UiResourceConstant.MY_PROFILE_MORE_OPTIONS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.MY_PROFILE_UNIT_SETTINGS,
                UiResourceConstant.UNITS);
    }

    /**
     * @brief Property to string Radio Setup
     */
    private void propertyToStringRadioSetup() {
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ,
                UiResourceConstant.SETTINGS_RADIO_SETUP_TRAFFIC_ANNOUNCEMENT);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_REQ,
                UiResourceConstant.SETTINGS_RADIO_SETUP_DAB_ANNOUNCEMENT);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES,
                UiResourceConstant.SETTINGS_RADIO_SETUP_DAB);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ,
                UiResourceConstant.SETTINGS_RADIO_SETUP_ALTERNATIVE_FREQUENCY);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_REQ,
                UiResourceConstant.SETTINGS_RADIO_SETUP_REGIONAL);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_REQ,
                UiResourceConstant.SETTINGS_RADIO_SETUP_EMERGENCY_ALARM);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_SLIDESHOW);
    }

    /**
     * @brief Property to string Dab categories.
     */
    private void propertyToStringDabCategories() {
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_SELECT_ALL);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_ALARM);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_EVENT_ANNOUNCEMENT);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_FINANCIAL_REPORT);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_NEWS_FLASH);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_PROGRAM_INFORMATION);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_SPECIAL_EVENT);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_SPORT_REPORT);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_TRANSPORT_FLASH);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_WARNING_ANNOUNCEMENT);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_WEATHER_FLASH);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ,
                UiResourceConstant.SETTINGS_RADIO_DAB_SELECT_ALL);
        PROPERTY_TO_STRING_MAP.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ,
                UiResourceConstant.SETTINGS_RADIO_ROAD_TRAFFIC);
    }

    /**
     * @brief Property to string Seats & comfort.
     */
    private void propertyToStringSeatsComfort() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                UiResourceConstant.SETTINGS_SEATS_COMFORT_AUTO_ON_GC_COMFORT);

        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                UiResourceConstant.EASY_EXIT_DRIVER_SETUP);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants
                        .SettingDetailOption.AUTO_ON_COMFORT_WL_OFF,
                UiResourceConstant.OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants
                        .SettingDetailOption.AUTO_ON_COMFORT_ALL_START,
                UiResourceConstant.AUTO_ON_DRIVER_ALL_STARTS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants
                        .SettingDetailOption.AUTO_ON_COMFORT_REMOTE_START,
                UiResourceConstant.AUTO_ON_DRIVER_REMOTE_START);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants
                        .SettingDetailOption.AUTO_ON_COMFORT_REMOTE_NORMAL_START,
                UiResourceConstant.AUTO_ON_DRIVER_REMOTE_AND_NORMAL_START);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants
                        .SettingDetailOption.AUTO_ON_COMFORT_REMOTE_START_ONLY,
                UiResourceConstant.AUTO_ON_DRIVER_REMOTE_START);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants
                        .SettingDetailOption.AUTO_ON_COMFORT_COMPASS_OFF,
                UiResourceConstant.OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants
                .Kind.THIRD_ROW_POWER_LKT, UiResourceConstant.SETTINGS_SEATS_COMFORT_THIRD_ROW_LOCK);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants
                .SettingDetailOption.THIRD_ROW_POWER_OFF, UiResourceConstant.OFF);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants
                .SettingDetailOption.THIRD_ROW_POWER_LCK_ON_IGN, UiResourceConstant
                .SEATS_COMFORT_THIRD_ROW_LOCK_ON_IGN);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants
                .SettingDetailOption.THIRD_ROW_POWER_ALW_LKD, UiResourceConstant.SEATS_COMFORT_THIRD_ROW_ALW_LCKD);
    }

    /**
     * @brief Property to string System Information
     */
    private void propertyToStringSystemInfo() {
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS,
                UiResourceConstant.SYSTEM_ENCRYPTION_AND_CREDENTIALS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_OPENING_LINKS,
                UiResourceConstant.SYSTEM_OPENING_LINKS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO,
                UiResourceConstant.SYSTEM_VERSION_INFO);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_LICENSE_INFO,
                UiResourceConstant.SYSTEM_LICENSE_INFO);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.SYSTEM_FCC_ID,
                UiResourceConstant.SYSTEM_FCC_ID);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ENCRYPT_IMPORT_CREDENTIALS,
                UiResourceConstant.ENCRYPT_IMPORT_CREDENTIALS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS,
                UiResourceConstant.ENCRYPT_VIEW_MODIFY_CREDENTIALS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ENCRYPT_STORAGE_TYPE,
                UiResourceConstant.ENCRYPT_STORAGE_TYPE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS,
                UiResourceConstant.ENCRYPT_TRUSTED_CREDENTIALS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ENCRYPT_ENCRYPT_DEVICE,
                UiResourceConstant.ENCRYPT_ENCRYPT_DEVICE);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VERSION_BUILD_NUMBER,
                UiResourceConstant.VERSION_BUILD_NUMBER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VERSION_ANDROID_VERSION,
                UiResourceConstant.VERSION_ANDROID_VERSION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VERSION_SECURITY_PATCH_LEVEL,
                UiResourceConstant.VERSION_SECURITY_PATCH_LEVEL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VERSION_KERNEL_VERSION,
                UiResourceConstant.VERSION_KERNEL_VERSION);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.VERSION_DEVICE_MODEL,
                UiResourceConstant.VERSION_DEVICE_MODEL);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTANT_APPS,
                UiResourceConstant.OPENING_LINKS_INSTANT_APPS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTALLED_APPS,
                UiResourceConstant.OPENING_LINKS_INSTALLED_APPS);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LICENSE_INFO_THIRD_PARTY_LICENSES,
                UiResourceConstant.THIRD_PARTY_LICENSES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES,
                UiResourceConstant.SYSTEM_WEBVIEW_LICENSES);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM,
                UiResourceConstant.TRUSTED_CREDENTIALS_SYSTEM);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_USER,
                UiResourceConstant.TRUSTED_CREDENTIALS_USER);
        PROPERTY_TO_STRING_MAP.put(VsmServiceInterfaceConstants.Kind.DEVELOPER_OPTIONS,
                UiResourceConstant.DEVELOPER_OPTIONS);
    }

    /**
     * @param context : Application context
     * @param option  : Option Id
     * @return String : Storage Type option name.
     * @brief This method gives string value of Storage Type
     */
    public String getStorageTypeOption(Context context, int option) {
        TraceLog.entryLog();
        String value = VehicleHmiConstants.BLANK_STRING_VALUE;
        if (option == SysInterfaceConstant.StorageType.HARDWARE_BACKED) {
            value = getStringResource(context, UiResourceConstant.STORAGE_TYPE_HARDWARE);
        } else if (option == SysInterfaceConstant.StorageType.SOFTWARE_ONLY) {
            value = getStringResource(context, UiResourceConstant.STORAGE_TYPE_SOFTWARE);
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown storage type");
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * @param context : Application context
     * @return String : Encrypt Device Value.
     * @brief This method gives string value of Encrypt Device
     */
    public String getEncryptDeviceValue(Context context) {
        TraceLog.entryLog();
        String value = getStringResource(context, UiResourceConstant.NOT_SUPPORTED);
        TraceLog.exitLog();
        return value;
    }

    /**
     * @param seconds : value of seconds to be converted to the format HH:MM:SS.
     * @return String : returns the converted string time format
     * @brief Method  to convert seconds to time format HH:MM:SS.
     */
    @Override
    public String convertToTimeFormat(int seconds) {
        TraceLog.entryLog();

        String time;
        if (seconds == 0) {
            time = VehicleHmiConstants.TRAVEL_TIME_RESET_VALUE;
        } else {
            LocalTime timeOfDay = LocalTime.ofSecondOfDay(seconds);
            time = timeOfDay.toString();
        }

        TraceLog.exitLog();
        return time;
    }

    /**
     * @param settingId   : value of settingId for which Button Type is needed.
     * @param optionsList : Setting option list
     * @return int : returns the button type
     * @brief Method  to convert seconds to time format HH:MM:SS.
     */
    @Override
    public int getButtonType(int settingId, int[] optionsList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "getButtonType: settingId : " + settingId);
        int buttonType = 0;
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_STEERING_DIRECTED_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP:
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR:
            case VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
            case VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:
            case VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:
            case VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS:
            case VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR:
            case VsmServiceInterfaceConstants.Kind.SHOW_TIME_DURING_SCREEN_OFF:
            case VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF:
            case VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP:
            case VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS:
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
            case VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER:
            case VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT:
            case VsmServiceInterfaceConstants.Kind.VIDEO_BUTTON_PLAYBACK:
            case VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO:
            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
            case VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_FORWARD_COLLISION_WARNING_ACTIVE_BREAKING:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR:
            case VsmServiceInterfaceConstants.Kind.AUTOMATIC_EMERGENCY_BRAKING_ACTIVE_BRAKING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
            case VsmServiceInterfaceConstants.Kind.SAFETY_POST_COLLISION_BRAKING:
            case VsmServiceInterfaceConstants.Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB:
            case VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE:
            case VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:
            case VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT:
            case VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR:
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:
            case VsmServiceInterfaceConstants.Kind.GEOLOCATION:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN:
            case VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL:
            case VsmServiceInterfaceConstants.Kind.ENABLE_TWO_ACTIVE_PHONES:
            case VsmServiceInterfaceConstants.Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER:
            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:
            case VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION:
            case VsmServiceInterfaceConstants.Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS:
            case VsmServiceInterfaceConstants.Kind.NIGHT_VISION:
            case VsmServiceInterfaceConstants.Kind.EASY_EXIT_D:
            case SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_REQ:
            case SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ:
            case SysInterfaceConstant.Kind.RADIO_REGIONAL_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_ALARM_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ:
            case SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_REQ:
            case SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_REQ:
            case VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTANT_APPS:
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING:
            case SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ:
            case VsmServiceInterfaceConstants.Kind.PROXIMITY_WU:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_SOUND:
            case VsmServiceInterfaceConstants.Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST:
            case VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT:
            case VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES:
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES:
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES:
            case VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE:
            case VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE:
            case VsmServiceInterfaceConstants.Kind.RADIO_DAB_SLIDESHOW_REQ:
            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT:
            case VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23:
                buttonType = VsmServiceInterfaceConstants.ButtonType.TOGGLE;
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_TRAILER_ADV_INFO:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_TRAILER_INFO:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_TRAILER_COMMERCIAL_INFO:
                buttonType = VsmServiceInterfaceConstants.ButtonType.ARROW_WITH_SPACE;
                break;
            case SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ:
                buttonType = VsmServiceInterfaceConstants.ButtonType.BUTTONS;
                break;

            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
            case VsmServiceInterfaceConstants.Kind.SET_TIME_HOURS:
            case VsmServiceInterfaceConstants.Kind.SET_TIME_MINUTES:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF:
            case VsmServiceInterfaceConstants.Kind.SET_DATE_DAY:
            case VsmServiceInterfaceConstants.Kind.SET_DATE_MONTH:
            case VsmServiceInterfaceConstants.Kind.SET_DATE_YEAR:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY:
            case VsmServiceInterfaceConstants.Kind.VOLUME_VOICE:
            case VsmServiceInterfaceConstants.Kind.VOLUME_PHONE:
            case VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA:
            case VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION:
            case VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE:
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
            case VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE:
            case VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23:
            case VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23:
                buttonType = VsmServiceInterfaceConstants.ButtonType.SELECTOR;
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:
            case VsmServiceInterfaceConstants.Kind.UNIT_SET:
            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS:
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_MODE:
            case SysInterfaceConstant.Kind.THEME_MODE:
            case VsmServiceInterfaceConstants.Kind.SYSTEM_TEXT_SIZE:
            case VsmServiceInterfaceConstants.Kind.SAFETY_CHIME_VOLUME:
            case VsmServiceInterfaceConstants.Kind
                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind
                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind
                    .AUTOMATIC_EMERGENCY_FORWORD_COLLISION_WARNING_ACTIVE_BREAKING:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:
            case VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME:
            case VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP:
            case VsmServiceInterfaceConstants.Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS:
            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
            case VsmServiceInterfaceConstants.Kind.TIME_CONVERSION:
            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER_W_OUT_CONFIRMATION:
            case VsmServiceInterfaceConstants.Kind.SEAT_BELT_PULL:
            case VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS:
            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
            case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:
                buttonType = VsmServiceInterfaceConstants.ButtonType.RADIO;
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_SIDE_DISTANCE_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_ACTIVE_LANE_MANAGEMENT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_AUTOMATIC_EMERGENCY_BRAKING:
            case VsmServiceInterfaceConstants.Kind.DATE_DD_MM_YY:
            case VsmServiceInterfaceConstants.Kind.DATE_MM_DD_YY:
            case VsmServiceInterfaceConstants.Kind.DATE_YY_MM_DD:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME:
            case VsmServiceInterfaceConstants.Kind.SET_DATE:
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE:
            case VsmServiceInterfaceConstants.Kind.EQUALIZER:
            case VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME:
            case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND:
            case VsmServiceInterfaceConstants.Kind.LOUDNESS:
            case VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET:
            case VsmServiceInterfaceConstants.Kind.AUTO_PLAY:
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
            case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
            case VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT:
            case VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER:
            case VsmServiceInterfaceConstants.Kind.AUDIO:
            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
            case VsmServiceInterfaceConstants.Kind.MY_PROFILE_MORE_OPTIONS:
            case VsmServiceInterfaceConstants.Kind.UNITS:
            case VsmServiceInterfaceConstants.Kind.HIGHWAY_ASSIST:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE:
            case VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION:
            case VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER:
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION:
            case VsmServiceInterfaceConstants.Kind.RESET_WIFI_PASSWORD_PROJECTION:
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS:
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION:
            case VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET:
            case VsmServiceInterfaceConstants.Kind.SYSTEM_ENCRYPTION_AND_CREDENTIALS:
            case VsmServiceInterfaceConstants.Kind.SYSTEM_OPENING_LINKS:
            case VsmServiceInterfaceConstants.Kind.SYSTEM_VERSION_INFO:
            case VsmServiceInterfaceConstants.Kind.SYSTEM_LICENSE_INFO:
            case VsmServiceInterfaceConstants.Kind.SYSTEM_FCC_ID:
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_IMPORT_CREDENTIALS:
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_VIEW_MODIFY_CREDENTIALS:
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS:
            case VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTALLED_APPS:
            case VsmServiceInterfaceConstants.Kind.SIRIUS_XM_SETTINGS:
            case SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES:
            case VsmServiceInterfaceConstants.Kind.LICENSE_INFO_THIRD_PARTY_LICENSES:
            case VsmServiceInterfaceConstants.Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES:
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_SYSTEM:
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS_USER:
            case VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
            case VsmServiceInterfaceConstants.Kind.DEVELOPER_OPTIONS:
            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL:
            case VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE:
            case VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE:
            case VsmServiceInterfaceConstants.Kind.NAVIGATION:
            case VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_REVERSE_STREEING:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SURROUND_CAMERA:
            case SysInterfaceConstant.Kind.SIRIUS_XM_ACCOUNT_PROFILE_SETTINGS:
            case VsmServiceInterfaceConstants.Kind.TRAILER_REVERSE_GUIDANCE:
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4:
            case VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI:
            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX:
                buttonType = VsmServiceInterfaceConstants.ButtonType.ARROW;
                break;
            case VsmServiceInterfaceConstants.Kind.DISPLAY_SELEC_TERRAIN_THEME:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_SELEC_TRACK_THEME:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_1:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_2:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_3:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_JEEP_4:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_1:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_2:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_3:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_FIAT_4:

            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL_ONE:
            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL_TWO:
            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL_THREE:
            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL_FOUR:
            case VsmServiceInterfaceConstants.Kind.POWER_LEVEL_FIVE:
            case VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_KM_PER_KWH:
            case VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_KWH_PER_HUNDRED_KM:
            case VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_MILES_PER_KWH:
            case VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_KWH_PER_MILES:
            case VsmServiceInterfaceConstants.Kind.EV_CONSUMPTION_FUEL_MPGE:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_NAV:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TOW_NAV_SPECIFIC_ALERT:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_H_E_O_H:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_L_E_O_H:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_HEAVY_ELECTRIC:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING_L_E_S_N:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_TRAILER:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_BOAT:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_CAR:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_CARGO:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_DUMP:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_EQUIPMENT:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_FLATBED:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_GOOSENECK:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_HORSE:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_TRAVEL:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_UTILITY:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_USE_THIS_TRAILER_ONE:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_USE_THIS_TRAILER_TWO:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_USE_THIS_TRAILER_THREE:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_USE_THIS_TRAILER_FOUR:
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER:
                buttonType = VsmServiceInterfaceConstants.ButtonType.SELECT;
                break;
            case VsmServiceInterfaceConstants.Kind.CHECK_FOR_SOFTWARE_UPDATES:
            case VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES:
            case VsmServiceInterfaceConstants.Kind.REPLACE_SINGLE_TIRE:
            case VsmServiceInterfaceConstants.Kind.SET_TARGET_TIRE_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS:
                buttonType = VsmServiceInterfaceConstants.ButtonType.DEFAULT;
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:
                buttonType = VsmServiceInterfaceConstants.ButtonType.TOGGLE;
                if (optionsList != null) {
                    buttonType = VsmServiceInterfaceConstants.ButtonType.SELECTOR;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:
                buttonType = VsmServiceInterfaceConstants.ButtonType.TOGGLE;
                if (optionsList != null) {
                    buttonType = VsmServiceInterfaceConstants.ButtonType.RADIO;
                }
                break;

            case VsmServiceInterfaceConstants.Kind.VERSION_BUILD_NUMBER:
            case VsmServiceInterfaceConstants.Kind.VERSION_ANDROID_VERSION:
            case VsmServiceInterfaceConstants.Kind.VERSION_SECURITY_PATCH_LEVEL:
            case VsmServiceInterfaceConstants.Kind.VERSION_KERNEL_VERSION:
            case VsmServiceInterfaceConstants.Kind.VERSION_DEVICE_MODEL:
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_STORAGE_TYPE:
            case VsmServiceInterfaceConstants.Kind.ENCRYPT_ENCRYPT_DEVICE:
                buttonType = VsmServiceInterfaceConstants.ButtonType.OPTION_TEXT;
                break;

            case VsmServiceInterfaceConstants.SettingDetailOption.SOUND_HORN_WITH_LOCK_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.SOUND_HORN_WITH_LOCK_FIRST_PRESS:
            case VsmServiceInterfaceConstants.SettingDetailOption.SOUND_HORN_WITH_LOCK_SECOND_PRESS:
            case VsmServiceInterfaceConstants.SettingDetailOption.AUTO_SHOW_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.AUTO_SHOW_FORWARD_FACING_CAMERA:
            case VsmServiceInterfaceConstants.SettingDetailOption.AUTO_SHOW_OFF_ROAD_PAGES:
            case VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ALWAYS:
            case VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_ONCE_A_DAY:
            case VsmServiceInterfaceConstants.SettingDetailOption.WELCOME_ONBOARD_SOUND_NEVER:
            case VsmServiceInterfaceConstants.SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_VISUAL:
            case VsmServiceInterfaceConstants.SettingDetailOption.TRAFFIC_SIGN_ASSIST_WARNING_VISUAL_PLUS_CHIME:
            case VsmServiceInterfaceConstants.SettingDetailOption.SUSPENSION_AUXILIARY_MODE_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.SUSPENSION_AUXILIARY_MODE_TRANSPORT_MODE:
            case VsmServiceInterfaceConstants.SettingDetailOption.SUSPENSION_AUXILIARY_MODE_WHEEL_ALIGNMENT:
            case VsmServiceInterfaceConstants.SettingDetailOption.LMS_LOW:
            case VsmServiceInterfaceConstants.SettingDetailOption.LMS_MED:
            case VsmServiceInterfaceConstants.SettingDetailOption.LMS_HIGH:
            case VsmServiceInterfaceConstants.SettingDetailOption.LSW_EARLY:
            case VsmServiceInterfaceConstants.SettingDetailOption.LSW_MED:
            case VsmServiceInterfaceConstants.SettingDetailOption.LSW_LATE:
            case VsmServiceInterfaceConstants.SettingDetailOption.LM_VIBRATION:
            case VsmServiceInterfaceConstants.SettingDetailOption.LM_STEERING_ASSIST:
            case VsmServiceInterfaceConstants.SettingDetailOption.LM_VIBRATION_STEERING_ASSIST:
            case VsmServiceInterfaceConstants.SettingDetailOption.BSA_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.BSA_LIGHTS:
            case VsmServiceInterfaceConstants.SettingDetailOption.BSA_LIGHTS_AND_CHIME:
            case VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_WARNING_EARLY:
            case VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_WARNING_MED:
            case VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_WARNING_LATE:
            case VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_STRENGTH_LOW:
            case VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_STRENGTH_MED:
            case VsmServiceInterfaceConstants.SettingDetailOption.LANE_SENSE_STRENGTH_HIGH:
            case VsmServiceInterfaceConstants.SettingDetailOption.NEW_SPEED_ZONE_INDICATION_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.NEW_SPEED_ZONE_INDICATION_VISUAL:
            case VsmServiceInterfaceConstants.SettingDetailOption.NEW_SPEED_ZONE_INDICATION_VISUAL_CHIME:
            case VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_KPA:
            case VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_PSI:
            case VsmServiceInterfaceConstants.SettingDetailOption.PRESSURE_BAR:
            case VsmServiceInterfaceConstants.SettingDetailOption.FUEL_KM_PER_LITRE:
            case VsmServiceInterfaceConstants.SettingDetailOption.FUEL_LITRE_PER_HUNDRED_KM:
            case VsmServiceInterfaceConstants.SettingDetailOption.FUEL_MPG_US:
            case VsmServiceInterfaceConstants.SettingDetailOption.FUEL_MPG_UK:
            case VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_LOW:
            case VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_MED:
            case VsmServiceInterfaceConstants.SettingDetailOption.PARK_SENSE_STRENGTH_HIGH:
            case VsmServiceInterfaceConstants.SettingDetailOption.FCW_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.FCW_ONLY_BRAKE:
            case VsmServiceInterfaceConstants.SettingDetailOption.FCW_ONLY_WARNING:
            case VsmServiceInterfaceConstants.SettingDetailOption.FCW_WARNING_AND_BRAKE:
            case VsmServiceInterfaceConstants.SettingDetailOption.FCS_FAR:
            case VsmServiceInterfaceConstants.SettingDetailOption.FCS_MED:
            case VsmServiceInterfaceConstants.SettingDetailOption.FCS_NEAR:
            case VsmServiceInterfaceConstants.SettingDetailOption.PED_EM_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.PED_WARNING_AND_BRAKE:
            case VsmServiceInterfaceConstants.SettingDetailOption.POWER_HP:
            case VsmServiceInterfaceConstants.SettingDetailOption.POWER_PS:
            case VsmServiceInterfaceConstants.SettingDetailOption.POWER_KW:
            case VsmServiceInterfaceConstants.SettingDetailOption.POWER_HP_US:
            case VsmServiceInterfaceConstants.SettingDetailOption.POWER_HP_UK:
            case VsmServiceInterfaceConstants.LanguageId.ENGLISH:
            case VsmServiceInterfaceConstants.LanguageId.ITALIAN:
            case VsmServiceInterfaceConstants.LanguageId.DEUTSCH:
            case VsmServiceInterfaceConstants.LanguageId.ESPANOL:
            case VsmServiceInterfaceConstants.LanguageId.FRANCAIS:
            case VsmServiceInterfaceConstants.LanguageId.PORTUGUES:
            case VsmServiceInterfaceConstants.LanguageId.POLISH:
            case VsmServiceInterfaceConstants.LanguageId.DUTCH:
            case VsmServiceInterfaceConstants.LanguageId.BRAZILIAN:
            case VsmServiceInterfaceConstants.LanguageId.TURKISH:
            case VsmServiceInterfaceConstants.LanguageId.MEXICAN:
            case VsmServiceInterfaceConstants.LanguageId.ENGLISH_US:
            case VsmServiceInterfaceConstants.LanguageId.CANADIAN:
            case VsmServiceInterfaceConstants.LanguageId.RUSSIAN:
            case VsmServiceInterfaceConstants.LanguageId.CHINESE:
            case VsmServiceInterfaceConstants.LanguageId.JAPANESE:
            case VsmServiceInterfaceConstants.LanguageId.KOREAN:
            case VsmServiceInterfaceConstants.LanguageId.ARABIC:
            case VsmServiceInterfaceConstants.LanguageId.CZECH:
            case VsmServiceInterfaceConstants.LanguageId.SLOVAK:
            case VsmServiceInterfaceConstants.LanguageId.HUNGARIAN:
            case VsmServiceInterfaceConstants.RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_OFF:
            case VsmServiceInterfaceConstants.RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_AUTO_1:
            case VsmServiceInterfaceConstants.RainSensorSensibility.RAIN_SENSOR_SENSIBILITY_AUTO_2:
            case VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_COMPASS_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_ALL_START:
            case VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_REMOTE_NORMAL_START:
            case VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_REMOTE_START:
            case VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_REMOTE_START_ONLY:
            case VsmServiceInterfaceConstants.SettingDetailOption.AUTO_ON_COMFORT_WL_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.THIRD_ROW_POWER_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.THIRD_ROW_POWER_LCK_ON_IGN:
            case VsmServiceInterfaceConstants.SettingDetailOption.THIRD_ROW_POWER_ALW_LKD:
            case VsmServiceInterfaceConstants.TrailerReverseGuidance.OFF:
            case VsmServiceInterfaceConstants.TrailerReverseGuidance.DISPLAY_ONLY:
            case VsmServiceInterfaceConstants.TrailerReverseGuidance.DISPLAY_PLUS_SOUND:
            case VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_NEAR:
            case VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_MED:
            case VsmServiceInterfaceConstants.KeySenseUnit.KEYSENSE_FAR:
            case VsmServiceInterfaceConstants.SteeringFeel.NORMAL:
            case VsmServiceInterfaceConstants.SteeringFeel.SPORT:
            case VsmServiceInterfaceConstants.SteeringFeel.COMFORT:
            case VsmServiceInterfaceConstants.IntelligentSpeedLimit.CONFIRMATION:
            case VsmServiceInterfaceConstants.IntelligentSpeedLimit.AUTOMATIC:
            case VsmServiceInterfaceConstants.RemoteDoorUnlock.SOUND_REMOTE_DOOR_UNLOCK_DRIVER:
            case VsmServiceInterfaceConstants.RemoteDoorUnlock.SOUND_REMOTE_DOOR_UNLOCK_ALL:
            case VsmServiceInterfaceConstants.SettingDetailOption.PASSIVE_ENTRY_SELECTION_OFF:
            case VsmServiceInterfaceConstants.SettingDetailOption.PASSIVE_ENTRY_SELECTION_APPROACH_DOOR:
            case VsmServiceInterfaceConstants.SettingDetailOption.PASSIVE_ENTRY_SELECTION_ALL_DOORS:
                buttonType = VsmServiceInterfaceConstants.ButtonType.SELECT_RADIO;
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
            case VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD:
            case VsmServiceInterfaceConstants.Kind.WELCOME_ONBOARD_SOUND:
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
            case VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
                if (optionsList != null) {
                    if (optionsList.length == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                            && settingId != VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION) {
                        buttonType = VsmServiceInterfaceConstants.ButtonType.TOGGLE;
                    } else {
                        buttonType = VsmServiceInterfaceConstants.ButtonType.RADIO;
                    }
                } else {
                    buttonType = VsmServiceInterfaceConstants.ButtonType.ARROW;
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SHOW:
            case VsmServiceInterfaceConstants.Kind.ROUTING:
            case VsmServiceInterfaceConstants.Kind.SOUND:
            case VsmServiceInterfaceConstants.Kind.GENERAL:
            case VsmServiceInterfaceConstants.Kind.MAPVIEW:
                buttonType = VsmServiceInterfaceConstants.ButtonType.ARROW_WITH_ICONS;
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
                buttonType = getButtonTypeToggleText(optionsList);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY:
                buttonType = VsmServiceInterfaceConstants.ButtonType.RADIO;
                break;

            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
                if (optionsList != null) {
                    if (optionsList.length == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        buttonType = VsmServiceInterfaceConstants.ButtonType.TOGGLE;
                    } else {
                        buttonType = VsmServiceInterfaceConstants.ButtonType.RADIO;
                    }
                } else {
                    buttonType = VsmServiceInterfaceConstants.ButtonType.ARROW;
                }
                break;

            case VsmServiceInterfaceConstants.Kind.STEER_FEEL:
                if (optionsList != null) {
                    if (optionsList.length == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        buttonType = VsmServiceInterfaceConstants.ButtonType.TOGGLE;
                    } else {
                        buttonType = VsmServiceInterfaceConstants.ButtonType.RADIO;
                    }
                } else {
                    buttonType = VsmServiceInterfaceConstants.ButtonType.ARROW;
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
                if (optionsList != null) {
                    if (optionsList.length == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        buttonType = VsmServiceInterfaceConstants.ButtonType.TOGGLE;
                    } else {
                        buttonType = VsmServiceInterfaceConstants.ButtonType.RADIO;
                    }
                } else {
                    buttonType = VsmServiceInterfaceConstants.ButtonType.ARROW;
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
                if (optionsList != null) {
                    if (optionsList.length == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        buttonType = VsmServiceInterfaceConstants.ButtonType.TOGGLE;
                    } else {
                        buttonType = VsmServiceInterfaceConstants.ButtonType.RADIO;
                    }
                } else {
                    buttonType = VsmServiceInterfaceConstants.ButtonType.ARROW;
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION:
                if (optionsList != null) {
                    buttonType = VsmServiceInterfaceConstants.ButtonType.RADIO;
                } else {
                    buttonType = VsmServiceInterfaceConstants.ButtonType.ARROW;
                }
                break;

            default:
                break;
        }

        TraceLog.exitLog();

        return buttonType;
    }

    private int getButtonTypeToggleText(int[] optionsList) {
        int buttonTypeText = 0;
        if (optionsList != null) {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                    "getButtonType: optionsList.length : " + optionsList.length);
            if (optionsList.length == VehicleHmiConstants.CONST_VALUE_TWO) {
                buttonTypeText = VsmServiceInterfaceConstants.ButtonType.TOGGLE_TEXT;
            } else if (optionsList.length == 3) {
                buttonTypeText = VsmServiceInterfaceConstants.ButtonType.RADIO;
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                        "getButtonType: optionsList.length : " + optionsList.length);
            }
        } else {
            buttonTypeText = VsmServiceInterfaceConstants.ButtonType.ARROW;
        }
        return buttonTypeText;
    }

    /**
     * @param settingPropertyName : value of current propertyName.
     * @param possibleValues      : values of day, month and year
     * @return String : returns the formatted date string
     * @brief Method  to convert get the formatted date bases on setting id.
     */
    @Override
    public String getFormattedDate(String settingPropertyName,
                                   int[] possibleValues) {
        TraceLog.entryLog();
        String formattedDate = settingPropertyName + UiResourceConstant.EMPTY_SPACE
                + UiResourceConstant.OPEN_BRACE
                + String.format(Locale.ENGLISH, VehicleHmiConstants.DAY_MONTH_FORMATTER,
                possibleValues[UiResourceConstant.ZERO_INDEX])
                + UiResourceConstant.SLASH + String.format(Locale.ENGLISH,
                VehicleHmiConstants.DAY_MONTH_FORMATTER, possibleValues[UiResourceConstant
                        .FIRST_INDEX])
                + UiResourceConstant.SLASH + String.format(Locale.ENGLISH,
                VehicleHmiConstants.DAY_MONTH_FORMATTER, possibleValues[UiResourceConstant
                        .SECOND_INDEX])
                + UiResourceConstant.CLOSING_BRACE;

        TraceLog.exitLog();
        return formattedDate;
    }

    /**
     * @param context : application Context
     * @param value   : Property value
     * @return string : Name of the constant.
     * @brief Method to get the name of the Language.
     */
    @Override
    public String getLanguageNameFromLanguageMap(@NonNull Context context, int value) {
        TraceLog.entryLog();
        String languageName = VehicleHmiConstants.BLANK_STRING_VALUE;
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_LANGUAGE_NAME_FROM_LANGUAGEMAP, "value" + value);
        if (LANGUAGE_MAP.isEmpty()) {

            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.ARABIC,
                    UiResourceConstant.LANGUAGE_ARABIC);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.BRAZILIAN,
                    UiResourceConstant.LANGUAGE_BRAZILIAN);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.CANADIAN,
                    UiResourceConstant.LANGUAGE_CANADIAN);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.CHINESE,
                    UiResourceConstant.LANGUAGE_CHINESE);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.DEUTSCH,
                    UiResourceConstant.LANGUAGE_DEUTSCH);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.DUTCH,
                    UiResourceConstant.LANGUAGE_DUTCH);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.ENGLISH,
                    UiResourceConstant.LANGUAGE_ENGLISH);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.ENGLISH_US,
                    UiResourceConstant.LANGUAGE_ENGLISH_US);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.ESPANOL,
                    UiResourceConstant.LANGUAGE_ESPANOL);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.FRANCAIS,
                    UiResourceConstant.LANGUAGE_FRANCAIS);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.ITALIAN,
                    UiResourceConstant.LANGUAGE_ITALIAN);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.JAPANESE,
                    UiResourceConstant.LANGUAGE_JAPANESE);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.KOREAN,
                    UiResourceConstant.LANGUAGE_KOREAN);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.MEXICAN,
                    UiResourceConstant.LANGUAGE_MEXICAN);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.POLISH,
                    UiResourceConstant.LANGUAGE_POLISH);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.PORTUGUES,
                    UiResourceConstant.LANGUAGE_PORTUGUES);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.RUSSIAN,
                    UiResourceConstant.LANGUAGE_RUSSIAN);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.TURKISH,
                    UiResourceConstant.LANGUAGE_TURKISH);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.CZECH,
                    UiResourceConstant.LANGUAGE_CZECH);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.SLOVAK,
                    UiResourceConstant.LANGUAGE_SLOVAK);
            LANGUAGE_MAP.put(VsmServiceInterfaceConstants.LanguageId.HUNGARIAN,
                    UiResourceConstant.LANGUAGE_HUNGARIAN);
        } else {
            TraceLog.log("Property to string header not found");
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_PROPERT_TO_STRING_HEADER_NOT_FOUND);
        }

        if (getStringResource(context, LANGUAGE_MAP.get(value)) != null) {
            languageName = getStringResource(context, LANGUAGE_MAP.get(value));

        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_STRING_NULL);
        }

        TraceLog.exitLog();
        return languageName;
    }


    /**
     * @param context      : Context of the component which needs trip name.
     * @param tripDetailId : Trip Detail Id.
     * @return String : Trip detail Name.
     * @brief Method to get trip detail name.
     */
    @Override
    public String getTripDetailName(@NonNull Context context, int tripDetailId) {
        entryLog();
        String tripDetailName;
        switch (tripDetailId) {
            case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_A_VALUE:
            case TripServiceInterfaceConstants.Kind.AVG_FUEL_CONSUMPTION_B_VALUE:
                tripDetailName = getStringResource(context, UiResourceConstant
                        .AVERAGE_CONSUMPTION);
                break;

            case TripServiceInterfaceConstants.Kind.AVG_SPEED_A_VALUE:
            case TripServiceInterfaceConstants.Kind.AVG_SPEED_B_VALUE:
                tripDetailName = getStringResource(context, UiResourceConstant
                        .AVERAGE_SPEED);
                break;

            case TripServiceInterfaceConstants.Kind.DISTANCE_A_VALUE:
            case TripServiceInterfaceConstants.Kind.DISTANCE_B_VALUE:
                tripDetailName = getStringResource(context, UiResourceConstant
                        .DISTANCE_COVERED);
                break;
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_A_VALUE:
            case TripServiceInterfaceConstants.Kind.TRAVEL_TIME_B_VALUE:
                tripDetailName = getStringResource(context, UiResourceConstant
                        .TRAVEL_TIME);
                break;
            case TripServiceInterfaceConstants.Kind.INST_FUEL_CONSUMPTION_A_B:
                tripDetailName = getStringResource(context, UiResourceConstant
                        .CURRENT_CONSUMPTION);
                break;
            case TripServiceInterfaceConstants.Kind.RANGE_A_B_VALUE:
            case TripServiceInterfaceConstants.Kind.RANGE_FUEL_VALUE:
                tripDetailName = getStringResource(context, UiResourceConstant
                        .RANGE);
                break;
            case TripServiceInterfaceConstants.Kind.AVERAGE_ECONOMY_FUEL_VALUE:
                tripDetailName = getStringResource(context, UiResourceConstant
                        .AVERAGE_ECONOMY);
                break;
            case TripServiceInterfaceConstants.Kind.CURRENT_ECONOMY_FUEL_VALUE:
                tripDetailName = getStringResource(context, UiResourceConstant
                        .CURRENT_ECONOMY);
                break;
            default:
                tripDetailName = DEFAULT_STRING_VALUE;
                break;
        }
        TraceLog.log(Log.INFO, TAG, "trip detail name " + tripDetailName);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_DETAIL_NAME, tripDetailName);
        exitLog();
        return tripDetailName;
    }

    /**
     * @param context : Context of the component which needs trip name.
     * @param unitId  : Trip Detail Id.
     * @return String : Trip unit name.
     * @brief Method to get trip unit name.
     */
    @Override
    public String getTripUnitName(@NonNull Context context, int unitId) {
        entryLog();
        String unitName;
        switch (unitId) {
            case TripServiceInterfaceConstants.Unit.UNIT_DISTANCE_KM:
                unitName = getStringResource(context, UiResourceConstant
                        .TRIP_DISTANCE_KM);
                break;
            case TripServiceInterfaceConstants.Unit.UNIT_DISTANCE_MI:
                unitName = getStringResource(context, UiResourceConstant
                        .TRIP_DISTANCE_MI);
                break;
            case TripServiceInterfaceConstants.Unit.UNIT_CONSUMPTION_LITER_PER_HUNDRED_KM:
                unitName = getStringResource(context, UiResourceConstant
                        .TRIP_FUEL_LITRE_PER_HUNDRED_KM);
                break;
            case TripServiceInterfaceConstants.Unit.UNIT_CONSUMPTION_KM_PER_LITER:
                unitName = getStringResource(context, UiResourceConstant
                        .TRIP_FUEL_KM_PER_LITRE);
                break;
            case TripServiceInterfaceConstants.Unit.UNIT_CONSUMPTION_MPG:
                unitName = getStringResource(context, UiResourceConstant
                        .TRIP_FUEL_MPG_UK);
                break;
            case TripServiceInterfaceConstants.Unit.UNIT_SPEED_KPH:
                unitName = getStringResource(context, UiResourceConstant.TRIP_KPH);
                break;
            case TripServiceInterfaceConstants.Unit.UNIT_SPEED_MPH:
                unitName = getStringResource(context, UiResourceConstant.TRIP_MPH);
                break;
            default:
                unitName = DEFAULT_STRING_VALUE;
                break;
        }
        TraceLog.log(Log.INFO, TAG, "trip unit name " + unitName);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_UNIT_NAME, unitName);
        exitLog();
        return unitName;
    }

    /**
     * @param context : Context of the component which needs trip name.
     * @param tripId  : Trip Id.
     * @return Drawable : Trip icon
     * @brief Method to get trip icon id.
     */
    @Override
    public Drawable getTripIcon(@NonNull Context context, int tripId) {
        entryLog();
        //Initializing drawable
        Drawable tripIcon = getImageFromResourceManager(context,
                UiResourceConstant.CURRENT_TRIP_ICON);
        try {
            switch (tripId) {
                case VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID:
                    tripIcon = getImageFromResourceManager(context,
                            UiResourceConstant.CURRENT_TRIP_ICON);
                    break;
                case VsmServiceInterfaceConstants.TripId.FUEL_ID:
                    tripIcon = getImageFromResourceManager(context,
                            UiResourceConstant.CURRENT_TRIP_ICON);
                    break;
                case VsmServiceInterfaceConstants.TripId.TRIP_A_ID:
                    tripIcon = getImageFromResourceManager(context,
                            UiResourceConstant.TRIP_A_ICON);
                    break;
                case VsmServiceInterfaceConstants.TripId.TRIP_B_ID:
                    tripIcon = getImageFromResourceManager(context,
                            UiResourceConstant.TRIP_B_ICON);
                    break;
                default:
                    tripIcon = ResourceHandler.getDrawableImage(context,
                            DEFAULT_STRING_VALUE);
                    break;
            }
        } catch (PackageManager.NameNotFoundException exception) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_PROPERTY_NOT_FOUND, tripId);
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, exception);
        }
        exitLog();
        return tripIcon;
    }

    /**
     * @param context : Context of the component which needs trip name.
     * @param tripId  : Trip Id.
     * @return Trip name.4
     * @brief Method to get trip name.
     */
    @Override
    public String getTripName(@NonNull Context context, int tripId) {
        entryLog();
        String tripName;
        switch (tripId) {
            case VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID:
                tripName = getStringResource(context, UiResourceConstant.CURRENT_TRIP);
                break;
            case VsmServiceInterfaceConstants.TripId.FUEL_ID:
                tripName = getStringResource(context, UiResourceConstant.FUEL_TRIP);
                break;
            case VsmServiceInterfaceConstants.TripId.TRIP_A_ID:
                tripName = getStringResource(context, UiResourceConstant.TRIP_A);
                break;
            case VsmServiceInterfaceConstants.TripId.TRIP_B_ID:
                tripName = getStringResource(context, UiResourceConstant.TRIP_B);
                break;
            default:
                tripName = DEFAULT_STRING_VALUE;
                break;
        }
        exitLog();
        TraceLog.log(Log.INFO, TAG, "trip name " + tripName);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_NAME, tripName);
        return tripName;
    }

    /**
     * @return ArrayList : audio list items.
     * @brief Method to get the audio list items.
     */
    @Override
    public ArrayList<Integer> getAudioSettingsItems() {
        TraceLog.entryLog();

        if (AUDIO_LIST.isEmpty()) {
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.BALANCE_FADE);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.EQUALIZER);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.SURROUND_SOUND);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.LOUDNESS);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.AUTO_PLAY);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE);
            AUDIO_LIST.add(VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDI_EMPTY_LIST);
        }
        TraceLog.exitLog();
        ArrayList<Integer> audioList = AUDIO_LIST;
        return audioList;
    }

    /**
     * @return ArrayList : system license setting list.
     * @brief Method to get system license settings items.
     */
    @Override
    public ArrayList<Integer> getSystemLicenseItems() {
        TraceLog.entryLog();

        if (LICENSE_LIST.isEmpty()) {
            LICENSE_LIST.add(VsmServiceInterfaceConstants.Kind.LICENSE_INFO_THIRD_PARTY_LICENSES);
            LICENSE_LIST.add(VsmServiceInterfaceConstants.Kind.ENCRYPT_TRUSTED_CREDENTIALS);
            LICENSE_LIST.add(VsmServiceInterfaceConstants.Kind.LICENSE_INFO_SYSTEM_WEBVIEW_LICENSES);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUDI_EMPTY_LIST);
        }
        TraceLog.exitLog();
        ArrayList<Integer> licenseList = LICENSE_LIST;
        return licenseList;
    }

    /**
     * @param value : int type
     * @return Unit of the Setting : String type.
     * @brief Method to get Setting unit.
     */
    public String[] getUnit(int[] value) {
        TraceLog.entryLog();
        String[] unit = new String[value.length];
        for (int i = 0; i < value.length; i++) {
            if (value[i] == VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_SEC) {
                unit[i] = UiResourceConstant.SETTINGS_KEY_OFF_OPTIONS_TIME_UNIT_SEC;
            } else if (value[i] == VsmServiceInterfaceConstants.TimeUnitsValue.UNIT_MIN) {
                unit[i] = UiResourceConstant.SETTINGS_KEY_OFF_OPTIONS_TIME_UNIT_MIN;
            } else {
                TraceLog.log("unit did not found for the value.");
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UNIT_NOT_FOUND);

            }
        }

        TraceLog.entryLog();
        return unit;
    }

    /**
     * @brief Method to sort array list
     */
    public static void sortSettingListItem(ArrayList<SettingsListItem> list) {
        Collections.sort(list, (val1, val2) -> {
            Long index1 = (long) val1.getSettingIndex();
            Long index2 = (long) val2.getSettingIndex();
            return index1.compareTo(index2);
        });
    }

    /**
     * @brief Method to get market area proxy
     */
    public int getMarketAreaProxy() {
        return mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA);
    }

    /**
     * @param localeId : Locale Id.
     * @brief Method to get language ID corresponding to Locale.
     */
    public static int getLanguageId(String localeId, boolean languageSetOne) {

        int language = VsmServiceInterfaceConstants.LanguageId.ENGLISH;

        switch (localeId) {
            case VsmServiceInterfaceConstants.LocaleId.ITALIAN:
                language = VsmServiceInterfaceConstants.LanguageId.ITALIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.ENGLISH:
                language = VsmServiceInterfaceConstants.LanguageId.ENGLISH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.ESPANOL:
                language = VsmServiceInterfaceConstants.LanguageId.ESPANOL;
                break;
            case VsmServiceInterfaceConstants.LocaleId.FRANCAIS:
                language = VsmServiceInterfaceConstants.LanguageId.FRANCAIS;
                break;
            case VsmServiceInterfaceConstants.LocaleId.PORTUGUES:
                language = VsmServiceInterfaceConstants.LanguageId.PORTUGUES;
                break;
            case VsmServiceInterfaceConstants.LocaleId.POLISH:
                language = VsmServiceInterfaceConstants.LanguageId.POLISH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.DUTCH:
                language = VsmServiceInterfaceConstants.LanguageId.DUTCH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.DEUTSCH:
                language = VsmServiceInterfaceConstants.LanguageId.DEUTSCH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.BRAZILIAN:
                language = VsmServiceInterfaceConstants.LanguageId.BRAZILIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.TURKISH:
                language = VsmServiceInterfaceConstants.LanguageId.TURKISH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.MEXICAN:
                if (languageSetOne) {
                    language = VsmServiceInterfaceConstants.LanguageId.ESPANOL;
                } else {
                    language = VsmServiceInterfaceConstants.LanguageId.MEXICAN;
                }
                break;
            case VsmServiceInterfaceConstants.LocaleId.ENGLISH_US:
                language = VsmServiceInterfaceConstants.LanguageId.ENGLISH_US;
                break;
            case VsmServiceInterfaceConstants.LocaleId.CANADIAN:
                language = VsmServiceInterfaceConstants.LanguageId.CANADIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.RUSSIAN:
                language = VsmServiceInterfaceConstants.LanguageId.RUSSIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.CHINESE:
                language = VsmServiceInterfaceConstants.LanguageId.CHINESE;
                break;
            case VsmServiceInterfaceConstants.LocaleId.JAPANESE:
                language = VsmServiceInterfaceConstants.LanguageId.JAPANESE;
                break;
            case VsmServiceInterfaceConstants.LocaleId.KOREAN:
                language = VsmServiceInterfaceConstants.LanguageId.KOREAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.ARABIC:
                language = VsmServiceInterfaceConstants.LanguageId.ARABIC;
                break;
            case VsmServiceInterfaceConstants.LocaleId.CZECH:
                language = VsmServiceInterfaceConstants.LanguageId.CZECH;
                break;
            case VsmServiceInterfaceConstants.LocaleId.SLOVAK:
                language = VsmServiceInterfaceConstants.LanguageId.SLOVAK;
                break;
            case VsmServiceInterfaceConstants.LocaleId.HUNGARIAN:
                language = VsmServiceInterfaceConstants.LanguageId.HUNGARIAN;
                break;
            case VsmServiceInterfaceConstants.LocaleId.FRENCH:
                language = VsmServiceInterfaceConstants.LanguageId.FRANCAIS;
                break;

            default:
                break;
        }

        return language;
    }

    /**
     * @param array : options array.
     * @param key   : value to find the mIndex position.
     * @return int : mIndex
     * @brief Method to search item.
     */
    public static int contains(int[] array, int key) {
        int selectionItem = VsmServiceInterfaceConstants.ZERO_INDEX;
        boolean valueExist = false;
        for (int value : array) {
            if (value == key) {
                valueExist = true;
                break;
            } else {
                selectionItem++;
            }
        }
        if (!valueExist) {
            selectionItem = VsmServiceInterfaceConstants.ZERO_INDEX;
        }
        return selectionItem;
    }

    /**
     * @param vsmSettingsList    : vsm setting list
     * @param systemSettingsList : system setting list
     * @return ArrayList<SettingsListItem> : Setting list ArrayList</SettingsListItem>
     * @brief Method to merge array list
     */
    public static ArrayList<SettingsListItem> mergeSettingListItem(
            ArrayList<SettingsListItem> vsmSettingsList, ArrayList<SettingsListItem> systemSettingsList) {

        if (systemSettingsList.size() > VehicleHmiConstants.DEFAULT_INT_VALUE) {
            SettingsListItem unitItem = systemSettingsList.get(systemSettingsList.size()
                    - VehicleHmiConstants.FIRST_INDEX);
            if (unitItem.getSettingId() == VsmServiceInterfaceConstants.Kind.UNITS) {
                int restrictionStatus = systemSettingsList.get(systemSettingsList.size()
                        - VehicleHmiConstants.FIRST_INDEX).getRestrictionStatus();
                systemSettingsList.remove(systemSettingsList.size() - VehicleHmiConstants.FIRST_INDEX);
                for (SettingsListItem item : vsmSettingsList) {
                    if (item.getSettingId() == VsmServiceInterfaceConstants.Kind.UNITS) {
                        item.setRestrictionStatus(restrictionStatus);
                        break;
                    }
                }
            }
        }
        vsmSettingsList.addAll(systemSettingsList);
        Util.sortSettingListItem(vsmSettingsList);
        return vsmSettingsList;
    }

    /**
     * @param value : Data which needs to be converted.
     * @return String : Converted data.
     * @brief Method to convert the data to string.
     */
    @Override
    public String convertToString(String value) {
        entryLog();
        exitLog();
        return new BigDecimal(value).toString();
    }

    /**
     * @param context   : context of application.
     * @param colorCont : color constant value.
     * @return int : color value of the constant.
     * @brief Method to get color from resource manager.
     */
    public static int getColorFromResourceManager(Context context, String colorCont) {
        TraceLog.entryLog();
        int color = 0;
        try {
            if (colorCont != null) {
                int resourceId = context.getResources()
                        .getIdentifier(colorCont, CommonControlConstants.RESOURSE_TYPE_COLOR, PACKAGE_NAME);
                if (resourceId != 0) {
                    color = context.getColor(resourceId);
                }
            }
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, noSuchFieldError);
            color = Color.TRANSPARENT;
        }
        TraceLog.exitLog();
        return color;
    }

    /**
     * @param context   : context of application.
     * @param colorCont : color constant value.
     * @return int : color value of the constant.
     * @brief Method to get color resource.
     */
    public static int getColorResource(Context context, int colorCont) {
        TraceLog.entryLog();
        int color;
        try {
            color = context.getResources().getColor(colorCont, null);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, noSuchFieldError);
            color = Color.TRANSPARENT;
        }
        TraceLog.exitLog();
        return color;
    }


    /**
     * @param context       : context.
     * @param resourceImage : resource image.
     * @return drawable : resource image.
     * @brief Method to get the value from ResourceManager.
     */
    public static Drawable getImageFromResourceManager(Context context, String resourceImage) {
        TraceLog.entryLog();
        Drawable drawable = null;
        try {
            if (resourceImage != null && null != context) {
                int resourceId = context.getResources()
                        .getIdentifier(resourceImage, CommonControlConstants.RESOURSE_TYPE_DRAWABLE, PACKAGE_NAME);
                if (resourceId != 0) {
                    drawable = context.getDrawable(resourceId);
                }
            }
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, noSuchFieldError);
            drawable = null;
        }
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @param context       : context.
     * @param resourceImage : resource image.
     * @return drawable : resource image.
     * @brief Method to get the value.
     */
    @Nullable
    public static Drawable getImageResource(Context context, int resourceImage) {
        TraceLog.entryLog();
        Drawable drawable = null;
        try {
            drawable = context.getResources().getDrawable(resourceImage, null);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, noSuchFieldError);
        }
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @param context       : context.
     * @param resourceImage : resource image.
     * @return drawable : resource image.
     * @brief Method to get the value.
     */
    @Nullable
    public static Drawable getImageResourceForTheme(Context context, int resourceImage) {
        TraceLog.entryLog();
        Drawable drawable;
        if (context != null) {
            try {
                drawable = context.getResources().getDrawableForDensity(resourceImage,
                        context.getResources().getConfiguration().densityDpi, context.getTheme());
            } catch (NoSuchFieldError noSuchFieldError) {
                TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, noSuchFieldError);
                drawable = null;
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "getImageResourceForTheme() - context is null");
            drawable = null;
        }
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @brief Method to get system build number.
     */
    public String getBuildVersion() {
        String osBuildNumber = BidiFormatter.getInstance().unicodeWrap(Build.DISPLAY);
        TraceLog.log(Log.WARN, "AOSP", "build " + osBuildNumber);
        return osBuildNumber;
    }

    /**
     * @brief Method to get system Android version.
     */
    public String getAndroidVersion() {
        String androidVersion = Build.VERSION.RELEASE;
        TraceLog.log(Log.WARN, "AOSP", "androidVersion " + androidVersion);
        return androidVersion;
    }

    /**
     * @brief Method to get Android security patch level.
     */
    public String getSecurityPatchLevel() {
        String patchLevel = Build.VERSION.SECURITY_PATCH;

        String[] patchLevelArray = patchLevel.split("-");
        String year = patchLevelArray[VehicleHmiConstants.ZERO_INDEX];
        String month = patchLevelArray[VehicleHmiConstants.FIRST_INDEX];
        String day = patchLevelArray[VehicleHmiConstants.SECOND_INDEX];

        String convertedMonth = getMonth(Integer.parseInt(month));
        patchLevel = day + " " + convertedMonth + " " + year;

        TraceLog.log(Log.WARN, "AOSP", "patchLevel " + patchLevel);
        return patchLevel;
    }

    /**
     * @brief Method to get Android Device Model.
     */
    public String getDeviceModel() {
        String deviceModel = Build.MODEL;
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UTIL_DEVICE_MODEL, deviceModel);
        return deviceModel;
    }

    /**
     * @brief Method to get Android Kernel Version.
     */
    public String getKernelVersion() {
        String kernelVersion = "";
        StringBuilder output = new StringBuilder();
        Process process;
        try {
            process = Runtime.getRuntime().exec("cat /proc/version");
            process.waitFor();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

            String line = "";
            while ((line = reader.readLine()) != null) {
                output.append(line);
            }
        } catch (IOException exception) {
            TraceLog.exceptionLog("getKernelVersion", exception);
        } catch (InterruptedException exception) {
            TraceLog.log(VehicleHmiConstants.TAG, exception.getMessage());
            Thread.currentThread().interrupt();
        }
        String str = output.toString();
        TraceLog.log(Log.WARN, "AOSP", "kernelVersion " + str);

        String version = str.substring("Linux version".length(), str.indexOf('(')).trim();
        String ubuntu = str.substring(str.indexOf('(') + 1, str.indexOf(')')).trim();
        String gcc = str.substring(str.indexOf('(', str.indexOf('(') + 1) + 1,
                str.lastIndexOf(')')).trim();
        kernelVersion = version + " (" + gcc + " ) " + ubuntu;
        return kernelVersion;
    }

    /**
     * @param month : integer value
     * @return string value
     * @brief Method to get month in string format.
     */
    private String getMonth(int month) {
        return new DateFormatSymbols().getMonths()[month - 1];
    }

    /**
     * @param text : un parsed string.
     * @param type : type.
     * @return string: Name of the constant.
     * @brief Method to get substring based on the type.
     */
    @Override
    public String parseString(String text, int type) {
        String result = "";
        try {
            if (type == 0) {
                int startIndex = text.lastIndexOf("O=") + 2;
                result = getParseStringResult(text, startIndex);
            } else {
                int startIndex = text.lastIndexOf("CN=") + 3;
                result = getParseStringResult(text, startIndex);
            }
        } catch (IndexOutOfBoundsException e) {
            TraceLog.exceptionLog("Util parseString IndexOutOfBoundsException", e);
        }
        result = result.replace("\\", "");
        return result;
    }

    /**
     * @param text       : un parsed string.
     * @param startIndex : start index.
     * @return string: Name of the constant.
     * @brief Method to get substring based on the type.
     */
    private String getParseStringResult(String text, int startIndex) {
        int lastIndex;
        try {
            lastIndex = text.indexOf(',', startIndex);
        } catch (IndexOutOfBoundsException e) {
            lastIndex = text.length() - 1;
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, e);
        }
        return text.substring(startIndex, lastIndex);
    }

    /**
     * @param kindId Kind Id
     * @return Int View ID
     * @brief Get Audio Settings view id
     */
    public int getAudioSettingsViewId(int kindId) {
        int viewId = 0;
        switch (kindId) {
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE:
                viewId = VehicleHmiConstants.SettingsViewId.BALANCE_FADE;
                break;
            case VsmServiceInterfaceConstants.Kind.EQUALIZER:
                viewId = VehicleHmiConstants.SettingsViewId.EQUALIZER;
                break;
            case VsmServiceInterfaceConstants.Kind.SPEED_ADJUSTED_VOLUME:
                viewId = VehicleHmiConstants.SettingsViewId.SPEED_ADJUSTED_VOLUME;
                break;
            case VsmServiceInterfaceConstants.Kind.SURROUND_SOUND:
                viewId = VehicleHmiConstants.SettingsViewId.SURROUND_SOUND;
                break;
            case VsmServiceInterfaceConstants.Kind.LOUDNESS:
                viewId = VehicleHmiConstants.SettingsViewId.LOUDNESS;
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET:
                viewId = VehicleHmiConstants.SettingsViewId.AUX_VOLUME_OFFSET;
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_PLAY:
                viewId = VehicleHmiConstants.SettingsViewId.AUTO_PLAY;
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
                viewId = VehicleHmiConstants.SettingsViewId.AUTO_ON_RADIO;
                break;
            case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
                viewId = VehicleHmiConstants.SettingsViewId.RADIO_OFF_WITH_DOOR;
                break;
            case VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE:
                viewId = VehicleHmiConstants.SettingsViewId.BALANCE_FADE_BALANCE;
                break;
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS:
                viewId = VehicleHmiConstants.SettingsViewId.EQUALIZER_BASS;
                break;
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE:
                viewId = VehicleHmiConstants.SettingsViewId.EQUALIZER_MIDDLE;
                break;
            case VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE:
                viewId = VehicleHmiConstants.SettingsViewId.EQUALIZER_TERBLE;
                break;
            case VsmServiceInterfaceConstants.Kind.VOLUME_ADJUSTMENT:
                viewId = VehicleHmiConstants.SettingsViewId.VOLUME_ADJUSTMENT;
                break;
            default:
                //do nothing
                break;
        }
        return viewId;
    }

    /**
     * @param travelTimeValue : Travel Time Value.
     * @return String : Travel Time Value.
     * @brief Method to correct Travel Time Value to make double digit value.
     */
    public String correctTravelTimeValue(String travelTimeValue, String vechicleLineConfiguration) {
        String correctedValue = travelTimeValue;
        try {
            if ((!travelTimeValue.equals(VehicleHmiConstants.TRAVEL_TIME_RESET_VALUE))
                    && (!travelTimeValue.equals(VehicleHmiConstants.TRAVEL_TIME_RESET_2_VALUE))
                    && (!travelTimeValue.equals(VehicleHmiConstants.DASH))) {
                String[] mTravelTimeStringArray = travelTimeValue.split(":");
                String stringHour = mTravelTimeStringArray[VehicleHmiConstants.TRIP_HOUR_VALUE_INDEX];
                if (stringHour != VehicleHmiConstants.DASH && (Integer.parseInt(stringHour)
                        < VehicleHmiConstants.MIN_TWO_DIGIT_TRAVEL_TIME)) {
                    stringHour = VehicleHmiConstants.ZERO_INDEX + stringHour;
                }
                String stringMinute = mTravelTimeStringArray[VehicleHmiConstants.TRIP_MINUTE_VALUE_INDEX];
                if (stringMinute != VehicleHmiConstants.DASH && (Integer.parseInt(stringMinute)
                        < VehicleHmiConstants.MIN_TWO_DIGIT_TRAVEL_TIME)) {
                    stringMinute = VehicleHmiConstants.ZERO_INDEX + stringMinute;
                }
                correctedValue = stringHour + ":" + stringMinute;
                if (!vechicleLineConfiguration.equals(String.valueOf(TripServiceInterfaceConstants
                        .VehicleLineConfiguration.STRADA))) {
                    String stringSecond = mTravelTimeStringArray[VehicleHmiConstants.TRIP_SECOND_VALUE_INDEX];
                    if (stringSecond != VehicleHmiConstants.DASH && Integer.parseInt(stringSecond)
                            < VehicleHmiConstants.MIN_TWO_DIGIT_TRAVEL_TIME) {
                        stringSecond = VehicleHmiConstants.ZERO_INDEX + stringSecond;
                    }
                    correctedValue = stringHour + ":" + stringMinute + ":" + stringSecond;
                }
            }
        } catch (NumberFormatException exception) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TRIP_A_WIDGET_NUMBER_FORMAT, exception.getMessage());
            correctedValue = travelTimeValue;
        }
        return correctedValue;
    }

    /**
     * @return : converted tire pressure value.
     * @brief Method to convert Tire Pressure.
     */
    public float getConvertedTirePressure(int pressure, int pressureUnit) {
        float convertedPressure = pressure;
        if (pressureUnit != INVALID_INT_VALUE) {
            if (isPnetArchitectureFromControl()) { //isPnetArchitecture
                if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnitPnet.UNIT_KPA) {
                    convertedPressure = (float) (convertedPressure * VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnitPnet.UNIT_BAR) {
                    convertedPressure = (float) (convertedPressure * VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit PNet");
                }
            } else {
                convertedPressure = pressure * VehicleHmiConstants.PSI_FACTOR;
                if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_KPA) {
                    convertedPressure = (float) (convertedPressure * VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_BAR) {
                    convertedPressure = (float) (convertedPressure * VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            }
        }
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " pressure : "
                + pressure + " pressureUnit : " + pressureUnit + " convertedPressure : " + convertedPressure);
        return convertedPressure;
    }


    /**
     * @return : converted tire pressure value.
     * @brief Method to convert Tire Pressure to corresponding unit.
     */
    public float getConvertedTirePressureUnit(int pressure, int pressureUnit) {
        float convertedPressure = pressure;
        if (pressureUnit != INVALID_INT_VALUE) {
            if (isPnetArchitecture()) {
                if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    convertedPressure = (float) (pressure * VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                    convertedPressure = (float) (pressure * VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            } else {
                if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    convertedPressure = (float) (pressure * VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                    convertedPressure = (float) (pressure * VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            }
        }
        return convertedPressure;
    }


    /**
     * @return : converted tire pressure * 10 . This is multiplied for the factor conversion of(0.1) in Cluster
     * @brief Method to convert Tire Pressure.
     */
    public float getConvertedTirePressureToPsI(int pressure, int pressureUnit) {
        float convertedPressure = pressure;
        if (pressureUnit != INVALID_INT_VALUE) {
            if (isPnetArchitecture()) {
                if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    convertedPressure = (float) (pressure / VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                    convertedPressure = (float) (pressure / VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            } else {
                if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    convertedPressure = (float) (pressure / VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                    convertedPressure = (float) (pressure / VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            }
        }
        TraceLog.log(VehicleHmiConstants.TAG, "convertedPressure" + convertedPressure);

        return convertedPressure * VehicleHmiConstants.TIRE_TEN;
    }

    /**
     * @return : converted tire pressure * 10 . This is multiplied for the factor conversion of(0.1) in Cluster
     * @brief Method to convert Tire Pressure.
     */
    public float getConvertedTirePressureToPsI(float pressure, int pressureUnit) {
        float convertedPressure = pressure;
        if (pressureUnit != INVALID_INT_VALUE) {
            if (isPnetArchitecture()) {
                if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    convertedPressure = (float) (pressure / VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                    convertedPressure = (float) (pressure / VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            } else {
                if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    convertedPressure = (float) (pressure / VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VehicleHmiConstants.DEFAULT_INT_VALUE_TWO) {
                    convertedPressure = (float) (pressure / VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            }
        }
        TraceLog.log(VehicleHmiConstants.TAG, "convertedPressure" + convertedPressure);

        return convertedPressure * VehicleHmiConstants.TIRE_TEN;
    }

    /**
     * @return : value rounded to single decimal point.
     * @brief Method to round the value to single decimal point.
     */
    public float roundToSingleDecimal(float value) {
        return Math.round(value * VehicleHmiConstants.TIRE_PRESSURE_FLOAT_FACTOR)
                / VehicleHmiConstants.TIRE_PRESSURE_FLOAT_FACTOR;
    }

    /**
     * @param pressure     pressure value.
     * @param pressureUnit pressure value.
     * @return : converted tire pressure value.
     * @brief Interface to get bar float / kpA & psi digit pressure.
     */
    public String getUnitConvertedPressure(double pressure, int pressureUnit) {

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " getUnitConvertedPressure pressure: "
                + pressure + " pressureUnit : " + pressureUnit);

        return pressureUnit == getBarConstant()
                ? String.valueOf(Math.round(pressure * 10.0) / 10.0) : String.valueOf(Math.round(pressure));

    }

    /**
     * @param pressure     pressure in psi value.
     * @param pressureUnit pressure value.
     * @return : converted tire pressure value.
     * @brief Interface to get bar float / kpA & psi digit pressure.
     */
    public String getPsiConvertedPressure(int pressure, int pressureUnit) {

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " getPsiConvertedPressure pressure: "
                + pressure + " pressureUnit : " + pressureUnit);
        float convertedPressure = pressure;
        if (pressureUnit != INVALID_INT_VALUE) {
            if (isPnetArchitectureFromControl()) { // isPnetArchitecture()
                if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnitPnet.UNIT_PSI) {
                    convertedPressure = (float) (convertedPressure / VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnitPnet.UNIT_BAR) {
                    convertedPressure = (float) ((convertedPressure / VsmServiceInterfaceConstants.PSI_TO_KPA)
                            * VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                            "Unknown Pressure Unit PNet");
                }
            } else {
                if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_PSI) {
                    convertedPressure = (float) (convertedPressure / VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_BAR) {
                    convertedPressure = (float) ((convertedPressure / VsmServiceInterfaceConstants.PSI_TO_KPA)
                            * VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            }
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " pressure : "
                    + pressure + " pressureUnit : " + pressureUnit + " convertedPressure : "
                    + convertedPressure);
        }
        return pressureUnit == getBarConstant()
                ? String.valueOf(Math.round(convertedPressure * 10.0) / 10.0)
                : String.valueOf(Math.round(convertedPressure));
    }

    /**
     * @param pressure     pressure value.
     * @param pressureUnit pressure value.
     * @return : converted tire pressure value.
     * @brief Method to convert Tire Pressure from PSI to current unit.
     */
    public float convertTirePressurePsiToUnit(int pressure, int pressureUnit) {
        float convertedPressure = pressure;
        if (pressureUnit != INVALID_INT_VALUE) {
            if (isPnetArchitectureFromControl()) { //isPnetArchitecture()
                if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnitPnet.UNIT_KPA) {
                    convertedPressure = (float) (convertedPressure * VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnitPnet.UNIT_BAR) {
                    convertedPressure = (float) (convertedPressure * VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit PNet");
                }
            } else {
                if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_KPA) {
                    convertedPressure = (float) (convertedPressure * VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_BAR) {
                    convertedPressure = (float) (convertedPressure * VsmServiceInterfaceConstants.PSI_TO_BAR);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            }
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " pressure : "
                    + pressure + " pressureUnit : " + pressureUnit + " convertedPressure : " + convertedPressure);
        }
        return (Math.round(convertedPressure * VehicleHmiConstants.STFA_FLOAT_FACTOR)
                / VehicleHmiConstants.STFA_FLOAT_FACTOR);
    }

    /**
     * @param pressure     pressure value.
     * @param pressureUnit pressure value.
     * @return : converted tire pressure value into Kpa
     * @brief Method to convert Tire Pressure to Kpa.
     */
    public double getPressureInKpa(double pressure, int pressureUnit) {
        double convertedPressure = pressure;
        if (pressureUnit != INVALID_INT_VALUE) {
            if (isPnetArchitectureFromControl()) { //isPnetArchitecture()
                if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnitPnet.UNIT_PSI) {
                    convertedPressure = (float) (convertedPressure * VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnitPnet.UNIT_BAR) {
                    convertedPressure = (float) ((convertedPressure / VsmServiceInterfaceConstants.PSI_TO_BAR)
                            * VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            } else {
                if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_PSI) {
                    convertedPressure = (float) (convertedPressure * VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else if (pressureUnit == VsmServiceInterfaceConstants.TirePressureUnit.UNIT_BAR) {
                    convertedPressure = (float) ((convertedPressure / VsmServiceInterfaceConstants.PSI_TO_BAR)
                            * VsmServiceInterfaceConstants.PSI_TO_KPA);
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown Pressure Unit");
                }
            }
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, " pressure : "
                    + pressure + " pressureUnit : " + pressureUnit + " kpa convertedPressure : " + convertedPressure);
        }
        return convertedPressure;
    }

    /**
     * @return : constant value for Bar.
     * @brief Method to get constant value for bar
     */
    public int getBarConstant() {
        int barConstant;
        if (isPnetArchitectureFromControl()) { //isPnetArchitecture()
            barConstant = VsmServiceInterfaceConstants.TirePressureUnitPnet.UNIT_BAR;
        } else {
            barConstant = VsmServiceInterfaceConstants.TirePressureUnit.UNIT_BAR;
        }
        return barConstant;
    }

    /**
     * @param context    : Context
     * @param stringName : string resource name
     * @return : String -string value
     * @brief : method to find the string from hmi.common.resource
     */
    public static String getStringResource(Context context, String stringName) {
        TraceLog.entryLog();
        String resourceString = "";
        if (stringName != null && null != context) {
            int resourceId = context.getResources()
                    .getIdentifier(stringName, CommonControlConstants.RESOURSE_TYPE_STRING, PACKAGE_NAME);
            if (resourceId != 0) {
                resourceString = context.getString(resourceId);
            }
        }
        TraceLog.exitLog();
        return resourceString;
    }

    /**
     * @brief get String Resource From Int
     */
    public static String getStringResourceFromInt(Context context, int resId) {
        TraceLog.entryLog();
        String resourceString = "";
        if (resId != 0) {
            resourceString = context.getString(resId);

        }
        TraceLog.exitLog();
        return resourceString;
    }

    /**
     * @param context   : context.
     * @param controlId : shortcut control Id.
     * @param status    : selection status of control in shortcut.
     * @return Drawable : source image.
     * @brief Method to get shortcut image.
     */
    public Drawable getControlDrawableShortcut(Context context, int controlId, boolean status) {
        Drawable shortcutImage = null;
        switch (controlId) {
            case VEHICLE_REAR_VIEW_CAMERA:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            getRearViewCamerIcons(true));
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            getRearViewCamerIcons(false));
                }
                break;
            case VEHICLE_SURROUND_CAMERA:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA_DISABLED);
                }
                break;
            case VEHICLE_FWD_FACING_CAMERA:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            getForwardFacingViewCamerIcons(true));
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            getForwardFacingViewCamerIcons(false));
                }
                break;
            case VEHICLE_CARGO_CAMERA:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_CARGO_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_CARGO_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            getTrailerReverseCameraIcons(
                                    getVehiclemodel(), true));
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            getTrailerReverseCameraIcons(
                                    getVehiclemodel(), false));
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                if (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                        && status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                if (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                        && status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                if (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                        && status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                if (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                        && status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                if (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                        && status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_AUX1_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_AUX2_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_AUX2_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            getLeftMirrorCameraIcons(
                                    getVehiclemodel(), true));
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            getLeftMirrorCameraIcons(
                                    getVehiclemodel(), false));
                }
                break;
            case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            getRightMirrorCameraIcons(
                                    getVehiclemodel(), true));
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            getRightMirrorCameraIcons(
                                    getVehiclemodel(), false));
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_SHORTCUT_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_SHORTCUT_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(getActualControlId(controlId))
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE && status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_ON);
                    if (shortcutImage != null) {
                        int selectedColor = Util.getColorFromResourceManager(context,
                                UiResourceConstant.COLOR_SELECTED);
                        shortcutImage.setColorFilter(new PorterDuffColorFilter(selectedColor,
                                PorterDuff.Mode.SRC_IN));
                    }
                    TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                            + UiResourceConstant.IC_CONTROL_MIRROR_DIMMER);
                } else if (VehicleControlsInterfaceManager.getInstance().getStatus(getActualControlId(controlId))
                        == VehicleHmiConstants.DEFAULT_INT_VALUE && status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_OFF);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED);
                    TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                            + UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_SCREEN_OFF);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_SCREEN_OFF_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD);
                    TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                            + UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_SHORTCUT);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_DISABLED);
                    TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                            + UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_SHORTCUT_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT:
                shortcutImage = getImageFromResourceManager(context,
                        getPowerSideStepResources()[VehicleHmiConstants.DEFAULT_INT_VALUE]);
                TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                        + getPowerSideStepResources()[VehicleHmiConstants.DEFAULT_INT_VALUE]);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_BED_LOWERING_DISABLED);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_BED_LOWERING_DD_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA_DISABLED);
                }
                break;
            default:
                TraceLog.log(VehicleHmiConstants.TAG, "Invalid Control Id");
                break;
        }
        return shortcutImage;
    }

    /**
     * @param context   : context.
     * @param controlId : shortcut control Id.
     * @param status    : selection status of control in shortcut.
     * @return Drawable : source image.
     * @brief Method to get shortcut image.
     */

    public Drawable getControlDrawable(Context context, int controlId, boolean status) {
        Drawable shortcutImage = null;
        switch (controlId) {
            case VEHICLE_REAR_VIEW_CAMERA:

                if ((VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION) == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                    shortcutImage = getImageFromResourceManager(context,
                            getRearViewCamerIcons(true));
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            getRearViewCamerIcons(false));
                }
                break;
            case VEHICLE_SURROUND_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_SURROUND_CAMERA_WORKING_CONDITION) == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA_DISABLED);
                }
                break;
            case VEHICLE_FWD_FACING_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            getForwardFacingViewCamerIcons(true));
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            getForwardFacingViewCamerIcons(false));
                }
                break;
            case VEHICLE_CARGO_CAMERA:

                if ((VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_CARGO_CAMERA_WORKING_CONDITION) == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_CARGO_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_CARGO_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                if ((VehicleControlsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind
                                .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)) {
                    shortcutImage = getImageFromResourceManager(context,
                            getTrailerReverseCameraIcons(
                                    getVehiclemodel(), true));
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            getTrailerReverseCameraIcons(
                                    getVehiclemodel(), false));
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                    && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        != VehicleHmiConstants.DEFAULT_INT_VALUE
                    && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                    && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        != VehicleHmiConstants.DEFAULT_INT_VALUE
                        && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                    && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        != VehicleHmiConstants.DEFAULT_INT_VALUE
                        && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                    && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        != VehicleHmiConstants.DEFAULT_INT_VALUE
                        && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                if ((SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                    && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        != VehicleHmiConstants.DEFAULT_INT_VALUE
                        && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_AUX1_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_AUX2_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_AUX2_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            getLeftMirrorCameraIcons(
                                    getVehiclemodel(), true));
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            getLeftMirrorCameraIcons(
                                    getVehiclemodel(), false));
                }
                break;
            case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            getRightMirrorCameraIcons(
                                    getVehiclemodel(), true));
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            getRightMirrorCameraIcons(
                                    getVehiclemodel(), false));
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB:

                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_SHORTCUT_CAMERA);

                break;
            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(getActualControlId(controlId))
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_ON);
                    if (shortcutImage != null) {
                        int selectedColor = Util.getColorFromResourceManager(context,
                                UiResourceConstant.COLOR_SELECTED);
                        shortcutImage.setColorFilter(new PorterDuffColorFilter(selectedColor,
                                PorterDuff.Mode.SRC_IN));
                    }
                    TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                            + UiResourceConstant.IC_CONTROL_MIRROR_DIMMER);
                } else if (VehicleControlsInterfaceManager.getInstance().getStatus(getActualControlId(controlId))
                        == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_OFF);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED);
                    TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                            + UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:

                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_SCREEN_OFF);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD);
                    TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                            + UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_SHORTCUT);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_DISABLED);
                    TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                            + UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_SHORTCUT_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT:
                shortcutImage = getImageFromResourceManager(context,
                        getPowerSideStepResources()[VehicleHmiConstants.DEFAULT_INT_VALUE]);
                TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                        + getPowerSideStepResources()[VehicleHmiConstants.DEFAULT_INT_VALUE]);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT:
                if (status) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_BED_LOWERING_ENABLED);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_BED_LOWERING_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA_DISABLED);
                }
                break;
            default:
                TraceLog.log(VehicleHmiConstants.TAG, "Invalid Control Id");
                break;
        }
        return shortcutImage;
    }

    /**
     * @param context   : context.
     * @param controlId : shortcut control Id.
     * @return Drawable : source image.
     * @brief Method to get disabled shortcut image.
     */
    public Drawable getDisabledControlDrawable(Context context, int controlId) {
        Drawable shortcutImage = null;
        switch (controlId) {
            case VEHICLE_REAR_VIEW_CAMERA:
                shortcutImage = getImageFromResourceManager(context,
                        getRearViewCamerIcons(false));
                break;
            case VEHICLE_SURROUND_CAMERA:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA_DISABLED);
                break;
            case VEHICLE_FWD_FACING_CAMERA:
                shortcutImage = getImageFromResourceManager(context,
                        getForwardFacingViewCamerIcons(false));
                break;
            case VEHICLE_CARGO_CAMERA:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_CARGO_CAMERA_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                shortcutImage = getImageFromResourceManager(context,
                        getTrailerReverseCameraIcons(
                                getVehiclemodel(), false));
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_AUX2_CAMERA_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                shortcutImage = getImageFromResourceManager(context,
                        getLeftMirrorCameraIcons(
                                getVehiclemodel(), false));
                break;
            case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                shortcutImage = getImageFromResourceManager(context,
                        getRightMirrorCameraIcons(
                                getVehiclemodel(), false));
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_SHORTCUT_CAMERA_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_SCREEN_OFF_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_DISABLED);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT:
                int powerSideStepStatus = VehicleControlsInterfaceManager.getInstance().getStatus(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
                if (powerSideStepStatus
                        == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                        || powerSideStepStatus
                        == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_DEPLOY_STEP_DISABLED);
                } else {
                    shortcutImage = getImageFromResourceManager(context,
                            UiResourceConstant.IC_CONTROL_RETRACT_STEP_DISABLED);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT:
                shortcutImage = getImageFromResourceManager(context,
                        UiResourceConstant.IC_CONTROL_BED_LOWERING_DD_DISABLED);
                break;
            default:
                TraceLog.log(VehicleHmiConstants.TAG, "Invalid Control Id");
                break;
        }
        return shortcutImage;
    }


    /**
     * @return : Icon will be return.
     * @brief : This method is used to get EC mirror drawables.
     */
    public Drawable getTempControlDrawableForEcMirror(Context context, int controlId) {
        Drawable imageDrawable = null;
        if (VehicleControlsInterfaceManager.getInstance().getStatus(getActualControlId(controlId))
                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            imageDrawable = getImageFromResourceManager(context,
                    UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_OFF);
            TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                    + UiResourceConstant.IC_CONTROL_MIRROR_DIMMER);
        } else if (VehicleControlsInterfaceManager.getInstance().getStatus(getActualControlId(controlId))
                == VehicleHmiConstants.DEFAULT_INT_VALUE) {
            imageDrawable = getImageFromResourceManager(context,
                    UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_ON);
            if (imageDrawable != null) {
                int selectedColor = Util.getColorFromResourceManager(context,
                        UiResourceConstant.COLOR_SELECTED);
                imageDrawable.setColorFilter(new PorterDuffColorFilter(selectedColor,
                        PorterDuff.Mode.SRC_IN));
            }
        } else {
            imageDrawable = getImageFromResourceManager(context,
                    UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED);
            TraceLog.log(Log.INFO, "Util:", "getControlDrawable() : "
                    + UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED);
        }
        return imageDrawable;
    }

    /**
     * @param drawable : drawable resource
     * @return Icon : for the resource.
     * @brief Method to get icon from drawable.
     */
    public Icon getIconFromDrawable(Drawable drawable) {
        TraceLog.entryLog();
        Bitmap bitmap = null;
        if (drawable instanceof BitmapDrawable) {
            bitmap = ((BitmapDrawable) drawable).getBitmap();
        } else if (drawable instanceof LayerDrawable) {
            LayerDrawable layerDrawable = (LayerDrawable) drawable;
            final int width = layerDrawable.getIntrinsicWidth();
            final int height = layerDrawable.getIntrinsicHeight();
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            layerDrawable.setBounds(0, 0, width, height);
            layerDrawable.draw(new Canvas(bitmap));
        } else {
            if (drawable != null) {
                bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                        drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
                drawable.draw(canvas);
            }
            TraceLog.log(VehicleHmiConstants.TAG, "Unknown drawable type");
        }
        Icon icon = null;
        if (bitmap != null) {
            icon = Icon.createWithBitmap(bitmap);
            //bitmap.recycle();
            bitmap = null;
        }
        TraceLog.exitLog();
        return icon;
    }

    /**
     * @param context   : context.
     * @param controlId : controls Id.
     * @return String : source name.
     * @brief Method to get source name for shortcut.
     */
    public static String getCameraTitleName(Context context, int controlId) {
        String cameraTitleName = DEFAULT_STRING_VALUE;
        switch (controlId) {
            case CAMERA_FAVORITE:
                cameraTitleName = getStringResource(context, UiResourceConstant.CAMERA_FAVORITE_TITLE);
                break;
            case CAMERA_VEHICLE:
                cameraTitleName = getStringResource(context, UiResourceConstant.CAMERA_VEHICLE_TITLE);
                break;
            case CAMERA_TRAILER:
                cameraTitleName = getStringResource(context, UiResourceConstant.CAMERA_TRAILER_TITLE);
                break;
            case CAMERA_AUX:
                cameraTitleName = getStringResource(context, UiResourceConstant.CAMERA_AUX_TITLE);
                break;
            default:
                TraceLog.log(VehicleHmiConstants.TAG, "Invalid shortcut Id");
        }
        return cameraTitleName;
    }

    /**
     * @param context   : context.
     * @param controlId : controls Id.
     * @return String : source name.
     * @brief Method to get source name for shortcut.
     */
    public String getShortcutName(Context context, int controlId) {
        String shortcutName = DEFAULT_STRING_VALUE;
        switch (controlId) {
            case VEHICLE_REAR_VIEW_CAMERA:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_REAR_VIEW_CAMERA);
                break;
            case VEHICLE_SURROUND_CAMERA:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_SURROUND_VIEW_CAMERA);
                break;
            case VEHICLE_FWD_FACING_CAMERA:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_FWD_FACING_CAMERA);
                break;
            case VEHICLE_CARGO_CAMERA:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_CARGO_CAMERA);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_TRAILER_REVERSE_GUIDANCE);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_TRAILER_SURROUND_VIEW_CAMERA);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_TRAILER_SURROUND_VIEW_CAMERA_FRONT);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_TRAILER_SURROUND_VIEW_CAMERA_REAR);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_TRAILER_SURROUND_VIEW_CAMERA_LEFT);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_TRAILER_SURROUND_VIEW_CAMERA_RIGHT);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                shortcutName = getStringResource(context, UiResourceConstant.CONTROL_AUX1_CAMERA);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                shortcutName = determineAuxCamera(context);
                break;
            case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_LEFT_MIRROR_VIEW);
                break;
            case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_RIGHT_MIRROR_VIEW);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_VEHICLE_CAMERAS);
                break;
            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_MIRROR_DIMMER);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_SCREEN_OFF);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_HEADREST_THIRD);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT:
                shortcutName = getStringResource(context,
                        getPowerSideStepResources()[VehicleHmiConstants.FIRST_INDEX]);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT:
                shortcutName = getStringResource(context,
                        UiResourceConstant.CONTROL_SHORTCUT_BED_LOWERING);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                shortcutName = getStringResource(context, UiResourceConstant.CONTROL_TOP_PLUS_FRONT_CAMERA);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                shortcutName = getStringResource(context, UiResourceConstant.CONTROL_TOP_PLUS_REAR_CAMERA);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                shortcutName = getStringResource(context, UiResourceConstant.CONTROL_FRONT_CROSS_PATH_CAMERA);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                shortcutName = getStringResource(context, UiResourceConstant.CONTROL_REAR_CROSS_PATH_CAMERA);
                break;
            default:
                TraceLog.log(VehicleHmiConstants.TAG, "Invalid shortcut Id");
        }
        return shortcutName;
    }

    /**
     * @brief : This method is used to determine the correct aux camera name.
     * @param context : Context
     * @return : Aux camera name.
     */
    private String determineAuxCamera(Context context) {
        if (VehicleControlsInterfaceManager.getInstance().isControlServiceInterfaceNull()) {
            VehicleControlsInterfaceManager.getInstance().bindService(context,
                    VehicleHmiConstants.ControlBindMode.CONTROL_SHORTCUT);
            new Handler().postDelayed(() -> {
                getAuxCameraName(context);
            }, 100);
        }
        return getAuxCameraName(context);
    }

    /**
     * @brief : This method is used to get aux camera name.
     * @param context : Context
     * @return : String value
     */
    private String getAuxCameraName(Context context) {
        String auxCameraName = VehicleHmiConstants.DEFAULT_STRING_VALUE;
        List<VehicleControlShortcutOption> availableControls
                = VehicleControlsInterfaceManager.getInstance().getAvailableShortcutControls();
        if (availableControls != null) {
            for (VehicleControlShortcutOption controlOption : availableControls) {
                if (controlOption.getControlId() == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1) {
                    auxCameraName = getStringResource(context, UiResourceConstant.CONTROL_AUX2_CAMERA);
                    break;
                } else {
                    auxCameraName = getStringResource(context, UiResourceConstant.CONTROL_AUX1_CAMERA);
                }
            }
        }
        return auxCameraName;
    }

    /**
     * @param controlShortcutOption item of VehicleControlShortcutOption
     * @return array of ControlListItem objects
     * @brief Method to build a list of options from available controls option ids
     */
    public ShortcutControlListItem getShortcutControlItem(VehicleControlShortcutOption controlShortcutOption) {
        entryLog();
        ShortcutControlListItem shortcutControlListItem = null;
        int typeShortcut = VehicleHmiConstants.ControlsOptionType.TYPE_SHORTCUT;
        if (controlShortcutOption != null) {
            if (controlShortcutOption.getControlId()
                    == VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1) {
                mAuxAvailable = true;
            }
        }
        if (controlShortcutOption != null) {
            ShortcutControlListItem item = null;
            switch (controlShortcutOption.getControlId()) {
                case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA:
                    if (VehicleControlsInterfaceManager.getInstance().getStatus(
                            VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(), typeShortcut,
                                getRearViewCamerIcons(true),
                                UiResourceConstant.CONTROL_REAR_VIEW_CAMERA,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(), typeShortcut,
                                getRearViewCamerIcons(false),
                                UiResourceConstant.CONTROL_REAR_VIEW_CAMERA,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA:
                    if (VehicleControlsInterfaceManager.getInstance().getStatus(
                            VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_SURROUND_CAMERA_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut, UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA,
                                UiResourceConstant.CONTROL_SURROUND_VIEW_CAMERA,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut, UiResourceConstant.IC_CONTROL_SURROUND_VIEW_CAMERA_DISABLED,
                                UiResourceConstant.CONTROL_SURROUND_VIEW_CAMERA,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                    if (VehicleControlsInterfaceManager.getInstance()
                            .getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(), typeShortcut,
                                getForwardFacingViewCamerIcons(true),
                                UiResourceConstant.CONTROL_FWD_FACING_CAMERA,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(), typeShortcut,
                                getForwardFacingViewCamerIcons(false),
                                UiResourceConstant.CONTROL_FWD_FACING_CAMERA,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                    if (getVehiclemodel()
                            == VsmServiceInterfaceConstants.VehicleModel.DT) {
                        if (VehicleControlsInterfaceManager.getInstance().getStatus(
                                VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(), typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DT,
                                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_DT,
                                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                    } else if (getVehiclemodel()
                            == VsmServiceInterfaceConstants.VehicleModel.DS) {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DS,
                                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_DS,
                                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                    } else if (getVehiclemodel()
                            == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_HDCC,
                                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_HDCC,
                                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                    } else {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_HDCC,
                                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_HDCC,
                                    UiResourceConstant.SETTINGS_TRAILER_REVERSE_GUIDANCE,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                    if (SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                            && SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                            != VehicleHmiConstants.DEFAULT_INT_VALUE
                            && VehicleControlsInterfaceManager.getInstance()
                            .getStatus(VsmServiceInterfaceConstants.Kind
                            .TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_DISABLED,
                                UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                    if (SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                            && SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                            != VehicleHmiConstants.DEFAULT_INT_VALUE
                            && VehicleControlsInterfaceManager.getInstance()
                            .getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT_DISABLED,
                                UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_FRONT,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                    if (SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                            && SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                            != VehicleHmiConstants.DEFAULT_INT_VALUE
                            && VehicleControlsInterfaceManager.getInstance()
                            .getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR_DISABLED,
                                UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_REAR,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                    if (SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                            && SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                            != VehicleHmiConstants.DEFAULT_INT_VALUE
                            && VehicleControlsInterfaceManager.getInstance()
                            .getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT_DISABLED,
                                UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_LEFT,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                    if (SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                            && SystemSettingsInterfaceManager.getInstance()
                            .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                            != VehicleHmiConstants.DEFAULT_INT_VALUE
                            && VehicleControlsInterfaceManager.getInstance()
                            .getStatus(VsmServiceInterfaceConstants.Kind
                                    .TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT_DISABLED,
                                UiResourceConstant.CONTROL_TRAILER_SURROUND_VIEW_CAMERA_RIGHT,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                    if (VehicleControlsInterfaceManager.getInstance()
                            .getStatus(VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_AUX_CAMERA_1_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_AUX1_CAMERA,
                                UiResourceConstant.CONTROL_AUX1_CAMERA,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED,
                                UiResourceConstant.CONTROL_AUX1_CAMERA,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                    if (VehicleControlsInterfaceManager.getInstance().getStatus(
                            VsmServiceInterfaceConstants.Kind
                                    .VEHICLE_AUX_CAMERA_2_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        if (mAuxAvailable) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_AUX2_CAMERA,
                                    UiResourceConstant.CONTROL_AUX2_CAMERA,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_AUX1_CAMERA,
                                    UiResourceConstant.CONTROL_AUX1_CAMERA,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        }
                    } else {
                        if (mAuxAvailable) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_AUX2_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_AUX2_CAMERA,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_AUX1_CAMERA_DISABLED,
                                    UiResourceConstant.CONTROL_AUX1_CAMERA,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                    if (getVehiclemodel()
                            == VsmServiceInterfaceConstants.VehicleModel.DT) {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DT,
                                    UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DT,
                                    UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                    } else if (getVehiclemodel()
                            == VsmServiceInterfaceConstants.VehicleModel.DS) {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DS,
                                    UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DS,
                                    UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }

                    } else if (getVehiclemodel()
                            == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_HDCC,
                                    UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_HDCC,
                                    UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                    } else {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_HDCC,
                                    UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_HDCC,
                                    UiResourceConstant.CAMERA_LEFT_MIRROR_VIEW,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "Vehicle control Model +Carmodel not DS,DT,HDCC");
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                    if (getVehiclemodel()
                            == VsmServiceInterfaceConstants.VehicleModel.DT) {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DT,
                                    UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_DT,
                                    UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                    } else if (getVehiclemodel()
                            == VsmServiceInterfaceConstants.VehicleModel.DS) {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DS,
                                    UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_DS,
                                    UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }

                    } else if (getVehiclemodel()
                            == VsmServiceInterfaceConstants.VehicleModel.HDCC) {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_HDCC,
                                    UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_HDCC,
                                    UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                    } else {
                        if (VehicleControlsInterfaceManager.getInstance()
                                .getStatus(VsmServiceInterfaceConstants.Kind
                                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                                == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_HDCC,
                                    UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                    true,
                                    controlShortcutOption.getWidgetId());
                        } else {
                            shortcutControlListItem = new ShortcutControlListItem(
                                    controlShortcutOption.getControlId(),
                                    typeShortcut,
                                    UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_HDCC,
                                    UiResourceConstant.CAMERA_RIGHT_MIRROR_VIEW,
                                    false,
                                    controlShortcutOption.getWidgetId());
                        }
                        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                                "Vehicle control Model +Carmodel not DS,DT,HDCC");
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB:
                    if (VehicleControlsInterfaceManager.getInstance().getCameraTabAvailabilityStatus()) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_SHORTCUT_CAMERA,
                                UiResourceConstant.CONTROL_SHORTCUT_VEHICLE_CAMERAS,
                                controlShortcutOption.isAvailable(),
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT:
                    if (VehicleControlsInterfaceManager.getInstance().getStatus(
                            getActualControlId(controlShortcutOption.getControlId()))
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_ON,
                                UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                controlShortcutOption.isAvailable(),
                                controlShortcutOption.getWidgetId());
                    } else if (VehicleControlsInterfaceManager.getInstance()
                            .getStatus(getActualControlId(controlShortcutOption.getControlId()))
                            == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_OFF,
                                UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                controlShortcutOption.isAvailable(),
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_MIRROR_DIMMER_DISABLED,
                                UiResourceConstant.CONTROL_MIRROR_DIMMER,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:
                    shortcutControlListItem = new ShortcutControlListItem(
                            controlShortcutOption.getControlId(),
                            typeShortcut,
                            UiResourceConstant.IC_CONTROL_SCREEN_OFF,
                            UiResourceConstant.CONTROL_SCREEN_OFF,
                            true,
                            controlShortcutOption.getWidgetId());
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT:
                    int headRestStatus = VehicleControlsInterfaceManager.getInstance().getStatus(
                            VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST);
                    boolean workingCondition = (VehicleControlsInterfaceManager.getInstance().getStatus(
                            VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_WORKING_CONDITION)
                            == 0 ? false : true);
                    String iconThirdHeadRest;
                    String titleNameThirdHeadRest = UiResourceConstant.CONTROL_HEADREST_THIRD;
                    if (workingCondition) {
                        iconThirdHeadRest = UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_SHORTCUT;
                    } else {
                        iconThirdHeadRest = UiResourceConstant.IC_CONTROL_HEAD_REST_FOLD_SHORTCUT_DISABLED;
                    }
                    if (headRestStatus == VsmServiceInterfaceConstants.FIRST_INDEX) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                iconThirdHeadRest, titleNameThirdHeadRest,
                                workingCondition,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                iconThirdHeadRest, titleNameThirdHeadRest,
                                workingCondition,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT:
                    int powerSideStepStatus = VehicleControlsInterfaceManager.getInstance().getStatus(
                            VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
                    int powerSideStepWorkingCondition = VehicleControlsInterfaceManager.getInstance().getStatus(
                            VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION);
                    String icon;
                    String titleName;
                    if (powerSideStepWorkingCondition
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        if (powerSideStepStatus
                                == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                                || powerSideStepStatus
                                == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                            icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP_SELECTED;
                            titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
                        } else {
                            icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP_SELECTED;
                            titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
                        }
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                icon, titleName, true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        if (powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                                || powerSideStepStatus
                                == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                            icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP_DISABLED;
                            titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
                        } else {
                            icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP_DISABLED;
                            titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
                        }
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                icon, titleName, false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                    if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_CARGO_CAMERA_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_CARGO_CAMERA,
                                UiResourceConstant.CONTROL_CARGO_CAMERA,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_CARGO_CAMERA_DISABLED,
                                UiResourceConstant.CONTROL_CARGO_CAMERA,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT:
                    if (VehicleControlsInterfaceManager.getInstance().getStatus(new Util().getActualControlId(
                            controlShortcutOption.getControlId()))
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(), typeShortcut,
                                UiResourceConstant.IC_CONTROL_BED_LOWERING_ENABLED,
                                UiResourceConstant.CONTROL_BED_LOWERING,
                                controlShortcutOption.isAvailable(),
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(
                                controlShortcutOption.getControlId(),
                                typeShortcut,
                                UiResourceConstant.IC_CONTROL_BED_LOWERING_DISABLED,
                                UiResourceConstant.CONTROL_BED_LOWERING,
                                controlShortcutOption.isAvailable(),
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                //CACSS11006
                case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA:
                    if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(controlShortcutOption.getControlId(),
                                typeShortcut, UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA,
                                UiResourceConstant.CONTROL_TOP_PLUS_FRONT_CAMERA,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(controlShortcutOption.getControlId(),
                                typeShortcut, UiResourceConstant.IC_CONTROL_TOP_PLUS_FRONT_CAMERA_DISABLED,
                                UiResourceConstant.CONTROL_TOP_PLUS_FRONT_CAMERA,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;

                case VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA:
                    if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(controlShortcutOption.getControlId(),
                                typeShortcut, UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA,
                                UiResourceConstant.CONTROL_TOP_PLUS_REAR_CAMERA,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(controlShortcutOption.getControlId(),
                                typeShortcut, UiResourceConstant.IC_CONTROL_TOP_PLUS_REAR_CAMERA_DISABLED,
                                UiResourceConstant.CONTROL_TOP_PLUS_REAR_CAMERA,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;

                case VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA:
                    if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(controlShortcutOption.getControlId(),
                                typeShortcut, UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA,
                                UiResourceConstant.CONTROL_FRONT_CROSS_PATH_CAMERA,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(controlShortcutOption.getControlId(),
                                typeShortcut, UiResourceConstant.IC_CONTROL_FRONT_CROSS_PATH_CAMERA_DISABLED,
                                UiResourceConstant.CONTROL_FRONT_CROSS_PATH_CAMERA,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;

                case VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA:
                    if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                            .VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION)
                            == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                        shortcutControlListItem = new ShortcutControlListItem(controlShortcutOption.getControlId(),
                                typeShortcut, UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA,
                                UiResourceConstant.CONTROL_REAR_CROSS_PATH_CAMERA,
                                true,
                                controlShortcutOption.getWidgetId());
                    } else {
                        shortcutControlListItem = new ShortcutControlListItem(controlShortcutOption.getControlId(),
                                typeShortcut, UiResourceConstant.IC_CONTROL_REAR_CROSS_PATH_CAMERA_DISABLED,
                                UiResourceConstant.CONTROL_REAR_CROSS_PATH_CAMERA,
                                false,
                                controlShortcutOption.getWidgetId());
                    }
                    break;
                default:
                    TraceLog.log(" Invalid Controls option");
                    break;
            }
        }
        exitLog();
        return shortcutControlListItem;
    }

    /**
     * @return : integer value
     * @brief : this method is used to get vehicle model
     */
    private int getVehiclemodel() {
        return SystemSettingsInterfaceManager.getInstance().getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
    }


    /**
     * @param controlId : control id
     * @return actual control id
     * @brief : This method is used to get the actual control id.
     */
    public int getActualControlId(int controlId) {
        int actualControlId = VehicleHmiConstants.INVALID_CONTROL_ID;
        switch (controlId) {
            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT:
                actualControlId = VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT:
                actualControlId = VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT:
                actualControlId = VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT:
                actualControlId = VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE;
                break;
            default:
                break;

        }
        return actualControlId;
    }


    /**
     * @param controlId : controlId
     * @param status    : status
     * @return : boolean value
     * @brief : This method is used to get the availability of shortcut item.
     */
    public boolean getControlAvailability(int controlId, boolean status) {
        boolean isAvailable = false;
        switch (controlId) {
            case VEHICLE_REAR_VIEW_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_REAR_VIEW_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VEHICLE_SURROUND_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_SURROUND_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VEHICLE_FWD_FACING_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_FWD_FACING_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VEHICLE_CARGO_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_CARGO_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_TRAILER_REVERSE_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA:
                if (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                        && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        != VehicleHmiConstants.DEFAULT_INT_VALUE
                        && VehicleControlsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW:
                if (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                        && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        != VehicleHmiConstants.DEFAULT_INT_VALUE
                        && VehicleControlsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW:
                if (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                        && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        != VehicleHmiConstants.DEFAULT_INT_VALUE
                        && VehicleControlsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW:
                if (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                        && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        != VehicleHmiConstants.DEFAULT_INT_VALUE
                        && VehicleControlsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW:
                if (SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE
                        && SystemSettingsInterfaceManager.getInstance()
                        .getStatus(SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS)
                        != VehicleHmiConstants.DEFAULT_INT_VALUE
                        && VehicleControlsInterfaceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind
                                .TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .LEFT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .RIGHT_MIRROR_VIEW_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB:

                isAvailable = true;

                break;
            case VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(getActualControlId(controlId))
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else if (VehicleControlsInterfaceManager.getInstance().getStatus(getActualControlId(controlId))
                        == VehicleHmiConstants.DEFAULT_INT_VALUE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF:
                isAvailable = true;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT:
                isAvailable = true;
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(
                        VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                }
                Log.d("CACDF-158226", "Util getControlAvailability isAvailable " + isAvailable);

                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT:
                isAvailable = true;
                break;
            case VEHICLE_TOP_PLUS_FRONT_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_TOP_PLUS_FRONT_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VEHICLE_TOP_PLUS_REAR_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_TOP_PLUS_REAR_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VEHICLE_FRONT_CROSS_PATH_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_FRONT_CROSS_PATH_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            case VEHICLE_REAR_CROSS_PATH_CAMERA:
                if (VehicleControlsInterfaceManager.getInstance().getStatus(VsmServiceInterfaceConstants.Kind
                        .VEHICLE_REAR_CROSS_PATH_CAMERA_WORKING_CONDITION)
                        == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
                    isAvailable = true;
                } else {
                    isAvailable = false;
                }
                break;
            default:
                TraceLog.log(VehicleHmiConstants.TAG, "Invalid Control Id");
                break;
        }
        return isAvailable;
    }

    /**
     * @param isIconActive active/disabled state of icon
     * @return String Object contains the resource for the icon
     * @brief Method to return Rear view camera Icons based on Vehicle Model
     */
    public String getRearViewCamerIcons(boolean isIconActive) {
        String icon = "";
        mVehicleLineConfigValue = VsmServiceInterfaceManager.getInstance().getVehicleLineConfigValue();
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "Vehicle line configuration rearview icons:" + mVehicleLineConfigValue);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RVC_VEHICLE_LINE_CONFIG_VALUE,
                mVehicleLineConfigValue);
        if (isPnetArchitecture()) {
            switch (getVehiclemodel()) {
                case VsmServiceInterfaceConstants.VehicleModel.DT:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_DT;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_DT_DISABLED;
                    }
                    break;
                case VsmServiceInterfaceConstants.VehicleModel.DS:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_DS;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_DS_DISABLED;
                    }
                    break;
                case VsmServiceInterfaceConstants.VehicleModel.HDCC:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_HDCC;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_HDCC_DISABLED;
                    }
                    break;
                case VsmServiceInterfaceConstants.VehicleModel.RU:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_RU;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_RU_DISABLED;
                    }
                    break;
                default:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_DISABLED;
                    }
                    break;
            }
        } else {
            switch (mVehicleLineConfigValue) {
                case VsmServiceInterfaceConstants.VehicleLineConfiguration.WL:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_WL_ACTIVE;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_WL_DISABLED;
                    }
                    break;
                case VsmServiceInterfaceConstants.VehicleLineConfiguration.MP:
                case VsmServiceInterfaceConstants.VehicleLineConfiguration.M1:
                case VsmServiceInterfaceConstants.VehicleLineConfiguration.M4:
                case VsmServiceInterfaceConstants.VehicleLineConfiguration.MV:
                case VsmServiceInterfaceConstants.VehicleLineConfiguration.M6:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_MX_ACTIVE;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_MX_DISABLED;
                    }
                    break;
                case VsmServiceInterfaceConstants.VehicleLineConfiguration.D_UV:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_598_ACTIVE;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_598_DISABLED;
                    }
                    break;
                case VsmServiceInterfaceConstants.VehicleLineConfiguration.B_UV:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_363_ACTIVE;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_363_DISABLED;
                    }
                    break;
                case VsmServiceInterfaceConstants.VehicleLineConfiguration.FASTBACK:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_376_ACTIVE;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_376_DISABLED;
                    }
                    break;
                default:
                    if (isIconActive) {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA;
                    } else {
                        icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_DISABLED;
                    }
                    break;
            }
        }
        return icon;

    }

    /**
     * @param isIconActive active/disabled state of icon
     * @param vehicleModel vehicle model
     * @return String Object contains the resource for the icon
     * @brief Method to get trailer reverse camera Icons based on Vehicle Model
     */
    public String getTrailerReverseCameraIcons(int vehicleModel, boolean isIconActive) {
        String icon = "";
        switch (vehicleModel) {
            case VsmServiceInterfaceConstants.VehicleModel.DT:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DT;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_DT;
                }
                break;
            case VsmServiceInterfaceConstants.VehicleModel.DS:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DS;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_DS;
                }
                break;
            case VsmServiceInterfaceConstants.VehicleModel.HDCC:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_HDCC;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_HDCC;
                }
                break;
            default:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_HDCC;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_TRAILER_REVERSE_CAMERA_DISABLED_HDCC;
                }
                break;
        }
        return icon;

    }

    /**
     * @param isIconActive active/disabled state of icon
     * @param vehicleModel vehicle model
     * @return String Object contains the resource for the icon
     * @brief Method to get left mirror camera Icons based on Vehicle Model
     */
    public String getLeftMirrorCameraIcons(int vehicleModel, boolean isIconActive) {
        String icon = "";
        switch (vehicleModel) {
            case VsmServiceInterfaceConstants.VehicleModel.DT:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DT;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DT;
                }
                break;
            case VsmServiceInterfaceConstants.VehicleModel.DS:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DS;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_DS;
                }
                break;
            case VsmServiceInterfaceConstants.VehicleModel.HDCC:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_HDCC;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_HDCC;
                }
                break;
            default:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_HDCC;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_LEFT_MIRROR_VIEW_DISABLED_HDCC;
                }
                break;
        }
        return icon;

    }

    /**
     * @param isIconActive active/disabled state of icon
     * @param vehicleModel vehicle model
     * @return String Object contains the resource for the icon
     * @brief Method to get left mirror camera Icons based on Vehicle Model
     */
    public String getRightMirrorCameraIcons(int vehicleModel, boolean isIconActive) {
        String icon = "";
        switch (vehicleModel) {
            case VsmServiceInterfaceConstants.VehicleModel.DT:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DT;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_DT;
                }
                break;
            case VsmServiceInterfaceConstants.VehicleModel.DS:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DS;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_DS;
                }
                break;
            case VsmServiceInterfaceConstants.VehicleModel.HDCC:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_HDCC;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_HDCC;
                }
                break;
            case VsmServiceInterfaceConstants.VehicleLineConfiguration.RENEGADE:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_RENEGADE_ACTIVE;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_REAR_VIEW_CAMERA_RENEGADE_DISABLED;
                }
                break;
            default:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_HDCC;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_RIGHT_MIRROR_VIEW_DISABLED_HDCC;
                }
                break;
        }
        return icon;

    }


    /**
     * @param isIconActive active/disabled state of icon
     * @return String Object contains the resource for the icon
     * @brief Method to return Forward Facing Camera Icons based on Vehicle Model
     */
    public String getForwardFacingViewCamerIcons(boolean isIconActive) {
        String icon = "";
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "Vehicle line configuration ffc icons:" + mVehicleLineConfigValue);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_FFC_VEHICLE_LINE_CONFIG_VALUE, mVehicleLineConfigValue);
        switch (mVehicleLineConfigValue) {
            case VsmServiceInterfaceConstants.VehicleLineConfiguration.WL:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_FORWARD_FACING_CAMERA_WL_ACTIVE;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_FORWARD_FACING_CAMERA_WL_DISABLED;
                }
                break;
            default:
                if (isIconActive) {
                    icon = UiResourceConstant.IC_CONTROL_FORWARD_FACING_CAMERA;
                } else {
                    icon = UiResourceConstant.IC_CONTROL_FORWARD_FACING_CAMERA_DISABLED;
                }
                break;
        }
        return icon;

    }

    /**
     * @return string
     * @Brief : This method is used to get the resources of power side step
     */
    private String[] getPowerSideStepResources() {
        int powerSideStepStatus = VehicleControlsInterfaceManager.getInstance().getStatus(
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
        int powerSideStepWorkingCondition = VehicleControlsInterfaceManager.getInstance().getStatus(
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION);
        String icon = null;
        String titleName = null;
        if (powerSideStepWorkingCondition == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            if (powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                    || powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP_SELECTED;
                titleName = UiResourceConstant.CONTROL_SHORTCUT_DEPLOY_STEP;
            } else {
                icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP_SELECTED;
                titleName = UiResourceConstant.CONTROL_SHORTCUT_RETRACT_STEP;
            }
        } else {
            if (powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                    || powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP_DISABLED;
                titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
            } else {
                icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP_DISABLED;
                titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
            }
        }

        return new String[]{icon, titleName};
    }


    /**
     * @return string
     * @Brief : This method is used to get the resources of power side step
     */
    public String[] getPowerSideStepResourcesForTempDisplay() {
        int powerSideStepStatus = VehicleHmiConstants.INVALID_INT_VALUE;
        int powerSideStepWorkingCondition = VehicleControlsInterfaceManager.getInstance().getStatus(
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_WORKING_CONDITION);
        String icon = null;
        String titleName = null;
        powerSideStepStatus = VehicleControlsInterfaceManager.getInstance().getStatus(
                VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP);
        if (powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                || powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
            powerSideStepStatus = VehicleHmiConstants.PowerSideStep.DEPLOY;
        } else {
            powerSideStepStatus = VehicleHmiConstants.PowerSideStep.RETRACT;
        }
        if (powerSideStepWorkingCondition == VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            if (powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                    || powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP_SELECTED;
                titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
            } else {
                icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP_SELECTED;
                titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
            }

        } else {
            if (powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTING
                    || powerSideStepStatus == VsmServiceInterfaceConstants.PowerSideStepStatus.L_SS_RETRACTED) {
                icon = UiResourceConstant.IC_CONTROL_DEPLOY_STEP_DISABLED;
                titleName = UiResourceConstant.CONTROL_DEPLOY_STEP;
            } else {
                icon = UiResourceConstant.IC_CONTROL_RETRACT_STEP_DISABLED;
                titleName = UiResourceConstant.CONTROL_RETRACT_STEP;
            }
        }

        return new String[]{icon, titleName};
    }


    /**
     * @param shortcutStringData : Shortcut String data.
     * @return String : source name.
     * @brief Method to get source name for shortcut.
     */
    public static ShortcutControlListItem getFormattedShortcutListItem(String shortcutStringData) {
        ShortcutControlListItem shortcutControlListItem = null;
        if (null != shortcutStringData && shortcutStringData.split(VehicleHmiConstants.COMMA_DELIMITER).length > 1) {
            TraceLog.log(Log.INFO, "Util:", "getFormattedShortcutListItem() : String data array size"
                    + shortcutStringData.split(VehicleHmiConstants.COMMA_DELIMITER).length);
            List<String> shortcutDataList = Arrays
                    .asList(shortcutStringData.split(VehicleHmiConstants.COMMA_DELIMITER));
            String id = shortcutDataList.get(VehicleHmiConstants.ShortcutListItemIndex.CONTROL_ID);
            String type = shortcutDataList.get(VehicleHmiConstants.ShortcutListItemIndex.CONTROL_TYPE);
            String drawableKey = shortcutDataList.get(VehicleHmiConstants.ShortcutListItemIndex.CONTROL_DRAWABLE_KEY);
            String titleKey = shortcutDataList.get(VehicleHmiConstants.ShortcutListItemIndex.CONTROL_TITLE_KEY);
            String enabledStatus = shortcutDataList.get(VehicleHmiConstants
                    .ShortcutListItemIndex.CONTROL_ENABLED_STATUS);
            String shortcutId = shortcutDataList.get(VehicleHmiConstants.ShortcutListItemIndex.CONTROL_SHORTCUT_ID);
            try {
                if (!TextUtils.isEmpty(id)) {
                    shortcutControlListItem = new ShortcutControlListItem(Integer.parseInt(id), Integer.parseInt(type),
                            drawableKey, titleKey,
                            !TextUtils.isEmpty(enabledStatus)
                                    && Boolean.getBoolean(enabledStatus),
                            Integer.parseInt(shortcutId));
                    TraceLog.log(Log.WARN, "Util", "getFormattedShortcutListItem"
                        + shortcutControlListItem.toString());
                }
            } catch (NumberFormatException e) {
                TraceLog.exceptionLog("Util getFormattedShortcutListItem NumberFormatException ", e);
            }
        }
        return shortcutControlListItem;
    }


    /**
     * @param shortcutStringData : Shortcut String data.
     * @return String : source name.
     * @brief Method to get source name for shortcut.
     */
    public static ShortcutControlListItem getFormattedShortcutListItem(String shortcutStringData, int controlId) {
        ShortcutControlListItem shortcutControlListItem = null;
        if (null != shortcutStringData && shortcutStringData.split(VehicleHmiConstants.COMMA_DELIMITER).length > 1) {
            TraceLog.log(Log.INFO, "Util:",
                    "getFormattedShortcutListItem() : String data array size"
                            + shortcutStringData.split(VehicleHmiConstants.COMMA_DELIMITER).length);
            List<String> shortcutDataList = Arrays
                    .asList(shortcutStringData
                            .split(VehicleHmiConstants.COMMA_DELIMITER));
            String id = shortcutDataList.get(VehicleHmiConstants
                    .ShortcutListItemIndex.CONTROL_ID);
            String type = shortcutDataList.get(VehicleHmiConstants
                    .ShortcutListItemIndex.CONTROL_TYPE);
            String drawableKey = shortcutDataList.get(VehicleHmiConstants
                    .ShortcutListItemIndex.CONTROL_DRAWABLE_KEY);
            String titleKey = shortcutDataList.get(VehicleHmiConstants
                    .ShortcutListItemIndex.CONTROL_TITLE_KEY);
            String enabledStatus = shortcutDataList.get(VehicleHmiConstants
                    .ShortcutListItemIndex.CONTROL_ENABLED_STATUS);
            String shortcutId = shortcutDataList.get(VehicleHmiConstants
                    .ShortcutListItemIndex.CONTROL_SHORTCUT_ID);
            try {
                if (!TextUtils.isEmpty(id)) {
                    if (controlId == Integer.parseInt(id)) {
                        shortcutControlListItem = new ShortcutControlListItem(Integer.parseInt(id),
                                Integer.parseInt(type),
                                drawableKey, titleKey, !TextUtils.isEmpty(enabledStatus)
                                && Boolean.getBoolean(enabledStatus),
                                Integer.parseInt(shortcutId));
                    }
                }
            } catch (NumberFormatException e) {
                TraceLog.exceptionLog("Util getFormattedShortcutListItem NumberFormatException ", e);
            }
        }
        return shortcutControlListItem;
    }

    /**
     * @return String : Description message
     * @brief Method to get Setting info description message
     */
    public String getSettingDescriptionMessage(Context context, int settingId) {
        String message = DEFAULT_STRING_VALUE;
        int vehicleModel = mVsmServiceInterfaceManager
                .getStatus(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.UNITS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_UNITS);
                break;
            case VsmServiceInterfaceConstants.Kind.DISPLAY_MODE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_DISPLAY_MODE);
                break;
            case SysInterfaceConstant.Kind.THEME_MODE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_THEME_MODE);
                break;
            case VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SET_THEME);
                break;
            case VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_UNITS);
                break;
            case VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP:
                message = Util.getStringResource(context, UiResourceConstant.INFO_TOUCHSCREEN_BEEP);
                break;
            case VsmServiceInterfaceConstants.Kind.SHOW_MAIN_CATEGORY_BAR_LABELS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SHOW_MAIN_CATEGORY_BAR_LABELS_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FUEL_SAVER_DISPLAY_IN_CLUSTER_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER:
                message = Util.getStringResource(context,
                        UiResourceConstant.INFO_PHONE_POPUPS_DISPLAYED_IN_CLUSTER_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP:
                message = Util.getStringResource(context, UiResourceConstant.INFO_READY_TO_DRIVE_POPUP);
                break;
            case VsmServiceInterfaceConstants.Kind.MASSAGE_POP_UP_DISPLAYED_WITH_BUTTON_PRESS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_MASSAGE_POPUP_DISPLAY);
                break;
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FORWARD_COLLISION_WARNING);
                break;
            case VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FORWARD_COLLISION_SENSITIVITY);
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FORWARD_COLLISION_SENSITIVITY);
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FORWARD_COLLISION_WARNING);
                break;
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_PEDESTRIAN_EMERGENCY_BRAKING);
                break;
            case VsmServiceInterfaceConstants.Kind.SEAT_BELT_PULL:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SEAT_BELT_PULL_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION:
                message = Util.getStringResource(context, UiResourceConstant.INFO_STEERING_WHEEL_VIBRATION_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.SHOW_TIME_AND_DATE_DURING_SCREEN_OFF:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SHOW_TIME_AND_DATE_DURING_SCREEN_OFF);
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER:
                message = Util.getStringResource(context, UiResourceConstant.INFO_USE_THIS_TRAILER);
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_TIRE_PRESSURE);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                message = Util.getStringResource(context, UiResourceConstant.INFO_LANESENSE_WARNING);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                message = Util.getStringResource(context, UiResourceConstant.INFO_LANESENSE_STRENGTH);
                break;
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_PARKSENSE_BRAKING);
                break;
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_PARKSENSE);
                break;
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FRONT_PARKSENSE_VOLUME);
                break;
            case VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME:
                message = Util.getStringResource(context, UiResourceConstant.INFO_REAR_PARKSENSE_VOLUME);
                break;
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_ACTIVE_PARKSENSE_MODE);
                break;
            case VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME:
                message = Util.getStringResource(context, UiResourceConstant.INFO_ACTIVE_PARKSENSE_PROXIMITY_CHIMES);
                break;
            case VsmServiceInterfaceConstants.Kind.SDW_SETTING:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SIDE_DISTANCE_WARNING);
                break;
            case VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_DROWSY_DRIVER_ALERT_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_BLIND_SPOT_ALERT);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_ELECTRIC_POWER_STEERING_DEFAULT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_ELECTRIC_POWER_STEERING_DEFAULT);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_PADDLE_SHIFTERS);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP:
                message = Util.getStringResource(context, UiResourceConstant.INFO_POWER_SIDE_STEP);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST:
                message = Util.getStringResource(context, UiResourceConstant.INFO_HILL_START_ASSIST);
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_TIRE_FILL_ASSIST);
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TIRE_FILL_ASSIST:
                message = Util.getStringResource(context, UiResourceConstant.INFO_TIRE_FILL_ASSIST);
                break;
            case VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SYNC_TIME_WITH_GPS_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.SHOW_TIME_IN_STATUS_BAR:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SHOW_TIME_IN_STATUS_BAR_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.SET_DATE:
                int format = mSystemSettingInterfaceManager.getStatus(VsmServiceInterfaceConstants
                        .Kind.DATE_FORMAT);
                if (format == SysInterfaceConstant.DateFormat.MM_DD_YY) {
                    message = Util.getStringResource(context, UiResourceConstant.INFO_SET_DATE_MM_DD_YY);
                } else if (format == SysInterfaceConstant.DateFormat.YY_MM_DD) {
                    message = Util.getStringResource(context, UiResourceConstant.INFO_SET_DATE_YY_MM_DD);
                } else {
                    message = Util.getStringResource(context, UiResourceConstant.INFO_SET_DATE_DD_MM_YY);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL:
                message = Util.getStringResource(context, UiResourceConstant.INFO_DO_NOT_DISTURB_ALL_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.PHONE_POPUPS_DISPLAYED_IN_CLUSTER:
                message = Util.getStringResource(context,
                        UiResourceConstant.INFO_PHONE_POPUPS_DISPLAYED_IN_CLUSTER_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.SVC_DELAY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SURROUND_VIEW_CAMERA_DELAY);
                break;
            case VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SURROUND_VIEW_CAMERA_GUIDELINES);
                break;
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_DELAY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_PARKVIEW_BACKUP_CAMERA_DELAY);
                break;
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_CAMERA_ACTIVE_GUIDELINES:
                message = Util.getStringResource(context,
                        UiResourceConstant.INFO_PARKVIEW_BACKUP_CAMERA_ACTIVE_GUIDELINES);
                break;
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_DYNAMIC_GUIDELINES:
                message = Util.getStringResource(context,
                        UiResourceConstant.INFO_PARKVIEW_BACKUP_CAMERA_ACTIVE_GUIDELINES);
                break;
            case VsmServiceInterfaceConstants.Kind.PARK_VIEW_BACKUP_CAMERA_STATIC_GUIDELINES:
                message = Util.getStringResource(context,
                        UiResourceConstant.INFO_PARKVIEW_BACKUP_CAMERA_FIXED_GUIDELINES);
                break;
            case VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_DYNAMIC_CENTERLINE:
                message = Util.getStringResource(context,
                        UiResourceConstant.INFO_CARGO_CAMERA_DYNAMIC_CENTERLINE);
                break;
            case VsmServiceInterfaceConstants.Kind.CAMERA_CHMSL_GUIDEANCELINE:
                message = Util.getStringResource(context,
                        UiResourceConstant.INFO_PARKVIEW_BACKUP_CAMERA_ACTIVE_GUIDELINES);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA:
                message = Util.getStringResource(context, UiResourceConstant.INFO_CARGO_CAMERA_DYNAMIC_CENTERLINE);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA:
                message = Util.getStringResource(context, UiResourceConstant.INFO_CARGO_CAMERA_DYNAMIC_CENTERLINE);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AUX_CAMERAS);
                break;
            case VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AUX_CAMERAS);
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_TILT_SIDE_MIRRORS_IN_REVERSE);
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AUTO_FOLDING_SIDE_MIRRORS);
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
                message = Util.getStringResource(context, UiResourceConstant.INFO_RAIN_SENSING_AUTO_WIPERS);
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_HEADLIGHTS_WITH_WIPERS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_RAIN_SENSING_AUTO_WIPERS);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING:
                message = Util.getStringResource(context, UiResourceConstant.INFO_INTERIOR_AMBIENT_LIGHTING);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_HEAD_LIGHT_OFF_DELAY);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
                message = Util.getStringResource(context, UiResourceConstant.INFO_HEAD_LIGHT_ILLUMINATION_ON_APPROACH);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_HEAD_LIGHT_WITH_WIPERS);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
                message = Util.getStringResource(context, UiResourceConstant.INFO_GREETING_LIGHTS);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AUTO_DIM_HIGH_BEAMS);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_DAYTIME_RUNNING_LIGHTS);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_STEERING_DIRECTED_LIGHTS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_STEERING_DIRECTED_LIGHTS);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP:
                message = Util.getStringResource(context, UiResourceConstant.INFO_HEADLIGHT_DIP);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FLASH_LIGHTS_WITH_LOCK);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FLASH_LIGHTS_WITH_SLIDING_DOOR);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_REAR_GUIDANCE_LIGHTS_CARGO_LIGHTS);
                break;
            case VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AUTO_PARK_BRAKE);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AUTO_DOOR_LOCKS);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AUTO_UNLOCK_ON_EXIT);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FLASH_LIGHTS_WITH_LOCK);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SOUND_HORN_WITH_LOCK);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
                if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.RENEGADE
                        || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV) {
                    message = Util.getStringResource(context, UiResourceConstant.INFO_SOUND_HORN_WITH_LOCK);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SOUND_HORN_WITH_REMOTE_START);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_FIRST_PRESS_OF_KEY_FOB_UNLOCKS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FIRST_PRESS_OF_KEY_FOB_UNLOCKS);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FIRST_PRESS_OF_KEY_FOB_UNLOCKS);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_UNLOCK:
                message = Util.getStringResource(context, UiResourceConstant.INFO_PASSIVE_ENTRY_LOCK);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_PASSIVE_ENTRY);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_PERSONAL_SETTINGS_LINKED_TO_KEY_FOB:
            case VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AMBIENT_COLOR_PERSONALIZATION);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_POWER_LIFTGATE_ALERT);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SLIDING_DOOR_ALERT);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR:
                message = Util.getStringResource(context,
                        UiResourceConstant.INFO_DOORS_FLASH_LIGHTS_WITH_SLIDING_DOOR_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_HANDS_FREE_POWER_LIFT_GATE);
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:
                message = Util.getStringResource(context, UiResourceConstant.INFO_HANDS_FREE_POWER_SLIDING_DOOR);
                break;
            case VsmServiceInterfaceConstants.Kind.SEATS_COMFORT_EASY_EXIT_SEATS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_EASY_EXIT_SEATS);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_EASY_EXIT_SEAT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_EASY_EXIT_SEATS);
                break;
            case VsmServiceInterfaceConstants.Kind.EASY_EXIT_D:
                message = Util.getStringResource(context, UiResourceConstant.INFO_EASY_EXIT_SEATS);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_KEY_OFF_POWER_DELAY);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_DOORS_ON_KEY_OFF_POWER_DELAY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_DOORS_ON_KEY_OFF_POWER_DELAY);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_DOORS_OFF_KEY_OFF_POWER_DELAY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_DOORS_OFF_KEY_OFF_POWER_DELAY);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_HEAD_LIGHT_OFF_DELAY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_HEAD_LIGHT_OFF_DELAY);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_AUTO_ENTRY_EXIT_SUSPENSION:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AUTO_ENTRY_EXIT_SUSPENSION);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY:
                message = Util.getStringResource(context, UiResourceConstant.INFO_RADIO_OFF_DELAY);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR:
                message = Util.getStringResource(context, UiResourceConstant.INFO_RADIO_OFF_WITH_DOOR_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB:
                message = Util.getStringResource(context, UiResourceConstant.INFO_WINDOWS_WITH_KEY_FOB);
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_COMFORT_AUTO_ON_DRIVER);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:
                message = Util.getStringResource(context, UiResourceConstant.INFO_SOUND_HORN_WITH_LOWER);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:
                message = Util.getStringResource(context, UiResourceConstant.INFO_FLASH_LIGHTS_WITH_LOWER);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AUTO_ENTRY_EXIT_SUSPENSION);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:
                message = Util.getStringResource(context, UiResourceConstant.INFO_DISPLAY_SUSPENSION_MESSAGES);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AERO_MODE);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE:
                if (mVsmServiceInterfaceManager.isDT25()) {
                    message = Util.getStringResource(context, UiResourceConstant.INFO_SERVICE_MODE);
                } else {
                    message = Util.getStringResource(context, UiResourceConstant.INFO_TIRE_JACK_MODE);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE:
                message = Util.getStringResource(context, UiResourceConstant.INFO_TRANSPORT_MODE);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_WHEEL_ALIGNEMENT_MODE);
                break;
            case VsmServiceInterfaceConstants.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ:
                message = Util.getStringResource(context, UiResourceConstant.INFO_TRAFFIC_ANNOUNCEMENT);
                break;
            case VsmServiceInterfaceConstants.Kind.RADIO_DAB_ANNOUNCEMENT_CATEGORIES:
                message = Util.getStringResource(context, UiResourceConstant.INFO_DAB_ANNOUNCEMENTS_CATEGORIES);
                break;
            case VsmServiceInterfaceConstants.Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ:
                message = Util.getStringResource(context, UiResourceConstant.INFO_RADIO_ALTERNATIVE_FREQUENCY);
                break;
            case VsmServiceInterfaceConstants.Kind.RADIO_REGIONAL_REQ:
                message = Util.getStringResource(context, UiResourceConstant.INFO_RADIO_REGIONAL);
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS:
                message = Util.getStringResource(context, UiResourceConstant.INFO_GREETING_LIGHT);
                break;
            case VsmServiceInterfaceConstants.Kind.RADIO_EMERGENCY_ALARM_REQ:
                message = Util.getStringResource(context, UiResourceConstant.INFO_RADIO_EMERGENCY_ALARM);
                break;
            case VsmServiceInterfaceConstants.Kind.RADIO_DAB_SLIDESHOW_REQ:
                message = Util.getStringResource(context, UiResourceConstant.INFO_DAB_SLIDESHOW);
                break;
            //Change the text info
            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
                message = Util.getStringResource(context, UiResourceConstant.INFO_AUTO_ON_DRIVER);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_TYPE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_TYPE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_TYPE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_TYPE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_TYPE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_TYPE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_POWER_SOURCE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_POWER_SOURCE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_POWER_SOURCE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_POWER_SOURCE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_POWER_SOURCE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_POWER_SOURCE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_RECALL_LAST_STATE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_RECALL_LAST_STATE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_RECALL_LAST_STATE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_RECALL_LAST_STATE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_RECALL_LAST_STATE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE:
                message = Util.getStringResource(context, UiResourceConstant.AUX_RECALL_LAST_STATE_INFO);
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT:
                message = Util.getStringResource(context, UiResourceConstant.DEFAULT_RIDE_HEIGHT_INFO);
                break;
            default:
                break;
        }
        return message;
    }


    /**
     * @param context : Current context.
     * @return boolean : true or false.
     * @brief Method to check the current screen size.
     */
    public static boolean isTenPointOneP(Context context) {
        return ScreenResolution.getInstance(context.getApplicationContext()).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P;
    }

    /**
     * @param context : context.
     * @param value   : radio off delay value.
     * @return String : radio off delay label.
     * @brief Method to get radio button label for radio off delay.
     */
    public String getRadioOffDelayText(Context context, int value) {
        entryLog();
        String radioOffDelayLabel;
        if (value < VehicleHmiConstants.SIXTY_SECONDS) {
            radioOffDelayLabel = value + UiResourceConstant.EMPTY_SPACE
                    + getStringResource(context, UiResourceConstant.SETTINGS_KEY_OFF_OPTIONS_TIME_UNIT_SEC);
        } else {
            if (value % VehicleHmiConstants.SIXTY_SECONDS == 0) {
                radioOffDelayLabel
                        = value / VehicleHmiConstants.SIXTY_SECONDS
                        + UiResourceConstant.EMPTY_SPACE
                        + getStringResource(context, UiResourceConstant.SETTINGS_KEY_OFF_OPTIONS_TIME_UNIT_MIN);
            } else {
                radioOffDelayLabel
                        = Math.round((value / (double) VehicleHmiConstants.SIXTY_SECONDS) * 100) / 100.0
                        + UiResourceConstant.EMPTY_SPACE
                        + getStringResource(context, UiResourceConstant.SETTINGS_KEY_OFF_OPTIONS_TIME_UNIT_MIN);
            }
        }
        exitLog();
        return radioOffDelayLabel;
    }

    /**
     * @brief Method to check if the Architecture is Pnet.
     */
    public boolean isPnetArchitecture() {
        TraceLog.entryLog();
        TraceLog.exitLog();

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "HMI PnetArchitecture status from SSS"
                + mSystemSettingInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.PROXI_VEHICLE_CAN_ARCHITECTURE));

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "HMI PnetArchitecture status from VSM"
                + mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.PROXI_VEHICLE_CAN_ARCHITECTURE));

        return ((mSystemSettingInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.PROXI_VEHICLE_CAN_ARCHITECTURE)
                == VsmServiceInterfaceConstants.CanArchitecture.P_NET) ? true : false);

    }


    /**
     * @brief Method to check if the Architecture is Pnet.
     */
    public boolean isPnetArchitectureFromControl() {
        TraceLog.entryLog();
        TraceLog.exitLog();

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "HMI PnetArchitecture status from VehicleControl: "
                + VehicleControlsInterfaceManager.getInstance().getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE));

        return ((VehicleControlsInterfaceManager.getInstance().getStatus(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE)
                == VsmServiceInterfaceConstants.CanArchitecture.P_NET) ? true : false);

    }

    /**
     * @return return corrsponding country code integer value.
     * @brief Method to get the country code.
     */
    public int getCountryCode() {
        int countryCode = mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.COUNTRY_CODE_PNET_VEHICLE);
        return countryCode;
    }

    /**
     * @return return integer value.
     * @brief Method to get the Trailer Value.
     */
    public int getTrailerValue(int position) {
        entryLog();
        int trailerValue = VehicleHmiConstants.INVALID_INT_VALUE;
        switch (position) {
            case VehicleHmiConstants.ZERO_INDEX:
                trailerValue = mVsmServiceInterfaceManager.getStatus(
                        VsmServiceInterfaceConstants.Kind.TRAILER_ONE);
                break;
            case VehicleHmiConstants.FIRST_INDEX:
                trailerValue = mVsmServiceInterfaceManager.getStatus(
                        VsmServiceInterfaceConstants.Kind.TRAILER_TWO);
                break;
            case VehicleHmiConstants.SECOND_INDEX:
                trailerValue = mVsmServiceInterfaceManager.getStatus(
                        VsmServiceInterfaceConstants.Kind.TRAILER_THREE);
                break;
            case VehicleHmiConstants.THIRD_INDEX:
                trailerValue = mVsmServiceInterfaceManager.getStatus(
                        VsmServiceInterfaceConstants.Kind.TRAILER_FOUR);
                break;
            default:
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UTIL_TRAILER_VALUE, trailerValue);
                break;

        }
        TraceLog.log(Log.INFO, "Util:", "getTrailerValue() :: trailer value:" + trailerValue);
        exitLog();
        return trailerValue;
    }

    /**
     * Get current trailer string
     *
     * @param context              - application context
     * @param currentSelectedValue settings position
     * @return
     */
    public String getCurrentTrailerString(Context context, int currentSelectedValue, int trailerNameValue) {
        TraceLog.entryLog();
        String currentTrailer = "";
        currentTrailer = getTrailerName(context, trailerNameValue, currentSelectedValue);
        TraceLog.exitLog();
        return currentTrailer;
    }


    /**
     * Get current trailer string
     *
     * @param context              - application context
     * @param currentSelectedValue settings position
     * @return
     */
    public String getCurrentTrailerStringFromTrailerValue(Context context, int currentSelectedValue) {
        TraceLog.entryLog();
        String currentTrailer = "";
        int trailerNameValue = getTrailerValue(currentSelectedValue);
        if (trailerNameValue > VehicleHmiConstants.ZERO_INDEX) {
            currentTrailer = getTrailerName(context, trailerNameValue, currentSelectedValue);
        } else {
            currentTrailer = getCurrentTrailer(context, currentSelectedValue);
        }
        TraceLog.exitLog();
        return currentTrailer;
    }

    /**
     * @param context      application context
     * @param trailerValue integer value that denotes the trailer value
     * @return string
     * @brief : This method is used to get current trailer name.
     */
    public String getTrailerName(Context context, int trailerValue, int currentPosition) {
        entryLog();
        String currentTrailer = "";
        switch (trailerValue) {
            case VehicleHmiConstants.FIRST_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_BOAT);
                break;
            case VehicleHmiConstants.SECOND_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_CAR);
                break;
            case VehicleHmiConstants.THIRD_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_CARGO);
                break;
            case VehicleHmiConstants.FOUR_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_DUMP);
                break;
            case VehicleHmiConstants.FIVE_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_EQUIP);
                break;
            case VehicleHmiConstants.SIX_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_FLATBED);
                break;
            case VehicleHmiConstants.SEVEN_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_GOOSENECK);
                break;
            case VehicleHmiConstants.EIGHT_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_HORSE);
                break;
            case VehicleHmiConstants.NINE_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_LIVESTOCK);
                break;
            case VehicleHmiConstants.TEN_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_MOTORCYCLE);
                break;
            case VehicleHmiConstants.ELEVEN_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_SNOWMOBILE);
                break;
            case VehicleHmiConstants.TWELVEINDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_TRAVEL);
                break;
            case VehicleHmiConstants.THIRTEEN_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_UTILITY);
                break;
            case VehicleHmiConstants.FOURTEEN_INDEX:
                currentTrailer = getStringResource(context, UiResourceConstant.TRAILER_SETTING_TRAILER_NAME_5TH_WHEEL);
                break;
            default:
                break;
        }
        if (null != currentTrailer && !currentTrailer.isEmpty()) {
            for (int i = 0; i <= 3; i++) {
                if (i != currentPosition && getTrailerValue(i) == trailerValue) {
                    currentTrailer = currentTrailer + (currentPosition + VehicleHmiConstants.FIRST_INDEX);
                    break;
                }
            }
        }
        exitLog();
        return currentTrailer;
    }


    /**
     * Get current trailer text
     *
     * @param context         - application context
     * @param currentPosition settings position
     * @return
     */
    public static String getCurrentTrailer(Context context, int currentPosition) {
        entryLog();
        String currentTrailer = "";
        switch (currentPosition) {
            case VehicleHmiConstants.ZERO_INDEX:
                currentTrailer = getStringResource(context,
                        UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1);
                break;
            case VehicleHmiConstants.FIRST_INDEX:
                currentTrailer = getStringResource(context,
                        UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2);
                break;
            case VehicleHmiConstants.SECOND_INDEX:
                currentTrailer = getStringResource(context,
                        UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3);
                break;
            case VehicleHmiConstants.THIRD_INDEX:
                currentTrailer = getStringResource(context,
                        UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4);
                break;
            default:
                currentTrailer = VehicleHmiConstants.DEFAULT_STRING_VALUE;
                break;
        }
        exitLog();
        return currentTrailer;
    }

    /**
     * @param context       : context of the class
     * @param resourceValue checkbox state
     * @return int: Name of the constant.
     * @brief Method to get the color from resource.
     */
    public int getColor(Context context, int resourceValue) {
        TraceLog.entryLog();
        int stringResource;
        try {
            stringResource = context.getResources().getColor(resourceValue, context.getTheme());
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(VehicleHmiConstants.BLANK_STRING_VALUE, noSuchFieldError);
            stringResource = Color.TRANSPARENT;
        }
        TraceLog.exitLog();
        return stringResource;
    }

    /**
     * @param fragmentManager :fragment manager
     * @brief This method is used to close the open dialogs.
     */
    public static void dismissDialog(FragmentManager fragmentManager) {
        entryLog();
        List<Fragment> fragments = fragmentManager.getFragments();
        if (fragments == null) {
            return;
        }
        for (Fragment fragment : fragments) {
            if (fragment instanceof DialogFragment) {
                DialogFragment dialogFragment = (DialogFragment) fragment;
                dialogFragment.dismissAllowingStateLoss();
            }
            FragmentManager childFragmentManager = fragment.getChildFragmentManager();
            if (childFragmentManager != null) {
                dismissDialog(childFragmentManager);
            }
        }
        exitLog();
    }

    /**
     * @param context   : context
     * @param prefKey   : prefkey
     * @param prefValue : prefvalue
     * @brief : This method is used to save Trailer Name value.
     */
    public static void saveTrailerName(Context context, String prefKey, String prefValue) {
        SharedPreferences pref = context.getSharedPreferences(
                VehicleHmiConstants.PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putString(prefKey, prefValue);
        editor.commit();
    }

    /**
     * @param context   : context
     * @param prefKey   : prefkey
     * @param prefValue : prefvalue
     * @brief : This method is used to save Trailer Number value.
     */
    public static void saveTrailerNumber(Context context, String prefKey, int prefValue) {
        SharedPreferences pref = context.getSharedPreferences(
                VehicleHmiConstants.PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(prefKey, prefValue);
        editor.commit();
    }

    /**
     * @param context   ; context
     * @param prefKey   : prefkey
     * @param prefValue : prefvalue
     * @brief : This method is used to save EC mirror widget Value.
     */
    public static void saveEcMirrorWidgetId(Context context, String prefKey, int prefValue) {
        SharedPreferences pref = context.getSharedPreferences(
                VehicleHmiConstants.PREFS_FILE, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt(prefKey, prefValue);
        editor.commit();
    }

    /**
     * @param context : context
     * @param key     : key
     * @return trailer name
     * @brief This method is used to get the trailer name from shared preference.
     */
    public static String getStoredTrailerName(Context context, String key) {
        String keyValue = "";
        SharedPreferences pref = context.getSharedPreferences(
                VehicleHmiConstants.PREFS_FILE, Context.MODE_PRIVATE);
        keyValue = pref.getString(key, "");
        TraceLog.log(Log.INFO, "Util:", "getStoredTrailerName(): TrailerName:" + keyValue);
        return keyValue;
    }

    /**
     * @param context : context
     * @param key     : key
     * @return stored trailer number
     * @brief This method is used to get the trailer number from shared preference.
     */
    public static int getStoredTrailerNumber(Context context, String key) {
        SharedPreferences pref = context.getSharedPreferences(
                VehicleHmiConstants.PREFS_FILE, Context.MODE_PRIVATE);
        int keyValue = pref.getInt(key, VehicleHmiConstants.INVALID_INT_VALUE);
        TraceLog.log(Log.INFO, "Util:", "getStoredTrailerNumber(): TrailerNumber:" + keyValue);
        return keyValue;
    }

    /**
     * @param context : context
     * @param key     : key
     * @return
     */
    public static int getStoredEcMirrorWidgetId(Context context, String key) {
        SharedPreferences pref = context.getSharedPreferences(
                VehicleHmiConstants.PREFS_FILE, Context.MODE_PRIVATE);
        int keyValue = pref.getInt(key, VehicleHmiConstants.INVALID_INT_VALUE);
        TraceLog.log(Log.INFO, "Util:", "getStoredECMirrorWidget: " + keyValue);
        return keyValue;
    }


    /**
     * @param context     : context
     * @param trailerName : trailer name
     * @return current trailer position
     * @brief This method is used to
     */
    public int getCurrentTrailerPosition(Context context, String trailerName) {
        entryLog();
        int currentTrailerPosition = VehicleHmiConstants.INVALID_INT_VALUE;
        if (trailerName.equalsIgnoreCase(getStringResource(context,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1))) {
            currentTrailerPosition = VehicleHmiConstants.ZERO_INDEX;
        } else if (trailerName.equalsIgnoreCase(getStringResource(context,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2))) {
            currentTrailerPosition = VehicleHmiConstants.FIRST_INDEX;
        } else if (trailerName.equalsIgnoreCase(getStringResource(context,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3))) {
            currentTrailerPosition = VehicleHmiConstants.SECOND_INDEX;
        } else if (trailerName.equalsIgnoreCase(getStringResource(context,
                UiResourceConstant.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4))) {
            currentTrailerPosition = VehicleHmiConstants.THIRD_INDEX;
        } else {
            TraceLog.log(Log.WARN, VehicleHmiConstants.TAG, "getCurrentTrailerPosition() else invoked");
        }
        exitLog();
        return currentTrailerPosition;
    }


    /**
     * @return NewProfileSetupValue
     * @brief method to get the value from appdrawer
     */
    public static boolean cameraAvailableStatus() {
        return sCameraAvailableStat;
    }

    /**
     * @brief method to set the value from appdrawer
     */
    public static void setCameraAvailableStatus(boolean cameraAvailableStat) {
        sCameraAvailableStat = cameraAvailableStat;
    }

    /**
     * @brief Method to check Aux Switch settings kind.
     * @return boolean : Return true if it is Aux Switch Settings kind.
     */
    public static boolean isAuxSwitchSettingsKind(int kind) {
        boolean isAuxSwitchSettingsKind;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE:
            case VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE:
                isAuxSwitchSettingsKind = true;
                break;

            default:
                isAuxSwitchSettingsKind = false;
                break;
        }
        return isAuxSwitchSettingsKind;
    }

    /**
     * @brief Method to get speedConstant.
     * @return boolean : Return true if it is Aux Switch Settings kind.
     */
    public static double getSpeedConstant() {
        double value;
        if (VsmServiceInterfaceManager.getInstance().isDT25()) {
            value = VEHICLE_SPEED_THREE_MPH_TO_KMPH_DT25;
        } else {
            value = VEHICLE_SPEED_THREE_MPH_TO_KMPH;
        }
        return value;
    }
}
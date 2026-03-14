/**
 * @file FeatureProvider.java
 * @brief FeatureProvider class acts as a collection of feature set that require to
 * query with Vehicle config service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.constants;

import com.mitsubishielectric.ahu.appservice.featuresetservice.data.FeatureData;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;

import java.util.ArrayList;

/**
 * @brief FeatureProvider class acts as a collection of feature set that require to
   query with Vehicle config service. For any new set of feature to be queried
   needed to be added here first.
 */
public class FeatureProvider {

    /**
     * Private Constructor.
     */
    private FeatureProvider() {
    }

    /**
     * @brief Constant array collection for feature set
     * @return array : pre-compiled list of feature list to be queried
     */
    public static ArrayList getConfiguredFeatureList() {
        ArrayList<FeatureData> data = new ArrayList<>();

        //TORO Feature set list
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_APPMANAGER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PROJECTION_APPLE_CARPLAY.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AUDIO_SETTINGS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId(),
                Constants.VehicleProxy.REAR_CAMERA, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_FOTA.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PROJECTION_ANDROID_AUTO.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PHONE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PHONE_SETTINGS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_SETTINGS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId(),
                Constants.VehicleProxy.BRAND_CONFIGURATION_2, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AM_RADIO.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_FM_RADIO.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId(),
                Constants.VehicleProxy.USB_PRESENCE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_USB_2.getFeatureId(),
                Constants.VehicleProxy.USB_PRESENCE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AUX_CABLE.getFeatureId(),
                Constants.VehicleProxy.AUX_PRESENCE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_BLUETOOTH.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PHONE_DEVICE_MANAGER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_DRIVER_PROFILES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_STORED_NOTIFICATIONS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_CONTEXTUAL_THEME.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN.getDataTypeId()));

        //STRADA feature set list
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_ASSIST.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId(),
                Constants.VehicleProxy.REAR_CAMERA, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId(),
                Constants.VehicleProxy.REAR_CAMERA, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_CARGO_CAM.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_50, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_CONTROLS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId(),
                Constants.VehicleProxy.HEATED_SEATS, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEATS.getFeatureId(),
                Constants.VehicleProxy.COOLED_SEATS, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ECO.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ECODRIVE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId(),
                Constants.VehicleProxy.FORWARD_FACING_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEADREST_FOLD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_3RD_ROW_HEADREST_FOLD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId(),
                Constants.VehicleProxy.HEATED_STEERING_WHEEL, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_IN_VEHICLE_HELP.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_MIRROR_DIMMER.getFeatureId(),
                Constants.VehicleProxy.EC_MIRROR, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_NAVI_NAV.getFeatureId(),
                Constants.VehicleProxy.NAV_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_OFF_ROAD_PAGES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId(),
                Constants.VehicleProxy.HEATED_SEATS, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId(),
                Constants.VehicleProxy.COOLED_SEATS, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PERFORMANCE_CONTROL.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PERFORMANCE_PAGES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PHEV_PAGES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SELECTABLE_TIRE_FILL_ALERT.getFeatureId(),
                Constants.VehicleProxy.SELECTABLE_TIRE_FILL_ALERT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_UCONNECT_THEATER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_BED_LOWERING_MODE.getFeatureId(),
                Constants.VehicleProxy.BODY_TYPES, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_SUNSHADE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_REGISTRATION.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_NAVI_SEND_DEST_2_CAR.getFeatureId(),
                Constants.VehicleProxy.NAV_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_NAVI_SIRUS_TRAVEL_LINK.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SPORT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVE_MODES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_STORE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId(),
                Constants.VehicleProxy.SURROUND_VIEW_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_NAVI_TRAIL_MAPPING.getFeatureId(),
                Constants.VehicleProxy.NAV_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRAILER_REVERSE_GUIDANCE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRAILER_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_VEHICLE_CAMERAS.getFeatureId(),
                Constants.VehicleProxy.SURROUND_VIEW_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_WIFI_HOTSPOT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_MASSAGE_SEATS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AMBIENT_COLOR_PERSONALIZATION.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_SIRIUSXM.getFeatureId(),
                Constants.VehicleProxy.SDARS_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_DAB.getFeatureId(),
                Constants.VehicleProxy.DAB_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_USB_3.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_SDCARD.getFeatureId(),
                Constants.VehicleProxy.SD_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AUDIO_VIDEO_1.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AUDIO_VIDEO_2.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_HDMI_1.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_HDMI_2.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_DISC.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_BLUETOOTH_2.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_RACE_OPTIONS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVE_EXPERIENCE_RECORDER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_QUICK_RECORD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_APP_STORE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_ALEXA_INVEHICLE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_FM2_RADIO.getFeatureId(),
                Constants.VehicleProxy.FM2_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));

        //G.Cherokke and 500BEV feature set list
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AIRCONDITIONING.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_MAX_AC.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.CLIMATE_TYPE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_AUTO_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.CLIMA_ZONE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_FRONT_DEFROST.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_DEFROST.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_MAX_DEFROST.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_RECIRCULATION.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HVAC_FRONT_POWER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HVAC_REAR_POWER.getFeatureId(),
                Constants.VehicleProxy.CLIMA_ZONE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AIRFLOW_MODE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_MODE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRI_MODE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_FRONT_BLOWER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_BLOWER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASSENGER_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.CLIMA_ZONE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_LEFT_TEMP.getFeatureId(),
                Constants.VehicleProxy.CLIMA_ZONE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_RIGHT_TEMP.getFeatureId(),
                Constants.VehicleProxy.CLIMA_ZONE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId(),
                Constants.VehicleProxy.CLIMA_ZONE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_SYNC.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_LOCK.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTONOMY_LEVEL.getFeatureId(),
                Constants.VehicleProxy.AUTONOMY_LEVEL, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_EPB_MAINTENANCE_MENU.getFeatureId(),
                Constants.VehicleProxy.EPB_MAINTENANCE_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));

        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_CORNERING_LIGHTS.getFeatureId(),
                Constants.VehicleProxy.CORNERING_LIGHT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId(),
                Constants.VehicleProxy.GREETING_LIGHTS_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_LANE_SENSE_WARNING.getFeatureId(),
                Constants.VehicleProxy.HALF_TORQUE_SENSIBILITY, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_LANE_SENSE_STRENGTH.getFeatureId(),
                Constants.VehicleProxy.HALF_HMI_SETTING, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SIDE_DISTANCE_WARNING.getFeatureId(),
                Constants.VehicleProxy.SIDE_DISTANCE_WARNING, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_RAIN_SENSOR.getFeatureId(),
                Constants.VehicleProxy.RAIN_SENSOR, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_CLOSE_MENU.getFeatureId(),
                Constants.VehicleProxy.AUTO_CLOSE_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_FUEL_TYPE.getFeatureId(),
                Constants.VehicleProxy.FUEL_TYPE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId(),
                Constants.VehicleProxy.ODO_UNITS_CHANGE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_EXTERNAL_TEMPERATURE_SENSOR.getFeatureId(),
                Constants.VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU.getFeatureId(),
                Constants.VehicleProxy.TYRE_PRESSURE_UNIT_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId(),
                Constants.VehicleProxy.ODO_UNITS_CHANGE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId(),
                Constants.VehicleProxy.DRL_MENU_ENABLE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEADLIGHT_SENSITIVITY.getFeatureId(),
                Constants.VehicleProxy.TWILIGHT_SENSOR, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_OFF_DELAY.getFeatureId(),
                Constants.VehicleProxy.HEADLAMP_DELAY_FEATURE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_BLIND_SPOT_ALERT.getFeatureId(),
                Constants.VehicleProxy.BLIND_SPOT_MONITORING, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASSIVE_ENTRY_MENU.getFeatureId(),
                Constants.VehicleProxy.PASSIVE_ENTRY_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REMOTE_DOOR_UNLOCK_MENU.getFeatureId(),
                Constants.VehicleProxy.REMOTE_DOOR_UNLOCK_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId(),
                Constants.VehicleProxy.SOUND_HORN_REMOTE_START_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId(),
                Constants.VehicleProxy.HORN_CHIRP_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_UNLOCK_ON_EXIT.getFeatureId(),
                Constants.VehicleProxy.AUTO_DOOR_UNLOCK_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_FLASH_LIGHT_WITH_LOCK_MENU.getFeatureId(),
                Constants.VehicleProxy.FLASH_LIGHT_WITH_LOCK_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_HIGH_BEAM.getFeatureId(),
                Constants.VehicleProxy.AHBM_FEATURE_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_INTERIOR_AMBIENT_LIGHTS.getFeatureId(),
                Constants.VehicleProxy.AMBIENT_LIGHTING_FUNCTION, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId(),
                Constants.VehicleProxy.FORWARD_COLLISION_MITIGATION, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_PARK_BRAKE_MENU.getFeatureId(),
                Constants.VehicleProxy.AUTO_PARK_BRAKE_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_ON_COMFORT_MENU.getFeatureId(),
                Constants.VehicleProxy.AUTO_ON_COMFORT_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId(),
                Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId(),
                Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_DROWSY_ALERT.getFeatureId(),
                Constants.VehicleProxy.DRIVER_DROWSY_ALERT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_VEH_HOLD_MENU.getFeatureId(),
                Constants.VehicleProxy.AUTO_VEH_HOLD_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_INTELLIGENT_SPEED_LMTR_WITH_CONFIRMATION.getFeatureId(),
                Constants.VehicleProxy.INTELLIGENT_SPEED_FUNCTION_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_INTELLIGENT_SPEED_LMTR_W_OUT_CONFIRMATION.getFeatureId(),
                Constants.VehicleProxy.INTELLIGENT_SPEED_FUNCTION_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId(),
                Constants.VehicleProxy.INTELLIGENT_SPEED_FUNCTION_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));


        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_POWER_UNIT.getFeatureId(),
                Constants.VehicleProxy.SRT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TORQUE_UNIT.getFeatureId(),
                Constants.VehicleProxy.SRT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId(),
                Constants.VehicleProxy.FORWARD_COLLISION_MITIGATION, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY.getFeatureId(),
                Constants.VehicleProxy.MEMORY_SYSTEM, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId(),
                Constants.VehicleProxy.HEATED_SEATS, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTOSHOW_OFF_ROAD_FEATURES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_FOLD_MIRRORS.getFeatureId(),
                Constants.VehicleProxy.AUTO_POWER_FOLDING_MIRRORS, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_EASY_EXIT_SEAT.getFeatureId(),
                Constants.VehicleProxy.EASY_ENTRY_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ENGINE_OFF_POWER_DELAY.getFeatureId(),
                Constants.VehicleProxy.COUNTRY_CODE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_WINDOWS_WITH_KEY_FOB.getFeatureId(),
                Constants.VehicleProxy.GLOBAL_WINDOW_DOWN, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HANDSFREE_LIFTGATE.getFeatureId(),
                Constants.VehicleProxy.HFRM_MODULE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HILL_START_ASSIST.getFeatureId(),
                Constants.VehicleProxy.HILL_START_MENU_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS.getFeatureId(),
                Constants.VehicleProxy.HEADLAMP_ON_WITH_WIPER, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId(),
                Constants.VehicleProxy.GREETING_LIGHTS_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_INTERIOR_ACCENT_LIGHTING.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_90, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PADDLE_SHIFTER.getFeatureId(),
                Constants.VehicleProxy.PADDLE_SHIFTER_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_POWER_LIFTGATE_ALERT.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_69, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_STEERING_FEEL.getFeatureId(),
                Constants.VehicleProxy.STEERING_CUSTOMER_SETTINGS, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SUSPENSION_AUTO_ENTRY_EXIT.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_27, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SUSPENSION_TIRE_JACK_MODE.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_27, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SUSPENSION_DISPLAY_MESSAGES.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_27, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SUSPENSION_AUXILLARY_MODES.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_27, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TILT_MIRROR_IN_REVERSE.getFeatureId(),
                Constants.VehicleProxy.TILT_IN_REVERSE_MIRROR, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TIRE_FILL_ALERT.getFeatureId(),
                Constants.VehicleProxy.SELECTABLE_TIRE_FILL_ALERT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_READY_TO_DRIVE_POPUP.getFeatureId(),
                Constants.VehicleProxy.READY_TO_DRIVE_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_INFORMATION.getFeatureId(),
                Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT.getFeatureId(),
                Constants.VehicleProxy.LANE_ASSIST, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT_STRENGTH.getFeatureId(),
                Constants.VehicleProxy.LANE_ASSIST, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_NIGHT_VISION.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_79, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_EV_COMSUMPTION_UNIT.getFeatureId(),
                Constants.VehicleProxy.ODO_UNITS_CHANGE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRIP_COMPUTER.getFeatureId(),
                Constants.VehicleProxy.BRAND_CONFIGURATION_2, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId(),
                Constants.VehicleProxy.HEATED_SEATS, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId(),
                Constants.VehicleProxy.HEATED_SEATS, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId(),
                Constants.VehicleProxy.COOLED_SEATS, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId(),
                Constants.VehicleProxy.COOLED_SEATS, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL_WITH_LEVEL.getFeatureId(),
                Constants.VehicleProxy.HEATED_STEERING_WHEEL, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId(),
                Constants.VehicleProxy.HORN_CHIRP_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PROJECTION_BAIDU_CARLIFE.getFeatureId(),
                Constants.VehicleProxy.PROJECTION_MODE_SELECTION, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId(),
                Constants.VehicleProxy.COUNTRY_CODE, 0, false, DataType.INT
                .getDataTypeId()));

        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_GDPR.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_35, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRAILER_LENGTH_BLIND_SPOT_ALERT.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_63, 0, false, DataType.INT
                .getDataTypeId()));

        data.add(new FeatureData(FeatureSet.FEATURE_ALTERNATE_TRI_MODE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId(),
                Constants.VehicleProxy.COUNTRY_CODE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId(),
                Constants.VehicleProxy.CVPAM_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));

        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId(),
                Constants.VehicleProxy.CVPAM_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId(),
                Constants.VehicleProxy.CVPAM_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId(),
                Constants.VehicleProxy.CVPAM_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId(),
                Constants.VehicleProxy.CVPAM_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_VIRTUAL_WALL.getFeatureId(),
                Constants.VehicleProxy.MARKET_AREA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_RVC_SWING_DOORS_CHECK.getFeatureId(),
                Constants.VehicleProxy.REAR_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION.getFeatureId(),
                Constants.VehicleProxy.COUNTRY_CODE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_LOFC.getFeatureId(),
                Constants.VehicleProxy.EOLRESET, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        //Promaster Features//
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId(),
                Constants.VehicleProxy.SURROUND_VIEW_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_CAM_APP.getFeatureId(),
                Constants.VehicleProxy.SURROUND_VIEW_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE_GUIDELINES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SINGLE_SETTING.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SENSITIVITY.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRAILER_BRAKE_TYPE.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_95, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRAILER_NAME.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_95, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRAILER_SELECTED.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_95, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_WHEEL_ALIGNMENT_MODE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRANSPORT_MODE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ADAPTIVE_FRONT_LIGHTING_SYSTEM.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_POWER_SIDE_STEP.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_97, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FUEL_SAVER_DISPLAY.getFeatureId(),
                Constants.VehicleProxy.ENGINE_TYPE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_AUTOMATIC_AERO_MODE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SOUND_HORN_WITH_REMOTE_LOWER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FLASH_LIGHTS_WITH_REMOTE_LOWER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_EC_MIRROR_AUTO_DIM.getFeatureId(),
                Constants.VehicleProxy.EC_MIRROR, 0, false, DataType.INT.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_REAR_CARGO_GUIDANCE_LIGHTS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_AUTOMATIC_SIDE_STEP.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM.getFeatureId(),
                Constants.VehicleProxy.TRAILER_TPMS, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_INTIAL_YEAR.getFeatureId(),
                Constants.VehicleProxy.MODEL_YEAR, 0, false, DataType.INT
                .getDataTypeId()));
        //CACSS-4949
        data.add(new FeatureData(FeatureSet.FEATURE_COMPASS_ICON.getFeatureId(),
                Constants.VehicleProxy.COMPASS_DISPLAY, 0, false, DataType.BOOLEAN
                .getDataTypeId()));

        data.add(new FeatureData(FeatureSet.FEATURE_HANDS_FREE_SLIDING_DOOR.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SLIDING_DOOR_ALERT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FLASH_LIGHTS_WITH_SLIDING_DOOR.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_3RD_ROW_POWER_SEAT_LOCKOUT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet. FEATURE_VEHICLE_3RD_ROW_HEADREST_DUMP.getFeatureId(),
                Constants.VehicleProxy.HEADREST_DUMP_PRESENT, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_FORWARD_COLLISION_WARNING_SETTING.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_FORWARD_COLLISION_WARNING_SENSITIVITY.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_BLINDSPORT_ALERT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_FUEL_POPUP.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_EARLY_FUEL_WARNING.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_SPEED_LIMITER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_TBM_PRESENCE.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_35, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId(),
                Constants.VehicleProxy. DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ALTERNATE_REARBLOWER.getFeatureId(),
                Constants.VehicleProxy.INDEPENDENT_REAR_FAN, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_FOTA_FUNCTION_ENABLED_CONDITION.getFeatureId(),
                Constants.VehicleProxy.CONNECTED_SERVICES_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_SEAT_REMIND_ALERT.getFeatureId(),
                Constants.VehicleProxy.FOA_PRESENCE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.TRAFFIC_SIGN_ASSIGN_OFFSET.getFeatureId(),
                Constants.VehicleProxy.TRAFFIC_SIGN_RECOGNITION_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.PARK_SENSE_EVENT_BASED_CAMERA_VIEW_SETTINGS.getFeatureId(),
                Constants.VehicleProxy.PARKSENSE_CAMERA_VIEW, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_RPM.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CURRENT_GEAR.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PARKING_BRAKE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ODO_METER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ESTIMATED_RANGE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FUEL_LEVEL_LOW.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PASSENGER_PRESENCE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_DOOR_STATUS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_HOOD_STATUS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_HEADLIGHTS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TIRE_PRESSURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ENVIRONMENT_DATA_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ENVIRONMENT_DATA_PRESSURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ENVIRONMENT_DATA_RAIN.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_HVAC_DATA_TARGET_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_HVAC_DATA_CURRENT_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TOLL_CARD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_IPC_TYPE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PAM_CONFIGURATION.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_24, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_POWER_TAILGATE.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_82, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_AUX_SWITCH_TYPE.getFeatureId(),
                Constants.VehicleProxy.AUX_SWITCH_TYPE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRAILER_LIGHT_CHECK.getFeatureId(),
                Constants.VehicleProxy.TRAILER_LIGHT_CHECK, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SUSPENSION_FLASHLIGHT_WITH_LOWER.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_27, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SUSPENSION_SOUNDHORN_WITH_LOWER.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_27, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_REAR_GUIDANCE_LIGHTS_WITH_CARGO_LIGHTS.getFeatureId(),
                Constants.VehicleProxy.UTILITY_LIGHTING, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_BLINDSPOT_TRAILER_DETECTION.getFeatureId(),
                Constants.VehicleProxy.BLINDSPOT_TRAILER_DETECTION, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_EPB_SERVICE_MODE.getFeatureId(),
                Constants.VehicleProxy.AUTO_PARK_BRAKE_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SUSPENSION_DEFAULT_RIDE_HEIGH.getFeatureId(),
                Constants.VehicleProxy.CAN_NODE_27, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_3RD_ROW_HEADREST_DUMP.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_UNIT_SET.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_REAR_ZONE_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_UNIT_SET.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_REAR_GUIDANCE_LIGHT_STATUS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DYNAMIC_GUIDELINES.getFeatureId(),
                Constants.VehicleProxy.REAR_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_ANALOG_CHMSL_GUIDELINES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_MIRROR_VIEW.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_UNIQUE_CORE_STEERING_WHEEL.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SIGNATURE_LIGHTING.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PROJECTION_FUEL_TYPE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRAILER_HITCH_ASSIST.getFeatureId(),
                Constants.VehicleProxy.TRAILER_HITCH_ASSIST_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        return data;
    }

    /**
     * @brief Constant array collection for feature set
     * @return array : pre-compiled list of feature list to be queried
     */
    public static ArrayList getPNetConfiguredFeatureList() {
        ArrayList<FeatureData> data = new ArrayList<>();

        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId(),
                Constants.PNetVehicleProxy.DGTL_RVC_PRSNT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId(),
                Constants.PNetVehicleProxy.AUXILIARY_TRAILER_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId(),
                Constants.PNetVehicleProxy.REAR_VIEW_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DELAY.getFeatureId(),
                Constants.PNetVehicleProxy.REAR_VIEW_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_GUIDELINES.getFeatureId(),
                Constants.PNetVehicleProxy.REAR_VIEW_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_FORWARD_FACING.getFeatureId(),
                Constants.PNetVehicleProxy.OFF_ROAD_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_FORWARD_FACING_CAMERA_GUIDELINES.getFeatureId(),
                Constants.PNetVehicleProxy.FORWARD_FACING_CAMERA_GRIDLINES, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId(),
                Constants.PNetVehicleProxy.FULL_CENTRAL_VISION_PROCESSING, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_GUIDELINES.getFeatureId(),
                Constants.PNetVehicleProxy.SURROUND_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTING_MENU,
                0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA_DELAY.getFeatureId(),
                Constants.PNetVehicleProxy.SURROUND_VIEW_CAMERA_DELAY_CUSTOMER_SETTING_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_CARGO_CAM.getFeatureId(),
                Constants.PNetVehicleProxy.DIGITAL_CHMSL_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_VIRTUAL_WALL.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_RVC_SWING_DOORS_CHECK.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_VEHICLE_CAMERAS.getFeatureId(),
                Constants.PNetVehicleProxy.PROXI_CAMERA_APP_PRESENT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE.getFeatureId(),
                Constants.PNetVehicleProxy.CHMSL_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_TRG_CAMERA.getFeatureId(),
                Constants.PNetVehicleProxy.TRAILER_REVERSE_GUIDANCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_CAM_APP.getFeatureId(),
                Constants.PNetVehicleProxy.PROXI_CAMERA_APP_PRESENT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_CHMSL_CAMERE_GUIDELINES.getFeatureId(),
                Constants.PNetVehicleProxy.DIGITAL_CHMSL_CAMERA, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_TRAILER_SVC_CAMERA.getFeatureId(),
                Constants.PNetVehicleProxy.TGWM, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        //vehicle features//
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId(),
                Constants.PNetVehicleProxy.ICS_I, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_CONTROLS.getFeatureId(),
                Constants.PNetVehicleProxy.CONTROLS, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId(),
                Constants.PNetVehicleProxy.CSWM, 0, true, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEATS.getFeatureId(),
                Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT, 0, true, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ECO.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEADREST_FOLD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_2ND_ROW_HEADREST_FOLD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_3RD_ROW_HEADREST_FOLD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId(),
                Constants.PNetVehicleProxy.HEATED_STEERING_WHEEL_PRESENT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_MIRROR_DIMMER.getFeatureId(),
                Constants.PNetVehicleProxy.INTERIOR_EC_MIRROR_PRESENT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId(),
                Constants.PNetVehicleProxy.CSWM, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId(),
                Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PERFORMANCE_PAGES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PHEV_PAGES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SELECTABLE_TIRE_FILL_ALERT.getFeatureId(),
                Constants.PNetVehicleProxy.SELECTABLE_TIRE_FILL_ALERT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_BED_LOWERING_MODE.getFeatureId(),
                Constants.PNetVehicleProxy.BLM_PRSNT_BED_LOWERING_MODE_SOFTKEY_PRESENT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_SUNSHADE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SPORT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVE_MODES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_MASSAGE_SEATS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_RACE_OPTIONS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AIRCONDITIONING.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_MAX_AC.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_TEMPERATURE.getFeatureId(),
                Constants.PNetVehicleProxy.HVAC_CONFIGURATION, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_AUTO_TEMPERATURE.getFeatureId(),
                Constants.PNetVehicleProxy.HVAC_CONFIGURATION, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_FRONT_DEFROST.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_DEFROST.getFeatureId(),
                Constants.PNetVehicleProxy.DEFROST_MODE_AND_HEATED_MIRRORS_PRESENT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_MAX_DEFROST.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_RECIRCULATION.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HVAC_FRONT_POWER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HVAC_REAR_POWER.getFeatureId(),
                Constants.PNetVehicleProxy.HVAC_R, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AIRFLOW_MODE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_MODE.getFeatureId(),
                Constants.PNetVehicleProxy.HVAC_R, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRI_MODE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_FRONT_BLOWER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_BLOWER.getFeatureId(),
                Constants.PNetVehicleProxy.HVAC_R, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASSENGER_TEMPERATURE.getFeatureId(),
                Constants.PNetVehicleProxy.HVAC_CONFIGURATION, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_LEFT_TEMP.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_RIGHT_TEMP.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SYNC.getFeatureId(),
                Constants.PNetVehicleProxy.HVAC_CONFIGURATION, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_SYNC.getFeatureId(),
                Constants.PNetVehicleProxy.HVAC_R, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_LOCK.getFeatureId(),
                Constants.PNetVehicleProxy.HVAC_R, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTONOMY_LEVEL.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_CORNERING_LIGHTS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_GREETING_LIGHTS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SIDE_DISTANCE_WARNING.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_INTERIOR_AMBIENT_LIGHTS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_FORWARD_COLLISION_WARNING.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_ON_COMFORT_MENU.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_RECOGNITION.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_ASSIST_WARNING.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_DROWSY_ALERT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_VEH_HOLD_MENU.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_INTELLIGENT_SPEED_LMTR_WITH_CONFIRMATION.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_INTELLIGENT_SPEED_LMTR_W_OUT_CONFIRMATION.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_NEW_SPEED_ZONE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTOSHOW_OFF_ROAD_FEATURES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_FOLD_MIRRORS.getFeatureId(),
                Constants.PNetVehicleProxy.POWER_FOLDING_MIRROR_CUSTOMER_SETTINGS_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_WINDOWS_WITH_KEY_FOB.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HANDSFREE_LIFTGATE.getFeatureId(),
                Constants.PNetVehicleProxy.HANDS_FREE_LIFTGATE_CUSTOMER_SETTINGS_MENU,
                0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_INTERIOR_ACCENT_LIGHTING.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PADDLE_SHIFTER.getFeatureId(),
                Constants.PNetVehicleProxy.PADDLE_SHIFTER_CUSTOMER_SETTINGS_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_POWER_LIFTGATE_ALERT.getFeatureId(),
                Constants.PNetVehicleProxy.POWER_LIFTGATE_CHIME_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_STEERING_FEEL.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SUSPENSION_AUTO_ENTRY_EXIT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SUSPENSION_AUXILLARY_MODES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_READY_TO_DRIVE_POPUP.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRAFFIC_SIGN_INFORMATION.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ACTIVE_LANE_MANAGEMENT_STRENGTH.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_NIGHT_VISION.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_EV_COMSUMPTION_UNIT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRIP_COMPUTER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SOUND_HORN_WITH_LOCK_UNLOCK.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ALTERNATE_TRI_MODE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_EPB_MAINTENANCE_MENU.getFeatureId(),
                Constants.PNetVehicleProxy.EPB_SERVICE_MODE_CUSTOMER_SETTINGS_MENU,
                0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_LANE_SENSE_WARNING.getFeatureId(),
                Constants.PNetVehicleProxy.LANE_DEPARTURE_WARNING_CUSTOMER_SETTINGS_MENU,
                0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_LANE_SENSE_STRENGTH.getFeatureId(),
                Constants.PNetVehicleProxy.LANE_DEPARTURE_TORQUE_CUSTOMER_SETTINGS_MENU,
                0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_RAIN_SENSOR.getFeatureId(),
                Constants.PNetVehicleProxy.RAIN_SENSITIVE_WIPERS_CUSTOMER_SETTINGS_MENU,
                0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_CLOSE_MENU.getFeatureId(),
                Constants.PNetVehicleProxy.AUTO_DOOR_LOCK_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_FUEL_TYPE.getFeatureId(),
                Constants.PNetVehicleProxy.CONSUMPTION_UNIT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DISTANCE_ODO_UNITS_CHANGE.getFeatureId(),
                Constants.PNetVehicleProxy.DISTANCE_UNIT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_EXTERNAL_TEMPERATURE_SENSOR.getFeatureId(),
                Constants.PNetVehicleProxy.TEMPERATURE_UNIT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TYRE_PRESSURE_UNIT_MENU.getFeatureId(),
                Constants.PNetVehicleProxy.PRESSURE_UNIT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SPEED_ODO_UNITS_CHANGE.getFeatureId(),
                Constants.PNetVehicleProxy.SPEED_UNIT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId(),
                Constants.PNetVehicleProxy.DAYTIME_RUNNING_LIGHTS_CUSTOMER_SETTINGS_PRESENT, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEADLIGHT_SENSITIVITY.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_OFF_DELAY.getFeatureId(),
                Constants.PNetVehicleProxy.HEADLAMP_OFF_DELAY_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_BLIND_SPOT_ALERT.getFeatureId(),
                Constants.PNetVehicleProxy.BLIND_SPOT_ALERT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASSIVE_ENTRY_MENU.getFeatureId(),
                Constants.PNetVehicleProxy.PASSIVE_ENTRY_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REMOTE_DOOR_UNLOCK_MENU.getFeatureId(),
                Constants.PNetVehicleProxy.RKE_UNLOCK_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SOUND_HORN_REMOTE_START_MENU.getFeatureId(),
                Constants.PNetVehicleProxy.SOUND_HORN_WITH_REMOTE_START_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HORN_CHIRP_MENU.getFeatureId(),
                Constants.PNetVehicleProxy.SOUND_HORN_WITH_REMOTE_LOCK_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_UNLOCK_ON_EXIT.getFeatureId(),
                Constants.PNetVehicleProxy.AUTO_DOOR_UNLOCK_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_FLASH_LIGHT_WITH_LOCK_MENU.getFeatureId(),
                Constants.PNetVehicleProxy.FLASH_LAMPS_WITH_LOCK_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_HIGH_BEAM.getFeatureId(),
                Constants.PNetVehicleProxy.AUTO_HIGH_BEAM_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_PARK_BRAKE_MENU.getFeatureId(),
                Constants.PNetVehicleProxy.AUTO_PARK_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TORQUE_UNIT.getFeatureId(),
                Constants.PNetVehicleProxy.TORQUE_UNIT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_POWER_UNIT.getFeatureId(),
                Constants.PNetVehicleProxy.POWER_UNIT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PEDESTRIAN_EMERGENCY_BRAKING.getFeatureId(),
                Constants.PNetVehicleProxy.PEDESTRIAN_EMERGENCY_BRAKING, 0,
                false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_RKE_LINKED_TO_MEMORY.getFeatureId(),
                Constants.PNetVehicleProxy.RKE_LINKED_TO_MEMORY_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_AUTO_ON_DRIVER_COMFORT.getFeatureId(),
                Constants.PNetVehicleProxy.AUTO_ON_DRIVER_COMFORT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_EASY_EXIT_SEAT.getFeatureId(),
                Constants.PNetVehicleProxy.EASY_EXIT_SEAT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HILL_START_ASSIST.getFeatureId(),
                Constants.PNetVehicleProxy.HILL_START_ASSIST_CUSTOMER_SETTINGS_PRESENT, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ENGINE_OFF_POWER_DELAY.getFeatureId(),
                Constants.PNetVehicleProxy.POWER_ACCESSORY_DELAY_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEADLIGHTS_WITH_WIPERS.getFeatureId(),
                Constants.PNetVehicleProxy.HEADLAMPS_ON_WITH_WIPER_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SINGLE_SETTING.getFeatureId(),
                Constants.PNetVehicleProxy.FORWARD_COLLISION_WARNING_AND_BRAKE_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_ILLUMINATED_APPROCAH.getFeatureId(),
                Constants.PNetVehicleProxy.ILLUMINATED_APPROACH_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SUSPENSION_TIRE_JACK_MODE.getFeatureId(),
                Constants.PNetVehicleProxy.TIRE_JACK_MODE_CUSTOMER_SETTINGS_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_SUSPENSION_DISPLAY_MESSAGES.getFeatureId(),
                Constants.PNetVehicleProxy.AIR_SUSPENSION_WARNING_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TILT_MIRROR_IN_REVERSE.getFeatureId(),
                Constants.PNetVehicleProxy.TILT_MIRROR_IN_REVERSE_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TIRE_FILL_ALERT.getFeatureId(),
                Constants.PNetVehicleProxy.TIRE_FILL_ALERT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_TRAILER_LENGTH_BLIND_SPOT_ALERT.getFeatureId(),
                Constants.PNetVehicleProxy.TRAILER_LENGTH_BLIND_SPOT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId(),
                Constants.PNetVehicleProxy.CSWM, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId(),
                Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId(),
                Constants.PNetVehicleProxy.CSWM, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId(),
                Constants.PNetVehicleProxy.FRONT_VENTED_SEATS_PRESENT, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL_WITH_LEVEL.getFeatureId(),
                Constants.PNetVehicleProxy.HEATED_STEERING_WHEEL_PRESENT, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FORWARD_COLLISION_WARNING_SENSITIVITY.getFeatureId(),
                Constants.PNetVehicleProxy.FORWARD_COLLISION_WARNING_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRAILER_BRAKE_TYPE.getFeatureId(),
                Constants.PNetVehicleProxy.TRAILER_TYPE_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRAILER_NAME.getFeatureId(),
                Constants.PNetVehicleProxy.TRAILER_NAME_CUSTOMER_SETTINGS_PRESENT, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRAILER_SELECTED.getFeatureId(),
                Constants.PNetVehicleProxy.TRAILER_SELECTED_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_WHEEL_ALIGNMENT_MODE.getFeatureId(),
                Constants.PNetVehicleProxy.WHEEL_ALIGNMENT_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRANSPORT_MODE.getFeatureId(),
                Constants.PNetVehicleProxy.TRANSPORT_MODE_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ADAPTIVE_FRONT_LIGHTING_SYSTEM.getFeatureId(),
                Constants.PNetVehicleProxy.ADAPTIVE_FRONT_LIGHTING_SYSTEM_CUSTOMER_SETTINGS_PRESENT, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_POWER_SIDE_STEP.getFeatureId(),
                Constants.PNetVehicleProxy.POWER_SIDE_STEP_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FUEL_SAVER_DISPLAY.getFeatureId(),
                Constants.PNetVehicleProxy.FUEL_SAVER_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_AUTOMATIC_AERO_MODE.getFeatureId(),
                Constants.PNetVehicleProxy.AUTOMATIC_AERO_MODE_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SOUND_HORN_WITH_REMOTE_LOWER.getFeatureId(),
                Constants.PNetVehicleProxy.SOUND_HORN_WITH_REMOTE_LOWER_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FLASH_LIGHTS_WITH_REMOTE_LOWER.getFeatureId(),
                Constants.PNetVehicleProxy.FLASH_LIGHTS_WITH_REMOTE_LOWER_LOCK_CUSTOMER_SETTINGS_MENU, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_EC_MIRROR_AUTO_DIM.getFeatureId(),
                Constants.PNetVehicleProxy.INTERIOR_EC_MIRROR_PRESENT, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_REAR_CARGO_GUIDANCE_LIGHTS.getFeatureId(),
                Constants.PNetVehicleProxy.REAR_CARGO_GUIDANCE_LIGHTS_ENABLE, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_AUTOMATIC_SIDE_STEP.getFeatureId(),
                Constants.PNetVehicleProxy.AUTOMATIC_SIDE_STEP_CSM, 0,
                false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRAILER_TIRE_PRESSURE_MONITORING_SYSTEM.getFeatureId(),
                Constants.PNetVehicleProxy.ITBM, 0, false, DataType.INT
                .getDataTypeId()));
        //system features//

        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_ASSIST.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_FOTA.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_REGISTRATION.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_SETTINGS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_WIFI_HOTSPOT.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_DRIVER_PROFILES.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_STORED_NOTIFICATIONS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_APP_STORE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_ALEXA_INVEHICLE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_GDPR.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PHONE_MARKETAREA.getFeatureId(),
                Constants.PNetVehicleProxy.DESTINATION, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_GEOGRAPHICAL_REGION.getFeatureId(),
                Constants.PNetVehicleProxy.DESTINATION, 0, false, DataType.INT
                .getDataTypeId()));
        //Features of Navigation//
        data.add(new FeatureData(FeatureSet.FEATURE_NAVI_NAV.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        //FEATURES OF projection//
        data.add(new FeatureData(FeatureSet.FEATURE_PROJECTION_APPLE_CARPLAY.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PROJECTION_ANDROID_AUTO.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PROJECTION_BAIDU_CARLIFE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_INTIAL_YEAR.getFeatureId(),
                Constants.PNetVehicleProxy.MODEL_YEAR, 0, false, DataType.INT
                .getDataTypeId()));
        //FEATURES OF PHONE//
        data.add(new FeatureData(FeatureSet.FEATURE_PHONE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PHONE_DEVICE_MANAGER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PHONE_INFORMATION_ON_CLUSTER.getFeatureId(),
                Constants.PNetVehicleProxy.SHOW_PHONE_INFORMATION_IN_CLUSTER_ENABLED, 0,
                true, DataType.INT
                .getDataTypeId()));
        //features of media//
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AUDIO_SETTINGS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_FM_RADIO.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AM_RADIO.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_SIRIUSXM.getFeatureId(),
                Constants.PNetVehicleProxy.ME_SDARS_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_SDCARD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AUDIO_VIDEO_1.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AUDIO_VIDEO_2.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_HDMI_1.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_HDMI_2.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_DISC.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_BLUETOOTH.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_BLUETOOTH_2.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_USB_3.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_FM2_RADIO.getFeatureId(),
                Constants.PNetVehicleProxy.ANTENNA_TYPE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_AUX_CABLE.getFeatureId(),
                Constants.PNetVehicleProxy.AUX_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_RADIO_TUNER_CONFIGURATION.getFeatureId(),
                Constants.PNetVehicleProxy.DESTINATION, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_DAB.getFeatureId(),
                Constants.PNetVehicleProxy.DAB_DMB_PRESENT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_USB_1.getFeatureId(),
                Constants.PNetVehicleProxy.USB_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_MEDIA_USB_2.getFeatureId(),
                Constants.PNetVehicleProxy.USB_PRESENCE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        //screen off//
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_SCREEN_OFF.getFeatureId(),
                Constants.PNetVehicleProxy.DSP_SK_PRESENT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        //cacss-3815//
        data.add(new FeatureData(FeatureSet.FEATURE_HANDS_FREE_SLIDING_DOOR.getFeatureId(),
                Constants.PNetVehicleProxy.HANDS_FREE_SLIDING_DOOR_CUSTOMER_SETTINGS_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SLIDING_DOOR_ALERT.getFeatureId(),
                Constants.PNetVehicleProxy.SLIDING_DOOR_ALERT_CUSTOMER_SETTINGS_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FLASH_LIGHTS_WITH_SLIDING_DOOR.getFeatureId(),
                Constants.PNetVehicleProxy.FLASH_LAMPS_WITH_SLIDING_DOOR_CUSTOMER_SETTINGS_MENU, 0, false, DataType.INT
                .getDataTypeId()));

        data.add(new FeatureData(FeatureSet.FEATURE_3RD_ROW_HEADREST_DUMP.getFeatureId(),
                Constants.PNetVehicleProxy.HEADREST_PRESENT, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_FORWARD_COLLISION_WARNING_SENSITIVITY.getFeatureId(),
                Constants.PNetVehicleProxy.TEEN_KEY_FCW_SENSITIVITY_CUSTOMER_SETTINGS_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_FORWARD_COLLISION_WARNING_SETTING.getFeatureId(),
                Constants.PNetVehicleProxy.TEEN_KEY_FCW_BRAKING_CUSTOMER_SETTINGS_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_BLINDSPORT_ALERT.getFeatureId(),
                Constants.PNetVehicleProxy.TEEN_KEY_BLIND_SPOT_CUSTOMER_SETTINGS_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_FUEL_POPUP.getFeatureId(),
                Constants.PNetVehicleProxy.TEEN_KEY_FUEL_POP_UP_CUSTOMER_SETTINGS_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_EARLY_FUEL_WARNING.getFeatureId(),
                Constants.PNetVehicleProxy.TEEN_KEY_EARLY_FUEL_WARNING_CUSTOMER_SETTINGS_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_KEYSENSE_SPEED_LIMITER.getFeatureId(),
                Constants.PNetVehicleProxy.TEEN_KEY_MAX_SPEED_CUSTOMER_SETTINGS_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_LOFC.getFeatureId(),
                Constants.PNetVehicleProxy.EOLRESET, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SYSTEM_TBM_PRESENCE.getFeatureId(),
                Constants.PNetVehicleProxy.TBM_SECOND_GENERATION, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_3RD_ROW_POWER_SEAT_LOCKOUT.getFeatureId(),
                Constants.PNetVehicleProxy.THIRD_ROW_LOCK_CSO, 0, false, DataType.INT
                .getDataTypeId()));
        //CACSS-4949
        data.add(new FeatureData(FeatureSet.FEATURE_COMPASS_ICON.getFeatureId(),
                Constants.PNetVehicleProxy.DISPLAY_COMPASS_HEADING_PRESENT, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_REAR_ZONE_TEMPERATURE
                .getFeatureId(),
                Constants.PNetVehicleProxy.HVAC_CONFIGURATION, 0,
                false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DYNAMIC_GUIDELINES.getFeatureId(),
                Constants.PNetVehicleProxy.REAR_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTINGS_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId(),
                Constants.PNetVehicleProxy.REAR_VIEW_CAMERA_GRIDLINES_CUSTOMER_SETTINGS_MENU, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_ANALOG_CHMSL_GUIDELINES.getFeatureId(),
                Constants.PNetVehicleProxy.REAR_CARGO_GUIDANCE_LIGHTS_ENABLE_DISABLE_CUSTOMER_SETTINGS_MENU,
                0, false, DataType.BOOLEAN.getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CAMERA_MIRROR_VIEW.getFeatureId(),
                Constants.PNetVehicleProxy.PROXI_CAMERA_APP_PRESENT, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_REAR_SEAT_REMIND_ALERT.getFeatureId(),
                Constants.PNetVehicleProxy.FOA_PRESENCE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_VEHICLE_UNIT_SET.getFeatureId(),
                Constants.PNetVehicleProxy.US_METRIC_CUSTOMER_SETTINGS_MENU, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.TRAFFIC_SIGN_ASSIGN_OFFSET.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.PARK_SENSE_EVENT_BASED_CAMERA_VIEW_SETTINGS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_UNIQUE_CORE_STEERING_WHEEL.getFeatureId(),
                Constants.PNetVehicleProxy.UNIQUE_CORE_STEERING_WHEEL, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_SIGNATURE_LIGHTING.getFeatureId(),
                Constants.PNetVehicleProxy.SIGNATURE_CSO, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_RPM.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_CURRENT_GEAR.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PARKING_BRAKE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ODO_METER.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ESTIMATED_RANGE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_FUEL_LEVEL_LOW.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PASSENGER_PRESENCE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_DOOR_STATUS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TRUNK_STATUS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_HOOD_STATUS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_HEADLIGHTS.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TIRE_PRESSURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ENVIRONMENT_DATA_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ENVIRONMENT_DATA_PRESSURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_ENVIRONMENT_DATA_RAIN.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_HVAC_DATA_TARGET_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_HVAC_DATA_CURRENT_TEMPERATURE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_TOLL_CARD.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_IPC_TYPE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_VALUE, 0, false, DataType.INT
                .getDataTypeId()));
        data.add(new FeatureData(FeatureSet.FEATURE_PROJECTION_FUEL_TYPE.getFeatureId(),
                Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE, 0, false, DataType.BOOLEAN
                .getDataTypeId()));
        return data;
    }
}
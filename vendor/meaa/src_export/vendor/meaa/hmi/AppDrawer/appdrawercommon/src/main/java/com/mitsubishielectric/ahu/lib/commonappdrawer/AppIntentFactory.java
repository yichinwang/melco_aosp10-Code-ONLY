/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.exception.InvalidAppIntentException;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.ActionIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.AndroidAutoAppIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.AppIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.AudioSettingsIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.BatteryVehicleIntent;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.CameraIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.CarInMotionIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.CarPlayModeIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.DeviceManagerIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.MediaSourceCarPlayIntent;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.MediaSourceIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.NotificationCenterIntent;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.PackageLaunchIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.PhoneIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.TireFillAlertIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.TrailerSurroundCameraIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.VehicleCameras;
import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.VehicleTabIntentBuilder;

import static com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport.STARTED_FROM_APP_DRAWER;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.AUX_CAMERA_1;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.AUX_CAMERA_2;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.CARGO_CAMERA;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.CAR_LIFE_ICON_TOUCH_ACTION;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.CAR_LIFE_PACKAGE_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.FORWARD_FACING_CAMERA;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.HU_VP_PACKAGE_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_AA_PROJECTION;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_AUX_ID;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_BLUETOOTH_ID;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_DAB_ID;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_RADIO_AM_ID;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_RADIO_FM_ID;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_SIRIUS_ID;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_USB1_ID;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.MEDIA_SOURCE_USB2_ID;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_AA_MEDIA;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_AM_RADIO;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_ANDROID_AUTO;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_APPLE_CARPLAY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_AUDIO_SETTINGS;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_AUX;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_BATTERY_VEHICLE;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_BLUETOOTH;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA_AUX_1;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA_AUX_2;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA_BACKUPCAM;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA_CARGO;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA_FORWARD;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA_SURROUND;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA_TRAILER_SURROUND;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA_TRG;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CP_MEDIA;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_DAB;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_DEVICE_MANAGER;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_FM_RADIO;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_NOTIFICATION_CENTER;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_PHONE;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_SCREEN_OFF;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_SETTINGS;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_SIRIUS;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_TIRE_FILL_ALERT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_TRIP;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_USB_1;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_USB_2;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_VEHICLE_CAMERAS;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_VEHICLE_CONTROLS;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.REAR_VIEW_CAMERA_DIGITAL;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SCREEN_OFF_ACTION;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SURROUND_VIEW_CAMERA;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.TRG;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.VEHICLE_CONTROLS_TAB_NUMBER;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.VEHICLE_SETTINGS_TAB_NUMBER;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.VEHICLE_TRIP_TAB_NUMBER;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.intents.AppIntentBuilder.IS_SEND_BROADCAST;

/**
 * Created by Maksym Moroz (maksym.s.moroz@globallogic.com)
 */

public final class AppIntentFactory {

    private static final String TAG = AppIntentFactory.class.getSimpleName();

    public static Intent createAppIntent(Context context, R1LApplication application) {
        AppIntentBuilder appIntentBuilder = createAppIntentBuilder(application, false);
        Intent intent = appIntentBuilder.createCommonIntent(application, context);
        GLog.d(TAG, "createAppIntent:" + application.getPackageName() + " intent:" + intent);
        if (intent != null && !intent.getBooleanExtra(IS_SEND_BROADCAST, false)) {
            intent.putExtra(STARTED_FROM_APP_DRAWER, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT |
                    Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        return intent;
    }

    public static PendingIntent createPendingIntent(Context context, R1LApplication application)
            throws InvalidAppIntentException {

        AppIntentBuilder intentBuilder = createAppIntentBuilder(application, true);
        Intent intent = intentBuilder.createCommonIntent(application, context);
        if (intent == null) {
            GLog.d(TAG, "return Intent==null, app=" + application.getUniqueName());
            throw new InvalidAppIntentException();
        }
        GLog.d(TAG, "createPendingIntent: " + application.getPackageName()
                + "intent:" + intent);
        PendingIntent pendingIntent = intentBuilder.buildPendingIntent(context, application, intent);
        GLog.d(TAG, "createPendingIntent: pendingIntent:" + pendingIntent);
        return pendingIntent;
    }

    private static AppIntentBuilder createAppIntentBuilder(R1LApplication application, boolean isIntentForShortcut) {
        AppIntentBuilder intentBuilder;
        switch (application.getPackageName()) {
            case PACKAGE_SETTINGS:
                intentBuilder = new VehicleTabIntentBuilder(VEHICLE_SETTINGS_TAB_NUMBER);
                break;
            case PACKAGE_TRIP:
                intentBuilder = new VehicleTabIntentBuilder(VEHICLE_TRIP_TAB_NUMBER);
                break;
            case PACKAGE_VEHICLE_CONTROLS:
                intentBuilder = new VehicleTabIntentBuilder(VEHICLE_CONTROLS_TAB_NUMBER);
                break;
            case PACKAGE_NOTIFICATION_CENTER:
                intentBuilder = new NotificationCenterIntent();
                break;
            case PACKAGE_DEVICE_MANAGER:
                intentBuilder = new DeviceManagerIntentBuilder(isIntentForShortcut);
                break;
            case PACKAGE_AM_RADIO:
                intentBuilder = new MediaSourceIntentBuilder(MEDIA_SOURCE_RADIO_AM_ID);
                break;
            case PACKAGE_FM_RADIO:
                intentBuilder = new MediaSourceIntentBuilder(MEDIA_SOURCE_RADIO_FM_ID);
                break;
            case PACKAGE_BLUETOOTH:
                intentBuilder = new MediaSourceIntentBuilder(MEDIA_SOURCE_BLUETOOTH_ID);
                break;
            case PACKAGE_USB_1:
                intentBuilder = new MediaSourceIntentBuilder(MEDIA_SOURCE_USB1_ID);
                break;
            case PACKAGE_USB_2:
                intentBuilder = new MediaSourceIntentBuilder(MEDIA_SOURCE_USB2_ID);
                break;
            case PACKAGE_AUX:
                intentBuilder = new MediaSourceIntentBuilder(MEDIA_SOURCE_AUX_ID);
                break;
            case PACKAGE_DAB:
                intentBuilder = new MediaSourceIntentBuilder(MEDIA_SOURCE_DAB_ID);
                break;
            case PACKAGE_SIRIUS:
                intentBuilder = new MediaSourceIntentBuilder(MEDIA_SOURCE_SIRIUS_ID);
                break;
            case PACKAGE_AA_MEDIA:
                intentBuilder = new MediaSourceIntentBuilder(MEDIA_SOURCE_AA_PROJECTION);
                break;
            case PACKAGE_CP_MEDIA:
                intentBuilder = new MediaSourceCarPlayIntent();
                break;
            case PACKAGE_CAMERA_BACKUPCAM:
                intentBuilder = new CameraIntentBuilder(REAR_VIEW_CAMERA_DIGITAL);
                break;
            case PACKAGE_CAMERA_AUX_1:
                intentBuilder = new CameraIntentBuilder(AUX_CAMERA_1);
                break;
            case PACKAGE_CAMERA_AUX_2:
                intentBuilder = new CameraIntentBuilder(AUX_CAMERA_2);
                break;
            case PACKAGE_CAMERA_SURROUND:
                intentBuilder = new CameraIntentBuilder(SURROUND_VIEW_CAMERA);
                break;
            case PACKAGE_CAMERA_CARGO:
                intentBuilder = new CameraIntentBuilder(CARGO_CAMERA);
                break;
            case PACKAGE_CAMERA_FORWARD:
                intentBuilder = new CameraIntentBuilder(FORWARD_FACING_CAMERA);
                break;
            case PACKAGE_CAMERA_TRG:
                intentBuilder = new CameraIntentBuilder(TRG);
                break;
            case PACKAGE_CAMERA_TRAILER_SURROUND:
                intentBuilder = new TrailerSurroundCameraIntentBuilder();
                break;
            case PACKAGE_PHONE:
                intentBuilder = new PhoneIntentBuilder(isIntentForShortcut);
                break;
            case PACKAGE_TIRE_FILL_ALERT:
                intentBuilder = new TireFillAlertIntentBuilder();
                break;
            case PACKAGE_APPLE_CARPLAY:
                intentBuilder = new CarPlayModeIntentBuilder(isIntentForShortcut);
                break;
            case PACKAGE_ANDROID_AUTO:
                intentBuilder = new AndroidAutoAppIntentBuilder(isIntentForShortcut,
                        application.isDisabledByAntiTheft());
                break;
            case CAR_LIFE_PACKAGE_NAME:
                //Does not run the CarLife app explicitly.
                //Instead sends the broadcast intent so that CL app could judge
                //whether it is ready to be started. If not - CL starts Phone App
                intentBuilder = new ActionIntentBuilder(CAR_LIFE_ICON_TOUCH_ACTION);
                break;
            case PACKAGE_AUDIO_SETTINGS:
                intentBuilder = new AudioSettingsIntentBuilder();
                break;
            case PACKAGE_SCREEN_OFF:
                intentBuilder = new ActionIntentBuilder(SCREEN_OFF_ACTION);
                break;
            case PACKAGE_VEHICLE_CAMERAS:
                intentBuilder = new VehicleCameras();
                break;
            case HU_VP_PACKAGE_NAME:
                intentBuilder = new CarInMotionIntentBuilder(application);
                break;
            case PACKAGE_BATTERY_VEHICLE:
                intentBuilder = new BatteryVehicleIntent();
                break;
            default:
                intentBuilder = new PackageLaunchIntentBuilder(application.getPackageName());
        }

        return intentBuilder;
    }
}

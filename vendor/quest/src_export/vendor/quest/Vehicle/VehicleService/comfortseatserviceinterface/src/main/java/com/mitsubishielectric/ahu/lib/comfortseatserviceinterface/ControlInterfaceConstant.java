/**
 * @file       ControlInterfaceConstant.java
 * @brief      ControlInterfaceConstant class holds the constants related to Comfort control seat service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.lib.comfortseatserviceinterface;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @breif Class to provide the constant related to the
 *        Control function details.
 */
public class ControlInterfaceConstant {

    /**
     * Climate seat Service info
     */
    @StringDef({SeatServiceInfo.PACKAGE_NAME,
            SeatServiceInfo.CLASS_NAME})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeatServiceInfo {
        String PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice.vehicleservice";
        String CLASS_NAME = "com.mitsubishielectric.ahu.appservice.vehicleservice"
                + ".comfortseatservice.ComfortSeatService";
    }

    /**
     * Constant for the key for add binder type.
     */
    @StringDef({
            Binder.TYPE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Binder {
        String TYPE = "BINDER_TYPE";
    }

    /**
     * Constant for the key different binder constant.
     */
    @IntDef({
            Type.COMFORT_API,
            Type.CONTROL_API
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Type {
        int COMFORT_API = 0;
        int CONTROL_API = 1;
    }

    /**
     * Control api seat constant details
     */
    @IntDef({
            ControlItemId.DRIVER_HEAT_SEAT,
            ControlItemId.DRIVER_VENT_SEAT,
            ControlItemId.PASSENGER_HEAT_SEAT,
            ControlItemId.PASSENGER_VENT_SEAT,
            ControlItemId.MIRROR_DIMMER,
            ControlItemId.HEATED_STEERING_WHEEL,
            ControlItemId.BED_LOWERING_MODE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ControlItemId {
        int DRIVER_HEAT_SEAT = 1;
        int DRIVER_VENT_SEAT = 2;
        int PASSENGER_HEAT_SEAT = 3;
        int PASSENGER_VENT_SEAT = 4;
        int MIRROR_DIMMER = 5;
        int HEATED_STEERING_WHEEL = 6;
        int BED_LOWERING_MODE = 7;
    }

    /**
     * Control api seat button action details details
     */
    @IntDef({
            ControlState.PRESSED,
            ControlState.RELEASED
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ControlState {
        int PRESSED = 1;
        int RELEASED = 0;
    }

    /**
     * Control api seat state details details
     */
    @IntDef({
            CurrentState.OFF,
            CurrentState.LOW,
            CurrentState.MID,
            CurrentState.HIGH,
            CurrentState.INACTIVE,
            CurrentState.HIDDEN
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CurrentState {
        int OFF = 0;
        int LOW = 1;
        int MID = 2;
        int HIGH = 3;
        int INACTIVE = -1;
        int HIDDEN = 255;
    }

    /**
     * Control api seat button max level details details
     */
    @IntDef({
            ControlLevel.NA,
            ControlLevel.LEVEL_0,
            ControlLevel.LEVEL_1,
            ControlLevel.LEVEL_2,
            ControlLevel.LEVEL_3
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ControlLevel {
        int NA = -1;
        int LEVEL_0 = 0;
        int LEVEL_1 = 1;
        int LEVEL_2 = 2;
        int LEVEL_3 = 3;
    }

    /**
     * Constant for Seat Position.
     */
    @IntDef({
            SeatPosition.NA,
            SeatPosition.DRIVER,
            SeatPosition.PASSENGER,
            SeatPosition.REAR_LEFT,
            SeatPosition.REAR_RIGHT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeatPosition {
        int NA = -1;
        int DRIVER = 0;
        int PASSENGER = 1;
        int REAR_LEFT = 2;
        int REAR_RIGHT = 3;
    }
}

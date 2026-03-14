/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.togglebutton;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ControlInterfaceConstant;

import java.util.Locale;

/**
 * Created by dmytro.s.morozov@globallogic.com on 14.07.20.
 */
public enum FeatureType {

    UNDEFINED(-1, "undefined"),
    DRIVER_HEAT(ControlInterfaceConstant.ControlItemId.DRIVER_HEAT_SEAT,
            "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.driver_heated_seat"),
    DRIVER_VENT(ControlInterfaceConstant.ControlItemId.DRIVER_VENT_SEAT,
            "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.driver_vented_seat"),
    PASSENGER_HEAT(ControlInterfaceConstant.ControlItemId.PASSENGER_HEAT_SEAT,
            "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.psgr_heat"),
    PASSENGER_VENT(ControlInterfaceConstant.ControlItemId.PASSENGER_VENT_SEAT,
            "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.psgr_vent"),
    MIRROR_DIMMER(ControlInterfaceConstant.ControlItemId.MIRROR_DIMMER,
            "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.mirror_dimmer"),
    WHEEL_HEAT(ControlInterfaceConstant.ControlItemId.HEATED_STEERING_WHEEL,
            "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.heated_wheel"),
    BED_LOWERING(ControlInterfaceConstant.ControlItemId.BED_LOWERING_MODE,
            "com.mitsubishielectric.ahu.app.appdrawer.stub.toggle.bed_lowering");

    private static final String TAG = FeatureType.class.getSimpleName();

    FeatureType(final int id, final String packageName) {
        mId = id;
        mPackageName = packageName;
        mCurrentLevel = FeatureLevel.INACTIVE;
    }

    private int mId;
    private String mPackageName;
    private FeatureLevel mCurrentLevel;

    public int getId() {
        return mId;
    }

    public String getPackageName() {
        return mPackageName;
    }

    public FeatureLevel getCurrentLevel() {
        String logString = String.format(Locale.US, "getCurrentLevel(). FeatureType = %s",
                toString());
        GLog.d(TAG, logString);

        return mCurrentLevel;
    }

    public void setCurrentLevel(int level) {
        String logString = String.format(Locale.US, "setCurrentLevel(%d). FeatureType = %s",
                level, toString());
        GLog.d(TAG, logString);

        mCurrentLevel = FeatureLevel.create(level);
    }

    @Override
    public String toString() {
        return "FeatureType{" +
                "mId=" + mId +
                ", mPackageName='" + mPackageName + '\'' +
                ", mCurrentLevel=" + mCurrentLevel +
                '}';
    }
}

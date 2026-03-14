/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LOCCTRL_APP_MODE_ERROR;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LOCCTRL_APP_START_RECV;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LOCCTRL_ATTEPT_TO_DISABLE_LOCATION;

import android.content.Context;
import android.provider.Settings;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * This class is the Processor which receives APP_START/APP_STOP/APP_RESUME notifications from
 * VehiclePowerService and controls Location ON/OFF.
 */
public final class LocationControl implements ILocationControl {

    private final Context mContext;

    public LocationControl(Context inContext) {
        mContext = inContext;
    }

    @Override
    public void enableLocation() {
        MLog.i(ISM_FUNCTION_ID, LOCCTRL_APP_START_RECV);
        switchLocation(Settings.Secure.LOCATION_MODE_ON);
    }

    @Override
    public void disableLocation() {
        MLog.i(ISM_FUNCTION_ID, LOCCTRL_ATTEPT_TO_DISABLE_LOCATION);
        switchLocation(Settings.Secure.LOCATION_MODE_OFF);
    }

    @Override
    public ELocationState getCurrentLocationState() {
        int locationMode = 0;
        ELocationState locationState = ELocationState.DISABLED;

        try {
            locationMode =
                    Settings.Secure.getInt(
                            mContext.getContentResolver(), Settings.Secure.LOCATION_MODE);
        } catch (Settings.SettingNotFoundException e) {
            MLog.w(ISM_FUNCTION_ID, LOCCTRL_APP_MODE_ERROR);
        }

        if (locationMode > 0) {
            locationState = ELocationState.ENABLED;
        }

        return locationState;
    }

    private void switchLocation(int inMode) {
        Settings.Secure.putInt(
                mContext.getContentResolver(), Settings.Secure.LOCATION_MODE, inMode);
    }
}

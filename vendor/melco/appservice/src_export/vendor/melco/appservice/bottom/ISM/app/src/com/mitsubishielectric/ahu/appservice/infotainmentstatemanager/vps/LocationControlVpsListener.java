/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LCVPSL_LOADED_STATUS_NOT_ENABLED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.ELocationState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.ILocationControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.storage.ILocationConfigProvider;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class listens to notifications from Vehicle Power Service and calls corresponding functions
 * from LocationControl.
 */
public final class LocationControlVpsListener implements IVehiclePowerServiceStateListener {

    private final ILocationControl mILocationControl;
    private final ILocationConfigProvider mLocationConfigProvider;

    public LocationControlVpsListener(
            ILocationControl inILocationControl, ILocationConfigProvider inLocationConfigProvider) {
        mILocationControl =
                Objects.requireNonNull(
                        inILocationControl,
                        "ISM: LocationControlVpsListener: inILocationControl is null");
        mLocationConfigProvider =
                Objects.requireNonNull(
                        inLocationConfigProvider,
                        "ISM: LocationControlVpsListener:inLocationConfigProvider is null");
    }

    @Override
    public void onAppStart() {
        enableLocation();
    }

    @Override
    public void onAppRestart() {
        enableLocation();
    }

    @Override
    public void onAppStop() {
        ELocationState locationState = mILocationControl.getCurrentLocationState();
        mLocationConfigProvider.saveLocationState(locationState);
        mILocationControl.disableLocation();
    }

    @Override
    public void onAppResume() {
        enableLocation();
    }

    private void enableLocation() {
        new Thread(
                        () -> {
                            /**
                             * Starting from Release 33 ISM should enable location regardless of the
                             * last stored value of Location State. However we want to keep the
                             * functionality of storing Location State
                             */
                            ELocationState locationState =
                                    mLocationConfigProvider.loadLocationState();
                            if (locationState != ELocationState.ENABLED) {
                                MLog.i(
                                        ISM_FUNCTION_ID,
                                        LCVPSL_LOADED_STATUS_NOT_ENABLED,
                                        locationState.toString());
                            }
                            mILocationControl.enableLocation();
                        })
                .start();
    }
}

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LOCCTRLD_DISABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LOCCTRLD_DISABLE_UNSUCCESSFULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LOCCTRLD_INTERUPTED_EXCEPTION;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * The {@link LocationControlRetryDecorator} class is an implementation of fail safe mechanism for
 * location disabling.
 *
 * <p>The reason is next: HU is unable to correctly perform transition to STR because STR is not
 * correctly handled by GPS driver, so location MUST be disabled before suspend to RAM.
 */
public final class LocationControlRetryDecorator implements ILocationControl {
    private final ILocationControl mLocationControl;
    private static final long RETRY_TIMEOUT = 1000; // ms

    public LocationControlRetryDecorator(ILocationControl locationControl) {
        mLocationControl =
                Objects.requireNonNull(locationControl, "LocationControl " + "instance is null");
    }

    @Override
    public void enableLocation() {
        mLocationControl.enableLocation();
    }

    @Override
    public void disableLocation() {
        while (true) {
            mLocationControl.disableLocation();
            if (mLocationControl.getCurrentLocationState() == ELocationState.DISABLED) {
                break;
            }
            MLog.i(ISM_FUNCTION_ID, LOCCTRLD_DISABLE_UNSUCCESSFULL);
            try {
                Thread.sleep(RETRY_TIMEOUT);
            } catch (InterruptedException ex) {
                MLog.w(ISM_FUNCTION_ID, LOCCTRLD_INTERUPTED_EXCEPTION);
                Thread.currentThread().interrupt();
            }
        }
        MLog.i(ISM_FUNCTION_ID, LOCCTRLD_DISABLED);
    }

    @Override
    public ELocationState getCurrentLocationState() {
        return mLocationControl.getCurrentLocationState();
    }
}

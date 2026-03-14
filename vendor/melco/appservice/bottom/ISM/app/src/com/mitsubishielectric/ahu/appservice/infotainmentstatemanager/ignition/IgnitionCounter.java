package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.IC_ON_IGNITION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.IC_RESET_IGN_COUNTER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.storage.IIgnitionCountStorage;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class reads count of ignition on from VehicleConfig, increments it and writes new value of
 * ignition on count to VehicleConfig. Also, checks current ignition count and defines is it time to
 * show disclaimer or not.
 */
public class IgnitionCounter implements IIgnitionCounter {

    private static final byte IGNITION_COUNT_LIMIT = 30;
    private static final byte IGNITION_COUNT_DEFAULT_VALUE = 0;

    private final IIgnitionCountStorage mIgnitionCountStorage;

    public IgnitionCounter(IIgnitionCountStorage ignitionCountStorage) {
        mIgnitionCountStorage =
                Objects.requireNonNull(ignitionCountStorage, "ignitionCountStorage is null");
    }

    @Override
    public void onIgnition() {
        int ignitionCount = mIgnitionCountStorage.readIgnitionCount();

        MLog.i(ISM_FUNCTION_ID, IC_ON_IGNITION, Integer.toString(ignitionCount));

        ++ignitionCount;
        ignitionCount = ignitionCount % IGNITION_COUNT_LIMIT;

        mIgnitionCountStorage.writeIgnitionCount(ignitionCount);
    }

    @Override
    public boolean isDisclaimerEligible() {
        int ignitionCount = mIgnitionCountStorage.readIgnitionCount();
        return ignitionCount == 0;
    }

    @Override
    public int getIgnitionNumber() {
        return mIgnitionCountStorage.readIgnitionCount();
    }

    @Override
    public void clearIgnitionCounter() {
        MLog.i(ISM_FUNCTION_ID, IC_RESET_IGN_COUNTER);
        mIgnitionCountStorage.writeIgnitionCount(IGNITION_COUNT_DEFAULT_VALUE);
    }
}

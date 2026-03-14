package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition;

/** Counts number of ignition on. */
public interface IIgnitionCounter {
    /** Increment count of ignitions. */
    void onIgnition();

    /**
     * Defines show disclaimer or not depending on current ignition count.
     *
     * @return true if its time to show disclaimer.
     */
    boolean isDisclaimerEligible();

    /**
     * Get current ignition cycle number
     *
     * @return ignition number
     */
    int getIgnitionNumber();

    /** Reset ignition counter to initial value */
    void clearIgnitionCounter();
}

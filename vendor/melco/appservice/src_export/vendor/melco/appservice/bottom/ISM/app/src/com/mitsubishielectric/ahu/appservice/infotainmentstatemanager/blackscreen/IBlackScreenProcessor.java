package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen;

/** This interface is intended for local subscribers of black screen updates from Home HMI */
public interface IBlackScreenProcessor {
    /**
     * called when got update on black screen state
     *
     * @param state true if black screen is on, false otherwise
     */
    void onBlackScreenStateChanged(boolean state);
}

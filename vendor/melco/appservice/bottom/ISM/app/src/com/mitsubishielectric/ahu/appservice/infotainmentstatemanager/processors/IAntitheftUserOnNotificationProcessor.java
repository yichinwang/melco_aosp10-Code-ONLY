package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

/** This class processes user status and antitheft state received from V-CPU */
public interface IAntitheftUserOnNotificationProcessor {

    /**
     * Method to be called when interaction status notification received from V-CPU
     *
     * @param antitheftState (false - OFF; true - ON)
     * @param userState (false - OFF; true - ON)
     */
    void onAntitheftUserOnStateChanged(boolean antitheftState, boolean userState);
}

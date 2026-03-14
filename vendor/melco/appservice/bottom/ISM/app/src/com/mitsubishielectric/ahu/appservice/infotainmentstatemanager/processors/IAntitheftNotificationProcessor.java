package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

/** This class processes antitheft state received from V-CPU */
public interface IAntitheftNotificationProcessor {

    /**
     * Method to be called when 'antitheft' notification received from V-CPU
     *
     * @param state AntitheftState (false - OFF; true - ON)
     */
    void onAntitheftStateChanged(boolean state);
}

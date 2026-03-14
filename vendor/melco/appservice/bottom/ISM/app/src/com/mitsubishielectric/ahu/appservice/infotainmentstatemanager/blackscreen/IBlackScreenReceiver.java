package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen;

/** This interface is intended to be used by ISMImpl to call internal listener */
public interface IBlackScreenReceiver {
    /**
     * called when got update on black screen state
     *
     * @param state true if black screen is on, false otherwise
     */
    void onBlackScreenStateChanged(boolean state);
}

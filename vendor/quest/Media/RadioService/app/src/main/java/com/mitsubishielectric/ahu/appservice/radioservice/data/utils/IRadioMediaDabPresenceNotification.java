package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

public interface IRadioMediaDabPresenceNotification {

    /**
     * @brief This function is to notify Dab presence to MediaService.
     * @param hasDabPresence : boolean to indicate Dab presence.
     */
    void onDabPresenceChange(boolean hasDabPresence);
}

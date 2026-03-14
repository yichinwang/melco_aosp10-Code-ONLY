/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

/**
 * This interface is intended for communicate with PopupService
 */
public interface ITbmPopupManager {

    void schedule(InternalPopupNames popupNames);

    /**
     * Request to show popup with internal id.
     *
     * @return sequence ID of showed popup
     */
    int show(InternalPopupNames popupName);

    /**
     * Remove popup by its sequence ID.
     *
     * @param sequenceId - id of popup to remove
     */
    void remove(int sequenceId, boolean errorPopup);

    /**
     * Removes all queued and displayed popups.
     */
    void clear();

    void cancelQueuedPopup(InternalPopupNames popupNames);
}

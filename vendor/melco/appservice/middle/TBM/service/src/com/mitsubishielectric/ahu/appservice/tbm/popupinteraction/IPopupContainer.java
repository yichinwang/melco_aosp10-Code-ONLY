/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

/**
 * This interface is intended to store
 */
public interface IPopupContainer {

    /**
     * Store action (turn off back light) for popup with external id
     */
    void add(int id, int sequenceNumber, boolean backlightOff);

    /**
     * Make action for popup with external id
     */
    boolean removeByPopupId(int id);

    /**
     * Remove tbm popup according to sequenceId
     */
    boolean removeBySequenceId(int sequenceId);

    void clear(boolean isShutdown);
}

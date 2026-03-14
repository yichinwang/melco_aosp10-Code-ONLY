/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

/**
 * This interface is intended for receive UserStatus from ISM
 */
public interface IUserStatus {

    /**
     * Return if user status is off
     */
    boolean isUserOff();
}

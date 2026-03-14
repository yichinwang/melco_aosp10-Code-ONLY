/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

/**
 * Interface is used to receive notification when one of the conditions for hiding black screen
 * becomes active/inactive
 */
public interface IBlackScreenHideNotificationListener {

    /** method to be called when Black Screen hiding condition changes */
    void onBlackScreenHidingConditionChanged();
}

/**
 * @file        PhoneHardkeySubscribeManager.java
 * @brief       This class is used to set subscription priority for VR and Tel keys.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha C N
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

/**
 * This class is used to set subscription priority for VR and Tel keys.
 */
abstract class PhoneHardkeySubscribeManager {

    /**
     * static variable to store VR subscription priority.
     */
    static int sVrSubscriptionPriority = PhoneServiceConstants.INVALID_PRIORITY;

    /**
     * static variable to store Tel subscription priority.
     */
    static int sTelSubscriptionPriority = PhoneServiceConstants.INVALID_PRIORITY;

    /**
     * static variable to store Pick up Hydrid subscription priority.
     */
    static int sPickUpSubscriptionPriority = PhoneServiceConstants.INVALID_PRIORITY;

    /**
     * static variable to store Media subscription priority.
     */
    static int sMediaSubscriptionPriority = PhoneServiceConstants.INVALID_PRIORITY;

    /**
     * static variable to store Phone subscription priority.
     */
    static int sPhoneSubscriptionPriority = PhoneServiceConstants.INVALID_PRIORITY;

    /**
     * Method to get Phone subscription priority.
     */
    abstract int getPhoneSubscriptionPriority();

    /**
     * Method to set Phone subscription priority.
     */
    abstract void setPhoneSubscriptionPriority(int phoneSubscriptionPriority);

    /**
     * Method to get VR subscription priority.
     */
    abstract int getVrSubscriptionPriority();

    /**
     * Method to set VR subscription priority.
     */
    abstract void setVrSubscriptionPriority(int vrSubscriptionPriority);

    /**
     * Method to get Tel subscription priority.
     */
    abstract int getTelSubscriptionPriority();

    /**
     * Method to set Tel subscription priority.
     */
    abstract void setTelSubscriptionPriority(int sIsSubscribed);

    /**
     * Method to get Tel hybrid subscription priority when alexa installed.
     */
    abstract int getPickUpHybridSubscriptionPriority();

    /**
     * Method to set Tel hybrid subscription priority when alexa installed.
     */
    abstract void setPickUpHybridSubscriptionPriority(int sIsSubscribed);

    /**
     * Method to get Media subscription priority.
     */
    abstract int getMediaKeySubscriptionPriority();

    /**
     * Method to set Media subscription priority.
     */
    abstract void setMediaKeySubscriptionPriority(int sIsSubscribed);

    /**
     * Method to subscribe keys with priority.
     */
    abstract void subscribe(int keyType, int priority);

    /**
     * Method to unsubscribe keys with priority.
     */
    abstract void unsubscribe(int keyType);


}
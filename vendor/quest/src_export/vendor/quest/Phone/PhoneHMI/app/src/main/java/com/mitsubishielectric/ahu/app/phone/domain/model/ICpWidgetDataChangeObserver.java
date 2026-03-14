/**
 * @file        ICpWidgetDataChangeObserver.java
 * @brief       Observer class for handling cp widget data change.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Christin Philip Chacko
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;


/**
 * @brief This class is a Interface class used to handle cp widget data change.
 */
public interface ICpWidgetDataChangeObserver extends IPhoneBaseObserver {

    /**
     * @brief This method invoked when recent list change received from Phone service.
     */
    default void notifyCpRecentListChanged(){
        //Do Nothing
    }

    /**
     * @brief This method invoked when favorite list change received from Phone service.
     */
    default void notifyCpFavoriteListChanged(){
        //Do Nothing
    }
}

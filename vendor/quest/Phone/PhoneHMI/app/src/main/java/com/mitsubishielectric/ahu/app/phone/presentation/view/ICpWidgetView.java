/**
 * @file        ICpWidgetView.java
 * @brief       Interface class between PhoneBookFragment and CarplaywidgetFragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Christin Philip Chacko
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief Interface used for the communication from PhonebookPresenter and CarplaywidgetFragment.
 */
public interface ICpWidgetView {

    /**
     * @brief This method invoked when recent list
     *        change received from Phone service.
     */
    default void notifyCpRecentListChanged(){
        // Do Nothing
    }

    /**
     * @brief This method invoked when favorite list
     *        change received from Phone service.
     */
    default void notifyCpFavoriteListChanged(){
        // Do Nothing
    }
}

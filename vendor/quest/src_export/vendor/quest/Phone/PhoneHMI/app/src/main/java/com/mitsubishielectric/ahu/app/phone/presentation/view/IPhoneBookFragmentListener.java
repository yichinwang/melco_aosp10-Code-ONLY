/**
 * @file      IPhoneBookFragmentListener.java
 * @brief     Interface class used to interact with Phonebook fragments for 10.1P ,7",10.25
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    SAJI S A
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

import java.util.List;

public interface IPhoneBookFragmentListener {

    /**
     * @brief Method used for updating scroll position of contacts list.
     * @param position : position in the list.
     */
    void scrollToStart(int position);

    /**
     * @brief Method to set IWidgetEntryActionListener.
     * @param widgetEntryActionListener : Instance of IWidgetEntryActionListener.
     */
    void setWidgetEntryActionListener(IWidgetEntryActionListener widgetEntryActionListener);

    /**
     * @brief This method is used to update  emergency number.
     * @param emergencyNumbers : emergency number list.
     */
    void updateEmergencyNumbers(List<String> emergencyNumbers);

    /**
     * @brief Method used for updating tune knob scroll position.
     */
    void updateScrollPosition();

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId            : Device id of the connected phone.
     * @param favoriteContactList : List of updated favorites.
     */
    void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData> favoriteContactList);

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    void setActiveStatus(boolean isActive);

    /**
     * @brief Set function to current screen is showing.
     * @param isShowing : Contains whether the current screen is showing.
     */
    void setIsShowing(boolean isShowing);

    /**
     * @brief Method is used to set the screen id.
     * @param screenId  : Contains the screen Id.
     */
    void setScreenId(int screenId);

    /**
     * @brief Method used for updating contacts list.
     */
    void updateContactsList();

    /**
     * @brief Method to reset the entryType when tabs are switched
     */
    void resetEntryType();

    /**
     * @brief Get function for screen active status
     * @return boolean: Return the screen active status
     */
    boolean getActiveStatus();

    /**
     * @brief This is an overridden function called when page selected
     */
    void onPageSelected();

    /**
     * @brief This is an overridden function called when page unselected
     */
    void onPageUnSelected();

    /**
     * @brief This is an overridden function called to set changed market type.
     */
    void setChangedMarketType(int marketType);
}

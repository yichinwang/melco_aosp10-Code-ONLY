/**
 * @file        IContactInfoListItemListener.java
 * @brief       Interface class used to communicate  ContactInfo list item clicks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Saji S A
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief This is an interface class used to communicate favorite contacts list item clicks to fragment.
 */
public interface IFavoriteListItemListener {

    /**
     * @brief Listener method for dropdown click.
     * @param position : Index position of favorite contact.
     */
    void onDropDownButtonClick(int position);

    /**
     * @brief listener method for Add favorite click.
     */
    void onAddFavoriteButtonClick();

    /**
     * @breif listener method for favorite click..
     * @param phoneNumber : number which is needed to set / reset as favorite.
     * @param position : index position of contact number.
     */
    void onFavoriteContactItemClick(String phoneNumber, int position);

    /**
     * @brief onTouch listener
     * @param position : current position.
     */
    void onTouch(int position);

    /**
     * @brief Method used to handle emergency number click.
     */
    void onEmergencyClicked();

    /**
     * @brief Method used to handle emergency settings click.
     */
    void onEmergencySettingsClicked();

    /**
     * @brief Method used to handle tow number click.
     */
    void onTowClicked();

    /**
     * @brief Method used to handle tow settings click.
     */
    void onTowSettingsClicked();
}

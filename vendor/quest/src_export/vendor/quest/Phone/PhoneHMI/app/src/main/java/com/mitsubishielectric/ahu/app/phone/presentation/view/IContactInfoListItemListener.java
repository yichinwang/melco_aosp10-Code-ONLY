/**
 * @file        IContactInfoListItemListener.java
 * @brief       Interface class used to communicate  ContactInfo list item clicks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.view.View;

/**
 * @brief This is an interface class used to communicate contacts list item clicks to fragment.
 */
public interface IContactInfoListItemListener {
    /**
     * @brief Method used to call a corresponding number in contacts list.
     * @param phoneNumber : number of corresponding call.
     */
    void onContactItemClick(String phoneNumber, int position);

    /**
     * @breif Method used to set/ reset for a corresponding number.
     * @param phoneNumber : number which is needed to set / reset as favorite.
     * @param contactType : type of contact number.
     * @param position : index position of contact number.
     * @param view : view of the Image.
     */
    void onFavouriteItemClick(String phoneNumber, int contactType, int position, View view);

    /**
     * @brief onTouch listener
     * @param position : current position.
     */
    void onTouch(int position);

}

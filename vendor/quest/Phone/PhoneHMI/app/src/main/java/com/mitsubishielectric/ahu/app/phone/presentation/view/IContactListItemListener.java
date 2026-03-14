/**
 * @file        IContactListItemListener.java
 * @brief       Interface class used to communicate contact list item details.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.view.View;
import android.widget.RelativeLayout;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;

/**
 * @brief This is an interface class used to communicate contacts list item clicks to fragment.
 */
public interface IContactListItemListener {

    /**
     * @brief Method used for fetching the single contact entry detail based on index.
     * @param index : Index of the list item.
     * @return ContactEntry : Instance of ContactEntry.
     */
    ContactEntry getContactEntry(int index, String deviceId);

    /**
     * @brief Method used for getting contact list count.
     * @return int : Returns the contact list count.
     */
    int getContactsListCount();

    /**
     * @brief Method used to load fragment on contact item click.
     * @param position : position in the list.
     * @param deviceId : device id of the active phone.
     */
    void onItemClicked(int position, String deviceId);

    /**
     * @brief Method used to dial on favorite item click.
     * @param position : position in the list.
     */
    void onFavoriteItemClicked(int position);

    /**
     * @brief Method triggered when header item clicked.
     */
    void onHeaderItemClicked();

    /**
     * @brief Method used to load fragment on search list item click.
     * @param view : View of the clicked object.
     */
    void onSearchItemClicked(View view);

    /**
     * @brief Method used for fetching the single search entry detail based on index.
     * @param index : Index of the list item.
     * @return ContactEntry : Instance of ContactEntry.
     */
    ContactEntry getSearchData(int index);

    /**
     * @brief Method used to clear search results.
     */
    void onClearResultsButtonClicked();

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     * @param contactPosition : Represents the contact entry position.
     */
    void onSearchResultItemClicked(int listPosition, int contactPosition);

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

    /**
     * @brief Method used to set searchItemView
     * @param searchItemView : search view
     * @param mContactsListCount : contacts item count
     */
    void setSearchItemView(RelativeLayout searchItemView, int mContactsListCount);
}

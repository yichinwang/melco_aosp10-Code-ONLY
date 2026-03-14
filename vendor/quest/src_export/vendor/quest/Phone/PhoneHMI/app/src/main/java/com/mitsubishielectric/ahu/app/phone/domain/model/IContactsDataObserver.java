/**
 * @file        IContactsDataObserver.java
 * @brief       Observer Interface class for handling contacts list change status.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import java.util.List;

/**
 * @brief   This Interface class is used for notifying contact list change status to
 *          PhoneBookModel class.
 */
public interface IContactsDataObserver extends IPhoneBaseObserver {

    /**
     * @brief Method used for notifying contacts status changes.
     * @param deviceId : Represents the device id.
     * @param contactsListSize : Represents the contacts list size.
     */
    void notifyContactsListChanged(String deviceId, int contactsListSize);

    /**
     * @brief Method for notifying search finished status.
     * @param deviceId : Represents the device id.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
     * @param searchType : Represents the search type.
     */
    void notifySearchFinished(String deviceId, String searchText, int searchResultCount,
                              int searchType);

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    void notifyDownloadStateChanged(String deviceId, int downloadState);

    /**
     *@brief Method used to notify emergency number changes
     *@param  emergencyNumbers : Returns list of emergency/tow numbers.
     */
    void notifyEmergencyNumberChanged(List<String> emergencyNumbers);

}

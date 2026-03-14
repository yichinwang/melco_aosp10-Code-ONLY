/**
 * @file      IPersonalAccountPresenter.java
 * @brief     Interface presenter class for personal account.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vijay Anand R
 */


package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;

import java.util.ArrayList;

/**
 * @brief Interface used for the communication between presenter and views
 *
 */
public interface IPersonalAccountPresenter {

    /**
     * @brief Method used to set the last viewed tab id.
     * @param lastViewedTabId : Last viewed tab id.
     */
    void setLastViewedTab(int lastViewedTabId);

    /**
     * @brief Method used to set the last viewed screen id.
     * @param lastViewedScreenId : Last viewed screen id.
     */
    void setLastViewedScreen(int lastViewedScreenId);

    /**
     * @brief Method used to get the last viewed tab id.
     * @return int : return last viewed tab id.
     */
    int getLastViewedTab();

    /**
     * @brief Method used to get the last viewed screen id.
     * @return int : return last viewed screen id.
     */
    int getLastViewedScreen();

    /**
     * @brief This method is used to get stored phone data from personal account DB.
     */
    void getPersonalAccountPhoneData();

    /**
     * @brief This method is used update shortcut data to profile.
     * @param shortcutId : represents corresponding shortcut id.
     * @param isAdd : represents need to add/remove data from profile
     * @param favoriteContactData : represents the shortcut data
     */
    void updateShortcut(int shortcutId, boolean isAdd, FavoriteContactData favoriteContactData);

    /**
     * @brief This method is used to get stored phone data from personal account DB.
     * @return FavoriteContactData : represents shortcut data
     */
    ArrayList<FavoriteContactData> getPersonalAccountShortcutData();

    /**
     * @brief This method is used update widget size to profile.
     * @param shortcutId : represents corresponding shortcut id.
     * @param isAdd : represents need to add/remove data from profile
     * @param size : represents the widget size
     */
    void updateWidgetSize(int shortcutId, boolean isAdd, String size);

    /**
     * @brief This method is used get widget size from profile.
     * @param shortcutId : represents corresponding shortcut id.
     * @return String  : represents the widget size
     */
    String readWidgetSizeFromProfile(int shortcutId);

}

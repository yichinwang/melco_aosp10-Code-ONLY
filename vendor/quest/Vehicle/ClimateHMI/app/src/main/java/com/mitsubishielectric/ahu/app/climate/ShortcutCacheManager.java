/**
 * @file      ShortcutCacheManager.java
 * @brief     ShortcutCacheManager is to manage the saving of Shortcut data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merly D
 */

package com.mitsubishielectric.ahu.app.climate;

import static com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants.INVALID_VALUE;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.ArrayList;

/**
 * @brief Class to manage ShortcutCacheManager for Comfort Shortcuts
 */
public class ShortcutCacheManager {
    /**
     * Instance of SharedPreferences
     */
    private static final ShortcutCacheManager SHORTCUT_CACHE_MANAGER = new ShortcutCacheManager();
    /**
     * Instance of the LogUtil.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor
     */
    public ShortcutCacheManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
    }

    /**
     * @return ClimateSeatServiceInterfaceManager Service interface manager instance.
     * @brief Method for retrieving the singleton instance
       of ClimateSeatServiceInterfaceManager class.
     */
    public static ShortcutCacheManager getInstance() {
        return SHORTCUT_CACHE_MANAGER;
    }

    /**
     * @brief Method to save shortcut data to prefs
     * @param comfortShortcutListItem : Comfort shortcut list item
     */
    public void saveShortcutItem(ComfortShortcutListItem comfortShortcutListItem) {
        if (!ClimatePropertyPool.getInstance().getComfortShortcutListItems().isEmpty()) {
            ArrayList<ComfortShortcutListItem> comfortShortcutListItemList =
                    ClimatePropertyPool.getInstance().getComfortShortcutListItems();
            int index = INVALID_VALUE;
            for (ComfortShortcutListItem shortcutListItem : comfortShortcutListItemList) {
                if (shortcutListItem.getComfortId() == comfortShortcutListItem.getComfortId()) {
                    index = comfortShortcutListItemList.indexOf(shortcutListItem);
                }
            }
            if (index != INVALID_VALUE) {
                comfortShortcutListItemList.set(index, comfortShortcutListItem);
            }
            ClimatePropertyPool.getInstance().setComfortShortcutList(comfortShortcutListItemList);
        }
    }

    /**
     * @param widgetId : Shortcut widget Id
     * @brief Method to delete map data
     */
    public void deleteSavedShortcut(int widgetId) {
        if (!ClimatePropertyPool.getInstance().getComfortShortcutListItems().isEmpty()) {
            ArrayList<ComfortShortcutListItem> comfortShortcutListItemList =
                    ClimatePropertyPool.getInstance().getComfortShortcutListItems();
            for (ComfortShortcutListItem comfortShortcutListItem : comfortShortcutListItemList) {
                if (comfortShortcutListItem.getComfortShortcutId() == widgetId) {
                    comfortShortcutListItem.setComfortShortcutId(INVALID_VALUE);
                }
            }
            ClimatePropertyPool.getInstance().setComfortShortcutList(comfortShortcutListItemList);
        }
    }

    /**
     * @param comfortShortcutListItems : List of Shortcut items
     * @brief Method to update the shortcut list to Property pool
     */
    public void saveShortcutList(ArrayList<ComfortShortcutListItem> comfortShortcutListItems) {
        ClimatePropertyPool.getInstance().setComfortShortcutList(comfortShortcutListItems);
    }

    /**
     * @return comfortShortcutListItems : List of Shortcut items
     * @brief Method to get the shortcut list from Property pool
     */
    public ArrayList<ComfortShortcutListItem> getComfortShortcutList() {
        return ClimatePropertyPool.getInstance().getComfortShortcutListItems();
    }
}
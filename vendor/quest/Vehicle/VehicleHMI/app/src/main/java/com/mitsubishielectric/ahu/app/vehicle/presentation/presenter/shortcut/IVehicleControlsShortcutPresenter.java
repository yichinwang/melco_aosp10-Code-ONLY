
/**
 * @file        VehicleControlsShortcutActivity.java
 * @brief       This file contains controls shortcut selection and it's action
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.shortcut;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;

public interface IVehicleControlsShortcutPresenter {

    /**
     * @brief Interface for initializing Settings functionality.
     */
    void initialize(Context context);

    /**
     * @brief Method to load Shortcut control list items.
     *     Interface provided by VehicleControlsPresenter Class to load the Shortcut control list item.
     */
    void loadShortcutControlsItemList(Context context);

    /**
     * @brief Method to add new shortcut to the list.
     * @param item : ShortcutControlListItem item.
     */
    void addShortcut(ShortcutControlListItem item);

    /**
     * @brief Method to add new shortcut to the list.
     * @param conrolId : Control Id of control Item.
     * @param widgetId : Widget Id of control Item
     */
    void saveShortCutOnClick(int conrolId, int widgetId);

    /**
     * @brief Method to add delete the shortcut ceated.
     * @param conrolId : Control Id of control Item.
     * @param widgetId : Widget Id of control Item
     */
    void deleteShortCut(int conrolId, int widgetId);

    /**
     * @brief Method to unbind service.
     */
    void unbindService();

    /**
     * @brief Method to subscribe back key press
     */
    void subscribeBackKeyPress();

    /**
     * @brief Method to unsubscribe back key press
     */
    void unSubscribeBackKeyPress();

    /**
     * @brief Method used to startobserver
     */
    void startObserver();

    /**
     * @brief Method used to stopobserver
     */
    void stopObserver();

    /**
     * @brief Method used to hard key back button press
     */
    void onBackButtonPressed();

    /**
     * @brief : This method is used to notify driver distraction.
     */
    void updateDdChangeInShortcut();

    /**
     * @brief : This method is used to show dd popup.
     * @param kind : Dd popup kind value.
     * @param value : Dd popup value.
     */
    void showDdPopupInShortcut(int kind, int value);

    /**
     * @brief : This method is used to close dd popup.
     * @param kind : Dd popup kind value.
     * @param value : Dd popup value.
     */
    void dismissDdPopupInShortcut(int kind, int value);

    /**
     * @brief : This method is used to close dd popup.
     */
    void closeDdPopupInShortcut();

    /**
     * @brief Method to get status of kind
     * @param propertyId : Control option id.
     */
    int getStatus(int propertyId);
}
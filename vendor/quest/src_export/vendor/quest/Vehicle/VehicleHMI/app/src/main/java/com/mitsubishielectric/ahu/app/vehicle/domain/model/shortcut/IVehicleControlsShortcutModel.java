/**
 * @file        IVehicleControlsShortcutModel.java
 * @brief       To notify interfaces for VehicleControlsShortcutModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;

import java.util.ArrayList;

public interface IVehicleControlsShortcutModel {
    /**
     * @brief Method to get the ShortcutControls list.
     * @return ShortcutControlListItem : List of Shortcut Controls item.
     */
    ArrayList<ShortcutControlListItem> getShortcutControlItemsList(Context context);

    /**
     * @brief Method to initialize the Vehicle service
     * @param context : Reference to the Context.
     */
    void initializeService(Context context);

    /**
     * @brief Method to unbind the Vehicle service
     */
    void unbindService();

    /**
     * @breif Interface to be invoked when Vsm Service is Connected.
     */
    void onControlServiceConnected();

    /**
     * @breif Interface to be invoked when Vsm Service is Connected.
     */
    void onControlServiceConnected(Context context);

    /**
     * @brief Method to subscribe back key press
     */
    void subscribeBackKeyPress();

    /**
     * @brief Method to unsubscribe back key press
     */
    void unSubscribeBackKeyPress();

    /**
     * @breif Interface to be invoked when ExternalKey is Connected.
     */
    void onExternalKeyServiceConnected();

    /**
     * @brief Method to startobserver
     */
    void startObserver();

    /**
     * @brief Method to stopobserver
     */
    void stopObserver();

    /**
     * @brief Method to back button press
     */
    void onBackButtonPressed();


    /**
     * @breif Interface to be invoked on saving a short cut.
     */
    void saveShortCuts(int controlId, int widgetId);

    /**
     * @breif Interface to be invoked on deleting a shortcut.
     */
    void deleteShortCuts(int controlId, int widgetId);

    /**
     * @brief : This method is used to trigger dd popup.
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    void showDdPopupInshortcut(int kind, int value);

    /**
     * @brief : This method is used to close dd popup.
     * @param kind : Dd popup kind.
     * @param value : Dd popup value.
     */
    void dismissDdPopupInShortcut(int kind, int value);

    /**
     * @brief Method to get status of kind
     * @param propertyId : Control option id.
     */
    int getStatus(int propertyId);
}

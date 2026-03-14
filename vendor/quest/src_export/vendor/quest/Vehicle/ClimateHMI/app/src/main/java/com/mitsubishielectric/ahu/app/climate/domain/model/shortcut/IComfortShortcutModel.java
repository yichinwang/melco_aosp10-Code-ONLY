/**
 * @file       IComfortWidgetDetailsModel.java
 * @brief      IComfortWidgetDetailsModel class to provide the structure for the model class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.shortcut;

import android.content.Context;

import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;

import java.util.List;

/**
 * @brief Class to provide the structure for the model class.
 */
public interface IComfortShortcutModel {

    /**
     * @brief Method to initialize the Comfort service
     * @param context : Reference to the Context.
     */
    void initializeService(Context context);

    /**
     * @breif Method to save the comfort shortCut.
     */
    void saveComfortShortCut(int comfortId, int shortCutId);

    /**
     * @breif Method to get the current status all driver properties.
     */
    void getAllCurrentStatus();

    /**
     * @breif Method to get the current status all driver properties.
     */
    String getScreenTitle();

    /**
     * @breif Method to save the comfort shortCut.
     */
    void unbindService();

    /**
     * @breif Interface to be invoked when Comfort Service is Connected.
     */
    void onComfortServiceConnected();

    /**
     * @breif Method to subscribe back button.
     */
    void subscribeBackButtonHk();

    /**
     * @breif Method to unsubscribe back button.
     */
    void unSubscribeBackButtonHk();

    /**
     * @breif Method to get the comfort shortcut list.
     */
    List<ComfortShortcutListItem> getComfortShortcutItems();

    /**
     * @breif Method to click back buttun.
     */
    void onBackButtonPressed();

    /**
     * Method for get driver distraction
     */
    boolean getDriverDistractionStatus();

    /**
     * @brief Interface to notify start of climate property observation.
     */
    void startObserving();

    /**
     * @brief Interface to notify stop of climate property observation.
     */
    void stopObserving();

    /**
     * Method to set current screen
     * @param screenVisible : visibility of Screen.
     */
    void setShortcutScreenVisible(boolean screenVisible);
}

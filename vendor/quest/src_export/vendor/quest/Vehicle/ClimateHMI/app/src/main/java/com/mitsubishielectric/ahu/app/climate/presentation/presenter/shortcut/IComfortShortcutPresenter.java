package com.mitsubishielectric.ahu.app.climate.presentation.presenter.shortcut;

import android.content.Context;

import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;

import java.util.List;

public interface IComfortShortcutPresenter {

    /**
     * @brief Interface for initializing Settings functionality.
     */
    void initialize(Context context);

    /**
     * @brief Method to get all the Comfort Shortcut Items.
     */
    List<ComfortShortcutListItem> getComfortShortcutItems();

    /**
     * @brief Method to add new shortcut to the list.
     * @param comfortId : Control Id of control Item.
     * @param widgetId : Widget Id of control Item
     */
    void saveComfortShortCutOnClick(int comfortId, int widgetId);

    /**
     * @brief Method to initialise all properties.
     */
    void getAllInitialProperty();

    /**
     * @brief Method to update title based on available properties.
     * @return Title string
     */
    String getScreenTitle();

    /**
     * @brief Method to unbind service.
     */
    void unbindService();

    /**
     * @brief Method to load Comfort Shortcuts.
     */
    void loadComfortShortcuts();

    /**
     * @brief Method to subscribe Back Button Hk.
     */
    void subscribeBackButtonHk();

    /**
     * @brief Method to unsubscribe Back Button Hk.
     */
    void unSubscribeBackButtonHk();

    /**
     * @brief Method to start Observable.
     */
    void startObserver();

    /**
     * @brief Method to stop Observable.
     */
    void stopObserver();

    /**
     * @brief Method update back button action.
     */
    void onBackButtonPressed();


    /**
     * Method for driver distraction
     */
    boolean getDriverDistractionStatus();

    /**
     * Method to notify driver distraction
     */
    void notifyDriverDistraction();

    /**
     * @brief Method to register the observer.
     */
    void registerObserver();

    /**
     * @breif Method to unregister observer.
     */
    void unRegisterObserver();

    /**
     * Method to set current screen
     * @param screenVisible :screenVisible
     */
    void setShortcutScreenVisible(boolean screenVisible);

}

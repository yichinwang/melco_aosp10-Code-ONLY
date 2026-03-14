/**
 * @file       ComfortShortcutPresenter.java
 * @brief      ComfortShortcutPresenter class manage the communication between the view and model class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.shortcut;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.shortcut.ComfortShortcutModel;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.ComfortShortcutListItem;
import com.mitsubishielectric.ahu.app.climate.presentation.view.shortcut.IComfortShortcutView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Class to handle the communication between the view and model class.
 */
public class ComfortShortcutPresenter implements IComfortShortcutPresenter {

    /**
     * Instance for the IComfortShortcutView.
     */
    private IComfortShortcutView mComfortShortcutView;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of the Context.
     */
    private Context mContext;

    /**
     * Reference to list of Shortcut Comfort items.
     */
    private ArrayList<ComfortShortcutListItem> mComfortShortcutListItems = new ArrayList<>();

    /**
     * Instance of VehicleControlsShortcutModel.
     */
    private ComfortShortcutModel mComfortShortcutModel;

    /**
     * @brief Constructor method
     */
    public ComfortShortcutPresenter(IComfortShortcutView comfortShortcutView) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(Constants.COMFORT_LOGGER_ID);
        mComfortShortcutView = comfortShortcutView;
        mComfortShortcutModel = new ComfortShortcutModel();
        mComfortShortcutModel.addComfortShortcutPresenter(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface for initializing Settings functionality.
     * @param context : Current Context
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mComfortShortcutModel.initializeService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get all the passenger initial property.
     */
    @Override
    public List<ComfortShortcutListItem> getComfortShortcutItems() {
        TraceLog.entryLog();
        if (mComfortShortcutListItems != null && mComfortShortcutListItems.size() == 0) {
            mComfortShortcutListItems = mComfortShortcutModel.getComfortShortcutItems();
            TraceLog.log(Log.INFO, Constants.TAG, "Vehicle Control list items size "
                    + mComfortShortcutListItems.size());
            mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_LIST_ITEM,
                    "Vehicle Control list items size " + mComfortShortcutListItems.size());
        }
        List<ComfortShortcutListItem> comfortShortcutListItems = mComfortShortcutListItems;
        TraceLog.exitLog();
        return comfortShortcutListItems;
    }

    /**
     * @brief Method to set comfortId and widgetId of shortCuts
     * @param comfortId controlId of comfortItems
     * @param widgetId  widgetId of added shortCut
     */
    @Override
    public void saveComfortShortCutOnClick(int comfortId, int widgetId) {
        mComfortShortcutModel.saveComfortShortCut(comfortId, widgetId);
    }


    /**
     * @brief Method to get all the passenger initial property.
     */
    @Override
    public void getAllInitialProperty() {
        TraceLog.entryLog();
        mComfortShortcutModel.getAllCurrentStatus();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to set comfortId and widgetId of shortCuts
     * @param comfortId controlId of comfortItems
     * @return int : widget Id of item with given comfort Id.
     */
    public int getCurrentComfortStatus(int comfortId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mComfortShortcutModel.getCurrentComfortStatus(comfortId);
    }

    /**
     * @brief Method to update title based on available properties.
     * @return Title string
     */
    @Override
    public String getScreenTitle() {
        return mComfortShortcutModel.getScreenTitle();
    }

    /**
     * @brief Method to load Comfort Shortcuts.
     */
    @Override
    public void loadComfortShortcuts() {
        TraceLog.entryLog();
        if (mComfortShortcutListItems != null && mComfortShortcutListItems.size() == 0) {
            mComfortShortcutListItems = mComfortShortcutModel.getComfortShortcutItems();
            TraceLog.log(Log.INFO, Constants.TAG, "Vehicle Comfort list items size "
                    + mComfortShortcutListItems.size());
            mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_PRESENTER,
                    "Vehicle Comfort list items size " + mComfortShortcutListItems.size());

        }
        mComfortShortcutView.updateComfortList(mComfortShortcutListItems);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe Back Button Hk.
     */
    @Override
    public void subscribeBackButtonHk() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_PRESENTER_SUBSCRIBED_BACK_HK);
        mComfortShortcutModel.subscribeBackButtonHk();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe Back Button Hk.
     */
    @Override
    public void unSubscribeBackButtonHk() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_PRESENTER_UNSUBSCRIBED_BACK_HK);
        mComfortShortcutModel.unSubscribeBackButtonHk();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register observers.
     */
    @Override
    public void startObserver() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_PRESENTER_START_OBSERVER);
        mComfortShortcutModel.startObserving();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister observers.
     */
    @Override
    public void stopObserver() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_PRESENTER_STOP_OBSERVER);
        mComfortShortcutModel.stopObserving();
        TraceLog.exitLog();
    }

    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        mLoggerInstance.info(Constants.LOG_CLIMATE_SHORTCUT_PRESENTER_BACK_BUTTON_CLICKED);
        mComfortShortcutView.onBackButtonPressed();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get driver distraction status
     */
    @Override
    public boolean getDriverDistractionStatus() {
        return mComfortShortcutModel.getDriverDistractionStatus();
    }

    /**
     * @brief Method to notify driver distraction status
     */
    @Override
    public void notifyDriverDistraction() {
        mComfortShortcutView.notifyDriverDistraction();
    }

    /**
     * for registering observer
     */
    @Override
    public void registerObserver() {
        mComfortShortcutModel.startObserving();
    }

    /**
     * for unregistering observer
     */
    @Override
    public void unRegisterObserver() {
        mComfortShortcutModel.stopObserving();

    }

    /**
     * Method to set current screen
     * @param screenVisible : screenVisible
     */
    @Override
    public void setShortcutScreenVisible(boolean screenVisible) {
        mComfortShortcutModel.setShortcutScreenVisible(screenVisible);
    }

    /**
     * @brief Method to unbind service.
     */
    @Override
    public void unbindService() {
        TraceLog.entryLog();
        mComfortShortcutModel.unbindService();
        TraceLog.exitLog();
    }
}
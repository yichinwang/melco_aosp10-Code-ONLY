/**
 * @file        VehicleControlsShortcutActivity.java
 * @brief       This file contains controls shortcut selection and it's action
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.shortcut;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut.IVehicleShortcutControlsModelNotify;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut.VehicleControlsShortcutModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.IVehicleControlsShortcutView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.shortcut.ShortcutControlListItem;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

public class VehicleControlsShortcutPresenter implements
        IVehicleControlsShortcutPresenter, IVehicleShortcutControlsModelNotify {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of VehicleControlsShortcutView interface.
     */
    private IVehicleControlsShortcutView mVehicleControlsShortcutView;

    /**
     * Instance of VehicleControlsShortcutModel.
     */
    private VehicleControlsShortcutModel mVehicleControlsShortcutModel;

    /**
     * Reference to list of Shortcut Control items.
     */
    private ArrayList<ShortcutControlListItem> mShortcutControlItems = new ArrayList<>();

    /**
     * @brief Constructor method
     * @param vehicleControlsShortcutView instance of VehicleControlsShortcutFragment
     */
    public VehicleControlsShortcutPresenter(IVehicleControlsShortcutView vehicleControlsShortcutView) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        this.mVehicleControlsShortcutView = vehicleControlsShortcutView;
        mVehicleControlsShortcutModel = new VehicleControlsShortcutModel();
        addControlsShortcutPresenter();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add controls shortcut.
     */
    private void addControlsShortcutPresenter() {
        mVehicleControlsShortcutModel.addControlsShortcutPresenter(this,
                this);
    }

    /**
     * @brief Method for initializing Settings functionality.
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mVehicleControlsShortcutModel.initializeService(context);
        TraceLog.exitLog();
    }



    @Override
    public void loadShortcutControlsItemList(Context context) {
        TraceLog.entryLog();
        if (mShortcutControlItems != null && mShortcutControlItems.size() == 0 && context != null) {
            mShortcutControlItems = mVehicleControlsShortcutModel.getShortcutControlItemsList(context);
            TraceLog.log("VCShortContrl",  "Vehicle Control list items size "
                    + mShortcutControlItems.size());
        }
        mVehicleControlsShortcutView.updateControlsList(mShortcutControlItems);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add new shortcut to the list.
     * @param item : ShortcutControlListItem item.
     */
    @Override
    public void addShortcut(ShortcutControlListItem item) {
        if (mShortcutControlItems != null && item != null) {
            for (int i = 0; i < mShortcutControlItems.size(); i++) {
                if (mShortcutControlItems.get(i).equals(item)) {
                    mShortcutControlItems.get(i).setSelected(item.isSelected());
                }
            }
        }
    }

    /**
     * @brief Method to be invoked on control item click.
     * @param conrolId ControlID of control Item
     * @param widgetId widgetId of item added as short cut
     */
    @Override
    public void saveShortCutOnClick(int conrolId, int widgetId) {
        mVehicleControlsShortcutModel.saveShortCuts(conrolId, widgetId);
    }

    /**
     * @brief Method to be invoked on deleting a short cut.
     * @param conrolId ControlID of control Item
     * @param widgetId widgetId of item added as short cut
     */
    @Override
    public void deleteShortCut(int conrolId, int widgetId) {
        mVehicleControlsShortcutModel.deleteShortCuts(conrolId, widgetId);
    }

    /**
     * @brief Method to add delete the shortcut ceated.
     */
    @Override
    public void unbindService() {
        TraceLog.entryLog();
        mVehicleControlsShortcutModel.unbindService();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe back key press
     */
    public void subscribeBackKeyPress() {
        mVehicleControlsShortcutModel.subscribeBackKeyPress();
    }

    /**
     * @brief Method to unsubscribe back key press
     */
    public void unSubscribeBackKeyPress() {
        mVehicleControlsShortcutModel.unSubscribeBackKeyPress();
    }

    /**
     * @brief Method used to startobserver
     */
    public void startObserver() {
        TraceLog.entryLog();
        mVehicleControlsShortcutModel.startObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to stopobserver
     */
    public void stopObserver() {
        TraceLog.entryLog();
        mVehicleControlsShortcutModel.stopObserver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to hard key back button press
     */
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        mVehicleControlsShortcutView.onBackButtonPressed();
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to notify the dd change.
     */
    @Override
    public void updateDdChangeInShortcut() {
        TraceLog.entryLog();
        if (null != mVehicleControlsShortcutView) {
            mVehicleControlsShortcutView.updateDdChangeInShortcut();
        } else {
            TraceLog.log(Log.INFO,
                    "VehicleControlshortcutPresenter:", "mVehicleControlsShortcutView is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : This method is used to show dd popup.
     * @param kind : Dd popup kind value.
     * @param value : Dd popup value.
     */
    @Override
    public void showDdPopupInShortcut(int kind, int value) {
        if (null != mVehicleControlsShortcutModel) {
            mVehicleControlsShortcutModel.showDdPopupInshortcut(kind, value);
        }
    }

    /**
     * @brief : This method is used to close dd popup.
     * @param kind : Dd popup kind value.
     * @param value : Dd popup value.
     */
    @Override
    public void dismissDdPopupInShortcut(int kind, int value) {
        if (null != mVehicleControlsShortcutModel) {
            mVehicleControlsShortcutModel.dismissDdPopupInShortcut(kind, value);
        }
    }

    /**
     * @brief : This method is for clode dd popup.
     */
    @Override
    public void closeDdPopupInShortcut() {
        if (null != mVehicleControlsShortcutView) {
            mVehicleControlsShortcutView.actionOnDdPopupclose();
        }
    }

    /**
     * @brief Method to get control list items
     */
    public ArrayList<ShortcutControlListItem> getShortcutControlItems(Context context) {
        if (mShortcutControlItems != null && mShortcutControlItems.size() == 0) {
            mShortcutControlItems = mVehicleControlsShortcutModel.getShortcutControlItemsList(context);
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Vehicle Control list items size "
                    + mShortcutControlItems.size());
        }
        ArrayList<ShortcutControlListItem> shortcutControlListItems = mShortcutControlItems;
        return shortcutControlListItems;
    }

    /**
     * @brief Method to notify ExternalInputKey event to view.
     * @param externalInputKeyValue : external Input Key Value.
     */
    @Override
    public void onExternalInputKeyObserved(int externalInputKeyValue) {
        TraceLog.entryLog();
        if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER) {
            mVehicleControlsShortcutView.onTuneKnobEnterPressed();
        } else if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION) {
            mVehicleControlsShortcutView.onTuneKnobRightScroll();
        } else if (externalInputKeyValue == VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION) {
            mVehicleControlsShortcutView.onTuneKnobLeftScroll();
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "VehicleControlShortcutPresenter-"
                    + "Invalid External input key");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get status of kind
     * @param propertyId : Control option id.
     */
    @Override
    public int getStatus(int propertyId) {
        TraceLog.entryLog();
        int value = mVehicleControlsShortcutModel.getStatus(propertyId);
        TraceLog.exitLog();
        return value;
    }
}
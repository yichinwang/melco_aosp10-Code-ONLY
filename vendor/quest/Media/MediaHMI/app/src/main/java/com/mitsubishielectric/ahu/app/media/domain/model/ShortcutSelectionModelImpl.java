/**
 * @file       ShortcutSelectionModelImpl.java
 * @brief      This file contains implementation of IShortcutSelectionModel class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.domain.model;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IShortcutSelectionPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This class contains implementation of for IShortcutSelectionModel class
 */
public class ShortcutSelectionModelImpl extends MediaBaseModelImpl implements IShortcutSelectionModel {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store object of IShortcutSelectionPresenter
     */
    private IShortcutSelectionPresenter mSourceSelectionPresenter;

    /**
     * @brief SourceSelectionModelImpl constructor
     * @param shortcutSelectionPresenter : object of IShortcutSelectionPresenter
     */
    public ShortcutSelectionModelImpl(IShortcutSelectionPresenter shortcutSelectionPresenter) {
        mSourceSelectionPresenter = shortcutSelectionPresenter;
        //Initialize media base model class
        initBaseModel(mSourceSelectionPresenter);
        //Register the event(s) to be observed
        TraceLog.log(Log.INFO, TAG, "Events add start");
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT);
        TraceLog.log(Log.INFO, TAG, "Events add complete");
    }

    /**
     * @brief Method to add new shortcut to the list.
     * @param shortcutId : unique id of the shortcut.
     * @param serviceType : service type.
     * @param widgetSize : widgetSize.
     */
    @Override
    public void addShortcut(String shortcutId, int serviceType, String widgetSize) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "shortcutId = [" + shortcutId + "], serviceType = [" + serviceType + "]");
        getServiceInterfaceManager().getMediaHmiServiceInterface()
                .addShortcut(shortcutId, serviceType, widgetSize);
        TraceLog.entryLog();
    }

    /**
     * @brief Method to remove shortcut.
     * @param shortcutId : unique shortcut id
     */
    @Override
    public void removeShortcut(String shortcutId) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "shortcutId = [" + shortcutId + "]");
        getServiceInterfaceManager().getMediaHmiServiceInterface()
                .removeShortcut(shortcutId);
        TraceLog.entryLog();
    }

    /**
     * @brief Method to get the list of shortcuts for media.
     * @return list if added shortcuts.
     */
    @Override
    public List<ShortcutData> getShortcuts() {
        TraceLog.entryLog();
        TraceLog.log(TAG, "getShortcuts() called");
        TraceLog.entryLog();
        return getServiceInterfaceManager().getMediaHmiServiceInterface()
                .getShortcuts();
    }

    /**
     * @brief Method for handling the service events
     * @param event : service event id.
     * @param data : service event data.
     */
    @Override
    public void notifyEvent(int event, Object data) {
        if (event == MediaConstants.ServiceEvent.AIDL_NOTIFY_DEVICE_CONNECT) {
            mSourceSelectionPresenter.onNotifyDeviceConnection((DeviceConnectionInfo) data);
        } else {
            super.notifyEvent(event, data);
        }
    }
}

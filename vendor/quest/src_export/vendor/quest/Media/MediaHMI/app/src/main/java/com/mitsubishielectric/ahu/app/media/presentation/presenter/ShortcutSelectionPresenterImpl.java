/**
 * @file       ShortcutSelectionPresenterImpl.java
 * @brief      This file contains implementation of ShortcutSelectionPresenterImpl class
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.domain.model.IShortcutSelectionModel;
import com.mitsubishielectric.ahu.app.media.domain.model.ShortcutSelectionModelImpl;

import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This class contains implementation of for ShortcutSelectionPresenterImpl class
 */
public class ShortcutSelectionPresenterImpl extends MediaBasePresenterImpl implements IShortcutSelectionPresenter {

    /**
     * variable to store object of ISourceSelectionModel
     */
    private IShortcutSelectionModel mIShortcutSelectionModel;

    /**
     * variable store object of IMediaBaseView
     */
    private IMediaBaseView mShortcutSelectionView;

    /**
     * @brief SourceSelectionPresenterImpl constructor
     * @param mediaBaseView : object of ISourceSelectionView
     */
    public ShortcutSelectionPresenterImpl(IMediaBaseView mediaBaseView) {
        mShortcutSelectionView = mediaBaseView;
        mIShortcutSelectionModel = new ShortcutSelectionModelImpl(this);
        //Initialize media base presenter class
        initBasePresenter(mediaBaseView, mIShortcutSelectionModel);
    }


    /**
     * @brief Method to switch playing source to another one.
     * @param sourceType : Source type.
     */
    @Override
    public void switchSource(int sourceType) {
        mIShortcutSelectionModel.switchSource(sourceType);
    }

    /**
     * @brief Method to get the source order in source bank.
     * @return list of available sources.
     */
    @Override
    public int[] getSourceOrder() {
        return mIShortcutSelectionModel.getSourceOrder();
    }

    /**
     * @brief Method to add a new shortcut to the database for future use.
     * @param shortcutId  : unique id of the shortcut.
     * @param serviceType : service type.
     * @param widgetSize : widgetSize.
     */
    @Override
    public void addShortcut(String shortcutId, int serviceType, String widgetSize) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "shortcutId = [" + shortcutId + "], serviceType = [" + serviceType + "]");
        mIShortcutSelectionModel.addShortcut(shortcutId, serviceType, widgetSize);
        TraceLog.entryLog();
    }

    /**
     * @brief Method to remove already existing shortcut from the list.
     * @param shortcutId : unique shortcut id
     */
    @Override
    public void removeShortcut(String shortcutId) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "shortcutId = [" + shortcutId + "]");
        mIShortcutSelectionModel.removeShortcut(shortcutId);
        TraceLog.entryLog();
    }

    /**
     * @brief Method to get available shortcuts from the list.
     * @return list of available shortcuts.
     */
    @Nullable
    @Override
    public List<ShortcutData> getShortcuts() {
        TraceLog.entryLog();
        TraceLog.log(TAG, "getShortcuts() called");
        TraceLog.entryLog();
        return mIShortcutSelectionModel.getShortcuts();
    }

    /**
     * @brief Method to notify device connection status
     * @param deviceConnectInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        mShortcutSelectionView.onNotifyDeviceConnection(deviceConnectInfo);
        TraceLog.exitLog();
    }
}

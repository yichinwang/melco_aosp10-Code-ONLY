/**
 * @file      RadioBrowseModelImpl.java
 * @brief     This file contains the radio browse model implementation
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowsePresenter;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Implementation for RadioBrowseModelImpl class.
 *        RadioBrowseModelImpl contains the implementations required radio browse model.
 */
public class RadioBrowseModelImpl extends MediaBaseModelImpl implements IRadioBrowseModel {

    /**
     * variable to store object of IRadioBrowsePresenter.
     */
    private IRadioBrowsePresenter mIRadioBrowsePresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief RadioBrowseModelImpl constructor.
     * @param radioBrowsePresenter : object of IRadioBrowsePresenter.
     */
    public RadioBrowseModelImpl(IRadioBrowsePresenter radioBrowsePresenter) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mIRadioBrowsePresenter = radioBrowsePresenter;
        initBaseModel(mIRadioBrowsePresenter);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle notification from service
     * @param event : service event id
     * @param data : service event data
     */
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_MODEL_HMI_EVENT, event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_CHANGE_WAVE_BAND:
                TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_CHANGE_WAVE_BAND");
                mIRadioBrowsePresenter.onWaveBandChanged((SourceStateInfo) data);
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }
}

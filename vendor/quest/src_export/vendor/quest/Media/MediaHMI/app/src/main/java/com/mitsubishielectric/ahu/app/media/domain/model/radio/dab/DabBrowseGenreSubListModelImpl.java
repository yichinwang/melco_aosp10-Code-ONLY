
/**
 * @file        DabBrowseGenreSubListModelImpl.java
 * @brief       This file contains the Genre SubList model implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

/**
 * @brief Implementation for DabBrowseGenreSubListModelImpl class.
 *        It contains the implementations required Genre Sub List Model.
 */
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.IDabBrowseGenreSubListPresenter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

public class DabBrowseGenreSubListModelImpl extends MediaBaseModelImpl
        implements IDabBrowseGenreSubListModel {

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable used to store object of IDabBrowseGenreSubListPresenter.
     */
    private IDabBrowseGenreSubListPresenter mDabBrowseGenreSubListPresenter;

    /**
     * @brief DabBrowseGenreSubListModelImpl constructor.
     * @param dabBrowseGenreSubListPresenter :Object of IDabBrowseGenreSubListPresenter.
     */
    public DabBrowseGenreSubListModelImpl(IDabBrowseGenreSubListPresenter dabBrowseGenreSubListPresenter) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mDabBrowseGenreSubListPresenter = dabBrowseGenreSubListPresenter;
        // Register hmi events here
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_STATION_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE);
        observeEvent(MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle notification from service.
     * @param event : hmi event id.
     * @param data : hmi event data.
     */
    @SuppressWarnings("unchecked")
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "hmi event: " + event);
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_MODEL_HMI_EVENT, event);
        switch (event) {

            case MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_STATION_LIST:
                mDabBrowseGenreSubListPresenter.onUpdateStationList((int) data);
                TraceLog.log(Log.INFO, TAG,
                        "Received AIDL_NOTIFY_UPDATE_STATION_LIST : data" + data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST:
                mDabBrowseGenreSubListPresenter.onNotifyRequestStationList((List<StationInfo>) data);
                TraceLog.log(Log.INFO, TAG,
                        "AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST:size"
                                + ((List<StationInfo>) data).size());
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE:
                mDabBrowseGenreSubListPresenter.onNotifyRequestStationListComplete((int) data);
                TraceLog.log(Log.INFO, TAG,
                        "AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE : data" + data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE:
                mDabBrowseGenreSubListPresenter.onCurrentStationChanged((StationInfo) data);
                TraceLog.log(Log.INFO, TAG, "AIDL_NOTIFY_STATION_CHANGE :  Value" + data);
                break;
            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event not handled");
                super.notifyEvent(event, data);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for requesting station list.
     * @param  band     : Band Id.
     * @param  index    : index.
     * @param  size     : size.
     */
    @Override
    public void requestGetStationList(int band, int index, int size, int sortMode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "band" + band + "size" + size + "size" + size);
        getRadioHmiServiceInterface().requestGetStationList(band, index, size, sortMode);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set the station list of selected genre
     * @param  band        : Band Id.
     * @param  ptyList     : Genre List.
     * @return Int         : Response value.
     */
    @Override
    public int setFilteredStationListByPty(int band, List<PtyInfo> ptyList) {
        return getRadioHmiServiceInterface().setFilteredStationListByPty(band, ptyList);
    }

    /**
     * @brief Method to get the selected genre
     * @return : List  of PtyInfo
     */
    @Override
    public List<PtyInfo> getPtyListForStationList() {
        return getRadioHmiData().getPtyListForGenre();
    }
}

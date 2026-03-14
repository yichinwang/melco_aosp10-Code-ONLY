/**
 * @file       DabBrowseEnsembleSubListModeImpl.java
 * @brief      This file contains the Ensemble SubList model implementation
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Roshan K
 */

package com.mitsubishielectric.ahu.app.media.domain.model.radio.dab;

import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaBaseModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.IDabBrowseEnsembleSubListPresenter;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation for DabBrowseEnsembleSubListModeImpl class.
 *        It contains the implementations required Ensemble Sub List Model.
 */
public class DabBrowseEnsembleSubListModeImpl extends MediaBaseModelImpl
        implements IDabBrowseEnsembleSubListModel {

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable used to store object of IDabBrowseEnsembleSubListPresenter.
     */
    private IDabBrowseEnsembleSubListPresenter mDabBrowseEnsembleSubListPresenter;

    /**
     * @brief DabBrowseGenreSubListModelImpl constructor.
     * @param dabBrowseEnsembleSubListPresenter :Object of IDabBrowseEnsembleSubListPresenter.
     */
    public DabBrowseEnsembleSubListModeImpl(IDabBrowseEnsembleSubListPresenter dabBrowseEnsembleSubListPresenter) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mDabBrowseEnsembleSubListPresenter = dabBrowseEnsembleSubListPresenter;
        initBaseModel(mDabBrowseEnsembleSubListPresenter);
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
    @Override
    public void notifyEvent(int event, Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, TAG, "hmi event: " + event);
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_MODEL_HMI_EVENT, event);
        switch (event) {
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_UPDATE_STATION_LIST:
                mDabBrowseEnsembleSubListPresenter.onUpdateStationList((int) data);
                TraceLog.log(Log.INFO, TAG,
                        "Received AIDL_NOTIFY_UPDATE_STATION_LIST : Ensemble List Size" + data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST:
                mDabBrowseEnsembleSubListPresenter.onNotifyRequestStationList((List<StationInfo>) data);
                TraceLog.log(Log.INFO, TAG,
                        "Received AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST : Ensemble list Size"
                        + ((List<StationInfo>) data).size());
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE:
                mDabBrowseEnsembleSubListPresenter.onNotifyRequestStationListComplete((int) data);
                TraceLog.log(Log.INFO, TAG,
                        "Received AIDL_NOTIFY_REQUEST_SCAN_STATION_LIST_COMPLETE : Value" + data);
                break;
            case MediaConstants.ServiceEvent.AIDL_NOTIFY_STATION_CHANGE:
                mDabBrowseEnsembleSubListPresenter.onCurrentStationChanged((StationInfo) data);
                TraceLog.log(Log.INFO, TAG,
                        "Received AIDL_NOTIFY_STATION_CHANGE : Value" + data);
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
        TraceLog.log(Log.INFO, TAG, "requestGetStationList :" + "band"
                + band + "size" + size + "size" + size);
        getRadioHmiServiceInterface().requestGetStationList(band, index, size, sortMode);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set the station list of selected ensemble.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble.
     * @return Int         : Response value.
     */
    @Override
    public int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles) {
        return getRadioHmiServiceInterface().setFilteredStationListByEnsemble(band, ensembles);
    }


    /**
     * @brief  Method to get the station list of selected ensemble.
     * @return List of EnsembleInfo as response value
     */
    @Override
    public List<EnsembleInfo> getEnsembleSubList() {
        return getRadioHmiData().getEnsembleSubList();
    }
}
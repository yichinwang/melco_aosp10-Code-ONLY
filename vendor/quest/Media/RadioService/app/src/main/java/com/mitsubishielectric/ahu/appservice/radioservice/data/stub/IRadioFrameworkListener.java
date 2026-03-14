/**
 * @file      IRadioFrameworkListener.java
 * @brief     This is the interface which contains all the callback listeners which is
 *            available in Radio FrameWork for different radio features.
 *            This class is keeping to verify features using stub in future.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;

import java.util.List;

/**
 * @brief Interface for the callbacks of the Radio FrameWork for different radio bands
 */
public interface IRadioFrameworkListener {

    /**
     * @brief  This method notified when program info for the current program has changed.
     * @param  stationInfo : current station details
     */
    void onCurrentProgramInfoChanged(StationInfo stationInfo);

    /**
     * @brief  This method notified when metadata is updated for the current program.
     * @param  metaInfo : current station metadata
     */
    void onMetadataChanged(MetaInfo metaInfo);

    /**
     * @brief  This method notified when a station that can be switched by alternative station
     *         can not be found
     */
    void onFailedServiceChanged();

    /**
     * @brief  This method notified whenever Tuner's status is updated, such as when seek, scan,etc.
     *         are requested to HAL or completed
     * @param  tunerStatus : tuner status change
     */
    void onTunerStateChanged(int tunerStatus);

    /**
     * @brief  This method notified when tune, seek, scan or step operation fails.
     * @param  result : cause of the failure
     * @param  selector : argument of tune that failed; null for seek, scan and step.
     */
    void onTuneFailed(int result, int selector);

    /**
     * @brief  This method notified for scan progress
     * @param  progress : scan progress status
     */
    void onScanProgress(int progress);

    /**
     * @brief  This method notified while the station list scanning is completed.
     */
    void onStationListUpdated();

    /**
     * @brief  This method notified when the station list is updated.
     * @param  stationList : updated station list.
     */
    void onStationListUpdatedItem(List<StationInfo> stationList);

    /**
     * @brief  This method notified when the antenna is connected or disconnected.
     * @param  connected : antenna connection status
     */
    void onAntennaStateChange(boolean connected);

    /**
     * @brief  This method notified when an error occurred while performing an asynchronous
     *         operation of when the hardware or system service experiences a problem.
     * @param  status : error types.
     */
    void onError(int status);

    /**
     * @brief  This method notified when a station that can be switched by the alternative
     *         station is found.
     */
    void onServiceChanged();
}

/**
 * @file      IRadioDiagEngModeNotifications.java
 * @brief     This is the interface which contains all the notifications which is
 *            related to engineering mode
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;

import java.util.List;

/**
 * @brief Interfaces for the notifications to Engineering Mode.
 */
public interface IRadioDiagEngModeNotifications {

    /**
     * @brief This function is notified as a response of
     *        IRadioServiceInterface.startDiagEngineeringMode. After this notification, I/F for
     *        each Diag system become activated.
     * @param result : mode start result.
     */
    void onModeStart(int result);

    /**
     * @brief This function is notified as a reseponse of
     *        IRadioServiceInterface.endDiagEngineeringMode. After this notification,
     *        I/F for each Diag system become disabled.
     * @param result : mode end result.
     */
    void onModeEnd(int result);

    /**
     * @brief FM reception quality notification. This function notifies the value responding for
     *        IRadioServiceInterface.requestGetSignalQualityFm().
     * @param signalQualityList : FM Reception Quality list.
     * @param sequenceNo : Sequence number.
     */
    void onSignalQualityFm(List<DiagFmSignalQuality> signalQualityList, int sequenceNo);

    /**
     * @brief AM Reception Quality notification. This function notifies the value responding for
     *        IRadioServiceInterface.requestGetSignalQualityAm().
     * @param signalQualityList : AM Reception Quality list.
     * @param sequenceNo : Sequence number.
     */
    void onSignalQualityAm(List<DiagAmSignalQuality> signalQualityList, int sequenceNo);

    /**
     * @brief DAB Reception Quality notification. This function notifies the value responding for
     *        IRadioServiceInterface.requestGetSignalQualityDab().
     * @param signalQualityList : DAB Reception Quality list.
     * @param sequenceNo : Sequence number.
     */
    void onSignalQualityDab(List<DiagDabSignalQuality> signalQualityList, int sequenceNo);

    /**
     * @brief Antena status notification. This function notifies the value responding for
     *        IRadioServiceInterface.requestGetAntennaStatus().
     * @param status : Antenna status list.
     * @param sequenceNo : Sequence number.
     */
    void onAntennaStatus(List<DiagAntennaStatus> status, int sequenceNo);

    /**
     * @brief This function notifies the value responding for
     *        IRadioServiceInterface.requestGetCurrentStation().
     * @param station : Current station info object.
     * @param sequenceNo : Sequence number.
     */
    void onCurrentStation(StationInfoForDiag station, int sequenceNo);

    /**
     * @brief This function notifies the value radio reception time.
     * @param data : DiagHistoricalData object.
     * @param sequenceNo : Sequence number.
     */
    void onRadioHistoricalData(List<DiagHistoricalData> data, int sequenceNo);

    /**
     * @brief Request result notification for Diag/Engineering mode.
     * @param result : Returns result success or failure.
     * @param typeRequest : Request type.
     */
    void onDiagRequestResult(int result, int typeRequest);

    /**
     * @brief This function is notified after Tuning processing is completed.
     * @param station : Current station info object.
     */
    void onTuneComplete(StationInfoForDiag station);

    /**
     * @brief This function is notified after step processing is completed.
     * @param station : Current station info object.
     */
    void onStepComplete(StationInfoForDiag station);

    /**
     * @brief Request result notification for Diag.
     * @param result : Seek result.
     * @param station : Current station info object.
     */
    void onSeekComplete(int result, StationInfoForDiag station);

    /**
     * @brief Device read notification.
     * @param result : Returns result success or failure.
     * @param length : Size of read data.
     * @param readData : Data read from device.
     */
    void onReadDevice(int result, int length, String readData);

    /**
     * @brief This function is notified after change band processing is completed.
     * @param station : Current station info object.
     */
    void onChangeBandComplete(StationInfoForDiag station);

    /**
     * @brief This is notified when the when the RadioService Tuner
     *        initialization sequence is complete.
     */
    void onRadioConnected();

    /**
     * @brief This is notified when the connection with RadioFramework
     *        is disconnected by LowMemoryKiller etc.
     */
    void onRadioDisconnected();

    /**
     * @brief  This method notified whenever Tuner's use status is updated
     * @param  list : tuner use status.
     */
    void onTunerUseStateChanged(List<TunerUseStatus> list);

    /**
     * @brief This callback is notified when vendor status changed.
     * @param type : vendor status type
     * @param params : vendor status params
     */
    void onVendorStatusChanged(int type, List<String> params);
}

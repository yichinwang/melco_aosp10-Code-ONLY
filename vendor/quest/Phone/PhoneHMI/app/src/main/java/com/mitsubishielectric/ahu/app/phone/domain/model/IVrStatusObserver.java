/**
 * @file        IVrStatusObserver.java
 * @brief       Interface between PhoneCallbackManagerModel and PhoneBaseModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Albin Gladious Jacob
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;

/**
 * @brief This interface class is used for communication between PhoneCallbackManagerModel
 *        and PhoneBaseModel.
 */
public interface IVrStatusObserver extends IPhoneBaseObserver {

    /**
     * @brief Method received when Voice Recognition status is changed.
     * @param vrStatus : Voice recognition status.1 if voice recognition starts else 0.
     */
    void voiceRecognitionStatusChanged(@PhoneHmiConstants.VoiceRecognition int vrStatus);
}

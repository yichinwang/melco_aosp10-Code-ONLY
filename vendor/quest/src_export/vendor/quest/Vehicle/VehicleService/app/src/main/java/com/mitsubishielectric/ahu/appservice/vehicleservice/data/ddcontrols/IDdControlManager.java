/**
 * @file        IDdControlManager.java
 * @brief       Interface implementation for DDControlManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

/**
 * @brief Interface implementation for DdControlManager class.
 */
public interface IDdControlManager {


    /**
     * @brief Method to get judgement state using judgementType.
     * @param judgementType : judgementType.
     * @return judgementType : EJudgmentType
     */
    ERestrictionState getJudgementState(EJudgmentType judgementType);

    /**
     * @brief Method to set binder of DDmService.
     * @param service : Binder instance of DDService.
     */
    void setDdBinder(IBinder service);

    /**
     * @brief This interface is used to subscribe for the dd value received.
     * @param ddServiceListener : Instance of IDdServiceListener.
     */
    void subscribeDdListener(IDdServiceListener ddServiceListener);

    /**
     * @brief This interface is used to unsubscribe for the dd value received.
     * @param ddServiceListener : Instance of IDdServiceListener.
     */
    void unSubscribeDdListener(IDdServiceListener ddServiceListener);

}

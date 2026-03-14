/**
 * @file        IDdControlManager.java
 * @brief       Interface implementation for DDControlManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ddcontrols;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;

/**
 * @brief Interface implementation for DdControlManager class.
 */
public interface IDdControlManager {

    /**
     * @brief Method to subscribe to different judgementType listener.
     * @param judgementType : judgementType.
     * @param listener : listener.
     */
    void subscribe(EJudgmentType judgementType, IJudgmentListener listener);

    /**
     * @brief Method to unsubscribe to different judgementType listener.
     * @param judgementType : judgementType.
     * @param listener : listener.
     */
    void unsubscribe(EJudgmentType judgementType, IJudgmentListener listener);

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

}

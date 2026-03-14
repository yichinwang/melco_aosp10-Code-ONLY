/**
 * @file        IDdControlManager.java
 * @brief       Interface implementation for DDControlManager class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Radhika B S
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;

/**
 * @brief Interface implementation for DriverDistractionManager class.
 */
public interface IDdControlManager {

    /**
     * @brief Method to get judgement state using judgementType.
     * @param judgementType : judgementType.
     * @return judgementType : EJudgmentType
     */
    ERestrictionState getJudgementState(EJudgmentType judgementType);


}

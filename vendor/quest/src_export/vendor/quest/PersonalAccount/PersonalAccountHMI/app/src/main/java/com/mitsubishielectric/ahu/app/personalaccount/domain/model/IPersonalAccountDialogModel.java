/**
 * @file        IPersonalAccountBaseModel.java
 * @brief       This Class provides Interface details of Profile Base Model Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Rohith Krishnan.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

/**
 * @brief This Class provides Interface details of Profile Base Model Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        ProfileBase Model Class.
 */
public interface IPersonalAccountDialogModel extends IPersonalAccountModelInterface<IPersonalAccountDialogModelNotify> {

    /**
     * @brief Interface to get Driver Distraction status.
     * @return int : Distraction status.
     */
    int getDriverDistractionStatus();
}

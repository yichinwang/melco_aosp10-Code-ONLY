/**
 * @file        IProfileChangeWelcomePopupModel.java
 * @brief       This Class provides Interface details of Profile Change Welcome Popup Model Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Gina Mathew.
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

/**
 * @brief This Class provides Interface details of Profile Change Welcome Popup Class.
 */
public interface IPersonalAccountChangeWelcomePopupModel {

    /**
     * @brief Interface to set welcome pop up size to service.
     * @param accountId : Id of current account.
     * @param newSize : New profile pop up size.
     * @return int : Status.
     */
    int setAccountPopupSize(int accountId, int newSize);

}

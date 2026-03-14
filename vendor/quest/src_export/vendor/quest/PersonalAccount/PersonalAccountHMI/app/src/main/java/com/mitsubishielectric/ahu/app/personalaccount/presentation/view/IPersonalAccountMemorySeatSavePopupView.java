/**
 * @file        IPersonalAccountMemorySeatSavePopupView.java
 * @brief       This Class provides Interface details of MemorySeatSavePopupFragment Fragment Class.
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED
 * @author      Jesto Paul
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;



/**
 * @brief This Class provides Interface details of PersonalAccountDeleteFragment Class
 */
public interface IPersonalAccountMemorySeatSavePopupView {

    /**
     * @brief Interface to update if the selected memory seat is saved.
     */
    void onMemorySeatSaveSuccess(boolean saveStatus);


}

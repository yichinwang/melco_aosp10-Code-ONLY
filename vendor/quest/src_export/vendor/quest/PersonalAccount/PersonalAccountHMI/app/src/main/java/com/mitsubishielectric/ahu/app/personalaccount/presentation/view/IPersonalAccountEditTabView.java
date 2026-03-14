/**
 * @file        IPersonalAccountEditTabView.java
 * @brief       This Class provides Interface details of Profile Edit Tab Fragment class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED
 * @author      Gina Mathew
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

import android.graphics.Bitmap;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountData;

/**
 * @brief This Class provides Interface details of Profile Edit-Tab Fragment Class.
 */
public interface IPersonalAccountEditTabView {

    /**
     * @brief Interface to update active profile details.
     * @param profiles : Profile data.
     */
    void onUpdateActiveProfile(PersonalAccountData profiles);

    /**
     * @brief Interface to enable restriction mode.
     */
    void enableRestrictionMode();

    /**
     * @brief Interface to disable restriction mode.
     */
    void disableRestrictionMode();

    /**
     * @brief Interface to notify scroll status to presenter.
     */
    void onScrollEnter();

    /**
     * @brief Interface to notify scroll status to presenter.
     * @param stepSize : steps according to the scroll.
     */
    void onScrollLeft(int stepSize);

    /**
     * @brief Interface to notify scroll status to presenter.
     * @param stepSize : steps according to the scroll.
     */
    void onScrollRight(int stepSize);

    /**
     * @brief Interface to notify screen off status to fragment.
     */
    void onScreenOffEvent();

    /**
     * @brief Interface to update PersonalAccountEditTabFragment.
     */
    void updateAccountScreen();

    /**
     * @brief Interface to update color avatar.
     * @param isAvatarShapeSquare : identify square avatar
     * @param colorBitmap : avatar image
     */
    void isColorAvatarShapeSquare(boolean isAvatarShapeSquare, Bitmap colorBitmap);

}

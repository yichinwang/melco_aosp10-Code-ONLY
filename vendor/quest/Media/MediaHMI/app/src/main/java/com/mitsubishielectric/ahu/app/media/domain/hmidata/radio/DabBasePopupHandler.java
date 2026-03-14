/**
 * @file      DabBasePopupHandler.java
 * @brief     Base class for handling popups .
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Harish Kumar K
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.radio;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.DabPopupPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.IDabPopupPresenter;

/**
 * @brief Base class for handling popups.
 */
public abstract class DabBasePopupHandler {

    /**
     * Instance of IDabPopupPresenter.
     */
    private IDabPopupPresenter mDabPopupPresenter;

    /**
     * @param context : Instance of Context.
     * @brief Constructor for DabBasePopupHandler.
     */
    public DabBasePopupHandler(Context context) {
        mDabPopupPresenter = DabPopupPresenterImpl.getInstance(context);
    }

    /**
     * Method to get the instance of DabPopupPresenter.
     * @return Instance of DabPopupPresenter.
     */
    public IDabPopupPresenter getDabPopupPresenter() {
        return mDabPopupPresenter;
    }

    /**
     * @brief Method used to show popup.
     * @param popupType : Type of popup.
     * @param data : Instance of Object.
     */
    public abstract void showPopup(int popupType, Object data);

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    public abstract void dismissPopup();
}

/**
 * @file        SiriusxmBasePopupHandler.java
 * @brief       Base class for handling popups.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm;

import android.content.Context;

import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmPopupPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;

/**
 * @brief Base class for handling popups.
 */
public abstract class SiriusxmBasePopupHandler {

    /**
     * Instance of ISiriusxmPopupPresenter.
     */
    protected ISiriusxmPopupPresenter mPopupServicePresenter;

    /**
     * @brief Constructor for SiriusxmBasePopupHandler.
     * @param context : Instance of Context.
     */
    public SiriusxmBasePopupHandler(Context context) {
        mPopupServicePresenter = SiriusxmPopupPresenterImpl.getInstance(context);
    }

    /**
     * @brief Method used to show popup.
     * @param data : Instance of Object.
     */
    public abstract void showPopup(Object data);

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    public abstract void dismissPopup();
}

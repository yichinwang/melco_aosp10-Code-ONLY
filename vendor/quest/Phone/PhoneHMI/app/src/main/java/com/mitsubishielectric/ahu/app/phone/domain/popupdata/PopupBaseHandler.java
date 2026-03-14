/**
 * @file        PopupBaseHandler.java
 * @brief       Abstract class used to provide common methods for Popup subclasses.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Athira Sabu
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata;

import android.content.Context;
import android.os.Bundle;

import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPopupServicePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;

/**
 * @brief Abstract class used to provide common methods for Popup subclasses.
 */
public abstract class PopupBaseHandler {

    /**
     * Instance of IPopupServicePresenter
     */
    protected IPopupServicePresenter mPopupPresenter;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public PopupBaseHandler(Context context) {
        mPopupPresenter = PopupServicePresenter.getInstance(context);
    }

    /**
     * @brief Abstract method to show popup.
     * @param bundle : Instance of {@link Bundle}
     */
    public abstract int showPopup(Bundle bundle);

}

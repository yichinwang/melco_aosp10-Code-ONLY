/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.content.Context;
import android.os.Bundle;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public abstract class PopupBaseHandler {

    /**
     * Instance of IPopupServicePresenter
     */
    protected IPopupServicePresenter mPopupPresenter;

    /**
     * @param context : Instance of Context.
     * @brief Constructor of PopupBaseHandler.
     */
    public PopupBaseHandler(Context context) {
        mPopupPresenter = PopupServicePresenter.getInstance(context);
    }

    /**
     * @param bundle : Instance of {@link Bundle}
     * @brief Abstract method to show popup.
     */
    public abstract int showPopup(Bundle bundle);

}
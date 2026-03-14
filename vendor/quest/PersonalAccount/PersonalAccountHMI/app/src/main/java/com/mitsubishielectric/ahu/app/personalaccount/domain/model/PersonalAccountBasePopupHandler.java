
/**
 * @file        PersonalAccountBasePopupHandler.java
 * @brief       Base class for handling popups.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
 */

package com.mitsubishielectric.ahu.app.personalaccount.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.IPersonalAccountPopupPresenter;

import com.mitsubishielectric.ahu.app.personalaccount.presentation.presenter.PersonalAccountPopupPresenter;

/**
 * @brief Base class for handling popups.
 */
public abstract class PersonalAccountBasePopupHandler {

    /**
     * Instance of IPersonalAccountPopupPresenter.
     */
    private IPersonalAccountPopupPresenter mPopupServicePresenter;

    /**
     * @brief Constructor for PersonalAccountBasePopupHandler.
     * @param context : Instance of Context.
     */
    public PersonalAccountBasePopupHandler(Context context) {
        mPopupServicePresenter = PersonalAccountPopupPresenter.getInstance(context);
    }

    /**
     * @brief Method to get PersonalAccountPopupPresenter instance
     * @return IPersonalAccountPopupPresenter : Instance of IPersonalAccountPopupPresenter
     */
    protected IPersonalAccountPopupPresenter getPopupPresenterInstance() {
        return mPopupServicePresenter;
    }

    /**
     * @brief Method used to show popup
     * @param  data : Instance of Object.
     */
    public abstract void showPopup(Object data);

    /**
     * @brief Method used to dismiss currently showing popup.
     */
    public abstract void dismissPopup();

}



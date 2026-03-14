/**
 * @file      IAntiTheftPresenter.java
 * @brief     IAntiTheftPresenter class contains the interface from AntiTheftPresenter to
 *            AntiTheftModel
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan & Kavya B
 */

package com.mitsubishielectric.ahu.app.antitheft.presentation.presenter;

import android.content.Context;

/**
 * @brief IAntiTheftPresenter class contains the interface from AntiTheftPresenter to
 *        AntiTheftModel.
 */
public interface IAntiTheftPresenter {

    /**
     * @brief Interface to check the user entered antitheft code.
     *        Interface provided by AntiTheftFragment Class to check the antitheft code.
     * @param enterCode : entered anti theft code.
     */
    void checkAntiTheftCode(String enterCode);

    /**
     * @brief Method to launch app drawer.
     */
    void launchAppDrawer();

    /**
     * @brief Method to initialize the Presenter.
     * @param context : Reference to the Context.
     */
    void initialize(Context context);

    /**
     * @brief Method to notify AntiTheft state off.
     */
    void notifyAntiTheftStateOff();

    /**
     * @brief Method re-initiate UI
     */
    void reInitiateUiComponents();

}

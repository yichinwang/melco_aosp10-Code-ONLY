/**
 * @file      IAntiTheftModel.java
 * @brief     IAntiTheftModel  provides interface Methods of AntiTheftModel class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan & Kavya B
 */

package com.mitsubishielectric.ahu.app.antitheft.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.antitheft.presentation.presenter.IAntiTheftPresenter;

/**
 * @brief IAntiTheftModel  provides interface Methods of AntiTheftModel class.
 */
public interface IAntiTheftModel {

    /**
     * @brief Method to Check anti theft code
     * @param id : Result id to be passed
     * @param code : entered antitheft code
     */
    void checkAntiTheftCode(int id, String code);

    /**
     * @brief Method to launch app drawer.
     */
    void launchAppDrawer();

    /**
     * @brief For adding antiTheftPresenter
     * @param antiTheftPresenter : Instance  of AntiTheftPresenter
     */
    void addAntiTheftPresenter(IAntiTheftPresenter antiTheftPresenter);

    /**
     * @brief Method to initialize the AntiTheft service
     * @param context : Application context.
     */
    void initializeService(Context context);

    /**
     * @brief Unbinding the anti theft bound service
     */
    void unbindAntiTheftService();

    /**
     * @brief Method to notify AntiTheft state off.
     */
    void notifyAntiTheftStateOff();

    /**
     * @brief Method re-initiate UI
     */
    void reInitiateUiComponents();

}

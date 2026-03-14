/**
 * @file      IAntiTheftView.java
 * @brief     This Class provides Interface details of AntiTheftMainFragment Class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen Dewangan & Kavya B
 */

package com.mitsubishielectric.ahu.app.antitheft.presentation.view;


/**
 * @brief This Class provides Interface details of AntiTheftMainFragment Class.
 */
public interface IAntiTheftView {

    /**
     * @brief Method to initialize the AntiTheftPresenter.
     */
    void initialize();

    /**
     * @brief Method to finish view.
     */
    void finishAntiTheftView();

    /**
     * @brief Method on click of done button
     * @param enteredCode : Entered anti Theft Code
     */
    void onClickOfDone(String enteredCode);

    /**
     * @brief Method on click of close button
     */
    void onClickOfClose();

    /**
     * @brief Method re-initiate UI
     */
    void reInitiateUiComponents();

}

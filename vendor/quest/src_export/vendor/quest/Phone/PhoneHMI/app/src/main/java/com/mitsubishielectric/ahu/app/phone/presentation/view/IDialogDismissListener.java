/**
 * @file        IDialogDismissListener.java
 * @brief       Interface class between DialogFragments and PhoneFragmentPresenter
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Arya Krishna
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief Interface used for the communication from DialogFragments and PhoneFragmentPresenter.
 */
public interface IDialogDismissListener {

    /**
     * Method used to dismiss Dialog Fragment
     */
    void dismissDialogFragment();
}

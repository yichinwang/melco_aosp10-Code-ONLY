/**
 * @file      IIncomingCallView.java
 * @brief     Interface between IncomingcallFragment and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief Interface used for the communication from IncomingcallPresenter and
 *        IncomingcallFragment.
 */
public interface IIncomingCallView {
    /**
     * @brief Interface used to notify available two phone call status to incoming call fragment
     */
    void notifyCallOnTwoPhonesStatus();

    /**
     * @brief Interface used to notify available more than one call
     * @param callListSize : call list size
     */
    void notifyMoreThanOneCallAvailable(int callListSize);

    /**
     * @brief Interface used to notify available more than one call
     */
    void notifyIncomingCallAccept();

    /**
     * @brief Interface used to update btnSpeaker based on ringtone mute status.
     * @param muteStatus : Ringtone mute status True or False
     */
    void updateBtnSpeaker(boolean muteStatus);

    /**
     * @brief Interface used to notify accept incoming call throught phone hardkey button
     */
    void acceptIncomingCallOnPhoneButton();
}

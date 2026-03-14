/**
 * @file      IClickHandlerInterface.java
 * @brief     Interface to send back the data received when click event happened
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nikhil Raj
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.genericclickhandler;

import androidx.annotation.Nullable;

/**
 * @brief IClickHandlerInterface to send back the clicked view's data
 * @param <T> : Generic click data Object. It can be any object.
 */
public interface IClickHandlerInterface<T> {

    /**
     * @brief Method invokes when click is triggered
     * @param viewType Type of view clicked
     * @param clickData Generic click data
     */
    void onClickTriggered(int viewType, @Nullable T clickData);
}

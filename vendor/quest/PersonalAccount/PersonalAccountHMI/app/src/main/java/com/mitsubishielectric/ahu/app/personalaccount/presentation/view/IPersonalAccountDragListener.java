/**
 * @file        IPersonalAccountDragListener.java
 * @brief       This Class provides Interface for PersonalAccount profile drag/drop operations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION.
 *              ALL RIGHTS RESERVED.
 * @author      Al Ameen
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view;

public interface IPersonalAccountDragListener {

    /**
     * @brief interface to notify profile item dragged
     */
    void onDragStarted();

    /**
     * @brief interface to notify profile item drag ended
     */
    void onDragEnded();
}

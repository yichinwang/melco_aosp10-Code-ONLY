/**
 * @file      IDriverDistractionView.java
 * @brief     Interface between DriverDistraction related views and its presenter
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandhya V K
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

/**
 * @brief Interface used for the communication from DriverDistraction Presenter and its Fragments.
 */
public interface IDriverDistractionView {

    /**
     * @brief Method to change the driver distraction status.
     * @param judgementType : judgementType Type of Driver Distraction
     * @param state : State of Driver Distraction
     */
    void onDdStateChanged(int judgementType, int state);
}

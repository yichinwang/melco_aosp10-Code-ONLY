/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

/**
 * @brief Interface used for the communication from DriverDistraction Presenter and its Fragments.
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */
public interface IDriverDistractionView {

    /**
     * @param judgementType : judgementType Type of Driver Distraction
     * @param state         : State of Driver Distraction
     * @brief Method to change the driver distraction status.
     */
    void onDdStateChanged(int judgementType, int state);
}


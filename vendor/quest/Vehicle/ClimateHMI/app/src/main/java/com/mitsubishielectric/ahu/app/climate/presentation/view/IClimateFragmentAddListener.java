package com.mitsubishielectric.ahu.app.climate.presentation.view;
/**
 * @file IClimateFragmentAddListener.java
 * @brief ClimateFragmentAddListener is interface to handle the fragment commit call back
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Suhail KK
 */

public interface IClimateFragmentAddListener {

    /**
     * @brief Callback when Fragment added successfully
     */
    void onFragmentAdded(int fragmentId);

}

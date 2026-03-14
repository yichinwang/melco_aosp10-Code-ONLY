/**
 * @file        IClimateSeatBaseView.java
 * @brief       IClimateSeatBaseView  interface class to provide the structure class for the
 *              climate seat view fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.seat;

import android.view.View;

/**
 * @brief Interface class to provide the structure of the Climate base view.
 */
public interface IClimateSeatBaseView {

    /**
     * @brief Method to init view items,
     * @param view Current view reference of the fragment.
     */
    void initView(View view);

    /**
     * @breif Method load the Left hand driver, For left hand driver HU will be the left hand side
     *        position , Loading the driver view to the left side and passenger view to the right
     *        side in head unit.
     */
    void loadLeftHandDrive();

    /**
     * @breif Method load the Right hand driver, For Right hand driver HU will be the right hand side
     *        position , Loading the driver view to the right side and passenger view to the left
     *        side in head unit.
     */
    void loadRightHandDrive();

    /**
     * @brief Method to init animation of the views.
     */
    void onInitViewAnimation();
}

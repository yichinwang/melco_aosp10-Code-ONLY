/**
 * @file        IClimateDriverView.java
 * @brief       IClimateDriverView interface reference for the driver view.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.seat;

import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * @breif IClimateDriverView interface class for the view.
 */
public interface IClimateDriverView {

    /**
     * @breif Method to init view interface.
     * @param view current view instance.
     */
    void init(View view);

    /**
     * @breif Method to update the drawable for VentedSeat According to the driver zone.
     * @param drawables image drawable list.
     * @param selected image for the level option selection.
     * @param unSelected image for the level unSelected option.
     * @param disabled image for level disabled option.
     */
    void updateVentedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                  Drawable unSelected, Drawable disabled, Drawable indicatorDisabled);

    /**
     * @breif Method to update the drawable for VentedSeat According to the driver zone.
     * @param drawables image drawable list.
     * @param selected image for the level option selection.
     * @param unSelected image for the level unSelected option.
     * @param disabled image for level disabled option.
     */
    void updateHeatedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                  Drawable unSelected, Drawable disabled, Drawable indicatorDisabled);

    /**
     * @breif Method to update the drawable for heated Steering According to the driver zone.
     * @param drawables image drawable list.
     * @param selected image for the level option selection.
     * @param unSelected image for the level unSelected option.
     * @param disabled image for level disabled option.
     */
    void updateHeatedSteeringDrawable(Drawable[] drawables, Drawable[] indicatorDrawables,
                                      Drawable selected, Drawable unSelected,
                                      Drawable disabled, Drawable indicatorDisabled);

    /**
     * @breif Method to update the heated seat status.
     * @param state heated seat mode.
     */
    void updatedHeatedSeat(int state);

    /**
     * @breif Method to update the Vented seat status.
     * @param state Vented seat mode.
     */
    void updatedVentedSeat(int state);

    /**
     * @breif Method to update the Steering status.
     * @param state heated Steering mode.
     */
    void updatedHeatedSteering(int state);

    /**
     * @brief Method to disable heated seat.
     */
    void disableHeatedSeat();

    /**
     * @brief Method to enable heated seat.
     */
    void enableHeatedSeat();

    /**
     * @brief Method to disable the vented seat.
     */
    void disableVentedSeat();

    /**
     * @brief Method to enable vented seat.
     */
    void enableVentedSeat();

    /**
     * @breif Method to disable heated steering wheel.
     */
    void disableSteeringWheel();

    /**
     * @brief Method to enable heated steering wheel.
     */
    void enableSteeringWheel();

    /**
     * @brief Method to hide the heated seat feature.
     */
    void hideHeatedSeat();

    /**
     * @brief Method to hide the vented seat feature.
     */
    void hideVentedSeat();

    /**
     * @brief Method to hide the heated steering wheel.
     */
    void hideHeatedSteeringWheel();

    /**
     * @brief Method to hide the heated seat feature.
     */
    void showHeatedSeat();

    /**
     * @brief Method to hide the vented seat feature.
     */
    void showVentedSeat();

    /**
     * @brief Method to hide the heated steering wheel.
     */
    void showHeatedSteeringWheel();
}

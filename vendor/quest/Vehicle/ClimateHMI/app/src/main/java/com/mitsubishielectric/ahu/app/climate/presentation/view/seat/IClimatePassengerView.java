/**
 * @file        IClimatePassengerView.java
 * @brief       IClimatePassengerView  interface class to provide the structure class for the
 *              passenger view fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.seat;

import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * @breif Interface class to provide the structure of the passenger view.
 */
public interface IClimatePassengerView {

    /**
     * @breif Method to load int the view for the fragment child view.
     * @param view Current view reference.
     */
    void init(View view);

    /**
     * @brief Method to update the VentedSeat Drawables.
     * @param drawables List of drawable for the Vented seat level.
     * @param selected image for the level option selection.
     * @param unSelected image for the level unSelected option.
     * @param disabled image for level disabled option.
     */
    void updateVentedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                  Drawable unSelected, Drawable disabled, Drawable indicatorDisabled);

    /**
     * @brief Method to update the HeatedSeat Drawables.
     * @param drawables List of drawable for the heated seat level.
     * @param selected image for the level option selection.
     * @param unSelected image for the level unSelected option.
     * @param disabled image for level disabled option.
     */
    void updateHeatedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                  Drawable unSelected, Drawable disabled, Drawable indicatorDisabled);

    /**
     * @breif Method to update the new heated seat.
     * @param state New heated level.
     */
    void updatedHeatedSeat(int state);

    /**
     * @breif Method to update the new vented seat.
     * @param state New vented level.
     */
    void updatedVentedSeat(int state);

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
     * @brief Method to hide the heated seat feature.
     */
    void hideHeatedSeat();

    /**
     * @brief Method to hide the vented seat feature.
     */
    void hideVentedSeat();

    /**
     * @brief Method to hide the heated seat feature.
     */
    void showHeatedSeat();

    /**
     * @brief Method to hide the vented seat feature.
     */
    void showVentedSeat();

}

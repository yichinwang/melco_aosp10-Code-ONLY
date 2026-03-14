/**
 * @file       IComfortWidgetRightDriverPage.java
 * @brief      IComfortWidgetRightDriverPage class to provide the structure for the comfort seat details
 *             view.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * @brief Interface class for the Left hand driver page.
 */
public interface IComfortWidgetRightDriverPage {

    /**
     * @brief Method to init the layout view instance.
     * @param view Current fragment view instance.
     */
    void init(View view);

    /**
     * @brief Method to update the VentedSeat Drawables.
     * @param drawables List of drawable for the Vented seat level.
     */
    void updateDriverVentedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                        Drawable unSelected, Drawable disable, Drawable disabledIndicator);

    /**
     * @brief Method to update the HeatedSeat Drawables.
     * @param drawables List of drawable for the heated seat level.
     */
    void updateDriverHeatedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                        Drawable unSelected, Drawable disable, Drawable disabledIndicator);

    /**
     * @brief Method to update the Heated wheal Drawables.
     * @param drawables List of drawable for the heated seat level.
     */
    void updateHeatedWhealDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                   Drawable unSelected, Drawable disable, Drawable disabledIndicator);

    /**
     * @breif Method to update the new heated seat.
     * @param state New heated level.
     */
    void updatedDriverHeatedSeat(int state);

    /**
     * @breif Method to update the new vented seat.
     * @param state New vented level.
     */
    void updatedDriverVentedSeat(int state);

    /**
     * @breif Method to update the new heated wheal.
     * @param state New heated wheal level.
     */
    void updatedHeatedWheal(int state);

    /**
     * @brief Method to disable heated seat.
     */
    void disableDriverHeatedSeat();

    /**
     * @brief Method to enable heated seat.
     */
    void enableDriverHeatedSeat();

    /**
     * @brief Method to disable the vented seat.
     */
    void disableDriverVentedSeat();

    /**
     * @brief Method to enable vented seat.
     */
    void enableDriverVentedSeat();

    /**
     * @brief Method to disable the heated wheal.
     */
    void disableHeatedWheal();

    /**
     * @brief Method to enable heated wheal seat.
     */
    void enableHeatedWheal();

    /**
     * @brief Method to hide the heated seat feature.
     */
    void hideDriverHeatedSeat();

    /**
     * @brief Method to hide the heated seat feature.
     */
    void showDriverHeatedSeat();

    /**
     * @brief Method to hide the vented seat feature.
     */
    void hideDriverVentedSeat();

    /**
     * @brief Method to hide the vented seat feature.
     */
    void showDriverVentedSeat();

    /**
     * @brief Method to hide the heated wheal feature.
     */
    void hideHeatedWheal();

    /**
     * @brief Method to hide the heated wheal feature.
     */
    void showHeatedWheal();

    /**
     * @brief Method to update the VentedSeat Drawables.
     * @param drawables List of drawable for the Vented seat level.
     */
    void updatePassengerVentedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                           Drawable unSelected, Drawable disable, Drawable disabledIndicator);

    /**
     * @brief Method to update the HeatedSeat Drawables.
     * @param drawables List of drawable for the heated seat level.
     */
    void updatePassengerHeatedSeatDrawable(Drawable[] drawables, Drawable[] indicatorDrawables, Drawable selected,
                                           Drawable unSelected, Drawable disable, Drawable disabledIndicator);

    /**
     * @breif Method to update the new heated seat.
     * @param state New heated level.
     */
    void updatedPassengerHeatedSeat(int state);

    /**
     * @breif Method to update the new vented seat.
     * @param state New vented level.
     */
    void updatedPassengerVentedSeat(int state);

    /**
     * @brief Method to disable heated seat.
     */
    void disablePassengerHeatedSeat();

    /**
     * @brief Method to enable heated seat.
     */
    void enablePassengerHeatedSeat();

    /**
     * @brief Method to disable the vented seat.
     */
    void disablePassengerVentedSeat();

    /**
     * @brief Method to enable vented seat.
     */
    void enablePassengerVentedSeat();

    /**
     * @brief Method to hide the heated seat feature.
     */
    void hidePassengerHeatedSeat();

    /**
     * @brief Method to hide the heated seat feature.
     */
    void showPassengerHeatedSeat();

    /**
     * @brief Method to hide the vented seat feature.
     */
    void hidePassengerVentedSeat();

    /**
     * @brief Method to hide the vented seat feature.
     */
    void showPassengerVentedSeat();
}

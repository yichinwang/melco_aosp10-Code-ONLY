/**
 * @file      ButtonBounceInterpolator.java
 * @brief     Interpolator to be used with Android view Animation class to achieve the spring-bounce effect
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Al Ameen
 */

package com.mitsubishielectric.ahu.app.personalaccount.presentation.view.animation;

/**
 * @brief Implementation for interpolator class, to be used with Android view Animation
 *        to achieve the spring-bounce effect.
 */
public class ButtonBounceInterpolator implements android.view.animation.Interpolator {

    /**
     * Constant to store key as amplitude.
     */
    private double mAmplitude = 1;

    /**
     * Constant to store key as frequency.
     */
    private double mFrequency = 10;

    /**
     * @brief Initialize a new interpolator.
     * @param amplitude : The amplitude of the bounces. The higher value produces more pronounced bounces.
     *                    The lower values (0.1, for example) produce less noticeable wobbles.
     * @param frequency : The frequency of the bounces. The higher value produces more wobbles
     *                    during the animation time period.
     */
    public ButtonBounceInterpolator(double amplitude, double frequency) {
        mAmplitude = amplitude;
        mFrequency = frequency;
    }

    /**
     * @brief Get the custom interpolation effect.
     * @param time Duration for the bouncing effect.
     */
    public float getInterpolation(float time) {
        // The interpolation curve equation:
        //  -e^(-time / amplitude) * cos(frequency * time) + 1
        return (float) (-1 * Math.pow(Math.E, -time / mAmplitude)
                * Math.cos(mFrequency * time) + 1);
    }
}
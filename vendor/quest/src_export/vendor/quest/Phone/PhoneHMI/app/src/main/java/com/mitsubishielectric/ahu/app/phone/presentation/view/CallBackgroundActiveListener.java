/**
 * @file        CallBackgroundActiveListener.java
 * @brief       Interface to be implemented by MainActivity to display background image
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Neenu Shaji
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.graphics.Bitmap;

/**
 * @brief Interface to be implemented by MainActivity to display background image.
 */
public interface CallBackgroundActiveListener {

    /**
     * @brief Function to be invoked to display background image for single call
     */
    void displayBackgroundImageSingleCall(Bitmap bgImageSingle);

    /**
     * @brief Function to be invoked to display background image for multi call
     */
    void displayBackgroundImageMultiCall(Bitmap bgImageActive,  Bitmap bgImageHold);

    /**
     * @brief Function to be invoked to display background image
     */
    void removeBackgroundImage();
}

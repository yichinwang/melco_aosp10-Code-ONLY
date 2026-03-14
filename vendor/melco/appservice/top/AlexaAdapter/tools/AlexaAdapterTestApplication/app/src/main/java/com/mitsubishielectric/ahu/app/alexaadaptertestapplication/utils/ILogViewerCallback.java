/**
 * @file       ILogViewerCallback.java
 * @brief      Interfaces for LogViewer callbacks.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

import android.graphics.Bitmap;

public interface ILogViewerCallback {

    /**
     * @brief Method to show logs in UI.
     * @param message : Message to show.
     */
    void onShowMessage(String message);

    /**
     * @brief Method to notify any error messages
     * @param error : Message to show.
     */
    void onError(String error);

    /**
     * @brief Method to notify success message.
     * @param message : Message to show.
     */
    void onSuccess(String message);

    /**
     * @brief Method to notify clear logs from UI.
     */
    void onClearResult();

    /**
     * @brief Method to set logo.
     * @param mspLogo : bitmap image.
     * @param mspLogoNight : bitmap night.
     */
    void setMspLogo(Bitmap mspLogo, Bitmap mspLogoNight);

    /**
     * @brief Method to set coverArt.
     * @param coverArt : bitmap image.
     */
    void setCoverArt(Bitmap coverArt);
}

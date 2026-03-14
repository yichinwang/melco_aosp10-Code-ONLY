/**
 * @file       ProgressUpdater.java
 * @brief      ProgressUpdater class to provide the progress update structure.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.common.components.verticalprogress;

import android.graphics.Bitmap;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.View;

/**
 * @breif Interface to provide the progress update.
 */
interface ProgressUpdater {

    /**
     * Constant for the ipc result code.
     */
    int DEFAULT_INDEX_VALUE = 0;

    /**
     * @breif Method to set thumb view details.
     * @param view  View to set as thumb
     */
    void setThumb(View view);

    /**
     * @breif Method to set thumb view details.
     * @param bitmap  Bitmap to set as thumb
     */
    void setThumb(Bitmap bitmap);

    /**
     * @breif Method to set thumb view details.
     * @param drawable  Bitmap to set as thumb
     */
    void setThumb(Drawable drawable);

    /**
     * @breif Method to set thumb view details.
     * @param drawable  Bitmap to set as thumb
     */
    void setThumb(Drawable drawable, int width, int height);

    /**
     * @breif Method to set progress bar background.
     * @param drawable  to set background
     */
    void setProgressBg(Drawable drawable);

    /**
     * @breif Method to set progress bar color.
     * @param color progress color.
     */
    void setProgressColor(int color);

    /**
     * @breif Method to add the top and bottom padding of progress.
     * @param padding int padding value.
     */
    void setPadding(int padding);

    /**
     * @breif Method to set the update listener.
     * @param listener ProgressListener listener reference.
     */
    void setListener(VerticalProgress.ProgressListener listener);

    /**
     * @brief Method to provide the gradient color  shader for progress bar.
     * @param shader Shader instance.
     */
    void setShader(Shader shader);

    /**
     * @breif Method to update the progress.
     * @param progress Current progress to be set.
     */
    void updateProgress(int progress);
}
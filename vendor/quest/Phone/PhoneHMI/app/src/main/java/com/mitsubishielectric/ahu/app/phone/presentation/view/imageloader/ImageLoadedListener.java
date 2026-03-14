/**
 * @file      ImageLoadedListener.java
 * @brief     Lazy image loading listener
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nikhil Raj
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader;

import android.graphics.Bitmap;

/**
 * @brief Interface used to load images asynchronously
 */
public interface ImageLoadedListener {

    /**
     * @brief Function invoked when image is loaded from the content provider
     * @param contactId : contact id from contact entry
     * @param position : Position of the contact entry in the list
     * @param loadingStatus : Image loading status
     * @param imageBitmap : Bitmap image to be loaded
     */
    void imageLoaded(int contactId, int position,
                     ImageThreadLoader.ImageLoadingStatus loadingStatus, Bitmap imageBitmap);

}
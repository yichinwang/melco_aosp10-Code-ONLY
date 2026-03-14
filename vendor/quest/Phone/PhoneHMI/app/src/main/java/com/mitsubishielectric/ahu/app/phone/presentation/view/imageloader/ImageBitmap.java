/**
 * @file      ImageBitmap.java
 * @brief     Lazy image loading ImageBitmap
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Nikhil Raj
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view.imageloader;

import android.graphics.Bitmap;

/**
 * @brief This class is used to store the Image Bitmap.
 */
class ImageBitmap {

    /**
     * Field stores Image bitmap
     */
    private Bitmap mImageBitmap;

    /**
     * @brief Constructor of ImageBitmap
     * @param bitmap : bitmap
     */
    public ImageBitmap(Bitmap bitmap) {
        this.mImageBitmap = bitmap;
    }

    /**
     * @brief Method to get image bitmap
     * @return Bitmap : image bitmap
     */
    public Bitmap getImageBitmap() {
        return mImageBitmap;
    }
}

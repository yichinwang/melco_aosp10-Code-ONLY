///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    SurfaceData.java
/// @brief   The class of Surface class .
/// @details The class of Surface class .
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-11
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-11                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common;

import android.view.Surface;

/**
 * The class of Surface class .
 */

public class SurfaceData {

    /**
     * The surface object of projection.
     */
    private Surface mSurface;
    /**
     * The width of projection .
     */
    private int mWidth;
    /**
     * The height of projection .
     */
    private int mHeight;

    public Surface getSurface() {
        return mSurface;
    }

    public void setSurface(Surface surface) {
        this.mSurface = surface;
    }

    public int getWidth() {
        return mWidth;
    }

    public void setWidth(int width) {
        this.mWidth = width;
    }

    public int getHeight() {
        return mHeight;
    }

    public void setHeight(int height) {
        this.mHeight = height;
    }
}

/**
 * @file       IUtil.java
 * @brief      IUtil This class provides interfaces to Util class..
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.common.component;

import android.content.Context;
import android.graphics.drawable.Drawable;

/**
 * @brief IUtil class provides interfaces to Util class.
 */
public interface IUtil {

    /**
     * @brief Interface to get images from Resource Handler.
     * @param context : Application context
     * @param resourceImage : Resource id to get image
     * @return Drawable : Compass images
     */
    Drawable getImageResource(Context context, int resourceImage);

    /**
     * @brief Interface to get String from Resource Handler.
     * @param context : Application context
     * @param resource : string id to get string
     * @return String : Name of the constant
     */
    String getStringResource(Context context, int resource);

    /**
     * @brief Interface to get color from Resource Handler.
     * @param context : Application context
     * @param colorId : color id
     * @return color : Compass color
     */
    int getColorResource(Context context, int colorId);
}

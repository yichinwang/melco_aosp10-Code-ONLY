/**
 * @file      IUtil.java
 * @brief     IUtil This class provides interfaces to Util class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen and Kavya
 */

package com.mitsubishielectric.ahu.app.antitheft.common.components;

import android.content.Context;
import android.graphics.drawable.Drawable;

/**
 * @brief IUtil class provides interfaces to Util class.
 */
public interface IUtil {

    /**
     * @brief Method to get drawable of the given resource name
     * @param context : application property
     * @param resourceImage : Name of the drawable
     * @return Drawable : Drawable resource.
     */
    Drawable getImageResource(Context context, int resourceImage);

    /**
     * @brief Method to get the name of the string from resource.
     * @param context : context of the class
     * @param resourceValue   checkbox state
     * @return string: Name of the constant.
     */
    String getStringResource(Context context, int resourceValue);
}

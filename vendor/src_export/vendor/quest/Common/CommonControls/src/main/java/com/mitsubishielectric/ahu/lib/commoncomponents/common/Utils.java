/**
 * @file        Utils.java
 * @brief       This Utility class to convert density independent pixels to pure pixel and vice
 *              versa
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Suhail KK
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.common;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief : Utility class to convert density indepenent pixels to pure pixel and vice versa
 */
public class Utils {

    /**
     * String constant hmi resources project.
     */
    public static final String PACKAGE_NAME = "hmi.common.resources";

    private Utils() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * @brief : Converts dp to px
     * @param res : Resources
     * @param dp  : The value in dp
     * @return : int - Corresponding px value for dp
     */
    public static int toPixels(Resources res, float dp) {
        return (int) (dp * res.getDisplayMetrics().density);
    }

    /**
     * @brief : Converts sp to px
     * @param res : Resources
     * @param sp :  The value in sp
     * @return int : pixel value
     */
    public static int toScreenPixels(Resources res, float sp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, res.getDisplayMetrics());
    }

    /**
     * @brief : Method to check whether Horizontal layout direction of this view is from Right to
     *          Left is supported or not
     * @param res : resource
     * @return : boolean -true- layout direction is left to right, false otherwise.
     */
    @TargetApi(Build.VERSION_CODES.JELLY_BEAN_MR1)
    public static boolean isRtl(Resources res) {
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1)
                && (res.getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL);
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @param stringName : string resource name
     * @return : String -string value
     */
    public static String getStringResource(Context context, String stringName) {
        TraceLog.entryLog();
        String resourceString = "";
        if (stringName != null) {
            int resourceId = context.getResources()
                    .getIdentifier(stringName, CommonControlConstants.RESOURSE_TYPE_STRING, PACKAGE_NAME);
            if (resourceId != 0) {
                resourceString = context.getString(resourceId);
            }
        }
        TraceLog.exitLog();
        return resourceString;
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @param colorName : string resource name
     * @return : String -string value
     */
    public static int getResourceColor(Context context, String colorName) {
        TraceLog.entryLog();
        int resourceColor = 0;
        if (colorName != null) {
            int resourceId = context.getResources()
                    .getIdentifier(colorName, CommonControlConstants.RESOURSE_TYPE_COLOR, PACKAGE_NAME);
            if (resourceId != 0) {
                resourceColor = context.getColor(resourceId);
            }
        }
        TraceLog.exitLog();
        return resourceColor;
    }

    /**
     * @brief : method to find the string from hmi.common.resource
     * @param context : Context
     * @param drawableName : string resource name
     * @return : String -string value
     */
    public static Drawable getDrawableResource(Context context, String drawableName) {
        TraceLog.entryLog();
        Drawable drawableResource = null;
        if (drawableName != null) {
            int resourceId = context.getResources()
                    .getIdentifier(drawableName, CommonControlConstants.RESOURSE_TYPE_DRAWABLE, PACKAGE_NAME);
            if (resourceId != 0) {
                drawableResource = context.getDrawable(resourceId);
            }
        }
        TraceLog.exitLog();
        return drawableResource;
    }
}
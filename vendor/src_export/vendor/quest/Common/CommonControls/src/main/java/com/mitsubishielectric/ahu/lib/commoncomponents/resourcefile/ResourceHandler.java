/**
 * @file       ResourceHandler.java
 * @brief      Class for handling the images and string from a common location
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Vivek Vijayakumar
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.Log;

import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



/**
 * @brief This class is to access drawable and strings from common apk file
 */
public final class ResourceHandler {

    /**
     * constant to access drawable resource
     */
    private static final String RESOURCE_DRAWABLE_PREFIX = ":drawable/";

    /**
     * constant to access String resource
     */
    private static final String RESOURCE_STRING_PREFIX = ":string/";

    /**
     * private Constructor
     */
    private ResourceHandler() {
    }

    /**
     * @brief Get drawable from common package with given resource name
     * @param context : given context
     * @param resourceName : the resource name
     * @return the drawable that the resource represents if exists else return null
     * @throws PackageManager.NameNotFoundException when package name not found.
     */
    public static Drawable getDrawableImage(@NonNull final Context context,
                                            @NonNull final String resourceName)
            throws PackageManager.NameNotFoundException {
        PackageManager manager = context.getPackageManager();
        Resources resources = manager.getResourcesForApplication(getPackageName(context));
        Drawable myDrawable = null;
        int resId = resources
                .getIdentifier(getPackageName(context) + RESOURCE_DRAWABLE_PREFIX
                        + resourceName, null, null);
        if (resId != 0) {
            myDrawable = manager.getDrawable(getPackageName(context), resId, null);
        }
        return myDrawable;
    }

    /**
     * @brief Get string from common package with given resource name
     * @param context : given context
     * @param resourceName : the resource name
     * @return the string that the resource represents if exists else return empty
     * @throws PackageManager.NameNotFoundException when package name not found.
     */
    @NonNull
    public static String getString(@NonNull final Context context,
                                   @NonNull final String resourceName)
            throws PackageManager.NameNotFoundException {
        PackageManager manager = context.getPackageManager();
        Resources resources = manager.getResourcesForApplication(getPackageName(context));
        int resId = resources.getIdentifier(getPackageName(context) + RESOURCE_STRING_PREFIX
                + resourceName, null, null);
        String stringResource = "";
        if (resId != 0) {
            stringResource = manager.getText(getPackageName(context), resId, null)
                    .toString();
        } else {
            TraceLog.log(Log.INFO, CommonControlConstants.TAG, "Resource id is " + resId);
        }

        return stringResource;
    }

    /**
     * get the current package name.
     * @param context : given context
     * @return package name of the current application
     */
    private static String getPackageName(@NonNull final Context context) {
        return context.getPackageName();
    }

}

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.utils;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class Utils {
    private static final String TAG = Utils.class.getSimpleName();
    private static final DateFormat DATE_FORMAT = new SimpleDateFormat("HH:mm a");
    private static final String HMI_COMMON_RESOURCES_PACKAGE = "hmi.common.resources";
    private static final String RES_TYPE_STRING = "string";
    private static final String PROXI_COUNTRY_CODE = "PROXI_COUNTRY_CODE";
    private static final int HONG_KONG_COUNTRY_CODE = 91;
    private static final List<String> mShortcutWithNotRoundedIconIds = Arrays.asList(
            "meaa_statusbar_shortcut_profile",
            "meaa_statusbar_shortcut_temp",
            "meaa_statusbar_shortcut_notification"
    );
    private static final boolean DEBUG = false;

    public static final int DEFAULT_RES_ID = -1;

    private Utils() {
    }

    /**
     * Return title of the statusBarShortcut for current locale
     *
     * @param context           {@link android.content.Context Context}.
     * @param statusBarShortcut {@link StatusBarShortcut}
     * @return
     */
    public static final String getStatusBarShortcutTitle(@NonNull Context context,
                                                         @NonNull StatusBarShortcut statusBarShortcut) {
        String result = "";
        int value = -1;
        Resources resources;
        if (statusBarShortcut.isSecondPartyApp()) {
            value = Utils.getResourceIdByName(context, statusBarShortcut.getPackageName(),
                    statusBarShortcut.getShortcutResourceName(), RES_TYPE_STRING);
            resources = Utils.getResourcesFromPackage(context, statusBarShortcut.getPackageName());
        } else {
            if (statusBarShortcut.getShortcutResourceName() != null) {
                value = Utils.getResourceIdByName(context, HMI_COMMON_RESOURCES_PACKAGE,
                        statusBarShortcut.getShortcutResourceName(), RES_TYPE_STRING);
            }
            resources = Utils.getResourcesFromPackage(context, HMI_COMMON_RESOURCES_PACKAGE);
        }
        if (value != -1) {
            if (resources != null) {
                result = resources.getString(value);
            } else {
                GLog.i(TAG, "got a resource id but resources == null");
            }
        }
        GLog.i(TAG, "getStatusBarShortcutTitle result=" + result +
                ", for shortcut=" + statusBarShortcut.getName() + ",value=" + value);
        return result;
    }

    /**
     * Return a name of resource for the titleResId
     *
     * @param context context {@link android.content.Context Context}.
     * @param resId   resource id from hmi.common resources
     * @return
     */
    public static final String getResName(@NonNull Context context, int resId) {
        String result = getResourceNameById(
                context, HMI_COMMON_RESOURCES_PACKAGE, resId);
        return result;
    }

    /**
     * Return an id from hmi.common-res by resourceName
     *
     * @param context context {@link android.content.Context Context}.
     * @param resName resource name from hmi.common resources
     * @return resId resource id from hmi.common resources
     */
    public static final int getDrawableResId(@NonNull Context context, String resName) {
        if(isEmptyString(resName)) {
            return View.NO_ID;
        }
        return getResourceIdByName(context, HMI_COMMON_RESOURCES_PACKAGE, resName, "drawable");
    }


    /**
     * Return a resource identifier for the given resource name.
     *
     * @param context     context {@link android.content.Context Context}.
     * @param packageName The full package name of an application whose resource id is to be retrieved
     * @param resName     The name of the desired resource.
     * @param resType     Optional default resource type to find, if "type/" is not included in the name.
     *                    Can be null to require an explicit type.
     * @return int The associated resource identifier.  Returns -1 if no such
     * resource was found.
     */
    public static int getResourceIdByName(Context context, String packageName, String resName, String resType) {
        final Resources resources = getResourcesFromPackage(context, packageName);
        int result = -1;
        if (resources != null) {
            final int resId = resources.getIdentifier(resName, resType, packageName);
            if (resId == 0) {
                GLog.d(TAG, String.format("Resource name=%s not found in package name=%s",
                        resName, packageName));
            } else {
                result = resId;
            }
        }

        return result;
    }

    /**
     * Retrieve {@link Resources} for an application by its package name.
     *
     * @param context     {@link android.content.Context Context}.
     * @param packageName The full package name of an application.
     * @return Returns the application's Resources.
     */
    public static Resources getResourcesFromPackage(Context context, String packageName) {
        final PackageManager pm = context.getPackageManager();
        try {
            ApplicationInfo ai = pm.getApplicationInfo(
                    packageName, PackageManager.MATCH_UNINSTALLED_PACKAGES);
            if (ai != null) {
                return pm.getResourcesForApplication(ai);
            }
        } catch (PackageManager.NameNotFoundException e) {
            GLog.w(TAG, String.format("Unable to find pkg=%s",
                    packageName), e);
        }
        return null;
    }

    /**
     * Return the full name for a given resource identifier of package containing it. This name is
     * a single string of the form "package:type/entry".
     *
     * @param context     {@link android.content.Context Context}.
     * @param packageName Name of the package containing the resource id.
     * @param resId       The resource identifier whose name is to be retrieved.
     * @return a name of the resource.
     */
    public static String getResourceNameById(Context context, String packageName, int resId) {
        final Resources resources = getResourcesFromPackage(context, packageName);
        String resName = null;
        if (resources != null && resId != DEFAULT_RES_ID) {
            try {
                resName = resources.getResourceName(resId);
            } catch (Resources.NotFoundException e) {
                GLog.w(TAG, String.format("Unable to find resource id=%s in package name=%s",
                        resId, packageName), e);
            }
        }

        return resName;
    }

    public static String convertedTime(long timestamp) {
        return convertedTime(timestamp, DATE_FORMAT);
    }

    public static String convertedTime(long timestamp, DateFormat formatter) {
        Date date = new Date(timestamp);
        formatter.setTimeZone(TimeZone.getDefault());
        return formatter.format(date);
    }

    public static String replaceArabicNumbers(String in) {
        if (!TextUtils.isEmpty(in)) {
            return in.replaceAll("١", "1")
                    .replaceAll("٢", "2")
                    .replaceAll("٣", "3")
                    .replaceAll("٤", "4")
                    .replaceAll("٥", "5")
                    .replaceAll("٦", "6")
                    .replaceAll("٧", "7")
                    .replaceAll("٨", "8")
                    .replaceAll("٩", "9")
                    .replaceAll("٠", "0");
        }
        return in;
    }

    public static boolean isShortcutIconSupportRoundTransformation(String shortcutId) {
        return !mShortcutWithNotRoundedIconIds.contains(shortcutId);
    }

    public static Drawable getDisabledDrawable(Drawable drawable) {
        if (drawable != null && drawable.isStateful()) {
            Drawable tempDrawable = drawable.getConstantState().newDrawable().mutate();
            int[] drawableState = new int[]{-android.R.attr.state_enabled};
            tempDrawable.setState(drawableState);
            return tempDrawable.getCurrent();
        } else {
            return drawable;
        }
    }

    public static Drawable getEnabledDrawable(Drawable drawable) {
        if (drawable != null && drawable.isStateful()) {
            Drawable tempDrawable = drawable.getConstantState().newDrawable().mutate();
            int[] drawableState = new int[]{android.R.attr.state_enabled};
            tempDrawable.setState(drawableState);
            return tempDrawable.getCurrent();
        } else {
            return drawable;
        }
    }

    public static Drawable getSelectedDrawable(Drawable drawable) {
        if (drawable != null && drawable.isStateful()) {
            Drawable tempDrawable = drawable.getConstantState().newDrawable().mutate();
            int[] drawableState = new int[]{android.R.attr.state_selected, android.R.attr.state_enabled};
            tempDrawable.setState(drawableState);
            return tempDrawable.getCurrent();
        } else {
            return drawable;
        }
    }

    public static Drawable getPressedDrawable(Drawable drawable) {
        if (drawable != null && drawable.isStateful()) {
            Drawable tempDrawable = drawable.getConstantState().newDrawable().mutate();
            int[] drawableState = new int[]{android.R.attr.state_pressed, android.R.attr.state_enabled};
            tempDrawable.setState(drawableState);
            return tempDrawable.getCurrent();
        } else {
            return drawable;
        }
    }

    public static @VCConstants.BrandConfiguration int convertPnetBrandToAtl(
            @VCConstants.BrandConfigurationPNet int pnetBrand) {
        int brand = VCConstants.BrandConfiguration.UNBRANDED;
        switch (pnetBrand) {
            case VCConstants.BrandConfigurationPNet.PNET_CHRYSLER:
                brand = VCConstants.BrandConfiguration.CHRYSLER;
                break;

            case VCConstants.BrandConfigurationPNet.PNET_JEEP:
                brand = VCConstants.BrandConfiguration.JEEP;
                break;

            case VCConstants.BrandConfigurationPNet.PNET_FIAT:
                brand = VCConstants.BrandConfiguration.FIAT;
                break;

            case VCConstants.BrandConfigurationPNet.PNET_RAM:
                brand = VCConstants.BrandConfiguration.RAM;
                break;
        }
        return brand;
    }

    public static boolean isDebug(String tag) {
        return DEBUG || Log.isLoggable(tag, Log.DEBUG);
    }

    public static boolean isEmptyString(String value) {
        return (value == null || value.equals("") || value.equalsIgnoreCase("null") || value.trim().equals(""));
    }

    public static boolean isTempShortcutPackage(@NonNull String packageName, @NonNull Context context) {
        return packageName.equals(context.getResources().getString(R.string.temp_package_name));
    }
}

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.thememanager;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Arrays;
import java.util.Objects;

/**
 * <p>
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 * </p>
 *
 * <p>
 * MeaaTheme is an entity which represents theme in the system and
 * overlays resources from hmi.common-res apk.
 * </p>
 */
public final class MeaaTheme {
    private static final String TAG = MeaaTheme.class.getSimpleName();

    private String mName;
    private int mNameResId;
    private final String mDeveloper;
    private final String mDescription;
    private final String mWhatsNew;
    private final String mPackageName;
    private final String mParentOverlay;
    private final String mGroup;

    private final int mBrandConfiguration;
    private final int mMarketAreaConfiguration;
    private final int mVehicleConfiguration;
    private final String mVehicleModel;
    private final String[] mSupportedVehicleModels;
    private final int mVcSpecialPkgId;
    private final Context mContext;

    /**
     * Constructor for theme creation.
     *
     * @param nameTheme               theme's name
     * @param developer               contains information about developer of theme.
     * @param description             theme's description.
     * @param whatsNew                used when the theme is updated. Contains information on what was updated.
     * @param packageName             theme's package name.
     * @param brandConfiguration      contains PROXI_BRAND_CONFIGURATION information.
     * @param marketAreaConfiguration contains PROXI_MARKET_AREA information(specified target market).
     * @param vehicleConfiguration    contains PROXI_VEHICLE_LINE_CONFIGURATION information.
     * @param vehicleModel            contains VEHICLE_MODEL information.(name of vehicle)
     * @param parentOverlay           the name of the package theme from which the current one inherits
     *                                resources and can overlay them. Works like inheritance in terms of RRO.
     * @param groupName               the name of the group this theme belongs to. A group combines themes that
     *                                share common attributes, such as a vehicle's brand.
     * @param supportedVehicleModels  contains supported VEHICLE_MODELs information.(names of vehicles)
     * @param vcSpecialPkgId          unique VC_SpecialPKG for each theme
     */
    @Deprecated
    MeaaTheme(String nameTheme, String developer, String description, String whatsNew,
              String packageName, int brandConfiguration, int marketAreaConfiguration,
              int vehicleConfiguration, String vehicleModel, String parentOverlay, String groupName,
              String[] supportedVehicleModels, int vcSpecialPkgId) {
        this(-1, developer, description, whatsNew, packageName, brandConfiguration,
                marketAreaConfiguration, vehicleConfiguration,
                vehicleModel, parentOverlay, groupName, supportedVehicleModels, vcSpecialPkgId, null);
        mName = nameTheme;
    }

    /**
     * Constructor for theme creation.
     *
     * @param nameThemeResId          theme's resource id for name
     * @param developer               contains information about developer of theme.
     * @param description             theme's description.
     * @param whatsNew                used when the theme is updated. Contains information on what was updated.
     * @param packageName             theme's package name.
     * @param brandConfiguration      contains PROXI_BRAND_CONFIGURATION information.
     * @param marketAreaConfiguration contains PROXI_MARKET_AREA information(specified target market).
     * @param vehicleConfiguration    contains PROXI_VEHICLE_LINE_CONFIGURATION information.
     * @param vehicleModel            contains VEHICLE_MODEL information.(name of vehicle)
     * @param parentOverlay           the name of the package theme from which the current one inherits
     *                                resources and can overlay them. Works like inheritance in terms of RRO.
     * @param groupName               the name of the group this theme belongs to. A group combines themes that
     *                                share common attributes, such as a vehicle's brand.
     * @param supportedVehicleModels  contains supported VEHICLE_MODELs information.(names of vehicles)
     * @param vcSpecialPkgId          unique VC_SpecialPKG for each theme
     * @param context                 Context of application
     */
    MeaaTheme(int nameThemeResId, String developer, String description, String whatsNew,
              String packageName, int brandConfiguration, int marketAreaConfiguration,
              int vehicleConfiguration, String vehicleModel, String parentOverlay, String groupName,
              String[] supportedVehicleModels, int vcSpecialPkgId, Context context) {
        mNameResId = nameThemeResId;
        mDeveloper = developer;
        mDescription = description;
        mWhatsNew = whatsNew;
        mPackageName = packageName;
        mBrandConfiguration = brandConfiguration;
        mMarketAreaConfiguration = marketAreaConfiguration;
        mVehicleConfiguration = vehicleConfiguration;
        mVehicleModel = vehicleModel;
        mParentOverlay = parentOverlay;
        mGroup = groupName;
        mSupportedVehicleModels = supportedVehicleModels;
        mVcSpecialPkgId = vcSpecialPkgId;
        mContext = context;
    }

    /**
     * @return theme's name.
     */
    public String getName() {
        String result = "";
        if (mContext != null) {
            final Resources resources = mContext.getResources();
            GLog.i(TAG, "resourceId=" + mNameResId);
            result = resources.getString(mNameResId);
        } else {
            result = mName;
        }
        GLog.i(TAG, "getName result=" + result + ",context=" + mContext + ",mName=" + mName);
        return result;
    }

    /**
     * @return string contains information about developer of theme.
     */
    public String getDeveloper() {
        return mDeveloper;
    }

    /**
     * @return theme's description.
     */
    public String getDescription() {
        return mDescription;
    }

    /**
     * @return string contains information on what was updated in this theme.
     */
    public String getWhatsNew() {
        return mWhatsNew;
    }

    /**
     * @return theme's package name.
     */
    public String getPackageName() {
        return mPackageName;
    }

    /**
     * @return integer represents PROXI_BRAND_CONFIGURATION.
     */
    public int getBrandConfiguration() {
        return mBrandConfiguration;
    }

    /**
     * Provides target market
     *
     * @return integer represents PROXI_MARKET_AREA.
     */
    public int getMarketAreaConfiguration() {
        return mMarketAreaConfiguration;
    }

    /**
     * Provides vehicle line configuration
     *
     * @return string represents PROXI_VEHICLE_LINE_CONFIGURATION.
     */
    public int getVehicleConfiguration() {
        return mVehicleConfiguration;
    }

    /**
     * Provides name of vehicle
     *
     * @return string represents VEHICLE_MODEL.
     */
    public String getVehicleModel() {
        return mVehicleModel;
    }

    /**
     * @return package name of parent overlay from which the current one inherits resources.
     */
    String getParentOverlay() {
        return mParentOverlay;
    }

    /**
     * @return group's name. A group combines themes that share common attributes, such as a
     * vehicle's brand.
     */
    public String getGroup() {
        return mGroup;
    }

    /**
     * Provides names of vehicles
     *
     * @return string array represents VEHICLE_MODELs.
     */
    public String[] getSupportedVehicleModels() {
        return mSupportedVehicleModels;
    }

    /**
     * Provides unique VC_SpecialPKG
     *
     * @return integer represents $VC_SpecialPKG$
     */
    public int getVcSpecialPkgId() {
        return mVcSpecialPkgId;
    }

    /** @hide */
    @Override
    public String toString() {
        return "MeaaTheme{" +
                ", mName='" + mNameResId + '\'' +
                ", mDeveloper='" + mDeveloper + '\'' +
                ", mDescription='" + mDescription + '\'' +
                ", mWhatsNew='" + mWhatsNew + '\'' +
                ", mPackageName='" + mPackageName + '\'' +
                ", mBrandConfiguration=" + mBrandConfiguration +
                ", mMarketAreaConfiguration=" + mMarketAreaConfiguration +
                ", mVehicleConfiguration=" + mVehicleConfiguration +
                ", mVehicleModel=" + mVehicleModel +
                ", mGroup=" + mGroup +
                ", mSupportedVehicleModels=" + Arrays.toString(mSupportedVehicleModels) +
                ", mVcSpecialPkgId=" + mVcSpecialPkgId +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MeaaTheme meaaTheme = (MeaaTheme) o;
        return mBrandConfiguration == meaaTheme.mBrandConfiguration &&
                mMarketAreaConfiguration == meaaTheme.mMarketAreaConfiguration &&
                mVehicleConfiguration == meaaTheme.mVehicleConfiguration &&
                mVcSpecialPkgId == meaaTheme.mVcSpecialPkgId &&
                Objects.equals(mPackageName, meaaTheme.mPackageName) &&
                Objects.equals(mVehicleModel, meaaTheme.mVehicleModel);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mPackageName, mBrandConfiguration, mMarketAreaConfiguration,
                mVehicleConfiguration, mVehicleModel, mVcSpecialPkgId);
    }

    static MeaaTheme createThemeFromAppInfo(ApplicationInfo applicationInfo, Context context) {
        final Bundle bundle = applicationInfo.metaData;
        GLog.d(TAG, "createThemeFromAppInfo: applicationInfo = " + applicationInfo +
                " bundle = " + bundle);

        final int resId = bundle.getInt(Support.THEME_NAME);
        GLog.d(TAG, "resId = " + resId);
        final String name = context.getResources().getString(resId);
        GLog.d(TAG, "nameTheme =" + name);

        final String developer = bundle.getString(Support.THEME_DEVELOPER);
        final String description = bundle.getString(Support.THEME_DESCRIPTION);
        final String whatsNew = bundle.getString(Support.THEME_WHATS_NEW);

        final int brandConfiguration = bundle.getInt(Support.THEME_BRAND_CONFIGURATION);

        final int marketAreaConfiguration = bundle.getInt(Support.THEME_MARKET_AREA_CONFIGURATION);

        final int vehicleConfiguration = bundle.getInt(Support.THEME_VEHICLE_CONFIGURATION);

        final String vehicleModel = bundle.getString(Support.THEME_VEHICLE_MODEL);
        final String parentOverlayExtra = bundle.getString(Support.THEME_PARENT_OVERLAY);
        final String parentOverlay = TextUtils.isEmpty(parentOverlayExtra)? null : parentOverlayExtra;
        final String groupName = bundle.getString(Support.THEME_GROUP);
        final String supportedVehicleModels = bundle.getString(Support.THEME_SUPPORTED_VEHICLE_MODELS);
        String[] supportedVehicleModelArray = supportedVehicleModels.split(";");
        final int vcSpecialPkgId = bundle.getInt(Support.THEME_VC_SPECIAL_PKG_ID);

        final String logString = String.format("name: %1$s, developer: %2$s, description: %3$s " +
                        "whatsNew: %4$s, supportedVehicleModels: %5$s, brandConfiguration: %6$s, " +
                        "marketAreaConfiguration %7$s, vehicleConfiguration %8$s, vehicleModel %9$s, " +
                        "parentOverlay %10$s, group %11$s, supportedVehicleModelArray %12$s, vcSpecialPkgId %13$s",
                name, developer, description, whatsNew, supportedVehicleModels, brandConfiguration,
                marketAreaConfiguration, vehicleConfiguration, vehicleModel, parentOverlay, groupName,
                Arrays.toString(supportedVehicleModelArray), vcSpecialPkgId);

        GLog.d(TAG, logString);
        return new MeaaTheme(resId, developer, description, whatsNew, applicationInfo.packageName,
                brandConfiguration, marketAreaConfiguration, vehicleConfiguration, vehicleModel,
                parentOverlay, groupName, supportedVehicleModelArray, vcSpecialPkgId, context);
    }

    private interface Support {
        String THEME_NAME = "Theme_Name";
        String THEME_DEVELOPER = "Theme_Developer";
        String THEME_DESCRIPTION = "Theme_Description";
        String THEME_WHATS_NEW = "Theme_WhatsNew";
        String THEME_BRAND_CONFIGURATION = "Theme_BrandConfiguration";
        String THEME_MARKET_AREA_CONFIGURATION = "Theme_MarketAreaConfiguration";
        String THEME_VEHICLE_CONFIGURATION = "Theme_VehicleConfiguration";
        String THEME_VEHICLE_MODEL = "Theme_VehicleModel";
        String THEME_PARENT_OVERLAY = "Theme_ParentOverlay";
        String THEME_GROUP = "Theme_Group";
        String THEME_SUPPORTED_VEHICLE_MODELS = "Theme_SupportedVehicleModels";
        String THEME_VC_SPECIAL_PKG_ID = "Theme_VcSpecialPackageId";
    }
}

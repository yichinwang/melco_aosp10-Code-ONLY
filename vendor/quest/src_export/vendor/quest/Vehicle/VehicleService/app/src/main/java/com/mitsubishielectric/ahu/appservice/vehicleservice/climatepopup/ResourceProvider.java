/**
 * @file ResourceProvider.java
 * @brief ResourceProvider class for handling resource is provider.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the resource id.
 */
class ResourceProvider {

    /**
     * Instance of the class.
     */
    private static final ResourceProvider RESOURCE_PROVIDER = new ResourceProvider();

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();


    /**
     * @brief Default constructor.
     */
    private ResourceProvider() {
    }

    /**
     * @return reference.
     * @breif Method to get the reference.
     */
    static ResourceProvider getInstance() {
        return RESOURCE_PROVIDER;
    }

    /**
     * @param context Current context
     * @param status Current status
     * @return status id status id
     * @throws ImageNotFoundError Image not found error
     */
    Drawable getMenuBarTriModeResourceGen2Models(Context context, int status) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, "MENU_BAR", "getTriModeIcon " + status);
        Drawable resourceDrawable = null;

        if (ScreenConfig.getInstance().isEightPointFourInch()) {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_24);
                    }
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_ON_MENUBAR_ICON_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_FLOOR_ON_MENUBAR_ICON_24);
                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        } else if (ScreenConfig.getInstance().isTenPointOneInchL()) {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_50);
                    }
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_ON_MENUBAR_ICON_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_FLOOR_ON_MENUBAR_ICON_50);
                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        } else {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_40);
                    }
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_ON_MENUBAR_ICON_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_FLOOR_ON_MENUBAR_ICON_40);
                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        }
        return resourceDrawable;
    }

    /**
     * @param context Current context
     * @param status  Current status
     * @return status id.
     * @throws ImageNotFoundError Image not found error
     */
    Drawable getMenuBarTriModeResource(Context context, int status) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, "MENU_BAR", "getTriModeIcon " + status);
        Drawable resourceDrawable = null;
        switch (status) {
            case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.MIX:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeResourceGen2Models(context, status);
                }
                break;
            default:
                throw new ImageNotFoundError("Related image not found for status " + status);
        }
        return resourceDrawable;
    }

    /**
     * @param context Current context
     * @param status  Current status
     * @return status id.
     * @throws ImageNotFoundError Image not found error
     */
    Drawable getMenuBarTriModeSelectedResource(Context context, int status) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, "MENU_BAR", "getTriModeIcon " + status);
        Drawable resourceDrawable = null;
        switch (status) {
            case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeSelectedResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeSelectedResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeSelectedResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.MIX:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeSelectedResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeSelectedResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeSelectedResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarTriModeSelectedResourceGen2Models(context, status);
                }
                break;
            default:
                throw new ImageNotFoundError("Related image not found for status " + status);
        }
        return resourceDrawable;
    }

    /**
     * @param context Current context
     * @param status  Current status
     * @return status id.
     * @throws ImageNotFoundError Image not found error
     */
    Drawable getMenuBarTriModeSelectedResourceGen2Models(Context context, int status) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, "MENU_BAR", "getTriModeIcon " + status);
        Drawable resourceDrawable = null;
        if (ScreenConfig.getInstance().isEightPointFourInch()) {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_SELECTED_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_SELECTED_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_SELECTED_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_SELECTED_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_SELECTED_24);
                    }
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_ON_MENUBAR_ICON_SELECTED_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_FLOOR_ON_MENUBAR_ICON_SELECTED_24);

                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        } else if (ScreenConfig.getInstance().isTenPointOneInchL()) {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_SELECTED_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_SELECTED_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_SELECTED_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_SELECTED_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_SELECTED_50);
                    }
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_ON_MENUBAR_ICON_SELECTED_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_FLOOR_ON_MENUBAR_ICON_SELECTED_50);

                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        } else {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_SELECTED_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_SELECTED_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_SELECTED_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_SELECTED_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_SELECTED_40);
                    }
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_ON_MENUBAR_ICON_SELECTED_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_DASHBOARD_FLOOR_ON_MENUBAR_ICON_SELECTED_40);

                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        }
        return resourceDrawable;
    }

    /**
     * @param context Current context
     * @param status  Current status
     * @return status id.
     * @throws ImageNotFoundError Image not found error
     */
    Drawable getMenuBarAirflowModeIconResourceGen2Models(Context context, int status) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, "MENU_BAR", "getAirflowModeIcon " + status);
        Drawable resourceDrawable = null;
        if (ScreenConfig.getInstance().isEightPointFourInch()) {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_24);
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_24);
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_24);
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_24);
                    }
                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        } else if (ScreenConfig.getInstance().isTenPointOneInchL()) {
            TraceLog.log(Log.INFO, "MENU_BAR", "is 10.1L");
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_50);
                    }
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_50);

                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        } else {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_40);
                    }
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_40);

                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        }
        return resourceDrawable;
    }


    /**
     * @param context Current context
     * @param status  Current status
     * @return status id.
     * @throws ImageNotFoundError Image not found error
     */
    Drawable getMenuBarAirflowModeIconResource(Context context, int status) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, "MENU_BAR", "getAirflowModeIcon " + status);
        Drawable resourceDrawable = null;
        switch (status) {
            case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_MENUBAR_RU_SELECTOR);

                } else {
                    resourceDrawable = getMenuBarAirflowModeIconResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_RU_SELECTOR);

                } else {
                    resourceDrawable = getMenuBarAirflowModeIconResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_FLOOR_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarAirflowModeIconResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.MIX:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_RU_SELECTOR);

                } else {
                    resourceDrawable = getMenuBarAirflowModeIconResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarAirflowModeIconResourceGen2Models(context,
                            status);
                }
                break;
            default:
                throw new ImageNotFoundError("Related image not found for status " + status);
        }
        return resourceDrawable;
    }

    /**
     * @param context Current context
     * @param status  Current status
     * @return status id.
     * @throws ImageNotFoundError Image not found error
     */
    Drawable getMenuBarAirflowModeSelectedResource(Context context, int status) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, "MENU_BAR", "getAirflowModeIcon " + status);
        Drawable resourceDrawable = null;
        switch (status) {
            case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarAirflowModeSelectedResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DASHBOARD_FLOOR_MENUBAR_RU_SELECTOR);

                } else {
                    resourceDrawable = getMenuBarAirflowModeSelectedResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_FLOOR_MENUBAR_RU_SELECTOR);

                } else {
                    resourceDrawable = getMenuBarAirflowModeSelectedResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.MIX:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_FLOOR_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarAirflowModeSelectedResourceGen2Models(context, status);
                }
                break;
            case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                if (ScreenConfig.getInstance().isPromasterVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_MENUBAR_637_SELECTOR);
                } else if (ScreenConfig.getInstance().isHdccVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_MENUBAR_HDCC_SELECTOR);
                } else if (ScreenConfig.getInstance().isDsVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_MENUBAR_DS_SELECTOR);
                } else if (ScreenConfig.getInstance().isDtVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_MENUBAR_DT_SELECTOR);
                } else if (ScreenConfig.getInstance().isRuVehicle()) {
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_MENUBAR_RU_SELECTOR);
                } else {
                    resourceDrawable = getMenuBarAirflowModeSelectedResourceGen2Models(
                            context, status);
                }
                break;
            default:
                throw new ImageNotFoundError("Related image not found for status " + status);
        }
        return resourceDrawable;
    }

    /**
     * @param context Current context
     * @param status  Current status
     * @return status id.
     * @throws ImageNotFoundError Image not found error
     */
    Drawable getMenuBarAirflowModeSelectedResourceGen2Models(Context context, int status) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, "MENU_BAR", "getAirflowModeIcon " + status);
        Drawable resourceDrawable = null;
        if (ScreenConfig.getInstance().isEightPointFourInch()) {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_SELECTED_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_SELECTED_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_SELECTED_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_SELECTED_24);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_SELECTED_24);
                    }
                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        } else if (ScreenConfig.getInstance().isTenPointOneInchL()) {
            TraceLog.log(Log.INFO, "MENU_BAR", "is 10.1L");
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_SELECTED_50);
                    }
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_SELECTED_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_SELECTED_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_SELECTED_50);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_SELECTED_50);

                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        } else {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    if (!mUtil.isPNetArchitecture()) {
                        resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                            .IC_AIRFLOW_DEFROST_ON_MENUBAR_ICON_SELECTED_40);
                    }
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DEFROST_FLOOR_ON_MENUBAR_ICON_SELECTED_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_FLOOR_ON_MENUBAR_ICON_SELECTED_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_FLOOR_ON_MENUBAR_ICON_SELECTED_40);

                    break;
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                        .IC_AIRFLOW_DASHBOARD_ON_MENUBAR_ICON_SELECTED_40);
                    break;
                default:
                    throw new ImageNotFoundError("Related image not found for status " + status);
            }
        }
        return resourceDrawable;
    }

    /**
     * @param context current context.
     * @param speed   value of the blower speed.
     * @brief Method is to get the drawable according to blower speed.
     */
    Drawable getMenuBarBlowerSpeedIcon(Context context, int speed) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, "MENU_BAR", "getBlowerSpeedIcon " + speed);
        Drawable resourceDrawable;
        if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.OFF) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_0_MENUBAR_ICON_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_ONE) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_1_MENUBAR_ICON_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_TWO) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_2_MENUBAR_ICON_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_THREE) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_3_MENUBAR_ICON_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_FOUR) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_4_MENUBAR_ICON_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_FIVE) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_5_MENUBAR_ICON_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_SIX) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_6_MENUBAR_ICON_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_SEVEN) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_7_MENUBAR_ICON_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.AUTO) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_0_MENUBAR_ICON_64);

        } else {
            throw new ImageNotFoundError("Related image not found for speed " + speed);
        }
        return resourceDrawable;
    }

    /**
     * @param context current context.
     * @param speed   value of the blower speed.
     * @brief Method is to get the drawable according to blower speed.
     */
    Drawable getMenuBarBlowerSpeedIconSelected(Context context, int speed) throws ImageNotFoundError {
        TraceLog.log(Log.INFO, "MENU_BAR", "getBlowerSpeedIcon " + speed);
        Drawable resourceDrawable;
        if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.OFF) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_0_MENUBAR_ICON_SELECTED_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_ONE) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_1_MENUBAR_ICON_SELECTED_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_TWO) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_2_MENUBAR_ICON_SELECTED_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_THREE) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_3_MENUBAR_ICON_SELECTED_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_FOUR) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_4_MENUBAR_ICON_SELECTED_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_FIVE) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_5_MENUBAR_ICON_SELECTED_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_SIX) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_6_MENUBAR_ICON_SELECTED_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.LEVEL_SEVEN) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_7_MENUBAR_ICON_SELECTED_64);

        } else if (speed == HvacServiceInterfaceConstants.BlowerFanSpeed.AUTO) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_INDICATOR_7_0_MENUBAR_ICON_SELECTED_64);

        } else {
            throw new ImageNotFoundError("Related image not found for speed " + speed);
        }
        return resourceDrawable;
    }

    /**
     * @param context  Current context.
     * @param isActive Climate visible or not
     * @return status id.
     * @breif Method to get the selected air flow mode auto status.
     */
    Drawable getMenuBarAirflowModeAutoResource(Context context, boolean isActive) {
        TraceLog.log(Log.INFO, "MENU_BAR", "getAirflowAutoModeIcon ");
        Drawable resourceDrawable;
        if (ScreenConfig.getInstance().isPromasterVehicle()) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_AIRFLOW_AUTO_MENUBAR_376_SELECTOR);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_AIRFLOW_AUTO_MENUBAR_HDCC_SELECTOR);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_AIRFLOW_AUTO_MENUBAR_DS_SELECTOR);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_AIRFLOW_AUTO_MENUBAR_DT_SELECTOR);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_AIRFLOW_AUTO_MENUBAR_RU_SELECTOR);
        } else {
            if (isActive) {
                resourceDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.IC_AIRFLOW_AUTO_MENUBAR_ICON_SELECTED_64);
            } else {
                resourceDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.IC_AIRFLOW_AUTO_ICON_MENUBAR_ICON_64);
            }
        }
        return resourceDrawable;
    }

    /**
     * @param context  Current context.
     * @param isActive Climate visible or not
     * @return status id.
     * @breif Method to get the Climate Off resource.
     */
    Drawable getMenuBarClimateOffResource(Context context, boolean isActive) {
        TraceLog.log(Log.INFO, "MENU_BAR", "getMenubarClimateOffIcon ");
        Drawable resourceDrawable;
        if (ScreenConfig.getInstance().isPromasterVehicle()) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_AIRFLOW_OFF_MENUBAR_376_SELECTOR);
        } else if (ScreenConfig.getInstance().isHdccVehicle()) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_AIRFLOW_OFF_MENUBAR_HDCC_SELECTOR);
        } else if (ScreenConfig.getInstance().isDsVehicle()) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_AIRFLOW_OFF_MENUBAR_DS_SELECTOR);
        } else if (ScreenConfig.getInstance().isDtVehicle()) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_AIRFLOW_OFF_MENUBAR_DT_SELECTOR);
        } else if (ScreenConfig.getInstance().isRuVehicle()) {
            resourceDrawable = Utils.getDrawableResource(context, UiResourceConstants
                .IC_AIRFLOW_OFF_MENUBAR_RU_SELECTOR);
        } else {
            if (isActive) {
                resourceDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.IC_AIRFLOW_OFF_MENUBAR_ICON_SELECTED_64);
            } else {
                resourceDrawable = Utils.getDrawableResource(context,
                    UiResourceConstants.IC_AIRFLOW_OFF_ICON_MENUBAR_ICON_64);
            }
        }
        return resourceDrawable;
    }

}

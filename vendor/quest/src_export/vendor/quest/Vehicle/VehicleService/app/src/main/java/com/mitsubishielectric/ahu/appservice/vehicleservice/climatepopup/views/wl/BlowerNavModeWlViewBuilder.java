/**
 * @file BlowerNavModeViewBuilder.java
 * @brief This is class for climate blower mode view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.ImageNotFoundError;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavModeViewBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Class to provide the climate temp popup view for WL car line (8.4 inch).
 */
class BlowerNavModeWlViewBuilder extends BlowerNavModeViewBuilder {

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * @param context Current context.
     * @param mode Blower mode.
     * @param zone Blower zone.
     * @brief Parameterize constructor.
     */
    BlowerNavModeWlViewBuilder(Context context, int zone, int mode) throws PopupBuilderException {
        super(context, mode, zone);
        String mName = checkZone(zone);
        setTitleText(mName);
    }

    @Override
    public void addClickListener(Context context) {
        TraceLog.entryLog();
        Intent windshildIntent = createActionIntent(context);
        windshildIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_MODE_CLICKED);
        windshildIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.BlowerModeRequestCode.MODE_WINDSHILD);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_MODE_CLICKED,
            windshildIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        getRemoteViews().setOnClickPendingIntent(R.id.windshild_blower, pendingIntent);

        Intent faceIntent = createActionIntent(context);
        faceIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_MODE_CLICKED);
        faceIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.BlowerModeRequestCode.MODE_FACE);
        PendingIntent facePendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_MODE_FACE_CLICKED,
            faceIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        getRemoteViews().setOnClickPendingIntent(R.id.face_blower, facePendingIntent);

        Intent feetIntent = createActionIntent(context);
        feetIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_MODE_CLICKED);
        feetIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.BlowerModeRequestCode.MODE_FEET);
        PendingIntent feetPendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_MODE_FEET_CLICKED,
            feetIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        getRemoteViews().setOnClickPendingIntent(R.id.feet_blower, feetPendingIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the button id.
     * @return Button id
     */
    @Override
    public int[] getButtonIds() {
        return new int[]{R.id.windshild_blower, R.id.face_blower, R.id.feet_blower};
    }

    /**
     * @breif Method to update the climate power details.
     * @param message Progress value.
     */
    private void setTitleText(String message) {
        getRemoteViews().setTextViewText(R.id.text_climate_popup_mode, message);
    }

    /**
     * @breif Method to check the zone.
     * @param zone Current zone.
     */
    private String checkZone(int zone) {
        String mName;
        switch (zone) {
            case HvacServiceInterfaceConstants.FeatureKind.TRI_MODE:
            case HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE:
                mName = Utils.getStringResource(getContext(), UiResourceConstants.VF_TEXT_FRONT_DEFROST);
                break;

            case HvacServiceInterfaceConstants.FeatureKind.REAR_MODE:
                mName = Utils.getStringResource(getContext(), UiResourceConstants.CF_TEXT_REAR_DEFROST_BUTTON);
                break;
            default:
                mName = Utils.getStringResource(getContext(), UiResourceConstants.VF_TEXT_FRONT_DEFROST);
        }
        return mName;
    }

    /**
     * @breif Method to update the climate temp details.
     * @param mode Blower mode.
     * @param zone Current zone
     */
    @Override
    public void setBlowerMode(int mode, int zone) throws PopupBuilderException {
        if (zone == HvacServiceInterfaceConstants.FeatureKind.REAR_MODE) {
            updateRearBlowerView(mode);
        } else {
            updateBlowerView(mode);
        }
        if ((mode == HvacServiceInterfaceConstants.ModeStatus.DEFROST
                || mode == HvacServiceInterfaceConstants.ModeStatus.MIX
                || mode == HvacServiceInterfaceConstants.ModeStatus.HILVI)
                && (zone == HvacServiceInterfaceConstants.FeatureKind.TRI_MODE
                        || zone == HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE)) {
            getRemoteViews().setTextColor(R.id.text_climate_popup_mode,
                    Utils.getResourceColor(getContext(), UiResourceConstants.COLOR_TRIMODE_POPUP_TEXT_SELECTED));
        } else {
            getRemoteViews().setTextColor(R.id.text_climate_popup_mode,
                    getDisabledColor());

        }
    }

    /**
     * @breif Method to update the climate popup view.
     * @param status Current blower mode
     */
    public Bundle updateRearBlowerView(int status) throws ImageNotFoundError {
        TraceLog.entryLog();
        int background;
        int icon;
        int background1;
        int icon1;
        int background2;
        int icon2;
        HashMap<Integer, Integer> visibilityMap = new HashMap<>();
        HashMap<Integer, Integer> backgroundResMap = new HashMap<>();
        visibilityMap.clear();
        backgroundResMap.clear();
        Bundle data = new Bundle();
        switch (status) {
            case HvacServiceInterfaceConstants.RearModeStatus.PNL_MD:
                getRemoteViews().setViewVisibility(R.id.face_highlight, View.VISIBLE);
                getRemoteViews().setViewVisibility(R.id.feet_highlight, View.GONE);
                getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.GONE);
                visibilityMap.put(R.id.face_highlight, View.VISIBLE);
                visibilityMap.put(R.id.feet_highlight, View.GONE);
                visibilityMap.put(R.id.windsheeld_highlight, View.GONE);
                background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.PANEL);
                getRemoteViews().setImageViewResource(R.id.face_icon_bg, background);
                backgroundResMap.put(R.id.face_icon_bg, background);
                icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.PANEL);
                getRemoteViews().setImageViewResource(R.id.face_icon, icon);
                backgroundResMap.put(R.id.face_icon, icon);
                background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background1);
                backgroundResMap.put(R.id.windshild_icon_bg, background1);
                icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                getRemoteViews().setImageViewResource(R.id.windshild_icon, icon1);
                backgroundResMap.put(R.id.windshild_icon, icon1);
                background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background2);
                backgroundResMap.put(R.id.feet_icon_bg, background2);
                icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                getRemoteViews().setImageViewResource(R.id.feet_icon, icon2);
                backgroundResMap.put(R.id.feet_icon, icon2);
                break;
            case HvacServiceInterfaceConstants.RearModeStatus.BI_LVL_MD:
                getRemoteViews().setViewVisibility(R.id.face_highlight, View.VISIBLE);
                getRemoteViews().setViewVisibility(R.id.feet_highlight, View.VISIBLE);
                getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.GONE);
                visibilityMap.put(R.id.face_highlight, View.VISIBLE);
                visibilityMap.put(R.id.feet_highlight, View.VISIBLE);
                visibilityMap.put(R.id.windsheeld_highlight, View.GONE);
                background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.PANEL);
                getRemoteViews().setImageViewResource(R.id.face_icon_bg, background);
                backgroundResMap.put(R.id.face_icon_bg, background);
                icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.PANEL);
                getRemoteViews().setImageViewResource(R.id.face_icon, icon);
                backgroundResMap.put(R.id.face_icon, icon);
                background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background1);
                backgroundResMap.put(R.id.feet_icon_bg, background1);
                icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                getRemoteViews().setImageViewResource(R.id.feet_icon, icon1);
                backgroundResMap.put(R.id.feet_icon, icon1);
                background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background2);
                backgroundResMap.put(R.id.windshild_icon_bg, background2);
                icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                getRemoteViews().setImageViewResource(R.id.windshild_icon, icon2);
                backgroundResMap.put(R.id.windshild_icon, icon2);
                break;

            case HvacServiceInterfaceConstants.RearModeStatus.FLR_MD:
                getRemoteViews().setViewVisibility(R.id.face_highlight, View.GONE);
                getRemoteViews().setViewVisibility(R.id.feet_highlight, View.VISIBLE);
                getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.GONE);
                visibilityMap.put(R.id.face_highlight, View.GONE);
                visibilityMap.put(R.id.feet_highlight, View.VISIBLE);
                visibilityMap.put(R.id.windsheeld_highlight, View.GONE);
                background = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background);
                backgroundResMap.put(R.id.windshild_icon_bg, background);
                icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                getRemoteViews().setImageViewResource(R.id.windshild_icon, icon);
                backgroundResMap.put(R.id.windshild_icon, icon);
                background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background1);
                backgroundResMap.put(R.id.feet_icon_bg, background1);
                icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                getRemoteViews().setImageViewResource(R.id.feet_icon, icon1);
                backgroundResMap.put(R.id.feet_icon, icon1);
                background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.PANEL);
                getRemoteViews().setImageViewResource(R.id.face_icon_bg, background2);
                backgroundResMap.put(R.id.face_icon_bg, background2);
                icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                    HvacServiceInterfaceConstants.ModeStatus.PANEL);
                getRemoteViews().setImageViewResource(R.id.face_icon, icon2);
                backgroundResMap.put(R.id.face_icon, icon2);
                break;

            default:
                TraceLog.log(ClimatePopUpConstant.TAG, "Default condition : no popup");
                throw new ImageNotFoundError("Default condition : " + status);
        }
        data.putSerializable(ClimatePopUpConstant.StatusHashMapDetails
            .CLIMATE_VISIBILITY_MAP, visibilityMap);
        data.putSerializable(ClimatePopUpConstant.StatusHashMapDetails
            .CLIMATE_BACKGROUND_MAP, backgroundResMap);
        TraceLog.exitLog();
        return data;
    }

    /**
     * @breif Method to update the climate popup view.
     * @param status Current blower mode
     */
    public Bundle updateBlowerView(int status) throws ImageNotFoundError {
        TraceLog.entryLog();
        int background;
        int icon;
        int background1;
        int icon1;
        int background2;
        int icon2;
        HashMap<Integer, Integer> visibilityMap = new HashMap<>();
        HashMap<Integer, Integer> backgroundResMap = new HashMap<>();
        visibilityMap.clear();
        backgroundResMap.clear();
        Bundle data = new Bundle();
        if (FeatureSetServiceManager.getInstance().isHvacFeatureAvailable(HvacServiceInterfaceConstants
            .FeatureKind.AIR_FLOW_MODE)) {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.GONE);
                    visibilityMap.put(R.id.face_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.feet_highlight, View.GONE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.GONE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background);
                    backgroundResMap.put(R.id.face_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon);
                    getRemoteViews().setBoolean(R.id.face_icon, "setEnabled", true);
                    backgroundResMap.put(R.id.face_icon, icon);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background1);
                    backgroundResMap.put(R.id.windshild_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon1);
                    getRemoteViews().setBoolean(R.id.windshild_icon, "setEnabled", false);
                    backgroundResMap.put(R.id.windshild_icon, icon1);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background2);
                    backgroundResMap.put(R.id.feet_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon2);
                    getRemoteViews().setBoolean(R.id.feet_icon, "setEnabled", false);
                    backgroundResMap.put(R.id.feet_icon, icon2);
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.GONE);
                    visibilityMap.put(R.id.face_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.feet_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.GONE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background);
                    backgroundResMap.put(R.id.face_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon);
                    getRemoteViews().setBoolean(R.id.face_icon, "setEnabled", true);
                    backgroundResMap.put(R.id.face_icon, icon);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background1);
                    backgroundResMap.put(R.id.feet_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon1);
                    getRemoteViews().setBoolean(R.id.feet_icon, "setEnabled", true);
                    backgroundResMap.put(R.id.feet_icon, icon1);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background2);
                    backgroundResMap.put(R.id.windshild_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon2);
                    getRemoteViews().setBoolean(R.id.windshild_icon, "setEnabled", false);
                    backgroundResMap.put(R.id.windshild_icon, icon2);
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.GONE);
                    visibilityMap.put(R.id.face_highlight, View.GONE);
                    visibilityMap.put(R.id.feet_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.GONE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background);
                    backgroundResMap.put(R.id.windshild_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon);
                    getRemoteViews().setBoolean(R.id.windshild_icon, "setEnabled", false);
                    backgroundResMap.put(R.id.windshild_icon, icon);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background1);
                    backgroundResMap.put(R.id.feet_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon1);
                    getRemoteViews().setBoolean(R.id.feet_icon, "setEnabled", true);
                    backgroundResMap.put(R.id.feet_icon, icon1);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background2);
                    backgroundResMap.put(R.id.face_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon2);
                    getRemoteViews().setBoolean(R.id.face_icon, "setEnabled", false);
                    backgroundResMap.put(R.id.face_icon, icon2);
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.face_highlight, View.GONE);
                    visibilityMap.put(R.id.feet_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.VISIBLE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background);
                    backgroundResMap.put(R.id.windshild_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon);
                    getRemoteViews().setBoolean(R.id.windshild_icon, "setEnabled", true);
                    backgroundResMap.put(R.id.windshild_icon, icon);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background1);
                    backgroundResMap.put(R.id.feet_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon1);
                    getRemoteViews().setBoolean(R.id.feet_icon, "setEnabled", true);
                    backgroundResMap.put(R.id.feet_icon, icon1);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background2);
                    backgroundResMap.put(R.id.face_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon2);
                    getRemoteViews().setBoolean(R.id.face_icon, "setEnabled", false);
                    backgroundResMap.put(R.id.face_icon, icon2);
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.face_highlight, View.GONE);
                    visibilityMap.put(R.id.feet_highlight, View.GONE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.VISIBLE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background);
                    backgroundResMap.put(R.id.windshild_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon);
                    getRemoteViews().setBoolean(R.id.windshild_icon, "setEnabled", true);
                    backgroundResMap.put(R.id.windshild_icon, icon);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background2);
                    backgroundResMap.put(R.id.feet_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon2);
                    getRemoteViews().setBoolean(R.id.feet_icon, "setEnabled", false);
                    backgroundResMap.put(R.id.feet_icon, icon2);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background1);
                    backgroundResMap.put(R.id.face_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon1);
                    getRemoteViews().setBoolean(R.id.face_icon, "setEnabled", false);
                    backgroundResMap.put(R.id.face_icon, icon1);
                    break;

                default:
                    TraceLog.log(ClimatePopUpConstant.TAG, "Default condition : no popup");
                    throw new ImageNotFoundError("Default condition : " + status);
            }
        } else {
            switch (status) {
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.GONE);
                    visibilityMap.put(R.id.face_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.feet_highlight, View.GONE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.GONE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background);
                    backgroundResMap.put(R.id.face_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon);
                    backgroundResMap.put(R.id.face_icon, icon);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background1);
                    backgroundResMap.put(R.id.windshild_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon1);
                    backgroundResMap.put(R.id.windshild_icon, icon1);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background2);
                    backgroundResMap.put(R.id.feet_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon2);
                    backgroundResMap.put(R.id.feet_icon, icon2);
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.GONE);
                    visibilityMap.put(R.id.face_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.feet_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.GONE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background);
                    backgroundResMap.put(R.id.face_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon);
                    backgroundResMap.put(R.id.face_icon, icon);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background1);
                    backgroundResMap.put(R.id.feet_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon1);
                    backgroundResMap.put(R.id.feet_icon, icon1);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background2);
                    backgroundResMap.put(R.id.windshild_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon2);
                    backgroundResMap.put(R.id.windshild_icon, icon2);
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.GONE);
                    visibilityMap.put(R.id.face_highlight, View.GONE);
                    visibilityMap.put(R.id.feet_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.GONE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background);
                    backgroundResMap.put(R.id.windshild_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon);
                    backgroundResMap.put(R.id.windshild_icon, icon);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background1);
                    backgroundResMap.put(R.id.feet_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon1);
                    backgroundResMap.put(R.id.feet_icon, icon1);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background2);
                    backgroundResMap.put(R.id.face_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon2);
                    backgroundResMap.put(R.id.face_icon, icon2);
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.face_highlight, View.GONE);
                    visibilityMap.put(R.id.feet_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.VISIBLE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background);
                    backgroundResMap.put(R.id.windshild_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon);
                    backgroundResMap.put(R.id.windshild_icon, icon);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background1);
                    backgroundResMap.put(R.id.feet_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon1);
                    backgroundResMap.put(R.id.feet_icon, icon1);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background2);
                    backgroundResMap.put(R.id.face_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon2);
                    backgroundResMap.put(R.id.face_icon, icon2);
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.face_highlight, View.GONE);
                    visibilityMap.put(R.id.feet_highlight, View.GONE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.VISIBLE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background);
                    backgroundResMap.put(R.id.windshild_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon);
                    backgroundResMap.put(R.id.windshild_icon, icon);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background2);
                    backgroundResMap.put(R.id.feet_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon2);
                    backgroundResMap.put(R.id.feet_icon, icon2);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background1);
                    backgroundResMap.put(R.id.face_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon1);
                    backgroundResMap.put(R.id.face_icon, icon1);
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.HILVI:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.GONE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.face_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.feet_highlight, View.GONE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.VISIBLE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background);
                    backgroundResMap.put(R.id.windshild_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon);
                    backgroundResMap.put(R.id.windshild_icon, icon);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background1);
                    backgroundResMap.put(R.id.face_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon1);
                    backgroundResMap.put(R.id.face_icon, icon1);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBg(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background2);
                    backgroundResMap.put(R.id.feet_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIcon(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon2);
                    backgroundResMap.put(R.id.feet_icon, icon2);
                    break;

                case HvacServiceInterfaceConstants.ModeStatus.TRI_LEVEL:
                    getRemoteViews().setViewVisibility(R.id.face_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.feet_highlight, View.VISIBLE);
                    getRemoteViews().setViewVisibility(R.id.windsheeld_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.face_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.feet_highlight, View.VISIBLE);
                    visibilityMap.put(R.id.windsheeld_highlight, View.VISIBLE);
                    background = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon_bg, background);
                    backgroundResMap.put(R.id.windshild_icon_bg, background);
                    icon = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.DEFROST);
                    getRemoteViews().setImageViewResource(R.id.windshild_icon, icon);
                    backgroundResMap.put(R.id.windshild_icon, icon);
                    background1 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon_bg, background1);
                    backgroundResMap.put(R.id.face_icon_bg, background1);
                    icon1 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.PANEL);
                    getRemoteViews().setImageViewResource(R.id.face_icon, icon1);
                    backgroundResMap.put(R.id.face_icon, icon1);
                    background2 = ClimatePopupUtil.getInstance().updateBlowerModeWlBgSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon_bg, background2);
                    backgroundResMap.put(R.id.feet_icon_bg, background2);
                    icon2 = ClimatePopupUtil.getInstance().updateBlowerModeWlIconSelected(getContext(),
                        HvacServiceInterfaceConstants.ModeStatus.FLOOR);
                    getRemoteViews().setImageViewResource(R.id.feet_icon, icon2);
                    backgroundResMap.put(R.id.feet_icon, icon2);
                    break;

                default:
                    TraceLog.log(ClimatePopUpConstant.TAG, "Default condition : no popup");
                    throw new ImageNotFoundError("Default condition : " + status);
            }
        }
        data.putSerializable(ClimatePopUpConstant.StatusHashMapDetails
            .CLIMATE_VISIBILITY_MAP, visibilityMap);
        data.putSerializable(ClimatePopUpConstant.StatusHashMapDetails
            .CLIMATE_BACKGROUND_MAP, backgroundResMap);
        TraceLog.exitLog();
        return data;
    }

    /**
     * @brief Method to get the color component for Disabled color
     * @return color component for disabled state
     */
    private int getDisabledColor() {
        ColorStateList colorStateList = getContext().getResources()
                .getColorStateList(hmi.common.resources.R.color.color_trimode_popup_bt_fg_text_color_1, null);
        return colorStateList.getColorForState(new int[]{},
                Utils.getResourceColor(getContext(), UiResourceConstants.COLOR_TRIMODE_POPUP_TEXT));
    }

    /**
     * @breif Method to update the climate power details.
     * @param zone Progress value.
     */
    Bundle getZoneStatusTextBundle(int zone) {
        String mName = checkZone(zone);
        Bundle bundle = new Bundle();
        bundle.putString(String.valueOf(R.id.text_climate_popup_mode), mName);
        return bundle;
    }

    /**
     * @breif Method to update the climate temp details.
     * @param mode temp value.
     * @param zone current zone
     */
    @Override
    public Bundle getBlowerModeUpdate(int mode, int zone) throws ImageNotFoundError {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        if (zone == HvacServiceInterfaceConstants.FeatureKind.REAR_MODE) {
            bundle = updateRearBlowerView(mode);
        } else {
            bundle = updateBlowerView(mode);
        }
        TraceLog.exitLog();
        return bundle;
    }

    /**
     * @breif Method to update the climate temp details.
     * @param speed temp value.
     */
    @Override
    public Bundle getBlowerSpeedUpdate(int speed) throws ImageNotFoundError {
        return null;
    }

    /**
     * @breif Method to update the text color
     * @param mode current mode.
     * @param zone current zone.
     */
    Bundle getTextColor(int mode, int zone) {
        Bundle bundle = new Bundle();
        if (zone == HvacServiceInterfaceConstants.FeatureKind.AIR_FLOW_MODE) {
            switch (mode) {
                case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                    bundle.putInt(String.valueOf(R.id.text_climate_popup_mode), Utils.getResourceColor(getContext(),
                            UiResourceConstants.COLOR_TRIMODE_POPUP_TEXT_SELECTED));
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.MIX:
                    bundle.putInt(String.valueOf(R.id.text_climate_popup_mode), Utils.getResourceColor(getContext(),
                            UiResourceConstants.COLOR_TRIMODE_POPUP_TEXT_SELECTED));
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                    bundle.putInt(String.valueOf(R.id.text_climate_popup_mode), getDisabledColor());
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                    bundle.putInt(String.valueOf(R.id.text_climate_popup_mode), getDisabledColor());
                    break;
                case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                    bundle.putInt(String.valueOf(R.id.text_climate_popup_mode), getDisabledColor());
                    break;
                default:
                    TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Inavlid mode");
            }
        }

        return bundle;
    }

    /**
     * @breif Method to update the icon color
     * @param mode current mode.
     */
    Bundle getIconColor(int mode) {
        Bundle bundle = new Bundle();
        switch (mode) {
            case HvacServiceInterfaceConstants.ModeStatus.DEFROST:
                bundle.putBoolean(String.valueOf(R.id.windshild_icon), true);
                bundle.putBoolean(String.valueOf(R.id.face_icon), false);
                bundle.putBoolean(String.valueOf(R.id.feet_icon), false);
                break;
            case HvacServiceInterfaceConstants.ModeStatus.MIX:
                bundle.putBoolean(String.valueOf(R.id.windshild_icon), true);
                bundle.putBoolean(String.valueOf(R.id.feet_icon), true);
                bundle.putBoolean(String.valueOf(R.id.face_icon), false);

                break;
            case HvacServiceInterfaceConstants.ModeStatus.PANEL:
                bundle.putBoolean(String.valueOf(R.id.windshild_icon), false);
                bundle.putBoolean(String.valueOf(R.id.feet_icon), false);
                bundle.putBoolean(String.valueOf(R.id.face_icon), true);

                break;
            case HvacServiceInterfaceConstants.ModeStatus.FLOOR:
                bundle.putBoolean(String.valueOf(R.id.windshild_icon), false);
                bundle.putBoolean(String.valueOf(R.id.face_icon), false);
                bundle.putBoolean(String.valueOf(R.id.feet_icon), true);
                break;
            case HvacServiceInterfaceConstants.ModeStatus.BILVI:
                bundle.putBoolean(String.valueOf(R.id.windshild_icon), false);
                bundle.putBoolean(String.valueOf(R.id.face_icon), true);
                bundle.putBoolean(String.valueOf(R.id.feet_icon), true);
                break;
            default:
                TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "Inavlid icon");
        }

        return bundle;
    }
}

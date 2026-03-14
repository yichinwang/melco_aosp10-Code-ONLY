/**
 * @file      ClimateNavDefrostWlViewBuilder.java
 * @brief     This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavDefrostViewBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the wl interface for the auto data upate.
 */
class ClimateNavDefrostWlViewBuilder extends ClimateNavDefrostViewBuilder {

    /**
     * @param context Current context.
     * @param defrostType Defrost type.
     * @brief Default constructor.
     */
    ClimateNavDefrostWlViewBuilder(Context context, int defrostType, int powerStatus)
            throws PopupBuilderException {
        super(context, defrostType);
        updatePowerStatus(powerStatus);
    }

    /**
     * @breif Method to update the power status data.
     * @param status Current power status.
     */
    private void updatePowerStatus(int status) {
        if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
                || status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
            getRemoteViews().setTextViewText(R.id.blower_off_button,
                    Utils.getStringResource(getContext(), UiResourceConstants.CF_TEXT_OFF_BUTTON));

        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
            getRemoteViews().setTextViewText(R.id.blower_off_button,
                    Utils.getStringResource(getContext(), UiResourceConstants.CF_TEXT_ON_BUTTON));
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "updatePowerStatus NOT EXPECTED VALUE : " + status);
        }
    }

    @Override
    public void addClickListener(Context context) {
        TraceLog.entryLog();
        Intent powerIntent = createActionIntent(context);
        powerIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_POWER_CLICKED);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
                ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_POWER_CLICKED,
                powerIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        getRemoteViews().setOnClickPendingIntent(R.id.blower_off_button, pendingIntent);

        Intent autoIntent = createActionIntent(context);
        autoIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
                ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_MAX_DEFROST_CLICKED);
        PendingIntent pendingIntentAuto = PendingIntent.getBroadcast(context.getApplicationContext(),
                ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_MAX_DEFROST_CLICKED,
                autoIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        getRemoteViews().setOnClickPendingIntent(R.id.climate_defrost_container, pendingIntentAuto);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get the button id.
     * @return Button id
     */
    @Override
    public int[] getButtonIds() {
        return new int[]{R.id.blower_off_button, R.id.climate_auto_container};
    }

    /**
     * @breif Method to set the arrow head margin.
     */
    @Override
    protected void setMargin() {
        int marginLeftValue = ClimatePopupUtil.getInstance()
                .getBottomLeftArrowPadding(mContext);
        TraceLog.log(Log.WARN, "MENU_POS", "Margin Left Blower " + marginLeftValue);
        mRemoteViews.setViewPadding(R.id.arrow_container, marginLeftValue,
                ClimatePopUpConstant.DEFAULT_INDEX_VALUE, ClimatePopUpConstant.DEFAULT_INDEX_VALUE,
                ClimatePopUpConstant.DEFAULT_INDEX_VALUE);
    }
}

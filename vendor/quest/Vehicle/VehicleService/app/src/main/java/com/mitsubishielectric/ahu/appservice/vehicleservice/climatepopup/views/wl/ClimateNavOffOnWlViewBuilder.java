/**
 * @file ClimateNavOffOnViewBuilder.java
 * @brief This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavOffOnViewBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the climate off.
 */
class ClimateNavOffOnWlViewBuilder extends ClimateNavOffOnViewBuilder {

    /**
     * @param context Current context
     * @param powerStatus Current power status.
     * @brief Default constructor.
     */
    ClimateNavOffOnWlViewBuilder(Context context, int powerStatus) throws PopupBuilderException {
        super(context, powerStatus);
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
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the button id.
     * @return Button id
     */
    @Override
    public int[] getButtonIds() {
        return new int[]{R.id.blower_off_button};
    }

    /**
     * @breif Method to update the climate power details.
     * @param status Progress value.
     */
    @Override
    public void setPowerStatus(int status) throws OutOfRangeException {
        if (status != HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
            && status != HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
            && status != HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
            && status != HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN
            && status != HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
            throw new OutOfRangeException("Wrong power range : " + status);
        }

        if (status == HvacServiceInterfaceConstants.SyncStatus.OFF) {
            getRemoteViews().setTextViewText(R.id.text_climate_popup_off,
                Utils.getStringResource(getContext(), UiResourceConstants.VF_TEXT_CLIMATE_OFF));
        } else {
            getRemoteViews().setTextViewText(R.id.text_climate_popup_off,
                Utils.getStringResource(getContext(), UiResourceConstants.CF_TEXT_POPUP_CLIMATE_ON));
        }
    }

    /**
     * @breif Method to update the climate power details.
     * @param status Progress value.
     */
    @Override
    public Bundle getPowerStatusTextBundle(int status) throws OutOfRangeException {
        if (status != HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
            && status != HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
            && status != HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
            && status != HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN
            && status != HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
            throw new OutOfRangeException("Wrong power range : " + status);
        }

        String statusText;
        String blowerText;
        if (status == HvacServiceInterfaceConstants.SyncStatus.OFF) {
            statusText = Utils.getStringResource(getContext(), UiResourceConstants.VF_TEXT_CLIMATE_OFF);
            blowerText = Utils.getStringResource(getContext(), UiResourceConstants.CF_TEXT_ON_BUTTON);

        } else {
            statusText = Utils.getStringResource(getContext(), UiResourceConstants.CF_TEXT_POPUP_CLIMATE_ON);
            blowerText = Utils.getStringResource(getContext(), UiResourceConstants.CF_TEXT_OFF_BUTTON);
        }
        Bundle bundle = new Bundle();
        bundle.putString(String.valueOf(R.id.text_climate_popup_off), statusText);
        bundle.putString(String.valueOf(R.id.blower_off_button), blowerText);
        return bundle;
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

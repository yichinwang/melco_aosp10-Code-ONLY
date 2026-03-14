/**
 * @file ClimateNavAutoWlViewBuilder.java
 * @brief This is class for climate auto view for the data update for Wl.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Siresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavAutoViewBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif Class to provide the wl interface for the auto data upate.
 */
class ClimateNavAutoWlViewBuilder extends ClimateNavAutoViewBuilder {

    /**
     * @param context Current context.
     * @param autoStatus Auto status.
     * @param powerStatus Power status.
     * @brief Default constructor.
     */
    ClimateNavAutoWlViewBuilder(Context context, int autoStatus,
                                int powerStatus) throws PopupBuilderException {
        super(context, autoStatus);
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

    /**
     * @brief Method to get the button id.
     * @return Button id
     */
    @Override
    public int[] getButtonIds() {
        int [] buttonIds;
        if (ScreenConfig.getInstance().isTenPointOneInchP()) {
            buttonIds = new int[] {R.id.climate_auto_container};
        } else {
            buttonIds = new int[]{R.id.blower_off_button, R.id.climate_auto_container};
        }
        return buttonIds;
    }
}

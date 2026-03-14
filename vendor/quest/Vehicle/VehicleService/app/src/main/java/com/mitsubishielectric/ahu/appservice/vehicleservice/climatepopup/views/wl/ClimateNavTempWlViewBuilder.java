/**
 * @file      ClimateNavTempWlViewBuilder.java
 * @brief     This is class for climate Temperature view wl for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavTempViewBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Class to provide the climate temp popup view.
 */
class ClimateNavTempWlViewBuilder extends ClimateNavTempViewBuilder {

    /**
     * @param context Current context.
     * @param tempStatus Current temp.
     * @brief Default constructor.
     */
    ClimateNavTempWlViewBuilder(Context context, int tempStatus,
                                       int powerStatus) throws PopupBuilderException {
        super(context, tempStatus);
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
                    "NOT EXPECTED VALUE : " + status);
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
}

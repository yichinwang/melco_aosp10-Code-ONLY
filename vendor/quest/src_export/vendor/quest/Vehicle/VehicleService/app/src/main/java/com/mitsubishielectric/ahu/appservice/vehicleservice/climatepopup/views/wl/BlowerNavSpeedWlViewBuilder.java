/**
 * @file BlowerNavSpeedWlViewBuilder.java
 * @brief This is class for climate blower speed view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.wl;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavSpeedViewBuilder;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Locale;

/**
 * @brief Class to provide the climate blower speed.
 */
public class BlowerNavSpeedWlViewBuilder extends BlowerNavSpeedViewBuilder {

    /**
     * @param context Current builder object.
     * @param status Current blower status.
     * @brief Default constructor.
     */
    BlowerNavSpeedWlViewBuilder(Context context, int status, int powerStatus) throws PopupBuilderException {
        super(context, status, powerStatus);
    }

    /**
     * @brief Method to set the margin details.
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
     * @brief Method to update the speed.
     * @param status current index.
     */
    @Override
    protected void setSpeedView(int status, RemoteViews view) throws OutOfRangeException {

        if (status < ClimatePopUpConstant.DEFAULT_INDEX_VALUE
            || status > ClimatePopUpConstant.BLOWER_MAX_SPEED) {
            throw new OutOfRangeException("Blower speed range error : " + status);
        }

        view.setTextViewText(R.id.segment_seven_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_SEVEN));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_SEVEN) {
            view.setViewVisibility(R.id.segment_seven_index, View.GONE);
            view.setViewVisibility(R.id.segment_seven_img, View.VISIBLE);
            view.setInt(R.id.segment_seven, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            view.setViewVisibility(R.id.segment_seven_index, View.VISIBLE);
            view.setViewVisibility(R.id.segment_seven_img, View.GONE);
            view.setInt(R.id.segment_seven, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        view.setTextViewText(R.id.segment_six_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_SIX));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_SIX) {
            view.setViewVisibility(R.id.segment_six_index, View.GONE);
            view.setViewVisibility(R.id.segment_six_img, View.VISIBLE);
            view.setInt(R.id.segment_six, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            view.setViewVisibility(R.id.segment_six_index, View.VISIBLE);
            view.setViewVisibility(R.id.segment_six_img, View.GONE);
            view.setInt(R.id.segment_six, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        view.setTextViewText(R.id.segment_five_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_FIVE));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_FIVE) {
            view.setViewVisibility(R.id.segment_five_index, View.GONE);
            view.setViewVisibility(R.id.segment_five_img, View.VISIBLE);
            view.setInt(R.id.segment_five, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            view.setViewVisibility(R.id.segment_five_index, View.VISIBLE);
            view.setViewVisibility(R.id.segment_five_img, View.GONE);
            view.setInt(R.id.segment_five, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        view.setTextViewText(R.id.segment_four_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_FOUR));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_FOUR) {
            view.setViewVisibility(R.id.segment_four_index, View.GONE);
            view.setViewVisibility(R.id.segment_four_img, View.VISIBLE);
            view.setInt(R.id.segment_four, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            view.setViewVisibility(R.id.segment_four_index, View.VISIBLE);
            view.setViewVisibility(R.id.segment_four_img, View.GONE);
            view.setInt(R.id.segment_four, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        view.setTextViewText(R.id.segment_three_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_THREE));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_THREE) {
            view.setViewVisibility(R.id.segment_three_index, View.GONE);
            view.setViewVisibility(R.id.segment_three_img, View.VISIBLE);
            view.setInt(R.id.segment_three, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            view.setViewVisibility(R.id.segment_three_index, View.VISIBLE);
            view.setViewVisibility(R.id.segment_three_img, View.GONE);
            view.setInt(R.id.segment_three, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        view.setTextViewText(R.id.segment_two_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_TWO));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_TWO) {
            view.setViewVisibility(R.id.segment_two_index, View.GONE);
            view.setViewVisibility(R.id.segment_two_img, View.VISIBLE);
            view.setInt(R.id.segment_two, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            view.setViewVisibility(R.id.segment_two_index, View.VISIBLE);
            view.setViewVisibility(R.id.segment_two_img, View.GONE);
            view.setInt(R.id.segment_two, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        view.setTextViewText(R.id.segment_one_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_ONE));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_ONE) {
            view.setViewVisibility(R.id.segment_one_index, View.GONE);
            view.setViewVisibility(R.id.segment_one_img, View.VISIBLE);
            view.setInt(R.id.segment_one, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            view.setViewVisibility(R.id.segment_one_index, View.VISIBLE);
            view.setViewVisibility(R.id.segment_one_img, View.GONE);
            view.setInt(R.id.segment_one, "setBackgroundResource",
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }
    }

    /**
     * @brief Update blower speed status update.
     * @param status Current speed  update.
     * @throws OutOfRangeException Out Of Range Exception
     */
    @Override
    protected Bundle updateStatusChange(int status) throws OutOfRangeException {

        if (status < ClimatePopUpConstant.DEFAULT_INDEX_VALUE
            || status > ClimatePopUpConstant.BLOWER_MAX_SPEED) {
            throw new OutOfRangeException("Blower speed range error : " + status);
        }

        HashMap<Integer, Integer> visibilityMap = new HashMap<>();
        HashMap<Integer, Integer> backgroundResMap = new HashMap<>();

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_SEVEN) {
            visibilityMap.put(R.id.segment_seven_index, View.GONE);
            visibilityMap.put(R.id.segment_seven_img, View.VISIBLE);
            backgroundResMap.put(R.id.segment_seven,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            visibilityMap.put(R.id.segment_seven_index, View.VISIBLE);
            visibilityMap.put(R.id.segment_seven_img, View.GONE);
            backgroundResMap.put(R.id.segment_seven,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_SIX) {
            visibilityMap.put(R.id.segment_six_index, View.GONE);
            visibilityMap.put(R.id.segment_six_img, View.VISIBLE);
            backgroundResMap.put(R.id.segment_six,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            visibilityMap.put(R.id.segment_six_index, View.VISIBLE);
            visibilityMap.put(R.id.segment_six_img, View.GONE);
            backgroundResMap.put(R.id.segment_six,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_FIVE) {
            visibilityMap.put(R.id.segment_five_index, View.GONE);
            visibilityMap.put(R.id.segment_five_img, View.VISIBLE);
            backgroundResMap.put(R.id.segment_five,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            visibilityMap.put(R.id.segment_five_index, View.VISIBLE);
            visibilityMap.put(R.id.segment_five_img, View.GONE);
            backgroundResMap.put(R.id.segment_five,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_FOUR) {
            visibilityMap.put(R.id.segment_four_index, View.GONE);
            visibilityMap.put(R.id.segment_four_img, View.VISIBLE);
            backgroundResMap.put(R.id.segment_four,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            visibilityMap.put(R.id.segment_four_index, View.VISIBLE);
            visibilityMap.put(R.id.segment_four_img, View.GONE);
            backgroundResMap.put(R.id.segment_four,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_THREE) {
            visibilityMap.put(R.id.segment_three_index, View.GONE);
            visibilityMap.put(R.id.segment_three_img, View.VISIBLE);
            backgroundResMap.put(R.id.segment_three,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            visibilityMap.put(R.id.segment_three_index, View.VISIBLE);
            visibilityMap.put(R.id.segment_three_img, View.GONE);
            backgroundResMap.put(R.id.segment_three,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_TWO) {
            visibilityMap.put(R.id.segment_two_index, View.GONE);
            visibilityMap.put(R.id.segment_two_img, View.VISIBLE);
            backgroundResMap.put(R.id.segment_two,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            visibilityMap.put(R.id.segment_two_index, View.VISIBLE);
            visibilityMap.put(R.id.segment_two_img, View.GONE);
            backgroundResMap.put(R.id.segment_two,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_ONE) {
            visibilityMap.put(R.id.segment_one_index, View.GONE);
            visibilityMap.put(R.id.segment_one_img, View.VISIBLE);
            backgroundResMap.put(R.id.segment_one,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg_selected);
        } else {
            visibilityMap.put(R.id.segment_one_index, View.VISIBLE);
            visibilityMap.put(R.id.segment_one_img, View.GONE);
            backgroundResMap.put(R.id.segment_one,
                hmi.common.resources.R.drawable.popup_notification_bt_1_bg);
        }
        Bundle data = new Bundle();
        data.putSerializable(ClimatePopUpConstant.StatusHashMapDetails
            .CLIMATE_VISIBILITY_MAP, visibilityMap);
        data.putSerializable(ClimatePopUpConstant.StatusHashMapDetails
            .CLIMATE_BACKGROUND_MAP, backgroundResMap);
        return data;
    }
}

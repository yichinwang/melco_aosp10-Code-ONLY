/**
 * @file BlowerNavSpeedViewBuilder.java
 * @brief This is class for climate blower speed view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ScreenConfig;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Locale;

/**
 * @brief Class to provide the climate blower speed.
 */
public class BlowerNavSpeedViewBuilder extends ViewsConfiguration {

    /**
     * Instance of remote view.
     */
    protected RemoteViews mRemoteViews;

    /**
     * Instance of the context.
     */
    protected Context mContext;

    /**
     * Instance of ScreenConfig.
     */
    private ScreenConfig mScreenConfig;

    /**
     * @brief Default constructor.
     */
    protected BlowerNavSpeedViewBuilder(Context context, int status, int powerStatus)
        throws PopupBuilderException {
        mContext = context;
        mRemoteViews = createBlowerProgressView(context);
        initClickEvent(mRemoteViews);
        setSpeedView(status, mRemoteViews);
        setPowerStatus(powerStatus, mRemoteViews);
        constructorMethodCall();
    }

    /**
     * @brief Default constructor.
     */
    private BlowerNavSpeedViewBuilder(Builder builder) throws PopupBuilderException {
        mScreenConfig = ScreenConfig.getInstance();
        mContext = builder.mContext;
        mRemoteViews = createBlowerProgressView(builder.mContext);
        initClickEvent(mRemoteViews);
        setSpeedView(builder.mStatus, mRemoteViews);
        setPowerStatus(builder.mPowerStatus, mRemoteViews);
        constructorMethodCall();
    }

    /**
     * @breif Method to set margin of view in layout
     */
    private void constructorMethodCall()  {
        setMargin();
    }

    /**
     * @param context Current context.
     * @return Remote views.
     * @breif Method to create the Remote view for the Climate blower speed view.
     */
    private RemoteViews createBlowerProgressView(Context context) {
        TraceLog.log(Log.WARN, "MENU_POS", "createBlowerProgressView remote");
        return new RemoteViews(context.getPackageName(), R.layout.climate_nav_bar_blowe_speed_view);
    }

    /**
     * @return Remote views.
     * @breif Method to create the Remote view for the Climate blower speed click event.
     */
    private void initClickEvent(RemoteViews view) {
        TraceLog.log(Log.WARN, "MENU_POS", "initClickEvent remote");

        //Click pending intent
        Intent intentOne = createActionIntent(mContext);
        intentOne.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED);
        intentOne.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.BlowerSpeedRange.RANGE_ONE);
        PendingIntent pendingIntentOne = PendingIntent.getBroadcast(mContext.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_ONE,
            intentOne, PendingIntent.FLAG_UPDATE_CURRENT);
        view.setOnClickPendingIntent(R.id.segment_one, pendingIntentOne);
        getmIntentList().add(intentOne);

        //Click pending intent
        Intent intentTwo = createActionIntent(mContext);
        intentTwo.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED);
        intentTwo.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.BlowerSpeedRange.RANGE_TWO);
        PendingIntent pendingIntentTwo = PendingIntent.getBroadcast(mContext.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_TWO,
            intentTwo, PendingIntent.FLAG_UPDATE_CURRENT);
        view.setOnClickPendingIntent(R.id.segment_two, pendingIntentTwo);
        getmIntentList().add(intentTwo);

        //Click pending intent
        Intent intentThree = createActionIntent(mContext);
        intentThree.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED);
        intentThree.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.BlowerSpeedRange.RANGE_THREE);
        PendingIntent pendingIntentThree = PendingIntent.getBroadcast(mContext.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_THREE,
            intentThree, PendingIntent.FLAG_UPDATE_CURRENT);
        view.setOnClickPendingIntent(R.id.segment_three, pendingIntentThree);
        getmIntentList().add(intentThree);

        //Click pending intent
        Intent intentFour = createActionIntent(mContext);
        intentFour.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED);
        intentFour.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.BlowerSpeedRange.RANGE_FOUR);
        PendingIntent pendingIntentFour = PendingIntent.getBroadcast(mContext.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_FOUR,
            intentFour, PendingIntent.FLAG_UPDATE_CURRENT);
        view.setOnClickPendingIntent(R.id.segment_four, pendingIntentFour);
        getmIntentList().add(intentFour);

        //Click pending intent
        Intent intentFive = createActionIntent(mContext);
        intentFive.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED);
        intentFive.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.BlowerSpeedRange.RANGE_FIVE);
        PendingIntent pendingIntentFive = PendingIntent.getBroadcast(mContext.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_FIVE,
            intentFive, PendingIntent.FLAG_UPDATE_CURRENT);
        view.setOnClickPendingIntent(R.id.segment_five, pendingIntentFive);
        getmIntentList().add(intentFive);

        //Click pending intent
        Intent intentSix = createActionIntent(mContext);
        intentSix.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED);
        intentSix.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.BlowerSpeedRange.RANGE_SIX);
        PendingIntent pendingIntentSix = PendingIntent.getBroadcast(mContext.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_SIX,
            intentSix, PendingIntent.FLAG_UPDATE_CURRENT);
        view.setOnClickPendingIntent(R.id.segment_six, pendingIntentSix);
        getmIntentList().add(intentSix);

        //Click pending intent
        Intent intentSeven = createActionIntent(mContext);
        intentSeven.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED);
        intentSeven.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_STATUS,
            ClimatePopUpConstant.BlowerSpeedRange.RANGE_SEVEN);
        PendingIntent pendingIntentSeven = PendingIntent.getBroadcast(mContext.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_BLOWER_CLICKED_SEVEN,
            intentSeven, PendingIntent.FLAG_UPDATE_CURRENT);
        view.setOnClickPendingIntent(R.id.segment_seven, pendingIntentSeven);
        getmIntentList().add(intentSeven);


        Intent powerIntent = createActionIntent(mContext);
        powerIntent.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_POWER_CLICKED);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(mContext.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_POWER_CLICKED,
            powerIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        view.setOnClickPendingIntent(R.id.blower_off_button, pendingIntent);
        getmIntentList().add(powerIntent);
    }

    /**
     * @param status current index.
     * @brief Method to update the speed.
     */
    protected void setSpeedView(int status, RemoteViews view) throws OutOfRangeException {

        if (status < ClimatePopUpConstant.DEFAULT_INDEX_VALUE
            || status > ClimatePopUpConstant.BLOWER_MAX_SPEED) {
            throw new OutOfRangeException("Blower speed range error : " + status);
        }

        view.setTextViewText(R.id.segment_seven_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_SEVEN));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_SEVEN) {
            view.setViewVisibility(R.id.segment_seven_img, View.VISIBLE);
            setBackgroundTextColor(view, R.id.segment_seven_index, UiResourceConstants.COLOR_POPUP_SELECTED);
        } else {
            view.setViewVisibility(R.id.segment_seven_img, View.GONE);
        }

        view.setTextViewText(R.id.segment_six_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_SIX));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_SIX) {
            view.setViewVisibility(R.id.segment_six_img, View.VISIBLE);
            setBackgroundTextColor(view, R.id.segment_six_index, UiResourceConstants.COLOR_POPUP_SELECTED);
        } else {
            view.setViewVisibility(R.id.segment_six_img, View.GONE);
        }

        view.setTextViewText(R.id.segment_five_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_FIVE));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_FIVE) {
            view.setViewVisibility(R.id.segment_five_img, View.VISIBLE);
            setBackgroundTextColor(view, R.id.segment_five_index, UiResourceConstants.COLOR_POPUP_SELECTED);
        } else {
            view.setViewVisibility(R.id.segment_five_img, View.GONE);
        }

        view.setTextViewText(R.id.segment_four_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_FOUR));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_FOUR) {
            view.setViewVisibility(R.id.segment_four_img, View.VISIBLE);
            setBackgroundTextColor(view, R.id.segment_four_index, UiResourceConstants.COLOR_POPUP_SELECTED);
        } else {
            view.setViewVisibility(R.id.segment_four_img, View.GONE);
        }

        view.setTextViewText(R.id.segment_three_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_THREE));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_THREE) {
            view.setViewVisibility(R.id.segment_three_img, View.VISIBLE);
            setBackgroundTextColor(view, R.id.segment_three_index, UiResourceConstants.COLOR_POPUP_SELECTED);
        } else {
            view.setViewVisibility(R.id.segment_three_img, View.GONE);
        }

        view.setTextViewText(R.id.segment_two_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_TWO));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_TWO) {
            view.setViewVisibility(R.id.segment_two_img, View.VISIBLE);
            setBackgroundTextColor(view, R.id.segment_two_index, UiResourceConstants.COLOR_POPUP_SELECTED);
        } else {
            view.setViewVisibility(R.id.segment_two_img, View.GONE);
        }

        view.setTextViewText(R.id.segment_one_index, String.format(Locale.ENGLISH,
            "%d", ClimatePopUpConstant.BlowerSpeedRange.RANGE_ONE));
        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_ONE) {
            view.setViewVisibility(R.id.segment_one_img, View.VISIBLE);
            setBackgroundTextColor(view, R.id.segment_one_index, UiResourceConstants.COLOR_POPUP_SELECTED);
        } else {
            view.setViewVisibility(R.id.segment_one_img, View.GONE);
        }
    }

    private void setBackgroundTextColor(RemoteViews view, int textViewId, String textColor) {
        view.setTextColor(textViewId,
            Utils.getResourceColor(mContext, textColor));
    }

    /**
     * @param status Current power status.
     * @breif Method to update the power status data.
     */
    private void setPowerStatus(int status, RemoteViews views) throws OutOfRangeException {
        if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
            || status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
            || status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
            || status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
            views.setTextViewText(R.id.blower_off_button,
                Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_OFF_BUTTON));

        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
            views.setTextViewText(R.id.blower_off_button,
                Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_ON_BUTTON));
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "updatePowerStatus NOT EXPECTED VALUE : " + status);
            throw new OutOfRangeException("Wrong Power status :" + status);
        }
    }

    /**
     * @param speed       temp value.
     * @param powerStatus Current power status
     * @breif Method to update the climate temp details.
     */
    public Bundle getBlowerSpeedUpdate(int speed, int powerStatus) throws OutOfRangeException {
        Bundle update = updateStatusChange(speed);
        update.putSerializable(ClimatePopUpConstant.StatusHashMapDetails.CLIMATE_TEXT_MAP,
            updatePowerStatus(powerStatus));
        return update;
    }

    /**
     * @breif Method to set margin of view in layout
     */
    @Override
    protected void setMargin() {
        if (mScreenConfig.getNavBarItemsCount()
            == VehicleServiceConstants.NavBarItemCount.SIX) {
            int marginTopValue;
            switch (mScreenConfig.getComfortIconPosition()) {
                case VehicleServiceConstants.NavBarItemCount.ONE:
                    marginTopValue = (int) mContext.getResources()
                        .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_1);
                    break;
                case VehicleServiceConstants.NavBarItemCount.TWO:
                    marginTopValue = (int) mContext.getResources()
                        .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_2);
                    break;
                case VehicleServiceConstants.NavBarItemCount.THREE:
                    marginTopValue = (int) mContext.getResources()
                        .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_3);
                    break;
                case VehicleServiceConstants.NavBarItemCount.FOUR:
                    marginTopValue = (int) mContext.getResources()
                        .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_4);
                    break;
                case VehicleServiceConstants.NavBarItemCount.FIVE:
                    marginTopValue = (int) mContext.getResources()
                        .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_5);
                    break;
                case VehicleServiceConstants.NavBarItemCount.SIX:
                    marginTopValue = (int) mContext.getResources()
                        .getDimension(R.dimen.climate_nav_down_arrow_margin_left_6_6);
                    break;
                default:
                    marginTopValue = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;
                    break;
            }

            TraceLog.log(Log.WARN, "MENU_POS", "Margin Top Blower " + marginTopValue);
            mRemoteViews.setViewPadding(R.id.ll_img_comfort_popup_left,
                ClimatePopUpConstant.DEFAULT_INDEX_VALUE, marginTopValue,
                ClimatePopUpConstant.DEFAULT_INDEX_VALUE,
                ClimatePopUpConstant.DEFAULT_INDEX_VALUE);

        }
    }


    /**
     * @param status Current power status.
     * @breif Method to update the power status data.
     */
    private HashMap<Integer, String> updatePowerStatus(int status) throws OutOfRangeException {
        HashMap<Integer, String> data = new HashMap<>();
        if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_AUTO
            || status == HvacServiceInterfaceConstants.PowerIndicationStatus.AUTO_MODE_MAN
            || status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_AUTO
            || status == HvacServiceInterfaceConstants.PowerIndicationStatus.MANUAL_MODE_MAN) {
            data.put(R.id.blower_off_button,
                Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_OFF_BUTTON));

        } else if (status == HvacServiceInterfaceConstants.PowerIndicationStatus.OFF) {
            data.put(R.id.blower_off_button,
                Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_ON_BUTTON));
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "updatePowerStatus NOT EXPECTED VALUE : " + status);
            throw new OutOfRangeException("Wrong Power status :" + status);
        }
        return data;
    }

    /**
     * @param status Current speed  update.
     * @throws OutOfRangeException  Out Of Range Exception
     */
    protected Bundle updateStatusChange(int status) throws OutOfRangeException {

        if (status < ClimatePopUpConstant.DEFAULT_INDEX_VALUE
            || status > ClimatePopUpConstant.BLOWER_MAX_SPEED) {
            throw new OutOfRangeException("Blower speed range error : " + status);
        }

        HashMap<Integer, Integer> visibilityMap = new HashMap<>();
        HashMap<Integer, Integer> textcolorMap = new HashMap<>();

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_SEVEN) {
            visibilityMap.put(R.id.segment_seven_img, View.VISIBLE);
            textcolorMap.put(R.id.segment_seven_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_SELECTED));
        } else {
            visibilityMap.put(R.id.segment_seven_img, View.GONE);
            textcolorMap.put(R.id.segment_seven_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_DISABLED));

        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_SIX) {
            visibilityMap.put(R.id.segment_six_img, View.VISIBLE);
            textcolorMap.put(R.id.segment_six_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_SELECTED));
        } else {
            visibilityMap.put(R.id.segment_six_img, View.GONE);
            textcolorMap.put(R.id.segment_six_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_DISABLED));
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_FIVE) {
            visibilityMap.put(R.id.segment_five_img, View.VISIBLE);
            textcolorMap.put(R.id.segment_five_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_SELECTED));
        } else {
            visibilityMap.put(R.id.segment_five_img, View.GONE);
            textcolorMap.put(R.id.segment_five_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_DISABLED));
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_FOUR) {
            visibilityMap.put(R.id.segment_four_img, View.VISIBLE);
            textcolorMap.put(R.id.segment_four_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_SELECTED));
        } else {
            visibilityMap.put(R.id.segment_four_img, View.GONE);
            textcolorMap.put(R.id.segment_four_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_DISABLED));
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_THREE) {
            visibilityMap.put(R.id.segment_three_img, View.VISIBLE);
            textcolorMap.put(R.id.segment_three_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_SELECTED));
        } else {
            visibilityMap.put(R.id.segment_three_img, View.GONE);
            textcolorMap.put(R.id.segment_three_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_DISABLED));
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_TWO) {
            visibilityMap.put(R.id.segment_two_img, View.VISIBLE);
            textcolorMap.put(R.id.segment_two_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_SELECTED));
        } else {
            visibilityMap.put(R.id.segment_two_img, View.GONE);
            textcolorMap.put(R.id.segment_two_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_DISABLED));
        }

        if (status == ClimatePopUpConstant.BlowerSpeedRange.RANGE_ONE) {
            visibilityMap.put(R.id.segment_one_img, View.VISIBLE);
            textcolorMap.put(R.id.segment_one_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_SELECTED));
        } else {
            visibilityMap.put(R.id.segment_one_img, View.GONE);
            textcolorMap.put(R.id.segment_one_index, Utils.getResourceColor(mContext,
                    UiResourceConstants.COLOR_POPUP_DISABLED));
        }
        HashMap<Integer, Integer> backgroundResMap = new HashMap<>();
        Bundle data = new Bundle();

        data.putSerializable(ClimatePopUpConstant.StatusHashMapDetails
            .CLIMATE_VISIBILITY_MAP, visibilityMap);
        data.putSerializable(ClimatePopUpConstant.StatusHashMapDetails
            .CLIMATE_BACKGROUND_MAP, backgroundResMap);
        data.putSerializable(ClimatePopUpConstant.StatusHashMapDetails
            .CLIMATE_COLOR_MAP, textcolorMap);
        return data;
    }

    /**
     * @return Button id
     * @brief Method to get the button id.
     */
    @Override
    public int[] getButtonIds() {
        return new int[]{R.id.segment_seven, R.id.segment_six, R.id.segment_five, R.id.segment_four,
            R.id.segment_three, R.id.segment_one, R.id.segment_two, R.id.blower_off_button};
    }

    /**
     * @brief Builder instance provider.
     */
    public static class Builder {

        /**
         * Instance of the context.
         */
        private Context mContext;

        /**
         * Instance of the status.
         */
        private int mStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Instance of the power status.
         */
        private int mPowerStatus = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Default constructor
         */
        private Builder(Context context) {
            this.mContext = context;
        }

        /**
         * @return Class instance.
         * @brief Method to provide the default instance.
         */
        public static Builder newInstance(Context context) {
            return new Builder(context);
        }

        /**
         * @param autoStatus set auto status value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public Builder setBlowerStatus(int autoStatus) {
            this.mStatus = autoStatus;
            return this;
        }

        /**
         * @param powerStatus set Power status value.
         * @return Class instance.
         * @brief Method to set the command.
         */
        public Builder setPowerStatus(int powerStatus) {
            this.mPowerStatus = powerStatus;
            return this;
        }

        /**
         * @return Class instance.
         * @brief Method to build the instance of the required class.
         */
        public BlowerNavSpeedViewBuilder build() throws PopupBuilderException {
            return new BlowerNavSpeedViewBuilder(this);
        }
    }

    /**
     * @return Remote views.
     * @breif Method to get the remote views.
     */
    public RemoteViews getRemoteViews() {
        return mRemoteViews;
    }
}

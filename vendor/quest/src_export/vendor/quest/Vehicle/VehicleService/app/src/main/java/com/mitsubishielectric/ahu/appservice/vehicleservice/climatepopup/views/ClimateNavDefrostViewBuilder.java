/**
 * @file      ClimateNavDefrostViewBuilder.java
 * @brief     This is class for climate power view for the data update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Context;
import android.util.Log;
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

/**
 * @brief Class to provide the climate off.
 */
public class ClimateNavDefrostViewBuilder extends ViewsConfiguration {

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
    public ClimateNavDefrostViewBuilder(Context context, int defrostType) throws PopupBuilderException {
        mContext = context;
        mRemoteViews = createDriverTempView(context);
        constructorMethodCall(context);
        updateText(defrostType);
    }

    /**
     * @brief Default constructor.
     */
    private ClimateNavDefrostViewBuilder(Builder builder) throws PopupBuilderException {
        mScreenConfig = ScreenConfig.getInstance();
        mContext = builder.mContext;
        mRemoteViews = createDriverTempView(builder.mContext);
        constructorMethodCall(builder.mContext);
        updateText(builder.mDefrostType);
    }

    /**
     * @breif Method to create the Remote view for the Climate power.
     * @param context Current context.
     * @return Remote views.
     */
    private RemoteViews createDriverTempView(Context context) {
        return new RemoteViews(context.getPackageName(), R.layout.climate_nav_bar_defrost_popup);
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     */
    public void addClickListener(Context context) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set margin of view in layout
     * @param context Current context.
     */
    private void constructorMethodCall(Context context)  {
        setMargin();
        addClickListener(context);
    }

    /**
     * @breif Method to set the text
     */
    private void updateText(int type) throws OutOfRangeException {
        String maxText;
        switch (type) {
            case HvacServiceInterfaceConstants.FeatureKind.FRONT_DEFROST:
                maxText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_MAX_DEFROST_BUTTON);

                break;
            case HvacServiceInterfaceConstants.FeatureKind.REAR_DEFROST:

                maxText = Utils.getStringResource(mContext, UiResourceConstants.CF_CLIMATE_REAR_TEXT);
                break;
            case HvacServiceInterfaceConstants.FeatureKind.MAX_DEFROST:

                maxText = Utils.getStringResource(mContext, UiResourceConstants.CF_TEXT_MAX_DEFROST_BUTTON);
                break;
            default:
                throw new OutOfRangeException("Wrong Defrost status type : " + type);
        }

        mRemoteViews.setTextViewText(R.id.text_climate_def_popup, maxText);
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
     * @brief Builder instance provider. */
    public static class Builder {
        /**
         * Instance of the context.
         */
        private Context mContext;

        /**
         * Instance of the context.
         */
        private int mDefrostType = ClimatePopUpConstant.DEFAULT_INDEX_VALUE;

        /**
         * Default constructor*/
        private Builder(Context context) {
            this.mContext = context;
        }

        /**
         * @brief Method to provide the default instance.
         * @return Class instance.
         */
        public static Builder newInstance(Context context) {
            return new Builder(context);
        }

        /**
         * @brief Method to set the command.
         * @param defType set def type.
         * @return Class instance.
         */
        public Builder setDefrostType(int defType) {
            this.mDefrostType = defType;
            return this;
        }

        /**
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public ClimateNavDefrostViewBuilder build() throws PopupBuilderException {
            return new ClimateNavDefrostViewBuilder(this);
        }
    }

    /**
     * @breif Method to get the remote views.
     * @return Remote views.
     */
    public RemoteViews getRemoteViews() {
        return mRemoteViews;
    }

    /**
     * @breif Method to get the context.
     * @return Current context.
     */
    public Context getContext() {
        return mContext;
    }
}

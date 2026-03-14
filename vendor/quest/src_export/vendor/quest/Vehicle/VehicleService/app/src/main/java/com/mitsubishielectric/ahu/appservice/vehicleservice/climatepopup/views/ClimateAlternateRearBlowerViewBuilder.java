/**
 * @file ClimateAlternateRearActivationViewBuilder.java
 * @brief This is class for climate alternate rear blower view.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.PopupBuilderException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.receiver.PopupReceiver;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class to provide the climate alternate rear blower.
 */
public class ClimateAlternateRearBlowerViewBuilder extends ViewsConfiguration {

    /**
     * Instance of remote view.
     */
    protected RemoteViews mRemoteViews;

    /**
     * Instance of the context.
     */
    protected Context mContext;

    /**
     * Member variable to hold the instance of PopupControlManager.
     */
    private PopupControlManager mPopupControlManager;

    /**
     * List to store the intents.
     */
    private List<Intent> mIntentList = new ArrayList<Intent>();

    /**
     * @brief Default constructor.
     */
    public ClimateAlternateRearBlowerViewBuilder(Context context) throws PopupBuilderException {
        mContext = context;
        mRemoteViews = createAlternateRearBlowerView(context);
        mPopupControlManager = PopupControlManager.getInstance();
        addClickListener(context);
        setMargin();
    }

    /**
     * @brief Default constructor.
     */
    private ClimateAlternateRearBlowerViewBuilder(Builder builder) throws PopupBuilderException {
        mContext = builder.mContext;
        mRemoteViews = createAlternateRearBlowerView(builder.mContext);
        mPopupControlManager = PopupControlManager.getInstance();
        addClickListener(builder.mContext);
        setMargin();
    }

    /**
     * @breif Method to create the Remote view for the Climate power.
     * @param context Current context.
     * @return Remote views.
     */
    public final RemoteViews createAlternateRearBlowerView(Context context) {
        return new RemoteViews(context.getPackageName(), R.layout.blower_rear_popup);
    }

    /**
     * @brief Method to get the Climate off view.
     * @param context Current context.
     */
    public final void addClickListener(Context context) {
        TraceLog.entryLog();
        Intent frontalModeIntent1 = mPopupControlManager.createIntent();
        frontalModeIntent1.setClass(context, PopupReceiver.class);
        frontalModeIntent1.setAction(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_ACTION);
        frontalModeIntent1.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_FRONTAL_MODE1_CLICKED);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_FRONTAL_MODE1_CLICKED,
            frontalModeIntent1, PendingIntent.FLAG_UPDATE_CURRENT);
        getRemoteViews().setOnClickPendingIntent(R.id.li_mode_mix, pendingIntent);

        Intent frontalModeIntent2 = mPopupControlManager.createIntent();
        frontalModeIntent2.setClass(context, PopupReceiver.class);
        frontalModeIntent2.setAction(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_ACTION);
        frontalModeIntent2.putExtra(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_DATA,
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_FRONTAL_MODE2_CLICKED);
        PendingIntent pendingIntent2 = PendingIntent.getBroadcast(context.getApplicationContext(),
            ClimatePopUpConstant.StatusPopUpRequestCode.CLIMATE_MENU_FRONTAL_MODE2_CLICKED,
            frontalModeIntent2, PendingIntent.FLAG_UPDATE_CURRENT);
        getRemoteViews().setOnClickPendingIntent(R.id.li_mode_panel, pendingIntent2);

        Intent cancelIntent = mPopupControlManager.createIntent();
        cancelIntent.setClass(context, PopupReceiver.class);
        cancelIntent.setAction(Intent.ACTION_SEND);
        PendingIntent cancelPendingIntent = PendingIntent.getBroadcast(context.getApplicationContext(),
            VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE,
            cancelIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        getRemoteViews().setOnClickPendingIntent(R.id.button_cancel, cancelPendingIntent);

        mIntentList.add(frontalModeIntent1);
        mIntentList.add(frontalModeIntent2);
        mIntentList.add(cancelIntent);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the button id.
     * @return Button id
     */
    @Override
    public int[] getButtonIds() {
        return new int[]{R.id.li_mode_mix, R.id.li_mode_panel, R.id.button_cancel};
    }

    /**
     * @brief Method to get the intent list.
     * @return List of Intents.
     */
    public List<Intent> getIntentList() {
        return mIntentList;
    }

    /**
     * @brief Builder instance provider. */
    public static class Builder {
        /**
         * Instance of the context.
         */
        private Context mContext;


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
         * @brief Method to build the instance of the required class.
         * @return Class instance.
         */
        public ClimateAlternateRearBlowerViewBuilder build() throws PopupBuilderException {
            return new ClimateAlternateRearBlowerViewBuilder(this);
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

/**
 * @file      ViewsConfiguration.java
 * @brief     This is constant class for the Comfort related data only.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopupUtil;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.exception.OutOfRangeException;
import com.mitsubishielectric.ahu.appservice.vehicleservice.constants.UiResourceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.receiver.PopupReceiver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Class to provide the required constant for the each view in
 *        in the Climate module.
 */
abstract class ViewsConfiguration {

    /**
     * Instance for popup tag.
     */
    static final String TAG = "CLIMATE_POPUP";

    /**
     * @brief List of launched intent.
     */
    private List<Intent> mIntentList;

    /**
     * Default constructor.
     */
    ViewsConfiguration() {
        mIntentList = new ArrayList<>();
    }

    /**
     * @breif Method to create intent for the popup.
     * @return Intent object.
     */
    public Intent createActionIntent(Context context) {
        Intent intent = PopupManager.getInstance().createIntent();
        intent.setClass(context.getApplicationContext(), PopupReceiver.class);
        intent.setAction(ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_ACTION);
        return intent;
    }

    /**
     * Provide margin.*/
    protected void setMargin(){}

    /**
     * @breif Method to get the intent list.
     * @return Intent list.
     */
    List<Intent> getmIntentList() {
        return new ArrayList<>(mIntentList);
    }

    /**
     * @brief Method to provide the temp seckbar id.
     * @return Seekbar id.
     */
    public int[] getSeekBarId() {
        return new int[0];
    }

    /**
     * @brief Method to get the button id.
     * @return Button id
     */
    public int[] getButtonIds() {
        return new int[0];
    }

    /**
     * @breif Method to generate the selected and unselected name view.
     * @return Bitmap data.
     */
    Bitmap createdSeatTitleTextView(Context mContext, int status, String name) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.seat_view_title_text_view,
                null);
        TextView textView = view.findViewById(R.id.driver_seat_name);
        textView.setText(name);
        if (status <= ClimatePopUpConstant.DEFAULT_INDEX_VALUE
                || status == ClimatePopUpConstant.COMFORT_SEAT_DISABLED_STATUS) {
            textView.setTextColor(Utils.getResourceColor(mContext, UiResourceConstants.COLOR_POPUP_DISABLED));
        } else {
            textView.setTextColor(Utils.getResourceColor(mContext, UiResourceConstants.COLOR_POPUP_DEFAULT));
        }
        return ClimatePopupUtil.getInstance().getViewBitmap(view);
    }

    /**
     * @breif Method to generate the selected and unselected sync image view.
     * @return Bitmap data.
     */
    Bitmap createdSycView(int status, Context mContext) throws OutOfRangeException {
        if (status < HvacServiceInterfaceConstants.SyncStatus.OFF
                || status > HvacServiceInterfaceConstants.SyncStatus.ON) {
            throw new OutOfRangeException("Error on sync status : " + status);
        }

        View view = LayoutInflater.from(mContext).inflate(R.layout.climate_popup_sync_text_view,
                null);
        TextView textView = view.findViewById(R.id.left_climate_popup_sync_text);
        if (status ==  HvacServiceInterfaceConstants.SyncStatus.ON) {
            textView.setTextColor(Utils.getResourceColor(mContext, UiResourceConstants.HIGHLIGHTE_TERTIARY));
        } else {
            textView.setTextColor(Utils.getResourceColor(mContext, UiResourceConstants.COLOR_POPUP_DISABLED));
        }
        return ClimatePopupUtil.getInstance().getViewBitmap(view);
    }


    /**
     * @breif Method to generate the Up/Down arrow image view.
     * @return Bitmap data.
     */
    Bitmap createdArrowView(Drawable drawable, Context mContext) {

        View view = LayoutInflater.from(mContext).inflate(R.layout.climate_popup_temp_arrow_view,
                null);
        ImageView imageView = view.findViewById(R.id.climate_popup_temp_arrow_view);
        imageView.setImageDrawable(drawable);
        return ClimatePopupUtil.getInstance().getViewBitmap(view);
    }

}

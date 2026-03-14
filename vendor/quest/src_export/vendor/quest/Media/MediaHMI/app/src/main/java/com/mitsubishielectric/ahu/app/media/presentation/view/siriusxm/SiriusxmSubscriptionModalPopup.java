/**
 * @file       SiriusxmSubscriptionModalPopup.java
 * @brief      This file contains implementation of SiriusxmSubscriptionModalPopup class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmBasePopupHandler;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class contains the implementation of SiriusxmSubscriptionModalPopup for showing
 *        subscription modal.
 */
public class SiriusxmSubscriptionModalPopup extends SiriusxmBasePopupHandler {

    /**
     * Variable to store phone status.
     */
    private static final String BUNDLE_PHONE_STATUS = "BUNDLE_PHONE_STATUS";

    /**
     * Variable to store device id.
     */
    private static final String BUNDLE_PHONE_ID = "BUNDLE_PHONE_ID";

    /**
     * Variable to store phone number.
     */
    private static final String BUNDLE_PHONE_NO = "BUNDLE_PHONE_NO";

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer variable to denote loading popup receipt number.
     */
    private int mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Variable to store active phone status.
     */
    private boolean mIsPhoneConnected;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store SiriusxmSubscriptionPopupHandlingReceiver.
     */
    private SiriusxmSubscriptionPopupHandlingReceiver mSiriusxmSubscriptionPopupHandlingReceiver;

    /**
     * Variable to store device id.
     */
    private String mDeviceId;

    /**
     * Variable to store SiriusxmSubscriptionListener object.
     */
    private SiriusxmSubscriptionListener mSiriusxmSubscriptionListener = new
            SiriusxmSubscriptionListener();

    /**
     * @brief Constructor for SiriusxmSubscriptionModalPopup.
     * @param context : Instance of Context.
     */
    public SiriusxmSubscriptionModalPopup(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmSubscriptionPopupHandlingReceiver = new
                SiriusxmSubscriptionPopupHandlingReceiver();
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to Show the popup.
     * @param data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        if (mContext != null) {
            String radioId = getRadioId();
            String contactNumber = (String) data;
            String secondaryText = "";
            secondaryText = (MediaUtils.getStringResource(mContext, hmi.common.resources
                    .R.string.media_siriusxm_subsribe_you_can_call)) + " "
                    + contactNumber + ". " + (MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_siriusxm_subsribe_radio_id)) + " " + radioId;
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBSCRIPTION_MODEL_SHOW_POPUP, secondaryText);
            RemoteViews sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                    .popup_sxm_full_screen_notification);
            setPrimaryButton(sxmRemoteView);
            sxmRemoteView.setTextViewText(R.id.text_view_popup_title, mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_call_to_subsribe));
            sxmRemoteView.setTextViewText(R.id.button_popup_primary, mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_marketing_modal_call_sxm));
            sxmRemoteView.setTextViewText(R.id.button_popup_secondary, mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_subsribe_not_now));
            sxmRemoteView.setTextViewText(R.id.text_view_popup_text, secondaryText);

            // Setting Click event for close button.
            final Intent closeIntent = PopupManager.getInstance().createIntent();
            closeIntent.setClass(mContext, SiriusxmSubscriptionPopupHandlingReceiver.class);
            closeIntent.setAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
            closeIntent.putExtra(SiriusXmConstants.BUNDLE_RECEIPT_NUMBER, mPopupReceiptNumber);
            final PendingIntent avatarPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            sxmRemoteView.setOnClickPendingIntent(R.id.relative_button_popup_close, avatarPendingIntent);
            // Setting click event for cancel button
            sxmRemoteView.setOnClickPendingIntent(R.id.button_popup_secondary, avatarPendingIntent);

            // Setting click event for primary button event.
            final Intent primaryButtonIntent = PopupManager.getInstance().createIntent();
            primaryButtonIntent.setClass(mContext, SiriusxmSubscriptionPopupHandlingReceiver.class);
            primaryButtonIntent.setAction(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_RECEIPT_NUMBER, mPopupReceiptNumber);
            primaryButtonIntent.putExtra(BUNDLE_PHONE_STATUS, mIsPhoneConnected);
            primaryButtonIntent.putExtra(BUNDLE_PHONE_ID, getActivePhone());
            primaryButtonIntent.putExtra(BUNDLE_PHONE_NO, contactNumber);
            final PendingIntent primaryButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, primaryButtonIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            sxmRemoteView.setOnClickPendingIntent(R.id.button_popup_primary, primaryButtonPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            int[] buttonIds = {R.id.relative_button_popup_close, R.id.button_popup_secondary,
                R.id.button_popup_primary};
            reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MIN).setRemovalType(
                    PopupConstants.REMOVAL_TYPE_REMAIN).setContent(sxmRemoteView)
                    .setDisplayTime(SiriusXmConstants.POPUP_DISPLAY_TIMEOUT_SXM_POPUP)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true)
                    .setOperationEnabledParts(buttonIds);
            try {
                mPopupReceiptNumber = mPopupServicePresenter.showPopup(SiriusXmConstants
                        .POPUP_TYPE_SONG_ARTIST_NOTIFICATION, reqInfo,
                        mSiriusxmSubscriptionListener);
                TraceLog.log(MediaConstants.TAG, "on receive artist notification "
                        + mPopupReceiptNumber);
                List<Intent> intentList = new ArrayList<>();
                intentList.add(closeIntent);
                intentList.add(primaryButtonIntent);
                SiriusxmPopupPresenterImpl.getInstance(mContext).registerIntent(intentList,
                        mPopupReceiptNumber);
            } catch (IllegalArgumentException exception) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "IllegalArgumentException "
                        + exception);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set primary button background.
     * @param remoteViews : Instance of remoteview.
     */
    private void setPrimaryButton(RemoteViews remoteViews) {
        boolean phoneStatus = checkPhoneStatus();
        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            remoteViews.setViewVisibility(R.id.relative_image_container, View.VISIBLE);
            TraceLog.log(MediaConstants.TAG, "setPrimaryButton checkPhoneStatus() " + phoneStatus);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBSCRIPTION_MODAL_SET_PRIMARY_BUTTON_BT_STATUS, phoneStatus);
            if (!phoneStatus) {
                remoteViews.setInt(R.id.button_popup_primary, SiriusXmConstants.SET_BACKGROUND_RESOURCES,
                        hmi.common.resources.R.drawable.media_sxm_left_bt_bg_disabled);
                remoteViews.setTextColor(R.id.button_popup_primary, MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_media_sxm_left_bt_disabled_fg_text_color_1));
            }
        } else {
            remoteViews.setImageViewResource(R.id.image_popup_icon, R.drawable.ic_error);
            if (!phoneStatus) {
                remoteViews.setInt(R.id.button_popup_primary, SiriusXmConstants.SET_BACKGROUND_RESOURCES, R.drawable
                        .sxm_left_round_grey_rectangle);
            }
        }
    }

    /**
     * @brief  Method to get the radio id .
     * @return String : Radio id.
     */
    private String getRadioId() {
        String radioId = "";
        radioId = SiriusxmPopupPresenterImpl.getInstance(mContext)
                .getRadioId(mContext, true, mPopupReceiptNumber);
        return radioId;
    }

    /**
     * @brief  Method for get Active Phone.
     * @return String : Device Address.
     */
    private String getActivePhone() {
        mDeviceId = SiriusxmPopupPresenterImpl.getInstance(mContext).getActivePhone();
        return mDeviceId;
    }

    /**
     * @brief : Method to check the phone is connected or not.
     * @boolean : Connection status.
     */
    private boolean checkPhoneStatus() {
        TraceLog.entryLog();
        getActivePhone();
        if (mDeviceId != null && !mDeviceId.equals(MediaConstants.EMPTY_STRING)
                && !mPopupServicePresenter.isActiveCallAvailable()) {
            mIsPhoneConnected = true;
        }
        TraceLog.exitLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBSCRIPTION_MODEL_PHONE_STATUS,
                "checkPhoneStatus:" + mIsPhoneConnected);
        return mIsPhoneConnected;
    }

    /**
     * @brief Method used to dismiss the current showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "DISMISS_POPUP");
        if (mPopupReceiptNumber > MediaConstants.INVALID_RECEIPT_NUMBER) {
            mPopupServicePresenter.dismissPopup(mPopupReceiptNumber);
        }
        mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_DISMISS_POPUP_RECEIPT_NUMBER"
                + mPopupReceiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_REGISTER_RECEIVER");
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
        intentFilter.addAction(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON);
        if (mContext != null) {
            mContext.registerReceiver(mSiriusxmSubscriptionPopupHandlingReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle notify profile status change.
     * @param status : if phone is connected or not.
     */
    public void notifyProfileStatusChanged(boolean status) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBSCRIPTION_MODAL_PROFILE_CHANGE, status);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "notifyProfileStatusChanged:" + status);
        int btnwidth = mContext.getResources().getInteger(R.integer.popup_btn_width);
        int btnheight = mContext.getResources().getInteger(R.integer.popup_btn_height);
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        updateInfo.setOperationEnabled(true);

        Bundle bundleText = new Bundle();
        Bundle bundleImage = new Bundle();

        if (!status) {
            Drawable drawableDisable = mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.media_sxm_left_bt_bg_disabled);

            Bitmap bitmapDisable = convertToBitmap(drawableDisable, btnwidth, btnheight);
            bundleImage.putParcelable(String.valueOf(R.id.button_popup_primary), bitmapDisable);

            bundleText.putInt(String.valueOf(R.id.button_popup_primary),
                    MediaUtils.getColorResource(mContext,
                            hmi.common.resources.R.color.color_media_sxm_left_bt_disabled_fg_text_color_1));

        } else {
            Drawable drawableActive = mContext.getResources()
                    .getDrawable(hmi.common.resources.R.drawable.media_sxm_left_bt_bg_active);

            Bitmap bitmapEnable = convertToBitmap(drawableActive, btnwidth, btnheight);
            bundleImage.putParcelable(String.valueOf(R.id.button_popup_primary), bitmapEnable);

            bundleText.putInt(String.valueOf(R.id.button_popup_primary),
                    MediaUtils.getColorResource(mContext,
                            hmi.common.resources.R.color.color_media_sxm_left_bt_fg_text_color_1));

        }
        updateInfo.setTextColor(bundleText);
        updateInfo.setDisplayBackgroundImages(bundleImage);
        mPopupServicePresenter.updatePopup(mPopupReceiptNumber, updateInfo);
    }

    /**
     * @brief Method to convert drawable to bitmap
     * @param drawable     : Drawable file name.
     * @param widthPixels : Width of the view.
     * @param heightPixels : Height of the view.
     * @return mutableBitmap  Returns bitmap of drawable file.
     */
    Bitmap convertToBitmap(Drawable drawable, int widthPixels, int heightPixels) {
        Bitmap mutableBitmap = Bitmap.createBitmap(widthPixels, heightPixels, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(mutableBitmap);
        drawable.setBounds(SiriusXmConstants.CONST_ZERO, SiriusXmConstants.CONST_ZERO,
                canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        Bitmap emptyBitmap = Bitmap.createBitmap(mutableBitmap.getWidth(),
                mutableBitmap.getHeight(), mutableBitmap.getConfig());
        if (mutableBitmap.sameAs(emptyBitmap)) {
            // myBitmap is empty/blank
            TraceLog.log(Log.INFO, MediaConstants.TAG, "convertToBitmap = empty "
                    + emptyBitmap);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BITMAP_STATUS,
                    "SxmSubscriptionModelPopup :convertToBitmap = not empty ");
        }
        return mutableBitmap;
    }


    /**
     *  @brief SiriusxmSubscriptionPopupHandlingReceiver is used to handle button events.
     */
    public static class SiriusxmSubscriptionPopupHandlingReceiver extends BroadcastReceiver {
        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            AudioManager audioManager = null;
            if (context.getApplicationContext() != null) {
                audioManager = (AudioManager) context.getApplicationContext()
                        .getSystemService(Context.AUDIO_SERVICE);
            }
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_ON_RECEIVE");
            if (intent.getAction().equals(SiriusXmConstants.ACTION_POPUP_CLOSE)) {


                SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                        .dismissPopup(receiptNumber, false);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Clicked close button");
            } else if (intent.getAction().equals(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON)) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_ON_RECEIVE");
                boolean phoneStatus = intent.getBooleanExtra(BUNDLE_PHONE_STATUS, false);
                if (phoneStatus) {
                    if (audioManager != null) {
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "CLICK_ENABLED");
                        audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                    }
                    String deviceId = intent.getStringExtra(BUNDLE_PHONE_ID);
                    String number = intent.getStringExtra(BUNDLE_PHONE_NO);
                    SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                            .dial(number, deviceId);
                    SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                            .dismissPopup(receiptNumber, false);
                } else {
                    if (audioManager != null) {
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "INVALID_TONE_ENABLED");
                        audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Receiving events not handled");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief SiriusxmSubscriptionListener is used to handle ExtPopupNotificationListener.
     */
    public class SiriusxmSubscriptionListener implements ExtPopupNotificationListener {
        /**
         * @brief Method used to get the list view details.
         * @param position : Position of the list.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @param resourceId : Resource id denoting the list item.
         * @return PopupListItemViewInfo : Instance of PopupListItemViewInfo.
         */
        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int
                resourceId) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_LIST_VIEW_GET_VIEW");
            TraceLog.exitLog();
            return null;
        }

        /**
         * @brief Method used to notify when onSeekBarProgressChanged.
         * @param displayStatus : show status
         * @param extInfo : extInfo value.
         * @param receiptNumber : receipt number.
         */
        @Override
        public void onSeekBarProgressChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_SEEK_BAR_PROGRESS_CHANGED");
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to notify when the state of popup changed.
         * @param displayStatus : Popup showing status.
         * @param extInfo : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_STATE_CHANGED_DISPLAY_STATUS "
                    + displayStatus);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
                mPopupServicePresenter.setSubscriptionPopupStatus(true);
            }
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
                mPopupServicePresenter.setSubscriptionPopupStatus(false);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBSCRIPTION_MODEL_PHONE_STATUS, "popup not disposed");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_UNREGISTER_RECEIVER");
            if (SiriusxmSubscriptionModalPopup.this.mContext != null) {
                SiriusxmSubscriptionModalPopup.this.mContext.unregisterReceiver(
                        SiriusxmSubscriptionModalPopup.this.mSiriusxmSubscriptionPopupHandlingReceiver);
            }
            TraceLog.exitLog();
        }
    }

    /**
     *@brief Method to get the screen size.
     *@return int : Screen size.
     */
    public int getScreenSize() {
        return ScreenResolution.getInstance(mContext).getScreenSize();
    }
}
/**
 * @file       SiriusxmToastNotification.java
 * @brief      This file contains implementation of SiriusxmToastNotification class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.notifications;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmBasePopupHandler;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class contains implantation of for SiriusxmToastNotification class
 *        Used for displaying the notification.
 */
public class SiriusxmToastNotification extends SiriusxmBasePopupHandler {

    /**
     * Constant to denote button click.
     */
    private static boolean sIsBtnClicked = false;

    /**
     * String to store popup Category.
     */
    private static final String POPUP_CATEGORY = "POPUP_CATEGORY";

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer variable to denote loading popup receipt number.
     */
    private int mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;

    /**
     * Integer variable to denote queue id.
     */
    private int mQueueId = MediaConstants.INVALID_QUEUE_ID;

    /**
     * Instance of SiriusxmPopupListener.
     */
    private SiriusxmPopupListener mSiriusxmPopupListener = new SiriusxmPopupListener();

    /**
     * Instance of NotificationPopupHandlingReceiver.
     */
    private NotificationPopupHandlingReceiver mNotificationPopupHandlingReceiver;

    /**
     * Constant to denote ivsm message.
     */
    private boolean mIsIvsmMessage = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to check is the phone is connected or not.
     */
    private boolean mIsPhoneConnected = false;

    /**
     * Variable to store device id.
     */
    private String mDeviceId;

    /**
     * Variable to store Instance of UserMessageInfo.
     */
    private UserMessageInfo mUserMessageInfo;

    /**
     * Variable to check whether created from notification center or not.
     */
    private boolean mIsFromNotificationCenter;

    /**
     * @brief Constructor for SiriusxmToastNotification.
     * @param context : Instance of Context.
     */
    public SiriusxmToastNotification(Context context) {
        super(context);
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mNotificationPopupHandlingReceiver = new NotificationPopupHandlingReceiver();
        registerReceiver();
    }

    /**
     * @brief Method used to Show the popup.
     * @param data : Instance of Object.
     */
    @Override
    public void showPopup(Object data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "SHOW POPUP" + (UserMessageInfo) data);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SHOW_POPUP);
        if (mContext != null) {
            mUserMessageInfo = (UserMessageInfo) data;
            if (mUserMessageInfo != null) {
                RemoteViews sxmRemoteView = initPopupUi(mUserMessageInfo);
                setButtonClickActions(mUserMessageInfo, sxmRemoteView);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_USERMESSAGEINFO_NULL);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "showPopup : activity is null");
        }
        TraceLog.log(Log.INFO, MediaConstants.TAG, " SHOW POPUP EXIT");
    }

    /**
     * @brief Method used to handle notify profile status change.
     * @param status : if phone is connected or not.
     */
    public void notifyProfileStatusChanged(boolean status) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATION_PROFILE_CHANGE, status);
        if (mContext != null && mUserMessageInfo != null) {
            String resourceText = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_siriusxm_marketing_modal_call_sxm);
            String primaryButton = mUserMessageInfo.getPrimaryButton();

            if  ((resourceText).equalsIgnoreCase(primaryButton)) {
                int mBtnwidth = mContext.getResources().getInteger(R.integer.popup_btn_width);
                int mBtnheight = mContext.getResources().getInteger(R.integer.popup_btn_height);

                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "notifyProfileStatusChanged:" + status);
                ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
                updateInfo.setOperationEnabled(true);
                Bundle bundleText = new Bundle();
                Bundle bundleImage = new Bundle();

                if (!status) {
                    Drawable drawableDisable = mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.media_sxm_popup_notification_bt_bg_disabled);
                    Bitmap bitmapDisable = convertToBitmap(drawableDisable, mBtnwidth, mBtnheight);
                    bundleImage.putParcelable(String.valueOf(R.id.btn_popup_primary), bitmapDisable);

                    bundleText.putInt(String.valueOf(R.id.btn_popup_primary),
                            MediaUtils.getColorResource(mContext,
                                    hmi.common.resources.R.color
                                            .color_media_sxm_popup_notification_bt_disabled_fg_text_color_1));

                } else {
                    Drawable drawableEnable = mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.media_sxm_popup_notification_bt_bg_active);
                    Bitmap bitmapEnable = convertToBitmap(drawableEnable, mBtnwidth, mBtnheight);
                    bundleImage.putParcelable(String.valueOf(R.id.btn_popup_primary), bitmapEnable);

                    bundleText.putInt(String.valueOf(R.id.btn_popup_primary),
                            MediaUtils.getColorResource(mContext,
                                    hmi.common.resources.R.color
                                            .color_media_sxm_popup_notification_bt_active_fg_text_color_1));
                }
                updateInfo.setTextColor(bundleText);
                updateInfo.setDisplayBackgroundImages(bundleImage);
                mPopupServicePresenter.updatePopup(mPopupReceiptNumber, updateInfo);
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Context is null");
        }
    }

    /**
     * @brief Method used to dismiss the current showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_DISMISS_POPUP_POPUP_RECEIPT_NUMBER,
                "ToastNotification > dismissPopup:" + mPopupReceiptNumber);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "DISMISS_POPUP View");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_DISMISS_POPUP);
        if (mPopupReceiptNumber > MediaConstants.INVALID_RECEIPT_NUMBER) {
            boolean isDismissPopup = mPopupServicePresenter.dismissPopup(mPopupReceiptNumber);
            mLogUtility.info(SiriusxmHmiLogIds.POPUP_DISMISS_STATUS, isDismissPopup);
            if (isDismissPopup) {
                mPopupServicePresenter.setActivePopupReceiptNumber(MediaConstants.INVALID_RECEIPT_NUMBER);
                mLogUtility.info(SiriusxmHmiLogIds.SET_ACTIVE_POPUP_RECEIPT_NUMBER,
                        "ToastNotification > dismissPopup:" + mPopupReceiptNumber);
            }
        }
        mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_DISMISS_POPUP_RECEIPT_NUMBER" + mPopupReceiptNumber);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                mPopupReceiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss the currently active popup.
     * @param popupReceiptNumber : Popup receipt number.
     */
    public void dismissActivePopup(int popupReceiptNumber) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                "ToastNotification > dismissActivePopup : ReceiptNumber" + popupReceiptNumber);
        mPopupReceiptNumber = popupReceiptNumber;
        dismissPopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert drawable to bitmap
     * @param drawable : Drawable passed for getting the bg color.
     * @param widthPixels : Width of the view.
     * @param heightPixels : Height of the view
     * @return mutableBitmap : Returns instance of bitmap
     */
    Bitmap convertToBitmap(Drawable drawable, int widthPixels, int heightPixels) {

        Bitmap mutableBitmap = Bitmap.createBitmap(widthPixels, heightPixels, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(mutableBitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        Bitmap emptyBitmap = Bitmap.createBitmap(mutableBitmap.getWidth(),
                mutableBitmap.getHeight(), mutableBitmap.getConfig());
        if (mutableBitmap.sameAs(emptyBitmap)) {
            // myBitmap is empty/blank
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BITMAP_STATUS, "SxmToastNotification :convertToBitmap = empty"
                    + emptyBitmap);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BITMAP_STATUS, "SxmToastNotification :convertToBitmap = not empty");
        }

        return mutableBitmap;
    }

    /**
     * @brief Method used to set flag for identifying whether it is created from notification center.
     * @param isFromNotificationCenter : Whether from notification center or not
     */
    public void setIsFromNotificationCenter(boolean isFromNotificationCenter) {
        mIsFromNotificationCenter = isFromNotificationCenter;
    }

    /**
     * @brief Method to notify source state change.
     */
    public void onNotifySourceStateChange() {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "onNotifySourceStateChange receipt no"
                + mPopupReceiptNumber + "QueueId " + mQueueId + "IsIvsmMessage " + mIsIvsmMessage);
    }

    /**
     * @brief  Method to check the phone is connected or not.
     * @return boolean : Connection status.
     */
    private boolean checkPhoneStatus() {
        TraceLog.entryLog();
        mDeviceId = getActivePhone();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED,
                "deviceId final" + mDeviceId);
        if (mDeviceId != null && !mDeviceId.equalsIgnoreCase(MediaConstants.EMPTY_STRING)
                && !mPopupServicePresenter.isActiveCallAvailable()) {
            mIsPhoneConnected = true;
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED, mIsPhoneConnected);
        TraceLog.exitLog();
        return mIsPhoneConnected;
    }

    /**
     * @brief Method for get Active Phone.
     * @return String : Device Address.
     */
    private String getActivePhone() {
        mDeviceId = SiriusxmPopupPresenterImpl.getInstance(mContext).getActivePhone();
        return mDeviceId;
    }

    /**
     * @brief Method is used to init popup ui.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @return sxmRemoteView : Instance of RemoteViews.
     */
    private RemoteViews initPopupUi(UserMessageInfo userMessageInfo) {
        RemoteViews sxmRemoteView = null;
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Type" + userMessageInfo.getNotificationMessageType());
        int notificationType = userMessageInfo.getNotificationMessageType();
        switch (notificationType) {
            case SiriusxmConstants.NotificationMessageType.ARTIST:
                sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                        .sxm_artist_song_toast_notification);
                setArtistAndSongNotificationUi(userMessageInfo, sxmRemoteView);
                break;

            case SiriusxmConstants.NotificationMessageType.SPORTS:
                sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                        .sxm_sports_toast_notification);
                setSportsNotificationUi(userMessageInfo, sxmRemoteView);
                break;

            case SiriusxmConstants.NotificationMessageType.IVSM:
                sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                        .sxm_marketing_toast_notification);
                setMarketNotificationUi(userMessageInfo, sxmRemoteView);
                int currentSource = mPopupServicePresenter.getCurrentSource();
                if (currentSource != Constants.SourceType.SIRIUS_XM) {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "switchSourceToSxmCall");
                    mPopupServicePresenter.switchSourceToSxm();
                }
                break;

            case SiriusxmConstants.NotificationMessageType.DEFAULT:
                mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_MARKET_NOTIFICATION, "Invalid message type");
                break;

            default:
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Default case");
                break;
        }
        if (sxmRemoteView != null) {
            if (userMessageInfo.getNotificationMessageType()
                    == SiriusxmConstants.NotificationMessageType.SPORTS) {
                setTitle(userMessageInfo, sxmRemoteView);
            }
            setButtonText(userMessageInfo, sxmRemoteView);
        }
        return sxmRemoteView;
    }

    /**
     * @brief Method used to set artist and song notification ui.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView   : Instance of RemoteViews.
     */
    private void setArtistAndSongNotificationUi(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        if (!TextUtils.isEmpty(userMessageInfo.getBodyText())) {
            sxmRemoteView.setTextViewText(R.id.text_view_popup_desc, userMessageInfo.getBodyText());
        }
    }

    /**
     * @brief Method used to set sports notification ui.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView   : Instance of RemoteViews.
     */
    private void setSportsNotificationUi(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        if (!TextUtils.isEmpty(userMessageInfo.getSubText())) {
            sxmRemoteView.setTextViewText(R.id.text_view_popup_desc, userMessageInfo.getSubText());
        }
        setHomeLogo(userMessageInfo, sxmRemoteView);
        setAwayLogo(userMessageInfo, sxmRemoteView);
    }

    /**
     * @brief Method used to set MarketNotification UI.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView   : Instance of RemoteViews.
     */
    private void setMarketNotificationUi(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_MARKET_NOTIFICATION);
        if (mContext != null) {
            String resourceText = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_siriusxm_marketing_modal_call_sxm);
            String primaryButton = userMessageInfo.getPrimaryButton();
            if (!TextUtils.isEmpty(userMessageInfo.getBodyText())) {
                sxmRemoteView.setTextViewText(R.id.text_view_popup_desc, userMessageInfo.getBodyText());
            }
            if ((resourceText.equalsIgnoreCase(primaryButton)
                    && !checkPhoneStatus())) {
                sxmRemoteView.setInt(R.id.btn_popup_primary, SiriusXmConstants.SET_BG_RESOURCES,
                        hmi.common.resources.R.drawable.media_sxm_popup_notification_bt_bg_disabled);
                sxmRemoteView.setTextColor(R.id.btn_popup_primary,
                        MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color
                                        .color_media_sxm_popup_notification_bt_disabled_fg_text_color_1));
                mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED,
                        "setMarketNotificationUi condition satisfied");
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Context is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set home logo UI.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView   : Instance of RemoteViews.
     */
    private void setHomeLogo(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_HOMELOGO_UI);
        if (!TextUtils.isEmpty(userMessageInfo.getRightImageUri())) {
            sxmRemoteView.setViewVisibility(R.id.image_popup_icon_home, View.VISIBLE);
            sxmRemoteView.setViewVisibility(R.id.text_view_popup_abvsn_home, View.GONE);
            Uri logoUri = Uri.parse(userMessageInfo.getRightImageUri());
            if (logoUri != null) {
                sxmRemoteView.setImageViewUri(R.id.image_popup_icon_home, logoUri);
            } else {

                mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_HOMELOGO_UI_LOGO_URI_NULL);
                setHomeLogoAbbreviation(userMessageInfo, sxmRemoteView);
            }
        } else if (!TextUtils.isEmpty(userMessageInfo.getRightImageFallBackText())) {
            setHomeLogoAbbreviation(userMessageInfo, sxmRemoteView);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds
                    .SXM_TOAST_NOTIFICATIONS_SET_HOMELOGO_UI_LOGO_URI_NULL, "Home logo not set");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set home logo abbreviation.
     * */
    private void setHomeLogoAbbreviation(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        sxmRemoteView.setViewVisibility(R.id.image_popup_icon_home, View.GONE);
        sxmRemoteView.setViewVisibility(R.id.text_view_popup_abvsn_home, View.VISIBLE);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_HOMELOGO_UI_FALLBACKTEXT,
                userMessageInfo.getRightImageFallBackText());
        sxmRemoteView.setTextViewText(R.id.text_view_popup_abvsn_home,
                userMessageInfo.getRightImageFallBackText());
    }

    /**
     * @brief Method used to set away logo UI.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView   : Instance of RemoteViews.
     */
    private void setAwayLogo(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_AWAYLOGO_UI);
        if (!TextUtils.isEmpty(userMessageInfo.getLeftImageUri())) {
            sxmRemoteView.setViewVisibility(R.id.image_popup_icon_visitor, View.VISIBLE);
            sxmRemoteView.setViewVisibility(R.id.text_view_popup_abvsn_visitor, View.GONE);
            Uri logoUri = Uri.parse(userMessageInfo.getLeftImageUri());
            if (logoUri != null) {
                sxmRemoteView.setImageViewUri(R.id.image_popup_icon_visitor, logoUri);
            } else {

                mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_AWAYLOGO_UI_LOGO_URI_NULL);
                setAwayLogoAbbreviation(userMessageInfo, sxmRemoteView);
            }
        } else if (!TextUtils.isEmpty(userMessageInfo.getLeftImageFallBackText())) {
            setAwayLogoAbbreviation(userMessageInfo, sxmRemoteView);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_AWAYLOGO_UI_LOGO_URI_NULL,
                    "Away logo not set");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set away logo abbreviation.
     * */
    private void setAwayLogoAbbreviation(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        sxmRemoteView.setViewVisibility(R.id.image_popup_icon_visitor, View.GONE);
        sxmRemoteView.setViewVisibility(R.id.text_view_popup_abvsn_visitor, View.VISIBLE);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_AWAYLOGO_UI_FALLBACKTEXT,
                userMessageInfo.getLeftImageFallBackText());
        sxmRemoteView.setTextViewText(R.id.text_view_popup_abvsn_visitor,
                userMessageInfo.getLeftImageFallBackText());
    }

    /**
     * @brief Method used to set title UI.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView   : Instance of RemoteViews.
     */
    private void setTitle(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(userMessageInfo.getTitleText())) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_TITLE_UI_TITLE_VISIBLE);
            sxmRemoteView.setTextViewText(R.id.text_view_popup_tittle, userMessageInfo.getTitleText());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set button text.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView   : Instance of RemoteViews.
     */
    private void setButtonText(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(userMessageInfo.getPrimaryButton())) {
            sxmRemoteView.setTextViewText(R.id.btn_popup_primary, userMessageInfo.getPrimaryButton());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : position.
     */
    private Point setDisplayPosition() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_DISPLAY_POSITION ");
        TraceLog.exitLog();
        return new Point(0, 0);
    }

    /**
     * @brief Method to call setCurrentMessageEventVisible Api after displaying the popup.
     * @param mPopupReceiptNumber : Variable to store popup receipt number.
     * @param queueId : Variable to store popup queue id.
     */
    private void setCurrentMessageEventVisible(int mPopupReceiptNumber, int queueId) {
        TraceLog.entryLog();
        if (mPopupReceiptNumber != MediaConstants.INVALID_RECEIPT_NUMBER) {
            int status = mPopupServicePresenter.setCurrentMessageEventVisible(queueId);
            if (status == MediaConstants.ITEM_INVALID) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "setCurrentMessageEventVisible Api failed.");
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_CURRENT_MESSAGE_EVENT_VISIBLE_API_FAILED);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SET_ACTIVE_POPUP_RECEIPT_NUMBER,
                    "setCurrentMessageEventVisible : invalid popup receipt number");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set sports notification priority.
     * @param sxmRemoteView : Instance of RemoteViews.
     * @return reqInfo : Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo setSportsArtistNotificationPriority(RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        int[] buttonIds = {R.id.btn_popup_primary};
        reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MIN)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(SiriusXmConstants.POPUP_DISPLAY_TIMEOUT_SXM_POPUP)
                .setContent(sxmRemoteView)
                .setUserOperation(true)
                .setOperationEnabledParts(buttonIds)
                .setDisplayPosition(setDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    /**
     * @brief Method used to set market notification priority.
     * @param sxmRemoteView : Instance of RemoteViews.
     * @return reqInfo : Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo setMarketNotificationPriority(RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        int[] buttonIds = {R.id.btn_popup_primary};
        reqInfo.setShowPriority(SiriusXmConstants.PRIORITY_THREE)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setContent(sxmRemoteView)
                .setUserOperation(true)
                .setOperationEnabledParts(buttonIds)
                .setDisplayPosition(setDisplayPosition(), true);
        TraceLog.exitLog();
        return reqInfo;
    }

    /**
     * @brief Method to set notification buttion click actions.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView : Instance of RemoteViews.
     */
    private void setButtonClickActions(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        mQueueId = userMessageInfo.getQueueId();
        TraceLog.log(MediaConstants.TAG, "setButtonClickActions QueueId" + mQueueId);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_BUTTON_CLICK_ACTION_QUEUEID, mQueueId);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED,
                "setButtonClickActions" + mIsPhoneConnected);

        //Setting Click event for primary button.
        final Intent primaryButtonIntent = PopupManager.getInstance().createIntent();
        primaryButtonIntent.setClass(mContext, NotificationPopupHandlingReceiver.class);
        primaryButtonIntent.setAction(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON);
        primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_QUEUE_ID, mQueueId);
        primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_PRIMARY_BUTTON_TEXT,
                userMessageInfo.getPrimaryButton());
        primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_PHONE_CONNECTED, mIsPhoneConnected);
        primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_FROM_NOTI_CENTER,
                mIsFromNotificationCenter);
        primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_MESSAGE_DATA, mUserMessageInfo);
        final PendingIntent primaryButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                MediaConstants.POPUP_REQUEST_CODE, primaryButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        sxmRemoteView.setOnClickPendingIntent(R.id.btn_popup_primary, primaryButtonPendingIntent);
        List<Intent> intentList = new ArrayList<>();
        intentList.add(primaryButtonIntent);

        ExtPopupReqInfo reqInfo;

        if (userMessageInfo.isIvsmMessage()) {
            closeToast(sxmRemoteView, intentList);
            reqInfo = setMarketNotificationPriority(sxmRemoteView);
        } else {
            if ((userMessageInfo.getNotificationMessageType() == SiriusxmConstants.NotificationMessageType.ARTIST)
                    && MediaUtils.isSeven(mContext)) {
                closeToast(sxmRemoteView, intentList);
            }
            reqInfo = setSportsArtistNotificationPriority(sxmRemoteView);
        }
        try {
            mPopupServicePresenter.playAlert(AudioModeManager.ALERT_TYPE_1);
            mPopupReceiptNumber = mPopupServicePresenter.showPopup(SiriusXmConstants
                    .POPUP_TYPE_SXM, reqInfo, mSiriusxmPopupListener);
            TraceLog.log(MediaConstants.TAG, "on receive sxm notification " + mPopupReceiptNumber);
            mLogUtility.info(
                    SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_BUTTON_CLICK_ACTION_RECEIPTNO, mPopupReceiptNumber);
            if (mPopupReceiptNumber > MediaConstants.INVALID_RECEIPT_NUMBER) {
                mPopupServicePresenter.setActivePopupReceiptNumber(mPopupReceiptNumber);
            }
            setCurrentMessageEventVisible(mPopupReceiptNumber, mQueueId);
            mPopupServicePresenter.registerIntent(intentList, mPopupReceiptNumber);
        } catch (IllegalArgumentException exception) {

            mLogUtility.info(
                    SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_SET_BUTTON_CLICK_ACTION_SHOW_POPUP_EXCEPTION,
                    exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to close the toast on close button click.
     * @param sxmRemoteView : Instance of RemoteViews.
     * @param intentList    : Intent list.
     */
    private void closeToast(RemoteViews sxmRemoteView, List<Intent> intentList) {
        // Setting Click event for close button.
        final Intent closeIntent = PopupManager.getInstance().createIntent();
        closeIntent.setClass(mContext, NotificationPopupHandlingReceiver.class);
        closeIntent.setAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
        closeIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_QUEUE_ID, mQueueId);
        closeIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_FROM_NOTI_CENTER,
                mIsFromNotificationCenter);
        closeIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_MESSAGE_DATA, mUserMessageInfo);

        int uniqueInteger;
        SiriusxmPopupPresenterImpl.getInstance(mContext.getApplicationContext())
                .incrementCounter();
        uniqueInteger = SiriusxmPopupPresenterImpl.getInstance(mContext.getApplicationContext())
                .getCounter();
        String category = POPUP_CATEGORY + uniqueInteger;
        closeIntent.addCategory(category);
        final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                MediaConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        sxmRemoteView.setOnClickPendingIntent(R.id.button_popup_close, closeButtonPendingIntent);
        intentList.add(closeIntent);
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_REGISTER_RECEIVER");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_POPUP_REGISTER_RECEIVER);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON);
        intentFilter.addAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
        if (mContext != null) {
            mContext.registerReceiver(mNotificationPopupHandlingReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle ivsm audio play complete event.
     */
    public void onNotifyIvsmAudioPlayCompleteEvent() {
        mPopupServicePresenter.onNotifyIvsmAudioPlayCompleteEvent();
    }

    /**
     * @brief NotificationPopupHandlingReceiver is used to handle button events.
     */
    public static class NotificationPopupHandlingReceiver extends BroadcastReceiver {
        /**
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         * @brief Method used to handle receiving events.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            int queueId = intent.getIntExtra(SiriusXmConstants.BUNDLE_SXM_QUEUE_ID, MediaConstants.INVALID_QUEUE_ID);
            boolean isFromNotificationCenter = intent
                    .getBooleanExtra(SiriusXmConstants.BUNDLE_SXM_FROM_NOTI_CENTER, false);
            UserMessageInfo userMessageInfo = intent.getParcelableExtra(SiriusXmConstants.BUNDLE_SXM_MESSAGE_DATA);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "isFromNotificationCenter "
                    + isFromNotificationCenter);
            TraceLog.log(MediaConstants.TAG, "onReceive QueueId" + queueId);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_ON_RECEIVE");
            LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
            logUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                    "PopupHandlingReceiver: isFromNotificationCenter" + isFromNotificationCenter);
            logUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_POPUP_ON_RECEIVE);
            logUtility.info(
                    SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_QUEUE_ID, queueId);
            if (intent.getAction() != null) {
                String action = intent.getAction();
                logUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                        "OnReceive: action=" + action);
                if (SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON.equalsIgnoreCase(action)) {
                    popupPrimaryButtonAction(context, receiptNumber, queueId, intent,
                            isFromNotificationCenter, userMessageInfo, logUtility);
                } else if (SiriusXmConstants.ACTION_POPUP_CLOSE.equalsIgnoreCase(action)) {
                    popupCloseButtonAction(context, receiptNumber, queueId,
                            isFromNotificationCenter, userMessageInfo, logUtility);
                } else {
                    logUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "ToastNotification > onReceive default case");
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "default case");
                }
            } else {
                logUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "ToastNotification > onReceive button action is null");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle primary button click.
         * @param context : Instance of Context.
         * @param receiptNumber : Receipt number.
         * @param queueId : Queue id.
         * @param isFromNotificationCenter : Is from notification center or not.
         * @param userMessageInfo : UserMessageInfo object.
         * @param logUtility : LogUtility Object.
         */
        private void popupPrimaryButtonAction(Context context, int receiptNumber, int queueId,
                                              Intent intent, boolean isFromNotificationCenter,
                                              UserMessageInfo userMessageInfo, LogUtility logUtility) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "popupPrimaryButtonAction called");
            logUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                    "popupPrimaryButtonAction: called");
            String deviceId = SiriusxmPopupPresenterImpl.getInstance(context).getActivePhone();
            boolean isActiveCall = SiriusxmPopupPresenterImpl.getInstance(context).isActiveCallAvailable();
            boolean isPhoneConnected = deviceId != null && !deviceId.equalsIgnoreCase(MediaConstants.EMPTY_STRING)
                    && !isActiveCall;
            TraceLog.log(Log.INFO, MediaConstants.TAG, "isPhoneConnected " + isPhoneConnected);
            logUtility.info(
                    SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED, isPhoneConnected);
            String primaryButtonText = intent.getStringExtra(SiriusXmConstants.BUNDLE_SXM_PRIMARY_BUTTON_TEXT);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "primaryButtonText " + primaryButtonText);
            logUtility.info(
                    SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_PRIMARYBUTTONTEXT, primaryButtonText);
            String resourceText = MediaUtils.getStringResource(context,
                    hmi.common.resources.R.string.media_siriusxm_marketing_modal_call_sxm);
            if (primaryButtonText.equalsIgnoreCase(SiriusXmConstants.LISTEN_NOW_TEXT)
                    && SiriusxmPopupPresenterImpl
                    .getInstance(context.getApplicationContext())
                    .getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                TraceLog.log(Log.INFO, MediaConstants.TAG, "KeySense value ON");
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "KeySense value OFF");
                if (!resourceText.equalsIgnoreCase(primaryButtonText)) {
                    setButtonClick();
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "primary button click");
                    logUtility.info(SiriusxmHmiLogIds
                            .SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_PRIMARY_BUTTON);
                    if (!isFromNotificationCenter) {
                        SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                                .setUserMessageEventFeedback(
                                        SiriusxmConstants.NotificationAciton.PRIMARY_BUTTON, receiptNumber, queueId);
                    } else {
                        // Call with guid when toast notification is showed from Notification center.
                        SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                                .setUserMessageEventFeedbackWithGuId(
                                        SiriusxmConstants.NotificationAciton.PRIMARY_BUTTON, receiptNumber,
                                        userMessageInfo.getGuid());
                        TraceLog.log(Log.INFO, MediaConstants.TAG,
                                "popupPrimaryButtonAction: "
                                        + "setUserMessageEventFeedbackWithGuId" + userMessageInfo.getGuid());
                        logUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                                "popupPrimaryButtonAction: UserMessageEventFeedbackWithGuId"
                                        + userMessageInfo.getGuid());
                    }
                } else {
                    AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                    if (isPhoneConnected) {
                        setButtonClick();
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "phone connected");
                        logUtility.info(SiriusxmHmiLogIds
                                .SXM_TOAST_ON_RECEIVE_PRIMARY_BUTTON_PHONE_CONNECTED);
                        if (!isFromNotificationCenter) {
                            SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                                    .setUserMessageEventFeedback(
                                            SiriusxmConstants.NotificationAciton.PRIMARY_BUTTON,
                                            receiptNumber, queueId);
                        } else {
                            // Call with guid when toast notification is showed from Notification center.
                            SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                                    .setUserMessageEventFeedbackWithGuId(
                                            SiriusxmConstants.NotificationAciton.PRIMARY_BUTTON, receiptNumber,
                                            userMessageInfo.getGuid());
                            TraceLog.log(Log.INFO, MediaConstants.TAG,
                                    "popupPrimaryButtonAction: else"
                                            + "setUserMessageEventFeedbackWithGuId" + userMessageInfo.getGuid());
                            logUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                                    "popupPrimaryButtonAction: else UserMessageEventFeedbackWithGuId"
                                            + userMessageInfo.getGuid());
                        }
                        playSoundEffect(audioManager, AudioManager.FX_KEY_CLICK);
                    } else {
                        logUtility.info(SiriusxmHmiLogIds
                                .SXM_TOAST_ON_RECEIVE_PRIMARY_BUTTON_NO_PHONE_CONNECTED);
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "no phone connected in call sxm case");
                        playSoundEffect(audioManager, AudioManager.FX_KEYPRESS_INVALID);
                    }
                }
            }
        }

        /**
         * @brief Method to handle close button click.
         * @param context : Instance of Context.
         * @param receiptNumber : Receipt number.
         * @param queueId : Queue id.
         * @param isFromNotificationCenter : Is from notification center or not.
         * @param userMessageInfo : UserMessageInfo object.
         * @param logUtility : LogUtility Object.
         */
        private void popupCloseButtonAction(Context context, int receiptNumber,
                                            int queueId, boolean isFromNotificationCenter,
                                            UserMessageInfo userMessageInfo, LogUtility logUtility) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "popupCloseButtonAction called");
            logUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                    "popupCloseButtonAction: called");
            logUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                    "Toast popupCloseButtonAction receiptNumber :" + receiptNumber);
            logUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                    "PopupHandlingReceiver: isFromNotificationCenter" + isFromNotificationCenter);
            logUtility.info(
                    SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_ON_RECEIVE_QUEUE_ID, queueId);
            setButtonClick();
            if (!isFromNotificationCenter) {
                SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                        .setUserMessageEventFeedback(
                                SiriusxmConstants.NotificationAciton.DISMISS_BUTTON, receiptNumber, queueId);
                logUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                        "popupCloseButtonAction: setUserMessageEventFeedback: "
                                + queueId);
                // Adding to Android Notification center on auto dismiss.
                NotificationCenterManager.getInstance(context.getApplicationContext())
                        .displayNotification(userMessageInfo);
            } else {
                // Call with guid when toast notification is showed from Notification center.
                SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                        .setUserMessageEventFeedbackWithGuId(
                                SiriusxmConstants.NotificationAciton.DISMISS_BUTTON, receiptNumber,
                                userMessageInfo.getGuid());
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "popupCloseButtonAction: setUserMessageEventFeedbackWithGuId: "
                                + userMessageInfo.getGuid());
                logUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                        "popupCloseButtonAction: UserMessageEventFeedbackWithGuId: "
                                + userMessageInfo.getGuid());
            }
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Clicked close button");
            logUtility.info(
                    SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_CLOSE);
        }

        /**
         * @brief Method to set button click.
         */
        private static void setButtonClick() {
            sIsBtnClicked = true;
        }
    }

    /**
     * @brief Method to play key clicked sound.
     * @param audioManager : Instance of Audio manager.
     * @param soundEffect : Value that indicates sound effect to be played.
     */
    private static void playSoundEffect(AudioManager audioManager, int soundEffect) {
        if (audioManager != null) {
            audioManager.playSoundEffect(soundEffect);
        }
    }

    /**
     * @brief SiriusxmPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class SiriusxmPopupListener implements ExtPopupNotificationListener {

        /**
         * @brief Method used to get the list view details.
         * @param position      : Position of the list.
         * @param receiptNumber : Integer value denoting the receipt number.
         * @param resourceId    : resource id denoting the list item.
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
         * @param extInfo       : extInfo value.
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
         * @param extInfo       : ExtInfo related to popup.
         * @param receiptNumber : Integer value denoting the receipt number.
         */
        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_STATE_CHANGED_DISPLAY_STATUS "
                    + displayStatus);
            mLogUtility.info(
                    SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER_ONSTATECHANGED_DISPLAYSTATUS, displayStatus);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "popup not disposed");
            }
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Toast isBtnClicked" + getBtnClick());
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                    "isBtnClicked : " + getBtnClick());
            if (!getBtnClick() && displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "setUserMessageEventFeedback:auto dismissed");
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER_ONSTATECHANGED_AUTODISMISSED);
                if (!mIsFromNotificationCenter) {
                    SiriusxmPopupPresenterImpl.getInstance(mContext)
                            .setUserMessageEventFeedback(
                                    SiriusxmConstants.NotificationAciton.AUTO_DISMISSED, receiptNumber, mQueueId);
                    // Adding to Android Notification center on auto dismiss.
                    NotificationCenterManager.getInstance(mContext.getApplicationContext())
                            .displayNotification(mUserMessageInfo);
                } else {
                    // Call with guid when toast notification is showed from Notification center.
                    SiriusxmPopupPresenterImpl.getInstance(mContext)
                            .setUserMessageEventFeedbackWithGuId(
                                    SiriusxmConstants.NotificationAciton.AUTO_DISMISSED, receiptNumber,
                                    mUserMessageInfo.getGuid());
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            "onStateChanged: setUserMessageEventFeedbackWithGuId"
                                    + mUserMessageInfo.getGuid());
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER,
                            "onState setUserMessageEventFeedbackWithGuId : "
                                    + mUserMessageInfo.getGuid());
                }
            } else if (getBtnClick() && displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                setButton();
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Toast isBtnClicked inside"
                        + getBtnClick());
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_LISTENER, "not DISPLAY_STATUS_DISPOSE");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_UNREGISTER_RECEIVER");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_TOAST_NOTIFICATIONS_POPUP_UNREGISTER_RECEIVER);
            if (SiriusxmToastNotification.this.mContext != null) {
                SiriusxmToastNotification.this.mContext.unregisterReceiver(
                        SiriusxmToastNotification.this.mNotificationPopupHandlingReceiver);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to get button click.
         * @return boolean : Value to denote btnClick.
         */
        private boolean getBtnClick() {
            return sIsBtnClicked;
        }
    }

    /**
     * @brief Method to set button click.
     */
    private static void setButton() {
        sIsBtnClicked = false;
    }
}
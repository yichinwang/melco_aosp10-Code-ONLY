/**
 * @file       SiriusxmFullScreenNotifications.java
 * @brief      This file contains implementation of SiriusxmFullScreenNotifications class.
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
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.UserMessageInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class contains implementation of for SiriusxmFullScreenNotifications class
 *        Used for displaying the notification.
 */
public class SiriusxmFullScreenNotifications extends SiriusxmBasePopupHandler {

    /**
     * String to store setMarketNotificationUi logo as null.
     */
    private static final String SET_MARKET_NOTIFICATION_UI_LOGO_NULL = "setMarketNotificationUi logo uri is null";

    /**
     * String to store popup On Receive.
     */
    private static final String POPUP_ON_RECEIVE = "POPUP_ON_RECEIVE";

    /**
     * String to store popup Category.
     */
    private static final String POPUP_CATEGORY = "POPUP_CATEGORY";

    /**
     * Constant to denote popup height.
     */
    private static final int POPUP_HEIGHT = 0;

    /**
     * Constant to denote popup width.
     */
    private static final int POPUP_WIDTH = 0;

    /**
     * Constant to denote popup height for 8.4".
     */
    private static final int POPUP_HEIGHT_EIGHT_POINT_FOUR = 92;

    /**
     * Constant to denote button click.
     */
    private static boolean sIsBtnClicked = false;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Variable to store inastance of UserMessageInfo.
     */
    private UserMessageInfo mUserMessageInfo;

    /**
     * Integer variable to denote popup height.
     */
    private int mPopupHeight = POPUP_HEIGHT;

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
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store device id.
     */
    private String mDeviceId;

    /**
     * Variable to check is the phone is connected or not.
     */
    private boolean mIsPhoneConnected = false;

    /**
     * @brief Constructor for SiriusxmFullScreenNotifications.
     * @param context : Instance of Context.
     */
    public SiriusxmFullScreenNotifications(Context context) {
        super(context);
        mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mNotificationPopupHandlingReceiver =  new NotificationPopupHandlingReceiver();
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
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_SHOW_POPUP);
        if (mContext != null) {
            mUserMessageInfo = (UserMessageInfo) data;
            if (mUserMessageInfo != null) {
                RemoteViews sxmRemoteView = initPopupUi(mUserMessageInfo);
                setButtonClickActions(mUserMessageInfo, sxmRemoteView);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "userMessageInfo is null");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_USERMESSAGEINFO_NULL);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_USERMESSAGEINFO_NULL, "activity is null");
        }
        TraceLog.log(Log.INFO, MediaConstants.TAG, " SHOW POPUP EXIT");
    }

    /**
     * @brief Method to check the phone is connected or not.
     * @return boolean : Connection status.
     */
    private boolean checkPhoneStatus() {
        TraceLog.entryLog();
        mDeviceId = getActivePhone();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED,
                "deviceId final" + mDeviceId);
        mIsPhoneConnected = mDeviceId != null && !mDeviceId.equalsIgnoreCase(MediaConstants.EMPTY_STRING)
                && !mPopupServicePresenter.isActiveCallAvailable();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED,
                "checkPhoneStatus - mIsPhoneConnected" + mIsPhoneConnected);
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
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Type" + mUserMessageInfo.getNotificationMessageType());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_TYPE,
                mUserMessageInfo.getNotificationMessageType());
        int notificationType = userMessageInfo.getNotificationMessageType();
        switch (notificationType) {
            case SiriusxmConstants.NotificationMessageType.ARTIST:
                sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                        .sxm_artist_song_full_screen_notification);
                setArtistAndSongNotificationUi(userMessageInfo, sxmRemoteView);
                break;

            case SiriusxmConstants.NotificationMessageType.SPORTS:
                sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                        .sxm_sports_full_screen_notification);
                setSportsNotificationUi(userMessageInfo, sxmRemoteView);
                break;

            case SiriusxmConstants.NotificationMessageType.IVSM:
                sxmRemoteView = new RemoteViews(mContext.getPackageName(), R.layout
                        .sxm_marketing_full_screen_notification);
                setMarketNotificationUi(userMessageInfo, sxmRemoteView);
                break;

            case SiriusxmConstants.NotificationMessageType.DEFAULT:
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Invalid message type");
                break;

            default:
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Default case");
                break;
        }
        if (sxmRemoteView != null) {
            setTitleUi(userMessageInfo, sxmRemoteView);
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
        setHomeLogoUi(userMessageInfo, sxmRemoteView);
        setAwayLogoUi(userMessageInfo, sxmRemoteView);
    }

    /**
     * @brief Method used to set MarketNotification UI.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView   : Instance of RemoteViews.
     */
    private void setMarketNotificationUi(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        boolean phoneStatus = checkPhoneStatus();
        mLogUtility.info(SiriusxmHmiLogIds
                .SXM_FULL_SCREEN_NOTIFICATIONS_MARKET_NOTIFICATION_PHONE_STATUS, phoneStatus);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "setMarketNotificationUi checkPhoneStatus():" + phoneStatus);
        if (mContext != null) {
            String resourceText = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_siriusxm_marketing_modal_call_sxm);
            String primaryButton = userMessageInfo.getPrimaryButton();
            String secondaryButton = userMessageInfo.getSecondaryButton();
            String buttonTextString = "resourceText" + ":"
                    + SiriusXmConstants.INVALID_STRING_WHITE_SPACE + resourceText
                    + SiriusXmConstants.INVALID_STRING_WHITE_SPACE + "primaryButton" + ":"
                    + SiriusXmConstants.INVALID_STRING_WHITE_SPACE + primaryButton
                    + SiriusXmConstants.INVALID_STRING_WHITE_SPACE + "secondaryButton" + ":"
                    + SiriusXmConstants.INVALID_STRING_WHITE_SPACE + secondaryButton;
            mLogUtility.info(SiriusxmHmiLogIds
                    .SXM_FULL_SCREEN_NOTIFICATIONS_MARKET_NOTIFICATION_RESOURCE_TEXT, buttonTextString);
            if (!TextUtils.isEmpty(userMessageInfo.getBodyText())) {
                sxmRemoteView.setTextViewText(R.id.text_view_popup_desc, userMessageInfo.getBodyText());
            }
            //Setting component if the text is callSxm
            if (resourceText.equalsIgnoreCase(primaryButton)) {
                if (!phoneStatus) {
                    setButtonToActiveInactive(sxmRemoteView, R.id.btn_popup_primary,
                            hmi.common.resources.R.drawable.media_sxm_left_bt_bg_disabled,
                            hmi.common.resources.R.color.color_media_sxm_left_bt_disabled_fg_text_color_1);
                } else {
                    setButtonToActiveInactive(sxmRemoteView, R.id.btn_popup_primary,
                            hmi.common.resources.R.drawable.media_sxm_left_bt_bg_active,
                            hmi.common.resources.R.color.color_media_sxm_left_bt_fg_text_color_1);
                }
            } else if (resourceText.equalsIgnoreCase(secondaryButton)) {
                if (!phoneStatus) {
                    setButtonToActiveInactive(sxmRemoteView, R.id.btn_popup_secondary,
                            hmi.common.resources.R.drawable.media_sxm_right_bt_bg_disabled,
                            hmi.common.resources.R.color.color_media_sxm_right_bt_disabled_fg_text_color_1);
                } else {
                    setButtonToActiveInactive(sxmRemoteView, R.id.btn_popup_secondary,
                            hmi.common.resources.R.drawable.media_sxm_right_bt_bg_active,
                            hmi.common.resources.R.color.color_media_sxm_right_bt_fg_text_color_1);
                }
            } else {
                TraceLog.log(MediaConstants.TAG, "primary button" + userMessageInfo.getPrimaryButton());
                TraceLog.log(MediaConstants.TAG, "secondary button" + userMessageInfo.getSecondaryButton());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set button call sxm to active/ Inactive.
     * @param sxmRemoteView : Object of View.
     * @param buttonId : Button id to be passed.
     * @param drawable : Drawable item to be passed.
     * @param textColor : Text color id to be passed.
     */
    private void setButtonToActiveInactive(RemoteViews sxmRemoteView, int buttonId, int drawable, int textColor) {
        sxmRemoteView.setInt(buttonId, SiriusXmConstants.SET_BG_RESOURCES, drawable);
        sxmRemoteView.setTextColor(buttonId, MediaUtils.getColorResource(mContext, textColor));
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
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BITMAP_STATUS,
                    "SxmFullScreenNotification :convertToBitmap = empty" + emptyBitmap);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_BITMAP_STATUS,
                    "SxmFullScreenNotification :convertToBitmap = not empty");
        }

        return mutableBitmap;
    }

    /**
     * @brief Method used to set tittle UI.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView   : Instance of RemoteViews.
     */
    private void setTitleUi(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(userMessageInfo.getTitleText())) {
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
        String primaryButton = userMessageInfo.getPrimaryButton();
        String secondaryButton = userMessageInfo.getSecondaryButton();
        String tertiaryButton = userMessageInfo.getTertiaryButton();
        String buttonText = "PRIMARY:" + primaryButton + "SECONDARY:" + secondaryButton + "TERTIARY:" + tertiaryButton;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_BUTTON_TEXT, buttonText);
        if (primaryButton == null && secondaryButton != null) {
            sxmRemoteView.setViewVisibility(R.id.layout_popup_buttons, View.GONE);
            sxmRemoteView.setViewVisibility(R.id.btn_popup_container, View.VISIBLE);
            sxmRemoteView.setTextViewText(R.id.btn_popup, userMessageInfo.getSecondaryButton());
        } else if (primaryButton != null && secondaryButton == null) {
            sxmRemoteView.setViewVisibility(R.id.layout_popup_buttons, View.GONE);
            sxmRemoteView.setViewVisibility(R.id.btn_popup_container, View.VISIBLE);
            sxmRemoteView.setTextViewText(R.id.btn_popup, primaryButton);
        } else {
            sxmRemoteView.setViewVisibility(R.id.layout_popup_buttons, View.VISIBLE);
            sxmRemoteView.setViewVisibility(R.id.btn_popup_container, View.GONE);
            sxmRemoteView.setTextViewText(R.id.btn_popup_primary, primaryButton);
            sxmRemoteView.setTextViewText(R.id.btn_popup_secondary, secondaryButton);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss the current showing popup.
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_DISMISS_POPUP);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "DISMISS_POPUP");
        if (mPopupReceiptNumber > MediaConstants.INVALID_RECEIPT_NUMBER) {
            boolean isDismissPopup = mPopupServicePresenter.dismissPopup(mPopupReceiptNumber);
            mLogUtility.info(SiriusxmHmiLogIds.POPUP_DISMISS_STATUS, isDismissPopup);
            if (isDismissPopup) {
                mPopupServicePresenter.setActivePopupReceiptNumber(MediaConstants.INVALID_RECEIPT_NUMBER);
                mLogUtility.info(SiriusxmHmiLogIds.SET_ACTIVE_POPUP_RECEIPT_NUMBER,
                        "FullScreenNotifications > dismissPopup:" + mPopupReceiptNumber);
            }
        }
        mPopupReceiptNumber = MediaConstants.INVALID_RECEIPT_NUMBER;
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_DISMISS_POPUP_RECEIPT_NUMBER" + mPopupReceiptNumber);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                mPopupReceiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dismiss the currently active popup.
     * @param popupReceiptNumber : Popup receipt number.
     */
    public void dismissActivePopup(int popupReceiptNumber) {
        TraceLog.entryLog();
        mPopupReceiptNumber = popupReceiptNumber;
        dismissPopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call setCurrentMessageEventVisible Api after displaying the popup.
     * @param popupReceiptNumber : Variable to store popup receipt number.
     * @param queueId : Variable to store popup queue id.
     */
    private void setCurrentMessageEventVisible(int popupReceiptNumber, int queueId) {
        TraceLog.entryLog();
        if (popupReceiptNumber != MediaConstants.INVALID_RECEIPT_NUMBER) {
            int status = mPopupServicePresenter.setCurrentMessageEventVisible(queueId);
            if (status == MediaConstants.ITEM_INVALID) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "setCurrentMessageEventVisible Api failed.");
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_SET_CURRENT_MESSAGE_EVENT_VISIBLE_API_FAILED);
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "invalid popup receipt number");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set sports notification priority.
     * @param sxmRemoteView : Instance of RemoteViews.
     * @return ExtPopupReqInfo : Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo setSportsArtistNotificationPriority(RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        int[] buttonIds = {MediaUtils.isSeven(mContext) ? R.id.relative_layout_close_button
                : R.id.button_popup_close, R.id.btn_popup_secondary, R.id.btn_popup_primary};
        reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MIN)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(SiriusXmConstants.POPUP_DISPLAY_TIMEOUT_SXM_POPUP)
                .setContent(sxmRemoteView)
                .setUserOperation(true)
                .setCanceledOnTouchOutside(true)
                .setOperationEnabledParts(buttonIds);
        TraceLog.exitLog();
        return reqInfo;
    }

    /**
     * @brief Method used to set market notification priority.
     * @param sxmRemoteView : Instance of RemoteViews.
     * @return ExtPopupReqInfo : Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo setMarketNotificationPriority(RemoteViews sxmRemoteView) {
        TraceLog.entryLog();
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        int[] buttonIds = {MediaUtils.isSeven(mContext) ? R.id.relative_layout_close_button
                : R.id.button_popup_close, R.id.btn_popup_secondary, R.id.btn_popup_primary};
        reqInfo.setShowPriority(SiriusXmConstants.PRIORITY_THREE)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setContent(sxmRemoteView)
                    .setUserOperation(true)
                    .setOperationEnabledParts(buttonIds);
        TraceLog.exitLog();
        return reqInfo;
    }

    /**
     * @brief Method used to set home logo UI.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView : Instance of RemoteViews.
     */
    private void setHomeLogoUi(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_SET_HOMELOGO_UI);
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(userMessageInfo.getRightImageUri())) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "setHomeLogoUi inside image available"
                    + userMessageInfo.getRightImageUri());
            sxmRemoteView.setViewVisibility(R.id.image_popup_icon_home, View.VISIBLE);
            sxmRemoteView.setViewVisibility(R.id.text_popup_abvsn_home, View.GONE);
            Uri logoUri = Uri.parse(userMessageInfo.getRightImageUri());
            if (logoUri != null) {
                sxmRemoteView.setImageViewUri(R.id.image_popup_icon_home, logoUri);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, SET_MARKET_NOTIFICATION_UI_LOGO_NULL);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_SET_HOMELOGO_UI_LOGO_URI_NULL);
                setHomeLogoAbbreviation(userMessageInfo, sxmRemoteView);
            }
        } else if (!TextUtils.isEmpty(userMessageInfo.getRightImageFallBackText())) {
            setHomeLogoAbbreviation(userMessageInfo, sxmRemoteView);
        } else {
            sxmRemoteView.setViewVisibility(R.id.image_popup_icon_home, View.GONE);
            sxmRemoteView.setViewVisibility(R.id.text_popup_abvsn_home, View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set home logo abbreviation.
     * */
    private void setHomeLogoAbbreviation(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "setHomeLogoUi inside fallback text"
                + userMessageInfo.getRightImageFallBackText());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_SET_HOMELOGO_UI_FALLBACKTEXT,
                userMessageInfo.getRightImageFallBackText());
        sxmRemoteView.setViewVisibility(R.id.image_popup_icon_home, View.GONE);
        sxmRemoteView.setViewVisibility(R.id.text_popup_abvsn_home, View.VISIBLE);
        sxmRemoteView.setTextViewText(R.id.text_popup_abvsn_home,
                userMessageInfo.getRightImageFallBackText());
    }

    /**
     * @brief Method used to set away logo UI.
     * @param userMessageInfo : Instance of UserMessageInfo.
     * @param sxmRemoteView : Instance of RemoteViews.
     */
    private void setAwayLogoUi(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_SET_AWAYLOGO_UI);
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(userMessageInfo.getLeftImageUri())) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "setAwayLogoUi inside image available"
                    + userMessageInfo.getLeftImageUri());
            sxmRemoteView.setViewVisibility(R.id.image_popup_icon_visitor, View.VISIBLE);
            sxmRemoteView.setViewVisibility(R.id.text_popup_abvsn_visitor, View.GONE);
            Uri logoUri = Uri.parse(userMessageInfo.getLeftImageUri());
            if (logoUri != null) {
                sxmRemoteView.setImageViewUri(R.id.image_popup_icon_visitor, logoUri);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, SET_MARKET_NOTIFICATION_UI_LOGO_NULL);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_SET_AWAYLOGO_UI_LOGO_URI_NULL);
                setAwayLogoAbbreviation(userMessageInfo, sxmRemoteView);
            }
        } else if (!TextUtils.isEmpty(userMessageInfo.getLeftImageFallBackText())) {
            setAwayLogoAbbreviation(userMessageInfo, sxmRemoteView);
        } else {
            sxmRemoteView.setViewVisibility(R.id.image_popup_icon_visitor, View.GONE);
            sxmRemoteView.setViewVisibility(R.id.text_popup_abvsn_visitor, View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set away logo abbreviation.
     * */
    private void setAwayLogoAbbreviation(UserMessageInfo userMessageInfo, RemoteViews sxmRemoteView) {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "setAwayLogoUi inside fallback text"
                + userMessageInfo.getLeftImageFallBackText());
        sxmRemoteView.setViewVisibility(R.id.image_popup_icon_visitor, View.GONE);
        sxmRemoteView.setViewVisibility(R.id.text_popup_abvsn_visitor, View.VISIBLE);
        sxmRemoteView.setTextViewText(R.id.text_popup_abvsn_visitor, userMessageInfo.getLeftImageFallBackText());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_SET_AWAYLOGO_UI_FALLBACKTEXT,
                userMessageInfo.getLeftImageFallBackText());
    }

    /**
     * @brief Method used to handle notify profile status change.
     * @param status : if phone is connected or not.
     */
    public void notifyProfileStatusChanged(boolean status) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULLSCREEN_NOTIFICATION_PROFILE_CHANGE, status);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "notifyProfileStatusChanged:" + status);
        if (mContext != null) {
            int mBtnwidth = mContext.getResources().getInteger(R.integer.popup_btn_width);
            int mBtnheight = mContext.getResources().getInteger(R.integer.popup_btn_height);

            ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
            updateInfo.setOperationEnabled(true);
            Bundle bundleText = new Bundle();
            Bundle bundleImage = new Bundle();

            String resourceText = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_siriusxm_marketing_modal_call_sxm);
            if (mUserMessageInfo != null) {
                String primaryButton = mUserMessageInfo.getPrimaryButton();
                String secondaryButton = mUserMessageInfo.getSecondaryButton();
                if (resourceText.equalsIgnoreCase(primaryButton)) {
                    if (!status) {
                        Drawable drawableDisable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.media_sxm_left_bt_bg_disabled);
                        Bitmap bitmapDisable = convertToBitmap(drawableDisable, mBtnwidth, mBtnheight);
                        bundleImage.putParcelable(String.valueOf(R.id.btn_popup_primary), bitmapDisable);
                        bundleText.putInt(String.valueOf(R.id.btn_popup_primary),
                                MediaUtils.getColorResource(mContext,
                                        hmi.common.resources.R.color.color_media_sxm_left_bt_disabled_fg_text_color_1));
                    } else {
                        Drawable drawableActive = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.media_sxm_left_bt_bg_active);
                        Bitmap bitmapEnable = convertToBitmap(drawableActive, mBtnwidth, mBtnheight);
                        bundleImage.putParcelable(String.valueOf(R.id.btn_popup_primary), bitmapEnable);
                        bundleText.putInt(String.valueOf(R.id.btn_popup_primary),
                                MediaUtils.getColorResource(mContext,
                                        hmi.common.resources.R.color.color_media_sxm_left_bt_fg_text_color_1));
                    }
                } else if (resourceText.equalsIgnoreCase(secondaryButton)) {
                    if (!status) {
                        Drawable drawableDisable = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.media_sxm_right_bt_bg_disabled);
                        Bitmap bitmapDisable = convertToBitmap(drawableDisable, mBtnwidth, mBtnheight);
                        bundleImage.putParcelable(String.valueOf(R.id.btn_popup_secondary), bitmapDisable);
                        bundleText.putInt(String.valueOf(R.id.btn_popup_secondary),
                                MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_media_sxm_right_bt_disabled_fg_text_color_1));
                    } else {
                        Drawable drawableActive = mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.media_sxm_right_bt_bg_active);
                        Bitmap bitmapEnable = convertToBitmap(drawableActive, mBtnwidth, mBtnheight);
                        bundleImage.putParcelable(String.valueOf(R.id.btn_popup_secondary), bitmapEnable);
                        bundleText.putInt(String.valueOf(R.id.btn_popup_secondary),
                                MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_media_sxm_right_bt_fg_text_color_1));
                    }
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_MARKET_PROFILE_STATE_UNDEFINED);

                }
                updateInfo.setTextColor(bundleText);
                updateInfo.setDisplayBackgroundImages(bundleImage);
                mPopupServicePresenter.updatePopup(mPopupReceiptNumber, updateInfo);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "notifyProfileStatusChanged : Context is null");
            }
        }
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
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULLSCREEN_NOTIFICATIONS_SET_BUTTON_CLICK_ACTION_QUEUEID, mQueueId);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED,
                "setButtonClickActions" + mIsPhoneConnected);
        //Setting Click event for close button.
        final Intent closeIntent = PopupManager.getInstance().createIntent();
        closeIntent.setClass(mContext, NotificationPopupHandlingReceiver.class);
        closeIntent.setAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
        closeIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_QUEUE_ID, mQueueId);
        closeIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_MESSAGE_DATA, userMessageInfo);
        int uniqueInteger;
        SiriusxmPopupPresenterImpl.getInstance(mContext.getApplicationContext())
                .incrementCounter();
        uniqueInteger = SiriusxmPopupPresenterImpl.getInstance(mContext.getApplicationContext())
                .getCounter();
        String category = POPUP_CATEGORY + uniqueInteger;
        closeIntent.addCategory(category);
        final PendingIntent closeButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                MediaConstants.POPUP_REQUEST_CODE, closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        sxmRemoteView.setOnClickPendingIntent(MediaUtils.isSeven(mContext) ? R.id.relative_layout_close_button
                : R.id.button_popup_close, closeButtonPendingIntent);

        //Setting Click event for secondary button.
        final Intent secondaryButtonIntent = PopupManager.getInstance().createIntent();
        String secondaryButtonText = userMessageInfo.getSecondaryButton();
        secondaryButtonIntent.setClass(mContext, NotificationPopupHandlingReceiver.class);
        secondaryButtonIntent.setAction(SiriusXmConstants.ACTION_POPUP_SECONDARY_BUTTON);
        secondaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_QUEUE_ID, mQueueId);
        secondaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_PHONE_CONNECTED, mIsPhoneConnected);
        secondaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_SECONDARY_BUTTON_TEXT, secondaryButtonText);
        final PendingIntent secondaryButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                MediaConstants.POPUP_REQUEST_CODE, secondaryButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        sxmRemoteView.setOnClickPendingIntent(R.id.btn_popup_secondary, secondaryButtonPendingIntent);

        //Setting Click event for primary button.
        final Intent primaryButtonIntent = PopupManager.getInstance().createIntent();
        String primaryButtonText = userMessageInfo.getPrimaryButton();
        if (primaryButtonText == null && secondaryButtonText != null) {
            primaryButtonIntent.setClass(mContext, NotificationPopupHandlingReceiver.class);
            primaryButtonIntent.setAction(SiriusXmConstants.ACTION_POPUP_SECONDARY_BUTTON);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_QUEUE_ID, mQueueId);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_PHONE_CONNECTED, mIsPhoneConnected);
            final PendingIntent primaryButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, primaryButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            sxmRemoteView.setOnClickPendingIntent(R.id.btn_popup, primaryButtonPendingIntent);
        } else if (primaryButtonText != null && secondaryButtonText == null) {
            primaryButtonIntent.setClass(mContext, NotificationPopupHandlingReceiver.class);
            primaryButtonIntent.setAction(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_QUEUE_ID, mQueueId);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_PRIMARY_BUTTON_TEXT,
                    primaryButtonText);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_PHONE_CONNECTED, mIsPhoneConnected);
            final PendingIntent primaryButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, primaryButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            sxmRemoteView.setOnClickPendingIntent(R.id.btn_popup, primaryButtonPendingIntent);
        } else {
            primaryButtonIntent.setClass(mContext, NotificationPopupHandlingReceiver.class);
            primaryButtonIntent.setAction(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_QUEUE_ID, mQueueId);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_PRIMARY_BUTTON_TEXT,
                        primaryButtonText);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_SECONDARY_BUTTON_TEXT,
                        secondaryButtonText);
            primaryButtonIntent.putExtra(SiriusXmConstants.BUNDLE_SXM_PHONE_CONNECTED, mIsPhoneConnected);
            final PendingIntent primaryButtonPendingIntent = PendingIntent.getBroadcast(mContext,
                    MediaConstants.POPUP_REQUEST_CODE, primaryButtonIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            sxmRemoteView.setOnClickPendingIntent(R.id.btn_popup_primary, primaryButtonPendingIntent);
        }

        ExtPopupReqInfo reqInfo;
        if (userMessageInfo.isIvsmMessage()) {
            reqInfo = setMarketNotificationPriority(sxmRemoteView);
        } else {
            reqInfo = setSportsArtistNotificationPriority(sxmRemoteView);
        }

        try {
            mPopupServicePresenter.playAlert(AudioModeManager.ALERT_TYPE_1);
            mPopupReceiptNumber = mPopupServicePresenter.showPopup(SiriusXmConstants
                    .POPUP_TYPE_SXM, reqInfo, mSiriusxmPopupListener);
            TraceLog.log(MediaConstants.TAG, "on receive sxm notification " + mPopupReceiptNumber);
            mLogUtility.info(
                    SiriusxmHmiLogIds.SXM_FULLSCREEN_NOTIFICATIONS_SET_BUTTON_CLICK_ACTION_RECEIPTNO,
                    mPopupReceiptNumber);
            if (mPopupReceiptNumber > MediaConstants.INVALID_RECEIPT_NUMBER) {
                mPopupServicePresenter.setActivePopupReceiptNumber(mPopupReceiptNumber);
            }
            setCurrentMessageEventVisible(mPopupReceiptNumber, mQueueId);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(closeIntent);
            intentList.add(primaryButtonIntent);
            intentList.add(secondaryButtonIntent);
            SiriusxmPopupPresenterImpl.getInstance(mContext).registerIntent(intentList,
                    mPopupReceiptNumber);
        } catch (IllegalArgumentException exception) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "IllegalArgumentException " + exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to register mPopupHandlingReceiver.
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_REGISTER_RECEIVER");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_REGISTER_RECEIVER);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(SiriusXmConstants.ACTION_POPUP_CLOSE);
        intentFilter.addAction(SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON);
        intentFilter.addAction(SiriusXmConstants.ACTION_POPUP_SECONDARY_BUTTON);
        if (mContext != null) {
            mContext.registerReceiver(mNotificationPopupHandlingReceiver, intentFilter);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief NotificationPopupHandlingReceiver is used to handle button events.
     */
    public static class NotificationPopupHandlingReceiver extends BroadcastReceiver {

        /**
         * @brief Method used to handle receiving events.
         * @param context : Instance of Context.
         * @param intent : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            int queueId = intent.getIntExtra(SiriusXmConstants.BUNDLE_SXM_QUEUE_ID, MediaConstants.INVALID_QUEUE_ID);

            String deviceId = SiriusxmPopupPresenterImpl.getInstance(context).getActivePhone();
            boolean isActiveCall = SiriusxmPopupPresenterImpl.getInstance(context).isActiveCallAvailable();
            boolean isPhoneConnected = deviceId != null && !deviceId.equalsIgnoreCase(MediaConstants.EMPTY_STRING)
                    && !isActiveCall;
            TraceLog.log(Log.INFO, MediaConstants.TAG, "isPhoneConnected " + isPhoneConnected);
            String primaryButtonText = intent.getStringExtra(SiriusXmConstants.BUNDLE_SXM_PRIMARY_BUTTON_TEXT);
            String secondaryButtonText = intent.getStringExtra(SiriusXmConstants.BUNDLE_SXM_SECONDARY_BUTTON_TEXT);
            String callSxm = MediaUtils.getStringResource(context, hmi.common.resources
                    .R.string.media_siriusxm_marketing_modal_call_sxm);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "primaryButtonText " + primaryButtonText);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "secondaryButtonText " + secondaryButtonText);
            TraceLog.log(MediaConstants.TAG, "onReceive QueueId " + queueId);
            TraceLog.log(Log.INFO, MediaConstants.TAG, POPUP_ON_RECEIVE);
            LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
            logUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_ON_RECEIVE);
            logUtility.info(
                    SiriusxmHmiLogIds.SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_QUEUE_ID, queueId);
            logUtility.info(
                    SiriusxmHmiLogIds.SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_ISPHONECONNECTED,
                    "onReceive :" + isPhoneConnected);
            logUtility.info(
                    SiriusxmHmiLogIds.SXM_FULLSCREEN_NOTIFICATIONS_ON_RECEIVE_PRIMARYBUTTONTEXT, primaryButtonText);
            if (intent.getAction() != null) {
                switch (intent.getAction()) {
                    case SiriusXmConstants.ACTION_POPUP_CLOSE:
                        logUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                                "Fulpopup Close receiptId:" + receiptNumber);
                        logUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                                "Fulpopup Close queueId:" + queueId);
                        SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                                .setUserMessageEventFeedback(
                                        SiriusxmConstants.NotificationAciton.DISMISS_BUTTON, receiptNumber, queueId);
                        UserMessageInfo userMessageInfo = intent
                                .getParcelableExtra(SiriusXmConstants.BUNDLE_SXM_MESSAGE_DATA);
                        setButtonClick();
                        // Adding to Android Notification center on dismiss click.
                        NotificationCenterManager.getInstance(context.getApplicationContext())
                                .displayNotification(userMessageInfo);
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "Clicked close button");
                        logUtility.info(
                                SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_CLOSE);
                        break;
                    case SiriusXmConstants.ACTION_POPUP_PRIMARY_BUTTON:
                        if (primaryButtonText.equalsIgnoreCase(SiriusXmConstants.LISTEN_NOW_TEXT)
                                && SiriusxmPopupPresenterImpl
                                .getInstance(context.getApplicationContext())
                                .getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
                            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                            TraceLog.log(Log.INFO, MediaConstants.TAG, "KeySense value ON");
                        } else {
                            TraceLog.log(Log.INFO, MediaConstants.TAG, "KeySense value OFF");
                            if (!(callSxm).equalsIgnoreCase(primaryButtonText)) {
                                setButtonClick();
                                TraceLog.log(Log.INFO, MediaConstants.TAG, "primary button click");
                                logUtility.info(SiriusxmHmiLogIds
                                        .SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_PRIMARY_BUTTON);
                                SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                                        .setUserMessageEventFeedback(SiriusxmConstants
                                                        .NotificationAciton.PRIMARY_BUTTON,
                                                receiptNumber, queueId);
                            } else {
                                setPrimaryButtonClick(isPhoneConnected, context, receiptNumber,
                                        queueId, audioManager);
                            }
                        }

                        break;
                    case SiriusXmConstants.ACTION_POPUP_SECONDARY_BUTTON:
                        if (!(callSxm).equalsIgnoreCase(secondaryButtonText)) {
                            setButtonClick();
                            TraceLog.log(Log.INFO, MediaConstants.TAG, "secondary button click not");
                            logUtility.info(SiriusxmHmiLogIds
                                    .SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_SECONDARY_BUTTON);
                            SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                                    .setUserMessageEventFeedback(SiriusxmConstants
                                            .NotificationAciton.SECONDARY_BUTTON, receiptNumber, queueId);
                        } else {
                            setSecondaryButtonClick(isPhoneConnected, context, receiptNumber,
                                    queueId, audioManager);
                        }
                        break;
                    default:
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "default case");
                        break;
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to set primary button click.
         * @param isPhoneConnected : boolean to show phone connected or not.
         * @param context : Instance of Context.
         * @param receiptNumber : Receipt number.
         * @param queueId : Queue id.
         * @param audioManager : Instance of Audio manager.
         */
        private void setPrimaryButtonClick(boolean isPhoneConnected, Context context, int receiptNumber,
                                           int queueId, AudioManager audioManager) {
            LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
            if (isPhoneConnected) {
                setButtonClick();
                TraceLog.log(Log.INFO, MediaConstants.TAG, "phone connected");
                logUtility.info(SiriusxmHmiLogIds
                        .SXM_FULL_SCREEN_ON_RECEIVE_PRIMARY_BUTTON_PHONE_CONNECTED);
                SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                        .setUserMessageEventFeedback(
                                SiriusxmConstants.NotificationAciton.PRIMARY_BUTTON,
                                receiptNumber, queueId);
                playSoundEffect(audioManager, AudioManager.FX_KEY_CLICK);
            } else {

                logUtility.info(SiriusxmHmiLogIds
                        .SXM_FULL_SCREEN_ON_RECEIVE_PRIMARY_BUTTON_NO_PHONE_CONNECTED);
                playSoundEffect(audioManager, AudioManager.FX_KEYPRESS_INVALID);
            }
        }

        /**
         * @brief Method to set secondary button click.
         * @param isPhoneConnected : boolean to show phone connected or not.
         * @param context : Instance of Context.
         * @param receiptNumber : Receipt number.
         * @param queueId : Queue id.
         * @param audioManager : Instance of Audio manager.
         */
        private void setSecondaryButtonClick(boolean isPhoneConnected, Context context, int receiptNumber,
                                             int queueId, AudioManager audioManager) {
            LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
            if (isPhoneConnected) {
                setButtonClick();
                TraceLog.log(Log.INFO, MediaConstants.TAG, "secondary button click");
                SiriusxmPopupPresenterImpl.getInstance(context.getApplicationContext())
                        .setUserMessageEventFeedback(SiriusxmConstants
                                .NotificationAciton.SECONDARY_BUTTON, receiptNumber, queueId);
                logUtility.info(SiriusxmHmiLogIds
                        .SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_ON_RECEIVE_ACTION_POPUP_SECONDARY_BUTTON);
                playSoundEffect(audioManager, AudioManager.FX_KEY_CLICK);
            } else {

                logUtility.info(SiriusxmHmiLogIds
                        .SXM_FULL_SCREEN_ON_RECEIVE_PRIMARY_BUTTON_NO_PHONE_CONNECTED);
                playSoundEffect(audioManager, AudioManager.FX_KEYPRESS_INVALID);
            }
        }

        /**
         * @brief Method to play key clicked sound.
         * @param audioManager : Instance of Audio manager.
         * @param soundEffect : Value that indicates sound effect to be played.
         */
        private void playSoundEffect(AudioManager audioManager, int soundEffect) {
            if (audioManager != null) {
                audioManager.playSoundEffect(soundEffect);
            }
        }

        /**
         * @brief Method to set button click.
         */
        private static void setButtonClick() {
            sIsBtnClicked = true;
        }
    }

    /**
     * @brief SiriusxmPopupListener is used to handle ExtPopupNotificationListener.
     */
    public class SiriusxmPopupListener implements ExtPopupNotificationListener {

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
         * @param displayStatus : Show status
         * @param extInfo : ExtInfo value.
         * @param receiptNumber : Receipt number.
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
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ON_STATE_CHANGED_DISPLAY_STATUS " + displayStatus);
            mLogUtility.info(
                    SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_LISTENER_ONSTATECHANGED_DISPLAYSTATUS,
                    "onStateChanged:" + displayStatus);
            if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                unRegisterReceiver();
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "popup not disposed");
            }
            TraceLog.log(Log.INFO, MediaConstants.TAG, "full isBtnClicked" + getBtnClick());
            if (!getBtnClick() && displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {

                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_LISTENER_ONSTATECHANGED_AUTODISMISSED);
                SiriusxmPopupPresenterImpl.getInstance(mContext)
                        .setUserMessageEventFeedback(
                                SiriusxmConstants.NotificationAciton.AUTO_DISMISSED, receiptNumber, mQueueId);
                // Adding to Android Notification center on auto dismiss.
                NotificationCenterManager.getInstance(mContext.getApplicationContext())
                        .displayNotification(mUserMessageInfo);
            } else if (getBtnClick() && displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
                setButton();
                TraceLog.log(Log.INFO, MediaConstants.TAG, "full isBtnClicked inside: "
                        + getBtnClick());
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_LISTENER_ONSTATECHANGED_DISPLAYSTATUS,
                        "not DISPLAY_STATUS_DISPOSE");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to unregister receiver.
         */
        private void unRegisterReceiver() {
            TraceLog.entryLog();

            mLogUtility.info(SiriusxmHmiLogIds.SXM_FULL_SCREEN_NOTIFICATIONS_POPUP_UNREGISTER_RECEIVER);
            if (SiriusxmFullScreenNotifications.this.mContext != null) {
                SiriusxmFullScreenNotifications.this.mContext.unregisterReceiver(
                        mNotificationPopupHandlingReceiver);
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
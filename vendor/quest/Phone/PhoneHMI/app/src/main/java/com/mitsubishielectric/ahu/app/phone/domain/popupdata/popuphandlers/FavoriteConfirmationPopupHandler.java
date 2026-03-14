/**
 * @file        FavoriteConfirmationPopupHandler.java
 * @brief       This Dialog class used to show pop up for favorite confirmation, SID:Phone_FavAdded_PU0343.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aju P
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Dialog class used to show pop up for favorite confirmation.
 */
public class FavoriteConfirmationPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener {

    /**
     * LogUtility Instance.
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * String constant to hold button action undo.
     */
    private static final String ACTION_UNDO = "com.mitsubishielectric.ahu.app.phone.undo";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Constant to store X position
     */
    private static final int X_POSITION = PhoneHmiConstants.DEFAULT_INDEX_ZERO;

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Constant to store Y position
     */
    private static final int Y_POSITION = PhoneHmiConstants.DEFAULT_INDEX_ZERO;

    /**
     * Popup ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Variable to store favorite success.
     */
    private static boolean sIsFavorite;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private static IPhoneBookPresenter sPhoneBookPresenter;

    /**
     * Instance of FavoriteContactData
     */
    private static FavoriteContactData sFavoriteContactData;

    /**
     * List of Favorite contacts
     */
    private static List<FavoriteContactData> sFavoriteContactsList = new ArrayList<>();

    /**
     * Represents the popup instance.
     */
    private static PopupManager sPopupInstance;

    /**
     * Device id of active phone
     */
    private static String sDeviceId;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     * @param isFavorite : is favorite value
     * @param favoriteContactData : Instance of FavoriteContactData
     */
    public FavoriteConfirmationPopupHandler(Context context, boolean isFavorite,
                                            FavoriteContactData favoriteContactData) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        sIsFavorite = isFavorite;
        sFavoriteContactData = favoriteContactData;
        sPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mScreenSize = PhoneUtilities.getScreenSize(mContext);
        sPopupInstance = PopupManager.getInstance();
        if (sFavoriteContactData != null) {
            sDeviceId = sFavoriteContactData.getDeviceId();
        } else {
            sLogUtility.warn(PhoneHmiLogIds.FCPH_SFVRT_CNTCT_DATA_NULL);
        }
        sFavoriteContactsList = sPhoneBookPresenter.getFavoriteContactsList(sDeviceId,
                PhoneHmiConstants.DEFAULT_PROFILE_ID);
        TraceLog.exitLog();
    }


    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(Bundle bundle) {
        TraceLog.entryLog();
        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                    R.layout.notification_popup_with_single_button);
            setRemoteViewText(views);
            setRemoteImageBackground(views);

            setRemoteViewButton(PhoneUtilities.getResourceString(mContext,
                    PhoneHmiConstants.FavoriteConfirmation.CLOSE_TEXT), R.id.relative_layout_close,
                    ACTION_CLOSE, views);

            setRemoteViewButton(PhoneUtilities.getResourceString(mContext,
                    PhoneHmiConstants.FavoriteConfirmation.UNDO_TEXT), R.id.btn_undo, ACTION_UNDO, views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.FavoriteConfirmationPopup.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DeletePhoneConstants.DISPLAY_TIME).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);

            int[] buttonIds = {R.id.relative_layout_close, R.id.btn_undo};
            reqInfo.setOperationEnabled(true);
            reqInfo.setDisplayPosition(setDisplayPosition(), true);
            reqInfo.setOperationEnabledParts(buttonIds)
                    .setMinimumDisplayTime(PhoneHmiConstants.DEFAULT_INDEX_ZERO);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                        this, this,
                        PhoneHmiConstants.PhonePopupIds.FAVORITE_CONFIRMATION_POPUP));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.FCPH_SP_MPOPUP_PRSNTR_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.FCPH_SP_MCONTEXT_NULL);
        }

        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set display position of popup
     * @return  Point : Coordinate points of display positions will be returned
     */
    public Point setDisplayPosition() {
        TraceLog.entryLog();
        int x = PhoneHmiConstants.X_POSITION;
        int y = PhoneHmiConstants.Y_POSITION;
        if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize : TEN_POINT_TWO_FIVE_INCH");
            x = mContext.getResources().getInteger(R.integer.popup_xpos);
            y = mContext.getResources().getInteger(R.integer.popup_ypos);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screen Resolution null for Favorite confirmation popup");
        }
        TraceLog.exitLog();
        return new Point(x, y);
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null && sFavoriteContactData != null) {
            String contactName = PhoneUtilities.unicodeWrap(sFavoriteContactData.getDisplayName());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactName_" + contactName);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.FAVORITE_NOTIFICATION_CONTACT_NAME,
                    "contactName: " + contactName, Log.INFO);
            if (contactName != null && contactName.trim().length() == PhoneHmiConstants.START_POSITION) {
                contactName = PhoneUtilities.unicodeWrap(sFavoriteContactData.getContactNumber());
            } else {
                //do nothing.
            }
            remoteViews.setTextViewText(R.id.tv_header, contactName);
            remoteViews.setTextViewText(R.id.btn_undo, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PHONE_FAVORITE_CONFIRMATION_BUTTON_UNDO));
            if (sIsFavorite) {
                remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.PHONE_FAVORITE_CONFIRMATION_TEXTVIEW_MESSAGE));
            } else {
                //do nothing.
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.FCPH_SRVT_REMOTE_VIEWS_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set popup view images.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void setRemoteImageBackground(RemoteViews remoteViews) {
        TraceLog.entryLog();
        //fix for CACDF-66704.
        int favoriteResId;
        if (mContext != null && mContext.getResources() != null) {

            favoriteResId = mContext.getResources().getIdentifier(PhoneDrawableConstants.IC_POPUP_NOTIFICATION_STAR,
                        PhoneHmiConstants.DRAWABLE,
                        PhoneHmiConstants.HMI_COMMON_RESOURCES);

            if (remoteViews != null) {
                remoteViews.setImageViewResource(R.id.ic_notification, favoriteResId);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.FCPH_SRIB_REMOTE_VIEW_OR_DRAWABLE_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext.getResources() is null");
            sLogUtility.warn(PhoneHmiLogIds.FCPH_SRVB_CONTEXT_GET_RESOURCES_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set remote view button
     * @param name        : Button name.
     * @param resId       : Button resource id.
     * @param action      : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     *
     */
    private void setRemoteViewButton(String name, int resId, String action, RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (sPopupInstance != null) {
            if (remoteViews != null && mContext != null) {
                final Intent onClickIntent = sPopupInstance.createIntent();
                onClickIntent.setClass(mContext.getApplicationContext(), FavoriteConfirmationPopupReceiver.class);
                onClickIntent.setAction(action);
                onClickIntent.putExtra(name, resId);
                final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                        PhoneHmiConstants.REQ_CODE_ONE, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
                remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
                sLogUtility.warn(PhoneHmiLogIds.FCPH_SRVB_REMOTE_VIEWS_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
            sLogUtility.warn(PhoneHmiLogIds.FCPH_SRVB_POPUP_MNGR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener invoked to collect data for list view in popups
     * @param position      : position
     * @param receiptNumber : receipt number
     * @param resourceId    : resource id
     * @return PopupListItemViewInfo : return PopupListItemViewInfo
     *
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "position = [" + position + "], sReceiptNumber = ["
                        + receiptNumber + "], resourceId = [" + resourceId + "]");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener invoked on interaction of  seek bar in popup.
     * @param i  : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     *
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        // Do nothing
    }

    /**
     * @brief Method will be triggered onStateChanged of popup
     * @param displayStatus : display status
     * @param extInfo       : information
     * @param receiptNumber : receipt Number
     *
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.FAVORITE_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.FAVORITE_CONFIRMATION_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.FAVORITE_CONFIRMATION_POPUP, sReceiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.FCPH_OSC_INVALID_STATUS);
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                dismissPopup();
            }
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sReceiptNumber = receiptNumber;
                dismissPopup();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss popup
     */
    private static void dismissPopup() {
        TraceLog.entryLog();
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            sLogUtility.info(PhoneHmiLogIds.FAVORITE_CONFIRMATION_POPUP_RECEIPT_NUMBER, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
            try {
                if (sPopupInstance != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "cancelling popup = [" + sReceiptNumber + "]");
                    boolean cancelReturn = sPopupInstance.cancel(sReceiptNumber, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "cancel() return value = [" + cancelReturn + "]");
                    sLogUtility.info(PhoneHmiLogIds.FAVOURITE_CONFIRM_POPUP_CANCEL_RETURN, cancelReturn);
                    if (!cancelReturn) {
                        sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
                    sLogUtility.warn(PhoneHmiLogIds.FCPH_DP_POPUP_MNGR_NULL);
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("dismissPopup:RemoteException", exception);
                sLogUtility.warn(PhoneHmiLogIds.FAVORITE_CONFIRMATION_POPUP_EXCEPTION, exception.getMessage());
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Favorite confirmation popup.
     */
    public static class FavoriteConfirmationPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                String actionReceived = intent.getAction();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent action = " + actionReceived);
                sLogUtility.info(PhoneHmiLogIds.FAVORITE_CONFIRMATION_POPUP_ON_RECEIVE, intent.getAction(),
                        "onReceive: " + actionReceived);
                switch (actionReceived) {
                    case ACTION_CLOSE:
                        dismissPopup();
                        break;

                    case ACTION_UNDO:
                        undoAction();
                        break;

                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "unhandled action");
                        sLogUtility.warn(PhoneHmiLogIds.FCPH_OR_UNHANDLED_ACTION);
                        break;
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "intent is null");
                sLogUtility.warn(PhoneHmiLogIds.FCPH_OR_INTENT_OR_ACTION);
            }
            TraceLog.exitLog();
        }
    }


    /**
     * @brief Method to undo action
     */
    private static void undoAction() {
        TraceLog.entryLog();
        dismissPopup();
        if (sDeviceId != null && sFavoriteContactData != null && sIsFavorite) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sIsFavorite_" + sIsFavorite
                    + "_sDeviceId_" + sDeviceId
                    + "_sFavoriteContactData_" + sFavoriteContactData.toString());
            sPhoneBookPresenter.removeFavoriteContact(sFavoriteContactData);
            sPhoneBookPresenter.updatePhoneBookData(sFavoriteContactData, sDeviceId, false);
            ArrayList<FavoriteContactData> removeFavList = new ArrayList<>();
            for (FavoriteContactData favoriteListData : sFavoriteContactsList) {
                if (sFavoriteContactData.equals(favoriteListData)) {
                    removeFavList.add(favoriteListData);
                }
            }
            if (!removeFavList.isEmpty() && sFavoriteContactsList != null && !sFavoriteContactsList.isEmpty()) {
                sFavoriteContactsList.removeAll(removeFavList);
            }
        } else {
            //do nothing.
        }
        TraceLog.exitLog();
    }
}

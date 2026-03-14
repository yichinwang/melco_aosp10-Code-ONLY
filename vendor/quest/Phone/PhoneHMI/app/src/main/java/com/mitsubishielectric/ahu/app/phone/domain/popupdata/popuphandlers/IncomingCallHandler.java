/**
 * @file        IncomingCallHandler.java
 * @brief       This class is used for incoming call notification
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.CallBackgroundGrayOut;
import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IIncomingCallPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IncomingCallPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IIncomingCallView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IncomingCallGrayOut;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class is used for incoming call notification.
 */

public class IncomingCallHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        IIncomingCallView, PopupHandlerListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, IncomingCallHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * boolean value to store popup update status
     */
    private static boolean sPopUpUpdateStatus = true;

    /**
     * Presenter instance of incoming call details
     */
    private static IIncomingCallPresenter sIncomingCallPresenter;

    /**
     * Presenter instance of PhoneBookPresenter
     */
    private static IPhoneBookPresenter sPhoneBookPresenter;

    /**
     * Presenter instance of CallDetailsPresenter
     */
    private static ICallDetailsPresenter sCallDetailsPresenter;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Popup ReceiptNumber
     */
    private static int sReceiptNumber;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of CallBackgroundActiveListener
     */
    private IncomingCallGrayOut mCallback;

    /**
     * Instance of Context.
     */
    private RemoteViews mViews;

    /**
     * Variable for device info
     */
    private String mDeviceInfo;

    /**
     * Variable for caller info
     */
    private String mCallerInfo;

    /**
     * Variable for caller image
     */
    private Bitmap mCallerImage;

    /**
     * Variable to store Market Type.
     */
    private int mMarketType;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = PhoneHmiConstants.PENDING_INTENT_ID;

    /**
     * Incoming call data
     */
    private CallData mIncomingCallData;

    /**
     * Call details presenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter = null;

    /**
     * Variable to store mute button visibility status.
     */
    private boolean mMuteStatus;

    /**
     * Variable to store transfer button visibility status.
     */
    private boolean mTransferStatus;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * @brief Constructor used to set call details model object.
     */
    public IncomingCallHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        mScreenResolution = ScreenResolution.getInstance(context);
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_CONSTRUCTOR_ENTRY);
        sIncomingCallPresenter = IncomingCallPresenter.getInstance();
        sPhoneBookPresenter = PhoneBookPresenter.getInstance();
        sCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mMarketType = sPhoneBookPresenter.getMarketArea();
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        sPopUpUpdateStatus = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Checks if any instance of Incoming call popup is active
     * @return boolean true if active
     */
    public static boolean isShowing() {
        boolean isShowing = false;
        if (sCallDetailsPresenter != null) {
            isShowing = sCallDetailsPresenter.getIncomingCallDisplayStatus() != PopupConstants.DISPLAY_STATUS_DISPOSE;
        }
        sLogUtility.info(PhoneHmiLogIds.ICH_IS_SHOWING, isShowing);
        return isShowing;
    }

    /**
     * @brief Method to grayout the screen in incoming call
     * @param mCallback : Instance of IncomingCallGrayOut
     */
    public void setCallback(IncomingCallGrayOut mCallback) {
        this.mCallback = mCallback;
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     */
    @Override
    public int showPopup(Bundle bundle) {
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SHOW_POPUP_ENTRY);
        TraceLog.entryLog();
        if (bundle != null) {
            setIncomingCallPopupData(bundle);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SHOW_POPUP_BUDLE_NULL);
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Method to get incoming call data & view.
     * @param bundle : Instance of Bundle.
     */
    private void setIncomingCallPopupData(Bundle bundle) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_PREPARE_POPUP_ENTRY);
        if (mContext != null) {
            Drawable callTransfer;
            if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                callTransfer = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_PHONE_TRANSFER_40);
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "8.4 icon set");
            } else if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                callTransfer = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_PHONE_TRANSFER_64);
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "10.1 icon set");
            } else {
                callTransfer = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_CALL_TRANSFER);
            }
            mIncomingCallData = bundle.getParcelable(PhoneConstants.IncomingCall.KEY_INCOMINGCALL_DATA);

            // CACDF-34565 - incoming call callId is saved for mic mute status check.
            if (sCallDetailsPresenter != null && mIncomingCallData != null) {
                sCallDetailsPresenter.setIncomingCallId(mIncomingCallData.getCallId());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "setIncomingCallId called" + mIncomingCallData.getCallId());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "calldetailspresenter is null in setIncomingCallPopupData");
                sLogUtility.warn(PhoneHmiLogIds.CALLDETAILSPRESENTER_NULL_SETINCOMINGCALLPOPUPDATA);
            }
            Drawable callReject = PhoneUtilities.getDrawableResource(mContext,
                    PhoneDrawableConstants.Call.IC_CALL_REJECT);
            if (sIncomingCallPresenter != null && !sIncomingCallPresenter.getActiveStatus()
                    && (mIncomingCallData != null)
                    && mIncomingCallData.getCallStatus() == CallData.CALL_STATE_INCOMING
                    && callReject != null && callTransfer != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIncomingCallData is" + mIncomingCallData);
                sIncomingCallPresenter.setActiveStatus(true);
                sIncomingCallPresenter.setIsIncomingCallOpen(true);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setting IncomingCallData");
                sIncomingCallPresenter.setIncomingCallData(mIncomingCallData);
                boolean isCallAvailbleOnTwoPhones = bundle.getBoolean(PhoneConstants.IncomingCall
                        .IS_CALLAVAILABLE_ONTWOPHONES);
                sIncomingCallPresenter.setIsCallOnTwoPhones(isCallAvailbleOnTwoPhones);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "isCallAvailbleOnTwoPhones is" + isCallAvailbleOnTwoPhones);
                sLogUtility.info(PhoneHmiLogIds.ISCALLAVAILABLEONTWOPHONES,
                        "isCallAvailbleOnTwoPhones is" + isCallAvailbleOnTwoPhones);
                mViews = new RemoteViews(mContext.getPackageName(), R.layout.incomingcall_popup);
                incomingCallDetailsUpdate();
                setIncomingCallerContactImage();
                mViews.setTextViewText(R.id.text_view_transfer, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.IncomingCallScreen.TRANSFER));
                setInitialAcceptBtn();
                setMuteButton();
                setTransferButton();
                if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                        || (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                    /*CACDF-89126 : Fix for mute and transfer button flashing when user
                     attend second call in second phone.*/
                    if (getPopUpUpdateStatus()) {
                        setMuteTransferBackground();
                        sLogUtility.info(PhoneHmiLogIds.SETINCOMINGCALLPOPUPDATA_STATUS,
                                "getPopUpUpdateStatus() is" + getPopUpUpdateStatus());
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Popup update status true");

                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Popup update status false");
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Screensize not 8.4 or 10.1L");
                    sLogUtility.warn(PhoneHmiLogIds.SCREENSIZE_NOT_EIGHTPOINTFOUR);
                }
                setRemoteViewButton(PhoneHmiConstants.IncomingCallScreen.NAME_BUTTON_ACCEPT,
                        R.id.btn_call_accept, PhoneHmiConstants.IncomingCallPopupButtons.ACCEPT, mViews);
                setRemoteViewButton(PhoneHmiConstants.IncomingCallScreen.NAME_BUTTON_REJECT,
                        R.id.btn_call_reject, PhoneHmiConstants.IncomingCallPopupButtons.REJECT, mViews);

                setRemoteViewButton(PhoneHmiConstants.IncomingCallScreen.NAME_BUTTON_TRANSFER,
                        R.id.btn_call_transfer, PhoneHmiConstants.IncomingCallPopupButtons.TRANSFER, mViews);
                // PNG icon changed as part of FRQA-5704 graphics change
                // Crash fix for bitmap error
                int phoneResId;
                if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                    phoneResId = mContext.getResources().getIdentifier(PhoneDrawableConstants.Call
                            .IC_PHONE_TRANSFER_40, PhoneHmiConstants.DRAWABLE, PhoneHmiConstants.HMI_COMMON_RESOURCES);
                } else if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    phoneResId = mContext.getResources().getIdentifier(PhoneDrawableConstants.Call
                            .IC_PHONE_TRANSFER_64, PhoneHmiConstants.DRAWABLE, PhoneHmiConstants.HMI_COMMON_RESOURCES);
                } else {
                    phoneResId = mContext.getResources().getIdentifier(PhoneDrawableConstants.Call
                            .IC_CALL_TRANSFER, PhoneHmiConstants.DRAWABLE, PhoneHmiConstants.HMI_COMMON_RESOURCES);
                }
                mViews.setImageViewResource(R.id.img_call_transfer, phoneResId);
                setRemoteViewButton(PhoneHmiConstants.IncomingCallScreen.NAME_TEXT_DEVICE_INFO,
                        R.id.text_view_connected_device_name, PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.IncomingCallScreen.DEVICEINFO), mViews);
                setRemoteViewButton(PhoneHmiConstants.IncomingCallScreen.NAME_TEXT_CALLER_INFO,
                        R.id.text_view_incoming_caller_name, PhoneHmiConstants.IncomingCallPopupButtons.ACCEPT, mViews);
                setRemoteViewButton(PhoneStringConstants.IncomingCallScreen.MUTE,
                        R.id.mute_layout_for_first_call, PhoneHmiConstants.IncomingCallPopupButtons.MUTE, mViews);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Remoteview set for buttons");

                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setDisplayPosition(setDisplayPosition(), true);
                reqInfo.setShowPriority(PhoneHmiConstants.IncomingCallPopup.PRIORITY).setRemovalType(PopupConstants
                        .REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(PhoneHmiConstants.IncomingCallPopup.DISPLAY_TIME).setContent(mViews)
                        .setUserOperation(true);

                int[] buttonIds = {R.id.btn_call_accept, R.id.btn_call_reject, R.id.btn_call_transfer,
                    R.id.mute_layout_for_first_call};
                sIncomingCallPresenter.addView(this);
                reqInfo.setOperationEnabled(true);
                reqInfo.setOperationEnabledParts(buttonIds);
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.INCOMING_CALL_POPUP));
                sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_DISPLAY_STATUS_SET);
                sIncomingCallPresenter.setIncomingCallDisplayStatus(true);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_RECEIPT_NO, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);

            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CallStatus is not incoming");
                sLogUtility.warn(PhoneHmiLogIds.NOT_INCOMINGCALL_SETINCOMINGCALLPOPUPDATA);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null in setIncomingCallPopupData");
            sLogUtility.warn(PhoneHmiLogIds.MCONTEXT_NULL_SETINCOMINGCALLPOPUPDATA);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set incoming caller contact image.
     */
    private void setIncomingCallerContactImage() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SET_INCOMING_CALL_CONTACT_IMAGE_ENTRY);
        if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                || (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
            mViews.setTextViewText(R.id.incoming_call_label, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.IncomingCallScreen.INCOMING_CALL_ON_TEXT));
            mViews.setTextViewText(R.id.text_view_incoming_caller_name, mDeviceInfo);
            mViews.setTextViewText(R.id.text_view_connected_device_name, mCallerInfo);
            Bitmap circularBitmap = getCircularBitmap(mCallerImage);
            if (circularBitmap != null) {
                mViews.setImageViewBitmap(R.id.image_view_incoming_call_popup, circularBitmap);
            } else {
                mViews.setImageViewBitmap(R.id.image_view_incoming_call_popup, mCallerImage);
            }
        } else {
            mViews.setTextViewText(R.id.text_view_connected_device_name,
                    String.format(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.IncomingCallScreen.INCOMING_CALL_ON_TEXT_ELSE), mDeviceInfo));
            mViews.setTextViewText(R.id.text_view_incoming_caller_name, mCallerInfo);
            mViews.setImageViewBitmap(R.id.image_view_incoming_call_popup, mCallerImage);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get circular bitmap
     * @param bitmap : Bitmap to get circular shape
     * @return roundBitmap : Circular bitmap to set image will be returned.
     */
    private Bitmap getCircularBitmap(Bitmap bitmap) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_GET_CIRCULAR_IMAGE_ENTRY);
        Bitmap roundBitmap = null;
        if (bitmap != null) {
            final int bitmapWidth = bitmap.getWidth();
            final int bitmapHeight = bitmap.getHeight();
            roundBitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
            final Path bitmapPath = new Path();
            bitmapPath.addCircle((float) ((double) bitmapWidth / PhoneHmiConstants.CONSTANT_TWO),
                    (float) ((double) bitmapHeight / PhoneHmiConstants.CONSTANT_TWO),
                    (float) Math.min(bitmapWidth, (bitmapHeight / PhoneHmiConstants.CONSTANT_TWO)),
                    Path.Direction.CCW);
            final Canvas outputCanvas = new Canvas(roundBitmap);
            outputCanvas.clipPath(bitmapPath);
            outputCanvas.drawBitmap(bitmap, PhoneHmiConstants.CONSTANT_ZERO, PhoneHmiConstants.CONSTANT_ZERO, null);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_GET_CIRCULAR_IMAGE_NULL);
        }
        TraceLog.exitLog();
        return roundBitmap;
    }

    /**
     * @brief Method for set display position of popup
     * @return Point : Points to set display positions will be returned.
     */
    public Point setDisplayPosition() {
        TraceLog.entryLog();
        int x = PhoneHmiConstants.X_POSITION;
        int y = PhoneHmiConstants.Y_POSITION;
        if (mScreenResolution != null) {
            int screenSize = mScreenResolution.getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screensize : TEN_POINT_TWO_FIVE_INCH");
                x = mContext.getResources().getInteger(R.integer.popup_xpos);
                y = mContext.getResources().getInteger(R.integer.popup_ypos);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SCREEN_RESOLUTION_OBJECT_NULL);
        }
        TraceLog.exitLog();
        return new Point(x, y);
    }

    /**
     * @breif Method to set remote view button
     * @param name        : Button name.
     * @param resId       : Button resource id.
     * @param action      : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void setRemoteViewButton(String name, int resId, String action, RemoteViews remoteViews) {
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SET_REMOTE_VIEW_BUTTON_ENTRY);
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), IncomingCallPopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        PopupManager.getInstance().registerIntent(onClickIntent, sReceiptNumber);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to setup accept button view initially.
     */
    private void setInitialAcceptBtn() {
        TraceLog.entryLog();
        String endCurrentCall;
        String declineCurrentCall;
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SET_INITIAL_ACCEPT_BTN_ENTRY);
        if (sIncomingCallPresenter != null) {
            boolean isCallOnTwoPhones = sIncomingCallPresenter.getIsCallOnTwoPhones();
            Drawable callHangUp = PhoneUtilities.getDrawableResource(mContext,
                    PhoneDrawableConstants.Call.IC_CALL_GREEN_HANGUP);
            Drawable callGreen = PhoneUtilities.getDrawableResource(mContext,
                    PhoneDrawableConstants.Call.IC_CALL_GREEN);
            Bitmap callBitmap;
            if (isCallOnTwoPhones) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isCallOnTwoPhones" + isCallOnTwoPhones);
                if (callHangUp != null) {
                    if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                        callHangUp = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Call.IC_CALL_GREEN_CALL_8_4);
                    } else if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                        callHangUp = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Call.IC_CALL_GREEN_CALL_10_1);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mSreenResolution" + mScreenResolution);
                    }
                    callBitmap = ((BitmapDrawable) callHangUp).getBitmap();
                    if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                            || (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                        endCurrentCall = PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.IncomingCallScreen.END_CURRENT_CALL_AND_ANSWER_EPF);
                    } else {
                        endCurrentCall = PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.IncomingCallScreen.END_CURRENT_CALL_AND_ANSWER);
                    }
                    mViews.setTextViewText(R.id.text_end_current_call_accept, endCurrentCall);
                    declineCurrentCall = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.IncomingCallScreen.END_INCOMING_CALL);
                    mViews.setTextViewText(R.id.text_end_current_call_decline, declineCurrentCall);
                    if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                            || (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                        mViews.setViewVisibility(R.id.img_call_end_ll, View.VISIBLE);
                        mViews.setViewVisibility(R.id.qview_img_call_accept, View.VISIBLE);
                        mViews.setViewVisibility(R.id.text_end_current_call_accept_ll, View.VISIBLE);
                        mViews.setViewVisibility(R.id.text_end_current_call_decline_ll, View.VISIBLE);
                    }
                    mViews.setViewVisibility(R.id.text_end_current_call_accept, View.VISIBLE);
                    mViews.setViewVisibility(R.id.text_end_current_call_decline, View.VISIBLE);
                    mViews.setImageViewBitmap(R.id.img_call_accept, callBitmap);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SET_INI_ACCEPT_BTN_CALL_HANGUP_IS_NULL);
                }
            } else {
                if (callGreen != null) {
                    callBitmap = ((BitmapDrawable) callGreen).getBitmap();
                    endCurrentCall = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.IncomingCallScreen.EMPTY_STRING);
                    declineCurrentCall = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.IncomingCallScreen.EMPTY_STRING);
                    mViews.setTextViewText(R.id.text_end_current_call_accept, endCurrentCall);
                    mViews.setTextViewText(R.id.text_end_current_call_decline, declineCurrentCall);
                    mViews.setImageViewBitmap(R.id.img_call_accept, callBitmap);
                    if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                            || (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                        mViews.setViewVisibility(R.id.img_call_end_ll, View.GONE);
                        mViews.setViewVisibility(R.id.qview_img_call_accept, View.GONE);
                        mViews.setViewVisibility(R.id.text_end_current_call_accept_ll, View.GONE);
                        mViews.setViewVisibility(R.id.text_end_current_call_decline_ll, View.GONE);
                    }
                    mViews.setViewVisibility(R.id.text_end_current_call_accept, View.GONE);
                    mViews.setViewVisibility(R.id.text_end_current_call_decline, View.GONE);
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SET_INI_ACCEPT_BTN_CALL_CALL_GREEN_IS_NULL);
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .INCOMING_CALL_HANDLER_INCOMING_CALL_DETAILS_INITIAL_ACCEPT_INCOMINGCALLPRESENTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Show/Hide Mute button.
     * @param status : Status to show or hide mute button, True or False
     */
    private void showMuteButton(boolean status) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SHOW_MUTE_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ICH Entry showMuteButton");
        Bitmap speakerBitmap;
        Bundle bundle = new Bundle();
        Drawable callSpeakerOff = getMuteIcon(false);
        mViews.setTextViewText(R.id.text_view_mute, PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.IncomingCallScreen.MUTE));
        if (callSpeakerOff != null) {
            speakerBitmap = ((BitmapDrawable) callSpeakerOff).getBitmap();
            mViews.setImageViewBitmap(R.id.btn_call_speaker, speakerBitmap);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " showMuteButton " + status);
        ExtPopupUpdateInfo extPopupUpdateInfo = new ExtPopupUpdateInfo();
        String muteBtnLayoutId = String.valueOf(R.id.mute_layout_for_first_call);
        if (status) {
            mViews.setViewVisibility(R.id.mute_layout_for_first_call, View.VISIBLE);
            bundle.putInt(muteBtnLayoutId, View.VISIBLE);
            sIncomingCallPresenter.setMuteButtonHideStatus(false);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "ICH showMuteButton SHOW MuteButton");
        } else {
            mViews.setViewVisibility(R.id.mute_layout_for_first_call, View.GONE);
            bundle.putInt(muteBtnLayoutId, View.GONE);
            sIncomingCallPresenter.setMuteButtonHideStatus(true);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "ICH showMuteButton HIDE MuteButton");
        }
        extPopupUpdateInfo.setVisibility(bundle);
        mPopupPresenter.updatePopup(sReceiptNumber, extPopupUpdateInfo);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ICH Exit showMuteButton");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Show/Hide Transfer button.
     * @param status : Status to show or hide transfer button, True or False
     */
    public void showTransferBtn(boolean status) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SHOW_TRANSFER_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ICH Entry showTransferBtn");
        ExtPopupUpdateInfo extPopupUpdateInfo = new ExtPopupUpdateInfo();
        Bundle bundle = new Bundle();
        String layerTransfer = String.valueOf(R.id.btn_call_transfer);
        if (status) {
            if (mViews != null) {
                mViews.setViewVisibility(R.id.btn_call_transfer, View.VISIBLE);
                if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    String layerSeparator = String.valueOf(R.id.separator_bt);
                    mViews.setViewVisibility(R.id.separator_bt, View.VISIBLE);
                    bundle.putInt(layerSeparator, View.VISIBLE);
                }

            }
            bundle.putInt(layerTransfer, View.VISIBLE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "ICH showTransferBtn SHOW TransferBtn");
        } else {
            if (mViews != null) {
                mViews.setViewVisibility(R.id.btn_call_transfer, View.GONE);
                if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    String layerSeparator = String.valueOf(R.id.separator_bt);
                    mViews.setViewVisibility(R.id.separator_bt, View.GONE);
                    bundle.putInt(layerSeparator, View.GONE);
                }
            }
            bundle.putInt(layerTransfer, View.GONE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "ICH showTransferBtn HIDE TransferBtn");
        }
        extPopupUpdateInfo.setVisibility(bundle);
        mPopupPresenter.updatePopup(sReceiptNumber, extPopupUpdateInfo);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to Show/Hide Mute Transfer Layer for 8.4 & 10.1L variants.
     */
    public void setMuteTransferBackground() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SHOW_MUTE_TRANSFER_LAYER_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ICH Entry showMuteTransferLayer");
        ExtPopupUpdateInfo extPopupUpdateInfo = new ExtPopupUpdateInfo();
        Bundle bundle = new Bundle();
        String layerEntireBg = String.valueOf(R.id.view_entire_bg);
        String layerAcceptDeclineBg = String.valueOf(R.id.view_accept_decline_bg);
        String layerLinearLayoutCallerDetailBg = String.valueOf(R.id.linear_layout_caller_detail);
        if (!mTransferStatus && !mMuteStatus) {
            if (mViews != null) {
                mViews.setViewVisibility(R.id.view_entire_bg, View.INVISIBLE);
                mViews.setViewVisibility(R.id.view_accept_decline_bg, View.VISIBLE);
                mViews.setViewVisibility(R.id.linear_layout_caller_detail, View.GONE);
            }
            bundle.putInt(layerEntireBg, View.INVISIBLE);
            bundle.putInt(layerAcceptDeclineBg, View.VISIBLE);
            bundle.putInt(layerLinearLayoutCallerDetailBg, View.GONE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "ICH showMuteTransferLayer HIDE Mute_Transfer Background");
        } else {
            if (mViews != null) {
                mViews.setViewVisibility(R.id.view_entire_bg, View.VISIBLE);
                mViews.setViewVisibility(R.id.view_accept_decline_bg, View.INVISIBLE);
                mViews.setViewVisibility(R.id.linear_layout_caller_detail, View.VISIBLE);
            }
            bundle.putInt(layerEntireBg, View.VISIBLE);
            bundle.putInt(layerAcceptDeclineBg, View.INVISIBLE);
            bundle.putInt(layerLinearLayoutCallerDetailBg, View.VISIBLE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "ICH showMuteTransferLayer SHOW Mute_Transfer Background");
        }
        extPopupUpdateInfo.setVisibility(bundle);
        mPopupPresenter.updatePopup(sReceiptNumber, extPopupUpdateInfo);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ICH Exit setMuteTransferBackground");
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param position : position
     * @param receiptNumber : receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo : return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_LISTVIEW_GETVIEW,
                new Integer[]{position, receiptNumber, resourceId},
                "position = [" + position + "], sReceiptNumber = ["
                        + receiptNumber + "], resourceId = [" + resourceId + "]");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param i : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ON_SEEK_BAR_PROGRESS_CHANGED_ENTRY);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_SEEKBAR_CHANGES, new Integer[]{i, i1, i2},
                "i = [" + i + "], i1 = [" + i1 + "], i2 = [" + i2 + "]");
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener for handling sReceiptNumber
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sCallDetailsPresenter.setIncomingCallDisplayStatus(displayStatus);
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.INCOMING_CALL_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
            //This method is called to disable touch events when incoming call popup arrives.
            CallBackgroundGrayOut.getInstance().disableBackground();
            if (mCallback != null) {
                mCallback.displayBackgroundGrayOut();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallback null");
                sLogUtility.warn(PhoneHmiLogIds.ICH_CALL_BACK_NULL);
            }
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            if (sIncomingCallPresenter != null) {
                sIncomingCallPresenter.removeView(this);
            }
            //This method is called to enable touch events when incoming call popup is dismissed.
            //CACDF-114529 Change is made for removing BackgroundGrayout ,in case of mcallback it was not working.
            CallBackgroundGrayOut.getInstance().enableBackground();
            if (mCallback != null && sCallDetailsPresenter != null && !sCallDetailsPresenter.getThemeChangeStatus()) {
                mCallback.removeBackgroundGrayOut();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.ICH_OSC_MCALL_BACK_NULL);
                PhoneMainActivity activity = PhoneMainActivity.getInstance();
                if (activity != null && sCallDetailsPresenter != null) {
                    sCallDetailsPresenter.setThemeChangeStatus(false);
                    activity.removeBackgroundGrayOut();
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.ICH_OSC_ACTIVITY_NULL);
                }
            }
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.INCOMING_CALL_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;
            sReceiptInstanceMap.remove(receiptNumber);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displaystatus" + displayStatus);
        }
        if (sIncomingCallPresenter != null) {
            sIncomingCallPresenter.setIncomingCallReceiptNumber(sReceiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the call details to the UI components.
     *        This method update the caller name as well as device name in UI component.
     */
    private void incomingCallDetailsUpdate() {
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_INCOMING_CALL_DETAILS_UPDATE_ENTRY);
        TraceLog.entryLog();
        mDeviceInfo = "";
        if (sIncomingCallPresenter != null) {
            CallData callData = sIncomingCallPresenter.getIncomingCallData();
            if (callData != null) {
                IDeviceDetailsPresenter deviceDetailsInstance = DeviceDetailsPresenter.getInstance();
                if (deviceDetailsInstance != null) {
                    List<DeviceData> deviceList =
                            deviceDetailsInstance
                                    .getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
                    if (deviceList != null && !deviceList.isEmpty()) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceList size:"
                                + deviceList.size());
                        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_LIST, deviceList.size(),
                                "DeviceList size:" + deviceList.size());
                        for (DeviceData deviceData : deviceList) {
                            if (deviceData != null) {
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                        "deviceData.getDeviceID() :" + deviceData.getDeviceId());
                                sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_ID, deviceData.getDeviceId(),
                                        "deviceData.getDeviceID() :" + deviceData.getDeviceId());
                                if (deviceData.getDeviceId() != null
                                        && deviceData.getDeviceId().equals(callData.getDeviceId())) {
                                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.getDeviceName());
                                    mDeviceInfo = PhoneUtilities.checkDeviceName(mContext,
                                            deviceData.getDeviceName());
                                    sLogUtility.info(PhoneHmiLogIds
                                            .INCOMING_CALL_HANDLER_POPUP_DEVICE_NAME, mDeviceInfo);
                                    break;
                                }
                            }
                        }
                    }
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceInfo :" + mDeviceInfo);
                sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_DEVICE_INFO, mDeviceInfo,
                        "mDeviceInfo :" + mDeviceInfo);
                String phoneContactName = callData.getContactName();
                Bitmap callerImage = null;
                if (callData.getCallNumber() != null && !(callData.getCallNumber().isEmpty())) {
                    callerImage = getCallerImageFromPhoneData(callData.getCallNumber(), callData.getDeviceId());
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call number is empty");
                }
                String contactName = PhoneUtilities.getContactNameFromRegion(
                        mMarketType, phoneContactName);
                if (contactName != null && !contactName.isEmpty()) {
                    mCallerInfo = contactName;
                } else {
                    String contactNumber = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                            callData.getCallNumber());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactNumber"
                            + contactNumber);
                    sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_NUMBER, contactNumber,
                            "contactNumber" + contactNumber);
                    if (contactNumber != null && !contactNumber.isEmpty()) {
                        mCallerInfo = PhoneUtilities.unicodeWrap(contactNumber);
                    } else {
                        String privateNumber = PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.IncomingCallScreen.PRIVATE_NUMBER);
                        mCallerInfo = privateNumber;
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PrivateNumber");
                        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_PRIVATE_NUMBER, privateNumber,
                                "PrivateNumber");
                    }
                }

                if (callerImage != null) {
                    mCallerImage = callerImage;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData is null");
                sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_INCOMING_CALL_DETAILS_UPDATE_CALL_DATA_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds
                    .INCOMING_CALL_HANDLER_INCOMING_CALL_DETAILS_UPDATE_INCOMINGCALLPRESENTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get caller image using phone number
     * @param phoneNumber : Contains the phone Number
     * @return Bitmap : Caller image for incoming call
     */
    @Nullable
    public Bitmap getCallerImageFromPhoneData(@Nullable String phoneNumber, @Nullable String deviceId) {
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_GET_CALLER_IMAGE_FROM_PHONE_DATA_ENTRY);
        TraceLog.entryLog();
        int contactId = getContactIdFromPhoneData(phoneNumber, deviceId);
        Bitmap bitmap = null;
        if (contactId != PhoneHmiConstants.NO_CONTACT_ID) {
            bitmap = PhoneUtilities.getContactImage(mContext, contactId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No contact id");
            sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_INVALID_ID, "No contact id");
        }
        TraceLog.exitLog();
        return bitmap;
    }

    /**
     * @brief This method is used for fetching the contact image from number.
     * @param phoneNumber : Contains the call number.
     * @param deviceId : Contains the device Id of active call
     * @return int : This method return the contactId of active call
     */
    private int getContactIdFromPhoneData(@Nullable String phoneNumber, @Nullable String deviceId) {
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_GET_CONTACT_ID_FROM_PHONE_DATA_ENTRY);
        TraceLog.entryLog();
        int contactId;
        ContactEntry contactEntry;
        if (sPhoneBookPresenter != null && deviceId != null && phoneNumber != null) {
            contactEntry = sPhoneBookPresenter.getContactEntryFromNumber(deviceId, phoneNumber);
            if (contactEntry != null) {
                contactId = contactEntry.getContactId();
            } else {
                contactId = PhoneHmiConstants.NO_CONTACT_ID;
            }

        } else {
            contactId = PhoneHmiConstants.NO_CONTACT_ID;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contact Id " + contactId);
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_CONTACT_ID, contactId,
                "Contact Id " + contactId);
        TraceLog.exitLog();
        return contactId;
    }

    /**
     * @brief Function used to notify available status of two phone calls
     */
    @Override
    public void notifyCallOnTwoPhonesStatus() {
        if (getPopUpUpdateStatus()) {
            updateBtnAccept();
        }
    }

    /**
     * @brief Function used to notify incoming call accept and dismiss all popup
     */
    @Override
    public void notifyIncomingCallAccept() {
        dismissAllPopups();
    }

    /**
     * @brief Function used to accept incoming call when phone hardkey is pressed
     */
    @Override
    public void acceptIncomingCallOnPhoneButton() {
        TraceLog.entryLog();
        actionCallAcceptOnPhoneButtonPressed();
        TraceLog.exitLog();
    }


    /**
     * @brief This method is invoked when incoming call is accepted through hardkey phone button
     */
    private void actionCallAcceptOnPhoneButtonPressed() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ACTION_CALL_ACCEPT_ON_PHONE_BTN_ENTRY);
        IncomingCallPopupReceiver.setPopUpUpdateStatus(false);
        if (sIncomingCallPresenter != null) {
            CallData callData = sIncomingCallPresenter.getIncomingCallData();
            if (callData != null) {
                boolean isCallOnTwoPhonesStatus = sIncomingCallPresenter.getIsCallOnTwoPhones();
                sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_CALL_TWOPHONE_STATUS,
                        isCallOnTwoPhonesStatus);
                if (isCallOnTwoPhonesStatus) {
                    sIncomingCallPresenter.acceptMultiPhoneIncomingCall(callData);
                } else {
                    sIncomingCallPresenter.incomingCallAccept(callData);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Incomingcall calldata is null");
                sLogUtility.warn(PhoneHmiLogIds.ICH_ACTION_ACCEPT_CALL_PHONE_CALLDATA_IS_NULL);
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.ICH_ACTION_ACCEPT_INCOMINGCALL_PRESENTER_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to close all popups which are opened
     */
    private void dismissAllPopups() {
        TraceLog.entryLog();
        ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
        Iterator iterator = popupList.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry pair = (Map.Entry) iterator.next();
            int popupReceiptNumber = (int) pair.getValue();
            if (popupReceiptNumber > PhoneHmiConstants.INVALID_RECEIPT) {
                try {
                    if (PopupManager.getInstance() != null) {
                        PopupManager.getInstance().cancel(popupReceiptNumber, true);
                    } else {
                        sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_DISMISS_ALL_POPUPS_POPUPMANAGER_NULL);
                    }
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog("RemoteException :", exception);
                    sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_DISMISS_ALL_POPUPS_EXCEPTION,
                            exception.getMessage());
                }
            }
            iterator.remove();
        }
        IDeviceDetailsPresenter deviceDetailsPresenterInstance = DeviceDetailsPresenter.getInstance();
        if (mPopupPresenter.cancelAllPairingPopups() && deviceDetailsPresenterInstance != null) {
            deviceDetailsPresenterInstance.setLastViewedScreen(PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        }

        if (deviceDetailsPresenterInstance != null
                && deviceDetailsPresenterInstance.getSettingDialogPopupStatus()
                != null) {
            deviceDetailsPresenterInstance.getSettingDialogPopupStatus().closeSettingsDialog();
        }

        if (deviceDetailsPresenterInstance != null
                && deviceDetailsPresenterInstance.getDndDialogPopupStatus() != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DndDialog");
            deviceDetailsPresenterInstance.getSettingDialogPopupStatus().closeSettingsDialog();
            deviceDetailsPresenterInstance.getDndDialogPopupStatus().closeDndSettingsDialog();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify more than one call available
     * @param callListSize : call list size
     */
    @Override
    public void notifyMoreThanOneCallAvailable(int callListSize) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_NOTIFY_MORE_TAHN_ONE_CALL_AVAILABLE_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Entry notifyMoreThanOneCallAvailable");
        setTransferButton();
        setMuteButton();
        if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                || (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
            //CACDF-89126 : Fix for mute and transfer button flashing when user attend second call in second phone.
            if (getPopUpUpdateStatus()) {
                setMuteTransferBackground();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Popup update status false");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set mute button for single-phone.
     */
    private void setMuteButton() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SET_MUTE_BUTTON_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH Entry setMuteButton");
        List<CallData> callDataList = null;
        int mCallCount = PhoneHmiConstants.CALL_COUNT_EMPTY;
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        if (sIncomingCallPresenter != null && mCallDetailsPresenter != null) {
            callDataList = mCallDetailsPresenter.getAllCurrentCalls();
            if (callDataList != null && !callDataList.isEmpty()) {
                mCallCount = sIncomingCallPresenter.getValidCallListSize(callDataList);
            }
        }
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SET_INCOMING_CALL_COUNT, mCallCount,
                "mCallCount " + mCallCount);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH mCallCount " + mCallCount);
        //CACDF-89126 : Fix for mute and transfer button flashing when user attend second call in second phone.
        if (mCallCount == PhoneHmiConstants.CALL_COUNT_EMPTY && getPopUpUpdateStatus()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH mCallCount : " + mCallCount);
            showMuteButton(true);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH mCallCount : " + mCallCount);
            if (callDataList != null) {
                setMuteOnMultiPhone(callDataList);
            } else {
                showMuteButton(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set mute button for multi-phone.
     * @param callDataList : call data list
     */
    private void setMuteOnMultiPhone(List<CallData> callDataList) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SET_MUTE_ON_MULTIPHONE_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH Entry setMuteOnMultiPhone");
        boolean mCallOnSamePhone = checkCallOnSamePhone(callDataList);
        int mActiveCallAudioState = getAudioStateOfActiveCall(callDataList);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH mCallOnSamePhone : " + mCallOnSamePhone);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH mActiveCallAudioState : " + mActiveCallAudioState);
        if (mCallOnSamePhone) {
            // Hide mute button if incoming call on same phone
            mMuteStatus = false;
        } else if (mActiveCallAudioState == PhoneHmiConstants.STATE_AUDIO_DISCONNECTED) {
            // Show mute button if any active call is present audio is transfered
            mMuteStatus = true;
        } else {
            mMuteStatus = false;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH mMuteStatus : " + mMuteStatus);
        //CACDF-89126 : Fix for mute and transfer button flashing when user attend second call in second phone.
        if (getPopUpUpdateStatus()) {
            showMuteButton(mMuteStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Popup update status false");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get audio state of active call
     * @param callDataList : call data list
     * @return int : This method return the audiostate of active call
     */
    private int getAudioStateOfActiveCall(List<CallData> callDataList) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_GET_AUDIO_STATE_ACTIVE_CALL_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH Entry getAudioStateOfActiveCall");
        String mActiveCallDeviceId = null;
        int audioState = PhoneHmiConstants.DEVICE_CONST_ZERO;
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                if (callData != null && mIncomingCallData != null
                        && (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                        || callData.getCallStatus() == CallData.CALL_STATE_HOLD)
                        && callData.getDeviceId() != null
                        && !callData.getDeviceId().equals(mIncomingCallData.getDeviceId())) {
                    mActiveCallDeviceId = callData.getDeviceId();
                    audioState = mCallDetailsPresenter.getAudioState(mActiveCallDeviceId);
                    break;
                }
            }
        }
        TraceLog.exitLog();
        return audioState;
    }

    /**
     * @brief Method to check incoming call on same phone or not.
     * @param callDataList : call data list
     * @return boolean : This method return whether incomingcall @ samephone or not
     */
    private boolean checkCallOnSamePhone(List<CallData> callDataList) {
        TraceLog.entryLog();
        boolean mCallOnSamePhone = false;
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_CHECK_CALL_ON_SAME_PHONE_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH Entry isCallOnSamePhone");
        if (callDataList != null && !callDataList.isEmpty()) {
            for (CallData callData : callDataList) {
                if (callData != null
                        && (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                        || callData.getCallStatus() == CallData.CALL_STATE_HOLD
                        || callData.getCallStatus() == CallData.CALL_STATE_DIALING
                        || callData.getCallStatus() == CallData.CALL_STATE_TERMINATED)
                        && callData.getDeviceId() != null
                        && callData.getDeviceId().equals(mIncomingCallData.getDeviceId())) {
                    mCallOnSamePhone = true;
                    break;
                }
            }
        }
        TraceLog.exitLog();
        return mCallOnSamePhone;
    }

    /**
     * @brief Method to set transfer button view.
     */
    private void setTransferButton() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_SET_TRANSFER_BUTTON_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH Entry setTransferButton");
        boolean mOtherCallAvailable = false;
        boolean mIsCallOnTwoPhones = false;
        boolean mActiveCall = checkAnyActiveCall();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH mOtherCallAvailable : " + mOtherCallAvailable);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH mIsCallOnTwoPhones : " + mIsCallOnTwoPhones);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH mActiveCall : " + mActiveCall);
        if (sIncomingCallPresenter != null) {
            mOtherCallAvailable = sIncomingCallPresenter.getOtherCallAvailable();
            mIsCallOnTwoPhones = sIncomingCallPresenter.getIsCallOnTwoPhones();
        }
        if (mActiveCall || mOtherCallAvailable || mIsCallOnTwoPhones) {
            mTransferStatus = false;
        } else {
            mTransferStatus = true;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH mTransferStatus : " + mTransferStatus);
        //CACDF-89126 : Fix for mute and transfer button flashing when user attend second call in second phone.
        if (getPopUpUpdateStatus()) {
            showTransferBtn(mTransferStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Popup update status false");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check any other active call.
     * @return boolean : This method return active call available or not
     */
    private boolean checkAnyActiveCall() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_CHECK_OTHER_ACTIVE_CALL_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ICH Entry checkAnyActiveCall");
        boolean mActiveCall = false;
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        if (mCallDetailsPresenter != null) {
            List<CallData> callDataList = mCallDetailsPresenter.getAllCurrentCalls();
            if (callDataList != null && !callDataList.isEmpty()) {
                for (CallData callData : callDataList) {
                    if (callData != null
                            && (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_HOLD
                            || callData.getCallStatus() == CallData.CALL_STATE_DIALING
                            || callData.getCallStatus() == CallData.CALL_STATE_TERMINATED)) {
                        mActiveCall = true;
                        break;
                    }
                }
            }
        }
        TraceLog.exitLog();
        return mActiveCall;
    }

    /**
     * @brief This method is used for update mute button icon based on mute status.
     * @param muteStatus : Ringtone mute status True or False
     */
    @Override
    public void updateBtnSpeaker(boolean muteStatus) {
        TraceLog.entryLog();
        ExtPopupUpdateInfo extPopupUpdateInfo = new ExtPopupUpdateInfo();
        Bitmap btnSpeakerBitmap;
        Drawable speakerOff = getMuteIcon(true);
        Drawable speakerOffPrimary = getMuteIcon(false);
        String btnSpeakerId = String.valueOf(R.id.btn_call_speaker);
        Bundle btnSpeakerImageBundle = new Bundle();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ringtone status " + muteStatus);
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_SPEAKER_STATUS, muteStatus,
                "ringtone status " + muteStatus);
        if (mContext != null && speakerOff != null && speakerOffPrimary != null) {
            if (muteStatus) {
                btnSpeakerBitmap = ((BitmapDrawable) speakerOff).getBitmap();
                btnSpeakerImageBundle.putParcelable(btnSpeakerId, btnSpeakerBitmap);
                extPopupUpdateInfo.setDisplayImages(btnSpeakerImageBundle);
            } else {
                btnSpeakerBitmap = ((BitmapDrawable) speakerOffPrimary).getBitmap();
                btnSpeakerImageBundle.putParcelable(btnSpeakerId, btnSpeakerBitmap);
                extPopupUpdateInfo.setDisplayImages(btnSpeakerImageBundle);

            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_UPDATE_BTN_SPEAKER_MCONTEXT_IS_NULL);
        }
        mPopupPresenter.updatePopup(sReceiptNumber, extPopupUpdateInfo);
        TraceLog.exitLog();
    }



    /**
     * @brief This method is used for update accept button icon based on multi phone calls
     */
    private void updateBtnAccept() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_UPDATE_BTN_ACCEPT_ENTRY);
        if (sIncomingCallPresenter != null) {
            boolean mCallOnTwoPhones = sIncomingCallPresenter.getIsCallOnTwoPhones();
            ExtPopupUpdateInfo extPopupUpdateInfo = new ExtPopupUpdateInfo();
            Bitmap btnAcceptBitmap;
            Drawable callHangUp = PhoneUtilities.getDrawableResource(mContext,
                    PhoneDrawableConstants.Call.IC_CALL_GREEN_HANGUP);
            Drawable call = PhoneUtilities.getDrawableResource(mContext,
                    PhoneDrawableConstants.Call.IC_CALL_GREEN);
            String btnAcceptId = String.valueOf(R.id.img_call_accept);
            Bundle btnAcceptImageBundle = new Bundle();
            Bundle strings = new Bundle();
            if (mContext != null && callHangUp != null && call != null) {
                String imgMultiButtonEnd;
                String endCurrentCallTextll;
                String declineTextll;
                String endCurrentCallText = String.valueOf(R.id.text_end_current_call_accept);
                String declineText = String.valueOf(R.id.text_end_current_call_decline);
                String qviewImgAccept;
                if (mCallOnTwoPhones) {
                    if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                        callHangUp = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Call.IC_CALL_GREEN_CALL_8_4);
                    } else if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                        callHangUp = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Call.IC_CALL_GREEN_CALL_10_1);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ScreenResolution" + mScreenResolution);
                    }
                    if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                            || (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                        imgMultiButtonEnd = String.valueOf(R.id.img_call_end_ll);
                        qviewImgAccept = String.valueOf(R.id.qview_img_call_accept);
                        endCurrentCallTextll = String.valueOf(R.id.text_end_current_call_accept_ll);
                        declineTextll = String.valueOf(R.id.text_end_current_call_decline_ll);
                        strings.putInt(imgMultiButtonEnd, View.VISIBLE);
                        strings.putInt(qviewImgAccept, View.VISIBLE);
                        strings.putInt(endCurrentCallTextll, View.VISIBLE);
                        strings.putInt(declineTextll, View.VISIBLE);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Multi incoming Call1");
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Multi incoming Call2");
                    strings.putInt(endCurrentCallText, View.VISIBLE);
                    strings.putInt(declineText, View.VISIBLE);
                    if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                            || (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                        String textEndCall = PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.IncomingCallScreen.END_CURRENT_CALL_AND_ANSWER_EPF);
                        strings.putString(String.valueOf(R.id.text_end_current_call_accept), textEndCall);
                    } else {
                        String textEndCall = PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.IncomingCallScreen.END_CURRENT_CALL_AND_ANSWER);
                        strings.putString(String.valueOf(R.id.text_end_current_call_accept), textEndCall);
                    }
                    String textDeclCall = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.IncomingCallScreen.END_INCOMING_CALL);
                    strings.putString(String.valueOf(R.id.text_end_current_call_decline), textDeclCall);
                    extPopupUpdateInfo.setDisplayStrings(strings);
                    btnAcceptBitmap = ((BitmapDrawable) callHangUp).getBitmap();
                    btnAcceptImageBundle.putParcelable(btnAcceptId, btnAcceptBitmap);
                    extPopupUpdateInfo.setDisplayImages(btnAcceptImageBundle);
                    extPopupUpdateInfo.setVisibility(strings);

                } else {
                    if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                            || (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                        imgMultiButtonEnd = String.valueOf(R.id.img_call_end_ll);
                        qviewImgAccept = String.valueOf(R.id.qview_img_call_accept);
                        endCurrentCallTextll = String.valueOf(R.id.text_end_current_call_accept_ll);
                        declineTextll = String.valueOf(R.id.text_end_current_call_decline_ll);
                        strings.putInt(qviewImgAccept, View.GONE);
                        strings.putInt(imgMultiButtonEnd, View.GONE);
                        strings.putInt(endCurrentCallTextll, View.GONE);
                        strings.putInt(declineTextll, View.GONE);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Single incoming Call1");
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Single incoming Call2");
                    strings.putInt(endCurrentCallText, View.GONE);
                    strings.putInt(declineText, View.GONE);
                    btnAcceptBitmap = ((BitmapDrawable) call).getBitmap();
                    btnAcceptImageBundle.putParcelable(btnAcceptId, btnAcceptBitmap);
                    extPopupUpdateInfo.setDisplayImages(btnAcceptImageBundle);
                    String textEndCall = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.IncomingCallScreen.EMPTY_STRING);
                    extPopupUpdateInfo.setVisibility(strings);
                    strings.putString(String.valueOf(R.id.text_end_current_call_accept), textEndCall);
                    strings.putString(String.valueOf(R.id.text_end_current_call_decline), textEndCall);
                    extPopupUpdateInfo.setDisplayStrings(strings);

                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_UPDATE_BTN_ACCEPT_MCONTEXT_IS_NULL);
            }
            mPopupPresenter.updatePopup(sReceiptNumber, extPopupUpdateInfo);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sIncomingCallPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds
                    .INCOMING_CALL_HANDLER_INCOMING_CALL_DETAILS_UPDATE_BTN_ACCEPT_INCOMINGCALLPRESENTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to Show/Hide Transfer button.
     * @param muteStatus : Status to return selected or unselected mute icon, True or False
     * @return Drawable : return Drawable mute icon
     */
    private Drawable getMuteIcon(boolean muteStatus) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_GET_MUTE_ICON_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ICH Entry getMuteIcon");
        Drawable muteIcon = null;
        if (muteStatus) {
            if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                muteIcon = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_SPEAKER_OFF_SELECTED_40);
            } else if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                muteIcon = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_SPEAKER_OFF_SELECTED_64);
            } else {
                muteIcon = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_SPEAKER_OFF_SELECTED);
            }
        } else {
            if (mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                muteIcon = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_SPEAKER_OFF_BACKGROUND_PRIMARY_40);
            } else if ((mScreenResolution.getScreenSize() == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                muteIcon = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_SPEAKER_OFF_BACKGROUND_PRIMARY_64);
            } else {
                muteIcon = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Call.IC_SPEAKER_OFF_BACKGROUND_PRIMARY);
            }
        }
        TraceLog.exitLog();
        return  muteIcon;
    }

    /**
     * @brief Invoked when popup is shown
     * @param receipt : receipt
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        sReceiptInstanceMap.put(receipt, this);
    }

    public static class IncomingCallPopupReceiver extends BroadcastReceiver {
        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "IncomingCallPopupReceiver onReceive");
            if (intent != null) {
                sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_ON_RECEIVE, intent.getAction(),
                        "IncomingCallPopupReceiver onReceive");
                String actionReceived = intent.getAction();
                switch (actionReceived) {
                    case PhoneHmiConstants.IncomingCallPopupButtons.ACCEPT:
                        actionCallAccept();
                        break;
                    case PhoneHmiConstants.IncomingCallPopupButtons.REJECT:
                        actionCallReject();
                        break;
                    case PhoneHmiConstants.IncomingCallPopupButtons.TRANSFER:
                        actionCallTransfer();
                        break;
                    case PhoneHmiConstants.IncomingCallPopupButtons.MUTE:
                        actionSpeakerMute();
                        break;
                    default:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled action");
                        sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_ON_RECEIVE_INVALID,
                                "unhandled action");
                        break;
                }
            } else {
                // do nothing
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method invoked from onClick method if the state is speaker mute.
         */
        private void actionSpeakerMute() {
            TraceLog.entryLog();
            setPopUpUpdateStatus(false);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "actionCallAccept");
            sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_MUTE, "actionSpeakerMute");
            if (sIncomingCallPresenter != null && !sIncomingCallPresenter.getMuteButtonHideStatus()) {
                sIncomingCallPresenter.changeRingtoneMuteStatus();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "sIncomingCallPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ACTION_MUTE_INCOMINGCALL_PRESENTER_IS_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is invoked from onClick method if the state is call accept.
         */
        private void actionCallAccept() {
            sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ACTION_CALL_ACCEPT_ENTRY);
            TraceLog.entryLog();
            setPopUpUpdateStatus(false);
            if (sIncomingCallPresenter != null) {
                CallData callData = sIncomingCallPresenter.getIncomingCallData();
                if (callData != null) {
                    boolean isCallOnTwoPhonesStatus = sIncomingCallPresenter.getIsCallOnTwoPhones();
                    if (isCallOnTwoPhonesStatus) {
                        sIncomingCallPresenter.acceptMultiPhoneIncomingCall(callData);
                    } else {
                        sIncomingCallPresenter.incomingCallAccept(callData);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "Incomingcall calldata is null");
                    sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ACTION_ACCEPT_CALLDATA_IS_NULL);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ACTION_ACCEPT_INCOMINGCALL_PRESENTER_IS_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is invoked from onClick method if the state is call reject.
         */
        private void actionCallReject() {
            sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ACTION_CALL_REJECT_ENTRY);
            TraceLog.entryLog();
            setPopUpUpdateStatus(false);
            if (sIncomingCallPresenter != null) {
                CallData callData = sIncomingCallPresenter.getIncomingCallData();
                if (callData != null) {
                    sIncomingCallPresenter.incomingCallReject(callData);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "calldata is null");
                    sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ACTION_REJECT_CALLDATA_IS_NULL);

                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "mIncomingCallPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ACTION_REJECT_INCOMINGCALL_PRESENTER_IS_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is invoked from onClick method if the state is call transfer.
         */
        private void actionCallTransfer() {
            sLogUtility.info(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ACTION_CALL_TRANSFER_ENTRY);
            TraceLog.entryLog();
            setPopUpUpdateStatus(false);
            if (sIncomingCallPresenter != null) {
                CallData callData = sIncomingCallPresenter.getIncomingCallData();
                if (callData != null) {
                    sIncomingCallPresenter.incomingCallTransfer(callData);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData is null");
                    sLogUtility.warn(PhoneHmiLogIds
                            .INCOMING_CALL_HANDLER_ACTION_TRANSFER_INCOMINGCALL_CALL_DATA_IS_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "mIncomingCallPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.INCOMING_CALL_HANDLER_ACTION_TRANSFER_INCOMINGCALL_PRESENTER_IS_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Function used to set status of popup update.
         * @param popUpUpdateStatus  : boolean status of popup update
         */
        private static void setPopUpUpdateStatus(boolean popUpUpdateStatus) {
            sPopUpUpdateStatus = popUpUpdateStatus;
        }
    }



    /**
     * @brief  Function used to get status of popup update.
     * @return sPopUpUpdateStatus : return boolean status of popup update
     */
    private boolean getPopUpUpdateStatus() {
        return sPopUpUpdateStatus;
    }

}
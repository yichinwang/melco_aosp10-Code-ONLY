/**
 * @file      CallViewHandler.java
 * @brief     Common Class to handle the actions in call screen(Single/Multi), SID : Multi_Active_Call
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.common;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.ToggleButton;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IRecentsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.RecentsPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactNumber;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Common Class to handle the actions in call screen(Single/Multi).
 */

public class CallViewHandler {

    /**
     * Constant value for Tracelog message.
     */
    private static final String CALL_DATA_IS_NULL = "mCallData is null";
    private static final String CARPLAY_ACTION_PRESSED = "CarPlayAction pressed";
    private static final String CARPLAY_ACTION_RELEASED = "CarPlayAction released";
    private static final String INVALID_MOTIONEVENT = "Invalid MotionEvent";
    private static final String VIEW_OR_MOTIONEVENT_NULL = "view or Motion event is null";
    private static final String NOT_CARPLAYCALLMUTE = "Not CarPlayCallMute";
    private static final String CALLDETAILSPRESENTER_NULL = "Mute - sCallDetailsPresenter is null";
    private static final String ISACTIVE_FALSE_CALL_DIALING = "mIsActive is false or call state is dialing";
    private static final String ISACTIVE_FALSE = "mIsActive is false";
    private static final String AUDIO_STATE = "Audio State: ";
    private static final String TRANSFER_CHECKED = "mTgBtnCallTransfer.isChecked() ";
    private static final String AUDIO_TRANSFER = "AudioTransfer - callData is null";
    private static final String DATA = "Data : ";
    private static final String GETCALLSTATUS = "callData.getCallStatus() ";
    private static final String GETCALLNUMBER = "callData.getCallNumber() ";
    private static final String INITIAL_FAVORITE_STATUS = "CallViewHandler initialFavoriteStatusView";

    /**
     * Single call Ui components
     */
    private TextView mTextViewConnectedPhoneInfo;
    private TextView mTextViewConnectedPhoneStatus;
    private TextView mTextViewContactName;
    private TextView mTextViewContactNumber;
    private TextView mTextViewConnectedCallDuration;
    private RelativeLayout mRelativeLayoutButtonEndCall;
    private ToggleButton mTgBtnCallTransfer;
    private ToggleButton mTgBtnCallMute;
    private Button mButtonCallHold;
    private Button mButtonResume;
    private TextView mTextViewResumeContactName;
    private LinearLayout mLinearLytCallerInfo;
    private ImageView mImageViewFavoriteStatus;
    private View mCallDurationView;
    private FrameLayout mIncomingCallOverLay;
    private TextView mTextViewTransferStatus;
    private TextView mTextViewAudioTransfer;
    private RelativeLayout mRLayoutSingleAudioTransferred;
    private RelativeLayout mRlSingleContactNumber;
    private RelativeLayout mRlSingleCallContactName;
    private RelativeLayout mTgBtnCallMuteLayout;
    private RelativeLayout mRlFavoriteIconArea;
    private RelativeLayout mTgBtnCallHoldLayout;

    /**
     * Multi call Ui components
     */
    private TextView mTxtActiveCallPhoneInfo;
    private TextView mTxtActiveCallStatus;
    private TextView mTxtActiveCallContactName;
    private TextView mTxtActiveCallContactNumber;
    private TextView mTxtActiveCallDuration;
    private TextView mTxtHoldCallPhoneInfo;
    private TextView mTxtHoldCallContactName;
    private TextView mTxtHoldCallContactNumber;
    private ToggleButton mTgBtnCallJoin;
    private ToggleButton mTgBtnCallResume;
    private ImageView mImageViewActiveCallFavorite;
    private LinearLayout mLlHoldCallArea;
    private RelativeLayout mRlContactName;
    private RelativeLayout mRlHoldContactName;
    private View mViewCallDuration;
    private FrameLayout mMultiCallOverLay;
    private TextView mTextViewMultiTransferStatus;
    private TextView mTextViewMultiAudioTransfer;
    private RelativeLayout mTgBtnCallJoinLayout;
    private RelativeLayout mTgBtnCallResumeLayout;


    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Active status.
     */
    private boolean mIsActive = false;

    /**
     * List to store the Call details
     */
    private List<CallData> mCallDataList = new ArrayList<>();

    /**
     * Presenter instance of active device
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of PhoneBook presenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Presenter instance of call details
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * CallData instance
     */
    private CallData mCallData = null;

    /**
     * CallData instance to store the active call data value
     */
    private CallData mActiveCallData;

    /**
     * CallData instance to store the hold call data value
     */
    private CallData mHoldCallData;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Variable to store Market Type.
     */
    private int mMarketType;

    /**
     * variable to store the status of Mic
     */
    private boolean mMicMuteStatus;

    /**
     * Integer value to store callState.
     */
    private int mPreviousCallState = PhoneHmiConstants.DEFAULT_INDEX_ZERO;

    /**
     * List to store emergency numbers
     */
    private List<String> mEmergencyNumbers;

    /**
     * Instance of Recents Presenter
     */
    private IRecentsPresenter mRecentsPresenter;

    /**
     * Time handler for call audio status
     */
    private Handler mAudioTimeHandler;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * Runnable instance to implement the call audio state using handler
     */
    private Runnable mRunnable;

    /**
     * string variable to store log details
     */
    private String mCallFragmentActionFavoriteLog = "CallFragment actionFavoriteContact";
    private String mCallFragmentSetFavoriteStatusLog = "CallFragment setFavoriteStatus";

    /**
     * Variable to represent text size
     */
    private float mTextSize40;

    /**
     * Variable to represent text size
     */
    private float mTextSize60;
    private float mTextSize75;

    /**
     * Variable to represent device info
     */
    private String mDeviceInfo;

    /**
     * Variable to represent call duration
     */
    private long mCallDuration;

    /**
     * Variable to save call screen type
     */
    private String mCallScreenType;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Variable to save active call contact number
     */
    private String mUpdateActiveCallContactNumber;

    /**
     * @brief : Constructor for CallViewHandler.
     * @param context : Instance of context.
     */
    public CallViewHandler(Context context) {
        TraceLog.entryLog();
        this.mContext = context;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mRecentsPresenter = RecentsPresenter.getInstance(mContext);
        mMarketType = mPhoneBookPresenter.getMarketArea();
        mEmergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
        if (mContext != null) {
            mTextSize40 = PhoneUtilities.getResourceDimen(mContext,
                    PhoneHmiConstants.DimenConst.TEXT_SIZE_40_PX);

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "text size 40");
            mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_TEXT_SIZE_40);
            mTextSize60 = PhoneUtilities.getResourceDimen(mContext,
                    PhoneHmiConstants.DimenConst.TEXT_SIZE_60_PX);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "text size 60");
            mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_TEXT_SIZE_60);
            mTextSize75 = PhoneUtilities.getResourceDimen(mContext,
                    PhoneHmiConstants.DimenConst.TEXT_SIZE_75_PX);
            mScreenSize = PhoneUtilities.getScreenSize(mContext);
            mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor for single call with Favorite status.
     * @param textViewConnectedPhoneInfo : Connected call info Text.
     * @param textViewConnectedPhoneStatus : Connected call status Text.
     * @param textViewContactName :  call contact name Text.
     * @param textViewContactNumber :  call contact number Text.
     * @param textViewConnectedCallDuration : Connected call duration Text.
     * @param relativeLayoutButtonEndCall : End call button.
     * @param tgBtnCallTransfer : Call Transfer button.
     * @param tgBtnCallMute : Call Mute button.
     * @param btnCallHold : Call hold button.
     * @param linearLytCallerInfo : call info layout.
     * @param imageViewFavoriteStatus : Favorie contact status
     * @param rlFavoriteIconArea : favorite icon area
     */
    public void setViewsForSingleCall(@Nullable TextView textViewConnectedPhoneInfo,
                                      @Nullable TextView textViewConnectedPhoneStatus,
                                      TextView textViewContactName,
                                      @Nullable TextView textViewContactNumber,
                                      TextView textViewConnectedCallDuration,
                                      RelativeLayout relativeLayoutButtonEndCall,
                                      ToggleButton tgBtnCallTransfer,
                                      ToggleButton tgBtnCallMute,
                                      Button btnCallHold,
                                      LinearLayout linearLytCallerInfo,
                                      @Nullable ImageView imageViewFavoriteStatus,
                                      RelativeLayout relativeLytSingleCallContactName,
                                      RelativeLayout relatevelySingeCallContactNumber,
                                      View callDurationView,
                                      FrameLayout incomingCallOverLay,
                                      @Nullable TextView textViewTransferStatus,
                                      @Nullable TextView textViewAudioTransfer,
                                      @Nullable RelativeLayout rLayoutSingleAudioTransferred,
                                      @Nullable RelativeLayout rTgBtnCallMuteLayout,
                                      RelativeLayout rlFavoriteIconArea,
                                      @Nullable RelativeLayout rTgBtnCallHoldLayout) {

        TraceLog.entryLog();
        this.mTextViewConnectedPhoneInfo = textViewConnectedPhoneInfo;
        this.mTextViewConnectedPhoneStatus = textViewConnectedPhoneStatus;
        this.mTextViewContactName = textViewContactName;
        this.mTextViewContactNumber = textViewContactNumber;
        this.mTextViewConnectedCallDuration = textViewConnectedCallDuration;
        this.mRelativeLayoutButtonEndCall = relativeLayoutButtonEndCall;
        this.mTgBtnCallTransfer = tgBtnCallTransfer;
        this.mTgBtnCallMute = tgBtnCallMute;
        this.mButtonCallHold = btnCallHold;
        this.mLinearLytCallerInfo = linearLytCallerInfo;
        this.mImageViewFavoriteStatus = imageViewFavoriteStatus;
        this.mRlSingleCallContactName = relativeLytSingleCallContactName;
        this.mRlSingleContactNumber = relatevelySingeCallContactNumber;
        this.mCallDurationView = callDurationView;
        this.mIncomingCallOverLay = incomingCallOverLay;
        this.mTextViewTransferStatus = textViewTransferStatus;
        this.mTextViewAudioTransfer = textViewAudioTransfer;
        this.mRLayoutSingleAudioTransferred = rLayoutSingleAudioTransferred;
        this.mTgBtnCallMuteLayout = rTgBtnCallMuteLayout;
        this.mRlFavoriteIconArea = rlFavoriteIconArea;
        this.mTgBtnCallHoldLayout = rTgBtnCallHoldLayout;
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor for multi call.
     * @param relativeLayoutButtonEndCall : End call button.
     * @param tgBtnCallTransfer : Call Transfer button.
     * @param tgBtnCallMute : Call Mute button.
     * @param txtActiveCallPhoneInfo : Active call info Text.
     * @param txtActiveCallStatus : Active call status Text.
     * @param txtActiveCallContactName : Active call contact name Text.
     * @param txtActiveCallContactNumber : Active call contact number Text.
     * @param txtActiveCallDuration : Active call duration Text.
     * @param txtHoldCallPhoneInfo : Hold call info Text.
     * @param txtHoldCallContactName : Hold call Contact name Text.
     * @param txtHoldCallContactNumber : Hold call contact number Text.
     * @param tgBtnCallJoin : Call join button.
     * @param tgBtnCallResume : call resume button.
     * @param llHoldCallArea : Hold call layout.
     * @param rlFavoriteIconArea : favorite icon area
     */
    public void  setViewsForMultiCall(RelativeLayout relativeLayoutButtonEndCall,
                                      @Nullable ToggleButton tgBtnCallTransfer,
                                      ToggleButton tgBtnCallMute,
                                      @Nullable TextView txtActiveCallPhoneInfo,
                                      @Nullable TextView txtActiveCallStatus,
                                      TextView txtActiveCallContactName,
                                      @Nullable TextView txtActiveCallContactNumber,
                                      TextView txtActiveCallDuration,
                                      @Nullable TextView txtHoldCallPhoneInfo,
                                      TextView txtHoldCallContactName,
                                      TextView txtHoldCallContactNumber,
                                      ToggleButton tgBtnCallJoin,
                                      ToggleButton tgBtnCallResume,
                                      LinearLayout llHoldCallArea,
                                      RelativeLayout relativeLytContactName,
                                      RelativeLayout relativeLytHoldContactName,
                                      ImageView imageViewFavoriteStatus,
                                      View callDurationView,
                                      FrameLayout multiCallOverLay,
                                      @Nullable TextView textViewMultiTransferStatus,
                                      @Nullable TextView textViewMultiAudioTransfer,
                                      RelativeLayout rlFavoriteIconArea,
                                      @Nullable RelativeLayout rTgBtnCallMuteLayout,
                                      @Nullable RelativeLayout rTgBtnCallJoinLayout,
                                      @Nullable RelativeLayout rTgBtnCallResumeLayout) {
        TraceLog.entryLog();
        this.mRelativeLayoutButtonEndCall = relativeLayoutButtonEndCall;
        this.mTgBtnCallTransfer = tgBtnCallTransfer;
        this.mTgBtnCallMute = tgBtnCallMute;
        this.mTxtActiveCallPhoneInfo = txtActiveCallPhoneInfo;
        this.mTxtActiveCallStatus = txtActiveCallStatus;
        this.mTxtActiveCallContactName = txtActiveCallContactName;
        this.mTxtActiveCallContactNumber = txtActiveCallContactNumber;
        this.mTxtActiveCallDuration = txtActiveCallDuration;
        this.mTxtHoldCallPhoneInfo = txtHoldCallPhoneInfo;
        this.mTxtHoldCallContactName = txtHoldCallContactName;
        this.mTxtHoldCallContactNumber = txtHoldCallContactNumber;
        this.mTgBtnCallJoin = tgBtnCallJoin;
        this.mTgBtnCallResume = tgBtnCallResume;
        this.mLlHoldCallArea = llHoldCallArea;
        this.mImageViewActiveCallFavorite = imageViewFavoriteStatus;
        this.mRlContactName = relativeLytContactName;
        this.mRlHoldContactName = relativeLytHoldContactName;
        this.mViewCallDuration = callDurationView;
        this.mMultiCallOverLay = multiCallOverLay;
        this.mTextViewMultiTransferStatus = textViewMultiTransferStatus;
        this.mTextViewMultiAudioTransfer = textViewMultiAudioTransfer;
        this.mRlFavoriteIconArea = rlFavoriteIconArea;
        this.mTgBtnCallMuteLayout = rTgBtnCallMuteLayout;
        this.mTgBtnCallJoinLayout = rTgBtnCallJoinLayout;
        this.mTgBtnCallResumeLayout = rTgBtnCallResumeLayout;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to update Hold button properly on joining calls.
     */
    public void setViewsKeypadHoldCall(Button imageButtonResume,
                                       @Nullable TextView textviewContactname) {
        this.mButtonResume = imageButtonResume;
        this.mTextViewResumeContactName = textviewContactname;
    }

    /**
     * @brief This method is used to update Hold button properly on joining calls.
     */
    public void checkHoldStatus() {
        TraceLog.entryLog();
        if (mCallData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Conference status : " + mCallData.getIsConference()
                            + "Call status : " + mCallData.getCallStatus());
            buttonsStateUpdates(mCallData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallData is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_CHS_CALL_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from onClick method for the action Hold.
     */
    public void actionUnHold() {
        TraceLog.entryLog();
        if (mCallData != null && mCallDetailsPresenter != null) {
            mCallDetailsPresenter.unHoldCall(mCallData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, CALL_DATA_IS_NULL);
            mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_ACTION_UNHOLD_CALLDATA_NULL_OR_CALLDETAILPRESENTER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from onClick method for the action Hold.
     */
    public void actionHold() {
        TraceLog.entryLog();
        if (mCallData != null && mCallDetailsPresenter != null) {
            int callStatus = mCallData.getCallStatus();
            if (mButtonCallHold != null) {

                if (callStatus == CallData.CALL_STATE_TERMINATED) {
                    //Make Redial button click
                    mDeviceDetailsPresenter.userConnectedDevices(mCallData.getDeviceId(), true);
                    mCallDetailsPresenter.dial(mCallData.getCallNumber(), mCallData.getDeviceId());
                    mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_ACTION_REDIAL,
                            "CallViewHandler redial click");
                } else {
                    if (callStatus == CallData.CALL_STATE_HOLD) {
                        mCallDetailsPresenter.unHoldCall(mCallData);
                    } else if (callStatus == CallData.CALL_STATE_DIALING
                            || callStatus == CallData.CALL_STATE_ACTIVE) {
                        mCallDetailsPresenter.holdCall(mCallData);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "hold_click call status : "
                                + mCallData.getCallStatus());
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_AH_HOLD_BUTTON_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "sCallDetailsPresenter or mCallData is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_AH_CALL_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from ontouch method for the action Hold of widget.
     * @param touchEvent : touch event.
     */
    public void actionHoldCarPlayCall(int touchEvent) {
        TraceLog.entryLog();
        if (mCallData != null && mCallDetailsPresenter != null) {
            int callStatus = mCallData.getCallStatus();
            if (mButtonCallHold != null) {
                if (callStatus == CallData.CALL_STATE_TERMINATED && mButtonCallHold.isSelected()) {
                    //Make Redial button click
                    mDeviceDetailsPresenter.userConnectedDevices(mCallData.getDeviceId(), true);
                    mCallDetailsPresenter.dial(mCallData.getCallNumber(), mCallData.getDeviceId());
                    mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_ACTION_REDIAL,
                            "CallViewHandler redial click");
                } else {
                    if (callStatus == CallData.CALL_STATE_HOLD) {
                        mCallDetailsPresenter.unHoldCarPlayCall(mCallData, touchEvent);
                    } else if (callStatus == CallData.CALL_STATE_DIALING
                            || callStatus == CallData.CALL_STATE_ACTIVE) {
                        mCallDetailsPresenter.holdCarPlayCall(mCallData, touchEvent);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "hold_click call status : "
                                + mCallData.getCallStatus());
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_AHCPC_HOLD_BUTTON_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "sCallDetailsPresenter or mCallData is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_AHCPC_CALL_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to mic mute for carplay call.
     * @param view : touch view.
     * @param event : touch event.
     */
    public void actionHoldCallWidget(View view, MotionEvent event) {
        TraceLog.entryLog();
        if (mCallData != null && mCallData.getIsCarPlayCall()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CarPlayCallHold");
            if (view != null && event != null) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        actionHoldCarPlayCall(PhoneHmiConstants.ButtonAction.ACTION_PRESS);
                        mLogUtility.info(PhoneHmiLogIds.PSCVH_HOLDCALL_WIDGET_DOWN, CARPLAY_ACTION_PRESSED);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                CARPLAY_ACTION_PRESSED);
                        break;
                    case MotionEvent.ACTION_UP:
                        actionHoldCarPlayCall(PhoneHmiConstants.ButtonAction.ACTION_RELEASE);
                        mLogUtility.info(PhoneHmiLogIds.PSCVH_HOLDCALL_WIDGET_UP, CARPLAY_ACTION_RELEASED);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                CARPLAY_ACTION_RELEASED);
                        break;
                    default:
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                INVALID_MOTIONEVENT);
                        break;
                }

            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        VIEW_OR_MOTIONEVENT_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    NOT_CARPLAYCALLMUTE);
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                //Implemented onClick in SingleCallWidgetFragment.
                //actionHold();
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief This method is triggered when user press on caller information in active call.
     */
    public void unHoldOnCallerInfoClick() {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null && mCallData != null) {
            if (mCallData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                mCallDetailsPresenter.unHoldCall(mCallData);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "call status : " + mCallData.getCallStatus());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "unHoldOnCallerInfoClick - sCallDetailsPresenter or mCallData is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_UHOCIC_SCALL_DTLS_PRSNTR_OR_MCALL_DATA_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered when user press on caller information in active call.
     * @param touchEvent : touch event.
     */
    public void unHoldCarPlayCallOnCallerInfoClick(int touchEvent) {
        TraceLog.entryLog();

        if (mCallDetailsPresenter != null && mCallData != null) {
            if (mCallData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                mCallDetailsPresenter.unHoldCarPlayCall(mCallData, touchEvent);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "call status : " + mCallData.getCallStatus());
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "unHoldCarPlayCallOnCallerInfoClick - sCallDetailsPresenter or mCallData is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_UHCPCOCIC_SCALL_DTLS_PRSNTR_OR_MCALL_DATA_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered when user press on caller information in active call.
     * @param view : touch view.
     * @param event : touch event.
     */
    public void actionUnHoldOnCallerInfoClickWidget(View view, MotionEvent event) {
        TraceLog.entryLog();
        if (mCallData != null && mCallData.getIsCarPlayCall()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CarPlayCallUnHoldonInfoclick");
            if (view != null && event != null) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN :
                        unHoldCarPlayCallOnCallerInfoClick(PhoneHmiConstants.ButtonAction.ACTION_PRESS);
                        mLogUtility.info(PhoneHmiLogIds.PSCVH_UNHOLDCALL_WIDGET_DOWN, CARPLAY_ACTION_PRESSED);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                CARPLAY_ACTION_PRESSED);
                        break;
                    case MotionEvent.ACTION_UP :
                        unHoldCarPlayCallOnCallerInfoClick(PhoneHmiConstants.ButtonAction.ACTION_RELEASE);
                        mLogUtility.info(PhoneHmiLogIds.PSCVH_UNHOLDCALL_WIDGET_UP, CARPLAY_ACTION_RELEASED);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                CARPLAY_ACTION_RELEASED);
                        break;
                    default:
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                INVALID_MOTIONEVENT);
                        break;
                }

            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        VIEW_OR_MOTIONEVENT_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    NOT_CARPLAYCALLMUTE);
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                //Implemented onClick in SingleCallWidgetFragment.
                //unHoldOnCallerInfoClick();
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from onClick method for the action Transfer to phone.
     */
    public void actionTransferToPhone() {
        TraceLog.entryLog();
        if (mTgBtnCallTransfer != null) {
            mTgBtnCallTransfer.setChecked(!mTgBtnCallTransfer.isChecked());
            if (mCallDetailsPresenter != null) {
                if (mCallData != null) {
                    int audioState = mCallDetailsPresenter.getAudioState(mCallData.getDeviceId());
                    mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_ACTION_TRANSFER_TO_PHONE_AUDIO_STATE,
                            "audioState " + audioState);
                    if (audioState == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
                        mCallDetailsPresenter.disconnectAudio(mCallData.getDeviceId());
                    } else if (audioState == PhoneHmiConstants.STATE_AUDIO_DISCONNECTED) {
                        mCallDetailsPresenter.connectAudio(mCallData.getDeviceId());
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Audio state" + audioState);
                        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_ACTION_TRANSFER_PHONE_AUDIO_STATE,
                                "audioState " + audioState);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "call_transfer - mActiveCallData is null");
                    mLogUtility.warn(PhoneHmiLogIds.CVH_ATTP_SCALL_DTLS_PRSNTR_OR_MCALL_DATA_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "call_transfer - sCallDetailsPresenter is null");
                mLogUtility.warn(PhoneHmiLogIds.CVH_ATTP_SCALL_DTLS_PRSNTR_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from onClick method for the action mute.
     */
    public void actionMute() {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null) {
            mMicMuteStatus = mCallDetailsPresenter.getMuteStatus();
            mCallDetailsPresenter.setMuteStatus(!mMicMuteStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Mute - sCallDetailsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_AM_SCALL_DTLS_PRSNTR_NULL);
        }
        if (mTgBtnCallMute != null) {
            mTgBtnCallMute.setChecked(!mTgBtnCallMute.isChecked());

        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mTgBtnCallMute is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to mic mute for carplay call.
     * @param view : touch view.
     * @param event : touch event.
     */
    public void actionMuteCallWidget(View view, MotionEvent event) {
        TraceLog.entryLog();
        if (mCallData != null && mCallData.getIsCarPlayCall()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CarPlayCallMute");
            if (view != null && event != null) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN :
                        mCallDetailsPresenter.muteCarPlayCall(PhoneHmiConstants.ButtonAction.ACTION_PRESS);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                CARPLAY_ACTION_PRESSED);
                        mLogUtility.info(PhoneHmiLogIds.PSCVH_MUTECALL_WIDGET_DOWN, CARPLAY_ACTION_PRESSED);
                        break;
                    case MotionEvent.ACTION_UP :
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                CARPLAY_ACTION_RELEASED);
                        mCallDetailsPresenter.muteCarPlayCall(PhoneHmiConstants.ButtonAction.ACTION_RELEASE);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                CARPLAY_ACTION_PRESSED);
                        mLogUtility.info(PhoneHmiLogIds.PSCVH_MUTECALL_WIDGET_UP, CARPLAY_ACTION_RELEASED);
                        break;
                    default:
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                INVALID_MOTIONEVENT);
                        break;
                }

            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        VIEW_OR_MOTIONEVENT_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    NOT_CARPLAYCALLMUTE);
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                //Implemented onClick in SingleCallWidgetFragment.
                //actionMute();
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from onClick method for the  end call button.
     */
    public void actionEndCall() {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null) {
            mCallDetailsPresenter.terminateCall(mCallData);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "sCallDetailsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_AEC_SCALL_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from onClick method for the  end call button.
     * @param  view : touch view.
     * @param event : touch event.
     */
    public void actionEndCallWidget(View view, MotionEvent event) {
        TraceLog.entryLog();
        if (mCallData != null && mCallData.getIsCarPlayCall()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "CarPlayCallEnd");
            if (view != null && event != null) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN :
                        mCallDetailsPresenter.terminateCarPlayCall(PhoneHmiConstants.ButtonAction.ACTION_PRESS);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                CARPLAY_ACTION_PRESSED);
                        mLogUtility.info(PhoneHmiLogIds.PSCVH_ENDCALL_WIDGET_DOWN, CARPLAY_ACTION_PRESSED);
                        break;
                    case MotionEvent.ACTION_UP :
                        mCallDetailsPresenter.terminateCarPlayCall(PhoneHmiConstants.ButtonAction.ACTION_RELEASE);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "CarPlayAction release");
                        mLogUtility.info(PhoneHmiLogIds.PSCVH_ENDCALL_WIDGET_UP, CARPLAY_ACTION_RELEASED);
                        break;
                    default:
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                INVALID_MOTIONEVENT);
                        break;
                }

            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        VIEW_OR_MOTIONEVENT_NULL);
            }

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Not CarPlayCallEnd");
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                //Implemented onClick in SingleCallWidgetFragment.
                //actionEndCall();
            }

        }
        TraceLog.exitLog();
    }



    /**
     * @brief Function is used to set view details UI Components of Single call screen.
     * @param callScreenType : type of call screen.
     */
    public void setSingleCallViewDetails(String callScreenType) {
        TraceLog.entryLog();
        Drawable drawable;
        mCallScreenType = callScreenType;
        if (mTextViewConnectedCallDuration != null && mRelativeLayoutButtonEndCall != null
                && mButtonCallHold != null
                && mTgBtnCallMute != null) {
            mTextViewConnectedCallDuration.setText("");
            if (mTgBtnCallTransfer != null) {
                if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                    mTgBtnCallTransfer.setTextOn(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.TRANSFER));
                    mTgBtnCallTransfer.setTextOff(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.TRANSFER));
                    if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                        drawable = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.WIDGET_SELECTOR_TRANSFER_TO_PHONE_8_4);
                        mTgBtnCallTransfer.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable,
                                null, null);
                    } else {
                        drawable = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.SELECTOR_BTN_TRANSFER_TO_PHONE);
                        mTgBtnCallTransfer.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable,
                                null, null);
                    }
                } else if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_KEYPAD)) {
                    mTgBtnCallTransfer.setTextOn(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.TRANSFER));
                    mTgBtnCallTransfer.setTextOff(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.TRANSFER));
                    drawable = PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.Selector.SELECTOR_BTN_TRANSFER_TO_PHONE);
                    mTgBtnCallTransfer.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null, null);

                } else {
                    mTgBtnCallTransfer.setTextOn(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.TRANSFER_TO_SPEAKER));
                    mTgBtnCallTransfer.setTextOff(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.TRANSFER_TO_PHONE));
                    drawable = PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.Selector.SELECTOR_BTN_TRANSFER_TO_PHONE);
                    mTgBtnCallTransfer.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null, null);

                }

            }
            if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                    && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                drawable = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Selector.WIDGET_SELECTOR_MUTE_8_4);
                mTgBtnCallMute.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null, null);
            } else {
                drawable = PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.Selector.SELECTOR_BTN_MUTE);
                mTgBtnCallMute.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null, null);
            }
            mButtonCallHold.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_HOLD));
            mTgBtnCallMute.setTextOff(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_MUTE));
            mTgBtnCallMute.setTextOn(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_UNMUTE));

            initDefaultSelection();

            initialFavoriteStatusView(mImageViewFavoriteStatus, mCallScreenType);

        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_SSCVD_ONE_OF_THE_VIEW_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "View is null");
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Function is used to set view details UI Components of Single call screen.
     * @param callScreenType : type of call screen.
     */
    public void setKeyPadSingleCallViewDetails(String callScreenType) {
        TraceLog.entryLog();
        mCallScreenType = callScreenType;
        if (mTextViewConnectedCallDuration != null && mRelativeLayoutButtonEndCall != null
                && mButtonCallHold != null) {
            mTextViewConnectedCallDuration.setText(PhoneHmiConstants.EMPTY_SPACE);
            mButtonCallHold.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_HOLD));
            initialFavoriteStatusView(mImageViewFavoriteStatus, mCallScreenType);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_SET_KEYPAD_SINGLE_CALL_VIEW_DETAILS_VIEW_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "View is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to set hold call details
     */
    public void setHoldCallName() {
        if (mCallData != null && mPhoneBookPresenter != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mActiveCallData : " + mCallData.toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mActiveCallData.getIsConference() : "
                    + mCallData.getIsConference());
            mTextViewResumeContactName.setVisibility(View.VISIBLE);
            if (mCallData.getIsConference()) {
                mTextViewResumeContactName.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants
                                .ActiveCallScreen.CALL_CONFERENCE));
            } else {
                String phoneContactName = mCallData.getContactName();
                String contactName = PhoneUtilities.getContactNameFromRegion(
                        mPhoneBookPresenter.getMarketArea(), phoneContactName);
                if (contactName != null && !contactName.isEmpty()) {
                    mTextViewResumeContactName.setText(PhoneUtilities.unicodeWrap(contactName));
                } else {
                    mTextViewResumeContactName.setText(PhoneUtilities.unicodeWrap(mCallData.getCallNumber()));
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_SINGLE_CALL_CALL_DATA_NULL);
        }
    }


    /**
     * @brief Function used to update call duration after formatting the duration.
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration in milli second
     */
    public void updateCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        mCallDuration = duration;
        if (mCallData != null && mTgBtnCallTransfer != null) {
            if (mIsActive && mCallData.getCallStatus() != CallData.CALL_STATE_DIALING
                    && !mTgBtnCallTransfer.isChecked()) {
                String formattedDuration = PhoneUtilities.formatCallDuration(duration);
                String callDuration;
                if (mCallData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                    if (mCallScreenType != null
                            && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                        callDuration = String.format(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.ActiveCallScreen.CALL_ON_HOLD_WIDGET), formattedDuration);
                    } else {
                        callDuration = String.format(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.ActiveCallScreen.CALL_ON_HOLD), formattedDuration);
                    }
                    mTextViewConnectedCallDuration.setText(callDuration);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            ISACTIVE_FALSE_CALL_DIALING);
                    mLogUtility.info(PhoneHmiLogIds
                                    .CALL_VIEW_HANDLER_UPDATE_CALL_DURATION_MISACTIVE_FALSE_OR_STATE_DIALING,
                            ISACTIVE_FALSE_CALL_DIALING);
                    mTextViewConnectedCallDuration.setText(formattedDuration);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        ISACTIVE_FALSE_CALL_DIALING);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update call duration after formatting the duration.
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration in milli second
     */
    public void updateKeypadCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        if (mCallData != null) {
            if (mIsActive && mCallData.getCallStatus() != CallData.CALL_STATE_DIALING) {
                String formattedDuration = PhoneUtilities.formatCallDuration(duration);
                if (mButtonCallHold != null && mButtonCallHold.isSelected()) {
                    String callDuration = String.format(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.CALL_ON_HOLD), formattedDuration);
                    mTextViewConnectedCallDuration.setText(callDuration);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            ISACTIVE_FALSE_CALL_DIALING);
                    mTextViewConnectedCallDuration.setText(formattedDuration);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        ISACTIVE_FALSE_CALL_DIALING);
            }
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Device Id: " + deviceId + AUDIO_STATE
                + state);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "callAudioTransferStatusChanged Audio state" + state);
        if (mTgBtnCallTransfer != null && deviceId != null && mCallData != null
                && deviceId.equals(mCallData.getDeviceId())) {
            if (state == PhoneHmiConstants.STATE_AUDIO_DISCONNECTED) {
                mTgBtnCallTransfer.setChecked(true);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallData.getCallStatus(): "
                        + mCallData.getCallStatus());
                if (mRlSingleCallContactName != null) {
                    if (mTgBtnCallTransfer.isChecked()) {
                        if (mCallData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                            if (mCallScreenType != null
                                    && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_KEYPAD)) {
                                mRlSingleCallContactName.setVisibility(View.VISIBLE);
                            } else {
                                mRlSingleCallContactName.setVisibility(View.GONE);
                            }
                            if (mCallScreenType != null
                                    && (mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET))
                                    && mCallData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                                mRlSingleCallContactName.setVisibility(View.VISIBLE);
                            }
                        }
                    } else {
                        mRlSingleCallContactName.setVisibility(View.VISIBLE);
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds
                            .CALL_VIEW_HANDLER_CALL_AUDIO_TRANSFER_STATUS_CHANGED_MRLSINGLECALLCONTACTNAME_NULL);
                }
                if (mCallData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                    updateTransferButtonTextSingleCall();
                }
            } else if (state == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
                mTgBtnCallTransfer.setChecked(false);
                if (mCallScreenType != null
                        && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                        && mRlSingleCallContactName != null) {
                    mRlSingleCallContactName.setVisibility(View.VISIBLE);
                }
                visibilitySetTransferButtonTextSingleCall();
                checkMuteStatus();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, AUDIO_STATE + state);
            }

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, TRANSFER_CHECKED
                    + mTgBtnCallTransfer.isChecked());
            if (mTgBtnCallTransfer.isChecked()) {

                disableButtonsInTransfer();
            } else {
                if (mCallData != null) {
                    enableButtonsInTransfer(mCallData.getCallStatus());
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "AudioTransfer - callData is null");
                    mLogUtility.warn(PhoneHmiLogIds.CVH_CATSC_CALL_DATA_VALUE_NULL);

                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, TRANSFER_CHECKED
                    + mTgBtnCallTransfer.isChecked());
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     * @param keypadState : Contains the keypad view state
     */
    public void  keypadSingleCallAudioTransferStatusChanged(String deviceId, int state, int keypadState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Id: " + deviceId + AUDIO_STATE
                + state + "keypadState" + keypadState);
        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_KEYPAD_SINGLE_CALL_AUDIO_TRANSFER_DEVICEID, deviceId,
                "Device id");
        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_KEYPAD_SINGLE_CALL_AUDIO_TRANSFER_STATE_KEYPADSTATE,
                new Integer[]{state, keypadState});
        if (deviceId != null && mCallData != null
                && deviceId.equals(mCallData.getDeviceId())) {
            if (state == PhoneHmiConstants.STATE_AUDIO_DISCONNECTED) {
                if (mTgBtnCallTransfer != null) {
                    mTgBtnCallTransfer.setChecked(true);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallData.getCallStatus(): "
                        + mCallData.getCallStatus());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mRelativeLayoutButtonEndCall.isEnabled() "
                        + mRelativeLayoutButtonEndCall.isEnabled());
                keypadTransferDisconnect(keypadState);
            } else if (state == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
                if (mTgBtnCallTransfer != null) {
                    mTgBtnCallTransfer.setChecked(false);
                }
                keypadTransferConnect(keypadState);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "keypadTransferConnect(keypadState)");
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, AUDIO_STATE + state);
            }
            if (mTgBtnCallTransfer != null && mTgBtnCallTransfer.isChecked()) {
                disableButtonsInTransfer();
            } else {
                if (mCallData != null) {
                    enableButtonsInTransfer(mCallData.getCallStatus());
                } else {
                    //do nothing
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, CALL_DATA_IS_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to notify the call audio connection transfer changes.
     * @param keypadState : Contains the keypad view state
     */
    private void keypadTransferConnect(int keypadState) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "keypadState - " + keypadState);
        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_KEYPAD_TRANSFER_CONNECT_KEYPADSTATE, keypadState);
        switch (keypadState) {
            case PhoneHmiConstants.KeypadCall.ONE:
                keypadSingleCallConnect();
                break;
            case PhoneHmiConstants.KeypadCall.TWO:
                keypadMultiCallConnect();
                break;
            case PhoneHmiConstants.KeypadCall.THREE:
                keypadHoldCallAudioConnect();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "keypadState 1- " + keypadState);
                break;
            default:
                break;
        }
    }

    /**
     * @brief Function used to notify the call audio disconnection transfer changes.
     * @param keypadState : Contains the keypad view state
     */
    private void keypadTransferDisconnect(int keypadState) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "keypadState 100- " + keypadState);
        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_KEYPAD_TRANSFER_DISCONNECT_KEYPADSTATE, keypadState);
        switch (keypadState) {
            case PhoneHmiConstants.KeypadCall.ONE:
                keypadSingleCallDisconnect();
                break;
            case PhoneHmiConstants.KeypadCall.TWO:
                keypadMultiCallDisconnect();
                break;
            case PhoneHmiConstants.KeypadCall.THREE:
                keypadHoldCallAudioDisconnect();
                break;
            default:
                break;
        }
    }

    /**
     * @brief Function used to set view of keypad singlecall screen when audio connected
     */
    private void keypadSingleCallConnect() {
        if (mButtonCallHold != null) {
            mButtonCallHold.setClickable(true);
            mButtonCallHold.setEnabled(true);
            mButtonCallHold.setSelected(false);
        }
        Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_full_value);
        mTextViewConnectedCallDuration.setVisibility(View.VISIBLE);
        mRelativeLayoutButtonEndCall.setClickable(true);
        mRelativeLayoutButtonEndCall.setAlpha(enableAlpha);
        mRelativeLayoutButtonEndCall.setEnabled(true);
        callDetailsUpdate(mCallData, PhoneHmiConstants.CALL_SCREEN_KEYPAD);
    }

    /**
     * @brief Function used to set view of keypad multicall screen when audio connected
     */
    private void keypadMultiCallConnect() {
        Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_full_value);
        Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_value);
        mRelativeLayoutButtonEndCall.setClickable(true);
        mRelativeLayoutButtonEndCall.setAlpha(enableAlpha);
        mRelativeLayoutButtonEndCall.setEnabled(true);
        updateActiveCallScreen(mActiveCallData, PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
        if (mTgBtnCallJoin != null && mTgBtnCallResume != null) {
            if (mActiveCallData != null && mActiveCallData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                mTgBtnCallJoin.setClickable(false);
                mTgBtnCallJoin.setEnabled(false);
                mTgBtnCallJoin.setAlpha(disableAlpha);
                mTgBtnCallResume.setClickable(false);
                mTgBtnCallResume.setEnabled(false);
                mTgBtnCallResume.setSelected(false);
                //CACDF-79388 : Fix for mute Button not greyed out
                if (mTgBtnCallMute != null) {
                    mTgBtnCallMute.setClickable(false);
                    mTgBtnCallMute.setEnabled(false);
                    mTgBtnCallMute.setAlpha(disableAlpha);
                }
            } else {
                mTgBtnCallJoin.setClickable(true);
                mTgBtnCallJoin.setEnabled(true);
                mTgBtnCallJoin.setAlpha(enableAlpha);
                mTgBtnCallResume.setClickable(true);
                mTgBtnCallResume.setEnabled(true);
                mTgBtnCallResume.setSelected(false);
                if (mTgBtnCallMuteLayout != null) {
                    mTgBtnCallMuteLayout.setEnabled(true);
                }
                //CACDF-79388 : Fix for mute Button not greyed out
                if (mTgBtnCallMute != null) {
                    mTgBtnCallMute.setClickable(true);
                    mTgBtnCallMute.setEnabled(true);
                    mTgBtnCallMute.setAlpha(enableAlpha);
                }
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_KEYPAD_MULTICAL_CONNECT_BUTTON_VIEW_NULL);
        }
        mTxtActiveCallDuration.setVisibility(View.VISIBLE);
    }

    /**
     * @brief Function used to set view of keypad single call screen when audio disconnected
     */
    private void keypadSingleCallDisconnect() {
        if (mButtonCallHold != null) {
            mButtonCallHold.setClickable(false);
            mButtonCallHold.setEnabled(false);
            mButtonCallHold.setSelected(false);
        }
        mTextViewConnectedCallDuration.setVisibility(View.GONE);
        Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_end_alpha_value);
        mRelativeLayoutButtonEndCall.setClickable(false);
        mRelativeLayoutButtonEndCall.setAlpha(disableEndAlpha);
        mRelativeLayoutButtonEndCall.setEnabled(false);
        //CACDF-34965 - contact name updation when audio transferred
        if (mTextViewContactName != null && !PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            mTextViewContactName.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.AUDIO_TRANSFERRED));
        }
    }

    /**
     * @brief Function used to set view of keypad multicall screen when audio disconnected
     */
    private void keypadMultiCallDisconnect() {
        Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_value);
        Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_end_alpha_value);
        mRelativeLayoutButtonEndCall.setClickable(false);
        mRelativeLayoutButtonEndCall.setAlpha(disableEndAlpha);
        mRelativeLayoutButtonEndCall.setEnabled(false);
        if (mTgBtnCallJoin != null) {
            mTgBtnCallJoin.setClickable(false);
            mTgBtnCallJoin.setEnabled(false);
            mTgBtnCallJoin.setAlpha(disableAlpha);
        }
        if (mTgBtnCallResume != null) {
            mTgBtnCallResume.setClickable(false);
            mTgBtnCallResume.setEnabled(false);
            mTgBtnCallResume.setSelected(false);
        }
        mTxtActiveCallDuration.setVisibility(View.GONE);
        mTxtActiveCallContactName.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.ActiveCallScreen.AUDIO_TRANSFERRED));
    }

    /**
     * @brief Function used to set view of keypad hold screen when audio disconnected
     */
    private void keypadHoldCallAudioDisconnect() {
        mButtonResume.setClickable(false);
        mButtonResume.setEnabled(false);
        mButtonResume.setSelected(false);
        //CACDF-125684 - set Resume button as disabled state.
        mButtonResume.setPressed(false);
        mTextViewResumeContactName.setVisibility(View.VISIBLE);
        //CACDF-34965 - contact name updation when audio transferred
        mTextViewResumeContactName.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.ActiveCallScreen.AUDIO_TRANSFERRED));
    }

    /**
     * @brief Function used to set view of keypad hold screen when audio connected
     */
    private void keypadHoldCallAudioConnect() {
        mButtonResume.setClickable(true);
        mButtonResume.setEnabled(true);
        mButtonResume.setSelected(true);
        //CACDF-125684 - set Resume button as selected state.
        mButtonResume.setPressed(false);
    }

    /**
     * @brief Function used to set the initial selection status to toggle buttons.
     */
    public void initDefaultSelection() {
        TraceLog.entryLog();
        // Default state of selector is not being set since the selector text setting is done
        // in java file.
        if (mTgBtnCallTransfer != null) {
            mTgBtnCallTransfer.setChecked(false);
        }
        if (mTgBtnCallHoldLayout != null) {
            mTgBtnCallHoldLayout.setEnabled(false);
        }
        if (mButtonCallHold != null) {
            mButtonCallHold.setSelected(false);
            mButtonCallHold.setEnabled(false);
        }  else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_IDS_HOLD_BUTTON_NULL);
        }
        if (mTgBtnCallMute != null) {
            if (mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_KEYPAD)) {
                checkMuteStatus();
            } else {
                mTgBtnCallMute.setChecked(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This Function is used to enable buttons after call audio transfer to HU.
     * @param callStatus : current status of the call.
     */
    public void enableButtonsInTransfer(int callStatus) {
        TraceLog.entryLog();
        switch (callStatus) {
            case CallData.CALL_STATE_ACTIVE:
                enableAllButtons();
                enableAllKeypadButtons();
                break;

            case CallData.CALL_STATE_HOLD:
                enableAllButtons();
                enableAllKeypadButtons();
                if (mLinearLytCallerInfo != null) {
                    mLinearLytCallerInfo.setClickable(true);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds
                            .CALL_VIEW_HANDLER_CALL_ENABLEBUTTONINTRANSFER_MLINEARLYTCALLERINFO_NULL);
                }
                break;

            case CallData.CALL_STATE_DIALING:
                Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                        R.dimen.fragment_single_call_alpha_full_value);
                if (mTgBtnCallMuteLayout != null) {
                    mTgBtnCallMuteLayout.setSelected(false);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "call_state_dialing - mTgBtnCallMuteLayout is null");
                }
                if (mRelativeLayoutButtonEndCall != null) {
                    mRelativeLayoutButtonEndCall.setClickable(true);
                    mRelativeLayoutButtonEndCall.setAlpha(enableAlpha);
                    mRelativeLayoutButtonEndCall.setEnabled(true);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "call_state_dialing - ImageButtonEndCall is null");
                }
                break;

            default:
                if (mCallData != null) {
                    mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_ENABLE_BUTTON_IN_TRANSFER_DEFAULT,
                            mCallData.getCallStatus(), "enableButtonsInTransfer mCallData.getCallStatus = "
                                    + mCallData.getCallStatus());
                }
                break;
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to check and update the audio transfer status of active call.
     */
    public void checkAudioTransferStatus() {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null) {
            if (mCallData != null) {
                if (!mCallData.getIsCarPlayCall()) {
                    audioTransfer();
                } else if (mTgBtnCallTransfer != null) {
                    Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                            R.dimen.fragment_single_call_alpha_value);
                    mTgBtnCallTransfer.setClickable(false);
                    mTgBtnCallTransfer.setAlpha(disableAlpha);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            " CarPlayCall");
                    mLogUtility.info(PhoneHmiLogIds.CVH_CATS_TRANSFER_CARPLAY_CALL);
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "checkAudioTransferStatus transfer else case");
                    mLogUtility.warn(PhoneHmiLogIds.CVH_CATS_TRANSFER_ELSE_CASE);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "AudioTransfer - callData is null");
                mLogUtility.warn(PhoneHmiLogIds.CVH_CATS_CALL_DATA_VALUE_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "AudioTransfer - sCallDetailsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_CATS_SCALL_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check and update the mute status of active call.
     */
    public void checkMuteStatus() {
        TraceLog.entryLog();
        boolean muteStatus;
        if (mCallDetailsPresenter != null) {
            muteStatus = mCallDetailsPresenter.getMuteStatus();
            updateCallMuteStatus(muteStatus);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Mute - sCallDetailsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_CMS_SCALL_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update the mute status of active call.
     * @param muteStatus : Contains the call mute status
     */
    public void updateCallMuteStatus(boolean muteStatus) {
        TraceLog.entryLog();

        if (mTgBtnCallMute != null) {
            mTgBtnCallMute.setChecked(muteStatus);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_UCMS_MTG_BTTN_CALL_MUTE_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to reset single call.
     */
    public void resetCallScreenView() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.CVH_RESET_CALL_SCREEN_VIEW);
        if (mTextViewConnectedCallDuration != null && mTextViewConnectedPhoneStatus != null
                && mTextViewContactName != null) {
            mLogUtility.info(PhoneHmiLogIds.CVH_RESET_CALL_VIEW);
            mTextViewConnectedCallDuration.setText(PhoneHmiConstants.EMPTY_SPACE);
            mTextViewConnectedPhoneStatus.setText(PhoneHmiConstants.EMPTY_SPACE);
            mTextViewContactName.setText(PhoneHmiConstants.EMPTY_SPACE);
            initDefaultSelection();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_RESET_CALL_SCREEN_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the call details to the UI components.
     * @param callScreenType : type of call screen.
     */
    public void updateScreen(String callScreenType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, DATA
                + this.mCallDataList);
        mCallScreenType = callScreenType;
        if (mCallDataList != null) {
            for (int i = 0; i < mCallDataList.size(); i++) {
                mCallData = mCallDataList.get(i);
                if (mCallData != null) {
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.CALL_VIEW_HANDLER_UPDATE_SCREEN_CALLDATA,
                            mCallData.callDataValues(), Log.INFO);
                    mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_UPDATE_SCREEN_CALLDATA, mCallData.toString());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallNumber() and callData.getCallId() " + mCallData.callDataValues());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, DATA
                            + mCallData);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            GETCALLSTATUS + mCallData.getCallStatus());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallId() " + mCallData.getCallId());
                    if (checkActiveCallStatus(mCallData)) {
                        break;
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CVH_US_MCALL_DATA_NULL);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_US_CALL_DATA_LIST_NULL);
        }

        if (mCallDetailsPresenter.getVisibleCallData() != null && mCallData != null
                && mCallData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                && mCallDetailsPresenter.getVisibleCallData().getCallId() != mCallData.getCallId()) {
            //To avoid end call screen being shown in between first active call
        } else {
            callDetailsUpdate(mCallData, mCallScreenType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether the call is in terminate/active/dialing/hold mode
     * @param callData : represents the callData
     * @return boolean : returns status.
     */
    private boolean checkActiveCallStatus(CallData callData) {
        TraceLog.entryLog();
        boolean status = false;
        if (callData != null) {
            int callStatus = callData.getCallStatus();
            if (callStatus == CallData.CALL_STATE_TERMINATED
                    || callStatus == CallData.CALL_STATE_DIALING
                    || callStatus == CallData.CALL_STATE_ACTIVE
                    || callStatus == CallData.CALL_STATE_HOLD) {
                mCallData = callData;
                mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_SINGLE_CALL_STATUS, callStatus);
                status = true;
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Callstatus " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to update the call details to the UI components.
     * @param callData : Contains the call data
     */
    public void callDetailsUpdate(CallData callData, String callScreenType) {
        TraceLog.entryLog();
        mCallScreenType = callScreenType;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Data : "
                + callData);
        mDeviceInfo = PhoneHmiConstants.CALL_INFO_EMPTY_SPACE;
        if (callData != null && mDeviceDetailsPresenter != null) {
            List<DeviceData> deviceList =
                    mDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
            if (deviceList != null && !deviceList.isEmpty()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " DeviceList size:"
                        + deviceList.size());
                mLogUtility.info(PhoneHmiLogIds.CVH_CDU_DEVICE_LIST_SIZE, deviceList.size());
                for (DeviceData deviceData : deviceList) {
                    if (deviceData != null) {
                        if (deviceData.getDeviceId() != null
                                && deviceData.getDeviceId().equals(callData.getDeviceId())) {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    " deviceData.getDeviceId() :" + deviceData.getDeviceId()
                                            + "callData.getDeviceId() : " + callData.getDeviceId());
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, deviceData.getDeviceName());
                            String deviceName = deviceData.getDeviceName();
                            if (deviceName == null || deviceName.isEmpty()) {
                                deviceName = PhoneUtilities.getResourceString(mContext,
                                        PhoneStringConstants.DeviceList.DEFAULT_BLUETOOTH_DEVICE_NAME);
                            }
                            mDeviceInfo = deviceName;
                            mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_DEVICE_INFO, mDeviceInfo);
                            break;
                        }
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.CVH_CDU_DVC_DATA_NULL);
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_CDU_DVC_LIST_NULL_OR_EMPTY);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Name : " + mDeviceInfo);
            callStateMsgDisplay(callData.getCallStatus());
            updateActiveCallInformation(callData, mCallScreenType);
            buttonsStateUpdates(callData);
            disableTransferOption(callData, callScreenType);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_CDU_CALL_DATA_OR_MDVC_DTLS_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to disable the transfer details to the UI components.
     * @param callData : Contains the call data
     * @param callScreenType : represents the call screen type(single call/multi call).
     */
    private void disableTransferOption(CallData callData, String callScreenType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData " + callData);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callScreenType : " + callScreenType);
        mLogUtility.info(PhoneHmiLogIds.PH_CVH_DISABLE_TRANSFER_CALL_SCREEN_TYPE, callScreenType);
        if (callData != null) {
            mLogUtility.info(PhoneHmiLogIds.PH_CVH_DISABLE_TRANSFER_CALL_DATA,
                    callData.toString());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_CVH_DISABLE_TRANSFER_CALL_DATA,
                    callData.callDataValues(), Log.INFO);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callNum and callName :"
                    + callData.callDataValues());
        }
        if (callData != null && callData.getIsCarPlayCall()
                && callScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
            if (mTgBtnCallTransfer != null) {
                Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                        R.dimen.fragment_single_call_alpha_value);
                mTgBtnCallTransfer.setClickable(false);
                mTgBtnCallTransfer.setAlpha(disableAlpha);
                mTgBtnCallTransfer.setEnabled(false);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mTgBtnCallTransfer is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set visibility of favorite status icon.
     * @param imageViewFavoriteStatus : view of the favorite status.
     * @param callScreenType : represents the call screen type(single call/multi call).
     */
    public void initialFavoriteStatusView(ImageView imageViewFavoriteStatus, String
            callScreenType) {
        mCallScreenType = callScreenType;
        TraceLog.entryLog();
        if (imageViewFavoriteStatus != null && mRlFavoriteIconArea != null) {
            if (mCallDataList != null && mCallScreenType != null) {
                mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_SCREEN_ENTRY_TYPE, mCallScreenType);
                for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < mCallDataList.size(); i++) {
                    CallData callData = mCallDataList.get(i);
                    if (callData != null) {
                        String deviceId = callData.getDeviceId();
                        if (mPhoneBookPresenter.getContactsListCount(deviceId)
                                != PhoneHmiConstants.NO_CONTACTS_COUNT) {
                            String contactNumber = callData.getCallNumber();
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "ContactNumber :: " + contactNumber
                                            + " STATUS :: " + callData.getCallStatus()
                                            + " type :: " + mCallScreenType);
                            int contactId = callData.getContactId();
                            if (!callData.getIsConference() && contactNumber != null
                                    && !(contactNumber.isEmpty())
                                    && contactId > PhoneHmiConstants.START_POSITION) {
                                if ((PhoneHmiConstants
                                        .CALL_SCREEN_PHONE_SINGLE_CALL.equals(mCallScreenType)
                                        && checkActiveCallStatus(callData))
                                        || (PhoneHmiConstants
                                        .CALL_SCREEN_PHONE_MULTI_CALL.equals(mCallScreenType)
                                        && checkMultiCallStatus(callData))) {
                                    imageViewFavoriteStatus.setVisibility(View.VISIBLE);
                                    mRlFavoriteIconArea.setClickable(true);
                                    if (checkFavorite(deviceId, contactId, contactNumber)) {
                                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Favorite");
                                        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_FAVORITE,
                                                " Favorite");
                                        imageViewFavoriteStatus.setImageDrawable(PhoneUtilities
                                                .getDrawableResource(mContext,
                                                        PhoneDrawableConstants.Favorite.IC_FAVORITE_SELECTED));
                                    } else {
                                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Not Favorite");
                                        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_NOT_FAVORITE,
                                                " Not Favorite");
                                        imageViewFavoriteStatus.setImageDrawable(PhoneUtilities
                                                .getDrawableResource(mContext,
                                                        PhoneDrawableConstants.Favorite.IC_FAVORITE_OUTLINE));
                                    }
                                    break;
                                } else {
                                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                            "Other entry type");
                                    mLogUtility.warn(PhoneHmiLogIds.CVH_IFSV_OTHER_ENTRY_TYPE);
                                }
                            } else {
                                imageViewFavoriteStatus.setVisibility(View.GONE);
                                mRlFavoriteIconArea.setClickable(false);
                                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " contact id is No Contact id");
                                mLogUtility.warn(PhoneHmiLogIds.CVH_IFSV_NO_CONTACT_ID);
                            }
                        } else {
                            imageViewFavoriteStatus.setVisibility(View.GONE);
                            mRlFavoriteIconArea.setClickable(false);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " Phone book is not available yet");
                            mLogUtility.warn(PhoneHmiLogIds.CVH_IFSV_PHNBOOK_IS_NOT_AVLBL_YET);
                        }

                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " mCallData is null ");
                        mLogUtility.warn(PhoneHmiLogIds.CVH_IFSV_MCALL_DATA_NULL);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " mCallDataList is null ");
                mLogUtility.warn(PhoneHmiLogIds.CVH_IFSV_MCALL_DATA_LIST_NULL);
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " mImageViewFavoriteStatus is null ");
            mLogUtility.warn(PhoneHmiLogIds.CVH_IFSV_MIMG_VIEW_FVRT_STATUS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether the call is in terminate/active/dialing mode
     * @param callData : represents the callData
     * @return boolean : returns status.
     */
    private boolean checkMultiCallStatus(CallData callData) {
        TraceLog.entryLog();
        boolean status = false;
        if (callData != null) {
            int callStatus = callData.getCallStatus();
            if (callStatus == CallData.CALL_STATE_DIALING
                    || callStatus == CallData.CALL_STATE_ACTIVE) {
                status = true;
                mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_MULTI_CALL_STATUS, callStatus);
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Callstatus " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This function is used to update call status message in call screen.
     * @param callStatus : Status of the particular call.
     */
    public void callStateMsgDisplay(int callStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_CALL_STATUS, callStatus);
        if (callStatus == CallData.CALL_STATE_DIALING) {
            mTextViewConnectedCallDuration.setText(PhoneHmiConstants.EMPTY_SPACE);
        }
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (mTextViewConnectedPhoneStatus != null) {
                // CACDF-44430 - Fix for text overlapping
                if (callStatus == CallData.CALL_STATE_DIALING) {
                    if (mTextViewAudioTransfer != null
                            && mTextViewTransferStatus != null
                            && mRLayoutSingleAudioTransferred != null) {
                        mRLayoutSingleAudioTransferred.setVisibility(View.GONE);
                        mTextViewAudioTransfer.setVisibility(View.GONE);
                        mTextViewTransferStatus.setVisibility(View.GONE);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "textview is null");
                    }

                    mTextViewConnectedPhoneStatus.setVisibility(View.VISIBLE);
                    mTextViewConnectedPhoneStatus.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.CallScreen.CALLING_SCREEN));
                } else if (callStatus == CallData.CALL_STATE_TERMINATED) {
                    mTextViewConnectedPhoneStatus.setVisibility(View.GONE);
                } else if (callStatus == CallData.CALL_STATE_ACTIVE
                        || callStatus == CallData.CALL_STATE_HOLD) {
                    mTextViewConnectedPhoneStatus.setVisibility(View.GONE);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CallStatus" + callStatus);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_CALL_MSG_DISPLAY_PHONE_STATUS_NULL);

            }
        } else {
            if (mTextViewConnectedPhoneInfo != null && mTextViewConnectedPhoneStatus != null) {
                if (callStatus == CallData.CALL_STATE_ACTIVE || callStatus == CallData.CALL_STATE_HOLD
                        || callStatus == CallData.CALL_STATE_TERMINATED) {
                    RelativeLayout.LayoutParams textStatusLayoutParams = (RelativeLayout.LayoutParams)
                            mTextViewConnectedPhoneStatus.getLayoutParams();
                    textStatusLayoutParams.removeRule(RelativeLayout.ALIGN_PARENT_END);
                    textStatusLayoutParams.addRule(RelativeLayout.ALIGN_PARENT_START);
                    int widthStatus = RelativeLayout.LayoutParams.WRAP_CONTENT;
                    textStatusLayoutParams.width = widthStatus;
                    mTextViewConnectedPhoneStatus.setLayoutParams(textStatusLayoutParams);

                    RelativeLayout.LayoutParams textInfoLayoutParams = (RelativeLayout.LayoutParams)
                            mTextViewConnectedPhoneInfo.getLayoutParams();
                    textInfoLayoutParams.removeRule(RelativeLayout.START_OF);
                    textInfoLayoutParams.addRule(RelativeLayout.RIGHT_OF,
                            mTextViewConnectedPhoneStatus.getId());
                    int widthInfo = RelativeLayout.LayoutParams.WRAP_CONTENT;
                    textInfoLayoutParams.width = widthInfo;
                    mTextViewConnectedPhoneInfo.setLayoutParams(textInfoLayoutParams);
                } else {
                    RelativeLayout.LayoutParams textInfoLayoutParams = (RelativeLayout.LayoutParams)
                            mTextViewConnectedPhoneInfo.getLayoutParams();
                    textInfoLayoutParams.addRule(RelativeLayout.START_OF, mTextViewConnectedPhoneStatus.getId());
                    textInfoLayoutParams.removeRule(RelativeLayout.RIGHT_OF);
                    int widthInfo = RelativeLayout.LayoutParams.WRAP_CONTENT;
                    textInfoLayoutParams.width = widthInfo;
                    mTextViewConnectedPhoneInfo.setLayoutParams(textInfoLayoutParams);

                    RelativeLayout.LayoutParams textStatusLayoutParams = (RelativeLayout.LayoutParams)
                            mTextViewConnectedPhoneStatus.getLayoutParams();
                    textStatusLayoutParams.addRule(RelativeLayout.ALIGN_PARENT_END);
                    textStatusLayoutParams.removeRule(RelativeLayout.ALIGN_PARENT_START);
                    int widthStatus = RelativeLayout.LayoutParams.WRAP_CONTENT;
                    textStatusLayoutParams.width = widthStatus;
                    mTextViewConnectedPhoneStatus.setLayoutParams(textStatusLayoutParams);
                }
                String callStatusMessage = PhoneUtilities.callStateMsgDisplay(callStatus, mContext, mDeviceInfo);
                //mTextViewConnectedPhoneInfo.setText(mDeviceInfo);
                mTextViewConnectedPhoneStatus.setText(callStatusMessage);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @breif This method is to set emergency numbers when list is changed.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.CVH_NOTIFY_EMERGENCY_NMBR_CHNGD);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CVH notifyEmergencyNumberChanged() entry");
        if (emergencyNumbers != null) {
            mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_EMERGENCY_NMBR_NULL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CVH emergencyNumbers is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the call information in active call area.
     * @param callData : Contains the call data
     * @param callScreenType :  represents the call entry type(single/multi call).
     */
    public void updateActiveCallInformation(CallData callData, String callScreenType) {
        TraceLog.entryLog();
        mCallScreenType = callScreenType;
        mCallDetailsPresenter.setVisibleCallData(callData);
        if (callData != null) {
            //CACDF-13561 - Active call Audio status check.
            checkAudioTransferStatus();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callData.getIsConference() " + callData.getIsConference());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData : " + callData);
            String phoneContactName;
            if (!callData.getIsConference() && !callData.getIsCarPlayCall()) {
                phoneContactName = callData.getContactName();
                // CACDF-35445 - Checking of Emergency number list
                if (mEmergencyNumbers.size() > PhoneConstants.DEFAULT_INDEX_ZERO
                        && !(mEmergencyNumbers.get(PhoneConstants.EMERGENCY_NUMBER_INDEX).isEmpty())
                        && callData.getCallNumber()
                        .equals(mEmergencyNumbers.get(PhoneConstants.EMERGENCY_NUMBER_INDEX))) {
                    phoneContactName = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.EMERGENCY_NUMBER);
                } else if (mEmergencyNumbers.size() > PhoneConstants.DEFAULT_INDEX_ZERO
                        && !(mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX).isEmpty())
                        && callData.getCallNumber()
                        .equals(mEmergencyNumbers.get(PhoneConstants.TOWING_NUMBER_INDEX))) {
                    phoneContactName = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.TOWING_NUMBER);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mEmergencyNumbers.size"
                            + mEmergencyNumbers.size());
                }
            } else {
                phoneContactName = PhoneHmiConstants.CALL_INFO_EMPTY_SPACE;
            }

            if (callData.getIsCarPlayCall()
                    && callScreenType == PhoneHmiConstants.CALL_SCREEN_WIDGET) {
                phoneContactName = callData.getCallName();
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "phoneContactName : "
                    + phoneContactName);
            String contactName = PhoneUtilities.getContactNameFromRegion(
                    mMarketType, phoneContactName);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactName : " + contactName);
            if (contactName != null && !contactName.isEmpty()
                    && mRlSingleCallContactName != null && mTextViewContactName != null) {
                mRlSingleCallContactName.setVisibility(View.VISIBLE);
                mTextViewContactName.setVisibility(View.VISIBLE);
                if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    mTextViewContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                }
                if (PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                    mTextViewContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contact name");
                mTextViewContactName.setText(PhoneUtilities.unicodeWrap(contactName));
                if (mTgBtnCallTransfer != null && mTgBtnCallTransfer.isChecked()) {
                    updateTransferButtonTextSingleCall();
                } else {
                    visibilitySetTransferButtonTextSingleCall();
                }
                mTextViewContactName.setText(PhoneUtilities.unicodeWrap(contactName));

                if (mTextViewContactNumber != null) {
                    if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                        mTextViewContactNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize40);
                    }
                }
            } else {
                if (mTextViewContactName != null
                        && mRlSingleCallContactName != null) {
                    if (mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_KEYPAD)) {
                        mTextViewContactName.setVisibility(View.VISIBLE);
                        mRlSingleCallContactName.setVisibility(View.VISIBLE);
                    } else {
                        mTextViewContactName.setText(PhoneHmiConstants.CALL_INFO_EMPTY_SPACE);
                        mTextViewContactName.setVisibility(View.GONE);
                        mRlSingleCallContactName.setVisibility(View.GONE);
                    }
                }
                if (mTextViewContactNumber != null) {
                    if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                        mTextViewContactNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                        if (mContext != null) {
                            mTextViewContactNumber.setTextColor(mContext.getColor(hmi.common.resources
                                    .R.color.color_app_fg_text_color_1));
                        }
                    }
                    if (PhoneUtilities.isTenPointOnePortraitVariant(mContext)) {
                        mTextViewContactNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                    }
                }
            }
            if (callData.getIsConference()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callScreenType :"
                        + mCallScreenType);
                if (mTextViewContactNumber != null) {
                    mTextViewContactNumber.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants
                                    .ActiveCallScreen.CALL_CONFERENCE));
                    mCallDurationView.setVisibility(View.VISIBLE);
                } else if (mCallScreenType != null
                        && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                        && (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext))) {
                    if (mTextViewContactName != null && mRlSingleCallContactName != null) {
                        mTextViewContactName.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants
                                        .ActiveCallScreen.CALL_CONFERENCE));
                        mTextViewContactName.setVisibility(View.VISIBLE);
                        mRlSingleCallContactName.setVisibility(View.VISIBLE);
                    }
                } else if (mCallScreenType != null
                        && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_KEYPAD)
                        && mTextViewContactName != null && mRlSingleCallContactName != null) {
                    mTextViewContactName.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.CALL_CONFERENCE));
                    mTextViewContactName.setVisibility(View.VISIBLE);
                    mRlSingleCallContactName.setVisibility(View.VISIBLE);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KeypadCallScreenConference :");
                } else if (mScreenSize != CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize != CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    if (mTextViewContactName != null && mRlSingleCallContactName != null) {
                        mTextViewContactName.setText(PhoneUtilities.getResourceString(
                                mContext,
                                PhoneStringConstants
                                        .ActiveCallScreen.CALL_CONFERENCE));
                        if (mTgBtnCallTransfer != null && mTgBtnCallTransfer.isChecked()) {
                            mTextViewConnectedCallDuration.setVisibility(View.GONE);

                            if (mCallScreenType != null
                                    && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_KEYPAD)) {
                                mRlSingleCallContactName.setVisibility(View.VISIBLE);
                                mTextViewContactName.setVisibility(View.VISIBLE);
                            } else {
                                mRlSingleCallContactName.setVisibility(View.GONE);
                                mTextViewContactName.setVisibility(View.GONE);
                            }
                        } else {
                            mTextViewConnectedCallDuration.setVisibility(View.VISIBLE);
                            mRlSingleCallContactName.setVisibility(View.VISIBLE);
                            mTextViewContactName.setVisibility(View.VISIBLE);
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DisplayName" + mTextViewContactName);
                }
            } else {
                if (callData.getCallNumber() != null && !(callData.getCallNumber().isEmpty())) {
                    /*
                     * CACDF-87925 : Implementation of thread to avoid strictmode violation issue.
                     */
                    Thread formatNumberThread = new Thread(() -> {
                        mUpdateActiveCallContactNumber = PhoneUtilities
                                .getAsYouTypeNumberFormatForRegion(mCountryCode, callData.getCallNumber());
                    });
                    formatNumberThread.start();
                    try {
                        formatNumberThread.join();
                    } catch (InterruptedException exception) {
                        mLogUtility.error(PhoneHmiLogIds.CALLVIEW_HNDLR_UPDATE_ACTIVE_CALL_THREAD_INTERRUPT_EXCEPTION,
                                "UpdateActCallformatNumberThread Exception " + exception.getMessage());
                        TraceLog.exceptionLog("UpdateActCallformatNumberThread InterruptedException",
                                exception);
                        Thread.currentThread().interrupt();
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactNumber :" + mUpdateActiveCallContactNumber);
                    if (mTextViewContactNumber != null) {
                        mTextViewContactNumber.setText(PhoneUtilities.unicodeWrap(mUpdateActiveCallContactNumber));
                        if (contactName == null || contactName.isEmpty()) {
                            //It is added for pixel perfection.By default the view visibility is GONE.
                            mCallDurationView.setVisibility(View.VISIBLE);
                        } else {
                            mCallDurationView.setVisibility(View.GONE);
                        }
                    } else if (mTextViewContactName != null && (contactName == null || contactName.isEmpty())
                            && mRlSingleCallContactName != null) {
                        mTextViewContactName.setVisibility(View.VISIBLE);

                        if (mTgBtnCallTransfer != null && mTgBtnCallTransfer.isChecked()) {
                            if (mCallScreenType == PhoneHmiConstants.CALL_SCREEN_WIDGET
                                    && !PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                                mRlSingleCallContactName.setVisibility(View.VISIBLE);
                                mTextViewContactName.setVisibility(View.VISIBLE);
                            } else if (mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_KEYPAD)) {
                                mTextViewContactName.setVisibility(View.VISIBLE);
                                mRlSingleCallContactName.setVisibility(View.VISIBLE);
                            } else {
                                mRlSingleCallContactName.setVisibility(View.GONE);
                                mTextViewContactName.setVisibility(View.GONE);
                            }
                        } else {
                            mLogUtility.warn(PhoneHmiLogIds.CVH_TRANSFER_BTN_NULL);
                        }
                        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            mTextViewContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                        }
                        mRlSingleCallContactName.setVisibility(View.VISIBLE);
                        mTextViewContactName.setText(PhoneUtilities.unicodeWrap(mUpdateActiveCallContactNumber));
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mTextViewContactName"
                                + mTextViewContactName);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PRIVATE_NUMBER");
                    String privateNumber = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.PRIVATE_NUMBER);
                    if (mTextViewContactNumber != null) {
                        mTextViewContactNumber.setText(privateNumber);
                    } else if (mTextViewContactName != null && (contactName == null || contactName.isEmpty())
                            && mRlSingleCallContactName != null) {
                        mTextViewContactName.setVisibility(View.VISIBLE);
                        mRlSingleCallContactName.setVisibility(View.VISIBLE);
                        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            mTextViewContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                        }
                        mTextViewContactName.setText(privateNumber);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "callData is null");
                    }
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callData CallNumber is null");
                }
            }
            if (callData.getCallStatus() == CallData.CALL_STATE_DIALING && mTextViewConnectedCallDuration != null) {
                mTextViewConnectedCallDuration.setText(PhoneHmiConstants.CALL_INFO_EMPTY_SPACE);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_UACI_CALL_DATA_NULL);
        }
        if (mTextViewContactName != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mTextViewContactName.getText() : " + mTextViewContactName.getText());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_CVH_UPDATE_ACTIVE_CALL_INFO_TXT_CONTACT_NAME,
                    mTextViewContactName.getText().toString(), Log.INFO);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_UACI_MTXT_VIEW_CONTACT_NAME_NULL);
        }
        if (mTextViewContactNumber != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mTextViewContactNumber.getText() : "
                            + mTextViewContactNumber.getText());
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_CVH_UPDATE_ACTIVE_CALL_INFO_TXT_CONTACT_NUMBER,
                    mTextViewContactNumber.getText().toString(), Log.INFO);
        } else {
            //do nothing
        }
        updateCallEndedInfo(callData);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for updating call information.
     * @param callData : Call data information.
     */
    private void updateCallEndedInfo(CallData callData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds
                .CALL_VIEW_HANDLER_UPDATE_CALL_ENDED_INFO_ENTRY);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Update callended info entry");
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                    && mTextViewConnectedCallDuration != null) {
                //CACDF-142982 : Fix for reset duration when call is terminated from dialing state
                mLogUtility.info(PhoneHmiLogIds
                        .CALL_VIEW_HANDLER_UPDATE_CALL_ENDED_INFO_PREVIOUS_CALLSTATE, mPreviousCallState);
                if (mPreviousCallState == CallData.CALL_STATE_DIALING) {
                    mCallDuration = PhoneHmiConstants.DURATION_ZERO;
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Set zero to duration");
                }
                String formattedDuration = PhoneUtilities.formatCallDuration(mCallDuration);
                String callDuration;
                if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                    callDuration = String.format(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.CallScreen.CALL_ENDED_WIDGET_SCREEN), formattedDuration);
                } else {
                    callDuration = String.format(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.CallScreen.CALL_ENDED_SCREEN), formattedDuration);
                }
                mTextViewConnectedCallDuration.setText(callDuration);
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .CALL_VIEW_HANDLER_UPDATE_CALL_ENDED_INFO_NOT_CALL_TERMINATE_STATE);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "updateCallEndedInfo not call terminate state");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .CVH_UPDATE_CALL_ENDED_INFO_NOT_EIGHT_POINT_FOUR_OR_TEN_POINT_ONE);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "updateCallEndedInfo not eight point four or ten point one");
        }
        if (callData != null) {
            mPreviousCallState = callData.getCallStatus();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_UPDATE_CALL_ENDED_INFO_CALL_DATA_VALUE_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "call data null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Set the single call buttons states
     * @param callData : Contains the call data
     */
    public void buttonsStateUpdates(CallData callData) {
        TraceLog.entryLog();
        if (callData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call Status : "
                    + callData.getCallStatus());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone Number : "
                    + callData.getCallNumber());
            switch (callData.getCallStatus()) {
                case CallData.CALL_STATE_DIALING:
                    callStateDialing();
                    callKeyadStateDialing();
                    break;

                case CallData.CALL_STATE_ACTIVE:
                    callStateActive();
                    break;

                case CallData.CALL_STATE_TERMINATED:
                    callTerminateState(callData);
                    break;

                case CallData.CALL_STATE_HOLD:
                    callStateHold();
                    break;

                default:
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Default case : "
                            + callData.getCallStatus());
                    break;
            }
            if (mButtonCallHold != null) {
                mLogUtility.info(PhoneHmiLogIds
                                .PHONE_CALL_VIEW_HANDLER_BUTTON_STATE_UPDATE,
                        "CallViewHandler_buttonsStateUpdates" + mButtonCallHold.isSelected());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Hold button checked : "
                        + mButtonCallHold.isSelected());
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_BSU_HOLD_BUTTON_NULL);
            }
        } else {
            // do nothing
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from buttonsStateUpdates method for the hold state
     */
    public void callStateHold() {
        TraceLog.entryLog();
        enableAllButtons();
        if (mButtonCallHold != null) {
            mButtonCallHold.setEnabled(true);
            mButtonCallHold.setSelected(true);
            //CACDF-125684 - set Resume button as selected state.
            mButtonCallHold.setPressed(false);
            mButtonCallHold.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_RESUME));
            if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                    && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                mButtonCallHold.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null,
                        null);
            }
        }  else {
            mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_CALL_STATE_HOLD_BUTTON_NULL);
        }

        if (mTgBtnCallTransfer != null && !mTgBtnCallTransfer.isChecked()) {
            if (mLinearLytCallerInfo != null) {
                mLinearLytCallerInfo.setClickable(true);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_CSH_CALLER_INFO_NULL);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Transfer Button is true");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from buttonsStateUpdates method for call active state.
     */
    public void callStateActive() {
        TraceLog.entryLog();
        enableAllButtons();
        enableAllKeypadButtons();
        if (mButtonCallHold != null) {
            mButtonCallHold.setSelected(false);
            mButtonCallHold.setEnabled(true);
            //CACDF-125684 - set Resume button as active state.
            mButtonCallHold.setPressed(false);
            mButtonCallHold.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_HOLD));
            if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                    && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                mButtonCallHold.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                        PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.WIDGET_IC_CALL_HOLD_32), null,
                        null);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_CALL_STATE_ACTIVE_SCREENTYPE_NOT_WIDGET);
            }

        }  else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_CSA_HOLD_BUTTON_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from buttonsStateUpdates method for the dialing state.
     */
    public void callStateDialing() {
        TraceLog.entryLog();

        Float enableBtnAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_full_value);
        Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_end_alpha_value);
        //favorite icon enable during call dialing
        if (mRlFavoriteIconArea != null) {
            mRlFavoriteIconArea.setClickable(true);
            mRlFavoriteIconArea.setEnabled(true);
            mRlFavoriteIconArea.setAlpha(enableBtnAlpha);
        }
        disableAllButtons();
        if (mRelativeLayoutButtonEndCall != null && mTgBtnCallTransfer != null) {
            if (!mTgBtnCallTransfer.isChecked()) {
                mRelativeLayoutButtonEndCall.setClickable(true);
                mRelativeLayoutButtonEndCall.setAlpha(enableBtnAlpha);
                mRelativeLayoutButtonEndCall.setEnabled(true);
            } else if (mTgBtnCallTransfer.isChecked()) {
                mRelativeLayoutButtonEndCall.setClickable(false);
                mRelativeLayoutButtonEndCall.setAlpha(disableEndAlpha);
                mRelativeLayoutButtonEndCall.setEnabled(false);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mTgBtnCallTransfer error");
            }
        }
        if (mTgBtnCallHoldLayout != null) {
            mTgBtnCallHoldLayout.setEnabled(false);
        }
        if (mButtonCallHold != null) {
            mButtonCallHold.setSelected(false);
            mButtonCallHold.setEnabled(false);
            mButtonCallHold.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_HOLD));
            if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                    && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                mButtonCallHold.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                        PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.WIDGET_IC_CALL_HOLD_DISABLED_32), null,
                        null);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_CALL_STATE_DAILING_SCREENTYPE_NOT_WIDGET);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_CALL_STATE_DIALING_HOLD_BUTTON_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from buttonsStateUpdates method for the dialing state.
     */
    public void callKeyadStateDialing() {
        TraceLog.entryLog();
        Float enableBtnAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_full_value);
        Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_end_alpha_value);
        disableAllButtons();
        if (mRelativeLayoutButtonEndCall != null && mTgBtnCallTransfer != null) {
            if (!mTgBtnCallTransfer.isChecked()) {
                mRelativeLayoutButtonEndCall.setClickable(true);
                mRelativeLayoutButtonEndCall.setAlpha(enableBtnAlpha);
                mRelativeLayoutButtonEndCall.setEnabled(true);
            } else if (mTgBtnCallTransfer.isChecked()) {
                mRelativeLayoutButtonEndCall.setClickable(false);
                mRelativeLayoutButtonEndCall.setAlpha(disableEndAlpha);
                mRelativeLayoutButtonEndCall.setEnabled(false);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "error in mTgBtnCallTransfer");
            }
        }
        if (mButtonCallHold != null) {
            mButtonCallHold.setSelected(false);
            mButtonCallHold.setEnabled(false);
            mButtonCallHold.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_HOLD));
            if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                    && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                mButtonCallHold.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                        PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.WIDGET_IC_CALL_HOLD_DISABLED_32), null,
                        null);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mButtonCallHold");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_CKSD_HOLD_BUTTON_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to disable the all buttons.
     */
    public void disableAllButtons() {
        TraceLog.entryLog();
        Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_value);

        // CACDF-43275 - "Transfer" option should not gray, when Outgoing call is initiated.
        Float enableBtnAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_full_value);
        Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_end_alpha_value);
        mRelativeLayoutButtonEndCall.setClickable(false);
        mRelativeLayoutButtonEndCall.setAlpha(disableEndAlpha);
        mRelativeLayoutButtonEndCall.setEnabled(false);

        if (mTgBtnCallTransfer != null) {
            if (mCallData != null && mCallData.getIsCarPlayCall()
                    && mCallScreenType != null
                    && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                // CACDF-86341 - "Transfer" option should be greyedout in CP call.
                mTgBtnCallTransfer.setClickable(false);
                mTgBtnCallTransfer.setAlpha(disableAlpha);
                mTgBtnCallTransfer.setEnabled(false);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "disableAllButtons transfer btn null or carplay call");
                mLogUtility.info(PhoneHmiLogIds.CVH_DISABLE_ALL_BTN_TRANSFER_BTN_NULL_OR_CARPLAYCALL);
            } else {
                // CACDF-43275 - "Transfer" option should be clickable.
                mTgBtnCallTransfer.setClickable(true);
                mTgBtnCallTransfer.setAlpha(enableBtnAlpha);
            }
        }
        if (mTgBtnCallMuteLayout != null) {
            mTgBtnCallMuteLayout.setEnabled(false);
        }
        if (mTgBtnCallMute != null) {
            mTgBtnCallMute.setClickable(false);
            mTgBtnCallMute.setEnabled(false);
            //CACDF-79388 : Fix for mute Button not greyed out
            mTgBtnCallMute.setAlpha(disableAlpha);
        }
        redialButtonDisplay();
        if (mLinearLytCallerInfo != null) {
            mLinearLytCallerInfo.setClickable(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used display redial button if call is terminated
     */
    private void redialButtonDisplay() {
        TraceLog.entryLog();
        if (mCallData != null && mCallData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                && !(mCallData.getIsConference()) && (mCallData.getCallNumber() != null)
                && !(mCallData.getCallNumber().isEmpty())) {
            mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_REDIAL_BUTTON_DISPLAY,
                    "CallviewHandler redial button display");
            if (mTgBtnCallHoldLayout != null) {
                mTgBtnCallHoldLayout.setEnabled(true);
            }
            if (mButtonCallHold != null) {
                mButtonCallHold.setClickable(true);
                mButtonCallHold.setEnabled(true);
                mButtonCallHold.setSelected(false);
                mButtonCallHold.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_REDIAL));
                if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                        && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    mButtonCallHold.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null,
                            null);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_RBD_STATE_TRMNTD_HOLD_BTTN_NULL);
            }
            //CACDF-65597 setting the default state  to transfer to phone
            if (mTgBtnCallTransfer != null) {
                mTgBtnCallTransfer.setChecked(false);
                if (mCallScreenType != PhoneHmiConstants.CALL_SCREEN_WIDGET) {
                    mTgBtnCallTransfer.setTextOff(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.TRANSFER_TO_PHONE));
                }
            }
        } else {
            if (mTgBtnCallHoldLayout != null) {
                mTgBtnCallHoldLayout.setEnabled(false);
            }
            if (mButtonCallHold != null) {
                mButtonCallHold.setClickable(false);
                mButtonCallHold.setEnabled(false);
                mButtonCallHold.setSelected(false);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_RBD_CALL_DATA_NULL_HOLD_BTTN_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to disable buttons and make redial option when call terminated.
     */
    private void callTerminateState(CallData callData) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_CALL_TERMINATE_STATE,
                "CallviewHandler Call terminate state");
        visibilitySetTransferButtonTextSingleCall();
        if (mButtonCallHold != null && callData != null
                && !(callData.getIsConference())  && (callData.getCallNumber() != null)
                && !(callData.getCallNumber().isEmpty())) {
            if (mTgBtnCallHoldLayout != null) {
                mTgBtnCallHoldLayout.setEnabled(true);
            }
            mButtonCallHold.setEnabled(true);
            mButtonCallHold.setSelected(false);
            mButtonCallHold.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_REDIAL));
            if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                    && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                mButtonCallHold.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null,
                        null);
            }
            mButtonCallHold.setClickable(true);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_CTS_HOLD_BUTTON_NULL);
        }

        Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_value);
        Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_end_alpha_value);
        mRelativeLayoutButtonEndCall.setClickable(false);
        mRelativeLayoutButtonEndCall.setAlpha(disableEndAlpha);
        mRelativeLayoutButtonEndCall.setEnabled(false);
        if (mTgBtnCallTransfer != null) {
            mTgBtnCallTransfer.setClickable(false);
            mTgBtnCallTransfer.setAlpha(disableAlpha);
        }
        if (mTgBtnCallMuteLayout != null) {
            mTgBtnCallMuteLayout.setEnabled(false);
        }
        if (mTgBtnCallMute != null) {
            mTgBtnCallMute.setClickable(false);
            mTgBtnCallMute.setEnabled(false);
            mTgBtnCallMute.setAlpha(disableAlpha);
        }
        if (mLinearLytCallerInfo != null) {
            mLinearLytCallerInfo.setClickable(false);
        }
        if (mTextViewConnectedPhoneStatus != null) {
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mTextViewConnectedPhoneStatus.setVisibility(View.GONE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to enable the all buttons.
     */
    public void enableAllButtons() {
        TraceLog.entryLog();
        Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_full_value);
        if (mTgBtnCallTransfer != null) {
            if (!mTgBtnCallTransfer.isChecked()) {
                mRelativeLayoutButtonEndCall.setClickable(true);
                mRelativeLayoutButtonEndCall.setAlpha(enableAlpha);
                mRelativeLayoutButtonEndCall.setEnabled(true);
                if (mTgBtnCallMuteLayout != null) {
                    mTgBtnCallMuteLayout.setEnabled(true);
                }
                if (mTgBtnCallMute != null) {
                    mTgBtnCallMute.setClickable(true);
                    mTgBtnCallMute.setEnabled(true);
                    mTgBtnCallMute.setAlpha(enableAlpha);
                }
                if (mRlFavoriteIconArea != null) {
                    mRlFavoriteIconArea.setClickable(true);
                    mRlFavoriteIconArea.setEnabled(true);
                    mRlFavoriteIconArea.setAlpha(enableAlpha);
                }
                if (mTgBtnCallHoldLayout != null) {
                    mTgBtnCallHoldLayout.setEnabled(true);
                }
                if (mButtonCallHold != null) {
                    mButtonCallHold.setClickable(true);
                    if (!mButtonCallHold.isSelected()) {
                        mButtonCallHold.setEnabled(true);
                        mButtonCallHold.setSelected(false);
                    }
                }  else {
                    mLogUtility.warn(PhoneHmiLogIds.CVH_EAB_HOLD_BUTTON_NULL);
                }
            } else {
                disableButtonsInTransfer();
            }

            if (mCallData != null && mCallData.getIsCarPlayCall()
                    && mCallScreenType != null
                    && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {

                Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                        R.dimen.fragment_single_call_alpha_value);
                mTgBtnCallTransfer.setClickable(false);
                mTgBtnCallTransfer.setAlpha(disableAlpha);
                mTgBtnCallTransfer.setEnabled(false);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "enableAllButtons transfer btn null or carplay call");
                mLogUtility.info(PhoneHmiLogIds.CVH_ENABLE_ALLBTN_TRANSFER_BTN_NULL_OR_CARPLAYCALL);
            } else {
                mTgBtnCallTransfer.setClickable(true);
                mTgBtnCallTransfer.setAlpha(enableAlpha);
            }
            if (mLinearLytCallerInfo != null) {
                mLinearLytCallerInfo.setClickable(false);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to enable the all buttons.
     */
    public void enableAllKeypadButtons() {
        TraceLog.entryLog();
        Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_full_value);
        if (mTgBtnCallTransfer != null) {
            if (!mTgBtnCallTransfer.isChecked()) {
                if (mRelativeLayoutButtonEndCall != null) {
                    mRelativeLayoutButtonEndCall.setClickable(true);
                    mRelativeLayoutButtonEndCall.setAlpha(enableAlpha);
                    mRelativeLayoutButtonEndCall.setEnabled(true);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_ENABLE_ALL_KEYPADBUTTON_ENDCALLBUTTON_NULL);
                }

                if (mButtonCallHold != null) {
                    mButtonCallHold.setClickable(true);
                    if (!mButtonCallHold.isSelected()) {
                        mButtonCallHold.setEnabled(true);
                        mButtonCallHold.setSelected(false);
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mButtonCallHold Enable");
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CVH_EAKB_HOLD_BUTTON_NULL);
                }

                if (mLinearLytCallerInfo != null) {
                    mLinearLytCallerInfo.setClickable(false);
                }
            } else {
                disableButtonsInTransfer();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to disable the buttons when audio is transferred to handset.
     */
    public void disableButtonsInTransfer() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallData " + mCallData);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallScreenType : " + mCallScreenType);
        boolean isTransferRequired = true;
        if (mCallData != null && mCallData.getIsCarPlayCall()
                && mCallScreenType == PhoneHmiConstants.CALL_SCREEN_WIDGET) {
            isTransferRequired = false;
            if (mTgBtnCallTransfer != null) {
                mTgBtnCallTransfer.setChecked(false);

            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mTgBtnCallTransfer is null");
            }
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isTransferRequired : "
                + isTransferRequired);
        if (isTransferRequired) {
            Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_single_call_end_alpha_value);
            Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_single_call_alpha_value);
            mRelativeLayoutButtonEndCall.setClickable(false);
            mRelativeLayoutButtonEndCall.setAlpha(disableEndAlpha);
            mRelativeLayoutButtonEndCall.setEnabled(false);
            if (mRlFavoriteIconArea != null) {
                mRlFavoriteIconArea.setClickable(false);
                mRlFavoriteIconArea.setAlpha(disableAlpha);
                mRlFavoriteIconArea.setEnabled(false);
            }
            if (mTgBtnCallMuteLayout != null) {
                mTgBtnCallMuteLayout.setEnabled(false);
            }
            if (mTgBtnCallMute != null) {
                mTgBtnCallMute.setClickable(false);
                mTgBtnCallMute.setEnabled(false);
                mTgBtnCallMute.setAlpha(disableAlpha);
            }
            if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                    && PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext) && mButtonCallHold != null) {

                if (mButtonCallHold.getText() == PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_RESUME)) {
                    mButtonCallHold.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                            null, null, null);
                } else {
                    mButtonCallHold.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                            PhoneUtilities.getDrawableResource(mContext,
                                    PhoneDrawableConstants.Selector.WIDGET_IC_CALL_HOLD_DISABLED_32), null,
                            null);
                }
                if (mTgBtnCallHoldLayout != null) {
                    mTgBtnCallHoldLayout.setEnabled(false);
                }
                mButtonCallHold.setClickable(false);
                mButtonCallHold.setEnabled(false);
                mButtonCallHold.setSelected(false);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_CALL_STATE_ACTIVE_SCREENTYPE_NOT_WIDGET);
            }
            //Displaying redial button when call is terminated
            redialButtonDisplay();
            if (mLinearLytCallerInfo != null) {
                mLinearLytCallerInfo.setClickable(false);
            }
            if (mButtonCallHold != null && mButtonCallHold.isSelected()
                    && mCallData != null && mCallData.getCallStatus() != CallData.CALL_STATE_TERMINATED) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mButtonCallHold selected");
                mLogUtility.info(PhoneHmiLogIds.CVH_DBIT_BUTTONHOLD_SELECTED);
                mButtonCallHold.setSelected(true);
                mButtonCallHold.setEnabled(true);
                mButtonCallHold.setClickable(false);
                mButtonCallHold.setAlpha(disableAlpha);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mButtonCallHold unselected"
                        + " OR Call state terminated ");
                mLogUtility.warn(PhoneHmiLogIds.CVH_DBIT_BUTTONHOLD_UNSELECTED);
            }

        }

        TraceLog.exitLog();
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive : " + mIsActive);
        return mIsActive;
    }

    /**
     * @brief sets screen active status
     * @param isActive : screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive : " + isActive);
        this.mIsActive = isActive;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the call details to the UI components.
     * @param callData : Contains the call detail list
     */
    public void setCallData(List<CallData> callData) {
        TraceLog.entryLog();
        if (callData == null) {
            mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_SET_CALL_DATA_NULL);
        } else {
            this.mCallDataList = new ArrayList<>(callData);

            // CACDF-35445 - After Cold boot, Call data is  getting as null.
            // So need to set on start itself.
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < mCallDataList.size(); i++) {
                mCallData = mCallDataList.get(i);
                if (mCallData != null) {
                    mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_UPDATE_SCREEN_CALLDATA,
                            mCallData.toString());
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.CALL_VIEW_HANDLER_UPDATE_SCREEN_CALLDATA,
                            mCallData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallNumber() and callData.getCallId() " + mCallData.callDataValues());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, DATA
                            + mCallData);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            GETCALLSTATUS + mCallData.getCallStatus());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            GETCALLNUMBER + mCallData.getCallNumber());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallId() " + mCallData.getCallId());
                    if (checkActiveCallStatus(mCallData)) {
                        break;
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CVH_SCD_MCALL_DATA_NULL);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to disable buttons during incoming call for Single call
     * @param callDataList : Contains the call data list
     */
    public void setSingleCallScreenOverlay(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (mCallScreenType != null
                && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
            mCallDataList = new ArrayList<>(callDataList);
            if (mIncomingCallOverLay != null) {
                mIncomingCallOverLay.setVisibility(View.GONE);
            }
            Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_single_call_alpha_value);
            if (!mCallDataList.isEmpty() && mIncomingCallOverLay != null) {
                mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_SINGLE_OVERLAY_CALL_LIST_SIZE,
                        mCallDataList.size());
                for (int i = PhoneHmiConstants.FOR_LOOP_INITIAL_VALUE; i < mCallDataList.size(); i++) {
                    CallData callData = mCallDataList.get(i);
                    if (callData != null) {
                        if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                            String incomingCallDeviceId = callData.getDeviceId();
                            if (!isIncomingInSameDevice(mCallDataList, incomingCallDeviceId)) {
                                mIncomingCallOverLay.setVisibility(View.VISIBLE);
                                mIncomingCallOverLay.setClickable(true);
                                mIncomingCallOverLay.setAlpha(disableAlpha);
                                mIncomingCallOverLay.setFocusable(true);
                            } else {
                                mLogUtility.warn(PhoneHmiLogIds
                                        .CALL_VIEW_HANDLER_SINGLE_OVERLAY_IS_NOT_INCOMING_CALL_IN_SAME_DEVICE);
                            }
                        } else {
                            //do nothing
                        }
                    }
                }
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to find incoming call is in same device with multicall
     * @param callDataList : Contains the call data list
     * @param incomingCallDeviceId : Contains the incoming call deviceId
     * @return boolean : return true if incoming call is in device having three way call otherwise false
     */
    private boolean isIncomingInSameDevice(List<CallData> callDataList, String incomingCallDeviceId) {
        TraceLog.entryLog();
        boolean isActive = PhoneConstants.FALSE;
        int callCount = PhoneHmiConstants.CALL_COUNT_EMPTY;
        if (callDataList != null) {
            for (CallData callData : callDataList) {
                if (callData != null && callData.getDeviceId() != null
                        && callData.getDeviceId().equals(incomingCallDeviceId)) {
                    int callStatus = callData.getCallStatus();
                    if (callStatus == CallData.CALL_STATE_ACTIVE
                            || callStatus == CallData.CALL_STATE_DIALING
                            || callStatus == CallData.CALL_STATE_HOLD) {
                        callCount++;
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount : " + callCount);
                    }
                }
            }
        }
        if (callCount == PhoneHmiConstants.CALL_COUNT_MULTI) {
            isActive = PhoneConstants.TRUE;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callCount : " + callCount);
        mLogUtility.info(PhoneHmiLogIds.PH_CVH_INCOMING_CALL_COUNT, callCount,
                "callCount : " + callCount);
        mLogUtility.info(PhoneHmiLogIds.PH_CVH_INCOMING_IN_SAME_DEVICE_ACTIVE_STATUS, isActive,
                "isActive : " + isActive);
        TraceLog.exitLog();
        return isActive;
    }

    /**
     * @brief Method used to disable buttons during incoming call for Multi call
     * @param callDataList : Contains the call data list
     */
    public void setMultiCallScreenOverlay(List<CallData> callDataList) {
        TraceLog.entryLog();
        mCallDataList = new ArrayList<>(callDataList);
        if (mCallScreenType != null
                && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
            if (mMultiCallOverLay != null) {
                mMultiCallOverLay.setVisibility(View.GONE);
            }
            Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_single_call_alpha_value);
            if (!mCallDataList.isEmpty() && mMultiCallOverLay != null) {
                mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_MULTI_CALL_OVERLAY_CALL_LIST_SIZE,
                        mCallDataList.size());
                for (int i = PhoneHmiConstants.FOR_LOOP_INITIAL_VALUE; i < mCallDataList.size(); i++) {
                    CallData callData = mCallDataList.get(i);
                    if (callData != null) {
                        if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                            String incomingCallDeviceId = callData.getDeviceId();
                            if (!isIncomingInSameDevice(mCallDataList, incomingCallDeviceId)) {
                                mMultiCallOverLay.setVisibility(View.VISIBLE);
                                mMultiCallOverLay.setClickable(true);
                                mMultiCallOverLay.setAlpha(disableAlpha);
                                mMultiCallOverLay.setFocusable(true);
                            }
                        } else {
                            //do nothing
                            // }
                        }
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to set view details for a multi call screen.
     * @param callScreenType : type of call screen.
     */
    public void setMultiCallViews(String callScreenType) {
        TraceLog.entryLog();
        mCallScreenType = callScreenType;
        mTxtActiveCallDuration.setText("");
        Drawable drawable;
        if (mTgBtnCallMute != null) {
            mTgBtnCallMute.setTextOff(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_MUTE));
            mTgBtnCallMute.setTextOn(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_FEATURE_UNMUTE));
            if ((mCallScreenType != null
                    && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET))
                    && (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                drawable = PhoneUtilities.getDrawableResource(mContext, PhoneDrawableConstants
                        .Selector.WIDGET_SELECTOR_MUTE_8_4);
                mTgBtnCallMute.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null,
                        null);
            } else {
                drawable = PhoneUtilities.getDrawableResource(mContext, PhoneDrawableConstants
                        .Selector.SELECTOR_BTN_MUTE);
                mTgBtnCallMute.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null,
                        null);
            }
        }
        if (callScreenType != null && callScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
            // In widget only text "Transfer" is need as toggle button text
            if (mTgBtnCallTransfer != null) {
                mTgBtnCallTransfer.setTextOn(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ActiveCallScreen.TRANSFER));
                mTgBtnCallTransfer.setTextOff(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ActiveCallScreen.TRANSFER));
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_SMCV_WDGT_TRANSFER_NULL);
            }
        } else {
            // In widget text "Transfer to phone/speaker" is need as toggle button text
            if (mTgBtnCallTransfer != null) {
                mTgBtnCallTransfer.setTextOn(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ActiveCallScreen.TRANSFER_TO_SPEAKER));
                mTgBtnCallTransfer.setTextOff(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ActiveCallScreen.TRANSFER_TO_PHONE));
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_SMCV_PHN_TRANSFER_NULL);
            }
        }
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (mCallScreenType != null && mTgBtnCallResume != null && mTgBtnCallJoin != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mCallScreenType " + mCallScreenType);
                switch (mCallScreenType) {
                    case PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL:
                        drawable = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.SELECTOR_IC_SWAP_BTN_CALL_SCREEN);
                        mTgBtnCallResume.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                                drawable, null, null);

                        drawable = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.MULTICALL_SELECTOR_JOIN_CALL_8_4);
                        mTgBtnCallJoin.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                                drawable, null, null);
                        break;

                    case PhoneHmiConstants.CALL_SCREEN_WIDGET:
                        drawable = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.WIDGET_SELECTOR_SWAP_BTN);
                        mTgBtnCallResume.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                                drawable, null, null);
                        drawable = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.WIDGET_SELECTOR_JOIN_CALL_8_4);

                        mTgBtnCallJoin.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                                drawable, null, null);
                        break;
                    case PhoneHmiConstants.CALL_SCREEN_KEYPAD:
                        mTgBtnCallResume.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                                null, null, null);
                        mTgBtnCallJoin.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                                null, null, null);
                        break;
                    default:
                        break;
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "default ");
            if (mCallScreenType != null && mTgBtnCallResume != null && mTgBtnCallJoin != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "mCallScreenType " + mCallScreenType);
                switch (mCallScreenType) {
                    case PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL:
                        drawable = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.SELECTOR_IC_SWAP_BTN_CALL_SCREEN);
                        mTgBtnCallResume.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                                drawable, null, null);
                        break;

                    case PhoneHmiConstants.CALL_SCREEN_WIDGET:
                        drawable = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.WIDGET_SELECTOR_SWAP_BTN);
                        mTgBtnCallResume.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                                drawable, null, null);
                        break;
                    case PhoneHmiConstants.CALL_SCREEN_KEYPAD:
                        drawable = PhoneUtilities.getDrawableResource(mContext,
                                PhoneDrawableConstants.Selector.SELECTOR_IC_SWAP_BTN_CALL_SCREEN);
                        mTgBtnCallResume.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                                drawable, null, null);
                        break;
                    default:
                        break;
                }
            }
            drawable = PhoneUtilities.getDrawableResource(mContext, PhoneDrawableConstants
                    .Selector.SELECTOR_BTN_JOIN_CALL);
            if (mTgBtnCallJoin != null) {
                mTgBtnCallJoin.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null,
                        null);
            }
        }
        if (mTgBtnCallTransfer != null) {
            if ((mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET))
                    && (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                drawable = PhoneUtilities.getDrawableResource(mContext, PhoneDrawableConstants
                        .Selector.WIDGET_SELECTOR_TRANSFER_TO_PHONE_8_4);
                mTgBtnCallTransfer.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null,
                        null);
            } else {
                drawable = PhoneUtilities.getDrawableResource(mContext, PhoneDrawableConstants
                        .Selector.SELECTOR_BTN_TRANSFER_TO_PHONE);
                mTgBtnCallTransfer.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null,
                        null);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_SMCV_PHONE_TRANSFER_NULL);
        }
        if (mTgBtnCallResume != null) {
            mTgBtnCallResume.setTextOn(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.MultiCallScreen.CALL_FEATURE_SWAP));
            mTgBtnCallResume.setTextOff(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.MultiCallScreen.CALL_FEATURE_SWAP));
        }
        if (mTgBtnCallJoin != null) {
            mTgBtnCallJoin.setTextOn(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.MultiCallScreen.CALL_FEATURE_JOIN));
            mTgBtnCallJoin.setTextOff(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.MultiCallScreen.CALL_FEATURE_JOIN));
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mTgBtnCallJoin.setChecked() " + mTgBtnCallJoin.isChecked());
        }
        initMultiCallDefaultSelection();
        initialFavoriteStatusView(mImageViewActiveCallFavorite, callScreenType);
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to set the initial selection status to toggle buttons.
     */
    private void initMultiCallDefaultSelection() {
        TraceLog.entryLog();
        // Default state of selector is not being set since the selector text setting is done
        // in java file.
        if (mTgBtnCallTransfer != null) {
            mTgBtnCallTransfer.setChecked(false);
        }
        if (mTgBtnCallMute != null) {
            mTgBtnCallMute.setChecked(false);
        }
        if (mTgBtnCallJoin != null) {
            mTgBtnCallJoin.setChecked(false);
        }
        if (mTgBtnCallResume != null) {
            mTgBtnCallResume.setChecked(false);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to update the hold area with active call details.
     */
    public void updateHoldAreaWithActiveCallInfo(String callScreenType) {
        TraceLog.entryLog();
        mCallScreenType = callScreenType;
        CallData callData;
        if (mCallDataList != null) {
            for (int i = 0; i < mCallDataList.size(); i++) {
                callData = mCallDataList.get(i);
                if (callData != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            GETCALLSTATUS + callData.getCallStatus());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            GETCALLNUMBER + callData.getCallNumber());
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "ActiveCallInfo callData is null");
                }

                if (callData != null && mActiveCallData != null
                        && mActiveCallData.getCallId() != callData.getCallId()
                        && !callData.getIsConference()
                        && callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                    updateHoldCallScreen(callData);
                } else if (callData != null
                        && callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                    updateConnectingCallScreen(callData, mCallScreenType);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled status");
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the hold call details.
     * @param callData : Contains the call data
     */
    public void updateHoldCallScreen(CallData callData) {
        TraceLog.entryLog();
        String deviceInfo;
        if (callData != null) {
            mHoldCallData = callData;
            if (mCallScreenType != null && PhoneHmiConstants.CALL_SCREEN_WIDGET.equals(mCallScreenType)) {
                deviceInfo = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .MultiCallScreen.ON_HOLD);
            } else {
                deviceInfo = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .MultiCallScreen.CALL_ON_HOLD);
            }

            if (mTxtHoldCallPhoneInfo != null) {
                mTxtHoldCallPhoneInfo.setText(deviceInfo);
            }
            updateHoldCallInformation(callData);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the call information in hold call area.
     * @param callData : Contains the call data
     */
    public void updateHoldCallInformation(CallData callData) {
        TraceLog.entryLog();

        if (callData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "callData.getIsConference() " + callData.getIsConference());
            String phoneContactName;
            if (!callData.getIsConference()) {
                phoneContactName = callData.getContactName();
            } else {
                phoneContactName = PhoneHmiConstants.CALL_INFO_EMPTY_SPACE;
            }
            String contactName = PhoneUtilities.getContactNameFromRegion(
                    mMarketType, phoneContactName);

            if (contactName != null && !contactName.isEmpty()
                    && mTxtHoldCallContactName != null) {
                String contactNumber = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                        callData.getCallNumber());
                if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                    //If callscreen type is widget then set text size 75 otherwise 60
                    if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                        mTxtHoldCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize75);
                    } else {
                        mTxtHoldCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                    }
                }
                mTxtHoldCallContactName.setText(PhoneUtilities.unicodeWrap(contactName));
                if ((mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)
                        && mRlHoldContactName != null && mTxtHoldCallPhoneInfo != null) {

                    mTxtHoldCallPhoneInfo.setVisibility(View.VISIBLE);

                    if (mCallScreenType != null && PhoneHmiConstants.CALL_SCREEN_WIDGET.equals(mCallScreenType)) {
                        mTxtHoldCallPhoneInfo.setText(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                                .MultiCallScreen.ON_HOLD));
                    } else {
                        mTxtHoldCallPhoneInfo.setText(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                                .MultiCallScreen.CALL_ON_HOLD));
                    }
                    mTxtHoldCallContactNumber.setVisibility(View.VISIBLE);
                    mTxtHoldCallContactNumber.setText(PhoneUtilities.unicodeWrap(contactNumber));


                } else {
                    mTxtHoldCallContactNumber.setVisibility(View.VISIBLE);
                }
            } else {
                if (mTxtHoldCallContactNumber != null) {
                    mTxtHoldCallContactNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                    if (mTxtHoldCallContactName != null) {
                        // On Contact name is empty Number will display in the Name placeholder
                        if (callData.getCallNumber() != null && !(callData.getCallNumber().isEmpty())) {
                            String contactNumber = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                                    callData.getCallNumber());
                            mTxtHoldCallContactNumber.setVisibility(View.GONE);
                            mTxtHoldCallContactName.setText(PhoneUtilities.unicodeWrap(contactNumber));
                        } else {
                            String privateNumber = PhoneUtilities.getResourceString(mContext,
                                    PhoneStringConstants.ActiveCallScreen.PRIVATE_NUMBER);
                            mTxtHoldCallContactNumber.setVisibility(View.GONE);
                            if (callData.getIsConference()) {
                                mTxtHoldCallContactName.setText(PhoneUtilities.getResourceString(mContext,
                                        PhoneStringConstants.ActiveCallScreen.CALL_CONFERENCE));
                            } else {
                                mTxtHoldCallContactName.setText(privateNumber);
                            }
                        }
                    }
                }
            }

            if (callData.getIsConference() && mTxtHoldCallContactNumber != null) {
                mTxtHoldCallContactNumber.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ActiveCallScreen.CALL_CONFERENCE));
            } else {
                if (mTxtHoldCallContactNumber != null) {
                    if ((mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)
                            && mRlHoldContactName != null) {
                        mRlHoldContactName.setVisibility(View.VISIBLE);
                        mTxtHoldCallContactNumber.setVisibility(View.GONE);
                    }
                    if (callData.getCallNumber() != null && !(callData.getCallNumber().isEmpty())) {
                        String contactNumber = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                                callData.getCallNumber());
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactNumber: "
                                + contactNumber);
                        mTxtHoldCallContactNumber.setText(PhoneUtilities.unicodeWrap(contactNumber));
                    } else {
                        String privateNumber = PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.ActiveCallScreen.PRIVATE_NUMBER);
                        mTxtHoldCallContactNumber.setText(privateNumber);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData callNumber is null");
                    }
                }
                if (mTxtHoldCallPhoneInfo == null && mTxtHoldCallContactNumber != null
                        && mTxtHoldCallContactName != null) {

                    if (contactName == null || contactName.isEmpty()) {
                        mTxtHoldCallContactName.setText(mTxtHoldCallContactNumber.getText());

                    }
                    String deviceInfo;
                    if (mCallScreenType != null && PhoneHmiConstants.CALL_SCREEN_WIDGET.equals(mCallScreenType)) {
                        deviceInfo = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                                .MultiCallScreen.ON_HOLD);
                    } else {
                        deviceInfo = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                                .MultiCallScreen.CALL_ON_HOLD);
                    }
                    mTxtHoldCallContactNumber.setText(deviceInfo);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check and update the audio transfer status of active call.
     */
    public void checkMultiCallAudioTransferStatus() {
        TraceLog.entryLog();
        int audioState;
        if (mCallDetailsPresenter != null) {
            if (mActiveCallData != null) {
                audioState = mCallDetailsPresenter.getAudioState(mActiveCallData.getDeviceId());
                multiCallAudioTransferStatusChanged(mActiveCallData.getDeviceId(), audioState);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "AudioTransfer - mActiveCallData is null");
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "AudioTransfer - sCallDetailsPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the call audio transfer changes for multi call.
     *
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    public void multiCallAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Id: " + deviceId + AUDIO_STATE
                + state);
        if (mTgBtnCallTransfer != null && deviceId != null && mActiveCallData != null
                && deviceId.equals(mActiveCallData.getDeviceId())) {
            if (state == PhoneHmiConstants.STATE_AUDIO_DISCONNECTED) {
                mTgBtnCallTransfer.setChecked(true);
                updateTransferButtonTextMultiCall();
            } else if (state == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
                mTgBtnCallTransfer.setChecked(false);
                visibilitySetTransferButtonTextMultiCall();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, AUDIO_STATE + state);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, TRANSFER_CHECKED
                    + mTgBtnCallTransfer.isChecked());
            if (mTgBtnCallTransfer.isChecked()) {
                disableMultiCallButtonsInTransfer();

            } else {
                if (mActiveCallData != null) {
                    if (mActiveCallData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                        enableMultiCallAllButtons();
                    } else if (mActiveCallData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                        Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                                R.dimen.fragment_single_call_alpha_full_value);
                        mRelativeLayoutButtonEndCall.setClickable(true);
                        mRelativeLayoutButtonEndCall.setAlpha(enableAlpha);
                        mRelativeLayoutButtonEndCall.setEnabled(true);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                                "mActiveCallData.getCallStatus() : "
                                        + mActiveCallData.getCallStatus());
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "mActiveCallData - callData is null");
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Final mTgBtnCallTransfer.isChecked() "
                    + mTgBtnCallTransfer.isChecked());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the connecting status of current active call.
     * @param callData : Contains the call data
     */
    public void updateConnectingCallScreen(CallData callData, String callScreenType) {
        TraceLog.entryLog();
        String deviceInfo;
        mCallScreenType = callScreenType;
        if (callData != null) {
            mActiveCallData = callData;
            deviceInfo = getDeviceName(callData);
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mTxtActiveCallStatus != null) {
                    if (mActiveCallData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                        mTxtActiveCallStatus.setVisibility(View.VISIBLE);
                        deviceInfo = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                                .CallScreen.CALLING_SCREEN);
                        mTxtActiveCallStatus.setText(deviceInfo);
                    } else {
                        mTxtActiveCallStatus.setVisibility(View.GONE);
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_CALL_MSG_DISPLAY_PHONE_STATUS_NULL);
                }
            } else {
                if (mTxtActiveCallPhoneInfo != null && mTxtActiveCallStatus != null) {
                    RelativeLayout.LayoutParams textMulticallInfoLayoutParams = (RelativeLayout.LayoutParams)
                            mTxtActiveCallPhoneInfo.getLayoutParams();
                    textMulticallInfoLayoutParams.addRule(RelativeLayout.START_OF, mTxtActiveCallStatus.getId());
                    textMulticallInfoLayoutParams.removeRule(RelativeLayout.RIGHT_OF);
                    int widthInfo = RelativeLayout.LayoutParams.WRAP_CONTENT;
                    textMulticallInfoLayoutParams.width = widthInfo;
                    mTxtActiveCallPhoneInfo.setLayoutParams(textMulticallInfoLayoutParams);

                    RelativeLayout.LayoutParams textMulticallStatusLayoutParams = (RelativeLayout.LayoutParams)
                            mTxtActiveCallStatus.getLayoutParams();
                    textMulticallStatusLayoutParams.addRule(RelativeLayout.ALIGN_PARENT_END);
                    textMulticallStatusLayoutParams.removeRule(RelativeLayout.ALIGN_PARENT_START);
                    int widthStatus = RelativeLayout.LayoutParams.WRAP_CONTENT;
                    textMulticallStatusLayoutParams.width = widthStatus;
                    mTxtActiveCallStatus.setLayoutParams(textMulticallStatusLayoutParams);
                    String deviceInfoString;
                    if (deviceInfo != null && deviceInfo.length() > PhoneHmiConstants
                            .DEVICE_NAME_CALL_SCREEN_MAX_LENGTH) {
                        deviceInfoString = String.format(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                                .MultiCallScreen.CALLING_SPACE), deviceInfo, PhoneHmiConstants.STRING_CONCAT_SYMBOL);
                    } else {
                        deviceInfoString = String.format(PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                                .MultiCallScreen.CALLING_SPACE), deviceInfo, PhoneHmiConstants.EMPTY_SPACE);
                    }
                    mTxtActiveCallStatus.setText(deviceInfoString);
                }
            }
            updateMultiActiveCallInformation(callData, mCallScreenType);
            mTxtActiveCallDuration.setText(PhoneHmiConstants.CALL_INFO_EMPTY_SPACE);
            Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_single_call_alpha_full_value);
            // CACDF-43275 - Update 'Transfer' option is Multi call screen.
            disableMultiCallButtonsOnDialing();
            if (mTgBtnCallTransfer != null && !mTgBtnCallTransfer.isChecked()) {
                mRelativeLayoutButtonEndCall.setClickable(true);
                mRelativeLayoutButtonEndCall.setAlpha(enableAlpha);
                mRelativeLayoutButtonEndCall.setEnabled(true);

            }

            if (mCallScreenType != null
                    && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_KEYPAD)) {
                if (mTgBtnCallJoin != null) {
                    mTgBtnCallJoin.setClickable(false);
                }
                if (mTgBtnCallResume != null) {
                    mTgBtnCallResume.setClickable(false);
                    mTgBtnCallResume.setEnabled(false);
                    mTgBtnCallResume.setSelected(false);
                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "callData : null");
        }


        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the connected device name.
     * @param callData : Contains the call data
     * @return String  : Return the device name.
     */
    public String getDeviceName(CallData callData) {
        TraceLog.entryLog();
        String deviceName = PhoneHmiConstants.CALL_INFO_EMPTY_SPACE;
        List<DeviceData> deviceList =
                mDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
        if (deviceList != null && !deviceList.isEmpty()) {

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceList size:"
                    + deviceList.size());
            for (DeviceData deviceData : deviceList) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "deviceData.getDeviceID() :" + deviceData.getDeviceId()
                                + " callData.getDeviceId() : " + callData.getDeviceId());
                if (deviceData.getDeviceId() != null && deviceData.getDeviceId().equals(callData.getDeviceId())) {
                    deviceName = deviceData.getDeviceName();
                    break;
                }
            }
        }
        if (deviceName == null || deviceName.isEmpty()) {
            deviceName = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeviceList.DEFAULT_BLUETOOTH_DEVICE_NAME);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceName :" + deviceName);
        TraceLog.exitLog();
        return deviceName;
    }

    /**
     * @brief Function used to disable the all buttons for a multi call screen.
     */
    public void disableMultiCallAllButtons() {
        TraceLog.entryLog();
        Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_value);
        Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_end_alpha_value);
        mRelativeLayoutButtonEndCall.setClickable(false);
        mRelativeLayoutButtonEndCall.setAlpha(disableEndAlpha);
        mRelativeLayoutButtonEndCall.setEnabled(false);
        if (mTgBtnCallTransfer != null) {
            mTgBtnCallTransfer.setClickable(false);
            mTgBtnCallTransfer.setAlpha(disableAlpha);

        }
        if (mTgBtnCallMuteLayout != null) {
            mTgBtnCallMuteLayout.setEnabled(false);
        }
        if (mTgBtnCallMute != null) {
            mTgBtnCallMute.setClickable(false);
            mTgBtnCallMute.setEnabled(false);
            mTgBtnCallMute.setAlpha(disableAlpha);

        }
        if (mTgBtnCallJoinLayout != null) {
            mTgBtnCallJoinLayout.setEnabled(false);
        }
        if (mTgBtnCallResumeLayout != null) {
            mTgBtnCallResumeLayout.setEnabled(false);
        }
        if (mTgBtnCallJoin != null) {
            mTgBtnCallJoin.setClickable(false);
            mTgBtnCallJoin.setAlpha(disableAlpha);
        }
        if (mTgBtnCallResume != null) {
            mTgBtnCallResume.setClickable(false);
            mTgBtnCallResume.setEnabled(false);
            mTgBtnCallResume.setSelected(false);
        }

        if (mLlHoldCallArea != null) {
            mLlHoldCallArea.setClickable(false);
        }
        TraceLog.exitLog();
    }

    // CACDF-43275 - Update 'Transfer' option is Multi call screen.
    /**
     * @brief Function used to disable buttons for a multi call screen.
     */
    private void disableMultiCallButtonsOnDialing() {
        TraceLog.entryLog();
        Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_value);
        Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_full_value);
        Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_end_alpha_value);
        mRelativeLayoutButtonEndCall.setClickable(false);
        mRelativeLayoutButtonEndCall.setAlpha(disableEndAlpha);
        mRelativeLayoutButtonEndCall.setEnabled(false);

        if (mTgBtnCallTransfer != null && mActiveCallData != null && !mActiveCallData.getIsCarPlayCall()) {
            mTgBtnCallTransfer.setClickable(true);
            mTgBtnCallTransfer.setAlpha(enableAlpha);

        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "disableMultiCallButtonsOnDialing transfer btn null or carplay call");
            mLogUtility.info(PhoneHmiLogIds.CVH_TRANSFER_BTN_NULL_OR_CARPLAYCALL);
        }
        //favorite icon enable during call dialing
        if (mRlFavoriteIconArea != null) {
            mRlFavoriteIconArea.setClickable(true);
            mRlFavoriteIconArea.setEnabled(true);
            mRlFavoriteIconArea.setAlpha(enableAlpha);
        }
        if (mTgBtnCallMuteLayout != null) {
            mTgBtnCallMuteLayout.setEnabled(false);
        }
        if (mTgBtnCallMute != null) {
            mTgBtnCallMute.setClickable(false);
            mTgBtnCallMute.setEnabled(false);
            mTgBtnCallMute.setAlpha(disableAlpha);

        }
        if (mTgBtnCallJoinLayout != null) {
            mTgBtnCallJoinLayout.setEnabled(false);
        }
        if (mTgBtnCallResumeLayout != null) {
            mTgBtnCallResumeLayout.setEnabled(false);
        }
        if (mTgBtnCallJoin != null) {
            mTgBtnCallJoin.setClickable(false);
            mTgBtnCallJoin.setAlpha(disableAlpha);
        }
        if (mTgBtnCallResume != null) {
            mTgBtnCallResume.setClickable(false);
            mTgBtnCallResume.setEnabled(false);
            mTgBtnCallResume.setSelected(false);
        }
        if (mLlHoldCallArea != null) {
            mLlHoldCallArea.setClickable(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to enable the all buttons for a multi call screen.
     *
     */
    public void enableMultiCallAllButtons() {
        TraceLog.entryLog();
        Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_full_value);
        if (mTgBtnCallTransfer != null) {

            if (!mTgBtnCallTransfer.isChecked()) {
                mRelativeLayoutButtonEndCall.setClickable(true);
                mRelativeLayoutButtonEndCall.setAlpha(enableAlpha);
                mRelativeLayoutButtonEndCall.setEnabled(true);
                if (mRlFavoriteIconArea != null) {
                    mRlFavoriteIconArea.setClickable(true);
                    mRlFavoriteIconArea.setEnabled(true);
                    mRlFavoriteIconArea.setAlpha(enableAlpha);
                }
                if (mTgBtnCallMuteLayout != null) {
                    mTgBtnCallMuteLayout.setEnabled(true);
                }
                if (mTgBtnCallMute != null) {
                    mTgBtnCallMute.setClickable(true);
                    mTgBtnCallMute.setEnabled(true);
                    mTgBtnCallMute.setAlpha(enableAlpha);

                }
                if (mTgBtnCallJoinLayout != null) {
                    mTgBtnCallJoinLayout.setEnabled(true);
                }
                if (mTgBtnCallResumeLayout != null) {
                    mTgBtnCallResumeLayout.setEnabled(true);
                }
                if (mTgBtnCallJoin != null) {
                    mTgBtnCallJoin.setClickable(true);
                    mTgBtnCallJoin.setAlpha(enableAlpha);
                }
                if (mTgBtnCallResume != null) {
                    mTgBtnCallResume.setClickable(true);
                    mTgBtnCallResume.setEnabled(true);
                    mTgBtnCallResume.setSelected(false);
                }
                if (mLlHoldCallArea != null) {
                    mLlHoldCallArea.setClickable(true);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds
                            .CALL_VIEW_HANDLER_ENABLE_MULTICAL_ALL_BUTTON_CALL_AREA_NULL);
                }
            }
            if (mActiveCallData != null && !mActiveCallData.getIsCarPlayCall()) {
                mTgBtnCallTransfer.setClickable(true);
                mTgBtnCallTransfer.setAlpha(enableAlpha);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "enableMultiCallAllButtons transfer btn null or carplay call");
                mLogUtility.info(PhoneHmiLogIds.CVH_ENABLE_MULTI_TRANSFER_BTN_NULL_OR_CARPLAYCALL);
            }
        } else {
            mRelativeLayoutButtonEndCall.setClickable(true);
            mRelativeLayoutButtonEndCall.setAlpha(enableAlpha);
            mRelativeLayoutButtonEndCall.setEnabled(true);
            if (mTgBtnCallMuteLayout != null) {
                mTgBtnCallMuteLayout.setEnabled(true);
            }
            if (mTgBtnCallMute != null) {
                mTgBtnCallMute.setClickable(true);
                mTgBtnCallMute.setEnabled(true);
                mTgBtnCallMute.setAlpha(enableAlpha);
            }
            if (mTgBtnCallJoinLayout != null) {
                mTgBtnCallJoinLayout.setEnabled(true);
            }
            if (mTgBtnCallResumeLayout != null) {
                mTgBtnCallResumeLayout.setEnabled(true);
            }
            if (mTgBtnCallJoin != null) {
                mTgBtnCallJoin.setClickable(true);
                mTgBtnCallJoin.setAlpha(enableAlpha);
            }
            if (mTgBtnCallResume != null) {
                mTgBtnCallResume.setClickable(true);
                mTgBtnCallResume.setEnabled(true);
                mTgBtnCallResume.setSelected(false);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Function used to disable the buttons when audio is transferred to handset.
     *
     */
    public void disableMultiCallButtonsInTransfer() {
        TraceLog.entryLog();
        Float disableAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_alpha_value);
        Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                R.dimen.fragment_single_call_end_alpha_value);
        mRelativeLayoutButtonEndCall.setClickable(false);
        mRelativeLayoutButtonEndCall.setAlpha(disableEndAlpha);
        mRelativeLayoutButtonEndCall.setEnabled(false);
        if (mRlFavoriteIconArea != null) {
            mRlFavoriteIconArea.setClickable(false);
            mRlFavoriteIconArea.setAlpha(disableAlpha);
            mRlFavoriteIconArea.setEnabled(false);
        }
        if (mTgBtnCallMuteLayout != null) {
            mTgBtnCallMuteLayout.setEnabled(false);
        }
        if (mTgBtnCallMute != null) {
            mTgBtnCallMute.setClickable(false);
            mTgBtnCallMute.setEnabled(false);
            mTgBtnCallMute.setAlpha(disableAlpha);
        }
        if (mTgBtnCallResume != null) {
            mTgBtnCallResume.setClickable(false);
            mTgBtnCallResume.setEnabled(false);
            mTgBtnCallResume.setSelected(false);
        }
        if (mTgBtnCallJoinLayout != null) {
            mTgBtnCallJoinLayout.setEnabled(false);
        }
        if (mTgBtnCallResumeLayout != null) {
            mTgBtnCallResumeLayout.setEnabled(false);
        }
        if (mLlHoldCallArea != null) {
            mLlHoldCallArea.setClickable(false);
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .CALL_VIEW_HANDLER_DISABLE_MULTICAL_ALL_BUTTON_CALL_AREA_NULL);
        }
        if (mTgBtnCallJoin != null) {
            mTgBtnCallJoin.setClickable(false);
            mTgBtnCallJoin.setAlpha(disableAlpha);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update call duration of multi call after formatting the duration.
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration in milli second
     */
    public void updateMultiCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "duration: " + duration + "/");

        if (mActiveCallData != null && mTgBtnCallTransfer != null) {
            if (mIsActive && mActiveCallData.getCallStatus() != CallData.CALL_STATE_DIALING
                    && !mTgBtnCallTransfer.isChecked()) {
                String formattedDuration = PhoneUtilities.formatCallDuration(duration);
                mTxtActiveCallDuration.setText(formattedDuration);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        ISACTIVE_FALSE_CALL_DIALING);
                mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_UPDATE_MULTICALL_DURATION_MISACTIVE_FALSE,
                        ISACTIVE_FALSE);
            }
        } else {
            //do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update call duration of multi call after formatting the duration.
     * @param callId : Contains the active call Id
     * @param duration : Contains the call duration in milli second
     */
    public void updateKeypadMultiCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "duration: " + duration + "/");

        if (mActiveCallData != null) {
            if (mIsActive && mActiveCallData.getCallStatus() != CallData.CALL_STATE_DIALING) {
                String formattedDuration = PhoneUtilities.formatCallDuration(duration);
                mTxtActiveCallDuration.setText(formattedDuration);
            } else {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        ISACTIVE_FALSE_CALL_DIALING);
                mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_UPDATE_MULTICALL_DURATION_MISACTIVE_FALSE,
                        ISACTIVE_FALSE);
            }
        } else {
            // do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to handle multi call hold call area click.
     */
    public void actionMultiCallHoldCallArea() {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null && mHoldCallData != null) {
            mCallDetailsPresenter.unHoldCall(mHoldCallData);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "Resume Area- sCallDetailsPresenter or "
                            + "mHoldCallData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to handle multi call transfer to phone state.
     */
    public void actionMultiCallTransferPhone() {
        TraceLog.entryLog();
        if (mTgBtnCallTransfer != null) {
            if (mCallDetailsPresenter != null) {
                if (mActiveCallData != null) {
                    int audioState = mCallDetailsPresenter.getAudioState(mActiveCallData.getDeviceId());
                    if (audioState == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
                        mCallDetailsPresenter.disconnectAudio(mActiveCallData.getDeviceId());
                    } else if (audioState == PhoneHmiConstants.STATE_AUDIO_DISCONNECTED) {
                        mCallDetailsPresenter.connectAudio(mActiveCallData.getDeviceId());
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                "Audio state" + audioState);
                        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_ACTION_MULTICALL_TRANSFER_PHONE_AUDIO_STATE,
                                "audioState " + audioState);
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "call_transfer - mActiveCallData is null");
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "call_transfer - sCallDetailsPresenter is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to handle multi call mute
     *
     */
    public void actionMultiCallMute() {
        TraceLog.entryLog();

        if (mCallDetailsPresenter != null) {
            mMicMuteStatus = mCallDetailsPresenter.getMuteStatus();
            mCallDetailsPresenter.setMuteStatus(!mMicMuteStatus);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    CALLDETAILSPRESENTER_NULL);
        }
        if (mTgBtnCallMute != null) {
            mTgBtnCallMute.setChecked(!mTgBtnCallMute.isChecked());

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is triggered from onClick method for Multi call Swap resume
     *
     */
    public void actionMultiCallSwapResume() {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null && mHoldCallData != null) {
            mCallDetailsPresenter.unHoldCall(mHoldCallData);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "Resume - sCallDetailsPresenter or mHoldCallData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to handle the multi call end.
     */
    public void actionMultiCallEnd() {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null && mActiveCallData != null) {
            mCallDetailsPresenter.terminateCall(mActiveCallData);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "EndCall - sCallDetailsPresenter or mActiveCallData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to join two calls as conference on pressing join call button.
     *
     */
    public void actionMultiCallJoinCallArea() {
        TraceLog.entryLog();
        if (mActiveCallData != null && mHoldCallData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mActiveCallData" + mActiveCallData.toString() + "mHoldCallData" + mHoldCallData);
            if (mTgBtnCallJoin != null) {
                mTgBtnCallJoin.setClickable(false);
                //CACDF-159016: Fix for Join button’s icon displayed as white
                mTgBtnCallJoin.setChecked(false);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mActiveCallData.getIsConference() "
                            + mActiveCallData.getIsConference());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mHoldCallData.getIsConference() " + mHoldCallData.getIsConference());
            if (mHoldCallData.getIsConference()) {
                mCallDetailsPresenter.makeConference(mHoldCallData, mActiveCallData);
            } else {
                mCallDetailsPresenter.makeConference(mActiveCallData, mHoldCallData);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "mActiveCallData or mHoldCallData is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the current active call details.
     * @param callData : Contains the call data
     * @param callScreenType :  represents the call entry type(single/multi call).
     */
    public void updateActiveCallScreen(CallData callData, String callScreenType) {
        TraceLog.entryLog();
        String deviceInfo;
        if (callData != null) {
            mActiveCallData = callData;
            deviceInfo = getDeviceName(callData);
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mTxtActiveCallStatus != null) {
                    mTxtActiveCallStatus.setVisibility(View.GONE);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_UPDATE_ACTIVE_CALL_SCREEN_CALL_STATUS_VIEW_NULL);
                }
            } else {

                if (mTxtActiveCallPhoneInfo != null && mTxtActiveCallStatus != null) {
                    RelativeLayout.LayoutParams textMulticallStatusLayoutParams = (RelativeLayout.LayoutParams)
                            mTxtActiveCallStatus.getLayoutParams();
                    textMulticallStatusLayoutParams.removeRule(RelativeLayout.ALIGN_PARENT_END);
                    textMulticallStatusLayoutParams.addRule(RelativeLayout.ALIGN_PARENT_START);
                    int widthStatus = RelativeLayout.LayoutParams.WRAP_CONTENT;
                    textMulticallStatusLayoutParams.width = widthStatus;
                    mTxtActiveCallStatus.setLayoutParams(textMulticallStatusLayoutParams);

                    RelativeLayout.LayoutParams textMulticallInfoLayoutParams = (RelativeLayout.LayoutParams)
                            mTxtActiveCallPhoneInfo.getLayoutParams();
                    textMulticallInfoLayoutParams.removeRule(RelativeLayout.START_OF);
                    textMulticallInfoLayoutParams.addRule(RelativeLayout.RIGHT_OF,
                            mTxtActiveCallStatus.getId());
                    int widthInfo = RelativeLayout.LayoutParams.WRAP_CONTENT;
                    textMulticallInfoLayoutParams.width = widthInfo;
                    mTxtActiveCallPhoneInfo.setLayoutParams(textMulticallInfoLayoutParams);

                    //mTxtActiveCallPhoneInfo.setText(deviceInfo);

                    String deviceInfoStatus = String.format(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.MultiCallScreen.CONNECTED_CALL_STATUS), deviceInfo);
                    mTxtActiveCallStatus.setText(deviceInfoStatus);
                }
            }
            updateMultiActiveCallInformation(callData, callScreenType);

            enableMultiCallAllButtons();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                    "updateActiveCallScreen callData is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the call information in active call area for a multi call screen.
     * @param callData : Contains the call data
     * @param callScreenType :  represents the call entry type(multi call).
     */
    public void updateMultiActiveCallInformation(CallData callData, String callScreenType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callScreenType: "
                + callScreenType);
        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_SCREENTYPE_UPDATE_MULTICALL, callScreenType);
        mCallScreenType = callScreenType;
        if (callData != null) {
            String phoneContactName;
            if (!callData.getIsConference()) {
                phoneContactName = callData.getContactName();
            } else {
                phoneContactName = PhoneHmiConstants.CALL_INFO_EMPTY_SPACE;
            }
            String contactName = PhoneUtilities.getContactNameFromRegion(
                    mMarketType, phoneContactName);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, contactName);
            if (contactName != null && !contactName.isEmpty()) {
                if (mTxtActiveCallContactName != null) {
                    if (mTgBtnCallTransfer != null && mTgBtnCallTransfer.isChecked()) {
                        updateTransferButtonTextMultiCall();
                    } else {
                        visibilitySetTransferButtonTextMultiCall();
                    }
                    mRlContactName.setVisibility(View.VISIBLE);
                    mTxtActiveCallContactName.setSingleLine(true);
                    mTxtActiveCallContactName.setEllipsize(TextUtils.TruncateAt.END);
                    if (mTxtActiveCallContactNumber != null) {
                        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            mTxtActiveCallContactNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize40);
                            if (mCallScreenType != null && mCallScreenType.equals(
                                    PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                                mTxtActiveCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize75);
                            } else {
                                mTxtActiveCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                            }
                        }
                        mTxtActiveCallContactNumber.setSingleLine(true);
                        mTxtActiveCallContactNumber.setEllipsize(TextUtils.TruncateAt.END);
                        if (PhoneHmiConstants.CALL_SCREEN_WIDGET.equals(mCallScreenType)) {
                            mTxtActiveCallContactNumber.setVisibility(View.GONE);
                        }
                        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                            mTxtActiveCallContactNumber.setVisibility(View.GONE);
                        }
                    }
                    setAudioTransfered(contactName, mCallScreenType);
                }
            } else {
                if (mTxtActiveCallContactNumber != null
                        && PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL.equals(mCallScreenType)) {
                    mTxtActiveCallContactName.setText(PhoneHmiConstants.CALL_INFO_EMPTY_SPACE);
                    if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        mTxtActiveCallContactNumber.setVisibility(View.GONE);
                        mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                        mRlContactName.setVisibility(View.VISIBLE);
                        mTextViewMultiAudioTransfer.setVisibility(View.GONE);
                        if (mTgBtnCallTransfer != null && mTgBtnCallTransfer.isChecked()) {
                            updateTransferButtonTextMultiCall();
                        } else {
                            visibilitySetTransferButtonTextMultiCall();
                            mRlContactName.setVisibility(View.VISIBLE);
                        }

                    } else {
                        mTxtActiveCallContactName.setVisibility(View.GONE);
                        mRlContactName.setVisibility(View.GONE);
                        if (mTgBtnCallTransfer != null && mTgBtnCallTransfer.isChecked()) {
                            mRlContactName.setVisibility(View.VISIBLE);
                        } else {
                            mRlContactName.setVisibility(View.GONE);
                        }
                    }
                } else {
                    if (mTxtActiveCallContactName != null) {
                        mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                        mRlContactName.setVisibility(View.VISIBLE);
                        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            if (mCallScreenType != null && mCallScreenType.equals(
                                    PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                                mTxtActiveCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize75);
                            } else {
                                mTxtActiveCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                            }
                        }
                        mTxtActiveCallContactName.setSingleLine(true);
                        mTxtActiveCallContactName.setEllipsize(TextUtils.TruncateAt.END);
                    }
                }

            }
            if (callData.getIsConference()) {
                if (mTxtActiveCallContactName != null && mCallScreenType != null
                        && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                    mTxtActiveCallContactName.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.CALL_CONFERENCE));
                }
                if (mTxtActiveCallContactNumber != null && mTxtActiveCallContactName != null) {
                    if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                        mTxtActiveCallContactNumber.setVisibility(View.GONE);
                        mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                        mRlContactName.setVisibility(View.VISIBLE);
                        mTextViewMultiAudioTransfer.setVisibility(View.GONE);
                    } else {
                        mTxtActiveCallContactName.setVisibility(View.GONE);
                        mRlContactName.setVisibility(View.GONE);
                        mTxtActiveCallContactNumber.setVisibility(View.VISIBLE);
                    }
                    if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                        mTxtActiveCallContactNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                    }
                    mTxtActiveCallContactNumber.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.CALL_CONFERENCE));
                    mTxtActiveCallContactName.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.CALL_CONFERENCE));
                }
            } else {
                if (callData.getCallNumber() != null && !(callData.getCallNumber().isEmpty())) {
                    String contactNumber = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode,
                            callData.getCallNumber());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "contactNumber: "
                            + contactNumber);
                    if (mTxtActiveCallContactNumber != null
                            && PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL.equals(mCallScreenType)) {
                        mTxtActiveCallContactNumber.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                        mTxtActiveCallContactNumber.setText(PhoneUtilities.unicodeWrap(contactNumber));
                        if (contactName == null || contactName.isEmpty()) {
                            //It is added for pixel perfection.By default the view visibility is GONE.
                            mViewCallDuration.setVisibility(View.VISIBLE);
                            if (mTxtActiveCallContactName != null
                                    && (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)) {
                                mTxtActiveCallContactName.setText(PhoneUtilities.unicodeWrap(contactNumber));
                            }
                        }
                    } else if (mTxtActiveCallContactName != null && (contactName == null || contactName.isEmpty())) {
                        mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                        mRlContactName.setVisibility(View.VISIBLE);
                        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {

                            if (mCallScreenType != null && mCallScreenType.equals(
                                    PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                                mTxtActiveCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize75);
                            } else {
                                mTxtActiveCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                            }
                        }
                        setAudioTransfered(PhoneUtilities.unicodeWrap(contactNumber), mCallScreenType);
                        mTxtActiveCallContactName.setSingleLine(true);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "null data");
                    }
                } else {
                    String privateNumber = PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.ActiveCallScreen.PRIVATE_NUMBER);
                    if (mTxtActiveCallContactNumber != null) {
                        if (mTxtActiveCallContactName != null && mCallScreenType != null
                                && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                            mTxtActiveCallContactName.setText(privateNumber);
                            if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                                mTxtActiveCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize40);
                            }
                        } else {
                            mTxtActiveCallContactNumber.setText(privateNumber);
                        }
                    } else if (mTxtActiveCallContactName != null && (contactName == null || contactName.isEmpty())) {
                        mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                        mRlContactName.setVisibility(View.VISIBLE);
                        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            if (mCallScreenType != null && mCallScreenType.equals(
                                    PhoneHmiConstants.CALL_SCREEN_WIDGET)) {
                                mTxtActiveCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize75);
                            } else {
                                mTxtActiveCallContactName.setTextSize(TypedValue.COMPLEX_UNIT_PX, mTextSize60);
                            }
                        }
                        if (callData.getIsConference()) {
                            setAudioTransfered(PhoneUtilities.getResourceString(mContext,
                                    PhoneStringConstants.ActiveCallScreen.CALL_CONFERENCE), mCallScreenType);
                        } else {
                            setAudioTransfered(privateNumber, mCallScreenType);
                        }
                        mTxtActiveCallContactName.setSingleLine(true);
                        mTxtActiveCallContactName.setEllipsize(TextUtils.TruncateAt.END);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mTxtActiveCallContactNumber");
                    }
                }
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to update the call audio state.
     * @param name : name
     * @param callScreenType : screentype
     */
    private void setAudioTransfered(String name, String callScreenType) {
        TraceLog.entryLog();
        mCallScreenType = callScreenType;
        if (mTxtActiveCallContactName != null && mTxtActiveCallDuration != null) {
            if (mTgBtnCallTransfer != null && mTgBtnCallTransfer.isChecked()) {
                if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                            && mTextViewMultiTransferStatus != null) {
                        mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                        mTxtActiveCallContactName.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.ActiveCallScreen.AUDIO_TRANSFERRED));
                        mTextViewMultiTransferStatus.setVisibility(View.VISIBLE);
                        mTextViewMultiTransferStatus.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.ActiveCallScreen.CALL_TRANSFER_TO_PHONE));
                        mTxtActiveCallDuration.setVisibility(View.GONE);
                    } else {
                        mTxtActiveCallContactName.setText(PhoneUtilities.unicodeWrap(name));
                        mTxtActiveCallDuration.setVisibility(View.VISIBLE);
                    }
                } else {
                    mTxtActiveCallContactName.setText(PhoneUtilities.unicodeWrap(name));
                    mTxtActiveCallDuration.setVisibility(View.VISIBLE);
                }
            } else {
                mTxtActiveCallContactName.setText(PhoneUtilities.unicodeWrap(name));
                mTxtActiveCallDuration.setVisibility(View.VISIBLE);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_SETAUDIOTRANSFERED_VIEWS_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to update the call terminated status of current active call.
     * @param callData : Contains the call data
     */
    public void updateTerminatedCallScreen(CallData callData, String callScreenType) {
        TraceLog.entryLog();
        mCallScreenType = callScreenType;
        if (callData != null && mActiveCallData != null && mHoldCallData != null) {
            if (mCallScreenType != null
                    && mCallScreenType == PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL) {
                visibilitySetTransferButtonTextMultiCall();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_UPDATE_TERMINATED_CALL_NOT_MULTICALL_SCREEN);
            }

            if (callData.getCallId() == mActiveCallData.getCallId()) {
                loadActiveCallTerminatedStatus(callData, mCallScreenType);
            } else if (callData.getCallId() == mHoldCallData.getCallId()) {
                loadHoldCallTerminatedStatus(callData);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled scenario");
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData or mActiveCallData or "
                    + "mHoldCallData is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_UTCS_PHNBOOK_NOT_AVLBL_YET);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to load the call terminated status of current active call.
     * @param callData : Contains the call data
     */
    public void loadActiveCallTerminatedStatus(CallData callData, String callScreenType) {
        TraceLog.entryLog();
        mCallScreenType = callScreenType;
        String deviceInfo;
        if (callData != null) {
            mActiveCallData = null;
            deviceInfo = getDeviceName(callData);
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mTxtActiveCallStatus != null) {
                    mTxtActiveCallStatus.setVisibility(View.GONE);
                }
            } else {
                if (mTxtActiveCallPhoneInfo != null && mTxtActiveCallStatus != null) {
                    RelativeLayout.LayoutParams textMulticallStatusLayoutParams = (RelativeLayout.LayoutParams)
                            mTxtActiveCallStatus.getLayoutParams();
                    textMulticallStatusLayoutParams.removeRule(RelativeLayout.ALIGN_PARENT_END);
                    textMulticallStatusLayoutParams.addRule(RelativeLayout.ALIGN_PARENT_START);
                    int widthStatus = RelativeLayout.LayoutParams.WRAP_CONTENT;
                    textMulticallStatusLayoutParams.width = widthStatus;
                    mTxtActiveCallStatus.setLayoutParams(textMulticallStatusLayoutParams);
                    //Swapped the textview between the layouts
                    RelativeLayout.LayoutParams textMulticallInfoLayoutParams = (RelativeLayout.LayoutParams)
                            mTxtActiveCallPhoneInfo.getLayoutParams();
                    textMulticallInfoLayoutParams.removeRule(RelativeLayout.START_OF);
                    textMulticallInfoLayoutParams.addRule(RelativeLayout.RIGHT_OF,
                            mTxtActiveCallStatus.getId());
                    int widthInfo = RelativeLayout.LayoutParams.WRAP_CONTENT;
                    textMulticallInfoLayoutParams.width = widthInfo;
                    mTxtActiveCallPhoneInfo.setLayoutParams(textMulticallInfoLayoutParams);

                    //mTxtActiveCallPhoneInfo.setText(deviceInfo);
                    String deviceInfoStatus = String.format(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.MultiCallScreen.CALL_ENDED_SPACE), deviceInfo);
                    mTxtActiveCallStatus.setText(deviceInfoStatus);
                }
            }
            updateMultiActiveCallInformation(callData, mCallScreenType);

            disableMultiCallAllButtons();
        } else {
            //do nothing
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the call terminated status of hold call.
     * @param callData : Contains the call data
     */
    public void loadHoldCallTerminatedStatus(CallData callData) {
        TraceLog.entryLog();
        String deviceInfo;

        if (callData != null) {
            mHoldCallData = null;
            deviceInfo = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                    .MultiCallScreen.CALL_ENDED);
            if (mTxtHoldCallPhoneInfo != null) {
                mTxtHoldCallPhoneInfo.setText(deviceInfo);
            }

            updateHoldCallInformation(callData);

            disableMultiCallAllButtons();
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_LHCTS_CALL_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get caller image using phone number
     * @param callData : Contains the callData
     */
    @Nullable
    public Bitmap getCallerImageForCall(CallData callData) {
        TraceLog.entryLog();
        int contactId = callData.getContactId();
        Bitmap bitmap = null;
        if (contactId != PhoneHmiConstants.NO_CONTACT_ID) {
            mLogUtility.info(PhoneHmiLogIds.PH_CVH_CONTACT_ID);
            bitmap = PhoneUtilities.getContactImage(mContext, contactId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No contact id");
        }
        TraceLog.exitLog();
        return bitmap;
    }

    /**
     * @brief Method to get contact data from phone book.
     * @param deviceId : Device id of the contact.
     * @param phoneNumber : Call number of the contact.
     * @return ContactEntry : Returns the contactEntry.
     */
    private ContactEntry getContactEntryFromPhoneData(String deviceId, String phoneNumber) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPhoneBookPresenter.getContactEntryFromNumber(deviceId, phoneNumber);
    }

    /**
     * @brief Method to check a contact is favorite or not.
     * @param deviceId : Device id of the contact.
     * @param contactId : Contact id of the contact.
     * @param contactNumber : Contact number of the contact.
     * @return boolean : Favorite status of the contact.
     */
    private boolean checkFavorite(String deviceId, int contactId, String contactNumber) {
        boolean isFavorite;
        int listPosition = getContactPosition(deviceId, contactId);
        int childPosition = getChildPosition(contactNumber, listPosition, deviceId);
        isFavorite = mPhoneBookPresenter.checkIsFavoriteContact(listPosition,
                childPosition, deviceId);
        return isFavorite;
    }

    /**
     * @brief Method to get contact position.
     * @param deviceId : Device id of the contact.
     * @param contactId : Contact id of the contact.
     * @return int : Index of the contact.
     */
    private int getContactPosition(String deviceId, int contactId) {
        return mPhoneBookPresenter.getContactPosition(deviceId, contactId);
    }

    /**
     * @brief Method to find child position of contact.
     * @param contactNumber : number of the contact.
     * @param listPosition : list position of  contact data.
     * @param deviceId : device id of contact.
     * @return int : index of child position.
     */
    private int getChildPosition(String contactNumber, int listPosition, String deviceId) {
        TraceLog.entryLog();
        int childPosition = PhoneHmiConstants.LIST_DEFAULT_POS;
        List<ContactNumber> numDetails = mPhoneBookPresenter
                .getContactEntry(listPosition, deviceId).getContactNumbers();
        if (numDetails != null) {
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < numDetails.size(); i++) {
                ContactNumber phoneNumberDetails = numDetails.get(i);
                if (phoneNumberDetails != null && phoneNumberDetails.getNumber() != null
                        && contactNumber != null) {
                    if (PhoneUtilities.formatPhoneNumber(phoneNumberDetails.getNumber())
                            .equals(PhoneUtilities.formatPhoneNumber(contactNumber))) {
                        childPosition = i;
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Equal Child position" + childPosition
                                + "number" + phoneNumberDetails.getNumber());
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds.CALL_VIEW_HANDLER_CHILD_MATCH,
                                contactNumber, Log.INFO);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " No match "
                                + phoneNumberDetails.getNumber() + contactNumber);
                        mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_NO_CHILD_MATCH, " No match");
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds.CALL_VIEW_HANDLER_NO_CHILD_MATCH_CONTACT_NUMBER,
                                contactNumber, Log.INFO);
                        PhoneUtilities.logPrivateData(PhoneHmiLogIds.CALL_VIEW_HANDLER_NO_CHILD_MATCH_NUMBER_DETAILS,
                                phoneNumberDetails.getNumber() + "Number details :", Log.INFO);

                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "numbDetails list is null "
                            + "or numbDetails phone number is null");
                    mLogUtility.warn(PhoneHmiLogIds.CVH_GCP_NUMB_DTLS_LIST_OR_NUMB_DTLS_PHN_NMBR_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "numbDetails is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_GCP_NUMB_DTLS_NULL);

        }
        TraceLog.exitLog();

        return childPosition;
    }

    /**
     * @brief Method to update favorite list of PhoneBook list.
     * @param listPosition : index of the contact
     * @param numberPosition : index of number in the contact
     * @param favoriteContactData : Instance of FavoriteContactData.
     * @param view : view of the Image.
     */
    private void updateFavouriteContactDetails(int listPosition, int numberPosition,
                                               FavoriteContactData favoriteContactData, View view, String deviceId) {
        TraceLog.entryLog();
        if (favoriteContactData != null && mPhoneBookPresenter != null) {
            boolean isFavorite = mPhoneBookPresenter.checkIsFavoriteContact(listPosition,
                    numberPosition, deviceId);
            mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_UP_FAV_CONTACT_IS_FAV, isFavorite);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Favorite :" + isFavorite);
            ContactEntry selectedFavorite = mPhoneBookPresenter.getContactEntry(listPosition, deviceId);
            if (selectedFavorite != null && selectedFavorite.getContactNumbers() != null
                    && selectedFavorite.getContactNumbers().size() > numberPosition
                    && numberPosition > PhoneHmiConstants.LIST_DEFAULT_POS) {
                selectedFavorite.getContactNumbers().get(numberPosition).setFavorite(!isFavorite);
                if (isFavorite) {
                    //if the contact is already added as
                    // favorite,initiate a remove favourite call to the service
                    mPhoneBookPresenter.removeFavoriteContact(favoriteContactData);
                    ((ImageView) view).setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                            PhoneDrawableConstants.Favorite.IC_FAVORITE_OUTLINE));
                } else {
                    boolean isDuplicate = false;
                    // CACDF-30083 - Many issues appearing when clicking to Favorite a contact during a call
                    List<FavoriteContactData> favoriteContactsList = mPhoneBookPresenter
                            .getFavoriteContactsList(deviceId, PhoneHmiConstants.DEFAULT_PROFILE_ID);
                    if (favoriteContactsList != null) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "FavoriteListSize :"
                                + favoriteContactsList.size());
                        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_UP_FAV_CONTACT_FAV_CNTCTS_SIZE,
                                favoriteContactsList.size());
                        //loop to check if the contact already exist in the current favourite list
                        for (FavoriteContactData favorite : favoriteContactsList) {
                            if (favorite != null && favorite.equals(favoriteContactData)) {
                                isDuplicate = true;
                            }
                        }
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_UP_FAV_CONTACT_FAV_CNTCTS_NULL);
                    }
                    mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_UP_FAV_CONTACT_IS_DUPLICATE, isDuplicate);
                    if (!isDuplicate) {
                        //if the contact is not duplicate, initiate add favourite call to the service
                        boolean status = mPhoneBookPresenter
                                .addFavoriteContact(favoriteContactData);
                        if (status) {
                            ((ImageView) view).setImageDrawable(PhoneUtilities
                                    .getDrawableResource(mContext, PhoneDrawableConstants.Favorite
                                            .IC_FAVORITE_SELECTED));
                        } else {
                            selectedFavorite.getContactNumbers().get(numberPosition).setFavorite(status);
                            isFavorite = !status;
                            mPhoneBookPresenter.showPopupForFavoriteLimit(mContext);
                        }
                        mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_UP_FAV_CONTACT_ADD_FAV_STATUS, status);
                    }
                }
                mPhoneBookPresenter.setContactEntry(listPosition, selectedFavorite, deviceId);
                mRecentsPresenter.updateRecentData(favoriteContactData,
                        deviceId, !isFavorite);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_UFCD_PHNBOOK_OR_FVRT_CNTCT_DATA_NULL);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @breif Method to handle favorite actions.
     * @param view : Instance of view.
     * @param callScreenType : represents call screen type.
     */
    public void actionFavoriteContact(View view, String callScreenType) {
        ContactEntry contactEntry;
        mCallScreenType = callScreenType;
        if (mCallDataList != null && !mCallDataList.isEmpty()) {
            CallData callData = null;
            if (PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL.equals(mCallScreenType)
                    && mCallData != null) {
                callData = mCallData;
            }
            if (PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL.equals(mCallScreenType)
                    && mActiveCallData != null) {
                callData = mActiveCallData;
            }
            if (callData != null && !callData.getIsConference()) {
                mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_ACTION_FAVORITE_CALLDATA,
                        callData.toString());
                PhoneUtilities.logPrivateData(PhoneHmiLogIds.CALL_VIEW_HANDLER_ACTION_FAVORITE_CALLDATA,
                        callData.callDataValues(), Log.INFO);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "callData.getCallNumber() and callData.getCallId() " + callData.callDataValues());
                String callNumber = callData.getCallNumber();
                if (callNumber != null && !(callNumber.isEmpty())) {
                    contactEntry = getContactEntryFromPhoneData(callData.getDeviceId(),
                            callNumber);
                    if (contactEntry != null) {
                        if (contactEntry.getContactId() > PhoneHmiConstants.START_POSITION) {
                            setFavoriteStatus(contactEntry, callData, view);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Not saved Contact");
                            mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_NOT_SAVED_CONTACT,
                                    " Not saved Contact");
                        }
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.CVH_AFC_CONTACT_DATA_NULL);
                    }

                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CVH_AFC_CALL_NMBR_NULL);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_AFC_CALLDATA_NULL_OR_CALL_IS_CONFERENCE);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_AFC_CALLDATA_LIST_VALUE_NULL);
        }
    }

    /**
     * @breif Method to set Favorite Status.
     * @param contactEntry : Contact data of the current call.
     * @param callData : Call data of current call.
     */
    private void setFavoriteStatus(ContactEntry contactEntry, CallData callData, View view) {
        TraceLog.entryLog();
        FavoriteContactData favoriteContactData = new FavoriteContactData();
        int contactType = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
        if (contactEntry != null) {
            int contactId = contactEntry.getContactId();
            if (callData != null) {
                String contactNumber = callData.getCallNumber();
                String deviceId = callData.getDeviceId();
                int listPosition = getContactPosition(deviceId, contactId);
                int childPosition = getChildPosition(contactNumber, listPosition, deviceId);

                ContactEntry selectedFavorite = mPhoneBookPresenter
                        .getContactEntry(listPosition, deviceId);
                if (selectedFavorite != null && childPosition > PhoneHmiConstants.INVALID_POSITION
                        && selectedFavorite.getContactNumbers() != null
                        && selectedFavorite.getContactNumbers().size() > childPosition) {
                    ContactNumber selectedChildPositionItem = selectedFavorite
                            .getContactNumbers().get(childPosition);
                    if (selectedChildPositionItem != null) {
                        contactType = selectedChildPositionItem.getType();
                        contactNumber = selectedChildPositionItem.getNumber();
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Contact type" + contactType);
                        mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_CONTACT_TYPE, contactType);
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " selectedChildPositionItem is null");
                        mLogUtility.warn(PhoneHmiLogIds.CVH_SFS_SELECTED_CHILD_POSITION_ITEM_NULL);
                    }

                } else {
                    mLogUtility.warn(PhoneHmiLogIds.CVH_SFS_SELECTED_FVRT_NULL);
                }
                String displayName = contactEntry.getContactName().getDisplayName();
                favoriteContactData.setDisplayName(displayName == null
                        ? PhoneHmiConstants.EMPTY_CONTACT_NAME : displayName);
                favoriteContactData.setContactId(contactId);
                favoriteContactData.setContactNumber(contactNumber);
                favoriteContactData.setContactType(contactType);
                favoriteContactData.setContactPosition(listPosition);
                String defaultProfileId = PhoneHmiConstants.DEFAULT_PROFILE_ID;
                favoriteContactData.setProfileId(defaultProfileId);
                favoriteContactData.setDeviceId(deviceId);
                updateFavouriteContactDetails(listPosition, childPosition,
                        favoriteContactData, view, deviceId);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_SFS_CALLDATA_NULL);
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " contactEntry is null");
            mLogUtility.warn(PhoneHmiLogIds.CVH_SFS_CONTACT_ENTRY_NULL);
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Method to update the text when transfer button click when single call
     */
    private void updateTransferButtonTextSingleCall() {
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)  {
            //CACDF-44430: Fix for text overlapping
            if (mTextViewAudioTransfer != null
                    && mTextViewContactName != null
                    && mRLayoutSingleAudioTransferred != null
                    && mRlSingleCallContactName != null) {
                if (mTextViewConnectedPhoneStatus != null) {
                    mTextViewConnectedPhoneStatus.setVisibility(View.GONE);
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, " mTextViewConnectedPhoneStatus is null");
                }
                mRlSingleCallContactName.setVisibility(View.GONE);
                mTextViewConnectedCallDuration.setVisibility(View.GONE);
                mTextViewContactName.setVisibility(View.GONE);
                mTextViewAudioTransfer.setVisibility(View.VISIBLE);
                mRLayoutSingleAudioTransferred.setVisibility(View.VISIBLE);
                mTextViewAudioTransfer.setText(PhoneUtilities.getResourceString(
                        mContext,
                        PhoneStringConstants.ActiveCallScreen.AUDIO_TRANSFERRED));
                if (mTextViewTransferStatus != null) {
                    mTextViewTransferStatus.setVisibility(View.VISIBLE);
                    mTextViewTransferStatus.setText(PhoneUtilities.getResourceString(
                            mContext,
                            PhoneStringConstants.ActiveCallScreen.CALL_TRANSFER_TO_PHONE));
                } else {
                    mLogUtility.warn(PhoneHmiLogIds
                            .CALL_VIEW_HANDLER_UPDATE_TNS_BTN_TXT_SINGLE_TRNS_STATUS_VIEW_NULL);
                }
                if (mTextViewContactNumber != null
                        && mRlSingleContactNumber != null
                        && mTextViewTransferStatus != null) {
                    mLogUtility.warn(PhoneHmiLogIds
                            .CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_SINGLE_SUCESS_CONDITION);
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " mTextViewTransferStatus");
                    mRlSingleContactNumber.setVisibility(View.GONE);
                    mTextViewConnectedPhoneInfo.setVisibility(View.GONE);
                    if (mTextViewConnectedPhoneStatus != null) {
                        mTextViewConnectedPhoneStatus.setVisibility(View.GONE);
                    } else {
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, " mTextViewConnectedPhoneStatus is null");
                    }
                    mTextViewContactNumber.setVisibility(View.GONE);
                    mTextViewTransferStatus.setText(PhoneUtilities.getResourceString(
                            mContext,
                            PhoneStringConstants.ActiveCallScreen.AUDIO_TRANSFERRED));
                } else {
                    mLogUtility.warn(PhoneHmiLogIds
                            .CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_VIEWS_NULL);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_SINGLE_TEXT_VIEWS_NULL);
            }
        } else {
            if (mTextViewContactNumber != null && mTextViewTransferStatus != null
                    && mTextViewAudioTransfer != null
                    && mTextViewContactName != null
                    && mRLayoutSingleAudioTransferred != null
                    && mRlSingleCallContactName != null
                    && mRlSingleContactNumber != null) {
                mLogUtility.warn(PhoneHmiLogIds
                        .CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_SINGLE_SUCESS_CONDITION);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " mTextViewTransferStatus");

                mRlSingleContactNumber.setVisibility(View.GONE);

                mTextViewConnectedPhoneInfo.setVisibility(View.GONE);
                mTextViewConnectedPhoneStatus.setVisibility(View.GONE);
                mTextViewConnectedCallDuration.setVisibility(View.GONE);

                mTextViewContactNumber.setVisibility(View.GONE);
                mTextViewTransferStatus.setVisibility(View.VISIBLE);
                mTextViewAudioTransfer.setVisibility(View.VISIBLE);
                mRLayoutSingleAudioTransferred.setVisibility(View.VISIBLE);
                if (mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_KEYPAD)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " CALL_SCREEN_KEYPAD");
                    mTextViewContactName.setVisibility(View.VISIBLE);
                    mRlSingleCallContactName.setVisibility(View.VISIBLE);
                } else {
                    mTextViewContactName.setVisibility(View.GONE);
                    mRlSingleCallContactName.setVisibility(View.GONE);
                }
                mTextViewTransferStatus.setText(PhoneUtilities.getResourceString(
                        mContext,
                        PhoneStringConstants.ActiveCallScreen.CALL_TRANSFER_TO_PHONE));
                mTextViewAudioTransfer.setText(PhoneUtilities.getResourceString(
                        mContext,
                        PhoneStringConstants.ActiveCallScreen.AUDIO_TRANSFERRED));
            } else if (mTextViewContactName != null
                    && mRlSingleCallContactName != null
                    && mCallScreenType == PhoneHmiConstants.CALL_SCREEN_WIDGET
                    && (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P)) {
                //CACDF-87976 Fix for Audio transfered display in single call widget
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " updateTransferButtonTextSingleCall case3");
                mTextViewContactName.setVisibility(View.VISIBLE);
                mRlSingleCallContactName.setVisibility(View.VISIBLE);
                mTextViewContactName.setText(PhoneUtilities.getResourceString(
                        mContext,
                        PhoneStringConstants.ActiveCallScreen.AUDIO_TRANSFERRED));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "updateTransferButtonTextSingleCall views null");
                mLogUtility.warn(PhoneHmiLogIds
                        .CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_SINGLE_TEXT_VIEWS_NULL);
            }
        }
    }

    /**
     * @brief method to set audio transfer text
     */
    private void updateTransferButtonTextMultiCall() {
        TraceLog.entryLog();
        if (mTextViewMultiAudioTransfer != null && mRlContactName != null
                && mTextViewMultiTransferStatus != null) {
            mTxtActiveCallDuration.setVisibility(View.GONE);
            mTxtActiveCallContactName.setVisibility(View.GONE);
            mTxtActiveCallPhoneInfo.setVisibility(View.GONE);
            mRlContactName.setVisibility(View.VISIBLE);
            mTextViewMultiAudioTransfer.setVisibility(View.VISIBLE);
            mTextViewMultiAudioTransfer.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.AUDIO_TRANSFERRED));
            mTextViewMultiTransferStatus.setVisibility(View.VISIBLE);
            mTextViewMultiTransferStatus.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.ActiveCallScreen.CALL_TRANSFER_TO_PHONE));

            if (mTxtActiveCallContactNumber != null) {

                mLogUtility.warn(PhoneHmiLogIds
                        .CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_CALL_SUCESS_CONDITION);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " mTextViewMultiTransferStatus");
                if (mTxtActiveCallStatus != null) {
                    mTxtActiveCallStatus.setVisibility(View.GONE);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds
                            .CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_ACTIVE_CALL_STATUS_VIEW_NULL);
                }
                mTxtActiveCallPhoneInfo.setVisibility(View.GONE);
                mTxtActiveCallContactNumber.setVisibility(View.GONE);

            }  else {
                mLogUtility.warn(PhoneHmiLogIds
                        .CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_CALL_VIEW_NULL);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_CALL_TEXT_VIEWS_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CVH mScreenSize : " + mScreenSize
                + "mCallScreenType : " + mCallScreenType);
        mLogUtility.info(PhoneHmiLogIds.CVH_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_SCREENSIZE, mScreenSize);
        mLogUtility.info(PhoneHmiLogIds.CVH_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_SCREENTYPE, mCallScreenType);
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                    && mTxtActiveCallContactName != null
                    && mTextViewMultiTransferStatus != null
                    && mTxtActiveCallDuration != null) {
                mTextViewMultiTransferStatus.setVisibility(View.VISIBLE);
                mTextViewMultiTransferStatus.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ActiveCallScreen.CALL_TRANSFER_TO_PHONE));
                mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                mTxtActiveCallContactName.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ActiveCallScreen.AUDIO_TRANSFERRED));
                mTxtActiveCallDuration.setVisibility(View.GONE);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.CVH_UPDATE_TRANSFER_BUTTON_TEXT_MULTI_SCREEN_NOT_WIDGET);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.CVH_VARIANT_NOT_SEVEN_OR_TENPOINTONEP);
        }
    }

    /**
     * @brief method to set visibility to multi call
     */
    private void visibilitySetTransferButtonTextMultiCall() {
        TraceLog.entryLog();
        mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_MULTI_CALL);
        if (mTextViewMultiAudioTransfer != null && mRlContactName != null
                && mTextViewMultiTransferStatus != null) {
            mTextViewMultiAudioTransfer.setVisibility(View.GONE);
            mTextViewMultiTransferStatus.setVisibility(View.GONE);
            mTxtActiveCallDuration.setVisibility(View.VISIBLE);
            mRlContactName.setVisibility(View.VISIBLE);
            mTxtActiveCallPhoneInfo.setVisibility(View.VISIBLE);
            if (mTxtActiveCallContactName != null) {
                mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                if (mActiveCallData != null) {
                    String phoneContactName = mActiveCallData.getContactName();
                    String contactName = PhoneUtilities.getContactNameFromRegion(
                            mMarketType, phoneContactName);
                    if (contactName != null && !contactName.isEmpty()) {
                        mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                    } else {
                        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                            mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                        } else {
                            mTxtActiveCallContactName.setVisibility(View.GONE);
                            mRlContactName.setVisibility(View.GONE);
                        }
                    }
                    if (mTxtActiveCallContactNumber != null) {
                        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                            mTextViewMultiTransferStatus.setVisibility(View.GONE);
                            mTxtActiveCallContactNumber.setVisibility(View.GONE);
                            mTxtActiveCallDuration.setVisibility(View.VISIBLE);
                            if (mActiveCallData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                                mTxtActiveCallStatus.setVisibility(View.GONE);
                            } else {
                                mTxtActiveCallStatus.setVisibility(View.VISIBLE);
                            }
                        } else {
                            mTxtActiveCallStatus.setVisibility(View.VISIBLE);
                            mTxtActiveCallContactNumber.setVisibility(View.VISIBLE);
                        }
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds
                                .CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_MULTI_CALL_VIEW_NULL);
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_MTXTACTIVECALLCONTACTNAME_NULL);
            }
        } else {
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                if (mCallScreenType != null && mCallScreenType.equals(PhoneHmiConstants.CALL_SCREEN_WIDGET)
                        && mTxtActiveCallContactName != null
                        && mTextViewMultiTransferStatus != null
                        && mTxtActiveCallDuration != null) {
                    mTxtActiveCallContactName.setVisibility(View.VISIBLE);
                    mTextViewMultiTransferStatus.setVisibility(View.GONE);
                    mTxtActiveCallDuration.setVisibility(View.VISIBLE);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to set visibility to single call
     */
    private void visibilitySetTransferButtonTextSingleCall() {
        mLogUtility.warn(PhoneHmiLogIds
                .CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_SINGLE_CALL);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            if (mTextViewAudioTransfer != null
                    && mTextViewContactName != null
                    && mRLayoutSingleAudioTransferred != null
                    && mRlSingleCallContactName != null) {

                mRlSingleCallContactName.setVisibility(View.VISIBLE);
                mTextViewConnectedCallDuration.setVisibility(View.VISIBLE);
                mTextViewContactName.setVisibility(View.VISIBLE);
                mTextViewAudioTransfer.setVisibility(View.GONE);
                mRLayoutSingleAudioTransferred.setVisibility(View.GONE);
                if (mCallData != null) {
                    String phoneContactName = mCallData.getContactName();
                    String contactName = PhoneUtilities.getContactNameFromRegion(
                            mMarketType, phoneContactName);
                    if (contactName != null && !contactName.isEmpty()) {
                        mRlSingleCallContactName.setVisibility(View.VISIBLE);
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds
                            .CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_SINGLE_CALL_CALL_DATA_NULL);
                }

                if (mTextViewTransferStatus != null) {
                    mTextViewTransferStatus.setVisibility(View.GONE);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds
                            .CALL_VIEW_HANDLER_VISIBILITY_SET_TRNS_STATUS_VIEW_NULL);
                }
                if (mTextViewContactNumber != null
                        && mRlSingleContactNumber != null) {
                    mRlSingleContactNumber.setVisibility(View.VISIBLE);
                    mTextViewConnectedPhoneInfo.setVisibility(View.VISIBLE);
                    mTextViewConnectedPhoneStatus.setVisibility(View.VISIBLE);
                    mTextViewConnectedCallDuration.setVisibility(View.VISIBLE);
                    mTextViewContactNumber.setVisibility(View.VISIBLE);
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds
                        .CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_SINGLE_CALL_CALL_DATA_NULL);
            }
            setCallingVisibility();
        } else {
            if (mTextViewContactNumber != null && mTextViewTransferStatus != null
                    && mTextViewAudioTransfer != null
                    && mTextViewContactName != null
                    && mRLayoutSingleAudioTransferred != null
                    && mRlSingleCallContactName != null
                    && mRlSingleContactNumber != null) {
                mTextViewAudioTransfer.setVisibility(View.GONE);
                mTextViewTransferStatus.setVisibility(View.GONE);
                mRLayoutSingleAudioTransferred.setVisibility(View.GONE);
                mRlSingleContactNumber.setVisibility(View.VISIBLE);
                mTextViewConnectedPhoneInfo.setVisibility(View.VISIBLE);
                mTextViewConnectedPhoneStatus.setVisibility(View.VISIBLE);
                mTextViewConnectedCallDuration.setVisibility(View.VISIBLE);
                mTextViewContactNumber.setVisibility(View.VISIBLE);
                mTextViewContactName.setVisibility(View.VISIBLE);
                if (mCallData != null) {
                    String phoneContactName = mCallData.getContactName();
                    String contactName = PhoneUtilities.getContactNameFromRegion(
                            mMarketType, phoneContactName);
                    if (contactName != null && !contactName.isEmpty()) {
                        mRlSingleCallContactName.setVisibility(View.VISIBLE);
                    }
                } else {
                    mLogUtility.warn(PhoneHmiLogIds
                            .CALL_VIEW_HANDLER_VISIBILITY_SET_TRANSFER_BUTTON_TEXT_SINGLE_CALL_CALL_DATA_NULL);
                }
            }
        }
    }

    /**
     * @brief Method to set the visibility of calling.
     */
    private void setCallingVisibility() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds
                .CALL_VIEW_HANDLER_SET_CALLING_VISIBILITY_TEXT);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " setCallingVisibility Entry");
        if (mTextViewConnectedPhoneStatus != null && mCallData != null
                && mCallData.getCallStatus() == CallData.CALL_STATE_DIALING) {
            mTextViewConnectedPhoneStatus.setVisibility(View.VISIBLE);
            mTextViewConnectedPhoneStatus.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.CallScreen.CALLING_SCREEN));
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .CALL_VIEW_HANDLER_SET_CALLING_VISIBILITY_TEXT_SINGLE_CALL_CALL_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class implements the Runnable interface for audio status check.
     */
    public void audioTransfer() {
        TraceLog.entryLog();
        if (mAudioTimeHandler != null) {
            mAudioTimeHandler.removeCallbacks(mRunnable);
        } else {
            mAudioTimeHandler = new Handler();
        }
        mRunnable = new AudioTransferDuration();
        mAudioTimeHandler.postDelayed(mRunnable,
                PhoneHmiConstants.CALL_TRANSFER_TIMEOUT);
        TraceLog.exitLog();
    }



    /**
     * @brief Class implements the Runnable interface audio task on time delay.
     */
    private class AudioTransferDuration implements Runnable {

        /**
         * @brief Over ride method to execute call audio task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            int audioState;
            if (mCallData != null) {
                audioState = mCallDetailsPresenter.getAudioState(mCallData.getDeviceId());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "runnable audio state" + audioState);
                mLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_RUN_AUDIO_STATE, audioState);
                callAudioTransferStatusChanged(mCallData.getDeviceId(), audioState);
                TraceLog.exitLog();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Calldata NULL");
            }
        }
    }

    /**
     * @brief Method to check the current call is car play call or not.
     * @return boolean : true if car play call.
     */
    public boolean isCarPlayCall() {
        TraceLog.entryLog();
        boolean carPlayCall = false;
        if (mCallData != null && mCallData.getIsCarPlayCall()) {
            carPlayCall = true;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " isCarPlayCall " + carPlayCall);
        mLogUtility.info(PhoneHmiLogIds.PH_CVH_CARPLAY_CALL, carPlayCall);
        TraceLog.exitLog();
        return carPlayCall;
    }

    /**
     * @breif This method is to set emergency numbers when list is changed.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    public void setEmergencyNumbers(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (emergencyNumbers != null) {
            mEmergencyNumbers = new ArrayList<>(emergencyNumbers);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CallViewHandler emergencyNumbers is null");
            mLogUtility.warn(PhoneHmiLogIds.CALL_VIEW_HANDLER_SET_EMERGENCY_NUMBER_NULL);
        }
        TraceLog.exitLog();
    }

}

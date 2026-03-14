/**
 * @file      SingleCallWidgetFragment.java
 * @brief     This class is a fragment class used to handle the single call process in phone widget.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.ToggleButton;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.phone.PhoneFavoriteWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.PhoneRecentWidgetFragment;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.CallViewHandler;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief This class is a fragment class used to handle the single call process in phone widget.
 */
public class SingleCallWidgetFragment extends MeaaFragment implements  View.OnTouchListener,
        View.OnClickListener {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Ui components
     */
    private TextView mTextViewContactName;
    private TextView mTextViewConnectedCallDuration;
    private RelativeLayout mRelativeLayoutButtonEndCall;
    private RelativeLayout mLinearLytSingleCall;
    private Button mTgBtnJoin;
    private Button mTgBtnSwap;
    private Button mButtonCallHold;
    private ToggleButton mTgBtnCallTransfer;
    private ToggleButton mTgBtnCallMute;
    private ImageView mContcatImage;
    private TextView mTextViewTransferStatus;
    private TextView mTextViewAudioTransfer;
    private RelativeLayout mRLayoutSingleAudioTransferred;
    private TextView mTextViewConnectedPhoneStatus;
    private FrameLayout mBlankLayout;
    private RelativeLayout mTgBtnCallMuteLayout;
    private RelativeLayout mTgBtnCallHoldLayout;
    private RelativeLayout mTgBtnCallJoinLayout;
    private RelativeLayout mTgBtnCallSwapLayout;
    private RelativeLayout mTgBtnTransferLayout;
    private RelativeLayout mContactImageLayout;


    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * List to store the Call details
     */
    private List<CallData> mCallDataList = null;

    /**
     * Instance of class which handles view actions.
     */
    private CallViewHandler mCallViewHandler;

    /**
     * Instance of audio state.
     */
    private int mAudioState;


    /**
     * Instance of CallBackgroundActiveListener.
     */
    private CallBackgroundActiveListener mCallBackgroundActiveListener;

    /**
     * Instance of integer to store parent width
     */
    private int mParentWidth;

    /**
     * Instance of integer to store parent height
     */
    private int mParentHeight;

    /**
     * Instance of Handler.
     */
    private Handler mHandler;

    /**
     * Runnable instance to implement start handler
     */
    private Runnable mRunnable;

    /**
     * Instance of PhoneBook presenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * @brief Default constructor.
     */
    public SingleCallWidgetFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                SingleCallWidgetFragment.class.getSimpleName());
    }

    /**
     * @brief Overridden method invoked when fragment created.
     * @param savedInstance : Bundle instance
     */
    @Override
    public void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mHandler = new Handler();
        mRunnable = new TimerSingleWidgetOnStart();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        Context context = getContext();
        if (context != null) {
            mCallViewHandler = new CallViewHandler(context);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SINGLE_CALL_WIDGET_FRAGMENT_CONTEXT_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "SingleCallWidget onCreate context null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method invoked when fragment destroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        mCallViewHandler = null;
        if (mHandler != null && mRunnable != null) {
            mHandler.removeCallbacks(mRunnable);
        }
        mHandler = null;
        mRunnable = null;
        mCallDetailsPresenter = null;
        mPhoneBookPresenter = null;
    }

    /**
     * @brief Method invoked when fragment view is created.
     * @param inflater :           LayoutInflater object that can be used to inflate any views in the
     *                            fragment
     * @param container :          Contains the view to be attached
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        setActiveStatus(true);
        View view = null;
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof PhoneRecentWidgetFragment) {
            mParentHeight = ((PhoneRecentWidgetFragment) parentFragment).getParentHeight();
            mParentWidth = ((PhoneRecentWidgetFragment) parentFragment).getParentWidth();
        } else if (parentFragment instanceof PhoneFavoriteWidgetFragment) {
            mParentHeight = ((PhoneFavoriteWidgetFragment) parentFragment).getParentHeight();
            mParentWidth = ((PhoneFavoriteWidgetFragment) parentFragment).getParentWidth();
        } else {
            // Do nothing
        }
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_SINGLE_CALL_SET_WIDTH_HEIGHT,
                new Integer[]{mParentWidth, mParentHeight});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SCWF Width, Height : " + mParentWidth + ", " + mParentHeight);
        if (PhoneUtilities.isTenPointOneLVariant(getActivity())
                && (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
            view = inflater.inflate(R.layout.fragment_widget_single_call_one_forth, container, false);
            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_SINGLE_CALL_25_25_WIGDET, mParentWidth);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "25*25 widget is displayed :" + mParentHeight);
        } else {
            view = inflater.inflate(R.layout.fragment_widget_single_call, container, false);
            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_SINGLE_CALL_50_50_WIGDET, mParentWidth);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "50*50 widget is displayed :" + mParentWidth);
        }
        initViews(view);
        mCallViewHandler.updateScreen(PhoneHmiConstants.CALL_SCREEN_WIDGET);
        getCallerImage();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        setActiveStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        mFragmentLog.logOnStart();
        // CACDF-64112 : part of phoneHMI optimization
        // implement a runnable interface for onstart
        if (mHandler == null) {
            mHandler = new Handler();
        }
        if (mRunnable == null) {
            mRunnable = new TimerSingleWidgetOnStart();
        }
        mHandler.postDelayed(mRunnable,
                PhoneHmiConstants.PHONE_ON_START_TIMEOUT);
        TraceLog.exitLog();
    }

    @Override
    public void onStop() {
        TraceLog.entryLog();
        super.onStop();
        mFragmentLog.logOnStop();
        if (mHandler != null) {
            mHandler.removeCallbacks(mRunnable);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method invoked on resume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mFragmentLog.logOnResume();
        Drawable drawable;
        Context context = getContext();
        if (context != null && PhoneUtilities.isEightPointFourOrTenPointOneVariant(context)) {
            drawable = PhoneUtilities.getDrawableResource(context,
                    PhoneDrawableConstants.Selector.WIDGET_SELECTOR_JOIN_CALL_8_4);
            mTgBtnJoin.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                    drawable, null, null);
            mTgBtnJoin.setText(PhoneUtilities.getResourceString(context,
                    PhoneStringConstants.MultiCallScreen.CALL_FEATURE_JOIN));
            drawable = PhoneUtilities.getDrawableResource(context,
                    PhoneDrawableConstants.Selector.WIDGET_SELECTOR_SWAP_CALL_8_4);
            mTgBtnSwap.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                    drawable, null, null);
            mTgBtnSwap.setText(PhoneUtilities.getResourceString(context,
                    PhoneStringConstants.MultiCallScreen.CALL_FEATURE_SWAP));
            drawable = PhoneUtilities.getDrawableResource(context,
                    PhoneDrawableConstants.Selector.WIDGET_SELECTOR_MUTE_8_4);
            mTgBtnCallMute.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null, null);
            drawable = PhoneUtilities.getDrawableResource(context,
                    PhoneDrawableConstants.Selector.WIDGET_SELECTOR_TRANSFER_TO_PHONE_8_4);
            mTgBtnCallTransfer.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable,
                    null, null);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "SCWFragment onResume context null");
        }
        if (mPhoneBookPresenter != null && mCallViewHandler != null) {
            List<String> emergencyNumbers = mPhoneBookPresenter.getEmergencyNumbers();
            mCallViewHandler.setEmergencyNumbers(emergencyNumbers);
        }
        if (context != null
                && PhoneUtilities.isEightPointFourOrTenPointOneVariant(context)) {
            if (mTextViewContactName != null) {
                mTextViewContactName.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_widget_fg_text_color_1));
            }
            if (mTgBtnJoin != null && mTgBtnCallJoinLayout != null) {
                mTgBtnJoin.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
                mTgBtnCallJoinLayout.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mTgBtnSwap != null && mTgBtnCallSwapLayout != null) {
                mTgBtnSwap.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
                mTgBtnCallSwapLayout.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mTgBtnCallMute != null && mTgBtnCallMuteLayout != null) {
                mTgBtnCallMute.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
                mTgBtnCallMuteLayout.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mButtonCallHold != null && mTgBtnCallHoldLayout != null) {
                mButtonCallHold.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
                mTgBtnCallHoldLayout.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
                if (mAudioState == PhoneHmiConstants.STATE_AUDIO_DISCONNECTED) {
                    Float disableAlpha = PhoneUtilities.getFloatFromId(context,
                            R.dimen.fragment_single_call_alpha_value);
                    mButtonCallHold.setAlpha(disableAlpha);
                } else {
                    Float enableAlpha = PhoneUtilities.getFloatFromId(context,
                            R.dimen.fragment_single_call_alpha_full_value);
                    mButtonCallHold.setAlpha(enableAlpha);
                }
            }
            if (mTgBtnCallTransfer != null && mTgBtnTransferLayout != null) {
                mTgBtnCallTransfer.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
                mTgBtnTransferLayout.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mContactImageLayout != null) {
                mContactImageLayout.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.color.color_master_background_contact_avatar));
            }
            if (mTextViewAudioTransfer != null) {
                mTextViewAudioTransfer.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Either context is null or screen is not eight point four");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for setting CallBackgroundActiveListener
     * @param mCallBackgroundActiveListener : Instance of CallBackgroundActiveListener
     */
    public void setmCallBackgroundActiveListener(CallBackgroundActiveListener mCallBackgroundActiveListener) {
        this.mCallBackgroundActiveListener = mCallBackgroundActiveListener;
    }

    /**
     * @brief Method to handle touch events.
     * @param view : Instance of View
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        boolean enableOnClick = false;
        if (mCallViewHandler != null && mCallViewHandler.isCarPlayCall()) {
            enableOnClick = true;
            if (view != null) {
                int id = view.getId();
                if (id == R.id.relative_layout_button_widget_end_call) {
                    mCallViewHandler.actionEndCallWidget(view, event);

                } else if (id == R.id.toggle_button_widget_mute) {
                    mCallViewHandler.actionMuteCallWidget(view, event);

                } else if (id == R.id.toggle_button_widget_transfer_to_phone) {
                    mCallViewHandler.actionTransferToPhone();

                } else if (id == R.id.button_widget_hold) {
                    mCallViewHandler.actionHoldCallWidget(view, event);

                } else if (id == R.id.linear_layout_widget_caller_information) {
                    mCallViewHandler.actionUnHoldOnCallerInfoClickWidget(view, event);

                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled button");
                    mLogUtility.warn(PhoneHmiLogIds.SINGLE_CALL_WIDGET_FRAGMENT_INVALID_VIEW, view.getId());
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SCWF_ONTOUCH_MCALLVIEWHANDLER_NULL);
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "carPlayCall " + enableOnClick);
        return enableOnClick;
    }

    /**
     * @brief Method to handle click events.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();

        if (mCallViewHandler != null) {
            if (view != null) {
                int id = view.getId();
                if (id == R.id.relative_layout_button_widget_end_call) {
                    mCallViewHandler.actionEndCall();

                } else if (id == R.id.toggle_button_widget_mute) {
                    mCallViewHandler.actionMultiCallMute();

                } else if (id == R.id.toggle_button_widget_transfer_to_phone) {
                    mCallViewHandler.actionTransferToPhone();

                } else if (id == R.id.button_widget_hold) {
                    mCallViewHandler.actionHold();

                } else if (id == R.id.linear_layout_widget_caller_information) {
                    mCallViewHandler.unHoldOnCallerInfoClick();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled button");
                    mLogUtility.warn(PhoneHmiLogIds.SINGLE_CALL_WIDGET_FRAGMENT_INVALID_VIEW, view.getId());
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "view is null");
                mLogUtility.warn(PhoneHmiLogIds.SCWF_OC_VIEW_NULL);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SCWF_ONCLICK_MCALLVIEWHANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update call duration after formatting the duration.
     * @param callId   : Contains the active call Id
     * @param duration : Contains the call duration in milli second
     */
    public void updateCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        Context context = getContext();
        if (context != null
                && !PhoneUtilities.isEightPointFourOrTenPointOneVariant(context)) {
            mTextViewConnectedCallDuration.setText(PhoneUtilities.getResourceString(context,
                    PhoneStringConstants.ActiveCallScreen.CALL_TRANSFER_TO_PHONE));
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updatecallduration context null");
            mLogUtility.warn(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_MCONTEXT_NULL);
        }
        if (mCallViewHandler != null) {
            mCallViewHandler.updateCallDuration(callId, duration);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "updatecallduration callviewhandler null");
            mLogUtility.warn(PhoneHmiLogIds.SCWF_UPDATECALLDURATION_MCALLVIEWHANDLER_NULL);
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
        mAudioState = state;
        if (mCallViewHandler != null) {
            mCallViewHandler.callAudioTransferStatusChanged(deviceId, state);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SCWF_UPDATEAUDIOSTATE_MCALLVIEWHANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check and update the mute status of active call.
     *
     */
    public void checkMuteStatus() {
        TraceLog.entryLog();
        mCallViewHandler.checkMuteStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to initialize UI Components.
     * @param view : View object for the fragment's UI.
     */
    private void initViews(View view) {
        TraceLog.entryLog();
        if (view != null) {
            Drawable drawable;
            mTextViewContactName = view.findViewById(R.id.text_view_widget_contact_name);
            mTextViewConnectedCallDuration = view.findViewById(R.id
                    .text_view_widget_connected_call_duration);
            mRelativeLayoutButtonEndCall = view.findViewById(R.id.relative_layout_button_widget_end_call);
            mRelativeLayoutButtonEndCall.setOnTouchListener(this);
            mRelativeLayoutButtonEndCall.setOnClickListener(this);
            mTgBtnCallTransfer = view.findViewById(R.id.toggle_button_widget_transfer_to_phone);
            mTgBtnCallTransfer.setOnTouchListener(this);
            mTgBtnCallTransfer.setOnClickListener(this);
            mButtonCallHold = view.findViewById(R.id.button_widget_hold);
            mButtonCallHold.setOnTouchListener(this);
            mButtonCallHold.setOnClickListener(this);
            mTgBtnCallMuteLayout = view.findViewById(R.id.relative_layout_button_widget_mute);
            mTgBtnCallHoldLayout = view.findViewById(R.id.relative_layout_widget_hold);
            mTgBtnCallJoinLayout = view.findViewById(R.id.relative_layout_button_widget_join);
            mTgBtnCallSwapLayout = view.findViewById(R.id.relative_layout_button_widget_swap);
            mTgBtnTransferLayout = view.findViewById(R.id.relative_layout_button_widget_transfer_to_phone);
            mContactImageLayout = view.findViewById(R.id.relative_layout_contact_image_holder);
            mTgBtnCallMuteLayout.setOnClickListener(this);
            mTgBtnCallMute = view.findViewById(R.id.toggle_button_widget_mute);
            mTgBtnCallMute.setOnTouchListener(this);
            mTgBtnCallMute.setOnClickListener(this);
            mLinearLytSingleCall = view.findViewById(R.id.linear_layout_widget_single_call);
            Context context = getContext();
            TextView textCurrentCall = view.findViewById(R.id.text_view_widget_current_call);
            textCurrentCall.setText(PhoneUtilities.getResourceString(context,
                    PhoneStringConstants.TabHeading.CURRENT_CALL));
            LinearLayout linearLytCallerInfo = view.findViewById(R.id.linear_layout_widget_caller_information);
            if (context != null && PhoneUtilities.isEightPointFourOrTenPointOneVariant(context)) {
                mTextViewTransferStatus = view.findViewById(R.id.text_view_transfer_phone_status);
                mTextViewAudioTransfer = view.findViewById(R.id.text_view_audio_transfer);
                mRLayoutSingleAudioTransferred = view.findViewById(R.id.relative_layout__audio_transfer);
                mTextViewConnectedPhoneStatus = view.findViewById(R.id
                        .text_view_connected_phone_status);
                mTgBtnJoin = view.findViewById(R.id.image_button_widget_join);
                mTgBtnSwap = view.findViewById(R.id.image_button_widget_swap);
                Float disableAlpha = PhoneUtilities.getFloatFromId(context,
                        R.dimen.fragment_single_call_alpha_value);
                mTgBtnJoin.setAlpha(disableAlpha);
                mTgBtnSwap.setAlpha(disableAlpha);
                mTgBtnCallJoinLayout.setEnabled(false);
                mTgBtnCallSwapLayout.setEnabled(false);
                mContcatImage = view.findViewById(R.id.image_view_contact_image);
                TextView textEndCall = view.findViewById(R.id.text_view_widget_end_call);
                textEndCall.setText(PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.PhoneWidget.WIDGET_END_CALL));
                drawable = PhoneUtilities.getDrawableResource(context,
                        PhoneDrawableConstants.Selector.WIDGET_SELECTOR_JOIN_CALL_8_4);
                mTgBtnJoin.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                        drawable, null, null);
                mTgBtnJoin.setText(PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.MultiCallScreen.CALL_FEATURE_JOIN));
                drawable = PhoneUtilities.getDrawableResource(context,
                        PhoneDrawableConstants.Selector.WIDGET_SELECTOR_SWAP_CALL_8_4);
                mTgBtnSwap.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                        drawable, null, null);
                mTgBtnSwap.setText(PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.MultiCallScreen.CALL_FEATURE_SWAP));
            }
            RelativeLayout relativeLytContactName = view.findViewById(R.id.relative_layout_contact_name);
            View callDurationView = view.findViewById(R.id.call_duration_view);
            FrameLayout singleCallOverLay = view.findViewById(R.id.incoming_single_call_overlay);
            linearLytCallerInfo.setOnTouchListener(this);
            linearLytCallerInfo.setOnClickListener(this);
            if (mCallViewHandler != null) {
                if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(context)) {
                    mCallViewHandler.setViewsForSingleCall(null,
                            mTextViewConnectedPhoneStatus, mTextViewContactName, null,
                            mTextViewConnectedCallDuration, mRelativeLayoutButtonEndCall, mTgBtnCallTransfer,
                            mTgBtnCallMute, mButtonCallHold, linearLytCallerInfo,
                            null, relativeLytContactName, null,
                            callDurationView, singleCallOverLay,
                            mTextViewTransferStatus, mTextViewAudioTransfer, mRLayoutSingleAudioTransferred,
                            mTgBtnCallMuteLayout, null, mTgBtnCallHoldLayout);
                } else {
                    mCallViewHandler.setViewsForSingleCall(null,
                            null, mTextViewContactName, null,
                            mTextViewConnectedCallDuration, mRelativeLayoutButtonEndCall, mTgBtnCallTransfer,
                            mTgBtnCallMute, mButtonCallHold, linearLytCallerInfo,
                            null, relativeLytContactName, null,
                            callDurationView, singleCallOverLay,
                            null, null, null,
                            mTgBtnCallMuteLayout, null, mTgBtnCallHoldLayout);
                }
                // CACDF-107176 : Blank layout will be shown only for 10.1L variant.
                // Because, only in 10.1L, the layout reload/UI glitch happens when drag & drop happens
                if (PhoneUtilities.isTenPointOneLVariant(context)) {
                    mBlankLayout = view.findViewById(R.id.blank_layout);
                    hideView();
                }
                mCallViewHandler.setCallData(mCallDataList);
                mCallViewHandler.setSingleCallViewDetails(PhoneHmiConstants.CALL_SCREEN_WIDGET);
                if (mCallDetailsPresenter != null) {
                    List<CallData> callDataList = mCallDetailsPresenter.getAllCurrentCalls();
                    if (callDataList != null) {
                        mCallViewHandler.setSingleCallScreenOverlay(callDataList);
                    } else {
                        mLogUtility.warn(PhoneHmiLogIds.SCWF_IV_GET_ALL_CURRENT_CALLS_NULL);
                    }
                }
            } else {
                mLogUtility.warn(PhoneHmiLogIds.SCWF_IV_GET_ALL_CRRNT_CALLS_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "view is null");
            mLogUtility.warn(PhoneHmiLogIds.SCWF_IV_VIEW_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    private void hideView() {
        //CACAQ-9640
        if (mParentWidth == PhoneHmiConstants.CONSTANT_ZERO) {
            //all views are hidden
            mLogUtility.info(PhoneHmiLogIds.PHONE_WIDGET_SINGLE_CALL_HIDE_VIEW_BALANK_VISIBLE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mParentWidth zero views hidden ");
            mBlankLayout.setVisibility(View.VISIBLE);
        } else {
            //Single Call View visible
            mLogUtility.info(PhoneHmiLogIds.PHONE_WIDGET_SINGLE_CALL_HIDE_VIEW_BALANK_GONE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mParentWidth available views shown ");
            mBlankLayout.setVisibility(View.GONE);
        }
    }

    /**
     * @brief get function for screen active status
     * @return boolean : screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive : " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_WIDGET_FRAGMENT_GET_STATUS, mIsActive);
        return mIsActive;
    }

    /**
     * @brief sets screen active status
     * @param isActive : screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SCWF setActive : " + isActive);
        mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_WIDGET_FRAGMENT_SET_STATUS, isActive);
        this.mIsActive = isActive;
        if (mCallViewHandler != null) {
            mCallViewHandler.setActiveStatus(isActive);
        }
    }

    /**
     * @brief hide the screen background on caller image
     */
    public void hideBackgroundForLayout() {
        if (mLinearLytSingleCall != null) {
            mLinearLytSingleCall.setBackground(null);
        }
    }

    /**
     * @brief hide the screen background on layout change
     */
    public void hideComponenets() {
        if (mRelativeLayoutButtonEndCall != null
                && mTextViewContactName != null
                && mTextViewConnectedCallDuration != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hiding componenets after call");
            //mLinearLytSingleCall.setVisibility(View.GONE);
            mRelativeLayoutButtonEndCall.setVisibility(View.GONE);
            mTextViewContactName.setVisibility(View.GONE);
            mTextViewConnectedCallDuration.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method used to update the call details to the UI components.
     * @param callData : Contains the call detail list
     */
    public void setCallData(List<CallData> callData) {
        TraceLog.entryLog();
        this.mCallDataList = new ArrayList<>(callData);
        if (mCallViewHandler == null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SingleCallWidget setcalldata mCallViewHandler is null");
            mLogUtility.warn(PhoneHmiLogIds.SINGLECALLWIDGETFRAGMENT_SETCALLDATA_MCALLVIEWHANDLER_NULL);
            Context context = getContext();
            if (context != null) {
                mCallViewHandler = new CallViewHandler(context);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SingleCallWidget setcalldata context is null");
                mLogUtility.warn(PhoneHmiLogIds.SINGLECALLWIDGETFRAGMENT_SETCALLDATA_CONTEXT_NULL);
            }
        }
        if (mCallViewHandler != null) {
            mCallViewHandler.setCallData(callData);
            if (mCallDetailsPresenter == null) {
                mCallDetailsPresenter = CallDetailsPresenter.getInstance();
            }
            List<CallData> allCurrentCallsList = mCallDetailsPresenter.getAllCurrentCalls();
            if (allCurrentCallsList != null) {
                mCallViewHandler.setSingleCallScreenOverlay(allCurrentCallsList);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.SCWF_SCD_GET_ALL_CRRNT_CALLS_NULL);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to refresh the call details to the UI components.
     */
    public void refreshScreen() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsActive : " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_WIDGET_FRAGMENT_STATUS, mIsActive);
        if (mIsActive && mCallViewHandler != null) {
            mCallViewHandler.updateScreen(PhoneHmiConstants.CALL_SCREEN_WIDGET);
            getCallerImage();
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get caller image for setting background
     */
    public void getCallerImage() {
        TraceLog.entryLog();
        Bitmap bitmap = null;
        if (mCallDataList != null && !mCallDataList.isEmpty()) {
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < mCallDataList.size(); i++) {
                CallData callData = mCallDataList.get(i);
                if (callData != null && !callData.getIsConference() && mCallViewHandler != null) {
                    if (callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                            || callData.getCallStatus() == CallData.CALL_STATE_DIALING
                            || callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        if (callData.getCallNumber() != null && !(callData.getCallNumber().isEmpty())) {
                            bitmap = mCallViewHandler.getCallerImageForCall(callData);
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call number is empty");
                            mLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_WIDGET_FRAGMENT_NUMBER,
                                    "Call number is empty");
                        }
                        break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallData is null");
                    mLogUtility.warn(PhoneHmiLogIds.SCWF_GCI_MCALL_DATA_NULL);
                }
            }
            if (mCallBackgroundActiveListener != null) {
                Context context = getContext();
                if (context != null && PhoneUtilities.isEightPointFour(context)) {
                    if (bitmap == null) {
                        int phoneResId = context.getResources().getIdentifier(
                                PhoneDrawableConstants.Popup.IC_PROFILE_56,
                                PhoneStringConstants.RESOURCE_TYPE,
                                PhoneStringConstants.RESOURCE_PACKAGE);
                        mContcatImage.getLayoutParams().width = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImage.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImage.setImageResource(phoneResId);
                    } else {
                        mContcatImage.getLayoutParams().width = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImage.getLayoutParams().height = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImage.setImageBitmap(bitmap);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bitmap is null");
                    }
                } else if (context != null && PhoneUtilities.isTenPointOneLVariant(context)) {
                    if (bitmap == null) {
                        int phoneResId = context.getResources().getIdentifier(
                                PhoneDrawableConstants.Popup.IC_PROFILE_80,
                                PhoneStringConstants.RESOURCE_TYPE,
                                PhoneStringConstants.RESOURCE_PACKAGE);
                        mContcatImage.getLayoutParams().width = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImage.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImage.setImageResource(phoneResId);
                    } else {
                        mContcatImage.getLayoutParams().width = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImage.getLayoutParams().height = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImage.setImageBitmap(bitmap);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bitmap is null");
                    }
                } else {
                    mCallBackgroundActiveListener.displayBackgroundImageSingleCall(bitmap);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallback is null");
                mLogUtility.warn(PhoneHmiLogIds.SCWF_GCI_MCALL_BACK_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null");
            mLogUtility.warn(PhoneHmiLogIds.SCWF_GCI_CALL_DATA_LIST_VALUE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to switch active call information.
     */
    public void switchToUpdateActiveCallInformation() {
        TraceLog.entryLog();
        CallData callData;
        // CACDF-43804 - Crash fix
        if (mCallDataList != null && mCallViewHandler != null) {
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < mCallDataList.size(); i++) {
                callData = mCallDataList.get(i);
                mCallViewHandler.updateActiveCallInformation(callData,
                        PhoneHmiConstants.CALL_SCREEN_WIDGET);
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SINGLECALLWIDGETFRAGMENT_UPDATEATIVECALL_MCALLVIEWHANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    public void callMuteStatusChanged(int micMuteStatus) {
        TraceLog.entryLog();
        if (mCallViewHandler != null) {
            mCallViewHandler.updateCallMuteStatus(micMuteStatus
                    == PhoneHmiConstants.MIC_MUTE_ACTIVE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class implements the Runnable interface for start.
     */
    private class TimerSingleWidgetOnStart implements Runnable {

        /**
         * @brief Over ride method to execute start handler task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            //Transfer button's state is not updated due to delay in creation.
            // So it is updated in onStart life cycle.
            if (mCallViewHandler != null) {
                mCallViewHandler.checkAudioTransferStatus();
                checkMuteStatus();
                mCallViewHandler.checkHoldStatus();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallViewHandler is null");
                mLogUtility.warn(PhoneHmiLogIds.SINGLECALLWIDGETFRAGMENT_ONSTART_MCALLVIEWHANDLER_NULL);
            }
            TraceLog.exitLog();
        }
    }
}

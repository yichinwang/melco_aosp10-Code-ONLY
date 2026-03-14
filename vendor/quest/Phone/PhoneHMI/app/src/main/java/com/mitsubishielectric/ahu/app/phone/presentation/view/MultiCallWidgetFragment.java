/**
 * @file        MultiCallFragment.java
 * @brief       Fragment class used to show multi call screen, SID:Two_Active_Call_Widget
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.annotation.Nullable;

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
import com.mitsubishielectric.ahu.app.phone.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;

import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class is a fragment class used to handle the multi call process.
 */
public class MultiCallWidgetFragment extends MeaaFragment implements View.OnClickListener,
        IDeviceDetailsView {
    /**
     * Ui components
     */
    private ToggleButton mTgBtnCallJoin;
    private ImageView mContcatImage;
    private ImageView mContcatImageSecond;
    private TextView mPhoneHoldCallInfo;
    private FrameLayout mBlankLayout;
    private ImageView mImgHold;

    private TextView mTxtActiveCallContactName;
    private TextView mTxtActiveCallContactNumber;
    private TextView mTxtHoldCallContactName;
    private TextView mTxtHoldCallContactNumber;
    private TextView mTextHold;
    private RelativeLayout mRelativeTgBtnCallMute;
    private RelativeLayout mRelativeTgBtnCallJoin;
    private RelativeLayout mRelativeTgBtnCallResume;
    private RelativeLayout mRelativeTgBtnTransfer;
    private RelativeLayout mRelativeLayoutContcatImage;
    private RelativeLayout mRelativeLayoutContcatImage2;
    private RelativeLayout mTgBtnHold;
    private ToggleButton mTgBtnCallMute;
    private ToggleButton mTgBtnTransferToPhone;
    private ToggleButton mTgBtnCallResume;

    /**
     * Instance of StatusBarManager.
     */
    private StatusBarManager mStatusBarManager;

    /**
     * Instance of ICallDetailsPresenter.
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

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
     * Instance of CallBackgroundActiveListener.
     */
    private CallBackgroundActiveListener mCallBackgroundActiveListener;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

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
     * @brief Constructor used to set MultiCallWidgetFragment values.
     */
    public MultiCallWidgetFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                MultiCallWidgetFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method invoked when fragment is created
     * @param savedInstanceState : previous saved instance state
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mHandler = new Handler();
        mRunnable = new TimerMultiwidgetOnStart();
        Context context = getContext();
        if (context != null) {
            mCallViewHandler = new CallViewHandler(context);
            mScreenSize = PhoneUtilities.getScreenSize(context);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_CONTEXT_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "MultiCallWidget onCreate context null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method invoked when fragment destroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        mFragmentLog.logOnDestroy();
        mCallViewHandler = null;
        if (mHandler != null && mRunnable != null) {
            mHandler.removeCallbacks(mRunnable);
        }
        mHandler = null;
        mRunnable = null;
        mCallDetailsPresenter = null;
        TraceLog.exitLog();
    }

    /**
     * @param inflater  :           LayoutInflater object that can be used to inflate any views in the
     *                  fragment
     * @param container :          Contains the view to be attached
     * @return View : Return the View for the fragment's UI, or null.
     * @brief Method invoked when fragment view is created.
     */
    @Nullable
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
        mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_MULTI_CALL_SET_WIDTH_HEIGHT,
                new Integer[]{mParentWidth, mParentHeight});
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SCWF Width, Height : "
                + mParentWidth + "," + mParentHeight);
        if (PhoneUtilities.isTenPointOneLVariant(getActivity())
                && (mParentHeight >= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_LOW
                && mParentHeight <= PhoneHmiConstants.WIDGET_ONE_THIRD_HEIGHT_HIGH)) {
            view = inflater.inflate(R.layout.fragment_widget_multi_call_one_fourth, container, false);
            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_MULTI_CALL_25_25_WIGDET, mParentWidth);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "25*25 widget is displayed :" + mParentHeight);
        } else {
            view = inflater.inflate(R.layout.fragment_widget_multi_call, container, false);
            mLogUtility.info(PhoneHmiLogIds.PHONE_HMI_PHONE_WIDGET_MULTI_CALL_50_50_WIGDET, mParentWidth);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "50*50 widget is displayed :" + mParentWidth);
        }
        initViews(view);
        updateCallScreen();
        getCallerImage();
        if (mCallViewHandler != null) {
            mCallViewHandler.checkMuteStatus();
            mCallViewHandler.checkAudioTransferStatus();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "MCWF create mCallViewHandler is null");
        }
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
        if (mTgBtnCallJoin != null) {
            mTgBtnCallJoin.setChecked(false);
        }
        // CACDF-64112 : part of phoneHMI optimization
        // implement a runnable interface for onstart
        if (mHandler == null) {
            mHandler = new Handler();
        }
        if (mRunnable == null) {
            mRunnable = new TimerMultiwidgetOnStart();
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
        if (context != null
                && PhoneUtilities.isEightPointFourOrTenPointOneVariant(context)) {
            if (mTxtActiveCallContactName != null) {
                mTxtActiveCallContactName.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_widget_fg_text_color_1));
            }
            if (mTxtHoldCallContactName != null) {
                mTxtHoldCallContactName.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_widget_fg_text_color_1));
            }
            if (mTxtHoldCallContactNumber != null) {
                mTxtHoldCallContactNumber.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_widget_fg_text_color_2));
            }
            if (mTextHold != null) {
                mTextHold.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
                mTextHold.setSelected(false);
                mTextHold.setEnabled(false);
                Float disableAlpha = PhoneUtilities.getFloatFromId(context,
                        R.dimen.fragment_single_call_alpha_value);
                mTextHold.setAlpha(disableAlpha);
            }
            if (mRelativeTgBtnCallMute != null) {
                mRelativeTgBtnCallMute.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mRelativeTgBtnCallJoin != null) {
                mRelativeTgBtnCallJoin.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mRelativeTgBtnCallResume != null) {
                mRelativeTgBtnCallResume.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mRelativeTgBtnTransfer != null) {
                mRelativeTgBtnTransfer.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mRelativeLayoutContcatImage != null) {
                mRelativeLayoutContcatImage.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.color.color_master_background_contact_avatar));
            }
            if (mRelativeLayoutContcatImage2 != null) {
                mRelativeLayoutContcatImage2.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.color.color_master_background_contact_avatar));
            }
            if (mTgBtnHold != null) {
                mTgBtnHold.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
                mTgBtnHold.setSelected(false);
                mTgBtnHold.setEnabled(false);
            }
            if (mImgHold != null) {
                int phoneResIdActive = context.getResources()
                        .getIdentifier(PhoneDrawableConstants.Selector.WIDGET_IC_CALL_HOLD_DISABLED_32,
                                PhoneStringConstants.RESOURCE_TYPE,
                                PhoneStringConstants.RESOURCE_PACKAGE);

                mImgHold.setImageResource(phoneResIdActive);
            }
            if (mTgBtnCallMute != null) {
                mTgBtnCallMute.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
                drawable = PhoneUtilities.getDrawableResource(context,
                        PhoneDrawableConstants.Selector.WIDGET_SELECTOR_MUTE_8_4);
                mTgBtnCallMute.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable, null, null);
                mTgBtnCallMute.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mTgBtnTransferToPhone != null) {
                mTgBtnTransferToPhone.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
                drawable = PhoneUtilities.getDrawableResource(context,
                        PhoneDrawableConstants.Selector.WIDGET_SELECTOR_TRANSFER_TO_PHONE_8_4);
                mTgBtnTransferToPhone.setCompoundDrawablesRelativeWithIntrinsicBounds(null, drawable,
                        null, null);
                mTgBtnTransferToPhone.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mTgBtnCallJoin != null) {
                mTgBtnCallJoin.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
                drawable = PhoneUtilities.getDrawableResource(context,
                        PhoneDrawableConstants.Selector.WIDGET_SELECTOR_JOIN_CALL_8_4);

                mTgBtnCallJoin.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                        drawable, null, null);
                mTgBtnCallJoin.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }
            if (mTgBtnCallResume != null) {
                mTgBtnCallResume.setTextColor(PhoneUtilities.getResourceColor(getActivity(),
                        hmi.common.resources.R.color.color_phone_widget_grp_bt_fg_text_color_1));
                drawable = PhoneUtilities.getDrawableResource(context,
                        PhoneDrawableConstants.Selector.WIDGET_SELECTOR_SWAP_BTN);
                mTgBtnCallResume.setCompoundDrawablesRelativeWithIntrinsicBounds(null,
                        drawable, null, null);
                mTgBtnCallResume.setBackground(getActivity().getResources()
                        .getDrawable(hmi.common.resources.R.drawable.phone_widget_grp_bt_bg));
            }

        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Either context is null or screen is not eight point four");
        }
    }

    /**
     * @param view : Instance of View
     * @brief Method to handle click events.
     */
    @Override
    public void onClick(View view) {
        if (view != null && mCallViewHandler != null) {
            int id = view.getId();
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {

                if (id == R.id.relative_layout_button_widget_multi_call_end) {
                    mCallViewHandler.actionMultiCallEnd();

                } else if (id == R.id.toggle_button_widget_multi_call_swap_resume) {
                    mCallViewHandler.actionMultiCallSwapResume();

                } else if (id == R.id.toggle_button_widget_multi_call_mute) {
                    mCallViewHandler.actionMultiCallMute();

                } else if (id == R.id.toggle_button_widget_transfer_to_phone) {
                    mCallViewHandler.actionMultiCallTransferPhone();

                } else if (id == R.id.button_widget_hold) {
                    mCallViewHandler.actionHold();

                } else if (id == R.id.toggle_button_widget_multi_call_join_call) {
                    mCallViewHandler.actionMultiCallJoinCallArea();

                } else if (id == R.id.linear_layout_widget_hold_call_area) {
                    mCallViewHandler.actionMultiCallHoldCallArea();

                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled button");
                    mLogUtility.warn(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_ON_CLICK_UNHANDLED_BUTTON,
                            "unhandled button 8.4");
                }

            } else {

                if (id == R.id.relative_layout_button_widget_multi_call_end) {
                    mCallViewHandler.actionMultiCallEnd();

                } else if (id == R.id.toggle_button_widget_multi_call_swap_resume) {
                    mCallViewHandler.actionMultiCallSwapResume();

                } else if (id == R.id.toggle_button_widget_multi_call_mute) {
                    mCallViewHandler.actionMultiCallMute();

                } else if (id == R.id.linear_layout_widget_hold_call_area) {
                    mCallViewHandler.actionMultiCallHoldCallArea();

                } else if (id == R.id.toggle_button_widget_multi_call_join_call) {
                    mCallViewHandler.actionMultiCallJoinCallArea();

                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unhandled button");
                    mLogUtility.warn(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_ON_CLICK_UNHANDLED_BUTTON,
                            "unhandled button 7");
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "view is null");
            mLogUtility.warn(PhoneHmiLogIds.MCWF_OC_VIEW_NULL);
        }
    }

    /**
     * @param mCallBackgroundActiveListener : Instance of CallBackgroundActiveListener
     * @brief Method for setting CallBackgroundActiveListener
     */
    public void setmCallBackgroundActiveListener(CallBackgroundActiveListener mCallBackgroundActiveListener) {
        this.mCallBackgroundActiveListener = mCallBackgroundActiveListener;
    }

    /**
     * @param screenId : screen ID
     * @brief This is an overridden function called to update screen changes
     */
    @Override
    public void onChangeScreen(int screenId) {
        // Do nothing
    }

    /**
     * @param deviceDataList : All found device data list
     * @brief Method to notify device discovery finished.
     */
    @Override
    public void onBluetoothDiscoveryFinished(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @param deviceDataList : found device data list
     * @brief Method to notify device is found.
     */
    @Override
    public void onBluetoothDeviceFound(List<DeviceData> deviceDataList) {
        //Do nothing
    }

    /**
     * @param view : View object for the fragment's UI.
     * @brief Function is used to initialize UI Components.
     */
    private void initViews(View view) {
        TraceLog.entryLog();
        if (view != null) {
            mTxtActiveCallContactName = view.findViewById(R.id.text_view_widget_active_call_contact_name);
            mTxtActiveCallContactNumber = view.findViewById(R.id.text_view_widget_active_call_contact_number);
            TextView txtActiveCallDuration = view.findViewById(R.id.text_view_widget_active_call_call_duration);
            mTxtHoldCallContactName = view.findViewById(R.id.text_view_widget_hold_call_contact_name);
            mTxtHoldCallContactNumber = view.findViewById(R.id.text_view_widget_hold_call_contact_number);
            RelativeLayout relativeLytContactName = view.findViewById(R.id.relative_layout_active_call_contact_name);
            RelativeLayout relativeLytHoldContactName = view.findViewById(R.id.relative_layout_hold_call_contact_name);
            mRelativeTgBtnCallMute = view.findViewById(
                    R.id.relative_layout_button_widget_multi_call_mute);
            mRelativeTgBtnCallJoin = view.findViewById(
                    R.id.relative_layout_button_widget_multi_call_join_call);
            mRelativeTgBtnCallResume = view.findViewById(
                    R.id.relative_layout_button_widget_multi_call_swap_resume);
            TextView textMultiViewTransferStatus = view.findViewById(R.id.text_view_transfer_phone_status);
            mTgBtnCallMute = view.findViewById(R.id.toggle_button_widget_multi_call_mute);
            mTgBtnCallMute.setOnClickListener(this);
            RelativeLayout relativeLayoutBtnEndCall
                    = view.findViewById(R.id.relative_layout_button_widget_multi_call_end);
            relativeLayoutBtnEndCall.setOnClickListener(this);
            mTgBtnCallResume = view.findViewById(R.id.toggle_button_widget_multi_call_swap_resume);
            mTgBtnCallResume.setOnClickListener(this);
            mTgBtnCallJoin = view.findViewById(R.id.toggle_button_widget_multi_call_join_call);
            mTgBtnCallJoin.setOnClickListener(this);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mTgBtnCallJoin.setChecked() " + mTgBtnCallJoin.isChecked());
            View callDurationView = view.findViewById(R.id.call_duration_view);
            FrameLayout multiCallOverLay = view.findViewById(R.id.incoming_multicall_overlay);
            LinearLayout llHoldCallArea = view.findViewById(R.id.linear_layout_widget_hold_call_area);
            llHoldCallArea.setOnClickListener(this);
            Context context = getContext();
            TextView textCurrentCall = view.findViewById(R.id.text_view_widget_multi_call);
            //Changed heading text to current call as per spec.
            textCurrentCall.setText(PhoneUtilities.getResourceString(context,
                    PhoneStringConstants.TabHeading.CURRENT_CALL));
            if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(context)) {
                mTextHold = view.findViewById(R.id.txt_widget_hold);
                mTextHold.setSelected(false);
                mTextHold.setEnabled(false);
                mTgBtnTransferToPhone = view.findViewById(R.id.toggle_button_widget_transfer_to_phone);
                mRelativeTgBtnTransfer = view.findViewById(R.id.relative_layout_button_widget_transfer_to_phone);
                mTgBtnTransferToPhone.setOnClickListener(this);
                mTgBtnHold = view.findViewById(R.id.button_widget_hold);
                mTgBtnHold.setSelected(false);
                mTgBtnHold.setEnabled(false);
                mTgBtnHold.setOnClickListener(this);
                mImgHold = view.findViewById(R.id.img_hold);
                mContcatImage = view.findViewById(R.id.image_view_contact_image);
                mRelativeLayoutContcatImage = view.findViewById(R.id.relative_layout_contact_image_holder);
                mRelativeLayoutContcatImage2 = view.findViewById(R.id.relative_layout_contact_image_holder2);
                mContcatImageSecond = view.findViewById(R.id.image_view_contact_image2);
                TextView textEndCall = view.findViewById(R.id.text_view_widget_end_call);
                TextView phoneHoldCallInfo = view.findViewById(R.id.text_view_hold_phone_info);
                textEndCall.setText(PhoneUtilities.getResourceString(context,
                        PhoneStringConstants.PhoneWidget.WIDGET_END_CALL));
                TextView txtActiveCallPhoneInfo = view.findViewById(R.id.text_view_active_call_info);
                TextView textViewMultiAudioTransfer = view.findViewById(R.id.text_view_multi_audio_transfer);
                if (mCallViewHandler != null) {
                    mCallViewHandler.setViewsForMultiCall(relativeLayoutBtnEndCall, mTgBtnTransferToPhone,
                            mTgBtnCallMute, txtActiveCallPhoneInfo, null,
                            mTxtActiveCallContactName, mTxtActiveCallContactNumber, txtActiveCallDuration,
                            phoneHoldCallInfo, mTxtHoldCallContactName, mTxtHoldCallContactNumber,
                            mTgBtnCallJoin, mTgBtnCallResume, llHoldCallArea, relativeLytContactName,
                            relativeLytHoldContactName, null, callDurationView, multiCallOverLay,
                            textMultiViewTransferStatus, textViewMultiAudioTransfer, null,
                            mRelativeTgBtnCallMute, mRelativeTgBtnCallJoin, mRelativeTgBtnCallResume);
                }
            } else {
                TextView phoneHoldCallInfo = view.findViewById(R.id.phone_textview_on_hold);
                if (mCallViewHandler != null) {
                    mCallViewHandler.setViewsForMultiCall(relativeLayoutBtnEndCall, new ToggleButton(context),
                            mTgBtnCallMute, null, null,
                            mTxtActiveCallContactName, mTxtActiveCallContactNumber, txtActiveCallDuration,
                            phoneHoldCallInfo, mTxtHoldCallContactName, mTxtHoldCallContactNumber,
                            mTgBtnCallJoin, mTgBtnCallResume, llHoldCallArea, relativeLytContactName,
                            relativeLytHoldContactName, null, callDurationView, multiCallOverLay,
                            textMultiViewTransferStatus, null, null,
                            mRelativeTgBtnCallMute, mRelativeTgBtnCallJoin, mRelativeTgBtnCallResume);
                }
            }
            if (PhoneUtilities.isTenPointOneLVariant(context)) {
                mBlankLayout = view.findViewById(R.id.blank_layout);
                hideView();
            }
            if (mCallDetailsPresenter != null && mCallViewHandler != null) {
                mCallViewHandler.setMultiCallViews(PhoneHmiConstants.CALL_SCREEN_WIDGET);
                List<CallData> callDataList = mCallDetailsPresenter.getAllCurrentCalls();
                if (callDataList != null) {
                    mCallViewHandler.setMultiCallScreenOverlay(callDataList);
                } else {
                    mLogUtility.warn(PhoneHmiLogIds.MCWF_IV_GET_ALL_CURRENT_CALLS_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "view is null");
            mLogUtility.warn(PhoneHmiLogIds.MCWF_IV_VIEW_NULL);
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
            mLogUtility.info(PhoneHmiLogIds.PHONE_WIDGET_MULTI_CALL_HIDE_VIEW_BALANK_VISIBLE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mParentWidth zero views hidden ");
            mBlankLayout.setVisibility(View.VISIBLE);
        } else {
            //Multi Call View visible
            mLogUtility.info(PhoneHmiLogIds.PHONE_WIDGET_MULTI_CALL_HIDE_VIEW_BALANK_GONE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mParentWidth available views shown ");
            mBlankLayout.setVisibility(View.GONE);
        }
    }

    /**
     * @return boolean : screen active status
     * @brief get function for screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isActive : " + mIsActive);
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_GET_ACTIVE_STATUS_IS_ACTIVE, mIsActive);
        return mIsActive;
    }

    /**
     * @param isActive : screen active status
     * @brief sets screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "MCWF setActive : " + isActive);
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_SET_ACTIVE_STATUS_IS_ACTIVE, isActive);
        this.mIsActive = isActive;
        if (mCallViewHandler != null) {
            mCallViewHandler.setActiveStatus(isActive);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mCallViewHandler is null");
        }
    }

    /**
     * @param callDataList : Contains the call detail list
     * @brief Method used to store the active call list and update the call details.
     */
    public void setCallData(List<CallData> callDataList) {
        TraceLog.entryLog();
        this.mCallDataList = new ArrayList<>(callDataList);
        if (mCallViewHandler == null) {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "MultiCallWidget setcalldata mCallViewHandler is null");
            mLogUtility.warn(PhoneHmiLogIds.MUTLICALLWIDGETFRAGMENT_SETCALLDATA_MCALLVIEWHANDLER_NULL);
            Context context = getContext();
            if (context != null) {
                mCallViewHandler = new CallViewHandler(context);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "MultiCallWidget setcalldata context is null");
                mLogUtility.warn(PhoneHmiLogIds.MUTLICALLWIDGETFRAGMENT_SETCALLDATA_CONTEXT_NULL);
            }
        }
        if (mCallViewHandler != null) {
            mCallViewHandler.setCallData(callDataList);
            if (mCallDetailsPresenter == null) {
                mCallDetailsPresenter = CallDetailsPresenter.getInstance();
            }
            List<CallData> allCurrentCallsList = mCallDetailsPresenter.getAllCurrentCalls();
            if (allCurrentCallsList != null) {
                mCallViewHandler.setMultiCallScreenOverlay(allCurrentCallsList);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.MCWF_SCD_GET_ALL_CURRENT_CALLS_NULL);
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
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_REFRESH_SCREEN_IS_ACTIVE, mIsActive);
        if (mIsActive) {
            updateCallScreen();
            getCallerImage();
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to update the call details to the UI components.
     */
    private void updateCallScreen() {
        TraceLog.entryLog();
        CallData callData;
        boolean isHoldAreaUpdated = false;
        if (mCallDataList != null && mCallViewHandler != null) {
            for (int i = 0; i < mCallDataList.size(); i++) {
                callData = mCallDataList.get(i);
                if (callData != null) {
                    mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_UPDATE_CALL_SCREEN_CALLDATA,
                            callData.toString());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.toString() " + callData.toString());
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.MULTI_CALL_WDGT_FRAGMNT_UPDT_CALL_SCREEN_PERSNL_DATA,
                            "callNum and callName: " + callData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallId() and callData.getCallNumber()" + callData.callDataValues());
                    switch (callData.getCallStatus()) {
                        case CallData.CALL_STATE_DIALING:
                            mCallViewHandler.updateConnectingCallScreen(callData,
                                    PhoneHmiConstants.CALL_SCREEN_WIDGET);
                            break;

                        case CallData.CALL_STATE_ACTIVE:
                            mCallViewHandler.updateActiveCallScreen(callData,
                                    PhoneHmiConstants.CALL_SCREEN_WIDGET);
                            break;

                        case CallData.CALL_STATE_TERMINATED:
                            isHoldAreaUpdated = true; //Call Terminated information displayed in
                            // Hold area.
                            mCallViewHandler.updateTerminatedCallScreen(callData,
                                    PhoneHmiConstants.CALL_SCREEN_WIDGET);
                            break;

                        case CallData.CALL_STATE_HOLD:
                            isHoldAreaUpdated = true;
                            TraceLog.log("AM", "isHoldAreaUpdated" + isHoldAreaUpdated);
                            mCallViewHandler.updateHoldCallScreen(callData);
                            break;

                        default:
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Default case : "
                                    + callData.getCallStatus());
                            mLogUtility.warn(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_UPDATE_CALL_SCREEN_DEFAULT_CASE,
                                    callData.getCallStatus());
                            break;
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "updateCallScreen CallData is null");
                    mLogUtility.warn(PhoneHmiLogIds.MCWF_UCS_CALL_DATA_NULL);
                }
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Is hold call Available: "
                    + isHoldAreaUpdated);
            mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_UPDATE_CALL_SCREEN_IS_HOLD_CALL_AVILABLE,
                    isHoldAreaUpdated);
            if (!isHoldAreaUpdated) {
                mCallViewHandler.updateHoldAreaWithActiveCallInfo(PhoneHmiConstants.CALL_SCREEN_WIDGET);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null");
            mLogUtility.warn(PhoneHmiLogIds.MCWF_UCS_CALL_DATA_LIST_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @param callId   : Contains the active call Id
     * @param duration : Contains the call duration in milli second
     * @brief Function used to update call duration after formatting the duration.
     */
    public void updateCallDuration(int callId, long duration) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "duration: " + duration + "/");
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_UPDATE_CALL_DURATION_CALL_ID, callId);
        if (mCallViewHandler != null) {
            mCallViewHandler.updateMultiCallDuration(callId, duration);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to check and update the mute status of active call.
     */
    public void checkMuteStatus() {
        TraceLog.entryLog();
        if (mCallViewHandler != null) {
            mCallViewHandler.checkMuteStatus();
        }
        TraceLog.exitLog();
    }

    /**
     * @param deviceId : Contains the bluetooth device address
     * @param state    : Contains the audio transfer status
     * @brief Function used to notify the call audio transfer changes.
     */
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Id: " + deviceId + "Audio State: "
                + state);
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_CALL_AUDIO_TRANSFER_STATUS_CHANGED_DEVICE_ID,
                deviceId);
        mLogUtility.info(PhoneHmiLogIds.MULTI_CALL_WIDGET_FRAGMENT_CALL_AUDIO_TRANSFER_STATUS_CHANGED_AUDIO_STATE,
                state);
        if (mCallViewHandler != null) {
            mCallViewHandler.multiCallAudioTransferStatusChanged(deviceId, state);
        }
        TraceLog.exitLog();
    }


    /**
     * @param deviceData : Instance of DeviceData.
     * @brief Method invoked when device data status is changed.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        //Do Nothing
    }

    /**
     * @param deviceDataList : Paired device list.
     * @brief This method is used for handling the paired device list change event from service.
     */
    @Override
    public void onPairedDeviceListChanged(List<DeviceData> deviceDataList) {
        //Do Nothing
    }

    /**
     * @param sortedDeviceList : Hold the sorted device list.
     * @brief Function used to notify the sorted device list changes.
     */
    @Override
    public void onSortedDeviceListChanged(List<String> sortedDeviceList) {
        //Do nothing
    }

    /**
     * @param deviceData : instance of DeviceData
     * @brief Override method to notify the connected device AudioGateWay State change
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        //Do nothing
    }

    @Override
    public void onMultiPhoneStatusChanged(boolean status) {
        //Do nothing
    }

    /**
     * @param isDeviceFound : true if devices found, else false
     * @brief Method to notify No Device Found To DiscoveryFragment
     */
    @Override
    public void onDiscoveryFinished(boolean isDeviceFound) {
        // do nothing
    }

    /**
     * @param updateStatus : User profile changes status value.
     * @brief This method is used to trigger when user profile changes.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        //Do Nothing
    }

    /**
     * @param enableStatus : If button state is true then enable "Add device" button otherwise disable.
     * @brief Method used to change "Add Device" button state
     */
    @Override
    public void onAddDeviceButtonStateChanged(boolean enableStatus) {
        //do nothing.
    }

    /**
     * @brief This method is used to close device manager screen
     */
    @Override
    public void switchToMultiPagerFragment() {
        //do nothing
    }

    /**
     * @brief Function used to get caller image for Multi call
     */
    public void getCallerImage() {
        TraceLog.entryLog();
        Bitmap bitmapActive = null;
        Bitmap bitmapHold = null;
        if (mCallDataList != null && !mCallDataList.isEmpty()) {
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < mCallDataList.size(); i++) {
                CallData callData = mCallDataList.get(i);
                if (callData != null && !callData.getIsConference() && mCallViewHandler != null) {
                    if (callData.getCallNumber() != null && !(callData.getCallNumber().isEmpty())) {
                        switch (callData.getCallStatus()) {

                            case CallData.CALL_STATE_DIALING:
                            case CallData.CALL_STATE_ACTIVE:
                                bitmapActive = mCallViewHandler.getCallerImageForCall(callData);
                                break;

                            case CallData.CALL_STATE_HOLD:
                                bitmapHold = mCallViewHandler.getCallerImageForCall(callData);
                                break;

                            default:
                                //do nothing
                                break;
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallData or mCallViewHandler is null");
                    mLogUtility.warn(PhoneHmiLogIds.MCWF_GCI_CALL_DATA_NULL);
                }
            }
            if (mCallBackgroundActiveListener != null) {
                Context context = getContext();
                if (context != null && PhoneUtilities.isEightPointFour(context)) {
                    if (bitmapActive == null) {
                        int phoneResIdActive = context.getResources()
                                .getIdentifier(PhoneDrawableConstants.Popup.IC_PROFILE_56,
                                PhoneStringConstants.RESOURCE_TYPE,
                                PhoneStringConstants.RESOURCE_PACKAGE);
                        mContcatImage.getLayoutParams().width = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImage.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImage.setImageResource(phoneResIdActive);
                    } else {
                        mContcatImage.getLayoutParams().width = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImage.getLayoutParams().height = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImage.setImageBitmap(bitmapActive);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bitmapActive 8.4 is not null");
                    }
                    if (bitmapHold == null) {
                        int phoneResIdHold = context.getResources().getIdentifier(
                                PhoneDrawableConstants.Popup.IC_PROFILE_56,
                                PhoneStringConstants.RESOURCE_TYPE,
                                PhoneStringConstants.RESOURCE_PACKAGE);
                        mContcatImageSecond.getLayoutParams().width = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImageSecond.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImageSecond.setImageResource(phoneResIdHold);
                    } else {
                        mContcatImageSecond.getLayoutParams().width = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImageSecond.getLayoutParams().height = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImageSecond.setImageBitmap(bitmapHold);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bitmapHold 8.4 is not null");
                    }
                } else if (context != null && PhoneUtilities.isTenPointOneLVariant(context))  {
                    if (bitmapActive == null) {
                        int phoneResIdActive = context.getResources().getIdentifier(
                                PhoneDrawableConstants.Popup.IC_PROFILE_80,
                                PhoneStringConstants.RESOURCE_TYPE,
                                PhoneStringConstants.RESOURCE_PACKAGE);
                        mContcatImage.getLayoutParams().width = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImage.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImage.setImageResource(phoneResIdActive);
                    } else  {
                        mContcatImage.getLayoutParams().width = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImage.getLayoutParams().height = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImage.setImageBitmap(bitmapActive);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bitmapActive 10.1l is not null");
                    }
                    if (bitmapHold == null) {
                        int phoneResIdHold = context.getResources().getIdentifier(
                                PhoneDrawableConstants.Popup.IC_PROFILE_80,
                                PhoneStringConstants.RESOURCE_TYPE,
                                PhoneStringConstants.RESOURCE_PACKAGE);
                        mContcatImageSecond.getLayoutParams().width = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImageSecond.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
                        mContcatImageSecond.setImageResource(phoneResIdHold);
                    } else  {
                        mContcatImageSecond.getLayoutParams().width = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImageSecond.getLayoutParams().height = RelativeLayout.LayoutParams.MATCH_PARENT;
                        mContcatImageSecond.setImageBitmap(bitmapHold);
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bitmapHold 10.1l is not null");
                    }
                } else {
                    mCallBackgroundActiveListener.displayBackgroundImageMultiCall(bitmapActive, bitmapHold);
                }

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallback is null");
                mLogUtility.warn(PhoneHmiLogIds.MCWF_GCI_MCALL_BACK_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList value is null");
            mLogUtility.warn(PhoneHmiLogIds.MCWF_GCI_CALL_DATA_LIST_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to switch multi call information.
     */
    public void switchToUpdateMultiCallInformation() {
        TraceLog.entryLog();
        CallData callData;
        if (mCallDataList != null) {
            for (int i = PhoneHmiConstants.DEFAULT_INDEX_ZERO; i < mCallDataList.size(); i++) {
                callData = mCallDataList.get(i);
                if (callData != null && mCallViewHandler != null) {
                    if (callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        mCallViewHandler.updateHoldCallInformation(callData);
                    } else if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                        mCallViewHandler.updateMultiActiveCallInformation(callData,
                                PhoneHmiConstants.CALL_SCREEN_WIDGET);
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData" + callData);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData or mCallViewHandler  is null");
                }
            }
        }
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
    private class TimerMultiwidgetOnStart implements Runnable {

        /**
         * @brief Over ride method to execute start handler task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            //Transfer button's state is not updated due to delay in creation.
            // So it is updated in onStart life cycle.
            if (mCallViewHandler != null) {
                mCallViewHandler.checkMultiCallAudioTransferStatus();
            } else {
                mLogUtility.warn(PhoneHmiLogIds.MCWF_CALL_VIEW_HANDLER_NULL);
            }
            if (mTgBtnCallJoin != null) {
                mTgBtnCallJoin.setChecked(false);
            }
            TraceLog.exitLog();
        }
    }
}

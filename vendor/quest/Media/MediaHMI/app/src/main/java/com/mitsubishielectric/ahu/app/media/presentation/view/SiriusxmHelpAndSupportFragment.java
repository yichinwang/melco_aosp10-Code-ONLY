/**
 * @file        SiriusxmHelpAndSupportFragment.java
 * @brief       This file contains the implementation of help and support page.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.CommonPopupPresenter;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief SiriusxmHelpAndSupportFragment is used to show the
 *        help and support page in the siriusxm settings.
 */
public class SiriusxmHelpAndSupportFragment extends MediaBaseFragment implements View.OnClickListener,
        IMediaBaseView {

    /**
     * Parent listener object of type ISettingsView.
     */
    private ISettingsView mParentListener;

    /**
     * Variable to store Context.
     */
    private Context mContext;

    /**
     * Variable to store the customer support text.
     */
    private TextView mTextCustomerSupport;

    /**
     * Variable to store the contact support text.
     */
    private TextView mTextContactSupport;

    /**
     * Variable to store contact phone number.
     */
    private TextView mTextContactPhoneNumber;

    /**
     * Variable to store siriusxm web address.
     */
    private TextView mTextWebAddress;

    /**
     * Variable to store call siriusxm button.
     */
    private Button mButtonCallSxm;

    /**
     * Variable to store siriusxm settings header text.
     */
    private TextView mTextNotificationHeader;

    /**
     * Variable to store Radio Id text view.
     */
    private TextView mTextRadioId;

    /**
     * Variable to store contact phone number.
     */
    private String mContactPhoneNumber;

    /**
     * Variable to store radio id.
     */
    private String mRadioId;

    /**
     * Variable to store phone status.
     */
    private boolean mDeviceConnectedStatus;

    /**
     * Variable to store device id.
     */
    private String mDeviceId = "";

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store button status.
     */
    private boolean mContacBtnEnabled;

    /**
     * Variable to store whether this fragment is currently visible to user or not.
     */
    private boolean mIsThisViewVisible;

    /**
     * Variable to hold instance of presenter.
     */
    private CommonPopupPresenter mCommonPopupPresenter;

    /**
     * Variable to hold instance of back button.
     */
    private RelativeLayout mRelativeBackButton;

    /**
     * Variable to store HK registration status.
     */
    private boolean mIsHkRegistered;

    /**
     * Variable to store whether HK unsubscribed on screen OFF.
     */
    private boolean mIsUnSubscribedOnScreenOff;


    /**
     * @brief Constructor for SiriusxmHelpAndSupportFragment.
     */
    public SiriusxmHelpAndSupportFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mCommonPopupPresenter = new CommonPopupPresenter(this);
        initBaseFragment(mCommonPopupPresenter);
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Corresponding view object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        View view;
        view = inflater.inflate(R.layout.fragment_contact_siriusxm, container, false);
        mContext = view.getContext();
        initView(view);
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
            mParentListener.getContactPhoneNumber();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_NOTIFY_CONTACT_PHONE_NUMBER,
                    "getContactPhoneNumber called");
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_NOTIFY_CONTACT_PHONE_NUMBER,
                    "SXM Help and support: Parent not ISettingsView");
        }
        mIsThisViewVisible = true;
        // Disable pager swipe.
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) && getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(false);
            }
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS, "Fragment created");
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        if (mIsThisViewVisible) {
            if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                hideMediaTab();
            }
        }
        manageHkSubscription();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS, "Fragment onResume");
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        manageHkUnsubscription();
        TraceLog.exitLog();
    }

    /**
     * @brief Called immediately after onCreateView.
     * @param view : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mTextContactSupport.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.siriusxm_settings_conatct_siriusxm_for_support_contact_title));
        mTextCustomerSupport.setText(mContext.getResources()
                .getText(hmi.common.resources
                        .R.string.siriusxm_settings_conatct_siriusxm_for_support_contact_radio_id));
        mButtonCallSxm.setText(mContext.getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_marketing_modal_call_sxm));
        mTextNotificationHeader.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.siriusxm_settings_conatct_siriusxm));
        if (mParentListener != null) {
            mParentListener.getSupportWebAddress();
            checkActivePhoneStatus();
            checkActiveCallStatus();
            mRadioId = mParentListener.getRadioId();
        }
        if (mRadioId != null && !mRadioId.isEmpty()) {
            mTextRadioId.setText(mRadioId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the active call status.
     */
    private void checkActiveCallStatus() {
        TraceLog.entryLog();
        if (mParentListener.isActiveCallAvailable() && !TextUtils.isEmpty(mDeviceId)) {
            mDeviceConnectedStatus = false;
            disableCallButton();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_NOTIFY_CONTACT_PHONE_NUMBER,
                    "checkActiveCallStatus - HAS");
        } else if (mDeviceId != null && !mDeviceId.isEmpty() && !mParentListener.isActiveCallAvailable()) {
            mDeviceConnectedStatus = true;
            enableCallButton();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS,
                    "checkActiveCallStatus :case not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether the phone is connected or not.
     */
    private void checkActivePhoneStatus() {
        TraceLog.entryLog();
        if (mParentListener != null) {
            mDeviceId = mParentListener.getActivePhone();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_NOTIFY_CONTACT_PHONE_NUMBER,
                    "checkActivePhoneStatus :mDeviceId - HAS" + mDeviceId);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Device id is " + mDeviceId);
            if (!TextUtils.isEmpty(mDeviceId) && !TextUtils.isEmpty(mContactPhoneNumber) && !mParentListener
                    .isActiveCallAvailable()) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_NOTIFY_CONTACT_PHONE_NUMBER,
                        "checkActivePhoneStatus :CallButton enabled");
                mDeviceConnectedStatus = true;
                enableCallButton();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable call button.
     */
    private void enableCallButton() {
        mContacBtnEnabled = true;
        mButtonCallSxm.setActivated(true);
        mButtonCallSxm.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_media_sxm_single_bt_fg_text_color_1));
    }

    /**
     * @brief Method to disable call button.
     */
    private void disableCallButton() {
        mContacBtnEnabled = false;
        mButtonCallSxm.setActivated(false);
        mButtonCallSxm.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_media_sxm_single_bt_disabled_fg_text_color_1));
    }

    /**
     * @brief Click event.
     * @param view : Which is indicate the click item view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        String message = "";
        if (view.getId() == R.id.relative_layout_back_button) {
            setPreviousFragment();
            message = "Previous fragment called";
        } else if (view.getId() == R.id.button_call_sxm) {
            if (mContacBtnEnabled) {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
                callSiriusxm();
                message = "Call siriusxm enabled";
            } else {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
                message = "Call button disabled";
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS, "onClick :case not handled");
            message = "Invalid case";
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS, message);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set fragment when back button is clicked.
     */
    private void setPreviousFragment() {
        TraceLog.entryLog();
        if (getFragmentManager() != null) {
            getFragmentManager().popBackStack();
            mParentListener.setFromSxmStatus(MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS);
            mParentListener.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SETTTING_LIST);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ACTION_BACK_BUTTON, "Set Previous fragment");
            if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                mParentListener.addSettingFragment();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS, "setPreviousFragment :7 inch screen");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call siriusxm customer support.
     */
    private void callSiriusxm() {
        TraceLog.entryLog();
        checkActivePhoneStatus();
        if (mDeviceConnectedStatus && mDeviceId != null && !TextUtils.isEmpty(mDeviceId)
                && !TextUtils.isEmpty(mContactPhoneNumber)) {
            mParentListener.dial(mContactPhoneNumber, mDeviceId);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_NOTIFY_CONTACT_PHONE_NUMBER,
                    "callSiriusxm :Dial called" + mContactPhoneNumber);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Dialed to " + mContactPhoneNumber);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Device is not connected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialise the widgets.
     * @param view : Object of view.
     */
    private void initView(View view) {
        mTextNotificationHeader = view.findViewById(R.id.text_settings_item_title);
        mTextNotificationHeader.setTextAlignment(View.TEXT_ALIGNMENT_TEXT_START);
        mTextCustomerSupport = view.findViewById(R.id.text_view_customer_care_support);
        mTextContactSupport = view.findViewById(R.id.text_view_contact_support_text);
        mTextContactPhoneNumber = view.findViewById(R.id.text_view_phone_number);
        mTextWebAddress = view.findViewById(R.id.text_view_web_address);
        mRelativeBackButton = view.findViewById(R.id.relative_layout_back_button);
        mRelativeBackButton.setOnClickListener(this);
        mTextRadioId = view.findViewById(R.id.text_view_radio_id);
        mButtonCallSxm = view.findViewById(R.id.button_call_sxm);
        mButtonCallSxm.setOnClickListener(this);
        disableCallButton();
    }

    /**
     * @brief This method is called to notify support contact number.
     * @param value : String value returned from the service.
     */
    public void onNotifyContactPhoneNumber(String value) {
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(value)) {
            mContactPhoneNumber = value.trim();
            if (!TextUtils.isEmpty(mContactPhoneNumber)) {
                mTextContactPhoneNumber.setText(mContactPhoneNumber);
                if ((mParentListener != null) && (!TextUtils.isEmpty(mDeviceId)
                        && !mParentListener.isActiveCallAvailable())) {
                    enableCallButton();
                    mDeviceConnectedStatus = true;
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_NOTIFY_CONTACT_PHONE_NUMBER,
                        mContactPhoneNumber);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Contact phone number is :"
                        + mContactPhoneNumber);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS,
                    "Contact phone number is empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify support web address.
     * @param webAddress : Customer care web address.
     */
    public void notifySupportWebAddress(String webAddress) {
        TraceLog.entryLog();
        String mWebAddress;
        if (!TextUtils.isEmpty(webAddress)) {
            mWebAddress = webAddress.trim();
            mTextWebAddress.setText(mWebAddress);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_NOTIFY_WEB_ADDRESS);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Web Address is :" + mWebAddress);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS, "Web Address is empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Call status notification.
     * @param callActive : True if call is active.
     */
    public void notifyCallStatusChanged(boolean callActive) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "notifyCallStatusChanged" + callActive);
        if (callActive) {
            mDeviceConnectedStatus = false;
            disableCallButton();
        } else {
            mDeviceConnectedStatus = true;
            enableCallButton();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notify bluetooth profile status changed.
     * @param status : True if connected and false if disconnected.
     */
    public void notifyProfileStatusChanged(boolean status) {
        TraceLog.entryLog();
        if (status) {
            mDeviceConnectedStatus = true;
            enableCallButton();
        } else {
            mDeviceConnectedStatus = false;
            disableCallButton();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob browse enter ");
        if (mParentListener.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_HELPSUPPORT_FRAGMENT) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_TUNEKNOB_BROWSEENTER_ENTRY);
            mButtonCallSxm.performClick();
            mButtonCallSxm.setPressed(true);
            new Handler().postDelayed(() -> mButtonCallSxm.setPressed(false), 100);
        }
    }

    /**
     * @brief Method to notify siriusxm help and support fragment selected.
     */
    public void onPageSelected() {
        mIsThisViewVisible = true;
        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            hideMediaTab();
        }
    }

    /**
     * @brief To show/hide the media tab with delay.
     */
    private void hideMediaTab() {
        if (getActivity() != null) {
            // Disable pager swipe.
            if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                disablePagerSwipe();
            }
        } else {
            Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (getActivity() != null) {
                    // Disable pager swipe.
                    if (MediaUtils.isEightPointFour(mContext)
                            || MediaUtils.isTenPointOneL(mContext)) {
                        disablePagerSwipe();
                    }
                }
            }, MediaConstants.DELAY_MEDIA_TAB);
        }
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mIsThisViewVisible = false;
    }

    /**
     * @brief Method to disable pager swipe.
     */
    private void disablePagerSwipe() {
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(false);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS,
                    "disablePagerSwipe :getActivity() is null");
        }
    }

    /**
     * Method to notify back button click.
     */
    @Override
    public void onBackButtonPressed() {
        setPreviousFragment();
    }

    /**
     * @brief Method to notify siriusxm help and support fragment unselected.
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        mIsThisViewVisible = false;
        if (getFragmentManager() != null && !getFragmentManager().isStateSaved()) {
            getFragmentManager().popBackStack();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage screen off status.
     * @param isScreenOn : screenoff status
     */
    @Override
    public void notifyScreenOffStatus(boolean isScreenOn) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "screen off" + isScreenOn);
        if (isScreenOn) {
            // Enters here when screen is turned ON
            if (mIsUnSubscribedOnScreenOff) {
                manageHkSubscription();
                mIsUnSubscribedOnScreenOff = Boolean.FALSE;
            } else {
                TraceLog.log(Log.INFO, TAG, "Not unSubscribed on screen off");
            }
        } else {
            if (mIsHkRegistered) {
                manageHkUnsubscription();
                mIsUnSubscribedOnScreenOff = Boolean.TRUE;
            } else {
                TraceLog.log(Log.INFO, TAG, "mIsHKRegistered is  " + mIsHkRegistered);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage hardkey subscription.
     */
    private void manageHkSubscription() {
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mRelativeBackButton != null && mRelativeBackButton.getVisibility() == View.VISIBLE) {
                mCommonPopupPresenter.subscribeHkBackBtn();
                mIsHkRegistered = Boolean.TRUE;
                TraceLog.log(Log.INFO, TAG, "subscribeHKBackBtn called from SiriusxmHelpAndSupportFragment");
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS,
                        "manageHkSubscription :mBtnBackButton is NULL");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS,
                    "manageHkSubscription :Screen variant is not 8.4");
        }
    }

    /**
     * @brief Method to manage hardkey unsubscription.
     */
    private void manageHkUnsubscription() {
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mRelativeBackButton != null && mRelativeBackButton.getVisibility() == View.VISIBLE) {
                mCommonPopupPresenter.unsubscribeHkBackBtn();
                mIsHkRegistered = Boolean.FALSE;
                TraceLog.log(Log.INFO, TAG, "subscribeHKBackBtn called from SiriusxmHelpAndSupportFragment");
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS,
                        "manageHkUnsubscription :mBtnBackButton is NULL");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_HELP_AND_SUPPORT_DETAILS,
                    "manageHkUnsubscription :Screen variant is not 8.4");
        }
    }

}
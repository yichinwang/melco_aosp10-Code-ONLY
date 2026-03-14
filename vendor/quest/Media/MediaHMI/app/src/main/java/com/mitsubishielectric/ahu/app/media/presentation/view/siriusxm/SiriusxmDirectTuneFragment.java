/**
 * @file      SiriusxmDirectTuneFragment.java
 * @brief     This file contains the implementation of Siriusxm Direct Tuning.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abhijith
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmDirectTunePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmDirectTunePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.PopupOnDismiss;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @brief Implementation for SiriusxmDirectTuneFragment class.
 *        This class contains the siriusxm direct tune implementations.
 */
public class SiriusxmDirectTuneFragment extends DialogFragment implements
        ISiriusxmDirectTuneView, View.OnClickListener, View.OnLongClickListener, PopupOnDismiss {

    /**
     * Variable to store ISiriusxmDirectTunePresenter object.
     */
    private ISiriusxmDirectTunePresenter mSiriusxmDirectTunePresenter;

    /**
     * EditText for channel number.
     */
    private EditText mEditChannelNumber;

    /**
     * TextView to store track name.
     */
    private TextView mTextViewTrackName;

    /**
     * TextView to store channel number.
     */
    private TextView mTextViewChannelNumber;

    /**
     * TextView to store Artist name.
     */
    private TextView mTextViewArtistName;

    /**
     * Button to store tune keypad button 1.
     */
    private Button mButtonOne;

    /**
     * Button to store tune keypad button 2.
     */
    private Button mButtonTwo;

    /**
     * Button to store tune keypad button 3.
     */
    private Button mButtonThree;

    /**
     * Button to store tune keypad button 4.
     */
    private Button mButtonFour;

    /**
     * Button to store tune keypad button 5.
     */
    private Button mButtonFive;

    /**
     * Button to store tune keypad button 6.
     */
    private Button mButtonSix;

    /**
     * Button to store tune keypad button 7.
     */
    private Button mButtonSeven;

    /**
     * Button to store tune keypad button 8
     */
    private Button mButtonEight;

    /**
     * Button to store tune keypad button 9.
     */
    private Button mButtonNine;

    /**
     * Button to store tune keypad button 0.
     */
    private Button mButtonZero;

    /**
     * Button for tune channel.
     */
    private Button mGoButton;

    /**
     * ImageView for channel logo.
     */
    private ImageView mImageViewChannelLogo;

    /**
     * TextView to store channel name.
     */
    private TextView mTextViewChannelName;

    /**
     * TextView to store banner type.
     */
    private TextView mTextViewBannerType;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store Boolean value of Go button.
     */
    private Boolean mIsGoButtonActive = false;

    /**
     * RelativeLayout for channel tile.
     */
    private RelativeLayout mChannelTile;

    /**
     * variable to store Context.
     */
    private Context mContext;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Array to store all digits.
     */
    private Button[] mKeypadAll;

    /**
     * List to store object of Keypad numbers.
     */
    private List<Integer> mKeypadNumbers = new ArrayList<>();

    /**
     * List to store object of Keypad numbers.
     */
    private List<Integer> mEnableNumbers = new ArrayList<>();

    /**
     * Variable to store current playing channel indicator.
     */
    private ImageView mImageViewNowPlayingIndicator;

    /**
     * Variable to store backspace button.
     */
    private ImageView mBackspaceButton;

    /**
     * CountDownTimer instance for implementing long press on backspace button
     */
    private CountDownTimer mTimer = null;

    /**
     * Timer handler to keep a delay for starting delete in backspace press.
     */
    private Handler mTimerHandler = null;

    /**
     * Runnable task to delete in backspace press.
     */
    private Runnable mClearNumberRunnable;

    /**
     * Variable to store channel logo uri.
     */
    private Uri mChannelLogoUri;

    /**
     * Variable to store back Button Layout.
     */
    private LinearLayout mBackButtonLayout;

    /**
     * Instance of SiriusxmBlockExplicitModalPopup;
     */
    private SiriusxmBlockExplicitModalPopup mSiriusxmBlockExplicitModalPopup;


    /**
     * @brief SiriusxmDirectTuneFragment constructor.
     */
    public SiriusxmDirectTuneFragment() {
        mSiriusxmDirectTunePresenter = new SiriusxmDirectTunePresenterImpl(
                this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
        setCancelable(false);
    }

    /**
     * @brief  Fragment Lifecycle method onCreateView.
     * @param  inflater           : Object of LayoutInflater.
     * @param  container          : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Object of View.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle
            savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_FRAGMENT_ON_CREATE_VIEW);
        View inflatedView = inflater.inflate(R.layout.fragment_direct_tune_siriusxm, container,
                false);
        mContext = inflatedView.getContext();
        initView(inflatedView);
        mKeypadAll = new Button[]{mButtonZero, mButtonOne, mButtonTwo, mButtonThree, mButtonFour,
            mButtonFive, mButtonSix, mButtonSeven, mButtonEight, mButtonNine};
        enableAllKeypadButtons();

        //Initialize the Handler for Runnable.
        mSiriusxmDirectTunePresenter.initHandler();

        //Initialize the Runnable for exit logic.
        mSiriusxmDirectTunePresenter.setUpRunnable();

        TraceLog.exitLog();
        return inflatedView;
    }

    /**
     * @brief Called immediately after onCreateView.
     * @param view               : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_FRAGMENT_ON_VIEW_CREATED);
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams
                    .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        mSiriusxmDirectTunePresenter.onInitialise();
        mEditChannelNumber.setEnabled(false);
        mEditChannelNumber.setOnTouchListener(this::onDirectTuneIndicatorTouch);
        mEditChannelNumber.addTextChangedListener(new TextWatcher() {

            /**
             * @brief This method is called to notify you that, within s, the count characters
             *        beginning at start have just replaced old text that had length before.
             * @param text : Charsequence.
             * @param start : Length at the start.
             * @param before : Length before value.
             * @param count : Count value.
             */
            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                if (count < MediaConstants.DIGIT_ONE) {
                    mIsGoButtonActive = false;
                    mGoButton.setActivated(false);
                    mGoButton.setTextColor(MediaUtils.getColorResource(mContext,
                            hmi.common.resources.R.color.color_numpad_bt_disabled_fg_text_color_1));
                    // For enabling all keypad buttons
                    enableAllKeypadButtons();
                }
            }

            /**
             * @brief This method is called to notify you that, within start, the count characters
             *        beginning at start are about to be replaced by new text with length after.
             * @param text : Charsequence.
             * @param start : Length at the start.
             * @param count : Count value.
             * @param after : Length after text change.
             */
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count,
                                          int after) {
                TraceLog.log(Log.INFO, TAG, "beforeTextChanged");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_FRAGMENT_BEFORE_TEXT_CHANGED);
            }

            /**
             * @brief This method is called to notify you that, somewhere within text,
             *        the text has been changed.
             * @param text : Charsequence.
             */
            @Override
            public void afterTextChanged(Editable text) {
                TraceLog.log(Log.INFO, TAG, "afterTextChanged");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_FRAGMENT_AFTER_TEXT_CHANGED);
            }
        });

        TraceLog.exitLog();
    }

    /**
     * @brief  Over-ride method to create dialog container.
     * @param  savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle).
     * @return Dialog : Returns dialog instance.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_FRAGMENT_ONCREATEDIALOG);
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setCancelable(true);
        setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        TraceLog.exitLog();
        return dialog;
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setLayout(width, height);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        // Start tracking user non interaction time.
        mSiriusxmDirectTunePresenter.startTrackingIdleState();
        mSiriusxmDirectTunePresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_DIRECT_TUNE_FRAGMENT);
        TraceLog.exitLog();
    }

    /**
     * @brief This method get called when the dialog dismissed.
     * @param dialog : Object of dialog interface.
     */
    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        mSiriusxmDirectTunePresenter.stopTrackingIdleState();
        // Assigning current selected fragment as playing fragment
        String status = "SiriusxmDirectTuneFragment : onDismiss "
                + mSiriusxmDirectTunePresenter.getCurrentFragment();
        TraceLog.log(Log.INFO, TAG, status);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
        mSiriusxmDirectTunePresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_FRAGMENT_DISMISS_DIALOG);
        TraceLog.exitLog();
        super.dismissAllowingStateLoss();
    }

    /**
     * @brief Method for updating the tile view.
     * @param channelNumber : Channel Number.
     * @param isNowplay : Is now playing channel number or not.
     */
    @Override
    public void updateTileView(long channelNumber, boolean isNowplay) {
        mTextViewChannelNumber.setVisibility(View.VISIBLE);
        if (channelNumber == MediaConstants.CONST_ZERO) {
            mTextViewChannelNumber.setText(MediaConstants.EMPTY_STRING);
        } else {
            mTextViewChannelNumber.setText(String.format(MediaUtils.getStringFromResource(
                    mContext, hmi.common.resources.R.string.media_siriusxm_ch_constant),
                    channelNumber));
        }

        if (isNowplay) {
            mImageViewNowPlayingIndicator.setVisibility(View.VISIBLE);
            mTextViewChannelNumber.setVisibility(View.GONE);
        } else {
            mImageViewNowPlayingIndicator.setVisibility(View.GONE);
        }
    }

    /**
     * @brief For updating meta data view components of siriusxm direct tune.
     * @param artistName : Artist name string.
     * @param trackName  : Track name string.
     */
    @Override
    public void updateMetadataView(String artistName, String trackName) {

        if ((mSiriusxmDirectTunePresenter.getSelectedChannelDetails() != null
                && !mSiriusxmDirectTunePresenter.getSelectedChannelDetails().isMature())
                || (mSiriusxmDirectTunePresenter.getSelectedChannelDetails() != null
                && mSiriusxmDirectTunePresenter.getSelectedChannelDetails().isMature()
                && !mSiriusxmDirectTunePresenter.getBlockExplicit())) {
            mTextViewArtistName.setText((Optional.ofNullable(artistName))
                    .orElse(MediaConstants.EMPTY_STRING));
            mTextViewTrackName.setText((Optional.ofNullable(trackName))
                    .orElse(MediaConstants.EMPTY_STRING));
        } else {
            mTextViewArtistName.setText(MediaConstants.EMPTY_STRING);
            mTextViewTrackName.setText(MediaConstants.EMPTY_STRING);
        }
    }

    /**
     * @brief For updating meta data view only if same data is present in siriusxm direct tune.
     * @param artistName : Artist name string.
     * @param trackName  : Track name string.
     */
    @Override
    public void updateNewMetadataView(String artistName, String trackName) {
        TraceLog.log(Log.INFO, TAG, "DirectTune : updateNewMetadataView");
        if (mTextViewArtistName != null) {
            if ((!mSiriusxmDirectTunePresenter.getSelectedChannelDetails().isMature())
                    || (mSiriusxmDirectTunePresenter.getSelectedChannelDetails().isMature()
                    && !mSiriusxmDirectTunePresenter.getBlockExplicit())) {
                mTextViewArtistName.setText((Optional.ofNullable(artistName))
                        .orElse(MediaConstants.EMPTY_STRING));
            } else {
                mTextViewArtistName.setText(MediaConstants.EMPTY_STRING);
            }
        }
        if (mTextViewTrackName != null) {
            if ((!mSiriusxmDirectTunePresenter.getSelectedChannelDetails().isMature())
                    || (mSiriusxmDirectTunePresenter.getSelectedChannelDetails().isMature()
                    && !mSiriusxmDirectTunePresenter.getBlockExplicit())) {
                mTextViewTrackName.setText((Optional.ofNullable(trackName))
                        .orElse(MediaConstants.EMPTY_STRING));
            } else {
                mTextViewTrackName.setText(MediaConstants.EMPTY_STRING);
            }
        }
    }

    /**
     * @brief Method for enabling channel number edittext.
     * @param status : Status which is enabled or disabled.
     */
    @Override
    public void enableEditChannelNumber(boolean status) {
        mEditChannelNumber.setEnabled(true);
    }

    /**
     * @brief Method for set channel number text in edittext field.
     * @param text : Channel number text.
     */
    @Override
    public void setEditChannelNumberText(String text) {
        mEditChannelNumber.setText(text);
    }

    /**
     * @brief  Method for get channel number from edittext field.
     * @return String : Channel number text.
     */
    @Override
    public String getCurrentEditChannelNumber() {
        return mEditChannelNumber.getText().toString();
    }

    /**
     * @brief Method for onClick event.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();

        mSiriusxmDirectTunePresenter.stopTrackingIdleState();
        mSiriusxmDirectTunePresenter.startTrackingIdleState();

        if (viewId == R.id.button_image_close) {
            onCloseButtonClick();

        } else if (viewId == R.id.linear_layout_previous_channel) {
            channelSeekClick(MediaConstants.SeekDirection.SEEK_PREVIOUS);

        } else if (viewId == R.id.linear_layout_next_channel) {
            channelSeekClick(MediaConstants.SeekDirection.SEEK_NEXT);

        } else if (viewId == R.id.button_one
                || viewId == R.id.button_two
                || viewId == R.id.button_three
                || viewId == R.id.button_four
                || viewId == R.id.button_five
                || viewId == R.id.button_six
                || viewId == R.id.button_seven
                || viewId == R.id.button_eight
                || viewId == R.id.button_nine
                || viewId == R.id.button_zero) {

            onDirectTuneKeyBoardButtonClick(view);
        } else if (viewId == R.id.linear_layout_back_space
                || view.getId() == R.id.button_backspace_siriusxm) {
            if (mTimer != null) {
                mTimer.cancel();
                mTimer = null;
            }

            if (mTimerHandler != null) {
                mTimerHandler.removeCallbacks(mClearNumberRunnable);
                mTimerHandler = null;
            }
            onClickSxmBackSpace();
        } else if ((mSiriusxmDirectTunePresenter.getSelectedChannelNumber() != MediaConstants.CONST_ZERO)
                && (viewId == R.id.relative_layout_channel_tile
                || viewId == R.id.text_siriusxm_channel_no
                || viewId == R.id.channel_logo_siriusxm_container
                || viewId == R.id.text_contextual_banner)) {
            mSiriusxmDirectTunePresenter.onClickGo();
        } else if (viewId == R.id.text_artistname_tile
                && mTextViewArtistName.getText().length() != MediaConstants.CONST_ZERO) {
            mSiriusxmDirectTunePresenter.onClickGo();
        } else if (viewId == R.id.text_trackname
                && mTextViewTrackName.getText().length() != MediaConstants.CONST_ZERO) {
            mSiriusxmDirectTunePresenter.onClickGo();
        } else if (viewId == R.id.button_go) {
            onClickGoBtn();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_CLICK_NOT_HANDLED);
        }
    }

    /**
     * @brief Handles the touch of the direct tune fragment.
     * @param  view  : View of the direct tune fragment.
     * @param  event : Motion event.
     * @return boolean : Status of the motion action.
     */
    public boolean onDirectTuneIndicatorTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        // Disabled the parent touch of direct tune fragment.
        view.getParent().requestDisallowInterceptTouchEvent(true);
        TraceLog.exitLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_ON_DIRECT_TUNE_INDICATOR_TOUCH);
        return true;
    }

    /**
     * @brief Method for updating the signal state.
     * @param status : Visibility status - ie:Visible or not.
     * @param text : Banner text.
     */
    @Override
    public void updateSignalState(int status, String text) {
        mTextViewBannerType.setVisibility(status);
        mTextViewBannerType.setText(SiriusxmUtils.textWrapper(text,
                SiriusXmConstants.SIRIUSXM_CONTEXTUAL_CHAR_LIMIT));
        mTextViewBannerType.setBackground(ContextCompat.getDrawable(mContext,
                hmi.common.resources.R.drawable.sxm_banner_gray_bg_active));
    }

    /**
     * @brief Method for updating the contextual banner view.
     * @param banner : Contextual banner text.
     * @param isSubscribed : Boolean value for is subscribe.
     * @param isFreeToAir : Boolean value for is Free to air.
     * @param isUpSell : Boolean value for is Upgrade to Listen.
     * @param isMature : Boolean value for is Mature.
     */
    @Override
    public void updateBannerView(String banner, Boolean isSubscribed,
                                 Boolean isFreeToAir, Boolean isUpSell, Boolean isMature) {
        if (mContext != null) {
            SiriusxmUtils.updateCustomBanner(mTextViewBannerType, mChannelTile,
                    banner, isSubscribed, isFreeToAir, mContext, false);
        }
    }

    /**
     * @brief Initialize components.
     * @param view : Object of view.
     */
    private void initView(View view) {
        if (mContext != null) {
            mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        }
        // Setting reference for components in the view.
        mTextViewChannelNumber = view.findViewById(R.id.text_siriusxm_channel_no);
        mImageViewChannelLogo = view.findViewById(R.id.image_channel_logo_siriusxm);
        mTextViewBannerType = view.findViewById(R.id.text_contextual_banner);
        mButtonZero = view.findViewById(R.id.button_zero);
        mButtonNine = view.findViewById(R.id.button_nine);
        mButtonEight = view.findViewById(R.id.button_eight);
        mButtonSeven = view.findViewById(R.id.button_seven);
        mButtonSix = view.findViewById(R.id.button_six);
        mButtonFive = view.findViewById(R.id.button_five);
        mButtonFour = view.findViewById(R.id.button_four);
        mButtonThree = view.findViewById(R.id.button_three);
        mButtonTwo = view.findViewById(R.id.button_two);
        mButtonOne = view.findViewById(R.id.button_one);
        mButtonZero = view.findViewById(R.id.button_zero);
        mGoButton = view.findViewById(R.id.button_go);
        mTextViewTrackName = view.findViewById(R.id.text_trackname);
        mTextViewArtistName = view.findViewById(R.id.text_artistname_tile);
        mEditChannelNumber = view.findViewById(R.id.text_channel_no);
        mBackspaceButton = view.findViewById(R.id.button_backspace_siriusxm);
        mImageViewNowPlayingIndicator =
                view.findViewById(R.id.image_now_playing_indicator_direct_tune);
        mTextViewChannelName = view.findViewById(R.id.text_channel_name);
        mBackButtonLayout = view.findViewById(R.id.linear_layout_back_space);

        // Setting text for the components using resource handler.
        setButtonText();

        // Setting tags for buttons in intelligent speller.
        setButtonTags();

        // Setting listeners for the components.
        setClickListeners();
        mEditChannelNumber.setShowSoftInputOnFocus(false);
        LinearLayout linearLayoutChannelLogoContainer = view.findViewById(R.id.channel_logo_siriusxm_container);
        LinearLayout previousChannelButton = view.findViewById(R.id.linear_layout_previous_channel);
        LinearLayout nextChannelButton = view.findViewById(R.id.linear_layout_next_channel);
        linearLayoutChannelLogoContainer.setOnClickListener(this);
        previousChannelButton.setOnClickListener(this);
        nextChannelButton.setOnClickListener(this);
        ImageButton imageViewButtonClose = view.findViewById(R.id.button_image_close);
        imageViewButtonClose.setOnClickListener(this);
        mGoButton.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_tune));
    }

    /**
     * @brief Method to set button text.
     */
    private void setButtonText() {
        mButtonOne.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_1));
        mButtonTwo.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_2));
        mButtonThree.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_3));
        mButtonFour.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_4));
        mButtonFive.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_5));
        mButtonSix.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_6));
        mButtonSeven.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_7));
        mButtonEight.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_8));
        mButtonNine.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_9));
        mButtonZero.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_0));
    }

    /**
     * @brief Method to set button tags.
     */
    private void setButtonTags() {
        mButtonOne.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_1));
        mButtonTwo.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_2));
        mButtonThree.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_3));
        mButtonFour.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_4));
        mButtonFive.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_5));
        mButtonSix.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_6));
        mButtonSeven.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_7));
        mButtonEight.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_8));
        mButtonNine.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_9));
        mButtonZero.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_direct_tune_label_0));
    }

    /**
     * @brief Method to set click listeners.
     */
    private void setClickListeners() {
        mButtonZero.setOnClickListener(this);
        mButtonNine.setOnClickListener(this);
        mButtonEight.setOnClickListener(this);
        mButtonSeven.setOnClickListener(this);
        mButtonSix.setOnClickListener(this);
        mButtonFive.setOnClickListener(this);
        mButtonFour.setOnClickListener(this);
        mButtonThree.setOnClickListener(this);
        mButtonTwo.setOnClickListener(this);
        mButtonOne.setOnClickListener(this);
        mGoButton.setOnClickListener(this);
        mTextViewTrackName.setOnClickListener(this);
        mTextViewArtistName.setOnClickListener(this);
        mImageViewNowPlayingIndicator.setOnClickListener(this);
        mTextViewChannelNumber.setOnClickListener(this);
        mBackButtonLayout.setOnClickListener(this);
        mBackButtonLayout.setOnLongClickListener(this);
    }

    /**
     * @brief Method to close the direct tune screen.
     */
    @Override
    public void onCloseButtonClick() {
        TraceLog.entryLog();
        mSiriusxmDirectTunePresenter.stopDirectTuneLiveUpdate();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_FRAGMENT_DISMISS_DIALOG_ON_CLOSE_BUTTON_CLICK);
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Validate tuner buttons,left,right and tune if entry is valid.
     * @param enableNumbers : Array to store the button tag.
     */
    @Override
    public void enableNumbersInKeyBoard(List<Integer> enableNumbers) {
        TraceLog.entryLog();
        mEnableNumbers.clear();
        mEnableNumbers.addAll(enableNumbers);
        resetKeyboard();
        for (int enableId : enableNumbers) {
            for (Button button : mKeypadAll) {
                int buttondId = Integer.parseInt(button.getTag().toString());
                if (enableId == buttondId) {
                    button.setActivated(true);
                    button.setTextColor(MediaUtils.getColorResource(mContext,
                            hmi.common.resources.R.color.color_numpad_bt_fg_text_color_1));
                    mEnableNumbers.add(buttondId);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_ENABLE_NUMBERS_IN_KEYBOARD);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method called when go button clicked
     */
    private void onClickGoBtn() {
        if (mIsGoButtonActive) {
            mSiriusxmDirectTunePresenter.onClickGo();
            mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
        } else {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
    }

    /**
     * @brief  Method called when siriusxm back space clicked
     */
    private void onClickSxmBackSpace() {
        if (mEditChannelNumber.getText().toString().trim().length() > MediaConstants.DIGIT_ZERO) {
            mSiriusxmDirectTunePresenter.onClickErase(mEditChannelNumber.getText().toString());
            if (mTimer == null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
            }

            if (mEditChannelNumber.getText().toString().trim().length() == MediaConstants.DIGIT_ZERO) {
                mBackButtonLayout.setActivated(false);
                mBackspaceButton.setImageDrawable(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_clear_disabled_64));
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        } else {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            if (mTimer != null) {
                mTimer.cancel();
                mTimer = null;
            }
        }
    }

    /**
     * @brief Reset all keypad to disable state.
     */
    @Override
    public void resetKeyboard() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_RESET_KEYBOARD);
        for (Button view : mKeypadAll) {
            view.setActivated(false);
            view.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_numpad_bt_disabled_fg_text_color_1));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for getting next/previous available channel.
     * @param seekDirection : Seek direction - ie: next/previous.
     */
    private void channelSeekClick(int seekDirection) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_CHANNEL_SEEK_CLICK);
        int seekIndex = mSiriusxmDirectTunePresenter.getCurrentChannelIndex();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_CHANNEL_SEEK_INDEX, seekIndex);
        String channelNumberString = mEditChannelNumber.getText().toString();
        if (!mIsGoButtonActive && !channelNumberString.isEmpty()
                && !channelNumberString.equals(Constants.DEFAULT_VALUE_ZERO)) {
            seekIndex = mSiriusxmDirectTunePresenter
                    .nearChannelFinder(channelNumberString, seekDirection);
        }
        mSiriusxmDirectTunePresenter.setIsFirstTimeClicked(true);
        mEditChannelNumber.setEnabled(true);
        mSiriusxmDirectTunePresenter.onChannelSeekClick(seekIndex, seekDirection);
        mBackButtonLayout.setActivated(true);
        mBackspaceButton.setImageDrawable(MediaUtils.getImageResource(mContext,
                hmi.common.resources.R.drawable.ic_clear_64));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when direct tune keyboard button clicked.
     * @param view :  Object of view
     */
    private void onDirectTuneKeyBoardButtonClick(View view) {
        boolean mIsEnable = false;
        mBackButtonLayout.setActivated(true);
        mBackspaceButton.setImageDrawable(MediaUtils.getImageResource(mContext,
                hmi.common.resources.R.drawable.ic_clear_64));
        for (int enableId : mEnableNumbers) {
            int buttondId = Integer.parseInt(view.getTag().toString());
            if (buttondId == enableId) {
                mIsEnable = true;
                break;
            }
        }
        if (mIsEnable) {
            Button button = (Button) view;
            mSiriusxmDirectTunePresenter.onClickKeypad(button.getText().toString());
            mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
        } else {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
    }

    /**
     * @brief Method to update view on channel available.
     * @param currentChannelNumber : Channel number text.
     */
    @Override
    public void onChannelAvailable(String currentChannelNumber) {
        mGoButton.setActivated(true);
        mGoButton.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_numpad_bt_fg_text_color_1));
        mIsGoButtonActive = true;
        mTextViewArtistName.setClickable(true);
        mEditChannelNumber.setText(currentChannelNumber);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_ON_CHANNEL_AVAILABLE);
    }

    /**
     * @brief Method is used to update UI when channel is not available.
     */
    @Override
    public void onChannelNotAvailable() {
        TraceLog.entryLog();

        mIsGoButtonActive = false;
        mGoButton.setActivated(false);
        mGoButton.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_numpad_bt_disabled_fg_text_color_1));
        mImageViewChannelLogo.setVisibility(View.GONE);
        mTextViewChannelName.setVisibility(View.VISIBLE);
        mTextViewChannelName.setText(SiriusxmUtils
                .getResourceString(getContext(), MediaStringConstants.TEXT_NOT_AVAILABLE));
        mTextViewArtistName.setClickable(false);
        mTextViewBannerType.setVisibility(View.GONE);
        mTextViewArtistName.setText("");
        mTextViewTrackName.setText("");
        mTextViewChannelNumber.setText("");
        mImageViewNowPlayingIndicator.setVisibility(View.INVISIBLE);
        String tempChannelNumber = mEditChannelNumber.getText().toString()
                .replaceAll("^0*", "");
        mEditChannelNumber.setText(tempChannelNumber);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_ON_CHANNEL_NOT_AVAILABLE);
        if (tempChannelNumber.length() == MediaConstants.DIGIT_ONE) {
            mSiriusxmDirectTunePresenter.setCurrentChannelNumber(tempChannelNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for enabling channel number zero in ui.
     */
    @Override
    public void enableNumberZero() {
        mButtonZero.setActivated(true);
        mButtonZero.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_numpad_bt_fg_text_color_1));
    }

    /**
     * @brief Method for disabling channel number zero in ui.
     */
    @Override
    public void disableNumberZero() {
        mButtonZero.setActivated(false);
        mButtonZero.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_numpad_bt_disabled_fg_text_color_1));
    }

    /**
     * @brief Method is used to handle channel logo and update ui.
     * @param channelLogoUri : Uri for channel logo.
     */
    @Override
    public void handleChannelLogo(Uri channelLogoUri) {
        mImageViewChannelLogo.setVisibility(View.GONE);
        mTextViewChannelName.setVisibility(View.GONE);
        if (channelLogoUri != null) {
            mImageViewChannelLogo.setImageURI(null);
            mImageViewChannelLogo.setImageURI(channelLogoUri);
            mChannelLogoUri = channelLogoUri;
            if (mImageViewChannelLogo.getDrawable() != null) {
                mImageViewChannelLogo.setVisibility(View.VISIBLE);
            } else {
                mTextViewChannelName.setVisibility(View.VISIBLE);
                mTextViewChannelName.setText(mSiriusxmDirectTunePresenter
                        .getSelectedDisplayChannelName());
            }
        } else {
            mImageViewChannelLogo.setVisibility(View.GONE);
            mTextViewChannelName.setVisibility(View.VISIBLE);
            mTextViewChannelName.setText(mSiriusxmDirectTunePresenter
                    .getSelectedDisplayChannelName());
        }
    }

    /**
     * @brief Method is to show channel locked full screen modal.
     */
    @Override
    public void showBlockExplicitPopUp() {
        if (mSiriusxmBlockExplicitModalPopup == null) {
            mSiriusxmBlockExplicitModalPopup
                    = new SiriusxmBlockExplicitModalPopup(getContext());
            mSiriusxmBlockExplicitModalPopup.showPopup(null);
            ServiceInterfaceManager.getInstance().getMediaHmiData()
                    .setApplicationType(MediaConstants.ApplicationType.MEDIA_HMI);
            SiriusxmPopupPresenterImpl.getInstance(getContext()).setDismissListener(this);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_DIRECT_TUNE_ON_CHANNEL_AVAILABLE,
                    "mSiriusxmBlockExplicitModalPopup is not null");
        }
    }

    /**
     *  @brief Method to get resource string.
     *  @param resourceName : Resource name.
     */
    @Override
    public String getResourceString(int resourceName) {
        return MediaUtils.getStringResource(mContext, resourceName);
    }

    /**
     * @brief This method will notify the signal state - ie: available or not.
     * @param availability : Boolean availability true or false.
     */
    public void onNotifySignalStateChangeEvent(boolean availability) {
        mSiriusxmDirectTunePresenter.onNotifySignalStateChangeEvent(availability);
    }

    /**
     * @brief This method is called to notify channel list info change event.
     */
    public void onNotifyChannelListChange() {
        TraceLog.log(Log.INFO, TAG, "DirectTune : onNotifyChannelListChange");
        mSiriusxmDirectTunePresenter.onNotifyChannelListChange();
    }

    /**
     * @brief Method is used to enable all keypad buttons.
     */
    private void enableAllKeypadButtons() {
        TraceLog.entryLog();
        mKeypadNumbers.clear();
        mKeypadNumbers.add(MediaConstants.DIGIT_ZERO);
        mKeypadNumbers.add(MediaConstants.DIGIT_ONE);
        mKeypadNumbers.add(MediaConstants.DIGIT_TWO);
        mKeypadNumbers.add(MediaConstants.DIGIT_THREE);
        mKeypadNumbers.add(MediaConstants.DIGIT_FOUR);
        mKeypadNumbers.add(MediaConstants.DIGIT_FIVE);
        mKeypadNumbers.add(MediaConstants.DIGIT_SIX);
        mKeypadNumbers.add(MediaConstants.DIGIT_SEVEN);
        mKeypadNumbers.add(MediaConstants.DIGIT_EIGHT);
        mKeypadNumbers.add(MediaConstants.DIGIT_NINE);
        enableNumbersInKeyBoard(mKeypadNumbers);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.log(Log.INFO, TAG, "SiriusxmDirectTuneFragment onTuneKnobBrowseEnter");
        onClickGoBtn();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "SiriusxmDirectTuneFragment onTuneKnobScrolledRight ");
        channelSeekClick(MediaConstants.SeekDirection.SEEK_NEXT);
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "SiriusxmDirectTuneFragment onTuneKnobScrolledLeft ");
        channelSeekClick(MediaConstants.SeekDirection.SEEK_PREVIOUS);
    }

    /**
     * @brief Method to disable Go button in Direct Tune for Channel 0.
     */
    @Override
    public void disableGoButton() {
        mIsGoButtonActive = false;
        mGoButton.setActivated(false);
        mGoButton.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_numpad_bt_disabled_fg_text_color_1));
        if (mTextViewArtistName != null) {
            mTextViewArtistName.setClickable(false);
        }
        if (mTextViewTrackName != null) {
            mTextViewTrackName.setClickable(false);
        }
    }

    /**
     * @brief Method to enable Go button in Direct Tune for Channel 0.
     */
    @Override
    public void enableGoButton() {
        mGoButton.setActivated(true);
        mGoButton.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_numpad_bt_fg_text_color_1));
        mIsGoButtonActive = true;
        mTextViewArtistName.setClickable(true);
        mTextViewTrackName.setClickable(true);
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int
            band) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onPresetButtonPressed" + index);
        if (isAdded() && index != MediaConstants.INVALID_POSITION) {
            onCloseButtonClick();
        } else {
            TraceLog.log(Log.INFO, TAG, "This is not radio direct tune screen");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for onLongClick event.
     * @param view : Object of view.
     */
    @Override
    public boolean onLongClick(View view) {
        if (view.getId() == R.id.linear_layout_back_space
                || view.getId() == R.id.button_backspace_siriusxm) {
            if (mTimerHandler != null) {
                mTimerHandler.removeCallbacks(mClearNumberRunnable);
                mTimerHandler = null;
            }
            mTimerHandler = new Handler();
            mClearNumberRunnable = this::clearNumbers;
            mTimerHandler.postDelayed(mClearNumberRunnable, MediaConstants.KEYPAD_TIMER_DELAY);
        }
        return true;
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        onCloseButtonClick();
    }

    /**
     * @brief Method used to delete the contents of the edit field when backspace key is pressed.
     */
    private void clearNumbers() {
        TraceLog.entryLog();
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }
        mTimer = new CountDownTimer(MediaConstants.KEYPAD_TIMER_MAX, MediaConstants
                .KEYPAD_TIMER_INTERVAL) {

            @Override
            public void onTick(long millisUntilFinished) {
                onClickSxmBackSpace();
            }

            @Override
            public void onFinish() {
                // Not handled
            }
        };

        TraceLog.log(Log.INFO, TAG, "mTimer not null");
        mTimer.start();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    public void onNotifyLogoUpdateEvent() {
        TraceLog.log(Log.INFO, TAG, "DirectTune : onNotifyLogoUpdateEvent");
        handleChannelLogo(mChannelLogoUri);
    }

    /**
     * @brief This method is called to notify onPopupDismiss.
     */
    @Override
    public void onPopupDismiss() {
        mSiriusxmBlockExplicitModalPopup = null;
    }

    /**
     * @brief Dismiss direct tune pop up.
     */
    @Override
    public void dismissDirectTunePopup() {
        dismiss();
    }
}

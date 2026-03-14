/**
 * @file        RadioPlaybackControlFragment.java
 * @brief       This file contains the implementation of playback controls of Radio fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;

import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for Radio Am/Fm PlaybackControlFragment class.
 *        RadioPlaybackControlFragment contains the implementations for Playback controls like
 *        Seek Up, Seek Down etc. and also extends MediaBaseFragment class.
 */
public class RadioPlaybackControlFragment extends MediaBaseFragment
        implements IRadioPlaybackControlView, View.OnClickListener,
        View.OnLongClickListener, View.OnTouchListener, RadioDirectTuneFragment.IServiceCallBack {

    /**
     * Constant to store error message
     */
    private static final String ERR0R_MESSAGE = "RadioDirectTuneFragment is null or it is not added";

    /**
     * Constant to store message for radio direct tune object
     */
    private static final String MESSAGE_OBJECT_DIRECT_TUNE = "mRadioDirectTuneFragment";

    /**
     * Constant to store error message for event not handled.
     */
    private static final String ERROR_MESSAGE_NOT_HANDLED = "Event not handled";

    /**
     * Constant to store error message for click event not handled.
     */
    private static final String ERROR_MESSAGE_CLICK_NOT_HANDLED = "click event not handled";

    /**
     * To identify the long press.
     */
    private boolean mTouched = false;

    /**
     * To identify the long press next click view.
     */
    private boolean mIsNextLongClicked = false;

    /**
     * To identify the long press previous click view.
     */
    private boolean mIsPrevLongClicked = false;

    /**
     * To identify the long press click view finger move across screen status.
     */
    private boolean mIsViewMove = false;

    /**
     * To identify the long press click view move to swipe screen status.
     */
    private boolean mIsViewPartialSwipe = false;

    /**
     * Interface of PlaybackControlPresenter.
     */
    private IRadioPlaybackControlPresenter mRadioPlaybackControlPresenter;

    /**
     * Fragment variable of RadioDirectTuneFragment.
     */
    private RadioDirectTuneFragment mRadioDirectTuneFragment;

    /**
     * Store current Station details.
     */
    private StationInfo mStationInfo;

    /**
     * To identify the current fragment.
     */
    private boolean mIsCurrentFrag = false;

    /**
     * To identify the fast seek button press.
     */
    private boolean mIsFastSeekButtonPressed = false;

    /**
     * To identify the long click event for fast seek.
     */
    private boolean mIsLongClickFastSeek = false;

    /**
     * To identify the touch view.
     */
    private View mTouchView;


    /**
     * To store previous button linear layout..
     */
    private LinearLayout mPreviousButtonLinearLayout;

    /**
     * To store tune button linear layout..
     */
    private LinearLayout mTuneButtonLinearLayout;

    /**
     * To store next button linear layout..
     */
    private LinearLayout mNextButtonLinearLayout;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store Audio manager object
     */
    private AudioManager mAudioManager;

    /**
     * Variable hold the current frequency before start the fast seek
     */
    private int mFastSeekStartFrequency;

    /**
     * Variable hold the count of fast seek cycle
     */
    private int mBandCycle = MediaConstants.CONST_ZERO;

    /**
     * Variable to store the last click time of tune button.
     */
    private long mLastClickTime = MediaConstants.CONST_ZERO;


    /**
     * @brief Radio Playback Control fragment Constructor.
     */
    public RadioPlaybackControlFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioPlaybackControlPresenter = new RadioPlaybackControlPresenterImpl(this);
        initBaseFragment(mRadioPlaybackControlPresenter);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioPlaybackControlFragment.class.getSimpleName());
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : object of LayoutInflater.
     * @param  container : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View : return View.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_radio_playback_control, container, false);
        mTuneButtonLinearLayout = view.findViewById(R.id.image_tune_icon_linear_layout);
        mNextButtonLinearLayout = view.findViewById(R.id.image_next_icon_linear_layout);
        mPreviousButtonLinearLayout = view.findViewById(R.id.image_previous_icon_linear_layout);
        mTuneButtonLinearLayout.setOnClickListener(RadioPlaybackControlFragment.this);
        mNextButtonLinearLayout.setOnClickListener(RadioPlaybackControlFragment.this);
        mNextButtonLinearLayout.setOnLongClickListener(RadioPlaybackControlFragment.this);
        mNextButtonLinearLayout.setOnTouchListener(RadioPlaybackControlFragment.this);
        mPreviousButtonLinearLayout.setOnClickListener(RadioPlaybackControlFragment.this);
        mPreviousButtonLinearLayout.setOnLongClickListener(RadioPlaybackControlFragment.this);
        mPreviousButtonLinearLayout.setOnTouchListener(RadioPlaybackControlFragment.this);
        mRadioPlaybackControlPresenter.setCancelSeek(false);
        mNextButtonLinearLayout.setSoundEffectsEnabled(false);
        mPreviousButtonLinearLayout.setSoundEffectsEnabled(false);
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to destroy the view.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
    }

    /**
     * @brief Fragment Lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        TraceLog.log(Log.INFO, TAG, "onDestroyView");
        mAudioManager = null;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_DESTROY);
    }

    /**
     * @brief Function used to add DirectTune Fragment.
     */
    private void addDirectTune() {
        TraceLog.entryLog();
        if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
            mRadioPlaybackControlPresenter.showKeySenseEntertainmentPopup();
        } else {
            unMuteAudio();
            FragmentManager fragmentManager = getFragmentManager();
            Fragment dialogFragment = getFragmentManager().findFragmentByTag(
                    MediaConstants.RADIO_DIRECT_TUNE_FRAGMENT_TAG);
            if (dialogFragment == null) {
                mStationInfo = mRadioPlaybackControlPresenter.getRadioStationInfo();
                if (fragmentManager != null && mStationInfo != null) {
                    if (mStationInfo.isDabLink()) {
                        MetaInfo metaInfo = mRadioPlaybackControlPresenter.getLinkMetadataInfo();
                        if (metaInfo != null && metaInfo.getStationInfo() != null) {
                            mStationInfo = metaInfo.getStationInfo();
                        }
                    }
                    Bundle params = new Bundle();
                    params.putBoolean(MediaConstants.AM, false);
                    int currentSource = mStationInfo.getBandMode();
                    params.putInt(MediaConstants.BAND, currentSource);
                    if (mStationInfo.getBandMode() == Constants.SourceType.RADIO_FM) {
                        params.putString(MediaConstants.FREQUENCY, String.valueOf(RadioUtils
                                .getFreqForStationInfo(mStationInfo)));

                    } else if (mStationInfo.getBandMode() == Constants.SourceType.RADIO_AM) {
                        params.putString(MediaConstants.FREQUENCY, String.valueOf(mStationInfo
                                .getFrequency()));
                    } else {
                        mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                                "band not valid one");
                    }
                    mRadioDirectTuneFragment = new RadioDirectTuneFragment();
                    mRadioDirectTuneFragment.setPlaybackControlInstance(this);
                    mRadioDirectTuneFragment.setArguments(params);
                    FragmentTransaction fragmentTransaction = getFragmentManager()
                            .beginTransaction();
                    mRadioDirectTuneFragment.show(fragmentTransaction, MediaConstants.RADIO_DIRECT_TUNE_FRAGMENT_TAG);
                } else {
                    mLogUtility.warn(MediaHmiLogIds
                            .RADIO_PLAYBACK_CONTROL_FRAGMENT_ADD_DIRECT_TUNE_EXCEPTION);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds
                        .RADIO_PLAYBACK_CONTROL_FRAGMENT_ADD_DIRECT_TUNE_EXCEPTION);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "RadioPlaybackControlFragment onTouch " + event.getAction());
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_TOUCH_EVENT,
                event.getAction());
        switch (event.getAction()) {
            case MotionEvent.ACTION_MOVE:
                if (view.getId() == R.id.image_next_icon_linear_layout
                        || view.getId() == R.id.image_previous_icon_linear_layout) {
                    LinearLayout linearLayout = getActivity().findViewById(view.getId());
                    float x = event.getX();
                    float y = event.getY();
                    boolean isInside = (x > 0 && x < linearLayout.getWidth() && y > 0 && y < linearLayout.getHeight());
                    if (!isInside) {
                        cancelFastSeekHold(view);
                    }
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                cancelFastSeekHold(view);
                mIsViewMove = false;
                break;

            case MotionEvent.ACTION_UP:
                view.setClickable(true);
                view.setLongClickable(true);
                mIsViewMove = false;
                break;

            case MotionEvent.ACTION_DOWN:
                if (view.getId() == R.id.image_next_icon_linear_layout
                        || view.getId() == R.id.image_previous_icon_linear_layout) {
                    if (mAudioManager != null) {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                    }
                }
                break;

            default:
                break;
        }
        return false;
    }

    /**
     * @brief Method to cancel the fast seek hold while move away from widget
     */
    private void cancelFastSeekHold(View view) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_CANCEL_FAST_SEEK_HOLD,
                 " mIsViewMove :  " + mIsViewMove + "mIsLongClickFastSeek : "
                        + mIsLongClickFastSeek + " FastSeekProgress: "
                        + mRadioPlaybackControlPresenter.getFastSeekProgress());
        if (!mIsViewMove && mIsLongClickFastSeek && mRadioPlaybackControlPresenter.getFastSeekProgress()) {
            killTimer();
            mIsFastSeekButtonPressed = false;
            mIsLongClickFastSeek = false;
            mIsViewMove = true;
            int viewId = view.getId();
            if (viewId == R.id.image_previous_icon_linear_layout) { // Called when the previous touch is released
                onPrevActionCanceled();
            } else if (viewId == R.id.image_next_icon_linear_layout) { // Called when the next touch is released
                onNextActionCanceled();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_NOT_HANDLED);
            }
            mRadioPlaybackControlPresenter.setCancelSeek(false);
            mRadioPlaybackControlPresenter.setFastSeekScrollStatus(false);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Seek API not triggered");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public boolean onLongClick(View view) {
        TraceLog.entryLog();
        mTouchView = view;
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_ON_LONG_CLICK);
        if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
            mRadioPlaybackControlPresenter.showKeySenseEntertainmentPopup();
        } else {
            if (view.getId() == R.id.image_next_icon_linear_layout
                    || view.getId() == R.id.image_previous_icon_linear_layout) {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "RadioPlaybackControlFragment onLongClick");
                if (mRadioPlaybackControlPresenter.getActiveButtonAction()
                        == RadioConstants.ActiveButtonAction.SWC_FAST_SEEK) {
                    mRadioPlaybackControlPresenter.stopTuneScan();
                } else if (mRadioPlaybackControlPresenter.getActiveButtonAction()
                        == RadioConstants.ActiveButtonAction.SWC_SEEK) {
                    mRadioPlaybackControlPresenter.cancelSeek();
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "No active button action");
                }
                mRadioPlaybackControlPresenter.requestRadioMuteState();
                mIsFastSeekButtonPressed = true;
                startTimer(view);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_CLICK_NOT_HANDLED);
            }
        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        view.setLongClickable(true);
        mTouchView = view;
        boolean seekStatus = mRadioPlaybackControlPresenter.getSeekProgress();
        boolean fastSeekStatus = mRadioPlaybackControlPresenter.getFastSeekProgress();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_ON_CLICK_SEEK_STATUS, seekStatus);
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_ON_CLICK_FASTSEEK_STATUS, fastSeekStatus);
        if (view.getId() == R.id.image_next_icon_linear_layout
                || view.getId() == R.id.image_previous_icon_linear_layout) {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mRadioPlaybackControlPresenter.showKeySenseEntertainmentPopup();
            } else {
                unMuteAudio();
                TraceLog.log(Log.INFO, TAG, "mBandCycle : " + mBandCycle);
                //During the fast seek time, After complete two cycle should not call seek API
                TraceLog.log(Log.INFO, MediaConstants.TAG, "RadioPlaybackControlFragment mBandCycle "
                        + mBandCycle + " mIsFastSeekButtonPressed " + mIsFastSeekButtonPressed
                        + " fastSeekStatus " + fastSeekStatus);
                if (mBandCycle != RadioConstants.BAND_TRAVERSAL_TIMES
                        && !(mIsFastSeekButtonPressed && !fastSeekStatus)) {
                    onActionCancel(view);
                } else {
                    mRadioPlaybackControlPresenter.setFastSeekScrollStatus(false);
                    mBandCycle = RadioConstants.DEFAULT_VALUE;
                    mIsNextLongClicked = false;
                    mIsPrevLongClicked = false;
                }
            }
        } else if (view.getId() == R.id.image_tune_icon_linear_layout) {
            if (SystemClock.elapsedRealtime() - mLastClickTime
                    < MediaConstants.TUNE_BUTTON_CLICK_INTERVAL) {
                mLogUtility.info(DabHmiLogIds.DIRECT_TUNE_BUTTON_CLICK_EVENT_IGNORED);
                return;
            }
            mLogUtility.info(DabHmiLogIds.DIRECT_TUNE_BUTTON_CLICK_EVENT_HANDLED);
            mLastClickTime = SystemClock.elapsedRealtime();
            if (seekStatus) {
                mIsCurrentFrag = true;
                mRadioPlaybackControlPresenter.stopSeek();
            } else if (fastSeekStatus) {
                mIsCurrentFrag = true;
                mRadioPlaybackControlPresenter.stopTuneScan();
            } else {
                addDirectTune();
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_CLICK_NOT_HANDLED);
            killTimer();
        }
        mIsFastSeekButtonPressed = false;
        TraceLog.exitLog();
    }


    /**
     * @brief To notify station change.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (mRadioDirectTuneFragment != null
                && mRadioDirectTuneFragment.isAdded()) {
            RadioDirectTuneFragment.IServiceCallBack stationChange = RadioDirectTuneFragment
                    .getIServiceCallBack();
            if (stationChange != null && stationInfo != null && !stationInfo.isServiceLink()) {
                mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_INTERFACE,
                        "onStationChange called");
                stationChange.onStationChange(stationInfo);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to tune frequency entered by user.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        // Checking whether the current fragment is visible or not.
        if (mRadioPlaybackControlPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
            // Event of browse enter key press.
        } else if (mRadioPlaybackControlPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.DIRECT_TUNE_FRAGMENT) {
            // Checking RadioDirectTuneFragment instance.
            if (mRadioDirectTuneFragment != null && isAdded()) {
                mRadioDirectTuneFragment.onTuneComplete(stationInfo);
            } else {
                // Event of browse enter key press.
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "onTuneComplete :" + MESSAGE_OBJECT_DIRECT_TUNE);
            }
        } else {
            // Event of browse enter key press.
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onTuneComplete action not required");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify tune scan continue for fast seek.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneScanContinue(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (mFastSeekStartFrequency == stationInfo.getFrequency()) {
            mBandCycle = mBandCycle + 1;
            if (mBandCycle == RadioConstants.BAND_TRAVERSAL_TIMES) {
                mIsLongClickFastSeek = false;
            }
        }

        // Checking whether the current fragment is visible or not.
        if (mRadioPlaybackControlPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
            // Event of browse enter key press.
        } else if (mRadioDirectTuneFragment != null && mRadioDirectTuneFragment.isAdded()) {
            mRadioDirectTuneFragment.loadFrequency(stationInfo);
        } else {
            // Event of browse enter key press.
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "onTuneScanContinue :" + MESSAGE_OBJECT_DIRECT_TUNE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        // Checking whether the current fragment is visible or not.
        if (mRadioPlaybackControlPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.DIRECT_TUNE_FRAGMENT) {
            // Checking RadioDirectTuneFragment instance.
            if (mRadioDirectTuneFragment != null && isAdded()) {
                if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                    mRadioPlaybackControlPresenter.showKeySenseEntertainmentPopup();
                } else {
                    mRadioDirectTuneFragment.onTuneKnobBrowseEnter();
                }
            } else {
                // Event of browse enter key press.
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "onTuneKnobBrowseEnter :" + MESSAGE_OBJECT_DIRECT_TUNE);
            }
        } else {
            // Event of browse enter key press.
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Tune knob browse enter action not required:"
                    + mRadioPlaybackControlPresenter.getCurrentFragment());
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.entryLog();
        if (mRadioPlaybackControlPresenter.getActiveButtonAction()
                != RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK) {
            super.onTuneKnobScrolledRight(stepSize);
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right in radio play control");
            int currentFragment = mRadioPlaybackControlPresenter.getCurrentFragment();
            TraceLog.log(Log.INFO, TAG, "Current Fragment in radio Play Control Frag"
                    + currentFragment);
            // Checking whether the current fragment is visible or not.
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_RADIO_PLY_BCK_FRGMNT_TUNEKNOB_RIGHT,
                    currentFragment);
            if ((currentFragment == MediaConstants.FragmentsTag.PLAYING_FRAGMENT)
                    || (currentFragment == MediaConstants.FragmentsTag.SOURCE_FRAGMENT)) {
                if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                    mRadioPlaybackControlPresenter.showKeySenseEntertainmentPopup();
                } else {
                    // Event of scroll right.
                    TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in playback");
                    unMuteAudio();
                    // Change to next station.
                    onScrolledRight(stepSize);
                    mRadioPlaybackControlPresenter.setSeekProgress(false);
                }
            } else if (currentFragment == MediaConstants.FragmentsTag.DIRECT_TUNE_FRAGMENT) {
                if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                    mRadioPlaybackControlPresenter.showKeySenseEntertainmentPopup();
                } else {
                    // Checking RadioDirectTuneFragment instance.
                    if (mRadioDirectTuneFragment != null && isAdded()) {
                        mRadioDirectTuneFragment.onTuneKnobScrolledRight(stepSize);
                    } else {
                        // Event of browse enter key press.
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "onTuneKnobScrolledRight :" + MESSAGE_OBJECT_DIRECT_TUNE);
                    }
                    mRadioPlaybackControlPresenter.setSeekProgress(false);
                }
            } else {
                // Event of scroll right.
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Tune knob scroll right action not required:"
                        + mRadioPlaybackControlPresenter.getCurrentFragment());
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_FRAGMENT_TUNE_RIGHT_NOT_HANDLED);
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "onTuneKnobScrolledRight touch fast seek ongoing");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.entryLog();
        if (mRadioPlaybackControlPresenter.getActiveButtonAction()
                != RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK) {
            super.onTuneKnobScrolledLeft(stepSize);
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left in radio play control");
            int currentFragment = mRadioPlaybackControlPresenter.getCurrentFragment();
            TraceLog.log(Log.INFO, TAG, "Current Fragment in radio Play Control Frag"
                    + currentFragment);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_RADIO_PLY_BCK_FRGMNT_TUNEKNOB_LEFT,
                    currentFragment);
            // Checking whether the current fragment is visible or not.
            if ((currentFragment == MediaConstants.FragmentsTag.PLAYING_FRAGMENT)
                    || (currentFragment == MediaConstants.FragmentsTag.SOURCE_FRAGMENT)) {
                if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                    mRadioPlaybackControlPresenter.showKeySenseEntertainmentPopup();
                } else {
                    // Event of scroll left.
                    TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in playback");
                    unMuteAudio();
                    // Change to previous station.
                    onScrolledLeft(stepSize);
                    mRadioPlaybackControlPresenter.setSeekProgress(false);
                }
            } else if (currentFragment == MediaConstants.FragmentsTag.DIRECT_TUNE_FRAGMENT) {
                if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                    mRadioPlaybackControlPresenter.showKeySenseEntertainmentPopup();
                } else {
                    // Checking RadioDirectTuneFragment instance.
                    if (mRadioDirectTuneFragment != null && isAdded()) {
                        mRadioDirectTuneFragment.onTuneKnobScrolledLeft(stepSize);
                    } else {
                        // Event of browse enter key press.
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "onTuneKnobScrolledLeft :" + MESSAGE_OBJECT_DIRECT_TUNE);
                    }
                    mRadioPlaybackControlPresenter.setSeekProgress(false);
                }
            } else {
                // Event of scroll left.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                        + mRadioPlaybackControlPresenter.getCurrentFragment());
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_FRAGMENT_TUNE_LEFT_NOT_HANDLED);
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "onTuneKnobScrolledLeft touch fast seek ongoing");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unmute audio while tunning if it is in mute state.
     */
    private void unMuteAudio() {
        TraceLog.entryLog();
        mRadioPlaybackControlPresenter.requestRadioMuteState();
        TraceLog.exitLog();
    }

    /**
     * @brief     Method for changing next frequency.
     * @param     stepSize : Rotated step size of tune knob.
     * @exception NumberFormatException : handled number format exception.
     */
    public void onScrolledRight(int stepSize) {
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_RIGHT,
                stepSize);
        TraceLog.entryLog();
        if (mRadioPlaybackControlPresenter.getSeekProgress()) {
            mRadioPlaybackControlPresenter.stopSeek();
        } else if (mRadioPlaybackControlPresenter.getFastSeekProgress()) {
            mRadioPlaybackControlPresenter.stopTuneScan();
        } else {
            try {
                mStationInfo = mRadioPlaybackControlPresenter.getRadioStationInfo();
                if (mStationInfo != null) {
                    boolean isServiceLink = mStationInfo.isServiceLink();
                    mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_RIGHT_IS_SERVICE_LINK,
                            isServiceLink);
                    if (isServiceLink) {
                        MetaInfo metaInfo = mRadioPlaybackControlPresenter.getLinkMetadataInfo();
                        if (metaInfo != null && metaInfo.getStationInfo() != null) {
                            mStationInfo = metaInfo.getStationInfo();
                        } else {
                            TraceLog.log(Log.INFO, TAG, "metaInfo is null onScrolled right");
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Not Service link");
                    }
                    mRadioPlaybackControlPresenter.step(RadioConstants.Direction.DIRECTION_UP,
                            RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency(), stepSize);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "stationInfo is null onScrolledRight");
                    TraceLog.log(Log.INFO, TAG, "stationInfo is null onScrolledRight");
                }
                mRadioPlaybackControlPresenter.setLowestIndexPreset(true);
            } catch (NumberFormatException exception) {
                TraceLog.exceptionLog("onTuneKnobScrolledRight: ", exception);
                mLogUtility.warn(MediaHmiLogIds
                        .RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_RIGHT_EXCEPTION);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief     Method for changing previous frequency.
     * @param     stepSize : Rotated step size of tune knob.
     * @exception NumberFormatException : handled number format exception.
     */
    public void onScrolledLeft(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_LEFT,
                stepSize);
        if (mRadioPlaybackControlPresenter.getSeekProgress()) {
            mRadioPlaybackControlPresenter.stopSeek();
        } else if (mRadioPlaybackControlPresenter.getFastSeekProgress()) {
            mRadioPlaybackControlPresenter.stopTuneScan();
        } else {
            try {
                mStationInfo = mRadioPlaybackControlPresenter.getRadioStationInfo();
                if (mStationInfo != null) {
                    boolean isServiceLink = mStationInfo.isServiceLink();
                    mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_LEFT_IS_SERVICE_LINK,
                            isServiceLink);
                    if (isServiceLink) {
                        MetaInfo metaInfo = mRadioPlaybackControlPresenter.getLinkMetadataInfo();
                        if (metaInfo != null && metaInfo.getStationInfo() != null) {
                            mStationInfo = metaInfo.getStationInfo();
                        } else {
                            TraceLog.log(Log.INFO, TAG, "metaInfo is null onScrolled Left");
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Not Service link");
                    }
                    mRadioPlaybackControlPresenter.step(RadioConstants.Direction.DIRECTION_DOWN,
                            RadioConstants.SeekMode.SEEK_MODE_NORMAL, mStationInfo.getFrequency(), stepSize);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "stationInfo is null onScrolled Left");
                    TraceLog.log(Log.INFO, TAG, "stationInfo is null onScrolled Left");
                }
                mRadioPlaybackControlPresenter.setLowestIndexPreset(true);
            } catch (NumberFormatException exception) {
                TraceLog.exceptionLog("onTuneKnobScrolledLeft: ", exception);
                mLogUtility.warn(MediaHmiLogIds
                        .RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SCROLL_LEFT_EXCEPTION);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to start timer while the user long press on the seek button.
     * @param view : object of the view.
     */
    private void startTimer(View view) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_START_TIMER);
        if (mRadioPlaybackControlPresenter.getSeekProgress()) {
            mRadioPlaybackControlPresenter.cancelSeek();
        } else if (mRadioPlaybackControlPresenter.getFastSeekProgress()) {
            mRadioPlaybackControlPresenter.cancelTuneScan();
        } else {
            mTouched = true;
            mRadioPlaybackControlPresenter.setFastSeekScrollStatus(mTouched);
            // Called when request for radio fast seek
            onRadioFastSeekPressed(view);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to stop the timer when user releases long press or
     *        after passing through the entire band two times
     */
    private void killTimer() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_KILL_TIMER);
        mIsLongClickFastSeek = false;
        mIsPrevLongClicked = false;
        mIsNextLongClicked = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mFragmentLog.logOnResume();
        boolean seekProgressStatus = mRadioPlaybackControlPresenter.getSeekProgressStatus();
        boolean seekFastProgressStatus = mRadioPlaybackControlPresenter.getFastSeekProgressStatus();
        mRadioPlaybackControlPresenter.setSeekProgress(seekProgressStatus);
        mLogUtility.info(MediaHmiLogIds.PLAYBACK_CONTROL_FRAGMENT_CURRENT_SEEK_PROGRESS_STATUS,
                seekProgressStatus);
        mLogUtility.info(MediaHmiLogIds.PLAYBACK_CONTROL_FRAGMENT_CURRENT_FAST_SEEK_PROGRESS_STATUS,
                seekFastProgressStatus);
        if (seekFastProgressStatus) {
            mRadioPlaybackControlPresenter.cancelTuneScan();
            mRadioPlaybackControlPresenter.setFastSeekProgress(false);
            mRadioPlaybackControlPresenter.setFastSeekScrollStatus(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when request for radio fast seek.
     * @param view : object of the view.
     */
    private void onRadioFastSeekPressed(View view) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_ON_RADIO_FASTSEEK_PRESSED);
        StationInfo stationInfo = mRadioPlaybackControlPresenter.getRadioStationInfo();
        if (stationInfo != null) {
            mFastSeekStartFrequency = stationInfo.getFrequency();
            int viewId = view.getId();
            mIsLongClickFastSeek = true;
            mBandCycle = RadioConstants.DEFAULT_VALUE;
            if (viewId == R.id.image_previous_icon_linear_layout) {
                mIsPrevLongClicked = true;
                mRadioPlaybackControlPresenter.setFastSeekScrollStatus(true);
                mRadioPlaybackControlPresenter.tuneScan(RadioConstants.Direction.DIRECTION_DOWN,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL, false);
                mRadioPlaybackControlPresenter.setFastSeekProgress(true);
                mRadioPlaybackControlPresenter.setCancelSeek(false);
            } else if (viewId == R.id.image_next_icon_linear_layout) {
                mIsNextLongClicked = true;
                mRadioPlaybackControlPresenter.setFastSeekScrollStatus(true);
                mRadioPlaybackControlPresenter.tuneScan(RadioConstants.Direction.DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL, false);
                mRadioPlaybackControlPresenter.setFastSeekProgress(true);
                mRadioPlaybackControlPresenter.setCancelSeek(false);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_CLICK_NOT_HANDLED);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the touch is released.
     * @param view : object of the view.
     */
    private void onActionCancel(View view) {
        TraceLog.entryLog();
        boolean seekStatus = mRadioPlaybackControlPresenter.getSeekProgress();
        boolean fastSeekProgressStatus = mRadioPlaybackControlPresenter.getFastSeekProgressStatus();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_ON_ACTION_CANCEL_LONG_CLICK_STATUS,
                mIsLongClickFastSeek);
        if (seekStatus) {
            mRadioPlaybackControlPresenter.cancelSeek();
        } else if (fastSeekProgressStatus && !mIsLongClickFastSeek) {
            mRadioPlaybackControlPresenter.cancelTuneScan();
        } else {
            if (!mRadioPlaybackControlPresenter.getCancelSeek() || fastSeekProgressStatus) {
                int viewId = view.getId();
                mIsLongClickFastSeek = false;
                if (viewId == R.id.image_previous_icon_linear_layout) { // Called when the previous touch is released
                    onPrevActionCanceled();
                } else if (viewId == R.id.image_next_icon_linear_layout) { // Called when the next touch is released
                    onNextActionCanceled();
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_NOT_HANDLED);
                }
                killTimer();
                mTouched = false;
                mRadioPlaybackControlPresenter.setFastSeekScrollStatus(mTouched);
                mRadioPlaybackControlPresenter.setFastSeekProgress(false);
            }
            mRadioPlaybackControlPresenter.setCancelSeek(false);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the previous touch is released.
     */
    private void onPrevActionCanceled() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_ON_PREVIOUS_ACTION_CANCELED,
                " mIsNextLongClicked :  " + mIsNextLongClicked);
        if (mIsNextLongClicked) {
            mRadioPlaybackControlPresenter.cancelTuneScan();
        } else {
            mIsPrevLongClicked = false;
            mRadioPlaybackControlPresenter.setLowestIndexPreset(true);
            mRadioPlaybackControlPresenter.setCancelSeek(false);
            mRadioPlaybackControlPresenter.setFastSeekProgress(false);
            mRadioPlaybackControlPresenter.setSeekProgress(true);
            mRadioPlaybackControlPresenter.seek(RadioConstants.Direction.DIRECTION_DOWN,
                    RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the next touch is released.
     */
    private void onNextActionCanceled() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_ON_NEXT_ACTION_CANCELED,
                " mIsPrevLongClicked :  " + mIsPrevLongClicked);
        if (mIsPrevLongClicked) {
            mRadioPlaybackControlPresenter.cancelTuneScan();
        } else {
            mIsNextLongClicked = false;
            mRadioPlaybackControlPresenter.setLowestIndexPreset(true);
            mRadioPlaybackControlPresenter.setCancelSeek(false);
            mRadioPlaybackControlPresenter.setFastSeekProgress(false);
            mRadioPlaybackControlPresenter.setSeekProgress(true);
            mRadioPlaybackControlPresenter.seek(RadioConstants.Direction.DIRECTION_UP,
                    RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : Seek status success or cancelled.
     * @param  stationInfo : Object of StationInfo.
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        mNextButtonLinearLayout.setEnabled(true);
        mPreviousButtonLinearLayout.setEnabled(true);
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SEEK_COMPLETE_RESULT,
                result);
        mRadioPlaybackControlPresenter.setCancelSeek(false);
        if (result == RadioConstants.SeekResult.SEEK_RESULT_STOP) {
            mRadioPlaybackControlPresenter.setSeekProgress(false);
            if (mIsCurrentFrag) {
                addDirectTune();
            }
            mIsCurrentFrag = false;
        } else if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
            mRadioPlaybackControlPresenter.setSeekProgress(false);
            mRadioPlaybackControlPresenter.setCancelSeek(false);
            mRadioPlaybackControlPresenter.setLowestIndexPreset(false);
            boolean isTouchFastSeek = (mRadioPlaybackControlPresenter.getActiveButtonAction()
                    == RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK);
            mLogUtility.info(MediaHmiLogIds
                    .RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_SEEK_COMPLETE_TOUCH_FAST_SEEK, isTouchFastSeek);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "onSeekComplete isTouchFastSeek "
                    + isTouchFastSeek);
            if (mIsLongClickFastSeek && !isTouchFastSeek) {
                mIsLongClickFastSeek = false;
                mIsPrevLongClicked = false;
                mIsNextLongClicked = false;
                startTimer(mTouchView);
            }
            if (mRadioPlaybackControlPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.DIRECT_TUNE_FRAGMENT) {
                // Checking RadioDirectTuneFragment instance.
                if (mRadioDirectTuneFragment != null && isAdded()) {
                    mRadioDirectTuneFragment.onSeekComplete(result, stationInfo);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "onSeek Cancel :" + MESSAGE_OBJECT_DIRECT_TUNE);
                }
            }
        } else if (result == RadioConstants.SeekResult.SEEK_RESULT_SUCCESS) {
            if (mRadioPlaybackControlPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.DIRECT_TUNE_FRAGMENT) {
                // Checking RadioDirectTuneFragment instance.
                if (mRadioDirectTuneFragment != null && isAdded()) {
                    mRadioDirectTuneFragment.onSeekComplete(result, stationInfo);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "onSeekComplete :" + MESSAGE_OBJECT_DIRECT_TUNE);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Current status of the seek" + result);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when the fast seek is cancelled or stopped.
     * @param result : status of the fast seek.
     * @param stationInfo : object of StationInfo.
     */
    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PLAYBACK_CONTROL_FRAGMENT_ON_TUNE_SCAN_COMPLETE,
                result);
        boolean isTouchFastSeek = (mRadioPlaybackControlPresenter.getActiveButtonAction()
                == RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK);
        mLogUtility.info(MediaHmiLogIds
                .RADIO_PLAYBACK_FRAGMENT_ON_TUNE_SCAN_COMPLETE_TOUCH_FAST_SEEK, isTouchFastSeek);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "onTuneScanComplete isTouchFastSeek "
                + isTouchFastSeek);
        if (!isTouchFastSeek) {
            mRadioPlaybackControlPresenter.setSeekProgress(false);
            mRadioPlaybackControlPresenter.setFastSeekProgress(false);
            mRadioPlaybackControlPresenter.setFastSeekScrollStatus(false);
            if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
                if (mIsPrevLongClicked || mIsNextLongClicked) {
                    mIsPrevLongClicked = false;
                    mIsNextLongClicked = false;
                    mRadioPlaybackControlPresenter.setCancelSeek(true);
                }
                mNextButtonLinearLayout.setEnabled(true);
                mPreviousButtonLinearLayout.setEnabled(true);
            } else if (result == RadioConstants.SeekResult.SEEK_RESULT_STOP) {
                mRadioPlaybackControlPresenter.setCancelSeek(true);
                if (mIsCurrentFrag) {
                    addDirectTune();
                }
                killTimer();
                mIsCurrentFrag = false;
            } else {
                TraceLog.log(Log.INFO, TAG, "Current status of the tune scan complete " + result);
            }
            mIsPrevLongClicked = false;
            mIsNextLongClicked = false;
            mIsLongClickFastSeek = false;
            mBandCycle = RadioConstants.DEFAULT_VALUE;
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "isTouchFastSeek ongoing");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify band change.
     * @param sourceStateInfo : object of SourceStateInfo class.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (sourceStateInfo != null) {
            TraceLog.log(Log.INFO, TAG, "band : " + sourceStateInfo.getSourceType());
            mLogUtility.info(MediaHmiLogIds.RADIO_PLAY_BACK_CONTROL_ONWAVEBANDCHNAGED,
                    +sourceStateInfo.getSourceType());
            if (mRadioDirectTuneFragment != null
                    && mRadioDirectTuneFragment.isAdded()) {
                RadioDirectTuneFragment.IServiceCallBack stationChange = RadioDirectTuneFragment
                        .getIServiceCallBack();
                if (stationChange != null) {
                    mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_INTERFACE,
                            "onWaveBandChanged called");
                    stationChange.onWaveBandChanged(sourceStateInfo);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "sourceStateInfo & stationChange");
                }
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_AUDIO_STATE, index);
        TraceLog.log(Log.INFO, TAG, "onAudioStateChanged : " + index);
        if (mRadioDirectTuneFragment != null
                && mRadioDirectTuneFragment.isAdded()) {
            RadioDirectTuneFragment.IServiceCallBack serviceCallBack = RadioDirectTuneFragment
                    .getIServiceCallBack();
            if (serviceCallBack != null) {
                mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_INTERFACE,
                        "onAudioStateChanged called");
                serviceCallBack.onPresetButtonPressed(index);
            } else {
                mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_INTERFACE,
                        "serviceCallBack is null");
                TraceLog.log(Log.INFO, TAG, "serviceCallBack is null");
            }
        }
    }

    /**
     * @brief This method will be invoked when a page is selected.
     * @param position : Position of the selected page.
     */
    public void onPageSelected(int position) {
        TraceLog.entryLog();
        mIsViewPartialSwipe = true;
        TraceLog.log(Log.INFO, TAG, "onPageSelected position : " + position);
        if (position == 1) {
            mIsViewPartialSwipe = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current Keysense status.
     * @return int : Current Keysense status.
     */
    private int getKeySenseMuteStatus() {
        int keysenseStatus;
        if (MediaUtils.isSeven(getContext())) {
            keysenseStatus = mRadioPlaybackControlPresenter.getKeySenseMuteStatus();
        } else {
            keysenseStatus = RadioConstants.KeySenseMuteStatus.MUTE_OFF;
        }
        return keysenseStatus;
    }

    /**
     * @brief This method will be invoked when a page is unselected.
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (mRadioPlaybackControlPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
            if (mRadioPlaybackControlPresenter.getSeekProgress()) {
                mRadioPlaybackControlPresenter.cancelSeek();
            } else if (mRadioPlaybackControlPresenter.getFastSeekProgressStatus()
                    && !mIsLongClickFastSeek) {
                mRadioPlaybackControlPresenter.cancelTuneScan();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onPageUnSelected seek progress is false");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onPageUnSelected playing fragment API not triggered");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be called when a page in the view pager start swiping.
     */
    public void onPageSwipeInitiated() {
        TraceLog.log(Log.INFO, TAG, "onPageSwipeInitiated");
        mIsFastSeekButtonPressed = false;
        mLogUtility.info(MediaHmiLogIds.RADIO_DRAG_SEEK_BUTTON_PAGE_SWIPE_EVENT,
                " mIsViewPartialSwipe : " + mIsViewPartialSwipe
                        + " mTouchView :  " + mTouchView + "mIsLongClickFastSeek : "
                        + mIsLongClickFastSeek + " FastSeekProgress: "
                        + mRadioPlaybackControlPresenter.getFastSeekProgress());
        if (!mIsViewPartialSwipe && mTouchView != null && mIsLongClickFastSeek
                && mRadioPlaybackControlPresenter.getFastSeekProgress()) {
            mTouchView.setLongClickable(false);
            mIsViewPartialSwipe = true;
            mIsLongClickFastSeek = false;
            mIsPrevLongClicked = false;
            mIsNextLongClicked = false;
            int viewId = mTouchView.getId();
            if (viewId == R.id.image_previous_icon_linear_layout) { // Called when the previous touch is released
                onPrevActionCanceled();
            } else if (viewId == R.id.image_next_icon_linear_layout) { // Called when the next touch is released
                onNextActionCanceled();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_NOT_HANDLED);
            }
            mRadioPlaybackControlPresenter.setCancelSeek(false);
            mRadioPlaybackControlPresenter.setFastSeekScrollStatus(false);
            mTouchView.setLongClickable(true);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Seek API not triggered");
        }
    }

    /**
     * @brief Method to represent onClose of direct tune fragment
     */
    @Override
    public void onClose() {
        TraceLog.entryLog();
        mLastClickTime = MediaConstants.CONST_ZERO;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss direct tune fragment if added.
     */
    public void dismissDirectTune() {
        TraceLog.entryLog();
        if (mRadioDirectTuneFragment != null && mRadioDirectTuneFragment.isAdded()) {
            mRadioDirectTuneFragment.onClickClose();
            mRadioDirectTuneFragment = null;
        }
        TraceLog.exitLog();
    }

}



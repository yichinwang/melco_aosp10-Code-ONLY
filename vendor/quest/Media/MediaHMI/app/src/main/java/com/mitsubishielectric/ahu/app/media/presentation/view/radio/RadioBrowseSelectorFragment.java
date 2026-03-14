/**
 * @file        RadioBrowseSelectorFragment.java
 * @brief       This file contains the radio browse selector fragment implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Vivek Mampilly
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseSelectorPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowseSelectorPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for RadioBrowseSelectorFragment class.
 *        It contains the implementations required to fulfill the fragments of RadioBrowse.
 */
public class RadioBrowseSelectorFragment extends MediaBaseFragment
        implements IBasePager, IRadioBrowseSelectorView, View.OnClickListener, View.OnTouchListener {

    /**
     * Variable for keeping default value.
     */
    private static final int DEFAULT = -1;

    /**
     * Variable for keeping preset value.
     */
    private static final int PRESET = 1;

    /**
     * Variable for keeping scan value.
     */
    private static final int SCAN = 2;

    /**
     * Variable for keeping IRadioBrowseSelectorListener object.
     */
    private IRadioBrowseSelectorListener mRadioBrowseSelectorListener;

    /**
     * Variable for keeping IRadioBrowseSelectorPresenter object.
     */
    private IRadioBrowseSelectorPresenter mRadioBrowsePresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT;

    /**
     * Variable to store object of ScrollView for parent.
     */
    private ScrollView mScrollViewParent;

    /**
     * Variable to store object of LinearLayout for scan.
     */
    private LinearLayout mLinearLayoutScan;

    /**
     * Variable to store object of LinearLayout for preset.
     */
    private LinearLayout mLinearLayoutPreset;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store view touch interceptor event for scroll view.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store screen resolution for 10.1P screen
     */
    private boolean mScreenDensityTpoP = false;

    /**
     * @brief RadioBrowseSelectorFragment constructor.
     */
    public RadioBrowseSelectorFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioBrowsePresenter = new RadioBrowseSelectorPresenterImpl(this);
        initBaseFragment(mRadioBrowsePresenter);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioMetadataFragment.class.getSimpleName());
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Return view.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_radio_browse, container, false);
        mScrollViewParent = view.findViewById(R.id.scroll_view_main_buttons);
        mLinearLayoutScan = view.findViewById(R.id.linear_layout_scan);
        mLinearLayoutPreset = view.findViewById(R.id.linear_layout_preset_manager);
        TextView txtScan = view.findViewById(R.id.text_scan);
        TextView txtPresetManager = view.findViewById(R.id.text_preset_manager_title);

        if (mRadioBrowsePresenter.getRadioStationInfo() != null && mRadioBrowsePresenter.getRadioStationInfo()
                .getBandMode() == RadioConstants.Band.BAND_FM && mRadioBrowsePresenter
                .getFm2Presence() == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
            txtScan.setText(MediaUtils.getStringResource(view.getContext(),
                    hmi.common.resources.R.string.radio_fm_browse_scan_all_stations));
        } else {
            txtScan.setText(MediaUtils.getStringResource(view.getContext(),
                    hmi.common.resources.R.string.radio_amfm_textview_browse_scan));
        }

        txtPresetManager.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.radio_amfm_browse_preset_manager_all_presets));
        mBounceViewListener = BounceViewHelper.addScrollView(mScrollViewParent, false);
        mAudioManager = (AudioManager) getActivity().getSystemService(Context.AUDIO_SERVICE);
        initializeUi(view);
        TraceLog.exitLog();
        return view;

    }

    /**
     * @brief Fragment Lifecycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mFragmentLog.logOnResume();
        mSelectedItemPosition = DEFAULT;
        clearSelectedPosition();
        TraceLog.exitLog();
    }

    /**
     * @brief widgets click event.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        clearSelectedPosition();
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_scan) {
            mSelectedItemPosition = SCAN;
        } else if (viewId == R.id.linear_layout_preset_manager) {
            mSelectedItemPosition = PRESET;
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, " Radio browse click event not handled");
        }
        onItemSelected(mSelectedItemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief  Touch event listener for recycler view.
     * @param  view : which is indicate the click recycler view.
     * @param  motionEvent : it will tell the motion of touch.
     * @return boolean : status of receiving rest of the events.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        boolean isTouchIntercepted = false;
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
            mSelectedItemPosition = DEFAULT;
            clearSelectedPosition();
        }
        if (view == mScrollViewParent) {
            isTouchIntercepted = mBounceViewListener.onTouchView(view, motionEvent);
        }
        return isTouchIntercepted;
    }

    /**
     * @brief Page selected notification.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        // Assigning current selected fragment as browse fragment
        mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
        mSelectedItemPosition = DEFAULT;
        clearSelectedPosition();
        TraceLog.exitLog();
    }

    /**
     * @brief Page unselected notification.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.log(Log.INFO, TAG, "onPageUnSelected");
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        TraceLog.entryLog();
        // To play click sound effect on tune knob enter.
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowsePresenter.getCurrentFragment() == MediaConstants.FragmentsTag.BROWSE_FRAGMENT) {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action in radio preset");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_BROWSE_ENTER_ACTION);
            // Event of selecting the item.
            onItemSelected(mSelectedItemPosition);
            // Normal click tone on tune browse enter
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
            }
        } else {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action not required:"
                    + mRadioBrowsePresenter.getCurrentFragment());
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        TraceLog.entryLog();
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowsePresenter.getCurrentFragment() == MediaConstants.FragmentsTag.BROWSE_FRAGMENT) {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in radio preset");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION);
            // Update the list item position.
            updateSelectedItem(stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:"
                    + mRadioBrowsePresenter.getCurrentFragment());
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        TraceLog.entryLog();
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowsePresenter.getCurrentFragment() == MediaConstants.FragmentsTag.BROWSE_FRAGMENT) {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in radio preset");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_LEFT_ACTION);
            // Update the list item position.
            updateSelectedItem(stepSize);
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                    + mRadioBrowsePresenter.getCurrentFragment());
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief widgets initializations.
     * @param view : object of View.
     */
    public void initializeUi(View view) {
        TraceLog.entryLog();
        mLinearLayoutScan.setOnClickListener(RadioBrowseSelectorFragment.this);
        mLinearLayoutPreset.setOnClickListener(RadioBrowseSelectorFragment.this);
        mScrollViewParent.setOnTouchListener(RadioBrowseSelectorFragment.this);
        mLinearLayoutScan.setBackground(MediaUtils.getImageResource(
                view.getContext(), hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        mLinearLayoutPreset.setBackground(MediaUtils.getImageResource(
                view.getContext(), hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        mScreenDensityTpoP = MediaUtils.isTenPointOneP(view.getContext());
        setMediaTabVisibility(MediaConstants.CONST_TRUE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set IRadioBrowseSelectorListener.
     * @param radioBrowseSelectorListener : Instance of IRadioBrowseSelectorListener.
     */
    public void setRadioBrowseSelectorListener(IRadioBrowseSelectorListener radioBrowseSelectorListener) {
        mRadioBrowseSelectorListener = radioBrowseSelectorListener;
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    public void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof RadioBrowseFragment) {
                ((RadioBrowseFragment) fragment).setMediaTabVisibility(visibility);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight the content blocks.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void updateSelectedItem(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_UPDATE_SELECTED_ITEM, stepSize);
        for (int position = 0; position < stepSize; position++) {
            clearSelectedPosition();
            if (mSelectedItemPosition == SCAN) {
                mSelectedItemPosition = PRESET;
                if (getContext() != null) {
                    mLinearLayoutPreset.setBackground(MediaUtils.getImageResource(
                            getContext(), hmi.common.resources.R.drawable.app_grp_bt_1_bg_focused));
                }
            } else if (mSelectedItemPosition == PRESET || mSelectedItemPosition == DEFAULT) {
                mSelectedItemPosition = SCAN;
                if (getContext() != null) {
                    mLinearLayoutScan.setBackground(MediaUtils.getImageResource(
                            getContext(), hmi.common.resources.R.drawable.app_grp_bt_1_bg_focused));
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, mSelectedItemPosition);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the selected item.
     * @param position : Selected item position.
     */
    private void onItemSelected(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_ON_ITEM_SELECTED, position);
        boolean enableBrowseTab = false;
        if (mScreenDensityTpoP) {
            enableBrowseTab = true;
        }
        if (position == SCAN) {
            mRadioBrowseSelectorListener.radioScanSelected(true);
            // Assigning current selected fragment as browse scan fragment
            mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.SCAN_FRAGMENT);
            mScrollViewParent.setVisibility(View.GONE);
            setMediaTabVisibility(enableBrowseTab);
        } else if (position == PRESET) {
            mRadioBrowseSelectorListener.radioPresetSelected();
            // Assigning current selected fragment as browse preset fragment
            String status = "RadioBrowseSelectorFragment : onItemSelected "
                    + mRadioBrowsePresenter.getCurrentFragment();
            TraceLog.log(Log.INFO, TAG, status);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
            mRadioBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.PRESET_FRAGMENT);
            mScrollViewParent.setVisibility(View.GONE);
            setMediaTabVisibility(enableBrowseTab);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, " Radio browse click event not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear the selected items.
     */
    private void clearSelectedPosition() {
        mLinearLayoutScan.setBackground(MediaUtils.getImageResource(
                getContext(), hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        mLinearLayoutPreset.setBackground(MediaUtils.getImageResource(
                getContext(), hmi.common.resources.R.drawable.app_grp_bt_1_bg));
    }

    /**
     * @brief Interface for communicating between RadioBrowseFragment.
     */
    public interface IRadioBrowseSelectorListener {

        /**
         * @brief Method to notify scan click.
         * @param scanAgain : Variable to specify a new scan or load from previous scan.
         */
        void radioScanSelected(boolean scanAgain);

        /**
         * @brief Method to notify preset click.
         */
        void radioPresetSelected();

        /**
         * @brief Method to notify refresh click.
         */
        void radioRefreshSelected();
    }
}

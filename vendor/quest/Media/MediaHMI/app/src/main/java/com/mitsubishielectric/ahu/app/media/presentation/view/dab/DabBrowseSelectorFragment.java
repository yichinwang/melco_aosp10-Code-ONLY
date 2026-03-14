/**
 * @file        DabBrowseSelectorFragment.java
 * @brief       This file contains the radio browse selector fragment implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseSelectorPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowseSelectorPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseSelectorView;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for DabBrowseSelectorFragment class.
 *        It contains the implementations required to fulfill the fragments of DAB Browse.
 */
public class DabBrowseSelectorFragment extends MediaBaseFragment implements View.OnClickListener,
        IBasePager, IRadioBrowseSelectorView, View.OnTouchListener {

    /**
     * Variable for keeping default value.
     */
    private static final int DEFAULT = -1;

    /**
     * Variable to store object of LinearLayout for browse option All.
     */
    private LinearLayout mLinearLayoutAll;

    /**
     * Variable to store object of LinearLayout for preset.
     */
    private LinearLayout mLinearLayoutPreset;

    /**
     * Variable to store object of LinearLayout for genre.
     */
    private LinearLayout mLinearLayoutGenre;

    /**
     * Variable to store object of LinearLayout for ensamble.
     */
    private LinearLayout mLinearLayoutEnsamble;

    /**
     * Variable for keeping IRadioBrowseSelectorListener object.
     */
    private IDabBrowseSelectorListener mDabBrowseSelectorListener;

    /**
     * Variable for keeping IRadioBrowseSelectorPresenter object.
     */
    private IRadioBrowseSelectorPresenter mRadioBrowsePresenter;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = DEFAULT;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief RadioBrowseSelectorFragment constructor.
     */
    public DabBrowseSelectorFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioBrowsePresenter = new RadioBrowseSelectorPresenterImpl(this);
        initBaseFragment(mRadioBrowsePresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           : Object of LayoutInflater.
     * @param container          : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return View : Return view.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_dab_browse, container, false);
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
        mLogUtility.info(DabHmiLogIds.DAB_BROWSE_SELECTOR_FRAGMENT_ON_RESUME);
        super.onResume();
        mSelectedItemPosition = DEFAULT;
        clearSelectedPosition();
        TraceLog.exitLog();
    }

    /**
     * @brief Touch event listener for recycler view.
     * @param view        : which is indicate the click recycler view.
     * @param motionEvent : it will tell the motion of touch.
     * @return boolean : status of receiving rest of the events.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_BROWSE_SELECTOR_FRAGMENT_ON_TOUCH);
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
            mSelectedItemPosition = DEFAULT;
            clearSelectedPosition();
        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief widgets initializations.
     * @param view View
     */
    public void initializeUi(View view) {
        TraceLog.entryLog();
        mLinearLayoutAll = view.findViewById(R.id.linear_layout_all_stations);
        mLinearLayoutPreset = view.findViewById(R.id.linear_layout_preset);
        mLinearLayoutGenre = view.findViewById(R.id.linear_layout_genre);
        mLinearLayoutEnsamble = view.findViewById(R.id.linear_layout_ensamble);
        TextView mAllStationText = view.findViewById(R.id.text_all_stations);
        mAllStationText.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.media_textview_browse_category_all));
        TextView mPresetText = view.findViewById(R.id.text_preset);
        mPresetText.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.media_textview_browse_category_presets));
        TextView mGenreText = view.findViewById(R.id.text_genre);
        mGenreText.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.media_textview_browse_genre));
        TextView mEnsambleText = view.findViewById(R.id.text_ensamble);
        mEnsambleText.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.media_textview_browse_category_ensamble));
        LinearLayout mLinearLayoutParent = view.findViewById(R.id.linear_layout_main_buttons);
        mLinearLayoutParent.setOnTouchListener(DabBrowseSelectorFragment.this);
        mLinearLayoutAll.setOnClickListener(DabBrowseSelectorFragment.this);
        mLinearLayoutPreset.setOnClickListener(DabBrowseSelectorFragment.this);
        mLinearLayoutGenre.setOnClickListener(DabBrowseSelectorFragment.this);
        mLinearLayoutEnsamble.setOnClickListener(DabBrowseSelectorFragment.this);
        if (getActivity() != null) {
            ((MediaMainActivity) getActivity()).enableOrDisableMultipagerTab(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief widgets initializations.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_BROWSE_SELECTOR_FRAGMENT_ON_CLICK);
        clearSelectedPosition();
        if (mDabBrowseSelectorListener != null) {
            if (view.getId() == R.id.linear_layout_all_stations) {
                mSelectedItemPosition = MediaConstants.DAB_BROWSE_ALL;
            } else if (view.getId() == R.id.linear_layout_preset) {
                mSelectedItemPosition = MediaConstants.DAB_BROWSE_PRESET;
            } else if (view.getId() == R.id.linear_layout_genre) {
                mSelectedItemPosition = MediaConstants.DAB_BROWSE_GENRE;
            } else if (view.getId() == R.id.linear_layout_ensamble) {
                mSelectedItemPosition = MediaConstants.DAB_BROWSE_ENSAMBLE;
            } else {
                TraceLog.log(Log.INFO, TAG, "Event not handled");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "mDabBrowseSelectorListener is null");
        }
        onItemSelected(mSelectedItemPosition);

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set IRadioBrowseSelectorListener.
     * @param dabBrowseSelectorListener : Instance of IDabBrowseSelectorListener.
     */
    public void setRadioBrowseSelectorListener(IDabBrowseSelectorListener dabBrowseSelectorListener) {
        mDabBrowseSelectorListener = dabBrowseSelectorListener;
    }

    /**
     * @brief Page selected notification.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        // Assigning current selected fragment as browse fragment
        mLogUtility.info(DabHmiLogIds.DAB_BROWSE_SELECTOR_FRAGMENT_ON_PAGE_UNSELECTED_SELECTED, "onPageUnSelected");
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
        // Handle onPageUnSelected here
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        TraceLog.entryLog();
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowsePresenter.getCurrentFragment() == MediaConstants.FragmentsTag.BROWSE_FRAGMENT) {
            // Event of browse enter key press.
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_BROWSE_ENTER_ACTION);
            // Event of selecting the item.
            onItemSelected(mSelectedItemPosition);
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
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION);
            // Update the list item position.
            updateSelectedItemUp(stepSize);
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
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_LEFT_ACTION);
            // Update the list item position.
            updateSelectedItemDown(stepSize);
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                    + mRadioBrowsePresenter.getCurrentFragment());
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @param stepSize : Rotated step size of tune knob.
     * @brief Method to highlight the content blocks.
     */
    private void updateSelectedItemUp(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_UPDATE_SELECTED_ITEM, stepSize);
        for (int position = 0; position < stepSize; position++) {
            clearSelectedPosition();

            switch (mSelectedItemPosition) {
                case MediaConstants.DAB_BROWSE_ALL:
                    mSelectedItemPosition = MediaConstants.DAB_BROWSE_PRESET;
                    mLinearLayoutPreset.setBackground(MediaUtils.getImageResource(getContext(),
                            hmi.common.resources.R.drawable.selecter_list_item));
                    break;

                case MediaConstants.DAB_BROWSE_PRESET:
                    mSelectedItemPosition = MediaConstants.DAB_BROWSE_GENRE;
                    mLinearLayoutGenre.setBackground(MediaUtils.getImageResource(getContext(),
                            hmi.common.resources.R.drawable.selecter_list_item));
                    break;

                case MediaConstants.DAB_BROWSE_GENRE:
                    mSelectedItemPosition = MediaConstants.DAB_BROWSE_ENSAMBLE;
                    mLinearLayoutEnsamble.setBackground(MediaUtils.getImageResource(getContext(),
                            hmi.common.resources.R.drawable.selecter_list_item));
                    break;

                case DEFAULT:
                case MediaConstants.DAB_BROWSE_ENSAMBLE:
                    mSelectedItemPosition = MediaConstants.DAB_BROWSE_ALL;
                    mLinearLayoutAll.setBackground(MediaUtils.getImageResource(getContext(),
                            hmi.common.resources.R.drawable.selecter_list_item));

                    break;

                default:
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, " Radio browse click  not handled");
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param stepSize : Rotated step size of tune knob.
     * @brief Method to highlight the content blocks.
     */
    private void updateSelectedItemDown(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SELECTOR_FRAGMENT_UPDATE_SELECTED_ITEM, stepSize);
        for (int position = 0; position < stepSize; position++) {
            clearSelectedPosition();

            switch (mSelectedItemPosition) {
                case MediaConstants.DAB_BROWSE_ALL:
                    mSelectedItemPosition = MediaConstants.DAB_BROWSE_ENSAMBLE;
                    mLinearLayoutEnsamble.setBackground(MediaUtils.getImageResource(getContext(),
                            hmi.common.resources.R.drawable.selecter_list_item));
                    break;

                case DEFAULT:
                case MediaConstants.DAB_BROWSE_PRESET:
                    mSelectedItemPosition = MediaConstants.DAB_BROWSE_ALL;
                    mLinearLayoutAll.setBackground(MediaUtils.getImageResource(getContext(),
                            hmi.common.resources.R.drawable.selecter_list_item));
                    break;

                case MediaConstants.DAB_BROWSE_GENRE:
                    mSelectedItemPosition = MediaConstants.DAB_BROWSE_PRESET;
                    mLinearLayoutPreset.setBackground(MediaUtils.getImageResource(getContext(),
                            hmi.common.resources.R.drawable.selecter_list_item));
                    break;

                case MediaConstants.DAB_BROWSE_ENSAMBLE:
                    mSelectedItemPosition = MediaConstants.DAB_BROWSE_GENRE;
                    mLinearLayoutGenre.setBackground(MediaUtils.getImageResource(getContext(),
                            hmi.common.resources.R.drawable.selecter_list_item));

                    break;

                default:
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, " Radio browse click event not handled");
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear the selected items.
     */
    private void clearSelectedPosition() {
        TraceLog.entryLog();
        mLinearLayoutPreset.setBackground(MediaUtils.getImageResource(getActivity(),
                hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        mLinearLayoutGenre.setBackground(MediaUtils.getImageResource(getActivity(),
                hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        mLinearLayoutAll.setBackground(MediaUtils.getImageResource(getActivity(),
                hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        mLinearLayoutEnsamble.setBackground(MediaUtils.getImageResource(getActivity(),
                hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the selected item.
     * @param position : selected item position.
     */
    private void onItemSelected(int position) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_BROWSE_SELECTOR_FRAGMENT_ON_ITEM_SELECTED, position);
        switch (position) {
            case MediaConstants.DAB_BROWSE_ALL:
                mDabBrowseSelectorListener.dabAllSelected();
                break;

            case MediaConstants.DAB_BROWSE_PRESET:
                mDabBrowseSelectorListener.dabPresetSelected();
                break;

            case MediaConstants.DAB_BROWSE_GENRE:
                mDabBrowseSelectorListener.dabGenreSelected(RadioConstants.INVALID_VALUE);
                break;

            case MediaConstants.DAB_BROWSE_ENSAMBLE:
                mDabBrowseSelectorListener.dabEnsambleSelected(RadioConstants.INVALID_VALUE);
                break;

            default:
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, " Radiobrowse click event not handled");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface for communicating between RadioBrowseFragment.
     */
    public interface IDabBrowseSelectorListener {

        /**
         * @brief Method to notify preset click.
         */
        void dabPresetSelected();

        /**
         * @brief Method to notify All option click.
         */
        void dabAllSelected();

        /**
         * @brief Method to replace the dab Genre fragment.
         * @param clickedPosition : Clicked position
         */
        void dabGenreSelected(int clickedPosition);

        /**
         * @brief Method to notify ensamble click.
         * @param clickedPosition  : Clicked position
         */
        void dabEnsambleSelected(int clickedPosition);

        /**
         * @brief Method to notify ensamble click.
         */
        void dabRefreshListSelected();
    }
}

/**
 * @file        TrackListDialogFragment.java
 * @brief       This file contains the implementation of track list dialog fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for TrackListDialogFragment class.
 *          TrackListDialogFragment class contains a dialog fragment for track list.
 */
public class TrackListDialogFragment extends DialogFragment {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to keep the object of track list fragment.
     */
    private TrackListFragment mTrackListFragment;

    /**
     * Variable to keep the object of track list listener.
     */
    private TrackListListener mListListener;

    /**
     * @brief Constructor of TrackListDialogFragment.
     */
    public TrackListDialogFragment() {
        super();
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                TrackListDialogFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : view object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View inflatedView =
                inflater.inflate(R.layout.fragment_dialog_track_list, container, false);
        addTrackListView();
        TraceLog.exitLog();
        return inflatedView;
    }

    /**
     * @brief Dialog Fragment life cycle method onStart.
     */
    @Override
    public void onStart() {
        super.onStart();
        mFragmentLog.logOnStart();
        Window window = getDialog().getWindow();
        if (window != null) {
            WindowManager.LayoutParams params = window.getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            params.height = ViewGroup.LayoutParams.MATCH_PARENT;
            params.gravity = Gravity.FILL_HORIZONTAL;
            Drawable drawable = MediaUtils.getImageResource(getContext(),
                    hmi.common.resources.R.drawable.app_bg);
            window.setBackgroundDrawable(drawable);
            window.setAttributes(params);
        }
    }

    /**
     * @brief Dismiss the Dialog Fragment.
     */
    @Override
    public void dismiss() {
        if (mListListener != null) {
            mListListener.setCurrentFragment();
        } else {
            TraceLog.log(TAG, "TrackListDialogFragment mListListener null");
        }
        super.dismiss();
    }

    /**
     * @brief Dialog Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        mFragmentLog.logOnPause();
        dismiss();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mFragmentLog.logOnDetach();
        mListListener = null;
    }

    /**
     * @brief Interface for track list listener.
     */
    public interface TrackListListener {
        /**
         * @brief Method to set current fragment.
         */
        void setCurrentFragment();
    }

    /**
     * @brief Method to set track list listener.
     * @param listener : object of TrackListListener.
     */
    public void setTrackListListener(TrackListListener listener) {
        mListListener = listener;
    }

    /**
     * @brief Function used to add track list view.
     */
    public void addTrackListView() {
        TraceLog.entryLog();
        if (isAdded()) {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mTrackListFragment = new TrackListFragment();
            fragmentTransaction.replace(R.id.linear_layout_track_list_container,
                    mTrackListFragment, TrackListFragment.class.getSimpleName()).commitAllowingStateLoss();
        } else {
            TraceLog.log(Log.ERROR, TAG, "Is added failed");
        }
        TraceLog.exitLog();
    }
}

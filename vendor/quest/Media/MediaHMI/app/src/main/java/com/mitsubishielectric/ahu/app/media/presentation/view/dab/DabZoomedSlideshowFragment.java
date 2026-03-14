/**
 * @file      DabZoomedSlideshowFragment.java
 * @brief     This file contains the implementation of the Dab Zoomed slideshow Fragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Anjana S
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioMetadataView;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for DabZoomedSlideshowFragment class.
 *        DabZoomedSlideshowFragment class contains the implementations of Dab Zoomed slideshow
 */
public class DabZoomedSlideshowFragment extends DialogFragment implements View.OnClickListener, IRadioMetadataView {


    /**
     * Interface for metadata presenter implementation.
     */
    private IRadioMetadataPresenter mRadioMetadataPresenter;

    /*
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Image view of slide show
     */
    private ImageView mImageViewCoverArt;

    /**
     * Image View to store sZoomedSlideshowShown status
     */
    private boolean mZoomedSlideshowShown = false;

    /*
     *Application Context
     */
    private Context mContext;

    /**
     * Bitmap to store the album art image.
     */
    private Bitmap mAlbumArtBitmap;

    /**
     * @brief DabZoomedSlideshowFragment constructor
     */
    public DabZoomedSlideshowFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                DabZoomedSlideshowFragment.class.getSimpleName());
        mRadioMetadataPresenter = new RadioMetadataPresenterImpl(this);
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
    }

    /**
     * @param savedInstanceState : Object of Bundle.
     * @brief Fragment lifecycle method onCreate
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            MetaInfo mMetaInfo = getArguments().getParcelable(MediaStringConstants.DAB_SLIDESHOW_BUNDLE_KEY);
            if (mMetaInfo != null) {
                mAlbumArtBitmap = mMetaInfo.getAlbumArtBitmap();
            }
        } else {
            mAlbumArtBitmap = null;
            TraceLog.log(Log.INFO, MediaConstants.TAG, "getArguments null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onCreateView
     * @param inflater           : Object of LayoutInflater.
     * @param container          : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return View : Object of View.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_dab_zoomed_slideshow, container, false);
        mContext = view.getContext();
        initializeUi(view);
        updateSlideShowImage(mAlbumArtBitmap);
        TraceLog.exitLog();
        return view;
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
        if (getActivity() != null && getActivity().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onStart
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Fragment lifecycle method onPause
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mFragmentLog.logOnPause();
        onCloseDialog();
        TraceLog.exitLog();
        super.onPause();
    }

    /**
     * @brief Method for handling click events
     * @param view : View on which click action is triggered.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        onCloseDialog();
        TraceLog.exitLog();
    }

    /**
     * @brief Function gets called on dismissing the dialog
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        super.dismissAllowingStateLoss();
    }

    /**
     * @brief Method to update slide show on slideshow change.
     * @param albumArt : Object of albumart bitmap
     */
    public void updateSlideShowImage(Bitmap albumArt) {
        TraceLog.entryLog();
        if (mImageViewCoverArt != null && albumArt != null) {
            mImageViewCoverArt.setImageBitmap(albumArt);
            TraceLog.log(Log.INFO, TAG, "getAlbumArtBitmap : " + albumArt);
            mLogUtility.info(DabHmiLogIds.DAB_ZOOMED_SLIDESHOW_IMAGE);
        } else if (mImageViewCoverArt != null && mRadioMetadataPresenter != null
                && mRadioMetadataPresenter.getCurrentStationInfo() != null
                && mRadioMetadataPresenter.getCurrentStationInfo().isFmLink()) {
            Drawable drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_dab_linking_album_art);
            mImageViewCoverArt.setImageDrawable(drawable);
            TraceLog.log(Log.INFO, TAG, "FM link ");
        } else if (mImageViewCoverArt != null) {
            Drawable drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_dab_picture_not_available);
            mImageViewCoverArt.setImageDrawable(drawable);
        } else {
            TraceLog.log(Log.INFO, TAG, "View not initialised");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to return check visibility of zoomed slideshow
     */
    public boolean isZoomedSlideshowShown() {
        return mZoomedSlideshowShown;
    }

    /**
     * @brief Function used to set visibility of zoomed slideshow
     * @param mSlideshowShown : boolean to set slideshow visibility
     */
    public void setsZoomedSlideshowShown(boolean mSlideshowShown) {
        mZoomedSlideshowShown = mSlideshowShown;
    }

    /**
     * @brief Method called on closing dialog
     */
    public void onCloseDialog() {
        TraceLog.entryLog();
        if (getDialog() != null) {
            getDialog().dismiss();
            setsZoomedSlideshowShown(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to initialise UI components
     * @param view : Object of LayoutInflater
     */
    private void initializeUi(View view) {
        TraceLog.entryLog();
        LinearLayout linearLayoutCloseButton = view.findViewById(R.id.linear_layout_close_button);
        mImageViewCoverArt = view.findViewById(R.id.image_view_zoomed_slideshow);
        linearLayoutCloseButton.setOnClickListener(this);
        TraceLog.exitLog();
    }
}

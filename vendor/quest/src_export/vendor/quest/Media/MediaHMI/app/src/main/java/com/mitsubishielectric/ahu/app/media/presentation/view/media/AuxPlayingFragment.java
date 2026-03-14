/**
 * @file        AuxPlayingFragment.java
 * @brief       This file contains the implementation of the aux playing display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Archana VG
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.AuxPlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IAuxPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief   Implementation for AuxPlayingFragment class.
 *          AuxPlayingFragment class contains the implementations of Media AuxPlayingFragment and
 *          also extends MediaBaseFragment class.
 */
public class AuxPlayingFragment extends MediaBaseFragment implements IAuxPlayingView {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * Application Context.
     */
    private Context mContext;
    /**
     * Interface for aux playing presenter implementation.
     */
    private IAuxPlayingPresenter mAuxPlayingPresenter;
    /**
     * Image view to show empty aux information view.
     */
    private ImageView mAuxPlayingImage;
    /**
     * Text view to update aux playing status.
     */
    private TextView mAuxPlayingStatus;

    /**
     * Variable to store inflated view constant.
     */
    private View mInflatedView;

    /**
     * @brief Metadata fragment constructor.
     */
    public AuxPlayingFragment() {
        // Required empty public constructor
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mAuxPlayingPresenter = new AuxPlayingPresenterImpl(this);
        initBaseFragment(mAuxPlayingPresenter);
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
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_media_aux_playing, container,
                false);
        mContext = mInflatedView.getContext();

        //label
        mAuxPlayingStatus = mInflatedView.findViewById(R.id.tv_aux_playing);
        mAuxPlayingImage = mInflatedView.findViewById(R.id.iv_aux_playing);
        updateView();
        TraceLog.exitLog();
        return mInflatedView;
    }


    /**
     * @brief Fragment lifecycle method onViewCreated.
     * @param view : Current fragment view.
     * @param savedInstanceState : Bundle saved instance.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MediaNowPlayingFragment mediaNowPlayingFragment = (MediaNowPlayingFragment) getParentFragment();
        if (mediaNowPlayingFragment != null) {
            mediaNowPlayingFragment.updateMetadataHeight(PlayingFragment.EXPANDED_INFO_MIN_HEIGHT);
            mediaNowPlayingFragment.updatePlayControlContainer(View.VISIBLE);
        } else {
            TraceLog.log(Log.INFO, TAG, "Playing fragment is not added to the current activity");
        }
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        ((MediaMainActivity) mContext).updateAlbumArt(null);
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.log(TAG, "onDestroy");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_DESTROY);
    }


    /**
     * @brief method to update aux playing view based on current source.
     */
    private void updateView() {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mAuxPlayingPresenter.getCurrentSourceState();
        if (sourceState != null) {
            // Method call to load aux data
            loadAuxData(sourceState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AuxPlayingFragment loadAuxData sourceState");
        }
        TraceLog.exitLog();

    }


    /**
     * @brief load Aux Data
     * @param sourceState : source state
     */
    private void loadAuxData(SourceStateInfo sourceState) {
        TraceLog.entryLog();
        int currentSource = sourceState.getSourceType();
        TraceLog.log(Log.INFO, TAG, "loadAuxData : currentSource : " + currentSource);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUX_PLAYING_FRAG_LOAD_AUX_DATA_CRNT_SRC, currentSource);
        int connectionStatus = mAuxPlayingPresenter.getConnectionStatus(currentSource);
        TraceLog.log(Log.INFO, TAG, "connectionStatus : " + connectionStatus);
        if (connectionStatus != Constants.ConnectionStatus.CONNECTED) {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_FAILED);
        } else if (currentSource == Constants.SourceType.AUX) {
            mAuxPlayingStatus.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_aux_device_connected));
        } else {
            TraceLog.log(Log.INFO, TAG, "loadAuxData failed");
        }
        TraceLog.exitLog();
    }
}

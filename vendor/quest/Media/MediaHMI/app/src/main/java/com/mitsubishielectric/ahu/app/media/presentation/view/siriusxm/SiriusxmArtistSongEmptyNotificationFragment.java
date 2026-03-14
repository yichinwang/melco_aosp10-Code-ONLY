/**
 * @file        SiriusxmArtistSongEmptyNotificationFragment.java
 * @brief       This file contains the implementation of siriusxm artist/song notification fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aravind U S
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class contains the implementation of SiriusxmArtistSongEmptyNotificationFragment for
 *        showing the empty list notification.
 */
public class SiriusxmArtistSongEmptyNotificationFragment extends MediaBaseFragment implements View.OnClickListener {

    /**
     * Variable to store class context.
     */
    private Context mContext;

    /**
     * Variable to store text header no artist.
     */
    private TextView mTextNoArtistSet;

    /**
     * Variable to store text header no artist description
     */
    private TextView mTextNoArtistSetDescription;

    /**
     * Variable to store artist song notification header
     */
    private TextView mTextArtistSongHeader;

    /**
     * Variable to store close button click status
     */
    private boolean mIsCloseButtonClicked = false;


    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           : Object of LayoutInflater.
     * @param container          : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return View : Corresponding view object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_siriusxm_no_artist_song_notification,
                container, false);
        mContext = view.getContext();
        initView(view);
        mTextNoArtistSet.setText(mContext.getResources()
                .getText(hmi.common.resources
                        .R.string.siriusxm_settings_profile_artist_song_notification_no_artist_msg));
        mTextNoArtistSetDescription.setText(mContext.getResources()
                .getText(hmi.common.resources
                        .R.string.siriusxm_settings_profile_artist_song_notification_no_artist_decription));
        mTextArtistSongHeader.setText(mContext.getResources()
                .getText(hmi.common.resources
                        .R.string.media_siriusxm_artist_and_song_notification_text));
        return view;
    }

    /**
     * @brief Method to initialise components.
     * @param view : Object of View.
     */
    private void initView(View view) {
        mTextNoArtistSet = view.findViewById(R.id.text_no_artist_set);
        mTextArtistSongHeader = view.findViewById(R.id.text_profile_and_artist_title);
        mTextNoArtistSetDescription = view.findViewById(R.id.text_no_artist_set_description);
        if (MediaUtils.isSeven(mContext)) {
            RelativeLayout closeButton = view.findViewById(R.id.relative_layout_close_button);
            closeButton.setOnClickListener(this);
        } else {
            ImageButton closeButton = view.findViewById(R.id.image_close_btn);
            closeButton.setOnClickListener(this);
        }
    }

    /**
     * @brief Called immediately after onCreateView.
     * @param view               : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @NonNull
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    /**
     * @brief Method to handle click events.
     * @param view : View object.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (((view.getId() == R.id.image_close_btn)
                || (view.getId() == R.id.relative_layout_close_button))
                && getFragmentManager() != null) {
            getFragmentManager().popBackStack();
            mIsCloseButtonClicked = true;
            PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
            TraceLog.log(Log.INFO, TAG,
                    String.format("notifyViewChange has called from %s with visibility",
                            this.getClass().getName(), MediaConstants.View.APPEARING));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        PopupLifeCycleManager.getInstance()
                .setCurrentFragment(PopupLifeCycleManager.FragmentId.SIRIUSXM_EMPTY_ARTIST_SONG);
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.DISAPPEARING);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        TraceLog.exitLog();
    }

    /**
     * @brief Method called when page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        super.onPageSelected();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Siriusxm artist and song empty
     *        notification fragment unselected.
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (getFragmentManager() != null && !mIsCloseButtonClicked
                && !getFragmentManager().isStateSaved()) {
            getFragmentManager().popBackStack();
        }
        TraceLog.exitLog();
    }
}

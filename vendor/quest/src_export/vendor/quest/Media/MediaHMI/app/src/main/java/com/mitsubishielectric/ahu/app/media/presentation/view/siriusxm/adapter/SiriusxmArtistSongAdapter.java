/**
 * @file      SiriusxmArtistSongAdapter.java.
 * @brief     This file contains SiriusxmArtistSongAdapter implementation
 *            for setting up Adapter for artis/song list.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Rinson Chacko.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.adapter;

import android.content.Context;
import android.media.AudioManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmArtistSongNotificationFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmDriverFallbackPopup;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistAlert;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SongAlert;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief  Implementation of SiriusxmArtistSongAdapter class.
 */
public class SiriusxmArtistSongAdapter extends RecyclerView.Adapter<SiriusxmArtistSongAdapter
        .SiriusxmArtistSongViewHolder> {

    /**
     * Variable to store TAG of class name.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * Variable to store artist/song list.
     */
    private List<ArtistSongAlertInfo> mArtistSongAlertInfoList;

    /**
     * Variable to store context.
     */
    private Context mContext;

    /**
     * Variable to store ISiriusxmArtistSongRemove.
     */
    private ISiriusxmArtistSongRemove mSiriusxmArtistSongRemove;

    /**
     * Variable to store position of selected item.
     */
    private int mPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store artist/song name.
     */
    private String mArtistSongName;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store parking status.
     */
    private int mParkingStatus;

    /**
     * Variable to store object of SiriusxmArtistSongNotificationFragment.
     */
    private SiriusxmArtistSongNotificationFragment mSiriusxmArtistSongNotificationFragment;

    /**
     * Variable to show SiriusxmDriverFallbackPopup.
     */
    private SiriusxmDriverFallbackPopup mSiriusxmDriverFallbackPopup;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * Variable to store a flag value to check if TuneKnob is enabled or not.
     */
    private boolean mIsTuneKnobEnabled = false;

    /**
     * @brief Constructor of SiriusxmArtistSongAdapter.
     * @param artistSongAlertInfoList : List of artist/songs.
     * @param context : Object of Context.
     */
    public SiriusxmArtistSongAdapter(List<ArtistSongAlertInfo> artistSongAlertInfoList, Context context,
                                     SiriusxmArtistSongNotificationFragment siriusxmArtistSongNotificationFragment) {
        mContext = context;
        mArtistSongAlertInfoList = ((List) ((ArrayList) artistSongAlertInfoList).clone());
        mSiriusxmArtistSongNotificationFragment = siriusxmArtistSongNotificationFragment;
        mSiriusxmDriverFallbackPopup = new SiriusxmDriverFallbackPopup(mContext);
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief  Called when a new artist/song list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : View type as returned by getViewType.
     * @return SiriusxmArtistSongViewHolder : Returns base holder based on view type.
     */
    @NonNull
    @Override
    public SiriusxmArtistSongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int
            viewType) {
        View view;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                .fragment_sxm_artist_song_tile, parent, false);
        return new SiriusxmArtistSongViewHolder(view);
    }

    /**
     * @brief Called to bind and display data in view holder classes.
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull SiriusxmArtistSongViewHolder holder, int position) {
        TraceLog.entryLog();
        int alertType = mArtistSongAlertInfoList.get(position).getSongArtistType();
        if (alertType == SiriusxmConstants.SongArtistType.ARTIST) {
            onBindArtistView(holder, position);
        } else if (alertType == SiriusxmConstants.SongArtistType.SONG) {
            // Holder for inflating song alert.
            onBindSongView(holder, position);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "alertType other than Artist and Song");
        }
        mParkingStatus = mSiriusxmArtistSongNotificationFragment.getParkingStatus(Constants.JudgmentType.TYPE_4);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_ADAPTER_DRIVER_DISTRACTION_STATE, mParkingStatus);
        TraceLog.log(Log.INFO, TAG, "Driver distraction state : " + mParkingStatus);
        holder.mParentContainer.setLongClickable(true);
        holder.mParentContainer.setOnLongClickListener(v -> {
            if (!isDriverDistractionEnabled()
                    && (v.getId() == R.id.frame_layout_artist_song_container)) {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
                onItemLongClick(holder, position);
            }
            return true;
        });
        // Checking selected item for highlighting items - TuneKnob
        holder.updateTuneKnobForGridLayout(position, mSelectedItemPosition, mIsTuneKnobEnabled);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called on item long click
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param position :  Position of the current list item
     */
    private void onItemLongClick(SiriusxmArtistSongViewHolder holder, int position) {
        if (!isDriverDistractionEnabled() && (mPosition == MediaConstants.INVALID_POSITION)) {
            holder.mRelativeLayout.setVisibility(View.VISIBLE);
            mPosition = holder.getAdapterPosition();
            ArtistSongAlertInfo artistInfoIndex = mArtistSongAlertInfoList.get(position);
            if (artistInfoIndex.getSongArtistType() == SiriusxmConstants
                    .SongArtistType.SONG) {
                mArtistSongName = artistInfoIndex.getSong().getSongName();
            } else {
                mArtistSongName = artistInfoIndex.getArtist().getArtistName();
            }
            holder.mRelativeLayout.setOnClickListener(view -> {
                if ((view.getId() == R.id.text_remove_item) || ((view.getId()
                        == R.id.relative_layout_item_remove_container)
                        && ((mSiriusxmArtistSongRemove != null) && (!isDriverDistractionEnabled())))) {
                    mSiriusxmArtistSongRemove.onSiriusxmArtistSongRemove(mArtistSongName, position,
                            mArtistSongAlertInfoList.get(position));
                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for binding song view
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param position :  Position of the current list item
     */
    private void onBindSongView(SiriusxmArtistSongViewHolder holder, int position) {
        if (MediaUtils.isSeven(mContext)) {
            holder.mImageArtistSong.setImageDrawable(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_music_sxm_64));
        } else {
            holder.mImageArtistSong.setImageDrawable(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_music_sxm_80));
        }
        holder.mRelativeLayout.setVisibility(View.GONE);
        SongAlert songAlert = mArtistSongAlertInfoList.get(position).getSong();
        mArtistSongName = songAlert.getSongName();
        holder.mTextViewArtistSongName.setText(mArtistSongName);
        if (!songAlert.isAlertEnabled()) {
            disableView(holder);
        } else {
            enableView(holder);
        }
        holder.mParentContainer.setOnClickListener(view -> {
            if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                mIsTuneKnobEnabled = false;
                holder.updateTuneKnobForGridLayout(position, mSelectedItemPosition, mIsTuneKnobEnabled);
            }
            onItemClick(view, position);
            mSiriusxmArtistSongNotificationFragment.onTouchEvent(mSelectedItemPosition);
        });
    }

    /**
     * @brief Method for binding artist view
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param position :  Position of the current list item
     */
    private void onBindArtistView(SiriusxmArtistSongViewHolder holder, int position) {
        if (MediaUtils.isSeven(mContext)) {
            holder.mImageArtistSong.setImageDrawable(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_artist_notification_64));
        } else {
            holder.mImageArtistSong.setImageDrawable(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_artist_notification_80));
        }
        holder.mRelativeLayout.setVisibility(View.GONE);
        ArtistAlert artistAlert = mArtistSongAlertInfoList.get(position).getArtist();
        mArtistSongName = artistAlert.getArtistName();
        holder.mTextViewArtistSongName.setText(mArtistSongName);
        if (!artistAlert.isAlertEnabled()) {
            disableView(holder);
        } else {
            enableView(holder);
        }
        holder.mParentContainer.setOnClickListener(view -> {
            if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                mIsTuneKnobEnabled = false;
                holder.updateTuneKnobForGridLayout(position, mSelectedItemPosition, mIsTuneKnobEnabled);
            }
            onItemClick(view, position);
            mSiriusxmArtistSongNotificationFragment.onTouchEvent(mSelectedItemPosition);
        });
    }

    /**
     * @brief Method to disable Artist/song view.
     * @param holder : Instance of the RecyclerView ViewHolder.
     */
    private void disableView(SiriusxmArtistSongViewHolder holder) {
        holder.mLinearLayout.setEnabled(false);
        holder.mLinearLayout.setBackground(ContextCompat.getDrawable(mContext,
                hmi.common.resources.R.drawable.app_grp_bt_1_bg_disabled));
        holder.mImageArtistSong.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
        holder.mTextViewArtistSongName.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
    }

    /**
     * @brief Method to enable Artist/song view.
     * @param holder : Instance of the RecyclerView ViewHolder.
     */
    private void enableView(SiriusxmArtistSongViewHolder holder) {
        holder.mLinearLayout.setEnabled(true);
        holder.mLinearLayout.setBackground(ContextCompat.getDrawable(mContext,
                hmi.common.resources.R.drawable.app_grp_bt_1_bg));
        holder.mImageArtistSong.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
        holder.mTextViewArtistSongName.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
    }

    /**
     * @brief Method to set the confirmation fragment listener.
     * @param siriusxmArtistSongRemove : Object of ISiriusxmArtistSongRemove.
     */
    public void setSiriusxmArtistSongRemove(ISiriusxmArtistSongRemove siriusxmArtistSongRemove) {
        mSiriusxmArtistSongRemove = siriusxmArtistSongRemove;
    }

    /**
     * @brief  This method returns the total list item count.
     * @return int : Total list count.
     */
    @Override
    public int getItemCount() {
        if (mArtistSongAlertInfoList.isEmpty()) {
            mSiriusxmArtistSongRemove.onItemEmpty(true);
        }
        return mArtistSongAlertInfoList.size();
    }

    /**
     * @brief This method is called to remove the selection from an item.
     * @param index : index of the selected item.
     */
    public void removeItemSelection(int index) {
        notifyItemChanged(index);
        mPosition = MediaConstants.INVALID_POSITION;
    }

    /**
     * @brief Method to remove an item from the adapter.
     * @param position : Position of the item in the adapter.
     * @param alertInfoId : Id of the corresponding alert.
     * @param leagueId : Id of the corresponding league.
     */
    public void removeItem(int position, int alertInfoId, int leagueId) {
        int status = mSiriusxmArtistSongNotificationFragment.removeArtistAndSongAlert(alertInfoId);
        if (status == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
            mArtistSongAlertInfoList = mSiriusxmArtistSongNotificationFragment.getArtistSongAlertList();
            if (mArtistSongAlertInfoList.isEmpty()) {
                mSiriusxmArtistSongNotificationFragment.notifyRemoveList();
            } else {
                notifyDataSetChanged();
            }
            mPosition = MediaConstants.INVALID_POSITION;
        } else {
            removeItemSelection(position);
            mPosition = MediaConstants.INVALID_POSITION;
        }
    }

    /**
     * @brief Method to set parking status
     * @param judgementType : Driver Distraction type.
     * @param judgementState : Driver Distraction state
     */
    public void setParkingStatus(int judgementType, int judgementState) {
        mParkingStatus = judgementState;
        if (mParkingStatus != Constants.JudgmentState.RESTRICTED) {
            notifyDataSetChanged();
            mPosition = MediaConstants.INVALID_POSITION;
        }
    }

    /**
     * @brief Method to check driver restrictions
     * @return  boolean : boolean return value of driver distraction.
     */
    private boolean isDriverDistractionEnabled() {
        TraceLog.entryLog();
        boolean restriction;
        if (mParkingStatus == Constants.JudgmentState.RESTRICTED) {
            mSiriusxmDriverFallbackPopup.showPopup(null);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_DRIVER_DISTRACTION_ENABLED, mParkingStatus);
            TraceLog.log(Log.INFO, TAG, "Driver distraction enabled : " + mParkingStatus);
            restriction = true;
        } else {
            restriction = false;
        }
        TraceLog.exitLog();
        return restriction;
    }

    /**
     * @brief  This method returns the position of the selected item.
     * @return int : Position of an item.
     */
    public int getPosition() {
        return mPosition;
    }

    /**
     * @brief Method for updating the selected list item.
     * @param position : selected list position.
     */
    public void updateSelectedListItem(int position) {
        mSelectedItemPosition = position;
        mIsTuneKnobEnabled = mSelectedItemPosition != MediaConstants.INVALID_POSITION;
        notifyDataSetChanged();
    }

    /**
     * @brief Method for updating the selected list item.
     * @param view : View.
     * @param  position : Position.
     */
    public void onItemClick(View view, int position) {
        TraceLog.entryLog();
        int alertType = mArtistSongAlertInfoList.get(position).getSongArtistType();
        if (alertType == SiriusxmConstants.SongArtistType.SONG) {
            onItemClickSong(position);
        } else if (alertType == SiriusxmConstants.SongArtistType.ARTIST) {
            onItemClickArtist(position);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "alertType other than Song and Artist");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method called when clicked on song
     * @param position : click position
     */
    private void onItemClickSong(int position) {
        SongAlert songAlert = mArtistSongAlertInfoList.get(position).getSong();
        int id = mArtistSongAlertInfoList.get(position).getId();
        ArtistSongAlertInfo artistIndex = mArtistSongAlertInfoList.get(position);
        ArtistSongAlertInfo artistSongAlertInfo = new ArtistSongAlertInfo();
        artistSongAlertInfo.setArtist(artistIndex.getArtist());
        artistSongAlertInfo.setChannelName(artistIndex.getChannelName());
        artistSongAlertInfo.setChannelNumber(artistIndex.getChannelNumber());
        artistSongAlertInfo.setId(artistIndex.getId());
        artistSongAlertInfo.setSong(songAlert);
        artistSongAlertInfo.setSongArtistType(artistIndex.getSongArtistType());
        if (mPosition == MediaConstants.INVALID_POSITION) {
            if (songAlert.isAlertEnabled()) {
                songAlert.setAlertEnabled(false);
                int status = mSiriusxmArtistSongNotificationFragment.enableOrDisableArtistAndSongAlert(
                        SiriusxmConstants.AlertNotifications.DISABLE, id);
                if (status == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                    songAlert.setAlertEnabled(false);
                    artistSongAlertInfo.setSong(songAlert);
                    mArtistSongAlertInfoList.set(position, artistSongAlertInfo);
                    notifyDataSetChanged();
                }
            } else {
                songAlert.setAlertEnabled(true);
                int status = mSiriusxmArtistSongNotificationFragment
                        .enableOrDisableArtistAndSongAlert(SiriusxmConstants.AlertNotifications.ENABLE, id);
                if (status == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                    songAlert.setAlertEnabled(true);
                    artistSongAlertInfo.setSong(songAlert);
                    mArtistSongAlertInfoList.set(position, artistSongAlertInfo);
                    notifyDataSetChanged();
                }
            }
        }
        if (mPosition != MediaConstants.INVALID_POSITION) {
            removeItemSelection(mPosition);
        }
    }

    /**
     * @brief Method called when clicked on artist
     * @param position : click position
     */
    private void onItemClickArtist(int position) {
        int id = mArtistSongAlertInfoList.get(position).getId();
        ArtistAlert artistAlert = mArtistSongAlertInfoList.get(position).getArtist();
        ArtistSongAlertInfo artistSongAlertInfo = new ArtistSongAlertInfo();
        artistSongAlertInfo.setArtist(artistAlert);
        artistSongAlertInfo.setChannelName(mArtistSongAlertInfoList.get(position).getChannelName());
        artistSongAlertInfo.setChannelNumber(mArtistSongAlertInfoList.get(position).getChannelNumber());
        artistSongAlertInfo.setId(mArtistSongAlertInfoList.get(position).getId());
        artistSongAlertInfo.setSong(mArtistSongAlertInfoList.get(position).getSong());
        artistSongAlertInfo.setSongArtistType(mArtistSongAlertInfoList.get(position).getSongArtistType());
        boolean isAlertEnable = artistAlert.isAlertEnabled();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_ADAPTER_IS_ALERT_ENABLE, isAlertEnable);
        if (mPosition == MediaConstants.INVALID_POSITION) {
            if (isAlertEnable) {
                artistAlert.setAlertEnabled(false);
                int status = mSiriusxmArtistSongNotificationFragment
                        .enableOrDisableArtistAndSongAlert(SiriusxmConstants.AlertNotifications.DISABLE, id);
                if (status == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                    artistAlert.setAlertEnabled(false);
                    artistSongAlertInfo.setArtist(artistAlert);
                    mArtistSongAlertInfoList.set(position, artistSongAlertInfo);
                    notifyDataSetChanged();
                }
            } else {
                artistAlert.setAlertEnabled(true);
                int status = mSiriusxmArtistSongNotificationFragment
                        .enableOrDisableArtistAndSongAlert(SiriusxmConstants.AlertNotifications.ENABLE, id);
                if (status == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                    artistAlert.setAlertEnabled(true);
                    artistSongAlertInfo.setArtist(artistAlert);
                    mArtistSongAlertInfoList.set(position, artistSongAlertInfo);
                    notifyDataSetChanged();
                }
            }
        }
        if (mPosition != MediaConstants.INVALID_POSITION) {
            removeItemSelection(mPosition);
        }
    }

    /**
     * @brief Method for updating the highlight of list item.
     * @param view : selected item view.
     */
    public void updateHighlight(View view) {
        TraceLog.entryLog();
        if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
            notifyItemChanged(mSelectedItemPosition);
            mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "invalid position");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface is to communicate between fragment and adapter.
     */
    public interface ISiriusxmArtistSongRemove {
        /**
         * @brief This method is to initialise the confirmation dialog
         *        when an item is selected for removing.
         * @param name : Name of artist/song alert info.
         * @param index : Index of current item.
         * @param artistSongAlertInfo : Current item of ArtistSongAlertInfo.
         */
        void onSiriusxmArtistSongRemove(String name, int index, ArtistSongAlertInfo artistSongAlertInfo);

        /**
         * @brief This method is called when the adapter is empty.
         * @param status : True if empty or false if not.
         */
        void onItemEmpty(boolean status);
    }

    /**
     * @brief  Implementation of SiriusxmArtistSongViewHolder class.
     *         Generic View Holder class where all other view Holder class must extend.
     */
    class SiriusxmArtistSongViewHolder extends CommonRecyclerViewHolder {

        /**
         * TextView to text of settings list item.
         */
        private TextView mTextViewArtistSongName;

        /**
         * ImageView for artist/song icon
         */
        private ImageView mImageArtistSong;

        /**
         * LinearLayout for the container.
         */
        private LinearLayout mLinearLayout;

        /**
         * RelativeLayout for the item remove.
         */
        private RelativeLayout mRelativeLayout;

        /**
         * RelativeLayout for the sports
         */
        private RelativeLayout mSportsLayout;

        /**
         * TextView for remove item.
         */
        private TextView mTextRemoveItem;

        /**
         * FrameLayout for parent container.
         */
        private FrameLayout mParentContainer;

        /**
         * @brief Constructor for SiriusxmArtistSongViewHolder class.
         * @param itemView :  Object of view.
         */
        public SiriusxmArtistSongViewHolder(View itemView) {
            super(itemView);
            mParentContainer = itemView.findViewById(R.id.frame_layout_artist_song_container);
            mLinearLayout = itemView.findViewById(R.id.linear_layout_artist_song_tile_container);
            if (MediaUtils.isSeven(mContext)) {
                mSportsLayout = itemView.findViewById(R.id.sports_icon);
                mSportsLayout.setVisibility(View.GONE);
                mImageArtistSong = itemView.findViewById(R.id.image_artist_song);
            } else {
                mImageArtistSong = itemView.findViewById(R.id.image_artist_song);
            }
            mTextViewArtistSongName = itemView.findViewById(R.id.text_artist_song_name);
            mRelativeLayout = itemView.findViewById(R.id.relative_layout_item_remove_container);
            mTextRemoveItem = itemView.findViewById(R.id.text_remove_item);
            mTextRemoveItem.setText(mContext.getResources()
                    .getText(hmi.common.resources.R.string.media_siriusxm_remove_text));
            mParentContainer.setOnTouchListener((View view, MotionEvent motionEvent) -> {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    mSiriusxmArtistSongNotificationFragment.onTouchEvent(mSelectedItemPosition);
                }
                return false;
            });
            setRootView(mParentContainer);
        }
    }
}

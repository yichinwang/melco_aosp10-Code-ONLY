/**
 * @file       SiriusxmSportsNotificationAdapter.java.
 * @brief      This file contains SiriusxmSportsNotificationAdapter implementation
 *             for setting up Adapter for sports notification list.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Rinson Chacko.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.adapter;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.net.Uri;
import android.text.TextUtils;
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
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmDriverFallbackPopup;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSportsNotificationFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;

import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This file contains SiriusxmSportsNotificationAdapter implementation
 *         for setting up Adapter for sports notification list.
 */
public class SiriusxmSportsNotificationAdapter extends RecyclerView.Adapter<SiriusxmSportsNotificationAdapter
        .SiriusxmSportNotifyViewHolder> implements View.OnClickListener {

    /**
     * Variable to store TAG of class name.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * Variable to store team list.
     */
    private List<SportsTeamAlertInfo> mSportsAlertList;

    /**
     * Variable to store context.
     */
    private Context mContext;

    /**
     * Variable to store ISiriusxmArtistSongRemove.
     */
    private SiriusxmSportsNotificationAdapter.ISiriusxmSportNotificationRemove mSiriusxmSportNotificationRemove;

    /**
     * Variable to store position of selected item.
     */
    private int mPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store parking status.
     */
    private int mParkingStatus;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store position of selected item.
     */
    private int mLongPressStatus = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store object of SiriusxmSportsNotificationFragment.
     */
    private SiriusxmSportsNotificationFragment mSiriusxmSportsNotificationFragment;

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
     * @brief Constructor of SiriusxmSportsNotificationAdapter.
     * @param context : Object of Context.
     * @param sportsAlertList : List of sports teams.
     * @param siriusxmSportsNotificationFragment : Instance of SiriusxmSportsNotificationFragment.
     */
    public SiriusxmSportsNotificationAdapter(Context context, List<SportsTeamAlertInfo> sportsAlertList,
                       SiriusxmSportsNotificationFragment siriusxmSportsNotificationFragment) {
        mContext = context;
        mSportsAlertList = ((List) ((ArrayList) sportsAlertList).clone());
        mSiriusxmSportsNotificationFragment = siriusxmSportsNotificationFragment;
        mSiriusxmDriverFallbackPopup = new SiriusxmDriverFallbackPopup(mContext);
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief  Called when a new sports team list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : View type as returned by getViewType.
     * @return SiriusxmSportNotifyViewHolder : Returns base holder based on view type.
     */
    @NonNull
    @Override
    public SiriusxmSportNotifyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                .fragment_sxm_artist_song_tile, parent, false);
        return new SiriusxmSportNotifyViewHolder(view);
    }

    /**
     * @brief Called to bind and display data in view holder classes.
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull SiriusxmSportNotifyViewHolder holder, int position) {
        boolean addEnable;
        SportsTeamAlertInfo sportsTeamAlertInfo = mSportsAlertList.get(position);
        if (position == SiriusXmConstants.SIRIUSXM_SPORTS_LIST_SIZE) {
            addEnable = false;
            holder.mLinearLayout.setBackground(ContextCompat.getDrawable(mContext,
                    hmi.common.resources.R.drawable.app_grp_bt_1_bg_disabled));
            holder.mImageSportsIcon.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
            holder.mSportsTeamName.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
        } else {
            addEnable = true;
            holder.mLinearLayout.setBackground(ContextCompat.getDrawable(mContext,
                    hmi.common.resources.R.drawable.app_grp_bt_1_bg));
            holder.mImageSportsIcon.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
            holder.mSportsTeamName.setTextColor(MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
        }
        onBindSportsView(holder, position, sportsTeamAlertInfo);
        holder.mRelativeLayout.setVisibility(View.GONE);
        mParkingStatus = mSiriusxmSportsNotificationFragment.getParkingStatus(Constants.JudgmentType.TYPE_4);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_DRIVER_DISTRACTION_STATE, mParkingStatus);
        if (position == mSportsAlertList.size() - MediaConstants.CONST_ONE) {
            addNewSportsTeam(holder, addEnable);
        } else {
            holder.mParentContainer.setOnClickListener(v -> {
                onItemClick(v, position);
                mSiriusxmSportsNotificationFragment.onTouchEvent(mSelectedItemPosition);
            });
            holder.mParentContainer.setOnLongClickListener(v -> {
                if (!isDriverDistractionEnabled()) {
                    if (mAudioManager != null) {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                    }
                    onItemLongClick(v, holder, position);
                }
                return true;
            });
        }
        // Checking selected item for highlighting items - TuneKnob
        holder.updateTuneKnobForGridLayout(position, mSelectedItemPosition, mIsTuneKnobEnabled);
    }

    /**
     * @brief  This method returns the total list item count.
     * @return int : Total list count.
     */
    @Override
    public int getItemCount() {
        if (mSportsAlertList.isEmpty()) {
            mSiriusxmSportNotificationRemove.onItemEmpty(true);
        }
        return mSportsAlertList.size();
    }

    /**
     * @brief  Method to get the view type of item.
     * @param  position : Position of the item.
     * @return int : Current viewType
     */
    @Override
    public int getItemViewType(int position) {
        return (position == mSportsAlertList.size()) ? 1 : 0;
    }

    /**
     * @brief Method to handle the click.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.linear_layout_sports_tile_container && (
                mPosition != MediaConstants.INVALID_POSITION || mLongPressStatus == MediaConstants.CONST_ZERO)) {
            mLongPressStatus = MediaConstants.INVALID_POSITION;
            removeItemSelection(mPosition);
        }
    }

    /**
     * @brief  Method for binding sports view
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param position :  Position of the current list item.
     * @param sportsTeamAlertInfo : Sports team alert info
     */
    private void onBindSportsView(SiriusxmSportNotifyViewHolder holder, int position,
                                  SportsTeamAlertInfo sportsTeamAlertInfo) {
        String sportsTeamName = sportsTeamAlertInfo.getName();
        String sportsTeamNickName = sportsTeamAlertInfo.getNickName();
        if (sportsTeamName != null && sportsTeamNickName != null) {
            holder.mSportsTeamName.setText(String.format("%s%s%s", sportsTeamName,
                    SiriusXmConstants.INVALID_STRING_WHITE_SPACE, sportsTeamNickName));
        } else {
            holder.mSportsTeamName.setText(SiriusXmConstants.INVALID_STRING_VALUE);
        }
        if (sportsTeamName != null
                && (position == mSportsAlertList.size() - MediaConstants.INDEX_ONE)) {
            holder.mSportsTeamName.setText(sportsTeamName);
        }
        if (sportsTeamName != null && sportsTeamName.equals(MediaUtils.getStringResource(mContext,
                hmi.common.resources
                        .R.string.siriusxm_settings_list_manage_sports_notifications_add_button))) {
            Drawable drawable;
            drawable = ContextCompat.getDrawable(mContext,
                    hmi.common.resources.R.drawable.bg_circle_with_ic_plus_small);
            holder.mImageSportsIcon.setImageDrawable(drawable);
            holder.mImageSportsIcon.setVisibility(View.VISIBLE);
            holder.mTextTeamAbbr.setVisibility(View.GONE);
        } else {
            if (sportsTeamAlertInfo.isFlashEnabled()) {
                holder.mLinearLayout.setBackground(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.app_grp_bt_1_bg));
                holder.mSportsTeamName.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
                holder.mImageSportsIcon.setAlpha(SiriusXmConstants.SIRIUSXM_FULL_ALPHA);
                holder.mTextTeamAbbr.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1));
            } else {
                holder.mLinearLayout.setBackground(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.app_grp_bt_1_bg_disabled));
                holder.mSportsTeamName.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
                holder.mTextTeamAbbr.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
                holder.mImageSportsIcon.setAlpha(SiriusXmConstants.SIRIUSXM_LOW_ALPHA);
            }
            String imageUri = mSportsAlertList.get(position).getLogoUriString();
            setItemVisibility(holder, sportsTeamAlertInfo, imageUri);
        }
    }

    /**
     * @brief Method to set item visibility.
     * @param holder : Instance of RecyclerView ViewHolder.
     * @param sportsTeamAlertInfo : Sports team alert info.
     * @param imageUri : Image Uri
     */
    private void setItemVisibility(SiriusxmSportNotifyViewHolder holder, SportsTeamAlertInfo sportsTeamAlertInfo,
                                    String imageUri) {
        if (imageUri != null) {
            Uri teamLogoUri = Uri.parse(imageUri);
            holder.mImageSportsIcon.setImageURI(null);
            holder.mImageSportsIcon.setImageURI(teamLogoUri);
            setSportsIcon(holder, sportsTeamAlertInfo.getAbbreviation());
        } else {
            holder.mTextTeamAbbr.setText(sportsTeamAlertInfo.getAbbreviation());
            holder.mImageSportsIcon.setVisibility(View.GONE);
            holder.mTextTeamAbbr.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to set sports icon
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param abbreviation : Team abbreviation text.
     */
    private void setSportsIcon(SiriusxmSportNotifyViewHolder holder, String abbreviation) {
        if (holder.mImageSportsIcon.getDrawable() == null && !TextUtils.isEmpty(abbreviation)) {
            holder.mImageSportsIcon.setVisibility(View.GONE);
            holder.mTextTeamAbbr.setVisibility(View.VISIBLE);
            holder.mTextTeamAbbr.setText(abbreviation);
        } else {
            holder.mImageSportsIcon.setVisibility(View.VISIBLE);
            holder.mTextTeamAbbr.setVisibility(View.GONE);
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
     * @brief  Method called when item long click
     * @param view : view of item
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param position : Position of the current list item
     */
    private void onItemLongClick(View view, SiriusxmSportNotifyViewHolder holder, int position) {
        if (view.getId() == R.id.frame_layout_artist_song_container) {
            if ((!isDriverDistractionEnabled())
                    && (mPosition == MediaConstants.INVALID_POSITION)) {
                holder.mRelativeLayout.setVisibility(View.VISIBLE);
                mLongPressStatus = MediaConstants.CONST_ZERO;
                mPosition = holder.getAdapterPosition();
                holder.mTextRemoveItem.setText(mContext.getResources()
                        .getText(hmi.common.resources.R.string.media_siriusxm_remove_text));
                holder.mRelativeLayout.setOnClickListener(view1 -> {
                    if ((view1.getId() == R.id.text_remove_item)
                            || ((view1.getId() == R.id.relative_layout_item_remove_container)
                            && ((mSiriusxmSportNotificationRemove != null) && (!isDriverDistractionEnabled())))) {

                        mSiriusxmSportNotificationRemove
                                .onSiriuxmSportsNotificationRemove(mSportsAlertList.get(position), position);
                    }
                });
            } else {
                removeItemSelection(mPosition);
            }
        }
    }



    /**
     * @brief Method  for new sports team
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param addEnable : enable status
     */
    private void addNewSportsTeam(SiriusxmSportNotifyViewHolder holder, boolean addEnable) {
        TraceLog.entryLog();
        if (!addEnable) {
            holder.mParentContainer.setSoundEffectsEnabled(false);
            holder.mLinearLayout.setSoundEffectsEnabled(false);
        }
        holder.mParentContainer.setOnClickListener(v -> {
            if (!isDriverDistractionEnabled()) {
                if ((mSportsAlertList.size() - MediaConstants.CONST_ONE)
                        < SiriusXmConstants.SIRIUSXM_SPORTS_LIST_SIZE) {
                    mSiriusxmSportNotificationRemove.onItemAdd();
                } else {
                    if (mAudioManager != null) {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                    }
                }
                if (mPosition != MediaConstants.INVALID_POSITION && mLongPressStatus == MediaConstants
                        .CONST_ZERO) {
                    removeItemSelection(mPosition);
                }
            }
        });
        TraceLog.exitLog();
        holder.mParentContainer.setOnLongClickListener(null);
    }

    /**
     * @brief This method is called to remove the selection from an item.
     * @param index : index of the selected item.
     */
    public void removeItemSelection(int index) {
        notifyItemChanged(index);
        mLongPressStatus = MediaConstants.INVALID_POSITION;
        mPosition = MediaConstants.INVALID_POSITION;
    }

    /**
     * @brief Method to remove an item from the adapter.
     * @param position : Position of the item in the adapter..
     */
    public void removeItem(int position) {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "removeItem is : " + position);
        mPosition = MediaConstants.INVALID_POSITION;
    }

    /**
     * @brief Method to remove an item from the adapter after success of remove api .
     * @param position : Position of the item in the adapter..
     */
    public void removeItemSuccess(int position) {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "position is : " + position);
        if (mSportsAlertList != null
                && position != MediaConstants.INVALID_POSITION) {
            mSportsAlertList.remove(position);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "mSportsAlertList is null");
        }
        notifyDataSetChanged();
    }

    /**
     * @brief This method is notified when an item is added to the list.
     * @param sportsTeamAlertInfo : name of the team.
     */
    public void itemChanged(SportsTeamAlertInfo sportsTeamAlertInfo) {
        int size = mSportsAlertList.size();
        SportsTeamAlertInfo sportsTeamAlertInfo1 = mSportsAlertList.get(size - 1);
        mSportsAlertList.remove(size - 1);
        mSportsAlertList.add(sportsTeamAlertInfo);
        mSportsAlertList.add(sportsTeamAlertInfo1);
        notifyDataSetChanged();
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
     * @brief Method for updating the highlight of list item.
     * @param view : selected item view.
     */
    public void updateHighlight(View view) {
        TraceLog.entryLog();
        if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
            notifyItemChanged(mSelectedItemPosition);
            mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the selected list item.
     * @param view : View.
     * @param position : Position.
     */
    public void onItemClick(View view, int position) {
        TraceLog.entryLog();
        if (mPosition == MediaConstants.INVALID_POSITION) {
            SportsTeamAlertInfo sportsTeamAlertInfo;
            sportsTeamAlertInfo = mSportsAlertList.get(position);
            int teamId = mSportsAlertList.get(position).getTeamId();
            int leagueId = mSportsAlertList.get(position).getLeagueId();
            int status;
            status = mSiriusxmSportsNotificationFragment.enableOrDisableSportsAlert(teamId, leagueId);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Api status : " + status);
            mSportsAlertList.set(position, sportsTeamAlertInfo);
            notifyItemChanged(position);
        } else {
            removeItemSelection(mPosition);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface is to communicate between fragment and adapter.
     */
    public interface ISiriusxmSportNotificationRemove {
        /**
         * @brief This method is to initialise the confirmation dialog
         *        when an item is selected for removing.
         * @param sportsTeamAlertInfo : List of SportsTeamAlertInfo.
         * @param index : Index of the item.
         */
        void onSiriuxmSportsNotificationRemove(SportsTeamAlertInfo sportsTeamAlertInfo, int index);

        /**
         * @brief This method is called when the adapter is empty.
         * @param status : True if empty or false if not.
         */
        void onItemEmpty(boolean status);

        /**
         * @brief This method is notified when a team is added to the list.
         */
        void onItemAdd();

        /**
         * @brief This method is used to disable the Add button.
         */
        void onAddDisable();
    }

    /**
     * @brief  Implementation of SiriusxmSportNotifyViewHolder class.
     *         Generic View Holder class where all other view Holder class must extend.
     */
    class SiriusxmSportNotifyViewHolder extends CommonRecyclerViewHolder {

        /**
         * TextView to text of settings list item.
         */
        private TextView mSportsTeamName;

        /**
         * ImageView for sports icon
         */
        private ImageView mImageSportsIcon;

        /**
         * LinearLayout for the container.
         */
        private LinearLayout mLinearLayout;

        /**
         * RelativeLayout for the item remove.
         */
        private RelativeLayout mRelativeLayout;

        /**
         * RelativeLayout for the artist icon layout.
         */
        private RelativeLayout mArtistLayout;

        /**
         * TextView for remove item.
         */
        private TextView mTextRemoveItem;

        /**
         * TextView for team abbrevation.
         */
        private TextView mTextTeamAbbr;

        /**
         * FrameLayout for parent container.
         */
        private FrameLayout mParentContainer;

        /**
         * @brief Constructor for SiriusxmSportNotifyViewHolder class.
         * @param itemView :  Object of view.
         */
        public SiriusxmSportNotifyViewHolder(View itemView) {
            super(itemView);
            mParentContainer = itemView.findViewById(R.id.frame_layout_artist_song_container);
            mLinearLayout = itemView.findViewById(R.id.linear_layout_artist_song_tile_container);
            if (MediaUtils.isSeven(mContext)) {
                mArtistLayout = itemView.findViewById(R.id.artist_icon);
                mArtistLayout.setVisibility(View.GONE);
                mImageSportsIcon = itemView.findViewById(R.id.sports_image);
            } else {
                mImageSportsIcon = itemView.findViewById(R.id.image_artist_song);
            }
            mTextTeamAbbr = itemView.findViewById(R.id.text_team_abbr);
            mSportsTeamName = itemView.findViewById(R.id.text_artist_song_name);
            mRelativeLayout = itemView.findViewById(R.id.relative_layout_item_remove_container);
            mTextRemoveItem = itemView.findViewById(R.id.text_remove_item);
            mParentContainer.setOnTouchListener((View view, MotionEvent motionEvent) -> {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    mSiriusxmSportsNotificationFragment.onTouchEvent(mSelectedItemPosition);
                }
                return false;
            });
            setRootView(mParentContainer);
        }
    }

    /**
     * @brief Method to set the ISiriusxmSportNotificationRemove obejct.
     * @param siriusxmSportNotificationRemove : Object of ISiriusxmSportNotificationRemove.
     */
    public void setSiriusxmSportsRemove(SiriusxmSportsNotificationAdapter
                                                .ISiriusxmSportNotificationRemove siriusxmSportNotificationRemove) {
        mSiriusxmSportNotificationRemove = siriusxmSportNotificationRemove;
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
     * Method to update adapter when list change occurs.
     * @param sportsAlertList : List to populate in adapter.
     */
    public void updateAdapter(List<SportsTeamAlertInfo> sportsAlertList) {
        // Sonarqube fix
        int sportsAlertListSize = mSportsAlertList.size();
        mSportsAlertList = ((sportsAlertList != null) ? new ArrayList<>(sportsAlertList) : null);
        if (sportsAlertListSize != MediaConstants.CONST_ZERO) {
            if (sportsAlertListSize == SiriusXmConstants.SIRIUSXM_SPORTS_LIST_SIZE - MediaConstants.CONST_ONE) {
                mSiriusxmSportNotificationRemove.onAddDisable();
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "mSportsAlertList is not full");
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "updateAdapter : mSportsAlertList is null");
        }
        notifyDataSetChanged();
    }
}

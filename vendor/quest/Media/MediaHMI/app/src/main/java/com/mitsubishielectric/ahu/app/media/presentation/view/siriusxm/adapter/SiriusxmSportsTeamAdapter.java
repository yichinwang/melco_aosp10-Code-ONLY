/**
 * @file       SiriusxmSportsTeamAdapter.java.
 * @brief      This file contains SiriusxmSportsTeamAdapter implementation
 *             for setting up Adapter for sports team list.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Rinson Chacko.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.adapter;

import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This file contains SiriusxmSportsTeamAdapter implementation
 *        for setting up Adapter for sports team list.
 */
public class SiriusxmSportsTeamAdapter extends RecyclerView
        .Adapter<SiriusxmSportsTeamAdapter.SiriusxmSportsTeamViewHolder> implements View.OnClickListener {

    /**
     * Variable to store sports team list.
     */
    private List<SportsTeamAlertInfo> mSportsTeamList;

    /**
     * Variable to store position of selected item.
     */
    private int mPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store position of selected item.
     */
    private int mSportAlertListSize;

    /**
     * Variable to store ISiriusxmManageTeamNotification.
     */
    private ISiriusxmManageTeamNotification mSiriusxmManageTeamNotification;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store a flag value to check if TuneKnob is enabled or not.
     */
    private boolean mIsTuneKnobEnabled = false;

    /**
     * @brief Constructor of SiriusxmSportsTeamAdapter.
     * @param sportsTeamList : List of sports team.
     * @param size : List size.
     */
    public SiriusxmSportsTeamAdapter(List<SportsTeamAlertInfo> sportsTeamList, int size) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSportsTeamList = ((List) ((ArrayList) sportsTeamList).clone());
        for (int index = MediaConstants.INDEX_ZERO; index < sportsTeamList.size(); index++) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "sportsTeamInfo[" + index
                    + "]" + sportsTeamList.get(index));

        }
        mSportAlertListSize = size;
    }

    /**
     * @brief  Called when a new sports team list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : View type as returned by getViewType.
     * @return SiriusxmSportsTeamViewHolder : Returns base holder based on view type.
     */
    @NonNull
    @Override
    public SiriusxmSportsTeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int
            viewType) {
        View view;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_siriusxm_sports_tile,
                parent, false);
        return new SiriusxmSportsTeamViewHolder(view);
    }

    /**
     * @brief Called to bind and display data in view holder classes.
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull SiriusxmSportsTeamViewHolder holder, int position) {
        if (mSportsTeamList != null && !mSportsTeamList.isEmpty()) {
            SportsTeamAlertInfo sportsTeamAlertInfo = mSportsTeamList.get(position);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "sportsTeamAlertInfo is" + sportsTeamAlertInfo);
            setTeamListView(sportsTeamAlertInfo, holder, position);
            holder.mParentContainer.setOnClickListener(view -> {
                onItemClick(view, position, holder);
                mSiriusxmManageTeamNotification.onTouch(mSelectedItemPosition);
            });
            // Checking selected item for highlighting items - TuneKnob
            holder.updateTuneKnobForGridLayout(position, mSelectedItemPosition, mIsTuneKnobEnabled);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onBindViewHolder : mSportsTeamList is null");
        }
    }

    /**
     * @brief Called to set team list view text.
     * @param sportsTeamAlertInfo : Object of SportsTeamAlertInfo class.
     * @param holder : Object of SiriusxmSportsTeamViewHolder class.
     * @param position : Position of the list item.
     */
    private void setTeamListView(SportsTeamAlertInfo sportsTeamAlertInfo,
                                 SiriusxmSportsTeamViewHolder holder, int position) {
        if (sportsTeamAlertInfo != null) {
            String sportsTeamName = sportsTeamAlertInfo.getName();
            String sportsTeamNickName = sportsTeamAlertInfo.getNickName();
            Uri teamLogoUri;
            String imageUri = mSportsTeamList.get(position).getLogoUriString();
            if (imageUri != null) {
                teamLogoUri = Uri.parse(imageUri);
                holder.mTeamLogo.setVisibility(View.VISIBLE);
                holder.mLeagueAbbrev.setVisibility(View.GONE);
                holder.mTeamLogo.setImageURI(null);
                holder.mTeamLogo.setImageURI(teamLogoUri);
                holder.mLeagueAbbrev.setText(sportsTeamAlertInfo.getAbbreviation());
                if (holder.mTeamLogo.getDrawable() == null) {
                    holder.mLeagueAbbrev.setVisibility(View.VISIBLE);
                    holder.mTeamLogo.setVisibility(View.GONE);
                } else {
                    holder.mTeamLogo.setVisibility(View.VISIBLE);
                    holder.mLeagueAbbrev.setVisibility(View.GONE);
                }
            } else {
                holder.mTeamLogo.setVisibility(View.GONE);
                holder.mLeagueAbbrev.setVisibility(View.VISIBLE);
                holder.mLeagueAbbrev.setText(sportsTeamAlertInfo.getAbbreviation());
            }
            if (sportsTeamName != null && sportsTeamNickName != null) {
                holder.mTeamName.setText(String.format("%s%s%s", sportsTeamName.trim(),
                        SiriusXmConstants.INVALID_STRING_WHITE_SPACE, sportsTeamNickName.trim()));
            }
            if (sportsTeamAlertInfo.isFavourite()) {
                holder.mNotificationIcon.setVisibility(View.VISIBLE);
            } else {
                holder.mNotificationIcon.setVisibility(View.GONE);
            }
        } else {
            holder.mNotificationIcon.setVisibility(View.GONE);
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "setTeamListView : sportsTeamAlertInfo is null");
        }
    }

    /**
     * @brief This method returns the total list item count.
     * @return int : Total list count.
     */
    @Override
    public int getItemCount() {
        return mSportsTeamList.size();
    }

    /**
     * @brief Method to handle the click.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.linear_layout_sports_tile_container) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }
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
        mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
    }

    /**
     * @brief Method for updating the selected list item.
     * @param view : View.
     * @param position : Position.
     */
    public void onItemClick(View view, int position, SiriusxmSportsTeamViewHolder holder) {
        SportsTeamAlertInfo sportsTeamAlertInfo = mSportsTeamList.get(position);
        int currentFavListSize = ServiceInterfaceManager.getInstance().getSiriusHmiData()
                .getCurrentSportsAlertListSize();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "currentFavListSize" + currentFavListSize);
        if (holder.mNotificationIcon.getVisibility() == View.VISIBLE) {
            holder.mNotificationIcon.setVisibility(View.GONE);
            if (currentFavListSize > SiriusXmConstants.CONST_ZERO) {
                ServiceInterfaceManager.getInstance().getSiriusHmiData()
                        .setCurrentSportsAlertListSize(currentFavListSize - SiriusXmConstants.CONST_ONE);
            }
        } else {
            if (currentFavListSize < SiriusXmConstants.SIRIUSXM_SPORTS_LIST_SIZE) {
                holder.mNotificationIcon.setVisibility(View.VISIBLE);
                ServiceInterfaceManager.getInstance().getSiriusHmiData()
                        .setCurrentSportsAlertListSize(currentFavListSize + SiriusXmConstants.CONST_ONE);
            }
        }
        if (!sportsTeamAlertInfo.isFavourite() && view != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_ALERT_FAV_LIST_SIZE, currentFavListSize);
            if (currentFavListSize < SiriusXmConstants.SIRIUSXM_SPORTS_LIST_SIZE) {
                sportsTeamAlertInfo.setIsFavourite(true);
                mSiriusxmManageTeamNotification.addTeamForNotification(sportsTeamAlertInfo, position);
            } else {
                mSiriusxmManageTeamNotification.initMaxNotificationReachedModal();
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Maximum notifications reached");
            }
        } else if (sportsTeamAlertInfo.isFavourite()) {
            mSportAlertListSize = mSportAlertListSize - MediaConstants.CONST_ONE;
            sportsTeamAlertInfo.setIsFavourite(false);
            mSiriusxmManageTeamNotification.removeTeamForNotification(sportsTeamAlertInfo
                    .getTeamId(), sportsTeamAlertInfo.getLeagueId(), position);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Selected list item not updated");
        }
    }

    /**
     * @brief Method to add or remove teams to favorite on API success.
     *        Values of alertStatus can be 0 or 1.
     * @param position      : Selected position.
     * @param alertStatus   : Sports team alert status.
     */
    public void updateAlerts(int position, int alertStatus) {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "UpdateAlerts pos:"
                + position + "alert:" + alertStatus);
        if (mSportsTeamList != null && mSportsTeamList.size() > MediaConstants.CONST_ZERO
                && position > MediaConstants.INVALID_POSITION) {
            SportsTeamAlertInfo sportsTeamAlertInfo = mSportsTeamList.get(position);

            if (alertStatus == SiriusxmConstants.ApiResult.RESULT_FAIL) {
                sportsTeamAlertInfo.setIsFavourite(false);
                int currentFavListSize = ServiceInterfaceManager.getInstance().getSiriusHmiData()
                        .getCurrentSportsAlertListSize();
                ServiceInterfaceManager.getInstance().getSiriusHmiData()
                        .setCurrentSportsAlertListSize(currentFavListSize - SiriusXmConstants.CONST_ONE);


                mSportsTeamList.set(position, sportsTeamAlertInfo);
                notifyItemChanged(position);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Alert status is success");
            }
        }
    }

    /**
     * @brief  Implementation of SiriusxmSportsTeamViewHolder class.
     *         Generic View Holder class where all other view Holder class must extend.
     */
    class SiriusxmSportsTeamViewHolder extends CommonRecyclerViewHolder {

        /**
         * TextView to text of settings list item.
         */
        private TextView mTeamName;

        /**
         * ImageView for sports team icon
         */
        private ImageView mTeamLogo;

        /**
         * LinearLayout for the container.
         */
        private ImageView mNotificationIcon;

        /**
         * TextView for team abbreviation.
         */
        private TextView mLeagueAbbrev;

        /**
         * Variable of parent layout.
         */
        private FrameLayout mParentContainer;

        /**
         * @brief Constructor for SiriusxmArtistSongViewHolder class.
         * @param itemView : Object of view.
         */
        public SiriusxmSportsTeamViewHolder(View itemView) {
            super(itemView);
            mParentContainer = itemView.findViewById(R.id.frame_layout_sports_container);
            mTeamName = itemView.findViewById(R.id.text_sports_league_name);
            mTeamLogo = itemView.findViewById(R.id.image_sports_logo);
            mNotificationIcon = itemView.findViewById(R.id.image_notification_icon);
            mLeagueAbbrev = itemView.findViewById(R.id.text_team_abbrevation);
            mParentContainer.setOnTouchListener((View view, MotionEvent event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mSiriusxmManageTeamNotification.onTouch(mSelectedItemPosition);
                }
                return false;
            });
            setRootView(mParentContainer);
        }
    }

    /**
     * @brief Method to set the ISiriusxmManageTeamNotification object.
     * @param siriusxmManageTeamNotification : Object of ISiriusxmManageTeamNotification.
     */
    public void setSiriusxmTeamNotification(ISiriusxmManageTeamNotification siriusxmManageTeamNotification) {
        mSiriusxmManageTeamNotification = siriusxmManageTeamNotification;
    }

    /**
     * @brief This interface is to communicate between Sports team fragment and sports league.
     */
    public interface ISiriusxmManageTeamNotification {
        /**
         * @brief Method to add Team for notification.
         * @param sportsTeamAlertInfo : Selected team info.
         * @param position : Selected position.
         */
        void addTeamForNotification(SportsTeamAlertInfo sportsTeamAlertInfo, int position);

        /**
         * @brief Method to remove team from notification.
         * @param teamId   : Id of the team.
         * @param leagueId : Id of the league.
         * @param position : Selected position.
         */
        void removeTeamForNotification(int teamId, int leagueId, int position);

        /**
         * @brief Method to enable notification icon.
         * @param position : Position of the item.
         */
        void enableNotificationIcon(int position);

        /**
         * @brief  Method to get the touch listner of siriusxm notification fragment.
         * @param mSelectedItemPosition : Current selected item position.
         */
        void onTouch(int mSelectedItemPosition);

        /**
         * Method to init the Siriusxm maximum notifications reached modal.
         */
        void initMaxNotificationReachedModal();
    }
}

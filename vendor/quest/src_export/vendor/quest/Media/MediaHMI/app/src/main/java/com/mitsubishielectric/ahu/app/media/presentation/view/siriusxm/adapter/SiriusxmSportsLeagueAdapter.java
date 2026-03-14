/**
 * @file       SiriusxmSportsLeagueAdapter.java.
 * @brief      This file contains SiriusxmSportsLeagueAdapter implementation
 *             for setting up Adapter for sports league list.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Rinson Chacko.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.adapter;

import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This file contains SiriusxmSportsLeagueAdapter implementation
 *        for setting up Adapter for sports league list.
 */
public class SiriusxmSportsLeagueAdapter extends RecyclerView.Adapter<SiriusxmSportsLeagueAdapter
        .SiriusxmSportsLeagueViewHolder> {

    /**
     * Variable to store sports league list.
     */
    private List<LeagueInfo> mSportsLeagueList;

    /**
     * Variable to store position of selected item.
     */
    private int mPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store ItemAddTeamListListener object.
     */
    private ItemAddTeamListListener mItemAddTeamListListener;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * Variable to store a flag value to check if TuneKnob is enabled or not.
     */
    private boolean mIsTuneKnobEnabled = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor of SiriusxmSportsLeagueAdapter.
     * @param sportsLeagueList : List of sports leagues.
     */
    public SiriusxmSportsLeagueAdapter(List<LeagueInfo> sportsLeagueList) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSportsLeagueList = ((List) ((ArrayList) sportsLeagueList).clone());
    }

    /**
     * @brief  Called when a new sports league list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : View type as returned by getViewType.
     * @return SiriusxmSportsLeagueViewHolder : Returns base holder based on view type.
     */
    @NonNull
    @Override
    public SiriusxmSportsLeagueViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int
            viewType) {
        View view;
        view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_siriusxm_sports_tile,
                parent, false);
        return new SiriusxmSportsLeagueViewHolder(view);
    }

    /**
     * @brief Called to bind and display data in view holder classes.
     * @param holder : Instance of the RecyclerView ViewHolder.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull SiriusxmSportsLeagueViewHolder holder, int position) {
        TraceLog.entryLog();
        LeagueInfo leagueInfo = mSportsLeagueList.get(position);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "LeagueInfo is" + leagueInfo);
        if (leagueInfo != null) {
            int leagueId = leagueInfo.getLeagueId();
            holder.mLeagueName.setText(leagueInfo.getShortName());
            String imageUri = leagueInfo.getLogoUriString();
            if (imageUri != null) {
                Uri teamLogoUri = Uri.parse(imageUri);
                holder.mLeagueLogo.setImageURI(null);
                holder.mLeagueLogo.setImageURI(teamLogoUri);
                holder.mLeagueLogo.setVisibility(View.VISIBLE);
                holder.mLeagueAbbrev.setVisibility(View.GONE);
                holder.mLeagueAbbrev.setText(leagueInfo.getShortName());
                if (holder.mLeagueLogo.getDrawable() == null) {
                    holder.mLeagueAbbrev.setVisibility(View.VISIBLE);
                    holder.mLeagueLogo.setVisibility(View.GONE);
                } else {
                    holder.mLeagueLogo.setVisibility(View.VISIBLE);
                    holder.mLeagueAbbrev.setVisibility(View.GONE);
                }
            } else {
                holder.mLeagueLogo.setVisibility(View.GONE);
                holder.mLeagueAbbrev.setVisibility(View.VISIBLE);
                holder.mLeagueAbbrev.setText(leagueInfo.getShortName());
            }
            holder.mParentContainer.setOnClickListener(view -> {
                if (view.getId() == R.id.frame_layout_sports_container) {
                    if (mItemAddTeamListListener != null) {
                        mItemAddTeamListListener.onItemClick(leagueId);
                    } else {
                        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "mItemAddTeamListListener is null");
                    }
                }
                mItemAddTeamListListener.onTouchEvent(mSelectedItemPosition);
            });
            // Checking selected item for highlighting items - TuneKnob
            holder.updateTuneKnobForGridLayout(position, mSelectedItemPosition, mIsTuneKnobEnabled);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method returns the total list item count.
     * @return int : Total list count.
     */
    @Override
    public int getItemCount() {
        return mSportsLeagueList.size();
    }

    /**
     * @brief This method returns the position of the selected item.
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
        notifyItemChanged(mSelectedItemPosition);
        mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
    }

    /**
     * @brief Implementation of SiriusxmSportsLeagueViewHolder class.
     *         Generic View Holder class where all other view Holder class must extend.
     */
    class SiriusxmSportsLeagueViewHolder extends CommonRecyclerViewHolder {

        /**
         * TextView to text of settings list item.
         */
        private TextView mLeagueName;

        /**
         * ImageView for artist/song icon
         */
        private ImageView mLeagueLogo;

        /**
         * TextView for team abbreviation.
         */
        private TextView mLeagueAbbrev;

        /**
         * Variable of parent layout.
         */
        private FrameLayout mParentContainer;

        /**
         * @brief Constructor for SiriusxmSportsLeagueViewHolder class.
         * @param itemView :  Object of view.
         */
        public SiriusxmSportsLeagueViewHolder(View itemView) {
            super(itemView);
            mParentContainer = itemView.findViewById(R.id.frame_layout_sports_container);
            mLeagueName = itemView.findViewById(R.id.text_sports_league_name);
            mLeagueLogo = itemView.findViewById(R.id.image_sports_logo);
            mLeagueAbbrev = itemView.findViewById(R.id.text_team_abbrevation);
            setRootView(mParentContainer);
        }
    }

    /**
     * @brief This interface is to add team list fragment.
     */
    public interface ItemAddTeamListListener {
        /**
         * @brief Method to set the corresponding team based on the league.
         * @param leagueId : id of league
         */
        void onItemClick(int leagueId);

        /**
         * @brief Touch event of Recyclerview item.
         * @param highlightPosition : Highlight item position.
         */
        void onTouchEvent(int highlightPosition);
    }

    /**
     * @brief Method to set ItemAddTeamListListener object.
     * @param itemAddTeamListListener : Object of ItemAddTeamListListener.
     */
    public void setSiriusxmTeamAdd(SiriusxmSportsLeagueAdapter
                                                .ItemAddTeamListListener itemAddTeamListListener) {
        this.mItemAddTeamListListener = itemAddTeamListListener;
    }
}

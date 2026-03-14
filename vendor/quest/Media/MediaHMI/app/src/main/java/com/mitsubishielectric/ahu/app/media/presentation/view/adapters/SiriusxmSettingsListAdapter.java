/**
 * @file      SiriusxmSettingsListAdapter.java
 * @brief     Adapter class used to populate and show siriusxm setting list
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISiriusxmSettingsListItemClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.SiriusxmSettingsListFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation of SiriusxmSettingsListAdapter class.
 */
public class SiriusxmSettingsListAdapter extends RecyclerView
        .Adapter<SiriusxmSettingsListAdapter.SiriusxmSettingsListViewHolder> {
    /**
     * Variable to store item click listener object
     */
    private ISiriusxmSettingsListItemClickListener mItemClickListener;

    /**
     * String array to store items of setting list
     */
    private List<SiriusxmSettingsListItem> mSettingList;

    /**
     * Variable to store object of SiriusxmSettingsListFragment.
     */
    private SiriusxmSettingsListFragment mSiriusxmSettingsListFragment;

    /**
     * Variable to store the tuner status.
     */
    private boolean mTuneStartStatus;

    /**
     * Variable to store the block explicit status.
     */
    private boolean mBlockExplicit;

    /**
     * Variable to store Context.
     */
    private Context mContext;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = -1;

    /**
     * Variable to store all notifications status.
     */
    private boolean mAllNotificationStatus;

    /**
     * Variable to store subscription status.
     */
    private int mSubscriptionStatus;

    /**
     * Variable to store a flag value to check if TuneKnob is enabled or not.
     */
    private boolean mIsTuneKnobEnabled = false;

    /**
     * Variable to store screen size supported.
     */
    private boolean mScreenSizeSupported;

    /**
     * @brief Constructor of SiriusxmSettingsAdapter class.
     * @param siriusxmSettingsList : Pass the siriusxm setting list array into the constructor.
     * @param listener : Pass the list item, click listener to constuctor.
     */
    public SiriusxmSettingsListAdapter(List<SiriusxmSettingsListItem> siriusxmSettingsList,
                                       ISiriusxmSettingsListItemClickListener listener,
                                       SiriusxmSettingsListFragment siriusxmSettingsListFragment, Context context) {
        TraceLog.entryLog();
        mSettingList = ((List) ((ArrayList) siriusxmSettingsList).clone());
        mItemClickListener = listener;
        mSiriusxmSettingsListFragment = siriusxmSettingsListFragment;
        mScreenSizeSupported = (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext));
        mBlockExplicit = mSiriusxmSettingsListFragment.getBlockExplicitStatus();
        mTuneStartStatus = mSiriusxmSettingsListFragment.getTuneStartStatus();
        mAllNotificationStatus = mSiriusxmSettingsListFragment.getAllNotificationStatus();
        mSubscriptionStatus = mSiriusxmSettingsListFragment.getSubscriptionStatusFromHmiData();
        mContext = context;
        TraceLog.exitLog();
    }

    /**
     * @brief  Called when a new siriusxm setting list item need to be created.
     * @param  parent : Parent view group.
     * @param  viewType : view type of the new list.
     * @return SiriusxmSettingsListViewHolder : Returns a new SiriusxmSettingsListViewHolder.
     */
    @NonNull
    @Override
    public SiriusxmSettingsListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int
            viewType) {
        View view;
        switch (viewType) {
            case SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_NORMAL:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .siriusxm_setting_list_item_normal, parent, false);
                break;

            case SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_BUTTON:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .fragment_siriusxm_settings_one_button, parent, false);
                break;

            case SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_ACCOUNT_ACCESS:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .fragment_sxm_account_information, parent, false);
                break;

            default:
                view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                        .siriusxm_setting_list_item_normal, parent, false);
                break;
        }
        return new SiriusxmSettingsListViewHolder(view, mContext);
    }

    /**
     * @brief: Function returns the view type.
     * @param  position : Position of the view type.
     * @return int : View type.
     */
    @Override
    public int getItemViewType(int position) {
        TraceLog.entryLog();
        int type = MediaConstants.CONST_ZERO;
        int itemType = mSettingList.get(position).getItemType();
        if (itemType != MediaConstants.ITEM_INVALID) {
            type = itemType;
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "");
        }
        TraceLog.exitLog();
        return type;
    }

    /**
     * @brief Called to display the data in the siriusxm settings list item.
     * @param holder : Instance of the siriusxm settings list for the corresponding list item.
     * @param position : Position of the current list item.
     */
    @Override
    public void onBindViewHolder(@NonNull SiriusxmSettingsListViewHolder holder, int position) {
        if (position > MediaConstants.INVALID_POSITION) {
            int itemId = mSettingList.get(position).getSxmSettingsListItemId();
            if (itemId != MediaConstants.INVALID_POSITION) {
                String sxmSettingsListItemName = mSettingList.get(position)
                        .getSxmSettingsListItemName();
                switch (itemId) {
                    case SiriusXmConstants.SiriusxmSettingsList.ACCOUNT_ALL_ACCESS:
                        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                                "SubscriptionStatus : "
                                        + mSubscriptionStatus);
                        showSubscriptionDetails(holder);
                        break;
                    case SiriusXmConstants.SiriusxmSettingsList.NOTIFICATIONS:
                        holder.mTextViewSettingListItemsName.setText(sxmSettingsListItemName);
                        enableCheckBox(holder, mAllNotificationStatus);
                        break;
                    case SiriusXmConstants.SiriusxmSettingsList.MANAGE_NOTIFICATIONS:
                        holder.mTextViewSettingListItemsName.setText(sxmSettingsListItemName);
                        break;
                    case SiriusXmConstants.SiriusxmSettingsList.BLOCK_EXPLICIT:
                        holder.mTextViewSettingListItemsName.setText(sxmSettingsListItemName);
                        enableCheckBox(holder, mBlockExplicit);
                        break;
                    case SiriusXmConstants.SiriusxmSettingsList.TUNE_START:
                        holder.mTextViewSettingListItemsName.setText(sxmSettingsListItemName);
                        enableCheckBox(holder, mTuneStartStatus);
                        break;
                    case SiriusXmConstants.SiriusxmSettingsList.SIRIUSXM_HELP_SUPPORT:
                        holder.mTextViewSettingListItemsName.setText(sxmSettingsListItemName);
                        break;
                    default:
                        TraceLog.log(Log.WARN, MediaConstants.TAG, "Inside default");
                        break;
                }
            }
            // Checking selected item for highlighting items - TuneKnob
            holder.updateTuneKnob(position, mSelectedItemPosition, mIsTuneKnobEnabled);
        }
    }

    /**
     * @brief Method to show subscription details in Siriusxm Settings
     * @param holder : Instance of SiriusxmSettingsListViewHolder
     */
    private void showSubscriptionDetails(SiriusxmSettingsListViewHolder holder) {
        if (mSubscriptionStatus == SiriusxmConstants.SubscriptionStatus.SUBSCRIBED) {
            String text = (MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.siriusxm_settings_list_account)
                    .concat(MediaConstants.SPACE_HYPHEN_STRING + MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.siriusxm_settings_list_account_status_subscribed)));
            holder.mTextViewSettingListItemsName.setText(text);
            holder.mSubscribeButton.setVisibility(View.GONE);
        } else if (mSubscriptionStatus == SiriusxmConstants.SubscriptionStatus.NOT_SUBSCRIBED) {
            String text = (MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.siriusxm_settings_list_account)
                    .concat(MediaConstants.SPACE_HYPHEN_STRING + MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.siriusxm_settings_list_account_subcription)));
            holder.mSubscribeButton.setVisibility(View.VISIBLE);
            holder.mTextViewSettingListItemsName.setText(text);
            holder.mSubscribeButton.setText(mContext.getResources()
                    .getText(hmi.common.resources.R.string
                            .siriusxm_settings_list_account_subcription_button_text));
            holder.mSubscribeButton.setOnClickListener(v -> {
                if (v.getId() == R.id.btn_subscribe_button) {
                    mSiriusxmSettingsListFragment.showSubscriptionModal();
                }
            });
        } else {
            holder.mTextViewSettingListItemsName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.siriusxm_settings_list_account));
            holder.mSubscribeButton.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to enable check box
     * @param holder : Instance of SiriusxmSettingsListViewHolder
     * @param checkBoxStatus : Checkbox status of settings list item
     */

    private void enableCheckBox(SiriusxmSettingsListViewHolder holder, Boolean checkBoxStatus) {
        holder.mCheckBox.setChecked(checkBoxStatus);
        if (mScreenSizeSupported) {
            setCheckBoxBackground(holder);
        }
        holder.enableCheckListener();
    }

    /**
     * @brief Method to set checkbox background.
     * @param holder : Instance of SiriusxmSettingsListViewHolder
     */
    private void setCheckBoxBackground(SiriusxmSettingsListViewHolder holder) {
        holder.mLinearLayoutListImageContainer.setSelected(holder.mCheckBox.isChecked());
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
     */
    public void updateHighlight() {
        if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
            notifyItemChanged(mSelectedItemPosition);
            mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        }
    }

    /**
     * @brief  Function which returns the total list item count.
     * @return int : Returns the total list count.
     */
    @Override
    public int getItemCount() {
        return mSettingList.size();
    }

    /**
     * @brief Method to get the block explicit notification status.
     * @param status : True or false.
     */
    public void notifyFamilySafe(boolean status) {
        TraceLog.entryLog();
        if (status != mBlockExplicit) {
            mBlockExplicit = status;
            notifyItemChanged(SiriusXmConstants.SiriusxmSettingsList.BLOCK_EXPLICIT);
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "notifyFamilySafe" + status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the tune start notify event.
     * @param status : True or false.
     */
    public void notifyTuneStart(boolean status) {
        TraceLog.entryLog();
        if (mTuneStartStatus != status) {
            mTuneStartStatus = status;
            notifyItemChanged(SiriusXmConstants.SiriusxmSettingsList.TUNE_START);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable or disable the notification status.
     * @param notificationStatus : All notification status.
     */
    public void onNotifyAllNotificationStatus(boolean notificationStatus) {
        TraceLog.entryLog();
        if (mAllNotificationStatus != notificationStatus) {
            mAllNotificationStatus = notificationStatus;
            notifyItemChanged(SiriusXmConstants.SiriusxmSettingsList.NOTIFICATIONS);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "Current NotificationStatus is same as updated one");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to represent the subscription status.
     * @param subscriptionStatus : All subscription status.
     */
    public void onNotifySubscriptionStatusChange(int subscriptionStatus) {
        TraceLog.entryLog();
        mSubscriptionStatus = subscriptionStatus;
        notifyItemChanged(SiriusXmConstants.SiriusxmSettingsList.ACCOUNT_ALL_ACCESS);
        TraceLog.exitLog();
    }

    /**
     * @brief This is the view holder class for siriusxm setting list.
     */
    public class SiriusxmSettingsListViewHolder extends CommonRecyclerViewHolder {

        /**
         * R1TextView to text of settings list item.
         */
        private TextView mTextViewSettingListItemsName;

        /**
         * Variable to store the subscription button.
         */
        private Button mSubscribeButton;

        /**
         * Variable to store relative layout.
         */
        private RelativeLayout mParentLayout;

        /**
         * Variable to store LinearLayout layout.
         */
        private LinearLayout mLinearLayoutListImageContainer;

        /**
         * Variable to store checkbox.
         */
        private CheckBox mCheckBox;

        /**
         * @brief Constructor for SiriusxmSettingsListViewHolder.
         * @param itemView : variable to hold view.
         */
        @SuppressLint("ClickableViewAccessibility")
        private SiriusxmSettingsListViewHolder(View itemView, Context context) {
            super(itemView);
            mContext = context;
            mTextViewSettingListItemsName = itemView.findViewById(R.id
                    .text_view_siriusxm_setting_item_name);
            mSubscribeButton = itemView.findViewById(R.id.btn_subscribe_button);
            mParentLayout = itemView.findViewById(R.id.relative_layout_siriusxm_settings_list_item);
            mLinearLayoutListImageContainer = itemView.findViewById(R.id.linear_layout_siriusxm_list_image);
            mParentLayout.setOnClickListener(view -> {
                int position = getAdapterPosition();
                mItemClickListener.onClickSettingListItem(position);
                // CACDF-30043 : Block Explicit content check box does not reflect
                // the selected enable/disable option with a tick mark.
                enableBlockExplicit(position);
            });
            mTextViewSettingListItemsName.setOnClickListener(v -> {
                int position = getAdapterPosition();
                mItemClickListener.onClickSettingListItem(position);
                // CACDF-30043 : Block Explicit content check box does not reflect
                // the selected enable/disable option with a tick mark.
                enableBlockExplicit(position);
            });

            mParentLayout.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    mItemClickListener.onTouch(mSelectedItemPosition);
                }
                return false;
            });

            mCheckBox = itemView.findViewById(R.id.custom_checkbox);
            if (mCheckBox != null) {
                mCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    onCheckedChanged(isChecked);
                });
            } else {
                TraceLog.log(Log.WARN, MediaConstants.TAG, "item view not found");
            }
        }

        /**
         * @brief Method to enable/disable block explicit checkbox
         * @param adapterPosition : Adapter position
         */
        private void enableBlockExplicit(int adapterPosition) {
            if ((adapterPosition == SiriusXmConstants.SiriusxmSettingsList.BLOCK_EXPLICIT
                    || adapterPosition == SiriusXmConstants.SiriusxmSettingsList.TUNE_START
                    || adapterPosition == SiriusXmConstants.SiriusxmSettingsList.NOTIFICATIONS)
                    && mCheckBox != null) {
                mCheckBox.setChecked(!mCheckBox.isChecked());
                if (mScreenSizeSupported) {
                    mLinearLayoutListImageContainer.setSelected(mCheckBox.isChecked());
                } else {
                    TraceLog.log(Log.WARN, MediaConstants.TAG, "item not found");
                }
            }
        }

        /**
         * @param isChecked : True when option is turned ON or else false.
         */
        private void onCheckedChanged(boolean isChecked) {
            int position = getAdapterPosition();
            if (position == SiriusXmConstants.SiriusxmSettingsList.BLOCK_EXPLICIT) {
                mBlockExplicit = isChecked;
            } else if (position == SiriusXmConstants.SiriusxmSettingsList.TUNE_START) {
                mTuneStartStatus = isChecked;
            } else if (position == SiriusXmConstants.SiriusxmSettingsList.NOTIFICATIONS) {
                mAllNotificationStatus = isChecked;
            } else {
                TraceLog.log(Log.WARN, MediaConstants.TAG, "Invalid position");
            }
            mItemClickListener.onListItemChecked(position, isChecked);
        }

        /**
         * @brief Method to enable the toggle button click.
         */
        private void enableCheckListener() {
            TraceLog.entryLog();
            mCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                onCheckedChanged(isChecked);
            });
            TraceLog.exitLog();
        }
    }
}

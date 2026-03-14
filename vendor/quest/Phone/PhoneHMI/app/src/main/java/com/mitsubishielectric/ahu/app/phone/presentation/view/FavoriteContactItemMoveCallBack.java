/**
 * @file      FavoriteItemMoveCallBack.java
 * @brief     This Class is used to handle drag and drop events in favourite list.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Saji S A
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.util.Log;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.FavoriteContactListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief  This Class is used to handle drag and drop events in favourite list.
 */
public class FavoriteContactItemMoveCallBack extends ItemTouchHelper.Callback {

    /**
     *  variable to store drag invalid position.
     */
    private static final int DRAG_INVALID_POSITION = -1;

    /**
     * Variable to store start position.
     */
    private int mDragFromPosition;

    /**
     * Variable to store  drop position.
     */
    private int mDragToPosition;

    /**
     * Variable to store not draggable flags.
     */
    private int mNotDraggableFlag = PhoneHmiConstants.DEFAULT_DRAG_FLAG;

    /**
     * List of Favorite contacts
     */
    private List<FavoriteContactData> mFavoriteContactsList;

    /**
     * Instance of FavoriteContactData to store drag data;
     */
    private FavoriteContactData mFavoriteContactData;

    /**
     * Instance of IFavoriteContactItemMoveListener.
     */
    private IFavoriteContactItemMoveListener mFavoriteItemMoveListener;

    /**
     * Instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of FavoriteContactListItem view holder
     */
    private FavoriteContactListAdapter.ContactListViewHolder mCurrentHolder;

    /**
     * @breif Method to setup the member variables.
     * @param favoriteContactsList : Contact's favorite list.
     * @param favoriteItemMoveListener : Listener for favorites being moved.
     */
    public FavoriteContactItemMoveCallBack(List<FavoriteContactData> favoriteContactsList,
                                           IFavoriteContactItemMoveListener favoriteItemMoveListener
                                           ) {
        TraceLog.entryLog();
        this.mFavoriteContactsList = new ArrayList<>(favoriteContactsList);
        mDragFromPosition =  DRAG_INVALID_POSITION;
        mDragToPosition = DRAG_INVALID_POSITION;
        mFavoriteItemMoveListener = favoriteItemMoveListener;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                FavoriteContactItemMoveCallBack.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method to get movement flags when it is long pressed.
     * @param recyclerView : The RecyclerView which is controlled by the ItemTouchHelper.
     * @param viewHolder : Current view holder position where user is clicked.
     * @return int : Return drag flags.
     */
    @Override
    public int getMovementFlags(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_GET_MOVEMENT_FLAGS_ENTRY);
        TraceLog.entryLog();
        int movementFlag;
        movementFlag = makeMovementFlags(mNotDraggableFlag, mNotDraggableFlag);
        if (viewHolder != null) {
            if (isViewHolderInFavouriteList(viewHolder.getAdapterPosition())
                    && mFavoriteContactsList.size() > PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                movementFlag = makeFlag(ItemTouchHelper.ACTION_STATE_DRAG,
                        ItemTouchHelper.DOWN | ItemTouchHelper.UP
                                | ItemTouchHelper.START | ItemTouchHelper.END);
            } else {
                //Do nothing
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.PHONE_FAVORITE_CONTACT_LIST_VIEW_HOLDER_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isMovePossible " + movementFlag);
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_GET_MOVEMENT_FLAG_MOVEMENT_FLAG,
                movementFlag, "isMovePossible " + movementFlag);
        TraceLog.exitLog();
        return movementFlag;
    }

    /**
     * @breif Method used to return flag whether view is draggable on long press.
     * @return boolean : Flag to return if possible or not.
     */
    @Override
    public boolean isLongPressDragEnabled() {
        super.isLongPressDragEnabled();
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_IS_LONG_PRESS_DRAG_ENABLED_ENTRY);
        TraceLog.exitLog();
        return true;
    }

    /**
     * @breif This is an overridden method when drop event take place and clear the view.
     * @param recyclerView The RecyclerView which is controlled by the ItemTouchHelper.
     * @param viewHolder : View holder which the user is dragged.
     */
    @Override
    public void clearView(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
        super.clearView(recyclerView, viewHolder);
        TraceLog.entryLog();
        //CACDF-39550 Delay observed while performing drag and drop operation in favourite screen
        if (viewHolder instanceof FavoriteContactListAdapter.ContactListViewHolder) {
            FavoriteContactListAdapter.ContactListViewHolder contactListViewHolder =
                    (FavoriteContactListAdapter.ContactListViewHolder) viewHolder;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Dragging from " + mDragFromPosition
                    + " To " + mDragToPosition);
            mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_CLEAR_VIEW_CALL_BACK_DRAG_POSITION,
                    new Integer[]{mDragFromPosition, mDragToPosition});
            if (mFavoriteItemMoveListener != null) {
                mFavoriteItemMoveListener.onFavoriteItemMoved(mDragFromPosition,
                        mDragToPosition, contactListViewHolder, mFavoriteContactData);
            }
            mDragFromPosition = DRAG_INVALID_POSITION;
            mDragToPosition = DRAG_INVALID_POSITION;
        }
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method  called when one view holder moved to another view holder position.
     * @param recyclerView : The RecyclerView which is controlled by the ItemTouchHelper.
     * @param viewHolder : The ViewHolder which is being dragged by the user.
     * @param target : The ViewHolder over which the currently active item is being dragged.
     * @return boolean : Return true if contact item move is takesplace.
     */
    @Override
    public boolean onMove(RecyclerView recyclerView,
                          RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
        boolean isPossible = false;
        TraceLog.entryLog();
        if (viewHolder instanceof FavoriteContactListAdapter.ContactListViewHolder
                && target instanceof FavoriteContactListAdapter.ContactListViewHolder) {
            int dragFromPosition = viewHolder.getAdapterPosition();
            int dragTargetPosition = target.getAdapterPosition();
            if (mDragFromPosition == DRAG_INVALID_POSITION) {
                mDragFromPosition = dragFromPosition;
                mFavoriteContactData = mFavoriteContactsList.get(mDragFromPosition);
            }
            if (isViewHolderInFavouriteList(dragFromPosition)) {
                mDragToPosition = dragTargetPosition;
                isPossible = true;
                if (mFavoriteItemMoveListener != null) {
                    mFavoriteItemMoveListener.onViewHolderMoved(dragFromPosition, dragTargetPosition);
                }
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.PHONE_FAVORITE_CONTACT_LIST_VIEW_HOLDER_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isMovePossible " + isPossible);
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_ON_MOVE_IS_MOVE_POSSIBLE,
                isPossible, "isMovePossible " + isPossible);
        TraceLog.exitLog();
        return isPossible;
    }

    /**
     * @breif This is overridden method Called when the ViewHolder swiped or dragged by the ItemTouchHelper is changed.
     * @param viewHolder : The ViewHolder which is being dragged by the user.
     * @param actionState : Action state of the current view holder which is being dragged by the user.
     */
    @Override
    public void onSelectedChanged(RecyclerView.ViewHolder viewHolder, int actionState) {
        super.onSelectedChanged(viewHolder, actionState);
        TraceLog.entryLog();
        if (actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
            if (viewHolder instanceof FavoriteContactListAdapter.ContactListViewHolder) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "instance of viewHolder");
                FavoriteContactListAdapter.ContactListViewHolder contactListViewHolder =
                        (FavoriteContactListAdapter.ContactListViewHolder) viewHolder;
                if (mFavoriteItemMoveListener != null) {
                    mFavoriteItemMoveListener.onViewHolderSelected(contactListViewHolder);
                    mCurrentHolder = contactListViewHolder;
                }
            }
        } else if (actionState == ItemTouchHelper.ACTION_STATE_IDLE) {
            if (mCurrentHolder != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "viewHolder in idle state");
                mFavoriteItemMoveListener.onViewHolderUnSelected(mCurrentHolder);
                mCurrentHolder = null;
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "actionstate:" + actionState);
        }
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method called when selecting drop target for the dragged View
     * @param recyclerView : The RecyclerView which is controlled by the ItemTouchHelper.
     * @param current : The ViewHolder which is being dragged by the user.
     * @param target : The ViewHolder over which the currently active item is being dragged.
     * @return boolean : Return true, If contact item is drop over the target position.
     */
    @Override
    public boolean canDropOver(RecyclerView recyclerView,
                               RecyclerView.ViewHolder current, RecyclerView.ViewHolder target) {
        TraceLog.entryLog();
        boolean isPossible = false;
        if (target != null) {
            //check the drop  is allowable or not
            if (isViewHolderInFavouriteList(target.getAdapterPosition())) {
                isPossible = true;
            } else {
                isPossible = false;
            }
        } else {
            mLogUtility.info(PhoneHmiLogIds.PHONE_FAVORITE_CONTACT_LIST_VIEW_HOLDER_NULL);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isDropPossible " + isPossible);
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_CAN_DROP_OVER_IS_DROP_POSSIBLE,
                isPossible, "isDropPossible " + isPossible);
        TraceLog.exitLog();
        return isPossible;
    }

    /**
     * @breif This is an overridden method  called when swipe happens.
     * @param viewHolder : View holder in the recycler view.
     * @param direction : Direction in which swipe take place.
     */
    @Override
    public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
        TraceLog.entryLog();
        //DoNothing.
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method  to disable or enable swipe.
     * @return boolean : Return true, If the swipe enabled.
     */
    @Override
    public boolean isItemViewSwipeEnabled() {
        return false;
    }

    /**
     * @breif Method to know whether view holder  is in favourite list region or not
     * @param currentPosition : position of view holder in the recycler view.
     * @return boolean : Return true, If the currentPosition index contains the favorite contact item
     */
    private boolean isViewHolderInFavouriteList(int currentPosition) {
        TraceLog.entryLog();
        boolean isPresent;
        if (mFavoriteContactsList != null && mFavoriteContactsList.size() > CommonControlConstants.LENGTH_ZERO
                && currentPosition < mFavoriteContactsList.size()) {
            isPresent = true;
        } else {
            isPresent = false;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isFavourite" + isPresent);
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_IS_VIEW_HOLDER_NOT_IN_FAVOURITE_LIST_IS_FAVOURITE,
                isPresent, "isFavourite " + isPresent);
        TraceLog.exitLog();
        return isPresent;
    }

    /**
     * @breif Method to set favorite list when favourite list changes in Db.
     * @param favoriteContactsList : Contact's favorite list.
     */
    public void setFavoriteContactsList(List<FavoriteContactData> favoriteContactsList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_SET_FAVOURITE_CONTACTS_LIST_ENTRY);
        if (favoriteContactsList != null) {
            mFavoriteContactsList.clear();
            mFavoriteContactsList.addAll(favoriteContactsList);
        } else {
            mLogUtility.warn(PhoneHmiLogIds
                    .PHONE_FAVORITE_CONTACT_LIST_NULL);
        }
        TraceLog.exitLog();
    }
}

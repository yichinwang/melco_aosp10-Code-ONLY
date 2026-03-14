/**
 * @file      FavoriteItemMoveCallBack.java
 * @brief     This Class is used to handle drag and drop events in favourite list.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Ajithkumar A.V
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.util.Log;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.ContactsList;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.presentation.view.adapters.ContactListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief  This Class is used to handle drag and drop events in favourite list.
 */
public class FavoriteItemMoveCallBack extends ItemTouchHelper.Callback {

    /**
     * Variable to store the default index  in a list.
     */
    private static final int DEFAULT_INDEX = 1;

    /**
     * Favorite Header position.
     */
    private static final int FAVORITE_HEADER_POSITION = 1;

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
     * variable to store not draggable flags.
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
     * Instance of IFavoriteItemMoveListener.
     */
    private IFavoriteItemMoveListener mFavoriteItemMoveListener;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * @breif Method to setup the member variables.
     * @param favoriteContactsList : contact's favorite list.
     * @param favoriteItemMoveListener : listener for favorites being moved.
     * @param bounceViewListener : bounce view event listener for intercept touch event.
     */
    public FavoriteItemMoveCallBack(List<FavoriteContactData> favoriteContactsList,
                                    IFavoriteItemMoveListener favoriteItemMoveListener,
                                    BounceViewListener bounceViewListener) {
        this.mFavoriteContactsList = new ArrayList<>(favoriteContactsList);
        mFavoriteItemMoveListener = favoriteItemMoveListener;
        mBounceViewListener = bounceViewListener;
        mDragFromPosition =  DRAG_INVALID_POSITION;
        mDragToPosition = DRAG_INVALID_POSITION;
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                FavoriteItemMoveCallBack.class.getSimpleName());
    }

    /**
     * @breif This is an overridden method to get movement flags when it is long pressed.
     * @param recyclerView : The RecyclerView which is controlled by the ItemTouchHelper.
     * @param viewHolder : Current view holder position where user is clicked.
     * @return int : return drag flags.
     */
    @Override
    public int getMovementFlags(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_GET_MOVEMENT_FLAGS_ENTRY);
        TraceLog.entryLog();
        int movementFlag;
        int currentPosition = viewHolder.getAdapterPosition();
        int viewtype = viewHolder.getItemViewType();
        if (mFavoriteContactsList == null
                || mFavoriteContactsList.isEmpty()
                || mFavoriteContactsList.size() == PhoneHmiConstants.FAVORITE_LIST_COUNT_ONE
                || isViewHolderNotInFavouriteList(currentPosition)
                || viewtype != ContactsList.CONTACT_TYPE_FAVOURITES) {
            movementFlag = makeMovementFlags(mNotDraggableFlag, mNotDraggableFlag);
        } else {
            int dragFlags = ItemTouchHelper.UP | ItemTouchHelper.DOWN;
            movementFlag = makeMovementFlags(dragFlags, mNotDraggableFlag);
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isMovePossible " + movementFlag);
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_GET_MOVEMENT_FLAG_MOVEMENT_FLAG,
                movementFlag, "isMovePossible " + movementFlag);
        TraceLog.exitLog();
        return movementFlag;
    }

    /**
     * @breif Method used to return flag whether view is draggable on long press.
     * @return boolean : flag to return if possible or not.
     */
    @Override
    public boolean isLongPressDragEnabled() {
        super.isLongPressDragEnabled();
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_IS_LONG_PRESS_DRAG_ENABLED_ENTRY);
        TraceLog.entryLog();
        TraceLog.exitLog();
        return true;
    }

    /**
     * @breif This is an overridden method when drop event take place and clear the view.
     * @param recyclerView The RecyclerView which is controlled by the ItemTouchHelper.
     * @param viewHolder : view holder which the user is dragged.
     */
    @Override
    public void clearView(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
        super.clearView(recyclerView, viewHolder);
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_CLEAR_VIEW_ENTRY);
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        if (viewHolder instanceof ContactListAdapter.ContactListViewHolder) {
            ContactListAdapter.ContactListViewHolder contactListViewHolder =
                    (ContactListAdapter.ContactListViewHolder) viewHolder;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Dragging from " + mDragFromPosition
                    + " To " + mDragToPosition);
            mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_CLEAR_VIEW_DRAG_POSITION,
                    new Integer[]{mDragFromPosition, mDragToPosition},
                    "Dragging from " + mDragFromPosition + " To " + mDragToPosition);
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
     * @return boolean : if move possible or not.
     */
    @Override
    public boolean onMove(RecyclerView recyclerView,
                          RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
        boolean isPossible;
        TraceLog.entryLog();
        int previousPosition = viewHolder.getAdapterPosition();
        int targetPosition = target.getAdapterPosition();
        if (mDragFromPosition == DRAG_INVALID_POSITION) {
            mDragFromPosition = previousPosition;
            mFavoriteContactData = mFavoriteContactsList.get(mDragFromPosition
                    - PhoneHmiConstants.DEFAULT_INDEX_TWO);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Dragging started at "
                    + mDragFromPosition);
            mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_ON_MOVE_DRAG_FROM_POSITION,
                    mDragFromPosition, "Dragging started at " + mDragFromPosition);
        }
        if (targetPosition == PhoneHmiConstants.DEFAULT_DEVICE_INDEX
                || targetPosition == PhoneHmiConstants.DEFAULT_INDEX_ONE
                || targetPosition > mFavoriteContactsList.size() + ContactsList
                .CONTACT_TYPE_FAVOURITES) {
            isPossible = false;
        } else {
            mDragToPosition = targetPosition;
            isPossible = true;
            if (mFavoriteItemMoveListener != null) {
                mFavoriteItemMoveListener.onViewHolderMoved(previousPosition, targetPosition);
            }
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
     * @param actionState : action state of the current view holder which is being dragged by the user.
     */
    @Override
    public void onSelectedChanged(RecyclerView.ViewHolder viewHolder, int actionState) {
        super.onSelectedChanged(viewHolder, actionState);
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_ON_SELECTED_CHANGED_ENTRY);
        TraceLog.entryLog();
        if (actionState != ItemTouchHelper.ACTION_STATE_IDLE) {
            if (viewHolder instanceof ContactListAdapter.ContactListViewHolder) {
                ContactListAdapter.ContactListViewHolder contactListViewHolder =
                        (ContactListAdapter.ContactListViewHolder) viewHolder;
                if (mFavoriteItemMoveListener != null) {
                    mFavoriteItemMoveListener.onViewHolderSelected(contactListViewHolder);
                }
            }
        }
        mBounceViewListener.onRecyclerSelectedChanged(viewHolder, actionState);
        TraceLog.exitLog();
    }

    /**
     * @breif This is an overridden method called when selecting drop target for the dragged View
     * @param recyclerView : The RecyclerView which is controlled by the ItemTouchHelper.
     * @param current : The ViewHolder which is being dragged by the user.
     * @param target : The ViewHolder over which the currently active item is being dragged.
     * @return boolean : can drop possible or not.
     */
    @Override
    public boolean canDropOver(RecyclerView recyclerView,
                               RecyclerView.ViewHolder current, RecyclerView.ViewHolder target) {
        super.canDropOver(recyclerView, current, target);
        TraceLog.entryLog();
        boolean isPossible;
        int targetPosition = target.getAdapterPosition();
        if (targetPosition == PhoneHmiConstants.DEFAULT_INDEX_ZERO
                || targetPosition == ContactsList.CONTACT_TYPE_FAVOURITES
                || targetPosition > mFavoriteContactsList.size() + ContactsList.CONTACT_TYPE_FAVOURITES) {
            isPossible = false;
        } else {
            isPossible = true;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isDropPossible " + isPossible);
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_CAN_DROP_OVER_IS_DROP_POSSIBLE,
                isPossible, "isDropPossible " + isPossible);
        TraceLog.exitLog();
        return isPossible;
    }

    /**
     * @breif This is an overridden method  called when swipe happens.
     * @param viewHolder : view holder in the recycler view.
     * @param direction : direction in which swipe take place.
     */
    @Override
    public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
        //DoNothing.
    }

    /**
     * @breif Method to know whether view holder  is in favourite list region or not
     * @param currentPosition : position of view holder in the recycler view.
     * @return boolean : flag to return if possible or not.
     */
    private boolean isViewHolderNotInFavouriteList(int currentPosition) {
        TraceLog.entryLog();
        boolean isNotInList;
        if (currentPosition == PhoneHmiConstants.DEFAULT_INDEX_ZERO
                || currentPosition == ContactsList.CONTACT_TYPE_FAVOURITES
                || currentPosition > mFavoriteContactsList.size()
                + ContactsList.CONTACT_TYPE_FAVOURITES) {
            isNotInList = true;
        } else {
            isNotInList = false;
        }
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "isFavourite" + !isNotInList);
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_IS_VIEW_HOLDER_NOT_IN_FAVOURITE_LIST_IS_FAVOURITE,
                isNotInList, "isFavourite " + isNotInList);
        TraceLog.exitLog();
        return isNotInList;
    }

    /**
     * @breif Method to set favorite list when favourite list changes in Db.
     * @param favoriteContactsList : contact's favorite list.
     */
    public void setFavoriteContactsList(List<FavoriteContactData> favoriteContactsList) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.FAVOURITE_ITEM_MOVE_CALL_BACK_SET_FAVOURITE_CONTACTS_LIST_ENTRY);
        if (favoriteContactsList != null) {
            mFavoriteContactsList.clear();
            mFavoriteContactsList.addAll(favoriteContactsList);
        }
        TraceLog.exitLog();
    }
}

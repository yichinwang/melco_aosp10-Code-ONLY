/**
 * @brief This file contains implementation of BounceEffect class
 * @file BounceEffect.java
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Jinu J
 */

package com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll;

import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.INDEX_ZERO;
import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.LENGTH_ZERO;
import static com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants.TAG;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;

import android.util.Log;
import android.util.Property;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.widget.AbsListView;
import android.widget.ScrollView;

import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class contains implementation of for BounceEffect class
 */
class BounceEffect implements View.OnTouchListener, ViewPager.OnPageChangeListener,
        BounceViewListener {

    /**
     * Variable to store the constant value for over scroll forward ratio.
     */
    private static final float TOUCH_DRAG_FORWARD_RATIO = 3F;

    /**
     * Variable to store the constant value for over scroll backward ratio.
     */
    private static final float TOUCH_DRAG_BACK_RATIO = 1F;

    /**
     * Constant Variable for bounce back event ratio.
     */
    private static final float BOUNCE_BACK_FACTOR = -2F;

    /**
     * Constant value for bounce back animation duration.
     */
    private static final int MAX_BOUNCE_DURATION = 800;

    /**
     * Conant value for bounce back minimum duration.
     */
    private static final int MIN_BOUNCE_DURATION = 200;

    /**
     * Variable for active scroll state and its values.
     */
    private IViewStates mActiveState;

    /**
     * Variable for inactive state and it's values no touch event is intercepted.
     */
    private IViewStates mInactiveState;

    /**
     * Variable to scroll down animation and it's state information.
     */
    private IViewStates mViewOverScrollingState;

    /**
     * Variable for bounce back animation and it's state.
     */
    private IViewStates mBounceState;

    /**
     * Acceleration for the bounce back.
     */
    private float mAcceleration;

    /**
     * Scroll orientation of the view.
     */
    private final int mOrientation;

    /**
     * Variable to store initial values before view state change.
     */
    private OverScrollStartValues mViewInitialValues = new OverScrollStartValues();

    /**
     * Variable to store viewpager position and page information.
     */
    private ViewPagerDataModel mViewPagerDataModel = new ViewPagerDataModel();

    /**
     * View attached for the bounce event.
     */
    private final View mRootView;

    /**
     * Variable to store recycler view touch helper is in effect or not.
     */
    private boolean mIsRecyclerTouchEnabled = false;

    /**
     * @brief : Constructor for the bounce effect.
     * @param orientation : current orientation for the view.
     * @param bounceView : view to apply bounce effect.
     * @param enableTouchListener : enable touch event listener.
     */
    BounceEffect(int orientation, View bounceView, boolean enableTouchListener) {
        if (bounceView == null) {
            throw new IllegalArgumentException("View for adding bounce effect is null");
        }
        mOrientation = orientation;
        mRootView = bounceView;
        mInactiveState = new InactiveState();
        mViewOverScrollingState = new ViewOverScrollingState();
        mBounceState = new BounceBackState();
        mActiveState = mInactiveState;
        //View pager we have to use page change listener.
        if (getRootView() instanceof ViewPager) {
            ((ViewPager) getRootView()).addOnPageChangeListener(this);
        }
        addTouchListener(enableTouchListener);
    }

    /**
     * @brief Method called when a touch event is dispatched to a view.
     * @param view : view of the touch event.
     * @param motionEvent : touch event associated with the view.
     * @return boolean : True if the listener has consumed the event, false otherwise.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        return onTouchView(view, motionEvent);
    }

    /**
     * @brief Method called when a touch event is dispatched to a view.
     * @param view : view of the touch event.
     * @param motionEvent : touch event associated with the view.
     * @return boolean : True if the listener has consumed the event, false otherwise.
     */
    @Override
    public boolean onTouchView(View view, MotionEvent motionEvent) {
        boolean isTouchDispatched = false;
        if (view != null && motionEvent != null) {
            if (view == getRootView()) {
                boolean isDragging = false;
                if (getRootView() instanceof FastScrollRecyclerView) {
                    isDragging = ((FastScrollRecyclerView) getRootView()).isDragging();
                }
                if (!isDragging) {
                    int action = motionEvent.getAction();
                    if (action == MotionEvent.ACTION_MOVE) {
                        isTouchDispatched = mActiveState.isUsedMoveEvent(motionEvent);
                    } else if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_UP) {
                        isTouchDispatched = mActiveState.isUsedCancelEvent(motionEvent);
                    } else {
                        TraceLog.log(Log.ERROR, TAG, "InValid Action");
                    }
                }
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "View or motion event is null");
        }
        return isTouchDispatched;
    }

    /**
     * @brief Called when the ViewHolder swiped or dragged by the ItemTouchHelper is changed.
     * @param viewHolder  : The new ViewHolder that is being swiped or dragged.
     * @param actionState : RecyclerView Item touch listener action state.
     */
    @Override
    public void onRecyclerSelectedChanged(RecyclerView.ViewHolder viewHolder, int actionState) {
        mIsRecyclerTouchEnabled = actionState != ItemTouchHelper.ACTION_STATE_IDLE;
    }

    /**
     * @brief Method will be invoked when the current page is scrolled.
     * @param position : current position of the view pager.
     * @param positionOffset : current position offset of the view pager(0,1).
     * @param positionOffsetPixels : pixel change.
     */
    @Override
    public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
        mViewPagerDataModel.setLastPosition(position);
        mViewPagerDataModel.setLastScrollChange(positionOffset);
    }

    /**
     * @brief  Method will be invoked when the current page is selected.
     * @param position : Position index of the new selected page.
     */
    @Override
    public void onPageSelected(int position) {
        TraceLog.log(TAG, "position = [" + position + "]");
    }

    /**
     * @brief Method Called when the scroll state changes.
     * @param state : The new scroll state.
     */
    @Override
    public void onPageScrollStateChanged(int state) {
        TraceLog.log(TAG, "state = [" + state + "]");
    }

    /**
     * @brief Method to check the if view is at the start before staring over scroll animation.
     * @return boolean : true if view is at start else false.
     */
    boolean isViewStart() {
        boolean isViewStart = false;
        if (getRootView() instanceof RecyclerView) {
            RecyclerView recyclerView = (RecyclerView) getRootView();
            if (getOrientation() == Orientation.HORIZONTAL) {
                isViewStart = !mIsRecyclerTouchEnabled && !recyclerView.canScrollHorizontally(-1);
            } else {
                TraceLog.log(Log.ERROR, TAG, "InValid RecyclerView Orientation");
            }
        } else if (getRootView() instanceof ViewPager) {
            isViewStart = mViewPagerDataModel.getLastPosition() == INDEX_ZERO
                    && mViewPagerDataModel.getLastScrollChange() == 0F;
        } else if (getRootView() instanceof AbsListView) {
            AbsListView listView = (AbsListView) getRootView();
            isViewStart = listView.getChildCount() > INDEX_ZERO && !isListScrollUpEnabled();
        } else if (getRootView() instanceof ScrollView) {
            isViewStart = !getRootView().canScrollVertically(-1);
        } else {
            TraceLog.log(Log.ERROR, TAG, "UnSupported Instance");
        }
        return isViewStart;
    }

    /**
     * @brief Method to check the if view is at the end before staring over scroll animation.
     * @return boolean : true if view is at start else false.
     */
    boolean isViewEnd() {
        boolean isViewEnd = false;
        if (getRootView() instanceof RecyclerView) {
            RecyclerView recyclerView = (RecyclerView) getRootView();
            if (getOrientation() == Orientation.HORIZONTAL) {
                isViewEnd = !mIsRecyclerTouchEnabled && !recyclerView.canScrollHorizontally(1);
            } else {
                isViewEnd = !mIsRecyclerTouchEnabled && !recyclerView.canScrollVertically(1);
            }
        } else if (getRootView() instanceof ViewPager) {
            PagerAdapter adapter = ((ViewPager) getRootView()).getAdapter();
            if (adapter != null) {
                isViewEnd = mViewPagerDataModel.getLastPosition() == adapter.getCount() - 1
                        && mViewPagerDataModel.getLastScrollChange() == 0F;
            }
        } else if (getRootView() instanceof AbsListView) {
            isViewEnd = ((AbsListView) getRootView()).getChildCount() > INDEX_ZERO && !isListScrollDownEnabled();
        } else if (getRootView() instanceof ScrollView) {
            isViewEnd = !getRootView().canScrollVertically(1);
        } else {
            TraceLog.log(Log.INFO, CommonControlConstants.TAG,
                    "rootview is not a required instance");
        }
        return isViewEnd;
    }

    /**
     * @brief  : Method Adds touch event listener for the view.
     * @param enableTouchListener : enables touch event listener.
     */
    private void addTouchListener(boolean enableTouchListener) {
        if (enableTouchListener) {
            getRootView().setOnTouchListener(this);
        }
        getRootView().setOverScrollMode(View.OVER_SCROLL_NEVER);
    }

    /**
     * @brief Method to check the current orientation.
     * @return integer : current orientation for the view.
     */
    private int getOrientation() {
        return mOrientation;
    }

    /**
     * @brief Method to get current View.
     * @return View : view attached for the event.
     */
    private View getRootView() {
        return mRootView;
    }

    /**
     * @brief Method to check list over scroll up is in effect.
     * @return true if the over scroll  up event is in effect.
     */
    private boolean isListScrollUpEnabled() {
        AbsListView listView = (AbsListView) getRootView();
        final int childTop = listView.getChildAt(INDEX_ZERO).getTop();
        final int firstVisiblePosition = listView.getFirstVisiblePosition();
        return firstVisiblePosition > INDEX_ZERO || childTop < listView.getListPaddingTop();
    }

    /**
     * @brief Method to check list over scroll down is in effect.
     * @return true if the over scroll down is in effect.
     */
    private boolean isListScrollDownEnabled() {
        AbsListView listView = (AbsListView) getRootView();
        int childCount = listView.getChildCount();
        int count = listView.getCount();
        int firstVisiblePosition = listView.getFirstVisiblePosition();
        int listPosition = firstVisiblePosition + childCount;
        int listBottom = listView.getChildAt(childCount - 1).getBottom();
        return listPosition < count || listBottom > listView.getHeight() - listView.getListPaddingBottom();
    }

    /**
     * @brief Method to translate the view for over scroll effect.
     * @param change : over scroll change to the view.
     */
    void translate(float change) {
        if (getOrientation() == Orientation.VERTICAL) {
            getRootView().setTranslationY(change);
        } else {
            getRootView().setTranslationX(change);
        }
    }

    /**
     * @brief Method to translate the view for over scroll effect.
     * @param change : over scroll change to the view.
     * @param motionEvent : motion event for the view.
     */
    void translateEvent(float change, MotionEvent motionEvent) {
        if (getOrientation() == Orientation.VERTICAL) {
            getRootView().setTranslationY(change);
            motionEvent.offsetLocation(change - motionEvent.getY(0), 0F);
        } else {
            getRootView().setTranslationX(change);
            motionEvent.offsetLocation(change - motionEvent.getX(0), 0F);
        }
    }

    /**
     * @brief Method to change view scroll event state.
     * @param state : changes view state to a new one.
     */
    private void changeViewState(IViewStates state) {
        IViewStates oldState = mActiveState;
        mActiveState = state;
        mActiveState.startTransition(oldState);
    }

    /**
     * @brief interface to store orientation information.
     */
    @interface Orientation {
        int VERTICAL = 1;
        int HORIZONTAL = 2;
    }

    /**
     * @brief Class for view animation states.
     */
    interface IViewStates {

        /**
         * @brief Method to handle move action event.
         * @param motionEvent : motion event from the touch event.
         * @return boolean true if handled by state else false.
         */
        boolean isUsedMoveEvent(MotionEvent motionEvent);

        /**
         * @brief Method to handle cancel or up action event.
         * @param motionEvent : motion event from the touch event.
         * @return boolean true if handled by state else false.
         */
        boolean isUsedCancelEvent(MotionEvent motionEvent);

        /**
         * @brief Method to change view transition values.
         * @param fromViewState : transition values.
         */
        void startTransition(IViewStates fromViewState);
    }

    /**
     * @brief Model class to store viewpager model.
     */
    class ViewPagerDataModel {

        /**
         * Variable for last page position.
         */
        private int mLastPosition;

        /**
         * Variable to store last scroll change in pixel.
         */
        private float mLastScrollChange;

        /**
         * @brief Method to get last page position.
         * @return integer : last page position.
         */
        int getLastPosition() {
            return mLastPosition;
        }

        /**
         * @brief Method to get last scroll change in pixel..
         * @return integer : last scroll in pixel.
         */
        float getLastScrollChange() {
            return mLastScrollChange;
        }

        /**
         * @brief Method to set last page position.
         * @param lastPosition : last page position.
         */
        void setLastPosition(int lastPosition) {
            mLastPosition = lastPosition;
        }

        /**
         * @brief Method to set last scroll change in pixel.
         * @param lastScrollChange : last scroll change in pixel..
         */
        void setLastScrollChange(float lastScrollChange) {
            mLastScrollChange = lastScrollChange;
        }
    }

    /**
     * @brief class to store gesture information.
     */
    class GestureModel {

        /**
         * Variable to store absolute change
         */
        private float mAbsChange;

        /**
         * Variable to store delta change.
         */
        private float mDeltaChange;

        /**
         * Variable to check direction.
         */
        private boolean mDirection;

        /**
         * @brief Method to get absolute change.
         * @return absolute change.
         */
        float getAbsChange() {
            return mAbsChange;
        }

        /**
         * @brief Method to get delta change.
         * @return delta change.
         */
        float getDeltaChange() {
            return mDeltaChange;
        }

        /**
         * @brief Method to get direction value.
         * @return direction value.
         */
        boolean isDirection() {
            return mDirection;
        }

        /**
          @brief Method to set absolute change.
         * @param absChange : absolute change.
         */
        void setAbsChange(float absChange) {
            mAbsChange = absChange;
        }

        /**
          @brief Method to get delta change.
         * @param deltaChange : delta change.
         */
        void setDeltaChange(float deltaChange) {
            mDeltaChange = deltaChange;
        }

        /**
          @brief Method to set direction value.
         * @param direction : direction value.
         */
        void setDirection(boolean direction) {
            mDirection = direction;
        }

        /**
         * @brief Method to check gesture can be initialized.
         * @param bounceView : root view.
         * @param motionEvent : motion event.
         * @return true if gesture is initialized.
         */
        boolean isGestureInitialized(View bounceView, MotionEvent motionEvent) {
            boolean isGestureInitialized = true;
            if (motionEvent.getHistorySize() != LENGTH_ZERO) {
                float changeInHeight = motionEvent.getY(INDEX_ZERO)
                        - motionEvent.getHistoricalY(INDEX_ZERO, INDEX_ZERO);
                float changeInWidth = motionEvent.getX(INDEX_ZERO)
                        - motionEvent.getHistoricalX(INDEX_ZERO, INDEX_ZERO);
                if (getOrientation() == Orientation.HORIZONTAL) {
                    if (Math.abs(changeInWidth) >= Math.abs(changeInHeight)) {
                        setAbsChange(getRootView().getTranslationX());
                        setDeltaChange(changeInWidth);
                        setDirection(mDeltaChange > LENGTH_ZERO);
                    } else {
                        isGestureInitialized = false;
                    }
                } else {
                    if (Math.abs(changeInWidth) <= Math.abs(changeInHeight)) {
                        setAbsChange(bounceView.getTranslationY());
                        setDeltaChange(changeInHeight);
                        setDirection(mDeltaChange > LENGTH_ZERO);
                    } else {
                        isGestureInitialized = false;
                    }
                }
            } else {
                isGestureInitialized = false;
            }
            return isGestureInitialized;
        }
    }

    /**
     * @brief Class to store last over scroll values.
     */
    class OverScrollStartValues {

        /**
         * Variable to store direction id.
         */
        private int mDirectionId;

        /**
         * Variable to store absolute change in pixel.
         */
        private float mAbsChange;

        /**
         * Variable to check direction.
         */
        private boolean mDirection;

        /**
         * @brief Method to get direction id.
         * @return direction id.
         */
        int getDirectionId() {
            return mDirectionId;
        }

        /**
          @brief Method to set direction id.
         * @param directionId : direction id.
         */
        void setDirectionId(int directionId) {
            mDirectionId = directionId;
        }

        /**
         * @brief Method to get absolute change in pixel.
         * @return change in pixel.
         */
        float getAbsChange() {
            return mAbsChange;
        }

        /**
         * @brief Method to get absolute change in pixel.
         * @param absChange : change in pixel.
         */
        void setAbsChange(float absChange) {
            mAbsChange = absChange;
        }

        /**
         * @brief Method to get direction value.
         */
        boolean isDirection() {
            return mDirection;
        }

        /**
         * @brief Method to set direction value.
         * @param direction : direction value.
         */
        void setDirection(boolean direction) {
            mDirection = direction;
        }
    }

    /**
     * @brief model class to store animation property.
     */
    class AnimationModel {

        /**
         * Translation Animation property.
         */
        private Property<View, Float> mVerticesProperty;

        /**
         * Variable to store absolute change in pixel.
         */
        private float mAbsChange;

        /**
         * Variable to store max change in pixel.
         */
        private float mMaxChange;

        /**
         * @brief constructor for init model values.
         */
        AnimationModel() {
            if (getOrientation() == Orientation.VERTICAL) {
                mVerticesProperty = View.TRANSLATION_Y;
            } else {
                mVerticesProperty = View.TRANSLATION_X;
            }
        }

        /**
         * @brief Method to extract the width and height.
         * @param view : view to extract width and height.
         */
        void extractWidthAndHeight(View view) {
            if (view != null) {
                if (getOrientation() == Orientation.VERTICAL) {
                    mAbsChange = view.getTranslationY();
                    mMaxChange = view.getHeight();
                } else {
                    mAbsChange = view.getTranslationX();
                    mMaxChange = view.getWidth();
                }
            } else {
                TraceLog.log(Log.ERROR, TAG, "view for extracting width and height is null");
            }
        }
    }

    /**
     * @brief Class to store view inactive state information of the view.
     */
    class InactiveState implements IViewStates {

        /**
         * Variable to store gesture model.
         */
        final GestureModel mGestureModel;

        /**
         * @brief Constructor for InactiveState.
         */
        InactiveState() {
            mGestureModel = new GestureModel();
        }

        /**
         * @brief Method to handle move action event.
         * @param motionEvent : motion event from the touch event.
         * @return boolean true if handled by state else false.
         */
        @Override
        public boolean isUsedMoveEvent(MotionEvent motionEvent) {
            boolean moveEventHandled = false;
            final View view = getRootView();
            if (mGestureModel.isGestureInitialized(view, motionEvent)
                    && ((isViewStart() && mGestureModel.mDirection)
                    || (isViewEnd() && !mGestureModel.mDirection))) {

                mViewInitialValues.setDirectionId(motionEvent.getPointerId(INDEX_ZERO));
                mViewInitialValues.setAbsChange(mGestureModel.getAbsChange());
                mViewInitialValues.setDirection(mGestureModel.isDirection());

                changeViewState(mViewOverScrollingState);
                moveEventHandled = mViewOverScrollingState.isUsedMoveEvent(motionEvent);
            }
            return moveEventHandled;
        }

        /**
         * @brief Method to handle cancel or up action event.
         * @param motionEvent : motion event from the touch event.
         * @return boolean true if handled by state else false.
         */
        @Override
        public boolean isUsedCancelEvent(MotionEvent motionEvent) {
            return false;
        }

        /**
         * @brief Method to change view transition values.
         * @param fromViewState : transition values.
         */
        @Override
        public void startTransition(IViewStates fromViewState) {
            TraceLog.log(TAG, "fromViewState = [" + fromViewState + "]");
        }
    }

    /**
     * @brief Class to use over scroll  animation on drag down.
     */
    class ViewOverScrollingState implements IViewStates {

        /**
         * Variable to store gesture model.
         */
        final GestureModel mGestureModel;

        /**
         * @brief Constructor for ViewOverScrollingState.
         */
        ViewOverScrollingState() {
            mGestureModel = new GestureModel();
        }

        /**
         * @brief Method to handle move action event.
         * @param motionEvent : motion event from the touch event.
         * @return boolean true if handled by state else false.
         */
        @Override
        public boolean isUsedMoveEvent(MotionEvent motionEvent) {
            boolean isHandledMoveEvent = false;
            if (mViewInitialValues.getDirectionId() != motionEvent.getPointerId(INDEX_ZERO)) {
                changeViewState(mBounceState);
                isHandledMoveEvent = true;
            }
            if (!isHandledMoveEvent) {
                if (!mGestureModel.isGestureInitialized(getRootView(), motionEvent)) {
                    isHandledMoveEvent = true;
                }
                if (!isHandledMoveEvent) {
                    float deltaChange = mGestureModel.getDeltaChange() / (mGestureModel.isDirection()
                            == mViewInitialValues.isDirection() ? TOUCH_DRAG_FORWARD_RATIO : TOUCH_DRAG_BACK_RATIO);
                    float newChange = mGestureModel.getAbsChange() + deltaChange;

                    isHandledMoveEvent = isHandledViewTranslateEvent(motionEvent, newChange);
                    if (!isHandledMoveEvent) {
                        interceptTouchAndTranslate(motionEvent, deltaChange, newChange);
                    }
                }
            }
            return isHandledMoveEvent;
        }

        /**
         * @brief Method to intercept touch event for parent.
         * @param motionEvent : motion vent associated with view.
         * @param deltaChange : delta change pixel.
         * @param newChange : new change pixel.
         */
        private void interceptTouchAndTranslate(MotionEvent motionEvent, float deltaChange, float newChange) {
            if (getRootView().getParent() != null) {
                getRootView().getParent().requestDisallowInterceptTouchEvent(true);
            } else {
                TraceLog.log(Log.ERROR, TAG, "parent layout for the bounce effect view is null");
            }
            long changeInTime = INDEX_ZERO;
            if (motionEvent.getHistorySize() > LENGTH_ZERO) {
                changeInTime = motionEvent.getEventTime() - motionEvent.getHistoricalEventTime(INDEX_ZERO);
            }
            if (changeInTime > INDEX_ZERO) {
                mAcceleration = deltaChange / changeInTime;
            }
            translate(newChange);
        }

        /**
         * @brief Method to handle view translate event.
         * @param motionEvent : motion event associated with view.
         * @param newChange : new change in pixel.
         * @return true if view is intercepted.
         */
        private boolean isHandledViewTranslateEvent(MotionEvent motionEvent, float newChange) {
            boolean isHandledMoveEvent = false;
            if ((mViewInitialValues.isDirection() && !mGestureModel.mDirection
                    && (newChange <= mViewInitialValues.getAbsChange()))
                    || (!mViewInitialValues.isDirection() && mGestureModel.mDirection
                    && (newChange >= mViewInitialValues.getAbsChange()))) {
                translateEvent(mViewInitialValues.getAbsChange(), motionEvent);

                changeViewState(mInactiveState);
                isHandledMoveEvent = true;
            }
            return isHandledMoveEvent;
        }

        /**
         * @brief Method to handle cancel or up action event.
         * @param motionEvent : motion event from the touch event.
         * @return boolean true if handled by state else false.
         */
        @Override
        public boolean isUsedCancelEvent(MotionEvent motionEvent) {
            changeViewState(mBounceState);
            return false;
        }

        /**
         * @brief Method to change view transition values.
         * @param fromViewState : transition values.
         */
        @Override
        public void startTransition(IViewStates fromViewState) {
            TraceLog.log(TAG, "fromViewState = [" + fromViewState + "]");
        }
    }

    /**
     * @brief Class to show bounce back animation state information.
     */
    class BounceBackState implements IViewStates {

        /**
         * Variable to store bounce interpolator.
         */
        final Interpolator mDecelerateInterpolator = new DecelerateInterpolator();

        /**
         * Variable to store animation model.
         */
        private AnimationModel mAnimationModel;

        /**
         * @brief Constructor for BounceBackState.
         */
        BounceBackState() {
            mAnimationModel = new AnimationModel();
        }

        /**
         * @brief Method to handle move action event.
         * @param motionEvent : motion event from the touch event.
         * @return boolean true if handled by state else false.
         */
        @Override
        public boolean isUsedMoveEvent(MotionEvent motionEvent) {
            return true;
        }

        /**
         * @brief Method to handle cancel or up action event.
         * @param motionEvent : motion event from the touch event.
         * @return boolean true if handled by state else false.
         */
        @Override
        public boolean isUsedCancelEvent(MotionEvent motionEvent) {
            return true;
        }

        /**
         * @brief Method to change view transition values.
         * @param fromViewState : transition values.
         */
        @Override
        public void startTransition(IViewStates fromViewState) {
            Animator bounceBackAnim = generateBounceAnimation();
            bounceBackAnim.addListener(new AnimatorListenerAdapter() {

                /**
                 * @brief Notifies the end of the animation.
                 * @param animation The animation which reached its end.
                 */
                @Override
                public void onAnimationEnd(Animator animation) {
                    changeViewState(mInactiveState);
                }
            });
            bounceBackAnim.start();
        }

        /**
         * @brief Method to set generate bounce animation.
         * @return Animation object for new animation.
         */
        private Animator generateBounceAnimation() {
            final View view = getRootView();
            mAnimationModel.extractWidthAndHeight(view);
            Animator animator = null;
            if (mAcceleration == 0F || (mAcceleration < 0
                    && mViewInitialValues.isDirection())
                    || (mAcceleration > 0 && !mViewInitialValues.isDirection())) {
                animator = generateBounceReverseAnimation(mAnimationModel.mAbsChange);
            }
            AnimatorSet animatorSet;
            if (animator == null) {
                float duration = -mAcceleration / 2F * BOUNCE_BACK_FACTOR;
                duration = (duration < 0 ? 0 : duration);
                float distance = -mAcceleration * mAcceleration / BOUNCE_BACK_FACTOR;
                float absChange = mAnimationModel.mAbsChange + distance;

                ObjectAnimator slowAnimation = generateSlowAnimator(view, (int) duration, absChange);
                ObjectAnimator bounceAnimation = generateBounceReverseAnimation(absChange);
                animatorSet = new AnimatorSet();
                animatorSet.playSequentially(slowAnimation, bounceAnimation);
                animator = animatorSet;
            }
            return animator;
        }

        /**
         * @brief Method to generate reverse bounce animation.
         * @param absChange : change in pixels.
         * @return Animation object for the the bounce effect.
         */
        ObjectAnimator generateBounceReverseAnimation(float absChange) {
            final View view = getRootView();

            float duration = (Math.abs(absChange) / mAnimationModel.mMaxChange)
                    * MAX_BOUNCE_DURATION;
            ObjectAnimator bounceAnimation = ObjectAnimator.ofFloat(view,
                    mAnimationModel.mVerticesProperty, mViewInitialValues.getAbsChange());
            bounceAnimation.setDuration(Math.max((int) duration, MIN_BOUNCE_DURATION));
            bounceAnimation.setInterpolator(mDecelerateInterpolator);
            return bounceAnimation;
        }

        /**
         * @brief Method to generate slow don animation with distance.
         * @param view : view.
         * @param duration : duration.
         * @param slowdownEndChange : change in pixel for slow down.
         * @return Animation object for the bounce effect.
         */
        ObjectAnimator generateSlowAnimator(View view, int duration, float slowdownEndChange) {
            ObjectAnimator slowAnimation = ObjectAnimator.ofFloat(view,
                    mAnimationModel.mVerticesProperty, slowdownEndChange);
            slowAnimation.setDuration(duration);
            slowAnimation.setInterpolator(mDecelerateInterpolator);
            return slowAnimation;
        }
    }
}

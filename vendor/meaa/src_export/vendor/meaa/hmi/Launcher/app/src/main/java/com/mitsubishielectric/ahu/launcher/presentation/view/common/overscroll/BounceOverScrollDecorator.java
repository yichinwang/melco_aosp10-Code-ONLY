/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.overscroll;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 22.05.20
 */
class BounceOverScrollDecorator implements View.OnTouchListener {

    private static final double DEFAULT_TOUCH_DRAG_MOVE_RATIO_FWD = 3;
    private static final double DEFAULT_TOUCH_DRAG_MOVE_RATIO_BCK = 1;
    private static final double DEFAULT_DECELERATE_FACTOR = -2;

    private static final int MAX_BOUNCE_BACK_DURATION_MS = 800;
    private static final int MIN_BOUNCE_BACK_DURATION_MS = 200;

    private final Attributes.OverScrollStartAttributes mStartAttr =
            new Attributes.OverScrollStartAttributes();
    private final BounceOverScrollDecoratorAdapter mViewAdapter;

    private DecoratorState mCurrentState;
    private final IdleState mIdleState;
    private final OverScrollingState mOverScrollingState;
    private final BounceBackState mBounceBackState;

    /**
     * When in over-scroll mode, keep track of dragging velocity to provide a smooth slow-down
     * for the bounce-back effect.
     */
    private double mVelocity;


    BounceOverScrollDecorator(BounceOverScrollDecoratorAdapter viewAdapter) {
        mViewAdapter = viewAdapter;

        mBounceBackState = new BounceBackState(DEFAULT_DECELERATE_FACTOR);
        mOverScrollingState = new OverScrollingState(DEFAULT_TOUCH_DRAG_MOVE_RATIO_FWD, DEFAULT_TOUCH_DRAG_MOVE_RATIO_BCK);
        mIdleState = new IdleState();

        mCurrentState = mIdleState;

        attach();
    }

    @Override
    public boolean onTouch(View v, MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_MOVE:
                return mCurrentState.handleMoveTouchEvent(event);
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_UP:
                return mCurrentState.handleUpOrCancelTouchEvent(event);
            default:
                break;
        }

        return false;
    }


    private View getView() {
        return mViewAdapter.getView();
    }

    private void issueStateTransition(DecoratorState state) {
        DecoratorState oldState = mCurrentState;
        mCurrentState = state;
        mCurrentState.handleEntryTransition(oldState);
    }

    private void attach() {
        getView().setOnTouchListener(this);
        getView().setOverScrollMode(View.OVER_SCROLL_NEVER);
    }


    /**
     * Idle state: monitors move events, trying to figure out whether over-scrolling should be
     * initiated
     * When such is the case, it hands over control to the over-scrolling state.
     */
    private class IdleState implements DecoratorState {

        final Attributes.MotionAttributes mMoveAttr;

        public IdleState() {
            mMoveAttr = new Attributes.MotionAttributes();
        }

        @Override
        public boolean handleMoveTouchEvent(MotionEvent event) {
            if (!mMoveAttr.init(getView(), event)) {
                return false;
            }

            // Has over-scrolling officially started?
            if ((mViewAdapter.isInAbsoluteStart() && mMoveAttr.mIsForwardDirection) ||
                    (mViewAdapter.isInAbsoluteEnd() && !mMoveAttr.mIsForwardDirection)) {

                // Save initial over-scroll attributes for future reference.
                mStartAttr.mPointerId = event.getPointerId(0);
                mStartAttr.mAbsOffset = mMoveAttr.mAbsOffset;
                mStartAttr.mIsForwardDirection = mMoveAttr.mIsForwardDirection;

                issueStateTransition(mOverScrollingState);
                return mOverScrollingState.handleMoveTouchEvent(event);
            }

            return false;
        }

        @Override
        public boolean handleUpOrCancelTouchEvent(MotionEvent event) {
            return false;
        }

        @Override
        public void handleEntryTransition(DecoratorState fromState) {
        }
    }

    /**
     * Handles the actual over-scrolling: thus translating the view according to configuration
     * and user interactions, dynamically.
     * <p>
     * The state is exited - thus completing over-scroll handling, in one of two cases:
     * When user lets go of the view, it transitions control to the bounce-back state.
     * When user moves the view back onto a potential 'under-scroll' state, it abruptly
     * transitions control to the idle-state, so as to return touch-events management to the
     * normal over-scroll-less environment (thus preventing under-scrolling and potentially regaining
     * regular scrolling).
     */
    private class OverScrollingState implements DecoratorState {

        private final double mTouchDragRatioFwd;
        private final double mTouchDragRatioBck;

        private final Attributes.MotionAttributes mMoveAttr;

        private OverScrollingState(double touchDragRatioFwd, double touchDragRatioBck) {
            mMoveAttr = new Attributes.MotionAttributes();
            mTouchDragRatioFwd = touchDragRatioFwd;
            mTouchDragRatioBck = touchDragRatioBck;
        }

        @Override
        public boolean handleMoveTouchEvent(MotionEvent event) {
            // Switching 'pointers' (e.g. fingers) on-the-fly isn't supported -- abort over-scroll
            // smoothly using the default bounce-back animation in this case.
            if (mStartAttr.mPointerId != event.getPointerId(0)) {
                issueStateTransition(mBounceBackState);
                return true;
            }

            final View view = getView();
            if (!mMoveAttr.init(view, event)) {
                // Keep intercepting the touch event as long as we're still over-scrolling...
                return true;
            }

            double dragRatio = mMoveAttr.mIsForwardDirection == mStartAttr.mIsForwardDirection ?
                    mTouchDragRatioFwd : mTouchDragRatioBck;
            double deltaOffset = mMoveAttr.mDeltaOffset / dragRatio;
            double newOffset = mMoveAttr.mAbsOffset + deltaOffset;

            // If moved in counter direction onto a potential under-scroll state -- don't. Instead,
            // abort over-scrolling abruptly, thus returning control to
            // which-ever touch handlers there are waiting (e.g. regular scroller handlers).
            if ((mStartAttr.mIsForwardDirection
                    && !mMoveAttr.mIsForwardDirection
                    && (newOffset <= mStartAttr.mAbsOffset))
                    ||
                    (!mStartAttr.mIsForwardDirection
                            && mMoveAttr.mIsForwardDirection
                            && (newOffset >= mStartAttr.mAbsOffset))) {
                view.setTranslationX(mStartAttr.mAbsOffset);
                event.offsetLocation(mStartAttr.mAbsOffset - event.getX(0), 0F);
                issueStateTransition(mIdleState);
                return true;
            }

            if (view.getParent() != null) {
                view.getParent().requestDisallowInterceptTouchEvent(true);
            }

            long dt = event.getEventTime() - event.getHistoricalEventTime(0);
            if (dt > 0) {
                // Sometimes (though rarely) dt==0 cause originally timing is in nanos,
                // but is presented in millis.
                mVelocity = (double) deltaOffset / (double) dt;
            }

            view.setTranslationX((float) newOffset);
            return true;
        }

        @Override
        public boolean handleUpOrCancelTouchEvent(MotionEvent event) {
            issueStateTransition(mBounceBackState);
            return false;
        }

        @Override
        public void handleEntryTransition(DecoratorState fromState) {
        }
    }

    /**
     * When entered, starts the bounce-back animation.
     * Upon animation completion, transitions control onto the idle state;
     * Does so by registering itself as an animation listener.
     * In the meantime, blocks (intercepts) all touch events.
     */
    private class BounceBackState implements DecoratorState, Animator.AnimatorListener, ValueAnimator.AnimatorUpdateListener {

        private final Interpolator mBounceBackInterpolator = new DecelerateInterpolator();
        private final double mDecelerateFactor;
        private final double mDoubleDecelerateFactor;

        private final Attributes.AnimationAttributes mAnimAttributes;

        private BounceBackState(double decelerateFactor) {
            mDecelerateFactor = decelerateFactor;
            mDoubleDecelerateFactor = 2 * decelerateFactor;
            mAnimAttributes = new Attributes.AnimationAttributes();
        }

        @Override
        public void handleEntryTransition(DecoratorState fromState) {
            Animator bounceBackAnim = createAnimator();
            bounceBackAnim.addListener(this);
            bounceBackAnim.start();
        }

        @Override
        public boolean handleMoveTouchEvent(MotionEvent event) {
            // Flush all touches down the drain till animation is over.
            return true;
        }

        @Override
        public boolean handleUpOrCancelTouchEvent(MotionEvent event) {
            // Flush all touches down the drain till animation is over.
            return true;
        }

        @Override
        public void onAnimationEnd(Animator animation) {
            issueStateTransition(mIdleState);
        }

        @Override
        public void onAnimationUpdate(ValueAnimator animation) {
        }

        @Override
        public void onAnimationStart(Animator animation) {
        }

        @Override
        public void onAnimationCancel(Animator animation) {
        }

        @Override
        public void onAnimationRepeat(Animator animation) {
        }

        private Animator createAnimator() {
            final View view = mViewAdapter.getView();
            mAnimAttributes.init(view);

            // Set up a low-duration slow-down animation IN the drag direction.
            // Exception: If wasn't dragging in 'forward' direction
            // (or velocity=0 -- i.e. not dragging at all),
            // skip slow-down anim directly to the bounce-back.
            if (mVelocity == 0F
                    || (mVelocity < 0 && mStartAttr.mIsForwardDirection)
                    || (mVelocity > 0 && !mStartAttr.mIsForwardDirection)) {
                return createBounceBackAnimator(mAnimAttributes.mAbsOffset);
            }

            // dt = (Vt - Vo) / a; Vt=0 ==> dt = -Vo / a
            double slowdownDuration = -mVelocity / mDecelerateFactor;
            // Happens in counter-direction dragging
            slowdownDuration = (slowdownDuration < 0 ? 0 : slowdownDuration);

            // dx = (Vt^2 - Vo^2) / 2a; Vt=0 ==> dx = -Vo^2 / 2a
            double slowdownDistance = -mVelocity * mVelocity / mDoubleDecelerateFactor;
            double slowdownEndOffset = mAnimAttributes.mAbsOffset + slowdownDistance;

            ObjectAnimator slowdownAnim = createSlowdownAnimator(
                    view,
                    (int) slowdownDuration,
                    slowdownEndOffset);

            // Set up the bounce back animation, bringing the view back into the original,
            // pre-overscroll position (translation=0).
            ObjectAnimator bounceBackAnim = createBounceBackAnimator(slowdownEndOffset);

            // Play the 2 animations as a sequence.
            AnimatorSet wholeAnim = new AnimatorSet();
            wholeAnim.playSequentially(slowdownAnim, bounceBackAnim);
            return wholeAnim;
        }

        private ObjectAnimator createSlowdownAnimator(View view, int slowdownDuration, double slowdownEndOffset) {
            ObjectAnimator slowdownAnim = ObjectAnimator.ofFloat(
                    view,
                    mAnimAttributes.mProperty,
                    (float)slowdownEndOffset);
            slowdownAnim.setDuration(slowdownDuration);
            slowdownAnim.setInterpolator(mBounceBackInterpolator);
            slowdownAnim.addUpdateListener(this);
            return slowdownAnim;
        }

        private ObjectAnimator createBounceBackAnimator(double startOffset) {
            final View view = mViewAdapter.getView();

            // Duration is proportional to the view's size.
            double bounceBackDuration = (Math.abs(startOffset) / mAnimAttributes.mMaxOffset) *
                    MAX_BOUNCE_BACK_DURATION_MS;
            ObjectAnimator bounceBackAnim = ObjectAnimator.ofFloat(
                    view,
                    mAnimAttributes.mProperty,
                    mStartAttr.mAbsOffset);
            bounceBackAnim.setDuration(Math.max((int) bounceBackDuration, MIN_BOUNCE_BACK_DURATION_MS));
            bounceBackAnim.setInterpolator(mBounceBackInterpolator);
            bounceBackAnim.addUpdateListener(this);
            return bounceBackAnim;
        }
    }
}
/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.navigationbar.draganddrop;

import android.content.ClipData;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.view.DragEvent;
import android.view.View;

import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 22.07.19.
 */
public final class DragDropController implements View.OnDragListener {

    private static final String TAG = DragDropController.class.getSimpleName();
    private static final int UNDEFINED = -1;

    private RecyclerView mRecyclerView;
    private NavBarItemShadowBuilder mDragShadow;
    private OnDragListener mOnDragListener;

    private int mOldPosition;
    private int mCurrentPosition;

    private boolean mDragged = false;

    public void startDrag(@NonNull RecyclerView recyclerView, @NonNull View view, int position) {
        GLog.d(TAG, "startDrag: " + this);
        if (mDragged) {
            GLog.d(TAG, "startDrag: stop previous and return");
            // need to stop previous one
            // 1. if just return it the previous drag cancel by view itself and callback will not call
            // and drag event will stack in drag start
            // 2. if just ignore create two drag item in same moment one is dragging and another no
            // so we just stop current drag, notify listener because it stack in invisible state and return
            stopDrag();
            if (mOnDragListener != null) {
                mOnDragListener.onDragFinish();
            }
            return;
        }
        mOldPosition = position;
        mCurrentPosition = position;
        mRecyclerView = recyclerView;
        mDragShadow = new NavBarItemShadowBuilder(view.findViewById(R.id.item_content));
        mRecyclerView.setOnDragListener(this);

        final ClipData appClipData = new ClipData("order", new String[]{""}, new ClipData.Item("item"));
        mDragged = mRecyclerView.startDragAndDrop(appClipData, mDragShadow, view, 0);
        if (!mDragged) {
            GLog.d(TAG, "Unable to start dragAndDrop");
        }
    }

    public void stopDrag() {
        GLog.d(TAG, "Stopping drag");
        mDragged = false;
        if (mRecyclerView != null) {
            mRecyclerView.cancelDragAndDrop();
        }
    }

    public boolean isDragged() {
        return mDragged;
    }

    @Override
    public boolean onDrag(View v, DragEvent event) {
        final float x = event.getX();
        final float y = event.getY();
        boolean consumed = true;
        final int action = event.getAction();
        View dragView = null;
        if (event.getLocalState() != null && event.getLocalState() instanceof View) {
            dragView = (View) event.getLocalState();
        }
        switch (action) {
            case DragEvent.ACTION_DRAG_STARTED:
                GLog.d(TAG, "onDrag: DragEvent.ACTION_DRAG_STARTED");
                if (mOnDragListener != null) {
                    mOnDragListener.onStartDragItem(mCurrentPosition);
                }
                break;
            case DragEvent.ACTION_DRAG_ENTERED:
                GLog.d(TAG, "onDrag: DragEvent.ACTION_DRAG_ENTERED");
                mDragShadow.updateShadowState(true);
                if (dragView != null) {
                    dragView.updateDragShadow(mDragShadow);
                }
                break;
            case DragEvent.ACTION_DRAG_EXITED:
                GLog.d(TAG, "onDrag: DragEvent.ACTION_DRAG_EXITED");
                mDragShadow.updateShadowState(false);
                if (dragView != null) {
                    dragView.updateDragShadow(mDragShadow);
                }
                mCurrentPosition = mOldPosition;
                if (mOnDragListener != null) {
                    mOnDragListener.onResetDragOrder();
                }
                break;
            case DragEvent.ACTION_DRAG_LOCATION:
                GLog.d(TAG, "onDrag: DragEvent.ACTION_DRAG_LOCATION");
            case DragEvent.ACTION_DROP:
                GLog.d(TAG, "onDrag: DragEvent.ACTION_DROP");
                View targetView = mRecyclerView.findChildViewUnder(x, y);

                int targetPosition = UNDEFINED;
                if (targetView != null) {
                    targetPosition = mRecyclerView.getChildLayoutPosition(targetView);
                }

                if (mOldPosition != UNDEFINED && targetPosition != UNDEFINED) {
                    GLog.d(TAG, "SWAP from mOldPosition = [" + mOldPosition +
                            "], to targetPosition = [" + targetPosition + "]");
                    mOnDragListener.onSwapItems(mOldPosition, targetPosition);
                }

                mCurrentPosition = targetPosition;

                break;
            case DragEvent.ACTION_DRAG_ENDED:
                GLog.d(TAG, "onDrag: DragEvent.ACTION_DRAG_ENDED");
                mDragged = false;
                if (mOnDragListener != null) {
                    mOnDragListener.onDragFinish();
                }
                clearViews();
                break;
            default:
                consumed = false;
                break;
        }
        return consumed;
    }

    private void clearViews() {
        mRecyclerView.setOnDragListener(null);
        mDragShadow = null;
        mRecyclerView = null;
    }

    public void setOnDragListener(OnDragListener onDragListener) {
        mOnDragListener = onDragListener;
    }

    private static class NavBarItemShadowBuilder extends View.DragShadowBuilder {
        static final int ACTIVE_ALPHA = 255;
        static final int INACTIVE_ALPHA = 75;
        private static final float SCALE_FACTOR = 1.1F;
        private final Bitmap mBitmap;
        private boolean mShadowActive;

        private NavBarItemShadowBuilder(View v) {
            super(v);
            mBitmap = createBitmapFromView(v);
        }
        @Override
        public void onProvideShadowMetrics(Point shadowSize, Point touchPoint) {
            final int w = (int) (getView().getWidth() * SCALE_FACTOR);
            final int h = (int) (getView().getHeight() * SCALE_FACTOR);
            shadowSize.set(w, h);
            touchPoint.set(w / 2, h / 2);
        }

        @Override
        public void onDrawShadow(Canvas canvas) {
            Paint paint;
            if (mShadowActive) {
                paint = updateAlpha(ACTIVE_ALPHA);
            } else {
                paint = updateAlpha(INACTIVE_ALPHA);
            }
            canvas.drawBitmap(mBitmap, 0, 0, paint);
        }

        private void updateShadowState(boolean shadowActive){
            mShadowActive = shadowActive;
        }

        private Paint updateAlpha(int alpha) {
            Paint alphaPaint = new Paint();
            alphaPaint.setAlpha(alpha);
            return alphaPaint;
        }

        private Bitmap createBitmapFromView(View v) {
            Bitmap bitmap = Bitmap.createBitmap((int)(v.getMeasuredWidth() * SCALE_FACTOR),
                    (int) (v.getMeasuredHeight() * SCALE_FACTOR), Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(bitmap);
            c.scale(SCALE_FACTOR, SCALE_FACTOR);
            v.draw(c);
            return bitmap;
        }
    }

    public interface OnDragListener {
        void onStartDragItem(int oldPosition);
        void onResetDragOrder();
        void onSwapItems(int oldPosition, int newPosition);
        void onDragFinish();
    }
}

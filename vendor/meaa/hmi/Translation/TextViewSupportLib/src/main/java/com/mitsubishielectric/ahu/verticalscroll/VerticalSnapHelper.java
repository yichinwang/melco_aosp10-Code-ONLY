/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package  com.mitsubishielectric.ahu.verticalscroll;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.OrientationHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;

import android.view.MotionEvent;
import android.view.View;

import static com.mitsubishielectric.ahu.verticalscroll.ScrollDirection.DOWN;
import static com.mitsubishielectric.ahu.verticalscroll.ScrollDirection.UP;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 *
 * Implementation of the {@link SnapHelper} supporting snapping in vertical orientation.
 * The implementation will snap the first or last visible child view depending on scroll direction.
 */
public final class VerticalSnapHelper extends LinearSnapHelper {

    private static final String TAG = VerticalSnapHelper.class.getSimpleName();
    private OrientationHelper mOrientationHelper;

    private ScrollDirection mLastScrollDirection = UP;
    private RecyclerView mRecyclerView;
    private boolean mIsSnapEnabled = false;
    //value is in px
    private int mStartDistanceOffset;

    private final RecyclerView.OnScrollListener mScrollListener =
            new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    if (dy > 0) {
                        mLastScrollDirection = DOWN;
                    } else if (dy < 0) {
                        mLastScrollDirection = UP;
                    }
                }
            };

    /**
     * Set the enabled state of {@link VerticalSnapHelper}.
     *
     * @param isEnabled True if snapping is enabled, false otherwise.
     */
    public void setSnapEnabled(boolean isEnabled) {
        mIsSnapEnabled = isEnabled;
    }

    public void snapToTargetExistingViewSmoothly() {
        if (mRecyclerView == null) {
            return;
        }
        RecyclerView.LayoutManager layoutManager = mRecyclerView.getLayoutManager();
        if (layoutManager == null) {
            return;
        }
        View snapView = findSnapView(layoutManager);
        if (snapView == null) {
            return;
        }
        int[] snapDistance = calculateDistanceToFinalSnap(layoutManager, snapView);
        if (snapDistance[0] != 0 || snapDistance[1] != 0) {
            mRecyclerView.smoothScrollBy(snapDistance[0], snapDistance[1]);
        }
    }

    @Override
    public void attachToRecyclerView(@Nullable RecyclerView recyclerView)
            throws IllegalStateException {
        super.attachToRecyclerView(recyclerView);
        mRecyclerView = recyclerView;
        if (recyclerView != null) {
            initTouchListener(recyclerView);
            recyclerView.addOnScrollListener(mScrollListener);
            RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();
            mOrientationHelper = OrientationHelper.createVerticalHelper(layoutManager);
        }
    }

    @Nullable
    @Override
    public int[] calculateDistanceToFinalSnap(@NonNull RecyclerView.LayoutManager layoutManager,
                                              @NonNull View targetView) {
        GLog.d(TAG, "calculateDistanceToFinalSnap direction=" + mLastScrollDirection);
        int[] out = new int[2];
        if (mLastScrollDirection == UP) {
            out[1] = distanceToStart(targetView, mOrientationHelper);
        } else {
            out[1] = distanceToEnd(targetView, mOrientationHelper);
        }
        GLog.d(TAG, "calculateDistanceToFinalSnap value=" + out[1]);
        return out;
    }

    @Nullable
    @Override
    public View findSnapView(RecyclerView.LayoutManager layoutManager) {
        GLog.d(TAG, "findSnapView mLastScrollDirection=" + mLastScrollDirection);
        if (mIsSnapEnabled) {
            if (mLastScrollDirection == UP) {
                return getStartView(layoutManager);
            } else {
                return getEndView(layoutManager);
            }
        }
        return null;
    }

    private View getStartView(RecyclerView.LayoutManager layoutManager) {
        int firstVisible = ((LinearLayoutManager) layoutManager).findFirstVisibleItemPosition();

        if (firstVisible == RecyclerView.NO_POSITION) {
            return null;
        }

        View view = layoutManager.findViewByPosition(firstVisible);
        if (mOrientationHelper.getDecoratedEnd(view) >=
                mOrientationHelper.getDecoratedMeasurement(view) / 2) {
            return view;
        } else {
            firstVisible = ((LinearLayoutManager) layoutManager)
                    .findFirstCompletelyVisibleItemPosition();
            return layoutManager.findViewByPosition(firstVisible);
        }
    }

    private View getEndView(RecyclerView.LayoutManager layoutManager) {
        int lastVisible = ((LinearLayoutManager) layoutManager).findLastVisibleItemPosition();

        if (lastVisible == RecyclerView.NO_POSITION) {
            return null;
        }

        View view = layoutManager.findViewByPosition(lastVisible);
        if (mOrientationHelper.getDecoratedEnd(view) - mOrientationHelper.getEnd() <=
                mOrientationHelper.getDecoratedMeasurement(view) / 2) {
            return view;
        } else {
            lastVisible = ((LinearLayoutManager) layoutManager).findLastCompletelyVisibleItemPosition();
            return layoutManager.findViewByPosition(lastVisible);
        }
    }

    private int distanceToStart(View targetView, OrientationHelper helper) {
        int start = targetView.getTop();
        if (start == mStartDistanceOffset) {
            start = 0;
            GLog.d(TAG, "correction offset works");
        }
        return start - helper.getStartAfterPadding();
    }

    private int distanceToEnd(View targetView, OrientationHelper helper) {
        int end = Math.min(targetView.getBottom(), helper.getDecoratedEnd(targetView));
        return end - helper.getEndAfterPadding();
    }

    private void initTouchListener(RecyclerView recyclerView) {
        recyclerView.addOnItemTouchListener(new RecyclerView.SimpleOnItemTouchListener() {
            @Override
            public boolean onInterceptTouchEvent(RecyclerView rv, MotionEvent e) {
                mIsSnapEnabled = true;
                return false;
            }
        });
    }

    public void clear() {
        super.attachToRecyclerView(null);
    }

    public void setStartDistanceOffset(int value) {
        GLog.d(TAG, "setStartDistanceOffset value=" + value);
        mStartDistanceOffset = value;
    }
}

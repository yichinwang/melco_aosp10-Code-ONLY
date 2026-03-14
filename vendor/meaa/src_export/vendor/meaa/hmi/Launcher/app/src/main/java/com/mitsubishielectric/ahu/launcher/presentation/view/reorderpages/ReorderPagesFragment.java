/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages;


import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.presentation.model.HomePagesManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.CommonDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget.ISMServiceConnection;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.animation.CurrentPageIndex;
import com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages.animation.ReorderPagesItemAnimator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by artur.menchenko@globallogic.com
 */

public class ReorderPagesFragment extends CommonDialogFragment {

    public static final String TAG = ReorderPagesFragment.class.getSimpleName();

    private static final int COLUMN_COUNT = 3;
    private static final long DELAY = 500;

    private HomePagesManager mHomePagesManager;

    private Button mSaveBtn;
    private Button mCancelBtn;

    private RecyclerView mRecyclerView;
    private ReorderPagesAdapter mAdapter;
    private ReorderPagesItemAnimator mItemAnimator;
    private boolean mAnimateLaunchClose;
    private boolean mIsScreenVisibleLastState = true;
    private ISMServiceConnection mISMServiceConnection;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        GLog.d(TAG, "onCreate()");
        super.onCreate(savedInstanceState);
        mHomePagesManager = HomePagesManager.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onCreateView()");
        return inflater.inflate(R.layout.fragment_reorder_pages, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onViewCreated()");

        super.onViewCreated(view, savedInstanceState);

        mAnimateLaunchClose = getResources().getBoolean(R.bool.animate_reorder_pages_launch_close);

        mRecyclerView = view.findViewById(R.id.reorder_pages_list);
        mSaveBtn = view.findViewById(R.id.reorder_pages_save);
        mCancelBtn = view.findViewById(R.id.reorder_pages_cancel);

        initRecyclerView();
        initButtonListeners();

    }

    @Override
    public void onResume() {
        super.onResume();
        suppressLayout(false);
    }

    @Override
    public void onPause() {
        super.onPause();
        suppressLayout(true);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mISMServiceConnection != null) {
            mISMServiceConnection.setScreenStateListener(null);
            mISMServiceConnection.destroy();
            mISMServiceConnection = null;
        }
    }

    private void initRecyclerView() {
        GLog.d(TAG, "initRecyclerView()");
        setLayoutManager();
        setAdapter();
        if (mAnimateLaunchClose) {
            mSaveBtn.setVisibility(View.GONE);
            mCancelBtn.setVisibility(View.GONE);
            setItemAnimator();
        }
        postponeInitAdapter();
    }

    private void setLayoutManager() {
        GLog.d(TAG, "setLayoutManager()");

        int horizontalSpaceBetweenItems = getResources().getDimensionPixelSize(
                R.dimen.reorder_pages_horizontal_space_between_items);
        boolean shiftLastRow = getResources().getBoolean(R.bool.reorder_pages_shift_last_row);

        ShiftedLastRowLayoutManager layoutManager =
                new ShiftedLastRowLayoutManager(
                        mRecyclerView.getContext(),
                        COLUMN_COUNT,
                        horizontalSpaceBetweenItems,
                        shiftLastRow
                );
        mRecyclerView.setLayoutManager(layoutManager);
    }

    private void setAdapter() {
        GLog.d(TAG, "setAdapter()");

        mAdapter = new ReorderPagesAdapter(getContext());
        mRecyclerView.setAdapter(mAdapter);
    }

    private void setItemAnimator() {
        GLog.d(TAG, "setItemAnimator()");

        mItemAnimator = new ReorderPagesItemAnimator(getContext());
        mRecyclerView.setItemAnimator(mItemAnimator);
        mItemAnimator.setLaunchListener(() -> {
            mSaveBtn.setVisibility(View.VISIBLE);
            mCancelBtn.setVisibility(View.VISIBLE);
        });
    }

    private void suppressLayout(boolean value) {
        if (mRecyclerView != null) {
            mRecyclerView.post(() -> mRecyclerView.suppressLayout(value));
        } else {
            GLog.w(TAG, "suppressLayout: can't change suppress option: recyclerView == null");
        }
    }

    private void postponeInitAdapter() {
        GLog.d(TAG, "postponeInitAdapter()");

        mRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                mRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                mAdapter.init();
            }
        });
    }

    private void initButtonListeners() {
        GLog.d(TAG, "initButtonListeners()");

        mSaveBtn.setOnClickListener(v -> save());
        mCancelBtn.setOnClickListener(v -> cancel());
    }

    private void save() {
        GLog.d(TAG, "save()");

        List<Integer> newIndexes = createReorderVerboseList(mAdapter.getReorderedIndexes());
        mHomePagesManager.onReorderPages(newIndexes);

        if (mAnimateLaunchClose) {
            animateSave();
        } else {
            dismiss();
            NotificationsManager.getInstance().showPageOrderSavedSuccessfullyNotification();
        }
    }

    private void cancel() {
        GLog.d(TAG, "cancel()");

        if (mAnimateLaunchClose) {
            animateCancel();
        } else {
            dismiss();
        }
    }

    private void animateSave() {
        GLog.d(TAG, "animateSave()");

        mSaveBtn.setVisibility(View.GONE);
        mCancelBtn.setVisibility(View.GONE);

        mItemAnimator.setCloseListener(() -> {
            dismiss();
            NotificationsManager.getInstance().showPageOrderSavedSuccessfullyNotification();
        });

        mAdapter.deInit();
    }

    private void animateCancel() {
        GLog.d(TAG, "animateCancel()");

        mSaveBtn.setVisibility(View.GONE);
        mCancelBtn.setVisibility(View.GONE);

        //To reset the reordered pages before close animation.
         mAdapter.reset();

        int pageIndex = mHomePagesManager.getCurrentPageIndex();
        int pagePreviewIndex = createReorderVerboseList(mAdapter.getReorderedIndexes()).get(pageIndex);
        CurrentPageIndex currentPageIndex = new CurrentPageIndex(pageIndex, pagePreviewIndex);
        mItemAnimator.setCurrentPageIndex(currentPageIndex);
        mItemAnimator.setCloseListener(this::dismiss);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                GLog.d(TAG, "deinit called");
                mAdapter.deInit();
            }
        }, DELAY);

    }

    /**
     * Translates a List of (newIndex->oldIndex) into List of (oldIndex->newIndex)
     * first item is List's index, second value is List's value
     */
    private List<Integer> createReorderVerboseList(List<Integer> newIndexes) {
        GLog.d(TAG, "createReorderVerboseList()");

        int[] verboseArray = new int[newIndexes.size()];
        for (int newIndex = 0; newIndex < newIndexes.size(); newIndex++) {
            int oldIndex = newIndexes.get(newIndex);
            verboseArray[oldIndex] = newIndex;
        }
        List<Integer> verboseList = new ArrayList<>(verboseArray.length);
        for (int i = 0; i < verboseArray.length; i++) {
            verboseList.add(i, verboseArray[i]);

            String logString = String.format(Locale.US, "createReorderVerboseList(%d -> %d)",
                    i, verboseArray[i]);
            GLog.d(TAG, logString);
        }
        return verboseList;
    }
}
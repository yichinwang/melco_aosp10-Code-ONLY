/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.deletepages;

import android.content.DialogInterface;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SnapHelper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.presentation.model.HomePagesManager;
import com.mitsubishielectric.ahu.launcher.presentation.model.UndoRemovePageActionManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.CommonDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HomeDeletePageDialogFragment extends CommonDialogFragment {
    public static final String TAG = HomeDeletePageDialogFragment.class.getSimpleName();
    private final List<Integer> mPageIndexesToDelete = new ArrayList<>();
    private HomeDeletePagesAdapter mHomeDeletePagesAdapter;
    private List<Integer> mPageIndexes = new ArrayList<>();
    private RecyclerView mRecyclerView;
    private HomePagesManager mHomePagesManager;
    private NotificationsManager mNotificationsManager;
    private UndoRemovePageActionManager mUndoRemovePageActionManager;
    private UndoRemovePageActionManager.UndoRemovePageActionListener mUndoRemovePageActionListener;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mHomePagesManager = HomePagesManager.getInstance();
        mNotificationsManager = NotificationsManager.getInstance();
        mUndoRemovePageActionManager = UndoRemovePageActionManager.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_delete_page, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        fillPageIndexes();
        initializeRecyclerView(view);
        initializeSaveButton(view);
        initializeCloseButton(view);
        registerUndoRemovePageReceiver();
    }

    private void fillPageIndexes() {
        mPageIndexes = new ArrayList<>();
        for (int i = 0; i < mHomePagesManager.getCountPages(); i++) {
            mPageIndexes.add(i);
        }
    }

    private void initializeRecyclerView(View view) {
        mRecyclerView = view.findViewById(R.id.delete_page_pager);
        mRecyclerView.setHasFixedSize(true);
        mRecyclerView.setItemAnimator(null);
        RecyclerView.LayoutManager layoutManager = new CenterZoomLayout(
                getContext(),
                getResources().getDimensionPixelSize(R.dimen.delete_page_item_width),
                getResources().getDimension(R.dimen.delete_page_item_height),
                getResources().getDimension(R.dimen.delete_page_item_scaled_height)
        );
        mRecyclerView.setLayoutManager(layoutManager);
        SnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(mRecyclerView);

        setAdapter(snapHelper);
    }

    private void setAdapter(SnapHelper snapHelper) {
        mHomeDeletePagesAdapter = new HomeDeletePagesAdapter(getContext(), mPageIndexes, snapHelper);
        mHomeDeletePagesAdapter.setOnRemovePageListener(position -> {
            if (position == RecyclerView.NO_POSITION) {
                GLog.w(TAG, "View clicked during layout, cannot retrieve actual position");
                return;
            }
            if (mPageIndexes.size() <= HomePagesManager.MIN_PAGES) {
                return;
            }
            mPageIndexesToDelete.add(mPageIndexes.get(position));
            mPageIndexes.remove(position);
            mHomeDeletePagesAdapter.notifyDataSetChanged();

            mNotificationsManager.showPageRemovedNotification();
        });

        mRecyclerView.setAdapter(mHomeDeletePagesAdapter);
    }

    private void initializeSaveButton(View view) {
        Button saveButton = view.findViewById(R.id.delete_page_button_save);
        saveButton.setOnClickListener(saveButtonView -> {
            dismiss();

            if (mPageIndexesToDelete.size() > 0) {
                // there will be an error if there is at least one element in the list that is
                // smaller than the next elements.
                Collections.sort(mPageIndexesToDelete, Collections.reverseOrder());
                mHomePagesManager.onRemovePages(mPageIndexesToDelete);
            }
        });
    }

    private void initializeCloseButton(View view) {
        Button closeButton = view.findViewById(R.id.delete_page_button_close);
        closeButton.setOnClickListener(closeButtonView -> dismiss());
    }

    private void registerUndoRemovePageReceiver() {
        mUndoRemovePageActionListener = () -> {
            if (mPageIndexesToDelete.size() == 0) {
                GLog.w(TAG, "Received UNDO request when no pages nominated to be deleted");
                return;
            }
            int pageIndexToRecover = mPageIndexesToDelete.remove(mPageIndexesToDelete.size() - 1);
            mPageIndexes.add(pageIndexToRecover);
            // restore pages order
            Collections.sort(mPageIndexes);

            mHomeDeletePagesAdapter.notifyDataSetChanged();
        };
        mUndoRemovePageActionManager.subscribe(mUndoRemovePageActionListener);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mUndoRemovePageActionManager.unsubscribe(mUndoRemovePageActionListener);
    }
}
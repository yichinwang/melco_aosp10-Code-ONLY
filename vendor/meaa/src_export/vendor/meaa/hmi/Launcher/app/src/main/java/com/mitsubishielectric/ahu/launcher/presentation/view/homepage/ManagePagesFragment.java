/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.homepage;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.presentation.model.CarInMotionManager;
import com.mitsubishielectric.ahu.launcher.presentation.model.HomePagesManager;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.INavigatorBridge;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.customview.R1FrameLayout;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager;


/**
 * Created by artur.menchenko@globallogic.com on 26.07.18.
 */

public class ManagePagesFragment extends BaseHomePageFragment {
    private static final String LOG_TAG = ManagePagesFragment.class.getSimpleName();

    private INavigatorBridge mNavigatorBridge;
    private final View.OnClickListener mCarInMotionClickListener = view -> {
        if (mNavigatorBridge != null) {
            mNavigatorBridge.showDdcPopup(getContext());
        }
    };

    private final CarInMotionManager.Listener mCarInMotionListener = isCarInMotion ->
            carInMotionUpdateUi();
    private HomePagesManager mHomePagesManager;
    private NotificationsManager mNotificationsManager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mHomePagesManager = HomePagesManager.getInstance();
        mNotificationsManager = NotificationsManager.getInstance();
    }

    private void carInMotionUpdateUi() {
        if (getView() != null) {
            getView().post(ManagePagesFragment.this::refreshButtons);
        }
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_manage_page, container, false);
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        Activity activity = getActivity();
        if (activity instanceof INavigatorBridge) {
            mNavigatorBridge = (INavigatorBridge) activity;
        }
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        GLog.d(LOG_TAG, "onViewCreated(); mCarInMotionListener = " + mCarInMotionListener);
        CarInMotionManager.getInstance().add(mCarInMotionListener);
        refreshButtons();
    }

    public void refreshButtons() {
        GLog.d(LOG_TAG, "refreshButtons()");
        View view = getView();
        if (view != null) {
            R1FrameLayout addPageButton = view.findViewById(R.id.add_page);

            if (mHomePagesManager.canPageBeAdded()) {
                addPageButton.setEnabled(true);
                addPageButton.setOnClickListener(v -> {
                    if (!mNavigatorBridge.showChooseNewPageLayout(getFragmentManager())) {
                        mHomePagesManager.onAddPage(PageLayoutType.LAYOUT_50x50);
                        mNotificationsManager.showPageAddedNotification();
                    }
                });
            } else {
                addPageButton.setEnabled(false);
                addPageButton.setOnDisabledStateClickListener(v ->
                        mNotificationsManager.showMaxPageCountWasReachedNotification());
            }

            R1FrameLayout deletePagesButton = view.findViewById(R.id.remove_page);
            R1FrameLayout reorderPagesButton = view.findViewById(R.id.reorder_pages);

            if (mHomePagesManager.getCountPages() <= HomePagesManager.MIN_PAGES) {
                deletePagesButton.setEnabled(false);
                reorderPagesButton.setEnabled(false);
                deletePagesButton.setOnDisabledStateClickListener(null);
                reorderPagesButton.setOnDisabledStateClickListener(null);
            } else {
                deletePagesButton.setEnabled(true);
                reorderPagesButton.setEnabled(true);
                reorderPagesButton.setOnClickListener(v ->
                        mNavigatorBridge.showReorderPages(getFragmentManager()));
                deletePagesButton.setOnClickListener(v ->
                        mNavigatorBridge.showDeletePage(getFragmentManager()));
            }

            if (CarInMotionManager.getInstance().isCarInMotion()) {
                deletePagesButton.setEnabled(false);
                reorderPagesButton.setEnabled(false);
                addPageButton.setEnabled(false);
                deletePagesButton.setOnDisabledStateClickListener(mCarInMotionClickListener);
                reorderPagesButton.setOnDisabledStateClickListener(mCarInMotionClickListener);
                addPageButton.setOnDisabledStateClickListener(mCarInMotionClickListener);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        GLog.d(LOG_TAG, "onDestroyView(); mCarInMotionListener = " + mCarInMotionListener);
        CarInMotionManager.getInstance().remove(mCarInMotionListener);
    }


    @Override
    public Bitmap getHomePageContentSnapshot() {
        GLog.d(LOG_TAG, "getHomePageContentSnapshot()");
        Bitmap snapshot = null;
        View pageContentView = getView();
        if (pageContentView != null) {
            pageContentView.setDrawingCacheEnabled(true);
            pageContentView.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_LOW);

            Bitmap mutable = pageContentView.getDrawingCache();
            if (mutable != null) {
                snapshot = Bitmap.createBitmap(pageContentView.getDrawingCache());
            }
            pageContentView.setDrawingCacheEnabled(false);
        }
        return snapshot;
    }
}

/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.chooselayout;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.presentation.model.HomePagesManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.CommonDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager;

/**
 * Created by Sergii Muzychuk (sergii.muzychuk@globallogic.com) on 23.08.19.
 */
public final class ChoosePageLayoutDialogFragment extends CommonDialogFragment {
    public static final String TAG = ChoosePageLayoutDialogFragment.class.getSimpleName();

    private View.OnClickListener mOnClickHandle;
    private HomePagesManager mPagesManager;
    private NotificationsManager mNotificationsManager;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mPagesManager = HomePagesManager.getInstance();
        mNotificationsManager = NotificationsManager.getInstance();
        initClickControl();
    }

    private void initClickControl() {
        mOnClickHandle = v -> {
            PageLayoutType layoutType;

            switch (v.getId()) {
                case R.id.choose_page_layout_back:
                    dismiss();
                    return;
                case R.id.choose_page_layout_50x50:
                    layoutType = PageLayoutType.LAYOUT_50x50;
                    break;
                case R.id.choose_page_layout_33x33x33:
                    layoutType = PageLayoutType.LAYOUT_33x33x33;
                    break;
                case R.id.choose_page_layout_25x25x50:
                    layoutType = PageLayoutType.LAYOUT_25x25x50;
                    break;
                case R.id.choose_page_layout_50x25x25:
                    layoutType = PageLayoutType.LAYOUT_50x25x25;
                    break;
                case R.id.choose_page_layout_25x25x25x25:
                    layoutType = PageLayoutType.LAYOUT_25x25x25x25;
                    break;
                default:
                    return;
            }

            dismiss();
            mPagesManager.onAddPage(layoutType);
            mNotificationsManager.showPageAddedNotification();
        };
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_choose_page_layout, container, false);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = new Dialog(getActivity(), R.style.ChoosePageLayoutDialogTheme);
        dialog.setCancelable(true);
        setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        return dialog;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        populateView(view);
    }

    private void populateView(View view) {
        if (!(view instanceof ViewGroup)) {
            return;
        }

        ViewGroup rootView = (ViewGroup) view;
        for (int i = 0; i < rootView.getChildCount(); i++) {
            View child = rootView.getChildAt(i);
            if (child.isClickable() && child.isFocusable()) {
                child.setOnClickListener(mOnClickHandle);
            }
            if (child instanceof ViewGroup) {
                populateView(child);
            }
        }
    }
}

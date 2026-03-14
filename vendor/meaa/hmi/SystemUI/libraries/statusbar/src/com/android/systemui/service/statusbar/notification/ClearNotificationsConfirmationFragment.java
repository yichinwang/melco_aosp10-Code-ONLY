/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

import android.app.DialogFragment;
import android.app.Fragment;
import android.os.Bundle;
import androidx.annotation.Nullable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;

import com.android.systemui.R;

import java.util.Objects;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public final class ClearNotificationsConfirmationFragment extends DialogFragment {
    private static final String SHOW_AS_DIALOG_KEY = "show_as_dialog";

    private OnConfirmListener mOnConfirmListener;

    public static ClearNotificationsConfirmationFragment newInstance(boolean showAsDialog) {
        Bundle args = new Bundle();
        ClearNotificationsConfirmationFragment fragment = new ClearNotificationsConfirmationFragment();
        args.putBoolean(SHOW_AS_DIALOG_KEY, showAsDialog);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = getArguments();
        if (args != null) {
            boolean showAsDialog = args.getBoolean(SHOW_AS_DIALOG_KEY, false);
            setShowsDialog(showAsDialog);
            if (showAsDialog) {
                setCancelable(false);
            }
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View confirmationView = inflater.inflate(
                R.layout.notification_clear_notifications_confirmation, container, false);

        View.OnClickListener closeViewClickListener = view -> {
            if (getShowsDialog()) {
                dismiss();
            } else {
                getFragmentManager().popBackStack();
            }
        };

        confirmationView.findViewById(R.id.close_button).setOnClickListener(closeViewClickListener);
        confirmationView.findViewById(R.id.negative_button)
                .setOnClickListener(closeViewClickListener);
        confirmationView.findViewById(R.id.positive_button).setOnClickListener(view -> {
            if (Objects.nonNull(mOnConfirmListener)) {
                mOnConfirmListener.onConfirm();
            }
            closeViewClickListener.onClick(view);
        });

        ImageView imageView = confirmationView.findViewById(R.id.image_background);
        confirmationView.getRootView().setOnApplyWindowInsetsListener((v, insets) -> insets.replaceSystemWindowInsets(
                0,0,0,0));
        imageView.setOnApplyWindowInsetsListener((v, insets) -> insets.consumeSystemWindowInsets());

        View contentView = confirmationView.findViewById(R.id.content_container);
        contentView.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getStableInsetLeft(),
                    insets.getStableInsetTop(),
                    insets.getStableInsetRight(),
                    insets.getStableInsetBottom());
            return insets.consumeStableInsets();
        });

        return confirmationView;
    }

    @Override
    public void onPause() {
        super.onPause();
        if (getShowsDialog()) {
            dismiss();
        } else {
            getFragmentManager().popBackStack();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getShowsDialog()) {
            Window window = getDialog().getWindow();
            if (window != null) {
                WindowManager.LayoutParams layoutParams = window.getAttributes();
                layoutParams.height = getResources()
                        .getDimensionPixelSize(R.dimen.notification_clear_notification_confirmation_dialog_height);
                window.setAttributes(layoutParams);
            }
        }
    }

    public void setOnConfirmListener(OnConfirmListener onConfirmListener) {
        mOnConfirmListener = onConfirmListener;
    }

    public interface OnConfirmListener {
        void onConfirm();
    }
}
/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import androidx.annotation.NonNull;
import android.view.View;
import android.view.Window;
import android.widget.TextView;

import com.android.systemui.R;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public class MeaaNotificationDialog extends Dialog {

    private NotificationMenuDialogListener mMenuDialogListener;
    private final MeaaNotification mNotification;

    public MeaaNotificationDialog(@NonNull Context context, MeaaNotification notification) {
        super(context);
        mNotification = notification;
    }

    public void setMenuDialogListener(NotificationMenuDialogListener listener) {
        mMenuDialogListener = listener;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.notification_menu_dialog);
        ((TextView)(findViewById(R.id.notification_menu_dialog_delete_option_text)))
                .setText(hmi.common.resources.R.string.notification_menu_dialog_delete_label);

        ((TextView)(findViewById(R.id.notification_menu_dialog_ignore_option_text)))
                .setText(hmi.common.resources.R.string.notification_menu_dialog_ignore_label);

        findViewById(R.id.notification_menu_dialog_delete_option).setOnClickListener(v -> {
            if (mMenuDialogListener != null) {
                mMenuDialogListener.onDeleteClick(mNotification);
                cancel();
            }
        });

        View itemIgnoreOption = findViewById(R.id.notification_menu_dialog_ignore_option);
        if(!MeaaNotificationManager.getInstance().isSupportUpdateSettings(mNotification)) {
            itemIgnoreOption.setVisibility(View.GONE);
        } else {
            itemIgnoreOption.setVisibility(View.VISIBLE);
            itemIgnoreOption.setOnClickListener(v -> {
                if (mMenuDialogListener != null) {
                    mMenuDialogListener.onIgnoreClick(mNotification);
                    cancel();
                }
            });
        }

        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
    }
}

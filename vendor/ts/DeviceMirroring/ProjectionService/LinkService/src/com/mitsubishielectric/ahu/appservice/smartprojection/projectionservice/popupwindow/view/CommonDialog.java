/**
 * Copyright (c) 2018-2019
 * All Rights Reserved by Thunder Software Technology Co., Ltd and its affiliates.
 * You may not use, copy, distribute, modify, transmit in any form this file
 * except in compliance with THUNDERSOFT in writing by applicable law.
 *
 */

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.popupwindow.view;


import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.widget.Button;
import android.widget.TextView;

import com.mitsubishielectric.ahu.appservice.smartprojection.R;

/**
 * CommonDialog is used for showing dialog.
 *
 * @author fengdn
 * @version 1.0
 */
public class CommonDialog extends Dialog {

    public CommonDialog(Context context) {
        super(context);
    }

    public CommonDialog(Context context, int theme) {
        super(context, theme);
    }

    public static class Builder {
        private Context mContext;
        private String mTitle;
        private String mMessage;
        private String mPositiveButtonText;
        private String mNegativeButtonText;
        private View mContentView;
        private DialogInterface.OnClickListener mPositiveButtonClickListener;
        private DialogInterface.OnClickListener mNegativeButtonClickListener;

        public Builder(Context context) {
            mContext = context;
        }

        /**
         * Set the Dialog message from string.
         */
        public Builder setMessage(String message) {
            mMessage = message;
            return this;
        }

        /**
         * Set the Dialog message from resource.
         */
        public Builder setMessage(int message) {
            mMessage = (String) mContext.getText(message);
            return this;
        }

        /**
         * Set the Dialog title from resource.
         */
        public Builder setTitle(int title) {
            mTitle = (String) mContext.getText(title);
            return this;
        }

        /**
         * Set the Dialog title from String.
         */
        public Builder setTitle(String title) {
            mTitle = title;
            return this;
        }

        /**
         * Set the Dialog content view.
         */
        public Builder setContentView(View view) {
            mContentView = view;
            return this;
        }

        /**
         * Set the positive button resource and it's listener.
         */
        public Builder setPositiveButton(int positiveButtonText,
                                         DialogInterface.OnClickListener listener) {
            mPositiveButtonText = (String) mContext.getText(positiveButtonText);
            mPositiveButtonClickListener = listener;
            return this;
        }

        /**
         * Set the positive button string and it's listener.
         */
        public Builder setPositiveButton(String positiveButtonText,
                                         DialogInterface.OnClickListener listener) {
            mPositiveButtonText = positiveButtonText;
            mPositiveButtonClickListener = listener;
            return this;
        }

        /**
         * Set the negative button resource and it's listener.
         */
        public Builder setNegativeButton(int negativeButtonText,
                                         DialogInterface.OnClickListener listener) {
            mNegativeButtonText = (String) mContext.getText(negativeButtonText);
            mNegativeButtonClickListener = listener;
            return this;
        }

        /**
         * Set the negative button string and it's listener.
         */
        public Builder setNegativeButton(String negativeButtonText,
                                         DialogInterface.OnClickListener listener) {
            mNegativeButtonText = negativeButtonText;
            mNegativeButtonClickListener = listener;
            return this;
        }

        /**
         * Init CommonDialog.
         */
        public CommonDialog create() {
            /*
            LayoutInflater inflater = (LayoutInflater) mContext
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            final CommonDialog dialog = new CommonDialog(mContext);
            View layout = inflater.inflate(R.layout.common_dialog_layout, null);
            dialog.addContentView(layout, new LayoutParams(
                    LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));

            // set the dialog title
            if (mTitle != null) {
                TextView titleView = (TextView)layout.findViewById(R.id.dialog_title);
                titleView.setText(mTitle);
            }

            // set the content message
            if (mMessage != null) {
                TextView messageView = (TextView)layout.findViewById(R.id.dialog_message);
                messageView.setText(mMessage);
            }

            // set the confirm button
            if (mPositiveButtonText != null) {
                TextView confirmButton = (TextView)layout.findViewById(R.id.confirm);
                confirmButton.setText(mPositiveButtonText);
                if (mPositiveButtonClickListener != null) {
                    confirmButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            mPositiveButtonClickListener.onClick(dialog, DialogInterface.BUTTON_POSITIVE);
                        }
                    });
                }
            }

            // set the cancel button
            if (mNegativeButtonText != null) {
                TextView cancelButton = (TextView)layout.findViewById(R.id.cancel);
                cancelButton.setText(mNegativeButtonText);
                if (mNegativeButtonClickListener != null) {
                    cancelButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            mNegativeButtonClickListener.onClick(dialog, DialogInterface.BUTTON_NEGATIVE);
                        }
                    });
                }
            }
            dialog.setContentView(layout);
            return dialog;
            */
            return null;
        }
    }
}

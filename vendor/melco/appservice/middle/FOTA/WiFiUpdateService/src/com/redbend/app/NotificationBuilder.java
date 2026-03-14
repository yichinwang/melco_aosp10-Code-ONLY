/*
 *******************************************************************************
 *
 * NotificationBuilder.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.app;

import android.annotation.TargetApi;
import android.app.Notification;
import android.app.Notification.Builder;
import android.content.Context;
import android.os.Build;

import com.mitsubishielectric.ahu.appservice.ota.rb.R;

public class NotificationBuilder extends Builder {
	protected Context mContext;
	protected int mContentTitleId = -1;
	protected int mContentTextId = -1;
	protected int mTickerId = -1;

	public static NotificationBuilder getInstance(Context context){
		NotificationBuilder notificationBuilder = null;
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			notificationBuilder = new NotificationBuilder(context, context.getString(R.string.notify_channel_id));
		} else {
			notificationBuilder = new NotificationBuilder(context);
		}
		return notificationBuilder;
	}
	public NotificationBuilder(Context context) {
		super(context);
		this.mContext = context;
	}

	@TargetApi(26)
	public NotificationBuilder(Context context, String channelId) {
		super(context, channelId);
		this.mContext = context;
	}

	public NotificationBuilder setContentTitleId(int contentTitleId) {
		this.mContentTitleId = contentTitleId;
		return this;
	}

	public NotificationBuilder setContentTextId(int contentTextId) {
		this.mContentTextId = contentTextId;
		return this;
	}

	public NotificationBuilder setTickerId(int tickerId) {
		this.mTickerId = tickerId;
		return this;
	}

	protected void setupTexts() {
		if (mContentTitleId != -1) {
			setContentTitle(mContext.getText(mContentTitleId));
		}
		if (mContentTextId != -1) {
			setContentText(mContext.getText(mContentTextId));
		}
		if (mTickerId != -1) {
			setTicker(mContext.getText(mTickerId));
		}
	}

	@SuppressWarnings("deprecation")
	@Override
	public Notification getNotification() {
		setupTexts();
		return super.getNotification();
	}

	@Override
	public Notification build() {
		setupTexts();
		return super.build();
	}
}

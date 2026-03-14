/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.notification;

import android.app.Notification;
import android.app.PendingIntent;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.service.notification.StatusBarNotification;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.widget.RemoteViews;

import com.android.systemui.service.statusbar.data.group.ITimeStampItem;
import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class MeaaNotification implements Parcelable, ITimeStampItem<MeaaNotification> {

    private static final String TAG = MeaaNotification.class.getSimpleName();
    private static final String SEPARATOR = ", ";
    private final int mId;
    private final String mSubText;
    private String mText;
    private final String mTitle;
    private final Icon mSmallIcon;
    private final Icon mLargeIcon;
    private final PendingIntent mPendingIntent;
    private final Notification mNotification;
    private final String mPackageName;
    private final Notification.Action[] mActions;
    private final StatusBarNotification mStatusBarNotification;
    private final Class<? extends Notification.Style> mStyle;
    private final boolean mIsOngoing;
    private final RemoteViews mContentView;
    private final RemoteViews mBigContentView;
    private final String mChannelId;
    private int mImportance;
    private long mPostTime;
    private String mTimeVerbose;
    private int mType;
    private int mPopupServiceReceiptNumber;
    private int mDurationInSeconds;

    public MeaaNotification(StatusBarNotification statusBarNotification) {
        mStatusBarNotification = statusBarNotification;
        mId = mStatusBarNotification.getId();
        mNotification = mStatusBarNotification.getNotification();
        Bundle extras = mNotification.extras;
        //parse notification
        mSubText = extras.getString(Notification.EXTRA_SUB_TEXT);
        mText = extras.getString(Notification.EXTRA_TEXT);
        mDurationInSeconds = extras.getInt(StatusBarSupport.EXTRA_NOTIFICATION_DURATION_IN_SECONDS);
        mSmallIcon = mNotification.getSmallIcon();
        mLargeIcon = mNotification.getLargeIcon();
        mPendingIntent = mNotification.contentIntent != null
                ? mNotification.contentIntent
                : mNotification.fullScreenIntent;
        mPackageName = statusBarNotification.getPackageName();
        mActions = mNotification.actions;
        mIsOngoing = statusBarNotification.isOngoing();
        mStyle = statusBarNotification.getNotification().getNotificationStyle();
        mContentView = statusBarNotification.getNotification().contentView;
        mBigContentView = statusBarNotification.getNotification().bigContentView;
        mChannelId = mNotification.getChannelId();
        mPostTime = mStatusBarNotification.getPostTime();
        mTitle = extras.getString(Notification.EXTRA_TITLE, "");
        updateTime(SimpleDateFormat.getTimeInstance(SimpleDateFormat.SHORT, Locale.ENGLISH));
        mType = CHILD;
        mPopupServiceReceiptNumber = NotificationPopupManager.INVALID_RECEIPT_NUMBER;
    }

    protected MeaaNotification(Parcel in) {
        this((StatusBarNotification) in.readParcelable(StatusBarNotification.class.getClassLoader()));
    }

    public static final Creator<MeaaNotification> CREATOR = new Creator<MeaaNotification>() {
        @Override
        public MeaaNotification createFromParcel(Parcel in) {
            return new MeaaNotification(in);
        }

        @Override
        public MeaaNotification[] newArray(int size) {
            return new MeaaNotification[size];
        }
    };

    public boolean isOngoing() {
        return mIsOngoing;
    }

    @Nullable
    public Class<? extends Notification.Style> getNotificationStyleClass() {
        return mStyle;
    }

    @Nullable
    public String getSubText() {
        return mSubText;
    }

    @Nullable
    public String getText() {
        return mText;
    }

    @Nullable
    public String getTitle() {
        return mTitle;
    }

    @Nullable
    public Icon getSmallIcon() {
        return mSmallIcon;
    }

    @Nullable
    public Icon getLargeIcon() {
        return mLargeIcon;
    }

    public int getId() {
        return mId;
    }

    public int getDurationInSeconds() {
        return mDurationInSeconds;
    }

    @Nullable
    public final PendingIntent getPendingIntent() {
        return mPendingIntent;
    }

    @NonNull
    Notification getRawNotification() {
        return mNotification;
    }

    @Nullable
    public Notification.Action[] getActions() {
        return mActions;
    }

    StatusBarNotification getStatusBarNotification() {
        return mStatusBarNotification;
    }

    public String getPackageName() {
        return mPackageName;
    }

    public RemoteViews getContentView() {
        return mContentView;
    }

    public RemoteViews getBigContentView() {
        return mBigContentView;
    }

    public boolean hasBigStyle() {
        return hasStyle() && Notification.BigTextStyle.class.equals(mStyle);
    }

    public boolean hasStyle() {
        return mStyle != null;
    }

    public String getChannelId() {
        return mChannelId;
    }

    public final void setImportance(int importance) {
        mImportance = importance;
    }

    public final int getImportance() {
        return mImportance;
    }

    public int getPopupServiceReceiptNumber() {
        return mPopupServiceReceiptNumber;
    }

    public void setPopupServiceReceiptNumber(int receiptNumber) {
        mPopupServiceReceiptNumber = receiptNumber;
    }


    @Override
    public String toString() {
        return "MeaaNotification{" +
                "mId=" + mId +
                ", mSubText='" + mSubText + '\'' +
                ", mText='" + mText + '\'' +
                ", mTitle='" + mTitle + '\'' +
                ", mSmallIcon=" + mSmallIcon +
                ", mLargeIcon=" + mLargeIcon +
                ", mPendingIntent=" + mPendingIntent +
                ", mNotification=" + mNotification +
                ", mPackageName='" + mPackageName + '\'' +
                ", mActions=" + Arrays.toString(mActions) +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MeaaNotification that = (MeaaNotification) o;
        return mId == that.mId && mType == that.getType() &&
                Objects.equals(mPackageName, that.mPackageName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(mId, mPackageName);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(mStatusBarNotification, flags);
    }

    @Override
    public int getType() {
        return mType;
    }

    @Override
    public long getTime() {
        return mPostTime;
    }

    public String getTimeVerbose() {
        return mTimeVerbose;
    }

    @Override
    public void setText(String str) {
        mText = str;
    }

    @Override
    public MeaaNotification createGroupInstance() {
        MeaaNotification meaaNotification = new MeaaNotification(mStatusBarNotification);
        meaaNotification.mType = ITimeStampItem.HEADER;
        return meaaNotification;
    }

    public final boolean shouldAutoCancel() {
        int flags = mNotification.flags;
        GLog.d(TAG, "ShouldAutoCancel: Flags Value - " + flags);
        if ((flags & Notification.FLAG_AUTO_CANCEL) != Notification.FLAG_AUTO_CANCEL) {
            GLog.d(TAG, "ShouldAutoCancel: False");
            return false;
        }
        GLog.d(TAG, "ShouldAutoCancel: True");
        return true;
    }

    public final boolean noHistory() {
        boolean noHistory = false;
        if (mNotification.extras != null) {
            noHistory = mNotification.extras.getBoolean(StatusBarSupport.EXTRA_NOTIFICATION_NO_HISTORY, false);
        }
        return noHistory;
    }

    /**
     * @return Whether the popup should be canceled by touch outside it area
     */
    final boolean isCancelableByTouchOutside() {
        boolean isCancelable = true;
        if (mNotification.extras != null) {
            isCancelable = mNotification
                    .extras.getBoolean(StatusBarSupport.EXTRA_NOTIFICATION_CANCELED_BY_TOUCH_OUTSIDE, true);
        }
        return isCancelable;
    }

    public final int getKind() {
        int kind = -1;
        if (mNotification.extras != null) {
            kind = mNotification.extras.getInt(StatusBarSupport.EXTRA_NOTIFICATION_KIND, -1);
        }
        return kind;
    }

    public void updateTime(DateFormat dateFormat) {
        mTimeVerbose = Utils.convertedTime(mPostTime, dateFormat);
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.meaawidget;

import android.appwidget.AppWidgetHostView;
import android.content.Context;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class MeaaWidgetHostView extends AppWidgetHostView {
    private static final String TAG = MeaaWidgetHostView.class.getSimpleName();
    private OnUpdateWidgetListener mListener;
    private RemoteViews mRemoteViews;

    public MeaaWidgetHostView(Context context) {
        super(context);
        GLog.d(TAG, "MeaaWidgetHostView()");
    }

    @Override
    public void updateAppWidget(RemoteViews remoteViews) {
        mRemoteViews = remoteViews;
        if (mListener != null) {
            mListener.onUpdate(getAppWidgetId());
        } else {
            GLog.d(TAG, "updateAppWidget() mListener == null");
        }
    }

    public void setOnUpdateWidgetListener(OnUpdateWidgetListener listener) {
        mListener = listener;
    }

    public RemoteViews getRemoteView() {
        return mRemoteViews;
    }

    public interface OnUpdateWidgetListener {
        void onUpdate(int id);
    }
}

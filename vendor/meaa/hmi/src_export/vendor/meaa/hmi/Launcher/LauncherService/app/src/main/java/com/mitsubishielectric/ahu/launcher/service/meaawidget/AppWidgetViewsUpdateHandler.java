/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.meaawidget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public abstract class AppWidgetViewsUpdateHandler {
    private static final String TAG = AppWidgetViewsUpdateHandler.class.getSimpleName();
    private final MeaaWidgetHost mMeaaWidgetHost;
    private final AppWidgetManager mAppWidgetManager;
    private final Context mContext;
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    protected Map<Integer, MeaaWidgetHostView> mIdToHostView;

    public AppWidgetViewsUpdateHandler(MeaaWidgetHost meaaWidgetHost,
                                       AppWidgetManager appWidgetManager, Context context) {
        mMeaaWidgetHost = meaaWidgetHost;
        mAppWidgetManager = appWidgetManager;
        mContext = context;
    }

    public void init() {
        GLog.d(TAG, "init()");
        mIdToHostView = new HashMap<>();
    }

    public void onUserChanged(List<Page> pages) {
        GLog.d(TAG, "onUserChanged()");
        mIdToHostView.clear();
        getIds(pages).forEach(id -> mIdToHostView.put(id, createView(id)));
    }

    public abstract List<Integer> getIds(List<Page> pages);

    private MeaaWidgetHostView createView(int id) {
        AppWidgetProviderInfo widgetInfo = mAppWidgetManager.getAppWidgetInfo(id);
        MeaaWidgetHostView hostView = (MeaaWidgetHostView) mMeaaWidgetHost.createView(mContext, id,
                widgetInfo);
        hostView.setOnUpdateWidgetListener(this::onUpdated);
        return hostView;
    }

    public abstract void onUpdated(int id);

    public void removeId(int id) {
        GLog.d(TAG, "removeWidget(); id = " + id);
        mIdToHostView.remove(id);
    }

    public void addId(int id) {
        GLog.d(TAG, "addId(); id = " + id);
        mIdToHostView.put(id, createView(id));
    }
}

/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service.widget;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.IWidgetUpdatedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.SystemWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.service.meaawidget.AppWidgetViewsUpdateHandler;
import com.mitsubishielectric.ahu.launcher.service.meaawidget.MeaaWidgetHost;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class SystemWidgetViewsUpdateHandler extends AppWidgetViewsUpdateHandler {
    private static final String TAG = SystemWidgetViewsUpdateHandler.class.getSimpleName();
    private RemoteCallbackList<IWidgetUpdatedListener> mWidgetUpdatedListeners;

    public SystemWidgetViewsUpdateHandler(MeaaWidgetHost meaaWidgetHost,
                                          AppWidgetManager appWidgetManager, Context context) {
        super(meaaWidgetHost, appWidgetManager, context);
    }

    @Override
    public void init() {
        GLog.d(TAG, "init()");
        super.init();
        mWidgetUpdatedListeners = new RemoteCallbackList<>();
        GLog.d(TAG, "created RemoteCallbackList=" + mWidgetUpdatedListeners);
    }

    @Override
    public List<Integer> getIds(List<Page> pages) {
        GLog.d(TAG, "getIds()");
        return pages.stream()
                .flatMap((Function<Page, Stream<Widget>>) page -> page.getWidgets().stream())
                .filter(widget -> widget instanceof SystemWidget)
                .flatMap((Function<Widget, Stream<Integer>>) widget -> {
                    int id = ((SystemWidget) widget).getSystemId();
                    return Stream.of(id);
                })
                .collect(Collectors.toList());
    }

    @Override
    public void onUpdated(int id) {
        GLog.d(TAG, "onUpdate(); id = " + id);
        int count = mWidgetUpdatedListeners.beginBroadcast();
        for (int i = 0; i < count; i++) {
            IWidgetUpdatedListener listener = mWidgetUpdatedListeners.getBroadcastItem(i);
            try {
                listener.onWidgetUpdated(id);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while notifying the widget is updated");
            }
        }
        mWidgetUpdatedListeners.finishBroadcast();
    }

    public void registerOnWidgetUpdatedListener(IWidgetUpdatedListener listener) {
        GLog.d(TAG, "registerOnWidgetUpdatedListener(); listener = " + listener);
        mWidgetUpdatedListeners.register(listener);
        GLog.d(TAG, "registerOnAccountInitializedListener RemoteCallbackList="
                + mWidgetUpdatedListeners.toString() + " list size=" + mWidgetUpdatedListeners.getRegisteredCallbackCount());
    }

    public void unregisterOnWidgetUpdatedListener(IWidgetUpdatedListener listener) {
        GLog.d(TAG, "unregisterOnWidgetUpdatedListener(); listener = " + listener);
        mWidgetUpdatedListeners.unregister(listener);
        GLog.d(TAG, "unregisterOnWidgetUpdatedListener RemoteCallbackList="
                + mWidgetUpdatedListeners.toString() + " list size=" + mWidgetUpdatedListeners.getRegisteredCallbackCount());
    }
}

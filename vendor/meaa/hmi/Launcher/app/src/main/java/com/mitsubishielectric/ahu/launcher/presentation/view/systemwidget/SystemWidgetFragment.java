/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.systemwidget;

import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.presentation.LauncherApp;
import com.mitsubishielectric.ahu.launcher.presentation.di.DependencyProvider;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class SystemWidgetFragment extends Fragment {
    public static final String KEY_EXTRA_SYSTEM_WIDGET_ID = "key_extra_system_widget_id";
    private static final String TAG = SystemWidgetFragment.class.getSimpleName();
    private int mSystemWidgetId;
    private AppWidgetManager mAppWidgetManager;
    private AppWidgetHost mAppWidgetHost;
    private LauncherServiceProxy mLauncherServiceProxy;
    private SystemWidgetUpdatedListenerWrapper mSystemWidgetUpdatedListener;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onCreate()");
        super.onCreate(savedInstanceState);
        mSystemWidgetId = getArguments().getInt(KEY_EXTRA_SYSTEM_WIDGET_ID);
        DependencyProvider dependencyProvider = ((LauncherApp) getContext()
                .getApplicationContext()).getDependencyProvider();
        mAppWidgetManager = dependencyProvider.getAppWidgetManager();
        mAppWidgetHost = dependencyProvider.getAppWidgetHostProvider().get();
        mLauncherServiceProxy = dependencyProvider.getLauncherServiceProxyProvider().get();
        mSystemWidgetUpdatedListener
                = dependencyProvider.getSystemWidgetUpdatedListenerWrapperProvider().get();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onCreateView()");
        return inflater.inflate(R.layout.fragment_system_widget, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onViewCreated()");
        super.onViewCreated(view, savedInstanceState);
        initializeWidgetUpdatedListener();
        addWidgetView(view);
    }

    private void initializeWidgetUpdatedListener() {
        GLog.d(TAG, "initializeWidgetUpdatedListener()");
        mSystemWidgetUpdatedListener.setListener(id -> {
            GLog.d(TAG, "onWidgetUpdated(); id = " + id);
            View view = getView();
            if (mSystemWidgetId == id && view != null) {
                addWidgetView(view);
            }
        });
        mLauncherServiceProxy.registerOnWidgetUpdatedListener(mSystemWidgetUpdatedListener);
    }

    private void addWidgetView(View view) {
        GLog.d(TAG, "addWidgetView()");
        AppWidgetProviderInfo appWidgetInfo = mAppWidgetManager.getAppWidgetInfo(mSystemWidgetId);
        AppWidgetHostView appWidgetHostView = mAppWidgetHost.createView(getContext(),
                mSystemWidgetId, appWidgetInfo);
        appWidgetHostView.setPaddingRelative(0, 0, 0, 0);
        ((ViewGroup) view).removeAllViews();
        ((ViewGroup) view).addView(appWidgetHostView);
    }

    @Override
    public void onDestroyView() {
        GLog.d(TAG, "onDestroyView()");
        super.onDestroyView();
        mSystemWidgetUpdatedListener.destroy();
        mLauncherServiceProxy.unregisterOnWidgetUpdatedListener(mSystemWidgetUpdatedListener);
    }
}

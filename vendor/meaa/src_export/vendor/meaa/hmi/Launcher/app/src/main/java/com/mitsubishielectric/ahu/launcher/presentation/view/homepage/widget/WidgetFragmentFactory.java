/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget;

import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragmentWrapper;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.WidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.AppWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.SystemWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.WidgetType;
import com.mitsubishielectric.ahu.launcher.presentation.view.addwidget.FragmentAddWidget;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.MeaaFragmentUtils;
import com.mitsubishielectric.ahu.launcher.presentation.view.systemwidget.SystemWidgetFragment;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 18.05.20
 */
public class WidgetFragmentFactory {
    private static final String TAG = WidgetFragmentFactory.class.getSimpleName();
    private final List<WidgetType> mWidgetTypes;
    private final AppWidgetTypeDataResolver mAppWidgetTypeDataResolver;

    public WidgetFragmentFactory(WidgetTypeRepository widgetTypeRepository,
                                 AppWidgetTypeDataResolver appWidgetTypeDataResolver) {
        mWidgetTypes = widgetTypeRepository.getWidgetTypes();
        mAppWidgetTypeDataResolver = appWidgetTypeDataResolver;
    }

    @NonNull
    public Fragment getFragment(Context context, Widget widget) {
        String canonicalName = null;
        Bundle arguments = null;

        if (widget instanceof AppWidget) {
            for (WidgetType widgetType : mWidgetTypes) {
                String widgetTypeName = widgetType.getName();
                String type = widget.getType();
                if (widgetTypeName.equals(type)) {
                    AppWidgetTypeDataResolver.Data data =
                            mAppWidgetTypeDataResolver.resolve(widgetTypeName);
                    canonicalName = data.getClassName();
                    arguments = data.getBundle();
                    GLog.d(TAG, "getFragment(); widgetTypeName = " + widgetTypeName +
                            " canonicalName = " + canonicalName + " arguments = " + arguments);
                    break;
                }
            }
        }
        if (widget instanceof SystemWidget) {
            canonicalName = SystemWidgetFragment.class.getCanonicalName();
            arguments = new Bundle();
            int systemId = ((SystemWidget) widget).getSystemId();
            arguments.putInt(SystemWidgetFragment.KEY_EXTRA_SYSTEM_WIDGET_ID, systemId);
        }

        Fragment fragment = null;
        if (canonicalName != null) {
            GLog.d(TAG, "getFragmentForName() canonicalName " + canonicalName + " args=" + arguments);
            String packageName = getPackageNameFromCanonicalName(context, canonicalName);

            if (MeaaFragmentUtils.isMeaaFragment(context, canonicalName)) {
                fragment = MeaaFragmentWrapper.newInstance(canonicalName, packageName, null);
            } else {
                fragment = Fragment.instantiate(context, canonicalName, arguments);
            }
        }

        if (fragment == null) {
            fragment = new FragmentAddWidget();
        }
        GLog.d(TAG, "getFragment(); widget = " + widget
                + "; className = " + fragment.getClass().getSimpleName());
        return fragment;
    }

    private String getPackageNameFromCanonicalName(Context context, String canonicalName) {
        if (canonicalName.contains(context.getPackageName())) {
            return context.getPackageName();
        }

        return canonicalName.substring(
                0,
                canonicalName.length() - canonicalName.split(
                        Pattern.quote("."))[canonicalName.split(Pattern.quote("."))
                        .length - 1].length() - ".".length()
        );
    }
}

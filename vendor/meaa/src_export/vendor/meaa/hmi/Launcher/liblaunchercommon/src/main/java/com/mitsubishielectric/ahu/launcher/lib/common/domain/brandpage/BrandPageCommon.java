/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage;

import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.os.Bundle;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.shortcutcategory.ShortcutCategoryRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.data.widget.WidgetTypeRepository;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam.widgetparam.ShortcutWidgetParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam.widgetparam.WidgetParams;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.ShortcutCategory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.ShortcutWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetName;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.WidgetType;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutModeManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static com.mitsubishielectric.ahu.hmi.common.constants.HmiConstants.KEY_DEFINED_SHORTCUT_NAME;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class BrandPageCommon {

    private static final String TAG = BrandPageCommon.class.getSimpleName();

    private final Installed2ndPartyBrandPageWidgetsFilter mInstalled2ndPartyBrandPageWidgetsFilter;
    private final AvailableAppsRepository mAvailableAppsRepository;
    private final ShortcutCategoryRepository mShortcutCategoryRepository;
    private final WidgetTypeRepository mWidgetTypeRepository;
    private final PageFactory mPageFactory;
    private final WidgetFactory mWidgetFactory;
    private final AppWidgetHost mAppWidgetHost;
    private final AppWidgetManager mAppWidgetManager;

    public BrandPageCommon(Installed2ndPartyBrandPageWidgetsFilter installed2ndPartyBrandPageWidgetsFilter,
                           AvailableAppsRepository availableAppsRepository,
                           ShortcutCategoryRepository shortcutCategoryRepository,
                           WidgetTypeRepository widgetTypeRepository,
                           PageFactory pageFactory,
                           WidgetFactory widgetFactory,
                           AppWidgetHost appWidgetHost,
                           AppWidgetManager appWidgetManager) {
        mInstalled2ndPartyBrandPageWidgetsFilter = installed2ndPartyBrandPageWidgetsFilter;
        mAvailableAppsRepository = availableAppsRepository;
        mShortcutCategoryRepository = shortcutCategoryRepository;
        mWidgetTypeRepository = widgetTypeRepository;
        mPageFactory = pageFactory;
        mWidgetFactory = widgetFactory;
        mAppWidgetHost = appWidgetHost;
        mAppWidgetManager = appWidgetManager;
    }

    public Page createPage(final PageLayoutType layoutType,
                           final WidgetParams[] widgetParamsArray) {
        String logString = String.format(Locale.US, "createPage(%s, %s)",
                layoutType, Arrays.toString(widgetParamsArray));
        GLog.d(TAG, logString);

        Page page = mPageFactory.create(layoutType);
        createWidgets(layoutType.getWidgetSizes(), widgetParamsArray)
                .forEach(page::insertWidget);
        return page;
    }

    private List<Widget> createWidgets(final List<WidgetSize> widgetSizes,
                                       final WidgetParams[] widgetParamsArray) {
        String logString = String.format(Locale.US, "createWidgets(%s, %s)",
                widgetSizes, Arrays.toString(widgetParamsArray));
        GLog.d(TAG, logString);

        List<Widget> defaultBrandPageWidgets = createAllBrandPageWidgets(widgetSizes, widgetParamsArray);
        return mInstalled2ndPartyBrandPageWidgetsFilter.filter(defaultBrandPageWidgets);
    }

    private List<Widget> createAllBrandPageWidgets(final List<WidgetSize> widgetSizes,
                                                   final WidgetParams[] widgetParamsArray) {
        String logString = String.format(Locale.US, "createAllBrandPageWidgets(%s, %s)",
                widgetSizes, Arrays.toString(widgetParamsArray));
        GLog.d(TAG, logString);

        List<Widget> widgets = new ArrayList<>();
        List<WidgetType> allWidgetTypes = mWidgetTypeRepository.getWidgetTypes();
        List<ShortcutCategory> shortcutCategories =
                mShortcutCategoryRepository.loadShortcutCategories();
        for (int position = 0; position < widgetParamsArray.length; position++) {
            WidgetParams widgetParams = widgetParamsArray[position];
            Optional<WidgetType> widgetTypeOptional = filterWidgetType(allWidgetTypes,
                    widgetParams);
            if (widgetTypeOptional.isPresent()) {
                Widget widget = createWidget(widgetSizes, position, widgetTypeOptional.get());
                Widget result = addShortcutsIfNeeded(widget, widgetParams, shortcutCategories);
                widgets.add(result);
            }
        }
        return widgets;
    }

    private Optional<WidgetType> filterWidgetType(final List<WidgetType> allWidgetTypes,
                                                  final WidgetParams widgetParams) {
        String logString = String.format(Locale.US, "filterWidgetType(%s, %s)",
                allWidgetTypes, widgetParams.getDefinedWidgetName());
        GLog.d(TAG, logString);

        DefinedWidgetName definedWidgetName = widgetParams.getDefinedWidgetName();
        return allWidgetTypes.stream()
                .filter(widgetType -> widgetType.getName().contains(definedWidgetName.getName()))
                .findFirst();
    }

    private Widget createWidget(final List<WidgetSize> widgetSizes,
                                int position,
                                final WidgetType widgetType) {
        String logString = String.format(Locale.US, "createWidget(%s, %s)",
                position, widgetType.getName());
        GLog.d(TAG, logString);

        WidgetSize size = widgetSizes.get(position);
        return mWidgetFactory.create(position, size, widgetType);
    }

    private Widget addShortcutsIfNeeded(final Widget widget, final WidgetParams widgetParams,
                                        final List<ShortcutCategory> shortcutCategories) {
        String logString = String.format(Locale.US, "addShortcutsIfNeeded(%s, %s, %s)",
                widget.getType(), widgetParams.getDefinedWidgetName(), shortcutCategories);
        GLog.d(TAG, logString);

        if (widget instanceof ShortcutWidget && widgetParams instanceof ShortcutWidgetParams) {
            ShortcutWidget shortcutWidget = ((ShortcutWidget) widget);
            ShortcutWidgetParams shortcutWidgetParams = ((ShortcutWidgetParams) widgetParams);

            List<Shortcut> shortcuts = new ArrayList<>();

            List<String> installedAppsNames = mAvailableAppsRepository.getInstalledAppsNames();
            Arrays.stream(shortcutWidgetParams.getDefinedShortcutTypes())
                    .filter(definedShortcutType ->
                            installedAppsNames
                                    .stream()
                                    .anyMatch(installedAppName ->
                                            definedShortcutType.getUniqueName().equals(installedAppName)))
                    .forEach(definedShortcutType -> shortcutCategories.stream()
                            .filter(shortcutCategory ->
                                    definedShortcutType.getCategoryName().equals(shortcutCategory.getName()))
                            .findFirst()
                            .ifPresent(shortcutCategory -> {
                                int shortcutId = mAppWidgetHost.allocateAppWidgetId();
                                ComponentName componentName = shortcutCategory.getComponentName();

                                Bundle bundle = new Bundle();
                                bundle.putBoolean(ShortcutModeManager.EXTRA_SHORTCUT_EDIT_MODE, false);
                                bundle.putString(KEY_DEFINED_SHORTCUT_NAME, definedShortcutType.getUniqueName());

                                boolean shortcutWasBind = mAppWidgetManager
                                        .bindAppWidgetIdIfAllowed(shortcutId, componentName, bundle);
                                if (shortcutWasBind) {
                                    Shortcut shortcut = new Shortcut(shortcutId, shortcuts.size(), bundle);
                                    shortcut.setNeedToUpdateBundle(true);
                                    shortcuts.add(shortcut);
                                }
                            }));
            shortcutWidget.setShortcuts(shortcuts);
            if (shortcuts.isEmpty()) {
                return mWidgetFactory.createEmptyWidget(widget.getId(), widget.getWidgetIndex(), widget.getWidgetSize());
            }
        }

        return widget;
    }
}

/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.data.page;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.data.shortcut.ShortcutMapper;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.ShortcutWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.SystemWidget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 01.05.20
 */
public final class PageMapper {
    private static final String TAG = PageMapper.class.getSimpleName();
    private static final String KEY_PAGE_ID = "page_id";
    private static final String KEY_PAGE_LAYOUT_TYPE = "page_layout_type";
    private static final String KEY_PAGE_WIDGETS = "page_widgets";

    private static final String KEY_WIDGET_ID = "widget_id";
    private static final String KEY_WIDGET_INDEX = "widget_index";
    private static final String KEY_WIDGET_SIZE = "widget_size";
    private static final String KEY_WIDGET_TYPE = "widget_type";
    private static final String KEY_WIDGET_SHORTCUTS = "widget_shortcuts";
    private static final String KEY_WIDGET_SYSTEM_ID = "system_id";
    private static final String KEY_WIDGET_SYSTEM_SUPPORTED_SIZE = "supported_size";
    private final ShortcutMapper mShortcutMapper;
    private final PageFactory mPageFactory;
    private final WidgetFactory mWidgetFactory;

    public PageMapper(ShortcutMapper shortcutMapper, PageFactory pageFactory,
               WidgetFactory widgetFactory) {
        mShortcutMapper = shortcutMapper;
        mPageFactory = pageFactory;
        mWidgetFactory = widgetFactory;
    }

    public final String toJson(List<Page> pages) throws JSONException {
        GLog.d(TAG, "toJson(): pages = " + pages.toString());
        JSONArray result = new JSONArray();
        for (Page page : pages) {
            JSONObject jsonPage = toJson(page);
            result.put(jsonPage);
        }

        return result.toString();
    }

    private JSONObject toJson(Page page) throws JSONException {
        GLog.d(TAG, "toJson(): page = " + page.toString());
        JSONObject result = new JSONObject();
        result.put(KEY_PAGE_ID, page.getId());
        result.put(KEY_PAGE_LAYOUT_TYPE, page.getLayoutType().getName());

        JSONArray widgets = new JSONArray();
        int widgetsCount = page.getLayoutType().getWidgetsCount();
        for (int widgetIndex = 0; widgetIndex < widgetsCount; widgetIndex++) {
            Widget widget = page.getWidget(widgetIndex);
            JSONObject jsonWidget = toJson(widget);
            widgets.put(jsonWidget);
        }
        result.put(KEY_PAGE_WIDGETS, widgets);

        return result;
    }

    private JSONObject toJson(Widget widget) throws JSONException {
        GLog.d(TAG, "toJson(): widget = " + widget.toString());
        JSONObject result = new JSONObject();
        result.put(KEY_WIDGET_ID, widget.getId());
        result.put(KEY_WIDGET_INDEX, widget.getWidgetIndex());
        result.put(KEY_WIDGET_SIZE, widget.getWidgetSize());
        result.put(KEY_WIDGET_TYPE, widget.getType());

        if (widget instanceof ShortcutWidget) {
            List<Shortcut> shortcuts = ((ShortcutWidget) widget).getShortcuts();
            String shortcutsJson = mShortcutMapper.toJSON(shortcuts);
            result.put(KEY_WIDGET_SHORTCUTS, shortcutsJson);
        }
        if (widget instanceof SystemWidget) {
            SystemWidget systemWidget = ((SystemWidget) widget);
            int systemId = systemWidget.getSystemId();
            result.put(KEY_WIDGET_SYSTEM_ID, systemId);
            List<WidgetSize> supportedSizes = systemWidget.getSupportedSizes();
            JSONArray supportedSizeJson = new JSONArray();
            supportedSizes.forEach(widgetSize -> supportedSizeJson.put(widgetSize.toString()));
            result.put(KEY_WIDGET_SYSTEM_SUPPORTED_SIZE, supportedSizeJson);
        }
        return result;
    }

    public final List<Page> fromJson(String jsonString) throws JSONException {
        GLog.d(TAG, "fromJSON()");
        JSONArray jsonArray = new JSONArray(jsonString);
        List<Page> result = new ArrayList<>();

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonPage = jsonArray.getJSONObject(i);
            Page page = getPage(jsonPage);
            result.add(page);
        }

        return result;
    }

    private Page getPage(JSONObject json) throws JSONException {
        GLog.d(TAG, "getPage()");
        String pageId = json.getString(KEY_PAGE_ID);
        String layoutTypeString = json.getString(KEY_PAGE_LAYOUT_TYPE);
        PageLayoutType pageLayoutType = PageLayoutType.create(layoutTypeString);
        Page result = mPageFactory.create(pageId, pageLayoutType);

        JSONArray jsonWidgets = json.getJSONArray(KEY_PAGE_WIDGETS);
        for (int i = 0; i < jsonWidgets.length(); i++) {
            JSONObject jsonWidget = jsonWidgets.getJSONObject(i);
            Widget widget = getWidget(jsonWidget);
            result.insertWidget(widget);
        }

        return result;
    }

    private Widget getWidget(JSONObject json) throws JSONException {
        GLog.d(TAG, "getWidget()");
        String widgetId = json.getString(KEY_WIDGET_ID);
        int widgetIndex = json.getInt(KEY_WIDGET_INDEX);
        String sizeString = json.optString(KEY_WIDGET_SIZE, WidgetSize.H50_W50.toString());
        String typeString = json.optString(KEY_WIDGET_TYPE, DefinedWidgetType.ADD_WIDGET.toString());
        WidgetSize widgetSize = WidgetSize.valueOf(sizeString);

        Widget widget;
        if (typeString.equals(DefinedWidgetType.ADD_WIDGET.toString())) {
            widget = mWidgetFactory.createEmptyWidget(widgetId, widgetIndex, widgetSize);
        } else if (typeString.equals(DefinedWidgetType.SHORTCUTS.toString())) {
            ShortcutWidget shortcutWidget = mWidgetFactory.createShortcutWidget(widgetId,
                    widgetIndex, widgetSize);
            String shortcutsJson = json.getString(KEY_WIDGET_SHORTCUTS);
            List<Shortcut> shortcuts = mShortcutMapper.fromJSON(shortcutsJson);
            shortcutWidget.setShortcuts(shortcuts);
            widget = shortcutWidget;
        } else if (json.has(KEY_WIDGET_SYSTEM_ID)) {
            int systemId = json.getInt(KEY_WIDGET_SYSTEM_ID);
            JSONArray supportedSizeJson = json.getJSONArray(KEY_WIDGET_SYSTEM_SUPPORTED_SIZE);
            List<WidgetSize> supportedSizes = new ArrayList<>();
            for (int i = 0; i < supportedSizeJson.length(); i++) {
                String supportedSizeString = supportedSizeJson.getString(i);
                supportedSizes.add(WidgetSize.valueOf(supportedSizeString));
            }
            widget = mWidgetFactory.createSystemWidget(widgetId, widgetIndex, widgetSize,
                    typeString, systemId, supportedSizes);
        } else {
            widget = mWidgetFactory.createAppWidget(widgetId, widgetIndex, widgetSize, typeString);
        }
        return widget;
    }
}

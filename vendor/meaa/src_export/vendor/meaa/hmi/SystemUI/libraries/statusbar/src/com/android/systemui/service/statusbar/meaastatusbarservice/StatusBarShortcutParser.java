/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import androidx.annotation.XmlRes;
import android.text.TextUtils;
import android.util.Xml;

import com.android.systemui.R;
import com.android.systemui.service.statusbar.model.Extra;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.android.systemui.service.statusbar.utils.Utils;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.ArrayList;

import static com.android.systemui.service.statusbar.utils.Utils.DEFAULT_RES_ID;

final class StatusBarShortcutParser {
    private static final String TAG = StatusBarShortcutParser.class.getSimpleName();
    private static final String STATUS_BAR_SHORTCUT_TAG = "shortcut";

    private StatusBarShortcutParser() {
    }

    static ArrayList<StatusBarShortcut> parseStatusBarShortcuts(Context context,
                                                                @XmlRes int shortcutsXmlRes) {
        final ArrayList<StatusBarShortcut> result = new ArrayList<>();

        int eventType;
        try (XmlResourceParser parser = context.getResources().getXml(shortcutsXmlRes)) {

            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true);
            parser.next();
            eventType = parser.getEventType();

            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_DOCUMENT) {
                    GLog.i(TAG, "Start of document");
                } else if (eventType == XmlPullParser.START_TAG) {
                    String tagName = parser.getName();
                    GLog.i(TAG, "Start tag: " + tagName);

                    if (tagName.equals(STATUS_BAR_SHORTCUT_TAG)) {
                        GLog.i(TAG, "attributes count = " + parser.getAttributeCount());
                        TypedArray typedArray = null;
                        try {
                            typedArray = context.obtainStyledAttributes(Xml.asAttributeSet(parser),
                                    R.styleable.ExpandedStatusShortcut);
                            final String title = typedArray.getString(
                                    R.styleable.ExpandedStatusShortcut_title);
                            final int titleResId = typedArray.getResourceId(
                                    R.styleable.ExpandedStatusShortcut_title, DEFAULT_RES_ID);
                            final int resId = typedArray.getResourceId(
                                    R.styleable.ExpandedStatusShortcut_image_src, DEFAULT_RES_ID);
                            final int favoriteResId = typedArray.getResourceId(
                                    R.styleable.ExpandedStatusShortcut_favorite_image_src, DEFAULT_RES_ID);
                            final String packageName = typedArray.getString(
                                    R.styleable.ExpandedStatusShortcut_package_name);
                            final String uniqueId = typedArray.getString(
                                    R.styleable.ExpandedStatusShortcut_uniqueId);

                            final int featureId = typedArray.getInt(
                                    R.styleable.ExpandedStatusShortcut_featureId, StatusBarShortcut.NO_FEATURE_ID);

                            final String extraKey = typedArray.getString(
                                    R.styleable.ExpandedStatusShortcut_extraKey);

                            final int extraValue = typedArray.getInt(
                                    R.styleable.ExpandedStatusShortcut_extraValue, 0);

                            final String proxiConfiguration = typedArray.getString(
                                    R.styleable.ExpandedStatusShortcut_proxiConfiguration);

                            final boolean clickable = typedArray.getBoolean(R.styleable.ExpandedStatusShortcut_clickable, true);
                            final boolean enabled = typedArray.getBoolean(R.styleable.ExpandedStatusShortcut_enabled, true);

                            if (!TextUtils.isEmpty(packageName)) {
                                String iconResName = Utils.getResourceNameById(
                                        context, context.getPackageName(), resId);
                                String favoriteIconResName = Utils.getResourceNameById(
                                        context, context.getPackageName(), favoriteResId);

                                if (Utils.isTempShortcutPackage(packageName, context)) {
                                    // WA for temperature shortcut package to set different icons in statusbar and statusbar drawer
                                    iconResName = "";
                                    favoriteIconResName = "";
                                }

                                String titleResName = Utils.getResName(context, titleResId);
                                StatusBarShortcut statusBarShortcut = new StatusBarShortcut(
                                        uniqueId, title, titleResName, packageName,
                                        context.getPackageName(), iconResName, favoriteIconResName,
                                        false, featureId);
                                statusBarShortcut.setClickable(clickable);
                                statusBarShortcut.setEnabled(enabled);
                                if (extraKey != null) {
                                    statusBarShortcut.setExtra(new Extra(extraKey, extraValue));
                                }
                                if (proxiConfiguration != null) {
                                    statusBarShortcut.setProxiConfiguration(proxiConfiguration);
                                }
                                result.add(statusBarShortcut);
                            } else {
                                GLog.d(TAG, "Shortcut " + title + " is ignored," +
                                        " because package is missing");
                            }
                        } finally {
                            if (typedArray != null) typedArray.recycle();
                        }
                    }

                } else if (eventType == XmlPullParser.END_TAG) {
                    GLog.i(TAG, "END_TAG, " + parser.getName());
                }
                eventType = parser.next();
            }
        } catch (Resources.NotFoundException | IOException | XmlPullParserException e) {
            GLog.w(TAG, "Failed to parse StatusBar shortcuts xml", e);
        }
        return result;
    }
}

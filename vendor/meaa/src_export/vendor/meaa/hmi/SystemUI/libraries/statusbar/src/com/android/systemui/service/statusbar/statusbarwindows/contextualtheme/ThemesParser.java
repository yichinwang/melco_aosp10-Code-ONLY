/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.statusbarwindows.contextualtheme;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.util.Xml;

import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
final class ThemesParser {

    private static final String LOG_TAG = ThemesParser.class.getSimpleName();
    private static final String ATTR_TAG = "theme";

    private ThemesParser() {
    }

    /**
     * Loads the contextual themes from config file
     *
     * @param context {@link Context}
     * @return list of contextual themes
     */
    public static List<ContextualTheme> initThemes(Context context) {
        ArrayList<ContextualTheme> result = new ArrayList<>();

        int eventType;
        try (XmlResourceParser parser = context.getResources().getXml(R.xml.contextual_themes)) {

            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true);
            parser.next();
            eventType = parser.getEventType();

            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_DOCUMENT) {
                    GLog.i(LOG_TAG, "Start of document");
                } else if (eventType == XmlPullParser.START_TAG) {
                    String tagName = parser.getName();
                    GLog.d(LOG_TAG, "Start tag: " + tagName);

                    if (tagName.equals(ATTR_TAG)) {
                        GLog.i(LOG_TAG, "attributes count = " + parser.getAttributeCount());
                        TypedArray typedArray = null;
                        try {
                            typedArray = context.obtainStyledAttributes(
                                    Xml.asAttributeSet(parser), R.styleable.ContextualTheme);

                            ContextualTheme contextualTheme = new ContextualTheme(
                                    typedArray.getString(R.styleable.ContextualTheme_shortName),
                                    typedArray.getResourceId(R.styleable.ContextualTheme_filename, -1),
                                    typedArray.getString(R.styleable.ContextualTheme_date),
                                    typedArray.getInt(R.styleable.ContextualTheme_type, ContextualTheme.TYPE_NORTH)
                            );
                            result.add(contextualTheme);

                        } finally {
                            if (typedArray != null) typedArray.recycle();
                        }
                    }

                } else if (eventType == XmlPullParser.END_TAG) {
                    GLog.d(LOG_TAG, "END_TAG, " + parser.getName());
                }
                eventType = parser.next();
            }
        } catch (Resources.NotFoundException | IOException | XmlPullParserException e) {
            GLog.w(LOG_TAG, "Failed to parse ContextualTheme xml", e);
        }
        GLog.i(LOG_TAG, "themes=" + result.size());
        return result;
    }
}

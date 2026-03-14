/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import androidx.annotation.XmlRes;
import android.util.Pair;
import android.util.Xml;

import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 */
@SuppressWarnings("unchecked")
class StatusBarSlotsParser {
    private static final String STATUS_BAR_SLOT_TAG = "slot";
    private static final String TAG = StatusBarSlotsParser.class.getSimpleName();

    private StatusBarSlotsParser() {
    }

    static List<Pair<String, StatusBarSlot>> parseStatusBarSlots(Context context,
                                                          @XmlRes int slotsXmlRes) {
        final List<Pair<String, StatusBarSlot>> result = new ArrayList<>();

        int eventType;
        try (XmlResourceParser parser = context.getResources().getXml(slotsXmlRes)) {

            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true);
            parser.next();
            eventType = parser.getEventType();

            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_DOCUMENT) {
                    GLog.i(TAG, "Start of document");
                } else if (eventType == XmlPullParser.START_TAG) {
                    String tagName = parser.getName();
                    GLog.i(TAG, "Start tag: " + tagName);

                    if (tagName.equals(STATUS_BAR_SLOT_TAG)) {
                        GLog.i(TAG, "attributes count = " + parser.getAttributeCount());
                        TypedArray typedArray = null;
                        try {
                            typedArray = context.obtainStyledAttributes(
                                    Xml.asAttributeSet(parser), R.styleable.StatusBarSlot);
                            final String name = typedArray.getString(
                                    R.styleable.StatusBarSlot_name);
                            final int w = typedArray.getDimensionPixelSize(
                                    R.styleable.StatusBarSlot_width, 0);
                            final int h = typedArray.getDimensionPixelSize(
                                    R.styleable.StatusBarSlot_height, 0);
                            final int start = typedArray.getDimensionPixelSize(
                                    R.styleable.StatusBarSlot_marginStart, 0);
                            final int end = typedArray.getDimensionPixelSize(
                                    R.styleable.StatusBarSlot_marginEnd, 0);

                            StatusBarSlot statusBarSlot = new StatusBarSlot(w, h,  start, end);
                            result.add(new Pair(name, statusBarSlot));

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
            GLog.w(TAG, "Failed to parse StatusBar slots xml");
        }
        return result;
    }
}
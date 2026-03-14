/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.utils;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;

import com.android.systemui.service.navigationbar.apps.model.NavBarItem;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import androidx.annotation.XmlRes;
import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Artur Menchenko (amenchenko@globallogic.com) on 07.06.18.
 *
 */
public final class NavBarItemsParser {

    private static final String LOG_TAG = NavBarItemsParser.class.getSimpleName();
    private static final String NAVBARITEM_TAG = "navbaritem";

    private NavBarItemsParser() {}

    public static List<NavBarItem> parseNavBarItems(Context context, @XmlRes int navBarItemsResArray) {
        ArrayList<NavBarItem> result = new ArrayList<>();

        int eventType;
        try (XmlResourceParser parser = context.getResources().getXml(navBarItemsResArray)) {

            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true);
            parser.next();
            eventType = parser.getEventType();

            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_DOCUMENT) {
                    GLog.i(LOG_TAG, "Start of document");
                } else if (eventType == XmlPullParser.START_TAG) {
                    String tagName = parser.getName();
                    GLog.w(LOG_TAG, "Start tag: " + tagName);
                    if (tagName.equals(NAVBARITEM_TAG)) {
                        //navbaritem_style
                        TypedArray typedArray = context.obtainStyledAttributes(Xml.asAttributeSet(parser), hmi.common.resources.R.styleable.navbaritem_style);

                        final String navBarId = typedArray.getString(hmi.common.resources.R.styleable.navbaritem_style_id);
                        final int navBarNameId = typedArray.getResourceId(hmi.common.resources.R.styleable.navbaritem_style_name, 0);
                        final int navBarImageRes = typedArray.getResourceId(hmi.common.resources.R.styleable.navbaritem_style_imageRes, 0);
                        final String navBarAction = typedArray.getString(hmi.common.resources.R.styleable.navbaritem_style_action);
                        final boolean navBarItemVisibility = typedArray.getBoolean(hmi.common.resources.R.styleable.navbaritem_style_visibility, true);
                        final int featureId = typedArray.getInt(hmi.common.resources.R.styleable.navbaritem_style_featureId, NavBarItem.NO_FEATURE);
                        final String intentAction = typedArray.getString(hmi.common.resources.R.styleable.navbaritem_style_intentAction);
                        final String intentExtra = typedArray.getString(hmi.common.resources.R.styleable.navbaritem_style_intentExtra);
                        NavBarItem.Extra extra = null;
                        if (intentExtra != null) {
                            String[] extraArray = intentExtra.split("\\|");
                            extra = new NavBarItem.Extra(extraArray[0], extraArray[1]);
                        }

                        final NavBarItem navBarItem = new NavBarItem(navBarId, navBarNameId,
                                navBarImageRes, navBarAction, navBarItemVisibility, featureId,
                                intentAction, extra);

                        if (navBarItem.isVisible()) result.add(navBarItem);
                    }

                } else if (eventType == XmlPullParser.END_TAG) {
                    GLog.w(LOG_TAG, "END_TAG, " + parser.getName());
                }
                eventType = parser.next();
            }
        } catch (Resources.NotFoundException | IOException | XmlPullParserException e) {
            GLog.w(LOG_TAG, "Failed to parse NavBar items xml");
        }

        GLog.w(LOG_TAG, "result " + result);
        return result;
    }
}

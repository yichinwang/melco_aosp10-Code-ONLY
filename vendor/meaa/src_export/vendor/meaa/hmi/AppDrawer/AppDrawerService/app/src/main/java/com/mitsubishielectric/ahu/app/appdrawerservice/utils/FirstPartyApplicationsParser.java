/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.utils;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import androidx.annotation.XmlRes;
import android.util.Xml;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by artur.menchenko@globallogic.com on 18/08/20.
 */
public final class FirstPartyApplicationsParser {

    private static final String LOG_TAG = FirstPartyApplicationsParser.class.getSimpleName();
    private static final String ITEM_TAG = "application";

    private FirstPartyApplicationsParser() {}

    public static List<R1LApplication> parseItems(Context context, @XmlRes int itemsResArray) {
        ArrayList<R1LApplication> result = new ArrayList<>();

        int eventType;
        try (XmlResourceParser parser = context.getResources().getXml(itemsResArray)) {

            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true);
            parser.next();
            eventType = parser.getEventType();

            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (Utils.isDebug(LOG_TAG) && eventType == XmlPullParser.START_DOCUMENT) {
                    GLog.d(LOG_TAG, "Start of document");
                } else if (eventType == XmlPullParser.START_TAG) {
                    String tagName = parser.getName();
                    if (Utils.isDebug(LOG_TAG)) {
                        GLog.d(LOG_TAG, "Start tag: " + tagName);
                    }
                    if (tagName.equals(ITEM_TAG)) {
                        TypedArray typedArray = context.obtainStyledAttributes(
                                Xml.asAttributeSet(parser),
                                hmi.common.resources.R.styleable.application_style);

                        final String appPackage = typedArray.getString(
                                hmi.common.resources.R.styleable.application_style_appPackageName);
                        final String appName = typedArray.getString(
                                hmi.common.resources.R.styleable.application_style_appName);
                        final String appImageRes = typedArray.getString(
                                hmi.common.resources.R.styleable.application_style_appImageRes);
                        final String appShortName = typedArray.getString(
                                hmi.common.resources.R.styleable.application_style_appShortName);
                        final boolean appIsAvailable = typedArray.getBoolean(
                                hmi.common.resources.R.styleable.application_style_appIsAvailable, true);
                        final int featureId = typedArray.getInt(
                                hmi.common.resources.R.styleable.application_style_appFeatureId, -1);
                        final String appNotificationRes = typedArray.getString(
                                hmi.common.resources.R.styleable.application_style_appNotificationRes);
                        typedArray.recycle();

                        R1LApplication application = new R1LApplication(appPackage, appPackage);
                        application.setLabel(
                                R1LApplication.loadLabel(context, application, appName));
                        application.setShortLabel(
                                R1LApplication.loadLabel(context, application, appShortName));
                        if (appImageRes != null) {
                            application.setImageRes(appImageRes);
                            application.setImageNotificationRes(appNotificationRes);
                        }
                        application.setAvailable(appIsAvailable);
                        application.setFeatureId(featureId);
                        result.add(application);
                    }

                } else if (eventType == XmlPullParser.END_TAG && Utils.isDebug(LOG_TAG)) {
                    GLog.d(LOG_TAG, "END_TAG, " + parser.getName());
                }
                eventType = parser.next();
            }
        } catch (Resources.NotFoundException | IOException | XmlPullParserException e) {
            GLog.w(LOG_TAG, "Failed to parse items xml");
        }

        return result;
    }
}

/**
 * @file       TestDataParser.java
 * @brief      Class to parse xml data into TestData object.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Vivek Mampilly.
 */

package com.mitsubishielectric.ahu.app.alexaadaptertestapplication.utils;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.util.Xml;

import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.R;
import com.mitsubishielectric.ahu.app.alexaadaptertestapplication.common.TestData;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public final class TestDataParser {

    private static final String LOG_TAG = TestDataParser.class.getSimpleName();
    private static final String ITEM_TAG = "TestData";
    private static final int XML_RES_ID_API = R.xml.test_data_api;
    private static final int XML_RES_ID_OP = R.xml.test_data_operations;

    private TestDataParser() {}

    /**
     * @brief  Method to start xml parsing.
     * @param  context : context object.
     * @return returns list of TestData.
     */
    public static List<TestData> parseItems(Context context) {
        ArrayList<TestData> result = new ArrayList<>();
        result.addAll(parseItems(context, XML_RES_ID_API));
        result.addAll(parseItems(context, XML_RES_ID_OP));
        return result;
    }

    /**
     * @brief  Method to parse xml files.
     * @param  context : context object.
     * @param  xmlRes : xml file resource id.
     * @return returns list of TestData.
     */
    public static List<TestData> parseItems(Context context, int xmlRes) {
        ArrayList<TestData> result = new ArrayList<>();

        int eventType;
        try (XmlResourceParser parser = context.getResources().getXml(xmlRes)) {

            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true);
            parser.next();
            eventType = parser.getEventType();

            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_DOCUMENT) {
                    //AlexaAdapterLog.log(LOG_TAG, "Start of document");
                } else if (eventType == XmlPullParser.START_TAG) {
                    String tagName = parser.getName();
                    //AlexaAdapterLog.log(LOG_TAG, "Start tag: " + tagName);
                    if (tagName.equals(ITEM_TAG)) {
                        TypedArray typedArray = context.obtainStyledAttributes(
                                Xml.asAttributeSet(parser),
                                R.styleable.test_api_style);

                        final int itemId = typedArray.getInt(
                                R.styleable.test_api_style_itemId, -1);
                        final int itemParentId = typedArray.getInt(
                                R.styleable.test_api_style_itemParentId, -1);
                        final String itemName = typedArray.getString(
                                R.styleable.test_api_style_itemName);
                        final int itemType = typedArray.getInt(
                               R.styleable.test_api_style_itemViewType, -1);
                        final String apiType = typedArray.getString(
                                R.styleable.test_api_style_apiType);
                        typedArray.recycle();

                        TestData testData = new TestData(itemId, itemParentId, itemName, itemType, apiType);
                        result.add(testData);
                    }

                } else if (eventType == XmlPullParser.END_TAG) {
                    //AlexaAdapterLog.log(LOG_TAG, "END_TAG, " + parser.getName());
                }
                eventType = parser.next();
            }
        } catch (Resources.NotFoundException | IOException | XmlPullParserException e) {
            //AlexaAdapterLog.log(LOG_TAG, "Failed to parse items xml");
        }
        return result;
    }

    /**
     * @brief  Method to start phone xml parsing.
     * @param  context : context object.
     * @return returns list of TestData.
     */
    public static List<TestData> parsePhoneItems(Context context) {
        ArrayList<TestData> result = new ArrayList<>();
        result.addAll(parseItems(context, R.xml.test_data_phone_api));
        result.addAll(parseItems(context, R.xml.test_data_phone_operations));
        return result;
    }
}

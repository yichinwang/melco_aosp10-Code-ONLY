/**
 * @file LicenseHtmlGeneratorFromXml.java
 * @brief The utility class that generate a license html string from xml files..
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import android.text.TextUtils;
import android.util.Log;
import android.util.Xml;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

/**
 * The utility class that generate a license html string from xml files.
 */
class LicenseHtmlGeneratorFromXml {
    /**
     * Variable to hold default Tags.
     */
    private static final String TAG = "LicenseHtmlGeneratorFromXml";
    private static final String TAG_ROOT = "licenses";
    private static final String TAG_FILE_NAME = "file-name";
    private static final String TAG_FILE_CONTENT = "file-content";
    private static final String ATTR_CONTENT_ID = "contentId";
    private static final Pattern XML_ENTITY_REGEX = Pattern.compile("&(#?)([^;]+);");

    /**
     * Variable to hold html String.
     */
    private static StringBuilder sHtmlString = new StringBuilder();

    /**
     * Variable to hold xml files.
     */
    private final List<File> mXmlFiles;

    /*
     * A map from a file name to a content id.
     */
    private final Map<String, String> mFileNameToContentIdMap = new HashMap();

    /*
     * A map from a content id.
     */
    private final Map<String, String> mContentIdToFileContentMap = new HashMap();

    /**
     * Class to store content is and filename.
     */
    static class ContentIdAndFileNames {
        final String mContentId;
        final List<String> mFileNameList = new ArrayList();

        ContentIdAndFileNames(String contentId) {
            mContentId = contentId;
        }
    }

    /**
     * @brief Constructor of LicenseHtmlGeneratorFromXml class.
     */
    private LicenseHtmlGeneratorFromXml(List<File> xmlFiles) {
        if (xmlFiles != null) {
            mXmlFiles = new ArrayList<>(xmlFiles);
        } else {
            mXmlFiles = null;
        }
    }

    /**
     * @param xmlFiles : xml file.
     * @return xml files : List File.
     * @brief Method to generate Html string.
     */
    public static boolean generateHtml(List<File> xmlFiles) {
        LicenseHtmlGeneratorFromXml genertor = new LicenseHtmlGeneratorFromXml(xmlFiles);
        return genertor.generateHtml();
    }

    /**
     * @return boolean : status.
     * @brief Method to read files and generate Html string.
     */
    private boolean generateHtml() {
        Boolean result;
        for (File xmlFile : mXmlFiles) {
            parse(xmlFile);
        }

        if (mFileNameToContentIdMap.isEmpty() || mContentIdToFileContentMap.isEmpty()) {
            result = false;
        } else {
            try {
                generateHtml(mFileNameToContentIdMap, mContentIdToFileContentMap);
                result = true;
            } catch (SecurityException e) {
                result = false;
                TraceLog.exceptionLog("generateHtml", e);
            }
        }
        return result;
    }

    /**
     * @param fileNameToContentIdMap    : fileNameToContentIdMap.
     * @param contentIdToFileContentMap : contentIdToFileContentMap.
     * @brief Method to generate html string.
     */
    static void generateHtml(Map<String, String> fileNameToContentIdMap,
                             Map<String, String> contentIdToFileContentMap) {
        List<String> fileNameList = new ArrayList();
        fileNameList.addAll(fileNameToContentIdMap.keySet());
        Collections.sort(fileNameList);
        sHtmlString.delete(0, sHtmlString.length());
        //sHtmlString.append(HTML_HEAD_STRING);

        int count = 0;
        Map<String, Integer> contentIdToOrderMap = new HashMap();
        List<ContentIdAndFileNames> contentIdAndFileNamesList = new ArrayList();

        // Prints all the file list with a link to its license file content.
        for (String fileName : fileNameList) {
            String contentId = fileNameToContentIdMap.get(fileName);
            // Assigns an id to a newly referred license file content.
            if (!contentIdToOrderMap.containsKey(contentId)) {
                contentIdToOrderMap.put(contentId, count);

                // An index in contentIdAndFileNamesList is the order of each element.
                contentIdAndFileNamesList.add(new ContentIdAndFileNames(contentId));
                count++;
            }
            int id = contentIdToOrderMap.get(contentId);
            contentIdAndFileNamesList.get(id).mFileNameList.add(fileName);
            sHtmlString.append(fileName).append("\n");
        }

        count = 0;
        // Prints all contents of the license files in order of id.
        for (ContentIdAndFileNames contentIdAndFileNames : contentIdAndFileNamesList) {
            sHtmlString.append(unescapeXml(contentIdToFileContentMap.get(
                contentIdAndFileNames.mContentId))).append("\n");

            count++;
        }

        //sHtmlString.append(HTML_REAR_STRING);
    }

    /**
     * method to unescape XML string
     *
     * @param xml xml string
     * @return unescaped string
     */
    private static String unescapeXml(final String xml) {
        String returnVal = null;
        //Unfortunately, Matcher requires a StringBuffer instead of a StringBuilder
        if (xml != null) {
            StringBuffer unescapedOutput = new StringBuffer(xml.length());
            Matcher matcher = XML_ENTITY_REGEX.matcher(xml);
            Map<String, String> builtinEntities = null;
            String entity;
            String hashmark;
            String ent;
            int code;
            while (matcher.find()) {
                ent = matcher.group(2);
                hashmark = matcher.group(1);
                if ((hashmark != null) && (hashmark.length() > 0)) {
                    code = Integer.parseInt(ent);
                    entity = Character.toString((char) code);
                } else {
                    //must be a non-numerical entity
                    if (builtinEntities == null) {
                        builtinEntities = buildBuiltinXmlEntityMap();
                    }
                    entity = builtinEntities.get(ent);
                    if (entity == null) {
                        //not a known entity - ignore it
                        entity = "&" + ent + ';';
                    }
                }
                matcher.appendReplacement(unescapedOutput, entity);
            }
            matcher.appendTail(unescapedOutput);
            returnVal = unescapedOutput.toString();
        }
        return returnVal;
    }

    /**
     * build escape characters for xml
     *
     * @return map of escape strings
     */
    private static Map<String, String> buildBuiltinXmlEntityMap() {
        Map<String, String> entities = new HashMap<String, String>(10);
        entities.put("lt", "<");
        entities.put("gt", ">");
        entities.put("amp", "&");
        entities.put("apos", "'");
        entities.put("quot", "\"");
        return entities;
    }

    /**
     * @return string : html string.
     * @brief Method to get Html string.
     */
    public static String getHtml() {
        return sHtmlString.toString();
    }

    /**
     * @param xmlFile : xml file.
     * @brief Method to parse xml files.
     */
    private void parse(File xmlFile) {
        if (xmlFile == null || !xmlFile.exists() || xmlFile.length() == 0) {
            return;
        }
        InputStreamReader in;
        try {
            if (xmlFile.getName().endsWith(".gz")) {
                in = new InputStreamReader(new GZIPInputStream(new FileInputStream(xmlFile)),
                    "UTF-8");
            } else {
                in = new InputStreamReader(new FileInputStream(xmlFile), "UTF-8");
            }
            parse(in, mFileNameToContentIdMap, mContentIdToFileContentMap);
            in.close();
        } catch (XmlPullParserException | IOException e) {
            Log.e(TAG, "Failed to parse " + xmlFile, e);
        }
    }

    /**
     * @param outFileNameToContentIdMap    : outFileNameToContentIdMap.
     * @param outContentIdToFileContentMap : outContentIdToFileContentMap.
     * @brief Parses an input stream and fills a map from a file name to a content id for its license
    and a map from a content id to a license file content.
     */
    static void parse(InputStreamReader in, Map<String, String> outFileNameToContentIdMap,
                      Map<String, String> outContentIdToFileContentMap)
        throws XmlPullParserException, IOException {
        Map<String, String> fileNameToContentIdMap = new HashMap<String, String>();
        Map<String, String> contentIdToFileContentMap = new HashMap<String, String>();

        XmlPullParser parser = Xml.newPullParser();
        parser.setInput(in);
        parser.nextTag();

        parser.require(XmlPullParser.START_TAG, "", TAG_ROOT);

        int state = parser.getEventType();
        while (state != XmlPullParser.END_DOCUMENT) {
            if (state == XmlPullParser.START_TAG) {
                if (TAG_FILE_NAME.equals(parser.getName())) {
                    String contentId = parser.getAttributeValue("", ATTR_CONTENT_ID);
                    if (!TextUtils.isEmpty(contentId)) {
                        String fileName = readText(parser).trim();
                        if (!TextUtils.isEmpty(fileName)) {
                            fileNameToContentIdMap.put(fileName, contentId);
                        }
                    }
                } else if (TAG_FILE_CONTENT.equals(parser.getName())) {
                    String contentId = parser.getAttributeValue("", ATTR_CONTENT_ID);
                    if (!TextUtils.isEmpty(contentId) && !outContentIdToFileContentMap.containsKey(contentId)
                        && !contentIdToFileContentMap.containsKey(contentId)) {
                        String fileContent = readText(parser);
                        if (!TextUtils.isEmpty(fileContent)) {
                            contentIdToFileContentMap.put(contentId, fileContent);
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "Unknown File Tag");
                }
            }
            state = parser.next();
        }
        outFileNameToContentIdMap.putAll(fileNameToContentIdMap);
        outContentIdToFileContentMap.putAll(contentIdToFileContentMap);
    }

    /**
     * @param parser : XmlPullParser.
     * @return string : parsed text
     * @brief Method to generate html string.
     */
    private static String readText(XmlPullParser parser)
        throws IOException, XmlPullParserException {
        StringBuilder result = new StringBuilder();
        int state = parser.next();
        while (state == XmlPullParser.TEXT) {
            result.append(parser.getText());
            state = parser.next();
        }
        return result.toString();
    }
}

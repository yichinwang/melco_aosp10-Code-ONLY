/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.xml;

import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Release notes simple XML parser. Non extendable. Runs on main thread due to extra
 * small size of XML document
 *
 * Sample usage:
 *
 *     ReleaseNotesXMLParser xmlParser = new ReleaseNotesXMLParser();
 *     InputStream is = new ByteArrayInputStream(StandardCharsets.UTF_8.encode(serverResponse).array());
 *     try {
 *          xmlParser.parse(is);
 *     } catch (XmlPullParserException e) {
 *
 *     } catch (IOException e) {
 *
 *     }
 *
 * Release notes example:
 *
 * <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
 * <releaseNotes>
 *     <softwarePackageRelease>Software Package Release</softwarePackageRelease>
 *
 *     <releaseNote>
 *     <componentName>SW component for the IVI</componentName>
 *     <componentVersion>MHD7A9.MA2005082335jenk</componentVersion>
 *     <whatsNew>Оновлення безпеки</whatsNew>
 *     <componentVersionDescription>description text</componentVersionDescription>
 *     <RN>Update vehicle-info to fix #1</RN>
 *     </releaseNote>
 *
 *     <releaseNote>
 *     <componentName>Second SW component for the IVI</componentName>
 *     <componentVersion>Second MHD7A9.MA2005082335jenk</componentVersion>
 *     <whatsNew>Что новенького?</whatsNew>
 *     <componentVersionDescription>Second description text</componentVersionDescription>
 *     <RN>Second Update vehicle-info to fix #1</RN>
 *     </releaseNote>
 *
 * </releaseNotes>
 */
public class ReleaseNotesXMLParser {
    private static final String ns = null;

    public ReleaseNotes parse(InputStream in) throws XmlPullParserException, IOException {
        try {
            XmlPullParser parser = Xml.newPullParser();
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
            parser.setInput(in, null);
            parser.nextTag();
            return readReleaseNotes(parser);
        } finally {
            in.close();
        }
    }

    private ReleaseNotes readReleaseNotes(XmlPullParser parser) throws XmlPullParserException, IOException {
        // List of <releaseNote> entries
        List<ReleaseNote> releaseNotes = new ArrayList();
        String softwarePackageRelease = "";
        parser.require(XmlPullParser.START_TAG, ns, "releaseNotes");
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.getEventType() != XmlPullParser.START_TAG) {
                continue;
            }
            String name = parser.getName();
            // Starts by looking for the required tags
            if (name.equals("softwarePackageRelease")) {
                softwarePackageRelease = readSoftwarePackageRelease(parser);
            } else if (name.equals("releaseNote")) {
                releaseNotes.add(readReleaseNoteEntry(parser));
            } else{
                skip(parser);
            }
        }
        return new ReleaseNotes(softwarePackageRelease, releaseNotes);
    }

    // Parses the contents of an 'releaseNote' entry. If it encounters a componentVersion, whatsNew,
    // componentVersionDescription, or RN tag, hands them off
    // to their respective "read" methods for processing. Otherwise, skips the tag.
    private ReleaseNote readReleaseNoteEntry(XmlPullParser parser) throws XmlPullParserException, IOException {
        parser.require(XmlPullParser.START_TAG, ns, "releaseNote");
        String componentVersion = "";
        String whatsNew = "";
        String componentVersionDescription = "";
        String rn = "";
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.getEventType() != XmlPullParser.START_TAG) {
                continue;
            }
            String name = parser.getName();
            if (name.equals("componentVersion")) {
                componentVersion = readText(parser);
            } else if (name.equals("whatsNew")) {
                whatsNew = readText(parser);
            } else if (name.equals("componentVersionDescription")) {
                componentVersionDescription = readText(parser);
            } else if (name.equals("RN")) {
                rn = readText(parser);
            } else {
                skip(parser);
            }
        }
        return new ReleaseNote(componentVersion, whatsNew, componentVersionDescription, rn);
    }

    // Processes softwarePackageRelease tag
    private String readSoftwarePackageRelease(XmlPullParser parser) throws IOException, XmlPullParserException {
        parser.require(XmlPullParser.START_TAG, ns, "softwarePackageRelease");
        String title = readText(parser);
        parser.require(XmlPullParser.END_TAG, ns, "softwarePackageRelease");
        return title;
    }

    // Read text of tags
    private String readText(XmlPullParser parser) throws IOException, XmlPullParserException {
        String result = "";
        if (parser.next() == XmlPullParser.TEXT) {
            result = parser.getText();
            parser.nextTag();
        }
        return result;
    }

    private void skip(XmlPullParser parser) throws XmlPullParserException, IOException {
        if (parser.getEventType() != XmlPullParser.START_TAG) {
            throw new IllegalStateException();
        }
        int depth = 1;
        while (depth != 0) {
            switch (parser.next()) {
                case XmlPullParser.END_TAG:
                    depth--;
                    break;
                case XmlPullParser.START_TAG:
                    depth++;
                    break;
                default:
                    break;
            }
        }
    }
}

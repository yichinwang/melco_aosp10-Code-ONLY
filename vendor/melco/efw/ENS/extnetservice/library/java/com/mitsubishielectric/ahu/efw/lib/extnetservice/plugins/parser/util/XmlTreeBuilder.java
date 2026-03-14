package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.util;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import java.io.IOException;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

public final class XmlTreeBuilder {

    private static final Logger mLogger =
            new Logger(XmlTreeBuilder.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private Document mDocument;
    private Node mCurrentParent;
    private Node mPreviousParent;
    private XmlPullParser mParser;

    public XmlTreeBuilder(XmlPullParser parser) {
        mParser = parser;
        mDocument = initDocument();
    }

    private Document initDocument() {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        try {
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        } catch (ParserConfigurationException e) {
            mLogger.e(e.getMessage());
        }
        DocumentBuilder builder = null;
        try {
            builder = factory.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            mLogger.e("Parser config error", e);
        }
        Document document = null;
        if (builder != null) {
            document = builder.newDocument();
        }
        return document;
    }

    public Node buildDomTree() throws XmlPullParserException, IOException {
        mCurrentParent = null;
        mPreviousParent = null;
        int eventType = mParser.getEventType();
        while (eventType != XmlPullParser.END_DOCUMENT) {
            switch (eventType) {
                case XmlPullParser.START_TAG:
                    addTagToDocument(mParser);
                    break;
                case XmlPullParser.END_TAG:
                    if (mPreviousParent != null) {
                        mCurrentParent = mPreviousParent;
                        mPreviousParent = mCurrentParent.getParentNode();
                    }
                    break;
                case XmlPullParser.TEXT:
                    if (mCurrentParent != null) {
                        mCurrentParent.setTextContent(mParser.getText());
                    }
                    break;
                default:
                    break;
            }
            mParser.next();
            eventType = mParser.getEventType();
        }
        return mCurrentParent;
    }

    private void addTagToDocument(XmlPullParser parser) {
        Element tag = mDocument.createElement(parser.getName());
        if (mCurrentParent == null) {
            mCurrentParent = tag;
        } else {
            mCurrentParent.appendChild(tag);
        }
        for (int i = 0; i < parser.getAttributeCount(); i++) {
            tag.setAttribute(parser.getAttributeName(i), parser.getAttributeValue(i));
        }
        if (mCurrentParent.hasChildNodes()) {
            mPreviousParent = mCurrentParent;
            mCurrentParent = tag;
        }
    }
}

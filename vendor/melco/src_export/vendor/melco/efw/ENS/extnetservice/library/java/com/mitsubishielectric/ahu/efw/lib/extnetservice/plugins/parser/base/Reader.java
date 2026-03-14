/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base;

import android.annotation.Nullable;
import android.content.Context;
import android.content.res.XmlResourceParser;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.util.XmlTreeBuilder;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xmlpull.v1.XmlPullParserException;

/** Base entity for representation of XML document nodes data. */
public class Reader implements IReader {

    private static final Logger mLogger =
            new Logger(Reader.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    /** {@link Node} object that used for getting of needed data. */
    private final Node mNode;

    /**
     * Initialize instance with specified node.
     *
     * @param node {@link Node} object
     */
    protected Reader(@Nullable Node node) {
        if (node == null) {
            mLogger.e("Node can not be null");
            throw new IllegalArgumentException();
        } else {
            this.mNode = node;
        }
    }

    /**
     * Class constructor.
     *
     * @param ctx context for getting resource by id
     * @param id identifier of resource to read data from
     */
    public Reader(Context ctx, int id) {
        this(readConfigsFromResources(ctx, id));
    }

    /**
     * Class constructor.
     *
     * @param configurationFilePath path to XML configuration file in filesystem
     */
    public Reader(String configurationFilePath) {
        this(Utils.getRootDocumentNode(configurationFilePath));
    }

    /**
     * Gets name of the element or attribute, in any other cases returns null
     *
     * @return name of the node
     */
    @Override
    public String getName() {
        return mNode.getNodeName();
    }

    /**
     * {@link IReader#getTagValue(String)}
     *
     * @param tagName name of tag to find
     * @return first value from list of founded string tag values or empty string if not found
     */
    @Override
    public String getTagValue(String tagName) {
        List<String> tagValues = getTagValues(tagName);
        return tagValues.isEmpty() ? "" : tagValues.get(0);
    }

    /** {@link IReader#getTagValues(String)} */
    @Override
    public List<String> getTagValues(String tagName) {
        List<String> tagValues = new ArrayList<>();
        List<Node> tagNodes = findTargetNodes(mNode, tagName);
        for (Node tag : tagNodes) {
            if (!tag.hasChildNodes()) {
                tagValues.add(tag.getNodeValue());
            } else {
                tagValues.add(tag.getFirstChild().getNodeValue());
            }
        }
        return tagValues;
    }

    /** {@link IReader#getAttributeValue(String)} */
    @Override
    public String getAttributeValue(String attrName) {
        NamedNodeMap namedNodeMap;
        String result = "";
        Node element = null;
        namedNodeMap = mNode.getAttributes();
        if (namedNodeMap != null && attrName != null) {
            element = namedNodeMap.getNamedItem(attrName);
        }
        if (element != null) {
            result = element.getNodeValue();
        } else {
            mLogger.e("Failed to find attribute by name: " + attrName);
        }
        return result;
    }

    /**
     * {@link IReader#getChildElement(String)}
     *
     * @param childName name of child element to find
     * @return first {@link IReader} instance from list of founded elements or {@link
     *     IReader.NullReader} instance if not found
     */
    @Override
    public IReader getChildElement(String childName) {
        List<IReader> readers = getChildElements(childName);
        return readers.isEmpty() ? Constants.NULL_READER : readers.get(0);
    }

    /**
     * {@link IReader#getChildElements(String)}
     *
     * @param childName name of child element to find
     * @return list of found elements or empty list if not found
     */
    @Override
    public List<IReader> getChildElements(String childName) {
        List<IReader> result = new ArrayList<>();
        for (Node childNode : findTargetNodes(mNode, childName)) {
            result.add(new Reader(childNode));
        }
        return result;
    }

    /**
     * {@link IReader#getAllChildElements()}
     *
     * @return list of all child elements for current node or empty list if not found
     */
    @Override
    public List<IReader> getAllChildElements() {
        List<IReader> result = new ArrayList<>();
        NodeList children = mNode.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node n = children.item(i);
            if (!isWhitespaceNode(n)) {
                result.add(new Reader(n));
            }
        }
        return result;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    /**
     * Method for recursive finding of child nodes by name starting from specified parent node.
     *
     * @param topNode parent node to start child elements search
     * @param name name of node to find
     * @return list of appropriate {@link Node} objects or empty list if nodes not found
     */
    private List<Node> findTargetNodes(Node topNode, String name) {
        List<Node> result = new ArrayList<>();
        if (topNode.hasChildNodes() && name != null) {
            NodeList childNodes = topNode.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Node node = childNodes.item(i);
                if (name.equals(node.getNodeName())) {
                    result.add(node);
                }
            }
        }
        return result;
    }

    /**
     * Method for entire XML document parsing. Uses XmlPullParser.
     *
     * @param ctx context for getting resource by id
     * @param id identifier of resource to read data from
     * @return root node of document which contains plugin configuration or null if failed
     */
    private static Node readConfigsFromResources(Context ctx, int id) {
        XmlResourceParser xmlResourceParser = ctx.getResources().getXml(id);
        Node result = null;
        try {
            result = new XmlTreeBuilder(xmlResourceParser).buildDomTree();
        } catch (XmlPullParserException | IOException e) {
            mLogger.e("Failed to read DOM tree from parser", e);
        }
        return result;
    }

    private static boolean isWhitespaceNode(Node n) {
        if (n.getNodeType() == Node.TEXT_NODE) {
            String val = n.getNodeValue();
            return val.trim().length() == 0;
        } else {
            return false;
        }
    }
}

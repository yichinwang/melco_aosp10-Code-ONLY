/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base;

import java.util.Collections;
import java.util.List;

/**
 * Interface to get information about nodes of XML document, their tags, attributes and child
 * elements.
 */
public interface IReader {

    /**
     * Gets name of the element or attribute, in any other cases returns null
     *
     * @return name of the node
     */
    String getName();

    /**
     * Gets tag value by its name.
     *
     * @param tagName name of tag to find
     * @return appropriate string value of tag or empty string if tag is not found
     */
    String getTagValue(String tagName);

    /**
     * Gets list of tag values by name.
     *
     * @param tagName name of tags to find
     * @return list of appropriate string values or empty list if tags are not found
     */
    List<String> getTagValues(String tagName);

    /**
     * Gets attribute value by its name.
     *
     * @param attrName name of attribute to find
     * @return string value of attribute or empty string if attribute is not found
     */
    String getAttributeValue(String attrName);

    /**
     * Gets child element of node by its name.
     *
     * @param childName name of child element to find
     * @return appropriate {@link IReader} instance or <code>null</code> if child element is not
     *     found
     */
    IReader getChildElement(String childName);

    /**
     * Gets list of node's child elements by name.
     *
     * @param childName name of child element to find
     * @return list of {@link IReader} instances or empty list if child elements are not found
     */
    List<IReader> getChildElements(String childName);

    /**
     * Gets list of all child elements for current node. Elements order is the same as in the XML
     * document.
     *
     * @return list of all child elements for current node or empty list if not found
     */
    List<IReader> getAllChildElements();

    /**
     * Check for IReader tree node existence
     *
     * @return true if not exist, otherwise false
     */
    boolean isEmpty();

    /** Default implementation for empty reader */
    class NullReader implements IReader {

        @Override
        public String getName() {
            return "";
        }

        @Override
        public String getTagValue(String tagName) {
            return "";
        }

        @Override
        public List<String> getTagValues(String tagName) {
            return Collections.emptyList();
        }

        @Override
        public String getAttributeValue(String attrName) {
            return "";
        }

        @Override
        public IReader getChildElement(String childName) {
            return this;
        }

        @Override
        public List<IReader> getChildElements(String childName) {
            return Collections.emptyList();
        }

        @Override
        public List<IReader> getAllChildElements() {
            return Collections.emptyList();
        }

        @Override
        public boolean isEmpty() {
            return true;
        }
    }
}

/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.treexml;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class TreeXmlReplaceEventTest {
    private TreeXmlReplaceEvent uut;
    private final static String NODE_URI = "./DMAcc/callup/AppAddr/APPSRV/Addr";
    private final static String NODE_VALUE = "TestData";
    private final static String NODE_FORMAT = "chr";

    @Before
    public void setUp() throws Exception {
        uut = new TreeXmlReplaceEvent();
    }

    @Test
    public void getEventName() {
        assertNotNull(uut.getEventName());
    }

    @Test
    public void setNodeUri() {
        uut.setNodeUri(NODE_URI);
    }

    @Test
    public void setNodeValue() {
        uut.setNodeValue(NODE_VALUE);
    }

    @Test
    public void setNodeFormat() {
        uut.setNodeFormat(NODE_FORMAT);
    }

    @Test
    public void getNodeUri() {
        uut.setNodeUri(NODE_URI);
        try {
            assertNotNull(uut.getNodeUri());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void getNodeValue() {
        uut.setNodeValue(NODE_VALUE);
        try {
            assertNotNull(uut.getNodeValue());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void getNodeFormat() {
        uut.setNodeFormat(NODE_FORMAT);
        try {
            assertNotNull(uut.getNodeFormat());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
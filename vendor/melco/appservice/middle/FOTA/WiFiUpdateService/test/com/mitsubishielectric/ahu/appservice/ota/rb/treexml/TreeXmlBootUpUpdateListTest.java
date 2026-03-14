/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.treexml;

import org.junit.Test;

import static org.junit.Assert.*;

public class TreeXmlBootUpUpdateListTest {
    @Test
    public void getList() {
        assertNotNull(TreeXmlBootUpUpdateList.getList());
    }
}
package com.mitsubishielectric.ahu.appservice.ota.rb.treexml;

import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;

import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
public class TreeXmlHelperTest {
    private TreeXmlHelper uut;

    @Mock private SmmAdapter mockSmmAdapter;
    @Mock private TreeXmlReplaceEvent mockTreeXmlReplaceEvent;
    @Mock private List<TreeXmlReplaceEvent> mockList;

    @Before
    public void setUp() throws Exception {
        uut = new TreeXmlHelper(mockSmmAdapter);
    }

    @Test
    public void replaceTreeXmlNodes() {
        uut.replaceTreeXmlNode(mockTreeXmlReplaceEvent);
    }

    @Test
    public void replaceTreeXmlNode() {
        uut.replaceTreeXmlNode(mockTreeXmlReplaceEvent);
    }
}
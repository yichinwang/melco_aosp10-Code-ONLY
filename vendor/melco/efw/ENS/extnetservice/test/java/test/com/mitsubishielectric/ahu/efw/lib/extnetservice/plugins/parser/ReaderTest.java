package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import java.util.List;
import junit.framework.TestCase;

public class ReaderTest extends TestCase {

    private IReader mReader;
    private static final String XML_CONFIG_PATH = "test/res/policies/nativeifconfig.xml";

    public void testGetName() {
        String elem = "Revision";
        IReader rev = mReader.getChildElement(elem);
        assertEquals(elem, rev.getName());

        IReader notAvailable = mReader.getChildElement("NOT_AVAILABLE");
        assertEquals("", notAvailable.getName());
    }

    public void testGetTagValue() {
        assertFalse(mReader.getTagValue("Revision").isEmpty());
        assertEquals("", mReader.getTagValue("RandomTag"));
        assertEquals("", mReader.getTagValue(null));
    }

    public void testGetTagValues() {
        List<String> revisions = mReader.getTagValues("Revision");

        assertEquals(1, revisions.size());
        assertEquals("0", revisions.get(0));

        String tagName = "PureTag";
        List<String> pureTag = mReader.getTagValues(tagName);
        assertEquals(1, pureTag.size());
        assertNull(pureTag.get(0));
    }

    public void testGetAttributeValue() {
        List<IReader> networks = mReader.getChildElements("Network");

        assertEquals("USB_ETH", networks.get(0).getAttributeValue("name"));
        assertEquals("", networks.get(0).getAttributeValue("NoneAttr"));
        assertEquals("1000", networks.get(0).getAttributeValue("subtype"));

        assertEquals("ETHERNET", networks.get(1).getAttributeValue("name"));
        assertEquals("", networks.get(1).getAttributeValue("Random"));
        assertEquals("1179", networks.get(1).getAttributeValue("ven"));
    }

    public void testGetChildElement() {
        assertNotNull(mReader.getChildElement("Revision"));
        assertNotNull(mReader.getChildElement("Network"));
        assertEquals(mReader.getChildElement("RandomTag"), Constants.NULL_READER);
    }

    public void testGetChildElements() {
        assertEquals(0, mReader.getChildElements("RandomTag").size());
        assertEquals(1, mReader.getChildElements("Revision").size());
        assertEquals(3, mReader.getChildElements("Network").size());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mReader = new Reader(XML_CONFIG_PATH);
    }
}

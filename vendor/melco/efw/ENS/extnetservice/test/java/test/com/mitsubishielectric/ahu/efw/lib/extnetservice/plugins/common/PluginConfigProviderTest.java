/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static org.xmlpull.v1.XmlPullParser.END_DOCUMENT;
import static org.xmlpull.v1.XmlPullParser.END_TAG;
import static org.xmlpull.v1.XmlPullParser.START_DOCUMENT;
import static org.xmlpull.v1.XmlPullParser.START_TAG;
import static org.xmlpull.v1.XmlPullParser.TEXT;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.os.Build;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.xmlpull.v1.XmlPullParserException;

@RunWith(MockitoJUnitRunner.class)
public class PluginConfigProviderTest {

    @Mock private Context mContext;

    private PluginConfigProvider mConfigProvider;

    @Before
    public void setUp() throws XmlPullParserException {
        Resources resources = Mockito.mock(Resources.class);
        XmlResourceParser xmlResourceParser = Mockito.mock(XmlResourceParser.class);
        Mockito.when(mContext.getResources()).thenReturn(resources);
        Mockito.doReturn(xmlResourceParser).when(resources).getXml(Mockito.anyInt());
        Mockito.when(xmlResourceParser.getEventType())
                .thenReturn(START_DOCUMENT)
                .thenReturn(START_TAG)
                .thenReturn(START_TAG)
                .thenReturn(TEXT)
                .thenReturn(END_TAG)
                .thenReturn(END_TAG)
                .thenReturn(END_DOCUMENT);
        Mockito.when(xmlResourceParser.getName()).thenReturn("TAG1").thenReturn("TAG2");
        Mockito.when(xmlResourceParser.getAttributeCount()).thenReturn(0);
        Mockito.when(xmlResourceParser.getText()).thenReturn("tagValue");

        mConfigProvider = new PluginConfigProvider(mContext);
        Build.setBuildTypeDebug();
    }

    @After
    public void tearDown() {
        Build.setBuildTypeRelease();
    }

    @Test
    public void testGetConfigFromResources() {
        Build.setBuildTypeRelease();
        IReader pluginConf = mConfigProvider.getPluginConfig(42, null);
        Assert.assertNotNull(pluginConf);
        Assert.assertFalse(pluginConf.isEmpty());
        Assert.assertEquals(Constants.NULL_READER, pluginConf.getChildElement("randomTag"));
        Assert.assertEquals("tagValue", pluginConf.getTagValue("TAG2"));
    }

    @Test
    public void testGetConfigFromFilesystemPathIsNull() {
        IReader pluginConf = mConfigProvider.getPluginConfig(42, null);
        Assert.assertNotNull(pluginConf);
        Assert.assertFalse(pluginConf.isEmpty());
        Assert.assertEquals(Constants.NULL_READER, pluginConf.getChildElement("randomTag"));
        Assert.assertEquals("tagValue", pluginConf.getTagValue("TAG2"));
    }

    @Test
    public void testGetConfigFromFilesystemFileDoesNotExist() {
        IReader pluginConf = mConfigProvider.getPluginConfig(42, "randomFile.xml");
        Assert.assertNotNull(pluginConf);
        Assert.assertFalse(pluginConf.isEmpty());
        Assert.assertEquals(Constants.NULL_READER, pluginConf.getChildElement("randomTag"));
        Assert.assertEquals("tagValue", pluginConf.getTagValue("TAG2"));
    }

    @Test
    public void testGetConfigFromFilesystemCorrectly() {
        String path = "test/res/policies/nativeifconfig.xml";
        IReader pluginConf = mConfigProvider.getPluginConfig(42, path);
        Assert.assertNotNull(pluginConf);
        Assert.assertFalse(pluginConf.isEmpty());
        Assert.assertEquals(Constants.NULL_READER, pluginConf.getChildElement("randomTag"));
        Assert.assertEquals("0", pluginConf.getTagValue("Revision"));
    }
}

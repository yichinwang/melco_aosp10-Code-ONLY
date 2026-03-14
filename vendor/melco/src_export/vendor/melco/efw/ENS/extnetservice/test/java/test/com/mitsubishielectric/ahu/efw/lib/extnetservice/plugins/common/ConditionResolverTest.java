/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.ATTR_NAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_CONDITION;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.TAG_LINK;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.IReader;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.Reader;
import java.util.List;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ConditionResolverTest {

    private static final String CONFIG_PATH = "test/res/pluginlib/conditionstest.xml";

    @Mock private VehicleInformationProvider mProxiInfo;
    private ConditionResolver mCondResolver;
    private List<IReader> mEntities;

    @Before
    public void setUp() {
        IReader reader = new Reader(CONFIG_PATH);
        mEntities = reader.getChildElements(TAG_LINK);
        mCondResolver = new ConditionResolver(mProxiInfo, reader.getChildElements(TAG_CONDITION));
    }

    @Test
    public void testCarlineConditionSuccessful() {
        IReader link = getEntityByName("link1");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.getCurrentCarline()).thenReturn("r1l_mx");
        Assert.assertTrue(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testCarlineConditionWrongCarline() {
        IReader link = getEntityByName("link1");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.getCurrentCarline()).thenReturn("r1l_other");
        Assert.assertFalse(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testConditionDoesNotExist() {
        IReader link = getEntityByName("link2");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        Assert.assertTrue(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testConditionAttributeIsEmpty() {
        IReader link = getEntityByName("link3");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        Assert.assertTrue(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testMultipleRootConditions() {
        IReader link = getEntityByName("link4");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        Assert.assertFalse(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testWrongRootConditionExpression() {
        IReader link = getEntityByName("link5");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        Assert.assertFalse(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testConditionWithWrongInnerParamTag() {
        IReader link = getEntityByName("link6");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        Assert.assertFalse(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testComplexOrConditionSatisfiedByFirstInnerItem() {
        IReader link = getEntityByName("link7");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.getCurrentCarline()).thenReturn("r1l_mx");
        when(mProxiInfo.hasTcu("TBM_Present")).thenReturn(true);
        Assert.assertTrue(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testComplexOrConditionSatisfiedBySecondInnerItem() {
        IReader link = getEntityByName("link7");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.getCurrentCarline()).thenReturn("r1l_other");
        when(mProxiInfo.hasTcu("TBM_Present")).thenReturn(true);
        Assert.assertTrue(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testComplexOrConditionNotSatisfied() {
        IReader link = getEntityByName("link7");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.getCurrentCarline()).thenReturn("r1l_other");
        when(mProxiInfo.hasTcu("TBM_Present")).thenReturn(false);
        Assert.assertFalse(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testWrongTcuPresenceValue() {
        IReader link = getEntityByName("link8");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.hasTcu("TBM_Present")).thenReturn(true);
        Assert.assertFalse(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testAndConditionFirstParamFails() {
        IReader link = getEntityByName("link9");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.getCurrentCarline()).thenReturn("r1l_other");
        when(mProxiInfo.hasTcu("TBM_Present")).thenReturn(true);
        Assert.assertFalse(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testAndConditionSecondParamFails() {
        IReader link = getEntityByName("link9");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.getCurrentCarline()).thenReturn("r1l_mx");
        when(mProxiInfo.hasTcu("TBM_Present")).thenReturn(false);
        Assert.assertFalse(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testAndConditionBothParamsFail() {
        IReader link = getEntityByName("link9");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.getCurrentCarline()).thenReturn("r1l_other");
        when(mProxiInfo.hasTcu("TBM_Present")).thenReturn(false);
        Assert.assertFalse(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testAndConditionBothParamsSatisfied() {
        IReader link = getEntityByName("link9");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.getCurrentCarline()).thenReturn("r1l_mx");
        when(mProxiInfo.hasTcu("TBM_Present")).thenReturn(true);
        Assert.assertTrue(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testDebugOnlyNetworkConditionOnDev() {
        IReader link = getEntityByName("link10");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.isProductEnabled()).thenReturn(false);
        Assert.assertTrue(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testDebugOnlyNetworkConditionOnProd() {
        IReader link = getEntityByName("link10");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        when(mProxiInfo.isProductEnabled()).thenReturn(true);
        Assert.assertFalse(mCondResolver.isTopologyItemAllowed(link));
    }

    @Test
    public void testDebugAndProductionNetworkCondition() {
        IReader link = getEntityByName("link11");
        Assert.assertNotEquals(Constants.NULL_READER, link);
        Assert.assertTrue(mCondResolver.isTopologyItemAllowed(link));
    }

    private IReader getEntityByName(String name) {
        return mEntities.stream()
                .filter(e -> name.equals(e.getAttributeValue(ATTR_NAME)))
                .findFirst()
                .orElse(Constants.NULL_READER);
    }
}

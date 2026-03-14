package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.net.LinkAddress;
import android.net.NetworkUtils;
import android.os.Parcel;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import junit.framework.TestCase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({NetworkUtils.class})
public class LinkPropertiesTest extends TestCase {
    private android.net.LinkProperties mLinkProperties = null;

    public void testRouteType() {
        int typeValue = -1;
        LinkProperties.RouteType[] types = LinkProperties.RouteType.values();
        for (LinkProperties.RouteType type : types) {
            typeValue = type.getInt();
        }
        assertEquals(LinkProperties.RouteType.THROW.getInt(), typeValue);
    }

    public void testLinkPropertiesConstructor() {
        LinkProperties testLinkProperties = new LinkProperties();
        assertNotNull(Whitebox.getInternalState(testLinkProperties, "mLinkProperties"));
        assertEquals(LinkProperties.INVALID_NETID, testLinkProperties.getNetID());
        assertFalse(testLinkProperties.getAutoConfiguration());
    }

    public void testLinkPropertiesCopyConstructor() {
        LinkProperties testLinkProperties = new LinkProperties();
        int netIdValue = 42;
        testLinkProperties.setAutoConfiguration(true);
        testLinkProperties.setNetID(netIdValue);
        android.net.LinkProperties linkProperties =
                Whitebox.getInternalState(testLinkProperties, "mLinkProperties");
        LinkProperties copiedTestLinkProperties = new LinkProperties(testLinkProperties);
        assertNotNull(Whitebox.getInternalState(copiedTestLinkProperties, "mLinkProperties"));
        assertNotSame(
                Whitebox.getInternalState(copiedTestLinkProperties, "mLinkProperties"),
                linkProperties);
        assertEquals(netIdValue, testLinkProperties.getNetID());
        assertTrue(testLinkProperties.getAutoConfiguration());
    }

    public void testLinkPropertiesSetGetAutoConfiguration() {
        LinkProperties testLinkProperties = new LinkProperties();
        testLinkProperties.setAutoConfiguration(true);
        assertTrue(testLinkProperties.getAutoConfiguration());
        testLinkProperties.setAutoConfiguration(false);
        assertFalse(testLinkProperties.getAutoConfiguration());
    }

    public void testLinkPropertiesSetGetNetID() {
        LinkProperties testLinkProperties = new LinkProperties();
        int netIdValue = 42;
        testLinkProperties.setNetID(netIdValue);
        assertEquals(netIdValue, testLinkProperties.getNetID());
    }

    public void testLinkPropertiesSetGetInterfaceName() {
        LinkProperties testLinkProperties = new LinkProperties();
        String iFaceName = "eth0";
        testLinkProperties.setInterfaceName(iFaceName);
        assertEquals(iFaceName, testLinkProperties.getInterfaceName());
    }

    public void testLinkPropertiesInterfaceNameNullIfNotSet() {
        LinkProperties testLinkProperties = new LinkProperties();
        assertNull(testLinkProperties.getInterfaceName());
    }

    public void testAddLinkAddress() {
        LinkProperties testLinkProperties = new LinkProperties();
        LinkAddress testLinkAddress = new LinkAddress("0.0.0.0");
        android.net.LinkProperties linkPropertiesMock = mock(android.net.LinkProperties.class);
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", linkPropertiesMock);
        testLinkProperties.addLinkAddress(testLinkAddress);
        verify(linkPropertiesMock, times(1)).addLinkAddress(testLinkAddress);
    }

    public void testRemoveLinkAddress() {
        LinkProperties testLinkProperties = new LinkProperties();
        LinkAddress testLinkAddress = new LinkAddress("0.0.0.0");
        android.net.LinkProperties linkPropertiesMock = mock(android.net.LinkProperties.class);
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", linkPropertiesMock);
        testLinkProperties.removeLinkAddress(testLinkAddress);
        verify(linkPropertiesMock, times(1)).removeLinkAddress(testLinkAddress);
    }

    public void testGetLinkAddressesIsNotNull() {
        LinkProperties testLinkProperties = new LinkProperties();
        LinkAddress testLinkAddress = new LinkAddress("0.0.0.0");
        assertTrue(testLinkProperties.addLinkAddress(testLinkAddress));
        List<LinkAddress> returnedList = testLinkProperties.getLinkAddresses();
        assertNotNull(returnedList);
        assertEquals(1, returnedList.size());
    }

    public void testGetLinkAddressesIsNull() {
        LinkProperties testLinkProperties = new LinkProperties();
        List<LinkAddress> returnedList = testLinkProperties.getLinkAddresses();
        assertNotNull(returnedList);
        assertEquals(0, returnedList.size());
    }

    public void testGetLinkAddresses() {
        LinkProperties testLinkProperties = new LinkProperties();
        LinkAddress testLinkAddress = new LinkAddress("0.0.0.0");
        android.net.LinkProperties linkPropertiesMock = mock(android.net.LinkProperties.class);
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", linkPropertiesMock);
        testLinkProperties.getLinkAddresses();
        verify(linkPropertiesMock, times(1)).getLinkAddresses();
    }

    public void testSetLinkAddresses() {
        LinkProperties testLinkProperties = new LinkProperties();
        LinkAddress testLinkAddress = new LinkAddress("0.0.0.0");
        android.net.LinkProperties linkPropertiesMock = mock(android.net.LinkProperties.class);
        ArrayList<LinkAddress> sentList = new ArrayList<>();
        sentList.add(testLinkAddress);
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", linkPropertiesMock);
        testLinkProperties.setLinkAddresses(sentList);
        verify(linkPropertiesMock, times(1)).setLinkAddresses(sentList);
    }

    public void testAddDnsServer() {
        LinkProperties testLinkProperties = new LinkProperties();
        InetAddress dnsServer = mock(InetAddress.class);
        android.net.LinkProperties linkPropertiesMock = mock(android.net.LinkProperties.class);
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", linkPropertiesMock);
        testLinkProperties.addDnsServer(dnsServer);
        verify(linkPropertiesMock, times(1)).addDnsServer(dnsServer);
    }

    public void testRemoveDnsServer() {
        LinkProperties testLinkProperties = new LinkProperties();
        InetAddress dnsServer = mock(InetAddress.class);
        android.net.LinkProperties linkPropertiesMock = mock(android.net.LinkProperties.class);
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", linkPropertiesMock);
        testLinkProperties.removeDnsServer(dnsServer);
        verify(linkPropertiesMock, times(1)).removeDnsServer(dnsServer);
    }

    public void testSetDnsServers() {
        LinkProperties testLinkProperties = new LinkProperties();
        InetAddress dnsServer = mock(InetAddress.class);
        android.net.LinkProperties linkPropertiesMock = mock(android.net.LinkProperties.class);
        ArrayList<InetAddress> testArray = new ArrayList<>();
        testArray.add(dnsServer);
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", linkPropertiesMock);
        testLinkProperties.setDnsServers(testArray);
        verify(linkPropertiesMock, times(1)).setDnsServers(testArray);
    }

    public void testGetDnsServers() {
        LinkProperties testLinkProperties = new LinkProperties();
        android.net.LinkProperties linkPropertiesMock = mock(android.net.LinkProperties.class);
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", linkPropertiesMock);
        assertNotNull(testLinkProperties.getDnsServers());
        verify(linkPropertiesMock, times(1)).getDnsServers();
    }

    public void testSetDomains() {
        LinkProperties testLinkProperties = new LinkProperties();
        android.net.LinkProperties linkPropertiesMock = mock(android.net.LinkProperties.class);
        String testDomains = "Domains";
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", linkPropertiesMock);
        testLinkProperties.setDomains(testDomains);
        verify(linkPropertiesMock, times(1)).setDomains(testDomains);
    }

    public void testGetDomains() {
        LinkProperties testLinkProperties = new LinkProperties();
        android.net.LinkProperties linkPropertiesMock = mock(android.net.LinkProperties.class);
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", linkPropertiesMock);
        testLinkProperties.getDomains();
        verify(linkPropertiesMock, times(1)).getDomains();
    }

    public void testParcel() {
        Parcel parcel = mock(Parcel.class);
        LinkProperties properties = new LinkProperties();
        properties.writeToParcel(parcel, 0);

        doReturn(1).doReturn(0).when(parcel).readInt();

        LinkProperties.CREATOR.createFromParcel(parcel);

        properties.setAutoConfiguration(true);
        properties.writeToParcel(parcel, 0);
        LinkProperties.CREATOR.createFromParcel(parcel);
    }

    public void testArrayCreator() {
        assertEquals(11, LinkProperties.CREATOR.newArray(11).length);
    }

    public void testConstructorFromAndroidProperties() {
        android.net.LinkProperties properties = new android.net.LinkProperties();
        LinkProperties linkProperties = new LinkProperties(properties);
        assertEquals(properties, linkProperties.getSystemRepresentation());
    }

    public void testDescribeContent() {
        assertEquals(0, new LinkProperties().describeContents());
    }

    public void testGetRoutes() {
        assertEquals(new LinkedList(), new LinkProperties().getRoutes());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        boolean autoConfiguration = false;
        int netId = LinkProperties.INVALID_NETID;
        mLinkProperties = new android.net.LinkProperties();
    }

    @Override
    protected void tearDown() throws Exception {
        mLinkProperties = null;
        super.tearDown();
    }

    @Test
    public void testAddRoute() {
        LinkProperties testLinkProperties = spy(new LinkProperties());

        android.net.LinkProperties androidLinkProperties = mock(android.net.LinkProperties.class);
        Whitebox.setInternalState(testLinkProperties, "mLinkProperties", androidLinkProperties);
        when(androidLinkProperties.addRoute(any())).thenReturn(true);

        assertTrue(
                testLinkProperties.addRoute(
                        "192.168.0.1/24",
                        Inet4Address.getLoopbackAddress(),
                        null,
                        LinkProperties.RouteType.UNICAST));
    }
}

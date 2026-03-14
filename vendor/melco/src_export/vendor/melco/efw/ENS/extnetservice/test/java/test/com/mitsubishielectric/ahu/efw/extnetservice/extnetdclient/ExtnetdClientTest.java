package com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.net.IConnectivityManager;
import android.net.InterfaceConfiguration;
import android.net.LinkAddress;
import android.net.NetworkState;
import android.net.NetworkUtils;
import android.os.IBinder;
import android.os.INetworkManagementService;
import android.os.RemoteException;
import android.os.ServiceManager;
import com.mitsubishielectric.ahu.efw.extnetservice.Properties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ILinkPropertiesCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.FileUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.LinkedList;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    ServiceManager.class,
    CppClient.class,
    System.class,
    NetworkUtils.class,
    FileUtils.class
})
public class ExtnetdClientTest {

    public static final String PATH_TO_CHAT = "/vendor/odm/bin/chat";
    public static final String MAC_ADDRESS = "EC:FA:03:00:87:11";
    public static final String MAC_ADDRESS_WRONG = "EC:FA:03:00:87:12";
    public static final String IFNAME = "eth0";
    public static final Integer MTU_WRONG = 1500;
    public static final Integer MTU = 1380;

    private ExtnetdClient client;

    @Rule public TemporaryFolder mTmpFolder = new TemporaryFolder();

    @Before
    public void setUpConfigs() {
        IBinder binder = mock(IBinder.class);
        mockStatic(ServiceManager.class);
        when(ServiceManager.getService(anyString())).thenReturn(binder);
        client = spy(new ExtnetdClient());

        mockStatic(System.class);
        mockStatic(CppClient.class);
    }

    @Test
    public void testExecRet() {
        Class<?> enumElement;
        try {
            enumElement =
                    Class.forName(
                            "com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExecRet");
            Object[] enumElements = enumElement.getEnumConstants();

            for (Object obj : enumElements) {
                System.out.println(obj);
            }
            assertEquals(3, enumElements.length);
            assertEquals(0, enumElements[0]);
            assertEquals(-1, enumElements[1]);
            assertEquals(-2, enumElements[2]);

            assertEquals("OK", enumElements[0].toString());
            assertEquals("EXEC_ERROR", enumElements[1].toString());
            assertEquals("PIPE_ERROR", enumElements[2].toString());
        } catch (ClassNotFoundException e) {
            // expected exception
        }
    }

    @Test
    public void testAddRoute() throws RemoteException {
        LinuxRoute route = new LinuxRoute("", "", "nonnull", "", "", "", "");

        TestCallback callback = new TestCallback();

        client.addRoute(null, null);
        client.addRoute(route, null);
        client.addRoute(route, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(1);
        client.addRoute(route, callback);
        assertTrue(callback.wasCalled());
        assertEquals(2, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        IResultCallback cb = mock(IResultCallback.class);
        doThrow(RemoteException.class).when(cb).onFinish(anyInt(), any());
        client.addRoute(route, cb);
        verify(cb, times(1)).onFinish(ResultCode.RC_ERROR.getCode(), "");
    }

    @Test
    public void testRemoveRoute() throws RemoteException {
        LinuxRoute route = new LinuxRoute("", "", "nonnull", "", "", "", "");

        TestCallback callback = new TestCallback();

        client.removeRoute(null, null);
        client.removeRoute(route, null);
        client.removeRoute(route, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(1);
        client.removeRoute(route, callback);
        assertTrue(callback.wasCalled());
        assertEquals(2, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testAddIpRule() throws RemoteException {
        LinuxIpRule rule = new LinuxIpRule("", "192.168.1.1", "local");

        TestCallback callback = new TestCallback();

        client.addIpRule(null, null);
        client.addIpRule(rule, null);
        client.addIpRule(rule, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(1);
        client.addIpRule(rule, callback);
        assertTrue(callback.wasCalled());
        assertEquals(2, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        IResultCallback cb = mock(IResultCallback.class);
        doThrow(RemoteException.class).when(cb).onFinish(anyInt(), any());
        client.addIpRule(rule, cb);
        verify(cb, times(1)).onFinish(ResultCode.RC_ERROR.getCode(), "");
    }

    @Test
    public void testRemoveIpRule() throws RemoteException {
        LinuxIpRule rule = new LinuxIpRule("", "192.168.1.1", "local");

        TestCallback callback = new TestCallback();

        client.removeIpRule(null, null);
        client.removeIpRule(rule, null);
        client.removeIpRule(rule, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(1);
        client.removeIpRule(rule, callback);
        assertTrue(callback.wasCalled());
        assertEquals(2, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    // TODO FIXME temporary disabled due to migration on new platform
    //    @Test
    //    public void testSetLinkPropertiesExtended() throws RemoteException {
    //        INetworkManagementService iService = mock(INetworkManagementService.class);
    //        Whitebox.setInternalState(client, "mNetworkManagementService", iService);
    //
    //        IConnectivityManager iManager = mock(IConnectivityManager.class);
    //        Whitebox.setInternalState(client, "mConnectivityManager", iManager);
    //
    //        String testIface = "testIface";
    //        int testNetId = 10;
    //
    //        LinkProperties properties = spy(new LinkProperties());
    //
    //        properties.setInterfaceName(testIface);
    //
    //        NetworkState[] states = new NetworkState[1];
    //        states[0] = mock(NetworkState.class);
    //        android.net.LinkProperties linkProperties = mock(android.net.LinkProperties.class);
    //        Network network = new Network(testNetId);
    //        Whitebox.setInternalState(states[0], "network", network);
    //        Whitebox.setInternalState(linkProperties, "mIfaceName", testIface);
    //        Whitebox.setInternalState(states[0], "linkProperties", linkProperties);
    //
    //        doReturn(states).when(iManager).getAllNetworkState();
    //
    //        RouteInfo testRouteInfoOk =
    //                new RouteInfo(
    //                        new IpPrefix(Inet4Address.getLoopbackAddress(), 0),
    //                        Inet4Address.getLoopbackAddress(),
    //                        testIface,
    //                        LinkProperties.RouteType.UNICAST.getInt());
    //
    //        properties.addRoute(testRouteInfoOk);
    //
    //        TestCallback callback = spy(new TestCallback());
    //        int callbackCounter = 0;
    //
    //        client.setLinkProperties(properties, callback);
    //        assertTrue(callback.wasCalled());
    //        assertEquals(++callbackCounter, callback.getCounter());
    //        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    //
    //        when(linkProperties.getInterfaceName()).thenReturn("testIface");
    //        client.setLinkProperties(properties, callback);
    //        assertTrue(callback.wasCalled());
    //        assertEquals(++callbackCounter, callback.getCounter());
    //        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    //
    //        // setInterfaceStatus ret != OK
    //        when(CppClient.sendcommand(any())).thenReturn(-1);
    //        client.setLinkProperties(properties, callback);
    //        assertTrue(callback.wasCalled());
    //        assertEquals(++callbackCounter, callback.getCounter());
    //        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    //
    //        properties.setInterfaceName(null);
    //        client.setLinkProperties(properties, callback);
    //        assertTrue(callback.wasCalled());
    //        assertEquals(++callbackCounter, callback.getCounter());
    //        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    //        properties.setInterfaceName(testIface);
    //
    //        // setDnsConfigurationForNetwork exception
    //        properties.setNetID(testNetId + 1);
    //
    //        String[] dnsServersStr = new String[]
    // {Inet4Address.getLoopbackAddress().getHostAddress()};
    //        properties.addDnsServer(Inet4Address.getLoopbackAddress());
    //
    //        // TODO disable due to migration on new platform
    ////        doThrow(new RemoteException())
    ////                .when(iService)
    ////                .setDnsConfigurationForNetwork(testNetId + 1, dnsServersStr, null);
    //        client.setLinkProperties(properties, callback);
    //        assertTrue(callback.wasCalled());
    //        assertEquals(++callbackCounter, callback.getCounter());
    //        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    //
    //        // addRouteInternal exception
    //        properties.setNetID(testNetId);
    //        doThrow(new RemoteException()).when(iService).addRoute(testNetId, testRouteInfoOk);
    //        client.setLinkProperties(properties, callback);
    //        assertTrue(callback.wasCalled());
    //        assertEquals(++callbackCounter, callback.getCounter());
    //        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    //
    //        // getAndroidNetIdInteger exception
    //        doThrow(new RemoteException()).when(iManager).getAllNetworkState();
    //        client.setLinkProperties(properties, callback);
    //        assertTrue(callback.wasCalled());
    //        assertEquals(++callbackCounter, callback.getCounter());
    //        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    //
    //        // callback.onFinish exception
    //        doThrow(new RemoteException()).when(callback).onFinish(ResultCode.RC_OK.getCode(),
    // "");
    //        client.setLinkProperties(properties, callback);
    //        assertTrue(callback.wasCalled());
    //        assertEquals(++callbackCounter, callback.getCounter());
    //    }

    @Test
    public void testSetInterfaceConfigForPropertiesExtended() throws RemoteException {
        // callback remote exception
        INetworkManagementService iService = mock(INetworkManagementService.class);
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);

        LinkProperties properties = spy(new LinkProperties());
        TestCallback callback = spy(new TestCallback());

        LinkedList<LinkAddress> addressList = new LinkedList<>();

        addressList.add(new LinkAddress("192.168.0.1/24"));
        properties.setLinkAddresses(addressList);
        properties.setInterfaceName("testIface");

        // SetInterfaceConfigForProperties setInterfaceConfig remote exception
        doThrow(new RemoteException()).when(iService).setInterfaceConfig(anyString(), any());

        // SetInterfaceConfigForProperties callback.onFinish remote exception
        doThrow(new RemoteException()).when(callback).onFinish(anyInt(), anyString());

        client.setLinkProperties(properties, callback);
        assertFalse(callback.wasCalled());
    }

    // TODO FIXME temporary disabled due to migration on new platform
    //    @Test
    //    public void testParseForLinkPropertiesExtended() throws Exception {
    //        String testIface = "testIface";
    //        String correctRoute =
    //                "testIface\t00B51CAC\t00B51CAC\t00000000\t0\t0\t100\t00000000\t0\t0\t0";
    //        String incorrectRoute =
    //
    // "incorrectTestIface\t00B51CAC\t00B51CAC\t00000000\t0\t0\t100\t00000000\t0\t0\t0";
    //        List<String> routeList = new ArrayList<>(Arrays.asList(incorrectRoute, correctRoute));
    //        LinkProperties properties = spy(new LinkProperties());
    //
    //        // no routes available empty
    //        try {
    //            Whitebox.invokeMethod(client, "parseForLinkProperties", testIface, properties);
    //        } catch (Exception e) {
    //
    //        }
    //        verify(properties, times(0)).addRoute(any());
    //
    //        mockStatic(FileUtils.class);
    //        when(FileUtils.readFile("/proc/net/route")).thenReturn(routeList);
    //
    //        // /proc/net/route success
    //        try {
    //            Whitebox.invokeMethod(client, "parseForLinkProperties", testIface, properties);
    //        } catch (Exception e) {
    //            // expected exception
    //        }
    //        verify(properties, times(1)).addRoute(any());
    //
    //        // /proc/net/route exception
    //        mockStatic(NetworkUtils.class);
    //        when(NetworkUtils.intToInetAddress(anyInt())).thenThrow(new NumberFormatException());
    //
    //        try {
    //            Whitebox.invokeMethod(client, "parseForLinkProperties", testIface, properties);
    //        } catch (Exception e) {
    //            // expected exception
    //        }
    //        verify(properties, times(1)).addRoute(any());
    //
    //        correctRoute =
    //                "fe80000000000000204cc189e12b8fb5 80 00000000000000000000000000000000 00 "
    //                        + "fe8000000000000082ce62fffe9cde98 00000000 00000003 00000000
    // 80200001  "
    //                        + " testIfaceV6";
    //        incorrectRoute =
    //                "fe8000000000000082ce62fffe9cde98 80 00000000000000000000000000000000 00 "
    //                        + "fe80000000000000204cc189e12b8fb5 incorrectTestIfacev6";
    //        testIface = "testIfaceV6";
    //        routeList = new ArrayList<>(Arrays.asList(correctRoute, incorrectRoute));
    //
    //        when(NetworkUtils.hexToInet6Address(anyString()))
    //                .thenReturn(Inet6Address.getLoopbackAddress());
    //        when(FileUtils.readFile("/proc/net/ipv6_route")).thenReturn(routeList);
    //
    //        // /proc/net/ipv6_route success
    //        try {
    //            Whitebox.invokeMethod(client, "parseForLinkProperties", testIface, properties);
    //        } catch (Exception e) {
    //            // expected exception
    //        }
    //        verify(properties, times(2)).addRoute(any());
    //
    //        // /proc/net/ipv6_route exception
    //        when(NetworkUtils.hexToInet6Address(anyString())).thenThrow(new
    // IllegalArgumentException());
    //
    //        try {
    //            Whitebox.invokeMethod(client, "parseForLinkProperties", testIface, properties);
    //        } catch (Exception e) {
    //            // expected exception
    //        }
    //        verify(properties, times(2)).addRoute(any());
    //    }

    @Test
    public void testSetDnsServerExtended() throws RemoteException {
        INetworkManagementService iService = mock(INetworkManagementService.class);
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);

        String testIface = "testIface";
        int testNetId = 10;

        TestCallback callback = spy(new TestCallback());
        LinkProperties properties = spy(new LinkProperties());

        // setDnsServers dnsCount > 0
        properties.addDnsServer(Inet4Address.getLoopbackAddress());
        properties.setNetID(testNetId);
        properties.setInterfaceName(testIface);

        client.setLinkProperties(properties, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        // setDnsServer  iface == null
        properties.setInterfaceName(null);
        properties.setNetID(LinkProperties.INVALID_NETID);

        client.setLinkProperties(properties, callback);
        assertTrue(callback.wasCalled());
        assertEquals(2, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        // setDnsConfigurationForNetwork exception
        properties.setInterfaceName(testIface);
        properties.setNetID(testNetId + 1);
        String[] dnsServersStr = new String[] {Inet4Address.getLoopbackAddress().getHostAddress()};

        TestCallback exCallback = spy(new TestCallback());

        RemoteException remoteException = new RemoteException();
        // TODO FIXME Disabled due to migration on new platform
        //        doThrow(remoteException)
        //                .when(iService)
        //                .setDnsConfigurationForNetwork(testNetId + 1, dnsServersStr, null);
        //
        //        client.setLinkProperties(properties, callback);
        //        assertTrue(callback.wasCalled());
        //        assertEquals(3, callback.getCounter());
        //        assertEquals(ResultCode.RC_REMOTE_EXCEPTION.getCode(), callback.getResult());

        // callback.onFinish exception
        doThrow(new RemoteException())
                .when(callback)
                .onFinish(ResultCode.RC_REMOTE_EXCEPTION.getCode(), remoteException.toString());

        client.setLinkProperties(properties, callback);
        assertTrue(callback.wasCalled());
        assertEquals(3, callback.getCounter());
    }

    @Test
    public void testSetLinkProperties() throws RemoteException {
        INetworkManagementService iService = mock(INetworkManagementService.class);
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);

        client.setLinkProperties(null, null);

        LinkProperties properties = spy(new LinkProperties());
        client.setLinkProperties(properties, null);

        TestCallback callback = new TestCallback();
        client.setLinkProperties(properties, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        LinkedList<LinkAddress> addressList = new LinkedList<>();
        addressList.add(new LinkAddress("192.168.0.1/24"));
        properties.setLinkAddresses(addressList);
        // TODO : add routeInfo to properties routes
        client.setLinkProperties(properties, callback);
        assertTrue(callback.wasCalled());
        assertEquals(2, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        properties.setAutoConfiguration(true);
        when(CppClient.sendcommand(anyString())).thenReturn(1);
        client.setLinkProperties(properties, callback);
        assertTrue(callback.wasCalled());
        assertEquals(3, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        String testIface = "testIface";
        properties.setInterfaceName(testIface);
        client.setLinkProperties(properties, callback);
        assertTrue(callback.wasCalled());
        assertEquals(4, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(0);
        properties.setInterfaceName("props");
        doThrow(new RemoteException()).when(iService).setInterfaceConfig(anyString(), any());
        client.setLinkProperties(properties, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_REMOTE_EXCEPTION.getCode(), callback.getResult());
    }

    @Test
    public void testGetLinkProperties() throws Exception {
        InterfaceConfiguration config = new InterfaceConfiguration();
        INetworkManagementService iService = mock(INetworkManagementService.class);
        doReturn(config).when(iService).getInterfaceConfig(anyString());
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);

        BufferedReader reader = mock(BufferedReader.class);
        doThrow(new IOException()).doThrow(new FileNotFoundException()).when(reader).readLine();
        whenNew(BufferedReader.class).withArguments(any(FileReader.class)).thenReturn(reader);

        IConnectivityManager iManager = mock(IConnectivityManager.class);
        Whitebox.setInternalState(client, "mConnectivityManager", iManager);

        ILinkPropertiesCallback callback = mock(ILinkPropertiesCallback.class);

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                client.getLinkProperties(null, callback));
        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                client.getLinkProperties("0.0.0.0", null));
        assertEquals(ResultCode.RC_OK.getCode(), client.getLinkProperties("0.0.0.0", callback));

        doThrow(new RemoteException()).when(callback).onLinkPropertiesRetrieve(any());
        assertEquals(ResultCode.RC_ERROR.getCode(), client.getLinkProperties("0.0.0.0", callback));

        NetworkState[] states = new NetworkState[1];
        states[0] = mock(NetworkState.class);
        android.net.LinkProperties linkProperties = mock(android.net.LinkProperties.class);
        Whitebox.setInternalState(states[0], "linkProperties", linkProperties);
        doReturn(states).when(iManager).getAllNetworkState();
        assertEquals(ResultCode.RC_ERROR.getCode(), client.getLinkProperties("0.0.0.0", callback));

        doReturn("0.0.0.0").when(linkProperties).getInterfaceName();
        assertEquals(ResultCode.RC_ERROR.getCode(), client.getLinkProperties("0.0.0.0", callback));

        doThrow(new RemoteException()).when(iManager).getAllNetworkState();
        doThrow(new RemoteException()).when(iService).getInterfaceConfig(anyString());
        assertEquals(ResultCode.RC_ERROR.getCode(), client.getLinkProperties("0.0.0.0", callback));
    }

    @Test
    public void testGetAllNetworkDeviceInformation() throws RemoteException {
        String[] ifaceList = {"", ""};
        InterfaceConfiguration config = new InterfaceConfiguration();

        INetworkManagementService iService = mock(INetworkManagementService.class);
        doThrow(new RemoteException()).doReturn(ifaceList).when(iService).listInterfaces();
        doReturn(config).when(iService).getInterfaceConfig(anyString());
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);

        assertEquals(0, client.getAllNetworkDeviceInformation().size());
    }

    @Test
    public void testGetAllNetworkDeviceInformationExtended() throws RemoteException {
        String[] ifaceList = {"iface1", "iface2"};
        InterfaceConfiguration config = new InterfaceConfiguration();

        INetworkManagementService iService = mock(INetworkManagementService.class);
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);

        // ifacelist.size not empty
        doReturn(ifaceList).when(iService).listInterfaces();
        config.setInterfaceUp();
        doReturn(config).when(iService).getInterfaceConfig(anyString());

        assertNotNull(client.getAllNetworkDeviceInformation());
        assertEquals(2, client.getAllNetworkDeviceInformation().size());

        // getNetworkDeviceInformation == null
        doReturn(null).when(client).getNetworkDeviceInformation(anyString());
        assertEquals(0, client.getAllNetworkDeviceInformation().size());
    }

    @Test
    public void testGetNetworkInterfaces() throws RemoteException {
        String[] ifaceList = {"", ""};
        InterfaceConfiguration config = new InterfaceConfiguration();

        INetworkManagementService iService = mock(INetworkManagementService.class);
        doReturn(ifaceList).doThrow(new RemoteException()).when(iService).listInterfaces();
        doReturn(config)
                .doThrow(new RemoteException())
                .when(iService)
                .getInterfaceConfig(anyString());
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);

        assertEquals(1, client.getNetworkInterfaces().size());

        assertEquals(0, client.getNetworkInterfaces().size());
    }

    @Test
    public void testAddIpFilter() throws RemoteException {
        NetFilterCommand command = new NetFilterCommand();
        command.setAction(NetFilterCommand.Action.APPEND)
                .setChain(NetFilterCommand.Chain.FORWARD)
                .setTarget(NetFilterCommand.Target.ACCEPT)
                .setTemplate("-o eth0");
        TestCallback callback = spy(new TestCallback());

        client.addIpFilter(null, null);
        client.addIpFilter(command, null);
        client.addIpFilter(command, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(1);
        client.addIpFilter(command, callback);
        assertTrue(callback.wasCalled());
        assertEquals(2, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        // exception test
        doThrow(new RemoteException()).when(callback).onFinish(anyInt(), anyString());
        client.addIpFilter(command, callback);
        assertTrue(callback.wasCalled());
        assertEquals(2, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testRemoveIpFilter() {
        NetFilterCommand command = new NetFilterCommand();
        command.setAction(NetFilterCommand.Action.APPEND)
                .setChain(NetFilterCommand.Chain.FORWARD)
                .setTarget(NetFilterCommand.Target.DROP)
                .setTemplate("-o eth0");
        TestCallback callback = spy(new TestCallback());

        client.removeIpFilter(command, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    }

    @Test
    public void testAddVlan() throws RemoteException {
        String[] ifaceList = {"", ""};
        InterfaceConfiguration config = new InterfaceConfiguration();
        TestCallback callback = spy(new TestCallback());

        INetworkManagementService iService = mock(INetworkManagementService.class);
        doThrow(new RemoteException()).when(iService).listInterfaces();
        doReturn(config).when(iService).getInterfaceConfig(anyString());
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);

        client.addVlan(null, 0, null);
        client.addVlan("", 0, null);
        client.addVlan("", 0, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        doReturn(ifaceList).when(iService).listInterfaces();
        client.addVlan("", 0, callback);
        assertTrue(callback.wasCalled());
        assertEquals(2, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        config.setFlag("up");
        client.addVlan("", 0, callback);
        assertTrue(callback.wasCalled());
        assertEquals(3, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(1);
        client.addVlan("", 0, callback);
        assertTrue(callback.wasCalled());
        assertEquals(4, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(0).thenReturn(1);
        client.addVlan("", 0, callback);
        assertTrue(callback.wasCalled());
        assertEquals(5, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        doThrow(new RemoteException()).when(callback).onFinish(anyInt(), anyString());
        client.addVlan("", 0, callback);
        assertTrue(callback.wasCalled());
        assertEquals(5, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testRemoveVlan() throws RemoteException {
        String[] ifaceList = {"", "0."};
        TestCallback callback = spy(new TestCallback());
        InterfaceConfiguration config = new InterfaceConfiguration();

        INetworkManagementService iService = mock(INetworkManagementService.class);
        doThrow(new RemoteException()).when(iService).listInterfaces();
        doReturn(config).when(iService).getInterfaceConfig(anyString());
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);

        client.removeVlan(null, null);
        client.removeVlan("", null);
        client.removeVlan("", callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), callback.getResult());

        doReturn(ifaceList).when(iService).listInterfaces();
        client.removeVlan("", callback);
        assertTrue(callback.wasCalled());
        assertEquals(2, callback.getCounter());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), callback.getResult());

        config.setFlag("up");
        client.removeVlan("", callback);
        assertTrue(callback.wasCalled());
        assertEquals(3, callback.getCounter());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), callback.getResult());

        client.removeVlan("0.", callback);
        assertTrue(callback.wasCalled());
        assertEquals(4, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(1);
        client.removeVlan("0.", callback);
        assertTrue(callback.wasCalled());
        assertEquals(5, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(0).thenReturn(1);
        client.removeVlan("0.", callback);
        assertTrue(callback.wasCalled());
        assertEquals(6, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        // callback.onFinish exception
        doThrow(new RemoteException()).when(callback).onFinish(anyInt(), anyString());
        client.removeVlan("", callback);
        client.removeVlan("incorrectIface", callback);
        client.removeVlan("0.", callback);

        assertTrue(callback.wasCalled());
        assertEquals(6, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testAddPpp() throws Exception {
        PppConnectionCommand pppConnectionCommand =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/dev/tty/ACM1",
                        "/path/to/chatscript",
                        "/path/to/options/file",
                        null,
                        null,
                        null);
        TestCallback callback = spy(new TestCallback());
        when(CppClient.sendcommand(anyString())).thenReturn(5522);
        client.addPpp(pppConnectionCommand, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(-1);
        callback = spy(new TestCallback());
        client.addPpp(pppConnectionCommand, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        when(CppClient.sendcommand(anyString())).thenReturn(0);
        File customChatFile = mTmpFolder.newFile("custom_chat.txt");
        String pathToCustomChat = customChatFile.getAbsolutePath();
        when(CppClient.sendcommand(
                        "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets file "
                                + "/path/to/options/file connect \"/vendor/odm/bin/chat ABORT "
                                + "'BUSY' 'OK' 'ATZ' 'OK' 'ATDT*99***1#' \" &"))
                .thenReturn(5522);
        pppConnectionCommand =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        null,
                        null,
                        "/path/to/options/file",
                        null,
                        "ABORT 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n",
                        null);
        callback = spy(new TestCallback());

        client.addPpp(pppConnectionCommand, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        callback = spy(new TestCallback());
        client.addPpp(null, callback);
        assertEquals(0, callback.getCounter());

        client.addPpp(pppConnectionCommand, null);
        assertEquals(0, callback.getCounter());

        callback = spy(new TestCallback());
        when(CppClient.sendcommand(
                        "2 /dev/ttyACM0 chapsecrets /data/vendor/ppp/chap-secrets file "
                                + "/path/to/options/file connect \"/vendor/odm/bin/chat ABORT "
                                + "'BUSY' 'OK' 'ATZ' 'OK' 'ATDT*99***1#' \" &"))
                .thenReturn(-1);
        client.addPpp(pppConnectionCommand, callback);
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        callback = spy(new TestCallback());
        when(CppClient.sendcommand("2 -f /path/to/chatscript")).thenReturn(-1);
        client.addPpp(pppConnectionCommand, callback);
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        callback = spy(new TestCallback());
        when(CppClient.sendcommand("6 /path/to/chatscript_custom")).thenReturn(-1);
        client.addPpp(pppConnectionCommand, callback);
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        callback = spy(new TestCallback());
        when(CppClient.sendcommand("2 -f /path/to/chatscript_custom")).thenReturn(-1);
        client.addPpp(pppConnectionCommand, callback);
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        callback = spy(new TestCallback());
        when(CppClient.sendcommand(
                        "5 ABORT 'BUSY'\n'OK' 'ATZ'\n'OK' 'ATDT*99***1#'\n > /path/to/chatscript_custom"))
                .thenReturn(-1);
        client.addPpp(pppConnectionCommand, callback);
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testRemovePpp() {
        TestCallback callback = spy(new TestCallback());

        client.removePpp(404, callback);
        assertTrue(callback.wasCalled());
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        callback = spy(new TestCallback());
        client.removePpp(0, callback);
        assertEquals(0, callback.getCounter());

        client.removePpp(404, null);
        assertEquals(0, callback.getCounter());

        when(CppClient.sendcommand(anyString())).thenReturn(-1);
        client.removePpp(404, callback);
        assertEquals(1, callback.getCounter());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testChangeModemControlFlagsNullParameterCases() {
        TestCallback callback = new TestCallback();
        client.changeModemControlFlag(null, null, false, callback);
        client.changeModemControlFlag("dev", null, false, callback);
        client.changeModemControlFlag("dev", "flag", false, null);
        assertFalse(callback.wasCalled());
    }

    @Test
    public void testChangeModemControlFlagsSetFlagSuccessful() {
        String device = "/dev/ttyACM0";
        String flag = Constants.ExtraDataFlags.MODEM_CTL_DSR;
        TestCallback callback = new TestCallback();
        when(CppClient.sendcommand("4 /dev/ttyACM0 21526 256")).thenReturn(0);
        client.changeModemControlFlag(device, flag, true, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    }

    @Test
    public void testChangeModemControlFlagsClearFlagSuccessful() {
        String device = "/dev/ttyACM0";
        String flag = Constants.ExtraDataFlags.MODEM_CTL_DSR;
        TestCallback callback = new TestCallback();
        when(CppClient.sendcommand("4 /dev/ttyACM0 21527 256")).thenReturn(0);
        client.changeModemControlFlag(device, flag, false, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    }

    @Test
    public void testChangeModemControlFlagsIoctlFailed() {
        String device = "/dev/ttyACM0";
        String flag = Constants.ExtraDataFlags.MODEM_CTL_DSR;
        TestCallback callback = new TestCallback();
        when(CppClient.sendcommand("4 /dev/ttyACM0 21526 256")).thenReturn(-1);
        client.changeModemControlFlag(device, flag, true, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testChangeModemControlFlagsFlagNotFound() {
        String device = "/dev/ttyACM0";
        String flag = "randomFlag";
        TestCallback callback = new TestCallback();
        client.changeModemControlFlag(device, flag, true, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), callback.getResult());
    }

    @Test
    public void testGetModemControlFlagsNullParameterCases() {
        TestCallback callback = new TestCallback();
        client.getModemControlFlags(null, callback);
        client.getModemControlFlags("dev", null);
        assertFalse(callback.wasCalled());
    }

    @Test
    public void testGetModemControlFlagsSuccessful() {
        String device = "/dev/ttyACM0";
        TestCallback callback = new TestCallback();
        when(CppClient.sendcommand("4 /dev/ttyACM0 21525")).thenReturn(0);
        client.getModemControlFlags(device, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    }

    @Test
    public void testGetModemControlFlagsIoctlFailed() {
        String device = "/dev/ttyACM0";
        TestCallback callback = new TestCallback();
        when(CppClient.sendcommand("4 /dev/ttyACM0 21525")).thenReturn(-1);
        client.getModemControlFlags(device, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testAddArpEmptyEntryCase() {
        TestCallback callback = new TestCallback();
        client.addArpEntry(new ArpEntry(), callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testAddArpCommandSuccessful() {
        ArpEntry arpEntry = new ArpEntry("192.168.44.1", "DE:AD:BE:EF:00:FF", "eth0.2");
        TestCallback callback = new TestCallback();
        when(CppClient.sendcommand(
                        "0 neigh replace 192.168.44.1 "
                                + "lladdr DE:AD:BE:EF:00:FF dev eth0.2 nud permanent"))
                .thenReturn(0);
        client.addArpEntry(arpEntry, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    }

    @Test
    public void testAddArpCommandFailed() {
        ArpEntry arpEntry = new ArpEntry("192.168.44.1", "DE:AD:BE:EF:00:FF", "eth0.2");
        TestCallback callback = new TestCallback();
        when(CppClient.sendcommand(
                        "0 neigh replace 192.168.44.1 "
                                + "lladdr DE:AD:BE:EF:00:FF dev eth0.2 nud permanent"))
                .thenReturn(-1);
        client.addArpEntry(arpEntry, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testRemoveArpEmptyEntryCase() {
        TestCallback callback = new TestCallback();
        client.removeArpEntry(new ArpEntry(), callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testRemoveArpCommandSuccessful() {
        ArpEntry arpEntry = new ArpEntry("192.168.44.1", "DE:AD:BE:EF:00:FF", "eth0.2");
        TestCallback callback = new TestCallback();
        when(CppClient.sendcommand(
                        "0 neigh del 192.168.44.1 "
                                + "lladdr DE:AD:BE:EF:00:FF dev eth0.2 nud permanent"))
                .thenReturn(0);
        client.removeArpEntry(arpEntry, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    }

    @Test
    public void testRemoveArpCommandFailed() {
        ArpEntry arpEntry = new ArpEntry("192.168.44.1", "DE:AD:BE:EF:00:FF", "eth0.2");
        TestCallback callback = new TestCallback();
        when(CppClient.sendcommand(
                        "0 neigh del 192.168.44.1 "
                                + "lladdr DE:AD:BE:EF:00:FF dev eth0.2 nud permanent"))
                .thenReturn(-1);
        client.removeArpEntry(arpEntry, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testSetMacAddressSuccsessful() throws RemoteException {
        TestCallback callback = new TestCallback();
        Properties.set(Constants.PROP_SET_POLL_DELAY, 1);
        when(CppClient.sendcommand(
                        "0 link set dev " + ExtnetdClientTest.IFNAME + " address " + MAC_ADDRESS))
                .thenReturn(0);
        INetworkManagementService iService = mock(INetworkManagementService.class);
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);
        InterfaceConfiguration config = mock(InterfaceConfiguration.class);
        when(iService.getInterfaceConfig(IFNAME)).thenReturn(config);

        // mac needs to be changed and it was changed only after first poll
        when(config.getHardwareAddress())
                .thenReturn(MAC_ADDRESS_WRONG)
                .thenReturn(MAC_ADDRESS_WRONG)
                .thenReturn(MAC_ADDRESS);
        client.setMacAddress(IFNAME, MAC_ADDRESS, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        // mac was already correct
        when(config.getHardwareAddress()).thenReturn(MAC_ADDRESS);
        client.setMacAddress(IFNAME, MAC_ADDRESS, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    }

    @Test
    public void testSetMacAddressFailed() throws RemoteException {
        TestCallback callback = new TestCallback();
        Properties.set(Constants.PROP_SET_POLL_DELAY, 1);
        INetworkManagementService iService = mock(INetworkManagementService.class);
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);
        InterfaceConfiguration config = mock(InterfaceConfiguration.class);
        when(iService.getInterfaceConfig(IFNAME)).thenReturn(config);

        // mac wasn't set after polling
        when(CppClient.sendcommand("0 link set dev " + IFNAME + " address " + MAC_ADDRESS))
                .thenReturn(-1);
        when(config.getHardwareAddress()).thenReturn(MAC_ADDRESS_WRONG);
        client.setMacAddress(IFNAME, MAC_ADDRESS, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());

        // command execuion failed
        when(CppClient.sendcommand("0 link set dev " + IFNAME + " address " + MAC_ADDRESS))
                .thenReturn(-1);
        client.setMacAddress(IFNAME, MAC_ADDRESS, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testSetMacAddressException() throws RemoteException {
        TestCallback callback = new TestCallback();
        Properties.set(Constants.PROP_SET_POLL_DELAY, 1);
        when(CppClient.sendcommand("0 link set dev " + IFNAME + " address " + MAC_ADDRESS))
                .thenReturn(0);
        INetworkManagementService iService = mock(INetworkManagementService.class);
        Whitebox.setInternalState(client, "mNetworkManagementService", iService);

        when(iService.getInterfaceConfig(IFNAME)).thenThrow(new RemoteException());
        client.setMacAddress(IFNAME, MAC_ADDRESS, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testSetMtuSuccsessful() throws SocketException {
        TestCallback callback = new TestCallback();
        NetworkInterfaceProvider provider = mock(NetworkInterfaceProvider.class);
        client = spy(new ExtnetdClient(provider));
        Properties.set(Constants.PROP_SET_POLL_DELAY, 1);
        when(CppClient.sendcommand("0 link set dev " + IFNAME + " mtu " + MTU)).thenReturn(0);

        NetworkInterface mockIface = mock(NetworkInterface.class);
        when(provider.getByName(IFNAME)).thenReturn(mockIface);

        // mtu retry check
        when(mockIface.getMTU()).thenReturn(MTU_WRONG).thenReturn(MTU_WRONG).thenReturn(MTU);
        client.setMtu(IFNAME, MTU, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());

        // mtu was already correct
        when(mockIface.getMTU()).thenReturn(MTU);
        client.setMtu(IFNAME, MTU, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    }

    @Test
    public void testSetMtuCommandFailed() throws SocketException {
        TestCallback callback = new TestCallback();
        Properties.set(Constants.PROP_SET_POLL_DELAY, 1);
        when(CppClient.sendcommand("0 link set dev " + IFNAME + " mtu " + MTU)).thenReturn(-1);

        client.setMtu(IFNAME, MTU, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), callback.getResult());
    }

    @Test
    public void testGetMtuNoInterface() {
        TestCallback callback = new TestCallback();
        Properties.set(Constants.PROP_SET_POLL_DELAY, 1);
        when(CppClient.sendcommand("0 link set dev " + IFNAME + " mtu " + MTU)).thenReturn(0);

        client.setMtu(IFNAME, MTU, callback);

        assertEquals(ResultCode.RC_ERROR.getCode(), callback.mResult);
    }

    @Test
    public void testGetMtuException() throws SocketException {
        TestCallback callback = new TestCallback();
        NetworkInterfaceProvider provider = mock(NetworkInterfaceProvider.class);
        client = spy(new ExtnetdClient(provider));
        Properties.set(Constants.PROP_SET_POLL_DELAY, 1);
        when(CppClient.sendcommand("0 link set dev " + IFNAME + " mtu " + MTU)).thenReturn(0);
        NetworkInterface mockIface = mock(NetworkInterface.class);
        when(provider.getByName(IFNAME)).thenThrow(new SocketException());

        client.setMtu(IFNAME, MTU, callback);

        assertEquals(ResultCode.RC_ERROR.getCode(), callback.mResult);
    }

    private static final class TestCallback extends IResultCallback.Stub {

        private boolean mWasCalled = false;
        private int mResult = 0;
        private String mMessage = null;
        private int mCounter = 0;

        @Override
        public void onFinish(int result, String message) throws RemoteException {
            mWasCalled = true;
            mCounter++;
            mResult = result;
            mMessage = message;
        }

        boolean wasCalled() {
            return mWasCalled;
        }

        int getResult() {
            return mResult;
        }

        String getMessage() {
            return mMessage;
        }

        int getCounter() {
            return mCounter;
        }
    }
}

/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.net.InterfaceConfiguration;
import android.os.ConditionVariable;
import android.os.INetworkManagementService;
import android.os.RemoteException;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.ens.environment.AndroidOsCumulativeMock;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentRealBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.Properties;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.NetworkInterfaceProvider;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Context.class, ExtSrvManager.class})
public class REF_4646_4750_4752_4753_ClientServiceInteraction extends EnsEnvironmentRealBinder {

    private static final String IFNAME = "/dev/ttyACM0";
    public static final String PATH_TO_CHAT = "/vendor/odm/bin/chat";
    public static final String MAC_ADDRESS = "EC:FA:03:00:87:11";
    public static final String MAC_ADDRESS_WRONG = "EC:FA:03:00:87:12";
    public static final String NET_IFNAME = "eth0";
    public static final Integer MTU_WRONG = 1500;
    public static final Integer MTU = 1380;
    public static final Integer TIMEOUT = 100;

    private final NetworkInterfaceProvider mInterfaceProvider =
            mock(NetworkInterfaceProvider.class);
    private ExtNetworkControllerManager mControllerManager;
    private IResultCallback mCallback;
    private List<String> mResult;
    private ArrayMap<String, Boolean> mIfaces;

    @Before
    public void setUp() {
        super.before();
        mResult = new LinkedList<>();
        mIfaces = new ArrayMap<>();

        MockitoAnnotations.initMocks(this);

        mControllerManager = ExtNetworkControllerManager.getInstance();
        mCallback =
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        // stub
                    }
                };
        Entity link1 = new Entity(LINK);
        link1.setExtraData(Constants.ExtraData.IFNAME, "eth0");

        LinkMonitor spyMonitor = new MockLinkMonitor();
        IExtnetdClient extnetdClient =
                new ExtnetdClient(mInterfaceProvider) {
                    protected synchronized int runCommand(String cmd) {
                        REF_4646_4750_4752_4753_ClientServiceInteraction.this.mResult.add(cmd);
                        return 0;
                    }

                    public Map<String, Boolean> getNetworkInterfaces() {
                        return mIfaces;
                    }

                    protected void setInterfaceConfigForProperties(
                            LinkProperties props, String iface) {}
                };
        ThreadPoolExecutor executor = mock(ThreadPoolExecutor.class);
        when(executor.getActiveCount()).thenReturn(0);
        Mockito.doAnswer(
                        invocation -> {
                            Runnable run = invocation.getArgument(0);
                            run.run();
                            return null;
                        })
                .when(executor)
                .execute(any());

        Map<Class<?>, Object> objectMap =
                setUpRealBinders(
                        Map.of(
                                LinkMonitor.class, spyMonitor,
                                IExtnetdClient.class, extnetdClient,
                                ThreadPoolExecutor.class, executor),
                        ExtNetworkServiceBinder.class,
                        ExtNetworkControllerBinder.class);
        ExtNetworkControllerBinder controllerBinder =
                (ExtNetworkControllerBinder) objectMap.get(ExtNetworkControllerBinder.class);
        spyMonitor.onStart(controllerBinder);
        ExtNetworkControllerManager.setBinder(controllerBinder);
    }

    private static class MockLinkMonitor extends LinkMonitor {
        @Override
        protected INetworkManagementService getNetworkManagementService() {
            return Mockito.mock(INetworkManagementService.class);
        }
    }

    @Test
    public void testAddIpRule() {
        String iface = "wlan0";
        String ipPrefix = "192.168.100.100";
        String table = "main";
        LinuxIpRule rule = new LinuxIpRule(iface, ipPrefix, table);
        mControllerManager.addIpRule(rule, mCallback);
        assertEquals("0 rule add oif wlan0 to 192.168.100.100 table main", mResult.get(0));
    }

    @Test
    public void testRemoveIpRule() {
        String iface = "wlan0";
        String ipPrefix = "192.168.100.100";
        String table = "main";
        LinuxIpRule rule = new LinuxIpRule(iface, ipPrefix, table);
        mControllerManager.removeIpRule(rule, mCallback);
        assertEquals("0 rule delete oif wlan0 to 192.168.100.100 table main", mResult.get(0));
    }

    @Test
    public void testAddIpRoute() {
        String ipPrefix = "192.168.100.100";
        String dev = "eth0";
        String gateway = "";
        String proto = "";
        String scope = "";
        String table = "main";
        String src = "";

        final LinuxRoute route = new LinuxRoute(ipPrefix, gateway, dev, proto, scope, table, src);
        mControllerManager.addRoute(route, mCallback);
        assertEquals("0 route add table main 192.168.100.100 dev eth0", mResult.get(0));
    }

    @Test
    public void testRemoveIpRoute() {
        String ipPrefix = "192.168.100.100";
        String dev = "eth0";
        String gateway = "";
        String proto = "";
        String scope = "";
        String table = "main";
        String src = "";

        final LinuxRoute route = new LinuxRoute(ipPrefix, gateway, dev, proto, scope, table, src);
        mControllerManager.removeRoute(route, mCallback);
        assertEquals("0 route delete table main 192.168.100.100 dev eth0", mResult.get(0));
    }

    @Test
    public void testAddIpFilter() {
        NetFilterCommand rule = new NetFilterCommand();
        rule.setAction(NetFilterCommand.Action.APPEND)
                .setChain(NetFilterCommand.Chain.OUTPUT)
                .setTable(NetFilterCommand.Table.FILTER)
                .setTarget(NetFilterCommand.Target.ACCEPT)
                .setTemplate("-o eth0");

        mControllerManager.addIpFilter(rule, mCallback);
        assertEquals("1 -t filter -A OUTPUT -o eth0 -j ACCEPT", mResult.get(0));
    }

    @Test
    public void testRemoveIpFilter() {
        NetFilterCommand rule = new NetFilterCommand();
        rule.setAction(NetFilterCommand.Action.APPEND)
                .setChain(NetFilterCommand.Chain.OUTPUT)
                .setTable(NetFilterCommand.Table.FILTER)
                .setTarget(NetFilterCommand.Target.ACCEPT)
                .setTemplate("-o eth0");

        mControllerManager.removeIpFilter(rule, mCallback);
        assertEquals("1 -t filter -D OUTPUT -o eth0 -j ACCEPT", mResult.get(0));
    }

    @Test
    public void testAddVlan() {
        mIfaces.clear();
        mIfaces.put("eth0", true);

        String iface = "eth0";
        int vlanId = 5;

        mControllerManager.addVlan(iface, vlanId, mCallback);
        assertEquals(2, mResult.size());
        assertEquals("0 link add link eth0 name eth0.5 type vlan id 5", mResult.get(0));
        assertEquals("0 link set dev eth0.5 up", mResult.get(1));
    }

    @Test
    public void testRemoveVlan() {
        mIfaces.clear();

        mIfaces.put("eth0.5", true);
        String iface = "eth0.5";

        mControllerManager.removeVlan(iface, mCallback);
        assertEquals(2, mResult.size());
        assertEquals("0 link set dev eth0.5 down", mResult.get(0));
        assertEquals("0 link delete eth0.5", mResult.get(1));
    }

    @Test
    public void addLinkProperties() {
        LinkProperties linkProperties = new LinkProperties();
        linkProperties.setInterfaceName("eth0");
        linkProperties.setAvailable(true);
        linkProperties.setAutoConfiguration(true);
        mControllerManager.setLinkProperties(linkProperties, mCallback);
        assertEquals("0 link set dev eth0 up", mResult.get(0));
    }

    @Test
    public void testGetSerialModemControlFlags() {
        mControllerManager.getModemControlFlags(IFNAME, mCallback);

        assertEquals("4 /dev/ttyACM0 21525", mResult.get(0));
    }

    @Test
    public void testSetSerialModemControlFlags() {
        mControllerManager.changeModemControlFlag(
                IFNAME, Constants.ExtraDataFlags.MODEM_CTL_DSR, true, mCallback);

        assertEquals("4 /dev/ttyACM0 21526 256", mResult.get(0));
    }

    @Test
    public void testAddArpEntry() {
        ArpEntry arpEntry = new ArpEntry("192.168.44.1", "DE:AD:BE:EF:00:FF", "eth0.2");
        mControllerManager.addArpEntry(arpEntry, mCallback);
        assertEquals(
                "0 neigh replace 192.168.44.1 lladdr DE:AD:BE:EF:00:FF dev eth0.2 nud permanent",
                mResult.get(0));
    }

    @Test
    public void testRemoveArpEntry() {
        ArpEntry arpEntry = new ArpEntry("192.168.44.1", "DE:AD:BE:EF:00:FF", "eth0.2");
        mControllerManager.removeArpEntry(arpEntry, mCallback);
        assertEquals(
                "0 neigh del 192.168.44.1 lladdr DE:AD:BE:EF:00:FF dev eth0.2 nud permanent",
                mResult.get(0));
    }

    @Test
    public void testSetMacAddress() throws RemoteException {
        Properties.set(Constants.PROP_SET_POLL_DELAY, 1);
        InterfaceConfiguration mockConfig = mock(InterfaceConfiguration.class);
        INetworkManagementService iService =
                getMock(AndroidOsCumulativeMock.class).getNetworkManagementService();
        when(iService.getInterfaceConfig(eq("eth0"))).thenReturn(mockConfig);
        when(mockConfig.getHardwareAddress())
                .thenReturn(MAC_ADDRESS_WRONG)
                .thenReturn(MAC_ADDRESS_WRONG)
                .thenReturn(MAC_ADDRESS);

        mControllerManager.setMacAddress(NET_IFNAME, MAC_ADDRESS, mCallback);
        assertEquals("0 link set dev " + NET_IFNAME + " address " + MAC_ADDRESS, mResult.get(0));
    }

    @Test
    public void testSetMtu() throws SocketException {
        ConditionVariable condVar = new ConditionVariable();
        AtomicBoolean result = new AtomicBoolean(false);
        Properties.set(Constants.PROP_SET_POLL_DELAY, 1);
        NetworkInterface mockIface = mock(NetworkInterface.class);
        when(mInterfaceProvider.getByName(NET_IFNAME)).thenReturn(mockIface);
        when(mockIface.getMTU()).thenReturn(MTU_WRONG).thenReturn(MTU_WRONG).thenReturn(MTU);

        mCallback =
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        if (ResultCode.RC_OK.getCode() == i) {
                            result.set(true);
                        }
                        condVar.open();
                    }
                };

        mControllerManager.setMtu(NET_IFNAME, MTU, mCallback);
        assertEquals("0 link set dev " + NET_IFNAME + " mtu " + MTU, mResult.get(0));
        condVar.block(TIMEOUT);
        assertTrue(result.get());
    }

    // Set network link state on plugin initialization REF-4752
    @Test
    public void testSetLinkProperties() {
        LinkProperties props = new LinkProperties();
        props.setInterfaceName("ifname");
        props.setAvailable(true);
        mControllerManager.setLinkProperties(props, mCallback);
        assertEquals("0 link set dev ifname up", mResult.get(0));
    }

    // Change network interface availability by request REF-4753
    @Test
    public void testSetInterfaceStatus() {
        LinkProperties props = new LinkProperties();
        props.setInterfaceName("ifname");
        props.setAvailable(true);
        mControllerManager.setInterfaceStatus("ifname", true, mCallback);
        assertEquals("0 link set dev ifname up", mResult.get(0));
    }

    @Test
    public void testAddPpp() throws Exception {
        PppConnectionCommand command =
                new PppConnectionCommand(
                        "tty",
                        "path/to/chat",
                        "chat",
                        "path/to/options",
                        "options",
                        "custom_at_command",
                        "path/to/chap");
        IResultCallback callback = mock(IResultCallback.class);
        mControllerManager.addPpp(command, callback);

        verify(callback, timeout(1000)).onFinish(anyInt(), anyString());
        assertEquals(1, mResult.size());
        assertEquals(mResult.get(0), command.getPppCommand(true));
    }

    @Test
    public void testRemovePpp() throws Exception {
        int pppId = 42;
        IResultCallback callback = mock(IResultCallback.class);
        mControllerManager.removePpp(pppId, callback);

        verify(callback, timeout(1000)).onFinish(anyInt(), anyString());
        assertEquals(1, mResult.size());
        assertEquals(mResult.get(0), "3 -INT " + pppId);
    }
}

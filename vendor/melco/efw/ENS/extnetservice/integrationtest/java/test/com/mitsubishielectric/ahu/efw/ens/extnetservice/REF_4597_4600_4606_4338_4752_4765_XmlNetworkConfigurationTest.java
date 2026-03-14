/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.DNS_SERVERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IP_PREFIX;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.MAC_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_OK;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.net.INetworkManagementEventObserver;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.ens.environment.AndroidOsCumulativeMock;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentExt;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import org.awaitility.Awaitility;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    ExtnetdClient.class,
    ExtNetworkService.class,
})
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*", "org.w3c.*"})
public class REF_4597_4600_4606_4338_4752_4765_XmlNetworkConfigurationTest
        extends EnsEnvironmentExt {

    private List<NetFilterCommand> mNetFilterCommands;

    @Before
    public void setUp() throws Exception {
        setNativeConfigPath("integrationtest/res/xml/ref_4600_test_config.xml");
        init();

        mNetFilterCommands = new ArrayList<>();
        doAnswer(
                        invocation -> {
                            NetFilterCommand command = invocation.getArgument(0);
                            IResultCallback callback = invocation.getArgument(1);
                            mNetFilterCommands.add(command);
                            callback.onFinish(RC_OK.getCode(), "");
                            return null;
                        })
                .when(mExtnetdClient)
                .addIpFilter(any(), any());

        startService();
    }

    @Test
    public void testNetworkChainsRegistration() throws Exception {
        List<Entity> entities =
                ExtNetworkManager.getInstance().getEntitiesByQuery(new EntityQuery());
        assertTrue(entities.stream().anyMatch(e -> "eth_link".equals(e.getName())));
        assertTrue(entities.stream().anyMatch(e -> "epms_eth_pathnode".equals(e.getName())));
        assertTrue(entities.stream().anyMatch(e -> "eth_pathnode".equals(e.getName())));
        assertTrue(entities.stream().anyMatch(e -> "eth_path".equals(e.getName())));

        NetworkDeviceInformation tbmInfo = mock(NetworkDeviceInformation.class);
        when(tbmInfo.getVendorId()).thenReturn(0x2be9);
        when(tbmInfo.getDeviceId()).thenReturn(0x0110);
        when(tbmInfo.getInterfaceSubType()).thenReturn("ncm");
        when(tbmInfo.getIfname()).thenReturn("usb1");

        when(mExtnetdClient.getAllNetworkDeviceInformation())
                .thenReturn(Arrays.asList(mEthInfo, tbmInfo));

        AndroidOsCumulativeMock aospMock = getMock(AndroidOsCumulativeMock.class);
        INetworkManagementEventObserver linkMonitor = aospMock.getLinkMonitor();
        linkMonitor.interfaceAdded(tbmInfo.getIfname());

        // Check detected entities registration (TBM chain)
        Awaitility.await()
                .atMost(10000, TimeUnit.MILLISECONDS)
                .with()
                .pollDelay(100, TimeUnit.MILLISECONDS)
                .until(registeredAmountOfEntities(7));

        entities = ExtNetworkManager.getInstance().getEntitiesByQuery(new EntityQuery());
        assertTrue(entities.stream().anyMatch(e -> "tbm_link".equals(e.getName())));
        assertTrue(entities.stream().anyMatch(e -> "tbm_pathnode".equals(e.getName())));
        assertTrue(entities.stream().anyMatch(e -> "tbm_path".equals(e.getName())));

        // Check all entities content
        for (Entity entity : entities) {
            switch (entity.getName()) {
                case "tbm_link":
                    checkTbmLink(entity);
                    break;
                case "tbm_path":
                    checkTbmPath(entity);
                    break;
                case "eth_link":
                    checkEthLink(entity);
                    break;
                case "eth_path":
                    checkEthPath(entity);
                    break;
                case "epms_eth_pathnode":
                case "eth_pathnode":
                case "tbm_pathnode":
                    break;
                default:
                    fail("Invalid entity name: " + entity.getName());
            }
        }
    }

    @Test
    public void testNativeIfPluginInitialization() {
        ExtNetworkControllerBinder controllerBinder = null;

        try {
            controllerBinder = (ExtNetworkControllerBinder) getField(mService, "mControllerBinder");
        } catch (IllegalAccessException | NoSuchFieldException e) {
            fail("Reflection access failed");
        }

        // checked first to make sure that all steps of onRegistered sequence are over
        verify(mPlugin, timeout(5000).times(1)).registerCapabilityResolver();

        verify(mPlugin, times(1)).onRegister(controllerBinder);
        verify(mPlugin, times(1)).getPluginConfig();
        verify(mPlugin, times(1)).getEntityController();
        verify(mPlugin, times(1)).checkCustomOptions();
        verify(mPlugin, times(1)).registerListeners();
    }

    // Set network link state on plugin initialization REF-4752
    @Test
    public void testSetLinkStateOnInit() {
        verify(mExtnetdClient, timeout(5000).times(1)).setLinkProperties(any(), any());
    }

    // Change network interface availability by request REF-4753
    @Test
    public void testSetAvailableOnRequest() {
        List<Entity> entities =
                ExtNetworkManager.getInstance()
                        .getEntitiesByQuery(new EntityQuery().eqName("eth_link"));

        assertFalse(entities.isEmpty());
        ParcelUuid uuid = entities.get(0).getId();

        when(mExtnetdClient.getNetworkInterfaces())
                .thenReturn(Collections.singletonMap("usb0", true));

        PluginCallback callback = spy(new PluginCallback());
        doAnswer(
                        invocation -> {
                            IResultCallback cb = invocation.getArgument(2);
                            cb.onFinish(RC_OK.getCode(), "test");
                            return null;
                        })
                .when(mExtnetdClient)
                .setInterfaceStatus(eq("usb0"), eq(false), any());

        ExtNetworkControllerManager.getInstance().setAvailable(uuid, false, callback);

        Awaitility.await()
                .atMost(5000, TimeUnit.MILLISECONDS)
                .with()
                .pollDelay(200, TimeUnit.MILLISECONDS)
                .until(waitCallbackOk(callback));
        verify(callback, times(1)).onFinish(eq(RC_OK.getCode()), any());

        verify(mExtnetdClient, timeout(5000).times(1))
                .setInterfaceStatus(eq("usb0"), eq(false), any());
    }

    @Test
    public void testIpFilterConfig() {
        assertEquals(2, mNetFilterCommands.size());

        NetFilterCommand command = mNetFilterCommands.get(0);
        assertNotNull(command);
        assertEquals(NetFilterCommand.Table.NAT, command.getTable());
        assertEquals(NetFilterCommand.Chain.OUTPUT, command.getChain());
        assertEquals(NetFilterCommand.Target.ACCEPT, command.getTarget());
        assertEquals("Template 0: usb0 192.168.44.10/24", command.getTemplate());

        command = mNetFilterCommands.get(1);
        assertNotNull(command);
        // assertEquals(NetFilterCommand.Table.FILTER, command.getTable());
        assertEquals(NetFilterCommand.Chain.INPUT, command.getChain());
        assertEquals(NetFilterCommand.Target.REJECT, command.getTarget());
        assertEquals("Template 1: usb0 192.168.44.10/24", command.getTemplate());
    }

    private void checkTbmLink(Entity link) {
        assertEquals("tbm_link", link.getName());
        assertEquals("192.168.200.2/24", link.getExtraData(IP_PREFIX));

        List<LinuxRoute> routes = link.getExtraData(LinuxRoute.class);
        assertEquals(2, routes.size());
        Set<String> prefixes = new HashSet<>();
        for (LinuxRoute route : routes) {
            String ipPrefix = route.getIpPrefix();
            if (!prefixes.add(ipPrefix)) {
                fail("IPPrefix " + ipPrefix + " is a duplicate");
            }

            switch (route.getIpPrefix()) {
                case "192.168.200.0/24":
                    assertEquals("192.168.200.2", route.getSrc());
                    break;
                case "0.0.0.0/0":
                    assertEquals("192.168.200.1", route.getGateway());
                    break;
                default:
                    fail("Invalid ip prefix of the route: " + route.getIpPrefix());
            }
        }
    }

    private void checkTbmPath(Entity path) {
        assertEquals("tbm_path", path.getName());
        assertEquals("192.168.200.1", path.getExtraData(DNS_SERVERS));
    }

    private void checkEthLink(Entity link) {
        assertEquals("eth_link", link.getName());
        assertEquals("192.168.44.10/24", link.getExtraData(IP_PREFIX));

        List<LinuxRoute> routes = link.getExtraData(LinuxRoute.class);
        assertEquals(2, routes.size());
        LinuxRoute route = routes.get(0);
        assertEquals("192.168.44.0/24", route.getIpPrefix());
        assertEquals("192.168.44.10", route.getSrc());

        route = routes.get(1);
        assertEquals("0.0.0.0/0", route.getIpPrefix());
        assertEquals("192.168.44.1", route.getGateway());

        assertEquals("EC:FA:03:00:87:11", link.getExtraData(MAC_ADDRESS));
    }

    private void checkEthPath(Entity path) {
        assertEquals("eth_path", path.getName());
        assertEquals("192.168.44.1", path.getExtraData(DNS_SERVERS));
        assertEquals("eth_pathnode epms_eth_pathnode", path.getExtraData(LOWERS));
    }

    protected Callable<Boolean> waitCallbackOk(PluginCallback callback) {
        return () -> callback.getResultCode() == RC_OK.getCode();
    }
}

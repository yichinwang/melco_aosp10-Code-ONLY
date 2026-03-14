/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.DNS_SERVERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_ID;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_NAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TYPE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.createNetworkCapabilities;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.spy;

import android.net.ConnectivityManager;
import android.net.IpPrefix;
import android.net.NetworkAgent;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.RouteInfo;
import android.os.ParcelUuid;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentExt;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.RemoteListenerList;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ILinkPropertiesCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import java.net.InetAddress;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import org.awaitility.Awaitility;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    ExtnetdClient.class,
    ExtNetworkService.class,
    RemoteListenerList.class,
    LinkProperties.class,
    NetworkAgent.class
})
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*", "org.w3c.*"})
public class REF_4604_PathEntityRepresentsNetwork extends EnsEnvironmentExt {
    private static final int NET_ID_TEST_VAL = 5;
    private static final int DNS_SIZE = 1;
    private static final int ROUTE_SIZE = 2;
    private static final String IF_NAME = "usb0";
    private ConnectivityManager mConMan;

    @Before
    public void setUp() throws Exception {
        setNativeConfigPath("integrationtest/res/xml/ref_4604_test_config.xml");
        init();
        mConMan = spy(new ConnectivityManager());
        mConMan.setNetId(NET_ID_TEST_VAL);
        PowerMockito.whenNew(ConnectivityManager.class).withAnyArguments().thenReturn(mConMan);

        setStartupEntitiesCount(3);
        startService();
    }

    @Test
    public void testNetworkAgentData() throws Exception {
        LinkProperties props = new LinkProperties();
        props.setInterfaceName(IF_NAME);
        doAnswer(
                        invocation -> {
                            ILinkPropertiesCallback callback = invocation.getArgument(1);
                            callback.onLinkPropertiesRetrieve(props);
                            return null;
                        })
                .when(mExtnetdClient)
                .getLinkProperties(anyString(), any());

        // Check startup entities registration (ETH chain)
        Awaitility.await()
                .atMost(5000, TimeUnit.MILLISECONDS)
                .with()
                .pollDelay(100, TimeUnit.MILLISECONDS)
                .until(registeredAmountOfEntities(3));

        // trigger NA creation
        ExtNetworkManager manager = ExtNetworkManager.getInstance();
        List<Entity> paths = manager.getEntitiesByQuery(new EntityQuery().isPath());
        assertFalse(paths.isEmpty());
        Entity path = paths.get(0);
        ExtNetworkControllerManager conMan = ExtNetworkControllerManager.getInstance();
        conMan.setAvailableWithoutRequest(path.getId(), true);

        Awaitility.await()
                .atMost(5000, TimeUnit.MILLISECONDS)
                .with()
                .pollDelay(100, TimeUnit.MILLISECONDS)
                .until(isPathAvailable(path.getId()));

        // Check for path lowers
        List<Entity> lowers = ExtNetworkManager.getInstance().getLowerEntities(path.getId());
        assertFalse(lowers.isEmpty());

        Awaitility.await()
                .atMost(5000, TimeUnit.MILLISECONDS)
                .with()
                .pollDelay(100, TimeUnit.MILLISECONDS)
                .until(isNetworkAgentAvailable());

        NetworkAgent na = mConMan.getNetworkAgent();
        assertNotNull(na);
        assertEquals(
                String.valueOf(NET_ID_TEST_VAL),
                manager.getEntity(path.getId()).getExtraData(NETWORK_ID));

        // Network checks start
        android.net.LinkProperties sysLinkProps = na.getLinkProperties();
        assertNotNull(sysLinkProps);

        // Routes checks
        List<LinuxRoute> pathRoutes = getRoutesFromLowers(path);
        List<RouteInfo> agentRoutes = sysLinkProps.getRoutes();
        assertEquals(ROUTE_SIZE, pathRoutes.size());
        assertEquals(ROUTE_SIZE, agentRoutes.size());

        // route 1. no gateway. src used instead
        LinuxRoute pathRoute = pathRoutes.get(0);
        RouteInfo agentRoute = agentRoutes.get(0);
        assertEquals(
                InetAddress.getByName(pathRoute.getSrc()).toString(),
                agentRoute.getGateway().toString());
        assertEquals(
                new IpPrefix(pathRoute.getIpPrefix()).getAddress(),
                agentRoute.getDestination().getAddress());
        assertEquals(
                new IpPrefix(pathRoute.getIpPrefix()).getPrefixLength(),
                agentRoute.getDestination().getPrefixLength());

        // route 2. gateway available. src is 0.0.0.0
        pathRoute = pathRoutes.get(1);
        agentRoute = agentRoutes.get(1);
        assertEquals(
                InetAddress.getByName(pathRoute.getGateway()).toString(),
                agentRoute.getGateway().toString());
        assertEquals(
                new IpPrefix(pathRoute.getIpPrefix()).getAddress(),
                agentRoute.getDestination().getAddress());
        assertEquals(
                new IpPrefix(pathRoute.getIpPrefix()).getPrefixLength(),
                agentRoute.getDestination().getPrefixLength());
        // route check end

        // ifname check
        assertEquals(IF_NAME, sysLinkProps.getInterfaceName());
        assertEquals(path.getExtraData(IFNAME), sysLinkProps.getInterfaceName());
        // ifname check end

        // dns check
        List<InetAddress> naDnses = sysLinkProps.getDnsServers();
        assertFalse(naDnses.isEmpty());
        assertEquals(DNS_SIZE, naDnses.size());
        String pathDnses = path.getExtraData(DNS_SERVERS);
        assertEquals(InetAddress.getByName(pathDnses).toString(), naDnses.get(0).toString());
        // dns check end

        // caps check
        NetworkCapabilities naCaps = na.getNetworkCapabilities();
        NetworkCapabilities pathCaps =
                createNetworkCapabilities(
                        path.getExtraData(Constants.ExtraData.NETWORK_CAPABILITY),
                        path.getExtraData(Constants.ExtraData.NETWORK_TRANSPORT));

        assertNotNull(naCaps);
        assertArrayEquals(naCaps.getCapabilities(), pathCaps.getCapabilities());
        assertArrayEquals(naCaps.getTransportTypes(), pathCaps.getTransportTypes());
        // caps check end

        // net score check
        String pathStringScore = path.getExtraData(Constants.ExtraData.NETWORK_SCORE);
        int pathScore = 0;
        assertFalse(TextUtils.isEmpty(pathStringScore));
        try {
            pathScore = Integer.decode(pathStringScore);
        } catch (NumberFormatException e) {
            fail();
        }
        assertEquals(na.getNetworkScore(), pathScore);
        // net score check end

        // network name check
        NetworkInfo info = na.getNetworkInfo();
        assertEquals(path.getExtraData(NETWORK_NAME), info.getSubtypeName());
        // network name check end

        // network type check
        String networkType = path.getExtraData(NETWORK_TYPE);
        int netType = info.getType();
        assertEquals(Integer.parseInt(networkType), netType);
        // network type check end
    }

    private Callable<Boolean> isPathAvailable(ParcelUuid uuid) {
        return () -> ExtNetworkManager.getInstance().getEntity(uuid).isAvailable();
    }

    private Callable<Boolean> isNetworkAgentAvailable() {
        return () -> mConMan.getNetworkAgent() != null;
    }

    private List<LinuxRoute> getRoutesFromLowers(Entity path) {
        List<LinuxRoute> result = Collections.emptyList();
        ExtNetworkManager manager = ExtNetworkManager.getInstance();
        List<Entity> lowers = manager.getLowerEntities(path.getId());

        if (!lowers.isEmpty()) {
            Entity pathNode = lowers.get(0);
            lowers = manager.getLowerEntities(pathNode.getId());
            if (!lowers.isEmpty()) {
                result = lowers.get(0).getExtraData(LinuxRoute.class);
            }
        }
        return result;
    }
}

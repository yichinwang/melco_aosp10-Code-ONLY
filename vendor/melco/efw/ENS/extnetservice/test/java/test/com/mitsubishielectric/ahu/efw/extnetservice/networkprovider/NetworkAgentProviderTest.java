package com.mitsubishielectric.ahu.efw.extnetservice.networkprovider;

import static android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET;
import static android.net.NetworkCapabilities.NET_CAPABILITY_MELCOEXT;
import static android.net.NetworkCapabilities.NET_CAPABILITY_TCU;
import static android.net.NetworkCapabilities.TRANSPORT_ETHERNET;
import static android.net.NetworkCapabilities.TRANSPORT_NCM;
import static android.net.NetworkCapabilities.TRANSPORT_PPP;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TRANSPORT;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TYPE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraDataFlags.ENTITY_READY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.packBits;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.net.NetworkAgent;
import android.net.NetworkCapabilities;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ILinkPropertiesCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeAvailableEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeExtraDataEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeFlagEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import junit.framework.TestCase;
import org.junit.Assert;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.reflect.Whitebox;

public class NetworkAgentProviderTest extends TestCase {

    private ExtNetworkServiceBinder mService;
    private EntityManager mEntityManager;
    private LinkMonitor mLinkMonitor;

    public void testConstructor() {
        Context context = Mockito.mock(Context.class);
        ExtNetworkServiceBinder extNetworkServiceBinder =
                Mockito.mock(ExtNetworkServiceBinder.class);
        NetworkAgentProvider plugin =
                PowerMockito.spy(new NetworkAgentProvider(extNetworkServiceBinder, context));

        Assert.assertEquals(context, Whitebox.getInternalState(plugin, "mContext"));
    }

    public void testOnAdd() {
        Context context = Mockito.mock(Context.class);
        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SCORE, "42");
        entityFull.setFlag(ENTITY_READY, true);
        mEntityManager.addEntity(entityFull, null);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();

        LinkProperties linkProperties = new LinkProperties();

        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });

        networkAgentProvider.onAdd(parcelUuid);
    }

    public void testOnAddDns() throws Exception {
        Context context = Mockito.mock(Context.class);
        ExtNetworkServiceBinder serviceBinder = Mockito.mock(ExtNetworkServiceBinder.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(serviceBinder, context));

        Entity path = new Entity(Entity.EntityType.PATH);
        path.setExtraData(IFNAME, "ppp0");
        path.setExtraData(NETWORK_TYPE, "1");
        path.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        path.setExtraData(Constants.ExtraData.NETWORK_SCORE, "42");
        path.setFlag(ENTITY_READY, true);
        path.setAvailable(true);
        when(serviceBinder.getEntity(eq(path.getId()))).thenReturn(path);

        LinkProperties linkProperties = spy(new LinkProperties());
        when(serviceBinder.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());
        when(serviceBinder.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });

        networkAgentProvider.onAdd(path.getId());
        verify(linkProperties, times(0)).setDnsServers(any());

        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(Constants.ExtraData.DNS_SERVERS, "8.8.8.8 8.8.4.4");
        List<Entity> lowers = Collections.singletonList(link);
        when(serviceBinder.getLowerEntities(path.getId())).thenReturn(lowers);

        networkAgentProvider.onAdd(path.getId());
        verify(linkProperties, times(0)).setDnsServers(any());

        List<InetAddress> dnsList =
                Arrays.asList(InetAddress.getByName("8.8.8.8"), InetAddress.getByName("8.8.4.4"));

        when(serviceBinder.getLowerEntities(any())).thenReturn(lowers);
        networkAgentProvider.onAdd(path.getId());
        verify(linkProperties, times(1)).setDnsServers(eq(dnsList));

        path.setExtraData(Constants.ExtraData.DNS_SERVERS, "unknown_host");
        networkAgentProvider.onAdd(path.getId());
        verify(linkProperties, times(2)).setDnsServers(any());

        path.setExtraData(Constants.ExtraData.DNS_SERVERS, "1.1.1.1");
        when(serviceBinder.getLowerEntities(any())).thenReturn(new ArrayList<>());
        networkAgentProvider.onAdd(path.getId());
        dnsList = Arrays.asList(InetAddress.getByName("1.1.1.1"));
        verify(linkProperties, times(1)).setDnsServers(dnsList);
    }

    public void testOnAddResultOK() {
        Context context = Mockito.mock(Context.class);
        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        NetworkAgentProvider networkAgentProvider = new NetworkAgentProvider(mService, context);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();
        networkAgentProvider.onAdd(parcelUuid);
    }

    public void testOnAddResultError() {
        Context context = Mockito.mock(Context.class);
        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        NetworkAgentProvider networkAgentProvider = new NetworkAgentProvider(mService, context);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_ERROR.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();
        networkAgentProvider.onAdd(parcelUuid);
    }

    public void testOnAddNoNetType() {
        Context context = Mockito.mock(Context.class);
        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "A");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        NetworkAgentProvider networkAgentProvider = new NetworkAgentProvider(mService, context);

        // add entity without network type
        ParcelUuid parcelUuid = entityFull.getId();
        networkAgentProvider.onAdd(parcelUuid);
    }

    public void testOnAddNoNetSubType() {
        Context context = Mockito.mock(Context.class);
        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, null);
        mEntityManager.addEntity(entityFull, null);
        NetworkAgentProvider networkAgentProvider = new NetworkAgentProvider(mService, context);

        // add entity without network type
        ParcelUuid parcelUuid = entityFull.getId();
        networkAgentProvider.onAdd(parcelUuid);
    }

    public void testOnAddNoIfname() {
        Context context = Mockito.mock(Context.class);
        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, null);
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        NetworkAgentProvider networkAgentProvider = new NetworkAgentProvider(mService, context);

        // add entity without ifname
        ParcelUuid parcelUuid = entityFull.getId();
        networkAgentProvider.onAdd(parcelUuid);
    }

    public void testOnAddWithInvalidNetworkScore() {
        Context context = Mockito.mock(Context.class);
        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SCORE, "test");
        mEntityManager.addEntity(entityFull, null);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        ParcelUuid parcelUuid = entityFull.getId();
        LinkProperties linkProperties = new LinkProperties();
        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });
        networkAgentProvider.onAdd(parcelUuid);
    }

    public void testOnRemove() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));

        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();

        LinkProperties linkProperties = new LinkProperties();

        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });

        networkAgentProvider.onAdd(parcelUuid);
        networkAgentProvider.onRemove(parcelUuid);
    }

    public void testOnRemoveNoNetworkAgents() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));
        UUID uuid = UUID.randomUUID();
        networkAgentProvider.onRemove(new ParcelUuid(uuid));
    }

    public void testOnAvailableChange() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));

        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();

        LinkProperties linkProperties = new LinkProperties();

        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });

        networkAgentProvider.onAdd(parcelUuid);
        ChangeAvailableEvent changeAvailableEvent = new ChangeAvailableEvent(true);
        networkAgentProvider.onAvailableChange(parcelUuid, changeAvailableEvent);
    }

    public void testOnAvailableChangeNullEvent() {
        Context context = Mockito.mock(Context.class);
        ExtNetworkServiceBinder extNetworkServiceBinder =
                Mockito.mock(ExtNetworkServiceBinder.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(extNetworkServiceBinder, context));
        UUID uuid = UUID.randomUUID();
        ChangeAvailableEvent changeAvailableEvent = null;
        networkAgentProvider.onAvailableChange(new ParcelUuid(uuid), changeAvailableEvent);
    }

    public void testOnExtraDataChange() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));
        UUID uuid = UUID.randomUUID();
        ChangeExtraDataEvent changeExtraDataEvent =
                new ChangeExtraDataEvent("key", "new_nelue", "old_value");
        networkAgentProvider.onExtraDataChange(new ParcelUuid(uuid), changeExtraDataEvent);

        changeExtraDataEvent = new ChangeExtraDataEvent(NETWORK_CAPABILITY, "28", "27");

        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        entityFull.setFlag(ENTITY_READY, true);
        mEntityManager.addEntity(entityFull, null);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();

        LinkProperties linkProperties = new LinkProperties();

        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });

        networkAgentProvider.onAdd(parcelUuid);
        networkAgentProvider.onExtraDataChange(parcelUuid, changeExtraDataEvent);

        changeExtraDataEvent = new ChangeExtraDataEvent(NETWORK_TYPE, "3", "1");
        networkAgentProvider.onExtraDataChange(parcelUuid, changeExtraDataEvent);
    }

    public void testOnExtraDataChangeCapUpdate() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));

        long testMask = (1L << NET_CAPABILITY_TCU) | (1L << NET_CAPABILITY_INTERNET);
        String testMaskStr = Long.toString(testMask);
        ChangeExtraDataEvent changeExtraDataEvent =
                new ChangeExtraDataEvent(NETWORK_CAPABILITY, testMaskStr, "0");

        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        long transportMask = (1L << TRANSPORT_ETHERNET) | (1L << TRANSPORT_PPP);
        String transportMaskStr = Long.toString(transportMask);
        entityFull.setExtraData(NETWORK_TRANSPORT, transportMaskStr);
        entityFull.setFlag(ENTITY_READY, true);
        entityFull.setAvailable(true);
        mEntityManager.addEntity(entityFull, null);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();

        LinkProperties linkProperties = new LinkProperties();

        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });

        // check cap update 1
        networkAgentProvider.onAdd(parcelUuid);
        networkAgentProvider.onExtraDataChange(parcelUuid, changeExtraDataEvent);
        NetworkCapabilities caps = NetworkAgent.getsCaps();
        assertNotNull(caps);
        long capsMaskAfterChange = packBits(caps.getCapabilities());
        // caps are successfully updated in agent
        assertTrue((capsMaskAfterChange & testMask) != 0);
        // check that transport value survived Cap update
        assertEquals(transportMask, packBits(caps.getTransportTypes()));

        testMask = (1L << NET_CAPABILITY_MELCOEXT);
        // check that caps from previous update don't contain MELCOEXT cap
        assertFalse((capsMaskAfterChange & testMask) != 0);

        testMaskStr = Long.toString(testMask);
        changeExtraDataEvent = new ChangeExtraDataEvent(NETWORK_CAPABILITY, testMaskStr, "0");
        networkAgentProvider.onExtraDataChange(parcelUuid, changeExtraDataEvent);
        caps = NetworkAgent.getsCaps();
        assertNotNull(caps);

        capsMaskAfterChange = packBits(caps.getCapabilities());
        // caps are successfully updated in agent
        assertTrue((capsMaskAfterChange & testMask) != 0);
        // check that transport value survived Cap update
        assertEquals(transportMask, packBits(caps.getTransportTypes()));
    }

    public void testOnExtraDataChangeTransportUpdate() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));

        long testMask = (1L << TRANSPORT_ETHERNET) | (1L << TRANSPORT_PPP);
        String testMaskStr = Long.toString(testMask);
        ChangeExtraDataEvent changeExtraDataEvent =
                new ChangeExtraDataEvent(NETWORK_TRANSPORT, testMaskStr, "0");

        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        long capMask = (1L << NET_CAPABILITY_TCU) | (1L << NET_CAPABILITY_INTERNET);
        String capMaskStr = Long.toString(capMask);
        entityFull.setExtraData(NETWORK_CAPABILITY, capMaskStr);
        entityFull.setFlag(ENTITY_READY, true);
        entityFull.setAvailable(true);
        mEntityManager.addEntity(entityFull, null);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();
        LinkProperties linkProperties = new LinkProperties();
        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });

        networkAgentProvider.onAdd(parcelUuid);
        networkAgentProvider.onExtraDataChange(parcelUuid, changeExtraDataEvent);
        NetworkCapabilities caps = NetworkAgent.getsCaps();
        assertNotNull(caps);
        long transportMaskAfterChange = packBits(caps.getTransportTypes());
        assertTrue((transportMaskAfterChange & testMask) != 0);
        assertEquals(capMask, capMask & packBits(caps.getCapabilities()));

        testMask = (1L << TRANSPORT_NCM);
        assertFalse((transportMaskAfterChange & testMask) != 0);
        testMaskStr = Long.toString(testMask);
        changeExtraDataEvent = new ChangeExtraDataEvent(NETWORK_TRANSPORT, testMaskStr, "0");

        networkAgentProvider.onExtraDataChange(parcelUuid, changeExtraDataEvent);
        caps = NetworkAgent.getsCaps();
        assertNotNull(caps);

        transportMaskAfterChange = packBits(caps.getTransportTypes());
        assertTrue((transportMaskAfterChange & testMask) != 0);
        assertEquals(capMask, capMask & packBits(caps.getCapabilities()));
    }

    public void testOnExtraDataChangeWrongNetCapability() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));
        UUID uuid = UUID.randomUUID();
        ChangeExtraDataEvent changeExtraDataEvent =
                new ChangeExtraDataEvent("key", "new_nelue", "old_value");
        networkAgentProvider.onExtraDataChange(new ParcelUuid(uuid), changeExtraDataEvent);

        changeExtraDataEvent = new ChangeExtraDataEvent(NETWORK_CAPABILITY, "new", "old");

        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();

        LinkProperties linkProperties = new LinkProperties();

        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });

        networkAgentProvider.onAdd(parcelUuid);
        networkAgentProvider.onExtraDataChange(parcelUuid, changeExtraDataEvent);
    }

    public void testOnExtraDataChangeEventNull() {
        Context context = Mockito.mock(Context.class);
        ExtNetworkServiceBinder extNetworkServiceBinder =
                Mockito.mock(ExtNetworkServiceBinder.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(extNetworkServiceBinder, context));
        UUID uuid = UUID.randomUUID();
        ChangeExtraDataEvent changeExtraDataEvent = null;
        networkAgentProvider.onExtraDataChange(new ParcelUuid(uuid), changeExtraDataEvent);
    }

    public void testOnFlagChange() {
        Context context = Mockito.mock(Context.class);
        ExtNetworkServiceBinder extNetworkServiceBinder =
                Mockito.mock(ExtNetworkServiceBinder.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(extNetworkServiceBinder, context));
        UUID uuid = UUID.randomUUID();
        ChangeFlagEvent changeFlagEvent = new ChangeFlagEvent("flag", true);
        networkAgentProvider.onFlagChange(new ParcelUuid(uuid), changeFlagEvent);
    }

    public void testOnFlagChangeEventNull() {
        Context context = Mockito.mock(Context.class);
        ExtNetworkServiceBinder extNetworkServiceBinder =
                Mockito.mock(ExtNetworkServiceBinder.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(extNetworkServiceBinder, context));
        UUID uuid = UUID.randomUUID();
        ChangeFlagEvent changeFlagEvent = new ChangeFlagEvent("flag", true);
        networkAgentProvider.onFlagChange(new ParcelUuid(uuid), null);
    }

    public void testSetLinkProperties() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));

        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();

        LinkProperties linkPropertiesExt = new LinkProperties();

        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkPropertiesExt);
                            return 0;
                        });

        networkAgentProvider.onAdd(parcelUuid);

        android.net.LinkProperties linkProperties = Mockito.mock(android.net.LinkProperties.class);
        Mockito.doReturn("ifname").when(linkProperties).getInterfaceName();
        networkAgentProvider.updateLinkProperties(linkProperties);
        Mockito.doReturn(null).when(linkProperties).getInterfaceName();
        networkAgentProvider.updateLinkProperties(linkProperties);
    }

    public void testSetLinkPropertiesNullTargetAgent() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));

        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "notifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();

        LinkProperties linkPropertiesExt = new LinkProperties();

        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkPropertiesExt);
                            return 0;
                        });

        networkAgentProvider.onAdd(parcelUuid);

        android.net.LinkProperties linkProperties = Mockito.mock(android.net.LinkProperties.class);
        Mockito.doReturn("ifname").when(linkProperties).getInterfaceName();
        networkAgentProvider.updateLinkProperties(linkProperties);
        Mockito.doReturn(null).when(linkProperties).getInterfaceName();
        networkAgentProvider.updateLinkProperties(linkProperties);
    }

    public void testSetLinkPropertiesNullProperties() {
        Context context = Mockito.mock(Context.class);
        ExtNetworkServiceBinder extNetworkServiceBinder =
                Mockito.mock(ExtNetworkServiceBinder.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(extNetworkServiceBinder, context));
        android.net.LinkProperties linkProperties = null;
        networkAgentProvider.updateLinkProperties(linkProperties);
    }

    public void testUnregisterAllNetworkAgents() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));

        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();

        LinkProperties linkProperties = new LinkProperties();

        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });

        networkAgentProvider.onAdd(parcelUuid);
        networkAgentProvider.unregisterAllNetworkAgents();
    }

    public void testUnregisterAllNetworkAgentsNoAgents() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));

        networkAgentProvider.unregisterAllNetworkAgents();
    }

    public void testUpdateNetworkAgentsNoAgents() {
        Context context = Mockito.mock(Context.class);
        ExtNetworkServiceBinder extNetworkServiceBinder =
                Mockito.mock(ExtNetworkServiceBinder.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(extNetworkServiceBinder, context));

        networkAgentProvider.updateNetworkAgents();
    }

    public void testUpdateNetworkAgents() {
        Context context = Mockito.mock(Context.class);
        NetworkAgentProvider networkAgentProvider =
                PowerMockito.spy(new NetworkAgentProvider(mService, context));

        Entity entityFull = new Entity(Entity.EntityType.LINK);
        entityFull.setExtraData(IFNAME, "ifname");
        entityFull.setExtraData(NETWORK_TYPE, "1");
        entityFull.setExtraData(Constants.ExtraData.NETWORK_SUBTYPE, "1");
        mEntityManager.addEntity(entityFull, null);
        when(mService.getLinkProperties(any(), any())).thenReturn(ResultCode.RC_OK.getCode());

        // add entity with all parameters
        ParcelUuid parcelUuid = entityFull.getId();

        LinkProperties linkProperties = new LinkProperties();

        when(mService.getLinkProperties(any(), any()))
                .thenAnswer(
                        invocation -> {
                            ILinkPropertiesCallback.Stub callback =
                                    (ILinkPropertiesCallback.Stub) invocation.getArguments()[1];
                            callback.onLinkPropertiesRetrieve(linkProperties);
                            return 0;
                        });

        networkAgentProvider.onAdd(parcelUuid);
        networkAgentProvider.updateNetworkAgents();
    }

    public void testOnAddWithAbsentEntity() {
        Context context = Mockito.mock(Context.class);
        ExtNetworkServiceBinder binder = Mockito.mock(ExtNetworkServiceBinder.class);
        ParcelUuid uuid = Mockito.mock(ParcelUuid.class);
        Mockito.when(binder.getEntity(uuid)).thenReturn(null);
        NetworkAgentProvider networkAgentProvider = new NetworkAgentProvider(binder, context);
        networkAgentProvider.onAdd(uuid);

        Mockito.verify(binder, times(1)).getEntity(uuid);
        Mockito.verifyNoMoreInteractions(binder);
    }

    @Override
    public void setUp() throws Exception {
        super.setUp();
        mEntityManager = new EntityManager();
        mLinkMonitor = mock(LinkMonitor.class);
        ExtNetworkService service = Mockito.mock(ExtNetworkService.class);
        IExtnetdClient client = Mockito.mock(IExtnetdClient.class);
        mService =
                new ExtNetworkServiceBinder(
                        mLinkMonitor, mEntityManager, service, client, new Context());
    }
}

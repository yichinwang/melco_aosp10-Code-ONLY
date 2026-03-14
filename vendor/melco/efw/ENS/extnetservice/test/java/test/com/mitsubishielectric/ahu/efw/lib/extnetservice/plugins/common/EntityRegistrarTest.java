/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.DEFAULT_POLICY;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.NETWORK_TYPE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.WHEN_ADD;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.NetworkType.TYPE_ETHERNET;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.onFinish;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants.WHEN_ADD_DETECTED;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.net.NetworkCapabilities;
import android.net.NetworkPolicyRule;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinderAdapter;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.PluginCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.parser.base.XmlConfigurationConstants;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class EntityRegistrarTest {

    private static final int MTU = 1380;
    private EntityManager mEntityManager;

    @Spy private final MockServiceBinder mServiceBinder = new MockServiceBinder();

    @Spy private final MockControllerBinder mControllerBinder = new MockControllerBinder();

    @Before
    public void setUp() {
        mEntityManager = new EntityManager();
        mServiceBinder.setDeviceList(Collections.emptyList());
    }

    @Test
    public void testInitEntityRegistrarServiceBinderIsNull() {
        when(mControllerBinder.getService()).thenReturn(null);
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        Assert.assertNotNull(registrar);
        Mockito.verify(mControllerBinder, Mockito.times(1)).asBinder();
        Mockito.verify(mControllerBinder, Mockito.times(1)).getService();
        Mockito.verifyNoMoreInteractions(mControllerBinder);
    }

    @Test
    public void testDefaultLinkEntityRegistrationToEntityManager() {
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        Entity entity = new Entity(Entity.EntityType.LINK);
        registrar.registerEntity(entity, null, new DefaultController(), new PluginCallback());
        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(new EntityQuery().eqType(Entity.EntityType.LINK));
        Assert.assertTrue(mEntities.contains(entity));
    }

    @Test
    public void testDefaultLinkEntityRegistrationWhenAddDetectedNoDevInfo() {
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        Entity entity = new Entity(Entity.EntityType.LINK);
        entity.setExtraData(WHEN_ADD, WHEN_ADD_DETECTED);
        registrar.registerEntity(entity, null, new DefaultController(), new PluginCallback());
        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(new EntityQuery().eqType(Entity.EntityType.LINK));
        Assert.assertTrue(mEntities.contains(entity));
    }

    @Test
    public void testRegisterStartupAndPostponedLinkEntityWithAvailablePciNetworkDevice() {
        NetworkDeviceInformation device = mock(NetworkDeviceInformation.class);
        when(device.getIfname()).thenReturn("eth0");
        when(device.getVendorId()).thenReturn(123);
        mServiceBinder.setDeviceList(Collections.singletonList(device));

        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setExtraData(Constants.ExtraData.IFNAME, "eth\\d+");
        firstLink.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        firstLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        Entity secondLink = new Entity(Entity.EntityType.LINK);
        secondLink.setExtraData(Constants.ExtraData.IFNAME, "eth\\d+");
        secondLink.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        secondLink.setExtraData(Constants.ExtraData.WHEN_ADD, WHEN_ADD_DETECTED);

        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        registrar.registerEntity(
                firstLink, Collections.emptyList(), new DefaultController(), new PluginCallback());
        registrar.registerEntity(
                secondLink, Collections.emptyList(), new DefaultController(), new PluginCallback());

        Mockito.verify(mControllerBinder, Mockito.times(1))
                .addTopEntity(
                        eq(firstLink), eq(Collections.emptyList()),
                        any(IEntityController.class), any(PluginCallback.class));
        Mockito.verify(mControllerBinder, Mockito.times(1))
                .addLinkMonitoringTarget(eq(firstLink.getId()), any(PluginCallback.class));
        Mockito.verify(mControllerBinder, Mockito.times(1))
                .addTopEntity(
                        eq(secondLink), eq(Collections.emptyList()),
                        any(IEntityController.class), any(PluginCallback.class));
        Mockito.verify(mControllerBinder, Mockito.times(1))
                .addLinkMonitoringTarget(eq(secondLink.getId()), any(PluginCallback.class));
    }

    @Test
    public void testRegisterStartupLinkEntityMacIfnameNull() {
        NetworkDeviceInformation device = mock(NetworkDeviceInformation.class);
        when(device.getVendorId()).thenReturn(0x0424);

        mServiceBinder.setDeviceList(Collections.singletonList(device));

        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setExtraData(Constants.ExtraData.VENDOR_ID, "0x0424");
        firstLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);

        Entity secondLink = new Entity(Entity.EntityType.LINK);
        secondLink.setExtraData(Constants.ExtraData.MAC_ADDRESS, "EC:FA:03:00:87:11");
        secondLink.setExtraData(Constants.ExtraData.VENDOR_ID, "0x0424");
        secondLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);

        Entity thirdLink = new Entity(Entity.EntityType.LINK);
        thirdLink.setExtraData(Constants.ExtraData.IFNAME, "eth\\d+");
        thirdLink.setExtraData(Constants.ExtraData.VENDOR_ID, "0x0424");
        thirdLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);

        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        registrar.registerEntity(
                firstLink, Collections.emptyList(), new DefaultController(), new PluginCallback());

        registrar.registerEntity(
                secondLink, Collections.emptyList(), new DefaultController(), new PluginCallback());

        when(device.getIfname()).thenReturn("eth0");
        registrar.registerEntity(
                thirdLink, Collections.emptyList(), new DefaultController(), new PluginCallback());

        Mockito.verify(mControllerBinder, Mockito.times(0))
                .setMacAddress(anyString(), anyString(), any(PluginCallback.class));

        Mockito.verify(mControllerBinder, Mockito.times(0))
                .setMtu(anyString(), anyInt(), any(PluginCallback.class));

        Mockito.verify(mControllerBinder, Mockito.times(3))
                .addTopEntity(
                        any(Entity.class), eq(Collections.emptyList()),
                        any(IEntityController.class), any(PluginCallback.class));
    }

    @Test
    public void testRegisterStartupLinkEntityMacCallbackOk() {
        NetworkDeviceInformation device = mock(NetworkDeviceInformation.class);
        when(device.getIfname()).thenReturn("eth0");
        when(device.getVendorId()).thenReturn(123);
        mServiceBinder.setDeviceList(Collections.singletonList(device));

        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setExtraData(Constants.ExtraData.IFNAME, "eth\\d+");
        firstLink.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        firstLink.setExtraData(Constants.ExtraData.MAC_ADDRESS, "EC:FA:03:00:87:11");
        firstLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);

        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        registrar.registerEntity(
                firstLink, Collections.emptyList(), new DefaultController(), new PluginCallback());

        Mockito.verify(mControllerBinder, Mockito.times(1))
                .setMacAddress(eq("eth0"), eq("EC:FA:03:00:87:11"), any(PluginCallback.class));
    }

    @Test
    public void testRegisterStartupLinkEntityMacCallbackError() {
        NetworkDeviceInformation device = mock(NetworkDeviceInformation.class);
        when(device.getIfname()).thenReturn("eth0");
        when(device.getVendorId()).thenReturn(123);
        mServiceBinder.setDeviceList(Collections.singletonList(device));

        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setExtraData(Constants.ExtraData.IFNAME, "eth\\d+");
        firstLink.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        firstLink.setExtraData(Constants.ExtraData.MAC_ADDRESS, "EC:FA:03:00:87:11");
        firstLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);

        Mockito.doAnswer(
                        invocation -> {
                            IResultCallback callback = invocation.getArgument(2);
                            callback.onFinish(ResultCode.RC_ERROR.getCode(), null);
                            return null;
                        })
                .when(mControllerBinder)
                .setMacAddress(anyString(), anyString(), any(PluginCallback.class));

        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);

        registrar.registerEntity(
                firstLink, Collections.emptyList(), new DefaultController(), new PluginCallback());

        Mockito.verify(mControllerBinder, Mockito.times(1))
                .setMacAddress(eq("eth0"), eq("EC:FA:03:00:87:11"), any(PluginCallback.class));
    }

    @Test
    public void testRegisterStartupLinkEntityMtuCallbackOk() {
        NetworkDeviceInformation device = mock(NetworkDeviceInformation.class);
        when(device.getIfname()).thenReturn("eth0");
        when(device.getVendorId()).thenReturn(123);
        mServiceBinder.setDeviceList(Collections.singletonList(device));

        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        firstLink.setExtraData(Constants.ExtraData.MTU, String.valueOf(MTU));
        firstLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);

        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        registrar.registerEntity(
                firstLink, Collections.emptyList(), new DefaultController(), new PluginCallback());

        Mockito.verify(mControllerBinder, Mockito.times(1))
                .setMtu(eq("eth0"), eq(MTU), any(PluginCallback.class));
    }

    @Test
    public void testRegisterStartupLinkEntityMtuCallbackError() {
        NetworkDeviceInformation device = mock(NetworkDeviceInformation.class);
        when(device.getIfname()).thenReturn("eth0");
        when(device.getVendorId()).thenReturn(123);
        mServiceBinder.setDeviceList(Collections.singletonList(device));

        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        firstLink.setExtraData(Constants.ExtraData.MTU, String.valueOf(MTU));
        firstLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);

        Mockito.doAnswer(
                        invocation -> {
                            IResultCallback callback = invocation.getArgument(2);
                            callback.onFinish(ResultCode.RC_ERROR.getCode(), null);
                            return null;
                        })
                .when(mControllerBinder)
                .setMtu(anyString(), anyInt(), any(PluginCallback.class));

        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);

        registrar.registerEntity(
                firstLink, Collections.emptyList(), new DefaultController(), new PluginCallback());

        Mockito.verify(mControllerBinder, Mockito.times(1))
                .setMtu(eq("eth0"), eq(MTU), any(PluginCallback.class));
    }

    @Test
    public void testRegisterStartupWithNetConfig() {
        NetworkDeviceInformation device = mock(NetworkDeviceInformation.class);
        when(device.getIfname()).thenReturn("eth0");
        when(device.getVendorId()).thenReturn(123);
        mServiceBinder.setDeviceList(Collections.singletonList(device));

        Entity firstLink = new Entity(Entity.EntityType.LINK);
        firstLink.setExtraData(Constants.ExtraData.IFNAME, "eth\\d+");
        firstLink.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        firstLink.setExtraData(Constants.ExtraData.IP_PREFIX, "10.10.10.10/16");
        firstLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        firstLink.setExtraData(NetFilterCommand.class, getNetFilterCommand());

        Entity secondLink = new Entity(Entity.EntityType.LINK);
        secondLink.setExtraData(Constants.ExtraData.IFNAME, "eth\\d+");
        secondLink.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        secondLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        secondLink.setExtraData(NetFilterCommand.class, getNetFilterCommand());

        Entity thirdLink = new Entity(Entity.EntityType.LINK);
        thirdLink.setExtraData(Constants.ExtraData.IFNAME, "eth\\d+");
        thirdLink.setExtraData(Constants.ExtraData.VENDOR_ID, "123");
        thirdLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        NetFilterCommand cmd = getNetFilterCommand();
        cmd.setTemplate("-o {IFNAME}");
        thirdLink.setExtraData(NetFilterCommand.class, cmd);

        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        registrar.registerEntity(
                firstLink, Collections.emptyList(), new DefaultController(), new PluginCallback());
        registrar.registerEntity(
                secondLink, Collections.emptyList(), new DefaultController(), new PluginCallback());
        registrar.registerEntity(
                thirdLink, Collections.emptyList(), new DefaultController(), new PluginCallback());

        Assert.assertEquals(
                "-o eth0 -x 10.10.10.10/16",
                firstLink.getExtraData(NetFilterCommand.class).get(0).getTemplate());
        Assert.assertTrue(secondLink.getExtraData(NetFilterCommand.class).isEmpty());
        Assert.assertEquals(
                "-o eth0", thirdLink.getExtraData(NetFilterCommand.class).get(0).getTemplate());
    }

    private NetFilterCommand getNetFilterCommand() {
        NetFilterCommand command = new NetFilterCommand();
        command.setTemplate("-o {IFNAME} -x {IPADDR}")
                .setAction(NetFilterCommand.Action.INSERT)
                .setTarget(NetFilterCommand.Target.ACCEPT)
                .setChain(NetFilterCommand.Chain.OUTPUT);
        return command;
    }

    @Test
    public void testDefaultUpperEntityRegistrationToEntityManager() {
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        Entity entity = new Entity(Entity.EntityType.PATHNODE);
        registrar.registerEntity(entity, null, new DefaultController(), new PluginCallback());
        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(
                        new EntityQuery().eqType(Entity.EntityType.PATHNODE));
        Assert.assertTrue(mEntities.contains(entity));
    }

    @Test
    public void testRegisterUpperEntityWithPostponedLowersDetection() {
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        Entity targetEntity = new Entity(Entity.EntityType.PATHNODE);
        targetEntity.setExtraData(Constants.ExtraData.LOWERS, "Link_1");
        registrar.registerEntity(targetEntity, null, new DefaultController(), new PluginCallback());
        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(
                        new EntityQuery().eqType(Entity.EntityType.PATHNODE));
        Assert.assertTrue(mEntities.isEmpty());

        Entity lowerLink = new Entity(Entity.EntityType.LINK);
        lowerLink.setName("Link_1");
        registrar.registerEntity(lowerLink, null, new DefaultController(), new PluginCallback());

        Mockito.verify(mControllerBinder, Mockito.times(1))
                .addTopEntity(
                        eq(targetEntity), eq(Collections.singletonList(lowerLink.getId())),
                        any(IEntityController.class), any(PluginCallback.class));
    }

    @Test
    public void testRegisterUpperEntityLowerFoundAndReady() {
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);

        Entity lowerLink = new Entity(Entity.EntityType.LINK);
        lowerLink.setName("Link_1");
        lowerLink.setFlag(Constants.ExtraDataFlags.ENTITY_READY, true);
        registrar.registerEntity(lowerLink, null, new DefaultController(), new PluginCallback());

        Entity targetEntity = new Entity(Entity.EntityType.PATHNODE);
        targetEntity.setExtraData(Constants.ExtraData.LOWERS, "Link_1");
        registrar.registerEntity(targetEntity, null, new DefaultController(), new PluginCallback());

        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(
                        new EntityQuery().eqType(Entity.EntityType.PATHNODE));
        Assert.assertEquals(targetEntity, mEntities.iterator().next());
        Mockito.verify(mControllerBinder, Mockito.times(1))
                .addTopEntity(
                        eq(targetEntity), eq(Collections.singletonList(lowerLink.getId())),
                        any(IEntityController.class), any(PluginCallback.class));
    }

    @Test
    public void testRegisterUpperEntityLowerEntityIsNotReady() {
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);

        Entity lowerLink = new Entity(Entity.EntityType.LINK);
        lowerLink.setName("Link_1");
        lowerLink.setFlag(Constants.ExtraDataFlags.ENTITY_READY, false);
        registrar.registerEntity(lowerLink, null, new DefaultController(), new PluginCallback());

        Entity targetEntity = new Entity(Entity.EntityType.PATHNODE);
        targetEntity.setExtraData(Constants.ExtraData.LOWERS, "Link_1");
        registrar.registerEntity(targetEntity, null, new DefaultController(), new PluginCallback());

        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(
                        new EntityQuery().eqType(Entity.EntityType.PATHNODE));
        Assert.assertEquals(targetEntity, mEntities.iterator().next());
        Mockito.verify(mControllerBinder, Mockito.times(1))
                .addTopEntity(
                        eq(targetEntity), eq(Collections.singletonList(lowerLink.getId())),
                        any(IEntityController.class), any(PluginCallback.class));
        Mockito.verify(mServiceBinder, Mockito.times(1))
                .registerEntityEventListener(
                        any(LowerEntitiesHandler.class), any(EntityQuery.class));
    }

    @Test
    public void testRegisterUpperEntityWithDefinedLowerIds() {
        Entity targetEntity = new Entity(Entity.EntityType.PATHNODE);
        targetEntity.setExtraData(Constants.ExtraData.LOWERS, "Link_1");
        Entity lowerLink = new Entity(Entity.EntityType.LINK);

        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        registrar.registerEntity(lowerLink, null, new DefaultController(), new PluginCallback());
        registrar.registerEntity(
                targetEntity,
                Collections.singletonList(lowerLink.getId()),
                new DefaultController(),
                new PluginCallback());

        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(
                        new EntityQuery().eqType(Entity.EntityType.PATHNODE));
        Assert.assertEquals(targetEntity, mEntities.iterator().next());
        Mockito.verify(mControllerBinder, Mockito.times(1))
                .addTopEntity(
                        eq(targetEntity), eq(Collections.singletonList(lowerLink.getId())),
                        any(IEntityController.class), any(PluginCallback.class));
    }

    @Test
    public void testRegisterPostponedEntityWithInappropriateExtraData() {
        Entity lowerLink = new Entity(Entity.EntityType.LINK);
        lowerLink.setExtraData(
                Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        registrar.registerPostponedUsbLink(
                lowerLink, new DefaultController(), new PluginCallback());

        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(new EntityQuery().eqType(Entity.EntityType.LINK));
        Assert.assertTrue(mEntities.isEmpty());
        Mockito.verify(mControllerBinder, Mockito.times(1)).asBinder();
        Mockito.verify(mControllerBinder, Mockito.times(2)).getService();
        Mockito.verifyNoMoreInteractions(mControllerBinder);
    }

    @Test
    public void testRegisterPostponedUsbLink() {
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(Constants.ExtraData.WHEN_ADD, WHEN_ADD_DETECTED);
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        registrar.registerPostponedUsbLink(link, new DefaultController(), new PluginCallback());

        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(new EntityQuery().eqType(Entity.EntityType.LINK));
        Assert.assertEquals(link, mEntities.iterator().next());
        Mockito.verify(mControllerBinder, Mockito.times(1))
                .addTopEntity(
                        eq(link), eq(Collections.emptyList()),
                        any(IEntityController.class), any(PluginCallback.class));
        Mockito.verify(mServiceBinder, Mockito.times(1))
                .registerEntityEventListener(
                        any(PostponedLinkEntityHandler.class), any(EntityQuery.class));
    }

    @Test
    public void testRegisterUsbLinkStartupStrategy() {
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(Constants.ExtraData.WHEN_ADD, XmlConfigurationConstants.WHEN_ADD_STARTUP);
        link.setExtraData(Constants.ExtraData.BUS_TYPE, "usb");
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        registrar.registerEntity(
                link, Collections.emptyList(), new DefaultController(), new PluginCallback());

        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(new EntityQuery().eqType(Entity.EntityType.LINK));
        Assert.assertEquals(link, mEntities.iterator().next());
        Mockito.verify(mControllerBinder, Mockito.times(1))
                .addTopEntity(
                        eq(link), eq(Collections.emptyList()),
                        any(IEntityController.class), any(PluginCallback.class));
        Mockito.verify(mServiceBinder, Mockito.times(1))
                .registerEntityEventListener(
                        any(PostponedLinkEntityHandler.class), any(EntityQuery.class));
    }

    @Test
    public void testRegisterUsbLinkDetectedStrategy() {
        Entity link = new Entity(Entity.EntityType.LINK);
        link.setExtraData(Constants.ExtraData.WHEN_ADD, WHEN_ADD_DETECTED);
        link.setExtraData(Constants.ExtraData.BUS_TYPE, "usb");
        EntityRegistrar registrar = new EntityRegistrar(mControllerBinder);
        registrar.registerEntity(
                link, Collections.emptyList(), new DefaultController(), new PluginCallback());

        List<Entity> mEntities =
                mEntityManager.getEntitiesByQuery(new EntityQuery().eqType(Entity.EntityType.LINK));
        Assert.assertTrue(mEntities.isEmpty());
        Mockito.verify(mServiceBinder, Mockito.times(1))
                .registerEntityEventListener(
                        any(PostponedLinkEntityHandler.class), any(EntityQuery.class));
    }

    @Test
    public void testRestrictionPoliciesRegistration() {
        int type = TYPE_ETHERNET;
        String defaultPolicy = "deny";
        NetworkPolicyRule rule = mock(NetworkPolicyRule.class);

        Entity targetPath = new Entity(Entity.EntityType.PATH);
        targetPath.setExtraData(NETWORK_TYPE, Integer.toString(type));
        targetPath.setExtraData(DEFAULT_POLICY, defaultPolicy);
        targetPath.setExtraData(NetworkPolicyRule.class, rule);

        EntityRegistrar entityRegistrar = new EntityRegistrar(mControllerBinder);
        entityRegistrar.registerEntity(
                targetPath, Collections.emptyList(), new DefaultController(), new PluginCallback());
        Mockito.verify(mControllerBinder)
                .setDefaultPolicy(
                        eq(type),
                        any(NetworkCapabilities.class),
                        eq(true),
                        any(IResultCallback.class));
        Mockito.verify(mControllerBinder)
                .replacePolicies(
                        eq(type),
                        any(NetworkCapabilities.class),
                        eq(Collections.singletonList(rule)),
                        any(IResultCallback.class));
    }

    private class MockServiceBinder extends ExtNetworkServiceBinderAdapter {

        private List<NetworkDeviceInformation> mDevices = Collections.emptyList();

        @Override
        public List<NetworkDeviceInformation> getAllNetworksDeviceInformation() {
            return mDevices;
        }

        @Override
        public List<Entity> getEntitiesByQuery(EntityQuery entityQuery) {
            return mEntityManager.getEntitiesByQuery(entityQuery);
        }

        @Override
        public Entity getEntity(ParcelUuid parcelUuid) {
            Entity result = null;
            if (parcelUuid != null) {
                List<Entity> entities =
                        mEntityManager.getEntitiesByQuery(new EntityQuery().eqId(parcelUuid));
                if (!entities.isEmpty()) {
                    result = entities.iterator().next();
                }
            }
            return result;
        }

        @Override
        public List<Entity> getLowerEntities(ParcelUuid parcelUuid) {
            return mEntityManager.getLowerEntities(parcelUuid);
        }

        @Override
        public List<Entity> getUpperEntities(ParcelUuid parcelUuid) {
            return mEntityManager.getUpperEntities(parcelUuid);
        }

        @Override
        public int registerEntityEventListener(IEntityEventListener listener, EntityQuery filter) {
            ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
            if (listener != null) {
                result = mEntityManager.registerListener(listener, filter);
            }
            return result.getCode();
        }

        public void setDeviceList(List<NetworkDeviceInformation> devices) {
            mDevices = new ArrayList<>(devices);
        }
    }

    private class MockControllerBinder extends ExtNetworkControllerBinderAdapter {

        @Override
        public void addEntity(Entity entity, IEntityController controller, IResultCallback cb) {
            ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
            if (entity != null) {
                result = mEntityManager.addEntity(entity, controller);
            }
            onFinish(cb, result, null);
        }

        @Override
        public void addTopEntity(
                Entity top,
                List<ParcelUuid> lowerIds,
                IEntityController controller,
                IResultCallback cb) {

            ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
            if (top != null && lowerIds != null) {
                result = mEntityManager.addTopEntity(top, lowerIds, controller);
            }
            onFinish(cb, result, null);
        }

        @Override
        public void removeEntity(ParcelUuid uuid, IResultCallback cb) {
            ResultCode result = mEntityManager.removeEntity(uuid);
            onFinish(cb, result, null);
        }

        @Override
        public void setExtraData(ParcelUuid uuid, String key, String value, IResultCallback cb) {
            ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
            if (key != null) {
                result = mEntityManager.setExtraData(uuid, key, value);
            }
            onFinish(cb, result, null);
        }

        @Override
        public void setFlag(ParcelUuid uuid, String flag, boolean add, IResultCallback cb) {
            ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
            if (flag != null) {
                result = mEntityManager.setFlag(uuid, flag, add);
            }
            onFinish(cb, result, null);
        }

        @Override
        public int setAvailableWithoutRequest(ParcelUuid uuid, boolean available) {
            return mEntityManager.setAvailableWithoutRequest(uuid, available).getCode();
        }

        @Override
        public int setExtraDataWithoutRequest(ParcelUuid uuid, String key, String value) {
            ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
            if (key != null) {
                result = mEntityManager.setExtraDataWithoutRequest(uuid, key, value);
            }

            return result.getCode();
        }

        @Override
        public int setFlagWithoutRequest(ParcelUuid uuid, String flag, boolean add) {
            ResultCode result = ResultCode.RC_INCORRECT_PARAMETERS;
            if (flag != null) {
                result = mEntityManager.setFlagWithoutRequest(uuid, flag, add);
            }

            return result.getCode();
        }

        @Override
        public IExtNetworkServiceBinder getService() {
            return mServiceBinder;
        }
    }
}

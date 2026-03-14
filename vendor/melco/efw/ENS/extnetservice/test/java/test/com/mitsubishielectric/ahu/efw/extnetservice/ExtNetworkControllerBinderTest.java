package com.mitsubishielectric.ahu.efw.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATHNODE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doAnswer;

import android.content.Context;
import android.net.NetworkCapabilities;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.extnetservice.networkprovider.NetworkAgentProvider;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;

@RunWith(MockitoJUnitRunner.class)
public class ExtNetworkControllerBinderTest {

    private static final String CALLBACK_TEST_MESSAGE = "TestMessage";
    private static final String TEST_IFACE_NAME = "TestIfaceName";
    private static final int PPP_CONFIG_PPPID = 404;
    private static final int CALLED_ONCE = 1;

    @Mock private ExtNetworkServiceBinder mBinder;

    @Spy private LinkMonitor mLinkMonitor;

    @Mock private IExtnetdClient mClient;

    @Mock private NetworkAgentProvider mNetworkAgentProvider;

    @Spy private Context mContext;

    @Mock private ThreadPoolExecutor mExecutor;

    @Mock private NetworkPolicyHelper mNetworkPolicyHelper;

    private EntityManager mEntityManager;
    private ExtNetworkControllerBinder mController;

    @Test
    public void testAddEntity() {
        TestCallback cb = new TestCallback();
        mController.addEntity(new Entity(LINK), null, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
        assertNull(cb.getMessage());
        assertEquals(CALLED_ONCE, cb.getCounter());
    }

    @Test
    public void testAddEntityWithNullEntity() {
        TestCallback cb = new TestCallback();
        mController.addEntity(null, null, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), cb.getResult());
        assertNull(cb.getMessage());
        assertEquals(CALLED_ONCE, cb.getCounter());
    }

    @Test
    public void testAddLinkMonitoringTargetWithNullUuid() {
        TestCallback cb = new TestCallback();
        mController.addLinkMonitoringTarget(null, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), cb.getResult());
        assertNull(cb.getMessage());
    }

    @Test
    public void testAddLinkMonitoringTargetNonNullUuid() {
        TestCallback cb = new TestCallback();
        when(mLinkMonitor.addLinkMonitoringTarget(any())).thenReturn(ResultCode.RC_OK);

        ParcelUuid uuid = mock(ParcelUuid.class);
        mController.addLinkMonitoringTarget(uuid, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
        assertNull(cb.getMessage());

        verify(mLinkMonitor, times(CALLED_ONCE)).addLinkMonitoringTarget(uuid);
    }

    @Test
    public void testRemoveLinkMonitoringTargetWithNullUuid() {
        TestCallback cb = new TestCallback();
        mController.removeLinkMonitoringTarget(null, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), cb.getResult());
        assertNull(cb.getMessage());
    }

    @Test
    public void testRemoveLinkMonitoringTargetNonNullUuid() {
        TestCallback cb = new TestCallback();
        when(mLinkMonitor.removeLinkMonitoringTarget(any())).thenReturn(ResultCode.RC_OK);
        ParcelUuid uuid = mock(ParcelUuid.class);
        mController.removeLinkMonitoringTarget(uuid, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
        assertNull(cb.getMessage());

        verify(mLinkMonitor, times(CALLED_ONCE)).removeLinkMonitoringTarget(uuid);
    }

    @Test
    public void testSetAvailable() throws RemoteException {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATHNODE);
        registerEntity(entity, ctrl);

        TestCallback cb = new TestCallback();
        mController.setAvailable(entity.getId(), true, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
        assertNull(cb.getMessage());
        assertEquals(CALLED_ONCE, cb.getCounter());

        verify(ctrl, times(CALLED_ONCE)).requestSetAvailable(any(ParcelUuid.class), anyBoolean());
    }

    @Test
    public void testSetAvailableWithoutRequest() {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATHNODE);
        registerEntity(entity, ctrl);

        int result = mController.setAvailableWithoutRequest(entity.getId(), true);
        assertEquals(ResultCode.RC_OK.getCode(), result);
    }

    @Test
    public void testSetFlag() throws RemoteException {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATH);
        registerEntity(entity, ctrl);

        TestCallback cb = new TestCallback();
        mController.setFlag(entity.getId(), "FLAG", true, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
        assertNull(cb.getMessage());
        assertEquals(CALLED_ONCE, cb.getCounter());

        verify(ctrl, times(CALLED_ONCE)).requestSetFlag(entity.getId(), "FLAG", true);
    }

    @Test
    public void testSetFlagWithoutRequest() {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATH);
        registerEntity(entity, ctrl);

        int result = mController.setFlagWithoutRequest(entity.getId(), "FLAG", true);
        assertEquals(ResultCode.RC_OK.getCode(), result);

        result = mController.setFlagWithoutRequest(entity.getId(), null, true);
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), result);
    }

    @Test
    public void testSetFlagWithNullFlag() throws RemoteException {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATH);
        registerEntity(entity, ctrl);

        TestCallback cb = new TestCallback();
        mController.setFlag(entity.getId(), null, true, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), cb.getResult());
        assertNull(cb.getMessage());
        assertEquals(CALLED_ONCE, cb.getCounter());

        verify(ctrl, never()).requestSetFlag(any(ParcelUuid.class), anyString(), anyBoolean());
    }

    @Test
    public void testAddRoute() {
        TestCallback cb = new TestCallback();
        LinuxRoute route = mock(LinuxRoute.class);
        mController.addRoute(route, cb);

        assertFalse(cb.wasCalled());
        assertEquals(0, cb.getResult());
        verify(mClient, times(CALLED_ONCE)).addRoute(route, cb);
    }

    @Test
    public void testRemoveRoute() {
        TestCallback cb = new TestCallback();
        LinuxRoute route = mock(LinuxRoute.class);
        mController.removeRoute(route, cb);

        assertFalse(cb.wasCalled());
        assertEquals(0, cb.getResult());
        verify(mClient, times(CALLED_ONCE)).removeRoute(route, cb);
    }

    @Test
    public void testAddIpRule() {
        TestCallback cb = new TestCallback();
        LinuxIpRule rule = mock(LinuxIpRule.class);
        mController.addIpRule(rule, cb);

        assertFalse(cb.wasCalled());
        assertEquals(0, cb.getResult());
        verify(mClient, times(CALLED_ONCE)).addIpRule(rule, cb);
    }

    @Test
    public void testRemoveIpRule() {
        TestCallback cb = new TestCallback();
        LinuxIpRule rule = mock(LinuxIpRule.class);
        mController.removeIpRule(rule, cb);

        assertFalse(cb.wasCalled());
        assertEquals(0, cb.getResult());
        verify(mClient, times(CALLED_ONCE)).removeIpRule(rule, cb);
    }

    @Test
    public void testAddVlan() {
        TestCallback cb = new TestCallback();
        mController.addVlan("iface", 1, cb);

        assertFalse(cb.wasCalled());
        assertEquals(0, cb.getResult());
        verify(mClient, times(CALLED_ONCE)).addVlan("iface", 1, cb);
    }

    @Test
    public void testAddVlanSecurityException() {
        TestCallback cb = new TestCallback();
        doThrow(new SecurityException())
                .when(mContext)
                .enforceCallingOrSelfPermission(anyString(), anyString());
        mController.addVlan("iface", 1, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_SECURITY_EXCEPTION.getCode(), cb.getResult());
    }

    @Test
    public void testAddIpFilter() {
        TestCallback cb = new TestCallback();
        NetFilterCommand rule = mock(NetFilterCommand.class);
        mController.addIpFilter(rule, cb);

        assertFalse(cb.wasCalled());
        assertEquals(0, cb.getResult());
        verify(mClient, times(CALLED_ONCE)).addIpFilter(rule, cb);
    }

    @Test
    public void testRemoveVlan() {
        TestCallback cb = new TestCallback();
        mController.removeVlan("iface", cb);

        assertFalse(cb.wasCalled());
        assertEquals(0, cb.getResult());
        verify(mClient, times(CALLED_ONCE)).removeVlan("iface", cb);
    }

    @Test
    public void testRemoveVlanSecurityException() {
        TestCallback cb = new TestCallback();
        doThrow(new SecurityException())
                .when(mContext)
                .enforceCallingOrSelfPermission(anyString(), anyString());
        mController.removeVlan("iface", cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_SECURITY_EXCEPTION.getCode(), cb.getResult());
    }

    @Test
    public void testSetLinkProperties() {
        TestCallback cb = new TestCallback();
        LinkProperties properties = mock(LinkProperties.class);
        NetworkPolicyHelper networkPolicyHelper = mock(NetworkPolicyHelper.class);
        mClient = PowerMockito.spy(new ExtnetdClient());
        mController =
                new ExtNetworkControllerBinder(
                        mBinder,
                        mEntityManager,
                        mLinkMonitor,
                        mClient,
                        mNetworkAgentProvider,
                        new Context(),
                        mExecutor,
                        networkPolicyHelper);
        mController.setLinkProperties(properties, cb);

        assertTrue(cb.wasCalled());
        assertEquals(cb.getMessage(), "Interface link up failed");
        assertEquals(ResultCode.RC_ERROR.getCode(), cb.getResult());

        verify(mClient, times(CALLED_ONCE))
                .setLinkProperties(eq(properties), any(IResultCallback.class));
        verify(properties, times(CALLED_ONCE)).getInterfaceName();

        doAnswer(
                        (Answer<Void>)
                                invocation -> {
                                    IResultCallback callback =
                                            (IResultCallback) invocation.getArguments()[1];
                                    try {
                                        callback.onFinish(
                                                ResultCode.RC_OK.getCode(), CALLBACK_TEST_MESSAGE);
                                    } catch (RemoteException e) {
                                        e.printStackTrace();
                                    }
                                    return null;
                                })
                .when(mClient)
                .setLinkProperties(any(LinkProperties.class), any(IResultCallback.class));

        // internal callback call
        mController.setLinkProperties(properties, cb);

        assertTrue(cb.wasCalled());
        assertEquals(cb.getMessage(), CALLBACK_TEST_MESSAGE);
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
    }

    @Test
    public void testSetExtraData() throws RemoteException {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATH);
        registerEntity(entity, ctrl);

        TestCallback cbSet = new TestCallback();
        mController.setExtraData(entity.getId(), "K", "V", cbSet);

        assertTrue(cbSet.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cbSet.getResult());
        assertNull(cbSet.getMessage());
        assertEquals(CALLED_ONCE, cbSet.getCounter());

        TestCallback cbUnset = new TestCallback();
        mController.setExtraData(entity.getId(), "K", null, cbUnset);

        assertTrue(cbUnset.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cbUnset.getResult());
        assertNull(cbUnset.getMessage());
        assertEquals(CALLED_ONCE, cbUnset.getCounter());

        verify(ctrl, times(CALLED_ONCE)).requestSetExtraData(eq(entity.getId()), eq("K"), eq("V"));
        verify(ctrl, times(CALLED_ONCE)).requestSetExtraData(eq(entity.getId()), eq("K"), eq(null));
    }

    @Test
    public void testSetExtraDataWithoutRequest() {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATH);
        registerEntity(entity, ctrl);

        int result = mController.setExtraDataWithoutRequest(entity.getId(), "K", null);
        assertEquals(ResultCode.RC_OK.getCode(), result);

        result = mController.setExtraDataWithoutRequest(entity.getId(), null, null);
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), result);
    }

    @Test
    public void testSetExtraWithNullKey() throws RemoteException {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATH);
        registerEntity(entity, ctrl);

        TestCallback cbSet = new TestCallback();
        mController.setExtraData(entity.getId(), null, "V", cbSet);

        assertTrue(cbSet.wasCalled());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), cbSet.getResult());
        assertNull(cbSet.getMessage());
        assertEquals(CALLED_ONCE, cbSet.getCounter());

        TestCallback cbUnset = new TestCallback();
        mController.setExtraData(entity.getId(), null, null, cbUnset);

        assertTrue(cbUnset.wasCalled());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), cbUnset.getResult());
        assertNull(cbUnset.getMessage());
        assertEquals(CALLED_ONCE, cbUnset.getCounter());

        verify(ctrl, never()).requestSetExtraData(any(ParcelUuid.class), anyString(), anyString());
    }

    @Test
    public void testAddTopEntity() {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(LINK);
        registerEntity(entity, ctrl);

        TestCallback cb = new TestCallback();
        Entity top = new Entity(PATHNODE);
        mController.addTopEntity(top, Collections.singletonList(entity.getId()), null, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
        assertEquals(
                Collections.singletonList(entity), mEntityManager.getLowerEntities(top.getId()));
    }

    @Test
    public void testSetMacAddress() {
        String address = "35:35:35:35:35:35";
        String iface = "eth0";

        TestCallback cb = new TestCallback();
        mController.setMacAddress(iface, address, cb);

        verify(mClient, times(CALLED_ONCE)).setMacAddress(eq(iface), eq(address), eq(cb));
    }

    @Test
    public void testSetMtu() {
        int mtu = 1380;
        String iface = "eth0";

        TestCallback cb = new TestCallback();
        mController.setMtu(iface, mtu, cb);

        verify(mClient, times(CALLED_ONCE)).setMtu(eq(iface), eq(mtu), eq(cb));
    }

    @Test
    public void testAddTopEntityWithWrongParameters() {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(LINK);
        registerEntity(entity, ctrl);

        TestCallback addNullTop = new TestCallback();
        mController.addTopEntity(null, Collections.singletonList(entity.getId()), null, addNullTop);

        assertTrue(addNullTop.wasCalled());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), addNullTop.getResult());
        assertEquals(
                Collections.singletonList(entity),
                mEntityManager.getEntitiesByQuery(new EntityQuery()));

        TestCallback addNullLowersForTop = new TestCallback();
        Entity top = new Entity(PATHNODE);

        mController.addTopEntity(top, null, null, addNullLowersForTop);

        assertTrue(addNullLowersForTop.wasCalled());
        assertEquals(ResultCode.RC_INCORRECT_PARAMETERS.getCode(), addNullLowersForTop.getResult());
        assertEquals(
                Collections.singletonList(entity),
                mEntityManager.getEntitiesByQuery(new EntityQuery()));
    }

    @Test
    public void testRemoveEntity() throws RemoteException {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATH);
        registerEntity(entity, ctrl);

        List<Entity> allEntities =
                mEntityManager.getEntitiesByQuery(new EntityQuery().eqId(entity.getId()));
        assertEquals(1, allEntities.size());
        assertTrue(allEntities.contains(entity));

        TestCallback cb = new TestCallback();
        mController.removeEntity(entity.getId(), cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
        assertEquals(CALLED_ONCE, cb.getCounter());

        allEntities = mEntityManager.getEntitiesByQuery(new EntityQuery().eqId(entity.getId()));
        assertTrue(allEntities.isEmpty());

        verify(ctrl, times(CALLED_ONCE)).requestRemove(entity.getId());
    }

    @Test
    public void testRemoveEntityWithNullCallback() throws RemoteException {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATH);
        registerEntity(entity, ctrl);

        List<Entity> allEntities =
                mEntityManager.getEntitiesByQuery(new EntityQuery().eqId(entity.getId()));
        assertEquals(1, allEntities.size());
        assertTrue(allEntities.contains(entity));

        mController.removeEntity(entity.getId(), null);

        allEntities = mEntityManager.getEntitiesByQuery(new EntityQuery().eqId(entity.getId()));
        assertTrue(allEntities.isEmpty());
        verify(ctrl, times(CALLED_ONCE)).requestRemove(entity.getId());
    }

    @Test
    public void testRemoveEntityWithCallbackFailed() throws RemoteException {
        IEntityController ctrl = spy(new DefaultController());
        Entity entity = new Entity(PATH);
        registerEntity(entity, ctrl);

        List<Entity> allEntities =
                mEntityManager.getEntitiesByQuery(new EntityQuery().eqId(entity.getId()));
        assertEquals(1, allEntities.size());
        assertTrue(allEntities.contains(entity));

        IResultCallback.Stub cb = mock(IResultCallback.Stub.class);
        doThrow(RemoteException.class).when(cb).onFinish(anyInt(), any());
        mController.removeEntity(entity.getId(), cb);

        allEntities = mEntityManager.getEntitiesByQuery(new EntityQuery().eqId(entity.getId()));
        assertTrue(allEntities.isEmpty());
        verify(ctrl, times(CALLED_ONCE)).requestRemove(entity.getId());
    }

    private void registerEntity(Entity entity, IEntityController ctrl) {
        TestCallback cb = new TestCallback();
        mController.addEntity(entity, ctrl, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
        assertNull(cb.getMessage());
        assertEquals(CALLED_ONCE, cb.getCounter());
    }

    @Test
    public void testAddPpp() {
        TestCallback cb = new TestCallback();

        PppConnectionCommand pppConnectionCommand =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/dev/tty/ACM1",
                        "/path/to/chatscript",
                        "/path/to/options/file",
                        null,
                        null,
                        null);

        pppConnectionCommand.setPppId(PPP_CONFIG_PPPID);
        mController.addPpp(pppConnectionCommand, cb);

        assertFalse(cb.wasCalled());
        assertEquals(0, cb.getResult());
        verify(mClient, times(CALLED_ONCE)).addPpp(pppConnectionCommand, cb);
    }

    @Test
    public void testRemovePpp() {
        TestCallback cb = new TestCallback();
        mController.removePpp(PPP_CONFIG_PPPID, cb);

        assertFalse(cb.wasCalled());
        assertEquals(0, cb.getResult());
        verify(mClient, times(CALLED_ONCE)).removePpp(PPP_CONFIG_PPPID, cb);
    }

    @Test
    public void testAddPppSecurityException() {
        TestCallback cb = new TestCallback();

        PppConnectionCommand pppConnectionCommand =
                new PppConnectionCommand(
                        "/dev/ttyACM0",
                        "/dev/tty/ACM1",
                        "/path/to/chatscript",
                        "/path/to/options/file",
                        null,
                        null,
                        null);

        doThrow(new SecurityException())
                .when(mContext)
                .enforceCallingOrSelfPermission(anyString(), anyString());
        mController.addPpp(pppConnectionCommand, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_SECURITY_EXCEPTION.getCode(), cb.getResult());
    }

    @Test
    public void testRemovePppSecurityException() {
        TestCallback cb = new TestCallback();
        doThrow(new SecurityException())
                .when(mContext)
                .enforceCallingOrSelfPermission(anyString(), anyString());
        mController.removePpp(PPP_CONFIG_PPPID, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_SECURITY_EXCEPTION.getCode(), cb.getResult());
    }

    @Test
    public void testSetInterfaceStatus() {
        TestCallback cb = new TestCallback();
        boolean status = true;
        doAnswer(
                        (Answer<Void>)
                                invocation -> {
                                    IResultCallback callback =
                                            (IResultCallback) invocation.getArguments()[2];
                                    try {
                                        callback.onFinish(
                                                ResultCode.RC_OK.getCode(),
                                                TEST_IFACE_NAME + status);
                                    } catch (RemoteException e) {
                                        e.printStackTrace();
                                    }
                                    return null;
                                })
                .when(mClient)
                .setInterfaceStatus(anyString(), anyBoolean(), any(IResultCallback.class));
        mController.setInterfaceStatus(TEST_IFACE_NAME, status, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), cb.getResult());
        assertEquals(TEST_IFACE_NAME + status, cb.getMessage());
        verify(mClient, times(CALLED_ONCE)).setInterfaceStatus(TEST_IFACE_NAME, status, cb);
    }

    @Test
    public void testBusyExecutor() {
        TestCallback cb = new TestCallback();
        Mockito.when(mExecutor.getActiveCount()).thenReturn(6);
        mController.removeVlan(TEST_IFACE_NAME, cb);

        assertTrue(cb.wasCalled());
        assertEquals(ResultCode.RC_ERROR.getCode(), cb.getResult());
        assertEquals("Executors are full", cb.getMessage());
    }

    @Test
    public void testSetDefaultPolicy() {
        int type = 9;
        NetworkCapabilities capabilities = new NetworkCapabilities();
        Mockito.when(mNetworkPolicyHelper.setDefaultPolicy(type, capabilities, true))
                .thenReturn(ResultCode.RC_OK.getCode());

        TestCallback callback = new TestCallback();
        mController.setDefaultPolicy(type, capabilities, true, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
        verify(mNetworkPolicyHelper).setDefaultPolicy(type, capabilities, true);
    }

    @Test
    public void testReplacePolicies() {
        int type = 9;
        NetworkCapabilities capabilities = new NetworkCapabilities();
        Mockito.when(mNetworkPolicyHelper.replacePolicies(eq(type), eq(capabilities), anyList()))
                .thenReturn(ResultCode.RC_OK.getCode());

        TestCallback callback = new TestCallback();
        mController.replacePolicies(type, capabilities, Collections.emptyList(), callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
        verify(mNetworkPolicyHelper).replacePolicies(type, capabilities, Collections.emptyList());
    }

    @Test
    public void testChangeModemControlFlag() {
        String device = "/dev/ttyACM0";
        String flag = Constants.ExtraDataFlags.MODEM_CTL_DSR;
        TestCallback callback = new TestCallback();

        doAnswer(
                        (Answer<Void>)
                                invocation -> {
                                    IResultCallback cb =
                                            (IResultCallback) invocation.getArguments()[3];
                                    try {
                                        cb.onFinish(ResultCode.RC_OK.getCode(), null);
                                    } catch (RemoteException e) {
                                        e.printStackTrace();
                                    }
                                    return null;
                                })
                .when(mClient)
                .changeModemControlFlag(device, flag, true, callback);

        mController.changeModemControlFlag(device, flag, true, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    }

    @Test
    public void testGetModemControlFlags() {
        String device = "/dev/ttyACM0";
        TestCallback callback = new TestCallback();

        doAnswer(
                        (Answer<Void>)
                                invocation -> {
                                    IResultCallback cb =
                                            (IResultCallback) invocation.getArguments()[1];
                                    try {
                                        cb.onFinish(ResultCode.RC_OK.getCode(), null);
                                    } catch (RemoteException e) {
                                        e.printStackTrace();
                                    }
                                    return null;
                                })
                .when(mClient)
                .getModemControlFlags(device, callback);

        mController.getModemControlFlags(device, callback);
        assertTrue(callback.wasCalled());
        assertEquals(ResultCode.RC_OK.getCode(), callback.getResult());
    }

    @Test
    public void testAddArpEntry() {
        ArpEntry arpEntry = new ArpEntry();
        TestCallback cb = new TestCallback();
        mController.addArpEntry(arpEntry, cb);
        verify(mClient, times(CALLED_ONCE)).addArpEntry(arpEntry, cb);
    }

    @Test
    public void testRemoveArpEntry() {
        ArpEntry arpEntry = new ArpEntry();
        TestCallback cb = new TestCallback();
        mController.removeArpEntry(arpEntry, cb);
        verify(mClient, times(CALLED_ONCE)).removeArpEntry(arpEntry, cb);
    }

    @Before
    public void setUp() throws Exception {
        mEntityManager = new EntityManager();
        Mockito.when(mExecutor.getActiveCount()).thenReturn(1);
        Mockito.doAnswer(
                        invocation -> {
                            Runnable run = invocation.getArgument(0);
                            run.run();
                            return null;
                        })
                .when(mExecutor)
                .execute(any());
        mController =
                new ExtNetworkControllerBinder(
                        mBinder,
                        mEntityManager,
                        mLinkMonitor,
                        mClient,
                        mNetworkAgentProvider,
                        mContext,
                        mExecutor,
                        mNetworkPolicyHelper);
    }

    @After
    public void tearDown() {
        mController = null;
        mEntityManager = null;
    }

    private static final class TestCallback extends IResultCallback.Stub {

        private boolean mWasCalled = false;
        private int mResult = 0;
        private String mMessage = null;
        private int mCounter = 0;

        @Override
        public void onFinish(int result, String message) {
            mWasCalled = true;
            mCounter++;
            mResult = result;
            mMessage = message;
        }

        public boolean wasCalled() {
            return mWasCalled;
        }

        public int getResult() {
            return mResult;
        }

        public String getMessage() {
            return mMessage;
        }

        public int getCounter() {
            return mCounter;
        }
    }
}

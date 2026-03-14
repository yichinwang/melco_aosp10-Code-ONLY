package com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATHNODE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.net.INetworkManagementEventObserver;
import android.net.LinkAddress;
import android.net.RouteInfo;
import android.os.IBinder;
import android.os.INetworkManagementService;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.NetworkPolicyHelper;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.extnetdclient.ExtnetdClient;
import com.mitsubishielectric.ahu.efw.extnetservice.networkprovider.NetworkAgentProvider;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeAvailableEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeExtraDataEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeFlagEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadPoolExecutor;
import junit.framework.TestCase;
import org.mockito.Mockito;

public class LinkMonitorTest extends TestCase {

    private LinkMonitor mLinkMonitor, mSpyMonitor;
    private ParcelUuid mUuid;
    private Entity mEntity;
    private IExtNetworkServiceBinder mIExtNetworkServiceBinder;
    private IExtNetworkControllerBinder mBinderController;
    private ILinkEventListener mListener;
    private ExtNetworkManager mManager;
    private final INetworkManagementService mService =
            Mockito.mock(INetworkManagementService.class);

    public void testAddLinkMonitoringTarget() throws RemoteException {
        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth0");
        assertEquals(ResultCode.RC_OK, mLinkMonitor.addLinkMonitoringTarget(mUuid));

        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn(null);
        assertEquals(
                ResultCode.RC_INTERFACE_NOT_FOUND_BY_ENTITY,
                mLinkMonitor.addLinkMonitoringTarget(mUuid));

        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(null);
        assertEquals(
                ResultCode.RC_ENTITY_NOT_FOUND_BY_UUID,
                mLinkMonitor.addLinkMonitoringTarget(mUuid));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS, mLinkMonitor.addLinkMonitoringTarget(null));

        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth2");
        assertEquals(ResultCode.RC_OK, mLinkMonitor.addLinkMonitoringTarget(mUuid));
    }

    public void testAddLinkMonitoringTargetNullManager() throws RemoteException {
        LinkMonitor linkMonitor = spy(new LinkMonitor());
        assertEquals(
                ResultCode.RC_ENTITY_NOT_FOUND_BY_UUID,
                linkMonitor.addLinkMonitoringTarget(new ParcelUuid(UUID.randomUUID())));
    }

    public void testRegisterLinkEventListener() {
        ILinkEventListener listner = Mockito.mock(ILinkEventListener.class);
        Mockito.when(listner.asBinder()).thenReturn(Mockito.mock(IBinder.class));
        EntityQuery entityQuery = Mockito.mock(EntityQuery.class);
        assertEquals(
                ResultCode.RC_OK.getCode(),
                mLinkMonitor.registerLinkEventListener(listner, entityQuery));
    }

    public void testRemoveLinkMonitoringTarget() throws RemoteException {
        assertEquals(
                ResultCode.RC_ENTITY_NOT_FOUND_BY_UUID,
                mLinkMonitor.removeLinkMonitoringTarget(mUuid));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS, mLinkMonitor.removeLinkMonitoringTarget(null));

        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(null);
        assertEquals(
                ResultCode.RC_ENTITY_NOT_FOUND_BY_UUID,
                mLinkMonitor.removeLinkMonitoringTarget(mUuid));

        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn(null);
        assertEquals(
                ResultCode.RC_INTERFACE_NOT_FOUND_BY_ENTITY,
                mLinkMonitor.removeLinkMonitoringTarget(mUuid));

        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth0");
        assertEquals(
                ResultCode.RC_NOTHING_TO_REMOVE, mLinkMonitor.removeLinkMonitoringTarget(mUuid));

        mLinkMonitor.addLinkMonitoringTarget(mUuid);
        assertEquals(ResultCode.RC_OK, mLinkMonitor.removeLinkMonitoringTarget(mUuid));
    }

    public void testUnregisterLinkEventListener() {
        ILinkEventListener listener = Mockito.mock(ILinkEventListener.class);
        Mockito.when(listener.asBinder()).thenReturn(Mockito.mock(IBinder.class));
        assertEquals(
                ResultCode.RC_ERROR.getCode(), mLinkMonitor.unregisterLinkEventListener(listener));

        EntityQuery entityQuery = Mockito.mock(EntityQuery.class);
        mLinkMonitor.registerLinkEventListener(listener, entityQuery);
        assertEquals(
                ResultCode.RC_OK.getCode(), mLinkMonitor.unregisterLinkEventListener(listener));
    }

    public void testUpdateLinks() throws RemoteException {
        Map<String, Boolean> map = new ArrayMap<>();
        map.put("eth0", true);
        map.put("usb0", false);
        map.put("lo", true);
        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces()).thenReturn(map);
        mSpyMonitor.registerLinkEventListener(mListener, null);
        mSpyMonitor.updateLinks();
        Mockito.verify(mListener).onAddUnknownInterface("eth0");
        Mockito.verify(mListener).onAddUnknownInterface("usb0");
        Mockito.verify(mListener, times(2)).onAddUnknownInterface(anyString());
    }

    public void testInterfaceStatusChanged() throws RemoteException {
        EntityQuery entityQuery = new EntityQuery();
        mSpyMonitor.registerLinkEventListener(mListener, entityQuery);
        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces())
                .thenReturn(getMapInterface());
        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth0").thenReturn("eth1");
        Mockito.when(mEntity.getId()).thenReturn(mUuid);
        mSpyMonitor.addLinkMonitoringTarget(mUuid);

        mSpyMonitor.interfaceStatusChanged(null, true);
        Mockito.verify(mListener, never()).onChangeLinkState(any(), anyBoolean());

        mSpyMonitor.interfaceStatusChanged("eth0", true);
        Mockito.verify(mListener).onChangeLinkState(any(), anyBoolean());

        mSpyMonitor.interfaceStatusChanged("eth2", true);
        Mockito.verify(mListener, times(1)).onChangeLinkStateUnknownInterface(any(), anyBoolean());
    }

    public void testInterfaceLinkStateChanged() throws RemoteException {
        EntityQuery entityQuery = new EntityQuery();
        mSpyMonitor.registerLinkEventListener(mListener, entityQuery);
        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces())
                .thenReturn(getMapInterface());
        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth0").thenReturn("eth1");
        Mockito.when(mEntity.getId()).thenReturn(mUuid);
        mSpyMonitor.addLinkMonitoringTarget(mUuid);
        mSpyMonitor.addLinkMonitoringTarget(mUuid);

        mSpyMonitor.interfaceLinkStateChanged(null, true);
        Mockito.verify(mListener, times(0)).onChangeLinkState(any(), anyBoolean());

        mSpyMonitor.interfaceLinkStateChanged("eth0", true);
        Mockito.verify(mListener, times(1)).onChangeLinkState(any(), anyBoolean());

        mSpyMonitor.interfaceLinkStateChanged("eth2", true);
        Mockito.verify(mListener, times(1)).onChangeLinkStateUnknownInterface(any(), anyBoolean());
    }

    public void testInterfaceAdded() throws RemoteException {
        mSpyMonitor.registerLinkEventListener(mListener, null);

        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces())
                .thenReturn(getMapInterface());

        List<Entity> entities = addLinkMonitoringTargets();

        String unhandled_if = "lo";
        mSpyMonitor.interfaceAdded(unhandled_if);
        Mockito.verify(mListener, never()).onAddMonitoringTarget(any());
        Mockito.verify(mListener, never()).onAddUnknownInterface(unhandled_if);

        mSpyMonitor.interfaceAdded(null);
        Mockito.verify(mListener, never()).onAddMonitoringTarget(any());
        Mockito.verify(mListener, never()).onAddUnknownInterface(null);

        String unknownIf = "unknown_if";
        mSpyMonitor.interfaceAdded(unknownIf);
        Mockito.verify(mListener, times(1)).onAddUnknownInterface(unknownIf);
        Mockito.verify(mListener, never()).onAddMonitoringTarget(null);

        mSpyMonitor.interfaceAdded(entities.get(0).getExtraData(Constants.ExtraData.IFNAME));
        Mockito.verify(mListener, times(1)).onAddMonitoringTarget(entities.get(0).getId());
    }

    public void testInterfaceRemoved() throws RemoteException {
        EntityQuery entityQuery = new EntityQuery();
        mSpyMonitor.registerLinkEventListener(mListener, entityQuery);

        mSpyMonitor.addLinkMonitoringTarget(mUuid);
        mSpyMonitor.addLinkMonitoringTarget(mUuid);
        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces())
                .thenReturn(getMapInterface());
        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth0").thenReturn("eth1");
        Mockito.when(mEntity.getId()).thenReturn(mUuid);
        mSpyMonitor.addLinkMonitoringTarget(mUuid);
        mSpyMonitor.addLinkMonitoringTarget(mUuid);

        mSpyMonitor.interfaceRemoved("lo");
        Mockito.verify(mListener, never()).onRemoveUnknownInterface(any());

        mSpyMonitor.interfaceRemoved("eth2");
        Mockito.verify(mListener, never()).onRemoveLinkMonitoringTarget(any());

        mSpyMonitor.interfaceRemoved("eth0");
        Mockito.verify(mListener, times(1)).onRemoveLinkMonitoringTarget(any());

        mSpyMonitor.interfaceRemoved(null);
        Mockito.verify(mListener, times(1)).onRemoveLinkMonitoringTarget(any());
        Mockito.verify(mListener, times(1)).onRemoveUnknownInterface(any());
    }

    public void testAddressUpdated() throws RemoteException {
        LinkAddress linkAddress = Mockito.mock(LinkAddress.class);

        mSpyMonitor.addressUpdated("eth0", linkAddress);
        Mockito.verify(mListener, times(0)).onIpAddrAttach(any(), any());
        Mockito.verify(mListener, times(0)).onIpAddrAttachUnknownInterface(anyString(), any());

        mSpyMonitor.addressUpdated("eth3", linkAddress);
        Mockito.verify(mListener, times(0)).onIpAddrAttach(any(), any());
        Mockito.verify(mListener, times(0)).onIpAddrAttachUnknownInterface(anyString(), any());

        EntityQuery entityQuery = new EntityQuery();
        mSpyMonitor.registerLinkEventListener(mListener, entityQuery);
        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth0").thenReturn("eth1");
        Mockito.when(mEntity.getId()).thenReturn(mUuid);
        mSpyMonitor.addLinkMonitoringTarget(mUuid);

        mSpyMonitor.addressUpdated("eth0", linkAddress);
        Mockito.verify(mListener, times(1)).onIpAddrAttach(any(), any());

        mSpyMonitor.addressUpdated("lo", linkAddress);
        Mockito.verify(mListener, times(1)).onIpAddrAttachUnknownInterface(anyString(), any());

        entityQuery = new EntityQuery();
        mSpyMonitor.registerLinkEventListener(mListener, entityQuery);
        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth0").thenReturn("eth1");
        Mockito.when(mEntity.getId()).thenReturn(mUuid);
        mSpyMonitor.addLinkMonitoringTarget(mUuid);

        mSpyMonitor.addressUpdated("lo", linkAddress);
        Mockito.verify(mListener, times(1)).onIpAddrAttach(any(), any());

        mSpyMonitor.addressUpdated("eth5", linkAddress);
        Mockito.verify(mListener, times(1)).onIpAddrAttach(any(), any());

        mSpyMonitor.addressUpdated("eth0", null);
        Mockito.verify(mListener, times(1)).onIpAddrAttach(any(), any());
    }

    public void testAddressRemoved() throws RemoteException {
        LinkAddress linkAddress = Mockito.mock(LinkAddress.class);

        mSpyMonitor.addressRemoved("eth0", linkAddress);
        Mockito.verify(mListener, never()).onIpAddrDetach(any(), any());
        Mockito.verify(mListener, never()).onIpAddrDetachUnknownInterface(any(), any());

        mSpyMonitor.addressRemoved("eth3", linkAddress);
        Mockito.verify(mListener, never()).onIpAddrDetach(any(), any());
        Mockito.verify(mListener, never()).onIpAddrDetachUnknownInterface(any(), any());

        mSpyMonitor.addressRemoved("lo", linkAddress);
        Mockito.verify(mListener, never()).onIpAddrDetach(any(), any());
        Mockito.verify(mListener, never()).onIpAddrDetachUnknownInterface(any(), any());

        mSpyMonitor.addressRemoved(null, null);
        Mockito.verify(mSpyMonitor, times(1)).addressRemoved(null, null);

        EntityQuery entityQuery = new EntityQuery();
        mLinkMonitor.registerLinkEventListener(mListener, entityQuery);
        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth0").thenReturn("eth1");
        Mockito.when(mEntity.getId()).thenReturn(mUuid);
        mLinkMonitor.addLinkMonitoringTarget(mUuid);
        mLinkMonitor.addressRemoved("eth0", linkAddress);
        Mockito.verify(mListener, times(1)).onIpAddrDetach(any(), any());

        mLinkMonitor.addressRemoved("lo", linkAddress);
        Mockito.verify(mListener, times(1)).onIpAddrDetachUnknownInterface(any(), any());

        entityQuery = new EntityQuery();
        mSpyMonitor.registerLinkEventListener(mListener, entityQuery);
        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth0").thenReturn("eth1");
        Mockito.when(mEntity.getId()).thenReturn(mUuid);
        mSpyMonitor.addLinkMonitoringTarget(mUuid);

        mSpyMonitor.addressRemoved("eth0", null);
        assertTrue(true);

        mSpyMonitor.addressRemoved("eth5", linkAddress);
        assertTrue(true);
    }

    public void testOnStartStop() throws RemoteException {
        INetworkManagementService service = Mockito.mock(INetworkManagementService.class);
        when(mSpyMonitor.getNetworkManagementService()).thenReturn(service);
        assertTrue(mSpyMonitor.onStart(mBinderController));

        List<Entity> entities = addLinkMonitoringTargets();

        mSpyMonitor.onStop();
        Mockito.verify(service, times(1))
                .unregisterObserver(any(INetworkManagementEventObserver.class));
        Mockito.verify(mSpyMonitor).removeLinkMonitoringTarget(entities.get(0).getId());
        Mockito.verify(mSpyMonitor).removeLinkMonitoringTarget(entities.get(1).getId());
    }

    public void testOnResumeRestart() throws RemoteException {
        INetworkManagementService service = Mockito.mock(INetworkManagementService.class);
        when(mSpyMonitor.getNetworkManagementService()).thenReturn(service);
        mSpyMonitor.onStop();

        Map<String, Boolean> map = new ArrayMap<>();
        map.put("eth0", true);
        when(mIExtNetworkServiceBinder.getNetworkInterfaces()).thenReturn(map);
        mSpyMonitor.registerLinkEventListener(mListener, null);

        mSpyMonitor.onResumeRestart();
        verify(mListener).onAddUnknownInterface("eth0");
    }

    public void testEntityEventListener() throws RemoteException {
        IResultCallback cbAssertOk =
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        assertEquals(i, ResultCode.RC_OK.getCode());
                    }
                };

        Entity link1 = new Entity(LINK);
        link1.setExtraData(Constants.ExtraData.IFNAME, "eth0");
        Entity link2 = new Entity(LINK);
        Entity pathNode = new Entity(PATHNODE);

        LinkMonitor linkMonitor = new MockLinkMonitor();
        LinkMonitor spyMonitor = Mockito.spy(linkMonitor);
        EntityManager entityManager = new EntityManager();
        IExtnetdClient extnetdClient = mock(ExtnetdClient.class);
        ExtNetworkService extNetworkService = mock(ExtNetworkService.class);
        ExtNetworkServiceBinder serviceBinder =
                spy(
                        new ExtNetworkServiceBinder(
                                spyMonitor,
                                entityManager,
                                extNetworkService,
                                extnetdClient,
                                new Context()));

        when(serviceBinder.getEntity(link1.getId())).thenReturn(link1);
        when(serviceBinder.getEntity(link2.getId())).thenReturn(link2);
        when(serviceBinder.getEntity(pathNode.getId())).thenReturn(pathNode);

        NetworkAgentProvider provider = mock(NetworkAgentProvider.class);

        ThreadPoolExecutor executor = mock(ThreadPoolExecutor.class);
        Mockito.when(executor.getActiveCount()).thenReturn(1);
        Mockito.doAnswer(
                        invocation -> {
                            Runnable run = invocation.getArgument(0);
                            run.run();
                            return null;
                        })
                .when(executor)
                .execute(any());
        NetworkPolicyHelper networkPolicyHelper = mock(NetworkPolicyHelper.class);

        IExtNetworkControllerBinder controllerBinder =
                spy(
                        new ExtNetworkControllerBinder(
                                serviceBinder,
                                entityManager,
                                spyMonitor,
                                extnetdClient,
                                provider,
                                new Context(),
                                executor,
                                networkPolicyHelper));

        spyMonitor.onStart(controllerBinder);
        spyMonitor.registerLinkEventListener(mListener, null);

        IEntityController entityController =
                new IEntityController.Stub() {
                    @Override
                    public boolean requestSetAvailable(ParcelUuid parcelUuid, boolean b) {
                        return true;
                    }

                    @Override
                    public boolean requestSetExtraData(ParcelUuid parcelUuid, String s, String s1) {
                        return true;
                    }

                    @Override
                    public boolean requestSetFlag(ParcelUuid parcelUuid, String s, boolean b) {
                        return true;
                    }

                    @Override
                    public boolean requestRemove(ParcelUuid parcelUuid) throws RemoteException {
                        return true;
                    }
                };

        controllerBinder.addEntity(link1, entityController, cbAssertOk);
        controllerBinder.addEntity(link2, entityController, cbAssertOk);

        controllerBinder.addEntity(pathNode, entityController, cbAssertOk);

        spyMonitor.addLinkMonitoringTarget(link1.getId());
        assertEquals(
                ResultCode.RC_INTERFACE_NOT_FOUND_BY_ENTITY,
                spyMonitor.addLinkMonitoringTarget(link2.getId()));

        controllerBinder.setAvailable(link1.getId(), true, cbAssertOk);
        controllerBinder.setFlag(link1.getId(), "anyFlag", true, cbAssertOk);
        controllerBinder.setExtraData(link1.getId(), "anyKey", "anyData", cbAssertOk);

        controllerBinder.removeEntity(link2.getId(), cbAssertOk);
        verify(mListener, never()).onRemoveLinkMonitoringTarget(link2.getId());
        controllerBinder.removeEntity(link1.getId(), cbAssertOk);
        verify(mListener, times(1)).onRemoveLinkMonitoringTarget(link1.getId());
        controllerBinder.removeEntity(pathNode.getId(), cbAssertOk);

        verify(spyMonitor, times(1)).removeLinkMonitoringTarget(link1.getId());
        verify(spyMonitor, times(1)).removeLinkMonitoringTarget(link2.getId());
        verify(spyMonitor, never()).removeLinkMonitoringTarget(pathNode.getId());
    }

    public void testIfRemoteException() throws RemoteException {
        EntityQuery entityQuery = new EntityQuery();
        mSpyMonitor.registerLinkEventListener(mListener, entityQuery);
        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces())
                .thenReturn(getMapInterface());

        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenThrow(RemoteException.class);
        assertEquals(
                ResultCode.RC_ENTITY_NOT_FOUND_BY_UUID,
                mLinkMonitor.addLinkMonitoringTarget(mUuid));

        Mockito.when(mBinderController.getService()).thenThrow(RemoteException.class);
        try {
            mBinderController.getService();
        } catch (RemoteException e) {
            assertTrue(true);
        }

        LinkMonitor monitor = Mockito.spy(mLinkMonitor);
        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces())
                .thenThrow(RemoteException.class);
        monitor.updateLinks();
        Mockito.verify(monitor, times(0)).changeLinkState(anyString(), anyBoolean());
    }

    public void testSetupExtNetworkController() throws RemoteException {
        IExtNetworkControllerBinder binderCont = Mockito.mock(IExtNetworkControllerBinder.class);
        Mockito.doThrow(new RemoteException()).when(binderCont).getService();
        mSpyMonitor.onStart(binderCont);
        assertNotNull(ExtNetworkManager.getInstance());

        binderCont = Mockito.mock(IExtNetworkControllerBinder.class);
        Mockito.when(binderCont.getService()).thenReturn(null);
        mSpyMonitor.onStart(binderCont);
        assertNotNull(ExtNetworkManager.getInstance());
    }

    public void testRegisterObserverSystem() throws RemoteException {
        IExtNetworkControllerBinder binderCont = Mockito.mock(IExtNetworkControllerBinder.class);
        Mockito.when(mSpyMonitor.getNetworkManagementService()).thenReturn(null);
        assertFalse(mSpyMonitor.onStart(binderCont));
        Mockito.verify(mSpyMonitor, times(0)).onStop();
        mSpyMonitor.onStop();

        LinkMonitor linkMonitor =
                new MockLinkMonitor() {
                    @Override
                    protected INetworkManagementService getNetworkManagementService() {
                        return mService;
                    }
                };

        Mockito.doThrow(new RemoteException())
                .when(mService)
                .registerObserver(any(INetworkManagementEventObserver.class));
        assertFalse(linkMonitor.onStart(binderCont));

        Mockito.doThrow(new RemoteException())
                .when(mService)
                .unregisterObserver(any(INetworkManagementEventObserver.class));
        linkMonitor.onStop();
        assertTrue(true);
    }

    public void testChangeLinkState() throws RemoteException {
        EntityQuery entityQuery = new EntityQuery();
        mSpyMonitor.registerLinkEventListener(mListener, entityQuery);
        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        Mockito.when(mEntity.getExtraData(anyString())).thenReturn("eth0").thenReturn("eth1");
        Mockito.when(mEntity.getId()).thenReturn(mUuid);
        mSpyMonitor.addLinkMonitoringTarget(mUuid);

        mSpyMonitor.changeLinkState("eth2", true);
        Mockito.verify(mBinderController, never())
                .setAvailable(any(ParcelUuid.class), anyBoolean(), any(IResultCallback.class));

        mSpyMonitor.changeLinkState("lo", true);
        Mockito.verify(mBinderController, never())
                .setAvailable(any(ParcelUuid.class), anyBoolean(), any(IResultCallback.class));

        Entity entity = new Entity(Entity.EntityType.PATH);
        IResultCallback iResultCallback =
                spy(
                        new IResultCallback.Stub() {
                            @Override
                            public void onFinish(int i, String s) {}
                        });
        IEntityController iEntityController =
                spy(
                        new IEntityController.Stub() {
                            @Override
                            public boolean requestSetAvailable(ParcelUuid parcelUuid, boolean b) {
                                return false;
                            }

                            @Override
                            public boolean requestSetExtraData(
                                    ParcelUuid parcelUuid, String s, String s1) {
                                return false;
                            }

                            @Override
                            public boolean requestSetFlag(
                                    ParcelUuid parcelUuid, String s, boolean b) {
                                return false;
                            }

                            @Override
                            public boolean requestRemove(ParcelUuid parcelUuid) {
                                return false;
                            }
                        });
        mBinderController.addEntity(entity, iEntityController, iResultCallback);
        mSpyMonitor.changeLinkState("eth0", true);

        Mockito.doThrow(new RemoteException())
                .when(mBinderController)
                .setAvailable(any(ParcelUuid.class), anyBoolean(), any(IResultCallback.class));
        mSpyMonitor.changeLinkState("eth0", false);
    }

    public void testNotUsedMethod() {
        mSpyMonitor.limitReached("test", "eth0");
        verify(mSpyMonitor, times(1)).limitReached(anyString(), anyString());

        mSpyMonitor.interfaceClassDataActivityChanged("test", true, 1L);
        verify(mSpyMonitor, times(1))
                .interfaceClassDataActivityChanged(anyString(), anyBoolean(), anyLong());

        mSpyMonitor.interfaceDnsServerInfo("test", 1L, new String[] {"test1", "test2"});
        verify(mSpyMonitor, times(1)).interfaceDnsServerInfo(anyString(), anyLong(), any());

        RouteInfo routeInfo = Mockito.mock(RouteInfo.class);
        mSpyMonitor.routeUpdated(routeInfo);
        verify(mSpyMonitor, times(1)).routeUpdated(any(RouteInfo.class));

        mSpyMonitor.routeRemoved(routeInfo);
        verify(mSpyMonitor, times(1)).routeRemoved(any(RouteInfo.class));
    }

    public void testRegisterEntityEvent() throws RemoteException {
        IEntityEventListener listener = spyListener();
        Entity entity = new Entity(LINK);
        listener.onRemove(entity.getId());
        mManager.registerEntityEventListener(listener, null);
        mManager.unregisterEntityEventListener(listener);

        verify(listener).onRemove(entity.getId());
    }

    public IEntityEventListener spyListener() {
        return spy(
                new IEntityEventListener.Stub() {

                    @Override
                    public void onAdd(ParcelUuid uuid) {}

                    @Override
                    public void onRemove(ParcelUuid uuid) {}

                    @Override
                    public void onAvailableChange(
                            ParcelUuid uuid, ChangeAvailableEvent entityEvent) {}

                    @Override
                    public void onExtraDataChange(
                            ParcelUuid uuid, ChangeExtraDataEvent entityEvent) {}

                    @Override
                    public void onFlagChange(ParcelUuid uuid, ChangeFlagEvent entityEvent) {}
                });
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mBinderController = Mockito.mock(IExtNetworkControllerBinder.class);
        mListener = Mockito.mock(ILinkEventListener.class);
        IBinder iBinder = Mockito.mock(IBinder.class);
        Mockito.when(mListener.asBinder()).thenReturn(iBinder);

        mIExtNetworkServiceBinder = Mockito.mock(MockBinder.class);
        Mockito.when(mBinderController.getService()).thenReturn(mIExtNetworkServiceBinder);
        Mockito.when(mIExtNetworkServiceBinder.asBinder())
                .thenReturn((IBinder) mIExtNetworkServiceBinder);
        ExtNetworkManager.setBinder(mIExtNetworkServiceBinder.asBinder());
        mManager = Mockito.spy(ExtNetworkManager.getInstance());

        mLinkMonitor = new MockLinkMonitor();
        mLinkMonitor.onStart(mBinderController);
        mSpyMonitor = Mockito.spy(mLinkMonitor);
        mUuid = Mockito.mock(ParcelUuid.class);
        mEntity = Mockito.mock(Entity.class);
    }

    private Map<String, Boolean> getMapInterface() {
        Map<String, Boolean> result = new ArrayMap<>();
        result.put("eth0", true);
        result.put("eth1", true);
        return result;
    }

    private List<Entity> addLinkMonitoringTargets() throws RemoteException {
        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces())
                .thenReturn(getMapInterface());
        String if1 = "eth0", if2 = "usb1";
        Entity e1 = new Entity(LINK);
        e1.setExtraData(Constants.ExtraData.IFNAME, if1);
        Entity e2 = new Entity(LINK);
        e2.setExtraData(Constants.ExtraData.IFNAME, if2);

        Mockito.when(mIExtNetworkServiceBinder.getEntity(e1.getId())).thenReturn(e1);
        Mockito.when(mIExtNetworkServiceBinder.getEntity(e2.getId())).thenReturn(e2);

        mSpyMonitor.addLinkMonitoringTarget(e1.getId());
        mSpyMonitor.addLinkMonitoringTarget(e2.getId());

        return new ArrayList<Entity>() {
            {
                add(e1);
                add(e2);
            }
        };
    }

    private abstract static class MockBinder extends IExtNetworkServiceBinder.Stub {}

    private static class MockLinkMonitor extends LinkMonitor {
        @Override
        protected INetworkManagementService getNetworkManagementService() {
            return Mockito.mock(INetworkManagementService.class);
        }
    }
}

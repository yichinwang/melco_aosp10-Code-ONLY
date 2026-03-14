package com.mitsubishielectric.ahu.efw.lib.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;

import android.os.DeadObjectException;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import junit.framework.TestCase;
import org.mockito.Mockito;

public class ExtNetworkManagerTest extends TestCase {

    private ExtNetworkManager mExtNetworkManager;
    private IExtNetworkServiceBinder mIExtNetworkServiceBinder;
    private Entity mEntity;
    private EntityQuery mEntityQuery;
    private ParcelUuid mParcelUuid;
    private List<Entity> mEntityList = Collections.emptyList();
    List<NetworkDeviceInformation> mNetworkDeviceInformationList = Collections.emptyList();

    public void testGetEntitiesByQuery() throws RemoteException {
        List<Entity> result = Collections.emptyList();
        Mockito.when(mIExtNetworkServiceBinder.getEntitiesByQuery(any())).thenReturn(result);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getEntitiesByQuery(mEntityQuery));
        assertEquals(Collections.emptyList(), mExtNetworkManager.getEntitiesByQuery(null));

        List<Entity> resultList = new ArrayList<>();
        resultList.add(new Entity(LINK));
        Mockito.when(mIExtNetworkServiceBinder.getEntitiesByQuery(any())).thenReturn(resultList);
        assertEquals(resultList, mExtNetworkManager.getEntitiesByQuery(mEntityQuery));

        Mockito.when(mIExtNetworkServiceBinder.getEntitiesByQuery(any())).thenReturn(null);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getEntitiesByQuery(mEntityQuery));
    }

    public void testGetEntity() throws RemoteException {
        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenReturn(mEntity);
        assertEquals(mEntity, mExtNetworkManager.getEntity(mParcelUuid));
        assertNull(mExtNetworkManager.getEntity(null));
    }

    public void testGetLowerEntities() throws RemoteException {
        Mockito.when(mIExtNetworkServiceBinder.getLowerEntities(any())).thenReturn(mEntityList);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getLowerEntities(mParcelUuid));

        Mockito.when(mIExtNetworkServiceBinder.getLowerEntities(any())).thenReturn(mEntityList);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getLowerEntities(null));

        List<Entity> resultList = new ArrayList<>();
        resultList.add(new Entity(LINK));
        Mockito.when(mIExtNetworkServiceBinder.getLowerEntities(any())).thenReturn(resultList);
        assertEquals(resultList, mExtNetworkManager.getLowerEntities(mParcelUuid));

        Mockito.when(mIExtNetworkServiceBinder.getLowerEntities(any())).thenReturn(null);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getLowerEntities(mParcelUuid));
    }

    public void testGetAllNetworksDeviceInformation() throws RemoteException {
        Mockito.when(mIExtNetworkServiceBinder.getAllNetworksDeviceInformation())
                .thenReturn(mNetworkDeviceInformationList);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getAllNetworksDeviceInformation());

        List<NetworkDeviceInformation> resultList = new ArrayList<>();
        NetworkDeviceInformation networkDeviceInformation =
                Mockito.mock(NetworkDeviceInformation.class);
        resultList.add(networkDeviceInformation);
        Mockito.when(mIExtNetworkServiceBinder.getAllNetworksDeviceInformation())
                .thenReturn(resultList);
        assertEquals(resultList, mExtNetworkManager.getAllNetworksDeviceInformation());

        Mockito.when(mIExtNetworkServiceBinder.getAllNetworksDeviceInformation()).thenReturn(null);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getAllNetworksDeviceInformation());
    }

    public void testGetNetworkDeviceInformation() throws RemoteException {
        Mockito.when(mIExtNetworkServiceBinder.getNetworkDeviceInformation("")).thenReturn(null);
        assertEquals(null, mExtNetworkManager.getNetworkDeviceInformation(""));
    }

    public void testGetUpperEntity() throws RemoteException {
        Mockito.when(mIExtNetworkServiceBinder.getUpperEntities(any())).thenReturn(mEntityList);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getUpperEntities(mParcelUuid));

        assertEquals(Collections.emptyList(), mExtNetworkManager.getUpperEntities(null));

        List<Entity> resultList = new ArrayList<>();
        resultList.add(new Entity(LINK));
        Mockito.when(mIExtNetworkServiceBinder.getUpperEntities(any())).thenReturn(resultList);
        assertEquals(resultList, mExtNetworkManager.getUpperEntities(mParcelUuid));

        Mockito.when(mIExtNetworkServiceBinder.getUpperEntities(any())).thenReturn(null);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getUpperEntities(mParcelUuid));
    }

    public void testRegisterEntityEventListener() throws RemoteException {
        IEntityEventListener listener = mock(IEntityEventListener.class);

        Mockito.when(mIExtNetworkServiceBinder.registerEntityEventListener(any(), any()))
                .thenReturn(ResultCode.RC_OK.getCode());
        assertEquals(
                ResultCode.RC_OK.getCode(),
                mExtNetworkManager.registerEntityEventListener(listener, mEntityQuery));
        assertEquals(
                ResultCode.RC_OK.getCode(),
                mExtNetworkManager.registerEntityEventListener(listener, null));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.registerEntityEventListener(null, mEntityQuery));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.registerEntityEventListener(null, null));

        Mockito.when(mIExtNetworkServiceBinder.registerEntityEventListener(any(), any()))
                .thenReturn(1000);
        assertEquals(1000, mExtNetworkManager.registerEntityEventListener(listener, mEntityQuery));
    }

    public void testRegisterLinkEventListener() throws RemoteException {
        ILinkEventListener listener = mock(ILinkEventListener.class);

        Mockito.when(mIExtNetworkServiceBinder.registerLinkEventListener(any(), any()))
                .thenReturn(ResultCode.RC_OK.getCode());
        assertEquals(
                ResultCode.RC_OK.getCode(),
                mExtNetworkManager.registerLinkEventListener(listener, mEntityQuery));
        assertEquals(
                ResultCode.RC_OK.getCode(),
                mExtNetworkManager.registerLinkEventListener(listener, null));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.registerLinkEventListener(null, mEntityQuery));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.registerLinkEventListener(null, null));

        Mockito.when(mIExtNetworkServiceBinder.registerLinkEventListener(any(), any()))
                .thenReturn(1000);
        assertEquals(1000, mExtNetworkManager.registerLinkEventListener(listener, mEntityQuery));
    }

    public void testRegisterPlugin() throws RemoteException {
        IExtNetworkPlugin plugin = mock(IExtNetworkPlugin.class);

        Mockito.when(mIExtNetworkServiceBinder.registerPlugin(any()))
                .thenReturn(ResultCode.RC_OK.getCode());
        assertEquals(ResultCode.RC_OK.getCode(), mExtNetworkManager.registerPlugin(plugin));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.registerPlugin(null));

        Mockito.when(mIExtNetworkServiceBinder.registerPlugin(any())).thenReturn(1000);
        assertEquals(1000, mExtNetworkManager.registerPlugin(plugin));
    }

    public void testUnregisterEntityEventListener() throws RemoteException {
        IEntityEventListener listener = mock(IEntityEventListener.class);

        Mockito.when(mIExtNetworkServiceBinder.unregisterEntityEventListener(any()))
                .thenReturn(ResultCode.RC_OK.getCode());
        assertEquals(
                ResultCode.RC_OK.getCode(),
                mExtNetworkManager.unregisterEntityEventListener(listener));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.unregisterEntityEventListener(null));

        Mockito.when(mIExtNetworkServiceBinder.unregisterEntityEventListener(any()))
                .thenReturn(1000);
        assertEquals(1000, mExtNetworkManager.unregisterEntityEventListener(listener));
    }

    public void testUnregisterLinkEventListener() throws RemoteException {
        ILinkEventListener listener = mock(ILinkEventListener.class);

        Mockito.when(mIExtNetworkServiceBinder.unregisterLinkEventListener(any()))
                .thenReturn(ResultCode.RC_OK.getCode());
        assertEquals(
                ResultCode.RC_OK.getCode(),
                mExtNetworkManager.unregisterLinkEventListener(listener));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.unregisterLinkEventListener(null));

        Mockito.when(mIExtNetworkServiceBinder.unregisterLinkEventListener(any())).thenReturn(1000);
        assertEquals(1000, mExtNetworkManager.unregisterLinkEventListener(listener));
    }

    public void testUpdateEntityEventFilter() throws RemoteException {
        IEntityEventListener listener = mock(IEntityEventListener.class);

        Mockito.when(mIExtNetworkServiceBinder.updateEntityEventFilter(any(), any()))
                .thenReturn(ResultCode.RC_OK.getCode());
        assertEquals(
                ResultCode.RC_OK.getCode(),
                mExtNetworkManager.updateEntityEventFilter(listener, mEntityQuery));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.updateEntityEventFilter(listener, null));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.updateEntityEventFilter(null, mEntityQuery));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.updateEntityEventFilter(null, null));

        Mockito.when(mIExtNetworkServiceBinder.updateEntityEventFilter(any(), any()))
                .thenReturn(1000);
        assertEquals(1000, mExtNetworkManager.updateEntityEventFilter(listener, mEntityQuery));

        Mockito.doThrow(new DeadObjectException())
                .when(mIExtNetworkServiceBinder)
                .updateEntityEventFilter(any(), any());
        try {
            assertEquals(
                    ResultCode.RC_BINDER_IS_DEAD.getCode(),
                    mExtNetworkManager.updateEntityEventFilter(listener, mEntityQuery));
        } catch (Exception e) {
            fail("Exceptions are not expected: " + e.getMessage());
        }
    }

    public void testGetLinkProperties() throws RemoteException {
        ILinkPropertiesCallback callback = mock(ILinkPropertiesCallback.class);

        Mockito.when(mIExtNetworkServiceBinder.getLinkProperties(anyString(), any()))
                .thenReturn(ResultCode.RC_OK.getCode());
        assertEquals(
                ResultCode.RC_OK.getCode(), mExtNetworkManager.getLinkProperties("test", callback));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.getLinkProperties(null, callback));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.getLinkProperties("test", null));

        assertEquals(
                ResultCode.RC_INCORRECT_PARAMETERS.getCode(),
                mExtNetworkManager.getLinkProperties(null, null));
    }

    public void testGetNetworkInterfaces() throws RemoteException {
        Map<String, Boolean> result = new ArrayMap<>();
        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces()).thenReturn(result);
        assertEquals(Collections.emptyMap(), mExtNetworkManager.getNetworkInterfaces());

        result.put("test", true);
        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces()).thenReturn(result);
        assertEquals(result, mExtNetworkManager.getNetworkInterfaces());

        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces()).thenReturn(null);
        assertEquals(Collections.emptyMap(), mExtNetworkManager.getNetworkInterfaces());
    }

    public void testAsBinder() {
        assertNotNull(mExtNetworkManager.asBinder());
        ExtNetworkManager.setBinder(null);
        assertNull(mExtNetworkManager.asBinder());
    }

    public void testIfBinderNull() {
        ExtNetworkManager.setBinder(null);
        IEntityEventListener iEntityEventListener = mock(IEntityEventListener.class);
        ILinkEventListener iLinkEventListener = mock(ILinkEventListener.class);
        IExtNetworkPlugin plugin = mock(IExtNetworkPlugin.class);
        ILinkPropertiesCallback callback = mock(ILinkPropertiesCallback.class);

        assertEquals(Collections.emptyList(), mExtNetworkManager.getEntitiesByQuery(mEntityQuery));
        assertNull(mExtNetworkManager.getEntity(mParcelUuid));
        assertEquals(Collections.emptyList(), mExtNetworkManager.getLowerEntities(mParcelUuid));
        assertEquals(Collections.emptyList(), mExtNetworkManager.getAllNetworksDeviceInformation());
        assertEquals(null, mExtNetworkManager.getNetworkDeviceInformation(""));
        assertEquals(Collections.emptyList(), mExtNetworkManager.getUpperEntities(mParcelUuid));
        assertEquals(
                ResultCode.RC_BINDER_IS_NULL.getCode(),
                mExtNetworkManager.registerEntityEventListener(iEntityEventListener, mEntityQuery));
        assertEquals(
                ResultCode.RC_BINDER_IS_NULL.getCode(),
                mExtNetworkManager.registerLinkEventListener(iLinkEventListener, mEntityQuery));
        assertEquals(
                ResultCode.RC_BINDER_IS_NULL.getCode(), mExtNetworkManager.registerPlugin(plugin));
        assertEquals(
                ResultCode.RC_BINDER_IS_NULL.getCode(),
                mExtNetworkManager.unregisterEntityEventListener(iEntityEventListener));
        assertEquals(
                ResultCode.RC_BINDER_IS_NULL.getCode(),
                mExtNetworkManager.unregisterLinkEventListener(iLinkEventListener));
        assertEquals(
                ResultCode.RC_BINDER_IS_NULL.getCode(),
                mExtNetworkManager.updateEntityEventFilter(iEntityEventListener, mEntityQuery));
        assertEquals(
                ResultCode.RC_BINDER_IS_NULL.getCode(),
                mExtNetworkManager.getLinkProperties("test", callback));
        assertEquals(Collections.emptyMap(), mExtNetworkManager.getNetworkInterfaces());
    }

    public void testIfRemoteException() throws RemoteException {
        IEntityEventListener iEntityEventListener = mock(IEntityEventListener.class);
        ILinkEventListener iLinkEventListener = mock(ILinkEventListener.class);
        IExtNetworkPlugin plugin = mock(IExtNetworkPlugin.class);
        ILinkPropertiesCallback callback = mock(ILinkPropertiesCallback.class);

        Mockito.when(mIExtNetworkServiceBinder.getEntitiesByQuery(any()))
                .thenThrow(RemoteException.class);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getEntitiesByQuery(mEntityQuery));

        Mockito.when(mIExtNetworkServiceBinder.getEntity(any())).thenThrow(RemoteException.class);
        assertEquals(null, mExtNetworkManager.getEntity(mParcelUuid));

        Mockito.when(mIExtNetworkServiceBinder.getLowerEntities(any()))
                .thenThrow(RemoteException.class);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getLowerEntities(mParcelUuid));

        Mockito.when(mIExtNetworkServiceBinder.getAllNetworksDeviceInformation())
                .thenThrow(RemoteException.class);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getAllNetworksDeviceInformation());

        Mockito.when(mIExtNetworkServiceBinder.getNetworkDeviceInformation(""))
                .thenThrow(RemoteException.class);
        assertEquals(null, mExtNetworkManager.getNetworkDeviceInformation(""));

        Mockito.when(mIExtNetworkServiceBinder.getUpperEntities(any()))
                .thenThrow(RemoteException.class);
        assertEquals(Collections.emptyList(), mExtNetworkManager.getUpperEntities(mParcelUuid));

        Mockito.when(mIExtNetworkServiceBinder.registerEntityEventListener(any(), any()))
                .thenThrow(RemoteException.class);
        assertEquals(
                ResultCode.RC_REMOTE_EXCEPTION.getCode(),
                mExtNetworkManager.registerEntityEventListener(iEntityEventListener, mEntityQuery));

        Mockito.when(mIExtNetworkServiceBinder.registerLinkEventListener(any(), any()))
                .thenThrow(RemoteException.class);
        assertEquals(
                ResultCode.RC_REMOTE_EXCEPTION.getCode(),
                mExtNetworkManager.registerLinkEventListener(iLinkEventListener, mEntityQuery));

        Mockito.when(mIExtNetworkServiceBinder.registerPlugin(any()))
                .thenThrow(RemoteException.class);
        assertEquals(
                ResultCode.RC_REMOTE_EXCEPTION.getCode(),
                mExtNetworkManager.registerPlugin(plugin));

        Mockito.when(mIExtNetworkServiceBinder.unregisterEntityEventListener(any()))
                .thenThrow(RemoteException.class);
        assertEquals(
                ResultCode.RC_REMOTE_EXCEPTION.getCode(),
                mExtNetworkManager.unregisterEntityEventListener(iEntityEventListener));

        Mockito.when(mIExtNetworkServiceBinder.unregisterLinkEventListener(any()))
                .thenThrow(RemoteException.class);
        assertEquals(
                ResultCode.RC_REMOTE_EXCEPTION.getCode(),
                mExtNetworkManager.unregisterLinkEventListener(iLinkEventListener));

        Mockito.when(mIExtNetworkServiceBinder.updateEntityEventFilter(any(), any()))
                .thenThrow(RemoteException.class);
        assertEquals(
                ResultCode.RC_REMOTE_EXCEPTION.getCode(),
                mExtNetworkManager.updateEntityEventFilter(iEntityEventListener, mEntityQuery));

        Mockito.when(mIExtNetworkServiceBinder.getLinkProperties(anyString(), any()))
                .thenThrow(RemoteException.class);
        assertEquals(
                ResultCode.RC_REMOTE_EXCEPTION.getCode(),
                mExtNetworkManager.getLinkProperties("test", callback));

        Mockito.when(mIExtNetworkServiceBinder.getNetworkInterfaces())
                .thenThrow(RemoteException.class);
        assertEquals(Collections.emptyMap(), mExtNetworkManager.getNetworkInterfaces());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mEntity = new Entity(LINK);
        mEntityQuery = new EntityQuery();
        mParcelUuid = Mockito.mock(ParcelUuid.class);
        mIExtNetworkServiceBinder = Mockito.mock(MockBinder.class);
        ExtNetworkManager.setBinder((IBinder) mIExtNetworkServiceBinder);
        mExtNetworkManager = ExtNetworkManager.getInstance();
    }

    private abstract static class MockBinder extends IExtNetworkServiceBinder.Stub {}
}

package com.mitsubishielectric.ahu.efw.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_INCORRECT_PARAMETERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode.RC_OK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATHNODE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.IExtNetworkPlugin;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import junit.framework.TestCase;
import org.mockito.Mockito;

public class ExtNetServiceBinderTest extends TestCase {
    private ExtNetworkServiceBinder mService;
    private EntityManager mEntityManager;
    private LinkMonitor mLinkMonitor;

    public void testRegisterListener() {
        IEntityEventListener listener1 = mock(IEntityEventListener.class);
        when(listener1.asBinder()).thenReturn(mock(IBinder.class));
        equalsResultCode(RC_OK, mService.registerEntityEventListener(listener1, null));

        IEntityEventListener listener2 = mock(IEntityEventListener.class);
        when(listener2.asBinder()).thenReturn(mock(IBinder.class));
        equalsResultCode(RC_OK, mService.registerEntityEventListener(listener2, new EntityQuery()));

        equalsResultCode(
                RC_INCORRECT_PARAMETERS,
                mService.registerEntityEventListener(null, new EntityQuery()));

        equalsResultCode(RC_OK, mService.updateEntityEventFilter(listener1, new EntityQuery()));
        equalsResultCode(RC_OK, mService.updateEntityEventFilter(listener2, null));
        equalsResultCode(RC_INCORRECT_PARAMETERS, mService.updateEntityEventFilter(null, null));

        equalsResultCode(RC_OK, mService.unregisterEntityEventListener(listener1));
        equalsResultCode(RC_OK, mService.unregisterEntityEventListener(listener2));
        equalsResultCode(RC_ERROR, mService.unregisterEntityEventListener(listener2));
        equalsResultCode(RC_INCORRECT_PARAMETERS, mService.unregisterEntityEventListener(null));
    }

    private static void equalsResultCode(ResultCode expected, int actual) {
        assertEquals(expected.getCode(), actual);
    }

    public void testGetEntity() {
        Entity entity = new Entity(LINK);
        mEntityManager.addEntity(entity, null);
        assertEquals(entity, mService.getEntity(entity.getId()));
        assertNull(mService.getEntity(entity.renewId()));

        assertNull(mService.getEntity(null));
    }

    public void testGetEntityByQuery() {
        Entity e1 = new Entity(LINK);
        Entity e2 = new Entity(PATHNODE);
        mEntityManager.addEntity(e1, null);
        mEntityManager.addEntity(e2, null);

        List<Entity> allEntities = Arrays.asList(e1, e2);
        allEntities.sort(Comparator.comparing(entity -> entity.getId().getUuid()));

        List<Entity> allByQuery = mService.getEntitiesByQuery(new EntityQuery());
        allByQuery.sort(Comparator.comparing(entity -> entity.getId().getUuid()));

        assertEquals(allEntities, allByQuery);

        List<Entity> allByDefault = mService.getEntitiesByQuery(null);
        allByDefault.sort(Comparator.comparing(entity -> entity.getId().getUuid()));
        assertEquals(allEntities, allByDefault);
    }

    public void testGetLowerEntities() {
        Entity lower = new Entity(PATHNODE);
        Entity upper = new Entity(PATHNODE);
        mEntityManager.addEntity(lower, null);
        mEntityManager.addTopEntity(upper, Collections.singletonList(lower.getId()), null);

        assertEquals(Collections.singletonList(lower), mService.getLowerEntities(upper.getId()));
        assertEquals(Collections.singletonList(upper), mService.getUpperEntities(lower.getId()));

        assertTrue(mService.getLowerEntities(upper.renewId()).isEmpty());
        assertTrue(mService.getUpperEntities(lower.renewId()).isEmpty());

        assertTrue(mService.getLowerEntities(null).isEmpty());
        assertTrue(mService.getUpperEntities(null).isEmpty());
    }

    public void testGetAllNetworksDeviceInformation() {
        assertTrue(mService.getAllNetworksDeviceInformation().isEmpty());
    }

    public void testGetNetworkDeviceInformation() {
        assertEquals(null, mService.getNetworkDeviceInformation(""));
    }

    public void testRegisterLinkEventListener() {
        ILinkEventListener iLinkEventListener = mock(ILinkEventListener.class);
        EntityQuery entityQuery = mock(EntityQuery.class);
        Mockito.when(
                        mLinkMonitor.registerLinkEventListener(
                                any(ILinkEventListener.class), any(EntityQuery.class)))
                .thenReturn(RC_OK.getCode());
        assertEquals(
                ResultCode.RC_OK.getCode(),
                mService.registerLinkEventListener(iLinkEventListener, entityQuery));

        Mockito.when(
                        mLinkMonitor.registerLinkEventListener(
                                any(ILinkEventListener.class), any(EntityQuery.class)))
                .thenReturn(RC_ERROR.getCode());
        assertEquals(
                RC_ERROR.getCode(),
                mService.registerLinkEventListener(iLinkEventListener, entityQuery));
    }

    public void testRegisterPlugin() {
        assertEquals(9, mService.registerPlugin(mock(IExtNetworkPlugin.class)));
    }

    public void testUnregisterLinkEventListener() {
        ILinkEventListener iLinkEventListener = mock(ILinkEventListener.class);
        Mockito.when(mLinkMonitor.unregisterLinkEventListener(any(ILinkEventListener.class)))
                .thenReturn(RC_OK.getCode());
        assertEquals(
                ResultCode.RC_OK.getCode(),
                mService.unregisterLinkEventListener(iLinkEventListener));

        Mockito.when(mLinkMonitor.unregisterLinkEventListener(any(ILinkEventListener.class)))
                .thenReturn(RC_ERROR.getCode());
        assertEquals(RC_ERROR.getCode(), mService.unregisterLinkEventListener(iLinkEventListener));
    }

    public void testGetNetworkInterfaces() {
        assertTrue(mService.getNetworkInterfaces().isEmpty());
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mEntityManager = new EntityManager();
        mLinkMonitor = mock(LinkMonitor.class);
        ExtNetworkService service = Mockito.mock(ExtNetworkService.class);
        when(service.registerPlugin(any())).thenReturn(9);
        IExtnetdClient client = Mockito.mock(IExtnetdClient.class);
        mService =
                new ExtNetworkServiceBinder(
                        mLinkMonitor, mEntityManager, service, client, new Context());
    }

    @Override
    protected void tearDown() throws Exception {
        mService = null;
        super.tearDown();
    }
}

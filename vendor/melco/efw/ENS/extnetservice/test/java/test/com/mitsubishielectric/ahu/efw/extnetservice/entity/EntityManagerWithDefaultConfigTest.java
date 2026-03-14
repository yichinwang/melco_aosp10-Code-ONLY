package com.mitsubishielectric.ahu.efw.extnetservice.entity;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATHNODE;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.os.DeadObjectException;
import android.os.IBinder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import junit.framework.TestCase;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Create default entity manager configuration with the following structure
 *
 * <p>p1 {pn1 {l1}, pn2 {l1}} p2 {pn1 {l1}, pn2 {l1}} p3 {pn1 {l1}, pn2 {l1}} p4 {pn3 {l2}}
 */
public class EntityManagerWithDefaultConfigTest extends TestCase {

    private EntityManager mManager;
    private Entity mLink1;
    private IEntityController mLink1Controller;
    private Entity mLink2;
    private IEntityController mLink2Controller;
    private Entity mPathNode1;
    private IEntityController mPathNode1Controller;
    private Entity mPathNode2;
    private IEntityController mPathNode2Controller;
    private Entity mPathNode3;
    private IEntityController mPathNode3Controller;
    private Entity mPath1;
    private IEntityController mPath1Controller;
    private Entity mPath2;
    private IEntityController mPath2Controller;
    private Entity mPath3;
    private IEntityController mPath3Controller;
    private Entity mPath4;
    private IEntityController mPath4Controller;

    private IBinder.DeathRecipient mDeathRecipient;

    @Test
    public void testRemoveEntity() {
        assertEquals(2, mManager.getLowerEntities(mPath1.getId()).size());
        assertEquals(2, mManager.getLowerEntities(mPath2.getId()).size());
        assertEquals(2, mManager.getLowerEntities(mPath3.getId()).size());
        assertEquals(1, mManager.getLowerEntities(mPathNode1.getId()).size());
        assertEquals(1, mManager.getLowerEntities(mPathNode2.getId()).size());

        mManager.removeEntity(mLink1.getId());

        List<Entity> entitiesByQuery = mManager.getEntitiesByQuery(null);
        assertEquals(3, entitiesByQuery.size());
        assertTrue(entitiesByQuery.containsAll(Arrays.asList(mLink2, mPathNode3, mPath4)));

        assertEquals(ResultCode.RC_UUID_DOES_NOT_EXIST, mManager.removeEntity(mPathNode2.getId()));
    }

    public void testAddAvailableTop() {
        Entity pn4 = new Entity(PATHNODE);

        pn4.setAvailable(true);
        mManager.addTopEntity(pn4, Arrays.asList(mLink2.getId()), null);

        List<Entity> available = mManager.getEntitiesByQuery(new EntityQuery().isAvailable());
        assertTrue(available.isEmpty());

        Entity l3 = new Entity(LINK);
        l3.setAvailable(true);

        Entity pn5 = new Entity(PATHNODE);
        pn5.setAvailable(true);

        mManager.addEntity(l3, null);
        mManager.addTopEntity(pn5, Arrays.asList(l3.getId()), null);

        available = mManager.getEntitiesByQuery(new EntityQuery().isAvailable());
        assertEquals(2, available.size());
        assertTrue(available.containsAll(Arrays.asList(l3, pn5)));

        Entity pn6 = new Entity(PATHNODE);
        mManager.addTopEntity(pn6, Arrays.asList(l3.getId()), null);

        available = mManager.getEntitiesByQuery(new EntityQuery().isAvailable());
        assertEquals(2, available.size());
        assertTrue(available.containsAll(Arrays.asList(l3, pn5)));
    }

    @Test
    public void testSetAvailable() throws Exception {
        mManager.setAvailable(mLink2.getId(), true);
        List<Entity> availableEntities =
                mManager.getEntitiesByQuery(new EntityQuery().isAvailable());

        assertEquals(3, availableEntities.size());
        assertTrue(availableEntities.containsAll(Arrays.asList(mLink2, mPathNode3, mPath4)));

        mManager.setAvailable(mPathNode3.getId(), false);
        availableEntities = mManager.getEntitiesByQuery(new EntityQuery().isAvailable());
        assertEquals(1, availableEntities.size());
        assertEquals(mLink2, availableEntities.get(0));

        when(mPath4Controller.requestSetAvailable(any(ParcelUuid.class), anyBoolean()))
                .thenReturn(false);
        mManager.setAvailable(mPathNode3.getId(), true);
        availableEntities = mManager.getEntitiesByQuery(new EntityQuery().isAvailable());
        assertEquals(2, availableEntities.size());
        assertTrue(availableEntities.containsAll(Arrays.asList(mLink2, mPathNode3)));
    }

    public void testSetUnavailableIfControllerDisallow() throws RemoteException {
        mManager.setAvailable(mLink2.getId(), true);
        List<Entity> available = mManager.getEntitiesByQuery(new EntityQuery().isAvailable());
        assertEquals(3, available.size());
        assertTrue(available.containsAll(Arrays.asList(mLink2, mPathNode3, mPath4)));

        when(mPathNode3Controller.requestSetAvailable(any(ParcelUuid.class), anyBoolean()))
                .thenReturn(false);
        mManager.setAvailable(mPathNode3.getId(), false);

        available = mManager.getEntitiesByQuery(new EntityQuery().isAvailable());
        assertEquals(3, available.size());
        assertTrue(available.containsAll(Arrays.asList(mLink2, mPathNode3, mPath4)));

        mManager.setAvailable(mLink2.getId(), false);

        available = mManager.getEntitiesByQuery(new EntityQuery().isAvailable());
        assertTrue(available.isEmpty());
    }

    public void testGetLowerEntitiesByWrongId() {
        Entity e = new Entity(PATH);
        List<Entity> lowerEntities = mManager.getLowerEntities(e.getId());
        assertNotNull(lowerEntities);
        assertTrue(lowerEntities.isEmpty());
    }

    @Test
    public void testSetAvailableIfLowerIsNot() {
        mManager.setAvailable(mPathNode3.getId(), true);
        assertTrue(mManager.getEntitiesByQuery(new EntityQuery().isAvailable()).isEmpty());
    }

    @Test
    public void testSetAvailableForWrongId() {
        ResultCode rc = mManager.setAvailable(new Entity(PATH).getId(), true);
        assertEquals(ResultCode.RC_UUID_DOES_NOT_EXIST, rc);
    }

    @Test
    public void testSetExtraDataForWrongId() {
        ResultCode rc = mManager.setExtraData(new Entity(PATH).getId(), "RRR", "FFF");
        assertEquals(ResultCode.RC_UUID_DOES_NOT_EXIST, rc);
    }

    @Test
    public void testSetFlag() {
        ResultCode rc = mManager.setFlag(new Entity(PATH).getId(), "NNN", true);
        assertEquals(ResultCode.RC_UUID_DOES_NOT_EXIST, rc);
    }

    @Test
    public void testSetNullFlagForDefaultController() {
        Entity entity = new Entity(LINK);
        mManager.addEntity(entity, new DefaultController());

        mManager.setFlag(entity.getId(), null, true);
        EntityQuery eqIdQuery = new EntityQuery().eqId(entity.getId());
        assertFalse(mManager.getEntitiesByQuery(eqIdQuery).get(0).hasFlag(null));

        mManager.setFlag(mLink1.getId(), null, true);
        assertFalse(mManager.getEntitiesByQuery(eqIdQuery).get(0).hasFlag(null));
    }

    @Test
    public void testSetNullExtraDataForDefaultController() {
        Entity entity = new Entity(LINK);
        mManager.addEntity(entity, new DefaultController());
        mManager.setExtraData(entity.getId(), null, "XXX");

        EntityQuery eqIdQuery = new EntityQuery().eqId(entity.getId());

        List<Entity> link1List = mManager.getEntitiesByQuery(eqIdQuery);
        assertFalse(link1List.get(0).hasExtraData((String) null));

        mManager.setExtraData(entity.getId(), "", "YYY");
        link1List = mManager.getEntitiesByQuery(eqIdQuery);
        assertFalse(link1List.get(0).hasExtraData(""));
    }

    @Test
    public void testRemoteExceptionDuringLinkToDeath() throws Exception {
        IEntityController mockController = createMockController();
        IBinder binder = mockController.asBinder();
        doThrow(RemoteException.class)
                .when(binder)
                .linkToDeath(any(IBinder.DeathRecipient.class), anyInt());

        Entity testEntity = new Entity(LINK);
        ResultCode rc = mManager.addEntity(testEntity, mockController);
        assertEquals(ResultCode.RC_REMOTE_EXCEPTION, rc);
        EntityQuery eqIdQuery = new EntityQuery().eqId(testEntity.getId());
        assertTrue(mManager.getEntitiesByQuery(eqIdQuery).isEmpty());
    }

    @Test
    public void testDeadObjectExceptionForSetAvailable() throws Exception {
        when(mPathNode2Controller.requestSetAvailable(any(ParcelUuid.class), anyBoolean()))
                .thenThrow(DeadObjectException.class);
        mManager.setAvailable(mLink1.getId(), true);

        List<Entity> allEntities = mManager.getEntitiesByQuery(new EntityQuery());
        assertEquals(5, allEntities.size());
        assertTrue(
                allEntities.containsAll(
                        Arrays.asList(mLink2, mPathNode3, mPath4, mLink1, mPathNode1)));
    }

    @Test
    public void testRemoteExceptionForSetAvailable() throws Exception {
        when(mPathNode2Controller.requestSetAvailable(any(ParcelUuid.class), anyBoolean()))
                .thenThrow(RemoteException.class);
        mManager.setAvailable(mLink1.getId(), true);

        List<Entity> allEntities = mManager.getEntitiesByQuery(new EntityQuery());
        assertEquals(9, allEntities.size());
        assertTrue(
                allEntities.containsAll(
                        Arrays.asList(mLink2, mPathNode3, mPath4, mLink1, mPathNode1)));
    }

    @Test
    public void testDeadObjectExceptionForSetExtraData() throws Exception {
        when(mLink1Controller.requestSetExtraData(any(ParcelUuid.class), anyString(), anyString()))
                .thenThrow(DeadObjectException.class);
        mManager.setExtraData(mLink1.getId(), "XXX", "YYY");

        List<Entity> allEntities = mManager.getEntitiesByQuery(new EntityQuery());
        assertEquals(3, allEntities.size());
    }

    public void testControllerIsNull() {
        EntityControllerManager.setBinder(null);
        ResultCode rc =
                EntityControllerManager.getInstance().setExtraData(mLink1.getId(), "XXX", "YYY");

        assertEquals(ResultCode.RC_BINDER_IS_NULL, rc);
    }

    @Test
    public void testDeadObjectExceptionForSetFlag() throws Exception {
        when(mPath4Controller.requestSetFlag(any(ParcelUuid.class), anyString(), anyBoolean()))
                .thenThrow(DeadObjectException.class);
        mManager.setFlag(mPath4.getId(), "XXX", true);

        List<Entity> allEntities = mManager.getEntitiesByQuery(new EntityQuery());
        assertEquals(8, allEntities.size());
        assertFalse(allEntities.contains(mPath4));
    }

    @Test
    public void testLinkToDeath() {
        assertNotNull(mDeathRecipient);

        when(mPathNode2Controller.asBinder().isBinderAlive()).thenReturn(false);
        when(mPath4Controller.asBinder().isBinderAlive()).thenReturn(false);
        mDeathRecipient.binderDied();

        List<Entity> allEntities = mManager.getEntitiesByQuery(new EntityQuery());
        assertEquals(4, allEntities.size());
        assertTrue(allEntities.containsAll(Arrays.asList(mLink1, mLink2, mPathNode1, mPathNode3)));
    }

    private EntityManager initDefaultConfig() throws Exception {
        mLink1 = new Entity(LINK);
        mLink1.setName("Link1");
        mLink1Controller = createMockController();
        mLink2 = new Entity(LINK);
        mLink2.setName("Link2");
        mLink2Controller = createMockController();

        mPathNode1 = new Entity(PATHNODE);
        mPathNode1.setName("PN1");
        mPathNode1Controller = createMockController();
        mPathNode2 = new Entity(PATHNODE);
        mPathNode2.setName("PN2");
        mPathNode2Controller = createMockController();
        mPathNode3 = new Entity(PATHNODE);
        mPathNode3.setName("PN3");
        mPathNode3Controller = createMockController();

        mPath1 = new Entity(PATH);
        mPath1.setName("P1");
        mPath1Controller = createMockController();
        mPath2 = new Entity(PATH);
        mPath2.setName("P2");
        mPath2Controller = createMockController();
        mPath3 = new Entity(PATH);
        mPath3.setName("P3");
        mPath3Controller = createMockController();
        mPath4 = new Entity(PATH);
        mPath4.setName("P4");
        mPath4Controller = createMockController();

        EntityManager manager = new EntityManager();

        manager.addEntity(mLink1, mLink1Controller);
        manager.addEntity(mLink2, mLink2Controller);

        manager.addTopEntity(
                mPathNode1, Collections.singletonList(mLink1.getId()), mPathNode1Controller);
        manager.addTopEntity(
                mPathNode2, Collections.singletonList(mLink1.getId()), mPathNode2Controller);
        manager.addTopEntity(
                mPathNode3, Collections.singletonList(mLink2.getId()), mPathNode3Controller);

        manager.addTopEntity(
                mPath1, Arrays.asList(mPathNode1.getId(), mPathNode2.getId()), mPath1Controller);
        manager.addTopEntity(
                mPath2, Arrays.asList(mPathNode1.getId(), mPathNode2.getId()), mPath2Controller);
        manager.addTopEntity(
                mPath3, Arrays.asList(mPathNode1.getId(), mPathNode2.getId()), mPath3Controller);
        manager.addTopEntity(mPath4, Arrays.asList(mPathNode3.getId()), mPath4Controller);

        assertEquals(2, manager.getLowerEntities(mPath1.getId()).size());
        assertEquals(2, manager.getLowerEntities(mPath2.getId()).size());
        assertEquals(2, manager.getLowerEntities(mPath3.getId()).size());
        assertEquals(1, manager.getLowerEntities(mPathNode1.getId()).size());
        assertEquals(1, manager.getLowerEntities(mPathNode2.getId()).size());

        return manager;
    }

    /** @return mock for controller. All methods by default. */
    private IEntityController createMockController() throws RemoteException {
        IEntityController mock = spy(IEntityController.class);
        when(mock.requestSetAvailable(any(ParcelUuid.class), anyBoolean())).thenReturn(true);
        when(mock.requestSetExtraData(any(ParcelUuid.class), anyString(), anyString()))
                .thenReturn(true);
        when(mock.requestSetFlag(any(ParcelUuid.class), anyString(), anyBoolean()))
                .thenReturn(true);
        when(mock.requestRemove(any(ParcelUuid.class))).thenReturn(true);

        IBinder binderMock = Mockito.mock(IBinder.class);

        doAnswer(
                        i -> {
                            if (mDeathRecipient != null) {
                                assertEquals(mDeathRecipient, i.getArgument(0));
                            } else {
                                mDeathRecipient = i.getArgument(0);
                            }
                            return null;
                        })
                .when(binderMock)
                .linkToDeath(any(IBinder.DeathRecipient.class), anyInt());
        when(binderMock.isBinderAlive()).thenReturn(true);

        when(mock.asBinder()).thenReturn(binderMock);
        return mock;
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mManager = initDefaultConfig();
    }

    @Override
    protected void tearDown() throws Exception {
        mManager = null;
        super.tearDown();
    }
}

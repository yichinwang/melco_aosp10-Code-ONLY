package com.mitsubishielectric.ahu.efw.extnetservice.entity;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.ExtraData.LOWERS;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATHNODE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeAvailableEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeExtraDataEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeFlagEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityEventListener;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.DefaultController;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class EntityManagerTest {

    private EntityManager mManager;

    @Test
    public void testAddEntity() {
        Entity entity = new Entity(PATH);
        ResultCode resultCode = mManager.addEntity(entity, null);
        assertEquals(ResultCode.RC_OK, resultCode);

        List<Entity> allEntities = mManager.getEntitiesByQuery(new EntityQuery());
        assertEquals(1, allEntities.size());

        resultCode = mManager.addEntity(entity, null);
        assertEquals(ResultCode.RC_UUID_COLLISION, resultCode);

        allEntities = mManager.getEntitiesByQuery(new EntityQuery());
        assertEquals(1, allEntities.size());
    }

    @Test
    public void testAddTop() {
        Entity l1 = new Entity(LINK);
        Entity l2 = new Entity(LINK);
        Entity l3 = new Entity(LINK);

        Entity pn1 = new Entity(PATHNODE);
        Entity pn2 = new Entity(PATHNODE);
        Entity pn3 = new Entity(PATHNODE);

        Entity p1 = new Entity(PATH);
        Entity p2 = new Entity(PATH);
        Entity p3 = new Entity(PATH);

        mManager.addEntity(l1, null);
        mManager.addEntity(l2, null);
        mManager.addEntity(l3, null);

        mManager.addTopEntity(pn1, Arrays.asList(l1.getId(), l2.getId()), null);
        mManager.addTopEntity(pn2, Collections.emptyList(), null);
        mManager.addTopEntity(pn3, Arrays.asList(l1.getId(), l2.getId(), l3.getId()), null);

        mManager.addTopEntity(p1, Collections.singletonList(pn2.getId()), null);
        mManager.addTopEntity(p2, Arrays.asList(pn1.getId(), pn3.getId()), null);
        mManager.addTopEntity(p3, Arrays.asList(pn1.getId(), pn3.getId()), null);

        // check path nodes
        List<Entity> pn1Contained = Arrays.asList(l1, l2);
        assertEquals(pn1Contained.size(), mManager.getLowerEntities(pn1.getId()).size());
        assertTrue(pn1Contained.containsAll(mManager.getLowerEntities(pn1.getId())));

        assertEquals(Collections.emptyList(), mManager.getLowerEntities(pn2.getId()));

        List<Entity> pn3Contained = Arrays.asList(l1, l2, l3);
        assertEquals(pn3Contained.size(), mManager.getLowerEntities(pn3.getId()).size());
        assertTrue(pn3Contained.containsAll(mManager.getLowerEntities(pn3.getId())));

        // check paths
        assertEquals(Collections.singletonList(pn2), mManager.getLowerEntities(p1.getId()));

        List<Entity> p2Contained = Arrays.asList(pn1, pn3);
        assertEquals(p2Contained.size(), mManager.getLowerEntities(p2.getId()).size());
        assertTrue(p2Contained.containsAll(mManager.getLowerEntities(p2.getId())));

        List<Entity> p3Contained = Arrays.asList(pn1, pn3);
        assertEquals(p3Contained.size(), mManager.getLowerEntities(p2.getId()).size());
        assertTrue(p3Contained.containsAll(mManager.getLowerEntities(p2.getId())));

        assertEquals(Collections.emptyList(), mManager.getLowerEntities(l1.getId()));
        assertEquals(Collections.emptyList(), mManager.getLowerEntities(l2.getId()));
        assertEquals(Collections.emptyList(), mManager.getLowerEntities(l3.getId()));
    }

    @Test
    public void testAddTopEntityWithCopyingExtraData() {
        Entity l1 = new Entity(LINK);
        Entity l2 = new Entity(LINK);
        Entity l3 = new Entity(LINK);

        Entity pn1 = new Entity(PATHNODE);
        Entity pn2 = new Entity(PATHNODE);
        Entity pn3 = new Entity(PATHNODE);

        Entity p1 = new Entity(PATH);
        Entity p2 = new Entity(PATH);
        Entity p3 = new Entity(PATH);

        mManager.addEntity(l1, null);
        mManager.addEntity(l2, null);
        mManager.addEntity(l3, null);

        mManager.addTopEntityWithCopyingExtraData(pn1, l1.getId(), null);
        mManager.addTopEntityWithCopyingExtraData(pn2, null, null);
        mManager.addTopEntityWithCopyingExtraData(pn3, l3.getId(), null);

        mManager.addTopEntity(p1, Collections.singletonList(pn2.getId()), null);
        mManager.addTopEntity(p2, Arrays.asList(pn1.getId(), pn3.getId()), null);
        mManager.addTopEntity(p3, Arrays.asList(pn1.getId(), pn3.getId()), null);

        List<Entity> pn1Contained = Collections.singletonList(l1);
        assertEquals(pn1Contained.size(), mManager.getLowerEntities(pn1.getId()).size());
        assertTrue(pn1Contained.containsAll(mManager.getLowerEntities(pn1.getId())));

        List<Entity> pn3Contained = Collections.singletonList(l3);
        assertEquals(pn3Contained.size(), mManager.getLowerEntities(pn3.getId()).size());
        assertTrue(pn3Contained.containsAll(mManager.getLowerEntities(pn3.getId())));

        assertEquals(Collections.emptyList(), mManager.getLowerEntities(p1.getId()));

        List<Entity> p2Contained = Arrays.asList(pn1, pn3);
        assertEquals(p2Contained.size(), mManager.getLowerEntities(p2.getId()).size());
        assertTrue(p2Contained.containsAll(mManager.getLowerEntities(p2.getId())));

        List<Entity> p3Contained = Arrays.asList(pn1, pn3);
        assertEquals(p3Contained.size(), mManager.getLowerEntities(p2.getId()).size());
        assertTrue(p3Contained.containsAll(mManager.getLowerEntities(p2.getId())));

        assertEquals(Collections.emptyList(), mManager.getLowerEntities(l1.getId()));
        assertEquals(Collections.emptyList(), mManager.getLowerEntities(l2.getId()));
        assertEquals(Collections.emptyList(), mManager.getLowerEntities(l3.getId()));
    }

    @Test
    public void testAddTopEntityCollisions() {
        Entity link = new Entity(LINK);
        Entity pathNode = new Entity(PATHNODE);

        assertEquals(ResultCode.RC_OK, mManager.addEntity(link, null));
        ResultCode uuidDoesNotExists =
                mManager.addTopEntity(
                        pathNode, Arrays.asList(link.getId(), new Entity(LINK).getId()), null);
        assertEquals(ResultCode.RC_UUID_DOES_NOT_EXIST, uuidDoesNotExists);

        ResultCode uuidCollision = mManager.addTopEntity(link, Arrays.asList(link.getId()), null);
        assertEquals(ResultCode.RC_UUID_COLLISION, uuidCollision);
    }

    @Test
    public void testCopyDuringEntityAdding() {
        Entity entity = new Entity(LINK);
        entity.setExtraData("X", "Y");
        entity.setFlag("Z", true);

        ResultCode resultCode = mManager.addEntity(entity, null);
        assertEquals(ResultCode.RC_OK, resultCode);

        List<Entity> allEntities = mManager.getEntitiesByQuery(new EntityQuery());
        assertEquals(1, allEntities.size());

        Entity containedEntity = allEntities.get(0);
        assertNotNull(containedEntity);

        // check entity has been copied correctly
        assertEquals(entity, containedEntity);
        assertFalse(entity == containedEntity);

        assertFalse(entity.isAvailable());
        assertFalse(containedEntity.isAvailable());

        // check available has been copied correctly
        entity.setAvailable(true);
        assertTrue(entity.isAvailable());
        assertFalse(containedEntity.isAvailable());

        entity.setAvailable(false);
        containedEntity.setAvailable(true);
        assertFalse(entity.isAvailable());
        assertTrue(containedEntity.isAvailable());

        // check extra data has been copied correctly
        assertEquals("Y", entity.getExtraData("X"));
        assertEquals("Y", containedEntity.getExtraData("X"));

        entity.setExtraData("X", null);
        assertNull(entity.getExtraData("X"));
        assertEquals("Y", containedEntity.getExtraData("X"));

        containedEntity.setExtraData("A", "B");
        assertNull(entity.getExtraData("A"));
        assertEquals("B", containedEntity.getExtraData("A"));

        // check flags have been copied correctly
        assertTrue(entity.hasFlag("Z"));
        assertTrue(containedEntity.hasFlag("Z"));

        containedEntity.setFlag("Z", false);
        containedEntity.setFlag("Q", true);

        assertTrue(entity.hasFlag("Z"));
        assertFalse(entity.hasFlag("Q"));
        assertFalse(containedEntity.hasFlag("Z"));
        assertTrue(containedEntity.hasFlag("Q"));

        entity.setFlag("Z", false);
        assertFalse(entity.hasFlag("Z"));
        assertFalse(containedEntity.hasFlag("Z"));
    }

    @Test
    public void testOnAddEvent() throws Exception {
        IEntityEventListener listener1 = spyListener();
        mManager.registerListener(listener1, null);

        Entity l1 = new Entity(LINK);
        mManager.addEntity(l1, null);

        verify(listener1).onAdd(l1.getId());

        IEntityEventListener listener2 = spyListener();
        EntityQuery pathOrPathNodeQuery =
                new EntityQuery().eqType(PATHNODE).or(new EntityQuery().eqType(PATH));
        mManager.updateListener(listener2, pathOrPathNodeQuery);

        Entity l2 = new Entity(LINK);
        Entity pn1 = new Entity(PATHNODE);
        Entity p1 = new Entity(PATH);

        mManager.addEntity(l2, null);
        mManager.addEntity(pn1, null);
        mManager.addEntity(p1, null);

        verify(listener2).onAdd(pn1.getId());
        verify(listener2).onAdd(p1.getId());

        verify(listener1, never())
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listener2, never())
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));

        verify(listener1, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listener2, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));

        verify(listener1, never()).onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));
        verify(listener2, never()).onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));

        verify(listener1, never()).onRemove(any(ParcelUuid.class));
        verify(listener2, never()).onRemove(any(ParcelUuid.class));
    }

    @Test
    public void testOnAddEventForTopNode() throws RemoteException {
        IEntityEventListener listener = spyListener();
        mManager.registerListener(listener, null);
        Entity link = new Entity(LINK);
        mManager.addEntity(link, null);

        Entity topLink = new Entity(LINK);
        mManager.addTopEntity(topLink, Collections.singletonList(link.getId()), null);

        verify(listener).onAdd(link.getId());
        verify(listener).onAdd(topLink.getId());
    }

    @Test
    public void testListenerGenerateRemoteException() throws Exception {
        IEntityEventListener deadListener = spyListener();
        IEntityEventListener aliveListener = spyListener();
        doThrow(new RemoteException()).when(deadListener).onAdd(any(ParcelUuid.class));
        mManager.registerListener(deadListener, null);
        mManager.registerListener(aliveListener, null);

        Entity l = new Entity(LINK);
        mManager.addEntity(l, null);

        verify(aliveListener, times(1)).onAdd(any(ParcelUuid.class));
    }

    @Test
    public void testListenerGenerateNullPointerException() throws Exception {
        IEntityEventListener deadListener = spyListener();
        IEntityEventListener aliveListener = spyListener();
        doThrow(new NullPointerException()).when(deadListener).onAdd(any(ParcelUuid.class));
        mManager.registerListener(deadListener, null);
        mManager.registerListener(aliveListener, null);

        Entity l = new Entity(LINK);
        mManager.addEntity(l, null);

        verify(aliveListener, times(1)).onAdd(any(ParcelUuid.class));
    }

    @Test
    public void testOnRemoveEvent() throws Exception {
        Entity l1 = new Entity(LINK);
        Entity l2 = new Entity(LINK);
        Entity pn1 = new Entity(PATHNODE);
        Entity p1 = new Entity(PATH);

        mManager.addEntity(l1, null);
        mManager.addEntity(l2, null);
        mManager.addEntity(pn1, null);
        mManager.addEntity(p1, null);

        IEntityEventListener listener1 = spyListener();
        mManager.registerListener(listener1, null);

        IEntityEventListener listener2 = spyListener();
        EntityQuery pathOrPathNodeQuery =
                new EntityQuery().eqType(PATHNODE).or(new EntityQuery().eqType(PATH));

        mManager.registerListener(listener2, pathOrPathNodeQuery);

        verify(listener2, never()).onAdd(any(ParcelUuid.class));
        verify(listener1, never()).onAdd(any(ParcelUuid.class));

        verify(listener1, never())
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listener2, never())
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));

        verify(listener1, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listener2, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));

        verify(listener1, never()).onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));
        verify(listener2, never()).onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));

        mManager.removeEntity(p1.getId());
        mManager.removeEntity(l2.getId());

        verify(listener1).onRemove(p1.getId());
        verify(listener1).onRemove(l2.getId());
        verify(listener2).onRemove(p1.getId());

        verify(listener1, Mockito.times(2)).onRemove(any(ParcelUuid.class));
        verify(listener2, Mockito.times(1)).onRemove(any(ParcelUuid.class));
    }

    @Test
    public void testOnRemove() throws Exception {
        Entity l1 = new Entity(LINK);
        l1.setName("L");
        Entity pn1 = new Entity(PATHNODE);
        pn1.setName("PN1");
        pn1.setExtraData(LOWERS, "L");
        Entity pn2 = new Entity(PATHNODE);
        pn2.setName("PN2");
        Entity p1 = new Entity(PATH);
        p1.setName("P");

        mManager.addEntity(l1, null);
        mManager.addTopEntity(pn1, Collections.singletonList(l1.getId()), null);
        mManager.addEntity(pn2, null);
        mManager.addTopEntity(p1, Arrays.asList(pn1.getId(), pn2.getId()), null);

        List<Entity> entities = mManager.getEntitiesByQuery(new EntityQuery());
        assertEquals(entities.size(), 4);
        mManager.removeEntity(l1.getId());

        entities = mManager.getEntitiesByQuery(new EntityQuery());
        assertEquals(entities.size(), 0);
    }

    @Test
    public void testOnAvailableChange() throws RemoteException {
        IEntityEventListener listenerForAll = spyListener();
        EntityQuery forAll = new EntityQuery();
        IEntityEventListener listenerForLinks = spyListener();
        EntityQuery forLinks = new EntityQuery().eqType(LINK);
        IEntityEventListener listenerForAvailable = spyListener();
        EntityQuery forAvailable = new EntityQuery().isAvailable();

        Entity l1 = new Entity(LINK);
        Entity pn1 = new Entity(PATHNODE);
        Entity p1 = new Entity(PATH);
        mManager.addEntity(l1, null);
        mManager.addEntity(pn1, null);
        mManager.addEntity(p1, null);

        mManager.registerListener(listenerForAll, forAll);
        mManager.registerListener(listenerForLinks, forLinks);
        mManager.registerListener(listenerForAvailable, forAvailable);

        verify(listenerForAvailable, never())
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForLinks, never())
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForAll, never())
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));

        mManager.setAvailable(l1.getId(), true);
        mManager.setAvailable(pn1.getId(), true);
        mManager.setAvailable(p1.getId(), true);

        verify(listenerForAll, times(3))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForAvailable, times(3))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForLinks, times(1))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));

        mManager.setAvailable(l1.getId(), true);
        mManager.setAvailable(pn1.getId(), true);
        mManager.setAvailable(p1.getId(), true);

        verify(listenerForAll, times(3))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForAvailable, times(3))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForLinks, times(1))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));

        mManager.setAvailable(l1.getId(), false);
        mManager.setAvailable(pn1.getId(), false);
        mManager.setAvailable(p1.getId(), false);

        verify(listenerForAll, times(6))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForAvailable, times(3))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForLinks, times(2))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
    }

    @Test
    public void testOnAvailableChangeWithoutRequest() throws RemoteException {
        IEntityEventListener listenerForAll = spyListener();
        EntityQuery forAll = new EntityQuery();
        IEntityEventListener listenerForLinks = spyListener();
        EntityQuery forLinks = new EntityQuery().eqType(LINK);
        IEntityEventListener listenerForAvailable = spyListener();
        EntityQuery forAvailable = new EntityQuery().isAvailable();

        Entity l1 = new Entity(LINK);
        Entity pn1 = new Entity(PATHNODE);
        Entity p1 = new Entity(PATH);
        mManager.addEntity(l1, null);
        mManager.addEntity(pn1, null);
        mManager.addEntity(p1, null);

        mManager.registerListener(listenerForAll, forAll);
        mManager.registerListener(listenerForLinks, forLinks);
        mManager.registerListener(listenerForAvailable, forAvailable);

        verify(listenerForAvailable, never())
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForLinks, never())
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForAll, never())
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));

        mManager.setAvailableWithoutRequest(l1.getId(), true);
        mManager.setAvailableWithoutRequest(pn1.getId(), true);
        mManager.setAvailableWithoutRequest(p1.getId(), true);

        verify(listenerForAll, times(3))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForAvailable, times(3))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForLinks, times(1))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));

        mManager.setAvailableWithoutRequest(l1.getId(), true);
        mManager.setAvailableWithoutRequest(pn1.getId(), true);
        mManager.setAvailableWithoutRequest(p1.getId(), true);

        verify(listenerForAll, times(3))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForAvailable, times(3))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForLinks, times(1))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));

        mManager.setAvailableWithoutRequest(l1.getId(), false);
        mManager.setAvailableWithoutRequest(pn1.getId(), false);
        mManager.setAvailableWithoutRequest(p1.getId(), false);

        verify(listenerForAll, times(6))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForAvailable, times(3))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
        verify(listenerForLinks, times(2))
                .onAvailableChange(any(ParcelUuid.class), any(ChangeAvailableEvent.class));
    }

    @Test
    public void testSetExtraData() throws RemoteException {
        IEntityEventListener listenerForAll = spyListener();
        EntityQuery forAll = new EntityQuery();
        IEntityEventListener listenerForPathNodes = spyListener();
        EntityQuery forPathNode = new EntityQuery().eqType(PATHNODE);
        IEntityEventListener listenerForUnavailable = spyListener();
        EntityQuery forUnavailable = new EntityQuery().isUnavailable();

        Entity l1 = new Entity(LINK);
        Entity pn1 = new Entity(PATHNODE);
        Entity p1 = new Entity(PATH);

        l1.setAvailable(true);
        p1.setAvailable(true);

        mManager.addEntity(l1, null);
        mManager.addEntity(pn1, null);
        mManager.addEntity(p1, null);

        mManager.registerListener(listenerForAll, forAll);
        mManager.registerListener(listenerForPathNodes, forPathNode);
        mManager.registerListener(listenerForUnavailable, forUnavailable);

        verify(listenerForUnavailable, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForPathNodes, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForAll, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));

        mManager.setExtraData(l1.getId(), "l1KKey", "l1Value");
        mManager.setExtraData(pn1.getId(), "pn1KKey", "pn1Value");
        mManager.setExtraData(p1.getId(), "p1KKey", "p1Value");

        verify(listenerForAll, times(3))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForPathNodes, times(1))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForUnavailable, times(1))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));

        mManager.setExtraData(l1.getId(), "l1KKey", "l1Value");
        mManager.setExtraData(pn1.getId(), "pn1KKey", "pn1Value");
        mManager.setExtraData(p1.getId(), "p1KKey", "p1Value");

        verify(listenerForAll, times(3))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForPathNodes, times(1))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForUnavailable, times(1))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));

        mManager.setExtraData(l1.getId(), "l1KKey", "l2Value");
        mManager.setExtraData(pn1.getId(), "pn1KKey", "pn2Value");
        mManager.setExtraData(p1.getId(), "p1KKey", "p2Value");

        verify(listenerForAll, times(6))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForPathNodes, times(2))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForUnavailable, times(2))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
    }

    @Test
    public void testSetExtraDataWithoutRequest() throws RemoteException {
        IEntityEventListener listenerForAll = spyListener();
        EntityQuery forAll = new EntityQuery();
        IEntityEventListener listenerForPathNodes = spyListener();
        EntityQuery forPathNode = new EntityQuery().eqType(PATHNODE);
        IEntityEventListener listenerForUnavailable = spyListener();
        EntityQuery forUnavailable = new EntityQuery().isUnavailable();

        Entity l1 = new Entity(LINK);
        Entity pn1 = new Entity(PATHNODE);
        Entity p1 = new Entity(PATH);

        l1.setAvailable(true);
        p1.setAvailable(true);

        mManager.addEntity(l1, null);
        mManager.addEntity(pn1, null);
        mManager.addEntity(p1, null);

        mManager.registerListener(listenerForAll, forAll);
        mManager.registerListener(listenerForPathNodes, forPathNode);
        mManager.registerListener(listenerForUnavailable, forUnavailable);

        verify(listenerForUnavailable, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForPathNodes, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForAll, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));

        mManager.setExtraDataWithoutRequest(l1.getId(), "l1KKey", "l1Value");
        mManager.setExtraDataWithoutRequest(pn1.getId(), "pn1KKey", "pn1Value");
        mManager.setExtraDataWithoutRequest(p1.getId(), "p1KKey", "p1Value");

        verify(listenerForAll, times(3))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForPathNodes, times(1))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForUnavailable, times(1))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));

        mManager.setExtraDataWithoutRequest(l1.getId(), "l1KKey", "l1Value");
        mManager.setExtraDataWithoutRequest(pn1.getId(), "pn1KKey", "pn1Value");
        mManager.setExtraDataWithoutRequest(p1.getId(), "p1KKey", "p1Value");

        verify(listenerForAll, times(3))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForPathNodes, times(1))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForUnavailable, times(1))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));

        mManager.setExtraDataWithoutRequest(l1.getId(), "l1KKey", "l2Value");
        mManager.setExtraDataWithoutRequest(pn1.getId(), "pn1KKey", "pn2Value");
        mManager.setExtraDataWithoutRequest(p1.getId(), "p1KKey", "p2Value");

        verify(listenerForAll, times(6))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForPathNodes, times(2))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForUnavailable, times(2))
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
    }

    @Test
    public void testSetFlags() throws RemoteException {
        IEntityEventListener listenerForAll = spyListener();
        EntityQuery forAll = new EntityQuery();

        IEntityEventListener listenerForPath = spyListener();
        EntityQuery forPath = new EntityQuery().eqType(PATH);

        Entity l1 = new Entity(LINK);
        Entity pn1 = new Entity(PATHNODE);
        Entity p1 = new Entity(PATH);

        pn1.setAvailable(true);
        p1.setAvailable(true);

        mManager.addEntity(l1, null);
        mManager.addEntity(pn1, null);
        mManager.addEntity(p1, null);

        mManager.registerListener(listenerForAll, forAll);
        mManager.registerListener(listenerForPath, forPath);

        verify(listenerForPath, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForAll, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));

        mManager.setFlag(l1.getId(), "XXX", true);
        mManager.setFlag(pn1.getId(), "XXX", true);
        mManager.setFlag(p1.getId(), "XXX", true);

        verify(listenerForAll, times(3))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));
        verify(listenerForPath, times(1))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));

        mManager.setFlag(l1.getId(), "XXX", true);
        mManager.setFlag(pn1.getId(), "XXX", true);
        mManager.setFlag(p1.getId(), "XXX", true);

        verify(listenerForAll, times(3))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));
        verify(listenerForPath, times(1))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));

        mManager.setFlag(l1.getId(), "XXX", false);
        mManager.setFlag(pn1.getId(), "XXX", true);
        mManager.setFlag(p1.getId(), "XXX1", true);

        verify(listenerForAll, times(5))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));
        verify(listenerForPath, times(2))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));
    }

    @Test
    public void testSetFlagsWithoutRequest() throws RemoteException {
        IEntityEventListener listenerForAll = spyListener();
        EntityQuery forAll = new EntityQuery();

        IEntityEventListener listenerForPath = spyListener();
        EntityQuery forPath = new EntityQuery().eqType(PATH);

        Entity l1 = new Entity(LINK);
        Entity pn1 = new Entity(PATHNODE);
        Entity p1 = new Entity(PATH);

        pn1.setAvailable(true);
        p1.setAvailable(true);

        mManager.addEntity(l1, null);
        mManager.addEntity(pn1, null);
        mManager.addEntity(p1, null);

        mManager.registerListener(listenerForAll, forAll);
        mManager.registerListener(listenerForPath, forPath);

        verify(listenerForPath, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));
        verify(listenerForAll, never())
                .onExtraDataChange(any(ParcelUuid.class), any(ChangeExtraDataEvent.class));

        mManager.setFlagWithoutRequest(l1.getId(), "XXX", true);
        mManager.setFlagWithoutRequest(pn1.getId(), "XXX", true);
        mManager.setFlagWithoutRequest(p1.getId(), "XXX", true);

        verify(listenerForAll, times(3))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));
        verify(listenerForPath, times(1))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));

        mManager.setFlagWithoutRequest(l1.getId(), "XXX", true);
        mManager.setFlagWithoutRequest(pn1.getId(), "XXX", true);
        mManager.setFlagWithoutRequest(p1.getId(), "XXX", true);

        verify(listenerForAll, times(3))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));
        verify(listenerForPath, times(1))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));

        mManager.setFlagWithoutRequest(l1.getId(), "XXX", false);
        mManager.setFlagWithoutRequest(pn1.getId(), "XXX", true);
        mManager.setFlagWithoutRequest(p1.getId(), "XXX1", true);

        verify(listenerForAll, times(5))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));
        verify(listenerForPath, times(2))
                .onFlagChange(any(ParcelUuid.class), any(ChangeFlagEvent.class));
    }

    @Test
    public void testSetFlagModemControlFlagCase() {
        DefaultController controller = spy(new DefaultController());
        Entity entity = new Entity(LINK);
        mManager.addEntity(entity, controller);

        assertEquals(
                ResultCode.RC_OK,
                mManager.setFlag(entity.getId(), Constants.ExtraDataFlags.SYNC_MODEM_FLAGS, true));
        verify(controller)
                .requestSetFlag(entity.getId(), Constants.ExtraDataFlags.SYNC_MODEM_FLAGS, true);
    }

    public IEntityEventListener spyListener() {
        return spy(
                new IEntityEventListener.Stub() {

                    @Override
                    public void onAdd(ParcelUuid uuid) throws RemoteException {}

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

    @Before
    public void setUp() {
        mManager = new EntityManager();
    }

    @After
    public void tearDown() {
        mManager = null;
    }
}

package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATHNODE;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.TestUtils.checkWriteAndReadParcelable;

import android.os.Parcel;
import android.os.ParcelUuid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import junit.framework.TestCase;
import org.junit.Test;

public class EntityQueryTest extends TestCase {

    private List<Entity> mEntities = new ArrayList<>();

    @Test
    public void testEqualsId() {
        Entity entity = mEntities.get(4);
        assertNotNull(entity);

        EntityQuery q = checkWriteAndReadParcelable(new EntityQuery().eqId(entity.getId()));
        List<Entity> result = q.eval(mEntities);
        assertEquals(1, result.size());
        assertEquals(entity, result.get(0));

        assertTrue(q.eval(entity));

        assertNotNull("", q.toString());
    }

    @Test
    public void testEqualsIds() {
        Entity entity4 = mEntities.get(4);
        Entity entity6 = mEntities.get(6);
        assertNotNull(entity4);
        assertNotNull(entity6);

        EntityQuery q =
                checkWriteAndReadParcelable(
                        new EntityQuery().eqIds(Arrays.asList(entity4.getId(), entity6.getId())));
        List<Entity> result = q.eval(mEntities);
        assertEquals(2, result.size());
        assertTrue(result.containsAll(Arrays.asList(entity4, entity6)));

        assertNotNull("", q.toString());
    }

    @Test
    public void testEqualsType() {
        EntityQuery q = checkWriteAndReadParcelable(new EntityQuery().eqType(PATH));
        List<Entity> result = q.eval(mEntities);
        assertEquals(3, result.size());
        for (Entity e : result) {
            assertEquals(PATH, e.getType());
        }

        assertEquals("{c:HT, p:[P]}", q.toString());
    }

    private void testIsType(EntityQuery query, Entity.EntityType type, String typeStr) {
        EntityQuery q = checkWriteAndReadParcelable(query);
        List<Entity> result = q.eval(mEntities);
        assertEquals(3, result.size());
        for (Entity e : result) {
            assertEquals(type, e.getType());
        }

        assertEquals("{c:HT, p:[" + typeStr + "]}", q.toString());
    }

    @Test
    public void testIsLink() {
        testIsType(new EntityQuery().isLink(), LINK, "L");
    }

    @Test
    public void testIsPathNode() {
        testIsType(new EntityQuery().isPathNode(), PATHNODE, "PN");
    }

    @Test
    public void testIsPath() {
        testIsType(new EntityQuery().isPath(), PATH, "P");
    }

    @Test
    public void testEqualsName() {
        mEntities.get(2).setName("X_NAME");
        EntityQuery q = checkWriteAndReadParcelable(new EntityQuery().eqName("X_NAME"));
        List<Entity> result = q.eval(mEntities);

        assertEquals(1, result.size());
        assertEquals(Collections.singletonList(mEntities.get(2)), result);

        assertEquals("X_NAME", result.get(0).getName());

        assertEquals("{c:EN, p:[X_NAME]}", q.toString());
    }

    @Test
    public void testIsAvailable() {
        mEntities.get(0).setAvailable(true);
        mEntities.get(3).setAvailable(true);
        mEntities.get(6).setAvailable(true);

        EntityQuery q = checkWriteAndReadParcelable(new EntityQuery().isAvailable());
        List<Entity> result = q.eval(mEntities);

        assertEquals(3, result.size());
        for (Entity e : result) {
            assertTrue(e.isAvailable());
        }

        assertEquals("{c:AV, p:[]}", q.toString());
    }

    @Test
    public void testIsUnavailable() {
        mEntities.get(0).setAvailable(true);
        mEntities.get(3).setAvailable(true);
        mEntities.get(6).setAvailable(true);

        EntityQuery q = checkWriteAndReadParcelable(new EntityQuery().isUnavailable());
        List<Entity> result = q.eval(mEntities);

        assertEquals(6, result.size());
        for (Entity e : result) {
            assertFalse(e.isAvailable());
        }

        assertEquals("{c:UAV, p:[]}", q.toString());
    }

    @Test
    public void testHasFlag() {
        mEntities.get(1).setFlag("XXX", true);
        mEntities.get(7).setFlag("XXX", true);

        mEntities.get(7).setFlag("XXX2", true);
        mEntities.get(7).setFlag("YYY", true);

        EntityQuery q = checkWriteAndReadParcelable(new EntityQuery().hasFlag("XXX"));
        List<Entity> result = q.eval(mEntities);

        assertEquals(2, result.size());
        for (Entity e : result) {
            assertTrue(e.hasFlag("XXX"));
        }

        assertEquals("{c:HF, p:[XXX]}", q.toString());
    }

    @Test
    public void testNotHaveFlag() {
        mEntities.get(3).setFlag("XXX", true);
        mEntities.get(4).setFlag("XXX", true);
        mEntities.get(5).setFlag("XXX", true);

        mEntities.get(1).setFlag("DDD", true);
        mEntities.get(7).setFlag("XXX", true);

        mEntities.get(3).setFlag("XXX2", true);
        mEntities.get(7).setFlag("YYY", true);

        EntityQuery q = checkWriteAndReadParcelable(new EntityQuery().notHaveFlag("XXX"));
        List<Entity> result = q.eval(mEntities);

        assertEquals(5, result.size());
        for (Entity e : result) {
            assertFalse(e.hasFlag("XXX"));
        }

        assertEquals("{c:NHF, p:[XXX]}", q.toString());
    }

    @Test
    public void testMatchExtraData() {
        mEntities.get(0).setExtraData("YYY", "ZZZ");
        mEntities.get(4).setExtraData("YYY", "ZZZ");
        mEntities.get(8).setExtraData("YYY", "ZZZ");
        mEntities.get(8).setExtraData("ZZZ", "YYY");

        mEntities.get(1).setExtraData("ZZZ", "YYY");
        mEntities.get(6).setExtraData("YYYY", "ZZZ");
        mEntities.get(5).setExtraData("YY", "ZZZ");

        EntityQuery q = checkWriteAndReadParcelable(new EntityQuery().matchExtraData("YYY", "ZZZ"));
        List<Entity> result = q.eval(mEntities);

        assertEquals(3, result.size());
        for (Entity e : result) {
            assertTrue(e.hasExtraData("YYY"));
            assertEquals("ZZZ", e.getExtraData("YYY"));
        }

        assertEquals("{c:MED, p:[YYY,ZZZ]}", q.toString());
    }

    @Test
    public void testNotMatchExtraData() {
        mEntities.get(0).setExtraData("YYY", "ZZZ");
        mEntities.get(4).setExtraData("YYY", "ZZZ");
        mEntities.get(8).setExtraData("YYY", "ZZZ");
        mEntities.get(8).setExtraData("ZZZ", "YYY");

        mEntities.get(1).setExtraData("ZZZ", "YYY");
        mEntities.get(6).setExtraData("YYYY", "ZZZ");
        mEntities.get(5).setExtraData("YY", "ZZZ");

        EntityQuery q =
                checkWriteAndReadParcelable(new EntityQuery().notMatchExtraData("YYY", "ZZZ"));
        List<Entity> result = q.eval(mEntities);

        assertEquals(6, result.size());
        for (Entity e : result) {
            assertNotSame("ZZZ", e.getExtraData("YYY"));
        }

        assertEquals("{c:NMED, p:[YYY,ZZZ]}", q.toString());
    }

    @Test
    public void testHasExtraData() {
        mEntities.get(1).setExtraData("SSS", "VVV");
        mEntities.get(1).setExtraData("SS", "VVV");
        mEntities.get(3).setExtraData("SSS", "VVV");
        mEntities.get(3).setExtraData("SSSS", "VVV");
        mEntities.get(7).setExtraData("SSS", "VVV");

        mEntities.get(4).setExtraData("VVV", "SSS");

        EntityQuery q = checkWriteAndReadParcelable(new EntityQuery().hasExtraData("SSS"));
        List<Entity> result = q.eval(mEntities);

        assertEquals(3, result.size());
        for (Entity e : result) {
            assertTrue(e.hasExtraData("SSS"));
        }

        assertEquals("{c:HED, p:[SSS]}", q.toString());
    }

    @Test
    public void testNotHaveExtraData() {
        mEntities.get(1).setExtraData("SSS", "VVV");
        mEntities.get(1).setExtraData("SS", "VVV");
        mEntities.get(3).setExtraData("SSS", "VVV");
        mEntities.get(3).setExtraData("SSSS", "VVV");
        mEntities.get(7).setExtraData("SSS", "VVV");

        mEntities.get(4).setExtraData("VVV", "SSS");

        EntityQuery q = checkWriteAndReadParcelable(new EntityQuery().notHaveExtraData("SSS"));
        List<Entity> result = q.eval(mEntities);

        assertEquals(6, result.size());
        for (Entity e : result) {
            assertFalse(e.hasExtraData("SSS"));
        }

        assertEquals("{c:HHED, p:[SSS]}", q.toString());
    }

    @Test
    public void testExplicitAnd() {
        mEntities.get(0).setAvailable(true);
        mEntities.get(2).setAvailable(true);

        EntityQuery q =
                checkWriteAndReadParcelable(
                        new EntityQuery()
                                .and(new EntityQuery().eqType(LINK))
                                .and(new EntityQuery().isAvailable()));

        List<Entity> result = q.eval(mEntities);

        assertEquals(2, result.size());
        for (Entity e : result) {
            assertEquals(LINK, e.getType());
            assertTrue(e.isAvailable());
        }
        assertEquals("{c:AND, p:[{c:HT, p:[L]},{c:AV, p:[]}]}", q.toString());
    }

    @Test
    public void testImplicitAnd() {
        mEntities.get(1).setAvailable(true);
        Entity entityWithFlag = mEntities.get(4);
        entityWithFlag.setFlag("QQQ", true);
        Entity entityWithExtraData = mEntities.get(5);
        entityWithExtraData.setExtraData("WWW", "CCC");

        ParcelUuid uuid = mEntities.get(1).getId();

        {
            EntityQuery eqIdQuery =
                    checkWriteAndReadParcelable(new EntityQuery().eqId(uuid).eqId(uuid));

            List<Entity> result = eqIdQuery.eval(mEntities);
            assertEquals(1, result.size());
            assertEquals(uuid, result.get(0).getId());
        }

        {
            List<ParcelUuid> uuids = Arrays.asList(uuid);
            EntityQuery eqIdsQuery =
                    checkWriteAndReadParcelable(new EntityQuery().eqIds(uuids).eqIds(uuids));

            List<Entity> result = eqIdsQuery.eval(mEntities);
            assertEquals(1, result.size());
            assertEquals(uuid, result.get(0).getId());
        }

        {
            EntityQuery eqTypeQuery =
                    checkWriteAndReadParcelable(
                            new EntityQuery().eqType(PATHNODE).eqType(PATHNODE));

            List<Entity> result = eqTypeQuery.eval(mEntities);
            assertEquals(3, result.size());
            for (Entity e : result) {
                assertEquals(PATHNODE, e.getType());
            }
        }

        {
            EntityQuery availableQuery =
                    checkWriteAndReadParcelable(new EntityQuery().isAvailable().isAvailable());

            List<Entity> result = availableQuery.eval(mEntities);
            assertEquals(1, result.size());
            assertTrue(result.get(0).isAvailable());
        }

        {
            EntityQuery availableQuery =
                    checkWriteAndReadParcelable(new EntityQuery().isUnavailable().isUnavailable());

            List<Entity> result = availableQuery.eval(mEntities);
            assertEquals(8, result.size());
            for (Entity e : result) {
                assertFalse(e.isAvailable());
            }
        }

        {
            EntityQuery hasFlagQuery =
                    checkWriteAndReadParcelable(new EntityQuery().hasFlag("QQQ").hasFlag("QQQ"));

            List<Entity> result = hasFlagQuery.eval(mEntities);
            assertEquals(1, result.size());
            assertTrue(result.get(0).hasFlag("QQQ"));
        }

        {
            EntityQuery notHaveFlagQuery =
                    checkWriteAndReadParcelable(
                            new EntityQuery().notHaveFlag("QQQ").notHaveFlag("QQQ"));

            List<Entity> result = notHaveFlagQuery.eval(mEntities);
            assertEquals(8, result.size());
            for (Entity e : result) {
                assertFalse(e.hasFlag("QQQ"));
            }
        }

        {
            EntityQuery matchExtraDataQuery =
                    checkWriteAndReadParcelable(
                            new EntityQuery()
                                    .matchExtraData("WWW", "CCC")
                                    .matchExtraData("WWW", "CCC"));

            List<Entity> result = matchExtraDataQuery.eval(mEntities);
            assertEquals(1, result.size());
            assertEquals("CCC", result.get(0).getExtraData("WWW"));
        }

        {
            EntityQuery notMatchExtraDataQuery =
                    checkWriteAndReadParcelable(
                            new EntityQuery()
                                    .notMatchExtraData("WWW", "CCC")
                                    .notMatchExtraData("WWW", "CCC"));

            List<Entity> result = notMatchExtraDataQuery.eval(mEntities);
            assertEquals(8, result.size());
            for (Entity e : result) {
                assertNotSame("CCC", e.getExtraData("WWW"));
            }
        }

        {
            EntityQuery hasExtraDataQuery =
                    checkWriteAndReadParcelable(
                            new EntityQuery().hasExtraData("WWW").hasExtraData("WWW"));

            List<Entity> result = hasExtraDataQuery.eval(mEntities);
            assertEquals(1, result.size());
            assertTrue(result.get(0).hasExtraData("WWW"));
        }

        {
            EntityQuery notHaveExtraDataQuery =
                    checkWriteAndReadParcelable(
                            new EntityQuery().notHaveExtraData("WWW").notHaveExtraData("WWW"));

            List<Entity> result = notHaveExtraDataQuery.eval(mEntities);
            assertEquals(8, result.size());
            for (Entity e : result) {
                assertFalse(e.hasExtraData("WWW"));
            }
        }
    }

    @Test
    public void testOr() {
        mEntities.get(0).setFlag("XXX", true);
        mEntities.get(2).setFlag("XXX", true);
        mEntities.get(7).setExtraData("XXX", "YYY");

        EntityQuery q =
                checkWriteAndReadParcelable(
                        new EntityQuery()
                                .or(new EntityQuery().matchExtraData("XXX", "YYY"))
                                .or(new EntityQuery().hasFlag("XXX")));

        List<Entity> result = q.eval(mEntities);

        assertEquals(3, result.size());
        for (Entity e : result) {
            if (e.hasFlag("XXX")) {
                assertEquals(LINK, e.getType());
            } else if ("YYY".equals(e.getExtraData("XXX"))) {
                assertEquals(PATH, e.getType());
            }
        }

        assertEquals("{c:OR, p:[{c:MED, p:[XXX,YYY]},{c:HF, p:[XXX]}]}", q.toString());
    }

    @Test
    public void testXor() {
        ParcelUuid id0 = mEntities.get(0).getId();
        ParcelUuid id3 = mEntities.get(3).getId();
        ParcelUuid id4 = mEntities.get(4).getId();
        ParcelUuid id7 = mEntities.get(7).getId();

        List<ParcelUuid> uuids = Arrays.asList(id0, id3, id4, id7);
        EntityQuery q =
                checkWriteAndReadParcelable(new EntityQuery().eqIds(uuids).xor(new EntityQuery()));

        List<Entity> result = q.eval(mEntities);

        assertEquals(5, result.size());
        for (Entity e : result) {
            assertFalse(uuids.contains(e.getId()));
        }

        assertNotNull(q.toString());
    }

    @Test
    public void testExclude() {
        mEntities.get(3).setAvailable(true);

        EntityQuery q =
                checkWriteAndReadParcelable(
                        new EntityQuery()
                                .eqType(PATHNODE)
                                .exclude(new EntityQuery().isAvailable())
                                .exclude(new EntityQuery().eqId(mEntities.get(5).getId())));

        List<Entity> result = q.eval(mEntities);

        assertEquals(1, result.size());
        Entity entity = result.get(0);
        assertEquals(PATHNODE, entity.getType());
        assertFalse(entity.isAvailable());

        assertNotNull(q.toString());
    }

    @Test
    public void testCreateNewArray() {
        EntityQuery[] queries = EntityQuery.CREATOR.newArray(10);
        assertEquals(10, queries.length);

        queries = EntityQuery.CREATOR.newArray(0);
        assertEquals(0, queries.length);

        queries = EntityQuery.CREATOR.newArray(-1);
        assertEquals(0, queries.length);
    }

    @Test
    public void testDescribeContent() {
        EntityQuery q = new EntityQuery();
        assertEquals(0, q.describeContents());
    }

    @Test
    public void testReadUnknownCommand() {
        Parcel p = TestUtils.createParcel();
        p.writeInt(-1);
        p.setDataPosition(0);

        try {
            EntityQuery.CREATOR.createFromParcel(p);
            fail("Error expected if command is -1");
        } catch (IllegalStateException e) {
            // expected error
        }
    }

    private static void checkIllegalArgumentException(Consumer<EntityQuery> c) {
        try {
            c.accept(new EntityQuery());
            fail("IllegalArgumentException is expected");
        } catch (IllegalArgumentException e) {
            // expected error
        }
    }

    @Test
    public void testIllegalArgumentException() {
        checkIllegalArgumentException(q -> q.eqId(null));
        checkIllegalArgumentException(q -> q.eqIds(null));
        checkIllegalArgumentException(q -> q.eqIds(Collections.emptyList()));
        checkIllegalArgumentException(q -> q.eqType(null));
        checkIllegalArgumentException(q -> q.hasFlag(null));
        checkIllegalArgumentException(q -> q.hasFlag(""));
        checkIllegalArgumentException(q -> q.notHaveFlag(null));
        checkIllegalArgumentException(q -> q.notHaveFlag(""));
        checkIllegalArgumentException(q -> q.hasExtraData(null));
        checkIllegalArgumentException(q -> q.hasExtraData(""));
        checkIllegalArgumentException(q -> q.matchExtraData(null, null));
        checkIllegalArgumentException(q -> q.matchExtraData(null, ""));
        checkIllegalArgumentException(q -> q.matchExtraData("", null));
        checkIllegalArgumentException(q -> q.matchExtraData("", ""));
        checkIllegalArgumentException(q -> q.matchExtraData("XXX", ""));
        checkIllegalArgumentException(q -> q.matchExtraData("XXX", null));
        checkIllegalArgumentException(q -> q.matchExtraData(null, "XXX"));
        checkIllegalArgumentException(q -> q.matchExtraData("", "XXX"));
        checkIllegalArgumentException(q -> q.eqName(null));

        checkIllegalArgumentException(q -> q.and(null));
        checkIllegalArgumentException(q -> q.and(new EntityQuery()));

        checkIllegalArgumentException(q -> q.isAvailable().and(new EntityQuery()));

        checkIllegalArgumentException(q -> q.or(new EntityQuery()));
        checkIllegalArgumentException(q -> q.isAvailable().or(new EntityQuery()));
        checkIllegalArgumentException(q -> q.or(null));

        checkIllegalArgumentException(q -> q.xor(null));
        checkIllegalArgumentException(q -> q.exclude(null));
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        Entity link1 = new Entity(LINK);
        Entity link2 = new Entity(LINK);
        Entity link3 = new Entity(LINK);

        Entity pathNode1 = new Entity(PATHNODE);
        Entity pathNode2 = new Entity(PATHNODE);
        Entity pathNode3 = new Entity(PATHNODE);

        Entity path1 = new Entity(PATH);
        Entity path2 = new Entity(PATH);
        Entity path3 = new Entity(PATH);

        mEntities.addAll(
                Arrays.asList(
                        link1, link2, link3, pathNode1, pathNode2, pathNode3, path1, path2, path3));
    }
}

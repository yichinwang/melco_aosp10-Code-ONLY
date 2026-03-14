package com.mitsubishielectric.ahu.efw.lib.extnetservice.entity;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.LINK;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATH;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.PATHNODE;
import static org.junit.Assert.assertNotEquals;

import android.os.Parcel;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import java.util.Collections;
import java.util.List;
import junit.framework.TestCase;
import org.junit.Test;

public class EntityTest extends TestCase {

    public void testCreation() {
        Entity linkEntity = new Entity(LINK);
        assertEquals(LINK, linkEntity.getType());

        Entity pathNodeEntity = new Entity(PATHNODE);
        assertEquals(PATHNODE, pathNodeEntity.getType());

        Entity pathEntity = new Entity(PATH);
        assertEquals(PATH, pathEntity.getType());

        try {
            new Entity((Entity.EntityType) null);
            fail(
                    "Entity should be create only with EntityType: "
                            + "Entity#LINK, Entity#PATHNODE, Entity#PATH");
        } catch (IllegalArgumentException ie) {
            assertNotNull(ie.getMessage());
        }
    }

    @Test
    public void testAvailable() {
        Entity entity = new Entity(LINK);
        assertFalse(entity.isAvailable());

        entity.setAvailable(false);
        assertFalse(entity.isAvailable());

        entity.setAvailable(true);
        assertTrue(entity.isAvailable());

        entity.setAvailable(false);
        assertFalse(entity.isAvailable());

        entity.setAvailable(true);
        entity.setAvailable(true);
        assertTrue(entity.isAvailable());
    }

    @Test
    public void testExtraData() {
        Entity entity = new Entity(PATH);
        assertFalse(entity.hasExtraData("XXX"));
        assertNull(entity.getExtraData("XXX"));

        entity.setExtraData("XXX", "YYY");
        assertTrue(entity.hasExtraData("XXX"));
        assertEquals("YYY", entity.getExtraData("XXX"));

        entity.setExtraData("XXX", null);
        assertFalse(entity.hasExtraData("XXX"));
        assertNull(entity.getExtraData("XXX"));
    }

    @Test
    public void testFlags() {
        Entity entity = new Entity(PATHNODE);
        assertFalse(entity.hasFlag("YYY"));

        entity.setFlag("YYY", false);
        assertFalse(entity.hasFlag("YYY"));

        entity.setFlag("YYY", true);
        assertTrue(entity.hasFlag("YYY"));

        entity.setFlag("YYY", true);
        assertTrue(entity.hasFlag("YYY"));

        entity.setFlag("YYY", false);
        assertFalse(entity.hasFlag("YYY"));
    }

    @Test
    public void testType() {
        Entity link = new Entity(LINK);
        Entity pathNode = new Entity(PATHNODE);
        Entity path = new Entity(PATH);

        assertEquals(LINK, link.getType());
        assertEquals(PATHNODE, pathNode.getType());
        assertEquals(PATH, path.getType());
    }

    @Test
    public void testWriteRead() {
        Entity pathNode = new Entity(PATHNODE);
        LinuxRoute route1 = new LinuxRoute("", "", "c", "d", "e", "f", "");
        LinuxRoute route2 = new LinuxRoute("", "", "if", "pr", "sc", "t", "");

        Entity link = new Entity(LINK);
        link.setName("MyLink");

        link.setExtraData("A1", "B1");
        link.setExtraData("A2", "B2");

        try {
            link.setExtraData(Entity.class, pathNode);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertNotNull(e.getMessage());
        }
        link.setExtraData(LinuxRoute.class, route1);
        link.setExtraData(LinuxRoute.class, route2);

        link.setFlag("C1", true);
        link.setFlag("C2", true);

        link.renewId();

        Parcel p = TestUtils.createParcel();
        p.writeParcelable(link, 0);

        p.setDataPosition(0);
        Entity linkRestored = p.readParcelable(Thread.currentThread().getContextClassLoader());

        assertNotNull(linkRestored);
        assertTrue(linkRestored.hasFlag("C1"));
        assertTrue(linkRestored.hasFlag("C2"));
        assertTrue(linkRestored.hasExtraData(LinuxRoute.class));
        assertEquals(Collections.emptyList(), linkRestored.getExtraData(Entity.class));
        assertEquals(
                linkRestored.getExtraData(LinuxRoute.class).get(0).toString(),
                "0 route add table f default dev c proto d scope e");
        assertEquals("B1", linkRestored.getExtraData("A1"));
        assertEquals("B2", linkRestored.getExtraData("A2"));
        List<LinuxRoute> routes = linkRestored.getExtraData(LinuxRoute.class);
        assertTrue(linkRestored.removeExtraData(LinuxRoute.class, routes.get(0)));
        assertTrue(linkRestored.removeExtraData(LinuxRoute.class, routes.get(0)));
        assertFalse(linkRestored.removeExtraData(LinuxRoute.class, null));
        assertEquals(Collections.emptyList(), linkRestored.getExtraData(LinuxRoute.class));
    }

    public void testCreateCreateNewEntitiesArray() {
        Entity[] entities = Entity.CREATOR.newArray(10);
        assertNotNull(entities);
        assertEquals(10, entities.length);

        entities = Entity.CREATOR.newArray(0);
        assertNotNull(entities);
        assertEquals(0, entities.length);

        entities = Entity.CREATOR.newArray(-1);
        assertNotNull(entities);
        assertEquals(0, entities.length);
    }

    public void testEntityName() {
        Entity path = new Entity(PATH);
        assertNotNull(path.getName());

        assertNotSame("New name", path.getName());
        path.setName("New name");

        assertEquals("New name", path.getName());

        path.setName(null);
        assertNotNull(path.getName());
        assertNotSame("New name", path.getName());
    }

    public void testHashCode() {
        Entity pathNode = new Entity(PATHNODE);
        ParcelUuid uuid = pathNode.getId();
        assertEquals(uuid.hashCode(), pathNode.hashCode());
    }

    public void testEquals() {
        Entity link = new Entity(LINK);
        Entity link2 = new Entity(LINK);

        Parcel p = TestUtils.createParcel();
        p.writeParcelable(link, 0);
        p.setDataPosition(0);
        Entity linkRestored = p.readParcelable(Thread.currentThread().getContextClassLoader());

        assertNotNull(linkRestored);

        assertEquals(link, linkRestored);
        assertEquals(link, link);
        assertNotSame(link, link2);
        assertNotSame(link2, linkRestored);
        assertNotEquals(link2, null);
    }

    public void testDescribeContents() {
        Entity path = new Entity(PATH);
        assertEquals(0, path.describeContents());
    }
}

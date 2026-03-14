package com.mitsubishielectric.ahu.efw.ens.extnetservice;

import static com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity.EntityType.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.ens.environment.EnsEnvironmentRealBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class REF_4590_EntityQueryApiTest extends EnsEnvironmentRealBinder {

    private static final Entity.EntityType[] mEntityTypes =
            new Entity.EntityType[] {LINK, PATH, LINK, PATHNODE, LINK};

    private static final int CORE_POOL_SIZE = 1;
    private static final int MAX_POOL_SIZE = mEntityTypes.length;
    private static final int TIMEOUT_MS = 5000;

    @Before
    public void setUpBinders() {
        ThreadPoolExecutor executor =
                new ThreadPoolExecutor(
                        CORE_POOL_SIZE,
                        MAX_POOL_SIZE,
                        TIMEOUT_MS,
                        TimeUnit.MILLISECONDS,
                        new SynchronousQueue<>());
        Map<Class<?>, Object> objectMap =
                setUpRealBinders(
                        Map.of(ThreadPoolExecutor.class, executor),
                        ExtNetworkServiceBinder.class,
                        ExtNetworkControllerBinder.class);

        ExtNetworkServiceBinder serviceBinder =
                (ExtNetworkServiceBinder) objectMap.get(ExtNetworkServiceBinder.class);
        ExtNetworkControllerBinder controllerBinder =
                (ExtNetworkControllerBinder) objectMap.get(ExtNetworkControllerBinder.class);

        ExtNetworkManager.setBinder(serviceBinder);
        ExtNetworkControllerManager.setBinder(controllerBinder);
    }

    @Test
    public void testGetLinkEntities() throws InterruptedException {
        Semaphore semaphore = new Semaphore(mEntityTypes.length, true);
        semaphore.acquire(mEntityTypes.length);
        IResultCallback callback =
                new IResultCallback.Stub() {
                    @Override
                    public void onFinish(int i, String s) {
                        try {
                            Thread.sleep(5);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        semaphore.release();
                    }
                };

        ExtNetworkControllerManager controllerManager = ExtNetworkControllerManager.getInstance();
        for (Entity.EntityType type : mEntityTypes) {
            controllerManager.addEntity(new Entity(type), null, callback);
        }
        semaphore.acquire(mEntityTypes.length);

        ExtNetworkManager manager = ExtNetworkManager.getInstance();
        List<Entity> links = manager.getEntitiesByQuery(new EntityQuery().isLink());
        Set<ParcelUuid> uuids = new HashSet<>();
        for (Entity link : links) {
            assertEquals(LINK, link.getType());
            if (!uuids.add(link.getId())) {
                fail("Link encountered twice: " + link.getId());
            }
        }
    }
}

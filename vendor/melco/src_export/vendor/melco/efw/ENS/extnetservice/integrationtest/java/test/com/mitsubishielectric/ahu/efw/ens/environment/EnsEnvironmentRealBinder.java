/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.environment;

import static org.mockito.Mockito.mock;

import android.content.Context;
import android.os.ServiceManager;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkService;
import com.mitsubishielectric.ahu.efw.extnetservice.ExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.extnetservice.NetworkPolicyHelper;
import com.mitsubishielectric.ahu.efw.extnetservice.entity.EntityManager;
import com.mitsubishielectric.ahu.efw.extnetservice.linkmonitor.LinkMonitor;
import com.mitsubishielectric.ahu.efw.extnetservice.networkprovider.NetworkAgentProvider;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.EntityQuery;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.IExtnetdClient;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.junit.Assert;
import org.powermock.core.classloader.annotations.PrepareForTest;

@PrepareForTest({
    ExtSrvManager.class,
    VehiclePowerServiceManager.class,
    VehicleConfigManager.class,
    ServiceManager.class
})
public class EnsEnvironmentRealBinder extends EnsEnvironment {

    private static final int CORE_POOL_SIZE = 1;
    private static final int MAX_POOL_SIZE = 10;
    private static final int TIMEOUT_SEC = 60;

    /**
     * Set up real binders with given predefined units and binder classes
     *
     * @param predefined - map of classes and units used to create binders
     * @param serviceBinderClass - class of service binder
     * @param controllerBinderClass - class of controller binder
     * @return map of classes and units that were created during binder creation
     */
    public Map<Class<?>, Object> setUpRealBinders(
            Map<Class<?>, Object> predefined,
            Class<? extends ExtNetworkServiceBinder> serviceBinderClass,
            Class<? extends ExtNetworkControllerBinder> controllerBinderClass) {

        Context context =
                getOrExecute(
                        predefined,
                        Context.class,
                        () -> getMock(AndroidOsCumulativeMock.class).getContext());
        EntityManager entityManager =
                getOrExecute(predefined, EntityManager.class, EntityManager::new);
        LinkMonitor linkMonitor = getOrExecute(predefined, LinkMonitor.class, LinkMonitor::new);
        NetworkPolicyHelper networkPolicyHelper =
                getOrExecute(
                        predefined,
                        NetworkPolicyHelper.class,
                        () -> new NetworkPolicyHelper(context));
        ExtNetworkService service =
                getOrExecute(
                        predefined, ExtNetworkService.class, () -> mock(ExtNetworkService.class));
        IExtnetdClient extnetdClient =
                getOrExecute(predefined, IExtnetdClient.class, () -> mock(IExtnetdClient.class));
        ThreadPoolExecutor threadPoolExecutor =
                getOrExecute(
                        predefined,
                        ThreadPoolExecutor.class,
                        () ->
                                new ThreadPoolExecutor(
                                        CORE_POOL_SIZE,
                                        MAX_POOL_SIZE,
                                        TIMEOUT_SEC,
                                        TimeUnit.SECONDS,
                                        new SynchronousQueue<>()));
        ExtNetworkServiceBinder serviceBinder =
                getServiceBinder(
                        serviceBinderClass,
                        linkMonitor,
                        entityManager,
                        service,
                        extnetdClient,
                        context);

        NetworkAgentProvider networkAgentProvider =
                getOrExecute(
                        predefined,
                        NetworkAgentProvider.class,
                        () -> new NetworkAgentProvider(serviceBinder, context));
        serviceBinder.registerEntityEventListener(networkAgentProvider, new EntityQuery().isPath());

        ExtNetworkControllerBinder controllerBinder =
                getControllerBinder(
                        controllerBinderClass,
                        serviceBinder,
                        entityManager,
                        linkMonitor,
                        extnetdClient,
                        networkAgentProvider,
                        context,
                        threadPoolExecutor,
                        networkPolicyHelper);

        return Map.of(
                Context.class, context,
                EntityManager.class, entityManager,
                LinkMonitor.class, linkMonitor,
                NetworkPolicyHelper.class, networkPolicyHelper,
                ExtNetworkService.class, service,
                IExtnetdClient.class, extnetdClient,
                ThreadPoolExecutor.class, threadPoolExecutor,
                ExtNetworkServiceBinder.class, serviceBinder,
                NetworkAgentProvider.class, networkAgentProvider,
                ExtNetworkControllerBinder.class, controllerBinder);
    }

    private <T> T getOrExecute(Map<Class<?>, Object> map, Class<T> cls, Supplier<T> supplier) {
        T result = null;
        if (map.containsKey(cls)) {
            Object value = map.get(cls);
            if (cls.isInstance(value)) {
                result = cls.cast(value);
            }
        }
        if (result == null) {
            result = supplier.get();
        }
        return result;
    }

    private ExtNetworkServiceBinder getServiceBinder(
            Class<? extends ExtNetworkServiceBinder> serviceBinderClass,
            LinkMonitor linkMonitor,
            EntityManager entityManager,
            ExtNetworkService service,
            IExtnetdClient extnetdClient,
            Context context) {

        Constructor<? extends ExtNetworkServiceBinder> constructor =
                getConstructor(
                        serviceBinderClass,
                        new Class<?>[] {
                            LinkMonitor.class,
                            EntityManager.class,
                            ExtNetworkService.class,
                            IExtnetdClient.class,
                            Context.class
                        });
        return newObject(
                constructor,
                new Object[] {linkMonitor, entityManager, service, extnetdClient, context});
    }

    private ExtNetworkControllerBinder getControllerBinder(
            Class<? extends ExtNetworkControllerBinder> controllerBinderClass,
            ExtNetworkServiceBinder serviceBinder,
            EntityManager entityManager,
            LinkMonitor linkMonitor,
            IExtnetdClient extnetdClient,
            NetworkAgentProvider networkAgentProvider,
            Context context,
            ThreadPoolExecutor threadPoolExecutor,
            NetworkPolicyHelper networkPolicyHelper) {

        Constructor<? extends ExtNetworkControllerBinder> constructor =
                getConstructor(
                        controllerBinderClass,
                        new Class<?>[] {
                            ExtNetworkServiceBinder.class,
                            EntityManager.class,
                            LinkMonitor.class,
                            IExtnetdClient.class,
                            NetworkAgentProvider.class,
                            Context.class,
                            ThreadPoolExecutor.class,
                            NetworkPolicyHelper.class
                        });
        return newObject(
                constructor,
                new Object[] {
                    serviceBinder,
                    entityManager,
                    linkMonitor,
                    extnetdClient,
                    networkAgentProvider,
                    context,
                    threadPoolExecutor,
                    networkPolicyHelper
                });
    }

    private <T> Constructor<? extends T> getConstructor(
            Class<? extends T> klass, Class<?>[] parameters) {

        // If class is nested, add this.getClass() to beginning of parameters
        if (klass.getEnclosingClass() != null) {
            ArrayList<Class<?>> paramList = new ArrayList<>(List.of(parameters));
            paramList.add(0, this.getClass());
            parameters = new Class<?>[paramList.size()];
            for (int i = 0; i < parameters.length; i++) {
                parameters[i] = paramList.get(i);
            }
        }

        Constructor<? extends T> constructor = null;
        try {
            constructor = klass.getConstructor(parameters);
            constructor.setAccessible(true);
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
            Assert.fail("Failed to get constructor: " + klass);
        }
        return constructor;
    }

    private <T> T newObject(Constructor<? extends T> constructor, Object[] parameters) {
        // if class is not static, add this to beginning of parameters
        Class<? extends T> klass = constructor.getDeclaringClass();
        if (klass.getEnclosingClass() != null) {
            ArrayList<Object> paramList = new ArrayList<>(List.of(parameters));
            paramList.add(0, this);
            parameters = paramList.toArray();
        }

        T value = null;
        try {
            value = constructor.newInstance(parameters);
        } catch (IllegalAccessException | InstantiationException | InvocationTargetException e) {
            e.printStackTrace();
            Assert.fail(
                    "Failed to create new instance: " + klass + ", " + Arrays.toString(parameters));
        }
        return value;
    }
}

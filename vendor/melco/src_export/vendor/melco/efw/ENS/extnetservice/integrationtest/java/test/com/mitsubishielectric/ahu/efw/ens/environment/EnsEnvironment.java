/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ens.environment;

import android.os.ServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.powermock.core.classloader.annotations.PrepareForTest;

/**
 * Purpose of this class is to be the single one which should be extended with real test. All mocked
 * classes must implement {@link IEnsEnvironment} interface
 */
@PrepareForTest({
    ExtSrvManager.class,
    VehiclePowerServiceManager.class,
    VehicleConfigManager.class,
    ServiceManager.class
})
public class EnsEnvironment {
    private static final ExtSrvManagerMock EXT_SRV_MANAGER_MOCK = new ExtSrvManagerMock();
    private static final VehiclePowerManagerServiceMock VEHICLE_POWER_MANAGER_SERVICE_MOCK =
            new VehiclePowerManagerServiceMock();
    private static final AndroidOsCumulativeMock ANDROID_OS_CUMULATIVE_MOCK =
            new AndroidOsCumulativeMock();
    private static final VehicleConfigManagerMock VEHICLE_CONFIG_MANAGER_MOCK =
            new VehicleConfigManagerMock();

    /** Initialize default behaviour of each mock */
    @Before
    public void before() {
        EXT_SRV_MANAGER_MOCK.before();
        VEHICLE_POWER_MANAGER_SERVICE_MOCK.before();
        ANDROID_OS_CUMULATIVE_MOCK.before();
        VEHICLE_CONFIG_MANAGER_MOCK.before();
    }

    /**
     * Used to override mocks defaults.
     *
     * @param type Mock class type that extends {@link IEnsEnvironment}
     * @return {@link IEnsEnvironment} instance
     * @throws UnsupportedOperationException on unsupported mock type case
     */
    public <T extends IEnsEnvironment> T getMock(Class<T> type)
            throws UnsupportedOperationException {
        T result = null;
        if (ExtSrvManagerMock.class.equals(type)) {
            result = type.cast(EXT_SRV_MANAGER_MOCK);
        } else if (VehiclePowerManagerServiceMock.class.equals(type)) {
            result = type.cast(VEHICLE_POWER_MANAGER_SERVICE_MOCK);
        } else if (AndroidOsCumulativeMock.class.equals(type)) {
            result = type.cast(ANDROID_OS_CUMULATIVE_MOCK);
        } else if (VehicleConfigManagerMock.class.equals(type)) {
            result = type.cast(VEHICLE_CONFIG_MANAGER_MOCK);
        } else {
            throw new UnsupportedOperationException("getMock with unknown type: " + type);
        }
        return result;
    }

    public @interface DiagramReference {
        String value();
    }
}

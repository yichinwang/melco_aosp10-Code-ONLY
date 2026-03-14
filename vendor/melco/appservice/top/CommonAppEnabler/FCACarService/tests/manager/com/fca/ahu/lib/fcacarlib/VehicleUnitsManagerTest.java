/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import android.os.RemoteException;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import com.fca.uconnect.PropertyNotSupported;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceCallback;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.ErrNo;
import com.fca.uconnect.managers.IVehicleUnitsManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleUnitsManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getConsumptionUnit() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getConsumptionUnit());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeConsumptionUnit() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onConsumptionUnitChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onConsumptionUnitChange(int value) {
                onConsumptionUnitChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerConsumptionUnitChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ConsumptionUnit, 0, errno);
            manager.unregisterConsumptionUnitChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onConsumptionUnitChange.result);
    }

    @Test
    void test_setConsumptionUnit_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onSetConsumptionUnit_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setConsumptionUnit_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ConsumptionUnit_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getDistanceUnit() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDistanceUnit());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDistanceUnit() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDistanceUnitChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onDistanceUnitChange(int value) {
                onDistanceUnitChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDistanceUnitChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DistanceUnit, 0, errno);
            manager.unregisterDistanceUnitChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDistanceUnitChange.result);
    }

    @Test
    void test_getEV_ConsumptionUnit() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEV_ConsumptionUnit());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEV_ConsumptionUnit() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEV_ConsumptionUnitChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onEV_ConsumptionUnitChange(int value) {
                onEV_ConsumptionUnitChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEV_ConsumptionUnitChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EV_ConsumptionUnit, 0, errno);
            manager.unregisterEV_ConsumptionUnitChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEV_ConsumptionUnitChange.result);
    }

    @Test
    void test_setEV_ConsumptionUnit_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onSetEV_ConsumptionUnit_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEV_ConsumptionUnit_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.EV_ConsumptionUnit_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getLwsAngleType() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLwsAngleType());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLwsAngleType() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLwsAngleTypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onLwsAngleTypeChange(int value) {
                onLwsAngleTypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLwsAngleTypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.LwsAngleType, 0.0f, errno);
            manager.unregisterLwsAngleTypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLwsAngleTypeChange.result);
    }

    @Test
    void test_getPowerUnit() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPowerUnit());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePowerUnit() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPowerUnitChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onPowerUnitChange(int value) {
                onPowerUnitChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPowerUnitChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PowerUnit, 0, errno);
            manager.unregisterPowerUnitChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPowerUnitChange.result);
    }

    @Test
    void test_getPressureUnit() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPressureUnit());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePressureUnit() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPressureUnitChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onPressureUnitChange(int value) {
                onPressureUnitChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPressureUnitChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PressureUnit, 0, errno);
            manager.unregisterPressureUnitChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPressureUnitChange.result);
    }

    @Test
    void test_getSpeedUnit() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSpeedUnit());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSpeedUnit() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSpeedUnitChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onSpeedUnitChange(int value) {
                onSpeedUnitChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSpeedUnitChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SpeedUnit, 0, errno);
            manager.unregisterSpeedUnitChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSpeedUnitChange.result);
    }

    @Test
    void test_getTemperatureUnit() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTemperatureUnit());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTemperatureUnit() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTemperatureUnitChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onTemperatureUnitChange(int value) {
                onTemperatureUnitChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTemperatureUnitChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TemperatureUnit, 0, errno);
            manager.unregisterTemperatureUnitChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTemperatureUnitChange.result);
    }

    @Test
    void test_getTorqueUnit() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTorqueUnit());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTorqueUnit() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTorqueUnitChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback cb = new IVehicleUnitsManager.FcaIVehicleUnitsManagerCallback() {
            @Override
            public void onTorqueUnitChange(int value) {
                onTorqueUnitChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleUnitsManager manager = new VehicleUnitsManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTorqueUnitChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TorqueUnit, 0, errno);
            manager.unregisterTorqueUnitChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTorqueUnitChange.result);
    }

}

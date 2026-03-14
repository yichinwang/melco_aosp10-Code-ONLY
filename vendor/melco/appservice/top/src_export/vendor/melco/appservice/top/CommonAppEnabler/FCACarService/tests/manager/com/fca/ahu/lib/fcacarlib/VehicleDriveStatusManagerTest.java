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
import com.fca.uconnect.managers.IVehicleDriveStatusManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleDriveStatusManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_setAcceleration_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetAcceleration_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setAcceleration_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Acceleration_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getAccelerationSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAccelerationSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAccelerationSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAccelerationStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onAccelerationStsChange(int value) {
                onAccelerationStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAccelerationStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AccelerationSts, 0, errno);
            manager.unregisterAccelerationStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAccelerationStsChange.result);
    }

    @Test
    void test_getAccelPdlPosn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getAccelPdlPosn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAccelPdlPosn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAccelPdlPosnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onAccelPdlPosnChange(float value) {
                onAccelPdlPosnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAccelPdlPosnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.AccelPdlPosn, 0.0f, errno);
            manager.unregisterAccelPdlPosnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAccelPdlPosnChange.result);
    }

    @Test
    void test_getActlAccelPdlPosn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getActlAccelPdlPosn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeActlAccelPdlPosn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onActlAccelPdlPosnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onActlAccelPdlPosnChange(float value) {
                onActlAccelPdlPosnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerActlAccelPdlPosnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ActlAccelPdlPosn, 0.0f, errno);
            manager.unregisterActlAccelPdlPosnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onActlAccelPdlPosnChange.result);
    }

    @Test
    void test_getADC_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getADC_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeADC_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onADC_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onADC_StatChange(int value) {
                onADC_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerADC_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ADC_Stat, 0, errno);
            manager.unregisterADC_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onADC_StatChange.result);
    }

    @Test
    void test_getASCM_HMI_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getASCM_HMI_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeASCM_HMI_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onASCM_HMI_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onASCM_HMI_StatChange(int value) {
                onASCM_HMI_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerASCM_HMI_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ASCM_HMI_Stat, 0, errno);
            manager.unregisterASCM_HMI_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onASCM_HMI_StatChange.result);
    }

    @Test
    void test_getASCM_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getASCM_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeASCM_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onASCM_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onASCM_StatChange(int value) {
                onASCM_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerASCM_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ASCM_Stat, 0, errno);
            manager.unregisterASCM_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onASCM_StatChange.result);
    }

    @Test
    void test_getAvg_Fuel_Econ() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getAvg_Fuel_Econ());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAvg_Fuel_Econ() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAvg_Fuel_EconChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onAvg_Fuel_EconChange(float value) {
                onAvg_Fuel_EconChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAvg_Fuel_EconChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Avg_Fuel_Econ, 0.0f, errno);
            manager.unregisterAvg_Fuel_EconChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAvg_Fuel_EconChange.result);
    }

    @Test
    void test_getAvgFuelEcon() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getAvgFuelEcon());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAvgFuelEcon() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAvgFuelEconChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onAvgFuelEconChange(float value) {
                onAvgFuelEconChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAvgFuelEconChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.AvgFuelEcon, 0.0f, errno);
            manager.unregisterAvgFuelEconChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAvgFuelEconChange.result);
    }

    @Test
    void test_getAvgFuelEcon_3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getAvgFuelEcon_3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAvgFuelEcon_3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAvgFuelEcon_3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onAvgFuelEcon_3Change(float value) {
                onAvgFuelEcon_3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAvgFuelEcon_3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.AvgFuelEcon_3, 0.0f, errno);
            manager.unregisterAvgFuelEcon_3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAvgFuelEcon_3Change.result);
    }

    @Test
    void test_getAxlLckrSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAxlLckrSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAxlLckrSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAxlLckrStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onAxlLckrStsChange(int value) {
                onAxlLckrStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAxlLckrStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AxlLckrSts, 0, errno);
            manager.unregisterAxlLckrStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAxlLckrStsChange.result);
    }

    @Test
    void test_getBrakeFluid() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBrakeFluid());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBrakeFluid() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBrakeFluidChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onBrakeFluidChange(int value) {
                onBrakeFluidChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBrakeFluidChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BrakeFluid, 0, errno);
            manager.unregisterBrakeFluidChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBrakeFluidChange.result);
    }

    @Test
    void test_getBrkPrss_TMC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getBrkPrss_TMC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBrkPrss_TMC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBrkPrss_TMCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onBrkPrss_TMCChange(float value) {
                onBrkPrss_TMCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBrkPrss_TMCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BrkPrss_TMC, 0.0f, errno);
            manager.unregisterBrkPrss_TMCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBrkPrss_TMCChange.result);
    }

    @Test
    void test_getCurrentGear() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCurrentGear());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCurrentGear() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCurrentGearChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onCurrentGearChange(int value) {
                onCurrentGearChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCurrentGearChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CurrentGear, 0, errno);
            manager.unregisterCurrentGearChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCurrentGearChange.result);
    }

    @Test
    void test_getDRIVE_STYLE_SELECTOR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDRIVE_STYLE_SELECTOR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDRIVE_STYLE_SELECTOR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDRIVE_STYLE_SELECTORChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onDRIVE_STYLE_SELECTORChange(int value) {
                onDRIVE_STYLE_SELECTORChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDRIVE_STYLE_SELECTORChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DRIVE_STYLE_SELECTOR, 0, errno);
            manager.unregisterDRIVE_STYLE_SELECTORChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDRIVE_STYLE_SELECTORChange.result);
    }

    @Test
    void test_getDriveStyleSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDriveStyleSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDriveStyleSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDriveStyleStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onDriveStyleStsChange(int value) {
                onDriveStyleStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDriveStyleStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DriveStyleSts, 0, errno);
            manager.unregisterDriveStyleStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDriveStyleStsChange.result);
    }

    @Test
    void test_getDrvMdHMI_2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDrvMdHMI_2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDrvMdHMI_2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDrvMdHMI_2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onDrvMdHMI_2Change(int value) {
                onDrvMdHMI_2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDrvMdHMI_2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DrvMdHMI_2, 0, errno);
            manager.unregisterDrvMdHMI_2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDrvMdHMI_2Change.result);
    }

    @Test
    void test_getDrvMdHMI_3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDrvMdHMI_3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDrvMdHMI_3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDrvMdHMI_3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onDrvMdHMI_3Change(int value) {
                onDrvMdHMI_3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDrvMdHMI_3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DrvMdHMI_3, 0, errno);
            manager.unregisterDrvMdHMI_3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDrvMdHMI_3Change.result);
    }

    @Test
    void test_getDrvMdHMI_4() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDrvMdHMI_4());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDrvMdHMI_4() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDrvMdHMI_4Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onDrvMdHMI_4Change(int value) {
                onDrvMdHMI_4Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDrvMdHMI_4Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DrvMdHMI_4, 0, errno);
            manager.unregisterDrvMdHMI_4Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDrvMdHMI_4Change.result);
    }

    @Test
    void test_getDrvRqShftROT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDrvRqShftROT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDrvRqShftROT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDrvRqShftROTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onDrvRqShftROTChange(int value) {
                onDrvRqShftROTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDrvRqShftROTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DrvRqShftROT, 0, errno);
            manager.unregisterDrvRqShftROTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDrvRqShftROTChange.result);
    }

    @Test
    void test_setDsbl_Loss_Of_Com() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetDsbl_Loss_Of_ComFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setDsbl_Loss_Of_Com(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Dsbl_Loss_Of_Com);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEB_Power() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEB_Power());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEB_Power() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEB_PowerChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onEB_PowerChange(int value) {
                onEB_PowerChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEB_PowerChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EB_Power, 0, errno);
            manager.unregisterEB_PowerChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEB_PowerChange.result);
    }

    @Test
    void test_getEconShftRq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEconShftRq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEconShftRq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEconShftRqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onEconShftRqChange(int value) {
                onEconShftRqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEconShftRqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EconShftRq, 0, errno);
            manager.unregisterEconShftRqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEconShftRqChange.result);
    }

    @Test
    void test_setEModeSwPsd() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetEModeSwPsdFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEModeSwPsd(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.EModeSwPsd);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEngineOilTemp_MP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineOilTemp_MP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineOilTemp_MP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineOilTemp_MPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onEngineOilTemp_MPChange(int value) {
                onEngineOilTemp_MPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineOilTemp_MPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngineOilTemp_MP, 0, errno);
            manager.unregisterEngineOilTemp_MPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineOilTemp_MPChange.result);
    }

    @Test
    void test_getEngineRPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineRPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineRPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineRPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onEngineRPMChange(int value) {
                onEngineRPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineRPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EngineRPM, 0.0f, errno);
            manager.unregisterEngineRPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineRPMChange.result);
    }

    @Test
    void test_getEngineSpeed_W() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineSpeed_W());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineSpeed_W() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineSpeed_WChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onEngineSpeed_WChange(int value) {
                onEngineSpeed_WChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineSpeed_WChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EngineSpeed_W, 0.0f, errno);
            manager.unregisterEngineSpeed_WChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineSpeed_WChange.result);
    }

    @Test
    void test_getEPBHoldSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEPBHoldSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEPBHoldSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEPBHoldStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onEPBHoldStsChange(int value) {
                onEPBHoldStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEPBHoldStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EPBHoldSts, 0, errno);
            manager.unregisterEPBHoldStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEPBHoldStsChange.result);
    }

    @Test
    void test_getEPS_MODE_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEPS_MODE_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEPS_MODE_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEPS_MODE_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onEPS_MODE_STATChange(int value) {
                onEPS_MODE_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEPS_MODE_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EPS_MODE_STAT, 0, errno);
            manager.unregisterEPS_MODE_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEPS_MODE_STATChange.result);
    }

    @Test
    void test_getESS_ENG_ST() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getESS_ENG_ST());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeESS_ENG_ST() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onESS_ENG_STChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onESS_ENG_STChange(int value) {
                onESS_ENG_STChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerESS_ENG_STChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ESS_ENG_ST, 0, errno);
            manager.unregisterESS_ENG_STChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onESS_ENG_STChange.result);
    }

    @Test
    void test_getFt_RrCouplingTrq_Actual() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFt_RrCouplingTrq_Actual());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFt_RrCouplingTrq_Actual() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFt_RrCouplingTrq_ActualChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onFt_RrCouplingTrq_ActualChange(int value) {
                onFt_RrCouplingTrq_ActualChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFt_RrCouplingTrq_ActualChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Ft_RrCouplingTrq_Actual, 0.0f, errno);
            manager.unregisterFt_RrCouplingTrq_ActualChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFt_RrCouplingTrq_ActualChange.result);
    }

    @Test
    void test_getFt_RrCouplingTrq_Desired() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFt_RrCouplingTrq_Desired());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFt_RrCouplingTrq_Desired() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFt_RrCouplingTrq_DesiredChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onFt_RrCouplingTrq_DesiredChange(int value) {
                onFt_RrCouplingTrq_DesiredChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFt_RrCouplingTrq_DesiredChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Ft_RrCouplingTrq_Desired, 0.0f, errno);
            manager.unregisterFt_RrCouplingTrq_DesiredChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFt_RrCouplingTrq_DesiredChange.result);
    }

    @Test
    void test_getFtAxlePrcntgAWD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFtAxlePrcntgAWD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFtAxlePrcntgAWD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFtAxlePrcntgAWDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onFtAxlePrcntgAWDChange(int value) {
                onFtAxlePrcntgAWDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFtAxlePrcntgAWDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.FtAxlePrcntgAWD, 0.0f, errno);
            manager.unregisterFtAxlePrcntgAWDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFtAxlePrcntgAWDChange.result);
    }

    @Test
    void test_getFuelLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFuelLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFuelLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFuelLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onFuelLevelChange(int value) {
                onFuelLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFuelLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.FuelLevel, 0.0f, errno);
            manager.unregisterFuelLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFuelLevelChange.result);
    }

    @Test
    void test_setGlobDrvMdRq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetGlobDrvMdRqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setGlobDrvMdRq(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.GlobDrvMdRq);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getGlobDrvMdSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGlobDrvMdSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGlobDrvMdSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGlobDrvMdStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onGlobDrvMdStsChange(int value) {
                onGlobDrvMdStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGlobDrvMdStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.GlobDrvMdSts, 0, errno);
            manager.unregisterGlobDrvMdStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGlobDrvMdStsChange.result);
    }

    @Test
    void test_getGr_Target() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGr_Target());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGr_Target() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGr_TargetChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onGr_TargetChange(int value) {
                onGr_TargetChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGr_TargetChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Gr_Target, 0, errno);
            manager.unregisterGr_TargetChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGr_TargetChange.result);
    }

    @Test
    void test_getHDCUserFdBck() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHDCUserFdBck());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHDCUserFdBck() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHDCUserFdBckChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onHDCUserFdBckChange(int value) {
                onHDCUserFdBckChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHDCUserFdBckChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HDCUserFdBck, 0, errno);
            manager.unregisterHDCUserFdBckChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHDCUserFdBckChange.result);
    }

    @Test
    void test_getHILL_DES_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHILL_DES_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHILL_DES_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHILL_DES_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onHILL_DES_STATChange(int value) {
                onHILL_DES_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHILL_DES_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HILL_DES_STAT, 0.0f, errno);
            manager.unregisterHILL_DES_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHILL_DES_STATChange.result);
    }

    @Test
    void test_getHybridDriveModeSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHybridDriveModeSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHybridDriveModeSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHybridDriveModeStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onHybridDriveModeStsChange(int value) {
                onHybridDriveModeStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHybridDriveModeStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HybridDriveModeSts, 0, errno);
            manager.unregisterHybridDriveModeStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHybridDriveModeStsChange.result);
    }

    @Test
    void test_getInst_Fuel_Econ() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getInst_Fuel_Econ());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeInst_Fuel_Econ() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onInst_Fuel_EconChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onInst_Fuel_EconChange(float value) {
                onInst_Fuel_EconChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerInst_Fuel_EconChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Inst_Fuel_Econ, 0.0f, errno);
            manager.unregisterInst_Fuel_EconChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onInst_Fuel_EconChange.result);
    }

    @Test
    void test_getInstantaneousFuelConsumption1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getInstantaneousFuelConsumption1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeInstantaneousFuelConsumption1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onInstantaneousFuelConsumption1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onInstantaneousFuelConsumption1Change(int value) {
                onInstantaneousFuelConsumption1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerInstantaneousFuelConsumption1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.InstantaneousFuelConsumption1, 0.0f, errno);
            manager.unregisterInstantaneousFuelConsumption1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onInstantaneousFuelConsumption1Change.result);
    }

    @Test
    void test_getInstantaneousFuelConsumption2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getInstantaneousFuelConsumption2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeInstantaneousFuelConsumption2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onInstantaneousFuelConsumption2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onInstantaneousFuelConsumption2Change(int value) {
                onInstantaneousFuelConsumption2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerInstantaneousFuelConsumption2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.InstantaneousFuelConsumption2, 0.0f, errno);
            manager.unregisterInstantaneousFuelConsumption2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onInstantaneousFuelConsumption2Change.result);
    }

    @Test
    void test_getInstantaneousFuelConsumption3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getInstantaneousFuelConsumption3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeInstantaneousFuelConsumption3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onInstantaneousFuelConsumption3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onInstantaneousFuelConsumption3Change(int value) {
                onInstantaneousFuelConsumption3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerInstantaneousFuelConsumption3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.InstantaneousFuelConsumption3, 0.0f, errno);
            manager.unregisterInstantaneousFuelConsumption3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onInstantaneousFuelConsumption3Change.result);
    }

    @Test
    void test_getKeyInIgn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getKeyInIgn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeKeyInIgn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onKeyInIgnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onKeyInIgnChange(int value) {
                onKeyInIgnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerKeyInIgnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.KeyInIgn, 0, errno);
            manager.unregisterKeyInIgnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onKeyInIgnChange.result);
    }

    @Test
    void test_getLatAcceleration() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getLatAcceleration());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLatAcceleration() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLatAccelerationChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onLatAccelerationChange(float value) {
                onLatAccelerationChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLatAccelerationChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.LatAcceleration, 0.0f, errno);
            manager.unregisterLatAccelerationChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLatAccelerationChange.result);
    }

    @Test
    void test_setLaunch_RPM_Selected_Setting2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetLaunch_RPM_Selected_Setting2Failed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setLaunch_RPM_Selected_Setting2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Launch_RPM_Selected_Setting2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getLaunchRPMsetting2_ESC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLaunchRPMsetting2_ESC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLaunchRPMsetting2_ESC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLaunchRPMsetting2_ESCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onLaunchRPMsetting2_ESCChange(int value) {
                onLaunchRPMsetting2_ESCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLaunchRPMsetting2_ESCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.LaunchRPMsetting2_ESC, 0.0f, errno);
            manager.unregisterLaunchRPMsetting2_ESCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLaunchRPMsetting2_ESCChange.result);
    }

    @Test
    void test_getLHF_Spin() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLHF_Spin());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLHF_Spin() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLHF_SpinChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onLHF_SpinChange(int value) {
                onLHF_SpinChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLHF_SpinChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LHF_Spin, 0, errno);
            manager.unregisterLHF_SpinChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLHF_SpinChange.result);
    }

    @Test
    void test_getLHFWheelSpeed() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getLHFWheelSpeed());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLHFWheelSpeed() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLHFWheelSpeedChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onLHFWheelSpeedChange(float value) {
                onLHFWheelSpeedChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLHFWheelSpeedChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.LHFWheelSpeed, 0.0f, errno);
            manager.unregisterLHFWheelSpeedChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLHFWheelSpeedChange.result);
    }

    @Test
    void test_getLHR_Spin() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLHR_Spin());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLHR_Spin() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLHR_SpinChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onLHR_SpinChange(int value) {
                onLHR_SpinChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLHR_SpinChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LHR_Spin, 0, errno);
            manager.unregisterLHR_SpinChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLHR_SpinChange.result);
    }

    @Test
    void test_getLHRWheelSpeed() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getLHRWheelSpeed());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLHRWheelSpeed() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLHRWheelSpeedChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onLHRWheelSpeedChange(float value) {
                onLHRWheelSpeedChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLHRWheelSpeedChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.LHRWheelSpeed, 0.0f, errno);
            manager.unregisterLHRWheelSpeedChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLHRWheelSpeedChange.result);
    }

    @Test
    void test_getLongAcceleration() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getLongAcceleration());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLongAcceleration() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLongAccelerationChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onLongAccelerationChange(float value) {
                onLongAccelerationChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLongAccelerationChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.LongAcceleration, 0.0f, errno);
            manager.unregisterLongAccelerationChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLongAccelerationChange.result);
    }

    @Test
    void test_getLT_DIST() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLT_DIST());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLT_DIST() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLT_DISTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onLT_DISTChange(int value) {
                onLT_DISTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLT_DISTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.LT_DIST, 0.0f, errno);
            manager.unregisterLT_DISTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLT_DISTChange.result);
    }

    @Test
    void test_getLwsSpeed() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLwsSpeed());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLwsSpeed() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLwsSpeedChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onLwsSpeedChange(int value) {
                onLwsSpeedChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLwsSpeedChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.LwsSpeed, 0.0f, errno);
            manager.unregisterLwsSpeedChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLwsSpeedChange.result);
    }

    @Test
    void test_getOverSteering() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOverSteering());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOverSteering() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOverSteeringChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onOverSteeringChange(int value) {
                onOverSteeringChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOverSteeringChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.OverSteering, 0.0f, errno);
            manager.unregisterOverSteeringChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOverSteeringChange.result);
    }

    @Test
    void test_setPaddlesModeReq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetPaddlesModeReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setPaddlesModeReq(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.PaddlesModeReq);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getPARK_BRAKE_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPARK_BRAKE_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePARK_BRAKE_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPARK_BRAKE_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPARK_BRAKE_STATChange(int value) {
                onPARK_BRAKE_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPARK_BRAKE_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PARK_BRAKE_STAT, 0, errno);
            manager.unregisterPARK_BRAKE_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPARK_BRAKE_STATChange.result);
    }

    @Test
    void test_getPARK_BRK_EGD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPARK_BRK_EGD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePARK_BRK_EGD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPARK_BRK_EGDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPARK_BRK_EGDChange(int value) {
                onPARK_BRK_EGDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPARK_BRK_EGDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PARK_BRK_EGD, 0, errno);
            manager.unregisterPARK_BRK_EGDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPARK_BRK_EGDChange.result);
    }

    @Test
    void test_getPitchAngle() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPitchAngle());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePitchAngle() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPitchAngleChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPitchAngleChange(int value) {
                onPitchAngleChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPitchAngleChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.PitchAngle, 0.0f, errno);
            manager.unregisterPitchAngleChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPitchAngleChange.result);
    }

    @Test
    void test_getPRND_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPRND_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePRND_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPRND_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPRND_STATChange(int value) {
                onPRND_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPRND_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PRND_STAT, 0, errno);
            manager.unregisterPRND_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPRND_STATChange.result);
    }

    @Test
    void test_getPRNDL_DISP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPRNDL_DISP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePRNDL_DISP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPRNDL_DISPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPRNDL_DISPChange(int value) {
                onPRNDL_DISPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPRNDL_DISPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PRNDL_DISP, 0, errno);
            manager.unregisterPRNDL_DISPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPRNDL_DISPChange.result);
    }

    @Test
    void test_getPSI_EnableSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPSI_EnableSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePSI_EnableSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPSI_EnableStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPSI_EnableStsChange(int value) {
                onPSI_EnableStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPSI_EnableStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PSI_EnableSts, 0, errno);
            manager.unregisterPSI_EnableStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPSI_EnableStsChange.result);
    }

    @Test
    void test_getPSI_Gr1_RPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPSI_Gr1_RPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePSI_Gr1_RPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPSI_Gr1_RPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPSI_Gr1_RPMChange(int value) {
                onPSI_Gr1_RPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPSI_Gr1_RPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.PSI_Gr1_RPM, 0.0f, errno);
            manager.unregisterPSI_Gr1_RPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPSI_Gr1_RPMChange.result);
    }

    @Test
    void test_setPSI_Gr1_RPM_SET() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetPSI_Gr1_RPM_SETFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setPSI_Gr1_RPM_SET(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.PSI_Gr1_RPM_SET);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getPSI_Gr2_RPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPSI_Gr2_RPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePSI_Gr2_RPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPSI_Gr2_RPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPSI_Gr2_RPMChange(int value) {
                onPSI_Gr2_RPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPSI_Gr2_RPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.PSI_Gr2_RPM, 0.0f, errno);
            manager.unregisterPSI_Gr2_RPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPSI_Gr2_RPMChange.result);
    }

    @Test
    void test_setPSI_Gr2_RPM_SET() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetPSI_Gr2_RPM_SETFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setPSI_Gr2_RPM_SET(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.PSI_Gr2_RPM_SET);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getPSI_Gr3_RPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPSI_Gr3_RPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePSI_Gr3_RPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPSI_Gr3_RPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPSI_Gr3_RPMChange(int value) {
                onPSI_Gr3_RPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPSI_Gr3_RPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.PSI_Gr3_RPM, 0.0f, errno);
            manager.unregisterPSI_Gr3_RPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPSI_Gr3_RPMChange.result);
    }

    @Test
    void test_setPSI_Gr3_RPM_SET() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetPSI_Gr3_RPM_SETFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setPSI_Gr3_RPM_SET(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.PSI_Gr3_RPM_SET);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getPSI_Gr4_RPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPSI_Gr4_RPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePSI_Gr4_RPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPSI_Gr4_RPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPSI_Gr4_RPMChange(int value) {
                onPSI_Gr4_RPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPSI_Gr4_RPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.PSI_Gr4_RPM, 0.0f, errno);
            manager.unregisterPSI_Gr4_RPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPSI_Gr4_RPMChange.result);
    }

    @Test
    void test_setPSI_Gr4_RPM_SET() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetPSI_Gr4_RPM_SETFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setPSI_Gr4_RPM_SET(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.PSI_Gr4_RPM_SET);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getPSI_Gr5_RPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPSI_Gr5_RPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePSI_Gr5_RPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPSI_Gr5_RPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPSI_Gr5_RPMChange(int value) {
                onPSI_Gr5_RPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPSI_Gr5_RPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.PSI_Gr5_RPM, 0.0f, errno);
            manager.unregisterPSI_Gr5_RPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPSI_Gr5_RPMChange.result);
    }

    @Test
    void test_setPSI_Gr5_RPM_SET() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetPSI_Gr5_RPM_SETFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setPSI_Gr5_RPM_SET(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.PSI_Gr5_RPM_SET);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getPSI_Max_RPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPSI_Max_RPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePSI_Max_RPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPSI_Max_RPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPSI_Max_RPMChange(int value) {
                onPSI_Max_RPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPSI_Max_RPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.PSI_Max_RPM, 0.0f, errno);
            manager.unregisterPSI_Max_RPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPSI_Max_RPMChange.result);
    }

    @Test
    void test_setPSI_RPM_Reset() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetPSI_RPM_ResetFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setPSI_RPM_Reset(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.PSI_RPM_Reset);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setPSI_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetPSI_RqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setPSI_Rq(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.PSI_Rq);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getPwrtrnHV_IsolStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPwrtrnHV_IsolStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePwrtrnHV_IsolStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPwrtrnHV_IsolStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onPwrtrnHV_IsolStatChange(int value) {
                onPwrtrnHV_IsolStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPwrtrnHV_IsolStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PwrtrnHV_IsolStat, 0, errno);
            manager.unregisterPwrtrnHV_IsolStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPwrtrnHV_IsolStatChange.result);
    }

    @Test
    void test_getRadioTractionControl_Ind() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRadioTractionControl_Ind());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRadioTractionControl_Ind() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRadioTractionControl_IndChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onRadioTractionControl_IndChange(int value) {
                onRadioTractionControl_IndChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRadioTractionControl_IndChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RadioTractionControl_Ind, 0, errno);
            manager.unregisterRadioTractionControl_IndChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRadioTractionControl_IndChange.result);
    }

    @Test
    void test_getReverseGearStatus() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getReverseGearStatus());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeReverseGearStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onReverseGearStatusChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onReverseGearStatusChange(int value) {
                onReverseGearStatusChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerReverseGearStatusChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ReverseGearStatus, 0, errno);
            manager.unregisterReverseGearStatusChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onReverseGearStatusChange.result);
    }

    @Test
    void test_getRHF_Spin() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRHF_Spin());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRHF_Spin() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRHF_SpinChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onRHF_SpinChange(int value) {
                onRHF_SpinChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRHF_SpinChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RHF_Spin, 0, errno);
            manager.unregisterRHF_SpinChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRHF_SpinChange.result);
    }

    @Test
    void test_getRHFWheelSpeed() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getRHFWheelSpeed());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRHFWheelSpeed() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRHFWheelSpeedChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onRHFWheelSpeedChange(float value) {
                onRHFWheelSpeedChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRHFWheelSpeedChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.RHFWheelSpeed, 0.0f, errno);
            manager.unregisterRHFWheelSpeedChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRHFWheelSpeedChange.result);
    }

    @Test
    void test_getRHR_Spin() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRHR_Spin());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRHR_Spin() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRHR_SpinChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onRHR_SpinChange(int value) {
                onRHR_SpinChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRHR_SpinChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RHR_Spin, 0, errno);
            manager.unregisterRHR_SpinChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRHR_SpinChange.result);
    }

    @Test
    void test_getRHRWheelSpeed() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getRHRWheelSpeed());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRHRWheelSpeed() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRHRWheelSpeedChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onRHRWheelSpeedChange(float value) {
                onRHRWheelSpeedChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRHRWheelSpeedChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.RHRWheelSpeed, 0.0f, errno);
            manager.unregisterRHRWheelSpeedChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRHRWheelSpeedChange.result);
    }

    @Test
    void test_getRollAngle() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRollAngle());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRollAngle() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRollAngleChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onRollAngleChange(int value) {
                onRollAngleChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRollAngleChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.RollAngle, 0.0f, errno);
            manager.unregisterRollAngleChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRollAngleChange.result);
    }

    @Test
    void test_getRrLkTrq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRrLkTrq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRrLkTrq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRrLkTrqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onRrLkTrqChange(int value) {
                onRrLkTrqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRrLkTrqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.RrLkTrq, 0.0f, errno);
            manager.unregisterRrLkTrqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRrLkTrqChange.result);
    }

    @Test
    void test_getRT_DIST() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRT_DIST());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRT_DIST() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRT_DISTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onRT_DISTChange(int value) {
                onRT_DISTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRT_DISTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.RT_DIST, 0.0f, errno);
            manager.unregisterRT_DISTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRT_DISTChange.result);
    }

    @Test
    void test_getSHFT_PROG() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSHFT_PROG());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSHFT_PROG() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSHFT_PROGChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSHFT_PROGChange(int value) {
                onSHFT_PROGChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSHFT_PROGChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SHFT_PROG, 0.0f, errno);
            manager.unregisterSHFT_PROGChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSHFT_PROGChange.result);
    }

    @Test
    void test_getShiftLeverPositionReq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getShiftLeverPositionReq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeShiftLeverPositionReq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onShiftLeverPositionReqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onShiftLeverPositionReqChange(int value) {
                onShiftLeverPositionReqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerShiftLeverPositionReqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ShiftLeverPositionReq, 0, errno);
            manager.unregisterShiftLeverPositionReqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onShiftLeverPositionReqChange.result);
    }

    @Test
    void test_getSlip_Control_Sel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSlip_Control_Sel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSlip_Control_Sel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSlip_Control_SelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSlip_Control_SelChange(int value) {
                onSlip_Control_SelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSlip_Control_SelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Slip_Control_Sel, 0, errno);
            manager.unregisterSlip_Control_SelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSlip_Control_SelChange.result);
    }

    @Test
    void test_setSlip_Control_Sel_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetSlip_Control_Sel_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSlip_Control_Sel_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Slip_Control_Sel_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getSlope() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSlope());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSlope() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSlopeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSlopeChange(int value) {
                onSlopeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSlopeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Slope, 0.0f, errno);
            manager.unregisterSlopeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSlopeChange.result);
    }

    @Test
    void test_getSTR_DIR_LT_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSTR_DIR_LT_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSTR_DIR_LT_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSTR_DIR_LT_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSTR_DIR_LT_STATChange(int value) {
                onSTR_DIR_LT_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSTR_DIR_LT_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.STR_DIR_LT_STAT, 0, errno);
            manager.unregisterSTR_DIR_LT_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSTR_DIR_LT_STATChange.result);
    }

    @Test
    void test_setSuspStiffnessRaceETM_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetSuspStiffnessRaceETM_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSuspStiffnessRaceETM_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.SuspStiffnessRaceETM_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getSuspStiffnessRaceETMSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSuspStiffnessRaceETMSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSuspStiffnessRaceETMSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSuspStiffnessRaceETMStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSuspStiffnessRaceETMStsChange(int value) {
                onSuspStiffnessRaceETMStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSuspStiffnessRaceETMStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SuspStiffnessRaceETMSts, 0, errno);
            manager.unregisterSuspStiffnessRaceETMStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSuspStiffnessRaceETMStsChange.result);
    }

    @Test
    void test_setSuspStiffnessSportETM_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetSuspStiffnessSportETM_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSuspStiffnessSportETM_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.SuspStiffnessSportETM_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getSuspStiffnessSportETMSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSuspStiffnessSportETMSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSuspStiffnessSportETMSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSuspStiffnessSportETMStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSuspStiffnessSportETMStsChange(int value) {
                onSuspStiffnessSportETMStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSuspStiffnessSportETMStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SuspStiffnessSportETMSts, 0, errno);
            manager.unregisterSuspStiffnessSportETMStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSuspStiffnessSportETMStsChange.result);
    }

    @Test
    void test_getTCASE_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTCASE_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTCASE_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTCASE_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTCASE_STATChange(int value) {
                onTCASE_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTCASE_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TCASE_STAT, 0, errno);
            manager.unregisterTCASE_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTCASE_STATChange.result);
    }

    @Test
    void test_getTcase2WD_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTcase2WD_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTcase2WD_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTcase2WD_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTcase2WD_StatChange(int value) {
                onTcase2WD_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTcase2WD_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Tcase2WD_Stat, 0, errno);
            manager.unregisterTcase2WD_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTcase2WD_StatChange.result);
    }

    @Test
    void test_getTcase4Lock() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTcase4Lock());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTcase4Lock() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTcase4LockChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTcase4LockChange(int value) {
                onTcase4LockChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTcase4LockChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Tcase4Lock, 0, errno);
            manager.unregisterTcase4LockChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTcase4LockChange.result);
    }

    @Test
    void test_getTcaseAWD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTcaseAWD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTcaseAWD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTcaseAWDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTcaseAWDChange(int value) {
                onTcaseAWDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTcaseAWDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TcaseAWD, 0, errno);
            manager.unregisterTcaseAWDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTcaseAWDChange.result);
    }

    @Test
    void test_setTCaseAWD_DrvMdRq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetTCaseAWD_DrvMdRqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setTCaseAWD_DrvMdRq(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.TCaseAWD_DrvMdRq);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getTerrainModeStat_ECM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTerrainModeStat_ECM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTerrainModeStat_ECM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTerrainModeStat_ECMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTerrainModeStat_ECMChange(int value) {
                onTerrainModeStat_ECMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTerrainModeStat_ECMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TerrainModeStat_ECM, 0, errno);
            manager.unregisterTerrainModeStat_ECMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTerrainModeStat_ECMChange.result);
    }

    @Test
    void test_setTimeAttack_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetTimeAttack_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setTimeAttack_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.TimeAttack_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getTimeAttackSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTimeAttackSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTimeAttackSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTimeAttackStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTimeAttackStsChange(int value) {
                onTimeAttackStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTimeAttackStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TimeAttackSts, 0, errno);
            manager.unregisterTimeAttackStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTimeAttackStsChange.result);
    }

    @Test
    void test_getTireFL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTireFL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTireFL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTireFLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTireFLChange(int value) {
                onTireFLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTireFLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TireFL, 0, errno);
            manager.unregisterTireFLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTireFLChange.result);
    }

    @Test
    void test_getTireFL_240() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTireFL_240());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTireFL_240() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTireFL_240Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTireFL_240Change(int value) {
                onTireFL_240Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTireFL_240Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TireFL_240, 0, errno);
            manager.unregisterTireFL_240Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTireFL_240Change.result);
    }

    @Test
    void test_getTireFR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTireFR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTireFR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTireFRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTireFRChange(int value) {
                onTireFRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTireFRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TireFR, 0, errno);
            manager.unregisterTireFRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTireFRChange.result);
    }

    @Test
    void test_getTireFR_240() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTireFR_240());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTireFR_240() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTireFR_240Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTireFR_240Change(int value) {
                onTireFR_240Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTireFR_240Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TireFR_240, 0, errno);
            manager.unregisterTireFR_240Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTireFR_240Change.result);
    }

    @Test
    void test_getTirePressFL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTirePressFL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTirePressFL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTirePressFLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTirePressFLChange(int value) {
                onTirePressFLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTirePressFLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TirePressFL, 0.0f, errno);
            manager.unregisterTirePressFLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTirePressFLChange.result);
    }

    @Test
    void test_getTirePressFL_240() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getTirePressFL_240());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTirePressFL_240() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTirePressFL_240Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTirePressFL_240Change(float value) {
                onTirePressFL_240Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTirePressFL_240Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TirePressFL_240, 0.0f, errno);
            manager.unregisterTirePressFL_240Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTirePressFL_240Change.result);
    }

    @Test
    void test_getTirePressFR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTirePressFR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTirePressFR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTirePressFRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTirePressFRChange(int value) {
                onTirePressFRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTirePressFRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TirePressFR, 0.0f, errno);
            manager.unregisterTirePressFRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTirePressFRChange.result);
    }

    @Test
    void test_getTirePressFR_240() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getTirePressFR_240());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTirePressFR_240() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTirePressFR_240Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTirePressFR_240Change(float value) {
                onTirePressFR_240Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTirePressFR_240Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TirePressFR_240, 0.0f, errno);
            manager.unregisterTirePressFR_240Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTirePressFR_240Change.result);
    }

    @Test
    void test_getTirePressRL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTirePressRL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTirePressRL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTirePressRLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTirePressRLChange(int value) {
                onTirePressRLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTirePressRLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TirePressRL, 0.0f, errno);
            manager.unregisterTirePressRLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTirePressRLChange.result);
    }

    @Test
    void test_getTirePressRL_240() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getTirePressRL_240());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTirePressRL_240() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTirePressRL_240Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTirePressRL_240Change(float value) {
                onTirePressRL_240Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTirePressRL_240Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TirePressRL_240, 0.0f, errno);
            manager.unregisterTirePressRL_240Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTirePressRL_240Change.result);
    }

    @Test
    void test_getTirePressRR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTirePressRR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTirePressRR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTirePressRRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTirePressRRChange(int value) {
                onTirePressRRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTirePressRRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TirePressRR, 0.0f, errno);
            manager.unregisterTirePressRRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTirePressRRChange.result);
    }

    @Test
    void test_getTirePressRR_240() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getTirePressRR_240());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTirePressRR_240() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTirePressRR_240Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTirePressRR_240Change(float value) {
                onTirePressRR_240Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTirePressRR_240Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TirePressRR_240, 0.0f, errno);
            manager.unregisterTirePressRR_240Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTirePressRR_240Change.result);
    }

    @Test
    void test_getTirePressSpr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTirePressSpr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTirePressSpr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTirePressSprChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTirePressSprChange(int value) {
                onTirePressSprChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTirePressSprChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TirePressSpr, 0.0f, errno);
            manager.unregisterTirePressSprChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTirePressSprChange.result);
    }

    @Test
    void test_getTireRL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTireRL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTireRL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTireRLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTireRLChange(int value) {
                onTireRLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTireRLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TireRL, 0, errno);
            manager.unregisterTireRLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTireRLChange.result);
    }

    @Test
    void test_getTireRL_240() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTireRL_240());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTireRL_240() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTireRL_240Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTireRL_240Change(int value) {
                onTireRL_240Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTireRL_240Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TireRL_240, 0, errno);
            manager.unregisterTireRL_240Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTireRL_240Change.result);
    }

    @Test
    void test_getTireRR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTireRR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTireRR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTireRRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTireRRChange(int value) {
                onTireRRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTireRRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TireRR, 0, errno);
            manager.unregisterTireRRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTireRRChange.result);
    }

    @Test
    void test_getTireRR_240() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTireRR_240());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTireRR_240() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTireRR_240Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTireRR_240Change(int value) {
                onTireRR_240Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTireRR_240Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TireRR_240, 0, errno);
            manager.unregisterTireRR_240Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTireRR_240Change.result);
    }

    @Test
    void test_getTireSpr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTireSpr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTireSpr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTireSprChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTireSprChange(int value) {
                onTireSprChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTireSprChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TireSpr, 0, errno);
            manager.unregisterTireSprChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTireSprChange.result);
    }

    @Test
    void test_getTPMLearnHornChirp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTPMLearnHornChirp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTPMLearnHornChirp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTPMLearnHornChirpChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTPMLearnHornChirpChange(int value) {
                onTPMLearnHornChirpChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTPMLearnHornChirpChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TPMLearnHornChirp, 0, errno);
            manager.unregisterTPMLearnHornChirpChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTPMLearnHornChirpChange.result);
    }

    @Test
    void test_getTrailerConnectedSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerConnectedSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerConnectedSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerConnectedStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerConnectedStsChange(int value) {
                onTrailerConnectedStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerConnectedStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrailerConnectedSts, 0, errno);
            manager.unregisterTrailerConnectedStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerConnectedStsChange.result);
    }

    @Test
    void test_getTrailerNumber() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerNumber());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerNumber() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerNumberChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerNumberChange(int value) {
                onTrailerNumberChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerNumberChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrailerNumber, 0, errno);
            manager.unregisterTrailerNumberChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerNumberChange.result);
    }

    @Test
    void test_getTrailerStyle() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerStyle());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerStyle() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerStyleChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerStyleChange(int value) {
                onTrailerStyleChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerStyleChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrailerStyle, 0, errno);
            manager.unregisterTrailerStyleChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerStyleChange.result);
    }

    @Test
    void test_getTrailerTirePress1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress1Change(int value) {
                onTrailerTirePress1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress1, 0.0f, errno);
            manager.unregisterTrailerTirePress1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress1Change.result);
    }

    @Test
    void test_getTrailerTirePress10() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress10());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress10() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress10Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress10Change(int value) {
                onTrailerTirePress10Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress10Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress10, 0.0f, errno);
            manager.unregisterTrailerTirePress10Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress10Change.result);
    }

    @Test
    void test_getTrailerTirePress11() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress11());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress11() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress11Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress11Change(int value) {
                onTrailerTirePress11Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress11Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress11, 0.0f, errno);
            manager.unregisterTrailerTirePress11Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress11Change.result);
    }

    @Test
    void test_getTrailerTirePress12() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress12());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress12() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress12Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress12Change(int value) {
                onTrailerTirePress12Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress12Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress12, 0.0f, errno);
            manager.unregisterTrailerTirePress12Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress12Change.result);
    }

    @Test
    void test_getTrailerTirePress2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress2Change(int value) {
                onTrailerTirePress2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress2, 0.0f, errno);
            manager.unregisterTrailerTirePress2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress2Change.result);
    }

    @Test
    void test_getTrailerTirePress3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress3Change(int value) {
                onTrailerTirePress3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress3, 0.0f, errno);
            manager.unregisterTrailerTirePress3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress3Change.result);
    }

    @Test
    void test_getTrailerTirePress4() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress4());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress4() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress4Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress4Change(int value) {
                onTrailerTirePress4Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress4Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress4, 0.0f, errno);
            manager.unregisterTrailerTirePress4Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress4Change.result);
    }

    @Test
    void test_getTrailerTirePress5() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress5());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress5() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress5Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress5Change(int value) {
                onTrailerTirePress5Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress5Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress5, 0.0f, errno);
            manager.unregisterTrailerTirePress5Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress5Change.result);
    }

    @Test
    void test_getTrailerTirePress6() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress6());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress6() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress6Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress6Change(int value) {
                onTrailerTirePress6Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress6Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress6, 0.0f, errno);
            manager.unregisterTrailerTirePress6Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress6Change.result);
    }

    @Test
    void test_getTrailerTirePress7() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress7());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress7() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress7Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress7Change(int value) {
                onTrailerTirePress7Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress7Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress7, 0.0f, errno);
            manager.unregisterTrailerTirePress7Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress7Change.result);
    }

    @Test
    void test_getTrailerTirePress8() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress8());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress8() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress8Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress8Change(int value) {
                onTrailerTirePress8Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress8Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress8, 0.0f, errno);
            manager.unregisterTrailerTirePress8Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress8Change.result);
    }

    @Test
    void test_getTrailerTirePress9() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerTirePress9());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerTirePress9() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerTirePress9Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrailerTirePress9Change(int value) {
                onTrailerTirePress9Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerTirePress9Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerTirePress9, 0.0f, errno);
            manager.unregisterTrailerTirePress9Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerTirePress9Change.result);
    }

    @Test
    void test_getTransmissionType() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTransmissionType());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTransmissionType() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTransmissionTypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTransmissionTypeChange(int value) {
                onTransmissionTypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTransmissionTypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TransmissionType, 0, errno);
            manager.unregisterTransmissionTypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTransmissionTypeChange.result);
    }

    @Test
    void test_getTrlrStyle_1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlrStyle_1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlrStyle_1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlrStyle_1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlrStyle_1Change(int value) {
                onTrlrStyle_1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlrStyle_1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlrStyle_1, 0, errno);
            manager.unregisterTrlrStyle_1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlrStyle_1Change.result);
    }

    @Test
    void test_getTrlrStyle_2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlrStyle_2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlrStyle_2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlrStyle_2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlrStyle_2Change(int value) {
                onTrlrStyle_2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlrStyle_2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlrStyle_2, 0, errno);
            manager.unregisterTrlrStyle_2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlrStyle_2Change.result);
    }

    @Test
    void test_getTrlrStyle_3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlrStyle_3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlrStyle_3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlrStyle_3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlrStyle_3Change(int value) {
                onTrlrStyle_3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlrStyle_3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlrStyle_3, 0, errno);
            manager.unregisterTrlrStyle_3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlrStyle_3Change.result);
    }

    @Test
    void test_getTrlrStyle_4() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlrStyle_4());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlrStyle_4() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlrStyle_4Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlrStyle_4Change(int value) {
                onTrlrStyle_4Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlrStyle_4Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlrStyle_4, 0, errno);
            manager.unregisterTrlrStyle_4Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlrStyle_4Change.result);
    }

    @Test
    void test_getTrlTire10Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire10Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire10Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire10StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire10StatChange(int value) {
                onTrlTire10StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire10StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire10Stat, 0, errno);
            manager.unregisterTrlTire10StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire10StatChange.result);
    }

    @Test
    void test_getTrlTire11Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire11Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire11Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire11StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire11StatChange(int value) {
                onTrlTire11StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire11StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire11Stat, 0, errno);
            manager.unregisterTrlTire11StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire11StatChange.result);
    }

    @Test
    void test_getTrlTire12Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire12Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire12Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire12StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire12StatChange(int value) {
                onTrlTire12StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire12StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire12Stat, 0, errno);
            manager.unregisterTrlTire12StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire12StatChange.result);
    }

    @Test
    void test_getTrlTire1Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire1Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire1Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire1StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire1StatChange(int value) {
                onTrlTire1StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire1StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire1Stat, 0, errno);
            manager.unregisterTrlTire1StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire1StatChange.result);
    }

    @Test
    void test_getTrlTire2Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire2Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire2Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire2StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire2StatChange(int value) {
                onTrlTire2StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire2StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire2Stat, 0, errno);
            manager.unregisterTrlTire2StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire2StatChange.result);
    }

    @Test
    void test_getTrlTire3Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire3Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire3Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire3StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire3StatChange(int value) {
                onTrlTire3StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire3StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire3Stat, 0, errno);
            manager.unregisterTrlTire3StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire3StatChange.result);
    }

    @Test
    void test_getTrlTire4Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire4Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire4Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire4StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire4StatChange(int value) {
                onTrlTire4StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire4StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire4Stat, 0, errno);
            manager.unregisterTrlTire4StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire4StatChange.result);
    }

    @Test
    void test_getTrlTire5Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire5Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire5Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire5StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire5StatChange(int value) {
                onTrlTire5StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire5StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire5Stat, 0, errno);
            manager.unregisterTrlTire5StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire5StatChange.result);
    }

    @Test
    void test_getTrlTire6Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire6Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire6Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire6StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire6StatChange(int value) {
                onTrlTire6StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire6StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire6Stat, 0, errno);
            manager.unregisterTrlTire6StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire6StatChange.result);
    }

    @Test
    void test_getTrlTire7Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire7Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire7Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire7StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire7StatChange(int value) {
                onTrlTire7StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire7StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire7Stat, 0, errno);
            manager.unregisterTrlTire7StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire7StatChange.result);
    }

    @Test
    void test_getTrlTire8Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire8Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire8Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire8StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire8StatChange(int value) {
                onTrlTire8StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire8StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire8Stat, 0, errno);
            manager.unregisterTrlTire8StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire8StatChange.result);
    }

    @Test
    void test_getTrlTire9Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlTire9Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTire9Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTire9StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTrlTire9StatChange(int value) {
                onTrlTire9StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTire9StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlTire9Stat, 0, errno);
            manager.unregisterTrlTire9StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTire9StatChange.result);
    }

    @Test
    void test_setTrns_DrvMdReq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onSetTrns_DrvMdReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setTrns_DrvMdReq(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Trns_DrvMdReq);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getTYRE_PRESSURE_SYSTEM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTYRE_PRESSURE_SYSTEM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTYRE_PRESSURE_SYSTEM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTYRE_PRESSURE_SYSTEMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onTYRE_PRESSURE_SYSTEMChange(int value) {
                onTYRE_PRESSURE_SYSTEMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTYRE_PRESSURE_SYSTEMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TYRE_PRESSURE_SYSTEM, 0, errno);
            manager.unregisterTYRE_PRESSURE_SYSTEMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTYRE_PRESSURE_SYSTEMChange.result);
    }

    @Test
    void test_getUnderSteering() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getUnderSteering());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeUnderSteering() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onUnderSteeringChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onUnderSteeringChange(int value) {
                onUnderSteeringChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerUnderSteeringChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.UnderSteering, 0.0f, errno);
            manager.unregisterUnderSteeringChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onUnderSteeringChange.result);
    }

    @Test
    void test_getVehAccel_X() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVehAccel_X());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehAccel_X() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehAccel_XChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehAccel_XChange(float value) {
                onVehAccel_XChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehAccel_XChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehAccel_X, 0.0f, errno);
            manager.unregisterVehAccel_XChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehAccel_XChange.result);
    }

    @Test
    void test_getVehAccel_X_Offset() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVehAccel_X_Offset());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehAccel_X_Offset() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehAccel_X_OffsetChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehAccel_X_OffsetChange(float value) {
                onVehAccel_X_OffsetChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehAccel_X_OffsetChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehAccel_X_Offset, 0.0f, errno);
            manager.unregisterVehAccel_X_OffsetChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehAccel_X_OffsetChange.result);
    }

    @Test
    void test_getVehAccel_Y() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVehAccel_Y());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehAccel_Y() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehAccel_YChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehAccel_YChange(float value) {
                onVehAccel_YChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehAccel_YChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehAccel_Y, 0.0f, errno);
            manager.unregisterVehAccel_YChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehAccel_YChange.result);
    }

    @Test
    void test_getVehAccel_Y_Offset() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVehAccel_Y_Offset());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehAccel_Y_Offset() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehAccel_Y_OffsetChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehAccel_Y_OffsetChange(float value) {
                onVehAccel_Y_OffsetChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehAccel_Y_OffsetChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehAccel_Y_Offset, 0.0f, errno);
            manager.unregisterVehAccel_Y_OffsetChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehAccel_Y_OffsetChange.result);
    }

    @Test
    void test_getVehPerfAccel_X() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVehPerfAccel_X());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehPerfAccel_X() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehPerfAccel_XChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehPerfAccel_XChange(float value) {
                onVehPerfAccel_XChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehPerfAccel_XChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehPerfAccel_X, 0.0f, errno);
            manager.unregisterVehPerfAccel_XChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehPerfAccel_XChange.result);
    }

    @Test
    void test_getVehPerfAccel_Y() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVehPerfAccel_Y());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehPerfAccel_Y() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehPerfAccel_YChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehPerfAccel_YChange(float value) {
                onVehPerfAccel_YChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehPerfAccel_YChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehPerfAccel_Y, 0.0f, errno);
            manager.unregisterVehPerfAccel_YChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehPerfAccel_YChange.result);
    }

    @Test
    void test_getVehPerfAccelPeak_X_Neg() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVehPerfAccelPeak_X_Neg());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehPerfAccelPeak_X_Neg() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehPerfAccelPeak_X_NegChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehPerfAccelPeak_X_NegChange(float value) {
                onVehPerfAccelPeak_X_NegChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehPerfAccelPeak_X_NegChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehPerfAccelPeak_X_Neg, 0.0f, errno);
            manager.unregisterVehPerfAccelPeak_X_NegChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehPerfAccelPeak_X_NegChange.result);
    }

    @Test
    void test_getVehPerfAccelPeak_X_Pos() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVehPerfAccelPeak_X_Pos());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehPerfAccelPeak_X_Pos() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehPerfAccelPeak_X_PosChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehPerfAccelPeak_X_PosChange(float value) {
                onVehPerfAccelPeak_X_PosChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehPerfAccelPeak_X_PosChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehPerfAccelPeak_X_Pos, 0.0f, errno);
            manager.unregisterVehPerfAccelPeak_X_PosChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehPerfAccelPeak_X_PosChange.result);
    }

    @Test
    void test_getVehPerfAccelPeak_Y_Neg() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVehPerfAccelPeak_Y_Neg());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehPerfAccelPeak_Y_Neg() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehPerfAccelPeak_Y_NegChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehPerfAccelPeak_Y_NegChange(float value) {
                onVehPerfAccelPeak_Y_NegChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehPerfAccelPeak_Y_NegChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehPerfAccelPeak_Y_Neg, 0.0f, errno);
            manager.unregisterVehPerfAccelPeak_Y_NegChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehPerfAccelPeak_Y_NegChange.result);
    }

    @Test
    void test_getVehPerfAccelPeak_Y_Pos() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVehPerfAccelPeak_Y_Pos());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehPerfAccelPeak_Y_Pos() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehPerfAccelPeak_Y_PosChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehPerfAccelPeak_Y_PosChange(float value) {
                onVehPerfAccelPeak_Y_PosChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehPerfAccelPeak_Y_PosChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehPerfAccelPeak_Y_Pos, 0.0f, errno);
            manager.unregisterVehPerfAccelPeak_Y_PosChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehPerfAccelPeak_Y_PosChange.result);
    }

    @Test
    void test_getVehSpdDisp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVehSpdDisp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehSpdDisp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehSpdDispChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onVehSpdDispChange(int value) {
                onVehSpdDispChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehSpdDispChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VehSpdDisp, 0.0f, errno);
            manager.unregisterVehSpdDispChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehSpdDispChange.result);
    }

    @Test
    void test_getWhlPlsCnt_FL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWhlPlsCnt_FL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWhlPlsCnt_FL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWhlPlsCnt_FLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onWhlPlsCnt_FLChange(int value) {
                onWhlPlsCnt_FLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWhlPlsCnt_FLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.WhlPlsCnt_FL, 0.0f, errno);
            manager.unregisterWhlPlsCnt_FLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWhlPlsCnt_FLChange.result);
    }

    @Test
    void test_getWhlPlsCnt_FR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWhlPlsCnt_FR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWhlPlsCnt_FR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWhlPlsCnt_FRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onWhlPlsCnt_FRChange(int value) {
                onWhlPlsCnt_FRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWhlPlsCnt_FRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.WhlPlsCnt_FR, 0.0f, errno);
            manager.unregisterWhlPlsCnt_FRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWhlPlsCnt_FRChange.result);
    }

    @Test
    void test_getWhlPlsCnt_RL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWhlPlsCnt_RL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWhlPlsCnt_RL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWhlPlsCnt_RLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onWhlPlsCnt_RLChange(int value) {
                onWhlPlsCnt_RLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWhlPlsCnt_RLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.WhlPlsCnt_RL, 0.0f, errno);
            manager.unregisterWhlPlsCnt_RLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWhlPlsCnt_RLChange.result);
    }

    @Test
    void test_getWhlPlsCnt_RR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWhlPlsCnt_RR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWhlPlsCnt_RR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWhlPlsCnt_RRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onWhlPlsCnt_RRChange(int value) {
                onWhlPlsCnt_RRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWhlPlsCnt_RRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.WhlPlsCnt_RR, 0.0f, errno);
            manager.unregisterWhlPlsCnt_RRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWhlPlsCnt_RRChange.result);
    }

    @Test
    void test_getWhlRPM_FL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getWhlRPM_FL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWhlRPM_FL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWhlRPM_FLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onWhlRPM_FLChange(float value) {
                onWhlRPM_FLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWhlRPM_FLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.WhlRPM_FL, 0.0f, errno);
            manager.unregisterWhlRPM_FLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWhlRPM_FLChange.result);
    }

    @Test
    void test_getWhlRPM_FR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getWhlRPM_FR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWhlRPM_FR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWhlRPM_FRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onWhlRPM_FRChange(float value) {
                onWhlRPM_FRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWhlRPM_FRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.WhlRPM_FR, 0.0f, errno);
            manager.unregisterWhlRPM_FRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWhlRPM_FRChange.result);
    }

    @Test
    void test_getWhlRPM_RL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getWhlRPM_RL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWhlRPM_RL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWhlRPM_RLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onWhlRPM_RLChange(float value) {
                onWhlRPM_RLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWhlRPM_RLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.WhlRPM_RL, 0.0f, errno);
            manager.unregisterWhlRPM_RLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWhlRPM_RLChange.result);
    }

    @Test
    void test_getWhlRPM_RR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getWhlRPM_RR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWhlRPM_RR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWhlRPM_RRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onWhlRPM_RRChange(float value) {
                onWhlRPM_RRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWhlRPM_RRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.WhlRPM_RR, 0.0f, errno);
            manager.unregisterWhlRPM_RRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWhlRPM_RRChange.result);
    }

    @Test
    void test_getYawRate() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getYawRate());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeYawRate() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onYawRateChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onYawRateChange(float value) {
                onYawRateChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerYawRateChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.YawRate, 0.0f, errno);
            manager.unregisterYawRateChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onYawRateChange.result);
    }

    @Test
    void test_getZacceleration() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getZacceleration());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeZacceleration() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onZaccelerationChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback cb = new IVehicleDriveStatusManager.FcaIVehicleDriveStatusManagerCallback() {
            @Override
            public void onZaccelerationChange(int value) {
                onZaccelerationChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleDriveStatusManager manager = new VehicleDriveStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerZaccelerationChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Zacceleration, 0.0f, errno);
            manager.unregisterZaccelerationChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onZaccelerationChange.result);
    }

}

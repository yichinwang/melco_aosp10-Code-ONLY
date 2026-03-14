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
import com.fca.uconnect.managers.IVehicleTripManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleTripManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getA_EV_Miles() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getA_EV_Miles());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeA_EV_Miles() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onA_EV_MilesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onA_EV_MilesChange(float value) {
                onA_EV_MilesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerA_EV_MilesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.A_EV_Miles, 0.0f, errno);
            manager.unregisterA_EV_MilesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onA_EV_MilesChange.result);
    }

    @Test
    void test_getA_Hybrid_Miles() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getA_Hybrid_Miles());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeA_Hybrid_Miles() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onA_Hybrid_MilesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onA_Hybrid_MilesChange(float value) {
                onA_Hybrid_MilesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerA_Hybrid_MilesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.A_Hybrid_Miles, 0.0f, errno);
            manager.unregisterA_Hybrid_MilesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onA_Hybrid_MilesChange.result);
    }

    @Test
    void test_getA_KMpL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getA_KMpL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeA_KMpL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onA_KMpLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onA_KMpLChange(float value) {
                onA_KMpLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerA_KMpLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.A_KMpL, 0.0f, errno);
            manager.unregisterA_KMpLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onA_KMpLChange.result);
    }

    @Test
    void test_getA_MPG() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getA_MPG());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeA_MPG() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onA_MPGChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onA_MPGChange(float value) {
                onA_MPGChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerA_MPGChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.A_MPG, 0.0f, errno);
            manager.unregisterA_MPGChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onA_MPGChange.result);
    }

    @Test
    void test_getA_Total_Dist_Kilometers() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getA_Total_Dist_Kilometers());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeA_Total_Dist_Kilometers() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onA_Total_Dist_KilometersChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onA_Total_Dist_KilometersChange(float value) {
                onA_Total_Dist_KilometersChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerA_Total_Dist_KilometersChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.A_Total_Dist_Kilometers, 0.0f, errno);
            manager.unregisterA_Total_Dist_KilometersChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onA_Total_Dist_KilometersChange.result);
    }

    @Test
    void test_getA_Total_Dist_Miles() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getA_Total_Dist_Miles());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeA_Total_Dist_Miles() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onA_Total_Dist_MilesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onA_Total_Dist_MilesChange(float value) {
                onA_Total_Dist_MilesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerA_Total_Dist_MilesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.A_Total_Dist_Miles, 0.0f, errno);
            manager.unregisterA_Total_Dist_MilesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onA_Total_Dist_MilesChange.result);
    }

    @Test
    void test_getB_EV_Kilometers() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getB_EV_Kilometers());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeB_EV_Kilometers() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onB_EV_KilometersChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onB_EV_KilometersChange(float value) {
                onB_EV_KilometersChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerB_EV_KilometersChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.B_EV_Kilometers, 0.0f, errno);
            manager.unregisterB_EV_KilometersChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onB_EV_KilometersChange.result);
    }

    @Test
    void test_getB_EV_Miles() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getB_EV_Miles());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeB_EV_Miles() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onB_EV_MilesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onB_EV_MilesChange(float value) {
                onB_EV_MilesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerB_EV_MilesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.B_EV_Miles, 0.0f, errno);
            manager.unregisterB_EV_MilesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onB_EV_MilesChange.result);
    }

    @Test
    void test_getB_Hybrid_Kilometers() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getB_Hybrid_Kilometers());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeB_Hybrid_Kilometers() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onB_Hybrid_KilometersChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onB_Hybrid_KilometersChange(float value) {
                onB_Hybrid_KilometersChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerB_Hybrid_KilometersChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.B_Hybrid_Kilometers, 0.0f, errno);
            manager.unregisterB_Hybrid_KilometersChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onB_Hybrid_KilometersChange.result);
    }

    @Test
    void test_getB_Hybrid_Miles() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getB_Hybrid_Miles());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeB_Hybrid_Miles() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onB_Hybrid_MilesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onB_Hybrid_MilesChange(float value) {
                onB_Hybrid_MilesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerB_Hybrid_MilesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.B_Hybrid_Miles, 0.0f, errno);
            manager.unregisterB_Hybrid_MilesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onB_Hybrid_MilesChange.result);
    }

    @Test
    void test_getB_KMpL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getB_KMpL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeB_KMpL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onB_KMpLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onB_KMpLChange(float value) {
                onB_KMpLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerB_KMpLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.B_KMpL, 0.0f, errno);
            manager.unregisterB_KMpLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onB_KMpLChange.result);
    }

    @Test
    void test_getB_MPG() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getB_MPG());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeB_MPG() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onB_MPGChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onB_MPGChange(float value) {
                onB_MPGChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerB_MPGChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.B_MPG, 0.0f, errno);
            manager.unregisterB_MPGChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onB_MPGChange.result);
    }

    @Test
    void test_getB_Total_Dist_Kilometers() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getB_Total_Dist_Kilometers());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeB_Total_Dist_Kilometers() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onB_Total_Dist_KilometersChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onB_Total_Dist_KilometersChange(float value) {
                onB_Total_Dist_KilometersChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerB_Total_Dist_KilometersChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.B_Total_Dist_Kilometers, 0.0f, errno);
            manager.unregisterB_Total_Dist_KilometersChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onB_Total_Dist_KilometersChange.result);
    }

    @Test
    void test_getB_Total_Dist_Miles() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getB_Total_Dist_Miles());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeB_Total_Dist_Miles() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onB_Total_Dist_MilesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onB_Total_Dist_MilesChange(float value) {
                onB_Total_Dist_MilesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerB_Total_Dist_MilesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.B_Total_Dist_Miles, 0.0f, errno);
            manager.unregisterB_Total_Dist_MilesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onB_Total_Dist_MilesChange.result);
    }

    @Test
    void test_getMtrAPwrUsageDisp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMtrAPwrUsageDisp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMtrAPwrUsageDisp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMtrAPwrUsageDispChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onMtrAPwrUsageDispChange(int value) {
                onMtrAPwrUsageDispChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMtrAPwrUsageDispChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MtrAPwrUsageDisp, 0, errno);
            manager.unregisterMtrAPwrUsageDispChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMtrAPwrUsageDispChange.result);
    }

    @Test
    void test_getMtrBPwrUsageDisp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMtrBPwrUsageDisp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMtrBPwrUsageDisp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMtrBPwrUsageDispChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onMtrBPwrUsageDispChange(int value) {
                onMtrBPwrUsageDispChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMtrBPwrUsageDispChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MtrBPwrUsageDisp, 0, errno);
            manager.unregisterMtrBPwrUsageDispChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMtrBPwrUsageDispChange.result);
    }

    @Test
    void test_getResetTripAPlusACK() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getResetTripAPlusACK());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeResetTripAPlusACK() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onResetTripAPlusACKChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onResetTripAPlusACKChange(int value) {
                onResetTripAPlusACKChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerResetTripAPlusACKChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ResetTripAPlusACK, 0, errno);
            manager.unregisterResetTripAPlusACKChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onResetTripAPlusACKChange.result);
    }

    @Test
    void test_getResetTripBPlusACK() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getResetTripBPlusACK());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeResetTripBPlusACK() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onResetTripBPlusACKChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onResetTripBPlusACKChange(int value) {
                onResetTripBPlusACKChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerResetTripBPlusACKChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ResetTripBPlusACK, 0, errno);
            manager.unregisterResetTripBPlusACKChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onResetTripBPlusACKChange.result);
    }

    @Test
    void test_getTrlrTripDist() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager manager = new VehicleTripManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getTrlrTripDist());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlrTripDist() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlrTripDistChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleTripManager.FcaIVehicleTripManagerCallback cb = new IVehicleTripManager.FcaIVehicleTripManagerCallback() {
            @Override
            public void onTrlrTripDistChange(float value) {
                onTrlrTripDistChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleTripManager manager = new VehicleTripManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlrTripDistChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrlrTripDist, 0.0f, errno);
            manager.unregisterTrlrTripDistChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlrTripDistChange.result);
    }

}

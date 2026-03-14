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
import com.fca.uconnect.managers.IVehicleACNManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleACNManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getIMPACT_A() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_A());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_A() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_AChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_AChange(int value) {
                onIMPACT_AChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_AChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_A, 0, errno);
            manager.unregisterIMPACT_AChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_AChange.result);
    }

    @Test
    void test_getIMPACT_B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_BChange(int value) {
                onIMPACT_BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_B, 0, errno);
            manager.unregisterIMPACT_BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_BChange.result);
    }

    @Test
    void test_getIMPACT_C() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_C());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_C() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_CChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_CChange(int value) {
                onIMPACT_CChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_CChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_C, 0, errno);
            manager.unregisterIMPACT_CChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_CChange.result);
    }

    @Test
    void test_getIMPACT_D() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_D());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_D() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_DChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_DChange(int value) {
                onIMPACT_DChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_DChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_D, 0, errno);
            manager.unregisterIMPACT_DChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_DChange.result);
    }

    @Test
    void test_getIMPACT_E() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_E());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_E() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_EChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_EChange(int value) {
                onIMPACT_EChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_EChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_E, 0, errno);
            manager.unregisterIMPACT_EChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_EChange.result);
    }

    @Test
    void test_getIMPACT_F() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_F());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_F() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_FChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_FChange(int value) {
                onIMPACT_FChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_FChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_F, 0, errno);
            manager.unregisterIMPACT_FChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_FChange.result);
    }

    @Test
    void test_getIMPACT_G() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_G());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_G() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_GChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_GChange(int value) {
                onIMPACT_GChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_GChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_G, 0, errno);
            manager.unregisterIMPACT_GChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_GChange.result);
    }

    @Test
    void test_getIMPACT_H() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_H());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_H() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_HChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_HChange(int value) {
                onIMPACT_HChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_HChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_H, 0, errno);
            manager.unregisterIMPACT_HChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_HChange.result);
    }

    @Test
    void test_getIMPACT_I() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_I());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_I() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_IChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_IChange(int value) {
                onIMPACT_IChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_IChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_I, 0, errno);
            manager.unregisterIMPACT_IChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_IChange.result);
    }

    @Test
    void test_getIMPACT_K() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_K());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_K() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_KChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_KChange(int value) {
                onIMPACT_KChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_KChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_K, 0, errno);
            manager.unregisterIMPACT_KChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_KChange.result);
    }

    @Test
    void test_getIMPACT_L() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_L());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_L() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_LChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_LChange(int value) {
                onIMPACT_LChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_LChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_L, 0, errno);
            manager.unregisterIMPACT_LChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_LChange.result);
    }

    @Test
    void test_getIMPACT_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_MChange(int value) {
                onIMPACT_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_M, 0, errno);
            manager.unregisterIMPACT_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_MChange.result);
    }

    @Test
    void test_getIMPACT_O() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_O());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_O() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_OChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_OChange(int value) {
                onIMPACT_OChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_OChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_O, 0, errno);
            manager.unregisterIMPACT_OChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_OChange.result);
    }

    @Test
    void test_getIMPACT_X() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager manager = new VehicleACNManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIMPACT_X());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIMPACT_X() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIMPACT_XChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleACNManager.FcaIVehicleACNManagerCallback cb = new IVehicleACNManager.FcaIVehicleACNManagerCallback() {
            @Override
            public void onIMPACT_XChange(int value) {
                onIMPACT_XChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleACNManager manager = new VehicleACNManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIMPACT_XChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IMPACT_X, 0, errno);
            manager.unregisterIMPACT_XChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIMPACT_XChange.result);
    }

}

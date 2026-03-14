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
import com.fca.uconnect.managers.IVehicleInputManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleInputManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_setAutoshow_Off_Rd_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onSetAutoshow_Off_Rd_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setAutoshow_Off_Rd_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Autoshow_Off_Rd_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getCLS_LkSw_Psd_D() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCLS_LkSw_Psd_D());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCLS_LkSw_Psd_D() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCLS_LkSw_Psd_DChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCLS_LkSw_Psd_DChange(int value) {
                onCLS_LkSw_Psd_DChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCLS_LkSw_Psd_DChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CLS_LkSw_Psd_D, 0, errno);
            manager.unregisterCLS_LkSw_Psd_DChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCLS_LkSw_Psd_DChange.result);
    }

    @Test
    void test_getCLS_LkSw_Psd_P() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCLS_LkSw_Psd_P());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCLS_LkSw_Psd_P() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCLS_LkSw_Psd_PChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCLS_LkSw_Psd_PChange(int value) {
                onCLS_LkSw_Psd_PChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCLS_LkSw_Psd_PChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CLS_LkSw_Psd_P, 0, errno);
            manager.unregisterCLS_LkSw_Psd_PChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCLS_LkSw_Psd_PChange.result);
    }

    @Test
    void test_getCLS_UnlkSw_Psd_D() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCLS_UnlkSw_Psd_D());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCLS_UnlkSw_Psd_D() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCLS_UnlkSw_Psd_DChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCLS_UnlkSw_Psd_DChange(int value) {
                onCLS_UnlkSw_Psd_DChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCLS_UnlkSw_Psd_DChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CLS_UnlkSw_Psd_D, 0, errno);
            manager.unregisterCLS_UnlkSw_Psd_DChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCLS_UnlkSw_Psd_DChange.result);
    }

    @Test
    void test_getCLS_UnlkSw_Psd_P() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCLS_UnlkSw_Psd_P());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCLS_UnlkSw_Psd_P() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCLS_UnlkSw_Psd_PChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCLS_UnlkSw_Psd_PChange(int value) {
                onCLS_UnlkSw_Psd_PChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCLS_UnlkSw_Psd_PChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CLS_UnlkSw_Psd_P, 0, errno);
            manager.unregisterCLS_UnlkSw_Psd_PChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCLS_UnlkSw_Psd_PChange.result);
    }

    @Test
    void test_getCommand_01() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_01());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_01() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_01Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_01Change(int value) {
                onCommand_01Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_01Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_01, 0, errno);
            manager.unregisterCommand_01Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_01Change.result);
    }

    @Test
    void test_getCommand_02() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_02());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_02() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_02Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_02Change(int value) {
                onCommand_02Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_02Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_02, 0, errno);
            manager.unregisterCommand_02Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_02Change.result);
    }

    @Test
    void test_getCommand_03() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_03());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_03() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_03Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_03Change(int value) {
                onCommand_03Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_03Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_03, 0, errno);
            manager.unregisterCommand_03Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_03Change.result);
    }

    @Test
    void test_getCommand_04() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_04());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_04() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_04Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_04Change(int value) {
                onCommand_04Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_04Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_04, 0, errno);
            manager.unregisterCommand_04Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_04Change.result);
    }

    @Test
    void test_getCommand_05() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_05());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_05() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_05Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_05Change(int value) {
                onCommand_05Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_05Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_05, 0, errno);
            manager.unregisterCommand_05Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_05Change.result);
    }

    @Test
    void test_getCommand_07() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_07());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_07() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_07Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_07Change(int value) {
                onCommand_07Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_07Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_07, 0, errno);
            manager.unregisterCommand_07Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_07Change.result);
    }

    @Test
    void test_getCommand_08() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_08());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_08() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_08Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_08Change(int value) {
                onCommand_08Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_08Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_08, 0, errno);
            manager.unregisterCommand_08Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_08Change.result);
    }

    @Test
    void test_getCommand_09() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_09());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_09() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_09Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_09Change(int value) {
                onCommand_09Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_09Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_09, 0, errno);
            manager.unregisterCommand_09Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_09Change.result);
    }

    @Test
    void test_getCommand_10() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_10());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_10() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_10Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_10Change(int value) {
                onCommand_10Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_10Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_10, 0, errno);
            manager.unregisterCommand_10Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_10Change.result);
    }

    @Test
    void test_getCommand_11() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_11());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_11() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_11Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_11Change(int value) {
                onCommand_11Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_11Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_11, 0, errno);
            manager.unregisterCommand_11Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_11Change.result);
    }

    @Test
    void test_getCommand_12() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_12());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_12() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_12Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_12Change(int value) {
                onCommand_12Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_12Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_12, 0, errno);
            manager.unregisterCommand_12Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_12Change.result);
    }

    @Test
    void test_getCommand_13() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_13());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_13() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_13Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_13Change(int value) {
                onCommand_13Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_13Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_13, 0, errno);
            manager.unregisterCommand_13Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_13Change.result);
    }

    @Test
    void test_getCommand_14() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_14());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_14() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_14Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_14Change(int value) {
                onCommand_14Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_14Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_14, 0, errno);
            manager.unregisterCommand_14Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_14Change.result);
    }

    @Test
    void test_getCommand_15() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCommand_15());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCommand_15() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCommand_15Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onCommand_15Change(int value) {
                onCommand_15Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCommand_15Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Command_15, 0, errno);
            manager.unregisterCommand_15Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCommand_15Change.result);
    }

    @Test
    void test_getESC_OFF_Hrd_Sft_Button_sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getESC_OFF_Hrd_Sft_Button_sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeESC_OFF_Hrd_Sft_Button_sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onESC_OFF_Hrd_Sft_Button_stsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onESC_OFF_Hrd_Sft_Button_stsChange(int value) {
                onESC_OFF_Hrd_Sft_Button_stsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerESC_OFF_Hrd_Sft_Button_stsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ESC_OFF_Hrd_Sft_Button_sts, 0, errno);
            manager.unregisterESC_OFF_Hrd_Sft_Button_stsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onESC_OFF_Hrd_Sft_Button_stsChange.result);
    }

    @Test
    void test_getESC_sftbtn_launch_sel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getESC_sftbtn_launch_sel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeESC_sftbtn_launch_sel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onESC_sftbtn_launch_selChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onESC_sftbtn_launch_selChange(int value) {
                onESC_sftbtn_launch_selChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerESC_sftbtn_launch_selChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ESC_sftbtn_launch_sel, 0, errno);
            manager.unregisterESC_sftbtn_launch_selChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onESC_sftbtn_launch_selChange.result);
    }

    @Test
    void test_setFL_HS_RQ_TGW() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onSetFL_HS_RQ_TGWFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setFL_HS_RQ_TGW(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.FL_HS_RQ_TGW);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setFL_VS_RQ_TGW() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onSetFL_VS_RQ_TGWFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setFL_VS_RQ_TGW(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.FL_VS_RQ_TGW);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setFR_HS_RQ_TGW() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onSetFR_HS_RQ_TGWFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setFR_HS_RQ_TGW(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.FR_HS_RQ_TGW);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setFR_VS_RQ_TGW() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onSetFR_VS_RQ_TGWFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setFR_VS_RQ_TGW(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.FR_VS_RQ_TGW);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getFront_Int_SD_LT_Sw() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFront_Int_SD_LT_Sw());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFront_Int_SD_LT_Sw() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFront_Int_SD_LT_SwChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onFront_Int_SD_LT_SwChange(int value) {
                onFront_Int_SD_LT_SwChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFront_Int_SD_LT_SwChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Front_Int_SD_LT_Sw, 0, errno);
            manager.unregisterFront_Int_SD_LT_SwChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFront_Int_SD_LT_SwChange.result);
    }

    @Test
    void test_getFront_Int_SD_RT_Sw() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFront_Int_SD_RT_Sw());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFront_Int_SD_RT_Sw() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFront_Int_SD_RT_SwChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onFront_Int_SD_RT_SwChange(int value) {
                onFront_Int_SD_RT_SwChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFront_Int_SD_RT_SwChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Front_Int_SD_RT_Sw, 0, errno);
            manager.unregisterFront_Int_SD_RT_SwChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFront_Int_SD_RT_SwChange.result);
    }

    @Test
    void test_getFrontFogLightSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFrontFogLightSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFrontFogLightSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFrontFogLightStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onFrontFogLightStsChange(int value) {
                onFrontFogLightStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFrontFogLightStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FrontFogLightSts, 0, errno);
            manager.unregisterFrontFogLightStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFrontFogLightStsChange.result);
    }

    @Test
    void test_getGate_Req_PE() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGate_Req_PE());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGate_Req_PE() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGate_Req_PEChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onGate_Req_PEChange(int value) {
                onGate_Req_PEChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGate_Req_PEChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Gate_Req_PE, 0, errno);
            manager.unregisterGate_Req_PEChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGate_Req_PEChange.result);
    }

    @Test
    void test_setHSW_RQ_TGW() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onSetHSW_RQ_TGWFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setHSW_RQ_TGW(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.HSW_RQ_TGW);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getICS_btn_0() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_0());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_0() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_0Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_0Change(int value) {
                onICS_btn_0Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_0Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_0, 0, errno);
            manager.unregisterICS_btn_0Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_0Change.result);
    }

    @Test
    void test_getICS_btn_1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_1Change(int value) {
                onICS_btn_1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_1, 0, errno);
            manager.unregisterICS_btn_1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_1Change.result);
    }

    @Test
    void test_getICS_btn_12() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_12());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_12() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_12Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_12Change(int value) {
                onICS_btn_12Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_12Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_12, 0, errno);
            manager.unregisterICS_btn_12Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_12Change.result);
    }

    @Test
    void test_getICS_btn_13() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_13());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_13() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_13Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_13Change(int value) {
                onICS_btn_13Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_13Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_13, 0, errno);
            manager.unregisterICS_btn_13Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_13Change.result);
    }

    @Test
    void test_getICS_btn_16() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_16());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_16() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_16Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_16Change(int value) {
                onICS_btn_16Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_16Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_16, 0, errno);
            manager.unregisterICS_btn_16Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_16Change.result);
    }

    @Test
    void test_getICS_btn_17() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_17());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_17() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_17Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_17Change(int value) {
                onICS_btn_17Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_17Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_17, 0, errno);
            manager.unregisterICS_btn_17Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_17Change.result);
    }

    @Test
    void test_getICS_btn_18() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_18());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_18() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_18Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_18Change(int value) {
                onICS_btn_18Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_18Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_18, 0, errno);
            manager.unregisterICS_btn_18Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_18Change.result);
    }

    @Test
    void test_getICS_btn_24() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_24());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_24() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_24Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_24Change(int value) {
                onICS_btn_24Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_24Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_24, 0, errno);
            manager.unregisterICS_btn_24Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_24Change.result);
    }

    @Test
    void test_getICS_btn_26() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_26());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_26() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_26Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_26Change(int value) {
                onICS_btn_26Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_26Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_26, 0, errno);
            manager.unregisterICS_btn_26Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_26Change.result);
    }

    @Test
    void test_getICS_btn_27() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_27());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_27() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_27Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_27Change(int value) {
                onICS_btn_27Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_27Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_27, 0, errno);
            manager.unregisterICS_btn_27Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_27Change.result);
    }

    @Test
    void test_getICS_btn_28() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_28());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_28() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_28Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_28Change(int value) {
                onICS_btn_28Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_28Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_28, 0, errno);
            manager.unregisterICS_btn_28Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_28Change.result);
    }

    @Test
    void test_getICS_btn_29() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_29());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_29() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_29Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_29Change(int value) {
                onICS_btn_29Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_29Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_29, 0, errno);
            manager.unregisterICS_btn_29Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_29Change.result);
    }

    @Test
    void test_getICS_btn_30() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_30());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_30() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_30Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_30Change(int value) {
                onICS_btn_30Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_30Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_30, 0, errno);
            manager.unregisterICS_btn_30Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_30Change.result);
    }

    @Test
    void test_getICS_btn_31() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_31());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_31() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_31Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_31Change(int value) {
                onICS_btn_31Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_31Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_31, 0, errno);
            manager.unregisterICS_btn_31Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_31Change.result);
    }

    @Test
    void test_getICS_btn_32() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_32());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_32() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_32Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_32Change(int value) {
                onICS_btn_32Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_32Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_32, 0, errno);
            manager.unregisterICS_btn_32Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_32Change.result);
    }

    @Test
    void test_getICS_btn_33() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_33());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_33() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_33Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_33Change(int value) {
                onICS_btn_33Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_33Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_33, 0, errno);
            manager.unregisterICS_btn_33Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_33Change.result);
    }

    @Test
    void test_getICS_btn_40() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_40());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_40() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_40Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_40Change(int value) {
                onICS_btn_40Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_40Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_40, 0, errno);
            manager.unregisterICS_btn_40Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_40Change.result);
    }

    @Test
    void test_getICS_btn_5() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_5());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_5() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_5Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_5Change(int value) {
                onICS_btn_5Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_5Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_5, 0, errno);
            manager.unregisterICS_btn_5Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_5Change.result);
    }

    @Test
    void test_getICS_btn_9() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_btn_9());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_btn_9() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_btn_9Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_btn_9Change(int value) {
                onICS_btn_9Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_btn_9Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_btn_9, 0, errno);
            manager.unregisterICS_btn_9Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_btn_9Change.result);
    }

    @Test
    void test_getICS_KNOB1_DIR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_KNOB1_DIR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_KNOB1_DIR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_KNOB1_DIRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_KNOB1_DIRChange(int value) {
                onICS_KNOB1_DIRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_KNOB1_DIRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_KNOB1_DIR, 0, errno);
            manager.unregisterICS_KNOB1_DIRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_KNOB1_DIRChange.result);
    }

    @Test
    void test_getICS_KNOB1_VAL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_KNOB1_VAL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_KNOB1_VAL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_KNOB1_VALChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_KNOB1_VALChange(int value) {
                onICS_KNOB1_VALChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_KNOB1_VALChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_KNOB1_VAL, 0, errno);
            manager.unregisterICS_KNOB1_VALChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_KNOB1_VALChange.result);
    }

    @Test
    void test_getICS_KNOB2_DIR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_KNOB2_DIR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_KNOB2_DIR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_KNOB2_DIRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_KNOB2_DIRChange(int value) {
                onICS_KNOB2_DIRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_KNOB2_DIRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_KNOB2_DIR, 0, errno);
            manager.unregisterICS_KNOB2_DIRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_KNOB2_DIRChange.result);
    }

    @Test
    void test_getICS_KNOB2_VAL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_KNOB2_VAL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_KNOB2_VAL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_KNOB2_VALChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_KNOB2_VALChange(int value) {
                onICS_KNOB2_VALChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_KNOB2_VALChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_KNOB2_VAL, 0, errno);
            manager.unregisterICS_KNOB2_VALChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_KNOB2_VALChange.result);
    }

    @Test
    void test_getICS_KNOB3_DIR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_KNOB3_DIR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_KNOB3_DIR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_KNOB3_DIRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_KNOB3_DIRChange(int value) {
                onICS_KNOB3_DIRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_KNOB3_DIRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_KNOB3_DIR, 0, errno);
            manager.unregisterICS_KNOB3_DIRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_KNOB3_DIRChange.result);
    }

    @Test
    void test_getICS_KNOB3_VAL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_KNOB3_VAL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_KNOB3_VAL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_KNOB3_VALChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_KNOB3_VALChange(int value) {
                onICS_KNOB3_VALChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_KNOB3_VALChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_KNOB3_VAL, 0, errno);
            manager.unregisterICS_KNOB3_VALChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_KNOB3_VALChange.result);
    }

    @Test
    void test_getICS_R_L_BlowerDown() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_R_L_BlowerDown());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_R_L_BlowerDown() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_R_L_BlowerDownChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_R_L_BlowerDownChange(int value) {
                onICS_R_L_BlowerDownChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_R_L_BlowerDownChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_R_L_BlowerDown, 0, errno);
            manager.unregisterICS_R_L_BlowerDownChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_R_L_BlowerDownChange.result);
    }

    @Test
    void test_getICS_R_L_BlowerUp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_R_L_BlowerUp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_R_L_BlowerUp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_R_L_BlowerUpChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_R_L_BlowerUpChange(int value) {
                onICS_R_L_BlowerUpChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_R_L_BlowerUpChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_R_L_BlowerUp, 0, errno);
            manager.unregisterICS_R_L_BlowerUpChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_R_L_BlowerUpChange.result);
    }

    @Test
    void test_getICS_R_L_TempDown() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_R_L_TempDown());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_R_L_TempDown() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_R_L_TempDownChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_R_L_TempDownChange(int value) {
                onICS_R_L_TempDownChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_R_L_TempDownChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_R_L_TempDown, 0, errno);
            manager.unregisterICS_R_L_TempDownChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_R_L_TempDownChange.result);
    }

    @Test
    void test_getICS_R_L_TempUp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getICS_R_L_TempUp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeICS_R_L_TempUp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onICS_R_L_TempUpChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onICS_R_L_TempUpChange(int value) {
                onICS_R_L_TempUpChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerICS_R_L_TempUpChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ICS_R_L_TempUp, 0, errno);
            manager.unregisterICS_R_L_TempUpChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onICS_R_L_TempUpChange.result);
    }

    @Test
    void test_getITBM_BRK_SW() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getITBM_BRK_SW());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeITBM_BRK_SW() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onITBM_BRK_SWChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onITBM_BRK_SWChange(int value) {
                onITBM_BRK_SWChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerITBM_BRK_SWChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ITBM_BRK_SW, 0, errno);
            manager.unregisterITBM_BRK_SWChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onITBM_BRK_SWChange.result);
    }

    @Test
    void test_getPW_Adj_P() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPW_Adj_P());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePW_Adj_P() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPW_Adj_PChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onPW_Adj_PChange(int value) {
                onPW_Adj_PChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPW_Adj_PChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PW_Adj_P, 0, errno);
            manager.unregisterPW_Adj_PChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPW_Adj_PChange.result);
    }

    @Test
    void test_getPW_Adj_RL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPW_Adj_RL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePW_Adj_RL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPW_Adj_RLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onPW_Adj_RLChange(int value) {
                onPW_Adj_RLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPW_Adj_RLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PW_Adj_RL, 0, errno);
            manager.unregisterPW_Adj_RLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPW_Adj_RLChange.result);
    }

    @Test
    void test_getPW_Adj_RR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPW_Adj_RR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePW_Adj_RR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPW_Adj_RRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onPW_Adj_RRChange(int value) {
                onPW_Adj_RRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPW_Adj_RRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PW_Adj_RR, 0, errno);
            manager.unregisterPW_Adj_RRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPW_Adj_RRChange.result);
    }

    @Test
    void test_getPW_LKOUT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPW_LKOUT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePW_LKOUT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPW_LKOUTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onPW_LKOUTChange(int value) {
                onPW_LKOUTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPW_LKOUTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PW_LKOUT, 0, errno);
            manager.unregisterPW_LKOUTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPW_LKOUTChange.result);
    }

    @Test
    void test_getR_R_Req_PE() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getR_R_Req_PE());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeR_R_Req_PE() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onR_R_Req_PEChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onR_R_Req_PEChange(int value) {
                onR_R_Req_PEChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerR_R_Req_PEChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.R_R_Req_PE, 0, errno);
            manager.unregisterR_R_Req_PEChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onR_R_Req_PEChange.result);
    }

    @Test
    void test_getRL_HndlSw() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRL_HndlSw());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRL_HndlSw() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRL_HndlSwChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onRL_HndlSwChange(int value) {
                onRL_HndlSwChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRL_HndlSwChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RL_HndlSw, 0, errno);
            manager.unregisterRL_HndlSwChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRL_HndlSwChange.result);
    }

    @Test
    void test_getRR_HndlSw() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRR_HndlSw());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRR_HndlSw() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRR_HndlSwChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onRR_HndlSwChange(int value) {
                onRR_HndlSwChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRR_HndlSwChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RR_HndlSw, 0, errno);
            manager.unregisterRR_HndlSwChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRR_HndlSwChange.result);
    }

    @Test
    void test_getSpSt_Pad1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSpSt_Pad1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSpSt_Pad1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSpSt_Pad1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onSpSt_Pad1Change(int value) {
                onSpSt_Pad1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSpSt_Pad1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SpSt_Pad1, 0, errno);
            manager.unregisterSpSt_Pad1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSpSt_Pad1Change.result);
    }

    @Test
    void test_getSpSt_Pad2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSpSt_Pad2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSpSt_Pad2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSpSt_Pad2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onSpSt_Pad2Change(int value) {
                onSpSt_Pad2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSpSt_Pad2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SpSt_Pad2, 0, errno);
            manager.unregisterSpSt_Pad2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSpSt_Pad2Change.result);
    }

    @Test
    void test_setTerrain_HMI_Rq_ECM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onSetTerrain_HMI_Rq_ECMFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setTerrain_HMI_Rq_ECM(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Terrain_HMI_Rq_ECM);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getTRAC_PSD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager manager = new VehicleInputManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTRAC_PSD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTRAC_PSD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTRAC_PSDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleInputManager.FcaIVehicleInputManagerCallback cb = new IVehicleInputManager.FcaIVehicleInputManagerCallback() {
            @Override
            public void onTRAC_PSDChange(int value) {
                onTRAC_PSDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleInputManager manager = new VehicleInputManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTRAC_PSDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TRAC_PSD, 0, errno);
            manager.unregisterTRAC_PSDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTRAC_PSDChange.result);
    }

}

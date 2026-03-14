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
import com.fca.uconnect.managers.ISRTManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SRTManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getSRT_1000ftTm_B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_1000ftTm_B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_1000ftTm_B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_1000ftTm_BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_1000ftTm_BChange(float value) {
                onSRT_1000ftTm_BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_1000ftTm_BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_1000ftTm_B, 0.0f, errno);
            manager.unregisterSRT_1000ftTm_BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_1000ftTm_BChange.result);
    }

    @Test
    void test_getSRT_1000ftTm_C() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_1000ftTm_C());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_1000ftTm_C() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_1000ftTm_CChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_1000ftTm_CChange(float value) {
                onSRT_1000ftTm_CChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_1000ftTm_CChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_1000ftTm_C, 0.0f, errno);
            manager.unregisterSRT_1000ftTm_CChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_1000ftTm_CChange.result);
    }

    @Test
    void test_getSRT_1000ftTm_L() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_1000ftTm_L());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_1000ftTm_L() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_1000ftTm_LChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_1000ftTm_LChange(float value) {
                onSRT_1000ftTm_LChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_1000ftTm_LChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_1000ftTm_L, 0.0f, errno);
            manager.unregisterSRT_1000ftTm_LChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_1000ftTm_LChange.result);
    }

    @Test
    void test_getSRT_1000ftTmB() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_1000ftTmB());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_1000ftTmB() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_1000ftTmBChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_1000ftTmBChange(float value) {
                onSRT_1000ftTmBChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_1000ftTmBChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_1000ftTmB, 0.0f, errno);
            manager.unregisterSRT_1000ftTmBChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_1000ftTmBChange.result);
    }

    @Test
    void test_getSRT_1000ftTmC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_1000ftTmC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_1000ftTmC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_1000ftTmCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_1000ftTmCChange(float value) {
                onSRT_1000ftTmCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_1000ftTmCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_1000ftTmC, 0.0f, errno);
            manager.unregisterSRT_1000ftTmCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_1000ftTmCChange.result);
    }

    @Test
    void test_getSRT_1000ftTmL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_1000ftTmL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_1000ftTmL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_1000ftTmLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_1000ftTmLChange(float value) {
                onSRT_1000ftTmLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_1000ftTmLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_1000ftTmL, 0.0f, errno);
            manager.unregisterSRT_1000ftTmLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_1000ftTmLChange.result);
    }

    @Test
    void test_getSRT_100MPHTM_B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_100MPHTM_B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_100MPHTM_B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_100MPHTM_BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_100MPHTM_BChange(float value) {
                onSRT_100MPHTM_BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_100MPHTM_BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_100MPHTM_B, 0.0f, errno);
            manager.unregisterSRT_100MPHTM_BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_100MPHTM_BChange.result);
    }

    @Test
    void test_getSRT_100MPHTM_C() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_100MPHTM_C());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_100MPHTM_C() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_100MPHTM_CChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_100MPHTM_CChange(float value) {
                onSRT_100MPHTM_CChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_100MPHTM_CChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_100MPHTM_C, 0.0f, errno);
            manager.unregisterSRT_100MPHTM_CChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_100MPHTM_CChange.result);
    }

    @Test
    void test_getSRT_100MPHTM_L() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_100MPHTM_L());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_100MPHTM_L() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_100MPHTM_LChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_100MPHTM_LChange(float value) {
                onSRT_100MPHTM_LChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_100MPHTM_LChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_100MPHTM_L, 0.0f, errno);
            manager.unregisterSRT_100MPHTM_LChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_100MPHTM_LChange.result);
    }

    @Test
    void test_getSRT_100MPHTMB() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_100MPHTMB());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_100MPHTMB() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_100MPHTMBChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_100MPHTMBChange(float value) {
                onSRT_100MPHTMBChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_100MPHTMBChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_100MPHTMB, 0.0f, errno);
            manager.unregisterSRT_100MPHTMBChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_100MPHTMBChange.result);
    }

    @Test
    void test_getSRT_100MPHTMC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_100MPHTMC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_100MPHTMC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_100MPHTMCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_100MPHTMCChange(float value) {
                onSRT_100MPHTMCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_100MPHTMCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_100MPHTMC, 0.0f, errno);
            manager.unregisterSRT_100MPHTMCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_100MPHTMCChange.result);
    }

    @Test
    void test_getSRT_100MPHTML() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_100MPHTML());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_100MPHTML() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_100MPHTMLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_100MPHTMLChange(float value) {
                onSRT_100MPHTMLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_100MPHTMLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_100MPHTML, 0.0f, errno);
            manager.unregisterSRT_100MPHTMLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_100MPHTMLChange.result);
    }

    @Test
    void test_getSRT_330ftTm_B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_330ftTm_B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_330ftTm_B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_330ftTm_BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_330ftTm_BChange(float value) {
                onSRT_330ftTm_BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_330ftTm_BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_330ftTm_B, 0.0f, errno);
            manager.unregisterSRT_330ftTm_BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_330ftTm_BChange.result);
    }

    @Test
    void test_getSRT_330ftTm_C() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_330ftTm_C());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_330ftTm_C() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_330ftTm_CChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_330ftTm_CChange(float value) {
                onSRT_330ftTm_CChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_330ftTm_CChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_330ftTm_C, 0.0f, errno);
            manager.unregisterSRT_330ftTm_CChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_330ftTm_CChange.result);
    }

    @Test
    void test_getSRT_330ftTm_L() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_330ftTm_L());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_330ftTm_L() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_330ftTm_LChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_330ftTm_LChange(float value) {
                onSRT_330ftTm_LChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_330ftTm_LChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_330ftTm_L, 0.0f, errno);
            manager.unregisterSRT_330ftTm_LChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_330ftTm_LChange.result);
    }

    @Test
    void test_getSRT_330ftTmB() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_330ftTmB());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_330ftTmB() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_330ftTmBChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_330ftTmBChange(float value) {
                onSRT_330ftTmBChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_330ftTmBChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_330ftTmB, 0.0f, errno);
            manager.unregisterSRT_330ftTmBChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_330ftTmBChange.result);
    }

    @Test
    void test_getSRT_330ftTmC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_330ftTmC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_330ftTmC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_330ftTmCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_330ftTmCChange(float value) {
                onSRT_330ftTmCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_330ftTmCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_330ftTmC, 0.0f, errno);
            manager.unregisterSRT_330ftTmCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_330ftTmCChange.result);
    }

    @Test
    void test_getSRT_330ftTmL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_330ftTmL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_330ftTmL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_330ftTmLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_330ftTmLChange(float value) {
                onSRT_330ftTmLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_330ftTmLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_330ftTmL, 0.0f, errno);
            manager.unregisterSRT_330ftTmLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_330ftTmLChange.result);
    }

    @Test
    void test_getSRT_60FTTM_B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60FTTM_B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60FTTM_B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60FTTM_BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60FTTM_BChange(float value) {
                onSRT_60FTTM_BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60FTTM_BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60FTTM_B, 0.0f, errno);
            manager.unregisterSRT_60FTTM_BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60FTTM_BChange.result);
    }

    @Test
    void test_getSRT_60FTTM_C() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60FTTM_C());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60FTTM_C() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60FTTM_CChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60FTTM_CChange(float value) {
                onSRT_60FTTM_CChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60FTTM_CChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60FTTM_C, 0.0f, errno);
            manager.unregisterSRT_60FTTM_CChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60FTTM_CChange.result);
    }

    @Test
    void test_getSRT_60FTTM_L() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60FTTM_L());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60FTTM_L() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60FTTM_LChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60FTTM_LChange(float value) {
                onSRT_60FTTM_LChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60FTTM_LChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60FTTM_L, 0.0f, errno);
            manager.unregisterSRT_60FTTM_LChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60FTTM_LChange.result);
    }

    @Test
    void test_getSRT_60FTTMB() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60FTTMB());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60FTTMB() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60FTTMBChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60FTTMBChange(float value) {
                onSRT_60FTTMBChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60FTTMBChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60FTTMB, 0.0f, errno);
            manager.unregisterSRT_60FTTMBChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60FTTMBChange.result);
    }

    @Test
    void test_getSRT_60FTTMC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60FTTMC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60FTTMC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60FTTMCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60FTTMCChange(float value) {
                onSRT_60FTTMCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60FTTMCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60FTTMC, 0.0f, errno);
            manager.unregisterSRT_60FTTMCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60FTTMCChange.result);
    }

    @Test
    void test_getSRT_60FTTML() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60FTTML());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60FTTML() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60FTTMLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60FTTMLChange(float value) {
                onSRT_60FTTMLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60FTTMLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60FTTML, 0.0f, errno);
            manager.unregisterSRT_60FTTMLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60FTTMLChange.result);
    }

    @Test
    void test_getSRT_60MPHTM_B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60MPHTM_B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60MPHTM_B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60MPHTM_BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60MPHTM_BChange(float value) {
                onSRT_60MPHTM_BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60MPHTM_BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60MPHTM_B, 0.0f, errno);
            manager.unregisterSRT_60MPHTM_BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60MPHTM_BChange.result);
    }

    @Test
    void test_getSRT_60MPHTM_C() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60MPHTM_C());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60MPHTM_C() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60MPHTM_CChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60MPHTM_CChange(float value) {
                onSRT_60MPHTM_CChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60MPHTM_CChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60MPHTM_C, 0.0f, errno);
            manager.unregisterSRT_60MPHTM_CChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60MPHTM_CChange.result);
    }

    @Test
    void test_getSRT_60MPHTM_L() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60MPHTM_L());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60MPHTM_L() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60MPHTM_LChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60MPHTM_LChange(float value) {
                onSRT_60MPHTM_LChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60MPHTM_LChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60MPHTM_L, 0.0f, errno);
            manager.unregisterSRT_60MPHTM_LChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60MPHTM_LChange.result);
    }

    @Test
    void test_getSRT_60MPHTMB() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60MPHTMB());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60MPHTMB() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60MPHTMBChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60MPHTMBChange(float value) {
                onSRT_60MPHTMBChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60MPHTMBChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60MPHTMB, 0.0f, errno);
            manager.unregisterSRT_60MPHTMBChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60MPHTMBChange.result);
    }

    @Test
    void test_getSRT_60MPHTMC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60MPHTMC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60MPHTMC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60MPHTMCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60MPHTMCChange(float value) {
                onSRT_60MPHTMCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60MPHTMCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60MPHTMC, 0.0f, errno);
            manager.unregisterSRT_60MPHTMCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60MPHTMCChange.result);
    }

    @Test
    void test_getSRT_60MPHTML() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_60MPHTML());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_60MPHTML() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_60MPHTMLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_60MPHTMLChange(float value) {
                onSRT_60MPHTMLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_60MPHTMLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_60MPHTML, 0.0f, errno);
            manager.unregisterSRT_60MPHTMLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_60MPHTMLChange.result);
    }

    @Test
    void test_getSRT_BrkDistB_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BrkDistB_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BrkDistB_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BrkDistB_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BrkDistB_MChange(int value) {
                onSRT_BrkDistB_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BrkDistB_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BrkDistB_M, 0.0f, errno);
            manager.unregisterSRT_BrkDistB_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BrkDistB_MChange.result);
    }

    @Test
    void test_getSRT_BrkDistB_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BrkDistB_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BrkDistB_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BrkDistB_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BrkDistB_USChange(int value) {
                onSRT_BrkDistB_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BrkDistB_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BrkDistB_US, 0.0f, errno);
            manager.unregisterSRT_BrkDistB_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BrkDistB_USChange.result);
    }

    @Test
    void test_getSRT_BRKDISTC_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BRKDISTC_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BRKDISTC_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BRKDISTC_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BRKDISTC_MChange(int value) {
                onSRT_BRKDISTC_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BRKDISTC_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BRKDISTC_M, 0.0f, errno);
            manager.unregisterSRT_BRKDISTC_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BRKDISTC_MChange.result);
    }

    @Test
    void test_getSRT_BRKDISTC_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BRKDISTC_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BRKDISTC_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BRKDISTC_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BRKDISTC_USChange(int value) {
                onSRT_BRKDISTC_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BRKDISTC_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BRKDISTC_US, 0.0f, errno);
            manager.unregisterSRT_BRKDISTC_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BRKDISTC_USChange.result);
    }

    @Test
    void test_getSRT_BRKDISTL_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BRKDISTL_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BRKDISTL_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BRKDISTL_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BRKDISTL_MChange(int value) {
                onSRT_BRKDISTL_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BRKDISTL_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BRKDISTL_M, 0.0f, errno);
            manager.unregisterSRT_BRKDISTL_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BRKDISTL_MChange.result);
    }

    @Test
    void test_getSRT_BRKDISTL_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BRKDISTL_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BRKDISTL_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BRKDISTL_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BRKDISTL_USChange(int value) {
                onSRT_BRKDISTL_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BRKDISTL_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BRKDISTL_US, 0.0f, errno);
            manager.unregisterSRT_BRKDISTL_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BRKDISTL_USChange.result);
    }

    @Test
    void test_getSRT_BrkSpdB_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BrkSpdB_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BrkSpdB_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BrkSpdB_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BrkSpdB_MChange(int value) {
                onSRT_BrkSpdB_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BrkSpdB_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BrkSpdB_M, 0.0f, errno);
            manager.unregisterSRT_BrkSpdB_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BrkSpdB_MChange.result);
    }

    @Test
    void test_getSRT_BrkSpdB_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BrkSpdB_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BrkSpdB_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BrkSpdB_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BrkSpdB_USChange(int value) {
                onSRT_BrkSpdB_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BrkSpdB_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BrkSpdB_US, 0.0f, errno);
            manager.unregisterSRT_BrkSpdB_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BrkSpdB_USChange.result);
    }

    @Test
    void test_getSRT_BRKSPDC_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BRKSPDC_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BRKSPDC_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BRKSPDC_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BRKSPDC_MChange(int value) {
                onSRT_BRKSPDC_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BRKSPDC_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BRKSPDC_M, 0.0f, errno);
            manager.unregisterSRT_BRKSPDC_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BRKSPDC_MChange.result);
    }

    @Test
    void test_getSRT_BRKSPDC_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BRKSPDC_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BRKSPDC_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BRKSPDC_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BRKSPDC_USChange(int value) {
                onSRT_BRKSPDC_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BRKSPDC_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BRKSPDC_US, 0.0f, errno);
            manager.unregisterSRT_BRKSPDC_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BRKSPDC_USChange.result);
    }

    @Test
    void test_getSRT_BRKSPDL_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BRKSPDL_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BRKSPDL_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BRKSPDL_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BRKSPDL_MChange(int value) {
                onSRT_BRKSPDL_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BRKSPDL_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BRKSPDL_M, 0.0f, errno);
            manager.unregisterSRT_BRKSPDL_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BRKSPDL_MChange.result);
    }

    @Test
    void test_getSRT_BRKSPDL_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_BRKSPDL_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BRKSPDL_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BRKSPDL_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BRKSPDL_USChange(int value) {
                onSRT_BRKSPDL_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BRKSPDL_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BRKSPDL_US, 0.0f, errno);
            manager.unregisterSRT_BRKSPDL_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BRKSPDL_USChange.result);
    }

    @Test
    void test_getSRT_BrkTm_B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_BrkTm_B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BrkTm_B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BrkTm_BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BrkTm_BChange(float value) {
                onSRT_BrkTm_BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BrkTm_BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BrkTm_B, 0.0f, errno);
            manager.unregisterSRT_BrkTm_BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BrkTm_BChange.result);
    }

    @Test
    void test_getSRT_BrkTm_C() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_BrkTm_C());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BrkTm_C() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BrkTm_CChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BrkTm_CChange(float value) {
                onSRT_BrkTm_CChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BrkTm_CChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BrkTm_C, 0.0f, errno);
            manager.unregisterSRT_BrkTm_CChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BrkTm_CChange.result);
    }

    @Test
    void test_getSRT_BrkTm_L() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_BrkTm_L());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_BrkTm_L() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_BrkTm_LChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_BrkTm_LChange(float value) {
                onSRT_BrkTm_LChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_BrkTm_LChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_BrkTm_L, 0.0f, errno);
            manager.unregisterSRT_BrkTm_LChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_BrkTm_LChange.result);
    }

    @Test
    void test_getSRT_CTRL3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_CTRL3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_CTRL3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_CTRL3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_CTRL3Change(int value) {
                onSRT_CTRL3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_CTRL3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SRT_CTRL3, 0, errno);
            manager.unregisterSRT_CTRL3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_CTRL3Change.result);
    }

    @Test
    void test_getSRT_EIGHTHTM_B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_EIGHTHTM_B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_EIGHTHTM_B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_EIGHTHTM_BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_EIGHTHTM_BChange(float value) {
                onSRT_EIGHTHTM_BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_EIGHTHTM_BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_EIGHTHTM_B, 0.0f, errno);
            manager.unregisterSRT_EIGHTHTM_BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_EIGHTHTM_BChange.result);
    }

    @Test
    void test_getSRT_EIGHTHTM_C() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_EIGHTHTM_C());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_EIGHTHTM_C() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_EIGHTHTM_CChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_EIGHTHTM_CChange(float value) {
                onSRT_EIGHTHTM_CChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_EIGHTHTM_CChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_EIGHTHTM_C, 0.0f, errno);
            manager.unregisterSRT_EIGHTHTM_CChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_EIGHTHTM_CChange.result);
    }

    @Test
    void test_getSRT_EIGHTHTM_L() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_EIGHTHTM_L());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_EIGHTHTM_L() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_EIGHTHTM_LChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_EIGHTHTM_LChange(float value) {
                onSRT_EIGHTHTM_LChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_EIGHTHTM_LChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_EIGHTHTM_L, 0.0f, errno);
            manager.unregisterSRT_EIGHTHTM_LChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_EIGHTHTM_LChange.result);
    }

    @Test
    void test_getSRT_EIGHTHTMB() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_EIGHTHTMB());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_EIGHTHTMB() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_EIGHTHTMBChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_EIGHTHTMBChange(float value) {
                onSRT_EIGHTHTMBChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_EIGHTHTMBChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_EIGHTHTMB, 0.0f, errno);
            manager.unregisterSRT_EIGHTHTMBChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_EIGHTHTMBChange.result);
    }

    @Test
    void test_getSRT_EIGHTHTMC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_EIGHTHTMC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_EIGHTHTMC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_EIGHTHTMCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_EIGHTHTMCChange(float value) {
                onSRT_EIGHTHTMCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_EIGHTHTMCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_EIGHTHTMC, 0.0f, errno);
            manager.unregisterSRT_EIGHTHTMCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_EIGHTHTMCChange.result);
    }

    @Test
    void test_getSRT_EIGHTHTML() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_EIGHTHTML());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_EIGHTHTML() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_EIGHTHTMLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_EIGHTHTMLChange(float value) {
                onSRT_EIGHTHTMLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_EIGHTHTMLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_EIGHTHTML, 0.0f, errno);
            manager.unregisterSRT_EIGHTHTMLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_EIGHTHTMLChange.result);
    }

    @Test
    void test_getSRT_ETHSPDB_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_ETHSPDB_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_ETHSPDB_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_ETHSPDB_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_ETHSPDB_MChange(int value) {
                onSRT_ETHSPDB_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_ETHSPDB_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_ETHSPDB_M, 0.0f, errno);
            manager.unregisterSRT_ETHSPDB_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_ETHSPDB_MChange.result);
    }

    @Test
    void test_getSRT_ETHSPDB_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_ETHSPDB_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_ETHSPDB_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_ETHSPDB_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_ETHSPDB_USChange(int value) {
                onSRT_ETHSPDB_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_ETHSPDB_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_ETHSPDB_US, 0.0f, errno);
            manager.unregisterSRT_ETHSPDB_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_ETHSPDB_USChange.result);
    }

    @Test
    void test_getSRT_ETHSPDC_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_ETHSPDC_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_ETHSPDC_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_ETHSPDC_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_ETHSPDC_MChange(int value) {
                onSRT_ETHSPDC_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_ETHSPDC_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_ETHSPDC_M, 0.0f, errno);
            manager.unregisterSRT_ETHSPDC_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_ETHSPDC_MChange.result);
    }

    @Test
    void test_getSRT_ETHSPDC_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_ETHSPDC_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_ETHSPDC_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_ETHSPDC_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_ETHSPDC_USChange(int value) {
                onSRT_ETHSPDC_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_ETHSPDC_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_ETHSPDC_US, 0.0f, errno);
            manager.unregisterSRT_ETHSPDC_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_ETHSPDC_USChange.result);
    }

    @Test
    void test_getSRT_ETHSPDL_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_ETHSPDL_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_ETHSPDL_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_ETHSPDL_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_ETHSPDL_MChange(int value) {
                onSRT_ETHSPDL_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_ETHSPDL_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_ETHSPDL_M, 0.0f, errno);
            manager.unregisterSRT_ETHSPDL_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_ETHSPDL_MChange.result);
    }

    @Test
    void test_getSRT_ETHSPDL_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_ETHSPDL_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_ETHSPDL_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_ETHSPDL_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_ETHSPDL_USChange(int value) {
                onSRT_ETHSPDL_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_ETHSPDL_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_ETHSPDL_US, 0.0f, errno);
            manager.unregisterSRT_ETHSPDL_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_ETHSPDL_USChange.result);
    }

    @Test
    void test_getSRT_QRTSPDB_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_QRTSPDB_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QRTSPDB_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QRTSPDB_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QRTSPDB_MChange(int value) {
                onSRT_QRTSPDB_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QRTSPDB_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QRTSPDB_M, 0.0f, errno);
            manager.unregisterSRT_QRTSPDB_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QRTSPDB_MChange.result);
    }

    @Test
    void test_getSRT_QRTSPDB_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_QRTSPDB_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QRTSPDB_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QRTSPDB_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QRTSPDB_USChange(int value) {
                onSRT_QRTSPDB_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QRTSPDB_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QRTSPDB_US, 0.0f, errno);
            manager.unregisterSRT_QRTSPDB_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QRTSPDB_USChange.result);
    }

    @Test
    void test_getSRT_QRTSPDC_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_QRTSPDC_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QRTSPDC_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QRTSPDC_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QRTSPDC_MChange(int value) {
                onSRT_QRTSPDC_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QRTSPDC_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QRTSPDC_M, 0.0f, errno);
            manager.unregisterSRT_QRTSPDC_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QRTSPDC_MChange.result);
    }

    @Test
    void test_getSRT_QRTSPDC_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_QRTSPDC_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QRTSPDC_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QRTSPDC_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QRTSPDC_USChange(int value) {
                onSRT_QRTSPDC_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QRTSPDC_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QRTSPDC_US, 0.0f, errno);
            manager.unregisterSRT_QRTSPDC_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QRTSPDC_USChange.result);
    }

    @Test
    void test_getSRT_QRTSPDL_M() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_QRTSPDL_M());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QRTSPDL_M() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QRTSPDL_MChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QRTSPDL_MChange(int value) {
                onSRT_QRTSPDL_MChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QRTSPDL_MChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QRTSPDL_M, 0.0f, errno);
            manager.unregisterSRT_QRTSPDL_MChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QRTSPDL_MChange.result);
    }

    @Test
    void test_getSRT_QRTSPDL_US() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRT_QRTSPDL_US());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QRTSPDL_US() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QRTSPDL_USChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QRTSPDL_USChange(int value) {
                onSRT_QRTSPDL_USChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QRTSPDL_USChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QRTSPDL_US, 0.0f, errno);
            manager.unregisterSRT_QRTSPDL_USChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QRTSPDL_USChange.result);
    }

    @Test
    void test_getSRT_QUARTERTM_B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_QUARTERTM_B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QUARTERTM_B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QUARTERTM_BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QUARTERTM_BChange(float value) {
                onSRT_QUARTERTM_BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QUARTERTM_BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QUARTERTM_B, 0.0f, errno);
            manager.unregisterSRT_QUARTERTM_BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QUARTERTM_BChange.result);
    }

    @Test
    void test_getSRT_QUARTERTM_C() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_QUARTERTM_C());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QUARTERTM_C() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QUARTERTM_CChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QUARTERTM_CChange(float value) {
                onSRT_QUARTERTM_CChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QUARTERTM_CChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QUARTERTM_C, 0.0f, errno);
            manager.unregisterSRT_QUARTERTM_CChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QUARTERTM_CChange.result);
    }

    @Test
    void test_getSRT_QUARTERTM_L() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_QUARTERTM_L());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QUARTERTM_L() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QUARTERTM_LChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QUARTERTM_LChange(float value) {
                onSRT_QUARTERTM_LChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QUARTERTM_LChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QUARTERTM_L, 0.0f, errno);
            manager.unregisterSRT_QUARTERTM_LChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QUARTERTM_LChange.result);
    }

    @Test
    void test_getSRT_QUARTERTMB() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_QUARTERTMB());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QUARTERTMB() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QUARTERTMBChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QUARTERTMBChange(float value) {
                onSRT_QUARTERTMBChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QUARTERTMBChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QUARTERTMB, 0.0f, errno);
            manager.unregisterSRT_QUARTERTMBChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QUARTERTMBChange.result);
    }

    @Test
    void test_getSRT_QUARTERTMC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_QUARTERTMC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QUARTERTMC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QUARTERTMCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QUARTERTMCChange(float value) {
                onSRT_QUARTERTMCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QUARTERTMCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QUARTERTMC, 0.0f, errno);
            manager.unregisterSRT_QUARTERTMCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QUARTERTMCChange.result);
    }

    @Test
    void test_getSRT_QUARTERTML() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_QUARTERTML());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_QUARTERTML() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_QUARTERTMLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_QUARTERTMLChange(float value) {
                onSRT_QUARTERTMLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_QUARTERTMLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_QUARTERTML, 0.0f, errno);
            manager.unregisterSRT_QUARTERTMLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_QUARTERTMLChange.result);
    }

    @Test
    void test_getSRT_REACTTM_B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_REACTTM_B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_REACTTM_B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_REACTTM_BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_REACTTM_BChange(float value) {
                onSRT_REACTTM_BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_REACTTM_BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_REACTTM_B, 0.0f, errno);
            manager.unregisterSRT_REACTTM_BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_REACTTM_BChange.result);
    }

    @Test
    void test_getSRT_REACTTM_C() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_REACTTM_C());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_REACTTM_C() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_REACTTM_CChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_REACTTM_CChange(float value) {
                onSRT_REACTTM_CChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_REACTTM_CChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_REACTTM_C, 0.0f, errno);
            manager.unregisterSRT_REACTTM_CChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_REACTTM_CChange.result);
    }

    @Test
    void test_getSRT_REACTTM_L() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_REACTTM_L());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_REACTTM_L() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_REACTTM_LChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_REACTTM_LChange(float value) {
                onSRT_REACTTM_LChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_REACTTM_LChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_REACTTM_L, 0.0f, errno);
            manager.unregisterSRT_REACTTM_LChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_REACTTM_LChange.result);
    }

    @Test
    void test_getSRT_ReactTmB() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_ReactTmB());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_ReactTmB() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_ReactTmBChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_ReactTmBChange(float value) {
                onSRT_ReactTmBChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_ReactTmBChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_ReactTmB, 0.0f, errno);
            manager.unregisterSRT_ReactTmBChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_ReactTmBChange.result);
    }

    @Test
    void test_getSRT_REACTTMC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_REACTTMC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_REACTTMC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_REACTTMCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_REACTTMCChange(float value) {
                onSRT_REACTTMCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_REACTTMCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_REACTTMC, 0.0f, errno);
            manager.unregisterSRT_REACTTMCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_REACTTMCChange.result);
    }

    @Test
    void test_getSRT_REACTTML() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager manager = new SRTManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSRT_REACTTML());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRT_REACTTML() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRT_REACTTMLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        ISRTManager.FcaISRTManagerCallback cb = new ISRTManager.FcaISRTManagerCallback() {
            @Override
            public void onSRT_REACTTMLChange(float value) {
                onSRT_REACTTMLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        ISRTManager manager = new SRTManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRT_REACTTMLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SRT_REACTTML, 0.0f, errno);
            manager.unregisterSRT_REACTTMLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRT_REACTTMLChange.result);
    }

}

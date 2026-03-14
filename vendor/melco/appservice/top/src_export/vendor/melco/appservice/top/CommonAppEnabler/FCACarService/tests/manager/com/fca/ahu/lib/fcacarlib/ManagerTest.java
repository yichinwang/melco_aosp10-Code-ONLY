/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import android.os.RemoteException;
import android.util.SparseArray;

import com.fca.uconnect.PropertyNotSupported;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.ErrNo;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceCallback;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BooleanWrap {
    public boolean result;

    BooleanWrap(boolean _result) {
        result = _result;
    }
};

class ManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        Manager manager = new Manager(connection);

        InvalidSpecialValues vals = new InvalidSpecialValues();

        assertTrue(manager != null);
    }

    // SET INT

    class ManagerSetInt extends Manager {
        BooleanWrap onSetInt;

        ManagerSetInt(IFcaCarServiceInterface connection, BooleanWrap _onSetInt) {
            super(connection);
            onSetInt = _onSetInt;
        }

        void test_setInt() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setInt(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetInt.result);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setInt() {
        BooleanWrap onSetInt = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setInt(int lid, int value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                onSetInt.result = true;
            }
        };
        ManagerSetInt manager = new ManagerSetInt(connection, onSetInt);

        assertTrue(manager != null);

        manager.test_setInt();
        manager.test_setInt();
    }

    class ManagerSetIntSetFailed extends Manager {
        int c = 0;

        ManagerSetIntSetFailed(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_setInt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);

            Field _FailCallbacks = getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
            _FailCallbacks.setAccessible(true);
            ((IFcaCarServiceCallback) _FailCallbacks.get(this)).onSetFailed(1);

            try {
                setInt(1, 0, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertFalse(onSetFailed.result);

            ((IFcaCarServiceCallback) _FailCallbacks.get(this)).onSetFailed(1);
            ((IFcaCarServiceCallback) _FailCallbacks.get(this)).onSetFailed(1);

            onSetFailed.result = false;
            try {
                setInt(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setIntSetFailed() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            int c = 0;

            @Override
            public void setInt(int lid, int value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                if (c++ == 0) {
                    errno.code = ErrNo.ERR_GENERIC;
                }
            }
        };
        ManagerSetIntSetFailed manager = new ManagerSetIntSetFailed(connection);

        assertTrue(manager != null);

        manager.test_setInt();
    }

    class ManagerSetIntNullCb extends Manager {
        BooleanWrap onSetInt;

        ManagerSetIntNullCb(IFcaCarServiceInterface connection, BooleanWrap _onSetInt) {
            super(connection);
            onSetInt = _onSetInt;
        }

        void test_setInt() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setInt(1, 0, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetInt.result);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setIntNullCb() {
        BooleanWrap onSetInt = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setInt(int lid, int value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                onSetInt.result = true;
            }
        };
        ManagerSetIntNullCb manager = new ManagerSetIntNullCb(connection, onSetInt);

        assertTrue(manager != null);

        manager.test_setInt();
    }

    class ManagerSetIntRemoteException extends Manager {
        ManagerSetIntRemoteException(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_setInt() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setInt(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetFailed.result);

            try {
                setInt(1, 0, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetFailed.result);
        }
    }

    @Test
    void test_setIntRemoteException() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setInt(int lid, int value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                throw new RemoteException();
            }
        };
        ManagerSetIntRemoteException manager = new ManagerSetIntRemoteException(connection);

        assertTrue(manager != null);

        manager.test_setInt();
    }

    class ManagerSetIntPropertyNotSupported extends Manager {
        ManagerSetIntPropertyNotSupported(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_setInt() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setInt(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertTrue(th);
            assertFalse(onSetFailed.result);

            try {
                setInt(1, 0, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertTrue(th);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setIntPropertyNotSupported() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setInt(int lid, int value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                errno.code = ErrNo.ERR_NOSUPPORT;
            }
        };
        ManagerSetIntPropertyNotSupported manager = new ManagerSetIntPropertyNotSupported(connection);

        assertTrue(manager != null);

        manager.test_setInt();
    }

    class ManagerSetIntExceptionSecond extends Manager {
        BooleanWrap onSetInt;

        ManagerSetIntExceptionSecond(IFcaCarServiceInterface connection, BooleanWrap _onSetInt) {
            super(connection);
            onSetInt = _onSetInt;
        }

        void test_setInt() {
            boolean th = false;
            try {
                setInt(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetInt.result);
        }
    }

    @Test
    void test_setIntExcSecond() {
        BooleanWrap onSetInt = new BooleanWrap(false);
        BooleanWrap doException = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setInt(int lid, int value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                if (doException.result) {
                    throw new RemoteException();
                }
                onSetInt.result = true;
            }
        };
        ManagerSetIntExceptionSecond manager = new ManagerSetIntExceptionSecond(connection, onSetInt);

        assertTrue(manager != null);

        manager.test_setInt();
        doException.result = true;
        manager.test_setInt();
    }

    // SET FLOAT

    class ManagerSetFloat extends Manager {
        BooleanWrap onSetFloat;

        ManagerSetFloat(IFcaCarServiceInterface connection, BooleanWrap _onSetFloat) {
            super(connection);
            onSetFloat = _onSetFloat;
        }

        void test_setFloat() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setFloat(1, 0.0f, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetFloat.result);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setFloat() {
        BooleanWrap onSetFloat = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setFloat(int lid, float value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                onSetFloat.result = true;
            }
        };
        ManagerSetFloat manager = new ManagerSetFloat(connection, onSetFloat);

        assertTrue(manager != null);

        manager.test_setFloat();
        manager.test_setFloat();
    }

    class ManagerSetFloatSetFailed extends Manager {
        int c = 0;

        ManagerSetFloatSetFailed(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_setFloat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);

            Field _FailCallbacks = getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
            _FailCallbacks.setAccessible(true);
            ((IFcaCarServiceCallback) _FailCallbacks.get(this)).onSetFailed(1);

            try {
                setFloat(1, 0.0f, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertFalse(onSetFailed.result);

            ((IFcaCarServiceCallback) _FailCallbacks.get(this)).onSetFailed(1);
            ((IFcaCarServiceCallback) _FailCallbacks.get(this)).onSetFailed(1);

            onSetFailed.result = false;
            try {
                setFloat(1, 0.0f, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setFloatSetFailed() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            int c = 0;

            @Override
            public void setFloat(int lid, float value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                if (c++ == 0) {
                    errno.code = ErrNo.ERR_GENERIC;
                }
            }
        };
        ManagerSetFloatSetFailed manager = new ManagerSetFloatSetFailed(connection);

        assertTrue(manager != null);

        manager.test_setFloat();
    }

    class ManagerSetFloatNullCb extends Manager {
        BooleanWrap onSetFloat;

        ManagerSetFloatNullCb(IFcaCarServiceInterface connection, BooleanWrap _onSetFloat) {
            super(connection);
            onSetFloat = _onSetFloat;
        }

        void test_setFloat() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setFloat(1, 0.0f, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetFloat.result);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setFloatNullCb() {
        BooleanWrap onSetFloat = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setFloat(int lid, float value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                onSetFloat.result = true;
            }
        };
        ManagerSetFloatNullCb manager = new ManagerSetFloatNullCb(connection, onSetFloat);

        assertTrue(manager != null);

        manager.test_setFloat();
    }

    class ManagerSetFloatRemoteException extends Manager {
        ManagerSetFloatRemoteException(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_setFloat() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setFloat(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetFailed.result);

            try {
                setFloat(1, 0.0f, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetFailed.result);
        }
    }

    @Test
    void test_setFloatRemoteException() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setFloat(int lid, float value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                throw new RemoteException();
            }
        };
        ManagerSetFloatRemoteException manager = new ManagerSetFloatRemoteException(connection);

        assertTrue(manager != null);

        manager.test_setFloat();
    }

    class ManagerSetFloatPropertyNotSupported extends Manager {
        ManagerSetFloatPropertyNotSupported(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_setFloat() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setFloat(1, 0.0f, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertTrue(th);
            assertFalse(onSetFailed.result);

            try {
                setFloat(1, 0.0f, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertTrue(th);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setFloatPropertyNotSupported() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setFloat(int lid, float value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                errno.code = ErrNo.ERR_NOSUPPORT;
            }
        };
        ManagerSetFloatPropertyNotSupported manager = new ManagerSetFloatPropertyNotSupported(connection);

        assertTrue(manager != null);

        manager.test_setFloat();
    }

    class ManagerSetFloatExceptionSecond extends Manager {
        BooleanWrap onSetFloat;

        ManagerSetFloatExceptionSecond(IFcaCarServiceInterface connection, BooleanWrap _onSetFloat) {
            super(connection);
            onSetFloat = _onSetFloat;
        }

        void test_setFloat() {
            boolean th = false;
            try {
                setFloat(1, 0.0f, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetFloat.result);
        }
    }

    @Test
    void test_setFloatExcSecond() {
        BooleanWrap onSetFloat = new BooleanWrap(false);
        BooleanWrap doException = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setFloat(int lid, float value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                if (doException.result) {
                    throw new RemoteException();
                }
                onSetFloat.result = true;
            }
        };
        ManagerSetFloatExceptionSecond manager = new ManagerSetFloatExceptionSecond(connection, onSetFloat);

        assertTrue(manager != null);

        manager.test_setFloat();
        doException.result = true;
        manager.test_setFloat();
    }

    // GET INT

    @Test
    void test_getInt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public int getInt(int lid, ErrNo errno) {
                return 0;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            assertEquals(0, manager.getInt(1));
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }

    @Test
    void test_getIntPropertyNotSupported() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public int getInt(int lid, ErrNo errno) {
                errno.code = ErrNo.ERR_NOSUPPORT;
                return 0;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            manager.getInt(1);
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertTrue(th);
    }

    @Test
    void test_getIntInvalid() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public int getInt(int lid, ErrNo errno) {
                errno.code = ErrNo.ERR_INVALID;
                return 0;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            manager.getInt(1);
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }


    @Test
    void test_getIntGenericError() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public int getInt(int lid, ErrNo errno) {
                errno.code = ErrNo.ERR_GENERIC;
                return 0;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            assertEquals(0, manager.getInt(1));
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }

    @Test
    void test_getIntRemoteException() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public int getInt(int lid, ErrNo errno) throws RemoteException {
                throw new RemoteException();
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            assertEquals(0, manager.getInt(1));
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }

    // GET FLOAT

    @Test
    void test_getFloat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public float getFloat(int lid, ErrNo errno) {
                return 0.0f;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            assertEquals(0.0f, manager.getFloat(1));
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }

    @Test
    void test_getFloatPropertyNotSupported() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public float getFloat(int lid, ErrNo errno) {
                errno.code = ErrNo.ERR_NOSUPPORT;
                return 0.0f;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            manager.getFloat(1);
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertTrue(th);
    }

    @Test
    void test_getFloatInvalid() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public float getFloat(int lid, ErrNo errno) {
                errno.code = ErrNo.ERR_INVALID;
                return 0.0f;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            manager.getFloat(1);
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }

    @Test
    void test_getFloatGenericError() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public float getFloat(int lid, ErrNo errno) {
                errno.code = ErrNo.ERR_GENERIC;
                return 0.0f;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            assertEquals(0.0f, manager.getFloat(1));
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }

    @Test
    void test_getFloatRemoteException() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public float getFloat(int lid, ErrNo errno) throws RemoteException {
                throw new RemoteException();
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            assertEquals(0.0f, manager.getFloat(1));
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }

    // CHANGE INT

    class ManagerChangeInt extends Manager {
        ManagerChangeInt(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_changeInt() throws NoSuchFieldException, IllegalAccessException, RemoteException, PropertyNotSupported {
            Field _ChangeCallbacks = getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
            _ChangeCallbacks.setAccessible(true);
            Field _FailCallbacks = getClass().getSuperclass().getDeclaredField("mIntChangeCallbacks");
            _FailCallbacks.setAccessible(true);

            Object obj1 = new Object();
            Object obj2 = new Object();
            ErrNo errno = new ErrNo();
            boolean th = false;
            try {
                registerIntChange(1, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);

            try {
                registerIntChange(1, new ManagerIntChangeCallback<Object>(obj1) {
                    @Override
                    public void onIntChange(Object callback, int lid, int value) {
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);

            try {
                registerIntChange(1, new ManagerIntChangeCallback<Object>(obj2) {
                    @Override
                    public void onIntChange(Object callback, int lid, int value) {
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);

            unregisterIntChange(1, obj1);
            unregisterIntChange(1, obj2);
            unregisterIntChange(1, null);
            registerIntChange(1, new ManagerIntChangeCallback<Object>(obj1) {
                @Override
                public void onIntChange(Object callback, int lid, int value) {
                }
            });
            ((IFcaCarServiceCallback) _ChangeCallbacks.get(this)).onIntChange(1, 0, errno);

            errno.code = ErrNo.ERR_INVALID;
            ((IFcaCarServiceCallback) _ChangeCallbacks.get(this)).onIntChange(1, 0, errno);
            errno.code = ErrNo.ERR_OK;

            unregisterIntChange(1, obj1);
            registerIntChange(1, new ManagerIntChangeCallback<Object>(obj1) {
                @Override
                public void onIntChange(Object callback, int lid, int value) {
                }
            });
            unregisterIntChange(1, obj1);
            try {
                registerIntChange(1, new ManagerIntChangeCallback<Object>(obj1) {
                    @Override
                    public void onIntChange(Object callback, int lid, int value) {
                    }
                });
            } catch (PropertyNotSupported e) {

            }
            unregisterIntChange(1, obj1);

            ((IFcaCarServiceCallback) _ChangeCallbacks.get(this)).onIntChange(1, 0, errno);
            assertEquals(null, ((SparseArray<List<ManagerIntChangeCallback>>) _FailCallbacks.get(this)).get(1));
        }
    }

    @Test
    void test_changeInt() throws NoSuchFieldException, IllegalAccessException, RemoteException, PropertyNotSupported {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            int c = 0;
            int uc = 0;

            public boolean registerChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                int _c = c++;
                if (_c == 4 || _c == 5) {
                    errno.code = ErrNo.ERR_GENERIC;
                } else if (_c == 3) {
                    errno.code = ErrNo.ERR_NOSUPPORT;
                } else if (_c == 2) {
                    throw new RemoteException();
                } else if (_c == 1) {
                    return false;
                }
                return true;
            }

            public boolean unregisterChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                int _uc = uc++;
                if (_uc == 2) {
                    throw new RemoteException();
                }
                if (_uc == 1) {
                    return false;
                }
                return true;
            }
        };
        ManagerChangeInt manager = new ManagerChangeInt(connection);

        assertTrue(manager != null);

        manager.test_changeInt();
    }

    // CHANGE FLOAT

    class ManagerChangeFloat extends Manager {
        ManagerChangeFloat(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_changeFloat() throws NoSuchFieldException, IllegalAccessException, RemoteException, PropertyNotSupported {
            Field _ChangeCallbacks = getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
            _ChangeCallbacks.setAccessible(true);
            Field _FailCallbacks = getClass().getSuperclass().getDeclaredField("mFloatChangeCallbacks");
            _FailCallbacks.setAccessible(true);

            Object obj1 = new Object();
            Object obj2 = new Object();
            ErrNo errno = new ErrNo();
            boolean th = false;
            try {
                registerFloatChange(1, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);

            try {
                registerFloatChange(1, new ManagerFloatChangeCallback<Object>(obj1) {
                    @Override
                    public void onFloatChange(Object callback, int lid, float value) {
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);

            try {
                registerFloatChange(1, new ManagerFloatChangeCallback<Object>(obj2) {
                    @Override
                    public void onFloatChange(Object callback, int lid, float value) {
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);

            unregisterFloatChange(1, obj1);
            unregisterFloatChange(1, obj2);
            unregisterFloatChange(1, null);
            registerFloatChange(1, new ManagerFloatChangeCallback<Object>(obj1) {
                @Override
                public void onFloatChange(Object callback, int lid, float value) {
                }
            });
            ((IFcaCarServiceCallback) _ChangeCallbacks.get(this)).onFloatChange(1, 0.0f, errno);
            errno.code = ErrNo.ERR_INVALID;
            ((IFcaCarServiceCallback) _ChangeCallbacks.get(this)).onFloatChange(1, 0.0f, errno);
            errno.code = ErrNo.ERR_OK;
            unregisterFloatChange(1, obj1);
            registerFloatChange(1, new ManagerFloatChangeCallback<Object>(obj1) {
                @Override
                public void onFloatChange(Object callback, int lid, float value) {
                }
            });
            unregisterFloatChange(1, obj1);
            try {
                registerFloatChange(1, new ManagerFloatChangeCallback<Object>(obj1) {
                    @Override
                    public void onFloatChange(Object callback, int lid, float value) {
                    }
                });
            } catch (PropertyNotSupported e) {

            }
            unregisterFloatChange(1, obj1);

            ((IFcaCarServiceCallback) _ChangeCallbacks.get(this)).onFloatChange(1, 0.0f, errno);
            assertEquals(null, ((SparseArray<List<ManagerFloatChangeCallback>>) _FailCallbacks.get(this)).get(1));
        }
    }

    @Test
    void test_changeFloat() throws NoSuchFieldException, IllegalAccessException, RemoteException, PropertyNotSupported {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            int c = 0;
            int uc = 0;

            public boolean registerChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                int _c = c++;
                if (_c == 4 || _c == 5) {
                    errno.code = ErrNo.ERR_GENERIC;
                } else if (_c == 3) {
                    errno.code = ErrNo.ERR_NOSUPPORT;
                } else if (_c == 2) {
                    throw new RemoteException();
                } else if (_c == 1) {
                    return false;
                }
                return true;
            }

            public boolean unregisterChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                int _uc = uc++;
                if (_uc == 2) {
                    throw new RemoteException();
                }
                if (_uc == 1) {
                    return false;
                }
                return true;
            }
        };
        ManagerChangeFloat manager = new ManagerChangeFloat(connection);

        assertTrue(manager != null);

        manager.test_changeFloat();
    }

    // SET LONG

    class ManagerSetLong extends Manager {
        BooleanWrap onSetLong;

        ManagerSetLong(IFcaCarServiceInterface connection, BooleanWrap _onSetLong) {
            super(connection);
            onSetLong = _onSetLong;
        }

        void test_setLong() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setLong(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetLong.result);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setLong() {
        BooleanWrap onSetLong = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setLong(int lid, long value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                onSetLong.result = true;
            }
        };
        ManagerSetLong manager = new ManagerSetLong(connection, onSetLong);

        assertTrue(manager != null);

        manager.test_setLong();
        manager.test_setLong();
    }

    class ManagerSetLongSetFailed extends Manager {
        int c = 0;

        ManagerSetLongSetFailed(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_setLong() throws NoSuchFieldException, IllegalAccessException, RemoteException {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);

            Field _FailCallbacks = getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
            _FailCallbacks.setAccessible(true);
            ((IFcaCarServiceCallback) _FailCallbacks.get(this)).onSetFailed(1);

            try {
                setLong(1, 0, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertFalse(onSetFailed.result);

            ((IFcaCarServiceCallback) _FailCallbacks.get(this)).onSetFailed(1);
            ((IFcaCarServiceCallback) _FailCallbacks.get(this)).onSetFailed(1);

            onSetFailed.result = false;
            try {
                setLong(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setLongSetFailed() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            int c = 0;

            @Override
            public void setLong(int lid, long value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                if (c++ == 0) {
                    errno.code = ErrNo.ERR_GENERIC;
                }
            }
        };
        ManagerSetLongSetFailed manager = new ManagerSetLongSetFailed(connection);

        assertTrue(manager != null);

        manager.test_setLong();
    }

    class ManagerSetLongNullCb extends Manager {
        BooleanWrap onSetLong;

        ManagerSetLongNullCb(IFcaCarServiceInterface connection, BooleanWrap _onSetLong) {
            super(connection);
            onSetLong = _onSetLong;
        }

        void test_setLong() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setLong(1, 0, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetLong.result);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setLongNullCb() {
        BooleanWrap onSetLong = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setLong(int lid, long value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                onSetLong.result = true;
            }
        };
        ManagerSetLongNullCb manager = new ManagerSetLongNullCb(connection, onSetLong);

        assertTrue(manager != null);

        manager.test_setLong();
    }

    class ManagerSetLongRemoteException extends Manager {
        ManagerSetLongRemoteException(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_setLong() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setLong(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetFailed.result);

            try {
                setLong(1, 0, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetFailed.result);
        }
    }

    @Test
    void test_setLongRemoteException() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setLong(int lid, long value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                throw new RemoteException();
            }
        };
        ManagerSetLongRemoteException manager = new ManagerSetLongRemoteException(connection);

        assertTrue(manager != null);

        manager.test_setLong();
    }

    class ManagerSetLongPropertyNotSupported extends Manager {
        ManagerSetLongPropertyNotSupported(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_setLong() {
            boolean th = false;
            BooleanWrap onSetFailed = new BooleanWrap(false);
            try {
                setLong(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                        onSetFailed.result = true;
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertTrue(th);
            assertFalse(onSetFailed.result);

            try {
                setLong(1, 0, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertTrue(th);
            assertFalse(onSetFailed.result);
        }
    }

    @Test
    void test_setLongPropertyNotSupported() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setLong(int lid, long value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                errno.code = ErrNo.ERR_NOSUPPORT;
            }
        };
        ManagerSetLongPropertyNotSupported manager = new ManagerSetLongPropertyNotSupported(connection);

        assertTrue(manager != null);

        manager.test_setLong();
    }

    class ManagerSetLongExceptionSecond extends Manager {
        BooleanWrap onSetLong;

        ManagerSetLongExceptionSecond(IFcaCarServiceInterface connection, BooleanWrap _onSetLong) {
            super(connection);
            onSetLong = _onSetLong;
        }

        void test_setLong() {
            boolean th = false;
            try {
                setLong(1, 0, new ManagerSetFailedCallback<Object>(new Object()) {
                    @Override
                    public void onSetFailed(Object callback, int lid) {
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);
            assertTrue(onSetLong.result);
        }
    }

    @Test
    void test_setLongExcSecond() {
        BooleanWrap onSetLong = new BooleanWrap(false);
        BooleanWrap doException = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public void setLong(int lid, long value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                if (doException.result) {
                    throw new RemoteException();
                }
                onSetLong.result = true;
            }
        };
        ManagerSetLongExceptionSecond manager = new ManagerSetLongExceptionSecond(connection, onSetLong);

        assertTrue(manager != null);

        manager.test_setLong();
        doException.result = true;
        manager.test_setLong();
    }

    // GET LONG

    @Test
    void test_getLong() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public long getLong(int lid, ErrNo errno) {
                return 0;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            assertEquals(0, manager.getLong(1));
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }

    @Test
    void test_getLongPropertyNotSupported() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public long getLong(int lid, ErrNo errno) {
                errno.code = ErrNo.ERR_NOSUPPORT;
                return 0;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            manager.getLong(1);
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertTrue(th);
    }

    @Test
    void test_getLongInvalid() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public long getLong(int lid, ErrNo errno) {
                errno.code = ErrNo.ERR_INVALID;
                return 0;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            manager.getLong(1);
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }


    @Test
    void test_getLongGenericError() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public long getLong(int lid, ErrNo errno) {
                errno.code = ErrNo.ERR_GENERIC;
                return 0;
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            assertEquals(0, manager.getLong(1));
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }

    @Test
    void test_getLongRemoteException() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            @Override
            public long getLong(int lid, ErrNo errno) throws RemoteException {
                throw new RemoteException();
            }
        };
        Manager manager = new Manager(connection);

        assertTrue(manager != null);

        boolean th = false;
        try {
            assertEquals(0, manager.getLong(1));
        } catch (PropertyNotSupported e) {
            th = true;
        }
        assertFalse(th);
    }

    // CHANGE LONG

    class ManagerChangeLong extends Manager {
        ManagerChangeLong(IFcaCarServiceInterface connection) {
            super(connection);
        }

        void test_changeLong() throws NoSuchFieldException, IllegalAccessException, RemoteException, PropertyNotSupported {
            Field _ChangeCallbacks = getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
            _ChangeCallbacks.setAccessible(true);
            Field _FailCallbacks = getClass().getSuperclass().getDeclaredField("mLongChangeCallbacks");
            _FailCallbacks.setAccessible(true);

            Object obj1 = new Object();
            Object obj2 = new Object();
            ErrNo errno = new ErrNo();
            boolean th = false;
            try {
                registerLongChange(1, null);
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);

            try {
                registerLongChange(1, new ManagerLongChangeCallback<Object>(obj1) {
                    @Override
                    public void onLongChange(Object callback, int lid, long value) {
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);

            try {
                registerLongChange(1, new ManagerLongChangeCallback<Object>(obj2) {
                    @Override
                    public void onLongChange(Object callback, int lid, long value) {
                    }
                });
            } catch (PropertyNotSupported e) {
                th = true;
            }
            assertFalse(th);

            unregisterLongChange(1, obj1);
            unregisterLongChange(1, obj2);
            unregisterLongChange(1, null);
            registerLongChange(1, new ManagerLongChangeCallback<Object>(obj1) {
                @Override
                public void onLongChange(Object callback, int lid, long value) {
                }
            });
            ((IFcaCarServiceCallback) _ChangeCallbacks.get(this)).onLongChange(1, 0, errno);

            errno.code = ErrNo.ERR_INVALID;
            ((IFcaCarServiceCallback) _ChangeCallbacks.get(this)).onLongChange(1, 0, errno);
            errno.code = ErrNo.ERR_OK;

            unregisterLongChange(1, obj1);
            registerLongChange(1, new ManagerLongChangeCallback<Object>(obj1) {
                @Override
                public void onLongChange(Object callback, int lid, long value) {
                }
            });
            unregisterLongChange(1, obj1);
            try {
                registerLongChange(1, new ManagerLongChangeCallback<Object>(obj1) {
                    @Override
                    public void onLongChange(Object callback, int lid, long value) {
                    }
                });
            } catch (PropertyNotSupported e) {

            }
            unregisterLongChange(1, obj1);

            ((IFcaCarServiceCallback) _ChangeCallbacks.get(this)).onLongChange(1, 0, errno);
            assertEquals(null, ((SparseArray<List<ManagerLongChangeCallback>>) _FailCallbacks.get(this)).get(1));
        }
    }

    @Test
    void test_changeLong() throws NoSuchFieldException, IllegalAccessException, RemoteException, PropertyNotSupported {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
            int c = 0;
            int uc = 0;

            public boolean registerChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                int _c = c++;
                if (_c == 4 || _c == 5) {
                    errno.code = ErrNo.ERR_GENERIC;
                } else if (_c == 3) {
                    errno.code = ErrNo.ERR_NOSUPPORT;
                } else if (_c == 2) {
                    throw new RemoteException();
                } else if (_c == 1) {
                    return false;
                }
                return true;
            }

            public boolean unregisterChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
                int _uc = uc++;
                if (_uc == 2) {
                    throw new RemoteException();
                }
                if (_uc == 1) {
                    return false;
                }
                return true;
            }
        };
        ManagerChangeLong manager = new ManagerChangeLong(connection);

        assertTrue(manager != null);

        manager.test_changeLong();
    }
}

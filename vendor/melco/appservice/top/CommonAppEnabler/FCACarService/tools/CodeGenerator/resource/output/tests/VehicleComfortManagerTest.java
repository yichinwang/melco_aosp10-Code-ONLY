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
import com.fca.uconnect.managers.IVehicleComfortManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleComfortManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_setAllowClimateSchd1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetAllowClimateSchd1Failed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setAllowClimateSchd1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.AllowClimateSchd1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getAllowClimateSchd1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAllowClimateSchd1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAllowClimateSchd1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAllowClimateSchd1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onAllowClimateSchd1_StsChange(int value) {
                onAllowClimateSchd1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAllowClimateSchd1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AllowClimateSchd1_Sts, 0, errno);
            manager.unregisterAllowClimateSchd1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAllowClimateSchd1_StsChange.result);
    }

    @Test
    void test_setAllowClimateSchd2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetAllowClimateSchd2Failed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setAllowClimateSchd2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.AllowClimateSchd2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getAllowClimateSchd2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAllowClimateSchd2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAllowClimateSchd2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAllowClimateSchd2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onAllowClimateSchd2_StsChange(int value) {
                onAllowClimateSchd2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAllowClimateSchd2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AllowClimateSchd2_Sts, 0, errno);
            manager.unregisterAllowClimateSchd2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAllowClimateSchd2_StsChange.result);
    }

    @Test
    void test_getAMB_TEMP_AVG() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getAMB_TEMP_AVG());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAMB_TEMP_AVG() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAMB_TEMP_AVGChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onAMB_TEMP_AVGChange(float value) {
                onAMB_TEMP_AVGChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAMB_TEMP_AVGChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.AMB_TEMP_AVG, 0.0f, errno);
            manager.unregisterAMB_TEMP_AVGChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAMB_TEMP_AVGChange.result);
    }

    @Test
    void test_getAMB_TEMP_AVG_F() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAMB_TEMP_AVG_F());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAMB_TEMP_AVG_F() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAMB_TEMP_AVG_FChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onAMB_TEMP_AVG_FChange(int value) {
                onAMB_TEMP_AVG_FChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAMB_TEMP_AVG_FChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.AMB_TEMP_AVG_F, 0.0f, errno);
            manager.unregisterAMB_TEMP_AVG_FChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAMB_TEMP_AVG_FChange.result);
    }

    @Test
    void test_getAverageTempC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getAverageTempC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAverageTempC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAverageTempCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onAverageTempCChange(float value) {
                onAverageTempCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAverageTempCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.AverageTempC, 0.0f, errno);
            manager.unregisterAverageTempCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAverageTempCChange.result);
    }

    @Test
    void test_getAverageTempF() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAverageTempF());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAverageTempF() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAverageTempFChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onAverageTempFChange(int value) {
                onAverageTempFChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAverageTempFChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.AverageTempF, 0.0f, errno);
            manager.unregisterAverageTempFChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAverageTempFChange.result);
    }

    @Test
    void test_setClimate_Cabin_Temp1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetClimate_Cabin_Temp1Failed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClimate_Cabin_Temp1(0.0f, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Climate_Cabin_Temp1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getClimate_Cabin_Temp1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getClimate_Cabin_Temp1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeClimate_Cabin_Temp1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onClimate_Cabin_Temp1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onClimate_Cabin_Temp1_StsChange(float value) {
                onClimate_Cabin_Temp1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerClimate_Cabin_Temp1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Climate_Cabin_Temp1_Sts, 0.0f, errno);
            manager.unregisterClimate_Cabin_Temp1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onClimate_Cabin_Temp1_StsChange.result);
    }

    @Test
    void test_setClimate_Cabin_Temp2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetClimate_Cabin_Temp2Failed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClimate_Cabin_Temp2(0.0f, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Climate_Cabin_Temp2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getClimate_Cabin_Temp2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getClimate_Cabin_Temp2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeClimate_Cabin_Temp2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onClimate_Cabin_Temp2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onClimate_Cabin_Temp2_StsChange(float value) {
                onClimate_Cabin_Temp2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerClimate_Cabin_Temp2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Climate_Cabin_Temp2_Sts, 0.0f, errno);
            manager.unregisterClimate_Cabin_Temp2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onClimate_Cabin_Temp2_StsChange.result);
    }

    @Test
    void test_setClimateSchd1_Day() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetClimateSchd1_DayFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClimateSchd1_Day(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ClimateSchd1_Day);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getClimateSchd1_Day_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getClimateSchd1_Day_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeClimateSchd1_Day_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onClimateSchd1_Day_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onClimateSchd1_Day_StsChange(int value) {
                onClimateSchd1_Day_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerClimateSchd1_Day_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ClimateSchd1_Day_Sts, 0, errno);
            manager.unregisterClimateSchd1_Day_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onClimateSchd1_Day_StsChange.result);
    }

    @Test
    void test_setClimateSchd1_Departure_Hr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetClimateSchd1_Departure_HrFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClimateSchd1_Departure_Hr(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ClimateSchd1_Departure_Hr);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getClimateSchd1_Departure_Hr_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getClimateSchd1_Departure_Hr_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeClimateSchd1_Departure_Hr_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onClimateSchd1_Departure_Hr_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onClimateSchd1_Departure_Hr_StsChange(int value) {
                onClimateSchd1_Departure_Hr_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerClimateSchd1_Departure_Hr_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ClimateSchd1_Departure_Hr_Sts, 0.0f, errno);
            manager.unregisterClimateSchd1_Departure_Hr_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onClimateSchd1_Departure_Hr_StsChange.result);
    }

    @Test
    void test_setClimateSchd1_Departure_Min() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetClimateSchd1_Departure_MinFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClimateSchd1_Departure_Min(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ClimateSchd1_Departure_Min);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getClimateSchd1_Departure_Min_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getClimateSchd1_Departure_Min_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeClimateSchd1_Departure_Min_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onClimateSchd1_Departure_Min_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onClimateSchd1_Departure_Min_StsChange(int value) {
                onClimateSchd1_Departure_Min_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerClimateSchd1_Departure_Min_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ClimateSchd1_Departure_Min_Sts, 0.0f, errno);
            manager.unregisterClimateSchd1_Departure_Min_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onClimateSchd1_Departure_Min_StsChange.result);
    }

    @Test
    void test_setClimateSchd2_Day() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetClimateSchd2_DayFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClimateSchd2_Day(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ClimateSchd2_Day);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getClimateSchd2_Day_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getClimateSchd2_Day_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeClimateSchd2_Day_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onClimateSchd2_Day_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onClimateSchd2_Day_StsChange(int value) {
                onClimateSchd2_Day_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerClimateSchd2_Day_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ClimateSchd2_Day_Sts, 0, errno);
            manager.unregisterClimateSchd2_Day_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onClimateSchd2_Day_StsChange.result);
    }

    @Test
    void test_setClimateSchd2_Departure_Hr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetClimateSchd2_Departure_HrFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClimateSchd2_Departure_Hr(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ClimateSchd2_Departure_Hr);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getClimateSchd2_Departure_Hr_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getClimateSchd2_Departure_Hr_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeClimateSchd2_Departure_Hr_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onClimateSchd2_Departure_Hr_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onClimateSchd2_Departure_Hr_StsChange(int value) {
                onClimateSchd2_Departure_Hr_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerClimateSchd2_Departure_Hr_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ClimateSchd2_Departure_Hr_Sts, 0.0f, errno);
            manager.unregisterClimateSchd2_Departure_Hr_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onClimateSchd2_Departure_Hr_StsChange.result);
    }

    @Test
    void test_setClimateSchd2_Departure_Min() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetClimateSchd2_Departure_MinFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClimateSchd2_Departure_Min(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ClimateSchd2_Departure_Min);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getClimateSchd2_Departure_Min_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getClimateSchd2_Departure_Min_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeClimateSchd2_Departure_Min_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onClimateSchd2_Departure_Min_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onClimateSchd2_Departure_Min_StsChange(int value) {
                onClimateSchd2_Departure_Min_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerClimateSchd2_Departure_Min_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ClimateSchd2_Departure_Min_Sts, 0.0f, errno);
            manager.unregisterClimateSchd2_Departure_Min_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onClimateSchd2_Departure_Min_StsChange.result);
    }

    @Test
    void test_setEnable_ClimateSchd1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetEnable_ClimateSchd1Failed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnable_ClimateSchd1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Enable_ClimateSchd1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEnable_ClimateSchd1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEnable_ClimateSchd1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEnable_ClimateSchd1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEnable_ClimateSchd1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onEnable_ClimateSchd1_StsChange(int value) {
                onEnable_ClimateSchd1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEnable_ClimateSchd1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Enable_ClimateSchd1_Sts, 0, errno);
            manager.unregisterEnable_ClimateSchd1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEnable_ClimateSchd1_StsChange.result);
    }

    @Test
    void test_setEnable_ClimateSchd2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetEnable_ClimateSchd2Failed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnable_ClimateSchd2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Enable_ClimateSchd2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEnable_ClimateSchd2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEnable_ClimateSchd2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEnable_ClimateSchd2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEnable_ClimateSchd2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onEnable_ClimateSchd2_StsChange(int value) {
                onEnable_ClimateSchd2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEnable_ClimateSchd2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Enable_ClimateSchd2_Sts, 0, errno);
            manager.unregisterEnable_ClimateSchd2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEnable_ClimateSchd2_StsChange.result);
    }

    @Test
    void test_getFT_DRV_ATC_TEMP_MAS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFT_DRV_ATC_TEMP_MAS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFT_DRV_ATC_TEMP_MAS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFT_DRV_ATC_TEMP_MASChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onFT_DRV_ATC_TEMP_MASChange(int value) {
                onFT_DRV_ATC_TEMP_MASChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFT_DRV_ATC_TEMP_MASChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FT_DRV_ATC_TEMP_MAS, 0, errno);
            manager.unregisterFT_DRV_ATC_TEMP_MASChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFT_DRV_ATC_TEMP_MASChange.result);
    }

    @Test
    void test_getFT_PSG_ATC_TEMP_MAS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFT_PSG_ATC_TEMP_MAS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFT_PSG_ATC_TEMP_MAS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFT_PSG_ATC_TEMP_MASChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onFT_PSG_ATC_TEMP_MASChange(int value) {
                onFT_PSG_ATC_TEMP_MASChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFT_PSG_ATC_TEMP_MASChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FT_PSG_ATC_TEMP_MAS, 0, errno);
            manager.unregisterFT_PSG_ATC_TEMP_MASChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFT_PSG_ATC_TEMP_MASChange.result);
    }

    @Test
    void test_getHVAC_ECO_Mode_Sel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVAC_ECO_Mode_Sel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVAC_ECO_Mode_Sel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVAC_ECO_Mode_SelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onHVAC_ECO_Mode_SelChange(int value) {
                onHVAC_ECO_Mode_SelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVAC_ECO_Mode_SelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HVAC_ECO_Mode_Sel, 0, errno);
            manager.unregisterHVAC_ECO_Mode_SelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVAC_ECO_Mode_SelChange.result);
    }

    @Test
    void test_setHVAC_ECO_Mode_Sel_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetHVAC_ECO_Mode_Sel_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setHVAC_ECO_Mode_Sel_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.HVAC_ECO_Mode_Sel_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setKeepHotCold() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetKeepHotColdFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setKeepHotCold(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.KeepHotCold);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setKeepHotCold_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetKeepHotCold_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setKeepHotCold_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.KeepHotCold_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getKeepHotCold_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getKeepHotCold_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeKeepHotCold_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onKeepHotCold_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onKeepHotCold_StsChange(int value) {
                onKeepHotCold_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerKeepHotCold_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.KeepHotCold_Sts, 0, errno);
            manager.unregisterKeepHotCold_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onKeepHotCold_StsChange.result);
    }

    @Test
    void test_getKeepHotCold_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getKeepHotCold_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeKeepHotCold_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onKeepHotCold_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onKeepHotCold_VDCMChange(int value) {
                onKeepHotCold_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerKeepHotCold_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.KeepHotCold_VDCM, 0, errno);
            manager.unregisterKeepHotCold_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onKeepHotCold_VDCMChange.result);
    }

    @Test
    void test_getNext_SchCabin_Temp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getNext_SchCabin_Temp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNext_SchCabin_Temp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNext_SchCabin_TempChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onNext_SchCabin_TempChange(float value) {
                onNext_SchCabin_TempChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNext_SchCabin_TempChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Next_SchCabin_Temp, 0.0f, errno);
            manager.unregisterNext_SchCabin_TempChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNext_SchCabin_TempChange.result);
    }

    @Test
    void test_setSubmit_ClimateSchd1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetSubmit_ClimateSchd1Failed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSubmit_ClimateSchd1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Submit_ClimateSchd1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setSubmit_ClimateSchd2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onSetSubmit_ClimateSchd2Failed() {
                onSetFailed.result = true;
            }
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSubmit_ClimateSchd2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Submit_ClimateSchd2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getVEH_INT_TEMP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVEH_INT_TEMP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVEH_INT_TEMP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVEH_INT_TEMPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleComfortManager.FcaIVehicleComfortManagerCallback cb = new IVehicleComfortManager.FcaIVehicleComfortManagerCallback() {
            @Override
            public void onVEH_INT_TEMPChange(int value) {
                onVEH_INT_TEMPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleComfortManager manager = new VehicleComfortManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVEH_INT_TEMPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VEH_INT_TEMP, 0.0f, errno);
            manager.unregisterVEH_INT_TEMPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVEH_INT_TEMPChange.result);
    }

}

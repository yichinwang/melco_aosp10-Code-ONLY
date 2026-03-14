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
import com.fca.uconnect.managers.IVehicleStatusManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleStatusManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_setADS_MODE_REQ() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetADS_MODE_REQFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setADS_MODE_REQ(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ADS_MODE_REQ);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getADS_SrvSys() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getADS_SrvSys());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeADS_SrvSys() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onADS_SrvSysChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onADS_SrvSysChange(int value) {
                onADS_SrvSysChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerADS_SrvSysChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ADS_SrvSys, 0, errno);
            manager.unregisterADS_SrvSysChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onADS_SrvSysChange.result);
    }

    @Test
    void test_getAlternatorFail_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAlternatorFail_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAlternatorFail_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAlternatorFail_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onAlternatorFail_VDCMChange(int value) {
                onAlternatorFail_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAlternatorFail_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AlternatorFail_VDCM, 0, errno);
            manager.unregisterAlternatorFail_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAlternatorFail_VDCMChange.result);
    }

    @Test
    void test_getASCM_DesiredLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getASCM_DesiredLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeASCM_DesiredLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onASCM_DesiredLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onASCM_DesiredLevelChange(int value) {
                onASCM_DesiredLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerASCM_DesiredLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ASCM_DesiredLevel, 0, errno);
            manager.unregisterASCM_DesiredLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onASCM_DesiredLevelChange.result);
    }

    @Test
    void test_getASRActive() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getASRActive());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeASRActive() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onASRActiveChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onASRActiveChange(int value) {
                onASRActiveChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerASRActiveChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ASRActive, 0, errno);
            manager.unregisterASRActiveChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onASRActiveChange.result);
    }

    @Test
    void test_getAvgFuelLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAvgFuelLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAvgFuelLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAvgFuelLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onAvgFuelLevelChange(int value) {
                onAvgFuelLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAvgFuelLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.AvgFuelLevel, 0.0f, errno);
            manager.unregisterAvgFuelLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAvgFuelLevelChange.result);
    }

    @Test
    void test_getBackliteFailSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBackliteFailSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBackliteFailSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBackliteFailStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onBackliteFailStsChange(int value) {
                onBackliteFailStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBackliteFailStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BackliteFailSts, 0, errno);
            manager.unregisterBackliteFailStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBackliteFailStsChange.result);
    }

    @Test
    void test_getBackliteSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBackliteSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBackliteSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBackliteStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onBackliteStsChange(int value) {
                onBackliteStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBackliteStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BackliteSts, 0, errno);
            manager.unregisterBackliteStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBackliteStsChange.result);
    }

    @Test
    void test_getBattery() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getBattery());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBattery() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatteryChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onBatteryChange(float value) {
                onBatteryChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatteryChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Battery, 0.0f, errno);
            manager.unregisterBatteryChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatteryChange.result);
    }

    @Test
    void test_getBrakePedal() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBrakePedal());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBrakePedal() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBrakePedalChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onBrakePedalChange(int value) {
                onBrakePedalChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBrakePedalChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BrakePedal, 0, errno);
            manager.unregisterBrakePedalChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBrakePedalChange.result);
    }

    @Test
    void test_getBrakePedalPressure() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getBrakePedalPressure());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBrakePedalPressure() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBrakePedalPressureChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onBrakePedalPressureChange(float value) {
                onBrakePedalPressureChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBrakePedalPressureChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BrakePedalPressure, 0.0f, errno);
            manager.unregisterBrakePedalPressureChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBrakePedalPressureChange.result);
    }

    @Test
    void test_getBrk_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBrk_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBrk_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBrk_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onBrk_StatChange(int value) {
                onBrk_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBrk_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Brk_Stat, 0, errno);
            manager.unregisterBrk_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBrk_StatChange.result);
    }

    @Test
    void test_getBrkTrq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBrkTrq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBrkTrq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBrkTrqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onBrkTrqChange(int value) {
                onBrkTrqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBrkTrqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BrkTrq, 0.0f, errno);
            manager.unregisterBrkTrqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBrkTrqChange.result);
    }

    @Test
    void test_getCapoteFailSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCapoteFailSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCapoteFailSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCapoteFailStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onCapoteFailStsChange(int value) {
                onCapoteFailStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCapoteFailStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CapoteFailSts, 0, errno);
            manager.unregisterCapoteFailStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCapoteFailStsChange.result);
    }

    @Test
    void test_getCapoteSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCapoteSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCapoteSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCapoteStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onCapoteStsChange(int value) {
                onCapoteStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCapoteStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CapoteSts, 0, errno);
            manager.unregisterCapoteStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCapoteStsChange.result);
    }

    @Test
    void test_getCC_SetSpdDspl_MPH_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCC_SetSpdDspl_MPH_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCC_SetSpdDspl_MPH_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCC_SetSpdDspl_MPH_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onCC_SetSpdDspl_MPH_VDCMChange(int value) {
                onCC_SetSpdDspl_MPH_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCC_SetSpdDspl_MPH_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.CC_SetSpdDspl_MPH_VDCM, 0.0f, errno);
            manager.unregisterCC_SetSpdDspl_MPH_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCC_SetSpdDspl_MPH_VDCMChange.result);
    }

    @Test
    void test_setCFG_Feature() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetCFG_FeatureFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setCFG_Feature(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.CFG_Feature);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setCFG_SET() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetCFG_SETFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setCFG_SET(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.CFG_SET);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setCFG_STAT_RQ() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetCFG_STAT_RQFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setCFG_STAT_RQ(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.CFG_STAT_RQ);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setClear_Trailer_TPM_Settings() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetClear_Trailer_TPM_SettingsFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClear_Trailer_TPM_Settings(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Clear_Trailer_TPM_Settings);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setClose_Backlite_ButtonSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetClose_Backlite_ButtonStsFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClose_Backlite_ButtonSts(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Close_Backlite_ButtonSts);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setClose_Capote_ButtonSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetClose_Capote_ButtonStsFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClose_Capote_ButtonSts(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Close_Capote_ButtonSts);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setClose_Tonneau_ButtonSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetClose_Tonneau_ButtonStsFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setClose_Tonneau_ButtonSts(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Close_Tonneau_ButtonSts);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getCOOLENT_LEVEL_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCOOLENT_LEVEL_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCOOLENT_LEVEL_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCOOLENT_LEVEL_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onCOOLENT_LEVEL_STATChange(int value) {
                onCOOLENT_LEVEL_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCOOLENT_LEVEL_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.COOLENT_LEVEL_STAT, 0, errno);
            manager.unregisterCOOLENT_LEVEL_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCOOLENT_LEVEL_STATChange.result);
    }

    @Test
    void test_getCruiseControlLampSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCruiseControlLampSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCruiseControlLampSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCruiseControlLampStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onCruiseControlLampStsChange(int value) {
                onCruiseControlLampStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCruiseControlLampStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CruiseControlLampSts, 0, errno);
            manager.unregisterCruiseControlLampStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCruiseControlLampStsChange.result);
    }

    @Test
    void test_getCruiseControlLampSts_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCruiseControlLampSts_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCruiseControlLampSts_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCruiseControlLampSts_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onCruiseControlLampSts_VDCMChange(int value) {
                onCruiseControlLampSts_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCruiseControlLampSts_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CruiseControlLampSts_VDCM, 0, errno);
            manager.unregisterCruiseControlLampSts_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCruiseControlLampSts_VDCMChange.result);
    }

    @Test
    void test_getCruiseControlSts_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCruiseControlSts_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCruiseControlSts_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCruiseControlSts_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onCruiseControlSts_VDCMChange(int value) {
                onCruiseControlSts_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCruiseControlSts_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CruiseControlSts_VDCM, 0, errno);
            manager.unregisterCruiseControlSts_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCruiseControlSts_VDCMChange.result);
    }

    @Test
    void test_getDaysToService() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDaysToService());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDaysToService() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDaysToServiceChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onDaysToServiceChange(int value) {
                onDaysToServiceChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDaysToServiceChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DaysToService, 0, errno);
            manager.unregisterDaysToServiceChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDaysToServiceChange.result);
    }

    @Test
    void test_getDistanceToService() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDistanceToService());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDistanceToService() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDistanceToServiceChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onDistanceToServiceChange(int value) {
                onDistanceToServiceChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDistanceToServiceChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.DistanceToService, 0.0f, errno);
            manager.unregisterDistanceToServiceChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDistanceToServiceChange.result);
    }

    @Test
    void test_getDriverPowerReq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getDriverPowerReq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDriverPowerReq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDriverPowerReqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onDriverPowerReqChange(float value) {
                onDriverPowerReqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDriverPowerReqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.DriverPowerReq, 0.0f, errno);
            manager.unregisterDriverPowerReqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDriverPowerReqChange.result);
    }

    @Test
    void test_setEcoIndexOnIPC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetEcoIndexOnIPCFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEcoIndexOnIPC(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.EcoIndexOnIPC);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getELDActive() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getELDActive());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeELDActive() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onELDActiveChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onELDActiveChange(int value) {
                onELDActiveChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerELDActiveChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ELDActive, 0, errno);
            manager.unregisterELDActiveChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onELDActiveChange.result);
    }

    @Test
    void test_getElecClntHtrInletTemp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getElecClntHtrInletTemp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeElecClntHtrInletTemp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onElecClntHtrInletTempChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onElecClntHtrInletTempChange(int value) {
                onElecClntHtrInletTempChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerElecClntHtrInletTempChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ElecClntHtrInletTemp, 0.0f, errno);
            manager.unregisterElecClntHtrInletTempChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onElecClntHtrInletTempChange.result);
    }

    @Test
    void test_getElecCoolantHtrPwr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getElecCoolantHtrPwr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeElecCoolantHtrPwr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onElecCoolantHtrPwrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onElecCoolantHtrPwrChange(float value) {
                onElecCoolantHtrPwrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerElecCoolantHtrPwrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ElecCoolantHtrPwr, 0.0f, errno);
            manager.unregisterElecCoolantHtrPwrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onElecCoolantHtrPwrChange.result);
    }

    @Test
    void test_getElectrochromicFailSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getElectrochromicFailSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeElectrochromicFailSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onElectrochromicFailStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onElectrochromicFailStsChange(int value) {
                onElectrochromicFailStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerElectrochromicFailStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ElectrochromicFailSts, 0, errno);
            manager.unregisterElectrochromicFailStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onElectrochromicFailStsChange.result);
    }

    @Test
    void test_getElectrochromicSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getElectrochromicSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeElectrochromicSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onElectrochromicStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onElectrochromicStsChange(int value) {
                onElectrochromicStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerElectrochromicStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ElectrochromicSts, 0, errno);
            manager.unregisterElectrochromicStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onElectrochromicStsChange.result);
    }

    @Test
    void test_setEng_DrvMdRq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetEng_DrvMdRqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEng_DrvMdRq(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Eng_DrvMdRq);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEngCoolTemp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngCoolTemp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngCoolTemp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngCoolTempChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onEngCoolTempChange(int value) {
                onEngCoolTempChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngCoolTempChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EngCoolTemp, 0.0f, errno);
            manager.unregisterEngCoolTempChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngCoolTempChange.result);
    }

    @Test
    void test_getEngineOilLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineOilLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineOilLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineOilLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onEngineOilLevelChange(int value) {
                onEngineOilLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineOilLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngineOilLevel, 0, errno);
            manager.unregisterEngineOilLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineOilLevelChange.result);
    }

    @Test
    void test_getEngineOilMin() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineOilMin());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineOilMin() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineOilMinChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onEngineOilMinChange(int value) {
                onEngineOilMinChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineOilMinChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngineOilMin, 0, errno);
            manager.unregisterEngineOilMinChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineOilMinChange.result);
    }

    @Test
    void test_getEngineOilOverfill() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineOilOverfill());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineOilOverfill() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineOilOverfillChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onEngineOilOverfillChange(int value) {
                onEngineOilOverfillChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineOilOverfillChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngineOilOverfill, 0, errno);
            manager.unregisterEngineOilOverfillChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineOilOverfillChange.result);
    }

    @Test
    void test_getEngineOilTemp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineOilTemp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineOilTemp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineOilTempChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onEngineOilTempChange(int value) {
                onEngineOilTempChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineOilTempChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngineOilTemp, 0, errno);
            manager.unregisterEngineOilTempChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineOilTempChange.result);
    }

    @Test
    void test_getEngRun_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngRun_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngRun_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngRun_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onEngRun_StatChange(int value) {
                onEngRun_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngRun_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngRun_Stat, 0, errno);
            manager.unregisterEngRun_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngRun_StatChange.result);
    }

    @Test
    void test_setEPS_MODE_REQ() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetEPS_MODE_REQFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEPS_MODE_REQ(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.EPS_MODE_REQ);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getErrSys_7() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getErrSys_7());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeErrSys_7() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onErrSys_7Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onErrSys_7Change(int value) {
                onErrSys_7Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerErrSys_7Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ErrSys_7, 0, errno);
            manager.unregisterErrSys_7Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onErrSys_7Change.result);
    }

    @Test
    void test_setESC_Sft_btn_status() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetESC_Sft_btn_statusFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setESC_Sft_btn_status(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ESC_Sft_btn_status);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getExhaustTemperature() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getExhaustTemperature());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeExhaustTemperature() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onExhaustTemperatureChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onExhaustTemperatureChange(int value) {
                onExhaustTemperatureChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerExhaustTemperatureChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ExhaustTemperature, 0.0f, errno);
            manager.unregisterExhaustTemperatureChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onExhaustTemperatureChange.result);
    }

    @Test
    void test_getExternalLightSensorLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getExternalLightSensorLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeExternalLightSensorLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onExternalLightSensorLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onExternalLightSensorLevelChange(int value) {
                onExternalLightSensorLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerExternalLightSensorLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ExternalLightSensorLevel, 0, errno);
            manager.unregisterExternalLightSensorLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onExternalLightSensorLevelChange.result);
    }

    @Test
    void test_getF_DiscTemp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getF_DiscTemp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeF_DiscTemp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onF_DiscTempChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onF_DiscTempChange(int value) {
                onF_DiscTempChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerF_DiscTempChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.F_DiscTemp, 0.0f, errno);
            manager.unregisterF_DiscTempChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onF_DiscTempChange.result);
    }

    @Test
    void test_getFRfShVlvSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFRfShVlvSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFRfShVlvSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFRfShVlvStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onFRfShVlvStsChange(int value) {
                onFRfShVlvStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFRfShVlvStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FRfShVlvSts, 0, errno);
            manager.unregisterFRfShVlvStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFRfShVlvStsChange.result);
    }

    @Test
    void test_getFrontWindowsEnable() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFrontWindowsEnable());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFrontWindowsEnable() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFrontWindowsEnableChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onFrontWindowsEnableChange(int value) {
                onFrontWindowsEnableChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFrontWindowsEnableChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FrontWindowsEnable, 0, errno);
            manager.unregisterFrontWindowsEnableChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFrontWindowsEnableChange.result);
    }

    @Test
    void test_getFuelCons() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getFuelCons());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFuelCons() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFuelConsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onFuelConsChange(float value) {
                onFuelConsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFuelConsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.FuelCons, 0.0f, errno);
            manager.unregisterFuelConsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFuelConsChange.result);
    }

    @Test
    void test_getFuelType() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFuelType());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFuelType() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFuelTypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onFuelTypeChange(int value) {
                onFuelTypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFuelTypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FuelType, 0, errno);
            manager.unregisterFuelTypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFuelTypeChange.result);
    }

    @Test
    void test_getGasPedalPosition_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getGasPedalPosition_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGasPedalPosition_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGasPedalPosition_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onGasPedalPosition_VDCMChange(float value) {
                onGasPedalPosition_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGasPedalPosition_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.GasPedalPosition_VDCM, 0.0f, errno);
            manager.unregisterGasPedalPosition_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGasPedalPosition_VDCMChange.result);
    }

    @Test
    void test_getGbxOilTempFront() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGbxOilTempFront());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGbxOilTempFront() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGbxOilTempFrontChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onGbxOilTempFrontChange(int value) {
                onGbxOilTempFrontChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGbxOilTempFrontChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.GbxOilTempFront, 0.0f, errno);
            manager.unregisterGbxOilTempFrontChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGbxOilTempFrontChange.result);
    }

    @Test
    void test_getGbxOilTempRear() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGbxOilTempRear());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGbxOilTempRear() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGbxOilTempRearChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onGbxOilTempRearChange(int value) {
                onGbxOilTempRearChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGbxOilTempRearChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.GbxOilTempRear, 0.0f, errno);
            manager.unregisterGbxOilTempRearChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGbxOilTempRearChange.result);
    }

    @Test
    void test_getGearEngaged_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGearEngaged_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGearEngaged_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGearEngaged_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onGearEngaged_VDCMChange(int value) {
                onGearEngaged_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGearEngaged_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.GearEngaged_VDCM, 0, errno);
            manager.unregisterGearEngaged_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGearEngaged_VDCMChange.result);
    }

    @Test
    void test_getGearEngagedForDisplay() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGearEngagedForDisplay());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGearEngagedForDisplay() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGearEngagedForDisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onGearEngagedForDisplayChange(int value) {
                onGearEngagedForDisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGearEngagedForDisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.GearEngagedForDisplay, 0, errno);
            manager.unregisterGearEngagedForDisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGearEngagedForDisplayChange.result);
    }

    @Test
    void test_getGearEngagedForDisplay_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGearEngagedForDisplay_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGearEngagedForDisplay_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGearEngagedForDisplay_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onGearEngagedForDisplay_VDCMChange(int value) {
                onGearEngagedForDisplay_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGearEngagedForDisplay_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.GearEngagedForDisplay_VDCM, 0, errno);
            manager.unregisterGearEngagedForDisplay_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGearEngagedForDisplay_VDCMChange.result);
    }

    @Test
    void test_getGF_Charge() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getGF_Charge());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGF_Charge() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGF_ChargeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onGF_ChargeChange(float value) {
                onGF_ChargeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGF_ChargeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.GF_Charge, 0.0f, errno);
            manager.unregisterGF_ChargeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGF_ChargeChange.result);
    }

    @Test
    void test_getHDCAutoDisabled() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHDCAutoDisabled());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHDCAutoDisabled() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHDCAutoDisabledChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHDCAutoDisabledChange(int value) {
                onHDCAutoDisabledChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHDCAutoDisabledChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HDCAutoDisabled, 0, errno);
            manager.unregisterHDCAutoDisabledChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHDCAutoDisabledChange.result);
    }

    @Test
    void test_getHDCAutoDisabledBrakes() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHDCAutoDisabledBrakes());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHDCAutoDisabledBrakes() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHDCAutoDisabledBrakesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHDCAutoDisabledBrakesChange(int value) {
                onHDCAutoDisabledBrakesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHDCAutoDisabledBrakesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HDCAutoDisabledBrakes, 0, errno);
            manager.unregisterHDCAutoDisabledBrakesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHDCAutoDisabledBrakesChange.result);
    }

    @Test
    void test_getHDCDisabled() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHDCDisabled());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHDCDisabled() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHDCDisabledChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHDCDisabledChange(int value) {
                onHDCDisabledChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHDCDisabledChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HDCDisabled, 0, errno);
            manager.unregisterHDCDisabledChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHDCDisabledChange.result);
    }

    @Test
    void test_getHDCEnabled() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHDCEnabled());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHDCEnabled() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHDCEnabledChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHDCEnabledChange(int value) {
                onHDCEnabledChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHDCEnabledChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HDCEnabled, 0, errno);
            manager.unregisterHDCEnabledChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHDCEnabledChange.result);
    }

    @Test
    void test_getHDCIntervention() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHDCIntervention());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHDCIntervention() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHDCInterventionChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHDCInterventionChange(int value) {
                onHDCInterventionChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHDCInterventionChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HDCIntervention, 0, errno);
            manager.unregisterHDCInterventionChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHDCInterventionChange.result);
    }

    @Test
    void test_getHDCUnavailable4WDlow() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHDCUnavailable4WDlow());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHDCUnavailable4WDlow() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHDCUnavailable4WDlowChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHDCUnavailable4WDlowChange(int value) {
                onHDCUnavailable4WDlowChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHDCUnavailable4WDlowChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HDCUnavailable4WDlow, 0, errno);
            manager.unregisterHDCUnavailable4WDlowChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHDCUnavailable4WDlowChange.result);
    }

    @Test
    void test_setHP_MODE_SEL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetHP_MODE_SELFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setHP_MODE_SEL(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.HP_MODE_SEL);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getHP_MODE_STS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHP_MODE_STS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHP_MODE_STS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHP_MODE_STSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHP_MODE_STSChange(int value) {
                onHP_MODE_STSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHP_MODE_STSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HP_MODE_STS, 0, errno);
            manager.unregisterHP_MODE_STSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHP_MODE_STSChange.result);
    }

    @Test
    void test_getHTAuxPmpMontrngRPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHTAuxPmpMontrngRPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHTAuxPmpMontrngRPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHTAuxPmpMontrngRPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHTAuxPmpMontrngRPMChange(int value) {
                onHTAuxPmpMontrngRPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHTAuxPmpMontrngRPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HTAuxPmpMontrngRPM, 0, errno);
            manager.unregisterHTAuxPmpMontrngRPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHTAuxPmpMontrngRPMChange.result);
    }

    @Test
    void test_getHTAuxPmpRPMAct() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHTAuxPmpRPMAct());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHTAuxPmpRPMAct() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHTAuxPmpRPMActChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHTAuxPmpRPMActChange(int value) {
                onHTAuxPmpRPMActChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHTAuxPmpRPMActChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HTAuxPmpRPMAct, 0.0f, errno);
            manager.unregisterHTAuxPmpRPMActChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHTAuxPmpRPMActChange.result);
    }

    @Test
    void test_getHTCabVlvPosn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHTCabVlvPosn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHTCabVlvPosn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHTCabVlvPosnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHTCabVlvPosnChange(int value) {
                onHTCabVlvPosnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHTCabVlvPosnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HTCabVlvPosn, 0.0f, errno);
            manager.unregisterHTCabVlvPosnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHTCabVlvPosnChange.result);
    }

    @Test
    void test_getHTShtOffVlvReq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHTShtOffVlvReq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHTShtOffVlvReq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHTShtOffVlvReqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onHTShtOffVlvReqChange(int value) {
                onHTShtOffVlvReqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHTShtOffVlvReqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HTShtOffVlvReq, 0, errno);
            manager.unregisterHTShtOffVlvReqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHTShtOffVlvReqChange.result);
    }

    @Test
    void test_getIBS_I_BATT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIBS_I_BATT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIBS_I_BATT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIBS_I_BATTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onIBS_I_BATTChange(int value) {
                onIBS_I_BATTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIBS_I_BATTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.IBS_I_BATT, 0.0f, errno);
            manager.unregisterIBS_I_BATTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIBS_I_BATTChange.result);
    }

    @Test
    void test_getIBS_SOC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIBS_SOC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIBS_SOC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIBS_SOCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onIBS_SOCChange(int value) {
                onIBS_SOCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIBS_SOCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.IBS_SOC, 0.0f, errno);
            manager.unregisterIBS_SOCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIBS_SOCChange.result);
    }

    @Test
    void test_getIBS_T_BATT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIBS_T_BATT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIBS_T_BATT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIBS_T_BATTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onIBS_T_BATTChange(int value) {
                onIBS_T_BATTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIBS_T_BATTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.IBS_T_BATT, 0.0f, errno);
            manager.unregisterIBS_T_BATTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIBS_T_BATTChange.result);
    }

    @Test
    void test_getIBS_V_BATT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getIBS_V_BATT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIBS_V_BATT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIBS_V_BATTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onIBS_V_BATTChange(float value) {
                onIBS_V_BATTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIBS_V_BATTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.IBS_V_BATT, 0.0f, errno);
            manager.unregisterIBS_V_BATTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIBS_V_BATTChange.result);
    }

    @Test
    void test_getIGN_OFF_TIME_LNG() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIGN_OFF_TIME_LNG());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIGN_OFF_TIME_LNG() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIGN_OFF_TIME_LNGChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onIGN_OFF_TIME_LNGChange(int value) {
                onIGN_OFF_TIME_LNGChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIGN_OFF_TIME_LNGChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.IGN_OFF_TIME_LNG, 0.0f, errno);
            manager.unregisterIGN_OFF_TIME_LNGChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIGN_OFF_TIME_LNGChange.result);
    }

    @Test
    void test_getIgnPosSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIgnPosSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIgnPosSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIgnPosStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onIgnPosStsChange(int value) {
                onIgnPosStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIgnPosStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IgnPosSts, 0, errno);
            manager.unregisterIgnPosStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIgnPosStsChange.result);
    }

    @Test
    void test_getIntkAirTemp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIntkAirTemp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIntkAirTemp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIntkAirTempChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onIntkAirTempChange(int value) {
                onIntkAirTempChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIntkAirTempChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.IntkAirTemp, 0.0f, errno);
            manager.unregisterIntkAirTempChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIntkAirTempChange.result);
    }

    @Test
    void test_getIsolationResistance() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIsolationResistance());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIsolationResistance() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIsolationResistanceChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onIsolationResistanceChange(int value) {
                onIsolationResistanceChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIsolationResistanceChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.IsolationResistance, 0.0f, errno);
            manager.unregisterIsolationResistanceChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIsolationResistanceChange.result);
    }

    @Test
    void test_setLaunch_Sft_Btn_status() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetLaunch_Sft_Btn_statusFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setLaunch_Sft_Btn_status(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Launch_Sft_Btn_status);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getLOBEAM_ON() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLOBEAM_ON());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLOBEAM_ON() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLOBEAM_ONChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onLOBEAM_ONChange(int value) {
                onLOBEAM_ONChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLOBEAM_ONChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LOBEAM_ON, 0, errno);
            manager.unregisterLOBEAM_ONChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLOBEAM_ONChange.result);
    }

    @Test
    void test_getLT_EXH_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLT_EXH_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLT_EXH_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLT_EXH_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onLT_EXH_STATChange(int value) {
                onLT_EXH_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLT_EXH_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LT_EXH_STAT, 0, errno);
            manager.unregisterLT_EXH_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLT_EXH_STATChange.result);
    }

    @Test
    void test_getLTR_CoolantTemp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLTR_CoolantTemp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLTR_CoolantTemp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLTR_CoolantTempChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onLTR_CoolantTempChange(int value) {
                onLTR_CoolantTempChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLTR_CoolantTempChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.LTR_CoolantTemp, 0.0f, errno);
            manager.unregisterLTR_CoolantTempChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLTR_CoolantTempChange.result);
    }

    @Test
    void test_getMAP_ENG() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getMAP_ENG());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMAP_ENG() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMAP_ENGChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onMAP_ENGChange(float value) {
                onMAP_ENGChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMAP_ENGChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.MAP_ENG, 0.0f, errno);
            manager.unregisterMAP_ENGChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMAP_ENGChange.result);
    }

    @Test
    void test_getMdsAct() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMdsAct());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMdsAct() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMdsActChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onMdsActChange(int value) {
                onMdsActChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMdsActChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MdsAct, 0, errno);
            manager.unregisterMdsActChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMdsActChange.result);
    }

    @Test
    void test_getMemRq_FobNum() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMemRq_FobNum());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMemRq_FobNum() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMemRq_FobNumChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onMemRq_FobNumChange(int value) {
                onMemRq_FobNumChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMemRq_FobNumChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MemRq_FobNum, 0, errno);
            manager.unregisterMemRq_FobNumChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMemRq_FobNumChange.result);
    }

    @Test
    void test_getMRM_Status() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMRM_Status());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMRM_Status() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMRM_StatusChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onMRM_StatusChange(int value) {
                onMRM_StatusChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMRM_StatusChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MRM_Status, 0, errno);
            manager.unregisterMRM_StatusChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMRM_StatusChange.result);
    }

    @Test
    void test_getMRM_Status_C2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMRM_Status_C2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMRM_Status_C2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMRM_Status_C2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onMRM_Status_C2Change(int value) {
                onMRM_Status_C2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMRM_Status_C2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MRM_Status_C2, 0, errno);
            manager.unregisterMRM_Status_C2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMRM_Status_C2Change.result);
    }

    @Test
    void test_getMtrPwrUsageDisp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getMtrPwrUsageDisp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMtrPwrUsageDisp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMtrPwrUsageDispChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onMtrPwrUsageDispChange(float value) {
                onMtrPwrUsageDispChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMtrPwrUsageDispChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.MtrPwrUsageDisp, 0.0f, errno);
            manager.unregisterMtrPwrUsageDispChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMtrPwrUsageDispChange.result);
    }

    @Test
    void test_getNAT_GAS_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getNAT_GAS_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNAT_GAS_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNAT_GAS_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onNAT_GAS_STATChange(float value) {
                onNAT_GAS_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNAT_GAS_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.NAT_GAS_STAT, 0, errno);
            manager.unregisterNAT_GAS_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNAT_GAS_STATChange.result);
    }

    @Test
    void test_setNumTrlAxles() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetNumTrlAxlesFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setNumTrlAxles(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.NumTrlAxles);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setNumTrlTires() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetNumTrlTiresFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setNumTrlTires(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.NumTrlTires);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getOdometer() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getOdometer());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOdometer() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOdometerChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onOdometerChange(float value) {
                onOdometerChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOdometerChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Odometer, 0.0f, errno);
            manager.unregisterOdometerChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOdometerChange.result);
    }

    @Test
    void test_getOIL_PRESS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOIL_PRESS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOIL_PRESS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOIL_PRESSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onOIL_PRESSChange(int value) {
                onOIL_PRESSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOIL_PRESSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.OIL_PRESS, 0.0f, errno);
            manager.unregisterOIL_PRESSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOIL_PRESSChange.result);
    }

    @Test
    void test_getOilLifeLeft() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOilLifeLeft());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOilLifeLeft() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOilLifeLeftChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onOilLifeLeftChange(int value) {
                onOilLifeLeftChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOilLifeLeftChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.OilLifeLeft, 0.0f, errno);
            manager.unregisterOilLifeLeftChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOilLifeLeftChange.result);
    }

    @Test
    void test_setOpen_Backlite_ButtonSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetOpen_Backlite_ButtonStsFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setOpen_Backlite_ButtonSts(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Open_Backlite_ButtonSts);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setOpen_Capote_ButtonSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetOpen_Capote_ButtonStsFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setOpen_Capote_ButtonSts(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Open_Capote_ButtonSts);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setOpen_Tonneau_ButtonSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetOpen_Tonneau_ButtonStsFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setOpen_Tonneau_ButtonSts(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Open_Tonneau_ButtonSts);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getOperationalModeSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOperationalModeSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOperationalModeSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOperationalModeStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onOperationalModeStsChange(int value) {
                onOperationalModeStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOperationalModeStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.OperationalModeSts, 0, errno);
            manager.unregisterOperationalModeStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOperationalModeStsChange.result);
    }

    @Test
    void test_getPdlPosActual_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getPdlPosActual_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePdlPosActual_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPdlPosActual_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onPdlPosActual_VDCMChange(float value) {
                onPdlPosActual_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPdlPosActual_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.PdlPosActual_VDCM, 0.0f, errno);
            manager.unregisterPdlPosActual_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPdlPosActual_VDCMChange.result);
    }

    @Test
    void test_getPowerMode() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPowerMode());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePowerMode() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPowerModeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onPowerModeChange(int value) {
                onPowerModeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPowerModeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PowerMode, 0, errno);
            manager.unregisterPowerModeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPowerModeChange.result);
    }

    @Test
    void test_getPowertrainPrplsnActv() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPowertrainPrplsnActv());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePowertrainPrplsnActv() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPowertrainPrplsnActvChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onPowertrainPrplsnActvChange(int value) {
                onPowertrainPrplsnActvChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPowertrainPrplsnActvChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PowertrainPrplsnActv, 0, errno);
            manager.unregisterPowertrainPrplsnActvChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPowertrainPrplsnActvChange.result);
    }

    @Test
    void test_getPowertrainPrplsnActv_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPowertrainPrplsnActv_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePowertrainPrplsnActv_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPowertrainPrplsnActv_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onPowertrainPrplsnActv_VDCMChange(int value) {
                onPowertrainPrplsnActv_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPowertrainPrplsnActv_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PowertrainPrplsnActv_VDCM, 0, errno);
            manager.unregisterPowertrainPrplsnActv_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPowertrainPrplsnActv_VDCMChange.result);
    }

    @Test
    void test_setProgram_Single_TPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetProgram_Single_TPMFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setProgram_Single_TPM(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Program_Single_TPM);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getR_DiscTemp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getR_DiscTemp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeR_DiscTemp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onR_DiscTempChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onR_DiscTempChange(int value) {
                onR_DiscTempChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerR_DiscTempChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.R_DiscTemp, 0.0f, errno);
            manager.unregisterR_DiscTempChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onR_DiscTempChange.result);
    }

    @Test
    void test_getRAD_FAN1_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRAD_FAN1_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRAD_FAN1_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRAD_FAN1_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onRAD_FAN1_STATChange(int value) {
                onRAD_FAN1_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRAD_FAN1_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.RAD_FAN1_STAT, 0.0f, errno);
            manager.unregisterRAD_FAN1_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRAD_FAN1_STATChange.result);
    }

    @Test
    void test_getREF_VEH_SPEED() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getREF_VEH_SPEED());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeREF_VEH_SPEED() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onREF_VEH_SPEEDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onREF_VEH_SPEEDChange(float value) {
                onREF_VEH_SPEEDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerREF_VEH_SPEEDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.REF_VEH_SPEED, 0.0f, errno);
            manager.unregisterREF_VEH_SPEEDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onREF_VEH_SPEEDChange.result);
    }

    @Test
    void test_getRemoteStart() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRemoteStart());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRemoteStart() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRemoteStartChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onRemoteStartChange(int value) {
                onRemoteStartChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRemoteStartChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RemoteStart, 0, errno);
            manager.unregisterRemoteStartChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRemoteStartChange.result);
    }

    @Test
    void test_getRemSt_Inhibit() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRemSt_Inhibit());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRemSt_Inhibit() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRemSt_InhibitChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onRemSt_InhibitChange(int value) {
                onRemSt_InhibitChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRemSt_InhibitChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RemSt_Inhibit, 0, errno);
            manager.unregisterRemSt_InhibitChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRemSt_InhibitChange.result);
    }

    @Test
    void test_setRoof_Elec_ButtonSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetRoof_Elec_ButtonStsFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setRoof_Elec_ButtonSts(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Roof_Elec_ButtonSts);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setSelectedTPMTrailer_Number() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetSelectedTPMTrailer_NumberFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSelectedTPMTrailer_Number(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.SelectedTPMTrailer_Number);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getShiftInProgress() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getShiftInProgress());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeShiftInProgress() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onShiftInProgressChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onShiftInProgressChange(int value) {
                onShiftInProgressChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerShiftInProgressChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ShiftInProgress, 0, errno);
            manager.unregisterShiftInProgressChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onShiftInProgressChange.result);
    }

    @Test
    void test_getShiftLeverPosition_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getShiftLeverPosition_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeShiftLeverPosition_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onShiftLeverPosition_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onShiftLeverPosition_VDCMChange(int value) {
                onShiftLeverPosition_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerShiftLeverPosition_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ShiftLeverPosition_VDCM, 0, errno);
            manager.unregisterShiftLeverPosition_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onShiftLeverPosition_VDCMChange.result);
    }

    @Test
    void test_getSpeedLimit_Value() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSpeedLimit_Value());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSpeedLimit_Value() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSpeedLimit_ValueChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSpeedLimit_ValueChange(int value) {
                onSpeedLimit_ValueChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSpeedLimit_ValueChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SpeedLimit_Value, 0.0f, errno);
            manager.unregisterSpeedLimit_ValueChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSpeedLimit_ValueChange.result);
    }

    @Test
    void test_getSpeedometer() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSpeedometer());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSpeedometer() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSpeedometerChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSpeedometerChange(float value) {
                onSpeedometerChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSpeedometerChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Speedometer, 0.0f, errno);
            manager.unregisterSpeedometerChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSpeedometerChange.result);
    }

    @Test
    void test_setStart_TPM_Programming() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetStart_TPM_ProgrammingFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setStart_TPM_Programming(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Start_TPM_Programming);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setStop_TPM_Programming() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetStop_TPM_ProgrammingFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setStop_TPM_Programming(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Stop_TPM_Programming);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getSumTorqueStatic() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSumTorqueStatic());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSumTorqueStatic() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSumTorqueStaticChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSumTorqueStaticChange(int value) {
                onSumTorqueStaticChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSumTorqueStaticChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SumTorqueStatic, 0.0f, errno);
            manager.unregisterSumTorqueStaticChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSumTorqueStaticChange.result);
    }

    @Test
    void test_getSumTorqueStatic_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSumTorqueStatic_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSumTorqueStatic_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSumTorqueStatic_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSumTorqueStatic_VDCMChange(int value) {
                onSumTorqueStatic_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSumTorqueStatic_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SumTorqueStatic_VDCM, 0.0f, errno);
            manager.unregisterSumTorqueStatic_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSumTorqueStatic_VDCMChange.result);
    }

    @Test
    void test_getSwayBar_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSwayBar_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSwayBar_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSwayBar_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSwayBar_StsChange(int value) {
                onSwayBar_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSwayBar_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SwayBar_Sts, 0.0f, errno);
            manager.unregisterSwayBar_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSwayBar_StsChange.result);
    }

    @Test
    void test_getSwayBarEVICDisplay() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSwayBarEVICDisplay());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSwayBarEVICDisplay() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSwayBarEVICDisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSwayBarEVICDisplayChange(int value) {
                onSwayBarEVICDisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSwayBarEVICDisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SwayBarEVICDisplay, 0.0f, errno);
            manager.unregisterSwayBarEVICDisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSwayBarEVICDisplayChange.result);
    }

    @Test
    void test_getTargetGear_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTargetGear_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTargetGear_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTargetGear_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTargetGear_VDCMChange(int value) {
                onTargetGear_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTargetGear_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TargetGear_VDCM, 0, errno);
            manager.unregisterTargetGear_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTargetGear_VDCMChange.result);
    }

    @Test
    void test_getTerrainModeStat_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTerrainModeStat_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTerrainModeStat_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTerrainModeStat_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTerrainModeStat_VDCMChange(int value) {
                onTerrainModeStat_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTerrainModeStat_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TerrainModeStat_VDCM, 0, errno);
            manager.unregisterTerrainModeStat_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTerrainModeStat_VDCMChange.result);
    }

    @Test
    void test_getTonneauFailSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTonneauFailSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTonneauFailSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTonneauFailStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTonneauFailStsChange(int value) {
                onTonneauFailStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTonneauFailStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TonneauFailSts, 0, errno);
            manager.unregisterTonneauFailStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTonneauFailStsChange.result);
    }

    @Test
    void test_getTonneauSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTonneauSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTonneauSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTonneauStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTonneauStsChange(int value) {
                onTonneauStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTonneauStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TonneauSts, 0, errno);
            manager.unregisterTonneauStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTonneauStsChange.result);
    }

    @Test
    void test_getTPMActivitySts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTPMActivitySts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTPMActivitySts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTPMActivityStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTPMActivityStsChange(int value) {
                onTPMActivityStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTPMActivityStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TPMActivitySts, 0, errno);
            manager.unregisterTPMActivityStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTPMActivityStsChange.result);
    }

    @Test
    void test_getTrailerLightCheck() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailerLightCheck());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerLightCheck() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerLightCheckChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTrailerLightCheckChange(int value) {
                onTrailerLightCheckChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerLightCheckChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrailerLightCheck, 0, errno);
            manager.unregisterTrailerLightCheckChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerLightCheckChange.result);
    }

    @Test
    void test_getTransmissionWarnings_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTransmissionWarnings_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTransmissionWarnings_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTransmissionWarnings_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTransmissionWarnings_VDCMChange(int value) {
                onTransmissionWarnings_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTransmissionWarnings_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TransmissionWarnings_VDCM, 0, errno);
            manager.unregisterTransmissionWarnings_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTransmissionWarnings_VDCMChange.result);
    }

    @Test
    void test_getTrlrLgtChkSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrlrLgtChkSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlrLgtChkSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlrLgtChkStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTrlrLgtChkStsChange(int value) {
                onTrlrLgtChkStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlrLgtChkStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrlrLgtChkSts, 0, errno);
            manager.unregisterTrlrLgtChkStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlrLgtChkStsChange.result);
    }

    @Test
    void test_setTrlTPMSetPress() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onSetTrlTPMSetPressFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setTrlTPMSetPress(0.0f, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.TrlTPMSetPress);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getTSCActive() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTSCActive());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTSCActive() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTSCActiveChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTSCActiveChange(int value) {
                onTSCActiveChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTSCActiveChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TSCActive, 0, errno);
            manager.unregisterTSCActiveChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTSCActiveChange.result);
    }

    @Test
    void test_getTX_FAULT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTX_FAULT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTX_FAULT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTX_FAULTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTX_FAULTChange(int value) {
                onTX_FAULTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTX_FAULTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TX_FAULT, 0, errno);
            manager.unregisterTX_FAULTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTX_FAULTChange.result);
    }

    @Test
    void test_getTX_TEMP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTX_TEMP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTX_TEMP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTX_TEMPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onTX_TEMPChange(int value) {
                onTX_TEMPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTX_TEMPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TX_TEMP, 0.0f, errno);
            manager.unregisterTX_TEMPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTX_TEMPChange.result);
    }

    @Test
    void test_getVehSpd_MPH() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVehSpd_MPH());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVehSpd_MPH() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVehSpd_MPHChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onVehSpd_MPHChange(int value) {
                onVehSpd_MPHChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVehSpd_MPHChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VehSpd_MPH, 0, errno);
            manager.unregisterVehSpd_MPHChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVehSpd_MPHChange.result);
    }

    @Test
    void test_getWakeRsn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWakeRsn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWakeRsn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWakeRsnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onWakeRsnChange(int value) {
                onWakeRsnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWakeRsnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WakeRsn, 0, errno);
            manager.unregisterWakeRsnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWakeRsnChange.result);
    }

    @Test
    void test_getWindshield_Fluid_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWindshield_Fluid_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWindshield_Fluid_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWindshield_Fluid_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onWindshield_Fluid_StatChange(int value) {
                onWindshield_Fluid_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWindshield_Fluid_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Windshield_Fluid_Stat, 0, errno);
            manager.unregisterWindshield_Fluid_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWindshield_Fluid_StatChange.result);
    }

    @Test
    void test_getWirelessPadSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWirelessPadSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWirelessPadSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWirelessPadStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onWirelessPadStsChange(int value) {
                onWirelessPadStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWirelessPadStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WirelessPadSts, 0, errno);
            manager.unregisterWirelessPadStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWirelessPadStsChange.result);
    }

    @Test
    void test_getWtrFuelIndLmp_On_Rq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWtrFuelIndLmp_On_Rq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWtrFuelIndLmp_On_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWtrFuelIndLmp_On_RqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleStatusManager.FcaIVehicleStatusManagerCallback cb = new IVehicleStatusManager.FcaIVehicleStatusManagerCallback() {
            @Override
            public void onWtrFuelIndLmp_On_RqChange(int value) {
                onWtrFuelIndLmp_On_RqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleStatusManager manager = new VehicleStatusManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWtrFuelIndLmp_On_RqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WtrFuelIndLmp_On_Rq, 0, errno);
            manager.unregisterWtrFuelIndLmp_On_RqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWtrFuelIndLmp_On_RqChange.result);
    }

}

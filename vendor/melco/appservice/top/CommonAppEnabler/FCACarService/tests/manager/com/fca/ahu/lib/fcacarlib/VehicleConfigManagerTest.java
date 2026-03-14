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
import com.fca.uconnect.managers.IVehicleConfigManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleConfigManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getAcustic_Configuration() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAcustic_Configuration());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAcustic_Configuration() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAcustic_ConfigurationChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onAcustic_ConfigurationChange(int value) {
                onAcustic_ConfigurationChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAcustic_ConfigurationChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Acustic_Configuration, 0, errno);
            manager.unregisterAcustic_ConfigurationChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAcustic_ConfigurationChange.result);
    }

    @Test
    void test_getADC_DrvMd_CfgSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getADC_DrvMd_CfgSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeADC_DrvMd_CfgSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onADC_DrvMd_CfgStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onADC_DrvMd_CfgStsChange(int value) {
                onADC_DrvMd_CfgStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerADC_DrvMd_CfgStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ADC_DrvMd_CfgSts, 0, errno);
            manager.unregisterADC_DrvMd_CfgStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onADC_DrvMd_CfgStsChange.result);
    }

    @Test
    void test_getAntinclination_Sensor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAntinclination_Sensor());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAntinclination_Sensor() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAntinclination_SensorChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onAntinclination_SensorChange(int value) {
                onAntinclination_SensorChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAntinclination_SensorChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Antinclination_Sensor, 0, errno);
            manager.unregisterAntinclination_SensorChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAntinclination_SensorChange.result);
    }

    @Test
    void test_getAutoshow_Off_Rd() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAutoshow_Off_Rd());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAutoshow_Off_Rd() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAutoshow_Off_RdChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onAutoshow_Off_RdChange(int value) {
                onAutoshow_Off_RdChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAutoshow_Off_RdChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Autoshow_Off_Rd, 0, errno);
            manager.unregisterAutoshow_Off_RdChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAutoshow_Off_RdChange.result);
    }

    @Test
    void test_getBrake_System_Families() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBrake_System_Families());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBrake_System_Families() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBrake_System_FamiliesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onBrake_System_FamiliesChange(int value) {
                onBrake_System_FamiliesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBrake_System_FamiliesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Brake_System_Families, 0, errno);
            manager.unregisterBrake_System_FamiliesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBrake_System_FamiliesChange.result);
    }

    @Test
    void test_getCar_Shape_Configuration() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCar_Shape_Configuration());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCar_Shape_Configuration() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCar_Shape_ConfigurationChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onCar_Shape_ConfigurationChange(int value) {
                onCar_Shape_ConfigurationChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCar_Shape_ConfigurationChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Car_Shape_Configuration, 0, errno);
            manager.unregisterCar_Shape_ConfigurationChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCar_Shape_ConfigurationChange.result);
    }

    @Test
    void test_getCluster_display_type() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCluster_display_type());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCluster_display_type() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCluster_display_typeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onCluster_display_typeChange(int value) {
                onCluster_display_typeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCluster_display_typeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Cluster_display_type, 0, errno);
            manager.unregisterCluster_display_typeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCluster_display_typeChange.result);
    }

    @Test
    void test_getConnected_Services_Presence() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getConnected_Services_Presence());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeConnected_Services_Presence() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onConnected_Services_PresenceChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onConnected_Services_PresenceChange(int value) {
                onConnected_Services_PresenceChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerConnected_Services_PresenceChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Connected_Services_Presence, 0, errno);
            manager.unregisterConnected_Services_PresenceChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onConnected_Services_PresenceChange.result);
    }

    @Test
    void test_getDamping_Tuning_Set() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDamping_Tuning_Set());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDamping_Tuning_Set() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDamping_Tuning_SetChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onDamping_Tuning_SetChange(int value) {
                onDamping_Tuning_SetChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDamping_Tuning_SetChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Damping_Tuning_Set, 0, errno);
            manager.unregisterDamping_Tuning_SetChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDamping_Tuning_SetChange.result);
    }

    @Test
    void test_getEC_AudTel3B() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEC_AudTel3B());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEC_AudTel3B() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEC_AudTel3BChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onEC_AudTel3BChange(long value) {
                onEC_AudTel3BChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEC_AudTel3BChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onLongChange(CAEStatic.EC_AudTel3B, 0, errno);
            manager.unregisterEC_AudTel3BChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEC_AudTel3BChange.result);
    }

    @Test
    void test_getEC_Cluster1A() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEC_Cluster1A());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEC_Cluster1A() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEC_Cluster1AChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onEC_Cluster1AChange(int value) {
                onEC_Cluster1AChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEC_Cluster1AChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EC_Cluster1A, 0, errno);
            manager.unregisterEC_Cluster1AChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEC_Cluster1AChange.result);
    }

    @Test
    void test_getEcall_Button_Config() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getEcall_Button_Config());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEcall_Button_Config() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEcall_Button_ConfigChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onEcall_Button_ConfigChange(float value) {
                onEcall_Button_ConfigChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEcall_Button_ConfigChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Ecall_Button_Config, 0, errno);
            manager.unregisterEcall_Button_ConfigChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEcall_Button_ConfigChange.result);
    }

    @Test
    void test_getEngDrvMdStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngDrvMdStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngDrvMdStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngDrvMdStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onEngDrvMdStatChange(int value) {
                onEngDrvMdStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngDrvMdStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngDrvMdStat, 0, errno);
            manager.unregisterEngDrvMdStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngDrvMdStatChange.result);
    }

    @Test
    void test_getEngine_Torque_MAX() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngine_Torque_MAX());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngine_Torque_MAX() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngine_Torque_MAXChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onEngine_Torque_MAXChange(int value) {
                onEngine_Torque_MAXChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngine_Torque_MAXChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Engine_Torque_MAX, 0.0f, errno);
            manager.unregisterEngine_Torque_MAXChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngine_Torque_MAXChange.result);
    }

    @Test
    void test_getEPS_Configuration_Families() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEPS_Configuration_Families());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEPS_Configuration_Families() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEPS_Configuration_FamiliesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onEPS_Configuration_FamiliesChange(int value) {
                onEPS_Configuration_FamiliesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEPS_Configuration_FamiliesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EPS_Configuration_Families, 0, errno);
            manager.unregisterEPS_Configuration_FamiliesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEPS_Configuration_FamiliesChange.result);
    }

    @Test
    void test_getEPS_DrvMd_CfgSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEPS_DrvMd_CfgSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEPS_DrvMd_CfgSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEPS_DrvMd_CfgStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onEPS_DrvMd_CfgStsChange(int value) {
                onEPS_DrvMd_CfgStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEPS_DrvMd_CfgStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EPS_DrvMd_CfgSts, 0, errno);
            manager.unregisterEPS_DrvMd_CfgStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEPS_DrvMd_CfgStsChange.result);
    }

    @Test
    void test_getESC_DrvMd_CfgSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getESC_DrvMd_CfgSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeESC_DrvMd_CfgSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onESC_DrvMd_CfgStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onESC_DrvMd_CfgStsChange(int value) {
                onESC_DrvMd_CfgStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerESC_DrvMd_CfgStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ESC_DrvMd_CfgSts, 0, errno);
            manager.unregisterESC_DrvMd_CfgStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onESC_DrvMd_CfgStsChange.result);
    }

    @Test
    void test_getETCM_Present() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getETCM_Present());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeETCM_Present() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onETCM_PresentChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onETCM_PresentChange(int value) {
                onETCM_PresentChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerETCM_PresentChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ETCM_Present, 0, errno);
            manager.unregisterETCM_PresentChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onETCM_PresentChange.result);
    }

    @Test
    void test_getForward_Facing_Camera() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getForward_Facing_Camera());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeForward_Facing_Camera() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onForward_Facing_CameraChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onForward_Facing_CameraChange(int value) {
                onForward_Facing_CameraChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerForward_Facing_CameraChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Forward_Facing_Camera, 0, errno);
            manager.unregisterForward_Facing_CameraChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onForward_Facing_CameraChange.result);
    }

    @Test
    void test_getFPDM_Present() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFPDM_Present());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFPDM_Present() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFPDM_PresentChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onFPDM_PresentChange(int value) {
                onFPDM_PresentChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFPDM_PresentChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FPDM_Present, 0, errno);
            manager.unregisterFPDM_PresentChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFPDM_PresentChange.result);
    }

    @Test
    void test_getGear_Box_Type() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGear_Box_Type());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGear_Box_Type() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGear_Box_TypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onGear_Box_TypeChange(int value) {
                onGear_Box_TypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGear_Box_TypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Gear_Box_Type, 0, errno);
            manager.unregisterGear_Box_TypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGear_Box_TypeChange.result);
    }

    @Test
    void test_getHP_DrvMd_CfgSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHP_DrvMd_CfgSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHP_DrvMd_CfgSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHP_DrvMd_CfgStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onHP_DrvMd_CfgStsChange(int value) {
                onHP_DrvMd_CfgStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHP_DrvMd_CfgStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HP_DrvMd_CfgSts, 0, errno);
            manager.unregisterHP_DrvMd_CfgStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHP_DrvMd_CfgStsChange.result);
    }

    @Test
    void test_getHV_Battery_Pack() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHV_Battery_Pack());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHV_Battery_Pack() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHV_Battery_PackChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onHV_Battery_PackChange(int value) {
                onHV_Battery_PackChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHV_Battery_PackChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HV_Battery_Pack, 0, errno);
            manager.unregisterHV_Battery_PackChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHV_Battery_PackChange.result);
    }

    @Test
    void test_getModel_Equipement() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getModel_Equipement());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeModel_Equipement() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onModel_EquipementChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onModel_EquipementChange(int value) {
                onModel_EquipementChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerModel_EquipementChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Model_Equipement, 0, errno);
            manager.unregisterModel_EquipementChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onModel_EquipementChange.result);
    }

    @Test
    void test_getNetCfg_VRM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNetCfg_VRM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNetCfg_VRM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNetCfg_VRMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onNetCfg_VRMChange(int value) {
                onNetCfg_VRMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNetCfg_VRMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.NetCfg_VRM, 0, errno);
            manager.unregisterNetCfg_VRMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNetCfg_VRMChange.result);
    }

    @Test
    void test_getPaddles_DrvMd_CfgSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPaddles_DrvMd_CfgSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePaddles_DrvMd_CfgSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPaddles_DrvMd_CfgStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onPaddles_DrvMd_CfgStsChange(int value) {
                onPaddles_DrvMd_CfgStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPaddles_DrvMd_CfgStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Paddles_DrvMd_CfgSts, 0, errno);
            manager.unregisterPaddles_DrvMd_CfgStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPaddles_DrvMd_CfgStsChange.result);
    }

    @Test
    void test_getPower_Top_Control_Module() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPower_Top_Control_Module());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePower_Top_Control_Module() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPower_Top_Control_ModuleChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onPower_Top_Control_ModuleChange(int value) {
                onPower_Top_Control_ModuleChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPower_Top_Control_ModuleChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Power_Top_Control_Module, 0, errno);
            manager.unregisterPower_Top_Control_ModuleChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPower_Top_Control_ModuleChange.result);
    }

    @Test
    void test_getPS_SysType() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPS_SysType());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePS_SysType() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPS_SysTypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onPS_SysTypeChange(int value) {
                onPS_SysTypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPS_SysTypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PS_SysType, 0, errno);
            manager.unregisterPS_SysTypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPS_SysTypeChange.result);
    }

    @Test
    void test_getRRM_VP_LEVEL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRRM_VP_LEVEL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRRM_VP_LEVEL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRRM_VP_LEVELChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onRRM_VP_LEVELChange(int value) {
                onRRM_VP_LEVELChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRRM_VP_LEVELChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RRM_VP_LEVEL, 0, errno);
            manager.unregisterRRM_VP_LEVELChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRRM_VP_LEVELChange.result);
    }

    @Test
    void test_getSelec_Speed_Control_Feature() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSelec_Speed_Control_Feature());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSelec_Speed_Control_Feature() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSelec_Speed_Control_FeatureChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onSelec_Speed_Control_FeatureChange(int value) {
                onSelec_Speed_Control_FeatureChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSelec_Speed_Control_FeatureChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Selec_Speed_Control_Feature, 0, errno);
            manager.unregisterSelec_Speed_Control_FeatureChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSelec_Speed_Control_FeatureChange.result);
    }

    @Test
    void test_getSelector_Logic() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSelector_Logic());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSelector_Logic() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSelector_LogicChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onSelector_LogicChange(int value) {
                onSelector_LogicChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSelector_LogicChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Selector_Logic, 0, errno);
            manager.unregisterSelector_LogicChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSelector_LogicChange.result);
    }

    @Test
    void test_getSteering_Ratio_Rack_Pinion_Type() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSteering_Ratio_Rack_Pinion_Type());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSteering_Ratio_Rack_Pinion_Type() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSteering_Ratio_Rack_Pinion_TypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onSteering_Ratio_Rack_Pinion_TypeChange(int value) {
                onSteering_Ratio_Rack_Pinion_TypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSteering_Ratio_Rack_Pinion_TypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Steering_Ratio_Rack_Pinion_Type, 0, errno);
            manager.unregisterSteering_Ratio_Rack_Pinion_TypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSteering_Ratio_Rack_Pinion_TypeChange.result);
    }

    @Test
    void test_getStop_And_Start() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getStop_And_Start());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeStop_And_Start() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onStop_And_StartChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onStop_And_StartChange(int value) {
                onStop_And_StartChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerStop_And_StartChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Stop_And_Start, 0, errno);
            manager.unregisterStop_And_StartChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onStop_And_StartChange.result);
    }

    @Test
    void test_getTerAWD_DrvMd_CfgSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTerAWD_DrvMd_CfgSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTerAWD_DrvMd_CfgSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTerAWD_DrvMd_CfgStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onTerAWD_DrvMd_CfgStsChange(int value) {
                onTerAWD_DrvMd_CfgStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTerAWD_DrvMd_CfgStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TerAWD_DrvMd_CfgSts, 0, errno);
            manager.unregisterTerAWD_DrvMd_CfgStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTerAWD_DrvMd_CfgStsChange.result);
    }

    @Test
    void test_getTrans_DrvMd_CfgSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrans_DrvMd_CfgSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrans_DrvMd_CfgSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrans_DrvMd_CfgStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onTrans_DrvMd_CfgStsChange(int value) {
                onTrans_DrvMd_CfgStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrans_DrvMd_CfgStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Trans_DrvMd_CfgSts, 0, errno);
            manager.unregisterTrans_DrvMd_CfgStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrans_DrvMd_CfgStsChange.result);
    }

    @Test
    void test_getVC_ABSM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ABSM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ABSM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ABSMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ABSMChange(int value) {
                onVC_ABSMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ABSMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ABSM, 0, errno);
            manager.unregisterVC_ABSMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ABSMChange.result);
    }

    @Test
    void test_getVC_AC_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AC_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AC_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AC_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AC_PrsntChange(int value) {
                onVC_AC_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AC_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AC_Prsnt, 0, errno);
            manager.unregisterVC_AC_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AC_PrsntChange.result);
    }

    @Test
    void test_getVC_ACC_DLY_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ACC_DLY_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ACC_DLY_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ACC_DLY_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ACC_DLY_CSOChange(int value) {
                onVC_ACC_DLY_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ACC_DLY_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ACC_DLY_CSO, 0, errno);
            manager.unregisterVC_ACC_DLY_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ACC_DLY_CSOChange.result);
    }

    @Test
    void test_getVC_ACC_Type() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ACC_Type());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ACC_Type() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ACC_TypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ACC_TypeChange(int value) {
                onVC_ACC_TypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ACC_TypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ACC_Type, 0, errno);
            manager.unregisterVC_ACC_TypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ACC_TypeChange.result);
    }

    @Test
    void test_getVC_ADJ_PDL_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ADJ_PDL_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ADJ_PDL_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ADJ_PDL_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ADJ_PDL_PRSNTChange(int value) {
                onVC_ADJ_PDL_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ADJ_PDL_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ADJ_PDL_PRSNT, 0, errno);
            manager.unregisterVC_ADJ_PDL_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ADJ_PDL_PRSNTChange.result);
    }

    @Test
    void test_getVC_ADR_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ADR_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ADR_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ADR_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ADR_PRSNTChange(int value) {
                onVC_ADR_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ADR_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ADR_PRSNT, 0, errno);
            manager.unregisterVC_ADR_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ADR_PRSNTChange.result);
    }

    @Test
    void test_getVC_AFLS_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AFLS_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AFLS_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AFLS_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AFLS_CSOChange(int value) {
                onVC_AFLS_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AFLS_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AFLS_CSO, 0, errno);
            manager.unregisterVC_AFLS_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AFLS_CSOChange.result);
    }

    @Test
    void test_getVC_AIRBAG_ON_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AIRBAG_ON_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AIRBAG_ON_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AIRBAG_ON_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AIRBAG_ON_CSOChange(int value) {
                onVC_AIRBAG_ON_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AIRBAG_ON_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AIRBAG_ON_CSO, 0, errno);
            manager.unregisterVC_AIRBAG_ON_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AIRBAG_ON_CSOChange.result);
    }

    @Test
    void test_getVC_AMB_DMR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AMB_DMR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AMB_DMR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AMB_DMR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AMB_DMR_CSOChange(int value) {
                onVC_AMB_DMR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AMB_DMR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AMB_DMR_CSO, 0, errno);
            manager.unregisterVC_AMB_DMR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AMB_DMR_CSOChange.result);
    }

    @Test
    void test_getVC_AmbLtgPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AmbLtgPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AmbLtgPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AmbLtgPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AmbLtgPrsntChange(int value) {
                onVC_AmbLtgPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AmbLtgPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AmbLtgPrsnt, 0, errno);
            manager.unregisterVC_AmbLtgPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AmbLtgPrsntChange.result);
    }

    @Test
    void test_getVC_AmbTempLct() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AmbTempLct());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AmbTempLct() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AmbTempLctChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AmbTempLctChange(int value) {
                onVC_AmbTempLctChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AmbTempLctChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AmbTempLct, 0, errno);
            manager.unregisterVC_AmbTempLctChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AmbTempLctChange.result);
    }

    @Test
    void test_getVC_AnlgDrSnsr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AnlgDrSnsr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AnlgDrSnsr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AnlgDrSnsrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AnlgDrSnsrChange(int value) {
                onVC_AnlgDrSnsrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AnlgDrSnsrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AnlgDrSnsr, 0, errno);
            manager.unregisterVC_AnlgDrSnsrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AnlgDrSnsrChange.result);
    }

    @Test
    void test_getVC_AQS_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AQS_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AQS_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AQS_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AQS_PrsntChange(int value) {
                onVC_AQS_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AQS_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AQS_Prsnt, 0, errno);
            manager.unregisterVC_AQS_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AQS_PrsntChange.result);
    }

    @Test
    void test_getVC_ARC_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ARC_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ARC_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ARC_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ARC_PRSNTChange(int value) {
                onVC_ARC_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ARC_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ARC_PRSNT, 0, errno);
            manager.unregisterVC_ARC_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ARC_PRSNTChange.result);
    }

    @Test
    void test_getVC_AS_ERS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AS_ERS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AS_ERS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AS_ERSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AS_ERSChange(int value) {
                onVC_AS_ERSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AS_ERSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AS_ERS, 0, errno);
            manager.unregisterVC_AS_ERSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AS_ERSChange.result);
    }

    @Test
    void test_getVC_ASCM_TJ_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ASCM_TJ_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ASCM_TJ_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ASCM_TJ_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ASCM_TJ_CSOChange(int value) {
                onVC_ASCM_TJ_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ASCM_TJ_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ASCM_TJ_CSO, 0, errno);
            manager.unregisterVC_ASCM_TJ_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ASCM_TJ_CSOChange.result);
    }

    @Test
    void test_getVC_ASCM_WRN_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ASCM_WRN_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ASCM_WRN_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ASCM_WRN_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ASCM_WRN_CSOChange(int value) {
                onVC_ASCM_WRN_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ASCM_WRN_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ASCM_WRN_CSO, 0, errno);
            manager.unregisterVC_ASCM_WRN_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ASCM_WRN_CSOChange.result);
    }

    @Test
    void test_getVC_AUTO_AERO_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AUTO_AERO_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AUTO_AERO_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AUTO_AERO_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AUTO_AERO_CSOChange(int value) {
                onVC_AUTO_AERO_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AUTO_AERO_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AUTO_AERO_CSO, 0, errno);
            manager.unregisterVC_AUTO_AERO_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AUTO_AERO_CSOChange.result);
    }

    @Test
    void test_getVC_AUTO_HB() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AUTO_HB());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AUTO_HB() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AUTO_HBChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AUTO_HBChange(int value) {
                onVC_AUTO_HBChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AUTO_HBChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AUTO_HB, 0, errno);
            manager.unregisterVC_AUTO_HBChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AUTO_HBChange.result);
    }

    @Test
    void test_getVC_AUTO_HB_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AUTO_HB_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AUTO_HB_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AUTO_HB_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AUTO_HB_CSOChange(int value) {
                onVC_AUTO_HB_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AUTO_HB_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AUTO_HB_CSO, 0, errno);
            manager.unregisterVC_AUTO_HB_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AUTO_HB_CSOChange.result);
    }

    @Test
    void test_getVC_AUTO_HL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AUTO_HL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AUTO_HL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AUTO_HLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AUTO_HLChange(int value) {
                onVC_AUTO_HLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AUTO_HLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AUTO_HL, 0, errno);
            manager.unregisterVC_AUTO_HLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AUTO_HLChange.result);
    }

    @Test
    void test_getVC_AUTO_PRK_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AUTO_PRK_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AUTO_PRK_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AUTO_PRK_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AUTO_PRK_CSOChange(int value) {
                onVC_AUTO_PRK_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AUTO_PRK_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AUTO_PRK_CSO, 0, errno);
            manager.unregisterVC_AUTO_PRK_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AUTO_PRK_CSOChange.result);
    }

    @Test
    void test_getVC_AUTO_SS_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AUTO_SS_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AUTO_SS_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AUTO_SS_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AUTO_SS_CSOChange(int value) {
                onVC_AUTO_SS_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AUTO_SS_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AUTO_SS_CSO, 0, errno);
            manager.unregisterVC_AUTO_SS_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AUTO_SS_CSOChange.result);
    }

    @Test
    void test_getVC_AutoParkPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AutoParkPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AutoParkPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AutoParkPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AutoParkPrsntChange(int value) {
                onVC_AutoParkPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AutoParkPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AutoParkPrsnt, 0, errno);
            manager.unregisterVC_AutoParkPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AutoParkPrsntChange.result);
    }

    @Test
    void test_getVC_AUX_SWS_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AUX_SWS_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AUX_SWS_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AUX_SWS_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AUX_SWS_CSOChange(int value) {
                onVC_AUX_SWS_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AUX_SWS_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AUX_SWS_CSO, 0, errno);
            manager.unregisterVC_AUX_SWS_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AUX_SWS_CSOChange.result);
    }

    @Test
    void test_getVC_AXLE_RATIO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_AXLE_RATIO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AXLE_RATIO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AXLE_RATIOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AXLE_RATIOChange(float value) {
                onVC_AXLE_RATIOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AXLE_RATIOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AXLE_RATIO, 0, errno);
            manager.unregisterVC_AXLE_RATIOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AXLE_RATIOChange.result);
    }

    @Test
    void test_getVC_AxleLockerPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_AxleLockerPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_AxleLockerPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_AxleLockerPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_AxleLockerPrsntChange(int value) {
                onVC_AxleLockerPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_AxleLockerPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_AxleLockerPrsnt, 0, errno);
            manager.unregisterVC_AxleLockerPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_AxleLockerPrsntChange.result);
    }

    @Test
    void test_getVC_Base_TPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_Base_TPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Base_TPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Base_TPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Base_TPMChange(int value) {
                onVC_Base_TPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Base_TPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Base_TPM, 0, errno);
            manager.unregisterVC_Base_TPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Base_TPMChange.result);
    }

    @Test
    void test_getVC_BLIND_SPOT_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_BLIND_SPOT_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_BLIND_SPOT_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_BLIND_SPOT_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_BLIND_SPOT_CSOChange(int value) {
                onVC_BLIND_SPOT_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_BLIND_SPOT_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_BLIND_SPOT_CSO, 0, errno);
            manager.unregisterVC_BLIND_SPOT_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_BLIND_SPOT_CSOChange.result);
    }

    @Test
    void test_getVC_BODY_STYLE() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_BODY_STYLE());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_BODY_STYLE() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_BODY_STYLEChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_BODY_STYLEChange(int value) {
                onVC_BODY_STYLEChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_BODY_STYLEChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_BODY_STYLE, 0, errno);
            manager.unregisterVC_BODY_STYLEChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_BODY_STYLEChange.result);
    }

    @Test
    void test_getVC_Brake_Type() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_Brake_Type());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Brake_Type() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Brake_TypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Brake_TypeChange(int value) {
                onVC_Brake_TypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Brake_TypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Brake_Type, 0, errno);
            manager.unregisterVC_Brake_TypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Brake_TypeChange.result);
    }

    @Test
    void test_getVC_BrkTyp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_BrkTyp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_BrkTyp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_BrkTypChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_BrkTypChange(int value) {
                onVC_BrkTypChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_BrkTypChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_BrkTyp, 0, errno);
            manager.unregisterVC_BrkTypChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_BrkTypChange.result);
    }

    @Test
    void test_getVC_BSM_TRLR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_BSM_TRLR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_BSM_TRLR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_BSM_TRLR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_BSM_TRLR_CSOChange(int value) {
                onVC_BSM_TRLR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_BSM_TRLR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_BSM_TRLR_CSO, 0, errno);
            manager.unregisterVC_BSM_TRLR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_BSM_TRLR_CSOChange.result);
    }

    @Test
    void test_getVC_CAPACITY_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CAPACITY_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CAPACITY_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CAPACITY_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CAPACITY_CSOChange(int value) {
                onVC_CAPACITY_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CAPACITY_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CAPACITY_CSO, 0, errno);
            manager.unregisterVC_CAPACITY_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CAPACITY_CSOChange.result);
    }

    @Test
    void test_getVC_ChassisType() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ChassisType());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ChassisType() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ChassisTypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ChassisTypeChange(int value) {
                onVC_ChassisTypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ChassisTypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ChassisType, 0, errno);
            manager.unregisterVC_ChassisTypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ChassisTypeChange.result);
    }

    @Test
    void test_getVC_ChildDisp_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ChildDisp_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ChildDisp_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ChildDisp_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ChildDisp_PrsntChange(int value) {
                onVC_ChildDisp_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ChildDisp_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ChildDisp_Prsnt, 0, errno);
            manager.unregisterVC_ChildDisp_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ChildDisp_PrsntChange.result);
    }

    @Test
    void test_getVC_CHILLER_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CHILLER_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CHILLER_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CHILLER_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CHILLER_PRSNTChange(int value) {
                onVC_CHILLER_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CHILLER_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CHILLER_PRSNT, 0, errno);
            manager.unregisterVC_CHILLER_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CHILLER_PRSNTChange.result);
    }

    @Test
    void test_getVC_CHMCM_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CHMCM_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CHMCM_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CHMCM_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CHMCM_PrsntChange(int value) {
                onVC_CHMCM_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CHMCM_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CHMCM_Prsnt, 0, errno);
            manager.unregisterVC_CHMCM_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CHMCM_PrsntChange.result);
    }

    @Test
    void test_getVC_CHMSL_LINE_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CHMSL_LINE_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CHMSL_LINE_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CHMSL_LINE_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CHMSL_LINE_CSOChange(int value) {
                onVC_CHMSL_LINE_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CHMSL_LINE_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CHMSL_LINE_CSO, 0, errno);
            manager.unregisterVC_CHMSL_LINE_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CHMSL_LINE_CSOChange.result);
    }

    @Test
    void test_getVC_CLK_DSP_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CLK_DSP_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CLK_DSP_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CLK_DSP_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CLK_DSP_CSOChange(int value) {
                onVC_CLK_DSP_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CLK_DSP_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CLK_DSP_CSO, 0, errno);
            manager.unregisterVC_CLK_DSP_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CLK_DSP_CSOChange.result);
    }

    @Test
    void test_getVC_CMP_CAL_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CMP_CAL_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CMP_CAL_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CMP_CAL_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CMP_CAL_CSOChange(int value) {
                onVC_CMP_CAL_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CMP_CAL_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CMP_CAL_CSO, 0, errno);
            manager.unregisterVC_CMP_CAL_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CMP_CAL_CSOChange.result);
    }

    @Test
    void test_getVC_CMP_DISP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CMP_DISP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CMP_DISP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CMP_DISPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CMP_DISPChange(int value) {
                onVC_CMP_DISPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CMP_DISPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CMP_DISP, 0, errno);
            manager.unregisterVC_CMP_DISPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CMP_DISPChange.result);
    }

    @Test
    void test_getVC_CMP_VAR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CMP_VAR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CMP_VAR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CMP_VAR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CMP_VAR_CSOChange(int value) {
                onVC_CMP_VAR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CMP_VAR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CMP_VAR_CSO, 0, errno);
            manager.unregisterVC_CMP_VAR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CMP_VAR_CSOChange.result);
    }

    @Test
    void test_getVC_CMRA_GRDLNS_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CMRA_GRDLNS_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CMRA_GRDLNS_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CMRA_GRDLNS_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CMRA_GRDLNS_CSOChange(int value) {
                onVC_CMRA_GRDLNS_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CMRA_GRDLNS_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CMRA_GRDLNS_CSO, 0, errno);
            manager.unregisterVC_CMRA_GRDLNS_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CMRA_GRDLNS_CSOChange.result);
    }

    @Test
    void test_getVC_CMS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CMS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CMS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CMSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CMSChange(int value) {
                onVC_CMSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CMSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CMS, 0, errno);
            manager.unregisterVC_CMSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CMSChange.result);
    }

    @Test
    void test_getVC_CONS_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CONS_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CONS_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CONS_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CONS_CSOChange(int value) {
                onVC_CONS_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CONS_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CONS_CSO, 0, errno);
            manager.unregisterVC_CONS_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CONS_CSOChange.result);
    }

    @Test
    void test_getVC_COUNTRY() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_COUNTRY());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_COUNTRY() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_COUNTRYChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_COUNTRYChange(int value) {
                onVC_COUNTRYChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_COUNTRYChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_COUNTRY, 0, errno);
            manager.unregisterVC_COUNTRYChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_COUNTRYChange.result);
    }

    @Test
    void test_getVC_CRUISE_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_CRUISE_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_CRUISE_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_CRUISE_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_CRUISE_PRSNTChange(int value) {
                onVC_CRUISE_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_CRUISE_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_CRUISE_PRSNT, 0, errno);
            manager.unregisterVC_CRUISE_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_CRUISE_PRSNTChange.result);
    }

    @Test
    void test_getVC_DampingPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DampingPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DampingPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DampingPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DampingPrsntChange(int value) {
                onVC_DampingPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DampingPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DampingPrsnt, 0, errno);
            manager.unregisterVC_DampingPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DampingPrsntChange.result);
    }

    @Test
    void test_getVC_DCS_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DCS_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DCS_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DCS_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DCS_CSOChange(int value) {
                onVC_DCS_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DCS_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DCS_CSO, 0, errno);
            manager.unregisterVC_DCS_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DCS_CSOChange.result);
    }

    @Test
    void test_getVC_DISTANCE_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DISTANCE_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DISTANCE_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DISTANCE_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DISTANCE_CSOChange(int value) {
                onVC_DISTANCE_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DISTANCE_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DISTANCE_CSO, 0, errno);
            manager.unregisterVC_DISTANCE_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DISTANCE_CSOChange.result);
    }

    @Test
    void test_getVC_DR_LK_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DR_LK_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DR_LK_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DR_LK_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DR_LK_CSOChange(int value) {
                onVC_DR_LK_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DR_LK_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DR_LK_CSO, 0, errno);
            manager.unregisterVC_DR_LK_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DR_LK_CSOChange.result);
    }

    @Test
    void test_getVC_DR_UNLK_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DR_UNLK_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DR_UNLK_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DR_UNLK_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DR_UNLK_CSOChange(int value) {
                onVC_DR_UNLK_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DR_UNLK_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DR_UNLK_CSO, 0, errno);
            manager.unregisterVC_DR_UNLK_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DR_UNLK_CSOChange.result);
    }

    @Test
    void test_getVC_Drag_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_Drag_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Drag_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Drag_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Drag_PrsntChange(int value) {
                onVC_Drag_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Drag_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VC_Drag_Prsnt, 0.0f, errno);
            manager.unregisterVC_Drag_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Drag_PrsntChange.result);
    }

    @Test
    void test_getVC_DrAlrPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DrAlrPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DrAlrPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DrAlrPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DrAlrPrsntChange(int value) {
                onVC_DrAlrPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DrAlrPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DrAlrPrsnt, 0, errno);
            manager.unregisterVC_DrAlrPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DrAlrPrsntChange.result);
    }

    @Test
    void test_getVC_DRL_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DRL_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DRL_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DRL_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DRL_CSOChange(int value) {
                onVC_DRL_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DRL_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DRL_CSO, 0, errno);
            manager.unregisterVC_DRL_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DRL_CSOChange.result);
    }

    @Test
    void test_getVC_DRVMD_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DRVMD_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DRVMD_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DRVMD_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DRVMD_PrsntChange(int value) {
                onVC_DRVMD_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DRVMD_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DRVMD_Prsnt, 0, errno);
            manager.unregisterVC_DRVMD_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DRVMD_PrsntChange.result);
    }

    @Test
    void test_getVC_DSBL_CLK_DISP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DSBL_CLK_DISP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DSBL_CLK_DISP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DSBL_CLK_DISPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DSBL_CLK_DISPChange(int value) {
                onVC_DSBL_CLK_DISPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DSBL_CLK_DISPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DSBL_CLK_DISP, 0, errno);
            manager.unregisterVC_DSBL_CLK_DISPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DSBL_CLK_DISPChange.result);
    }

    @Test
    void test_getVC_DST_Present() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DST_Present());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DST_Present() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DST_PresentChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DST_PresentChange(int value) {
                onVC_DST_PresentChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DST_PresentChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DST_Present, 0, errno);
            manager.unregisterVC_DST_PresentChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DST_PresentChange.result);
    }

    @Test
    void test_getVC_DualFuelSens() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_DualFuelSens());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_DualFuelSens() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_DualFuelSensChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_DualFuelSensChange(int value) {
                onVC_DualFuelSensChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_DualFuelSensChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_DualFuelSens, 0, errno);
            manager.unregisterVC_DualFuelSensChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_DualFuelSensChange.result);
    }

    @Test
    void test_getVC_EASY_EXIT_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_EASY_EXIT_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_EASY_EXIT_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_EASY_EXIT_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_EASY_EXIT_CSOChange(int value) {
                onVC_EASY_EXIT_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_EASY_EXIT_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_EASY_EXIT_CSO, 0, errno);
            manager.unregisterVC_EASY_EXIT_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_EASY_EXIT_CSOChange.result);
    }

    @Test
    void test_getVC_ECO_Indicator() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ECO_Indicator());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ECO_Indicator() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ECO_IndicatorChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ECO_IndicatorChange(int value) {
                onVC_ECO_IndicatorChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ECO_IndicatorChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ECO_Indicator, 0, errno);
            manager.unregisterVC_ECO_IndicatorChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ECO_IndicatorChange.result);
    }

    @Test
    void test_getVC_ELV_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ELV_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ELV_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ELV_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ELV_PrsntChange(int value) {
                onVC_ELV_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ELV_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ELV_Prsnt, 0, errno);
            manager.unregisterVC_ELV_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ELV_PrsntChange.result);
    }

    @Test
    void test_getVC_EmodePrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_EmodePrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_EmodePrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_EmodePrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_EmodePrsntChange(int value) {
                onVC_EmodePrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_EmodePrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_EmodePrsnt, 0, errno);
            manager.unregisterVC_EmodePrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_EmodePrsntChange.result);
    }

    @Test
    void test_getVC_EngPowerDrvMd_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_EngPowerDrvMd_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_EngPowerDrvMd_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_EngPowerDrvMd_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_EngPowerDrvMd_PrsntChange(int value) {
                onVC_EngPowerDrvMd_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_EngPowerDrvMd_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_EngPowerDrvMd_Prsnt, 0, errno);
            manager.unregisterVC_EngPowerDrvMd_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_EngPowerDrvMd_PrsntChange.result);
    }

    @Test
    void test_getVC_ENTRY_EXIT_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ENTRY_EXIT_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ENTRY_EXIT_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ENTRY_EXIT_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ENTRY_EXIT_CSOChange(int value) {
                onVC_ENTRY_EXIT_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ENTRY_EXIT_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ENTRY_EXIT_CSO, 0, errno);
            manager.unregisterVC_ENTRY_EXIT_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ENTRY_EXIT_CSOChange.result);
    }

    @Test
    void test_getVC_EPB_ON_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_EPB_ON_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_EPB_ON_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_EPB_ON_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_EPB_ON_CSOChange(int value) {
                onVC_EPB_ON_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_EPB_ON_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_EPB_ON_CSO, 0, errno);
            manager.unregisterVC_EPB_ON_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_EPB_ON_CSOChange.result);
    }

    @Test
    void test_getVC_EPB_SERV_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_EPB_SERV_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_EPB_SERV_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_EPB_SERV_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_EPB_SERV_CSOChange(int value) {
                onVC_EPB_SERV_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_EPB_SERV_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_EPB_SERV_CSO, 0, errno);
            manager.unregisterVC_EPB_SERV_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_EPB_SERV_CSOChange.result);
    }

    @Test
    void test_getVC_EPS_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_EPS_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_EPS_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_EPS_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_EPS_CSOChange(int value) {
                onVC_EPS_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_EPS_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_EPS_CSO, 0, errno);
            manager.unregisterVC_EPS_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_EPS_CSOChange.result);
    }

    @Test
    void test_getVC_ESAVE_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ESAVE_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ESAVE_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ESAVE_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ESAVE_CSOChange(int value) {
                onVC_ESAVE_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ESAVE_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ESAVE_CSO, 0, errno);
            manager.unregisterVC_ESAVE_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ESAVE_CSOChange.result);
    }

    @Test
    void test_getVC_ESCDrvMd_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ESCDrvMd_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ESCDrvMd_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ESCDrvMd_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ESCDrvMd_PrsntChange(int value) {
                onVC_ESCDrvMd_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ESCDrvMd_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ESCDrvMd_Prsnt, 0, errno);
            manager.unregisterVC_ESCDrvMd_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ESCDrvMd_PrsntChange.result);
    }

    @Test
    void test_getVC_ESCL_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ESCL_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ESCL_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ESCL_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ESCL_PRSNTChange(int value) {
                onVC_ESCL_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ESCL_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ESCL_PRSNT, 0, errno);
            manager.unregisterVC_ESCL_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ESCL_PRSNTChange.result);
    }

    @Test
    void test_getVC_eShifter_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_eShifter_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_eShifter_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_eShifter_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_eShifter_PrsntChange(int value) {
                onVC_eShifter_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_eShifter_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_eShifter_Prsnt, 0, errno);
            manager.unregisterVC_eShifter_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_eShifter_PrsntChange.result);
    }

    @Test
    void test_getVC_FCW() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FCW());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FCW() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FCWChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FCWChange(int value) {
                onVC_FCWChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FCWChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FCW, 0, errno);
            manager.unregisterVC_FCWChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FCWChange.result);
    }

    @Test
    void test_getVC_FCW_BRK_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FCW_BRK_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FCW_BRK_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FCW_BRK_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FCW_BRK_CSOChange(int value) {
                onVC_FCW_BRK_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FCW_BRK_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FCW_BRK_CSO, 0, errno);
            manager.unregisterVC_FCW_BRK_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FCW_BRK_CSOChange.result);
    }

    @Test
    void test_getVC_FCW_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FCW_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FCW_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FCW_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FCW_CSOChange(int value) {
                onVC_FCW_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FCW_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FCW_CSO, 0, errno);
            manager.unregisterVC_FCW_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FCW_CSOChange.result);
    }

    @Test
    void test_getVC_FCW_SW_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FCW_SW_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FCW_SW_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FCW_SW_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FCW_SW_CSOChange(int value) {
                onVC_FCW_SW_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FCW_SW_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FCW_SW_CSO, 0, errno);
            manager.unregisterVC_FCW_SW_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FCW_SW_CSOChange.result);
    }

    @Test
    void test_getVC_FG_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FG_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FG_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FG_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FG_PRSNTChange(int value) {
                onVC_FG_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FG_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FG_PRSNT, 0, errno);
            manager.unregisterVC_FG_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FG_PRSNTChange.result);
    }

    @Test
    void test_getVC_FLSH_LMP_LK_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FLSH_LMP_LK_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FLSH_LMP_LK_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FLSH_LMP_LK_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FLSH_LMP_LK_CSOChange(int value) {
                onVC_FLSH_LMP_LK_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FLSH_LMP_LK_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FLSH_LMP_LK_CSO, 0, errno);
            manager.unregisterVC_FLSH_LMP_LK_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FLSH_LMP_LK_CSOChange.result);
    }

    @Test
    void test_getVC_FLSH_LMP_SLDR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FLSH_LMP_SLDR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FLSH_LMP_SLDR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FLSH_LMP_SLDR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FLSH_LMP_SLDR_CSOChange(int value) {
                onVC_FLSH_LMP_SLDR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FLSH_LMP_SLDR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FLSH_LMP_SLDR_CSO, 0, errno);
            manager.unregisterVC_FLSH_LMP_SLDR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FLSH_LMP_SLDR_CSOChange.result);
    }

    @Test
    void test_getVC_FOBIKsafeENBL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FOBIKsafeENBL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FOBIKsafeENBL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FOBIKsafeENBLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FOBIKsafeENBLChange(int value) {
                onVC_FOBIKsafeENBLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FOBIKsafeENBLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FOBIKsafeENBL, 0, errno);
            manager.unregisterVC_FOBIKsafeENBLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FOBIKsafeENBLChange.result);
    }

    @Test
    void test_getVC_FUEL_CAP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FUEL_CAP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FUEL_CAP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FUEL_CAPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FUEL_CAPChange(int value) {
                onVC_FUEL_CAPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FUEL_CAPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VC_FUEL_CAP, 0.0f, errno);
            manager.unregisterVC_FUEL_CAPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FUEL_CAPChange.result);
    }

    @Test
    void test_getVC_FUEL_SAV_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FUEL_SAV_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FUEL_SAV_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FUEL_SAV_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FUEL_SAV_CSOChange(int value) {
                onVC_FUEL_SAV_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FUEL_SAV_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FUEL_SAV_CSO, 0, errno);
            manager.unregisterVC_FUEL_SAV_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FUEL_SAV_CSOChange.result);
    }

    @Test
    void test_getVC_FULL_SPARE() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FULL_SPARE());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FULL_SPARE() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FULL_SPAREChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FULL_SPAREChange(int value) {
                onVC_FULL_SPAREChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FULL_SPAREChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FULL_SPARE, 0, errno);
            manager.unregisterVC_FULL_SPAREChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FULL_SPAREChange.result);
    }

    @Test
    void test_getVC_FullSpeedRange_FCW() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_FullSpeedRange_FCW());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_FullSpeedRange_FCW() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_FullSpeedRange_FCWChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_FullSpeedRange_FCWChange(int value) {
                onVC_FullSpeedRange_FCWChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_FullSpeedRange_FCWChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_FullSpeedRange_FCW, 0, errno);
            manager.unregisterVC_FullSpeedRange_FCWChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_FullSpeedRange_FCWChange.result);
    }

    @Test
    void test_getVC_Glovebox() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_Glovebox());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Glovebox() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_GloveboxChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_GloveboxChange(int value) {
                onVC_GloveboxChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_GloveboxChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Glovebox, 0, errno);
            manager.unregisterVC_GloveboxChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_GloveboxChange.result);
    }

    @Test
    void test_getVC_HANDS_FREE_LFT_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HANDS_FREE_LFT_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HANDS_FREE_LFT_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HANDS_FREE_LFT_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HANDS_FREE_LFT_CSOChange(int value) {
                onVC_HANDS_FREE_LFT_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HANDS_FREE_LFT_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HANDS_FREE_LFT_CSO, 0, errno);
            manager.unregisterVC_HANDS_FREE_LFT_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HANDS_FREE_LFT_CSOChange.result);
    }

    @Test
    void test_getVC_HANDS_FREE_SLDR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HANDS_FREE_SLDR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HANDS_FREE_SLDR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HANDS_FREE_SLDR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HANDS_FREE_SLDR_CSOChange(int value) {
                onVC_HANDS_FREE_SLDR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HANDS_FREE_SLDR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HANDS_FREE_SLDR_CSO, 0, errno);
            manager.unregisterVC_HANDS_FREE_SLDR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HANDS_FREE_SLDR_CSOChange.result);
    }

    @Test
    void test_getVC_HDC_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HDC_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HDC_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HDC_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HDC_PrsntChange(int value) {
                onVC_HDC_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HDC_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HDC_Prsnt, 0, errno);
            manager.unregisterVC_HDC_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HDC_PrsntChange.result);
    }

    @Test
    void test_getVC_HdRstPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HdRstPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HdRstPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HdRstPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HdRstPrsntChange(int value) {
                onVC_HdRstPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HdRstPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HdRstPrsnt, 0, errno);
            manager.unregisterVC_HdRstPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HdRstPrsntChange.result);
    }

    @Test
    void test_getVC_HID_HL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HID_HL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HID_HL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HID_HLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HID_HLChange(int value) {
                onVC_HID_HLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HID_HLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HID_HL, 0, errno);
            manager.unregisterVC_HID_HLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HID_HLChange.result);
    }

    @Test
    void test_getVC_HL_DRP_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HL_DRP_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HL_DRP_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HL_DRP_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HL_DRP_CSOChange(int value) {
                onVC_HL_DRP_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HL_DRP_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HL_DRP_CSO, 0, errno);
            manager.unregisterVC_HL_DRP_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HL_DRP_CSOChange.result);
    }

    @Test
    void test_getVC_HL_OFF_DLY_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HL_OFF_DLY_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HL_OFF_DLY_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HL_OFF_DLY_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HL_OFF_DLY_CSOChange(int value) {
                onVC_HL_OFF_DLY_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HL_OFF_DLY_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HL_OFF_DLY_CSO, 0, errno);
            manager.unregisterVC_HL_OFF_DLY_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HL_OFF_DLY_CSOChange.result);
    }

    @Test
    void test_getVC_HL_WPR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HL_WPR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HL_WPR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HL_WPR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HL_WPR_CSOChange(int value) {
                onVC_HL_WPR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HL_WPR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HL_WPR_CSO, 0, errno);
            manager.unregisterVC_HL_WPR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HL_WPR_CSOChange.result);
    }

    @Test
    void test_getVC_HOLD_N_GO_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HOLD_N_GO_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HOLD_N_GO_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HOLD_N_GO_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HOLD_N_GO_CSOChange(int value) {
                onVC_HOLD_N_GO_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HOLD_N_GO_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HOLD_N_GO_CSO, 0, errno);
            manager.unregisterVC_HOLD_N_GO_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HOLD_N_GO_CSOChange.result);
    }

    @Test
    void test_getVC_HRN_RMT_LK_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HRN_RMT_LK_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HRN_RMT_LK_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HRN_RMT_LK_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HRN_RMT_LK_CSOChange(int value) {
                onVC_HRN_RMT_LK_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HRN_RMT_LK_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HRN_RMT_LK_CSO, 0, errno);
            manager.unregisterVC_HRN_RMT_LK_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HRN_RMT_LK_CSOChange.result);
    }

    @Test
    void test_getVC_HRN_RMT_LWR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HRN_RMT_LWR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HRN_RMT_LWR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HRN_RMT_LWR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HRN_RMT_LWR_CSOChange(int value) {
                onVC_HRN_RMT_LWR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HRN_RMT_LWR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HRN_RMT_LWR_CSO, 0, errno);
            manager.unregisterVC_HRN_RMT_LWR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HRN_RMT_LWR_CSOChange.result);
    }

    @Test
    void test_getVC_HRN_RMT_ST_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HRN_RMT_ST_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HRN_RMT_ST_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HRN_RMT_ST_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HRN_RMT_ST_CSOChange(int value) {
                onVC_HRN_RMT_ST_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HRN_RMT_ST_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HRN_RMT_ST_CSO, 0, errno);
            manager.unregisterVC_HRN_RMT_ST_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HRN_RMT_ST_CSOChange.result);
    }

    @Test
    void test_getVC_HSA_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HSA_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HSA_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HSA_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HSA_CSOChange(int value) {
                onVC_HSA_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HSA_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HSA_CSO, 0, errno);
            manager.unregisterVC_HSA_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HSA_CSOChange.result);
    }

    @Test
    void test_getVC_HVAC_Config() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HVAC_Config());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HVAC_Config() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HVAC_ConfigChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HVAC_ConfigChange(int value) {
                onVC_HVAC_ConfigChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HVAC_ConfigChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HVAC_Config, 0, errno);
            manager.unregisterVC_HVAC_ConfigChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HVAC_ConfigChange.result);
    }

    @Test
    void test_getVC_HybridType() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_HybridType());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_HybridType() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_HybridTypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_HybridTypeChange(int value) {
                onVC_HybridTypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_HybridTypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_HybridType, 0, errno);
            manager.unregisterVC_HybridTypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_HybridTypeChange.result);
    }

    @Test
    void test_getVC_ILL_APPRCH_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ILL_APPRCH_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ILL_APPRCH_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ILL_APPRCH_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ILL_APPRCH_CSOChange(int value) {
                onVC_ILL_APPRCH_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ILL_APPRCH_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ILL_APPRCH_CSO, 0, errno);
            manager.unregisterVC_ILL_APPRCH_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ILL_APPRCH_CSOChange.result);
    }

    @Test
    void test_getVC_IntEC_MIRR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_IntEC_MIRR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_IntEC_MIRR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_IntEC_MIRRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_IntEC_MIRRChange(int value) {
                onVC_IntEC_MIRRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_IntEC_MIRRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_IntEC_MIRR, 0, errno);
            manager.unregisterVC_IntEC_MIRRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_IntEC_MIRRChange.result);
    }

    @Test
    void test_getVC_KG_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_KG_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_KG_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_KG_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_KG_PrsntChange(int value) {
                onVC_KG_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_KG_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_KG_Prsnt, 0, errno);
            manager.unregisterVC_KG_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_KG_PrsntChange.result);
    }

    @Test
    void test_getVC_LDW() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_LDW());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_LDW() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_LDWChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_LDWChange(int value) {
                onVC_LDWChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_LDWChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_LDW, 0, errno);
            manager.unregisterVC_LDWChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_LDWChange.result);
    }

    @Test
    void test_getVC_LDW_ON_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_LDW_ON_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_LDW_ON_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_LDW_ON_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_LDW_ON_CSOChange(int value) {
                onVC_LDW_ON_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_LDW_ON_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_LDW_ON_CSO, 0, errno);
            manager.unregisterVC_LDW_ON_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_LDW_ON_CSOChange.result);
    }

    @Test
    void test_getVC_LDW_TRQ_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_LDW_TRQ_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_LDW_TRQ_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_LDW_TRQ_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_LDW_TRQ_CSOChange(int value) {
                onVC_LDW_TRQ_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_LDW_TRQ_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_LDW_TRQ_CSO, 0, errno);
            manager.unregisterVC_LDW_TRQ_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_LDW_TRQ_CSOChange.result);
    }

    @Test
    void test_getVC_LDW_WRN_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_LDW_WRN_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_LDW_WRN_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_LDW_WRN_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_LDW_WRN_CSOChange(int value) {
                onVC_LDW_WRN_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_LDW_WRN_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_LDW_WRN_CSO, 0, errno);
            manager.unregisterVC_LDW_WRN_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_LDW_WRN_CSOChange.result);
    }

    @Test
    void test_getVC_LGHT_RMT_LWR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_LGHT_RMT_LWR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_LGHT_RMT_LWR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_LGHT_RMT_LWR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_LGHT_RMT_LWR_CSOChange(int value) {
                onVC_LGHT_RMT_LWR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_LGHT_RMT_LWR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_LGHT_RMT_LWR_CSO, 0, errno);
            manager.unregisterVC_LGHT_RMT_LWR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_LGHT_RMT_LWR_CSOChange.result);
    }

    @Test
    void test_getVC_LgtLdPressFtTr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_LgtLdPressFtTr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_LgtLdPressFtTr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_LgtLdPressFtTrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_LgtLdPressFtTrChange(int value) {
                onVC_LgtLdPressFtTrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_LgtLdPressFtTrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VC_LgtLdPressFtTr, 0.0f, errno);
            manager.unregisterVC_LgtLdPressFtTrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_LgtLdPressFtTrChange.result);
    }

    @Test
    void test_getVC_LgtLdPressRrTr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_LgtLdPressRrTr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_LgtLdPressRrTr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_LgtLdPressRrTrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_LgtLdPressRrTrChange(int value) {
                onVC_LgtLdPressRrTrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_LgtLdPressRrTrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VC_LgtLdPressRrTr, 0.0f, errno);
            manager.unregisterVC_LgtLdPressRrTrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_LgtLdPressRrTrChange.result);
    }

    @Test
    void test_getVC_LHD_RHD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_LHD_RHD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_LHD_RHD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_LHD_RHDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_LHD_RHDChange(int value) {
                onVC_LHD_RHDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_LHD_RHDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_LHD_RHD, 0, errno);
            manager.unregisterVC_LHD_RHDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_LHD_RHDChange.result);
    }

    @Test
    void test_getVC_Liftgate_Trunk() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_Liftgate_Trunk());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Liftgate_Trunk() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Liftgate_TrunkChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Liftgate_TrunkChange(int value) {
                onVC_Liftgate_TrunkChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Liftgate_TrunkChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Liftgate_Trunk, 0, errno);
            manager.unregisterVC_Liftgate_TrunkChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Liftgate_TrunkChange.result);
    }

    @Test
    void test_getVC_LUCI_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_LUCI_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_LUCI_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_LUCI_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_LUCI_PRSNTChange(int value) {
                onVC_LUCI_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_LUCI_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_LUCI_PRSNT, 0, errno);
            manager.unregisterVC_LUCI_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_LUCI_PRSNTChange.result);
    }

    @Test
    void test_getVC_MaseratiMd() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_MaseratiMd());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_MaseratiMd() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_MaseratiMdChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_MaseratiMdChange(int value) {
                onVC_MaseratiMdChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_MaseratiMdChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_MaseratiMd, 0, errno);
            manager.unregisterVC_MaseratiMdChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_MaseratiMdChange.result);
    }

    @Test
    void test_getVC_MAX_VEH_SPD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_MAX_VEH_SPD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_MAX_VEH_SPD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_MAX_VEH_SPDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_MAX_VEH_SPDChange(int value) {
                onVC_MAX_VEH_SPDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_MAX_VEH_SPDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VC_MAX_VEH_SPD, 0.0f, errno);
            manager.unregisterVC_MAX_VEH_SPDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_MAX_VEH_SPDChange.result);
    }

    @Test
    void test_getVC_MaxLdPressFtTr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_MaxLdPressFtTr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_MaxLdPressFtTr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_MaxLdPressFtTrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_MaxLdPressFtTrChange(int value) {
                onVC_MaxLdPressFtTrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_MaxLdPressFtTrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VC_MaxLdPressFtTr, 0.0f, errno);
            manager.unregisterVC_MaxLdPressFtTrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_MaxLdPressFtTrChange.result);
    }

    @Test
    void test_getVC_MaxLdPressRrTr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_MaxLdPressRrTr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_MaxLdPressRrTr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_MaxLdPressRrTrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_MaxLdPressRrTrChange(int value) {
                onVC_MaxLdPressRrTrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_MaxLdPressRrTrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VC_MaxLdPressRrTr, 0.0f, errno);
            manager.unregisterVC_MaxLdPressRrTrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_MaxLdPressRrTrChange.result);
    }

    @Test
    void test_getVC_MemoryDRVMD_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_MemoryDRVMD_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_MemoryDRVMD_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_MemoryDRVMD_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_MemoryDRVMD_PrsntChange(int value) {
                onVC_MemoryDRVMD_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_MemoryDRVMD_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_MemoryDRVMD_Prsnt, 0, errno);
            manager.unregisterVC_MemoryDRVMD_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_MemoryDRVMD_PrsntChange.result);
    }

    @Test
    void test_getVC_MOC_Type() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_MOC_Type());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_MOC_Type() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_MOC_TypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_MOC_TypeChange(int value) {
                onVC_MOC_TypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_MOC_TypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_MOC_Type, 0, errno);
            manager.unregisterVC_MOC_TypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_MOC_TypeChange.result);
    }

    @Test
    void test_getVC_MODEL_YEAR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_MODEL_YEAR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_MODEL_YEAR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_MODEL_YEARChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_MODEL_YEARChange(int value) {
                onVC_MODEL_YEARChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_MODEL_YEARChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VC_MODEL_YEAR, 0.0f, errno);
            manager.unregisterVC_MODEL_YEARChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_MODEL_YEARChange.result);
    }

    @Test
    void test_getVC_NAV_TRN_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_NAV_TRN_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_NAV_TRN_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_NAV_TRN_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_NAV_TRN_CSOChange(int value) {
                onVC_NAV_TRN_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_NAV_TRN_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_NAV_TRN_CSO, 0, errno);
            manager.unregisterVC_NAV_TRN_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_NAV_TRN_CSOChange.result);
    }

    @Test
    void test_getVC_NonReg_TPIS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_NonReg_TPIS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_NonReg_TPIS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_NonReg_TPISChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_NonReg_TPISChange(int value) {
                onVC_NonReg_TPISChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_NonReg_TPISChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_NonReg_TPIS, 0, errno);
            manager.unregisterVC_NonReg_TPISChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_NonReg_TPISChange.result);
    }

    @Test
    void test_getVC_OffRoad() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_OffRoad());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_OffRoad() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_OffRoadChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_OffRoadChange(int value) {
                onVC_OffRoadChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_OffRoadChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_OffRoad, 0, errno);
            manager.unregisterVC_OffRoadChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_OffRoadChange.result);
    }

    @Test
    void test_getVC_OFFroad_Camera() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_OFFroad_Camera());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_OFFroad_Camera() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_OFFroad_CameraChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_OFFroad_CameraChange(int value) {
                onVC_OFFroad_CameraChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_OFFroad_CameraChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_OFFroad_Camera, 0, errno);
            manager.unregisterVC_OFFroad_CameraChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_OFFroad_CameraChange.result);
    }

    @Test
    void test_getVC_OFFRoadModePrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_OFFRoadModePrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_OFFRoadModePrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_OFFRoadModePrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_OFFRoadModePrsntChange(int value) {
                onVC_OFFRoadModePrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_OFFRoadModePrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_OFFRoadModePrsnt, 0, errno);
            manager.unregisterVC_OFFRoadModePrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_OFFRoadModePrsntChange.result);
    }

    @Test
    void test_getVC_OffRoadPg() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_OffRoadPg());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_OffRoadPg() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_OffRoadPgChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_OffRoadPgChange(int value) {
                onVC_OffRoadPgChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_OffRoadPgChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_OffRoadPg, 0, errno);
            manager.unregisterVC_OffRoadPgChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_OffRoadPgChange.result);
    }

    @Test
    void test_getVC_PADDLE_SHIFT_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PADDLE_SHIFT_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PADDLE_SHIFT_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PADDLE_SHIFT_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PADDLE_SHIFT_CSOChange(int value) {
                onVC_PADDLE_SHIFT_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PADDLE_SHIFT_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PADDLE_SHIFT_CSO, 0, errno);
            manager.unregisterVC_PADDLE_SHIFT_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PADDLE_SHIFT_CSOChange.result);
    }

    @Test
    void test_getVC_PADS_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PADS_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PADS_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PADS_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PADS_PrsntChange(int value) {
                onVC_PADS_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PADS_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PADS_Prsnt, 0, errno);
            manager.unregisterVC_PADS_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PADS_PrsntChange.result);
    }

    @Test
    void test_getVC_ParkStopPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ParkStopPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ParkStopPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ParkStopPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ParkStopPrsntChange(int value) {
                onVC_ParkStopPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ParkStopPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ParkStopPrsnt, 0, errno);
            manager.unregisterVC_ParkStopPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ParkStopPrsntChange.result);
    }

    @Test
    void test_getVC_PBTyp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PBTyp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PBTyp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PBTypChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PBTypChange(int value) {
                onVC_PBTypChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PBTypChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PBTyp, 0, errno);
            manager.unregisterVC_PBTypChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PBTypChange.result);
    }

    @Test
    void test_getVC_PCS_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PCS_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PCS_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PCS_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PCS_CSOChange(int value) {
                onVC_PCS_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PCS_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PCS_CSO, 0, errno);
            manager.unregisterVC_PCS_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PCS_CSOChange.result);
    }

    @Test
    void test_getVC_PDDL_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PDDL_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PDDL_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PDDL_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PDDL_PRSNTChange(int value) {
                onVC_PDDL_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PDDL_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PDDL_PRSNT, 0, errno);
            manager.unregisterVC_PDDL_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PDDL_PRSNTChange.result);
    }

    @Test
    void test_getVC_PdlsMdPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PdlsMdPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PdlsMdPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PdlsMdPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PdlsMdPrsntChange(int value) {
                onVC_PdlsMdPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PdlsMdPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PdlsMdPrsnt, 0, errno);
            manager.unregisterVC_PdlsMdPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PdlsMdPrsntChange.result);
    }

    @Test
    void test_getVC_PE_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PE_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PE_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PE_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PE_CSOChange(int value) {
                onVC_PE_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PE_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PE_CSO, 0, errno);
            manager.unregisterVC_PE_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PE_CSOChange.result);
    }

    @Test
    void test_getVC_PE_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PE_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PE_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PE_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PE_PrsntChange(int value) {
                onVC_PE_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PE_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PE_Prsnt, 0, errno);
            manager.unregisterVC_PE_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PE_PrsntChange.result);
    }

    @Test
    void test_getVC_PER_SHFT_ENBL_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PER_SHFT_ENBL_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PER_SHFT_ENBL_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PER_SHFT_ENBL_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PER_SHFT_ENBL_CSOChange(int value) {
                onVC_PER_SHFT_ENBL_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PER_SHFT_ENBL_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PER_SHFT_ENBL_CSO, 0, errno);
            manager.unregisterVC_PER_SHFT_ENBL_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PER_SHFT_ENBL_CSOChange.result);
    }

    @Test
    void test_getVC_PER_SHFT_RPM_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PER_SHFT_RPM_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PER_SHFT_RPM_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PER_SHFT_RPM_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PER_SHFT_RPM_CSOChange(int value) {
                onVC_PER_SHFT_RPM_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PER_SHFT_RPM_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PER_SHFT_RPM_CSO, 0, errno);
            manager.unregisterVC_PER_SHFT_RPM_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PER_SHFT_RPM_CSOChange.result);
    }

    @Test
    void test_getVC_PLG_CHM_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PLG_CHM_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PLG_CHM_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PLG_CHM_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PLG_CHM_CSOChange(int value) {
                onVC_PLG_CHM_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PLG_CHM_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PLG_CHM_CSO, 0, errno);
            manager.unregisterVC_PLG_CHM_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PLG_CHM_CSOChange.result);
    }

    @Test
    void test_getVC_POLICE() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_POLICE());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_POLICE() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_POLICEChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_POLICEChange(int value) {
                onVC_POLICEChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_POLICEChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_POLICE, 0, errno);
            manager.unregisterVC_POLICEChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_POLICEChange.result);
    }

    @Test
    void test_getVC_POLICE_PE_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_POLICE_PE_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_POLICE_PE_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_POLICE_PE_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_POLICE_PE_CSOChange(int value) {
                onVC_POLICE_PE_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_POLICE_PE_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_POLICE_PE_CSO, 0, errno);
            manager.unregisterVC_POLICE_PE_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_POLICE_PE_CSOChange.result);
    }

    @Test
    void test_getVC_POWER_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_POWER_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_POWER_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_POWER_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_POWER_CSOChange(int value) {
                onVC_POWER_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_POWER_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_POWER_CSO, 0, errno);
            manager.unregisterVC_POWER_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_POWER_CSOChange.result);
    }

    @Test
    void test_getVC_PP_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PP_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PP_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PP_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PP_PrsntChange(int value) {
                onVC_PP_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PP_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PP_Prsnt, 0, errno);
            manager.unregisterVC_PP_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PP_PrsntChange.result);
    }

    @Test
    void test_getVC_PPPA_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PPPA_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PPPA_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PPPA_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PPPA_PrsntChange(int value) {
                onVC_PPPA_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PPPA_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PPPA_Prsnt, 0, errno);
            manager.unregisterVC_PPPA_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PPPA_PrsntChange.result);
    }

    @Test
    void test_getVC_Prem_TPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_Prem_TPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Prem_TPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Prem_TPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Prem_TPMChange(int value) {
                onVC_Prem_TPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Prem_TPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Prem_TPM, 0, errno);
            manager.unregisterVC_Prem_TPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Prem_TPMChange.result);
    }

    @Test
    void test_getVC_PRESSURE_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PRESSURE_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PRESSURE_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PRESSURE_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PRESSURE_CSOChange(int value) {
                onVC_PRESSURE_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PRESSURE_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PRESSURE_CSO, 0, errno);
            manager.unregisterVC_PRESSURE_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PRESSURE_CSOChange.result);
    }

    @Test
    void test_getVC_PRK_ASST_TYPE_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PRK_ASST_TYPE_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PRK_ASST_TYPE_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PRK_ASST_TYPE_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PRK_ASST_TYPE_CSOChange(int value) {
                onVC_PRK_ASST_TYPE_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PRK_ASST_TYPE_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PRK_ASST_TYPE_CSO, 0, errno);
            manager.unregisterVC_PRK_ASST_TYPE_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PRK_ASST_TYPE_CSOChange.result);
    }

    @Test
    void test_getVC_PRK_AST_BRK_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PRK_AST_BRK_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PRK_AST_BRK_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PRK_AST_BRK_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PRK_AST_BRK_CSOChange(int value) {
                onVC_PRK_AST_BRK_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PRK_AST_BRK_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PRK_AST_BRK_CSO, 0, errno);
            manager.unregisterVC_PRK_AST_BRK_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PRK_AST_BRK_CSOChange.result);
    }

    @Test
    void test_getVC_PRK_AST_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PRK_AST_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PRK_AST_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PRK_AST_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PRK_AST_CSOChange(int value) {
                onVC_PRK_AST_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PRK_AST_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PRK_AST_CSO, 0, errno);
            manager.unregisterVC_PRK_AST_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PRK_AST_CSOChange.result);
    }

    @Test
    void test_getVC_PRK_FT_VOL_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PRK_FT_VOL_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PRK_FT_VOL_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PRK_FT_VOL_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PRK_FT_VOL_CSOChange(int value) {
                onVC_PRK_FT_VOL_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PRK_FT_VOL_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PRK_FT_VOL_CSO, 0, errno);
            manager.unregisterVC_PRK_FT_VOL_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PRK_FT_VOL_CSOChange.result);
    }

    @Test
    void test_getVC_PRK_RR_VOL_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PRK_RR_VOL_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PRK_RR_VOL_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PRK_RR_VOL_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PRK_RR_VOL_CSOChange(int value) {
                onVC_PRK_RR_VOL_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PRK_RR_VOL_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PRK_RR_VOL_CSO, 0, errno);
            manager.unregisterVC_PRK_RR_VOL_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PRK_RR_VOL_CSOChange.result);
    }

    @Test
    void test_getVC_PTO_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PTO_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PTO_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PTO_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PTO_CSOChange(int value) {
                onVC_PTO_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PTO_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PTO_CSO, 0, errno);
            manager.unregisterVC_PTO_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PTO_CSOChange.result);
    }

    @Test
    void test_getVC_PTS_Config() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PTS_Config());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PTS_Config() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PTS_ConfigChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PTS_ConfigChange(int value) {
                onVC_PTS_ConfigChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PTS_ConfigChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PTS_Config, 0, errno);
            manager.unregisterVC_PTS_ConfigChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PTS_ConfigChange.result);
    }

    @Test
    void test_getVC_PTS_DispTyp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PTS_DispTyp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PTS_DispTyp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PTS_DispTypChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PTS_DispTypChange(int value) {
                onVC_PTS_DispTypChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PTS_DispTypChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PTS_DispTyp, 0, errno);
            manager.unregisterVC_PTS_DispTypChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PTS_DispTypChange.result);
    }

    @Test
    void test_getVC_PWR_FLD_MRR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PWR_FLD_MRR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PWR_FLD_MRR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PWR_FLD_MRR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PWR_FLD_MRR_CSOChange(int value) {
                onVC_PWR_FLD_MRR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PWR_FLD_MRR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PWR_FLD_MRR_CSO, 0, errno);
            manager.unregisterVC_PWR_FLD_MRR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PWR_FLD_MRR_CSOChange.result);
    }

    @Test
    void test_getVC_PWR_LFT_GT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PWR_LFT_GT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PWR_LFT_GT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PWR_LFT_GTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PWR_LFT_GTChange(int value) {
                onVC_PWR_LFT_GTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PWR_LFT_GTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PWR_LFT_GT, 0, errno);
            manager.unregisterVC_PWR_LFT_GTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PWR_LFT_GTChange.result);
    }

    @Test
    void test_getVC_PWR_LT_SLDR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PWR_LT_SLDR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PWR_LT_SLDR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PWR_LT_SLDRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PWR_LT_SLDRChange(int value) {
                onVC_PWR_LT_SLDRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PWR_LT_SLDRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PWR_LT_SLDR, 0, errno);
            manager.unregisterVC_PWR_LT_SLDRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PWR_LT_SLDRChange.result);
    }

    @Test
    void test_getVC_PWR_RT_SLDR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PWR_RT_SLDR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PWR_RT_SLDR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PWR_RT_SLDRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PWR_RT_SLDRChange(int value) {
                onVC_PWR_RT_SLDRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PWR_RT_SLDRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PWR_RT_SLDR, 0, errno);
            manager.unregisterVC_PWR_RT_SLDRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PWR_RT_SLDRChange.result);
    }

    @Test
    void test_getVC_PwrIvtrTyp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_PwrIvtrTyp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_PwrIvtrTyp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_PwrIvtrTypChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_PwrIvtrTypChange(int value) {
                onVC_PwrIvtrTypChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_PwrIvtrTypChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_PwrIvtrTyp, 0, errno);
            manager.unregisterVC_PwrIvtrTypChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_PwrIvtrTypChange.result);
    }

    @Test
    void test_getVC_RAIN_WPR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RAIN_WPR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RAIN_WPR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RAIN_WPR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RAIN_WPR_CSOChange(int value) {
                onVC_RAIN_WPR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RAIN_WPR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RAIN_WPR_CSO, 0, errno);
            manager.unregisterVC_RAIN_WPR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RAIN_WPR_CSOChange.result);
    }

    @Test
    void test_getVC_RainSnsPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RainSnsPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RainSnsPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RainSnsPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RainSnsPrsntChange(int value) {
                onVC_RainSnsPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RainSnsPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RainSnsPrsnt, 0, errno);
            manager.unregisterVC_RainSnsPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RainSnsPrsntChange.result);
    }

    @Test
    void test_getVC_RDY_DRV_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RDY_DRV_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RDY_DRV_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RDY_DRV_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RDY_DRV_CSOChange(int value) {
                onVC_RDY_DRV_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RDY_DRV_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RDY_DRV_CSO, 0, errno);
            manager.unregisterVC_RDY_DRV_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RDY_DRV_CSOChange.result);
    }

    @Test
    void test_getVC_REAR_CMRA_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_REAR_CMRA_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_REAR_CMRA_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_REAR_CMRA_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_REAR_CMRA_CSOChange(int value) {
                onVC_REAR_CMRA_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_REAR_CMRA_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_REAR_CMRA_CSO, 0, errno);
            manager.unregisterVC_REAR_CMRA_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_REAR_CMRA_CSOChange.result);
    }

    @Test
    void test_getVC_REAR_CMRA_DLY_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_REAR_CMRA_DLY_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_REAR_CMRA_DLY_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_REAR_CMRA_DLY_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_REAR_CMRA_DLY_CSOChange(int value) {
                onVC_REAR_CMRA_DLY_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_REAR_CMRA_DLY_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_REAR_CMRA_DLY_CSO, 0, errno);
            manager.unregisterVC_REAR_CMRA_DLY_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_REAR_CMRA_DLY_CSOChange.result);
    }

    @Test
    void test_getVC_RearDoorLocks2DCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RearDoorLocks2DCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RearDoorLocks2DCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RearDoorLocks2DCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RearDoorLocks2DCMChange(int value) {
                onVC_RearDoorLocks2DCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RearDoorLocks2DCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RearDoorLocks2DCM, 0, errno);
            manager.unregisterVC_RearDoorLocks2DCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RearDoorLocks2DCMChange.result);
    }

    @Test
    void test_getVC_RedKey() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RedKey());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RedKey() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RedKeyChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RedKeyChange(int value) {
                onVC_RedKeyChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RedKeyChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RedKey, 0, errno);
            manager.unregisterVC_RedKeyChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RedKeyChange.result);
    }

    @Test
    void test_getVC_RemStPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RemStPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RemStPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RemStPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RemStPrsntChange(int value) {
                onVC_RemStPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RemStPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RemStPrsnt, 0, errno);
            manager.unregisterVC_RemStPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RemStPrsntChange.result);
    }

    @Test
    void test_getVC_RKE_MEM_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RKE_MEM_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RKE_MEM_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RKE_MEM_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RKE_MEM_CSOChange(int value) {
                onVC_RKE_MEM_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RKE_MEM_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RKE_MEM_CSO, 0, errno);
            manager.unregisterVC_RKE_MEM_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RKE_MEM_CSOChange.result);
    }

    @Test
    void test_getVC_RKE_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RKE_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RKE_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RKE_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RKE_PRSNTChange(int value) {
                onVC_RKE_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RKE_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RKE_PRSNT, 0, errno);
            manager.unregisterVC_RKE_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RKE_PRSNTChange.result);
    }

    @Test
    void test_getVC_RKE_UNLK_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RKE_UNLK_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RKE_UNLK_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RKE_UNLK_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RKE_UNLK_CSOChange(int value) {
                onVC_RKE_UNLK_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RKE_UNLK_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RKE_UNLK_CSO, 0, errno);
            manager.unregisterVC_RKE_UNLK_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RKE_UNLK_CSOChange.result);
    }

    @Test
    void test_getVC_RR_DuallyPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RR_DuallyPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RR_DuallyPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RR_DuallyPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RR_DuallyPrsntChange(int value) {
                onVC_RR_DuallyPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RR_DuallyPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RR_DuallyPrsnt, 0, errno);
            manager.unregisterVC_RR_DuallyPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RR_DuallyPrsntChange.result);
    }

    @Test
    void test_getVC_RunFlatTirePrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RunFlatTirePrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RunFlatTirePrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RunFlatTirePrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RunFlatTirePrsntChange(int value) {
                onVC_RunFlatTirePrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RunFlatTirePrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RunFlatTirePrsnt, 0, errno);
            manager.unregisterVC_RunFlatTirePrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RunFlatTirePrsntChange.result);
    }

    @Test
    void test_getVC_RVCM_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_RVCM_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_RVCM_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_RVCM_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_RVCM_PrsntChange(int value) {
                onVC_RVCM_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_RVCM_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_RVCM_Prsnt, 0, errno);
            manager.unregisterVC_RVCM_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_RVCM_PrsntChange.result);
    }

    @Test
    void test_getVC_SBR_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SBR_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SBR_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SBR_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SBR_PrsntChange(int value) {
                onVC_SBR_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SBR_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SBR_Prsnt, 0, errno);
            manager.unregisterVC_SBR_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SBR_PrsntChange.result);
    }

    @Test
    void test_getVC_SCR_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SCR_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SCR_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SCR_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SCR_PrsntChange(int value) {
                onVC_SCR_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SCR_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SCR_Prsnt, 0, errno);
            manager.unregisterVC_SCR_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SCR_PrsntChange.result);
    }

    @Test
    void test_getVC_SecLkPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SecLkPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SecLkPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SecLkPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SecLkPrsntChange(int value) {
                onVC_SecLkPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SecLkPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SecLkPrsnt, 0, errno);
            manager.unregisterVC_SecLkPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SecLkPrsntChange.result);
    }

    @Test
    void test_getVC_SecPrkPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SecPrkPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SecPrkPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SecPrkPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SecPrkPrsntChange(int value) {
                onVC_SecPrkPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SecPrkPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SecPrkPrsnt, 0, errno);
            manager.unregisterVC_SecPrkPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SecPrkPrsntChange.result);
    }

    @Test
    void test_getVC_ShftInd_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ShftInd_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ShftInd_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ShftInd_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ShftInd_PrsntChange(int value) {
                onVC_ShftInd_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ShftInd_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ShftInd_Prsnt, 0, errno);
            manager.unregisterVC_ShftInd_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ShftInd_PrsntChange.result);
    }

    @Test
    void test_getVC_ShftrTyp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ShftrTyp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ShftrTyp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ShftrTypChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ShftrTypChange(int value) {
                onVC_ShftrTypChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ShftrTypChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ShftrTyp, 0, errno);
            manager.unregisterVC_ShftrTypChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ShftrTypChange.result);
    }

    @Test
    void test_getVC_SKIM_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SKIM_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SKIM_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SKIM_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SKIM_PRSNTChange(int value) {
                onVC_SKIM_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SKIM_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SKIM_PRSNT, 0, errno);
            manager.unregisterVC_SKIM_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SKIM_PRSNTChange.result);
    }

    @Test
    void test_getVC_SLD_DR_ALRT_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SLD_DR_ALRT_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SLD_DR_ALRT_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SLD_DR_ALRT_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SLD_DR_ALRT_CSOChange(int value) {
                onVC_SLD_DR_ALRT_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SLD_DR_ALRT_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SLD_DR_ALRT_CSO, 0, errno);
            manager.unregisterVC_SLD_DR_ALRT_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SLD_DR_ALRT_CSOChange.result);
    }

    @Test
    void test_getVC_SLD_DR_CHM_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SLD_DR_CHM_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SLD_DR_CHM_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SLD_DR_CHM_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SLD_DR_CHM_CSOChange(int value) {
                onVC_SLD_DR_CHM_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SLD_DR_CHM_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SLD_DR_CHM_CSO, 0, errno);
            manager.unregisterVC_SLD_DR_CHM_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SLD_DR_CHM_CSOChange.result);
    }

    @Test
    void test_getVC_SmartAlternator() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SmartAlternator());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SmartAlternator() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SmartAlternatorChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SmartAlternatorChange(int value) {
                onVC_SmartAlternatorChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SmartAlternatorChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SmartAlternator, 0, errno);
            manager.unregisterVC_SmartAlternatorChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SmartAlternatorChange.result);
    }

    @Test
    void test_getVC_SpdLmt_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SpdLmt_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SpdLmt_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SpdLmt_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SpdLmt_PRSNTChange(int value) {
                onVC_SpdLmt_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SpdLmt_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SpdLmt_PRSNT, 0, errno);
            manager.unregisterVC_SpdLmt_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SpdLmt_PRSNTChange.result);
    }

    @Test
    void test_getVC_SpecialPKG() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SpecialPKG());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SpecialPKG() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SpecialPKGChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SpecialPKGChange(int value) {
                onVC_SpecialPKGChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SpecialPKGChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SpecialPKG, 0, errno);
            manager.unregisterVC_SpecialPKGChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SpecialPKGChange.result);
    }

    @Test
    void test_getVC_SpecialPKG_IC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SpecialPKG_IC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SpecialPKG_IC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SpecialPKG_ICChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SpecialPKG_ICChange(int value) {
                onVC_SpecialPKG_ICChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SpecialPKG_ICChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SpecialPKG_IC, 0, errno);
            manager.unregisterVC_SpecialPKG_ICChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SpecialPKG_ICChange.result);
    }

    @Test
    void test_getVC_SPEED_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SPEED_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SPEED_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SPEED_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SPEED_CSOChange(int value) {
                onVC_SPEED_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SPEED_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SPEED_CSO, 0, errno);
            manager.unregisterVC_SPEED_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SPEED_CSOChange.result);
    }

    @Test
    void test_getVC_SPEED_WARNING_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SPEED_WARNING_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SPEED_WARNING_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SPEED_WARNING_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SPEED_WARNING_CSOChange(int value) {
                onVC_SPEED_WARNING_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SPEED_WARNING_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SPEED_WARNING_CSO, 0, errno);
            manager.unregisterVC_SPEED_WARNING_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SPEED_WARNING_CSOChange.result);
    }

    @Test
    void test_getVC_SPORT_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SPORT_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SPORT_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SPORT_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SPORT_PRSNTChange(int value) {
                onVC_SPORT_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SPORT_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SPORT_PRSNT, 0, errno);
            manager.unregisterVC_SPORT_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SPORT_PRSNTChange.result);
    }

    @Test
    void test_getVC_SRT_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SRT_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SRT_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SRT_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SRT_PRSNTChange(int value) {
                onVC_SRT_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SRT_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SRT_PRSNT, 0, errno);
            manager.unregisterVC_SRT_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SRT_PRSNTChange.result);
    }

    @Test
    void test_getVC_SSC_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SSC_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SSC_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SSC_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SSC_PrsntChange(int value) {
                onVC_SSC_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SSC_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SSC_Prsnt, 0, errno);
            manager.unregisterVC_SSC_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SSC_PrsntChange.result);
    }

    @Test
    void test_getVC_STP_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_STP_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_STP_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_STP_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_STP_PRSNTChange(int value) {
                onVC_STP_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_STP_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_STP_PRSNT, 0, errno);
            manager.unregisterVC_STP_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_STP_PRSNTChange.result);
    }

    @Test
    void test_getVC_Strng_Rt_0() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_0());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_0() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_0Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_0Change(float value) {
                onVC_Strng_Rt_0Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_0Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_0, 0, errno);
            manager.unregisterVC_Strng_Rt_0Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_0Change.result);
    }

    @Test
    void test_getVC_Strng_Rt_Mns1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_Mns1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_Mns1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_Mns1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_Mns1Change(float value) {
                onVC_Strng_Rt_Mns1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_Mns1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_Mns1, 0, errno);
            manager.unregisterVC_Strng_Rt_Mns1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_Mns1Change.result);
    }

    @Test
    void test_getVC_Strng_Rt_Mns2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_Mns2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_Mns2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_Mns2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_Mns2Change(float value) {
                onVC_Strng_Rt_Mns2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_Mns2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_Mns2, 0, errno);
            manager.unregisterVC_Strng_Rt_Mns2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_Mns2Change.result);
    }

    @Test
    void test_getVC_Strng_Rt_Mns3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_Mns3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_Mns3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_Mns3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_Mns3Change(float value) {
                onVC_Strng_Rt_Mns3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_Mns3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_Mns3, 0, errno);
            manager.unregisterVC_Strng_Rt_Mns3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_Mns3Change.result);
    }

    @Test
    void test_getVC_Strng_Rt_Mns4() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_Mns4());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_Mns4() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_Mns4Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_Mns4Change(float value) {
                onVC_Strng_Rt_Mns4Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_Mns4Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_Mns4, 0, errno);
            manager.unregisterVC_Strng_Rt_Mns4Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_Mns4Change.result);
    }

    @Test
    void test_getVC_Strng_Rt_Mns5() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_Mns5());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_Mns5() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_Mns5Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_Mns5Change(float value) {
                onVC_Strng_Rt_Mns5Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_Mns5Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_Mns5, 0, errno);
            manager.unregisterVC_Strng_Rt_Mns5Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_Mns5Change.result);
    }

    @Test
    void test_getVC_Strng_Rt_pls1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_pls1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_pls1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_pls1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_pls1Change(float value) {
                onVC_Strng_Rt_pls1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_pls1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_pls1, 0, errno);
            manager.unregisterVC_Strng_Rt_pls1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_pls1Change.result);
    }

    @Test
    void test_getVC_Strng_Rt_pls2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_pls2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_pls2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_pls2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_pls2Change(float value) {
                onVC_Strng_Rt_pls2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_pls2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_pls2, 0, errno);
            manager.unregisterVC_Strng_Rt_pls2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_pls2Change.result);
    }

    @Test
    void test_getVC_Strng_Rt_pls3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_pls3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_pls3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_pls3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_pls3Change(float value) {
                onVC_Strng_Rt_pls3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_pls3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_pls3, 0, errno);
            manager.unregisterVC_Strng_Rt_pls3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_pls3Change.result);
    }

    @Test
    void test_getVC_Strng_Rt_pls4() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_pls4());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_pls4() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_pls4Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_pls4Change(float value) {
                onVC_Strng_Rt_pls4Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_pls4Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_pls4, 0, errno);
            manager.unregisterVC_Strng_Rt_pls4Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_pls4Change.result);
    }

    @Test
    void test_getVC_Strng_Rt_pls5() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_Strng_Rt_pls5());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Strng_Rt_pls5() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Strng_Rt_pls5Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Strng_Rt_pls5Change(float value) {
                onVC_Strng_Rt_pls5Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Strng_Rt_pls5Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Strng_Rt_pls5, 0, errno);
            manager.unregisterVC_Strng_Rt_pls5Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Strng_Rt_pls5Change.result);
    }

    @Test
    void test_getVC_SUNR_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SUNR_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SUNR_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SUNR_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SUNR_PrsntChange(int value) {
                onVC_SUNR_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SUNR_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SUNR_Prsnt, 0, errno);
            manager.unregisterVC_SUNR_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SUNR_PrsntChange.result);
    }

    @Test
    void test_getVC_SunShade_Present() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SunShade_Present());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SunShade_Present() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SunShade_PresentChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SunShade_PresentChange(int value) {
                onVC_SunShade_PresentChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SunShade_PresentChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SunShade_Present, 0, errno);
            manager.unregisterVC_SunShade_PresentChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SunShade_PresentChange.result);
    }

    @Test
    void test_getVC_Suspension_Type() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_Suspension_Type());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Suspension_Type() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Suspension_TypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Suspension_TypeChange(int value) {
                onVC_Suspension_TypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Suspension_TypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Suspension_Type, 0, errno);
            manager.unregisterVC_Suspension_TypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Suspension_TypeChange.result);
    }

    @Test
    void test_getVC_SuspPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SuspPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SuspPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SuspPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SuspPrsntChange(int value) {
                onVC_SuspPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SuspPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SuspPrsnt, 0, errno);
            manager.unregisterVC_SuspPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SuspPrsntChange.result);
    }

    @Test
    void test_getVC_SVC_DELAY_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SVC_DELAY_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SVC_DELAY_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SVC_DELAY_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SVC_DELAY_CSOChange(int value) {
                onVC_SVC_DELAY_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SVC_DELAY_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SVC_DELAY_CSO, 0, errno);
            manager.unregisterVC_SVC_DELAY_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SVC_DELAY_CSOChange.result);
    }

    @Test
    void test_getVC_SVC_GRIDLINES_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SVC_GRIDLINES_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SVC_GRIDLINES_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SVC_GRIDLINES_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SVC_GRIDLINES_CSOChange(int value) {
                onVC_SVC_GRIDLINES_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SVC_GRIDLINES_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SVC_GRIDLINES_CSO, 0, errno);
            manager.unregisterVC_SVC_GRIDLINES_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SVC_GRIDLINES_CSOChange.result);
    }

    @Test
    void test_getVC_SVC_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_SVC_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_SVC_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_SVC_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_SVC_PrsntChange(int value) {
                onVC_SVC_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_SVC_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_SVC_Prsnt, 0, errno);
            manager.unregisterVC_SVC_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_SVC_PrsntChange.result);
    }

    @Test
    void test_getVC_TCASE_HI_RATIO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_TCASE_HI_RATIO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TCASE_HI_RATIO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TCASE_HI_RATIOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TCASE_HI_RATIOChange(float value) {
                onVC_TCASE_HI_RATIOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TCASE_HI_RATIOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TCASE_HI_RATIO, 0, errno);
            manager.unregisterVC_TCASE_HI_RATIOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TCASE_HI_RATIOChange.result);
    }

    @Test
    void test_getVC_TCASE_LO_RATIO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getVC_TCASE_LO_RATIO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TCASE_LO_RATIO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TCASE_LO_RATIOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TCASE_LO_RATIOChange(float value) {
                onVC_TCASE_LO_RATIOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TCASE_LO_RATIOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TCASE_LO_RATIO, 0, errno);
            manager.unregisterVC_TCASE_LO_RATIOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TCASE_LO_RATIOChange.result);
    }

    @Test
    void test_getVC_TcaseTyp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TcaseTyp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TcaseTyp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TcaseTypChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TcaseTypChange(int value) {
                onVC_TcaseTypChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TcaseTypChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TcaseTyp, 0, errno);
            manager.unregisterVC_TcaseTypChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TcaseTypChange.result);
    }

    @Test
    void test_getVC_TEEN_AUTO_HB_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_AUTO_HB_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_AUTO_HB_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_AUTO_HB_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_AUTO_HB_CSOChange(int value) {
                onVC_TEEN_AUTO_HB_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_AUTO_HB_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_AUTO_HB_CSO, 0, errno);
            manager.unregisterVC_TEEN_AUTO_HB_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_AUTO_HB_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_BLIND_SPOT_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_BLIND_SPOT_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_BLIND_SPOT_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_BLIND_SPOT_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_BLIND_SPOT_CSOChange(int value) {
                onVC_TEEN_BLIND_SPOT_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_BLIND_SPOT_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_BLIND_SPOT_CSO, 0, errno);
            manager.unregisterVC_TEEN_BLIND_SPOT_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_BLIND_SPOT_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_FCW_BRK_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_FCW_BRK_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_FCW_BRK_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_FCW_BRK_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_FCW_BRK_CSOChange(int value) {
                onVC_TEEN_FCW_BRK_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_FCW_BRK_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_FCW_BRK_CSO, 0, errno);
            manager.unregisterVC_TEEN_FCW_BRK_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_FCW_BRK_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_FCW_SENS_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_FCW_SENS_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_FCW_SENS_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_FCW_SENS_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_FCW_SENS_CSOChange(int value) {
                onVC_TEEN_FCW_SENS_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_FCW_SENS_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_FCW_SENS_CSO, 0, errno);
            manager.unregisterVC_TEEN_FCW_SENS_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_FCW_SENS_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_FT_PRK_VOL_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_FT_PRK_VOL_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_FT_PRK_VOL_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_FT_PRK_VOL_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_FT_PRK_VOL_CSOChange(int value) {
                onVC_TEEN_FT_PRK_VOL_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_FT_PRK_VOL_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_FT_PRK_VOL_CSO, 0, errno);
            manager.unregisterVC_TEEN_FT_PRK_VOL_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_FT_PRK_VOL_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_FUEL_POPUP_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_FUEL_POPUP_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_FUEL_POPUP_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_FUEL_POPUP_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_FUEL_POPUP_CSOChange(int value) {
                onVC_TEEN_FUEL_POPUP_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_FUEL_POPUP_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_FUEL_POPUP_CSO, 0, errno);
            manager.unregisterVC_TEEN_FUEL_POPUP_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_FUEL_POPUP_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_FUEL_WRN_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_FUEL_WRN_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_FUEL_WRN_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_FUEL_WRN_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_FUEL_WRN_CSOChange(int value) {
                onVC_TEEN_FUEL_WRN_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_FUEL_WRN_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_FUEL_WRN_CSO, 0, errno);
            manager.unregisterVC_TEEN_FUEL_WRN_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_FUEL_WRN_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_LGHT_WPR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_LGHT_WPR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_LGHT_WPR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_LGHT_WPR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_LGHT_WPR_CSOChange(int value) {
                onVC_TEEN_LGHT_WPR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_LGHT_WPR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_LGHT_WPR_CSO, 0, errno);
            manager.unregisterVC_TEEN_LGHT_WPR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_LGHT_WPR_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_MAX_SPEED_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_MAX_SPEED_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_MAX_SPEED_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_MAX_SPEED_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_MAX_SPEED_CSOChange(int value) {
                onVC_TEEN_MAX_SPEED_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_MAX_SPEED_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_MAX_SPEED_CSO, 0, errno);
            manager.unregisterVC_TEEN_MAX_SPEED_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_MAX_SPEED_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_PLG_CHIME_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_PLG_CHIME_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_PLG_CHIME_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_PLG_CHIME_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_PLG_CHIME_CSOChange(int value) {
                onVC_TEEN_PLG_CHIME_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_PLG_CHIME_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_PLG_CHIME_CSO, 0, errno);
            manager.unregisterVC_TEEN_PLG_CHIME_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_PLG_CHIME_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_PRK_ASST_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_PRK_ASST_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_PRK_ASST_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_PRK_ASST_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_PRK_ASST_CSOChange(int value) {
                onVC_TEEN_PRK_ASST_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_PRK_ASST_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_PRK_ASST_CSO, 0, errno);
            manager.unregisterVC_TEEN_PRK_ASST_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_PRK_ASST_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_RAIN_WPR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_RAIN_WPR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_RAIN_WPR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_RAIN_WPR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_RAIN_WPR_CSOChange(int value) {
                onVC_TEEN_RAIN_WPR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_RAIN_WPR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_RAIN_WPR_CSO, 0, errno);
            manager.unregisterVC_TEEN_RAIN_WPR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_RAIN_WPR_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_RR_PRK_VOL_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_RR_PRK_VOL_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_RR_PRK_VOL_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_RR_PRK_VOL_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_RR_PRK_VOL_CSOChange(int value) {
                onVC_TEEN_RR_PRK_VOL_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_RR_PRK_VOL_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_RR_PRK_VOL_CSO, 0, errno);
            manager.unregisterVC_TEEN_RR_PRK_VOL_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_RR_PRK_VOL_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_SLD_DR_ALRT_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_SLD_DR_ALRT_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_SLD_DR_ALRT_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_SLD_DR_ALRT_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_SLD_DR_ALRT_CSOChange(int value) {
                onVC_TEEN_SLD_DR_ALRT_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_SLD_DR_ALRT_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_SLD_DR_ALRT_CSO, 0, errno);
            manager.unregisterVC_TEEN_SLD_DR_ALRT_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_SLD_DR_ALRT_CSOChange.result);
    }

    @Test
    void test_getVC_TEEN_SLD_DR_CHM_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEEN_SLD_DR_CHM_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEEN_SLD_DR_CHM_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEEN_SLD_DR_CHM_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEEN_SLD_DR_CHM_CSOChange(int value) {
                onVC_TEEN_SLD_DR_CHM_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEEN_SLD_DR_CHM_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEEN_SLD_DR_CHM_CSO, 0, errno);
            manager.unregisterVC_TEEN_SLD_DR_CHM_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEEN_SLD_DR_CHM_CSOChange.result);
    }

    @Test
    void test_getVC_TeenKey() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TeenKey());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TeenKey() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TeenKeyChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TeenKeyChange(int value) {
                onVC_TeenKeyChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TeenKeyChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TeenKey, 0, errno);
            manager.unregisterVC_TeenKeyChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TeenKeyChange.result);
    }

    @Test
    void test_getVC_TEMP_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEMP_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEMP_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEMP_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEMP_CSOChange(int value) {
                onVC_TEMP_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEMP_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEMP_CSO, 0, errno);
            manager.unregisterVC_TEMP_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEMP_CSOChange.result);
    }

    @Test
    void test_getVC_TEMP_DISP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TEMP_DISP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TEMP_DISP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TEMP_DISPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TEMP_DISPChange(int value) {
                onVC_TEMP_DISPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TEMP_DISPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TEMP_DISP, 0, errno);
            manager.unregisterVC_TEMP_DISPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TEMP_DISPChange.result);
    }

    @Test
    void test_getVC_ThatchamPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_ThatchamPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_ThatchamPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_ThatchamPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_ThatchamPrsntChange(int value) {
                onVC_ThatchamPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_ThatchamPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_ThatchamPrsnt, 0, errno);
            manager.unregisterVC_ThatchamPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_ThatchamPrsntChange.result);
    }

    @Test
    void test_getVC_TIRE_CIRCUMF() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TIRE_CIRCUMF());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TIRE_CIRCUMF() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TIRE_CIRCUMFChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TIRE_CIRCUMFChange(int value) {
                onVC_TIRE_CIRCUMFChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TIRE_CIRCUMFChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VC_TIRE_CIRCUMF, 0.0f, errno);
            manager.unregisterVC_TIRE_CIRCUMFChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TIRE_CIRCUMFChange.result);
    }

    @Test
    void test_getVC_TireCircumfFT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TireCircumfFT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TireCircumfFT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TireCircumfFTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TireCircumfFTChange(int value) {
                onVC_TireCircumfFTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TireCircumfFTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.VC_TireCircumfFT, 0.0f, errno);
            manager.unregisterVC_TireCircumfFTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TireCircumfFTChange.result);
    }

    @Test
    void test_getVC_TLC_PRSNT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TLC_PRSNT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TLC_PRSNT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TLC_PRSNTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TLC_PRSNTChange(int value) {
                onVC_TLC_PRSNTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TLC_PRSNTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TLC_PRSNT, 0, errno);
            manager.unregisterVC_TLC_PRSNTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TLC_PRSNTChange.result);
    }

    @Test
    void test_getVC_TLT_MRR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TLT_MRR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TLT_MRR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TLT_MRR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TLT_MRR_CSOChange(int value) {
                onVC_TLT_MRR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TLT_MRR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TLT_MRR_CSO, 0, errno);
            manager.unregisterVC_TLT_MRR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TLT_MRR_CSOChange.result);
    }

    @Test
    void test_getVC_TORQUE_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TORQUE_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TORQUE_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TORQUE_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TORQUE_CSOChange(int value) {
                onVC_TORQUE_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TORQUE_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TORQUE_CSO, 0, errno);
            manager.unregisterVC_TORQUE_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TORQUE_CSOChange.result);
    }

    @Test
    void test_getVC_TPMS_Configuration() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TPMS_Configuration());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TPMS_Configuration() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TPMS_ConfigurationChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TPMS_ConfigurationChange(int value) {
                onVC_TPMS_ConfigurationChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TPMS_ConfigurationChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TPMS_Configuration, 0, errno);
            manager.unregisterVC_TPMS_ConfigurationChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TPMS_ConfigurationChange.result);
    }

    @Test
    void test_getVC_TrailerTPM_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TrailerTPM_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TrailerTPM_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TrailerTPM_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TrailerTPM_PrsntChange(int value) {
                onVC_TrailerTPM_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TrailerTPM_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TrailerTPM_Prsnt, 0, errno);
            manager.unregisterVC_TrailerTPM_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TrailerTPM_PrsntChange.result);
    }

    @Test
    void test_getVC_Trans_Equipped() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_Trans_Equipped());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Trans_Equipped() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Trans_EquippedChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Trans_EquippedChange(int value) {
                onVC_Trans_EquippedChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Trans_EquippedChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Trans_Equipped, 0, errno);
            manager.unregisterVC_Trans_EquippedChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Trans_EquippedChange.result);
    }

    @Test
    void test_getVC_Trans_N_Hold_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_Trans_N_Hold_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_Trans_N_Hold_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_Trans_N_Hold_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_Trans_N_Hold_PrsntChange(int value) {
                onVC_Trans_N_Hold_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_Trans_N_Hold_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_Trans_N_Hold_Prsnt, 0, errno);
            manager.unregisterVC_Trans_N_Hold_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_Trans_N_Hold_PrsntChange.result);
    }

    @Test
    void test_getVC_TransType() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TransType());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TransType() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TransTypeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TransTypeChange(int value) {
                onVC_TransTypeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TransTypeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TransType, 0, errno);
            manager.unregisterVC_TransTypeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TransTypeChange.result);
    }

    @Test
    void test_getVC_TRLR_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TRLR_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TRLR_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TRLR_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TRLR_CSOChange(int value) {
                onVC_TRLR_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TRLR_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TRLR_CSO, 0, errno);
            manager.unregisterVC_TRLR_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TRLR_CSOChange.result);
    }

    @Test
    void test_getVC_TRLR_NAME_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TRLR_NAME_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TRLR_NAME_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TRLR_NAME_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TRLR_NAME_CSOChange(int value) {
                onVC_TRLR_NAME_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TRLR_NAME_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TRLR_NAME_CSO, 0, errno);
            manager.unregisterVC_TRLR_NAME_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TRLR_NAME_CSOChange.result);
    }

    @Test
    void test_getVC_TRLR_TYPE_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TRLR_TYPE_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TRLR_TYPE_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TRLR_TYPE_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TRLR_TYPE_CSOChange(int value) {
                onVC_TRLR_TYPE_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TRLR_TYPE_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TRLR_TYPE_CSO, 0, errno);
            manager.unregisterVC_TRLR_TYPE_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TRLR_TYPE_CSOChange.result);
    }

    @Test
    void test_getVC_TRNS_MD_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TRNS_MD_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TRNS_MD_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TRNS_MD_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TRNS_MD_CSOChange(int value) {
                onVC_TRNS_MD_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TRNS_MD_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TRNS_MD_CSO, 0, errno);
            manager.unregisterVC_TRNS_MD_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TRNS_MD_CSOChange.result);
    }

    @Test
    void test_getVC_TrnsDrvMdPrsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TrnsDrvMdPrsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TrnsDrvMdPrsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TrnsDrvMdPrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TrnsDrvMdPrsntChange(int value) {
                onVC_TrnsDrvMdPrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TrnsDrvMdPrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TrnsDrvMdPrsnt, 0, errno);
            manager.unregisterVC_TrnsDrvMdPrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TrnsDrvMdPrsntChange.result);
    }

    @Test
    void test_getVC_TSBM_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_TSBM_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_TSBM_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_TSBM_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_TSBM_PrsntChange(int value) {
                onVC_TSBM_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_TSBM_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_TSBM_Prsnt, 0, errno);
            manager.unregisterVC_TSBM_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_TSBM_PrsntChange.result);
    }

    @Test
    void test_getVC_UNIT_SET_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_UNIT_SET_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_UNIT_SET_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_UNIT_SET_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_UNIT_SET_CSOChange(int value) {
                onVC_UNIT_SET_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_UNIT_SET_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_UNIT_SET_CSO, 0, errno);
            manager.unregisterVC_UNIT_SET_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_UNIT_SET_CSOChange.result);
    }

    @Test
    void test_getVC_US_METRIC_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_US_METRIC_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_US_METRIC_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_US_METRIC_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_US_METRIC_CSOChange(int value) {
                onVC_US_METRIC_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_US_METRIC_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_US_METRIC_CSO, 0, errno);
            manager.unregisterVC_US_METRIC_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_US_METRIC_CSOChange.result);
    }

    @Test
    void test_getVC_VEH_BRAND() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VEH_BRAND());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VEH_BRAND() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VEH_BRANDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VEH_BRANDChange(int value) {
                onVC_VEH_BRANDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VEH_BRANDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VEH_BRAND, 0, errno);
            manager.unregisterVC_VEH_BRANDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VEH_BRANDChange.result);
    }

    @Test
    void test_getVC_VEH_LINE() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VEH_LINE());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VEH_LINE() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VEH_LINEChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VEH_LINEChange(int value) {
                onVC_VEH_LINEChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VEH_LINEChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VEH_LINE, 0, errno);
            manager.unregisterVC_VEH_LINEChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VEH_LINEChange.result);
    }

    @Test
    void test_getVC_VehCfg1_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VehCfg1_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VehCfg1_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VehCfg1_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VehCfg1_StatChange(int value) {
                onVC_VehCfg1_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VehCfg1_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VehCfg1_Stat, 0, errno);
            manager.unregisterVC_VehCfg1_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VehCfg1_StatChange.result);
    }

    @Test
    void test_getVC_VehCfg2_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VehCfg2_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VehCfg2_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VehCfg2_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VehCfg2_StatChange(int value) {
                onVC_VehCfg2_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VehCfg2_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VehCfg2_Stat, 0, errno);
            manager.unregisterVC_VehCfg2_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VehCfg2_StatChange.result);
    }

    @Test
    void test_getVC_VehCfg3_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VehCfg3_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VehCfg3_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VehCfg3_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VehCfg3_StatChange(int value) {
                onVC_VehCfg3_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VehCfg3_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VehCfg3_Stat, 0, errno);
            manager.unregisterVC_VehCfg3_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VehCfg3_StatChange.result);
    }

    @Test
    void test_getVC_VehCfg4_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VehCfg4_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VehCfg4_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VehCfg4_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VehCfg4_StatChange(int value) {
                onVC_VehCfg4_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VehCfg4_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VehCfg4_Stat, 0, errno);
            manager.unregisterVC_VehCfg4_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VehCfg4_StatChange.result);
    }

    @Test
    void test_getVC_VehCfg5_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VehCfg5_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VehCfg5_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VehCfg5_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VehCfg5_StatChange(int value) {
                onVC_VehCfg5_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VehCfg5_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VehCfg5_Stat, 0, errno);
            manager.unregisterVC_VehCfg5_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VehCfg5_StatChange.result);
    }

    @Test
    void test_getVC_VehCfg6_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VehCfg6_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VehCfg6_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VehCfg6_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VehCfg6_StatChange(int value) {
                onVC_VehCfg6_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VehCfg6_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VehCfg6_Stat, 0, errno);
            manager.unregisterVC_VehCfg6_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VehCfg6_StatChange.result);
    }

    @Test
    void test_getVC_VehCfg7_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VehCfg7_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VehCfg7_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VehCfg7_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VehCfg7_StatChange(int value) {
                onVC_VehCfg7_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VehCfg7_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VehCfg7_Stat, 0, errno);
            manager.unregisterVC_VehCfg7_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VehCfg7_StatChange.result);
    }

    @Test
    void test_getVC_VehCfgCSO1_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VehCfgCSO1_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VehCfgCSO1_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VehCfgCSO1_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VehCfgCSO1_StatChange(int value) {
                onVC_VehCfgCSO1_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VehCfgCSO1_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VehCfgCSO1_Stat, 0, errno);
            manager.unregisterVC_VehCfgCSO1_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VehCfgCSO1_StatChange.result);
    }

    @Test
    void test_getVC_VehCfgCSO2_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_VehCfgCSO2_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_VehCfgCSO2_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_VehCfgCSO2_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_VehCfgCSO2_StatChange(int value) {
                onVC_VehCfgCSO2_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_VehCfgCSO2_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_VehCfgCSO2_Stat, 0, errno);
            manager.unregisterVC_VehCfgCSO2_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_VehCfgCSO2_StatChange.result);
    }

    @Test
    void test_getVC_WHL_ALGN_CSO() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_WHL_ALGN_CSO());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_WHL_ALGN_CSO() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_WHL_ALGN_CSOChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_WHL_ALGN_CSOChange(int value) {
                onVC_WHL_ALGN_CSOChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_WHL_ALGN_CSOChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_WHL_ALGN_CSO, 0, errno);
            manager.unregisterVC_WHL_ALGN_CSOChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_WHL_ALGN_CSOChange.result);
    }

    @Test
    void test_getVC_WHL_BASE() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_WHL_BASE());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_WHL_BASE() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_WHL_BASEChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_WHL_BASEChange(int value) {
                onVC_WHL_BASEChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_WHL_BASEChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_WHL_BASE, 0, errno);
            manager.unregisterVC_WHL_BASEChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_WHL_BASEChange.result);
    }

    @Test
    void test_getVC_WIN_EXPR_FEAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_WIN_EXPR_FEAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_WIN_EXPR_FEAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_WIN_EXPR_FEATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_WIN_EXPR_FEATChange(int value) {
                onVC_WIN_EXPR_FEATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_WIN_EXPR_FEATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_WIN_EXPR_FEAT, 0, errno);
            manager.unregisterVC_WIN_EXPR_FEATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_WIN_EXPR_FEATChange.result);
    }

    @Test
    void test_getVC_WTS_Prsnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_WTS_Prsnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_WTS_Prsnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_WTS_PrsntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_WTS_PrsntChange(int value) {
                onVC_WTS_PrsntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_WTS_PrsntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_WTS_Prsnt, 0, errno);
            manager.unregisterVC_WTS_PrsntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_WTS_PrsntChange.result);
    }

    @Test
    void test_getVC_XWD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getVC_XWD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeVC_XWD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onVC_XWDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleConfigManager.FcaIVehicleConfigManagerCallback cb = new IVehicleConfigManager.FcaIVehicleConfigManagerCallback() {
            @Override
            public void onVC_XWDChange(int value) {
                onVC_XWDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleConfigManager manager = new VehicleConfigManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerVC_XWDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.VC_XWD, 0, errno);
            manager.unregisterVC_XWDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onVC_XWDChange.result);
    }

}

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
import com.fca.uconnect.managers.IEVManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EVManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getBatPwrUsage() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBatPwrUsage());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBatPwrUsage() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatPwrUsageChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBatPwrUsageChange(int value) {
                onBatPwrUsageChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatPwrUsageChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BatPwrUsage, 0.0f, errno);
            manager.unregisterBatPwrUsageChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatPwrUsageChange.result);
    }

    @Test
    void test_getBatPwrUsageDisp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBatPwrUsageDisp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBatPwrUsageDisp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatPwrUsageDispChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBatPwrUsageDispChange(int value) {
                onBatPwrUsageDispChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatPwrUsageDispChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BatPwrUsageDisp, 0.0f, errno);
            manager.unregisterBatPwrUsageDispChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatPwrUsageDispChange.result);
    }

    @Test
    void test_setBatt_CabinPriority1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetBatt_CabinPriority1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setBatt_CabinPriority1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Batt_CabinPriority1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getBatt_CabinPriority1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBatt_CabinPriority1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBatt_CabinPriority1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatt_CabinPriority1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBatt_CabinPriority1_StsChange(int value) {
                onBatt_CabinPriority1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatt_CabinPriority1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Batt_CabinPriority1_Sts, 0, errno);
            manager.unregisterBatt_CabinPriority1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatt_CabinPriority1_StsChange.result);
    }

    @Test
    void test_setBatt_CabinPriority2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetBatt_CabinPriority2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setBatt_CabinPriority2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Batt_CabinPriority2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getBatt_CabinPriority2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBatt_CabinPriority2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBatt_CabinPriority2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatt_CabinPriority2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBatt_CabinPriority2_StsChange(int value) {
                onBatt_CabinPriority2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatt_CabinPriority2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Batt_CabinPriority2_Sts, 0, errno);
            manager.unregisterBatt_CabinPriority2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatt_CabinPriority2_StsChange.result);
    }

    @Test
    void test_setBatt_CabinPriority3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetBatt_CabinPriority3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setBatt_CabinPriority3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Batt_CabinPriority3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getBatt_CabinPriority3_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBatt_CabinPriority3_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBatt_CabinPriority3_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatt_CabinPriority3_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBatt_CabinPriority3_StsChange(int value) {
                onBatt_CabinPriority3_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatt_CabinPriority3_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Batt_CabinPriority3_Sts, 0.0f, errno);
            manager.unregisterBatt_CabinPriority3_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatt_CabinPriority3_StsChange.result);
    }

    @Test
    void test_getBattery_charge_stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBattery_charge_stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBattery_charge_stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBattery_charge_statChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBattery_charge_statChange(int value) {
                onBattery_charge_statChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBattery_charge_statChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Battery_charge_stat, 0, errno);
            manager.unregisterBattery_charge_statChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBattery_charge_statChange.result);
    }

    @Test
    void test_getBattery_Volt_2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBattery_Volt_2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBattery_Volt_2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBattery_Volt_2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBattery_Volt_2Change(int value) {
                onBattery_Volt_2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBattery_Volt_2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Battery_Volt_2, 0.0f, errno);
            manager.unregisterBattery_Volt_2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBattery_Volt_2Change.result);
    }

    @Test
    void test_getBatteryCurrentLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getBatteryCurrentLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBatteryCurrentLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatteryCurrentLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBatteryCurrentLevelChange(float value) {
                onBatteryCurrentLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatteryCurrentLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BatteryCurrentLevel, 0.0f, errno);
            manager.unregisterBatteryCurrentLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatteryCurrentLevelChange.result);
    }

    @Test
    void test_getBatteryPowerUse_Display() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBatteryPowerUse_Display());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBatteryPowerUse_Display() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatteryPowerUse_DisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBatteryPowerUse_DisplayChange(int value) {
                onBatteryPowerUse_DisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatteryPowerUse_DisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BatteryPowerUse_Display, 0.0f, errno);
            manager.unregisterBatteryPowerUse_DisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatteryPowerUse_DisplayChange.result);
    }

    @Test
    void test_getBatteryPowerUse_DisplayV() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBatteryPowerUse_DisplayV());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBatteryPowerUse_DisplayV() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatteryPowerUse_DisplayVChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBatteryPowerUse_DisplayVChange(int value) {
                onBatteryPowerUse_DisplayVChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatteryPowerUse_DisplayVChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BatteryPowerUse_DisplayV, 0, errno);
            manager.unregisterBatteryPowerUse_DisplayVChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatteryPowerUse_DisplayVChange.result);
    }

    @Test
    void test_getBatteryVoltageLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getBatteryVoltageLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBatteryVoltageLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatteryVoltageLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBatteryVoltageLevelChange(float value) {
                onBatteryVoltageLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatteryVoltageLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BatteryVoltageLevel, 0.0f, errno);
            manager.unregisterBatteryVoltageLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatteryVoltageLevelChange.result);
    }

    @Test
    void test_getBattPowerUse_Display() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBattPowerUse_Display());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBattPowerUse_Display() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBattPowerUse_DisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBattPowerUse_DisplayChange(int value) {
                onBattPowerUse_DisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBattPowerUse_DisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BattPowerUse_Display, 0.0f, errno);
            manager.unregisterBattPowerUse_DisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBattPowerUse_DisplayChange.result);
    }

    @Test
    void test_getBPCMCellOverWrn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBPCMCellOverWrn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBPCMCellOverWrn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBPCMCellOverWrnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBPCMCellOverWrnChange(int value) {
                onBPCMCellOverWrnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBPCMCellOverWrnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BPCMCellOverWrn, 0, errno);
            manager.unregisterBPCMCellOverWrnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBPCMCellOverWrnChange.result);
    }

    @Test
    void test_getBPCMCellUnderWrn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBPCMCellUnderWrn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBPCMCellUnderWrn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBPCMCellUnderWrnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBPCMCellUnderWrnChange(int value) {
                onBPCMCellUnderWrnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBPCMCellUnderWrnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BPCMCellUnderWrn, 0, errno);
            manager.unregisterBPCMCellUnderWrnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBPCMCellUnderWrnChange.result);
    }

    @Test
    void test_getBPCMHighSOCWrn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBPCMHighSOCWrn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBPCMHighSOCWrn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBPCMHighSOCWrnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBPCMHighSOCWrnChange(int value) {
                onBPCMHighSOCWrnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBPCMHighSOCWrnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BPCMHighSOCWrn, 0, errno);
            manager.unregisterBPCMHighSOCWrnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBPCMHighSOCWrnChange.result);
    }

    @Test
    void test_getBPCMInsulWrn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBPCMInsulWrn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBPCMInsulWrn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBPCMInsulWrnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBPCMInsulWrnChange(int value) {
                onBPCMInsulWrnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBPCMInsulWrnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BPCMInsulWrn, 0, errno);
            manager.unregisterBPCMInsulWrnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBPCMInsulWrnChange.result);
    }

    @Test
    void test_getBPCMMaxTempWrn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBPCMMaxTempWrn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBPCMMaxTempWrn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBPCMMaxTempWrnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBPCMMaxTempWrnChange(int value) {
                onBPCMMaxTempWrnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBPCMMaxTempWrnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BPCMMaxTempWrn, 0, errno);
            manager.unregisterBPCMMaxTempWrnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBPCMMaxTempWrnChange.result);
    }

    @Test
    void test_getBPCMOverChrgWrn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBPCMOverChrgWrn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBPCMOverChrgWrn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBPCMOverChrgWrnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBPCMOverChrgWrnChange(int value) {
                onBPCMOverChrgWrnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBPCMOverChrgWrnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BPCMOverChrgWrn, 0, errno);
            manager.unregisterBPCMOverChrgWrnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBPCMOverChrgWrnChange.result);
    }

    @Test
    void test_getBPCMOverVoltWrn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBPCMOverVoltWrn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBPCMOverVoltWrn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBPCMOverVoltWrnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBPCMOverVoltWrnChange(int value) {
                onBPCMOverVoltWrnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBPCMOverVoltWrnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BPCMOverVoltWrn, 0, errno);
            manager.unregisterBPCMOverVoltWrnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBPCMOverVoltWrnChange.result);
    }

    @Test
    void test_getBPCMSOCLowWrn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBPCMSOCLowWrn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBPCMSOCLowWrn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBPCMSOCLowWrnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onBPCMSOCLowWrnChange(int value) {
                onBPCMSOCLowWrnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBPCMSOCLowWrnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BPCMSOCLowWrn, 0, errno);
            manager.unregisterBPCMSOCLowWrnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBPCMSOCLowWrnChange.result);
    }

    @Test
    void test_getCabinPreCondReqStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCabinPreCondReqStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCabinPreCondReqStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCabinPreCondReqStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onCabinPreCondReqStatChange(int value) {
                onCabinPreCondReqStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCabinPreCondReqStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CabinPreCondReqStat, 0, errno);
            manager.unregisterCabinPreCondReqStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCabinPreCondReqStatChange.result);
    }

    @Test
    void test_setChargeNow() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetChargeNowFailed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setChargeNow(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ChargeNow);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setChargeUntilFull1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetChargeUntilFull1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setChargeUntilFull1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ChargeUntilFull1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getChargeUntilFull1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getChargeUntilFull1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeChargeUntilFull1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onChargeUntilFull1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onChargeUntilFull1_StsChange(int value) {
                onChargeUntilFull1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerChargeUntilFull1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ChargeUntilFull1_Sts, 0.0f, errno);
            manager.unregisterChargeUntilFull1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onChargeUntilFull1_StsChange.result);
    }

    @Test
    void test_setChargeUntilFull2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetChargeUntilFull2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setChargeUntilFull2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ChargeUntilFull2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getChargeUntilFull2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getChargeUntilFull2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeChargeUntilFull2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onChargeUntilFull2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onChargeUntilFull2_StsChange(int value) {
                onChargeUntilFull2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerChargeUntilFull2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ChargeUntilFull2_Sts, 0.0f, errno);
            manager.unregisterChargeUntilFull2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onChargeUntilFull2_StsChange.result);
    }

    @Test
    void test_setChargeUntilFull3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetChargeUntilFull3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setChargeUntilFull3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ChargeUntilFull3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getChargeUntilFull3_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getChargeUntilFull3_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeChargeUntilFull3_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onChargeUntilFull3_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onChargeUntilFull3_StsChange(int value) {
                onChargeUntilFull3_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerChargeUntilFull3_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ChargeUntilFull3_Sts, 0.0f, errno);
            manager.unregisterChargeUntilFull3_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onChargeUntilFull3_StsChange.result);
    }

    @Test
    void test_getChargingDestinationPwr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getChargingDestinationPwr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeChargingDestinationPwr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onChargingDestinationPwrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onChargingDestinationPwrChange(int value) {
                onChargingDestinationPwrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerChargingDestinationPwrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ChargingDestinationPwr, 0.0f, errno);
            manager.unregisterChargingDestinationPwrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onChargingDestinationPwrChange.result);
    }

    @Test
    void test_getChargingDestinationVoltage() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getChargingDestinationVoltage());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeChargingDestinationVoltage() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onChargingDestinationVoltageChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onChargingDestinationVoltageChange(int value) {
                onChargingDestinationVoltageChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerChargingDestinationVoltageChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ChargingDestinationVoltage, 0.0f, errno);
            manager.unregisterChargingDestinationVoltageChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onChargingDestinationVoltageChange.result);
    }

    @Test
    void test_getChargingLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getChargingLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeChargingLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onChargingLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onChargingLevelChange(int value) {
                onChargingLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerChargingLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ChargingLevel, 0, errno);
            manager.unregisterChargingLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onChargingLevelChange.result);
    }

    @Test
    void test_getChargingSysSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getChargingSysSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeChargingSysSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onChargingSysStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onChargingSysStsChange(int value) {
                onChargingSysStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerChargingSysStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ChargingSysSts, 0, errno);
            manager.unregisterChargingSysStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onChargingSysStsChange.result);
    }

    @Test
    void test_getDC_EstChargeTime1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDC_EstChargeTime1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDC_EstChargeTime1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDC_EstChargeTime1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onDC_EstChargeTime1Change(int value) {
                onDC_EstChargeTime1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDC_EstChargeTime1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.DC_EstChargeTime1, 0.0f, errno);
            manager.unregisterDC_EstChargeTime1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDC_EstChargeTime1Change.result);
    }

    @Test
    void test_getDC_EstChargeTime2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDC_EstChargeTime2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDC_EstChargeTime2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDC_EstChargeTime2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onDC_EstChargeTime2Change(int value) {
                onDC_EstChargeTime2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDC_EstChargeTime2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.DC_EstChargeTime2, 0.0f, errno);
            manager.unregisterDC_EstChargeTime2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDC_EstChargeTime2Change.result);
    }

    @Test
    void test_getDC_PwrLev() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDC_PwrLev());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDC_PwrLev() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDC_PwrLevChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onDC_PwrLevChange(int value) {
                onDC_PwrLevChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDC_PwrLevChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DC_PwrLev, 0, errno);
            manager.unregisterDC_PwrLevChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDC_PwrLevChange.result);
    }

    @Test
    void test_setDC_PwrLev_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetDC_PwrLev_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setDC_PwrLev_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.DC_PwrLev_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getDistanceToCharge() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDistanceToCharge());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDistanceToCharge() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDistanceToChargeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onDistanceToChargeChange(int value) {
                onDistanceToChargeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDistanceToChargeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DistanceToCharge, 0, errno);
            manager.unregisterDistanceToChargeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDistanceToChargeChange.result);
    }

    @Test
    void test_setDo_Not_Repeat1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetDo_Not_Repeat1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setDo_Not_Repeat1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Do_Not_Repeat1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getDo_Not_Repeat1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDo_Not_Repeat1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDo_Not_Repeat1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDo_Not_Repeat1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onDo_Not_Repeat1_StsChange(int value) {
                onDo_Not_Repeat1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDo_Not_Repeat1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Do_Not_Repeat1_Sts, 0.0f, errno);
            manager.unregisterDo_Not_Repeat1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDo_Not_Repeat1_StsChange.result);
    }

    @Test
    void test_setDo_Not_Repeat2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetDo_Not_Repeat2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setDo_Not_Repeat2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Do_Not_Repeat2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getDo_Not_Repeat2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDo_Not_Repeat2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDo_Not_Repeat2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDo_Not_Repeat2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onDo_Not_Repeat2_StsChange(int value) {
                onDo_Not_Repeat2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDo_Not_Repeat2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Do_Not_Repeat2_Sts, 0.0f, errno);
            manager.unregisterDo_Not_Repeat2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDo_Not_Repeat2_StsChange.result);
    }

    @Test
    void test_setDo_Not_Repeat3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetDo_Not_Repeat3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setDo_Not_Repeat3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Do_Not_Repeat3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getDo_Not_Repeat3_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDo_Not_Repeat3_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDo_Not_Repeat3_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDo_Not_Repeat3_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onDo_Not_Repeat3_StsChange(int value) {
                onDo_Not_Repeat3_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDo_Not_Repeat3_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Do_Not_Repeat3_Sts, 0.0f, errno);
            manager.unregisterDo_Not_Repeat3_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDo_Not_Repeat3_StsChange.result);
    }

    @Test
    void test_getECharge_SOC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getECharge_SOC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeECharge_SOC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onECharge_SOCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onECharge_SOCChange(int value) {
                onECharge_SOCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerECharge_SOCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ECharge_SOC, 0, errno);
            manager.unregisterECharge_SOCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onECharge_SOCChange.result);
    }

    @Test
    void test_setEcharge_SOC_req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetEcharge_SOC_reqFailed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEcharge_SOC_req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Echarge_SOC_req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getElectric_Dist_Kilometers() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getElectric_Dist_Kilometers());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeElectric_Dist_Kilometers() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onElectric_Dist_KilometersChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onElectric_Dist_KilometersChange(int value) {
                onElectric_Dist_KilometersChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerElectric_Dist_KilometersChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Electric_Dist_Kilometers, 0.0f, errno);
            manager.unregisterElectric_Dist_KilometersChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onElectric_Dist_KilometersChange.result);
    }

    @Test
    void test_getElectric_Dist_Miles() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getElectric_Dist_Miles());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeElectric_Dist_Miles() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onElectric_Dist_MilesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onElectric_Dist_MilesChange(int value) {
                onElectric_Dist_MilesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerElectric_Dist_MilesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Electric_Dist_Miles, 0.0f, errno);
            manager.unregisterElectric_Dist_MilesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onElectric_Dist_MilesChange.result);
    }

    @Test
    void test_setEnable_Schedule1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetEnable_Schedule1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnable_Schedule1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Enable_Schedule1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setEnable_Schedule2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetEnable_Schedule2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnable_Schedule2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Enable_Schedule2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setEnable_Schedule3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetEnable_Schedule3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnable_Schedule3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Enable_Schedule3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setEnd_Time_Hr1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetEnd_Time_Hr1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnd_Time_Hr1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.End_Time_Hr1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEnd_Time_Hr1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEnd_Time_Hr1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEnd_Time_Hr1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEnd_Time_Hr1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEnd_Time_Hr1_StsChange(int value) {
                onEnd_Time_Hr1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEnd_Time_Hr1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.End_Time_Hr1_Sts, 0.0f, errno);
            manager.unregisterEnd_Time_Hr1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEnd_Time_Hr1_StsChange.result);
    }

    @Test
    void test_setEnd_Time_Hr2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetEnd_Time_Hr2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnd_Time_Hr2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.End_Time_Hr2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEnd_Time_Hr2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEnd_Time_Hr2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEnd_Time_Hr2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEnd_Time_Hr2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEnd_Time_Hr2_StsChange(int value) {
                onEnd_Time_Hr2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEnd_Time_Hr2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.End_Time_Hr2_Sts, 0.0f, errno);
            manager.unregisterEnd_Time_Hr2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEnd_Time_Hr2_StsChange.result);
    }

    @Test
    void test_setEnd_Time_Hr3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetEnd_Time_Hr3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnd_Time_Hr3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.End_Time_Hr3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEnd_Time_Hr3_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEnd_Time_Hr3_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEnd_Time_Hr3_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEnd_Time_Hr3_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEnd_Time_Hr3_StsChange(int value) {
                onEnd_Time_Hr3_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEnd_Time_Hr3_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.End_Time_Hr3_Sts, 0.0f, errno);
            manager.unregisterEnd_Time_Hr3_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEnd_Time_Hr3_StsChange.result);
    }

    @Test
    void test_setEnd_Time_Min1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetEnd_Time_Min1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnd_Time_Min1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.End_Time_Min1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEnd_Time_Min1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEnd_Time_Min1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEnd_Time_Min1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEnd_Time_Min1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEnd_Time_Min1_StsChange(int value) {
                onEnd_Time_Min1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEnd_Time_Min1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.End_Time_Min1_Sts, 0.0f, errno);
            manager.unregisterEnd_Time_Min1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEnd_Time_Min1_StsChange.result);
    }

    @Test
    void test_setEnd_Time_Min2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetEnd_Time_Min2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnd_Time_Min2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.End_Time_Min2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEnd_Time_Min2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEnd_Time_Min2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEnd_Time_Min2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEnd_Time_Min2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEnd_Time_Min2_StsChange(int value) {
                onEnd_Time_Min2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEnd_Time_Min2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.End_Time_Min2_Sts, 0.0f, errno);
            manager.unregisterEnd_Time_Min2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEnd_Time_Min2_StsChange.result);
    }

    @Test
    void test_setEnd_Time_Min3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetEnd_Time_Min3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnd_Time_Min3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.End_Time_Min3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEnd_Time_Min3_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEnd_Time_Min3_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEnd_Time_Min3_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEnd_Time_Min3_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEnd_Time_Min3_StsChange(int value) {
                onEnd_Time_Min3_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEnd_Time_Min3_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.End_Time_Min3_Sts, 0.0f, errno);
            manager.unregisterEnd_Time_Min3_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEnd_Time_Min3_StsChange.result);
    }

    @Test
    void test_getEnginePowerUse_Display() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEnginePowerUse_Display());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEnginePowerUse_Display() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEnginePowerUse_DisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEnginePowerUse_DisplayChange(int value) {
                onEnginePowerUse_DisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEnginePowerUse_DisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EnginePowerUse_Display, 0.0f, errno);
            manager.unregisterEnginePowerUse_DisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEnginePowerUse_DisplayChange.result);
    }

    @Test
    void test_getESave() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getESave());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeESave() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onESaveChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onESaveChange(int value) {
                onESaveChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerESaveChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ESave, 0, errno);
            manager.unregisterESaveChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onESaveChange.result);
    }

    @Test
    void test_setESaveReq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetESaveReqFailed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setESaveReq(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.ESaveReq);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getESS_ENG_ST_PHEV() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getESS_ENG_ST_PHEV());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeESS_ENG_ST_PHEV() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onESS_ENG_ST_PHEVChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onESS_ENG_ST_PHEVChange(int value) {
                onESS_ENG_ST_PHEVChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerESS_ENG_ST_PHEVChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ESS_ENG_ST_PHEV, 0, errno);
            manager.unregisterESS_ENG_ST_PHEVChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onESS_ENG_ST_PHEVChange.result);
    }

    @Test
    void test_getEst_HVBatSOC_HCP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getEst_HVBatSOC_HCP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEst_HVBatSOC_HCP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEst_HVBatSOC_HCPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEst_HVBatSOC_HCPChange(float value) {
                onEst_HVBatSOC_HCPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEst_HVBatSOC_HCPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Est_HVBatSOC_HCP, 0.0f, errno);
            manager.unregisterEst_HVBatSOC_HCPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEst_HVBatSOC_HCPChange.result);
    }

    @Test
    void test_getEst_HVBatSOC_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getEst_HVBatSOC_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEst_HVBatSOC_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEst_HVBatSOC_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEst_HVBatSOC_VDCMChange(float value) {
                onEst_HVBatSOC_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEst_HVBatSOC_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Est_HVBatSOC_VDCM, 0.0f, errno);
            manager.unregisterEst_HVBatSOC_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEst_HVBatSOC_VDCMChange.result);
    }

    @Test
    void test_getEst_Range() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEst_Range());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEst_Range() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEst_RangeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEst_RangeChange(int value) {
                onEst_RangeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEst_RangeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Est_Range, 0, errno);
            manager.unregisterEst_RangeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEst_RangeChange.result);
    }

    @Test
    void test_getEst_Range_ChrgStopTime() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getEst_Range_ChrgStopTime());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEst_Range_ChrgStopTime() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEst_Range_ChrgStopTimeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEst_Range_ChrgStopTimeChange(float value) {
                onEst_Range_ChrgStopTimeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEst_Range_ChrgStopTimeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Est_Range_ChrgStopTime, 0.0f, errno);
            manager.unregisterEst_Range_ChrgStopTimeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEst_Range_ChrgStopTimeChange.result);
    }

    @Test
    void test_getEst_Range_Long() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEst_Range_Long());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEst_Range_Long() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEst_Range_LongChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEst_Range_LongChange(int value) {
                onEst_Range_LongChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEst_Range_LongChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Est_Range_Long, 0, errno);
            manager.unregisterEst_Range_LongChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEst_Range_LongChange.result);
    }

    @Test
    void test_getEstTimeofChrg_DC_Fast_100() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEstTimeofChrg_DC_Fast_100());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEstTimeofChrg_DC_Fast_100() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEstTimeofChrg_DC_Fast_100Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEstTimeofChrg_DC_Fast_100Change(int value) {
                onEstTimeofChrg_DC_Fast_100Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEstTimeofChrg_DC_Fast_100Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EstTimeofChrg_DC_Fast_100, 0.0f, errno);
            manager.unregisterEstTimeofChrg_DC_Fast_100Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEstTimeofChrg_DC_Fast_100Change.result);
    }

    @Test
    void test_getEstTimeofChrg_DC_Fast_80() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEstTimeofChrg_DC_Fast_80());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEstTimeofChrg_DC_Fast_80() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEstTimeofChrg_DC_Fast_80Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEstTimeofChrg_DC_Fast_80Change(int value) {
                onEstTimeofChrg_DC_Fast_80Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEstTimeofChrg_DC_Fast_80Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EstTimeofChrg_DC_Fast_80, 0.0f, errno);
            manager.unregisterEstTimeofChrg_DC_Fast_80Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEstTimeofChrg_DC_Fast_80Change.result);
    }

    @Test
    void test_getEstTimeofChrg_Lv1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEstTimeofChrg_Lv1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEstTimeofChrg_Lv1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEstTimeofChrg_Lv1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEstTimeofChrg_Lv1Change(int value) {
                onEstTimeofChrg_Lv1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEstTimeofChrg_Lv1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EstTimeofChrg_Lv1, 0.0f, errno);
            manager.unregisterEstTimeofChrg_Lv1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEstTimeofChrg_Lv1Change.result);
    }

    @Test
    void test_getEstTimeofChrg_Lv2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEstTimeofChrg_Lv2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEstTimeofChrg_Lv2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEstTimeofChrg_Lv2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onEstTimeofChrg_Lv2Change(int value) {
                onEstTimeofChrg_Lv2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEstTimeofChrg_Lv2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EstTimeofChrg_Lv2, 0.0f, errno);
            manager.unregisterEstTimeofChrg_Lv2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEstTimeofChrg_Lv2Change.result);
    }

    @Test
    void test_getGas_Range() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGas_Range());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGas_Range() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGas_RangeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onGas_RangeChange(int value) {
                onGas_RangeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGas_RangeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Gas_Range, 0.0f, errno);
            manager.unregisterGas_RangeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGas_RangeChange.result);
    }

    @Test
    void test_getHEV_EVT_MD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHEV_EVT_MD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHEV_EVT_MD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHEV_EVT_MDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHEV_EVT_MDChange(int value) {
                onHEV_EVT_MDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHEV_EVT_MDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HEV_EVT_MD, 0, errno);
            manager.unregisterHEV_EVT_MDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHEV_EVT_MDChange.result);
    }

    @Test
    void test_getHV_Battery_Capacity() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHV_Battery_Capacity());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHV_Battery_Capacity() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHV_Battery_CapacityChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHV_Battery_CapacityChange(int value) {
                onHV_Battery_CapacityChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHV_Battery_CapacityChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HV_Battery_Capacity, 0, errno);
            manager.unregisterHV_Battery_CapacityChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHV_Battery_CapacityChange.result);
    }

    @Test
    void test_getHVACPwrUsageDisp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVACPwrUsageDisp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVACPwrUsageDisp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVACPwrUsageDispChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVACPwrUsageDispChange(int value) {
                onHVACPwrUsageDispChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVACPwrUsageDispChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HVACPwrUsageDisp, 0.0f, errno);
            manager.unregisterHVACPwrUsageDispChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVACPwrUsageDispChange.result);
    }

    @Test
    void test_getHVBat_CoolantLvlLo() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVBat_CoolantLvlLo());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBat_CoolantLvlLo() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBat_CoolantLvlLoChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBat_CoolantLvlLoChange(int value) {
                onHVBat_CoolantLvlLoChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBat_CoolantLvlLoChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HVBat_CoolantLvlLo, 0, errno);
            manager.unregisterHVBat_CoolantLvlLoChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBat_CoolantLvlLoChange.result);
    }

    @Test
    void test_getHVBatCellVltMax() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getHVBatCellVltMax());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatCellVltMax() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatCellVltMaxChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatCellVltMaxChange(float value) {
                onHVBatCellVltMaxChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatCellVltMaxChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HVBatCellVltMax, 0.0f, errno);
            manager.unregisterHVBatCellVltMaxChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatCellVltMaxChange.result);
    }

    @Test
    void test_getHVBatCellVltMin() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getHVBatCellVltMin());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatCellVltMin() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatCellVltMinChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatCellVltMinChange(float value) {
                onHVBatCellVltMinChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatCellVltMinChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HVBatCellVltMin, 0.0f, errno);
            manager.unregisterHVBatCellVltMinChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatCellVltMinChange.result);
    }

    @Test
    void test_getHVBatCntctrStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVBatCntctrStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatCntctrStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatCntctrStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatCntctrStatChange(int value) {
                onHVBatCntctrStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatCntctrStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HVBatCntctrStat, 0, errno);
            manager.unregisterHVBatCntctrStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatCntctrStatChange.result);
    }

    @Test
    void test_getHVBatCrnt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getHVBatCrnt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatCrnt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatCrntChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatCrntChange(float value) {
                onHVBatCrntChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatCrntChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HVBatCrnt, 0.0f, errno);
            manager.unregisterHVBatCrntChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatCrntChange.result);
    }

    @Test
    void test_getHVBatIsolStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVBatIsolStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatIsolStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatIsolStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatIsolStatChange(int value) {
                onHVBatIsolStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatIsolStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HVBatIsolStat, 0, errno);
            manager.unregisterHVBatIsolStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatIsolStatChange.result);
    }

    @Test
    void test_getHVBatMod_NumMaxVlt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVBatMod_NumMaxVlt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatMod_NumMaxVlt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatMod_NumMaxVltChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatMod_NumMaxVltChange(int value) {
                onHVBatMod_NumMaxVltChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatMod_NumMaxVltChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HVBatMod_NumMaxVlt, 0, errno);
            manager.unregisterHVBatMod_NumMaxVltChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatMod_NumMaxVltChange.result);
    }

    @Test
    void test_getHVBatMod_NumMinVlt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVBatMod_NumMinVlt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatMod_NumMinVlt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatMod_NumMinVltChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatMod_NumMinVltChange(int value) {
                onHVBatMod_NumMinVltChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatMod_NumMinVltChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HVBatMod_NumMinVlt, 0, errno);
            manager.unregisterHVBatMod_NumMinVltChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatMod_NumMinVltChange.result);
    }

    @Test
    void test_getHVBatPk_CellNumMaxVlt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVBatPk_CellNumMaxVlt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatPk_CellNumMaxVlt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatPk_CellNumMaxVltChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatPk_CellNumMaxVltChange(int value) {
                onHVBatPk_CellNumMaxVltChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatPk_CellNumMaxVltChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HVBatPk_CellNumMaxVlt, 0.0f, errno);
            manager.unregisterHVBatPk_CellNumMaxVltChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatPk_CellNumMaxVltChange.result);
    }

    @Test
    void test_getHVBatPk_CellNumMinVlt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVBatPk_CellNumMinVlt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatPk_CellNumMinVlt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatPk_CellNumMinVltChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatPk_CellNumMinVltChange(int value) {
                onHVBatPk_CellNumMinVltChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatPk_CellNumMinVltChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HVBatPk_CellNumMinVlt, 0.0f, errno);
            manager.unregisterHVBatPk_CellNumMinVltChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatPk_CellNumMinVltChange.result);
    }

    @Test
    void test_getHVBatSOC_HCP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getHVBatSOC_HCP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatSOC_HCP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatSOC_HCPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatSOC_HCPChange(float value) {
                onHVBatSOC_HCPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatSOC_HCPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HVBatSOC_HCP, 0.0f, errno);
            manager.unregisterHVBatSOC_HCPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatSOC_HCPChange.result);
    }

    @Test
    void test_getHVBatSOCV_HCP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVBatSOCV_HCP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatSOCV_HCP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatSOCV_HCPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatSOCV_HCPChange(int value) {
                onHVBatSOCV_HCPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatSOCV_HCPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HVBatSOCV_HCP, 0, errno);
            manager.unregisterHVBatSOCV_HCPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatSOCV_HCPChange.result);
    }

    @Test
    void test_getHVBatSOH() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getHVBatSOH());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatSOH() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatSOHChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatSOHChange(float value) {
                onHVBatSOHChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatSOHChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HVBatSOH, 0.0f, errno);
            manager.unregisterHVBatSOHChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatSOHChange.result);
    }

    @Test
    void test_getHVBatteryTempForDisplay() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVBatteryTempForDisplay());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatteryTempForDisplay() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatteryTempForDisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatteryTempForDisplayChange(int value) {
                onHVBatteryTempForDisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatteryTempForDisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HVBatteryTempForDisplay, 0.0f, errno);
            manager.unregisterHVBatteryTempForDisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatteryTempForDisplayChange.result);
    }

    @Test
    void test_getHVBatVlt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getHVBatVlt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVBatVlt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVBatVltChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVBatVltChange(float value) {
                onHVBatVltChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVBatVltChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HVBatVlt, 0.0f, errno);
            manager.unregisterHVBatVltChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVBatVltChange.result);
    }

    @Test
    void test_getHVILWrn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVILWrn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVILWrn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVILWrnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHVILWrnChange(int value) {
                onHVILWrnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVILWrnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HVILWrn, 0, errno);
            manager.unregisterHVILWrnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVILWrnChange.result);
    }

    @Test
    void test_getHybrid_Dist_Kilometers() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHybrid_Dist_Kilometers());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHybrid_Dist_Kilometers() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHybrid_Dist_KilometersChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHybrid_Dist_KilometersChange(int value) {
                onHybrid_Dist_KilometersChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHybrid_Dist_KilometersChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Hybrid_Dist_Kilometers, 0.0f, errno);
            manager.unregisterHybrid_Dist_KilometersChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHybrid_Dist_KilometersChange.result);
    }

    @Test
    void test_getHybrid_Dist_Miles() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHybrid_Dist_Miles());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHybrid_Dist_Miles() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHybrid_Dist_MilesChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onHybrid_Dist_MilesChange(int value) {
                onHybrid_Dist_MilesChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHybrid_Dist_MilesChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Hybrid_Dist_Miles, 0.0f, errno);
            manager.unregisterHybrid_Dist_MilesChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHybrid_Dist_MilesChange.result);
    }

    @Test
    void test_getMCPA_MotorTempForDisplay() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMCPA_MotorTempForDisplay());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMCPA_MotorTempForDisplay() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMCPA_MotorTempForDisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onMCPA_MotorTempForDisplayChange(int value) {
                onMCPA_MotorTempForDisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMCPA_MotorTempForDisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.MCPA_MotorTempForDisplay, 0.0f, errno);
            manager.unregisterMCPA_MotorTempForDisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMCPA_MotorTempForDisplayChange.result);
    }

    @Test
    void test_getMCPB_MotorTempForDisplay() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMCPB_MotorTempForDisplay());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMCPB_MotorTempForDisplay() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMCPB_MotorTempForDisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onMCPB_MotorTempForDisplayChange(int value) {
                onMCPB_MotorTempForDisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMCPB_MotorTempForDisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.MCPB_MotorTempForDisplay, 0.0f, errno);
            manager.unregisterMCPB_MotorTempForDisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMCPB_MotorTempForDisplayChange.result);
    }

    @Test
    void test_getMCPC_MotorTempForDisplay() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMCPC_MotorTempForDisplay());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMCPC_MotorTempForDisplay() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMCPC_MotorTempForDisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onMCPC_MotorTempForDisplayChange(int value) {
                onMCPC_MotorTempForDisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMCPC_MotorTempForDisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.MCPC_MotorTempForDisplay, 0.0f, errno);
            manager.unregisterMCPC_MotorTempForDisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMCPC_MotorTempForDisplayChange.result);
    }

    @Test
    void test_getMotor1PowerUse_Display() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMotor1PowerUse_Display());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMotor1PowerUse_Display() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMotor1PowerUse_DisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onMotor1PowerUse_DisplayChange(int value) {
                onMotor1PowerUse_DisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMotor1PowerUse_DisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Motor1PowerUse_Display, 0.0f, errno);
            manager.unregisterMotor1PowerUse_DisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMotor1PowerUse_DisplayChange.result);
    }

    @Test
    void test_getMotor2PowerUse_Display() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMotor2PowerUse_Display());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMotor2PowerUse_Display() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMotor2PowerUse_DisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onMotor2PowerUse_DisplayChange(int value) {
                onMotor2PowerUse_DisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMotor2PowerUse_DisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Motor2PowerUse_Display, 0.0f, errno);
            manager.unregisterMotor2PowerUse_DisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMotor2PowerUse_DisplayChange.result);
    }

    @Test
    void test_getMotor3PowerUse_Display() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMotor3PowerUse_Display());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMotor3PowerUse_Display() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMotor3PowerUse_DisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onMotor3PowerUse_DisplayChange(int value) {
                onMotor3PowerUse_DisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMotor3PowerUse_DisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Motor3PowerUse_Display, 0.0f, errno);
            manager.unregisterMotor3PowerUse_DisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMotor3PowerUse_DisplayChange.result);
    }

    @Test
    void test_getMotorsPowerUse_Display() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMotorsPowerUse_Display());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMotorsPowerUse_Display() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMotorsPowerUse_DisplayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onMotorsPowerUse_DisplayChange(int value) {
                onMotorsPowerUse_DisplayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMotorsPowerUse_DisplayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.MotorsPowerUse_Display, 0.0f, errno);
            manager.unregisterMotorsPowerUse_DisplayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMotorsPowerUse_DisplayChange.result);
    }

    @Test
    void test_getNext_Charge_End_Time_Hr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNext_Charge_End_Time_Hr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNext_Charge_End_Time_Hr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNext_Charge_End_Time_HrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onNext_Charge_End_Time_HrChange(int value) {
                onNext_Charge_End_Time_HrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNext_Charge_End_Time_HrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Next_Charge_End_Time_Hr, 0.0f, errno);
            manager.unregisterNext_Charge_End_Time_HrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNext_Charge_End_Time_HrChange.result);
    }

    @Test
    void test_getNext_Charge_End_Time_Min() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNext_Charge_End_Time_Min());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNext_Charge_End_Time_Min() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNext_Charge_End_Time_MinChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onNext_Charge_End_Time_MinChange(int value) {
                onNext_Charge_End_Time_MinChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNext_Charge_End_Time_MinChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Next_Charge_End_Time_Min, 0.0f, errno);
            manager.unregisterNext_Charge_End_Time_MinChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNext_Charge_End_Time_MinChange.result);
    }

    @Test
    void test_getNext_Charge_EndDay() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNext_Charge_EndDay());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNext_Charge_EndDay() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNext_Charge_EndDayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onNext_Charge_EndDayChange(int value) {
                onNext_Charge_EndDayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNext_Charge_EndDayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Next_Charge_EndDay, 0, errno);
            manager.unregisterNext_Charge_EndDayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNext_Charge_EndDayChange.result);
    }

    @Test
    void test_getNext_Charge_Start_Time_Hr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNext_Charge_Start_Time_Hr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNext_Charge_Start_Time_Hr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNext_Charge_Start_Time_HrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onNext_Charge_Start_Time_HrChange(int value) {
                onNext_Charge_Start_Time_HrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNext_Charge_Start_Time_HrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Next_Charge_Start_Time_Hr, 0, errno);
            manager.unregisterNext_Charge_Start_Time_HrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNext_Charge_Start_Time_HrChange.result);
    }

    @Test
    void test_getNext_Charge_Start_Time_Min() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNext_Charge_Start_Time_Min());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNext_Charge_Start_Time_Min() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNext_Charge_Start_Time_MinChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onNext_Charge_Start_Time_MinChange(int value) {
                onNext_Charge_Start_Time_MinChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNext_Charge_Start_Time_MinChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Next_Charge_Start_Time_Min, 0, errno);
            manager.unregisterNext_Charge_Start_Time_MinChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNext_Charge_Start_Time_MinChange.result);
    }

    @Test
    void test_getNext_Charge_StartDay() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNext_Charge_StartDay());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNext_Charge_StartDay() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNext_Charge_StartDayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onNext_Charge_StartDayChange(int value) {
                onNext_Charge_StartDayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNext_Charge_StartDayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Next_Charge_StartDay, 0, errno);
            manager.unregisterNext_Charge_StartDayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNext_Charge_StartDayChange.result);
    }

    @Test
    void test_getNext_Climate_Day() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNext_Climate_Day());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNext_Climate_Day() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNext_Climate_DayChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onNext_Climate_DayChange(int value) {
                onNext_Climate_DayChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNext_Climate_DayChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Next_Climate_Day, 0, errno);
            manager.unregisterNext_Climate_DayChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNext_Climate_DayChange.result);
    }

    @Test
    void test_getNext_Climate_Time_Hr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNext_Climate_Time_Hr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNext_Climate_Time_Hr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNext_Climate_Time_HrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onNext_Climate_Time_HrChange(int value) {
                onNext_Climate_Time_HrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNext_Climate_Time_HrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Next_Climate_Time_Hr, 0.0f, errno);
            manager.unregisterNext_Climate_Time_HrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNext_Climate_Time_HrChange.result);
    }

    @Test
    void test_getNext_Climate_Time_Min() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNext_Climate_Time_Min());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNext_Climate_Time_Min() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNext_Climate_Time_MinChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onNext_Climate_Time_MinChange(int value) {
                onNext_Climate_Time_MinChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNext_Climate_Time_MinChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Next_Climate_Time_Min, 0.0f, errno);
            manager.unregisterNext_Climate_Time_MinChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNext_Climate_Time_MinChange.result);
    }

    @Test
    void test_getPrplsnSysAtv() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPrplsnSysAtv());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePrplsnSysAtv() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPrplsnSysAtvChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onPrplsnSysAtvChange(int value) {
                onPrplsnSysAtvChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPrplsnSysAtvChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PrplsnSysAtv, 0, errno);
            manager.unregisterPrplsnSysAtvChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPrplsnSysAtvChange.result);
    }

    @Test
    void test_getSchedule_Confirmed1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSchedule_Confirmed1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSchedule_Confirmed1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSchedule_Confirmed1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSchedule_Confirmed1Change(int value) {
                onSchedule_Confirmed1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSchedule_Confirmed1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Schedule_Confirmed1, 0, errno);
            manager.unregisterSchedule_Confirmed1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSchedule_Confirmed1Change.result);
    }

    @Test
    void test_getSchedule_Confirmed2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSchedule_Confirmed2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSchedule_Confirmed2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSchedule_Confirmed2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSchedule_Confirmed2Change(int value) {
                onSchedule_Confirmed2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSchedule_Confirmed2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Schedule_Confirmed2, 0, errno);
            manager.unregisterSchedule_Confirmed2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSchedule_Confirmed2Change.result);
    }

    @Test
    void test_getSchedule_Confirmed3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSchedule_Confirmed3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSchedule_Confirmed3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSchedule_Confirmed3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSchedule_Confirmed3Change(int value) {
                onSchedule_Confirmed3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSchedule_Confirmed3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Schedule_Confirmed3, 0, errno);
            manager.unregisterSchedule_Confirmed3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSchedule_Confirmed3Change.result);
    }

    @Test
    void test_setSchedule_Day1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetSchedule_Day1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSchedule_Day1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Schedule_Day1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getSchedule_Day1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSchedule_Day1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSchedule_Day1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSchedule_Day1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSchedule_Day1_StsChange(int value) {
                onSchedule_Day1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSchedule_Day1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Schedule_Day1_Sts, 0.0f, errno);
            manager.unregisterSchedule_Day1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSchedule_Day1_StsChange.result);
    }

    @Test
    void test_setSchedule_Day2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetSchedule_Day2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSchedule_Day2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Schedule_Day2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getSchedule_Day2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSchedule_Day2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSchedule_Day2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSchedule_Day2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSchedule_Day2_StsChange(int value) {
                onSchedule_Day2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSchedule_Day2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Schedule_Day2_Sts, 0.0f, errno);
            manager.unregisterSchedule_Day2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSchedule_Day2_StsChange.result);
    }

    @Test
    void test_setSchedule_Day3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetSchedule_Day3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSchedule_Day3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Schedule_Day3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getSchedule_Day3_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSchedule_Day3_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSchedule_Day3_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSchedule_Day3_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSchedule_Day3_StsChange(int value) {
                onSchedule_Day3_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSchedule_Day3_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Schedule_Day3_Sts, 0.0f, errno);
            manager.unregisterSchedule_Day3_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSchedule_Day3_StsChange.result);
    }

    @Test
    void test_setSchedule_Type1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetSchedule_Type1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSchedule_Type1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Schedule_Type1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getSchedule_Type1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSchedule_Type1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSchedule_Type1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSchedule_Type1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSchedule_Type1_StsChange(int value) {
                onSchedule_Type1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSchedule_Type1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Schedule_Type1_Sts, 0, errno);
            manager.unregisterSchedule_Type1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSchedule_Type1_StsChange.result);
    }

    @Test
    void test_setSchedule_Type2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetSchedule_Type2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSchedule_Type2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Schedule_Type2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getSchedule_Type2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSchedule_Type2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSchedule_Type2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSchedule_Type2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSchedule_Type2_StsChange(int value) {
                onSchedule_Type2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSchedule_Type2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Schedule_Type2_Sts, 0, errno);
            manager.unregisterSchedule_Type2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSchedule_Type2_StsChange.result);
    }

    @Test
    void test_setSchedule_Type3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetSchedule_Type3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSchedule_Type3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Schedule_Type3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getSchedule_Type3_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSchedule_Type3_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSchedule_Type3_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSchedule_Type3_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSchedule_Type3_StsChange(int value) {
                onSchedule_Type3_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSchedule_Type3_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Schedule_Type3_Sts, 0, errno);
            manager.unregisterSchedule_Type3_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSchedule_Type3_StsChange.result);
    }

    @Test
    void test_getSOC_Max_Lev() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSOC_Max_Lev());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSOC_Max_Lev() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSOC_Max_LevChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSOC_Max_LevChange(int value) {
                onSOC_Max_LevChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSOC_Max_LevChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SOC_Max_Lev, 0, errno);
            manager.unregisterSOC_Max_LevChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSOC_Max_LevChange.result);
    }

    @Test
    void test_setSOC_Max_Lev_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetSOC_Max_Lev_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSOC_Max_Lev_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.SOC_Max_Lev_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setStart_Time_Hr1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetStart_Time_Hr1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setStart_Time_Hr1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Start_Time_Hr1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getStart_Time_Hr1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getStart_Time_Hr1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeStart_Time_Hr1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onStart_Time_Hr1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onStart_Time_Hr1_StsChange(int value) {
                onStart_Time_Hr1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerStart_Time_Hr1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Start_Time_Hr1_Sts, 0.0f, errno);
            manager.unregisterStart_Time_Hr1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onStart_Time_Hr1_StsChange.result);
    }

    @Test
    void test_setStart_Time_Hr2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetStart_Time_Hr2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setStart_Time_Hr2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Start_Time_Hr2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getStart_Time_Hr2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getStart_Time_Hr2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeStart_Time_Hr2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onStart_Time_Hr2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onStart_Time_Hr2_StsChange(int value) {
                onStart_Time_Hr2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerStart_Time_Hr2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Start_Time_Hr2_Sts, 0.0f, errno);
            manager.unregisterStart_Time_Hr2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onStart_Time_Hr2_StsChange.result);
    }

    @Test
    void test_setStart_Time_Hr3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetStart_Time_Hr3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setStart_Time_Hr3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Start_Time_Hr3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getStart_Time_Hr3_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getStart_Time_Hr3_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeStart_Time_Hr3_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onStart_Time_Hr3_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onStart_Time_Hr3_StsChange(int value) {
                onStart_Time_Hr3_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerStart_Time_Hr3_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Start_Time_Hr3_Sts, 0.0f, errno);
            manager.unregisterStart_Time_Hr3_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onStart_Time_Hr3_StsChange.result);
    }

    @Test
    void test_setStart_Time_Min1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetStart_Time_Min1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setStart_Time_Min1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Start_Time_Min1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getStart_Time_Min1_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getStart_Time_Min1_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeStart_Time_Min1_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onStart_Time_Min1_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onStart_Time_Min1_StsChange(int value) {
                onStart_Time_Min1_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerStart_Time_Min1_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Start_Time_Min1_Sts, 0.0f, errno);
            manager.unregisterStart_Time_Min1_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onStart_Time_Min1_StsChange.result);
    }

    @Test
    void test_setStart_Time_Min2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetStart_Time_Min2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setStart_Time_Min2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Start_Time_Min2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getStart_Time_Min2_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getStart_Time_Min2_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeStart_Time_Min2_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onStart_Time_Min2_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onStart_Time_Min2_StsChange(int value) {
                onStart_Time_Min2_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerStart_Time_Min2_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Start_Time_Min2_Sts, 0.0f, errno);
            manager.unregisterStart_Time_Min2_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onStart_Time_Min2_StsChange.result);
    }

    @Test
    void test_setStart_Time_Min3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetStart_Time_Min3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setStart_Time_Min3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Start_Time_Min3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getStart_Time_Min3_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getStart_Time_Min3_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeStart_Time_Min3_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onStart_Time_Min3_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onStart_Time_Min3_StsChange(int value) {
                onStart_Time_Min3_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerStart_Time_Min3_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Start_Time_Min3_Sts, 0.0f, errno);
            manager.unregisterStart_Time_Min3_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onStart_Time_Min3_StsChange.result);
    }

    @Test
    void test_setSubmit_Schedule1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetSubmit_Schedule1Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSubmit_Schedule1(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Submit_Schedule1);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setSubmit_Schedule2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetSubmit_Schedule2Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSubmit_Schedule2(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Submit_Schedule2);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_setSubmit_Schedule3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onSetSubmit_Schedule3Failed() {
                onSetFailed.result = true;
            }
        };
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setSubmit_Schedule3(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Submit_Schedule3);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getTimeToCharge() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTimeToCharge());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTimeToCharge() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTimeToChargeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onTimeToChargeChange(int value) {
                onTimeToChargeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTimeToChargeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TimeToCharge, 0, errno);
            manager.unregisterTimeToChargeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTimeToChargeChange.result);
    }

    @Test
    void test_getTotal_Range() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTotal_Range());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTotal_Range() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTotal_RangeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onTotal_RangeChange(int value) {
                onTotal_RangeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTotal_RangeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Total_Range, 0.0f, errno);
            manager.unregisterTotal_RangeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTotal_RangeChange.result);
    }

    @Test
    void test_getTravelDistance() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager manager = new EVManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTravelDistance());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTravelDistance() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTravelDistanceChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IEVManager.FcaIEVManagerCallback cb = new IEVManager.FcaIEVManagerCallback() {
            @Override
            public void onTravelDistanceChange(int value) {
                onTravelDistanceChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IEVManager manager = new EVManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTravelDistanceChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TravelDistance, 0.0f, errno);
            manager.unregisterTravelDistanceChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTravelDistanceChange.result);
    }

}

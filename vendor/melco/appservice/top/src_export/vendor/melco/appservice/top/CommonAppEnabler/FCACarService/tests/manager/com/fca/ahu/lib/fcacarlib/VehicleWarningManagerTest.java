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
import com.fca.uconnect.managers.IVehicleWarningManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleWarningManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getABS_BrkEvt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getABS_BrkEvt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeABS_BrkEvt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onABS_BrkEvtChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onABS_BrkEvtChange(int value) {
                onABS_BrkEvtChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerABS_BrkEvtChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ABS_BrkEvt, 0, errno);
            manager.unregisterABS_BrkEvtChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onABS_BrkEvtChange.result);
    }

    @Test
    void test_getABS_IND_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getABS_IND_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeABS_IND_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onABS_IND_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onABS_IND_STATChange(int value) {
                onABS_IND_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerABS_IND_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ABS_IND_STAT, 0, errno);
            manager.unregisterABS_IND_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onABS_IND_STATChange.result);
    }

    @Test
    void test_getABS_IndLmp_On_Rq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getABS_IndLmp_On_Rq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeABS_IndLmp_On_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onABS_IndLmp_On_RqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onABS_IndLmp_On_RqChange(int value) {
                onABS_IndLmp_On_RqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerABS_IndLmp_On_RqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ABS_IndLmp_On_Rq, 0, errno);
            manager.unregisterABS_IndLmp_On_RqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onABS_IndLmp_On_RqChange.result);
    }

    @Test
    void test_getAC_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAC_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAC_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAC_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onAC_StatChange(int value) {
                onAC_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAC_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AC_Stat, 0, errno);
            manager.unregisterAC_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAC_StatChange.result);
    }

    @Test
    void test_getACC_WARN_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getACC_WARN_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeACC_WARN_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onACC_WARN_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onACC_WARN_STATChange(int value) {
                onACC_WARN_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerACC_WARN_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ACC_WARN_STAT, 0, errno);
            manager.unregisterACC_WARN_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onACC_WARN_STATChange.result);
    }

    @Test
    void test_getAdblue_FL_LVL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAdblue_FL_LVL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAdblue_FL_LVL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAdblue_FL_LVLChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onAdblue_FL_LVLChange(int value) {
                onAdblue_FL_LVLChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAdblue_FL_LVLChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Adblue_FL_LVL, 0.0f, errno);
            manager.unregisterAdblue_FL_LVLChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAdblue_FL_LVLChange.result);
    }

    @Test
    void test_getAdblue_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAdblue_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAdblue_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAdblue_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onAdblue_StatChange(int value) {
                onAdblue_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAdblue_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Adblue_Stat, 0, errno);
            manager.unregisterAdblue_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAdblue_StatChange.result);
    }

    @Test
    void test_getAHBFault() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAHBFault());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAHBFault() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAHBFaultChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onAHBFaultChange(int value) {
                onAHBFaultChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAHBFaultChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AHBFault, 0, errno);
            manager.unregisterAHBFaultChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAHBFaultChange.result);
    }

    @Test
    void test_getAIR_BAG_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAIR_BAG_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAIR_BAG_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAIR_BAG_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onAIR_BAG_STATChange(int value) {
                onAIR_BAG_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAIR_BAG_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AIR_BAG_STAT, 0, errno);
            manager.unregisterAIR_BAG_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAIR_BAG_STATChange.result);
    }

    @Test
    void test_getAirbagIndLamp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAirbagIndLamp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAirbagIndLamp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAirbagIndLampChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onAirbagIndLampChange(int value) {
                onAirbagIndLampChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAirbagIndLampChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AirbagIndLamp, 0, errno);
            manager.unregisterAirbagIndLampChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAirbagIndLampChange.result);
    }

    @Test
    void test_getASCM_Srv() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getASCM_Srv());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeASCM_Srv() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onASCM_SrvChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onASCM_SrvChange(int value) {
                onASCM_SrvChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerASCM_SrvChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ASCM_Srv, 0, errno);
            manager.unregisterASCM_SrvChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onASCM_SrvChange.result);
    }

    @Test
    void test_getASCM_SysFail() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getASCM_SysFail());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeASCM_SysFail() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onASCM_SysFailChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onASCM_SysFailChange(int value) {
                onASCM_SysFailChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerASCM_SysFailChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ASCM_SysFail, 0, errno);
            manager.unregisterASCM_SysFailChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onASCM_SysFailChange.result);
    }

    @Test
    void test_getAutomaticOilChange() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAutomaticOilChange());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAutomaticOilChange() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAutomaticOilChangeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onAutomaticOilChangeChange(int value) {
                onAutomaticOilChangeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAutomaticOilChangeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AutomaticOilChange, 0, errno);
            manager.unregisterAutomaticOilChangeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAutomaticOilChangeChange.result);
    }

    @Test
    void test_getAWD_service_stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAWD_service_stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAWD_service_stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAWD_service_statChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onAWD_service_statChange(int value) {
                onAWD_service_statChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAWD_service_statChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AWD_service_stat, 0, errno);
            manager.unregisterAWD_service_statChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAWD_service_statChange.result);
    }

    @Test
    void test_getBatt_ST_Crit() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBatt_ST_Crit());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBatt_ST_Crit() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBatt_ST_CritChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onBatt_ST_CritChange(int value) {
                onBatt_ST_CritChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBatt_ST_CritChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Batt_ST_Crit, 0, errno);
            manager.unregisterBatt_ST_CritChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBatt_ST_CritChange.result);
    }

    @Test
    void test_getBoostVacGauge() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBoostVacGauge());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBoostVacGauge() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBoostVacGaugeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onBoostVacGaugeChange(int value) {
                onBoostVacGaugeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBoostVacGaugeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BoostVacGauge, 0.0f, errno);
            manager.unregisterBoostVacGaugeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBoostVacGaugeChange.result);
    }

    @Test
    void test_getBRAKE_PAD_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBRAKE_PAD_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBRAKE_PAD_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBRAKE_PAD_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onBRAKE_PAD_STATChange(int value) {
                onBRAKE_PAD_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBRAKE_PAD_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BRAKE_PAD_STAT, 0, errno);
            manager.unregisterBRAKE_PAD_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBRAKE_PAD_STATChange.result);
    }

    @Test
    void test_getBrakeIndicationLampStatus() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBrakeIndicationLampStatus());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBrakeIndicationLampStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBrakeIndicationLampStatusChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onBrakeIndicationLampStatusChange(int value) {
                onBrakeIndicationLampStatusChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBrakeIndicationLampStatusChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BrakeIndicationLampStatus, 0, errno);
            manager.unregisterBrakeIndicationLampStatusChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBrakeIndicationLampStatusChange.result);
    }

    @Test
    void test_getBRK_IND_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBRK_IND_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBRK_IND_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBRK_IND_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onBRK_IND_STATChange(int value) {
                onBRK_IND_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBRK_IND_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BRK_IND_STAT, 0, errno);
            manager.unregisterBRK_IND_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBRK_IND_STATChange.result);
    }

    @Test
    void test_getBrkPdl_Flt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBrkPdl_Flt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBrkPdl_Flt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBrkPdl_FltChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onBrkPdl_FltChange(int value) {
                onBrkPdl_FltChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBrkPdl_FltChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.BrkPdl_Flt, 0, errno);
            manager.unregisterBrkPdl_FltChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBrkPdl_FltChange.result);
    }

    @Test
    void test_getCARGO_LT_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCARGO_LT_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCARGO_LT_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCARGO_LT_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onCARGO_LT_STATChange(int value) {
                onCARGO_LT_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCARGO_LT_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CARGO_LT_STAT, 0, errno);
            manager.unregisterCARGO_LT_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCARGO_LT_STATChange.result);
    }

    @Test
    void test_getCATALYST_TEMP_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCATALYST_TEMP_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCATALYST_TEMP_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCATALYST_TEMP_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onCATALYST_TEMP_STATChange(int value) {
                onCATALYST_TEMP_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCATALYST_TEMP_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CATALYST_TEMP_STAT, 0, errno);
            manager.unregisterCATALYST_TEMP_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCATALYST_TEMP_STATChange.result);
    }

    @Test
    void test_getChrgSysFault() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getChrgSysFault());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeChrgSysFault() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onChrgSysFaultChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onChrgSysFaultChange(int value) {
                onChrgSysFaultChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerChrgSysFaultChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ChrgSysFault, 0, errno);
            manager.unregisterChrgSysFaultChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onChrgSysFaultChange.result);
    }

    @Test
    void test_getCHRGSystemFail() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCHRGSystemFail());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCHRGSystemFail() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCHRGSystemFailChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onCHRGSystemFailChange(int value) {
                onCHRGSystemFailChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCHRGSystemFailChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CHRGSystemFail, 0, errno);
            manager.unregisterCHRGSystemFailChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCHRGSystemFailChange.result);
    }

    @Test
    void test_getCruise_Lamp_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCruise_Lamp_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCruise_Lamp_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCruise_Lamp_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onCruise_Lamp_StatChange(int value) {
                onCruise_Lamp_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCruise_Lamp_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Cruise_Lamp_Stat, 0, errno);
            manager.unregisterCruise_Lamp_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCruise_Lamp_StatChange.result);
    }

    @Test
    void test_getCRUISE_SET_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCRUISE_SET_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCRUISE_SET_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCRUISE_SET_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onCRUISE_SET_STATChange(int value) {
                onCRUISE_SET_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCRUISE_SET_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CRUISE_SET_STAT, 0, errno);
            manager.unregisterCRUISE_SET_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCRUISE_SET_STATChange.result);
    }

    @Test
    void test_getDamping_system_stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDamping_system_stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDamping_system_stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDamping_system_statChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onDamping_system_statChange(int value) {
                onDamping_system_statChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDamping_system_statChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Damping_system_stat, 0, errno);
            manager.unregisterDamping_system_statChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDamping_system_statChange.result);
    }

    @Test
    void test_getDay_Night_Mode() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDay_Night_Mode());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDay_Night_Mode() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDay_Night_ModeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onDay_Night_ModeChange(int value) {
                onDay_Night_ModeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDay_Night_ModeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Day_Night_Mode, 0, errno);
            manager.unregisterDay_Night_ModeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDay_Night_ModeChange.result);
    }

    @Test
    void test_getDef_stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDef_stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDef_stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDef_statChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onDef_statChange(int value) {
                onDef_statChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDef_statChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Def_stat, 0, errno);
            manager.unregisterDef_statChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDef_statChange.result);
    }

    @Test
    void test_getDpfDefWarningStatus() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDpfDefWarningStatus());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDpfDefWarningStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDpfDefWarningStatusChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onDpfDefWarningStatusChange(int value) {
                onDpfDefWarningStatusChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDpfDefWarningStatusChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DpfDefWarningStatus, 0, errno);
            manager.unregisterDpfDefWarningStatusChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDpfDefWarningStatusChange.result);
    }

    @Test
    void test_getDriverBelt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDriverBelt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDriverBelt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDriverBeltChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onDriverBeltChange(int value) {
                onDriverBeltChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDriverBeltChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DriverBelt, 0, errno);
            manager.unregisterDriverBeltChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDriverBeltChange.result);
    }

    @Test
    void test_getDRV_AJAR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDRV_AJAR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDRV_AJAR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDRV_AJARChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onDRV_AJARChange(int value) {
                onDRV_AJARChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDRV_AJARChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DRV_AJAR, 0, errno);
            manager.unregisterDRV_AJARChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDRV_AJARChange.result);
    }

    @Test
    void test_getE_Mode_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getE_Mode_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeE_Mode_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onE_Mode_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onE_Mode_StsChange(int value) {
                onE_Mode_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerE_Mode_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.E_Mode_Sts, 0, errno);
            manager.unregisterE_Mode_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onE_Mode_StsChange.result);
    }

    @Test
    void test_getEBL_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEBL_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEBL_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEBL_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEBL_STATChange(int value) {
                onEBL_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEBL_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EBL_STAT, 0, errno);
            manager.unregisterEBL_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEBL_STATChange.result);
    }

    @Test
    void test_getEC_MirrStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEC_MirrStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEC_MirrStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEC_MirrStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEC_MirrStatChange(int value) {
                onEC_MirrStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEC_MirrStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EC_MirrStat, 0, errno);
            manager.unregisterEC_MirrStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEC_MirrStatChange.result);
    }

    @Test
    void test_getECO_MODE_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getECO_MODE_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeECO_MODE_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onECO_MODE_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onECO_MODE_STATChange(int value) {
                onECO_MODE_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerECO_MODE_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ECO_MODE_STAT, 0, errno);
            manager.unregisterECO_MODE_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onECO_MODE_STATChange.result);
    }

    @Test
    void test_getELEC_STAB_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getELEC_STAB_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeELEC_STAB_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onELEC_STAB_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onELEC_STAB_STATChange(int value) {
                onELEC_STAB_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerELEC_STAB_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ELEC_STAB_STAT, 0, errno);
            manager.unregisterELEC_STAB_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onELEC_STAB_STATChange.result);
    }

    @Test
    void test_getElectric_Wrench_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getElectric_Wrench_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeElectric_Wrench_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onElectric_Wrench_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onElectric_Wrench_StatChange(int value) {
                onElectric_Wrench_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerElectric_Wrench_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Electric_Wrench_Stat, 0, errno);
            manager.unregisterElectric_Wrench_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onElectric_Wrench_StatChange.result);
    }

    @Test
    void test_getEngine_MIL_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngine_MIL_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngine_MIL_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngine_MIL_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEngine_MIL_StatChange(int value) {
                onEngine_MIL_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngine_MIL_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Engine_MIL_Stat, 0, errno);
            manager.unregisterEngine_MIL_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngine_MIL_StatChange.result);
    }

    @Test
    void test_getEngine_Temp_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngine_Temp_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngine_Temp_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngine_Temp_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEngine_Temp_StatChange(int value) {
                onEngine_Temp_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngine_Temp_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Engine_Temp_Stat, 0, errno);
            manager.unregisterEngine_Temp_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngine_Temp_StatChange.result);
    }

    @Test
    void test_getEngineOilOverTemp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineOilOverTemp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineOilOverTemp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineOilOverTempChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEngineOilOverTempChange(int value) {
                onEngineOilOverTempChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineOilOverTempChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngineOilOverTemp, 0, errno);
            manager.unregisterEngineOilOverTempChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineOilOverTempChange.result);
    }

    @Test
    void test_getEngineSpeedFailSts_W() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineSpeedFailSts_W());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineSpeedFailSts_W() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineSpeedFailSts_WChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEngineSpeedFailSts_WChange(int value) {
                onEngineSpeedFailSts_WChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineSpeedFailSts_WChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngineSpeedFailSts_W, 0, errno);
            manager.unregisterEngineSpeedFailSts_WChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineSpeedFailSts_WChange.result);
    }

    @Test
    void test_getEngineWaterTempFailSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineWaterTempFailSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineWaterTempFailSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineWaterTempFailStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEngineWaterTempFailStsChange(int value) {
                onEngineWaterTempFailStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineWaterTempFailStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngineWaterTempFailSts, 0, errno);
            manager.unregisterEngineWaterTempFailStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineWaterTempFailStsChange.result);
    }

    @Test
    void test_getEngineWaterTempWarningLightSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineWaterTempWarningLightSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineWaterTempWarningLightSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineWaterTempWarningLightStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEngineWaterTempWarningLightStsChange(int value) {
                onEngineWaterTempWarningLightStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineWaterTempWarningLightStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngineWaterTempWarningLightSts, 0, errno);
            manager.unregisterEngineWaterTempWarningLightStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineWaterTempWarningLightStsChange.result);
    }

    @Test
    void test_getEngOilIndLmp_On_Rq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngOilIndLmp_On_Rq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngOilIndLmp_On_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngOilIndLmp_On_RqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEngOilIndLmp_On_RqChange(int value) {
                onEngOilIndLmp_On_RqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngOilIndLmp_On_RqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngOilIndLmp_On_Rq, 0, errno);
            manager.unregisterEngOilIndLmp_On_RqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngOilIndLmp_On_RqChange.result);
    }

    @Test
    void test_getEPB_WARN_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEPB_WARN_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEPB_WARN_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEPB_WARN_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEPB_WARN_STATChange(int value) {
                onEPB_WARN_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEPB_WARN_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EPB_WARN_STAT, 0, errno);
            manager.unregisterEPB_WARN_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEPB_WARN_STATChange.result);
    }

    @Test
    void test_getEPS_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEPS_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEPS_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEPS_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEPS_StatChange(int value) {
                onEPS_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEPS_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EPS_Stat, 0, errno);
            manager.unregisterEPS_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEPS_StatChange.result);
    }

    @Test
    void test_getEPS_Warn_Disp_Rq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEPS_Warn_Disp_Rq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEPS_Warn_Disp_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEPS_Warn_Disp_RqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEPS_Warn_Disp_RqChange(int value) {
                onEPS_Warn_Disp_RqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEPS_Warn_Disp_RqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EPS_Warn_Disp_Rq, 0, errno);
            manager.unregisterEPS_Warn_Disp_RqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEPS_Warn_Disp_RqChange.result);
    }

    @Test
    void test_getErrSys_1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getErrSys_1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeErrSys_1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onErrSys_1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onErrSys_1Change(int value) {
                onErrSys_1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerErrSys_1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ErrSys_1, 0, errno);
            manager.unregisterErrSys_1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onErrSys_1Change.result);
    }

    @Test
    void test_getErrSys_2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getErrSys_2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeErrSys_2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onErrSys_2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onErrSys_2Change(int value) {
                onErrSys_2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerErrSys_2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ErrSys_2, 0, errno);
            manager.unregisterErrSys_2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onErrSys_2Change.result);
    }

    @Test
    void test_getErrSys_3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getErrSys_3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeErrSys_3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onErrSys_3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onErrSys_3Change(int value) {
                onErrSys_3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerErrSys_3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ErrSys_3, 0, errno);
            manager.unregisterErrSys_3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onErrSys_3Change.result);
    }

    @Test
    void test_getErrSys_4() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getErrSys_4());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeErrSys_4() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onErrSys_4Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onErrSys_4Change(int value) {
                onErrSys_4Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerErrSys_4Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ErrSys_4, 0, errno);
            manager.unregisterErrSys_4Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onErrSys_4Change.result);
    }

    @Test
    void test_getErrSys_5() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getErrSys_5());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeErrSys_5() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onErrSys_5Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onErrSys_5Change(int value) {
                onErrSys_5Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerErrSys_5Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ErrSys_5, 0, errno);
            manager.unregisterErrSys_5Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onErrSys_5Change.result);
    }

    @Test
    void test_getESC_CtrlLmp_Info() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getESC_CtrlLmp_Info());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeESC_CtrlLmp_Info() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onESC_CtrlLmp_InfoChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onESC_CtrlLmp_InfoChange(int value) {
                onESC_CtrlLmp_InfoChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerESC_CtrlLmp_InfoChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ESC_CtrlLmp_Info, 0, errno);
            manager.unregisterESC_CtrlLmp_InfoChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onESC_CtrlLmp_InfoChange.result);
    }

    @Test
    void test_getESC_OFF_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getESC_OFF_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeESC_OFF_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onESC_OFF_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onESC_OFF_STATChange(int value) {
                onESC_OFF_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerESC_OFF_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ESC_OFF_STAT, 0, errno);
            manager.unregisterESC_OFF_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onESC_OFF_STATChange.result);
    }

    @Test
    void test_getESCActive_Timer() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getESCActive_Timer());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeESCActive_Timer() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onESCActive_TimerChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onESCActive_TimerChange(int value) {
                onESCActive_TimerChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerESCActive_TimerChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ESCActive_Timer, 0, errno);
            manager.unregisterESCActive_TimerChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onESCActive_TimerChange.result);
    }

    @Test
    void test_getESP_Off_IndLmp_On_Rq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getESP_Off_IndLmp_On_Rq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeESP_Off_IndLmp_On_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onESP_Off_IndLmp_On_RqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onESP_Off_IndLmp_On_RqChange(int value) {
                onESP_Off_IndLmp_On_RqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerESP_Off_IndLmp_On_RqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ESP_Off_IndLmp_On_Rq, 0, errno);
            manager.unregisterESP_Off_IndLmp_On_RqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onESP_Off_IndLmp_On_RqChange.result);
    }

    @Test
    void test_getETC_Control_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getETC_Control_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeETC_Control_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onETC_Control_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onETC_Control_StatChange(int value) {
                onETC_Control_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerETC_Control_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ETC_Control_Stat, 0, errno);
            manager.unregisterETC_Control_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onETC_Control_StatChange.result);
    }

    @Test
    void test_getETC_IND_LMP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getETC_IND_LMP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeETC_IND_LMP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onETC_IND_LMPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onETC_IND_LMPChange(int value) {
                onETC_IND_LMPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerETC_IND_LMPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ETC_IND_LMP, 0, errno);
            manager.unregisterETC_IND_LMPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onETC_IND_LMPChange.result);
    }

    @Test
    void test_getEXH_BRK_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEXH_BRK_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEXH_BRK_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEXH_BRK_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onEXH_BRK_STATChange(int value) {
                onEXH_BRK_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEXH_BRK_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EXH_BRK_STAT, 0, errno);
            manager.unregisterEXH_BRK_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEXH_BRK_STATChange.result);
    }

    @Test
    void test_getFCW_System_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFCW_System_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFCW_System_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFCW_System_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onFCW_System_StatChange(int value) {
                onFCW_System_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFCW_System_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FCW_System_Stat, 0, errno);
            manager.unregisterFCW_System_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFCW_System_StatChange.result);
    }

    @Test
    void test_getFour_WD_Service_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFour_WD_Service_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFour_WD_Service_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFour_WD_Service_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onFour_WD_Service_StatChange(int value) {
                onFour_WD_Service_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFour_WD_Service_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Four_WD_Service_Stat, 0, errno);
            manager.unregisterFour_WD_Service_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFour_WD_Service_StatChange.result);
    }

    @Test
    void test_getFT_FOG_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFT_FOG_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFT_FOG_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFT_FOG_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onFT_FOG_STATChange(int value) {
                onFT_FOG_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFT_FOG_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FT_FOG_STAT, 0, errno);
            manager.unregisterFT_FOG_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFT_FOG_STATChange.result);
    }

    @Test
    void test_getFuel_Cap_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFuel_Cap_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFuel_Cap_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFuel_Cap_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onFuel_Cap_StatChange(int value) {
                onFuel_Cap_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFuel_Cap_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Fuel_Cap_Stat, 0, errno);
            manager.unregisterFuel_Cap_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFuel_Cap_StatChange.result);
    }

    @Test
    void test_getFUEL_CUT_OFF_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFUEL_CUT_OFF_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFUEL_CUT_OFF_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFUEL_CUT_OFF_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onFUEL_CUT_OFF_STATChange(int value) {
                onFUEL_CUT_OFF_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFUEL_CUT_OFF_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FUEL_CUT_OFF_STAT, 0, errno);
            manager.unregisterFUEL_CUT_OFF_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFUEL_CUT_OFF_STATChange.result);
    }

    @Test
    void test_getFuelLvlLow() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFuelLvlLow());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFuelLvlLow() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFuelLvlLowChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onFuelLvlLowChange(int value) {
                onFuelLvlLowChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFuelLvlLowChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FuelLvlLow, 0, errno);
            manager.unregisterFuelLvlLowChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFuelLvlLowChange.result);
    }

    @Test
    void test_getFunctionLamp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFunctionLamp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFunctionLamp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFunctionLampChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onFunctionLampChange(int value) {
                onFunctionLampChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFunctionLampChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FunctionLamp, 0, errno);
            manager.unregisterFunctionLampChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFunctionLampChange.result);
    }

    @Test
    void test_getGasPedalPositionFailSts_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGasPedalPositionFailSts_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGasPedalPositionFailSts_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGasPedalPositionFailSts_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onGasPedalPositionFailSts_VDCMChange(int value) {
                onGasPedalPositionFailSts_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGasPedalPositionFailSts_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.GasPedalPositionFailSts_VDCM, 0, errno);
            manager.unregisterGasPedalPositionFailSts_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGasPedalPositionFailSts_VDCMChange.result);
    }

    @Test
    void test_getGasPedalPositionFailSts_W() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getGasPedalPositionFailSts_W());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeGasPedalPositionFailSts_W() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onGasPedalPositionFailSts_WChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onGasPedalPositionFailSts_WChange(int value) {
                onGasPedalPositionFailSts_WChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerGasPedalPositionFailSts_WChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.GasPedalPositionFailSts_W, 0, errno);
            manager.unregisterGasPedalPositionFailSts_WChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onGasPedalPositionFailSts_WChange.result);
    }

    @Test
    void test_getHDLT_LVL_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHDLT_LVL_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHDLT_LVL_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHDLT_LVL_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onHDLT_LVL_STATChange(int value) {
                onHDLT_LVL_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHDLT_LVL_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HDLT_LVL_STAT, 0, errno);
            manager.unregisterHDLT_LVL_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHDLT_LVL_STATChange.result);
    }

    @Test
    void test_getHEV_LMP_RQ() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHEV_LMP_RQ());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHEV_LMP_RQ() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHEV_LMP_RQChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onHEV_LMP_RQChange(int value) {
                onHEV_LMP_RQChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHEV_LMP_RQChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HEV_LMP_RQ, 0, errno);
            manager.unregisterHEV_LMP_RQChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHEV_LMP_RQChange.result);
    }

    @Test
    void test_getHI_BEAM_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHI_BEAM_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHI_BEAM_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHI_BEAM_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onHI_BEAM_STATChange(int value) {
                onHI_BEAM_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHI_BEAM_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HI_BEAM_STAT, 0, errno);
            manager.unregisterHI_BEAM_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHI_BEAM_STATChange.result);
    }

    @Test
    void test_getHVY_EXH_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHVY_EXH_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHVY_EXH_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHVY_EXH_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onHVY_EXH_STATChange(int value) {
                onHVY_EXH_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHVY_EXH_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HVY_EXH_STAT, 0, errno);
            manager.unregisterHVY_EXH_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHVY_EXH_STATChange.result);
    }

    @Test
    void test_getLane_Sense_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLane_Sense_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLane_Sense_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLane_Sense_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onLane_Sense_StatChange(int value) {
                onLane_Sense_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLane_Sense_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Lane_Sense_Stat, 0, errno);
            manager.unregisterLane_Sense_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLane_Sense_StatChange.result);
    }

    @Test
    void test_getLatAccelerationFailSts_BSM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLatAccelerationFailSts_BSM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLatAccelerationFailSts_BSM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLatAccelerationFailSts_BSMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onLatAccelerationFailSts_BSMChange(int value) {
                onLatAccelerationFailSts_BSMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLatAccelerationFailSts_BSMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LatAccelerationFailSts_BSM, 0, errno);
            manager.unregisterLatAccelerationFailSts_BSMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLatAccelerationFailSts_BSMChange.result);
    }

    @Test
    void test_getLDW_LEDControlSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLDW_LEDControlSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLDW_LEDControlSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLDW_LEDControlStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onLDW_LEDControlStsChange(int value) {
                onLDW_LEDControlStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLDW_LEDControlStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LDW_LEDControlSts, 0, errno);
            manager.unregisterLDW_LEDControlStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLDW_LEDControlStsChange.result);
    }

    @Test
    void test_getLHTurnLightFault_1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLHTurnLightFault_1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLHTurnLightFault_1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLHTurnLightFault_1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onLHTurnLightFault_1Change(int value) {
                onLHTurnLightFault_1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLHTurnLightFault_1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LHTurnLightFault_1, 0, errno);
            manager.unregisterLHTurnLightFault_1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLHTurnLightFault_1Change.result);
    }

    @Test
    void test_getLHTurnLightFault_2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLHTurnLightFault_2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLHTurnLightFault_2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLHTurnLightFault_2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onLHTurnLightFault_2Change(int value) {
                onLHTurnLightFault_2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLHTurnLightFault_2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LHTurnLightFault_2, 0, errno);
            manager.unregisterLHTurnLightFault_2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLHTurnLightFault_2Change.result);
    }

    @Test
    void test_getLIFT_GATE_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLIFT_GATE_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLIFT_GATE_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLIFT_GATE_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onLIFT_GATE_STATChange(int value) {
                onLIFT_GATE_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLIFT_GATE_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LIFT_GATE_STAT, 0, errno);
            manager.unregisterLIFT_GATE_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLIFT_GATE_STATChange.result);
    }

    @Test
    void test_getLongAccelerationFailSts_BSM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLongAccelerationFailSts_BSM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLongAccelerationFailSts_BSM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLongAccelerationFailSts_BSMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onLongAccelerationFailSts_BSMChange(int value) {
                onLongAccelerationFailSts_BSMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLongAccelerationFailSts_BSMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LongAccelerationFailSts_BSM, 0, errno);
            manager.unregisterLongAccelerationFailSts_BSMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLongAccelerationFailSts_BSMChange.result);
    }

    @Test
    void test_getMIL_OnRq_BPCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMIL_OnRq_BPCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMIL_OnRq_BPCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMIL_OnRq_BPCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onMIL_OnRq_BPCMChange(int value) {
                onMIL_OnRq_BPCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMIL_OnRq_BPCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MIL_OnRq_BPCM, 0, errno);
            manager.unregisterMIL_OnRq_BPCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMIL_OnRq_BPCMChange.result);
    }

    @Test
    void test_getMilLampStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMilLampStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMilLampStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMilLampStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onMilLampStatChange(int value) {
                onMilLampStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMilLampStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MilLampStat, 0, errno);
            manager.unregisterMilLampStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMilLampStatChange.result);
    }

    @Test
    void test_getOIL_IND_LMP_FLSH() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOIL_IND_LMP_FLSH());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOIL_IND_LMP_FLSH() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOIL_IND_LMP_FLSHChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onOIL_IND_LMP_FLSHChange(int value) {
                onOIL_IND_LMP_FLSHChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOIL_IND_LMP_FLSHChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.OIL_IND_LMP_FLSH, 0, errno);
            manager.unregisterOIL_IND_LMP_FLSHChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOIL_IND_LMP_FLSHChange.result);
    }

    @Test
    void test_getOIL_LEVEL_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOIL_LEVEL_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOIL_LEVEL_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOIL_LEVEL_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onOIL_LEVEL_STATChange(int value) {
                onOIL_LEVEL_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOIL_LEVEL_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.OIL_LEVEL_STAT, 0, errno);
            manager.unregisterOIL_LEVEL_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOIL_LEVEL_STATChange.result);
    }

    @Test
    void test_getOil_Pressure_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOil_Pressure_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOil_Pressure_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOil_Pressure_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onOil_Pressure_StatChange(int value) {
                onOil_Pressure_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOil_Pressure_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Oil_Pressure_Stat, 0, errno);
            manager.unregisterOil_Pressure_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOil_Pressure_StatChange.result);
    }

    @Test
    void test_getOil_Temp_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOil_Temp_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOil_Temp_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOil_Temp_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onOil_Temp_StatChange(int value) {
                onOil_Temp_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOil_Temp_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Oil_Temp_Stat, 0, errno);
            manager.unregisterOil_Temp_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOil_Temp_StatChange.result);
    }

    @Test
    void test_getOILTempChime() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOILTempChime());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOILTempChime() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOILTempChimeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onOILTempChimeChange(int value) {
                onOILTempChimeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOILTempChimeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.OILTempChime, 0, errno);
            manager.unregisterOILTempChimeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOILTempChimeChange.result);
    }

    @Test
    void test_getOver_Temp_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOver_Temp_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOver_Temp_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOver_Temp_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onOver_Temp_StatChange(int value) {
                onOver_Temp_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOver_Temp_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Over_Temp_Stat, 0, errno);
            manager.unregisterOver_Temp_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOver_Temp_StatChange.result);
    }

    @Test
    void test_getPARK_LMP_ON() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPARK_LMP_ON());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePARK_LMP_ON() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPARK_LMP_ONChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onPARK_LMP_ONChange(int value) {
                onPARK_LMP_ONChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPARK_LMP_ONChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PARK_LMP_ON, 0, errno);
            manager.unregisterPARK_LMP_ONChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPARK_LMP_ONChange.result);
    }

    @Test
    void test_getPassengerBELT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPassengerBELT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePassengerBELT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPassengerBELTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onPassengerBELTChange(int value) {
                onPassengerBELTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPassengerBELTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PassengerBELT, 0, errno);
            manager.unregisterPassengerBELTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPassengerBELTChange.result);
    }

    @Test
    void test_getPOS_LIGHT_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPOS_LIGHT_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePOS_LIGHT_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPOS_LIGHT_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onPOS_LIGHT_STATChange(int value) {
                onPOS_LIGHT_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPOS_LIGHT_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.POS_LIGHT_STAT, 0, errno);
            manager.unregisterPOS_LIGHT_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPOS_LIGHT_STATChange.result);
    }

    @Test
    void test_getPPPA_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPPPA_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePPPA_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPPPA_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onPPPA_STATChange(int value) {
                onPPPA_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPPPA_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PPPA_STAT, 0, errno);
            manager.unregisterPPPA_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPPPA_STATChange.result);
    }

    @Test
    void test_getPreHtIndLmp_On_Rq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPreHtIndLmp_On_Rq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePreHtIndLmp_On_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPreHtIndLmp_On_RqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onPreHtIndLmp_On_RqChange(int value) {
                onPreHtIndLmp_On_RqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPreHtIndLmp_On_RqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PreHtIndLmp_On_Rq, 0, errno);
            manager.unregisterPreHtIndLmp_On_RqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPreHtIndLmp_On_RqChange.result);
    }

    @Test
    void test_getPTS_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPTS_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePTS_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPTS_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onPTS_STATChange(int value) {
                onPTS_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPTS_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PTS_STAT, 0, errno);
            manager.unregisterPTS_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPTS_STATChange.result);
    }

    @Test
    void test_getReagentRemainingDist() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getReagentRemainingDist());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeReagentRemainingDist() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onReagentRemainingDistChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onReagentRemainingDistChange(int value) {
                onReagentRemainingDistChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerReagentRemainingDistChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ReagentRemainingDist, 0.0f, errno);
            manager.unregisterReagentRemainingDistChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onReagentRemainingDistChange.result);
    }

    @Test
    void test_getRECIRC_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRECIRC_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRECIRC_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRECIRC_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onRECIRC_STATChange(int value) {
                onRECIRC_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRECIRC_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RECIRC_STAT, 0, errno);
            manager.unregisterRECIRC_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRECIRC_STATChange.result);
    }

    @Test
    void test_getRHTurnLightFault_1() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRHTurnLightFault_1());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRHTurnLightFault_1() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRHTurnLightFault_1Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onRHTurnLightFault_1Change(int value) {
                onRHTurnLightFault_1Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRHTurnLightFault_1Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RHTurnLightFault_1, 0, errno);
            manager.unregisterRHTurnLightFault_1Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRHTurnLightFault_1Change.result);
    }

    @Test
    void test_getRHTurnLightFault_2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRHTurnLightFault_2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRHTurnLightFault_2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRHTurnLightFault_2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onRHTurnLightFault_2Change(int value) {
                onRHTurnLightFault_2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRHTurnLightFault_2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RHTurnLightFault_2, 0, errno);
            manager.unregisterRHTurnLightFault_2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRHTurnLightFault_2Change.result);
    }

    @Test
    void test_getRunFlatTireLow() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRunFlatTireLow());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRunFlatTireLow() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRunFlatTireLowChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onRunFlatTireLowChange(int value) {
                onRunFlatTireLowChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRunFlatTireLowChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RunFlatTireLow, 0, errno);
            manager.unregisterRunFlatTireLowChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRunFlatTireLowChange.result);
    }

    @Test
    void test_getSelectSpeedStatus() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSelectSpeedStatus());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSelectSpeedStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSelectSpeedStatusChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onSelectSpeedStatusChange(int value) {
                onSelectSpeedStatusChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSelectSpeedStatusChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SelectSpeedStatus, 0, errno);
            manager.unregisterSelectSpeedStatusChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSelectSpeedStatusChange.result);
    }

    @Test
    void test_getSelSpdLmp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSelSpdLmp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSelSpdLmp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSelSpdLmpChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onSelSpdLmpChange(int value) {
                onSelSpdLmpChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSelSpdLmpChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SelSpdLmp, 0.0f, errno);
            manager.unregisterSelSpdLmpChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSelSpdLmpChange.result);
    }

    @Test
    void test_getService_ACC_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getService_ACC_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeService_ACC_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onService_ACC_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onService_ACC_StatChange(int value) {
                onService_ACC_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerService_ACC_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Service_ACC_Stat, 0, errno);
            manager.unregisterService_ACC_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onService_ACC_StatChange.result);
    }

    @Test
    void test_getService_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getService_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeService_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onService_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onService_StatChange(int value) {
                onService_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerService_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Service_Stat, 0, errno);
            manager.unregisterService_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onService_StatChange.result);
    }

    @Test
    void test_getSpStSwStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSpStSwStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSpStSwStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSpStSwStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onSpStSwStatChange(int value) {
                onSpStSwStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSpStSwStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SpStSwStat, 0, errno);
            manager.unregisterSpStSwStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSpStSwStatChange.result);
    }

    @Test
    void test_getSRS_IndLmp_Rq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRS_IndLmp_Rq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRS_IndLmp_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRS_IndLmp_RqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onSRS_IndLmp_RqChange(int value) {
                onSRS_IndLmp_RqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRS_IndLmp_RqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SRS_IndLmp_Rq, 0, errno);
            manager.unregisterSRS_IndLmp_RqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRS_IndLmp_RqChange.result);
    }

    @Test
    void test_getSRS_LMP_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSRS_LMP_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSRS_LMP_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSRS_LMP_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onSRS_LMP_STATChange(int value) {
                onSRS_LMP_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSRS_LMP_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SRS_LMP_STAT, 0, errno);
            manager.unregisterSRS_LMP_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSRS_LMP_STATChange.result);
    }

    @Test
    void test_getSTOP_START_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSTOP_START_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSTOP_START_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSTOP_START_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onSTOP_START_STATChange(int value) {
                onSTOP_START_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSTOP_START_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.STOP_START_STAT, 0, errno);
            manager.unregisterSTOP_START_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSTOP_START_STATChange.result);
    }

    @Test
    void test_getTcaseLampStatus() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTcaseLampStatus());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTcaseLampStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTcaseLampStatusChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTcaseLampStatusChange(int value) {
                onTcaseLampStatusChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTcaseLampStatusChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TcaseLampStatus, 0, errno);
            manager.unregisterTcaseLampStatusChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTcaseLampStatusChange.result);
    }

    @Test
    void test_getTHEFT_ALARM_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTHEFT_ALARM_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTHEFT_ALARM_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTHEFT_ALARM_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTHEFT_ALARM_STATChange(int value) {
                onTHEFT_ALARM_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTHEFT_ALARM_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.THEFT_ALARM_STAT, 0, errno);
            manager.unregisterTHEFT_ALARM_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTHEFT_ALARM_STATChange.result);
    }

    @Test
    void test_getTire_Pressure_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTire_Pressure_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTire_Pressure_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTire_Pressure_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTire_Pressure_StatChange(int value) {
                onTire_Pressure_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTire_Pressure_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Tire_Pressure_Stat, 0, errno);
            manager.unregisterTire_Pressure_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTire_Pressure_StatChange.result);
    }

    @Test
    void test_getTorque_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTorque_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTorque_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTorque_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTorque_StatChange(int value) {
                onTorque_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTorque_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Torque_Stat, 0, errno);
            manager.unregisterTorque_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTorque_StatChange.result);
    }

    @Test
    void test_getTOW_HAUL_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTOW_HAUL_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTOW_HAUL_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTOW_HAUL_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTOW_HAUL_STATChange(int value) {
                onTOW_HAUL_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTOW_HAUL_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TOW_HAUL_STAT, 0, errno);
            manager.unregisterTOW_HAUL_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTOW_HAUL_STATChange.result);
    }

    @Test
    void test_getTPM_IndLmpOnRq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTPM_IndLmpOnRq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTPM_IndLmpOnRq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTPM_IndLmpOnRqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTPM_IndLmpOnRqChange(int value) {
                onTPM_IndLmpOnRqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTPM_IndLmpOnRqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TPM_IndLmpOnRq, 0, errno);
            manager.unregisterTPM_IndLmpOnRqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTPM_IndLmpOnRqChange.result);
    }

    @Test
    void test_getTransmissionFailSts_VDCM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTransmissionFailSts_VDCM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTransmissionFailSts_VDCM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTransmissionFailSts_VDCMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTransmissionFailSts_VDCMChange(int value) {
                onTransmissionFailSts_VDCMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTransmissionFailSts_VDCMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TransmissionFailSts_VDCM, 0, errno);
            manager.unregisterTransmissionFailSts_VDCMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTransmissionFailSts_VDCMChange.result);
    }

    @Test
    void test_getTransmissionTemperatureFailSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTransmissionTemperatureFailSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTransmissionTemperatureFailSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTransmissionTemperatureFailStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTransmissionTemperatureFailStsChange(int value) {
                onTransmissionTemperatureFailStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTransmissionTemperatureFailStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TransmissionTemperatureFailSts, 0, errno);
            manager.unregisterTransmissionTemperatureFailStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTransmissionTemperatureFailStsChange.result);
    }

    @Test
    void test_getTransOverTemp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTransOverTemp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTransOverTemp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTransOverTempChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTransOverTempChange(int value) {
                onTransOverTempChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTransOverTempChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TransOverTemp, 0, errno);
            manager.unregisterTransOverTempChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTransOverTempChange.result);
    }

    @Test
    void test_getTrnsLampStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrnsLampStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrnsLampStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrnsLampStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTrnsLampStatChange(int value) {
                onTrnsLampStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrnsLampStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrnsLampStat, 0, errno);
            manager.unregisterTrnsLampStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrnsLampStatChange.result);
    }

    @Test
    void test_getTX_WARN2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTX_WARN2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTX_WARN2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTX_WARN2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onTX_WARN2Change(int value) {
                onTX_WARN2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTX_WARN2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TX_WARN2, 0, errno);
            manager.unregisterTX_WARN2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTX_WARN2Change.result);
    }

    @Test
    void test_getWarningLightEvent() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWarningLightEvent());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWarningLightEvent() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWarningLightEventChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onWarningLightEventChange(int value) {
                onWarningLightEventChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWarningLightEventChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WarningLightEvent, 0, errno);
            manager.unregisterWarningLightEventChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWarningLightEventChange.result);
    }

    @Test
    void test_getWater_In_Fuel_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWater_In_Fuel_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWater_In_Fuel_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWater_In_Fuel_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleWarningManager.FcaIVehicleWarningManagerCallback cb = new IVehicleWarningManager.FcaIVehicleWarningManagerCallback() {
            @Override
            public void onWater_In_Fuel_StatChange(int value) {
                onWater_In_Fuel_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleWarningManager manager = new VehicleWarningManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWater_In_Fuel_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Water_In_Fuel_Stat, 0, errno);
            manager.unregisterWater_In_Fuel_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWater_In_Fuel_StatChange.result);
    }

}

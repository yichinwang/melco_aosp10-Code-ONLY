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
import com.fca.uconnect.managers.IVehiclePowerTrainManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehiclePowerTrainManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getActualRearDifferentialTorqueLock() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getActualRearDifferentialTorqueLock());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeActualRearDifferentialTorqueLock() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onActualRearDifferentialTorqueLockChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onActualRearDifferentialTorqueLockChange(int value) {
                onActualRearDifferentialTorqueLockChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerActualRearDifferentialTorqueLockChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ActualRearDifferentialTorqueLock, 0, errno);
            manager.unregisterActualRearDifferentialTorqueLockChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onActualRearDifferentialTorqueLockChange.result);
    }

    @Test
    void test_getAFTER_RUN_STATUS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAFTER_RUN_STATUS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAFTER_RUN_STATUS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAFTER_RUN_STATUSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onAFTER_RUN_STATUSChange(int value) {
                onAFTER_RUN_STATUSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAFTER_RUN_STATUSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AFTER_RUN_STATUS, 0, errno);
            manager.unregisterAFTER_RUN_STATUSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAFTER_RUN_STATUSChange.result);
    }

    @Test
    void test_getAirFuelRatio() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getAirFuelRatio());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAirFuelRatio() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAirFuelRatioChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onAirFuelRatioChange(float value) {
                onAirFuelRatioChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAirFuelRatioChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.AirFuelRatio, 0.0f, errno);
            manager.unregisterAirFuelRatioChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAirFuelRatioChange.result);
    }

    @Test
    void test_getAirPress_Outsd() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAirPress_Outsd());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAirPress_Outsd() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAirPress_OutsdChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onAirPress_OutsdChange(int value) {
                onAirPress_OutsdChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAirPress_OutsdChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.AirPress_Outsd, 0.0f, errno);
            manager.unregisterAirPress_OutsdChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAirPress_OutsdChange.result);
    }

    @Test
    void test_getAPM_FailureReason() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAPM_FailureReason());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAPM_FailureReason() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAPM_FailureReasonChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onAPM_FailureReasonChange(int value) {
                onAPM_FailureReasonChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAPM_FailureReasonChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.APM_FailureReason, 0, errno);
            manager.unregisterAPM_FailureReasonChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAPM_FailureReasonChange.result);
    }

    @Test
    void test_getAPM_OperModeStatus() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getAPM_OperModeStatus());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAPM_OperModeStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAPM_OperModeStatusChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onAPM_OperModeStatusChange(float value) {
                onAPM_OperModeStatusChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAPM_OperModeStatusChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.APM_OperModeStatus, 0, errno);
            manager.unregisterAPM_OperModeStatusChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAPM_OperModeStatusChange.result);
    }

    @Test
    void test_getAPM_OutputPower() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getAPM_OutputPower());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAPM_OutputPower() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAPM_OutputPowerChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onAPM_OutputPowerChange(float value) {
                onAPM_OutputPowerChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAPM_OutputPowerChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.APM_OutputPower, 0.0f, errno);
            manager.unregisterAPM_OutputPowerChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAPM_OutputPowerChange.result);
    }

    @Test
    void test_getBARO_ENG() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBARO_ENG());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBARO_ENG() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBARO_ENGChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onBARO_ENGChange(int value) {
                onBARO_ENGChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBARO_ENGChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BARO_ENG, 0.0f, errno);
            manager.unregisterBARO_ENGChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBARO_ENGChange.result);
    }

    @Test
    void test_getBoostPressureIndication() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getBoostPressureIndication());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeBoostPressureIndication() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onBoostPressureIndicationChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onBoostPressureIndicationChange(int value) {
                onBoostPressureIndicationChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerBoostPressureIndicationChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.BoostPressureIndication, 0.0f, errno);
            manager.unregisterBoostPressureIndicationChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onBoostPressureIndicationChange.result);
    }

    @Test
    void test_getCOOLING_REQUIRED_STATUS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCOOLING_REQUIRED_STATUS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCOOLING_REQUIRED_STATUS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCOOLING_REQUIRED_STATUSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onCOOLING_REQUIRED_STATUSChange(int value) {
                onCOOLING_REQUIRED_STATUSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCOOLING_REQUIRED_STATUSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.COOLING_REQUIRED_STATUS, 0, errno);
            manager.unregisterCOOLING_REQUIRED_STATUSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCOOLING_REQUIRED_STATUSChange.result);
    }

    @Test
    void test_getDisplacement() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getDisplacement());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDisplacement() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDisplacementChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onDisplacementChange(float value) {
                onDisplacementChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDisplacementChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Displacement, 0.0f, errno);
            manager.unregisterDisplacementChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDisplacementChange.result);
    }

    @Test
    void test_getEngineAspiration() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineAspiration());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineAspiration() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineAspirationChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onEngineAspirationChange(int value) {
                onEngineAspirationChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineAspirationChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EngineAspiration, 0, errno);
            manager.unregisterEngineAspirationChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineAspirationChange.result);
    }

    @Test
    void test_getEngineTorqueDriverReq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngineTorqueDriverReq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngineTorqueDriverReq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngineTorqueDriverReqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onEngineTorqueDriverReqChange(int value) {
                onEngineTorqueDriverReqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngineTorqueDriverReqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EngineTorqueDriverReq, 0.0f, errno);
            manager.unregisterEngineTorqueDriverReqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngineTorqueDriverReqChange.result);
    }

    @Test
    void test_getEngLoad_OBD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getEngLoad_OBD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngLoad_OBD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngLoad_OBDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onEngLoad_OBDChange(float value) {
                onEngLoad_OBDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngLoad_OBDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EngLoad_OBD, 0.0f, errno);
            manager.unregisterEngLoad_OBDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngLoad_OBDChange.result);
    }

    @Test
    void test_getEngPwrUsageDisp() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEngPwrUsageDisp());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngPwrUsageDisp() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngPwrUsageDispChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onEngPwrUsageDispChange(int value) {
                onEngPwrUsageDispChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngPwrUsageDispChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EngPwrUsageDisp, 0.0f, errno);
            manager.unregisterEngPwrUsageDispChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngPwrUsageDispChange.result);
    }

    @Test
    void test_getEngTrq_Rq_ESC() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getEngTrq_Rq_ESC());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEngTrq_Rq_ESC() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEngTrq_Rq_ESCChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onEngTrq_Rq_ESCChange(float value) {
                onEngTrq_Rq_ESCChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEngTrq_Rq_ESCChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.EngTrq_Rq_ESC, 0.0f, errno);
            manager.unregisterEngTrq_Rq_ESCChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEngTrq_Rq_ESCChange.result);
    }

    @Test
    void test_getFt_Rr_SyncReq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFt_Rr_SyncReq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFt_Rr_SyncReq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFt_Rr_SyncReqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onFt_Rr_SyncReqChange(int value) {
                onFt_Rr_SyncReqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFt_Rr_SyncReqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Ft_Rr_SyncReq, 0, errno);
            manager.unregisterFt_Rr_SyncReqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFt_Rr_SyncReqChange.result);
    }

    @Test
    void test_getFt_RrCouplingTrq_percentage() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getFt_RrCouplingTrq_percentage());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFt_RrCouplingTrq_percentage() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFt_RrCouplingTrq_percentageChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onFt_RrCouplingTrq_percentageChange(float value) {
                onFt_RrCouplingTrq_percentageChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFt_RrCouplingTrq_percentageChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Ft_RrCouplingTrq_percentage, 0.0f, errno);
            manager.unregisterFt_RrCouplingTrq_percentageChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFt_RrCouplingTrq_percentageChange.result);
    }

    @Test
    void test_getHP_EngPwrMd_BLACK() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHP_EngPwrMd_BLACK());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHP_EngPwrMd_BLACK() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHP_EngPwrMd_BLACKChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onHP_EngPwrMd_BLACKChange(int value) {
                onHP_EngPwrMd_BLACKChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHP_EngPwrMd_BLACKChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.HP_EngPwrMd_BLACK, 0.0f, errno);
            manager.unregisterHP_EngPwrMd_BLACKChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHP_EngPwrMd_BLACKChange.result);
    }

    @Test
    void test_getIntakePressure_2() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getIntakePressure_2());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIntakePressure_2() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIntakePressure_2Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onIntakePressure_2Change(float value) {
                onIntakePressure_2Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIntakePressure_2Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.IntakePressure_2, 0, errno);
            manager.unregisterIntakePressure_2Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIntakePressure_2Change.result);
    }

    @Test
    void test_getIntkAirTempIntrClr() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getIntkAirTempIntrClr());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeIntkAirTempIntrClr() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onIntkAirTempIntrClrChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onIntkAirTempIntrClrChange(int value) {
                onIntkAirTempIntrClrChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerIntkAirTempIntrClrChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.IntkAirTempIntrClr, 0.0f, errno);
            manager.unregisterIntkAirTempIntrClrChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onIntkAirTempIntrClrChange.result);
    }

    @Test
    void test_getLimit_Max_Power_Sel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLimit_Max_Power_Sel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLimit_Max_Power_Sel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLimit_Max_Power_SelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onLimit_Max_Power_SelChange(int value) {
                onLimit_Max_Power_SelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLimit_Max_Power_SelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Limit_Max_Power_Sel, 0, errno);
            manager.unregisterLimit_Max_Power_SelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLimit_Max_Power_SelChange.result);
    }

    @Test
    void test_setLimit_Max_Power_Sel_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onSetLimit_Max_Power_Sel_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setLimit_Max_Power_Sel_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Limit_Max_Power_Sel_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getLTR_TARGET_TEMP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLTR_TARGET_TEMP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLTR_TARGET_TEMP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLTR_TARGET_TEMPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onLTR_TARGET_TEMPChange(int value) {
                onLTR_TARGET_TEMPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLTR_TARGET_TEMPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.LTR_TARGET_TEMP, 0.0f, errno);
            manager.unregisterLTR_TARGET_TEMPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLTR_TARGET_TEMPChange.result);
    }

    @Test
    void test_getMaxEngineTorque() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMaxEngineTorque());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMaxEngineTorque() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMaxEngineTorqueChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onMaxEngineTorqueChange(int value) {
                onMaxEngineTorqueChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMaxEngineTorqueChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.MaxEngineTorque, 0.0f, errno);
            manager.unregisterMaxEngineTorqueChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMaxEngineTorqueChange.result);
    }

    @Test
    void test_getN_Turb() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getN_Turb());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeN_Turb() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onN_TurbChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onN_TurbChange(int value) {
                onN_TurbChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerN_TurbChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.N_Turb, 0.0f, errno);
            manager.unregisterN_TurbChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onN_TurbChange.result);
    }

    @Test
    void test_getPowerLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPowerLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePowerLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPowerLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onPowerLevelChange(int value) {
                onPowerLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPowerLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PowerLevel, 0, errno);
            manager.unregisterPowerLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPowerLevelChange.result);
    }

    @Test
    void test_setPowerLevelReq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onSetPowerLevelReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setPowerLevelReq(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.PowerLevelReq);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getPrcntCplt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPrcntCplt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePrcntCplt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPrcntCpltChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onPrcntCpltChange(int value) {
                onPrcntCpltChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPrcntCpltChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.PrcntCplt, 0.0f, errno);
            manager.unregisterPrcntCpltChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPrcntCpltChange.result);
    }

    @Test
    void test_getRACE_CLDWN_BATT_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRACE_CLDWN_BATT_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRACE_CLDWN_BATT_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRACE_CLDWN_BATT_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onRACE_CLDWN_BATT_STATChange(int value) {
                onRACE_CLDWN_BATT_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRACE_CLDWN_BATT_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RACE_CLDWN_BATT_STAT, 0, errno);
            manager.unregisterRACE_CLDWN_BATT_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRACE_CLDWN_BATT_STATChange.result);
    }

    @Test
    void test_getRACE_CLDWN_DEAC_TIME() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRACE_CLDWN_DEAC_TIME());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRACE_CLDWN_DEAC_TIME() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRACE_CLDWN_DEAC_TIMEChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onRACE_CLDWN_DEAC_TIMEChange(int value) {
                onRACE_CLDWN_DEAC_TIMEChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRACE_CLDWN_DEAC_TIMEChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RACE_CLDWN_DEAC_TIME, 0, errno);
            manager.unregisterRACE_CLDWN_DEAC_TIMEChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRACE_CLDWN_DEAC_TIMEChange.result);
    }

    @Test
    void test_setRACE_CLDWN_ON_OFF_REQ() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onSetRACE_CLDWN_ON_OFF_REQFailed() {
                onSetFailed.result = true;
            }
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setRACE_CLDWN_ON_OFF_REQ(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.RACE_CLDWN_ON_OFF_REQ);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getRACE_CLDWN_SEL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRACE_CLDWN_SEL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRACE_CLDWN_SEL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRACE_CLDWN_SELChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onRACE_CLDWN_SELChange(int value) {
                onRACE_CLDWN_SELChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRACE_CLDWN_SELChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RACE_CLDWN_SEL, 0, errno);
            manager.unregisterRACE_CLDWN_SELChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRACE_CLDWN_SELChange.result);
    }

    @Test
    void test_getSYSTEM_STATUS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSYSTEM_STATUS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSYSTEM_STATUS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSYSTEM_STATUSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onSYSTEM_STATUSChange(int value) {
                onSYSTEM_STATUSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSYSTEM_STATUSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SYSTEM_STATUS, 0, errno);
            manager.unregisterSYSTEM_STATUSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSYSTEM_STATUSChange.result);
    }

    @Test
    void test_getTCASE_FAIL() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTCASE_FAIL());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTCASE_FAIL() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTCASE_FAILChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onTCASE_FAILChange(int value) {
                onTCASE_FAILChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTCASE_FAILChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TCASE_FAIL, 0, errno);
            manager.unregisterTCASE_FAILChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTCASE_FAILChange.result);
    }

    @Test
    void test_getTcase4Low() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTcase4Low());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTcase4Low() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTcase4LowChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onTcase4LowChange(int value) {
                onTcase4LowChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTcase4LowChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Tcase4Low, 0, errno);
            manager.unregisterTcase4LowChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTcase4LowChange.result);
    }

    @Test
    void test_getTcaseNtrlStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTcaseNtrlStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTcaseNtrlStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTcaseNtrlStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onTcaseNtrlStatChange(int value) {
                onTcaseNtrlStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTcaseNtrlStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TcaseNtrlStat, 0, errno);
            manager.unregisterTcaseNtrlStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTcaseNtrlStatChange.result);
    }

    @Test
    void test_getTCASERANGESTATUS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTCASERANGESTATUS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTCASERANGESTATUS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTCASERANGESTATUSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onTCASERANGESTATUSChange(int value) {
                onTCASERANGESTATUSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTCASERANGESTATUSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TCASERANGESTATUS, 0, errno);
            manager.unregisterTCASERANGESTATUSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTCASERANGESTATUSChange.result);
    }

    @Test
    void test_getTCM_ManMd() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTCM_ManMd());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTCM_ManMd() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTCM_ManMdChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onTCM_ManMdChange(int value) {
                onTCM_ManMdChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTCM_ManMdChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TCM_ManMd, 0, errno);
            manager.unregisterTCM_ManMdChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTCM_ManMdChange.result);
    }

    @Test
    void test_getTorque() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getTorque());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTorque() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTorqueChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onTorqueChange(float value) {
                onTorqueChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTorqueChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Torque, 0.0f, errno);
            manager.unregisterTorqueChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTorqueChange.result);
    }

    @Test
    void test_getTorque_Vectoring_Sel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTorque_Vectoring_Sel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTorque_Vectoring_Sel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTorque_Vectoring_SelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onTorque_Vectoring_SelChange(int value) {
                onTorque_Vectoring_SelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTorque_Vectoring_SelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Torque_Vectoring_Sel, 0, errno);
            manager.unregisterTorque_Vectoring_SelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTorque_Vectoring_SelChange.result);
    }

    @Test
    void test_setTorque_Vectoring_Sel_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onSetTorque_Vectoring_Sel_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setTorque_Vectoring_Sel_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.Torque_Vectoring_Sel_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getTrans_Trq_Ratio() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getTrans_Trq_Ratio());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrans_Trq_Ratio() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrans_Trq_RatioChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onTrans_Trq_RatioChange(float value) {
                onTrans_Trq_RatioChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrans_Trq_RatioChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Trans_Trq_Ratio, 0.0f, errno);
            manager.unregisterTrans_Trq_RatioChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrans_Trq_RatioChange.result);
    }

    @Test
    void test_getTrboBstPress() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrboBstPress());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrboBstPress() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrboBstPressChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onTrboBstPressChange(int value) {
                onTrboBstPressChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrboBstPressChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TrboBstPress, 0, errno);
            manager.unregisterTrboBstPressChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrboBstPressChange.result);
    }

    @Test
    void test_getTX_WARN() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTX_WARN());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTX_WARN() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTX_WARNChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback cb = new IVehiclePowerTrainManager.FcaIVehiclePowerTrainManagerCallback() {
            @Override
            public void onTX_WARNChange(int value) {
                onTX_WARNChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehiclePowerTrainManager manager = new VehiclePowerTrainManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTX_WARNChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TX_WARN, 0, errno);
            manager.unregisterTX_WARNChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTX_WARNChange.result);
    }

}

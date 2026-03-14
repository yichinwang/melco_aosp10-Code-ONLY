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
import com.fca.uconnect.managers.IVehicleExtrasManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleExtrasManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getCMP_DIR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCMP_DIR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCMP_DIR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCMP_DIRChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onCMP_DIRChange(int value) {
                onCMP_DIRChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCMP_DIRChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CMP_DIR, 0, errno);
            manager.unregisterCMP_DIRChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCMP_DIRChange.result);
    }

    @Test
    void test_getDoorLockStatus() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDoorLockStatus());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDoorLockStatus() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDoorLockStatusChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onDoorLockStatusChange(int value) {
                onDoorLockStatusChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDoorLockStatusChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DoorLockStatus, 0, errno);
            manager.unregisterDoorLockStatusChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDoorLockStatusChange.result);
    }

    @Test
    void test_getDOORS_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDOORS_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDOORS_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDOORS_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onDOORS_STATChange(int value) {
                onDOORS_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDOORS_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DOORS_STAT, 0, errno);
            manager.unregisterDOORS_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDOORS_STATChange.result);
    }

    @Test
    void test_getDR_LKD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDR_LKD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDR_LKD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDR_LKDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onDR_LKDChange(int value) {
                onDR_LKDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDR_LKDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DR_LKD, 0, errno);
            manager.unregisterDR_LKDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDR_LKDChange.result);
    }

    @Test
    void test_setEnhancedSound_Req() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSetFailed = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onSetEnhancedSound_ReqFailed() {
                onSetFailed.result = true;
            }
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.setEnhancedSound_Req(0, cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic.EnhancedSound_Req);
        } catch (PropertyNotSupported e) {
        }
        assertTrue(onSetFailed.result);
    }

    @Test
    void test_getEnhancedSoundSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getEnhancedSoundSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeEnhancedSoundSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onEnhancedSoundStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onEnhancedSoundStsChange(int value) {
                onEnhancedSoundStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerEnhancedSoundStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.EnhancedSoundSts, 0, errno);
            manager.unregisterEnhancedSoundStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onEnhancedSoundStsChange.result);
    }

    @Test
    void test_getExteriorRearReleaseSwitchSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getExteriorRearReleaseSwitchSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeExteriorRearReleaseSwitchSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onExteriorRearReleaseSwitchStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onExteriorRearReleaseSwitchStsChange(int value) {
                onExteriorRearReleaseSwitchStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerExteriorRearReleaseSwitchStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ExteriorRearReleaseSwitchSts, 0, errno);
            manager.unregisterExteriorRearReleaseSwitchStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onExteriorRearReleaseSwitchStsChange.result);
    }

    @Test
    void test_getFrontLeftLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFrontLeftLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFrontLeftLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFrontLeftLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onFrontLeftLevelChange(int value) {
                onFrontLeftLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFrontLeftLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.FrontLeftLevel, 0.0f, errno);
            manager.unregisterFrontLeftLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFrontLeftLevelChange.result);
    }

    @Test
    void test_getFrontRightLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFrontRightLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFrontRightLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFrontRightLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onFrontRightLevelChange(int value) {
                onFrontRightLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFrontRightLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.FrontRightLevel, 0.0f, errno);
            manager.unregisterFrontRightLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFrontRightLevelChange.result);
    }

    @Test
    void test_getHIBEAM_ON() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHIBEAM_ON());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHIBEAM_ON() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHIBEAM_ONChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onHIBEAM_ONChange(int value) {
                onHIBEAM_ONChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHIBEAM_ONChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HIBEAM_ON, 0, errno);
            manager.unregisterHIBEAM_ONChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHIBEAM_ONChange.result);
    }

    @Test
    void test_getHiBmLvr_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHiBmLvr_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHiBmLvr_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHiBmLvr_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onHiBmLvr_StatChange(int value) {
                onHiBmLvr_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHiBmLvr_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HiBmLvr_Stat, 0, errno);
            manager.unregisterHiBmLvr_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHiBmLvr_StatChange.result);
    }

    @Test
    void test_getHOOD_AJAR_STATUS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getHOOD_AJAR_STATUS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeHOOD_AJAR_STATUS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onHOOD_AJAR_STATUSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onHOOD_AJAR_STATUSChange(int value) {
                onHOOD_AJAR_STATUSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerHOOD_AJAR_STATUSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.HOOD_AJAR_STATUS, 0, errno);
            manager.unregisterHOOD_AJAR_STATUSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onHOOD_AJAR_STATUSChange.result);
    }

    @Test
    void test_getITBM_BrkStyle() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getITBM_BrkStyle());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeITBM_BrkStyle() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onITBM_BrkStyleChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onITBM_BrkStyleChange(int value) {
                onITBM_BrkStyleChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerITBM_BrkStyleChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ITBM_BrkStyle, 0, errno);
            manager.unregisterITBM_BrkStyleChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onITBM_BrkStyleChange.result);
    }

    @Test
    void test_getITBM_GAIN_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getITBM_GAIN_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeITBM_GAIN_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onITBM_GAIN_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onITBM_GAIN_STATChange(float value) {
                onITBM_GAIN_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerITBM_GAIN_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.ITBM_GAIN_STAT, 0.0f, errno);
            manager.unregisterITBM_GAIN_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onITBM_GAIN_STATChange.result);
    }

    @Test
    void test_getITBM_TrlrStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getITBM_TrlrStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeITBM_TrlrStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onITBM_TrlrStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onITBM_TrlrStatChange(int value) {
                onITBM_TrlrStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerITBM_TrlrStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ITBM_TrlrStat, 0, errno);
            manager.unregisterITBM_TrlrStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onITBM_TrlrStatChange.result);
    }

    @Test
    void test_getL_R_AJAR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getL_R_AJAR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeL_R_AJAR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onL_R_AJARChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onL_R_AJARChange(int value) {
                onL_R_AJARChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerL_R_AJARChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.L_R_AJAR, 0, errno);
            manager.unregisterL_R_AJARChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onL_R_AJARChange.result);
    }

    @Test
    void test_getL_R_Req_PE() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getL_R_Req_PE());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeL_R_Req_PE() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onL_R_Req_PEChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onL_R_Req_PEChange(int value) {
                onL_R_Req_PEChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerL_R_Req_PEChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.L_R_Req_PE, 0, errno);
            manager.unregisterL_R_Req_PEChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onL_R_Req_PEChange.result);
    }

    @Test
    void test_getLRW_PLRTY() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLRW_PLRTY());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLRW_PLRTY() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLRW_PLRTYChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onLRW_PLRTYChange(int value) {
                onLRW_PLRTYChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLRW_PLRTYChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LRW_PLRTY, 0, errno);
            manager.unregisterLRW_PLRTYChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLRW_PLRTYChange.result);
    }

    @Test
    void test_getLRWS_ST() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLRWS_ST());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLRWS_ST() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLRWS_STChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onLRWS_STChange(int value) {
                onLRWS_STChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLRWS_STChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LRWS_ST, 0, errno);
            manager.unregisterLRWS_STChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLRWS_STChange.result);
    }

    @Test
    void test_getMem_D_Pos_Rq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMem_D_Pos_Rq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMem_D_Pos_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMem_D_Pos_RqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onMem_D_Pos_RqChange(int value) {
                onMem_D_Pos_RqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMem_D_Pos_RqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Mem_D_Pos_Rq, 0, errno);
            manager.unregisterMem_D_Pos_RqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMem_D_Pos_RqChange.result);
    }

    @Test
    void test_getMem_D_Rc_Rq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMem_D_Rc_Rq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMem_D_Rc_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMem_D_Rc_RqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onMem_D_Rc_RqChange(int value) {
                onMem_D_Rc_RqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMem_D_Rc_RqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Mem_D_Rc_Rq, 0, errno);
            manager.unregisterMem_D_Rc_RqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMem_D_Rc_RqChange.result);
    }

    @Test
    void test_getMem_D_Sv_Rq() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMem_D_Sv_Rq());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMem_D_Sv_Rq() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMem_D_Sv_RqChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onMem_D_Sv_RqChange(int value) {
                onMem_D_Sv_RqChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMem_D_Sv_RqChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Mem_D_Sv_Rq, 0, errno);
            manager.unregisterMem_D_Sv_RqChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMem_D_Sv_RqChange.result);
    }

    @Test
    void test_getMirrAdj_P_Dn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMirrAdj_P_Dn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMirrAdj_P_Dn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMirrAdj_P_DnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onMirrAdj_P_DnChange(int value) {
                onMirrAdj_P_DnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMirrAdj_P_DnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MirrAdj_P_Dn, 0, errno);
            manager.unregisterMirrAdj_P_DnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMirrAdj_P_DnChange.result);
    }

    @Test
    void test_getMirrAdj_P_Lt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMirrAdj_P_Lt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMirrAdj_P_Lt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMirrAdj_P_LtChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onMirrAdj_P_LtChange(int value) {
                onMirrAdj_P_LtChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMirrAdj_P_LtChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MirrAdj_P_Lt, 0, errno);
            manager.unregisterMirrAdj_P_LtChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMirrAdj_P_LtChange.result);
    }

    @Test
    void test_getMirrAdj_P_Rt() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMirrAdj_P_Rt());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMirrAdj_P_Rt() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMirrAdj_P_RtChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onMirrAdj_P_RtChange(int value) {
                onMirrAdj_P_RtChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMirrAdj_P_RtChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MirrAdj_P_Rt, 0, errno);
            manager.unregisterMirrAdj_P_RtChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMirrAdj_P_RtChange.result);
    }

    @Test
    void test_getMirrAdj_P_Up() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMirrAdj_P_Up());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMirrAdj_P_Up() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMirrAdj_P_UpChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onMirrAdj_P_UpChange(int value) {
                onMirrAdj_P_UpChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMirrAdj_P_UpChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MirrAdj_P_Up, 0, errno);
            manager.unregisterMirrAdj_P_UpChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMirrAdj_P_UpChange.result);
    }

    @Test
    void test_getMirrFld_Rq_P() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getMirrFld_Rq_P());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMirrFld_Rq_P() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMirrFld_Rq_PChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onMirrFld_Rq_PChange(int value) {
                onMirrFld_Rq_PChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMirrFld_Rq_PChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.MirrFld_Rq_P, 0, errno);
            manager.unregisterMirrFld_Rq_PChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMirrFld_Rq_PChange.result);
    }

    @Test
    void test_getMOOD_LGT_INTS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getMOOD_LGT_INTS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeMOOD_LGT_INTS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onMOOD_LGT_INTSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onMOOD_LGT_INTSChange(float value) {
                onMOOD_LGT_INTSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerMOOD_LGT_INTSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.MOOD_LGT_INTS, 0.0f, errno);
            manager.unregisterMOOD_LGT_INTSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onMOOD_LGT_INTSChange.result);
    }

    @Test
    void test_getNumTrlAxles_TTPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNumTrlAxles_TTPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNumTrlAxles_TTPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNumTrlAxles_TTPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onNumTrlAxles_TTPMChange(int value) {
                onNumTrlAxles_TTPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNumTrlAxles_TTPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.NumTrlAxles_TTPM, 0, errno);
            manager.unregisterNumTrlAxles_TTPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNumTrlAxles_TTPMChange.result);
    }

    @Test
    void test_getNumTrlTires_TTPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getNumTrlTires_TTPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeNumTrlTires_TTPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onNumTrlTires_TTPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onNumTrlTires_TTPMChange(int value) {
                onNumTrlTires_TTPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerNumTrlTires_TTPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.NumTrlTires_TTPM, 0, errno);
            manager.unregisterNumTrlTires_TTPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onNumTrlTires_TTPMChange.result);
    }

    @Test
    void test_getOffRd_FL_Lvl() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOffRd_FL_Lvl());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOffRd_FL_Lvl() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOffRd_FL_LvlChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onOffRd_FL_LvlChange(int value) {
                onOffRd_FL_LvlChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOffRd_FL_LvlChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.OffRd_FL_Lvl, 0, errno);
            manager.unregisterOffRd_FL_LvlChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOffRd_FL_LvlChange.result);
    }

    @Test
    void test_getOffRd_FR_Lvl() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOffRd_FR_Lvl());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOffRd_FR_Lvl() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOffRd_FR_LvlChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onOffRd_FR_LvlChange(int value) {
                onOffRd_FR_LvlChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOffRd_FR_LvlChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.OffRd_FR_Lvl, 0, errno);
            manager.unregisterOffRd_FR_LvlChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOffRd_FR_LvlChange.result);
    }

    @Test
    void test_getOffRd_RL_Lvl() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOffRd_RL_Lvl());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOffRd_RL_Lvl() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOffRd_RL_LvlChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onOffRd_RL_LvlChange(int value) {
                onOffRd_RL_LvlChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOffRd_RL_LvlChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.OffRd_RL_Lvl, 0, errno);
            manager.unregisterOffRd_RL_LvlChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOffRd_RL_LvlChange.result);
    }

    @Test
    void test_getOffRd_RR_Lvl() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getOffRd_RR_Lvl());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeOffRd_RR_Lvl() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onOffRd_RR_LvlChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onOffRd_RR_LvlChange(int value) {
                onOffRd_RR_LvlChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerOffRd_RR_LvlChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.OffRd_RR_Lvl, 0, errno);
            manager.unregisterOffRd_RR_LvlChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onOffRd_RR_LvlChange.result);
    }

    @Test
    void test_getPaddlesModeSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPaddlesModeSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePaddlesModeSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPaddlesModeStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onPaddlesModeStsChange(int value) {
                onPaddlesModeStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPaddlesModeStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PaddlesModeSts, 0, errno);
            manager.unregisterPaddlesModeStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPaddlesModeStsChange.result);
    }

    @Test
    void test_getPANEL_INTS() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getPANEL_INTS());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePANEL_INTS() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPANEL_INTSChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onPANEL_INTSChange(float value) {
                onPANEL_INTSChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPANEL_INTSChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.PANEL_INTS, 0.0f, errno);
            manager.unregisterPANEL_INTSChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPANEL_INTSChange.result);
    }

    @Test
    void test_getPass_Door_Ajar_Status() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPass_Door_Ajar_Status());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePass_Door_Ajar_Status() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPass_Door_Ajar_StatusChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onPass_Door_Ajar_StatusChange(int value) {
                onPass_Door_Ajar_StatusChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPass_Door_Ajar_StatusChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Pass_Door_Ajar_Status, 0, errno);
            manager.unregisterPass_Door_Ajar_StatusChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPass_Door_Ajar_StatusChange.result);
    }

    @Test
    void test_getPSD_LT_DrStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPSD_LT_DrStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePSD_LT_DrStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPSD_LT_DrStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onPSD_LT_DrStatChange(int value) {
                onPSD_LT_DrStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPSD_LT_DrStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PSD_LT_DrStat, 0, errno);
            manager.unregisterPSD_LT_DrStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPSD_LT_DrStatChange.result);
    }

    @Test
    void test_getPSD_RT_DrStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPSD_RT_DrStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePSD_RT_DrStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPSD_RT_DrStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onPSD_RT_DrStatChange(int value) {
                onPSD_RT_DrStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPSD_RT_DrStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PSD_RT_DrStat, 0, errno);
            manager.unregisterPSD_RT_DrStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPSD_RT_DrStatChange.result);
    }

    @Test
    void test_getPSG_ODS_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getPSG_ODS_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changePSG_ODS_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onPSG_ODS_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onPSG_ODS_STATChange(int value) {
                onPSG_ODS_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerPSG_ODS_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.PSG_ODS_STAT, 0, errno);
            manager.unregisterPSG_ODS_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onPSG_ODS_STATChange.result);
    }

    @Test
    void test_getR_R_AJAR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getR_R_AJAR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeR_R_AJAR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onR_R_AJARChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onR_R_AJARChange(int value) {
                onR_R_AJARChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerR_R_AJARChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.R_R_AJAR, 0, errno);
            manager.unregisterR_R_AJARChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onR_R_AJARChange.result);
    }

    @Test
    void test_getRearLeftLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRearLeftLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRearLeftLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRearLeftLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onRearLeftLevelChange(int value) {
                onRearLeftLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRearLeftLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.RearLeftLevel, 0.0f, errno);
            manager.unregisterRearLeftLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRearLeftLevelChange.result);
    }

    @Test
    void test_getRearRightLevel() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRearRightLevel());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRearRightLevel() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRearRightLevelChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onRearRightLevelChange(int value) {
                onRearRightLevelChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRearRightLevelChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.RearRightLevel, 0.0f, errno);
            manager.unregisterRearRightLevelChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRearRightLevelChange.result);
    }

    @Test
    void test_getRR_DR_UNLKD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRR_DR_UNLKD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRR_DR_UNLKD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRR_DR_UNLKDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onRR_DR_UNLKDChange(int value) {
                onRR_DR_UNLKDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRR_DR_UNLKDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RR_DR_UNLKD, 0, errno);
            manager.unregisterRR_DR_UNLKDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRR_DR_UNLKDChange.result);
    }

    @Test
    void test_getSD_LO_Status() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSD_LO_Status());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSD_LO_Status() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSD_LO_StatusChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onSD_LO_StatusChange(int value) {
                onSD_LO_StatusChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSD_LO_StatusChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SD_LO_Status, 0, errno);
            manager.unregisterSD_LO_StatusChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSD_LO_StatusChange.result);
    }

    @Test
    void test_getSEAT_BELT_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSEAT_BELT_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSEAT_BELT_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSEAT_BELT_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onSEAT_BELT_STATChange(int value) {
                onSEAT_BELT_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSEAT_BELT_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SEAT_BELT_STAT, 0, errno);
            manager.unregisterSEAT_BELT_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSEAT_BELT_STATChange.result);
    }

    @Test
    void test_getSteeringWheelAngle() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getSteeringWheelAngle());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSteeringWheelAngle() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSteeringWheelAngleChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onSteeringWheelAngleChange(float value) {
                onSteeringWheelAngleChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSteeringWheelAngleChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.SteeringWheelAngle, 0.0f, errno);
            manager.unregisterSteeringWheelAngleChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSteeringWheelAngleChange.result);
    }

    @Test
    void test_getTLG_AJAR() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTLG_AJAR());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTLG_AJAR() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTLG_AJARChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTLG_AJARChange(int value) {
                onTLG_AJARChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTLG_AJARChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TLG_AJAR, 0, errno);
            manager.unregisterTLG_AJARChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTLG_AJARChange.result);
    }

    @Test
    void test_getTPM_Prog_Not_Complete() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTPM_Prog_Not_Complete());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTPM_Prog_Not_Complete() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTPM_Prog_Not_CompleteChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTPM_Prog_Not_CompleteChange(int value) {
                onTPM_Prog_Not_CompleteChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTPM_Prog_Not_CompleteChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TPM_Prog_Not_Complete, 0, errno);
            manager.unregisterTPM_Prog_Not_CompleteChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTPM_Prog_Not_CompleteChange.result);
    }

    @Test
    void test_getTPM_Programming_Complete() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTPM_Programming_Complete());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTPM_Programming_Complete() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTPM_Programming_CompleteChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTPM_Programming_CompleteChange(int value) {
                onTPM_Programming_CompleteChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTPM_Programming_CompleteChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TPM_Programming_Complete, 0, errno);
            manager.unregisterTPM_Programming_CompleteChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTPM_Programming_CompleteChange.result);
    }

    @Test
    void test_getTPMSensor_Programmed() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTPMSensor_Programmed());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTPMSensor_Programmed() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTPMSensor_ProgrammedChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTPMSensor_ProgrammedChange(int value) {
                onTPMSensor_ProgrammedChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTPMSensor_ProgrammedChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TPMSensor_Programmed, 0, errno);
            manager.unregisterTPMSensor_ProgrammedChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTPMSensor_ProgrammedChange.result);
    }

    @Test
    void test_getTrailer_Configured() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailer_Configured());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailer_Configured() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailer_ConfiguredChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTrailer_ConfiguredChange(int value) {
                onTrailer_ConfiguredChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailer_ConfiguredChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Trailer_Configured, 0, errno);
            manager.unregisterTrailer_ConfiguredChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailer_ConfiguredChange.result);
    }

    @Test
    void test_getTrailer_Not_Configured() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTrailer_Not_Configured());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailer_Not_Configured() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailer_Not_ConfiguredChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTrailer_Not_ConfiguredChange(int value) {
                onTrailer_Not_ConfiguredChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailer_Not_ConfiguredChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.Trailer_Not_Configured, 0, errno);
            manager.unregisterTrailer_Not_ConfiguredChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailer_Not_ConfiguredChange.result);
    }

    @Test
    void test_getTrailerBrake() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getTrailerBrake());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrailerBrake() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrailerBrakeChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTrailerBrakeChange(float value) {
                onTrailerBrakeChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrailerBrakeChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrailerBrake, 0.0f, errno);
            manager.unregisterTrailerBrakeChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrailerBrakeChange.result);
    }

    @Test
    void test_getTRK_OPN_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTRK_OPN_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTRK_OPN_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTRK_OPN_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTRK_OPN_STATChange(int value) {
                onTRK_OPN_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTRK_OPN_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TRK_OPN_STAT, 0, errno);
            manager.unregisterTRK_OPN_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTRK_OPN_STATChange.result);
    }

    @Test
    void test_getTrlTPMSetPress_TTPM() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getTrlTPMSetPress_TTPM());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTrlTPMSetPress_TTPM() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTrlTPMSetPress_TTPMChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTrlTPMSetPress_TTPMChange(float value) {
                onTrlTPMSetPress_TTPMChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTrlTPMSetPress_TTPMChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.TrlTPMSetPress_TTPM, 0.0f, errno);
            manager.unregisterTrlTPMSetPress_TTPMChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTrlTPMSetPress_TTPMChange.result);
    }

    @Test
    void test_getTurnInd_LT_ON() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTurnInd_LT_ON());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTurnInd_LT_ON() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTurnInd_LT_ONChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTurnInd_LT_ONChange(int value) {
                onTurnInd_LT_ONChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTurnInd_LT_ONChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TurnInd_LT_ON, 0, errno);
            manager.unregisterTurnInd_LT_ONChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTurnInd_LT_ONChange.result);
    }

    @Test
    void test_getTurnInd_RT_ON() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTurnInd_RT_ON());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTurnInd_RT_ON() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTurnInd_RT_ONChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTurnInd_RT_ONChange(int value) {
                onTurnInd_RT_ONChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTurnInd_RT_ONChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TurnInd_RT_ON, 0, errno);
            manager.unregisterTurnInd_RT_ONChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTurnInd_RT_ONChange.result);
    }

    @Test
    void test_getTurnIndLvr_Stat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getTurnIndLvr_Stat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeTurnIndLvr_Stat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onTurnIndLvr_StatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onTurnIndLvr_StatChange(int value) {
                onTurnIndLvr_StatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerTurnIndLvr_StatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.TurnIndLvr_Stat, 0, errno);
            manager.unregisterTurnIndLvr_StatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onTurnIndLvr_StatChange.result);
    }

    @Test
    void test_getWinPos_D_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWinPos_D_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWinPos_D_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWinPos_D_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWinPos_D_StsChange(int value) {
                onWinPos_D_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWinPos_D_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.WinPos_D_Sts, 0.0f, errno);
            manager.unregisterWinPos_D_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWinPos_D_StsChange.result);
    }

    @Test
    void test_getWinPos_P_Sts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWinPos_P_Sts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWinPos_P_Sts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWinPos_P_StsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWinPos_P_StsChange(int value) {
                onWinPos_P_StsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWinPos_P_StsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.WinPos_P_Sts, 0.0f, errno);
            manager.unregisterWinPos_P_StsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWinPos_P_StsChange.result);
    }

    @Test
    void test_getWPR_SYS_HIGH() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWPR_SYS_HIGH());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWPR_SYS_HIGH() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWPR_SYS_HIGHChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWPR_SYS_HIGHChange(int value) {
                onWPR_SYS_HIGHChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWPR_SYS_HIGHChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WPR_SYS_HIGH, 0, errno);
            manager.unregisterWPR_SYS_HIGHChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWPR_SYS_HIGHChange.result);
    }

    @Test
    void test_getWPR_SYS_INT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWPR_SYS_INT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWPR_SYS_INT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWPR_SYS_INTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWPR_SYS_INTChange(int value) {
                onWPR_SYS_INTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWPR_SYS_INTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WPR_SYS_INT, 0, errno);
            manager.unregisterWPR_SYS_INTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWPR_SYS_INTChange.result);
    }

    @Test
    void test_getWPR_SYS_LOW() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWPR_SYS_LOW());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWPR_SYS_LOW() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWPR_SYS_LOWChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWPR_SYS_LOWChange(int value) {
                onWPR_SYS_LOWChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWPR_SYS_LOWChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WPR_SYS_LOW, 0, errno);
            manager.unregisterWPR_SYS_LOWChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWPR_SYS_LOWChange.result);
    }

    @Test
    void test_getWPR_SYS_MIST() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWPR_SYS_MIST());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWPR_SYS_MIST() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWPR_SYS_MISTChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWPR_SYS_MISTChange(int value) {
                onWPR_SYS_MISTChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWPR_SYS_MISTChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WPR_SYS_MIST, 0, errno);
            manager.unregisterWPR_SYS_MISTChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWPR_SYS_MISTChange.result);
    }

    @Test
    void test_getWPR_SYS_OFF() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWPR_SYS_OFF());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWPR_SYS_OFF() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWPR_SYS_OFFChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWPR_SYS_OFFChange(int value) {
                onWPR_SYS_OFFChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWPR_SYS_OFFChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WPR_SYS_OFF, 0, errno);
            manager.unregisterWPR_SYS_OFFChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWPR_SYS_OFFChange.result);
    }

    @Test
    void test_getWPR_SYS_WASH() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWPR_SYS_WASH());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWPR_SYS_WASH() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWPR_SYS_WASHChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWPR_SYS_WASHChange(int value) {
                onWPR_SYS_WASHChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWPR_SYS_WASHChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WPR_SYS_WASH, 0, errno);
            manager.unregisterWPR_SYS_WASHChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWPR_SYS_WASHChange.result);
    }

    @Test
    void test_getWprSw6Posn() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWprSw6Posn());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWprSw6Posn() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWprSw6PosnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWprSw6PosnChange(int value) {
                onWprSw6PosnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWprSw6PosnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WprSw6Posn, 0, errno);
            manager.unregisterWprSw6PosnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWprSw6PosnChange.result);
    }

    @Test
    void test_getWprWash_R_Sw_Posn_V3() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWprWash_R_Sw_Posn_V3());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWprWash_R_Sw_Posn_V3() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWprWash_R_Sw_Posn_V3Change = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWprWash_R_Sw_Posn_V3Change(int value) {
                onWprWash_R_Sw_Posn_V3Change.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWprWash_R_Sw_Posn_V3Change(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WprWash_R_Sw_Posn_V3, 0, errno);
            manager.unregisterWprWash_R_Sw_Posn_V3Change(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWprWash_R_Sw_Posn_V3Change.result);
    }

    @Test
    void test_getWprWashSw_Psd() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getWprWashSw_Psd());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeWprWashSw_Psd() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onWprWashSw_PsdChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback cb = new IVehicleExtrasManager.FcaIVehicleExtrasManagerCallback() {
            @Override
            public void onWprWashSw_PsdChange(int value) {
                onWprWashSw_PsdChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleExtrasManager manager = new VehicleExtrasManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerWprWashSw_PsdChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.WprWashSw_Psd, 0, errno);
            manager.unregisterWprWashSw_PsdChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onWprWashSw_PsdChange.result);
    }

}

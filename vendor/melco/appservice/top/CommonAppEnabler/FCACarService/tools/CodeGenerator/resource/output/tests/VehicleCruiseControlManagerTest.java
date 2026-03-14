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
import com.fca.uconnect.managers.IVehicleCruiseControlManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleCruiseControlManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getACC_DistSwDec() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getACC_DistSwDec());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeACC_DistSwDec() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onACC_DistSwDecChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onACC_DistSwDecChange(int value) {
                onACC_DistSwDecChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerACC_DistSwDecChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ACC_DistSwDec, 0, errno);
            manager.unregisterACC_DistSwDecChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onACC_DistSwDecChange.result);
    }

    @Test
    void test_getACC_DistSwInc() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getACC_DistSwInc());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeACC_DistSwInc() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onACC_DistSwIncChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onACC_DistSwIncChange(int value) {
                onACC_DistSwIncChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerACC_DistSwIncChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ACC_DistSwInc, 0, errno);
            manager.unregisterACC_DistSwIncChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onACC_DistSwIncChange.result);
    }

    @Test
    void test_getACC_On() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getACC_On());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeACC_On() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onACC_OnChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onACC_OnChange(int value) {
                onACC_OnChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerACC_OnChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ACC_On, 0, errno);
            manager.unregisterACC_OnChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onACC_OnChange.result);
    }

    @Test
    void test_getAcceleratorSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAcceleratorSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAcceleratorSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAcceleratorStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onAcceleratorStsChange(int value) {
                onAcceleratorStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAcceleratorStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AcceleratorSts, 0, errno);
            manager.unregisterAcceleratorStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAcceleratorStsChange.result);
    }

    @Test
    void test_getAdaptiveCruiseEngaged() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getAdaptiveCruiseEngaged());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeAdaptiveCruiseEngaged() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onAdaptiveCruiseEngagedChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onAdaptiveCruiseEngagedChange(int value) {
                onAdaptiveCruiseEngagedChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerAdaptiveCruiseEngagedChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.AdaptiveCruiseEngaged, 0, errno);
            manager.unregisterAdaptiveCruiseEngagedChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onAdaptiveCruiseEngagedChange.result);
    }

    @Test
    void test_getCC_SetSpdDsplMPH() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCC_SetSpdDsplMPH());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCC_SetSpdDsplMPH() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCC_SetSpdDsplMPHChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onCC_SetSpdDsplMPHChange(int value) {
                onCC_SetSpdDsplMPHChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCC_SetSpdDsplMPHChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.CC_SetSpdDsplMPH, 0.0f, errno);
            manager.unregisterCC_SetSpdDsplMPHChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCC_SetSpdDsplMPHChange.result);
    }

    @Test
    void test_getCRUISE_EGD() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCRUISE_EGD());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCRUISE_EGD() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCRUISE_EGDChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onCRUISE_EGDChange(int value) {
                onCRUISE_EGDChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCRUISE_EGDChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CRUISE_EGD, 0, errno);
            manager.unregisterCRUISE_EGDChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCRUISE_EGDChange.result);
    }

    @Test
    void test_getCruiseControlOnOffSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCruiseControlOnOffSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCruiseControlOnOffSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCruiseControlOnOffStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onCruiseControlOnOffStsChange(int value) {
                onCruiseControlOnOffStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCruiseControlOnOffStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CruiseControlOnOffSts, 0, errno);
            manager.unregisterCruiseControlOnOffStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCruiseControlOnOffStsChange.result);
    }

    @Test
    void test_getCrusCnclSwitch() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCrusCnclSwitch());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCrusCnclSwitch() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCrusCnclSwitchChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onCrusCnclSwitchChange(int value) {
                onCrusCnclSwitchChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCrusCnclSwitchChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CrusCnclSwitch, 0, errno);
            manager.unregisterCrusCnclSwitchChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCrusCnclSwitchChange.result);
    }

    @Test
    void test_getDeceleratorSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getDeceleratorSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeDeceleratorSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onDeceleratorStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onDeceleratorStsChange(int value) {
                onDeceleratorStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerDeceleratorStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.DeceleratorSts, 0, errno);
            manager.unregisterDeceleratorStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onDeceleratorStsChange.result);
    }

    @Test
    void test_getLANE_DEPART_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getLANE_DEPART_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeLANE_DEPART_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onLANE_DEPART_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onLANE_DEPART_STATChange(int value) {
                onLANE_DEPART_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerLANE_DEPART_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.LANE_DEPART_STAT, 0, errno);
            manager.unregisterLANE_DEPART_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onLANE_DEPART_STATChange.result);
    }

    @Test
    void test_getRel_Pdl_ENG() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getRel_Pdl_ENG());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRel_Pdl_ENG() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRel_Pdl_ENGChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onRel_Pdl_ENGChange(float value) {
                onRel_Pdl_ENGChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRel_Pdl_ENGChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Rel_Pdl_ENG, 0.0f, errno);
            manager.unregisterRel_Pdl_ENGChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRel_Pdl_ENGChange.result);
    }

    @Test
    void test_getRel_Thrt_ENG() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0.0f, manager.getRel_Thrt_ENG());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRel_Thrt_ENG() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRel_Thrt_ENGChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onRel_Thrt_ENGChange(float value) {
                onRel_Thrt_ENGChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRel_Thrt_ENGChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.Rel_Thrt_ENG, 0.0f, errno);
            manager.unregisterRel_Thrt_ENGChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRel_Thrt_ENGChange.result);
    }

    @Test
    void test_getResumeSwitch() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getResumeSwitch());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeResumeSwitch() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onResumeSwitchChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onResumeSwitchChange(int value) {
                onResumeSwitchChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerResumeSwitchChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.ResumeSwitch, 0, errno);
            manager.unregisterResumeSwitchChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onResumeSwitchChange.result);
    }

    @Test
    void test_getSPEED_CTRL_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSPEED_CTRL_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSPEED_CTRL_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSPEED_CTRL_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onSPEED_CTRL_STATChange(int value) {
                onSPEED_CTRL_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSPEED_CTRL_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SPEED_CTRL_STAT, 0, errno);
            manager.unregisterSPEED_CTRL_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSPEED_CTRL_STATChange.result);
    }

    @Test
    void test_getSPEED_LMT_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getSPEED_LMT_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeSPEED_LMT_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onSPEED_LMT_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback cb = new IVehicleCruiseControlManager.FcaIVehicleCruiseControlManagerCallback() {
            @Override
            public void onSPEED_LMT_STATChange(int value) {
                onSPEED_LMT_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleCruiseControlManager manager = new VehicleCruiseControlManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerSPEED_LMT_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.SPEED_LMT_STAT, 0, errno);
            manager.unregisterSPEED_LMT_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onSPEED_LMT_STATChange.result);
    }

}

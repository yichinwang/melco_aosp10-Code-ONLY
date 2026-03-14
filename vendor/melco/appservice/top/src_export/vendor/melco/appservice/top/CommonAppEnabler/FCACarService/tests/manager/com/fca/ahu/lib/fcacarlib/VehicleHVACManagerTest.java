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
import com.fca.uconnect.managers.IVehicleHVACManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class VehicleHVACManagerTest {

    @Test
    void test_ctor() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);
        CAEStatic s = new CAEStatic();

        assertTrue(manager != null);
    }

    @Test
    void test_getManagerVersion() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        assertTrue(manager.getManagerVersion() != null);
    }

    @Test
    void test_getCompressorSts() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCompressorSts());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCompressorSts() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCompressorStsChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onCompressorStsChange(int value) {
                onCompressorStsChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCompressorStsChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.CompressorSts, 0.0f, errno);
            manager.unregisterCompressorStsChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCompressorStsChange.result);
    }

    @Test
    void test_getCompStat() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getCompStat());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeCompStat() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onCompStatChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onCompStatChange(int value) {
                onCompStatChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerCompStatChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.CompStat, 0, errno);
            manager.unregisterCompStatChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onCompStatChange.result);
    }

    @Test
    void test_getFANRequestNCA() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFANRequestNCA());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFANRequestNCA() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFANRequestNCAChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onFANRequestNCAChange(int value) {
                onFANRequestNCAChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFANRequestNCAChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FANRequestNCA, 0, errno);
            manager.unregisterFANRequestNCAChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFANRequestNCAChange.result);
    }

    @Test
    void test_getFT_DRV_ATC_TEMP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFT_DRV_ATC_TEMP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFT_DRV_ATC_TEMP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFT_DRV_ATC_TEMPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onFT_DRV_ATC_TEMPChange(int value) {
                onFT_DRV_ATC_TEMPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFT_DRV_ATC_TEMPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.FT_DRV_ATC_TEMP, 0.0f, errno);
            manager.unregisterFT_DRV_ATC_TEMPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFT_DRV_ATC_TEMPChange.result);
    }

    @Test
    void test_getFT_HVAC_BLW_FN_SP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFT_HVAC_BLW_FN_SP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFT_HVAC_BLW_FN_SP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFT_HVAC_BLW_FN_SPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onFT_HVAC_BLW_FN_SPChange(int value) {
                onFT_HVAC_BLW_FN_SPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFT_HVAC_BLW_FN_SPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.FT_HVAC_BLW_FN_SP, 0.0f, errno);
            manager.unregisterFT_HVAC_BLW_FN_SPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFT_HVAC_BLW_FN_SPChange.result);
    }

    @Test
    void test_getFT_HVAC_CTRL_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFT_HVAC_CTRL_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFT_HVAC_CTRL_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFT_HVAC_CTRL_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onFT_HVAC_CTRL_STATChange(int value) {
                onFT_HVAC_CTRL_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFT_HVAC_CTRL_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FT_HVAC_CTRL_STAT, 0, errno);
            manager.unregisterFT_HVAC_CTRL_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFT_HVAC_CTRL_STATChange.result);
    }

    @Test
    void test_getFT_HVAC_MD_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFT_HVAC_MD_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFT_HVAC_MD_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFT_HVAC_MD_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onFT_HVAC_MD_STATChange(int value) {
                onFT_HVAC_MD_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFT_HVAC_MD_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.FT_HVAC_MD_STAT, 0, errno);
            manager.unregisterFT_HVAC_MD_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFT_HVAC_MD_STATChange.result);
    }

    @Test
    void test_getFT_PSG_ATC_TEMP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getFT_PSG_ATC_TEMP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeFT_PSG_ATC_TEMP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onFT_PSG_ATC_TEMPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onFT_PSG_ATC_TEMPChange(int value) {
                onFT_PSG_ATC_TEMPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerFT_PSG_ATC_TEMPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.FT_PSG_ATC_TEMP, 0.0f, errno);
            manager.unregisterFT_PSG_ATC_TEMPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onFT_PSG_ATC_TEMPChange.result);
    }

    @Test
    void test_getR_FOG_RQ() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getR_FOG_RQ());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeR_FOG_RQ() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onR_FOG_RQChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onR_FOG_RQChange(int value) {
                onR_FOG_RQChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerR_FOG_RQChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.R_FOG_RQ, 0, errno);
            manager.unregisterR_FOG_RQChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onR_FOG_RQChange.result);
    }

    @Test
    void test_getR_HVAC_BLW_FN_SP() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getR_HVAC_BLW_FN_SP());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeR_HVAC_BLW_FN_SP() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onR_HVAC_BLW_FN_SPChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onR_HVAC_BLW_FN_SPChange(int value) {
                onR_HVAC_BLW_FN_SPChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerR_HVAC_BLW_FN_SPChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onFloatChange(CAEStatic.R_HVAC_BLW_FN_SP, 0.0f, errno);
            manager.unregisterR_HVAC_BLW_FN_SPChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onR_HVAC_BLW_FN_SPChange.result);
    }

    @Test
    void test_getR_HVAC_CTRL_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getR_HVAC_CTRL_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeR_HVAC_CTRL_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onR_HVAC_CTRL_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onR_HVAC_CTRL_STATChange(int value) {
                onR_HVAC_CTRL_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerR_HVAC_CTRL_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.R_HVAC_CTRL_STAT, 0, errno);
            manager.unregisterR_HVAC_CTRL_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onR_HVAC_CTRL_STATChange.result);
    }

    @Test
    void test_getR_HVAC_MD_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getR_HVAC_MD_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeR_HVAC_MD_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onR_HVAC_MD_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onR_HVAC_MD_STATChange(int value) {
                onR_HVAC_MD_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerR_HVAC_MD_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.R_HVAC_MD_STAT, 0, errno);
            manager.unregisterR_HVAC_MD_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onR_HVAC_MD_STATChange.result);
    }

    @Test
    void test_getRearModeCntrl() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRearModeCntrl());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRearModeCntrl() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRearModeCntrlChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onRearModeCntrlChange(int value) {
                onRearModeCntrlChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRearModeCntrlChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RearModeCntrl, 0, errno);
            manager.unregisterRearModeCntrlChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRearModeCntrlChange.result);
    }

    @Test
    void test_getRL_HEAT_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRL_HEAT_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRL_HEAT_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRL_HEAT_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onRL_HEAT_STATChange(int value) {
                onRL_HEAT_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRL_HEAT_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RL_HEAT_STAT, 0, errno);
            manager.unregisterRL_HEAT_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRL_HEAT_STATChange.result);
    }

    @Test
    void test_getRR_HEAT_STAT() {
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        assertTrue(manager != null);

        try {
            assertEquals(0, manager.getRR_HEAT_STAT());
        } catch (PropertyNotSupported e) {
        }
    }

    @Test
    void test_changeRR_HEAT_STAT() throws NoSuchFieldException, IllegalAccessException, RemoteException {
        BooleanWrap onRR_HEAT_STATChange = new BooleanWrap(false);
        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {
        };
        IVehicleHVACManager.FcaIVehicleHVACManagerCallback cb = new IVehicleHVACManager.FcaIVehicleHVACManagerCallback() {
            @Override
            public void onRR_HEAT_STATChange(int value) {
                onRR_HEAT_STATChange.result = true;
            }
        };
        ErrNo errno = new ErrNo();
        IVehicleHVACManager manager = new VehicleHVACManager(connection);

        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField("mFcaCarServiceCallback");
        _Callbacks.setAccessible(true);

        assertTrue(manager != null);

        try {
            manager.registerRR_HEAT_STATChange(cb);
            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onIntChange(CAEStatic.RR_HEAT_STAT, 0, errno);
            manager.unregisterRR_HEAT_STATChange(cb);
        } catch (PropertyNotSupported e) {
        }

        assertTrue(onRR_HEAT_STATChange.result);
    }

}

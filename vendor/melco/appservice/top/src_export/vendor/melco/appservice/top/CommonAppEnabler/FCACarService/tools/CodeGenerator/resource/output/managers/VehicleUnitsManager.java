/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcacarlib;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;
import com.fca.uconnect.managers.IVehicleUnitsManager;
import com.fca.uconnect.PropertyNotSupported;
import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;

public class VehicleUnitsManager extends Manager implements IVehicleUnitsManager {

    public VehicleUnitsManager(IFcaCarServiceInterface serviceConnection) {
        super(serviceConnection);
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public int getConsumptionUnit() throws PropertyNotSupported {
        return getInt(CAEStatic.ConsumptionUnit);
    }

    @Override
    public boolean registerConsumptionUnitChange(FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.ConsumptionUnit, new ManagerIntChangeCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleUnitsManagerCallback callback, int lid, int value) {
                callback.onConsumptionUnitChange(value);
            }
        });
    }

    @Override
    public boolean unregisterConsumptionUnitChange(FcaIVehicleUnitsManagerCallback callback) {
        return unregisterIntChange(CAEStatic.ConsumptionUnit, callback);
    }

    @Override
    public void setConsumptionUnit_Req(int value, FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.ConsumptionUnit_Req, value, new ManagerSetFailedCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleUnitsManagerCallback callback, int lid) {
                callback.onSetConsumptionUnit_ReqFailed();
            }
        });
    }

    @Override
    public int getDistanceUnit() throws PropertyNotSupported {
        return getInt(CAEStatic.DistanceUnit);
    }

    @Override
    public boolean registerDistanceUnitChange(FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.DistanceUnit, new ManagerIntChangeCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleUnitsManagerCallback callback, int lid, int value) {
                callback.onDistanceUnitChange(value);
            }
        });
    }

    @Override
    public boolean unregisterDistanceUnitChange(FcaIVehicleUnitsManagerCallback callback) {
        return unregisterIntChange(CAEStatic.DistanceUnit, callback);
    }

    @Override
    public int getEV_ConsumptionUnit() throws PropertyNotSupported {
        return getInt(CAEStatic.EV_ConsumptionUnit);
    }

    @Override
    public boolean registerEV_ConsumptionUnitChange(FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.EV_ConsumptionUnit, new ManagerIntChangeCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleUnitsManagerCallback callback, int lid, int value) {
                callback.onEV_ConsumptionUnitChange(value);
            }
        });
    }

    @Override
    public boolean unregisterEV_ConsumptionUnitChange(FcaIVehicleUnitsManagerCallback callback) {
        return unregisterIntChange(CAEStatic.EV_ConsumptionUnit, callback);
    }

    @Override
    public void setEV_ConsumptionUnit_Req(int value, FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        setInt(CAEStatic.EV_ConsumptionUnit_Req, value, new ManagerSetFailedCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onSetFailed(FcaIVehicleUnitsManagerCallback callback, int lid) {
                callback.onSetEV_ConsumptionUnit_ReqFailed();
            }
        });
    }

    @Override
    public int getLwsAngleType() throws PropertyNotSupported {
        float value = getFloat(CAEStatic.LwsAngleType);
        if (value == Float.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int)value;
    }

    @Override
    public boolean registerLwsAngleTypeChange(FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        return registerFloatChange(CAEStatic.LwsAngleType, new ManagerFloatChangeCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onFloatChange(FcaIVehicleUnitsManagerCallback callback, int lid, float value) {
                if (value == Float.MAX_VALUE) {
                    callback.onLwsAngleTypeChange(Integer.MAX_VALUE);
                } else {
                    callback.onLwsAngleTypeChange((int)value);
                }
            }
        });
    }

    @Override
    public boolean unregisterLwsAngleTypeChange(FcaIVehicleUnitsManagerCallback callback) {
        return unregisterFloatChange(CAEStatic.LwsAngleType, callback);
    }

    @Override
    public int getPowerUnit() throws PropertyNotSupported {
        return getInt(CAEStatic.PowerUnit);
    }

    @Override
    public boolean registerPowerUnitChange(FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PowerUnit, new ManagerIntChangeCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleUnitsManagerCallback callback, int lid, int value) {
                callback.onPowerUnitChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPowerUnitChange(FcaIVehicleUnitsManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PowerUnit, callback);
    }

    @Override
    public int getPressureUnit() throws PropertyNotSupported {
        return getInt(CAEStatic.PressureUnit);
    }

    @Override
    public boolean registerPressureUnitChange(FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.PressureUnit, new ManagerIntChangeCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleUnitsManagerCallback callback, int lid, int value) {
                callback.onPressureUnitChange(value);
            }
        });
    }

    @Override
    public boolean unregisterPressureUnitChange(FcaIVehicleUnitsManagerCallback callback) {
        return unregisterIntChange(CAEStatic.PressureUnit, callback);
    }

    @Override
    public int getSpeedUnit() throws PropertyNotSupported {
        return getInt(CAEStatic.SpeedUnit);
    }

    @Override
    public boolean registerSpeedUnitChange(FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.SpeedUnit, new ManagerIntChangeCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleUnitsManagerCallback callback, int lid, int value) {
                callback.onSpeedUnitChange(value);
            }
        });
    }

    @Override
    public boolean unregisterSpeedUnitChange(FcaIVehicleUnitsManagerCallback callback) {
        return unregisterIntChange(CAEStatic.SpeedUnit, callback);
    }

    @Override
    public int getTemperatureUnit() throws PropertyNotSupported {
        return getInt(CAEStatic.TemperatureUnit);
    }

    @Override
    public boolean registerTemperatureUnitChange(FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TemperatureUnit, new ManagerIntChangeCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleUnitsManagerCallback callback, int lid, int value) {
                callback.onTemperatureUnitChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTemperatureUnitChange(FcaIVehicleUnitsManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TemperatureUnit, callback);
    }

    @Override
    public int getTorqueUnit() throws PropertyNotSupported {
        return getInt(CAEStatic.TorqueUnit);
    }

    @Override
    public boolean registerTorqueUnitChange(FcaIVehicleUnitsManagerCallback callback) throws PropertyNotSupported {
        return registerIntChange(CAEStatic.TorqueUnit, new ManagerIntChangeCallback<FcaIVehicleUnitsManagerCallback>(callback) {
            @Override
            public void onIntChange(FcaIVehicleUnitsManagerCallback callback, int lid, int value) {
                callback.onTorqueUnitChange(value);
            }
        });
    }

    @Override
    public boolean unregisterTorqueUnitChange(FcaIVehicleUnitsManagerCallback callback) {
        return unregisterIntChange(CAEStatic.TorqueUnit, callback);
    }
}

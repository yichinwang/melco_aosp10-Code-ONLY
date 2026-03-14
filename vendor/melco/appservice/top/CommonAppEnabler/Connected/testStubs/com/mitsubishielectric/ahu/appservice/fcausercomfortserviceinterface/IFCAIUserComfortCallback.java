/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFCAIUserComfortCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFCAIUserComfortCallback extends IInterface {

    /**
     *
     * @param isDriver is set to true if request change is related to driver, else set to false if request change is for passenger.
     * @param lumbarInOutStatus is current status for lumbar In Out represented as an ordinal value
     * @return
     */
    void onLumbarInOutRequestChange(boolean isDriver, int lumbarInOutStatus) throws RemoteException;

    /**
     *
     * @param isDriver is set to true if request change is related to driver, else set to false if request change is for passenger.
     * @param lumbarUpDownStatus is current status for lumbar Up Down represented as an ordinal value
     * @return
     */
    void onLumbarUpDownRequestChange(boolean isDriver, int lumbarUpDownStatus) throws RemoteException;

    /**
     *
     * @param isDriver is set to true if request change is related to driver, else set to false if request change is for passenger.
     * @param bolsterBackStatus is current status for bolster Back represented as an ordinal value
     * @return
     */
    void onBolsterBackRequestChange(boolean isDriver, int bolsterBackStatus) throws RemoteException;

    /**
     *
     * @param isDriver is set to true if request change is related to driver, else set to false if request change is for passenger.
     * @param bolsterThighStatus is current status for bolster Thigh represented as an ordinal value
     * @return
     */
    void onBolsterThighRequestChange(boolean isDriver, int bolsterThighStatus) throws RemoteException;

    /**
     *
     * @param isDriver is set to true if request change is related to driver, else set to false if request change is for passenger.
     * @param massageControlStatus set to PRESSED if related massageControl is set to PRESSED, NOT_PRESSED otherwise represented as an ordinal value
     * @param massageType set to current massageType for related massageControl represented as an ordinal value
     * @param massageIntensity set to current massageIntensity for related massageIntensity represented as an ordinal value
     * @param massageControl set to current massage control that is requesting change represented as an ordinal value. massageControl must be set to
     *       GENERIC_REQ if this is not an upperBack_Massage_Req / Cushion_Massage_Req change otherwise to
     *           - UPPERBACK_MASSAGE_REQ if this is a request change for upperBack_Massage_Req.
     *           (massageControlStatus set to NOT_PRESSED = Massage UpperBack OFF, PRESSED = Massage UpperBack ON )
     *           - CUSHION_MASSAGE_REQ if this is a request change for Cushion_Massage_Req
     *           (massageControlStatus set as NOT_PRESSED = Cushion_Massage_Req OFF, PRESSED = Cushion_Massage_Req ON)
     */
    void onMassageRequestChange(boolean isDriver, int massageControlStatus, int massageType, int massageIntensity, int massageControl) throws RemoteException;

    public static abstract class Stub extends Binder implements IFCAIUserComfortCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}

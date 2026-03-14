/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.comfortseatserviceinterface;

import android.os.IBinder;
import android.os.RemoteException;

/**
 * Mock of IComfortSeatServiceInterface class
 */
public class IComfortSeatServiceInterface implements IBinder {
    public static class Stub {
        public static IComfortSeatServiceInterface asInterface(IBinder binder) {
            if (binder == null) {
                return null;
            }
            return (IComfortSeatServiceInterface)binder;
        }
    }

    public int mSeatZone;
    public int mHeatedSeatStatus;
    public boolean mThrow = false;

    public int mSeatZone_2;
    public int mVentedSeatStatus;
    public boolean mThrow_2 = false;

    public int mHeatedSteeringStatus;
    public boolean mThrow_3 = false;

    public void setHeatedSeatStatus(int seatZone, int heatedSeatStatus) throws RemoteException {
        if (mThrow) {
            throw new RemoteException();
        }

        mSeatZone = seatZone;
        mHeatedSeatStatus = heatedSeatStatus;
    }

    public void setVentedSeatStatus(int seatZone, int ventedSeatStatus) throws RemoteException {
        if (mThrow_2) {
            throw new RemoteException();
        }

        mSeatZone_2 = seatZone;
        mVentedSeatStatus = ventedSeatStatus;
    }

    public void setHeatedSteeringStatus(int heatedSteeringStatus) throws RemoteException {
        if (mThrow_3) {
            throw new RemoteException();
        }

        mHeatedSteeringStatus = heatedSteeringStatus;
    }
}

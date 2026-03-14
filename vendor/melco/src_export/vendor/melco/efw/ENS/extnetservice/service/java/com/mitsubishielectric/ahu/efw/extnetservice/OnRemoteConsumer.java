/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.extnetservice;

import android.os.RemoteException;

/** Do custom actions on Remote object */
@FunctionalInterface
public interface OnRemoteConsumer<T> {
    void apply(T l) throws RemoteException;
}

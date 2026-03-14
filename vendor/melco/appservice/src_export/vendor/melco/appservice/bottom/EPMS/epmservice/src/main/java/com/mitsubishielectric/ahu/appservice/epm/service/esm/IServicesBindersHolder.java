/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.esm;

import android.os.IBinder;

/** Defines holder for manager binders */
public interface IServicesBindersHolder {
    /** Update binder by its title */
    public void onServiceBinderChanged(String titles, IBinder binder);
}

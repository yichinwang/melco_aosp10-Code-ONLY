/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.utillib.connections;

import android.annotation.NonNull;
import android.content.ComponentName;
import android.os.IBinder;

/** Interface on client side to process Binder initialization and reset.
 */
public interface IServiceConnectionHandler {

    /** API to procees valid binder of specified Component.
     * @param service - name of Service for which Binder is provided.
     * @param iBinder - valid Binder of service.
     *
     * @return <code>true</code> in case if Binder was processed properly.
     */
    public boolean initManager(@NonNull ComponentName service, @NonNull IBinder iBinder);

    /** API to procees Binder reset.
     * @param service - name of Service for which Binder is not valid anymore.
     *
     * @return <code>true</code> in case if Binder reset was processed properly.
     */
    public boolean uninitManager(@NonNull ComponentName service);
}

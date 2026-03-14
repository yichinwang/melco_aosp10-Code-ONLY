/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.internal;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AbstractCommand;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VCpuCommands;

import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.TimeUnit;

/**
 * Extend SynchronousQueue to handle the case where the VCPU sends an invalid response, to avoid a
 * service crash, all response constructors handle the exception and set the isInvalidResponse to
 * true.
 * Check this status and return null if the response is not valid.
 * Return null also if timed out.
 *
 * @param <E> VCPU response or notification derived from AbstractCommand
 */
public class ResponseSynchronousQueue <E extends AbstractCommand> extends SynchronousQueue<E> {
    public ResponseSynchronousQueue() {
        super();
    }

    public ResponseSynchronousQueue(boolean b) {
        super(b);
    }

    @Override
    public E poll(long l, TimeUnit timeUnit) throws InterruptedException {
        E response = super.poll(l, timeUnit);
        if (response != null) {
            if (response.isInvalidCommand()) {
                DLog.getInstanceForAudModeSrv().w(DLog.LOG_ID_AUDIOMODESERVICE_21EF,
                        VCpuCommands.toHexString(response), response.getErrorMsg());
                return null;
            }
        } else {
            DLog.getInstanceForAudModeSrv().w(DLog.LOG_ID_AUDIOMODESERVICE_21F0,
                    "Timeout during poll()");
        }
        return response;
    }
}
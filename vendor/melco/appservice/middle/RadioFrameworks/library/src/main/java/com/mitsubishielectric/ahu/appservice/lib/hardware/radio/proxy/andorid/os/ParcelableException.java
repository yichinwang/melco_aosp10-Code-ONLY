/**
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.android.os;

/**
 * ParcelableExceptionクラス
 * <p>
 * CERT, ERR07-J.対策のためのクラス<BR>
 * 検出したExceptionは上位には通知しないので、RuntimeExceptionのサブクラスで対応
 * <p>
 * for framework use only
 */
public final class ParcelableException extends RuntimeException {

    /**
     * constructor
     * <p>
     * Local Trace tag #SWUD-IF-RAD-FW-MyException-ParcelableException-V01#
     * <p>
     * Trace tag #SRC-IF-RAD-MyException-ParcelableException-ParcelableException-V01#
     * @param message [in] message
     */
    public ParcelableException(String message) {
        super(message);
    }
}

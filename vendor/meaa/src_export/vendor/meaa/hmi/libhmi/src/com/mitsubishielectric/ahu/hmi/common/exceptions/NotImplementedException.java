/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.common.exceptions;

/**
 * Created by Oleksandr Strelchuk on 09.02.16.
 */

/**
 * Thrown to indicate that a block of code has not been implemented.Represents
 * the case where the author has yet to implement the logic at this point in the program.
 */
public final class NotImplementedException extends UnsupportedOperationException {
    private static final long serialVersionUID = 1L;

    public NotImplementedException(String detailMessage) {
        super(detailMessage);
    }

    public NotImplementedException() {
        super();
    }
}
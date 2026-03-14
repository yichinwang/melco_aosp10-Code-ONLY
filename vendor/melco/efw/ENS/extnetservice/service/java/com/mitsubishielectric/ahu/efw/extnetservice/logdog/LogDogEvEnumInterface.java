/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.extnetservice.logdog;

public interface LogDogEvEnumInterface {

    int getShift();

    LogParameter[] getParameters();

    int ordinal();
}

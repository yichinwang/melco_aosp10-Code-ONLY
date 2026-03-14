/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;

import org.junit.Test;

import static org.junit.Assert.*;

public class CommandValidatorBuilderTest {

    @Test
    public void getBuilderATL_LO() {
        assertNotNull(CommandValidatorBuilder.getValidator(EArchitectureType.ATL_LO));
    }

    @Test
    public void getBuilderATL_MI() {
        assertNotNull(CommandValidatorBuilder.getValidator(EArchitectureType.ATL_MI));
    }

    @Test
    public void getBuilderATL_HI() {
        assertNotNull(CommandValidatorBuilder.getValidator(EArchitectureType.ATL_HI));
    }

    @Test
    public void getBuilderPNET() {
        assertNotNull(CommandValidatorBuilder.getValidator(EArchitectureType.PNET));
    }

    @Test
    public void getBuilderCUSW() {
        assertNotNull(CommandValidatorBuilder.getValidator(EArchitectureType.CUSW));
    }

    @Test
    public void getBuilderUNKNOWN() {
        assertNotNull(CommandValidatorBuilder.getValidator(EArchitectureType.UNKNOWN));
    }
}

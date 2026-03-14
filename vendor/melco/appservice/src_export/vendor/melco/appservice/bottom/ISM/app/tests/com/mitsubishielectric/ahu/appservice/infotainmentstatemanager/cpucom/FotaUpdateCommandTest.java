package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.junit.Assert.*;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import org.junit.Test;

public class FotaUpdateCommandTest {
    @Test
    public void commandCreateTest() {
        FotaUpdateCommand uut = new FotaUpdateCommand(EFotaUpdateState.AVAILABLE);
        assertEquals(1, uut.data[0]);
        assertEquals(0, uut.data[1]);
        assertEquals(0x85, uut.cmd);
        assertEquals(0x8F, uut.subCmd);
    }

    @Test
    public void checkAvailableTest() {
        FotaUpdateCommand uut = new FotaUpdateCommand(EFotaUpdateState.AVAILABLE);
        assertEquals(1, uut.data[2]);
    }

    @Test
    public void checkUnavailableTest() {
        FotaUpdateCommand uut = new FotaUpdateCommand(EFotaUpdateState.NOT_AVAILABLE);
        assertEquals(0, uut.data[2]);
    }

    @Test
    public void checkFinishedTest() {
        FotaUpdateCommand uut = new FotaUpdateCommand(EFotaUpdateState.FINISHED);
        assertEquals(2, uut.data[2]);
    }

    @Test
    public void checkAvailableUserOffTest() {
        FotaUpdateCommand uut = new FotaUpdateCommand(EFotaUpdateState.AVAILABLE_USER_OFF);
        assertEquals(3, uut.data[2]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void illegalStateTest() {
        FotaUpdateCommand uut = new FotaUpdateCommand(EFotaUpdateState.UNKNOWN);
    }
}

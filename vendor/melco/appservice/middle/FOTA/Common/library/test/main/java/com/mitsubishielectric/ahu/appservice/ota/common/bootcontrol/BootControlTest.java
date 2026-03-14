/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol;

import android.hardware.boot.V1_0.IBootControl;
import android.os.RemoteException;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.NoSuchElementException;

import static com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl.SLOT_A;
import static com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl.SLOT_B;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * Tests for BootControl class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(IBootControl.class)
public class BootControlTest {
    private final static int WRONG_SLOT_VALUE = -1;
    private final static long IBOOT_CONTROL_DEATH_COOKIE = 1111;

    @Mock private IBootControl mockIBootControl;

    public static BootControl getBootControl(IBootControl mockIBootControl) throws RemoteException {
        when(IBootControl.getService()).thenReturn(mockIBootControl);
        BootControl bootControl = new BootControl();
        assertNotNull(bootControl);
        return bootControl;
    }

    public static BootControl getBootControlWithoutService(IBootControl mockIBootControl) throws RemoteException {
        when(IBootControl.getService()).thenReturn(mockIBootControl);
        BootControl bootControl = new BootControl();
        BootControl.DeathLink dLink = bootControl.new DeathLink();
        dLink.serviceDied(IBOOT_CONTROL_DEATH_COOKIE);
        assertNotNull(bootControl);
        return bootControl;
    }

    @Before
    public void setup() {
        mockStatic(IBootControl.class);
    }

    @Test
    public void BootControlConstructor() throws RemoteException {
        when(IBootControl.getService()).thenReturn(mockIBootControl);
        BootControl bootControl = new BootControl();
        assertNotNull(bootControl);
    }

    @Test
    public void BootControlConstructorWithRemoteException() throws RemoteException {
        when(IBootControl.getService()).thenThrow(new RemoteException());
        BootControl bootControl = new BootControl();
        assertNotNull(bootControl);
    }

    @Test
    public void BootControlConstructorWithNoSuchElementException() throws RemoteException {
        when(IBootControl.getService()).thenThrow(new NoSuchElementException());
        BootControl bootControl = new BootControl();
        assertNotNull(bootControl);
    }

    @Test
    public void getCurrentSlotWithoutService() throws RemoteException {
        BootControl bootControl = getBootControlWithoutService(mockIBootControl);
        assertNotNull(bootControl);
        assertNotEquals("Slot value", WRONG_SLOT_VALUE, bootControl.getCurrentSlot());
    }

    @Test
    public void getCurrentSlot() throws RemoteException {
        when(IBootControl.getService()).thenReturn(mockIBootControl);
        BootControl bootControl = new BootControl();
        assertNotEquals("Slot value", WRONG_SLOT_VALUE, bootControl.getCurrentSlot());
    }

    @Test
    public void getCurrentSlotWithException() throws RemoteException {
        BootControl bootControl = getBootControl(mockIBootControl);
        when(mockIBootControl.getCurrentSlot()).thenThrow(new RemoteException());
        assertNotNull(bootControl);
        int slot = bootControl.getCurrentSlot();
        verify(mockIBootControl, times(1)).getCurrentSlot();
        assertEquals("Slot value", WRONG_SLOT_VALUE, slot);
    }

    @Test
    public void swapSlots() throws RemoteException {
        BootControl bootControl = getBootControl(mockIBootControl);

        when(mockIBootControl.getCurrentSlot()).thenReturn(SLOT_A);
        bootControl.swapSlots();
        verify(mockIBootControl, times(1)).setActiveBootSlot(SLOT_B);

        when(mockIBootControl.getCurrentSlot()).thenReturn(SLOT_B);
        bootControl.swapSlots();
        verify(mockIBootControl, times(1)).setActiveBootSlot(SLOT_A);
    }

    @Test
    public void swapSlotsWithoutService() throws RemoteException {
        BootControl bootControl = getBootControlWithoutService(mockIBootControl);

        when(mockIBootControl.getCurrentSlot()).thenReturn(SLOT_A);
        bootControl.swapSlots();
        verify(mockIBootControl, times(1)).setActiveBootSlot(SLOT_B);

        when(mockIBootControl.getCurrentSlot()).thenReturn(SLOT_B);
        bootControl.swapSlots();
        verify(mockIBootControl, times(1)).setActiveBootSlot(SLOT_A);
    }

    @Test
    public void swapSlotsWithRemoteException() throws RemoteException {
        BootControl bootControl = getBootControl(mockIBootControl);

        when(mockIBootControl.setActiveBootSlot(anyInt())).thenThrow(new RemoteException());

        when(mockIBootControl.getCurrentSlot()).thenReturn(SLOT_A);
        bootControl.swapSlots();
        verify(mockIBootControl, times(1)).setActiveBootSlot(SLOT_B);

        when(mockIBootControl.getCurrentSlot()).thenReturn(SLOT_B);
        bootControl.swapSlots();
        verify(mockIBootControl, times(1)).setActiveBootSlot(SLOT_A);
    }

    @Test
    public void isSlotBootable() throws RemoteException {
        BootControl bootControl = getBootControl(mockIBootControl);
        when(mockIBootControl.isSlotBootable(anyInt())).thenReturn(1);
        boolean isBootable = bootControl.isSlotBootable(SLOT_A);
        assertTrue(isBootable);
    }

    @Test
    public void isSlotBootableWithoutService() throws RemoteException {
        BootControl bootControl = getBootControlWithoutService(mockIBootControl);
        when(mockIBootControl.isSlotBootable(anyInt())).thenReturn(1);
        boolean isBootable = bootControl.isSlotBootable(SLOT_A);
        assertTrue(isBootable);
    }

    @Test
    public void isSlotBootableWithRemoteException() throws RemoteException {
        BootControl bootControl = getBootControl(mockIBootControl);
        when(mockIBootControl.isSlotBootable(anyInt())).thenThrow(new RemoteException());
        boolean isBootable = bootControl.isSlotBootable(SLOT_A);
        assertFalse(isBootable);
    }

    @Test
    public void setSlotAsUnbootable() throws RemoteException {
        BootControl bootControl = getBootControl(mockIBootControl);
        when(mockIBootControl.setSlotAsUnbootable(anyInt())).thenReturn(null);
        bootControl.setSlotAsUnbootable(SLOT_A);
        verify(mockIBootControl, times(1)).setSlotAsUnbootable(SLOT_A);
    }

    @Test
    public void setSlotAsUnbootableWithoutService() throws RemoteException {
        BootControl bootControl = getBootControlWithoutService(mockIBootControl);
        when(mockIBootControl.setSlotAsUnbootable(anyInt())).thenReturn(null);
        bootControl.setSlotAsUnbootable(SLOT_A);
        verify(mockIBootControl, times(1)).setSlotAsUnbootable(SLOT_A);
    }

    @Test
    public void setSlotAsUnbootableWithRemoteException() throws RemoteException {
        BootControl bootControl = getBootControl(mockIBootControl);
        when(mockIBootControl.setSlotAsUnbootable(anyInt())).thenThrow(new RemoteException());
        bootControl.setSlotAsUnbootable(SLOT_A);
        assertNotNull(bootControl);
    }

    @Test
    public void setActiveBootSlot() throws RemoteException {
        BootControl bootControl = getBootControl(mockIBootControl);
        when(mockIBootControl.setActiveBootSlot(anyInt())).thenReturn(null);
        bootControl.setActiveBootSlot(SLOT_A);
        verify(mockIBootControl, times(1)).setActiveBootSlot(SLOT_A);
    }

    @Test
    public void setActiveBootSlotWithoutService() throws RemoteException {
        BootControl bootControl = getBootControlWithoutService(mockIBootControl);
        when(mockIBootControl.setActiveBootSlot(anyInt())).thenReturn(null);
        bootControl.setActiveBootSlot(SLOT_A);
        verify(mockIBootControl, times(1)).setActiveBootSlot(SLOT_A);
    }

    @Test
    public void setActiveBootSlotWithRemoteException() throws RemoteException {
        BootControl bootControl = getBootControl(mockIBootControl);
        when(mockIBootControl.setActiveBootSlot(anyInt())).thenThrow(new RemoteException());
        bootControl.setActiveBootSlot(SLOT_A);
        assertNotNull(bootControl);

    }
}

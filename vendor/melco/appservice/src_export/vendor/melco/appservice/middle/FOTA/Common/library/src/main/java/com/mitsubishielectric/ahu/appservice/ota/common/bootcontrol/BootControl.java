/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol;

import android.hardware.boot.V1_0.BoolResult;
import android.hardware.boot.V1_0.IBootControl;
import android.os.HwBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;

import java.util.NoSuchElementException;

public class BootControl {
    public static final int SLOT_A = 0;
    public static final int SLOT_B = 1;
    public static final int INVALID_SLOT = -1;
    public static final int REMOTE_EXCEPTION = -2;
    public static final int DEFAULT_SLOTS_QUANTITY = 2;
    public static final String DEFAULT_SLOT_SUFFIX = "";

    private long IBOOT_CONTROL_DEATH_COOKIE = 1111;

    private IBootControl mBootService;

    public BootControl() {
        init();
    }

    private void init() {
        try {
            mBootService = IBootControl.getService(true);
            mBootService.linkToDeath(new DeathLink(), IBOOT_CONTROL_DEATH_COOKIE);
        } catch (NoSuchElementException e) {
            CommonLog.w(LibOtaCommonLog.LogID.BC_SERVICE_NOT_FOUND);
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "BootControl: " + e);
        } catch (RemoteException|NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.BC_SERVICE_NOT_RESPNDING);
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "BootControl: " + e);
        }
    }

    public int getCurrentSlot() {
        int slot = INVALID_SLOT;

        if (mBootService == null) {
            init();
        }

        try {
            slot = mBootService.getCurrentSlot();
            CommonLog.i(LibOtaCommonLog.LogID.BC_SLOT_IS, slot);
        } catch (RemoteException|NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.BC_GET_SLOT_ERROR);
        }
        return slot;
    }

    public int getInactiveSlot() {
        int currentSlot = getCurrentSlot();
        int inactiveSlot = INVALID_SLOT;
        if (currentSlot != INVALID_SLOT) {
            inactiveSlot = ( currentSlot == SLOT_A ? SLOT_B : SLOT_A );
        }
        return inactiveSlot;
    }

    public void swapSlots() {
        int slot;

        if (mBootService == null) {
            init();
        }

        slot = getCurrentSlot();

        try {
            if (slot == SLOT_A) {
                mBootService.setActiveBootSlot(SLOT_B);
                CommonLog.i(LibOtaCommonLog.LogID.BC_SET_SLOT_TO, SLOT_B);
            } else if (slot == SLOT_B) {
                mBootService.setActiveBootSlot(SLOT_A);
                CommonLog.i(LibOtaCommonLog.LogID.BC_SET_SLOT_TO, SLOT_A);
            } else {
                CommonLog.i(LibOtaCommonLog.LogID.BC_SET_SLOT_TO, "NOT SLOT_A or SLOT_B");
            }
        } catch (RemoteException|NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.BC_SWAP_SLOT_ERROR);
        }
    }

    public boolean isSlotBootable(int slot) {
        if (mBootService == null) {
            init();
        }
        boolean isBootable = false;
        try {
            isBootable = (mBootService.isSlotBootable(slot) == BoolResult.TRUE);
            CommonLog.i(LibOtaCommonLog.LogID.BC_IS_SLOT_BOOTABLE, slot, String.valueOf(isBootable));
        } catch (RemoteException|NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.BC_IS_SLOT_BOOTABLE_RE, e.toString());
            return false;
        }
        return isBootable;
    }

    public void setSlotAsUnbootable(int slot) {
        if (mBootService == null) {
            init();
        }

        try {
            mBootService.setSlotAsUnbootable(slot);
        } catch (RemoteException|NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.BC_SET_SLOT_AS_UNBOOTABLE_RE, e.toString());
            return;
        }

        CommonLog.d(LibOtaCommonLog.LogID.BC_SLOT_SET_TO_UNBOOTABLE, slot);
    }

    public void setActiveBootSlot(int slot) {
        if (mBootService == null) {
            init();
        }

        try {
            mBootService.setActiveBootSlot(slot);
        } catch (RemoteException|NullPointerException e) {
            CommonLog.d(LibOtaCommonLog.LogID.BC_SET_ACTIVE_BOOT_SLOT_RE, e.toString());
            return;
        }

        CommonLog.d(LibOtaCommonLog.LogID.BC_SLOT_SET_ACTIVE, slot);
    }

    public boolean isSlotMarkedSuccessful(int slot) {
        if (mBootService == null) {
            init();
        }
        boolean isSlotMarkedSuccessful = false;
        try {
            isSlotMarkedSuccessful = (mBootService.isSlotMarkedSuccessful(slot) == BoolResult.TRUE);
            CommonLog.i(LibOtaCommonLog.LogID.BC_IS_SLOT_SUCCESSFUL, slot, String.valueOf(isSlotMarkedSuccessful));
        } catch (RemoteException|NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.BC_IS_SLOT_SUCCESSFUL_RE, slot, e.toString());
            return false;
        }
        return isSlotMarkedSuccessful;
    }

    public int getSlotsQuantity() {
        int slotsQuantity = DEFAULT_SLOTS_QUANTITY;

        if (mBootService == null) {
            init();
        }

        try {
            slotsQuantity = mBootService.getNumberSlots();
            CommonLog.i(LibOtaCommonLog.LogID.BC_GET_SLOT_NUMBER, slotsQuantity);
        } catch (RemoteException|NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.BC_GET_SLOT_NUMBER_RE, e.toString());
        }
        return slotsQuantity;
    }

    public String getSuffix(int slot) {
        String suffix = DEFAULT_SLOT_SUFFIX;

        if (mBootService == null) {
            init();
        }

        try {
            suffix = mBootService.getSuffix(slot);
            CommonLog.i(LibOtaCommonLog.LogID.BC_GET_SLOT_SUFFIX, slot, suffix);
        } catch (RemoteException|NullPointerException e) {
            CommonLog.w(LibOtaCommonLog.LogID.BC_GET_SLOT_SUFFIX_RE, slot, e.toString());
        }
        return suffix;
    }

    public void printBootControlInfo() {
        getSlotsQuantity();
        getCurrentSlot();
        isSlotBootable(BootControl.SLOT_A);
        isSlotBootable(BootControl.SLOT_B);
        isSlotMarkedSuccessful(BootControl.SLOT_A);
        isSlotMarkedSuccessful(BootControl.SLOT_B);
        getSuffix(BootControl.SLOT_A);
        getSuffix(BootControl.SLOT_B);
    }

    class DeathLink implements HwBinder.DeathRecipient {
        public DeathLink() {
        }

        @Override
        public void serviceDied(long cookie) {
            if (cookie == IBOOT_CONTROL_DEATH_COOKIE) {
                CommonLog.w(LibOtaCommonLog.LogID.BC_DIED_COOKIE_IS, (int) cookie);
                mBootService = null;
            }
        }
    }
}

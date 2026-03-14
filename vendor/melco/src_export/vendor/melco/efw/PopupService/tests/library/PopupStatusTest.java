/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;

import android.graphics.Rect;
import android.os.Parcel;
import android.os.Parcelable;

public final class PopupStatusTest {

    private PopupStatus status;

    @Test
    void UT_001_create() {
        Rect rect = new Rect(0, 0, 0, 0);
        status = new PopupStatus(0, rect, rect, 0, true);
    }

    @Test
    void UT_002_describeContents() {
        Rect rect = new Rect(0, 0, 0, 0);
        status = new PopupStatus(0, rect, rect, 0, true);
        status.describeContents();
    }

    @Test
    void UT_003_writeToParcel() {
        Parcel parcel = new Parcel();
        Rect rect = new Rect(0, 0, 0, 0);
        status = new PopupStatus(0, rect, rect, 0, true);
        status.writeToParcel(parcel, 0);
    }

    @Test
    void UT_004_readFromParcel() {
        Parcel parcel = new Parcel();
        Rect rect = new Rect(0, 0, 0, 0);
        status = new PopupStatus(0, rect, rect, 0, true);
        status.readFromParcel(parcel);
    }

    @Test
    void UT_005_getTotalRect() {
        Rect rect = new Rect(0, 0, 0, 0);
        status = new PopupStatus(0, rect, rect, 0, true);
        status.getTotalRect();
    }

    @Test
    void UT_006_isBackgroundShaded() {
        Rect rect = new Rect(0, 0, 0, 0);
        status = new PopupStatus(0, rect, rect, 0, true);
        status.isBackgroundShaded();
    }
}
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.graphics.Point;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

public final class ExtPopupUpdateInfoTest {

    private ExtPopupUpdateInfo updateInfo = null;

    @Test
    void UT_001_readFromParcelAndCreateArray() {
        Parcel parcel = new Parcel();

        ExtPopupUpdateInfo obj = ExtPopupUpdateInfo.CREATOR.createFromParcel(parcel);
        ExtPopupUpdateInfo.CREATOR.newArray(1);
        assertNotNull(obj);
    }

    @BeforeEach
    void init() {
        Parcel parcel = new Parcel();
        updateInfo = ExtPopupUpdateInfo.CREATOR.createFromParcel(parcel);
    }

    @Test
    void UT_002_describeContents() {
        updateInfo.describeContents();
    }

    @Test
    void UT_003_writeToParcel() {
        Parcel parcel = new Parcel();
        updateInfo.writeToParcel(parcel, 0);
        Point position = new Point();
        updateInfo.setDisplayPosition(position);
        updateInfo.writeToParcel(parcel, 0);
    }

    @Test
    void UT_004_setOperationEnabled() {
        updateInfo.setOperationEnabled(false);
    }

    @Test
    void UT_005_setOperationEnabledParts() {
        int arr[] = { 1, 2, 3 };
        updateInfo.setOperationEnabledParts(arr);
    }

    @Test
    void UT_006_setDisplayPosition() {
        Point position = new Point();
        updateInfo.setDisplayPosition(position, false);
    }

    @Test
    void UT_007_setMinimumDisplayTime() {
        updateInfo.setMinimumDisplayTime(0);
    }

    @Test
    void UT_008_setVisibility() {
        Bundle visInfo = new Bundle();
        updateInfo.setVisibility(visInfo);
    }

    @Test
    void UT_009_setTextColor() {
        Bundle colors = new Bundle();
        updateInfo.setTextColor(colors);
    }

    @Test
    void UT_010_log() {
        Point position = new Point();
        updateInfo.setDisplayPosition(position);
        LogdogCyclicData data = new LogdogCyclicData(0);
        updateInfo.log(data);
    }

    @Test
    void UT_011_setDisplayStrings() {
        Bundle displayStrings = new Bundle();
        updateInfo.setDisplayStrings(displayStrings);
    }

    @Test
    void UT_012_setDisplayImages() {
        Bundle displayImages = new Bundle();
        updateInfo.setDisplayImages(displayImages);
    }

    @Test
    void UT_013_setDisplayBackgroundImages() {
        Bundle displayImages = new Bundle();
        updateInfo.setDisplayBackgroundImages(displayImages);
    }

    @Test
    void UT_014_setProgress() {
        Bundle progresses = new Bundle();
        updateInfo.setProgress(progresses);
    }

    @Test
    void UT_015_isSetDisplayPosition() {
        updateInfo.isSetDisplayPosition();
    }

    @Test
    void UT_016_setProgress() {
        updateInfo.setRestartTimer();
    }
}
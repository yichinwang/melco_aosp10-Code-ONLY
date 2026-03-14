/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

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
import android.widget.RemoteViews;

import java.util.Collection;
import java.util.ArrayList;

public final class ExtPopupReqInfoTest {

    private ExtPopupReqInfo reqInfo = null;

    @Test
    void UT_001_readFromParcelAndCreateArray() {
        Parcel parcel = new Parcel();

        ExtPopupReqInfo obj = ExtPopupReqInfo.CREATOR.createFromParcel(parcel);
        ExtPopupReqInfo.CREATOR.newArray(1);
        assertNotNull(obj);
    }

    @BeforeEach
    void init() {
        Parcel parcel = new Parcel();
        reqInfo = ExtPopupReqInfo.CREATOR.createFromParcel(parcel);
    }

    @Test
    void UT_002_describeContents() {
        reqInfo.describeContents();
    }

    @Test
    void UT_003_writeToParcel() {
        Parcel parcel = new Parcel();
        reqInfo.writeToParcel(parcel, 0);
        Point position = new Point();
        reqInfo.setDisplayPosition(position);
        reqInfo.writeToParcel(parcel, 0);
    }

    @Test
    void UT_004_setShowPriority() {
        reqInfo.setShowPriority(0);
    }

    @Test
    void UT_005_setRemovalType() {
        reqInfo.setRemovalType(0);
    }

    @Test
    void UT_006_setDisplayTime() {
        reqInfo.setDisplayTime(0);
        reqInfo.getDisplayTime();

        reqInfo.setDisplayTimeMsec(0);
        reqInfo.getDisplayTime();
    }

    @Test
    void UT_007_setVisibility() {
        Bundle visInfo = new Bundle();
        reqInfo.setVisibility(visInfo);
    }

    @Test
    void UT_008_setTextColor() {
        Bundle colors = new Bundle();
        reqInfo.setTextColor(colors);
    }

    @Test
    void UT_009_setOperationEnabled() {
        reqInfo.setOperationEnabled(false);
    }

    @Test
    void UT_010_setOperationEnabledParts() {
        int arr[] = { 1, 2, 3 };
        reqInfo.setOperationEnabledParts(arr);
    }

    @Test
    void UT_011_setListInfo() {
        Bundle info = new Bundle();
        reqInfo.setListInfo(info);

        ArrayList<Integer> list = new ArrayList();
        reqInfo.size(list);
        reqInfo.size((Collection) null);
    }

    @Test
    void UT_012_setSeekBarInfo() {
        int arr[] = { 1, 2, 3 };
        reqInfo.setSeekBarInfo(arr);
    }

    @Test
    void UT_013_setDisplayPosition() {
        Point position = new Point();
        reqInfo.setDisplayPosition(position);
    }

    @Test
    void UT_014_setDisplayPosition() {
        Point position = new Point();
        reqInfo.setDisplayPosition(position, false);
    }

    @Test
    void UT_015_setMinimumDisplayTime() {
        reqInfo.setMinimumDisplayTime(0);
        reqInfo.getMinimumDisplayTime();
    }

    @Test
    void UT_016_setCanceledOnTouchOutside() {
        reqInfo.setCanceledOnTouchOutside(false);
    }

    @Test
    void UT_017_checkValid() {
        reqInfo.checkValid();

        reqInfo.setShowPriority(PopupConstants.SHOW_PRIORITY_MIN);
        reqInfo.checkValid();

        reqInfo.setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN);
        reqInfo.checkValid();

        reqInfo.setDisplayTime(PopupConstants.DISPLAY_TIME_MIN - 1);
        reqInfo.checkValid();

        reqInfo.setDisplayTime(PopupConstants.DISPLAY_TIME_MIN);
        reqInfo.checkValid();

        reqInfo.setContent(null);
        reqInfo.checkValid();

        reqInfo.setContent(new RemoteViews());
        reqInfo.checkValid();

        reqInfo.setUserOperation(false);
        reqInfo.checkValid();

        reqInfo.setUserOperation(true);
        reqInfo.checkValid();

        reqInfo.setMinimumDisplayTime(PopupConstants.DISPLAY_TIME_MIN + 1);
        reqInfo.checkValid();

        reqInfo.setMinimumDisplayTime(PopupConstants.DISPLAY_TIME_MIN);
        reqInfo.checkValid();
    }

    @Test
    void UT_018_log() {
        Point position = new Point();
        reqInfo.setDisplayPosition(position);
        LogdogCyclicData data = new LogdogCyclicData(0);
        reqInfo.log(data);
    }
}
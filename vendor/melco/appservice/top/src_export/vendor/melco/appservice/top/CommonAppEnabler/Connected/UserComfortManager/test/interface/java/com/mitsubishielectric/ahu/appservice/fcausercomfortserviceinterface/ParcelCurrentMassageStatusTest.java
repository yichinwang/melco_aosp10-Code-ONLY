/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IUserComfortManager.MassageControlStatus;
import com.fca.uconnect.managers.IUserComfortManager.MassageType;
import com.fca.uconnect.managers.IUserComfortManager.MassageIntensity;
import com.fca.uconnect.managers.IUserComfortManager.MassageControl;

import com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface.ParcelCurrentMassageStatus;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.mockito.InOrder;
import org.mockito.Mockito;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Parcel.class, ParcelCurrentMassageStatus.class})
public class ParcelCurrentMassageStatusTest {

    private final ParcelCurrentMassageStatus mParcelCurrentMassageStatus =
            new ParcelCurrentMassageStatus();

    @Test
    public void REF_19458_UT_001_setGetMessageContolStatusCheck() {
        mParcelCurrentMassageStatus.setMassageControlStatus(MassageControlStatus.PRESSED);
        try {
            mParcelCurrentMassageStatus.getMassageControlStatus();
            fail("The method getMassageControlStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19458_UT_002_setGetMessageTypeCheck() {
        mParcelCurrentMassageStatus.setMassageType(MassageType.TYPE5);
        try {
            mParcelCurrentMassageStatus.getMassageType();
            fail("The method getMassageControlStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19458_UT_003_setGetMessageContolCheck() {
        mParcelCurrentMassageStatus.setMassageControl(MassageControl.UPPERBACK_MASSAGE_REQ);
        try {
            mParcelCurrentMassageStatus.getMassageControl();
            fail("The method getMassageControlStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19458_UT_004_setGetMessageIntensityCheck() {
        mParcelCurrentMassageStatus.setMassageIntensity(MassageIntensity.TYPE2);
        try {
            mParcelCurrentMassageStatus.getMassageIntensity();
            fail("The method getMassageControlStatus should throw PropertyNotSupported");
        } catch (PropertyNotSupported e) {
            assertNotNull(e);
        }
    }

    @Test
    public void REF_19458_UT_005_verifyCreationOfArrayOfObjects() {
        final int requestedArraySize = 7;

        ParcelCurrentMassageStatus[] outArray = ParcelCurrentMassageStatus.CREATOR.newArray(
                requestedArraySize);

        assertEquals("The returned array should have the size identical to the requested",
                requestedArraySize, outArray.length);
    }

    @Test
    public void REF_19458_UT_006_verifyDescribeContents() {
        int describeContentsVal = mParcelCurrentMassageStatus.describeContents();

        assertEquals("describeContents() should always return default value that equals 0",
                0, describeContentsVal);
    }

    @Test
    public void REF_19458_UT_007_verifyParcelableInterface() {
        ParcelCurrentMassageStatus inObj = new ParcelCurrentMassageStatus();

        MassageControlStatus inMessageControlStatus = MassageControlStatus.PRESSED;
        MassageType inMassageType = MassageType.TYPE5;
        MassageIntensity inMassageIntensity = MassageIntensity.TYPE2;
        MassageControl inMassageControl = MassageControl.UPPERBACK_MASSAGE_REQ;

        inObj.setMassageControlStatus(inMessageControlStatus);
        inObj.setMassageType(inMassageType);
        inObj.setMassageIntensity(inMassageIntensity);
        inObj.setMassageControl(inMassageControl);

        Parcel parcelMock = mock(Parcel.class);
        inObj.writeToParcel(parcelMock, 0);

        InOrder orderOfSerialization = Mockito.inOrder(parcelMock);
        orderOfSerialization.verify(parcelMock).writeSerializable(inMessageControlStatus);
        orderOfSerialization.verify(parcelMock).writeSerializable(inMassageType);
        orderOfSerialization.verify(parcelMock).writeSerializable(inMassageIntensity);
        orderOfSerialization.verify(parcelMock).writeSerializable(inMassageControl);

        reset(parcelMock);
        when(parcelMock.readSerializable()).thenReturn(
                inMessageControlStatus, inMassageType, inMassageIntensity, inMassageControl);
        assertNotNull(ParcelCurrentMassageStatus.CREATOR.createFromParcel(parcelMock));
    }
}

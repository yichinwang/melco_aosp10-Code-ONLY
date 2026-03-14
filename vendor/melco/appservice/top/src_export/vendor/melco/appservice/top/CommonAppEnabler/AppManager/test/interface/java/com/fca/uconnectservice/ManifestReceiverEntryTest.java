/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Parcel;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Objects;

@PrepareForTest({Parcel.class})
@RunWith(PowerMockRunner.class)
public class ManifestReceiverEntryTest {

    private static final String EVENT_NAME = "event name";
    private static final String CLASS_NAME = "class name";

    @Mock private Parcel mParcelMock;

    @Test
    public void REF_30706_UT_001_constructor_receivesParcel() {
        setupParcelReadString(EVENT_NAME, CLASS_NAME);

        ManifestReceiverEntry entry = new ManifestReceiverEntry(mParcelMock);

        assertEquals(entry.getEventName(), EVENT_NAME);
        assertEquals(entry.getClassName(), CLASS_NAME);
    }

    @Test
    public void REF_30706_UT_002_constructor_receivesStrings() {
        ManifestReceiverEntry entry = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);

        assertEquals(entry.getEventName(), EVENT_NAME);
        assertEquals(entry.getClassName(), CLASS_NAME);
    }

    @Test
    public void REF_30706_UT_003_getEventName() {
        setupParcelReadString(EVENT_NAME, CLASS_NAME);

        ManifestReceiverEntry entryParcel = new ManifestReceiverEntry(mParcelMock);
        ManifestReceiverEntry entryStrings = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);

        assertEquals(entryParcel.getEventName(), EVENT_NAME);
        assertEquals(entryStrings.getEventName(), EVENT_NAME);
    }

    @Test
    public void REF_30706_UT_004_getClassName() {
        setupParcelReadString(EVENT_NAME, CLASS_NAME);

        ManifestReceiverEntry entryParcel = new ManifestReceiverEntry(mParcelMock);
        ManifestReceiverEntry entryStrings = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);

        assertEquals(entryParcel.getClassName(), CLASS_NAME);
        assertEquals(entryStrings.getClassName(), CLASS_NAME);
    }

    @Test
    public void REF_30706_UT_005_describeContents() {
        assertEquals(new ManifestReceiverEntry(mParcelMock).describeContents(), 0);
    }

    @Test
    public void REF_30706_UT_006_writeToParcel() {
        final int flag = 0;

        ManifestReceiverEntry entry = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);

        entry.writeToParcel(mParcelMock, flag);

        verify(mParcelMock).writeString(CLASS_NAME);
        verify(mParcelMock).writeString(EVENT_NAME);
    }

    @Test
    public void REF_30706_UT_007_CREATOR_createFromParcel() {
        setupParcelReadString(EVENT_NAME, CLASS_NAME);

        ManifestReceiverEntry entry = ManifestReceiverEntry.CREATOR.createFromParcel(mParcelMock);

        assertEquals(entry.getEventName(), EVENT_NAME);
        assertEquals(entry.getClassName(), CLASS_NAME);
    }

    @Test
    public void REF_30706_UT_008_CREATOR_newArray() {
        final int size = 1;

        ManifestReceiverEntry[] entries = ManifestReceiverEntry.CREATOR.newArray(size);

        assertEquals(entries.length, size);
    }

    @Test
    public void REF_30706_UT_009_toString() {
        ManifestReceiverEntry entry = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);

        assertEquals(entry.toString(), "[" + EVENT_NAME + "|" + CLASS_NAME + "]");
    }

    @Test
    public void REF_30706_UT_010_equals_sameObject() {
        ManifestReceiverEntry entry = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);

        assertTrue(entry.equals(entry));
    }

    @Test
    public void REF_30706_UT_011_equals_inputObjectNull() {
        ManifestReceiverEntry entry = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);

        assertFalse(entry.equals(null));
    }

    @Test
    public void REF_30706_UT_012_equals_anotherTypeObject() {
        String someStr = new String();
        ManifestReceiverEntry entry = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);

        assertFalse(entry.equals(someStr));
    }

    @Test
    public void REF_30706_UT_013_equals_objectsAreEqual() {
        ManifestReceiverEntry entry1 = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);
        ManifestReceiverEntry entry2 = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);

        assertTrue(entry1.equals(entry2));
    }

    @Test
    public void REF_30706_UT_014_equals_eventsAreNotEqual() {
        ManifestReceiverEntry entry1 = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);
        ManifestReceiverEntry entry2 = new ManifestReceiverEntry(null, CLASS_NAME);

        assertFalse(entry1.equals(entry2));
    }

    @Test
    public void REF_30706_UT_015_equals_classesAreNotEqual() {
        ManifestReceiverEntry entry1 = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);
        ManifestReceiverEntry entry2 = new ManifestReceiverEntry(EVENT_NAME, null);

        assertFalse(entry1.equals(entry2));
    }

    @Test
    public void REF_30706_UT_016_hashCode() {
        ManifestReceiverEntry entry = new ManifestReceiverEntry(EVENT_NAME, CLASS_NAME);

        assertEquals(entry.hashCode(), Objects.hash(EVENT_NAME, CLASS_NAME));
    }

    private void setupParcelReadString(String firstString, String secondString) {
        when(mParcelMock.readString()).thenReturn(firstString, secondString);
    }
}

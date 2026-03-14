/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.manifestreceiverdeclaration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.fca.uconnectservice.ManifestReceiverEntry;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@PrepareForTest({ManifestReceiverEntry.class})
@RunWith(PowerMockRunner.class)
public class ManifestReceiverEntryHolderTest {

    @Mock private ManifestReceiverEntry mManifestReceiverEntryMock;

    private static final String PACKAGE_NAME1 = "package";
    private static final String PACKAGE_NAME2 = "package2";
    private static final String PACKAGE_NAME3 = "package3";

    @After
    public void clearHolder() {
        Map<String, Set<ManifestReceiverEntry>> allData =
                ManifestReceiverEntryHolder.getInstance().getAll();

        for (Map.Entry<String, Set<ManifestReceiverEntry>> entry : allData.entrySet()) {
            ManifestReceiverEntryHolder.getInstance().removeEntry(entry.getKey());
        }
    }

    @Test
    public void REF_30583_UT_001_addEntry() {
        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME1, mManifestReceiverEntryMock);
        assertEquals(ManifestReceiverEntryHolder.getInstance().size(), 1);

        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME1, mManifestReceiverEntryMock);
        assertEquals(ManifestReceiverEntryHolder.getInstance().size(), 1);

        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME2, mManifestReceiverEntryMock);
        assertEquals(ManifestReceiverEntryHolder.getInstance().size(), 2);

        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME3, mManifestReceiverEntryMock);
        assertEquals(ManifestReceiverEntryHolder.getInstance().size(), 3);
    }

    @Test
    public void REF_30583_UT_002_removeEntry() {
        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME1, mManifestReceiverEntryMock);
        assertEquals(ManifestReceiverEntryHolder.getInstance().size(), 1);

        assertTrue(ManifestReceiverEntryHolder.getInstance().
                removeEntry(PACKAGE_NAME1));
        assertEquals(ManifestReceiverEntryHolder.getInstance().size(), 0);
    }

    @Test
    public void REF_30583_UT_003_removeEntry_emptyHolder() {
        assertFalse(ManifestReceiverEntryHolder.getInstance().
                removeEntry(PACKAGE_NAME1));
        assertEquals(ManifestReceiverEntryHolder.getInstance().size(), 0);
    }

    @Test
    public void REF_30583_UT_004_getAll() {
        Set<ManifestReceiverEntry> entrySet = new HashSet<>();
        entrySet.add(mManifestReceiverEntryMock);

        Map<String, Set<ManifestReceiverEntry>> expectedData = new HashMap<>();
        expectedData.put(PACKAGE_NAME1, entrySet);
        expectedData.put(PACKAGE_NAME2, entrySet);
        expectedData.put(PACKAGE_NAME3, entrySet);

        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME1, mManifestReceiverEntryMock);
        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME2, mManifestReceiverEntryMock);
        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME3, mManifestReceiverEntryMock);

        assertEquals(expectedData, ManifestReceiverEntryHolder.getInstance().getAll());
    }

    @Test
    public void REF_30583_UT_005_size() {
        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME1, mManifestReceiverEntryMock);
        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME2, mManifestReceiverEntryMock);

        assertEquals(ManifestReceiverEntryHolder.getInstance().getAll().size(),
                ManifestReceiverEntryHolder.getInstance().size());
    }

    @Test
    public void REF_30583_UT_006_isEmpty() {
        assertTrue(ManifestReceiverEntryHolder.getInstance().isEmpty());

        ManifestReceiverEntryHolder.getInstance().
                addEntry(PACKAGE_NAME1, mManifestReceiverEntryMock);

        assertFalse(ManifestReceiverEntryHolder.getInstance().isEmpty());
    }
}

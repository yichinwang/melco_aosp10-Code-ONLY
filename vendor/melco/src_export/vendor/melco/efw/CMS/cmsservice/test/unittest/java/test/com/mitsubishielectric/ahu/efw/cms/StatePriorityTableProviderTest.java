/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

import android.content.Context;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockStatePriorityTableProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StatePriorityTable;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StatePriorityTableProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;

import junit.framework.TestCase;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;

public class StatePriorityTableProviderTest extends TestCase {
    private static final String BASE_RESOURCE_PATH = "state-priority-table/";
    private Context mContext = Mockito.mock(Context.class);

    @Test
    public void testMinCorrectTable() throws Exception {
        checkTableReading("minCorrectTable.csv");
    }

    @Test
    public void testLessThanTwoRowsTable() throws IOException {
        checkReadingTableWithError("lessThanTwoRows.csv",
                "Table contains less than 2 rows");
    }

    @Test
    public void testLessThanTwoColumsTable() throws IOException {
        checkReadingTableWithError("lessThanTwoRows.csv",
                "Table contains less than 2 rows");
    }

    @Test
    public void testUnknownState() throws IOException {
        checkReadingTableWithError("unknownState2.csv",
                "State is unknown:DISCONNECTED_ALLDISCONNECTED_ALL");
        checkReadingTableWithError("unknownState.csv",
                "Unknown state: CMS");
    }

    @Test
    public void testEmptyState() throws IOException {
        checkReadingTableWithError("emptyState.csv",
                "State must not be empty.");
    }

    @Test
    public void testInvalidTableSize() throws IOException {
        checkReadingTableWithError("invalidTableSize.csv", "States size in row: 0 "
                + "is not equal for amount of states in header: 0");
    }

    @Test
    public void testUnparseableState() throws IOException {
        checkReadingTableWithError(
                "unparseableState.csv",
                "State cannot be parsed: There are no column separator in a row: 0");
    }

    @Test
    public void testInvalidColumnState() throws IOException {
        checkReadingTableWithError(
                "invalidColumn.csv",
                "State cannot be parsed: State column doesn't contain any value");
    }

    @Test
    public void testInvalidColumnName() throws IOException {
        checkReadingTableWithError(
                "invalidColumnName.csv",
                "Column states header: Unknown state: CMS");
    }

    @Test
    public void testGetPriorState() throws Exception {
        StatePriorityTable table = checkTableReading("minCorrectTable.csv");

        assertEquals(TransitionState.DISCONNECTED_ALL.name(), table.getPriorState(
                TransitionState.DISCONNECTED_ALL.name(), TransitionState.DISCONNECTED_ALL.name()));
    }

    @Test
    public void testGetPriorStateIfFirstStateIsInvalid() throws Exception {
        StatePriorityTable table = checkTableReading("minCorrectTable.csv");

        assertEquals(TransitionState.DISCONNECTED_ALL.name(), table.getPriorState(
                "Bla", TransitionState.DISCONNECTED_ALL.name()));
    }

    @Test
    public void testGetPriorStateIfSecondStateIsInvalid() throws Exception {
        StatePriorityTable table = checkTableReading("minCorrectTable.csv");

        assertEquals(TransitionState.DISCONNECTED_ALL.name(), table.getPriorState(
                TransitionState.DISCONNECTED_ALL.name(), "Bla"));
    }

    @Test
    public void testGetPriorStateIfStatesNotStoredInTable() throws Exception {
        StatePriorityTable table = checkTableReading("minCorrectTable.csv");
        try {
            table.getPriorState(TransitionState.STARTED_CARPLAY.name(),
                    TransitionState.STARTED_ANDROID_AUTO.name());
        } catch (RuntimeException re) {
            assertThat(re.getMessage(),
                    is("Unknown states for merge. state1: STARTED_CARPLAY"
                            + ", state2: STARTED_ANDROID_AUTO"));
        }
    }

    @Test
    public void testGetPriorStateIfOneStateNotStoredInTable() throws Exception {
        StatePriorityTable table = checkTableReading("minCorrectTable.csv");
        try {
            table.getPriorState(TransitionState.DISCONNECTED_ALL.name(),
                    TransitionState.STARTED_ANDROID_AUTO.name());
        } catch (RuntimeException re) {
            assertThat(re.getMessage(),
                    is("Unknown states for merge. state1: DISCONNECTED_ALL"
                            + ", state2: STARTED_ANDROID_AUTO"));
        }
    }

    private void checkReadingTableWithError(String tablePath, String errorMessage)
            throws IOException {
        StatePriorityTableProvider provider = new MockStatePriorityTableProvider(mContext,
                BASE_RESOURCE_PATH + tablePath);
        try {
            provider.readTable();
        } catch (Exception e) {
            assertEquals(errorMessage, e.getMessage());
            return;
        }
        fail("Error message is expected: " + errorMessage);
    }

    private StatePriorityTable checkTableReading(String tablePath) throws Exception {
        return new MockStatePriorityTableProvider(mContext, BASE_RESOURCE_PATH + tablePath)
                .readTable();
    }
}

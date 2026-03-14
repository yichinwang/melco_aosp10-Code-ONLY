/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.cms.statemachine.BaseCsvTableProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StateTransitionTable;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TableValidationException;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionAction;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionDeviceCapability;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionIfCondition;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.stream.Collectors;

/**
 * Provide StateTransitionTable for DeviceInformation state machine.
 * <p>
 * Provider gets table from resources, parses and returns {@link StateTransitionTable}
 * representation. Input data for parser should be a CSV (comma separated value)
 * format string, and it's retrieved from a resource file.
 * <p>
 * Rows should start and match {@link TransitionState}, columns should start
 * and match {@link TransitionEvent}, each cell should contain ordered list with
 * transition actions.
 */
public class StateTransitionTableProvider extends BaseCsvTableProvider {

    private static final int INVALID_DATA = -1;
    private static final int ACT_DATA_INDEX = 1;
    private static final int ACT_ACTION_INDEX = 0;

    public StateTransitionTableProvider(@NonNull InputStream is) {
        super(is);
    }

    /**
     * Parse and build StateTransitionTable from string.
     *
     * @return State Transition Table
     * @throws TableValidationException if input parameter cannot be parsed.
     * @throws IOException if there will be any problems during reading asset file
     * with table.
     */
    @NonNull
    public StateTransitionTable readTable() throws TableValidationException, IOException {
        String tableCsv = getTableFromResources();
        String[] rows = tableCsv.split(ROW_SEPARATOR);

        if (rows.length < 2) {
            throw new TableValidationException("Table contains less than 2 rows");
        }

        String[] rowsWithoutHeader = Arrays.copyOfRange(rows, 1, rows.length);

        List<TransitionEvent> events = readEvents(rows[0]);
        List<TransitionState> states = readStates(rowsWithoutHeader);
        int[][][][] actions = parseTable(rowsWithoutHeader, states, events);

        return new StateTransitionTable(actions,
                events,
                states);
    }



    /**
     * Read state from each row and return list with available states.
     *
     * @param rows is state transitions rows without the the first headers row.
     * @return non <code>null</code> list with states.
     * @throws TableValidationException if states cannot be read.
     */
    @NonNull
    private List<TransitionState> readStates(@NonNull String rows[]) {
        List<TransitionState> result = new ArrayList<>();
        for (int i = 0; i < rows.length; i++) {
            String row = rows[i];

            int end = row.indexOf(COLUMN_SEPARATOR);
            if (end == -1) {
                throw new TableValidationException("State cannot be parsed: "
                        + "There are no column separator in a row: " + i);
            }

            String stateStr = row.substring(0, end).replace("\n", "").trim();
            if (stateStr.isEmpty()) {
                throw new TableValidationException("State cannot be parsed: "
                        + "State column doesn't contain any value");
            }

            TransitionState state = TransitionState.findStateByName(stateStr);
            if (state == null) {
                throw new TableValidationException("State is unknown:" + stateStr);
            }

            result.add(state);
        }
        return result;
    }

    /**
     * Split row on columns and read available events.
     *
     * @param headerRow is the first row in state transition table with events header.
     * @return non <code>null</code> list with events.
     * @throws TableValidationException if events cannot be read.
     */
    @NonNull
    private List<TransitionEvent> readEvents(@NonNull String headerRow) {
        List<String> columns = getRowCellsWithoutFirst(headerRow);
        if (columns.size() < 1) {
            throw new TableValidationException("Transition table doesn't contain any event");
        }

        List<TransitionEvent> result = new ArrayList<>();
        for (int i = 0; i < columns.size(); i++) {
            String column = columns.get(i).trim().toUpperCase();

            String eventStr = column.replace(ACTION_SEPARATOR, "").trim();
            if (eventStr.isEmpty()) {
                throw new TableValidationException("Event column doesn't contain any value."
                        + "Column index: " + i);
            }

            TransitionEvent event = TransitionEvent.findEventByName(eventStr);
            if (event == null) {
                throw new TableValidationException("Event is unknown: " + eventStr);
            }

            result.add(event);
        }
        return result;
    }

    /**
     * Parse table from string array.
     *
     * @param tableRows is table rows without the first row with events descriptions.
     * @return table with actions consumers which are created according
     * {@link TransitionAction} operation map.
     * @throws TableValidationException is input parameter cannot be parsed.
     */
    @NonNull
    private int[][][][] parseTable(@NonNull String[] tableRows,
            @NonNull List<TransitionState> states,
            @NonNull List<TransitionEvent> events) throws TableValidationException {

        int[][][][] result = new int[tableRows.length][][][];
        for (int i = 0; i < tableRows.length; i++) {
            try {
                result[i] = parseRow(tableRows[i], states, events);
            } catch(TableValidationException e) {
                throw new TableValidationException("Row: " + states.get(i)
                        + " cannot be parsed."
                        + " Message: " + e.getMessage());
            }
        }
        return result;
    }

    /**
     * Read actions for State Transition Table's row.
     *
     * @param row is a row with list of actions separated with {@link #COLUMN_SEPARATOR}
     * @param states is an available states in table.
     * @param events is an available events in state.
     * @throws TableValidationException is row cannot be parsed.
     */
    @NonNull
    private int[][][] parseRow(@NonNull String row,
            @NonNull List<TransitionState> states,
            @NonNull List<TransitionEvent> events) throws TableValidationException {

        List<String> columns = getRowCellsWithoutFirst(row);
        if (columns.size() != events.size()) {
            throw new TableValidationException("Row does not contain required"
                    + " amount of columns");
        }

        return columns.stream()
                .map(c -> parseCell(c, states))
                .toArray(int[][][]::new);
    }

    /**
     * Read actions from string.
     *
     * @param actions is a list of actions separated with {@link #ACTION_SEPARATOR}
     * @param states is actual states used in tables.
     * @return non <code>null</code> ActionConsumer.
     * @throws TableValidationException if input string cannot be parsed.
     */
    @NonNull
    private int[][] parseCell(@NonNull String actions,
            @NonNull List<TransitionState> states)
            throws TableValidationException {
        Queue<String> actionQueue = Arrays.stream(actions.split(ACTION_SEPARATOR))
                .map(action -> action.trim())
                .filter(action -> !action.isEmpty())
                .map(action -> ACTION_SEPARATOR + action)
                .collect(Collectors.toCollection(() -> new ArrayDeque<String>()));

        List<int[]> result = new ArrayList<>(actionQueue.size());
        while(!actionQueue.isEmpty()) {
            result.add(parseAction(actionQueue.poll(), states, actionQueue));
        }
        return result.toArray(new int[result.size()][]);
    }

    /**
     * Read action from string.
     *
     * @param act is an action description from table.
     * @param states is actual states used in table.
     * @return action which is corresponding for passed action.
     * @throws TableValidationException if incoming value cannot be parsed.
     */
    @NonNull
    private int[] parseAction(@NonNull String act,
            @NonNull List<TransitionState> states,
            @NonNull Queue<String> actions) {
        TransitionAction action = getActionByName(act);
        int data = getDataByName(act, action, states);
        boolean complexAction = false;
        int result[] = null;

        if (TransitionAction.ACT_IF == action) {
            if (actions.isEmpty()) {
                throw new TableValidationException("ACT_IF must have at least one action.");
            }
            complexAction = true;
        } else if (TransitionAction.ACT_UNLESS == action) {
            if (actions.isEmpty()) {
                throw new TableValidationException("ACT_UNLESS must have at least"
                        + " one action.");
            }
            complexAction = true;
        } else if (TransitionAction.ACT_DEFER == action) {
            if (actions.isEmpty()) {
                throw new TableValidationException("ACT_DEFER must have at least on action");
            }
            complexAction = true;
        } else {
            result = new int[]{action.ordinal(), data};
        }

        if (complexAction) {
            int[] complexActions = parseAction(actions.poll(), states, actions);
            result = new int[complexActions.length + 2];
            for (int i = 0; i < complexActions.length; i++) {
                result[i + 2] = complexActions[i];
            }
            result[0] = action.ordinal();
            result[1] = data;
        }

        return result;
    }

    /**
     * Parse string and get TransitionAction.
     *
     * @param act is a string with action and data which should be parsed.
     * @return {@link TransitionAction} parsed value.
     *
     * @throws TableValidationException if action is unknown or cannot be parsed.
     */
    @NonNull
    private TransitionAction getActionByName(@NonNull String act) {
        String[] parts = act.split(DATA_SEPARATOR);
        String action = parts[ACT_ACTION_INDEX];

        TransitionAction result = TransitionAction
                .findActionByName(action);
        if (result == null) {
            throw new TableValidationException("Unknown action: " + act);
        }

        return result;
    }

    /**
     * Parse string and get data from ACT string.
     * <p>
     * Action and data are separated by whitespace.
     *
     * @param act is whole actinon string.
     * @param action is already parsed TransitionAction.
     * @param states is available states in current table.
     * @param action
     * @return int descriptor for data. If there shouldn't be any data for passed
     * action then {@link #INVALID_DATA} will be returned.
     *
     * @throws TableValidationException if data cannot be parsed or data is required
     * but absent for some reason.
     */
    private int getDataByName(@NonNull String act,
            @NonNull TransitionAction action,
            @NonNull List<TransitionState> states) throws TableValidationException {
        String[] parts = act.split(DATA_SEPARATOR);
        String data = parts.length > ACT_DATA_INDEX
                ? parts[ACT_DATA_INDEX].trim().toUpperCase()
                : "_absent_";

        int result = INVALID_DATA;
        if (TransitionAction.ACT_ACTIVE_CAP  == action
                || TransitionAction.ACT_DISACTIVE_CAP == action) {
            TransitionDeviceCapability capability = TransitionDeviceCapability
                    .findCapabilityByName(data);
            if (capability == null) {
                throw new TableValidationException("Unknown capability data in action: "
                        + act);
            }
            result = capability.ordinal();
        } else if (TransitionAction.ACT_GOTO == action) {
            TransitionState gotoState = TransitionState.findStateByName(data);
            if (gotoState == null) {
                throw new TableValidationException("Unknown state for ACT_GOTO: " + data);
            }
            if (!states.contains(gotoState)) {
                throw new TableValidationException("State is not present in current table."
                        + " State: " + gotoState);
            }
            result = gotoState.ordinal();
        } else if (TransitionAction.ACT_NOTIFY == action){
            if (StateMachineConstants.USB_ATTACHED_DATA.equals(data)) {
                result = StateMachineConstants.USB_ATTACHED_EVENT;
            } else if (StateMachineConstants.USB_DETACHED_DATA.equals(data)) {
                result = StateMachineConstants.USB_DETACHED_EVENT;
            } else {
                throw new TableValidationException("Unknown notification data in action: "
                        + act);
            }
        } else if (TransitionAction.ACT_IF == action || TransitionAction.ACT_UNLESS == action) {
            TransitionIfCondition cond = TransitionIfCondition.findByName(data);
            if (cond == null) {
                throw new TableValidationException("Unknown condition for ACT_IF"
                        + " or ACT_UNLESS: " + data);
            }
            result = cond.ordinal();
        } else if ((TransitionAction.ACT_REJECT_A2DP == action)
                || (TransitionAction.ACT_REJECT_A2DP_FROM == action)) {
            if (data.equals("FALSE")) {
                result = Constants.FALSE_VALUE;
            } else if (data.equals("TRUE")) {
                result = Constants.TRUE_VALUE;
            } else {
                throw new TableValidationException("Unknown parameter data in action: "
                        + act);
            }
        }

        return result;
    }
}
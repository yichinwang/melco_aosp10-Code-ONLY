import com.mitsubishielectric.ahu.efw.cms.statemachine.StateTransitionTable;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.List;

public class Main {

    /**
     * Before starting main please be sure that transition-table-xxx.csv does not contain extra
     * '"' or ',' symbols.
     */
    public static void main(String[] args) {
        int counter = 0;

        String outputFile = "./cmsservice/service/java"
                + "/com/mitsubishielectric/ahu/efw/cms/statemachine"
                + "/StateMachineData.java";
        String inputFile = "./docs/transition-table-20211018.csv";

        while (counter < args.length) {
            String current = args[counter++];
            if ("-i".equals(current)) {
                if (counter < args.length) {
                    inputFile = args[counter++];
                }
            }
            if ("-o".equals(current)) {
                if (counter < args.length) {
                    outputFile = args[counter++];
                }
            }
        }
        if (outputFile == null || inputFile == null) {
            System.out.println("Please pass parameters:");
            System.out.println("-i input_file");
            System.out.println("-o output_file");
            return;
        }
        File input = new File(inputFile);
        if (!input.exists()) {
            System.err.println("File: " + inputFile + " does not exist");
            return;
        } else {
            System.out.println("File for input: " + input.getAbsolutePath());
        }
        File output = new File(outputFile);

        try {
            convert(input, output);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void convert(File input, File output) throws IOException {
        StateTransitionTableProvider t =
                new StateTransitionTableProvider(new FileInputStream(input));
        StateTransitionTable table = t.readTable();

        if (output.exists()) {
            output.delete();
        }
        output.createNewFile();
        OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(output));
        String className = output.getName();
        if (className.contains(".")) {
            className = className.substring(0, className.indexOf("."));
        }
        String data = toFile(table, className);
        writer.write(data, 0, data.length());
        writer.close();
    }

    public static String toFile(StateTransitionTable transitionTable, String className) {
        int[][][][] mTransitionActions = transitionTable.getTable();
        StringBuilder arrayFile = new StringBuilder();

        arrayFile.append("/*\n");
        arrayFile.append(" * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION\n");
        arrayFile.append(" * ALL RIGHTS RESERVED\n");
        arrayFile.append(" */\n");
        arrayFile.append("package com.mitsubishielectric.ahu.efw.cms.statemachine;\n");
        arrayFile.append("\n");
        arrayFile.append("import java.util.Arrays;\n");
        arrayFile.append("import java.util.List;\n");
        arrayFile.append("\n");
        arrayFile.append("/** File generated with CMS/tools/transitionTableGenerator */\n");
        arrayFile.append("\n");
        arrayFile.append("public class " + className + " {\n");
        arrayFile.append("public static final int [][][][] TABLE = new int[][][][] {");
        int stateSize = mTransitionActions.length;
        for (int state = 0; state < stateSize; state++) {
            int eventSize = mTransitionActions[state].length;
            if (state > 0) {
                arrayFile.append(", ");
            }
            arrayFile.append("{");
            for (int event = 0; event < eventSize; event++) {
                int actionListSize = mTransitionActions[state][event].length;
                if (event > 0) {
                    arrayFile.append(", ");
                }
                arrayFile.append("{");
                for (int actionList = 0; actionList < actionListSize; actionList++) {
                    int actionsSize = mTransitionActions[state][event][actionList].length;
                    if (actionList > 0) {
                        arrayFile.append(", ");
                    }
                    arrayFile.append("{");
                    for (int action = 0; action < actionsSize; action++) {
                        if (action > 0) {
                            arrayFile.append(", ");
                        }
                        arrayFile.append(mTransitionActions[state][event][actionList][action]);
                    }
                    arrayFile.append("}");
                }
                arrayFile.append("}");
            }
            arrayFile.append("}");
        }
        arrayFile.append("};\n");

        List<TransitionEvent> mEvents = transitionTable.getEvents();

        arrayFile.append("public static final List<TransitionEvent> EVENTS = Arrays.asList(");
        for (int i = 0; i < mEvents.size(); i++) {
            if (i > 0) {
                arrayFile.append(", ");
            }
            arrayFile.append("TransitionEvent.values()[")
                    .append(mEvents.get(i).ordinal())
                    .append("]");
        }
        arrayFile.append(");\n");

        List<TransitionState> mStates = transitionTable.getStates();

        arrayFile.append("public static final List<TransitionState> STATES = Arrays.asList(");
        for (int i = 0; i < mStates.size(); i++) {
            if (i > 0) {
                arrayFile.append(", ");
            }
            arrayFile.append("TransitionState.values()[")
                    .append(mStates.get(i).ordinal())
                    .append("]");
        }
        arrayFile.append(");\n");


        arrayFile.append("}");
        return arrayFile.toString();
    }
}

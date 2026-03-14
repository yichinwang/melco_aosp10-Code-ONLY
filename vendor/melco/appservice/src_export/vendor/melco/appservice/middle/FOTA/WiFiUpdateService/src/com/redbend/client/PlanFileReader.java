/*
 *******************************************************************************
 *
 * PlanFileReader.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.os.SystemClock;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

public  class PlanFileReader {
    private final static String LOG_TAG = "PlanFileReader";
    private final static String PROGRESS_FILE = "progress";

    /**
     * Check if exist a plan file for a given compId & phaseName
     *
     * @param compId component id
     * @param insPhase phase id
     *
     * @return if file exist
     */
    public static boolean isPlanFileExist(String compId, int insPhase){
        String phaseName = getPhaseName(insPhase);
        return isPlanFileExist(compId + phaseName);
    }

    /**
     * Check if exist a list of plan's files for a given compId & phaseName
     *
     * @return map of commands with value <command, value>
     */
    public static List<Command> getCommandsFromPlanFile(String fileName) throws IOException {
        List<Command> commands = new LinkedList<>();
        File file = new File(fileName + ".plan");
        String line;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            while ((line = br.readLine()) != null) {
                String[] commandAndValue = line.split("=");
                if (commandAndValue.length == 2){
                    Log.d(LOG_TAG, "Command Found " + commandAndValue[0] + " with value: " + commandAndValue[1]);
                    Command newCommand = new Command(commandAndValue[0], Integer.parseInt(commandAndValue[1]));
                    commands.add(newCommand);
                }
            }
        }
        return commands;
    }

    /**
     * Check if exist a specific key in the given plan file
     *
     * @return map of the command with value <command, value>
     */
    public static Command getCommandByKeyFromPlanFile(String inFileName, String inKey) throws IOException {
        Command command = null;
        File file = new File(inFileName + ".plan");
        String line;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            while ((line = br.readLine()) != null) {
                String[] commandAndValue = line.split("=");
                if (commandAndValue.length == 2){
                    if (commandAndValue[0].equals(inKey)) {
                        Log.d(LOG_TAG, "Command Found " + commandAndValue[0] + " with value: " + commandAndValue[1]);
                        command = new Command(commandAndValue[0], Integer.parseInt(commandAndValue[1]));
                        break;
                    }
                }
            }
        }
        return command;
    }

    /**
     * Check if exist a plan file for a given file name
     *
     * @param planName file name of the plan file
     *
     * @return if file exist
     */
    public static boolean isPlanFileExist(String planName){
        File file = new File(planName + ".plan");
        if (!file.exists()){
            Log.d(LOG_TAG, "Plan file for " + planName + ".plan does not exists");
            return false;
        }
        Log.d(LOG_TAG, "Plan file for " + planName + " Found");
        return true;
    }


    public static int getValueFromPlanFile(String inPlanFileName, int insPhase, String inKey) throws IOException {
        String phaseName = getPhaseName(insPhase);
        return getValueFromPlanFile(inPlanFileName + phaseName, inKey);
    }

    /**
     * Parse a given plan file and get the value of the given key
     *
     * @param inPlanFileName  plan file name
     * @param inKey key in file
     *
     * @return if key exist, return 0 or it value if exists
     */
    public static int getValueFromPlanFile(String inPlanFileName, String inKey) throws IOException {
        int result = 0;
        if (PlanFileReader.isPlanFileExist(inPlanFileName)) {
            try {
                Command command = getCommandByKeyFromPlanFile(inPlanFileName, inKey);
                if (command != null){
                    result = command.getValue();
                }
            }
            catch (IOException e) {
                Log.d(LOG_TAG, e.getMessage());
                e.printStackTrace();
            }
        }
        return result;
    }


    /**
     * Function that parse plan file
     *
     * @return map of commands with value <command, value>
     */
    public static List<Command> getCommandsFromPlanFile(String compId, int insPhase) throws IOException {
        List<Command> commands = new LinkedList<>();
        String phaseName = getPhaseName(insPhase);
        return getCommandsFromPlanFile(compId + phaseName);
    }

    /**
     * perform commands according to file
     *
     * @param fileName filename
     *
     * @return update result, default is success
     */
    public static int performCommands(String fileName) throws IOException {
        return performCommands(getCommandsFromPlanFile(fileName));
    }

    /**
     * perform commands according to file
     *
     * @param fileName filename
     * @phase Phase number
     * 
     * @return update result, default is success
     */
    public static int performCommands(String fileName, int phase) throws IOException {
        return performCommands(getCommandsFromPlanFile(fileName, phase));
    }

    private static void writeProgressToFile(int progress){
    	Log.d(LOG_TAG, "progress: " + progress);
    	BufferedWriter writer = null;
    	try {
            writer = new BufferedWriter(new FileWriter(PROGRESS_FILE));
            writer.write(String.valueOf(progress) + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e){
                e.printStackTrace();
            }
        }
    }
    
    /**
     * perform commands
     * @param commands
     * @return update result, default is success for update and failure for USB security
     */
    public static int performCommands(List<Command> commands){
        int updateResult = 0;
        for (Command command : commands) {
            String key = command.getContent();
            if(key.equals("E_FILE_Command_sleep")){
                sleepCommand(command.getValue());
            }
            else if(key.equals("E_FILE_Command_updateResult")){
                updateResult = command.getValue();
            }
            else if(key.equals("E_FILE_Command_progress")){
            	writeProgressToFile(command.getValue());
            }
        }
        return updateResult;
    }

    /**
     * perform sleep action
     * @param value seconds
     */
    private static void sleepCommand(final Integer value) {
        Log.d(LOG_TAG, "Sleep for "+value+" seconds");
        SystemClock.sleep(value * 1000);
    }

    private static String getPhaseName(int insPhase) {
        switch (insPhase) {
            case 0: {
                return "_PreInstall";
            }
            case 1: {
                return "_Install";
            }
            case 2: {
                return "_PostInstall";
            }
            case 4: {
                return "_Scout";
            }
            case 7: {
                return "_Rollback_PostInstall";
            }
            case 6: {
                return "_Install_Rollback";
            }
            case 5: {
                return "_Rollback_PreInstall";
            }
            default: {
                return "";
            }

        }
    }
}
class Command{
    private String content;
    private int value;


    Command(String content, int value) {
        this.content = content;
        this.value = value;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }
}

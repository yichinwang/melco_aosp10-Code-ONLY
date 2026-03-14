package com.mitsubishielectric.ahu.logdoggenerator;

import static generator.Constants.CSV_EV_FILE_ENUM_NAME;
import static generator.Constants.CSV_EV_FILE_INTERFACE_NAME;
import static generator.Constants.CSV_EV_FILE_LOGPARAMETER_NAME;
import static generator.Constants.CSV_EV_FILE_NAME;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Utility for auto-generating data from source for logDog library. */
public class Main {

    private static String mOutputDirectory;
    private static final String KEY_SOURCES = "-i";
    private static final String KEY_DESTINATION = "-o";
    private static boolean fDestinationDriectoryAdjusted = false;

    private static void setDestination(File directory) {
        if (fDestinationDriectoryAdjusted) {
            System.out.print("Output already adjusted to " + mOutputDirectory);
            return;
        }

        if (directory.exists() && directory.isFile()) {
            System.out.print(directory.getAbsolutePath() + " is a file actually.");
            return;
        }

        try {
            directory.mkdir();
            fDestinationDriectoryAdjusted = true;
            mOutputDirectory = directory.getAbsolutePath() + "/";
        } catch (SecurityException ex) {
            System.out.print("Can not create " + directory);
        }
    }

    private static boolean validateSourseDirectory(File directory) {
        if (directory.exists() && directory.isFile()) {
            System.out.print(directory.getAbsolutePath() + " is a file actually.");
            return false;
        }
        if (!directory.exists()) {
            System.out.print(directory.getAbsolutePath() + " does not exists.");
            return false;
        }
        return true;
    }

    private static String removeTrailingSlash(String path) {
        if (!path.isEmpty() && path.charAt(path.length() - 1) == '/') {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    public static void main(String[] args) throws IOException {

        List<String> validSourcePathsList = new ArrayList<>();

        String key = "";
        for (String arg : args) {
            System.out.print("arg: " + arg + "\n");
            arg = removeTrailingSlash(arg);
            switch (arg) {
                case KEY_SOURCES:
                    key = KEY_SOURCES;
                    break;
                case KEY_DESTINATION:
                    key = KEY_DESTINATION;
                    break;
                default:
                    File dir = new File(arg);

                    if (key.equals(KEY_DESTINATION)) {
                        setDestination(dir);
                    } else if (key.equals(KEY_SOURCES) && validateSourseDirectory(dir)) {
                        validSourcePathsList.add(arg);
                    }
            }
        }

        if (!fDestinationDriectoryAdjusted) {
            System.out.print("Destination was not adjusted.");
            return;
        }

        List<File> javaFiles = new ArrayList<>();
        for (String path : validSourcePathsList) {
            javaFiles.addAll(Utils.getJavaFiles(path));
        }

        System.out.println("\n\nStarting generation.");

        JavaReader jr = new JavaReader();
        ClassContainer known = jr.makeKnownTree(mOutputDirectory + CSV_EV_FILE_ENUM_NAME);
        ClassContainer generated = jr.makeGeneratedTree(javaFiles);
        known.updateWithContainer(generated);

        known.writeJavaFile(mOutputDirectory + CSV_EV_FILE_ENUM_NAME);
        known.writeCSVFile(mOutputDirectory + CSV_EV_FILE_NAME);
        known.writeInterfaceFile(mOutputDirectory + CSV_EV_FILE_INTERFACE_NAME);
        known.writeLogParameterClass(mOutputDirectory + CSV_EV_FILE_LOGPARAMETER_NAME);

        System.out.println("Generation finished successfully\n\n");
    }
}

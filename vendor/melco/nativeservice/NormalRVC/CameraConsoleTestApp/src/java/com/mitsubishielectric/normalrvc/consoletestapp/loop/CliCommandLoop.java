/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.loop;

import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdDesc;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.CliCmdName;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.ICliParam;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliCmd;
import com.mitsubishielectric.normalrvc.consoletestapp.shell.impl.CliParam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public abstract class CliCommandLoop {
    private List<ICliCmd> mCommands = new ArrayList<>();

    public CliCommandLoop() {
        mCommands.addAll(Arrays.asList(
            new HelpCmd(),
            new FindCmd(),
            new WaitCmd(),
            new SleepCmd(),
            new QuitCmd()
        ));

        initialize();
    }

    // NOTE: Create commands here
    public abstract void initialize();

    public void start() throws Exception {
        try (IConsoleInput consoleInput = new JavaConsoleInput()) {
            while (true) {
                String inputLine = consoleInput.getLine();
                if (inputLine.isEmpty() || inputLine.startsWith("#")) {
                    continue;
                }

                boolean wasFound = false;
                String[] values = inputLine.split(" ");
                for (ICliCmd item : mCommands) {
                    if (item.getName().equals(values[0])) {
                        String[] params = Arrays.copyOfRange(values, 1, values.length);
                        item.runCommand(Arrays.asList(params));

                        wasFound = true;

                        break;
                    }
                }

                if (!wasFound) {
                    System.out.printf("Don't know how to execute: '%s'\n", inputLine);
                }
            }
        }
    }

    protected void addCommandRange(List<ICliCmd> commands) {
        mCommands.addAll(commands);
    }

    @CliCmdName("help")
    @CliCmdDesc("prints help")
    class HelpCmd extends CliCmd {
        List<String> mParams;

        HelpCmd() {
            super(null);

            mPrintDecoration = false;
        }

        @Override
        public void parse(List<String> paramValues) {
            mParams = paramValues;
        }

        @Override
        public void execute() {
            if (mParams.isEmpty()) {
                printGeneralHelp();
                return;
            }

            printHelp();
        }

        private void printGeneralHelp() {
            for (ICliCmd item : CliCommandLoop.this.mCommands) {
                item.printShortHelp();
            }
        }

        private void printHelp() {
            if (mParams.size() > 2) {
                System.out.println("Too many arguments");
                return;
            }

            for (ICliCmd item : CliCommandLoop.this.mCommands) {
                if (item.getName().equals(mParams.get(0))) {
                    item.printFullHelp();
                    return;
                }
            }

            System.out.printf("Help for '%s' not found.", mParams.get(0));
        }
    }

    @CliCmdName("wait")
    @CliCmdDesc("Wait until ENTER key pressed")
    static class WaitCmd extends CliCmd {
        @Override
        protected void execute() throws Exception {
            System.out.println("Wait for ENTER key pressed");
            System.in.read();
        }
    }

    @CliCmdName("seconds")
    @CliCmdDesc("seconds to wait")
    static class SleepCmdParam extends CliParam {
        @Override
        public void parseValue(String value) {
            int data = Integer.parseInt(value);
            setValue(data);
        }

        @Override
        public Enum[] getValues() {
            return null;
        }
    }

    @CliCmdName("sleep")
    @CliCmdDesc("sleeps")
    static class SleepCmd extends CliCmd {
        SleepCmd() {
            super(Collections.singletonList(new SleepCmdParam()));
        }

        @Override
        protected void execute() throws Exception {
            ICliParam param = getParams().get(0);
            int duration = (int)param.getValue();

            System.out.printf("Sleeping %d seconds\n", duration);
            Thread.sleep(duration * 1000);
        }
    }

    @CliCmdName("pattern")
    @CliCmdDesc("pattern to search")
    static class FindCmdParam extends CliParam {
        @Override
        public void parseValue(String value) {
            setValue(value);
        }

        @Override
        public Enum[] getValues() {
            return null;
        }
    }

    @CliCmdName("find")
    @CliCmdDesc("finds the command(s) help")
    class FindCmd extends CliCmd {
        FindCmd() {
            super(Collections.singletonList(new FindCmdParam()));

            mPrintDecoration = false;
        }

        @Override
        public void execute() {
            Object paramValue = getParams().get(0).getValue();
            if (paramValue == null) {
                System.out.println("Please specify pattern to search");
                return;
            }

            String prefix = (String)paramValue;
            if (!findReservedCommands(prefix)) {
                System.out.printf("Commands for pattern '%s' not found\n", prefix);
            }
        }

        private boolean findReservedCommands(String prefix) {
            boolean found = false;
            for (ICliCmd item : CliCommandLoop.this.mCommands) {
                if (item.getName().startsWith(prefix)) {
                    item.printShortHelp();
                    found = true;
                }
            }

            return found;
        }
    }

    @CliCmdName("quit")
    @CliCmdDesc("quit from application")
    static class QuitCmd extends CliCmd {
        QuitCmd() {
            super();

            mPrintDecoration = false;
        }

        @Override
        public void execute() {
            System.out.println("Exiting...");
            System.exit(0);
        }
    }
}
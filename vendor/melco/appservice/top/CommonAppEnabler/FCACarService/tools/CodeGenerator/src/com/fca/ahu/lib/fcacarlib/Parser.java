package com.fca.ahu.lib.fcacarlib;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import com.opencsv.CSVReader;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;

public class Parser {

    final static String copyright = "/*\n" + " * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION\n"
            + " * ALL RIGHTS RESERVED\n" + " */\n\n";

    private static final int SIGNAL = 0;
    private static final int MESSAGE = 1;
    private static final int CHANNEL = 2;
    private static final int TYPE = 3;
    private static final int UNIT = 4;
    private static final int UNIT_CHANGE_FACTOR = 5;
    private static final int UNIT_CHANGE_OFFSET = 6;
    private static final int BIT_CHANGE_COUNT = 7;
    private static final int BASE_ARCH = 8;
    private static final int BIT_CHANGE_FROM_PN = 9;
    private static final int FROM_PN_TO = 10;
    private static final int BIT_CHANGE_FROM_PN2 = 11;
    private static final int FROM_PN2_TO = 12;
    private static final int BIT_CHANGE_FROM_ATL = 13;
    private static final int FROM_ATL_NTO = 14;
    private static final int BIT_CHANGE_FROM_ATLH = 15;
    private static final int FROM_ATLH_TO = 16;
    private static final int PROXY_NAME = 27;
    private static final int PROXY_TYPE = 28;
    private static final int SIGNAL_VALIDITY = 29;

    private static final int INT_TYPE = 10;
    private static final int FLOAT_TYPE = 11;
    private static final int STR_TYPE = 12;
    private static final int LONG_TYPE = 13;

    private static final int ARCHI_PN = 0;
    private static final int ARCHI_PN2 = 1;
    private static final int ARCHI_ATL = 2;
    private static final int ARCHI_ATLH = 3;

    private static final int READ_ONLY = 0;
    private static final int WRITE_ONLY = 1;

    private static final String CAN_CHANNEL_C = "C";
    private static final String CAN_CHANNEL_C1 = "C1";
    private static final String CAN_CHANNEL_BH = "BH";
    private static final String CAN_CHANNEL_BH2 = "BH2";

    private static Map<Integer, String> sTypeStringMap = new HashMap<>();
    private static Map<String, Integer> sStringTypeMap = new HashMap<>();
    private static Map<String, String> sMaxValuesMap = new HashMap<>();

    // Key is String with format "From_typeTo_type", ex. "1011" means int -> float, cause FLOAT_TYPE == 11, INT_TYPE == 10
    private static Map<String, String> sConversionStringMap = new HashMap<>();

    private static SortedSet<String> sConvertedLID = new TreeSet<>();

    private static ArrayList<String> vehicleModelList = new ArrayList<>(Arrays.asList("Gen5_DT"));

    static {
        sTypeStringMap.put(INT_TYPE, "Int");
        sTypeStringMap.put(FLOAT_TYPE, "Float");
        sTypeStringMap.put(LONG_TYPE, "Long");

        sStringTypeMap.put("int", INT_TYPE);
        sStringTypeMap.put("float", FLOAT_TYPE);
        sStringTypeMap.put("long", LONG_TYPE);
        sStringTypeMap.put("sec", INT_TYPE);

        sConversionStringMap.put("" + INT_TYPE + INT_TYPE, "");
        sConversionStringMap.put("" + INT_TYPE + FLOAT_TYPE, "(int)");
        sConversionStringMap.put("" + INT_TYPE + LONG_TYPE, "(int)");

        sConversionStringMap.put("" + FLOAT_TYPE + INT_TYPE, "(float)");
        sConversionStringMap.put("" + FLOAT_TYPE + FLOAT_TYPE, "");
        sConversionStringMap.put("" + FLOAT_TYPE + LONG_TYPE, "(float)");

        sConversionStringMap.put("" + LONG_TYPE + INT_TYPE, "");
        sConversionStringMap.put("" + LONG_TYPE + FLOAT_TYPE, "(long)");
        sConversionStringMap.put("" + LONG_TYPE + LONG_TYPE, "");

        sMaxValuesMap.put("Int", "Integer.MAX_VALUE");
        sMaxValuesMap.put("Float", "Float.MAX_VALUE");
        sMaxValuesMap.put("Long", "Long.MAX_VALUE");
    }

    // list of flexible units that should be converted dynamically on fcacarservice side
    // based on dynamic data (user settings, proxy)
    private static final List<String> sFlexibleUnitsList;
    private static final ArrayList<String> sFlexibleChangeFactorReplacement;
    private static final Map<String, String> sOEMConfigDiscrepancyTable = new HashMap<>();

    static {
        sFlexibleUnitsList = Arrays.asList(
                "Gas_Range",
                "A_MPG",
                "A_KMpL",
                "A_Total_Dist_Kilometers",
                "A_Total_Dist_Miles",
                "B_MPG",
                "B_KMpL",
                "B_Total_Dist_Miles",
                "B_Total_Dist_Kilometers"
        );

        sFlexibleChangeFactorReplacement = new ArrayList<>(Arrays.asList(
                "1.0",
                "1.0",
                "1.0",
                "1.0"
        ));

        // key is Key description with typos, value is corrected Key description (from OEM_Config)
        sOEMConfigDiscrepancyTable.put("CAN node 91",  "CAN node 91 (FPDM)");
        //sOEMConfigDiscrepancyTable.put("ERS_ Autostick _Presence",  "ERS_ Autostick_Presence");
        sOEMConfigDiscrepancyTable.put("Model_Equipament",  "Model_Equipement");
        sOEMConfigDiscrepancyTable.put("CAN node 127",  "CAN node 127 (VRM)");
        //sOEMConfigDiscrepancyTable.put("CAN node 69 (PLGM)",  "CAN node 69(PLGM)");
        //sOEMConfigDiscrepancyTable.put("Vehicle_Line_Configuration See also ME_VEHICLE_LINE_CONFIGURATION",  "Vehicle_Line_Configuration");
        sOEMConfigDiscrepancyTable.put("CAN node 101",  "CAN node 101 (PTCM)");
    }

    static class Perm {
        public Perm() {
        }

        public String lid;
        public String set;
        public String get;
        public String reg;
        public String unreg;
    }

    static class ValidityBitValue {
        public ValidityBitValue() {
        }

        public String lid;
        public String value;
    }

    private static Map<String, LidConvert> mCache = new HashMap<>();

    public static void main(String[] args) throws Exception {
        ArrayList<Parameter> parameters = new ArrayList<>();
        ArrayList<Perm> perms = new ArrayList<>();
        final List<String[]> signalMap = readValidityBitSignalMap();
        ArrayList<ValidityBitValue> values = new ArrayList<>();
        initArray(parameters, signalMap);
        Collections.sort(parameters);
        initValidityBitAndPermsArrays(parameters, perms, values);
        generateConsts(parameters);
        makeManagers(parameters, perms); // 2 - fill perm
        makeTests(parameters);
        makePerm(perms); // 3 - save perm
        makeValidityBit(signalMap, values);
        generateStruct(parameters);
        printConvertedLIDs();

        System.out.println("COMPLETE\n\n");

    }

    private static void printConvertedLIDs() {
        System.out.println("LIDs with type mismatch:");
        for (String LID: sConvertedLID) {
            System.out.println(LID);
        }
    }

    private static List<String[]> readVehicleConfig() {
        List<String[]> vehicleConfig = null;
        try (CSVReader reader = new CSVReader(new FileReader("resource/input/vehicleconfig/OEM_Config.csv"))) {
            vehicleConfig = reader.readAll();

            for (String[] line: vehicleConfig)
            {
                System.out.println("OEM_Config [Key name=" + line[0] + ", Data Type=" +
                        line[1] + ", Key description=" + line[2] + "]");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return vehicleConfig;
    }

    private static List<String[]> readValidityBitSignalMap() {
        List<String[]> signalMap = null;
        try (CSVReader reader = new CSVReader(new FileReader("resource/input/validitybit/SignalMap.csv"))) {
            signalMap = reader.readAll();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return signalMap;
    }

    private static String removeChar(String s, char c) {
        StringBuffer r = new StringBuffer(s.length());
        r.setLength(s.length());
        int current = 0;
        for (int i = 0; i < s.length(); i++) {
            char cur = s.charAt(i);
            if (cur != c)
                r.setCharAt(current++, cur);
        }
        return r.toString();
    }

    private static void makePerm(ArrayList<Perm> perms) {
        try {
            final String pathOut = "resource/output/FcaCarServicePermissions.java";
            PrintWriter pw = new PrintWriter(pathOut);
            pw.append(copyright);
            pw.append("package com.mitsubishielectric.ahu.appservice.fcacarservice;\n\n");
            pw.append("public final class FcaCarServicePermissions {\n");
            pw.append("    static final int GET = 0;\n");
            pw.append("    static final int SET = 1;\n");
            pw.append("    static final int REGISTER = 2;\n");
            pw.append("    static final int UNREGISTER = 3;\n");
            pw.append("    static final String[][] PERMISSIONS = {\n");
            int startIndex = 0;
            for (Perm perm : perms) {
                pw.append("        {" + (perm.get != null ? ("\"" + perm.get + "\"") : "null") + ", "
                        + (perm.set != null ? ("\"" + perm.set + "\"") : "null") + ", "
                        + (perm.reg != null ? ("\"" + perm.reg + "\"") : "null") + ", "
                        + (perm.unreg != null ? ("\"" + perm.unreg + "\"") : "null") + "}, // " + perm.lid + "\n");
                startIndex++;
            }
            pw.append("    };\n");
            pw.append("    static final int COUNT = " + startIndex + ";\n");
            pw.append("}\n");
            pw.close();

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    private static void makeValidityBit(final List<String[]> signalMap_, ArrayList<ValidityBitValue> values) {
        try {
            final String pathOut = "resource/output/InvalidSpecialValues.java";
            PrintWriter pw = new PrintWriter(pathOut);
            pw.append(copyright);
            pw.append("package com.fca.ahu.lib.fcacarlib;\n\n");

            HashSet<String> imported = new HashSet<String>();

            // remove the first row because it contains header data
            List<String[]> signalMap = new ArrayList<>(signalMap_);
            signalMap.remove(0);

            // Import user-defined classes that represent data type of the returned value
            for (String[] temp : signalMap) {
                if (!temp[1].equals("Float") && !temp[1].equals("Integer") && !imported.contains(temp[1])) {
                    imported.add(temp[1]);
                    pw.append("import com.fca.uconnect.managers." + temp[1] + ";\n");
                }
            }
            pw.append("\n");

            pw.append("public final class InvalidSpecialValues {\n");
            pw.append("    static final Number[] VALUES = {\n");
            int startIndex = 0;
            for (ValidityBitValue value : values) {
                pw.append("        "
                        + (value.value != null && !value.value.equals("Float.MAX_VALUE")
                                && !value.value.equals("Integer.MAX_VALUE") ? value.value : "null")
                        + ", // " + value.lid + "\n");
                startIndex++;
            }
            pw.append("    };\n");
            pw.append("    static final int COUNT = " + startIndex + ";\n");
            pw.append("}\n");
            pw.close();

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    private static void makeTests(ArrayList<Parameter> parameters) throws Exception {
        final File inputFolder = new File("resource/input/interfaces");
        final File[] listofFiles = inputFolder.listFiles();
        final int count_of_source = listofFiles.length;
        int index = 0;
        File outFolder = new File("resource/output/tests");
        if (!outFolder.exists()) {
            outFolder.mkdir();
        }
        for (File file : listofFiles) {
            final String className = file.getName().substring(1, file.getName().length() - 5);
            // System.out.println("\n" + className + ".java"); /// INFO: UTEST
            final String pathOut = "resource/output/tests/" + className + "Test.java";
            File outFile = new File(pathOut);
            outFile.createNewFile();
            PrintWriter pw = new PrintWriter(pathOut);

            pw.append(copyright);
            pw.append("package com.fca.ahu.lib.fcacarlib;\n\n");

            pw.append("import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;\n");
            pw.append("import android.os.RemoteException;\n\n");

            pw.append("import java.lang.reflect.Field;\n");
            pw.append("import java.lang.reflect.InvocationTargetException;\n");
            pw.append("import java.lang.reflect.Method;\n\n");

            pw.append("import com.fca.uconnect.PropertyNotSupported;\n\n");
            pw.append("import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;\n");
            pw.append("import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceCallback;\n");

            pw.append("import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.ErrNo;\n");
            pw.append("import com.fca.uconnect.managers.I" + className + ";\n\n");

            pw.append("import org.junit.jupiter.api.DisplayName;\n");
            pw.append("import org.junit.jupiter.api.Test;\n");
            pw.append("import org.junit.jupiter.api.function.Executable;\n\n");

            pw.append("import static org.junit.jupiter.api.Assertions.assertEquals;\n");
            pw.append("import static org.junit.jupiter.api.Assertions.assertNull;\n");
            pw.append("import static org.junit.jupiter.api.Assertions.assertTrue;\n");
            pw.append("import static org.junit.jupiter.api.Assertions.assertFalse;\n\n");

            pw.append("class " + className + "Test {\n\n");

            pw.append("    @Test\n");
            pw.append("    void test_ctor() {\n");
            pw.append("        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {\n");
            pw.append("        };\n");
            pw.append("        I" + className + " manager = new " + className + "(connection);\n");
            pw.append("        CAEStatic s = new CAEStatic();\n\n");

            pw.append("        assertTrue(manager != null);\n");
            pw.append("    }\n\n");

            pw.append("    @Test\n");
            pw.append("    void test_getManagerVersion() {\n");
            pw.append("        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {\n");
            pw.append("        };\n");
            pw.append("        I" + className + " manager = new " + className + "(connection);\n\n");

            pw.append("        assertTrue(manager != null);\n\n");

            pw.append("        assertTrue(manager.getManagerVersion() != null);\n");
            pw.append("    }\n\n");

            makeTestBody(file, pw, className, parameters);
            pw.append("}\n");
            pw.close();
            index++;
        }
        if (count_of_source != index)
            throw new Exception("Count of files = " + count_of_source + "but it was " + index);
    }

    /*
     * Function generates body of class
     */
    private static void makeTestBody(File f, PrintWriter pw, String className, ArrayList<Parameter> parameters)
            throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(f));

        String line = "";
        int lastGetParamType = 0;
        while (line != null) {
            line = br.readLine();
            if (line == null)
                break;
            line = line.trim();
            if (line.length() == 0)
                continue;
            if (line.startsWith("/*"))
                continue;
            if (line.startsWith("*"))
                continue;

            if (line.contains("interface")) {
                if (line.contains("extends"))
                    continue;

                // pick up internal "interface" name
                line = line.substring(line.indexOf("interface") + 10);
                int idx = line.indexOf(' ');
                if (idx >= 0) {
                    line = line.substring(0, idx);
                }
                String ifName = line;
                continue;
            }

            // pick up function (which has '(' and ')')
            if (line.contains("(")) {
                int idx = line.indexOf('(');
                int idx2 = line.lastIndexOf(' ', idx);
                // line = line.substring(idx2 + 1);
                idx = line.indexOf(')');
                line = line.substring(0, idx + 1);

                // pick up "get" function
                if (line.contains(" get")) {
                    String LID = line.substring(line.indexOf("get") + 3, line.length() - 2);
                    pw.append("    @Test\n");
                    pw.append("    void test_get" + LID + "() {\n");
                    // System.out.println(className + ".test_get"+LID+"()"); /// INFO: UTEST
                    pw.append("        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {\n");
                    pw.append("        };\n");
                    pw.append("        I" + className + " manager = new " + className + "(connection);\n\n");

                    pw.append("        assertTrue(manager != null);\n\n");

                    pw.append("        try {\n");
                    if (line.startsWith("int")) {
                        lastGetParamType = INT_TYPE;
                        pw.append("            assertEquals(0, manager.get" + LID + "());\n");
                    } else if (line.startsWith("float")) {
                        lastGetParamType = FLOAT_TYPE;
                        pw.append("            assertEquals(0.0f, manager.get" + LID + "());\n");
                    } else if (line.startsWith("long")) {
                        lastGetParamType = LONG_TYPE;
                        pw.append("            assertEquals(0, manager.get" + LID + "());\n");
                    } else {
                        // error?
                        System.err.println("ERROR: File " + f.getName() + " Line:" + line);
                    }
                    pw.append("        } catch (PropertyNotSupported e) {\n");
                    pw.append("        }\n");
                    pw.append("    }\n\n");
                }

                // pick up "set" function
                else if (line.contains(" set")) {
                    idx = line.indexOf('(');
                    String LID = line.substring(line.indexOf("set") + 3, line.indexOf('('));
                    pw.append("    @Test\n");
                    pw.append("    void test_set" + LID
                            + "() throws NoSuchFieldException, IllegalAccessException, RemoteException {\n");
                    // System.out.println(className + ".test_set"+LID+"()"); /// INFO: UTEST
                    pw.append("        BooleanWrap onSetFailed = new BooleanWrap(false);\n");
                    pw.append("        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {\n");
                    pw.append("        };\n");
                    pw.append("        I" + className + ".FcaI" + className + "Callback cb = new I" + className
                            + ".FcaI" + className + "Callback() {\n");
                    pw.append("            @Override\n");
                    pw.append("            public void onSet" + LID + "Failed() {\n");
                    pw.append("                onSetFailed.result = true;\n");
                    pw.append("            }\n");
                    pw.append("        };\n");
                    pw.append("        I" + className + " manager = new " + className + "(connection);\n\n");

                    pw.append(
                            "        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField(\"mFcaCarServiceCallback\");\n");
                    pw.append("        _Callbacks.setAccessible(true);\n\n");

                    pw.append("        assertTrue(manager != null);\n\n");

                    pw.append("        try {\n");
                    if (line.contains("(int ")) {
                        pw.append("            manager.set" + LID + "(0, cb);\n");
                    } else if (line.contains("(float ")) {
                        pw.append("            manager.set" + LID + "(0.0f, cb);\n");
                    } else if (line.contains("(long ")) {
                        pw.append("            manager.set" + LID + "(0, cb);\n");
                    } else {
                        // error?
                        System.err.println("ERROR: File " + f.getName() + " Line:" + line);
                        System.err.println("ERROR: WRONG LID " + LID);
                    }
                    pw.append("            ((IFcaCarServiceCallback) _Callbacks.get(manager)).onSetFailed(CAEStatic."
                            + LID + ");\n");
                    pw.append("        } catch (PropertyNotSupported e) {\n");
                    pw.append("        }\n");

                    pw.append("        assertTrue(onSetFailed.result);\n");
                    pw.append("    }\n\n");
                }

                // pick up "register" function
                else if (line.contains(" register")) {
                    idx = line.indexOf('(');
                    String LID = line.substring(16, line.indexOf('(')).replaceAll("Change", "");
                    // It's only one exception. I dont know how to resolve it
                    if (LID.equals("AutomaticOil"))
                        LID += "Change";
                    if (lastGetParamType == 0) {
                        System.err.println("Error: Wrong parameter type in line " + line + " File " + f.getName());
                    }
                    pw.append("    @Test\n");
                    pw.append("    void test_change" + LID
                            + "() throws NoSuchFieldException, IllegalAccessException, RemoteException {\n");
                    // System.out.println(className + ".test_change"+LID+"()"); /// INFO: UTEST
                    pw.append("        BooleanWrap on" + LID + "Change = new BooleanWrap(false);\n");
                    pw.append("        IFcaCarServiceInterface connection = new IFcaCarServiceInterface() {\n");
                    pw.append("        };\n");
                    pw.append("        I" + className + ".FcaI" + className + "Callback cb = new I" + className
                            + ".FcaI" + className + "Callback() {\n");
                    pw.append("            @Override\n");
                    if (lastGetParamType == INT_TYPE) {
                        pw.append("            public void on" + LID + "Change(int value) {\n");
                    } else if (lastGetParamType == LONG_TYPE) {
                        pw.append("            public void on" + LID + "Change(long value) {\n");
                    } else if (lastGetParamType == FLOAT_TYPE) {
                        pw.append("            public void on" + LID + "Change(float value) {\n");
                    }
                    pw.append("                on" + LID + "Change.result = true;\n");
                    pw.append("            }\n");
                    pw.append("        };\n");
                    pw.append("        ErrNo errno = new ErrNo();\n");
                    pw.append("        I" + className + " manager = new " + className + "(connection);\n\n");

                    pw.append(
                            "        Field _Callbacks = manager.getClass().getSuperclass().getDeclaredField(\"mFcaCarServiceCallback\");\n");
                    pw.append("        _Callbacks.setAccessible(true);\n\n");

                    pw.append("        assertTrue(manager != null);\n\n");

                    pw.append("        try {\n");
                    pw.append("            manager.register" + LID + "Change(cb);\n");

                    Parameter parameter = findParameterByLid(LID, parameters);

                    if(parameter == null) {
                        System.err.println("No parameters2 ");
                        continue;
                    }

                    int typeIntValue = sStringTypeMap.get(parameter.getLidTypeTfx());
                    String typeStr = sTypeStringMap.get(typeIntValue);
                    String value = null;

                    if (typeIntValue == INT_TYPE) {
                        value = "0";
                    } else if (typeIntValue == LONG_TYPE) {
                        value = "0";
                    } else if (typeIntValue == FLOAT_TYPE) {
                        value = "0.0f";
                    }

                    pw.append("            ((IFcaCarServiceCallback) _Callbacks.get(manager)).on" + typeStr + "Change(CAEStatic."
                                    + LID
                                    + ", " + value + ", errno);\n");

                    pw.append("            manager.unregister" + LID + "Change(cb);\n");
                    pw.append("        } catch (PropertyNotSupported e) {\n");
                    pw.append("        }\n\n");

                    pw.append("        assertTrue(on" + LID + "Change.result);\n");
                    pw.append("    }\n\n");
                }
            }
        }
    }

    /*
     * Function generates java classes from java interface
     */
    private static void makeManagers(ArrayList<Parameter> parameters, ArrayList<Perm> perms) throws Exception {
        final File inputFolder = new File("resource/input/interfaces");
        final File[] listofFiles = inputFolder.listFiles();
        final int count_of_source = listofFiles.length;
        int index = 0;
        File outFolder = new File("resource/output/managers");
        if (!outFolder.exists()) {
            outFolder.mkdir();
        }
        for (File file : listofFiles) {
            final String className = file.getName().substring(1, file.getName().length() - 5);
            final String pathOut = "resource/output/managers/" + className + ".java";
            File outFile = new File(pathOut);
            outFile.createNewFile();
            PrintWriter pw = new PrintWriter(pathOut);

            pw.append(copyright);
            pw.append("package com.fca.ahu.lib.fcacarlib;\n\n");
            pw.append("import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.CAEStatic;\n");
            pw.append("import com.fca.uconnect.managers.I" + className + ";\n");
            pw.append("import com.fca.uconnect.PropertyNotSupported;\n");
            pw.append(
                    "import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.IFcaCarServiceInterface;\n\n");

            pw.append("public class " + className + " extends Manager implements I" + className + " {\n\n");
            // pw.append(" private final String version = \"0.2\";\n\n");
            pw.append("    public " + className + "(IFcaCarServiceInterface serviceConnection) {\n");
            pw.append("        super(serviceConnection);\n");
            pw.append("    }\n\n");
            pw.append("    @Override\n");
            pw.append("    public String getManagerVersion() {\n");
            pw.append("        return version;\n");
            pw.append("    }\n");

            makeBody(file, pw, className, parameters, perms);
            pw.append("}\n");
            pw.close();
            index++;
        }
        if (count_of_source != index)
            throw new Exception("Count of files = " + count_of_source + "but it was " + index);
    }

    /*
     * Function generates body of class
     */
    private static void makeBody(File f, PrintWriter pw, String className, ArrayList<Parameter> parameters,
            ArrayList<Perm> perms) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(f));
        String line = "";
        int lastGetParamType = 0;
        int lastGetParamTypeOrig = 0;
        String lastGetParamPerm = null;

        while (line != null) {
            line = br.readLine();
            if (line == null)
                break;
            line = line.trim();
            if (line.length() == 0)
                continue;
            if (line.startsWith("/*"))
                continue;
            int permStart = line.indexOf("@RequiresPermission");
            if (permStart != -1) {
                lastGetParamPerm = line.substring(permStart + 20, line.length());
                // System.out.println("INFO: LAST PERM: " + lastGetParamPerm);
                continue;
            }
            if (line.startsWith("*"))
                continue;

            if (line.contains("interface")) {
                if (line.contains("extends"))
                    continue;

                // pick up internal "interface" name
                line = line.substring(line.indexOf("interface") + 10);
                int idx = line.indexOf(' ');
                if (idx >= 0) {
                    line = line.substring(0, idx);
                }
                String ifName = line;
                continue;
            }

            //System.out.println("line: " + line);
            // pick up function (which has '(' and ')')
            if (line.contains("(")) {
                int idx = line.indexOf('(');

                idx = line.indexOf(')');
                line = line.substring(0, idx + 1);

                // pick up "get" function
                if (line.contains(" get")) {
                    String LID = null;

                    if (line.startsWith("int")) {
                        lastGetParamTypeOrig = INT_TYPE;
                        LID = line.substring(7, line.length() - 2);
                    } else if (line.startsWith("float")) {
                        lastGetParamTypeOrig = FLOAT_TYPE;
                        LID = line.substring(9, line.length() - 2);
                    } else if (line.startsWith("long")) {
                        lastGetParamTypeOrig = LONG_TYPE;
                        LID = line.substring(8, line.length() - 2);
                    } else {
                        // error?
                        System.err.println("ERROR: File " + f.getName() + " Line:" + line);
                    }

                    System.out.println("LID = " + LID);

                    if ("Displacement_DT".equalsIgnoreCase(LID) || "FuelType_DT".equalsIgnoreCase(LID)) {
                        continue;
                    }

                    makeSubscribe(LID, parameters, READ_ONLY);
                    Parameter parameter = findParameterByLid(LID, parameters);

                    if(parameter == null) {
                        System.err.println("No parameters ");
                        continue;
                    }

                    // store type of a LID that is declared in uconnect API
                    switch (lastGetParamTypeOrig) {
                        case INT_TYPE:
                            parameter.setLidTypeApi("int");
                            break;
                        case FLOAT_TYPE:
                            parameter.setLidTypeApi("float");
                            break;
                        case LONG_TYPE:
                            parameter.setLidTypeApi("long");
                            break;
                        default:
                            System.err.println("ERROR: API type of the\"" + LID + "\" LID cannot be deduced");
                            break;
                    }

                    System.out.println("Parameter " + parameter.getLID() + " type "+ parameter.getLidTypeTfx());

                    lastGetParamType = sStringTypeMap.get(parameter.getLidTypeTfx());
                    String type = sTypeStringMap.get(lastGetParamType);
                    String conversionStr = sConversionStringMap.get("" + lastGetParamTypeOrig + lastGetParamType);

                    pw.append("\n    @Override\n");
                    pw.append("    public " + line + " throws PropertyNotSupported {\n");

                    if ("".equals(conversionStr)) {
                        pw.append("        return get" + type + "(CAEStatic." + LID + ");\n");
                        pw.append("    }\n");
                    } else {
                        /** Example
                         * float value = getFloat(CAEStatic.HVACPwrUsageDisp);
                         * if (value == Float.MAX_VALUE) {
                         *     return Integer.MAX_VALUE;
                         * }
                         * return (int)value;
                         */
                        pw.append("        " + type.toLowerCase() + " value = get" + type + "(CAEStatic." + LID + ");\n");

                        pw.append("        if (value == " + getTypeMaxValue(type) + ") {\n");
                        pw.append("            return " + getTypeMaxValue(lastGetParamTypeOrig) + ";\n");
                        pw.append("        }\n");

                        pw.append("        return " + conversionStr + "value;\n");
                        pw.append("    }\n");
                    }

                    if (!conversionStr.equals("")) {
                        sConvertedLID.add(LID);
                    }

                    if (LID != null) {
                        for (int i = 0; i < perms.size(); ++i) {
                            if (LID.equals(perms.get(i).lid)) {
                                perms.get(i).get = lastGetParamPerm;
                                break;
                            }
                        }
                    }
                    // if (lastGetParamPerm != null)
                    // System.out.println(lastGetParamPerm + " for the method " + className + ":get"
                    // + LID + "()");
                    lastGetParamPerm = null;
                }

                // pick up "set" function
                else if (line.contains(" set")) {
                    pw.append("\n    @Override\n");
                    idx = line.indexOf('(');
                    String LID = line.substring(8, line.indexOf('('));
                    makeSubscribe(LID, parameters, WRITE_ONLY);
                    String type = null;
                    String conversionStr = "";

                    if (lastGetParamType != 0) {
                        type = sTypeStringMap.get(lastGetParamType);
                        conversionStr = sConversionStringMap.get("" + lastGetParamType + lastGetParamTypeOrig);
                    } else if (line.contains("(int ")) {
                        type = "Int";
                    }  else if (line.contains("(float ")) {
                        type = "Float";
                    } else if (line.contains("(long ")) {
                        type = "Long";
                    }

                    if (!conversionStr.equals("")) {
                        sConvertedLID.add(LID);
                    }

                    pw.append("    public " + line + " throws PropertyNotSupported {\n");
                    pw.append("        set" + type + "(CAEStatic." + LID + ", " + conversionStr + "value, new ManagerSetFailedCallback<FcaI"
                            + className + "Callback>(callback) {\n");
                    pw.append("            @Override\n");
                    pw.append("            public void onSetFailed(FcaI" + className
                            + "Callback callback, int lid) {\n");
                    pw.append("                callback.onSet" + LID + "Failed();\n");
                    pw.append("            }\n");
                    pw.append("        });\n");
                    pw.append("    }\n");

                    if (LID != null) {
                        for (int i = 0; i < perms.size(); ++i) {
                            if (LID.equals(perms.get(i).lid)) {
                                perms.get(i).set = lastGetParamPerm;
                                break;
                            }
                        }
                    }
                    // if (lastGetParamPerm != null)
                    // System.out.println(lastGetParamPerm + " for the method " + className + ":set"
                    // + LID + "()");
                    lastGetParamPerm = null;
                }

                // pick up "register" function
                else if (line.contains(" register")) {
                    pw.append("\n    @Override\n");
                    idx = line.indexOf('(');
                    String LID = line.substring(16, line.indexOf('(')).replaceAll("Change", "");
                    Parameter parameter = findParameterByLid(LID, parameters);
                    // It's only one exception. I dont know how to resolve it
                    if (LID.equals("AutomaticOil"))
                        LID += "Change";
                    pw.append("    public " + line + " throws PropertyNotSupported {\n");
                    if (lastGetParamType == 0) {
                        System.err.println("Error: Wrong parameter type in line " + line + " File " + f.getName());
                    }
                    String functionType = "register" + sTypeStringMap.get(lastGetParamType) + "Change";
                    String callbackType = "Manager" + sTypeStringMap.get(lastGetParamType) + "ChangeCallback";
                    String changeType = "on" + sTypeStringMap.get(lastGetParamType) + "Change";
                    String valueType = sTypeStringMap.get(lastGetParamType).toLowerCase();
                    String conversionStr = sConversionStringMap.get("" + lastGetParamTypeOrig + lastGetParamType);

                    pw.append("        return " + functionType + "(CAEStatic." + LID + ", new " + callbackType + "<FcaI"
                            + className + "Callback>(callback) {\n");
                    pw.append("            @Override\n");
                    pw.append("            public void " + changeType + "(FcaI" + className
                            + "Callback callback, int lid, " + valueType + " value) {\n");

                    if ("".equals(conversionStr)) {
                        pw.append("                callback.on" + LID + "Change(value);\n");
                    } else {
                        /**
                         * Example
                         * public void onFloatChange(FcaIEVManagerCallback callback, int lid, float value) {
                         *     if (value == Float.MAX_VALUE) {
                         *         callback.onBatPwrUsageDispChange(Integer.MAX_VALUE);
                         *     } else {
                         *         callback.onBatPwrUsageDispChange((int)value);
                         *     }
                         * }
                         */
                        pw.append("                if (value == " + getTypeMaxValue(lastGetParamType) + ") {\n");
                        pw.append("                    callback.on" + LID + "Change(" + getTypeMaxValue(lastGetParamTypeOrig)
                                + ");\n");
                        pw.append("                } else {\n");
                        pw.append("                    callback.on" + LID + "Change(" + conversionStr + "value);\n");
                        pw.append("                }\n");
                    }
                    pw.append("            }\n");
                    pw.append("        });\n");
                    pw.append("    }\n");

                    if (!conversionStr.equals("")) {
                        sConvertedLID.add(LID);
                    }

                    if (LID != null) {
                        for (int i = 0; i < perms.size(); ++i) {
                            if (LID.equals(perms.get(i).lid)) {
                                perms.get(i).reg = lastGetParamPerm;
                                break;
                            }
                        }
                    }
                    // if (lastGetParamPerm != null)
                    // System.out.println(lastGetParamPerm + " for the method " + className +
                    // ":register" + LID + "()");
                    lastGetParamPerm = null;
                }

                // pick up "unregister" function
                else if (line.contains(" unregister")) {
                    pw.append("\n    @Override\n");
                    idx = line.indexOf('(');
                    String LID = line.substring(18, line.indexOf('(')).replaceAll("Change", "");
                    // It's only one exception. I dont know how to resolve it
                    if (LID.equals("AutomaticOil"))
                        LID += "Change";
                    pw.append("    public " + line + " {\n");
                    String changeType = "unregister" + sTypeStringMap.get(lastGetParamType) + "Change";
                    pw.append("        return " + changeType + "(CAEStatic." + LID + ", callback);\n");
                    pw.append("    }\n");

                    if (LID != null) {
                        for (int i = 0; i < perms.size(); ++i) {
                            if (LID.equals(perms.get(i).lid)) {
                                perms.get(i).unreg = lastGetParamPerm;
                                break;
                            }
                        }
                    }
                    // if (lastGetParamPerm != null)
                    // System.out.println(lastGetParamPerm + " for the method " + className +
                    // ":unregister" + LID + "()");
                    lastGetParamPerm = null;
                }
            }
        }
    }

    private static String getTypeMaxValue(int type) {
        return sMaxValuesMap.get(sTypeStringMap.get(type));
    }

    private static String getTypeMaxValue(String type) {
        return sMaxValuesMap.get(type);
    }

    private static Parameter findParameterByLid(String lid, ArrayList<Parameter> parameters) {
        for (Parameter checkParam : parameters) {
            if(lid.equals("RACE_CLDWN_DEAC_TIME"))System.out.println("LID = " + lid + " [" + checkParam.getLID() + "]");
            if (checkParam.getLID().equals(lid)) {
                return checkParam;
            }
        }
        return null;
    }

    private static void makeSubscribe(String lid, ArrayList<Parameter> parameters, int action) {
        Parameter parameter = findParameterByLid(lid, parameters);

        if (parameter == null) {
            System.err.println("ERROR: Can not find " + lid + " for subscribing");
            return;
        }
        if (action == READ_ONLY)
            parameter.setSubscribed(true);
        else
            parameter.setSubscribed(false);
    }

    /*
     * Function generates struct and init it for c code
     */
    private static void generateStruct(ArrayList<Parameter> parameters) throws Exception {
        String convertedArrays = generateBitChangeArrayForCpp(parameters);
        String canSignalsArrays = generateCanSignalsArraysForCpp(parameters);
        generateHeader(parameters.size());
        generateCpp(parameters, convertedArrays, canSignalsArrays);
    }

    /*
     * Function that generates arrays of canSignals for every LID
     */
    private static String generateCanSignalsArraysForCpp(ArrayList<Parameter> parameters) throws Exception {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < parameters.size(); i++) {
            Parameter parameter = parameters.get(i);
            ArrayList<Parameter.CanSignal> canSignals = parameter.getCanSignals();

            result.append("static StructCanSignal ").append(parameter.getLID()).append("_signals").append("[] = {\n");

            int y = 0;
            for (Parameter.CanSignal canSignal : canSignals) {
                // start of the StructCanSignal element initialization
                result.append("\t{\n");
                printArray(SIGNAL, result, parameter, canSignal.getPriority(), 2);
                result.append(",\n");
                printArray(MESSAGE, result, parameter, canSignal.getPriority(), 2);
                result.append(",\n");
                printArray(CHANNEL, result, parameter, canSignal.getPriority(), 2);

                // end of the StructCanSignal element initialization
                if (y++ != canSignals.size() - 1) {
                    result.append("\n\t},\n");
                } else {
                    result.append("\n\t}\n");
                }
            }

            result.append("};\n");
        }
        return result.toString();
    }

    /*
     * Function generates all array data for cpp
     */
    private static String generateBitChangeArrayForCpp(ArrayList<Parameter> parameters) {
        StringBuilder result = new StringBuilder();
        for (Parameter parameter : parameters) {

            String[] _bitChangeFrom = {"nullptr", "nullptr", "nullptr", "nullptr"};
            String[] _bitChangeTo = {"nullptr", "nullptr", "nullptr", "nullptr"};

            getBitChangeCppArray(parameter.getBitChangeFromPN(), parameter.getFromPNto(), result, parameter.getLID(),
                    "bitChangeFromPN", "fromPNto", _bitChangeFrom, _bitChangeTo, ARCHI_PN);

            getBitChangeCppArray(parameter.getBitChangeFromPN2(), parameter.getFromPN2to(), result, parameter.getLID(),
                    "bitChangeFromPN2", "fromPN2to", _bitChangeFrom, _bitChangeTo, ARCHI_PN2);

            getBitChangeCppArray(parameter.getBitChangeFromATL(), parameter.getFromATLto(), result, parameter.getLID(),
                    "bitChangeFromATL", "fromATLto", _bitChangeFrom, _bitChangeTo, ARCHI_ATL);

            getBitChangeCppArray(parameter.getBitChangeFromATLH(), parameter.getFromATLHto(), result, parameter.getLID(),
                    "bitChangeFromATLH", "fromATLHto", _bitChangeFrom, _bitChangeTo, ARCHI_ATLH);

            mCache.put(parameter.getLID(), new LidConvert(_bitChangeFrom, _bitChangeTo));
        }
        return result.toString();
    }

    /*
     * Function generates necessary array, add it to mCache for next using
     */
    private static void getBitChangeCppArray(ArrayList<String> bitChangeFrom, ArrayList<String> fromto, StringBuilder result,
            String lid, String bitChangeFromName, String fromtoName, String bitChangeFromArray[], String fromtoArray[],
            int carline) {
        if (bitChangeFrom.size() != fromto.size()) {
            System.err.println("ERROR: " + lid + " have different size on " + bitChangeFromName + " and " + fromtoName);
            return;
        }
        try {
            if (bitChangeFrom.get(0) != null) {
                String arrayVariable = lid + "__" + bitChangeFromName;
                bitChangeFromArray[carline] = arrayVariable;
                result.append("static int ").append(arrayVariable).append("[] = {");
                for (int j = 0; j < bitChangeFrom.size(); j++) {
                    String str_value = bitChangeFrom.get(j);
                    String substring = str_value.substring(0, str_value.length() - 2);
                    if (j == bitChangeFrom.size() - 1)
                        result.append(substring).append("};\n");
                    else
                        result.append(substring).append(", ");
                }
            }
        } catch (IndexOutOfBoundsException e) {
            System.err.println("ERROR: Bad source in " + lid + " on value " + bitChangeFromName);
        }

        try {
            if (fromto.get(0) != null) {
                String arrayVariable = lid + "__" + fromtoName;
                fromtoArray[carline] = arrayVariable;
                result.append("static int ").append(arrayVariable).append("[] = {");
                for (int j = 0; j < fromto.size(); j++) {
                    String str_value = fromto.get(j);
                    String substring = str_value.substring(0, str_value.length() - 2);
                    if (j == fromto.size() - 1)
                        result.append(substring).append("};\n");
                    else
                        result.append(substring).append(", ");
                }
            }
        } catch (IndexOutOfBoundsException e) {
            System.err.println("ERROR: Bad source in " + lid + " on value " + fromtoName);
        }

    }

    private static String determineTypeConstantByTypeName(String typename) {
        String res = "VALUE_TYPE_INT";

        if ("float".equalsIgnoreCase(typename))
            res = "VALUE_TYPE_FLOAT";
        else if ("int".equalsIgnoreCase(typename))
            res = "VALUE_TYPE_INT";
        else if ("long".equalsIgnoreCase(typename))
            res = "VALUE_TYPE_LONG";
        else if ("sec".equalsIgnoreCase(typename))
            res = "VALUE_TYPE_INT";
        else {
            System.err.println("ERROR: Type is unknown = " + typename);
        }

        return res;
    }

    /*
     * Function generates cpp
     */
    private static void generateCpp(ArrayList<Parameter> parameters, String convertArrays, String canSignalsArrays) throws Exception {
        try {
            final Path outputFilePath = Paths.get("resource/output/struct_lid.cpp");
            final Path templateFilePath = Paths.get("resource/input/templates/struct_lid.cpp");
            final Charset charset = StandardCharsets.UTF_8;
            String templateFileContent = new String(Files.readAllBytes(templateFilePath), charset);

            String outputFileContent = templateFileContent
                    .replaceAll("\\{@CONVERTING_MAP_BETWEEN_CAN_ARCHI}", convertArrays)
                    .replaceAll("\\{@LIDS_MAIN_ATTRIBUTES_STRUCTURE}", canSignalsArrays)
                    .replaceAll("\\{@LIDS_STRUCTURE}", generateLidsStructureString(parameters));

            Files.write(outputFilePath, outputFileContent.getBytes(charset));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String generateLidsStructureString(ArrayList<Parameter> parameters)
            throws Exception {
        StringBuilder lidsStructureBuilder = new StringBuilder();
        int parameter_index = 0;
        for (Parameter parameter : parameters) {
            // the following order should follow one that is defined in struct_lid.h file

            // LID name && start of the StructLID element
            lidsStructureBuilder.append("\t{\n\t\t\"" + parameter.getLID() + "\",\n");
            // Subscribed value. Defines whether this LID is available for READ or WRITE operations
            lidsStructureBuilder.append("\t\t" + parameter.isSubscribed() + ",\n");

            // type of a value the LID
            try {
                /* LIDs, which are not available for subscribing, represent group that is available only for set() API.
                 * It means that they do not have return type in the corresponding API methods.
                 * As a result, specify default "VALUE_TYPE_INT" value.
                 */
                if (!parameter.isSubscribed()) {
                    lidsStructureBuilder.append("\t\t{" +
                            determineTypeConstantByTypeName(parameter.getLidTypeTfx()) + ", " +
                            "VALUE_TYPE_INT" +"},\n");
                } else {
                    lidsStructureBuilder.append("\t\t{" +
                            determineTypeConstantByTypeName(parameter.getLidTypeTfx()) + ", " +
                            determineTypeConstantByTypeName(parameter.getLidTypeApi()) +"},\n");
                }
            } catch (NullPointerException e) {
                System.err.println("ERROR: Type is absent in " + parameter.getLID());
                lidsStructureBuilder.append("\t\tVALUE_TYPE_INT,\n");
            }

            // validity info for specific LID (information is common for every canSignal in LID)
            printArray(SIGNAL_VALIDITY, lidsStructureBuilder, parameter, 0, 2);
            lidsStructureBuilder.append(",\n");

            printArray(PROXY_NAME, lidsStructureBuilder, parameter, 0, 2);
            lidsStructureBuilder.append(",\n");
            printArray(PROXY_TYPE, lidsStructureBuilder, parameter, 0, 2);
            lidsStructureBuilder.append(",\n");

            // Debounce timer
            if ("ChargingLevel".equals(parameter.getLID()) || "ChargingSysSts".equals(parameter.getLID())) {
                lidsStructureBuilder.append("\t\t800,\n");  // debounce timer value
            } else {
                lidsStructureBuilder.append("\t\t0,\n");  // debounce timer value
            }

            // convertion info (for float)
            printArray(UNIT, lidsStructureBuilder, parameter, 0, 2);
            lidsStructureBuilder.append(",\n");
            printArray(UNIT_CHANGE_FACTOR, lidsStructureBuilder, parameter, 0, 2);
            lidsStructureBuilder.append(",\n");
            printArray(UNIT_CHANGE_OFFSET, lidsStructureBuilder, parameter, 0, 2);
            lidsStructureBuilder.append(",\n");
            printArray(BIT_CHANGE_COUNT, lidsStructureBuilder, parameter, 0, 2);
            lidsStructureBuilder.append(",\n");

            // convertion info (for int)
            lidsStructureBuilder.append("\t\t\"").append(parameter.getBaseArch()).append("\",\n");
            printCppArray(lidsStructureBuilder, parameter.getLID(), 2);

            // the number of CAN signals (priorities) of the current LID
            lidsStructureBuilder.append(",\n\t\t").append("" + parameter.getCanSignals().size());

            lidsStructureBuilder.append(",\n\t\t").append(parameter.getLID()).append("_signals\n");

            // end of the StructLID element initialization
            if (parameter_index++ != parameters.size() - 1) {
                lidsStructureBuilder.append("\t},\n");
            } else {
                lidsStructureBuilder.append("\t}");
            }
        }

        return lidsStructureBuilder.toString();
    }

    /*
     * Function print bitChangeFrom and bitChangeTo arrays to cpp
     */
    private static void printCppArray(Appendable pw, String lid, int tabsNum) throws IOException {
        StringBuilder tabs = new StringBuilder();
        for (int i = 0; i < tabsNum; i++) {
            tabs.append("\t");
        }

        pw.append(tabs.toString()).append("{");
        LidConvert currentArrays = mCache.get(lid);
        String[] bitChangeFrom = currentArrays.get_bitChangeFrom();
        String[] bitChangeTo = currentArrays.get_bitChangeTo();

        // print changeFrom info
        for (int i = 0; i < bitChangeFrom.length; i++) {
            if (i == bitChangeFrom.length - 1)
                pw.append(bitChangeFrom[i]);
            else
                pw.append(bitChangeFrom[i]).append(", ");
        }
        pw.append("},\n");

        pw.append(tabs.toString()).append("{");

        // print changeTo info
        for (int i = 0; i < bitChangeTo.length; i++) {
            if (i == bitChangeFrom.length - 1)
                pw.append(bitChangeTo[i]);
            else
                pw.append(bitChangeTo[i]).append(", ");
        }
        pw.append("}");
    }

    /*
     * Function print signal, message, channel, unitChangeFactor, unitChangeOffset,
     * bitChangeCount arrays to cpp
     */
    private static void printArray(int target, Appendable pw, Parameter parameter, int priority, int tabsNum) throws Exception {

        ArrayList<String> array;
        int type;
        Parameter.CanSignal canSignal = parameter.getCanSignals().get(priority);
        switch (target) {
        case SIGNAL:
            array = canSignal.getSignal();
            type = STR_TYPE;
            break;
        case SIGNAL_VALIDITY:
            array = parameter.getValidity();
            type = STR_TYPE;
            break;
        case MESSAGE:
            array = canSignal.getMessage();
            type = STR_TYPE;
            break;
        case PROXY_NAME:
            array = parameter.getProxyName();
            type = STR_TYPE;
            break;
        case PROXY_TYPE:
            array = parameter.getProxyType();
            type = STR_TYPE;
            break;
        case CHANNEL:
            array = canSignal.getChannel();
            type = STR_TYPE;
            break;
        case UNIT:
            array = parameter.getUnit();
            type = STR_TYPE;
            break;
        case UNIT_CHANGE_FACTOR:
            array = parameter.getUnitChangeFactor();
            type = FLOAT_TYPE;
            break;
        case UNIT_CHANGE_OFFSET:
            array = parameter.getUnitChangeOffset();
            type = FLOAT_TYPE;
            break;
        case BIT_CHANGE_COUNT:
            array = parameter.getBitChangeCount();
            type = INT_TYPE;
            break;
        case BIT_CHANGE_FROM_PN:
            array = parameter.getBitChangeFromPN();
            type = FLOAT_TYPE;
            break;
        case FROM_PN_TO:
            array = parameter.getFromPNto();
            type = FLOAT_TYPE;
            break;
        case BIT_CHANGE_FROM_PN2:
            array = parameter.getBitChangeFromPN2();
            type = FLOAT_TYPE;
            break;
        case FROM_PN2_TO:
            array = parameter.getFromPN2to();
            type = FLOAT_TYPE;
            break;
        case BIT_CHANGE_FROM_ATL:
            array = parameter.getBitChangeFromATL();
            type = FLOAT_TYPE;
            break;
        case FROM_ATL_NTO:
            array = parameter.getFromATLto();
            type = FLOAT_TYPE;
            break;
        case BIT_CHANGE_FROM_ATLH:
            array = parameter.getBitChangeFromATLH();
            type = FLOAT_TYPE;
            break;
        case FROM_ATLH_TO:
            array = parameter.getFromATLHto();
            type = FLOAT_TYPE;
            break;
        default:
            throw new Exception("ERROR");
        }

        StringBuilder tabs = new StringBuilder();
        for (int i = 0; i < tabsNum; i++) {
            tabs.append("\t");
        }
        pw.append(tabs.toString()).append("{");

        for (int i = 0; i < array.size(); i++) {
            String value = array.get(i);
            // This "if" is just for comma in the end
            if (i != array.size() - 1) {
                if (type == FLOAT_TYPE) {
                    if (value != null)
                        pw.append(value).append(", ");
                } else if (type == STR_TYPE) {
                    if (value == null)
                        pw.append("nullptr, ");
                    else
                        pw.append("\"").append(value).append("\", ");
                } else if (type == INT_TYPE) {
                    if (target != BIT_CHANGE_COUNT) {
                        pw.append(String.valueOf(Integer.parseInt(value)));
                    } else {
                        // it should be integer, anyway
                        pw.append(String.valueOf((int) Float.parseFloat(value))).append(", ");
                    }
                }
            } else {
                if (type == FLOAT_TYPE) {
                    if (value != null)
                        pw.append(value);
                } else if (type == STR_TYPE) {
                    if (value == null)
                        pw.append("nullptr");
                    else
                        pw.append("\"").append(value).append("\"");
                } else if (type == INT_TYPE) {
                    if (value != null) {
                        if (target != BIT_CHANGE_COUNT) {
                            pw.append(String.valueOf(Integer.parseInt(value)));
                        } else {
                            // it should be integer, anyway
                            pw.append(String.valueOf((int) Float.parseFloat(value)));
                        }
                    }
                }
            }
        }
        pw.append("}");
    }

    /*
     * Function generates h file
     */
    private static void generateHeader(int size) {
        try {
            final Path outputFilePath = Paths.get("resource/output/struct_lid.h");
            final Path templateFilePath = Paths.get("resource/input/templates/struct_lid.h");
            final Charset charset = StandardCharsets.UTF_8;
            String templateFileContent = new String(Files.readAllBytes(templateFilePath), charset);

            String outputFileContent = templateFileContent
                    .replaceAll("\\{@STRUCTLID_COUNT}", String.valueOf(size))
                    .replaceAll("\\{@VALIDITYBIT_CONFIGS_COUNT}",
                            String.valueOf(vehicleModelList.size()));

            Files.write(outputFilePath, outputFileContent.getBytes(charset));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*
     * Function init all array from json file
     */
    private static void initArray(ArrayList<Parameter> parameters, final List<String[]> signalMap) throws Exception {
        final List<String[]> vehicleConfig = readVehicleConfig();
        final File inputFolder = new File("resource/input/json");
        final File[] listofFiles = inputFolder.listFiles();
        int count_of_source = listofFiles.length;
        int index = 0;

        for (File file : listofFiles) {
            try {
                index++;
                Parameter parameter = parseJson(file.getPath(), vehicleConfig, signalMap);
                ArrayList<Parameter.CanSignal> canSignals = parameter.getCanSignals();
                Collections.sort(canSignals);

                if (parameter.getBaseArch() == null) {
                    System.err.println("Error on file1 " + file.getPath());
                    continue;
                }

                System.out.println("Parameter  LID = " + parameter.getLID());
                parameters.add(parameter);
            } catch (Exception e) {
                System.err.println("Error on file2 " + file.getPath());
                e.printStackTrace();
            }
        }
        if (count_of_source != index)
            throw new Exception("Count of files = " + count_of_source + "but it was " + index);
    }

    private static Parameter parseJson(String path, final List<String[]> vehicleConfig,
            final List<String[]> validitytBitSignalMap) {
        Parameter parameter = new Parameter();
        File file = new File(path);
        // JSON parser object to parse read file
        JSONParser jsonParser = new JSONParser();
        try (FileReader reader = new FileReader(file)) {
            // Read JSON file
            JSONObject jsonFile = (JSONObject) jsonParser.parse(reader);

            // get the name of the LID
            String LID = (String) jsonFile.get("LID");
            parameter.setLID(LID);

            // parse json-array that contains several jsonObjects if more than one priority given
            ArrayList<String> tfx_arr = readJsonArray(jsonFile, "Tfx");

            ArrayList<String> validity = new ArrayList<>();
            String invResult = null;
            for (int i = 0; i < validitytBitSignalMap.size(); ++i) {

                // check whether vehicleModelList is synchronized with the SignalMap.csv
                // the first element contains the required data
                if (i == 0) {
                    for (int y = 0; y < vehicleModelList.size(); ++y) {
                        if(!vehicleModelList.get(y).equals(validitytBitSignalMap.get(i)[3 + y])) {
                            System.out.println("ERROR: vehicleModelList is not synchronized with SignalMap.csv");
                            throw new IllegalArgumentException("vehicleModelList is not synchronized with SignalMap.csv");
                        }
                    }
                    continue;
                }

                if (validitytBitSignalMap.get(i)[0].equals(LID)) {
                    for (int y = 0; y < vehicleModelList.size(); ++y) {
                        if (!validitytBitSignalMap.get(i)[3 + y].isEmpty()) {
                            validity.add(validitytBitSignalMap.get(i)[3 + y]);
                        } else {
                            validity.add(null);
                        }
                    }

                    invResult = "" + validitytBitSignalMap.get(i)[1] + '.' + validitytBitSignalMap.get(i)[2];

                    System.out.println("INFO: ValiditytBit SignalMap found for (LID " + LID + ") " + validity + "    " + vehicleModelList.size());
                    break;
                }
            }
            if (invResult == null || invResult.isEmpty()) {
                for (int i = 0; i < vehicleModelList.size(); ++i) {
                    validity.add(null);
                }
            }

            // add dummy data that is stored out of SUPPORTED_VEHICLE_MODEL_COUNT constant.
            // This variable is required to properly process cases, when current VEH_MODEL
            // is not one for which a validityBit signal exists.
            validity.add(null);

            parameter.setValidity(validity);
            parameter.setInvResult(invResult);

            // process all CAN signals of the given LID
            for (String tfx_json : tfx_arr) 
            {
                Parameter.CanSignal canSignal = new Parameter.CanSignal();
                JSONObject tfx = (JSONObject) jsonParser.parse(tfx_json);

                int priority = ((Long) tfx.getOrDefault("priority", Integer.valueOf(0))).intValue();
                canSignal.setPriority(priority);

                ArrayList<String> signal = readJsonArray(tfx, "signal");
                ArrayList<String> message = readJsonArray(tfx, "message");
                ArrayList<String> channel = readJsonArray(tfx, "channel");

                if (LID.equals("Connected_Services_Presence"))
                {
                    for (int i = 0; i < signal.size(); i++)
                    {
                        if ("EC_AudTel4B EC18_Byte5".equals(signal.get(i)))
                        {
                            signal.set(i, "EC_AudTel4B");
                        }
                    }
                }

                if (signal.size() != message.size() && signal.size() != channel.size()) {
                    System.err.println("WARNING: Array sizes for messages and signals are different (LID " + LID + ")");
                }

                ArrayList<String> proxyName = new ArrayList<>();
                ArrayList<String> proxyType = new ArrayList<>();
                for (int i = 0, j = signal.size(), k = message.size(), l = channel.size(); i < j && i < k && i < l; ++i) {
                    /// INFO: Incorrect value bypass
                    if ("Proxi_Cfg".equals(message.get(i))) {
                        message.set(i, "Proxy");
                    }

                    if (!"Proxy".equals(message.get(i))) {
                        proxyName.add(null);
                        proxyType.add(null);
                        continue;
                    }

                    channel.set(i, "Proxy");

                    final String s = signal.get(i);
                    String[] vc = null;
                    String keyDescription = "";
                    for (String[] temp : vehicleConfig) {
                        // TODO: remove this conversion table usage when new OEM_Config is provided
                        if (sOEMConfigDiscrepancyTable.containsKey(temp[2])) {
                            keyDescription = sOEMConfigDiscrepancyTable.get(temp[2]).trim().toUpperCase();
                        } else {
                            keyDescription = temp[2].trim().toUpperCase();
                        }
                        /// INFO: To bypass typos in the data (trim & toUpperCase)
                        if (s.trim().toUpperCase().equals(keyDescription)) {
                            // if (s.equals(temp[2])) {
                            if (vc != null) {
                                System.err.println("WARNING: Duplicate descriptor found for signal[" + i + "]: " + s);
                            } else {
                                vc = temp;
                            }
                        }
                    }
                    if (vc == null) {
                        System.err.println("ERROR: PROXY not found for (LID " + LID + " ) signal[" + i + "]: " + s);
                        proxyName.add(null);
                        proxyType.add(null);
                        continue;
                    }
                    proxyName.add(vc[0]);
                    proxyType.add(vc[1]);
                    if (!vc[1].equals("Byte") && !vc[1].equals("Int")) {
                        System.err.println("WARNING: Unsupported type for PROXY: " + vc[0]);
                    }
                }
                canSignal.setSignal(signal);
                canSignal.setMessage(message);
                canSignal.setChannel(convertChannelNameAccordingToCaeApi(channel));

                // The following data will be overwritten by the data of the last can signal in the LID
                parameter.setLidTypeTfx(((String) tfx.get("type")).toLowerCase());
                parameter.setProxyName(proxyName);
                parameter.setProxyType(proxyType);
                parameter.setUnit(readJsonArray(tfx, "unit"));

                // In case if the LID, which is being processed, is one of the flexible  units,
                // change all changeFactor data to 1.0 in order to avoid conversion issues.
                // changeFactor will be determined in runtime.
                if (!sFlexibleUnitsList.contains(parameter.getLID())) {
                    parameter.setUnitChangeFactor(readJsonArray(tfx, "unitChangeFactor"));
                } else {
                    parameter.setUnitChangeFactor(sFlexibleChangeFactorReplacement);
                }

                parameter.setUnitChangeOffset(readJsonArray(tfx, "unitChangeOffset"));
                parameter.setBitChangeCount(readJsonArray(tfx, "bitChangeCount"));
                parameter.setBaseArch((String) tfx.get("baseArchitecture"));

                parameter.setBitChangeFromPN(readJsonArrayMixed(tfx, "bitChangeFromPN"));
                parameter.setFromPNto(readJsonArrayMixed(tfx, "fromPNto"));
                parameter.setBitChangeFromPN2(readJsonArrayMixed(tfx, "bitChangeFromPN2"));
                parameter.setFromPN2to(readJsonArrayMixed(tfx, "fromPN2to"));
                parameter.setBitChangeFromATL(readJsonArrayMixed(tfx, "bitChangeFromATL"));
                parameter.setFromATLto(readJsonArrayMixed(tfx, "fromATLto"));
                parameter.setBitChangeFromATLH(readJsonArrayMixed(tfx, "bitChangeFromATLH"));
                parameter.setFromATLHto(readJsonArrayMixed(tfx, "fromATLHto"));

                parameter.addCanSignal(canSignal);
            }

        } catch (ParseException | IOException e) {
            e.printStackTrace();
        }

        return parameter;
    }

    /**
     * In case of the necessity to convert channel name considering API 3.2 and later,
     * the channel name is changed according to the Sys.3 requirements
     * (5.1.1.1 TransferFunction by CAN Architecture [Gen4]
     * (2) How to get CAN channel name (CAEv3.2 or later))
     */
    private static ArrayList<String> convertChannelNameAccordingToCaeApi(ArrayList<String> inChannelArr) {
        if (CAN_CHANNEL_C.equals(inChannelArr.get(ARCHI_ATL))) {
            inChannelArr.set(ARCHI_ATL, CAN_CHANNEL_C1);
        }

        if (CAN_CHANNEL_BH.equals(inChannelArr.get(ARCHI_ATLH))) {
            inChannelArr.set(ARCHI_ATLH, CAN_CHANNEL_BH2);
        }

        return inChannelArr;
    }

    private static ArrayList<String> readJsonArrayMixed(JSONObject jsonFile, String readedArray) {
        ArrayList<String> list = new ArrayList<>();
        try {
            JSONArray array = (JSONArray) jsonFile.get(readedArray);
            if (array == null) {
                list.add(null);
                return list;
            }
            for (int i = 0; i < array.size(); i++) {
                String value = array.get(i).toString();
                list.add(value);
            }
        } catch (ClassCastException ex) {
            list.add(null);
        }
        return list;
    }

    private static ArrayList<String> readJsonArray(JSONObject jsonFile, String readedArray) {
        JSONArray array = (JSONArray) jsonFile.get(readedArray);
        ArrayList<String> list = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            String value = array.get(i).toString();
            if ("NA".equals(value)) {
                value = null;
            } //else if (value.contains("inv")) {
                //value = value.substring(0, value.indexOf(" "));
            //}

            list.add(value);
        }
        return list;
    }

    /*
     * This function is used to init permissions and validityBitValues arrays
     */
    private static void initValidityBitAndPermsArrays(ArrayList<Parameter> parameters, ArrayList<Perm> perms,
            ArrayList<ValidityBitValue> values) {
        for (Parameter parameter : parameters) {
            Perm perm = new Perm();
            perm.lid = "" + parameter.getLID();
            perms.add(perm);
            ValidityBitValue value = new ValidityBitValue();
            value.lid = "" + parameter.getLID();
            value.value = parameter.getInvResult();
            values.add(value);
        }
    }

    /*
     * Function generates constants for java and c++
     */
    private static void generateConsts(ArrayList<Parameter> parameters) {
        try {
            final String pathOut = "resource/output/CAEStatic.java";
            PrintWriter pw = new PrintWriter(pathOut);
            pw.append(copyright);
            pw.append("package com.mitsubishielectric.ahu.appservice.fcacarserviceinterface;\n\n");
            pw.append("public final class CAEStatic {\n");
            int startIndex = 0;
            for (Parameter parameter : parameters) {
                Perm perm = new Perm();
                perm.lid = "" + parameter.getLID();
                ValidityBitValue value = new ValidityBitValue();
                value.lid = "" + parameter.getLID();
                value.value = parameter.getInvResult();
                pw.append("    public static final int " + parameter.getLID() + " = " + startIndex++ + ";\n");
            }
            pw.append("}\n");
            pw.close();

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        try {
            final String pathOut = "resource/output/CAEStatic.h";
            PrintWriter pw = new PrintWriter(pathOut);
            pw.append(copyright);
            pw.append("#ifndef COM_FCA_AHU_LIB_FCACARLIB_CAESTATIC_\n");
            pw.append("#define COM_FCA_AHU_LIB_FCACARLIB_CAESTATIC_\n\n");

            pw.append("namespace com {\n");
            pw.append("namespace mitsubishielectric {\n");
            pw.append("namespace ahu {\n");
            pw.append("namespace fcacarlib {\n\n");

            pw.append("enum {\n");
            int startIndex = 0;
            for (Parameter parameter : parameters) {
                pw.append("    LID_" + parameter.getLID() + " = " + startIndex++ + ",\n");
            }
            pw.append("};\n\n");
            pw.append("}  // namespace fcacarlib\n");
            pw.append("}  // namespace ahu\n");
            pw.append("}  // namespace mitsubishielectric\n");
            pw.append("}  // namespace com\n\n");

            pw.append("#endif /*COM_FCA_AHU_LIB_COMMONAPPENABLERINTERFACE_CARSERVICE_CAESTATIC_*/\n");
            pw.close();

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }
}

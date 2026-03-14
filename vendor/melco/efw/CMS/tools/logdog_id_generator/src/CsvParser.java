import static java.lang.Integer.toHexString;

import static generator.Constants.CLASS_ID;
import static generator.Constants.COMMA;
import static generator.Constants.COMMA_DESC_SUBSTITUTE;
import static generator.Constants.LEFT_BRACKET;
import static generator.Constants.LOG_DOG_START_POINT;
import static generator.Constants.RIGHT_BRACKET;
import static generator.Constants.SPACE;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import descriptors.ClassDescriptor;
import descriptors.Descriptor;
import descriptors.EnumDescriptor;
import descriptors.EnumValueDescriptor;
import descriptors.MethodDescriptor;
import descriptors.ParameterDescriptor;
import generator.Constants;

public class CsvParser {

    public static final int PARAMETER_NAME_INDEX = 1;
    public static final int PARAMETER_TYPE_INDEX = 0;
    public static final String HEX_TYPE_ID_PREFIX = "0x";
    public static final String NEW_LINE = "\n";

    private final List<ClassDescriptor> mClassDescriptors = new ArrayList<>();
    private final List<EnumDescriptor> mEnumDescriptors = new ArrayList<>();

    public List<ClassDescriptor> getClassDescriptors() {
        return mClassDescriptors;
    }

    public List<EnumDescriptor> getEnumDescriptors() {
        return mEnumDescriptors;
    }

    public void parseCvs(String logDogCsv) {
        mClassDescriptors.clear();
        mEnumDescriptors.clear();

        File csvFile = new File(logDogCsv);
        if (csvFile.exists()) {
            try {
                String csvFileContent = readClassDescriptors(csvFile);
                parse(csvFileContent);
            } catch (FileNotFoundException e) {
                System.err.println("File not found: " + csvFile.getName());
                e.printStackTrace();
            }
        }
    }

    private String readClassDescriptors(File csvFile) throws FileNotFoundException {
        BufferedReader bufferedReader = new BufferedReader(new FileReader(csvFile));

        String fileContent = bufferedReader.lines().collect(Collectors.joining(NEW_LINE));

        // drop csv suffix
        int suffixStart = fileContent.lastIndexOf(NEW_LINE + "2000,Call callback,5,0");
        if (suffixStart != -1) {
            fileContent = fileContent.substring(0, suffixStart);
        }

        // drop csv prefix
        int classIdPartition = fileContent.indexOf(CLASS_ID);
        if (classIdPartition != -1) {
            String firstTypeId = HEX_TYPE_ID_PREFIX + toHexString(LOG_DOG_START_POINT + 1);
            int typesPartition = fileContent.indexOf(firstTypeId, classIdPartition);
            if (typesPartition != -1) {
                fileContent = fileContent.substring(typesPartition);
            }
        }
        return fileContent;
    }

    private void parse(String content) {
        if (content != null && content.startsWith(HEX_TYPE_ID_PREFIX)) {
            String[] split = content.split(HEX_TYPE_ID_PREFIX);
            for (String csvClassDescriptor : split) {
                Descriptor descriptor = parseTypeDescriptor(csvClassDescriptor);
                if (descriptor instanceof ClassDescriptor) {
                    mClassDescriptors.add((ClassDescriptor) descriptor);
                } else if (descriptor instanceof EnumDescriptor) {
                    mEnumDescriptors.add((EnumDescriptor) descriptor);
                }
            }
        }
    }

    private Descriptor parseTypeDescriptor(String csvType) {
        // <class_id>,<class_name>,<members_amount,<xxx>
        // <memberDescriptor>
        // ...
        // <memberDescriptor>

        Descriptor result = null;

        int classNameStart = csvType.indexOf(COMMA) + 1;
        int classNameEndComma = csvType.indexOf(COMMA, classNameStart);
        if (classNameStart < csvType.length() && classNameEndComma < csvType.length()) {

            String className = csvType.substring(classNameStart, classNameEndComma);

            Function<String, Descriptor> memberParser;

            if (className.endsWith(Constants.METHOD)) {
                className = className.substring(0, className.length() - Constants.METHOD.length());

                result = new ClassDescriptor(className);
                memberParser = (memberValue) -> parseMethodDescriptor(memberValue);
            } else {
                result = new EnumDescriptor(className);
                memberParser = (memberValue) -> parseEnumValue(memberValue);
            }

            int membersStart = csvType.indexOf("\n") + 1;
            if (membersStart < csvType.length()) {

                String[] members = csvType
                        .substring(membersStart)
                        .split("\n");

                for (String methodDescriptor : members) {
                    Descriptor md = memberParser.apply(methodDescriptor);
                    if (md != null) {
                        result.addChild(md);
                    }
                }
            }
        }

        return result;
    }

    private EnumValueDescriptor parseEnumValue(String enumDescriptor) {
        //<value_id>,<value_name>
        EnumValueDescriptor result = null;
        int enumNameStart = enumDescriptor.indexOf(",") + 1;
        if (enumNameStart < enumDescriptor.length()) {
            result = new EnumValueDescriptor(enumDescriptor.substring(enumNameStart));
        }
        return result;
    }

    private MethodDescriptor parseMethodDescriptor(String methodDescriptor) {
        //<method_id>,<method_name>(<method_parameter>...)
        MethodDescriptor result = null;
        int methodNameStart = methodDescriptor.indexOf(COMMA) + 1;
        if (methodNameStart < methodDescriptor.length()) {
            int methodNameEnd = methodDescriptor.indexOf(LEFT_BRACKET, methodNameStart + 1);
            if (methodNameEnd != -1 && methodNameEnd < methodDescriptor.length()) {
                String substring = methodDescriptor.substring(methodNameStart, methodNameEnd);
                result = new MethodDescriptor(substring);
                int methodParametersStart = methodNameEnd + 1;
                if (methodParametersStart < methodDescriptor.length()) {
                    int methodParametersEnd = methodDescriptor
                            .indexOf(RIGHT_BRACKET, methodParametersStart + 1);

                    String parameters = (methodParametersEnd != -1
                            && methodParametersEnd < methodDescriptor.length())
                            ? methodDescriptor.substring(methodParametersStart, methodParametersEnd)
                            : "";

                    if (!parameters.isEmpty()) {
                        for (String parameter : parameters.split(COMMA_DESC_SUBSTITUTE + SPACE)) {
                            ParameterDescriptor pd = parseParameterDescriptor(parameter.trim());
                            if (pd != null) {
                                result.addChild(pd);
                            }
                        }
                    }
                }
            }
        }
        return result;
    }

    private ParameterDescriptor parseParameterDescriptor(String parameter) {
        ParameterDescriptor result = null;
        String[] parameterParts = parameter.replace(COMMA_DESC_SUBSTITUTE, COMMA).split(SPACE);
        if (parameterParts.length == 2) {
            boolean canCreateParameter = true;
            for (int i = 0; i < 2; i++) {
                if (parameterParts[i].isEmpty()) {
                    canCreateParameter = false;
                    break;
                }
            }
            if (canCreateParameter) {
                result = new ParameterDescriptor(parameterParts[PARAMETER_NAME_INDEX],
                        parameterParts[PARAMETER_TYPE_INDEX]);
            }
        }
        return result;
    }
}

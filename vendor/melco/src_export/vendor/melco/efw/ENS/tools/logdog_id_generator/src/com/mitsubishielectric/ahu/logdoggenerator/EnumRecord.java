package com.mitsubishielectric.ahu.logdoggenerator;

import static generator.Constants.COMMA;
import static generator.Constants.DELIMITER;
import static generator.Constants.LEFT_BRACKET;
import static generator.Constants.PARAMETER_CLASS_NAME;
import static generator.Constants.RIGHT_BRACKET;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.EnumConstantDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.SimpleName;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class EnumRecord {

    private static final int PARAMETER_AS_STRING_LENGTH = 3;
    /** Name as enum value name */
    private String mName;
    /** Method prototype */
    private String mComment;
    /** Suffix for methods duplication */
    private String mSuffix = "";
    /** Generated enum value arguments. They are LogParameter[] definitions */
    private NodeList<Expression> mArguments = new NodeList<>();
    /** Record parameters are Arguments in structure representation */
    private List<RecordParameter> mRecordParameters = new ArrayList<>();

    /**
     * Constructor for created from the sources case
     *
     * @param method java parsed class method
     */
    public EnumRecord(MethodDeclaration method) {

        if (method == null) {
            throw new IllegalArgumentException(
                    getClass().getName() + " constructor with null parameter gained");
        }

        mName = getElementInUpperSnakeCase(method.getNameAsString());

        StringBuilder cmt = new StringBuilder(method.getNameAsString());
        cmt.append(LEFT_BRACKET);
        for (com.github.javaparser.ast.body.Parameter p : method.getParameters()) {
            cmt.append(p.getType().asString()).append(" ").append(p.getNameAsString()).append("  ");
        }
        mComment = cmt.toString().trim().replaceAll("  ", ", ").concat(RIGHT_BRACKET);

        StringBuilder sfx = new StringBuilder();
        sfx.append("__");
        if (!method.getParameters().isEmpty()) {
            for (com.github.javaparser.ast.body.Parameter p : method.getParameters()) {
                String type = p.getType().asString().toUpperCase().replaceAll(">", "Z");

                sfx.append(type.charAt(0))
                        .append(type.charAt(type.length() - 1))
                        .append(type.length());
            }
        }
        mSuffix = sfx.toString();

        setRecordParameters(method);
    }

    /**
     * Constructor for stored in enum value
     *
     * @param value enum constant
     */
    public EnumRecord(EnumConstantDeclaration value) {
        if (value == null) {
            throw new IllegalArgumentException(
                    getClass().getName() + " constructor with null parameter gained");
        }

        mName = value.getNameAsString();
        mComment =
                value.getComment()
                        .toString()
                        .replaceAll("Optional\\[/\\*", "")
                        .replaceAll("\\*/\n]", "");

        mArguments.addAll(value.getArguments());
        value.getArguments()
                .forEach(a -> mRecordParameters.addAll(convertArgumentsToParameterList(a)));
    }

    public String toCSVRecord(int shift) {
        StringBuilder csv = new StringBuilder();

        if (!mRecordParameters.isEmpty()) {
            csv.append("0x")
                    .append(Integer.toHexString(shift))
                    .append(COMMA)
                    .append(getComment().replaceAll(",", ";"))
                    .append(COMMA)
                    .append(mRecordParameters.size())
                    .append(COMMA)
                    .append("0")
                    .append("\n");

            for (RecordParameter p : mRecordParameters) {
                csv.append(p.getSize())
                        .append(COMMA)
                        .append(p.getName())
                        .append(COMMA)
                        .append(p.getType())
                        .append(COMMA)
                        .append(1)
                        .append("\n");
            }
        } else {
            csv.append("0x")
                    .append(Integer.toHexString(shift))
                    .append(COMMA)
                    .append(getComment().replaceAll(",", ";"))
                    .append(COMMA)
                    .append(1)
                    .append(COMMA)
                    .append("0")
                    .append("\n");
            csv.append("128")
                    .append(COMMA)
                    .append(COMMA)
                    .append("7")
                    .append(COMMA)
                    .append("1")
                    .append("\n");
        }
        csv.append("0x")
                .append(Integer.toHexString(shift + 1))
                .append(COMMA)
                .append(getComment().replaceAll(",", ";"))
                .append(COMMA)
                .append(2)
                .append(COMMA)
                .append("0")
                .append("\n");
        for (int i = 0; i < 2; i++) {
            csv.append("128")
                    .append(COMMA)
                    .append(COMMA)
                    .append("7")
                    .append(COMMA)
                    .append("1")
                    .append("\n");
        }

        return csv.toString();
    }

    /** Extend name with suffix to prevent collisions */
    public void applySuffix() {
        mName += mSuffix;
    }

    public boolean equal(EnumRecord record) {
        return mComment.equals(record.getComment());
    }

    public String getName() {
        return mName;
    }

    public String getComment() {
        return mComment;
    }

    public String getSuffix() {
        return mSuffix;
    }

    public EnumConstantDeclaration toEnumConstantDeclaration() {
        EnumConstantDeclaration rz = new EnumConstantDeclaration();
        rz.setName(new SimpleName(mName)).setBlockComment(mComment);
        if (!mArguments.isEmpty()) {
            mArguments.forEach(a -> rz.addArgument(a.toString()));
        }
        return rz;
    }

    public List<RecordParameter> getRecordParameters() {
        return Collections.unmodifiableList(mRecordParameters);
    }

    public void updateArgumentsAndParameters(EnumRecord record) {

        if (mArguments.isEmpty()) {
            mArguments.addAll(record.mArguments);
            mRecordParameters.clear();
            mArguments.forEach(a -> mRecordParameters.addAll(convertArgumentsToParameterList(a)));
        }
    }

    /**
     * Convert method name in CamelCase style to upper SnakeCase
     *
     * <p>For example method name is doSomething. It's will be converted to DO_SOMETHING
     *
     * @param methodName - method for converting
     * @return converted methodName.
     */
    private String getElementInUpperSnakeCase(String methodName) {
        StringBuilder methodNameBuilder = new StringBuilder(methodName);
        for (int i = 1; i < methodNameBuilder.length(); ++i) {
            if (Utils.isUpperCase(methodNameBuilder, i)) {
                methodNameBuilder.insert(i, DELIMITER);
                ++i;
            }
        }

        return methodNameBuilder.toString().toUpperCase();
    }

    private void setRecordParameters(MethodDeclaration method) {
        Expression ex = makeEnumArgument(method);
        if (ex != null) mArguments.add(ex);

        mRecordParameters.addAll(makeRecordParameters(method));
    }

    private Expression makeEnumArgument(MethodDeclaration method) {
        StringBuilder ex = new StringBuilder();
        if (!method.getParameters().isEmpty()) {
            ex.append("new ").append(PARAMETER_CLASS_NAME).append("[] ").append("{ ");
            for (Parameter p : method.getParameters()) {
                ex.append("new ")
                        .append(PARAMETER_CLASS_NAME)
                        .append("(")
                        .append("\"")
                        .append(p.getNameAsString())
                        .append("\"")
                        .append(",")
                        .append(getTypeCode(p.getType().asString()))
                        .append(",")
                        .append(getDefaultTypeSize(p.getType().asString()))
                        .append(")")
                        .append(",");
            }
            ex.replace(ex.length() - 1, ex.length(), " }");
        }
        return ex.toString().isEmpty() ? null : JavaParser.parseExpression(ex.toString());
    }

    private List<RecordParameter> makeRecordParameters(MethodDeclaration method) {
        List<RecordParameter> rz = new ArrayList<>();
        method.getParameters()
                .forEach(
                        p ->
                                rz.add(
                                        new RecordParameter(
                                                p.getNameAsString(),
                                                getTypeCode(p.getType().asString()),
                                                getDefaultTypeSize(p.getType().asString()))));
        return rz;
    }

    private List<RecordParameter> convertArgumentsToParameterList(Expression initializer) {
        List<RecordParameter> rz = new ArrayList<>();
        String in =
                initializer
                        .toString()
                        .replaceAll("new " + PARAMETER_CLASS_NAME + "\\[] \\{ ", "")
                        .replaceAll("}", "")
                        .replaceAll("\\), ", "\\)")
                        .trim();
        List<String> list = Arrays.asList(in.split("new " + PARAMETER_CLASS_NAME));

        for (String parameterAsText : list) {

            if (parameterAsText.isEmpty()) continue;

            String[] parameter =
                    parameterAsText
                            .replaceAll("\\(", "")
                            .replaceAll("\\)", "")
                            .replaceAll("\"", "")
                            .replaceAll(" ", "")
                            .trim()
                            .split(",");

            if (parameter.length != PARAMETER_AS_STRING_LENGTH) {
                mRecordParameters.clear();
                throw new InvalidParameterException("parameter elements not equal 3");
            }

            int type = Integer.parseInt(parameter[1]);
            if (typeAsString(type).equals("unknown")) {
                mRecordParameters.clear();
                throw new InvalidParameterException("parameter type value is unknown");
            }

            rz.add(new RecordParameter(parameter[0], type, Integer.parseInt(parameter[2])));
        }
        return rz;
    }

    private String typeAsString(int type) {
        String typeAsText;
        switch (type) {
            case 1:
            case 3:
            case 5:
                typeAsText = "int";
                break;
            case 7:
                typeAsText = "String";
                break;
            case 8:
                typeAsText = "float";
                break;
            default:
                typeAsText = "unknown";
        }
        return typeAsText;
    }

    private int getTypeCode(String type) {
        int result;
        switch (type) {
            case "int":
                result = 3;
                break;
            case "float":
                result = 8;
                break;
            default:
                result = 7;
        }
        return result;
    }

    private int getDefaultTypeSize(String type) {
        int result;
        switch (type) {
            case "int":
            case "float":
                result = 4;
                break;
            case "IConnectionManagementServiceCallback":
            case "IConnectionManagementServiceListener":
            case "Context":
            case "ConnectionManagementService":
            case "Entity":
            case "ExtNetworkServiceBinder":
            case "ExtNetworkService":
            case "ExtNetworkController":
            case "IExtNetworkControllerBinder":
            case "List<ParcelUuid>":
            case "IResultCallback":
            case "IEntityController":
            case "ExtNetworkControllerManager":
            case "PluginCallback":
            case "IReader":
            case "IBinder":
                result = 8;
                break;
            case "boolean":
                result = 5;
                break;
            case "ChangeAvailableEvent":
                result = 20;
                break;
            case "ResultCode":
                result = 32;
                break;
            case "ParcelUuid":
                result = 36;
                break;
            case "LinkAddress":
            case "Intent":
                result = 50;
                break;
            default:
                result = 128;
        }
        return result;
    }
}

package com.mitsubishielectric.ahu.logdoggenerator;

import static com.github.javaparser.JavaParser.parseClassOrInterfaceType;
import static com.github.javaparser.JavaParser.parseExpression;
import static com.github.javaparser.JavaParser.parseType;
import static generator.Constants.ENUM_CONSTRUCTOR_BODY;
import static generator.Constants.ENUM_DEFAULT_CONSTRUCTOR_BODY;
import static generator.Constants.GET_PARAMETERS;
import static generator.Constants.GET_PARAMETERS_BODY;
import static generator.Constants.GET_SHIFT;
import static generator.Constants.GET_SHIFT_BODY;
import static generator.Constants.LOGDOG_EV_ENUM_INTERFACE;
import static generator.Constants.M_PARAMETERS;
import static generator.Constants.M_SHIFT;
import static generator.Constants.PARAMETER_CLASS_NAME;

import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.SimpleName;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class EnumClass {
    private List<EnumRecord> mRecords = new CopyOnWriteArrayList<>();

    private int mShift = -1;

    private String mName;

    public EnumClass(EnumDeclaration enumDeclaration) {
        enumDeclaration.getEntries().forEach(e -> mRecords.add(new EnumRecord(e)));
        mShift = Utils.findInt(enumDeclaration, M_SHIFT);
        mName = enumDeclaration.getNameAsString();
    }

    public EnumClass(ClassOrInterfaceDeclaration classDeclaration) {
        classDeclaration.getMethods().forEach(m -> mRecords.add(new EnumRecord(m)));
        removeMethodNameDuplications();
        mName = classDeclaration.getNameAsString();
    }

    public void setShift(int shift) {
        mShift = shift;
    }

    public int getShift() {
        return mShift;
    }

    public String getName() {
        return mName;
    }

    public boolean equal(EnumClass ec) {
        return mName.equals(ec.getName());
    }

    public void addNonExistedRecordsFromList(List<EnumRecord> list) {
        for (EnumRecord rec : list) {
            if (mRecords.stream().noneMatch(r -> r.equal(rec))) {
                mRecords.add(rec);
            }
        }
    }

    public void updateExisedRecordsArguments(List<EnumRecord> list) {
        for (EnumRecord rec : list) {
            mRecords.stream()
                    .filter(rec::equal)
                    .findFirst()
                    .ifPresent(i -> i.updateArgumentsAndParameters(rec));
        }
    }

    public List<EnumRecord> getRecordsList() {
        return Collections.unmodifiableList(mRecords);
    }

    public boolean checkAvaliableName(String name) {
        return mRecords.stream().noneMatch(r -> r.getName().equals(name));
    }

    private void removeMethodNameDuplications() {
        for (EnumRecord r : mRecords) {
            List<EnumRecord> sameNameMethods =
                    mRecords.stream()
                            .filter(rec -> rec.getName().equals(r.getName()))
                            .collect(Collectors.toList());

            int sz = sameNameMethods.size();
            if (sz > 1) {
                for (int i = 1; i < sameNameMethods.size(); i++) {
                    sameNameMethods.get(i).applySuffix();
                }
            }
        }
    }

    public EnumDeclaration toEnumDeclaration() {
        EnumDeclaration rz = new EnumDeclaration();
        rz.setLineComment(mName + " methods");
        rz.setName(new SimpleName(mName));
        rz.setPublic(true);
        rz.addFieldWithInitializer(
                        parseType(Integer.TYPE.getCanonicalName()),
                        M_SHIFT,
                        parseExpression(Integer.toString(mShift)),
                        Modifier.FINAL)
                .setPrivate(true);

        rz.addField(PARAMETER_CLASS_NAME + "[]", M_PARAMETERS, Modifier.PRIVATE);
        rz.addMethod(GET_SHIFT)
                .setPublic(true)
                .setType(int.class)
                .setBody(new BlockStmt().addStatement(GET_SHIFT_BODY));
        rz.addMethod(GET_PARAMETERS)
                .setPublic(true)
                .setType(PARAMETER_CLASS_NAME + "[]")
                .setBody(new BlockStmt().addStatement(GET_PARAMETERS_BODY));
        rz.addConstructor()
                .setName(mName)
                .setBody(new BlockStmt().addStatement(ENUM_CONSTRUCTOR_BODY))
                .addParameter(
                        new Parameter().setType(PARAMETER_CLASS_NAME + "[]").setName("value"));
        rz.addConstructor()
                .setName(mName)
                .setBody(new BlockStmt().addStatement(ENUM_DEFAULT_CONSTRUCTOR_BODY));

        NodeList<ClassOrInterfaceType> iType = new NodeList<>();
        iType.add(parseClassOrInterfaceType(LOGDOG_EV_ENUM_INTERFACE));
        rz.setImplementedTypes(iType);

        mRecords.forEach(r -> rz.addEntry(r.toEnumConstantDeclaration()));
        return rz;
    }
}

package com.mitsubishielectric.ahu.logdoggenerator;

import static com.github.javaparser.JavaParser.parseExpression;
import static com.github.javaparser.JavaParser.parseType;
import static generator.Constants.FILE_CAPRTION_COMMENT;
import static generator.Constants.GENERATED_CLASS_NAME;
import static generator.Constants.GET_PARAMETERS;
import static generator.Constants.GET_SHIFT;
import static generator.Constants.ID_RANGE_FOR_CLASS;
import static generator.Constants.LOGDOG_EV_ENUM_INTERFACE;
import static generator.Constants.ORDINAL;
import static generator.Constants.PACKAGE_NAME;
import static generator.Constants.PARAMETER_CLASS_NAME;
import static generator.Constants.RECORDS;
import static generator.Constants.VAR_RECORDS_VAL;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.stmt.BlockStmt;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ClassContainer {
    private List<EnumClass> mEnums = new CopyOnWriteArrayList<>();
    private final int mRecordsPerItem = VAR_RECORDS_VAL;

    public void addGeneratedEnums(CompilationUnit unit) {
        if (unit == null) {
            throw new IllegalArgumentException(
                    getClass().getName() + " constructor with null parameter gained");
        }
        unit.findAll(ClassOrInterfaceDeclaration.class).stream()
                .filter(cl -> !cl.getMethods().isEmpty() && !cl.isInterface())
                .filter(cl -> !cl.getNameAsString().equals(PARAMETER_CLASS_NAME))
                .forEach(cl -> mEnums.add(new EnumClass(cl)));
    }

    public void addStoredEnums(CompilationUnit unit) {
        if (unit == null) {
            throw new IllegalArgumentException(
                    getClass().getName() + " constructor with null parameter gained");
        }

        unit.findAll(EnumDeclaration.class).forEach(ed -> mEnums.add(new EnumClass(ed)));
    }

    public int getBaseShift() {
        return 1 + (mEnums.size() * ID_RANGE_FOR_CLASS * mRecordsPerItem);
    }

    public int getRecordsPerItem() {
        return mRecordsPerItem;
    }

    public List<EnumClass> getEnums() {
        return Collections.unmodifiableList(mEnums);
    }

    public void updateWithContainer(ClassContainer generated) {
        for (EnumClass ec : mEnums) {
            generated.getEnums().stream()
                    .filter(e -> e.equal(ec))
                    .findFirst()
                    .ifPresent(
                            g -> {
                                ec.addNonExistedRecordsFromList(g.getRecordsList());
                                ec.updateExisedRecordsArguments(g.getRecordsList());
                            });
        }

        for (EnumClass gen : generated.getEnums()) {
            if (mEnums.stream().noneMatch(en -> en.equal(gen))) {
                gen.setShift(getBaseShift());
                mEnums.add(gen);
            }
        }
    }

    public CompilationUnit toCompilationUnit() {
        CompilationUnit unit = new CompilationUnit();
        ClassOrInterfaceDeclaration rz = unit.addClass(GENERATED_CLASS_NAME);
        rz.setPublic(true);
        rz.addFieldWithInitializer(
                        parseType(Integer.TYPE.getCanonicalName()),
                        RECORDS,
                        parseExpression(Integer.toString(mRecordsPerItem)),
                        Modifier.FINAL)
                .setPublic(true)
                .setStatic(true);

        mEnums.forEach(e -> rz.addMember(e.toEnumDeclaration().setPublic(true)));

        return unit;
    }

    public void writeJavaFile(String filePath) {
        CompilationUnit unit = toCompilationUnit();

        unit.setPackageDeclaration(PACKAGE_NAME);
        String javaFileContent = unit.toString().replaceAll(", /\\*", ",\n        /\\*");

        Utils.writeToFile(filePath, "");
        Utils.writeToFile(filePath, FILE_CAPRTION_COMMENT + javaFileContent);
    }

    public void writeInterfaceFile(String filePath) {
        CompilationUnit unit = new CompilationUnit();

        unit.setPackageDeclaration(PACKAGE_NAME);
        ClassOrInterfaceDeclaration interfaceDeclaration =
                unit.addInterface(LOGDOG_EV_ENUM_INTERFACE).setPublic(true);

        interfaceDeclaration.addMethod(GET_SHIFT).setType(int.class).setBody(null);
        interfaceDeclaration
                .addMethod(GET_PARAMETERS)
                .setType(PARAMETER_CLASS_NAME + "[]")
                .setBody(null);
        interfaceDeclaration.addMethod(ORDINAL).setType(int.class).setBody(null);

        Utils.writeToFile(filePath, "");
        Utils.writeToFile(filePath, FILE_CAPRTION_COMMENT + unit.toString());
    }

    public void writeLogParameterClass(String filePath) {
        CompilationUnit unit = new CompilationUnit();

        unit.setPackageDeclaration(PACKAGE_NAME);
        ClassOrInterfaceDeclaration classDeclaration =
                unit.addClass(PARAMETER_CLASS_NAME).setPublic(true);
        NodeList<Parameter> params = new NodeList<>();
        params.add(new Parameter().setType("String").setName("name"));
        params.add(new Parameter().setType("int").setName("type"));
        params.add(new Parameter().setType("int").setName("size"));

        classDeclaration
                .addConstructor()
                .setParameters(params)
                .setBody(
                        new BlockStmt()
                                .addStatement("mName = name;")
                                .addStatement("mType = type;")
                                .addStatement("mSize = size;"));
        classDeclaration.addField("String", "mName", Modifier.PRIVATE);
        classDeclaration.addField("int", "mType", Modifier.PRIVATE);
        classDeclaration.addField("int", "mSize", Modifier.PRIVATE);

        classDeclaration
                .addMethod("getName")
                .setType("String")
                .setPublic(true)
                .setBody(new BlockStmt().addStatement("return mName;"));

        classDeclaration
                .addMethod("getType")
                .setType("int")
                .setPublic(true)
                .setBody(new BlockStmt().addStatement("return mType;"));

        classDeclaration
                .addMethod("getSize")
                .setType("int")
                .setPublic(true)
                .setBody(new BlockStmt().addStatement("return mSize;"));

        Utils.writeToFile(filePath, "");
        Utils.writeToFile(filePath, FILE_CAPRTION_COMMENT + unit.toString());
    }

    public void writeCSVFile(String filePath) {
        StringBuilder csv = new StringBuilder();
        int maxRecordsPerMethod = getRecordsPerItem();
        getEnums()
                .forEach(
                        en -> {
                            int sh = en.getShift();
                            for (EnumRecord r : en.getRecordsList()) {
                                csv.append(r.toCSVRecord(sh));
                                sh += maxRecordsPerMethod;
                            }
                        });

        Utils.writeToFile(filePath, "");
        Utils.writeToFile(filePath, csv.toString());
    }
}

package com.mitsubishielectric.ahu.logdoggenerator;

import static generator.Constants.ID_RANGE_FOR_CLASS;
import static generator.Constants.PACKAGE_NAME;
import static generator.Constants.PARAMETER_CLASS_NAME;
import static generator.Constants.VAR_RECORDS_VAL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.stmt.BlockStmt;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ClassContainerTest extends GeneralGeneratorTest {

    private CompilationUnit mUnit;
    private File mFile;
    private static final String GENERATED_JAVA_FILENAME = "LogDogEvEnums.java";
    private static final String GENERATED_INTERFACE_FILENAME = "LogDogEvEnumInterface.java";

    private ClassContainer generatedTree;

    @Test
    void testClassContainerConstructor() {
        ClassContainer test = new ClassContainer();
        assertNotNull(test);
    }

    @Test
    void testInvalidGeneratedEnums() {
        ClassContainer test = new ClassContainer();
        assertThrows(IllegalArgumentException.class, () -> test.addGeneratedEnums(null));
    }

    @Test
    void testInvaldStoredEnums() {
        ClassContainer test = new ClassContainer();
        assertThrows(IllegalArgumentException.class, () -> test.addStoredEnums(null));
    }

    @Test
    void testGeneratedEnums() {
        makeUnit();

        ClassContainer test = new ClassContainer();
        test.addGeneratedEnums(mUnit);

        List<EnumClass> list = test.getEnums();
        assertEquals(1, list.size());
    }

    @Test
    void testStoredEnum() {
        makeGeneratedFileFromSourceExample();

        ClassContainer test = new ClassContainer();
        File storedFile = new File(TEST_FILES_DEPENDENT_PATH + GENERATED_JAVA_FILENAME);

        test.addStoredEnums(getCompilationUnit(storedFile));

        removeGenerated();

        assertEquals(1, test.getEnums().size());
    }

    @Test
    void testAppendNewMethods() {
        makeGeneratedFileFromSourceExample();

        ClassContainer test = new ClassContainer();
        File storedFile = new File(TEST_FILES_DEPENDENT_PATH + GENERATED_JAVA_FILENAME);

        test.addStoredEnums(getCompilationUnit(storedFile));

        removeGenerated();

        assertEquals(1, test.getEnums().size());
        List<EnumRecord> recordsWasStored = test.getEnums().get(0).getRecordsList();
        assertEquals(4, recordsWasStored.size());

        addNewMethodsToUnit();
        ClassContainer updated = new ClassContainer();
        updated.addGeneratedEnums(mUnit);

        test.updateWithContainer(updated);

        assertEquals(1, test.getEnums().size());
        List<EnumRecord> records = test.getEnums().get(0).getRecordsList();
        assertEquals(6, records.size());

        for (EnumRecord unique : records) {
            System.out.print(
                    unique.getName()
                            + "\t\t"
                            + unique.getComment()
                            + "\t\t"
                            + unique.getSuffix()
                            + "\n");
            long matches = records.stream().filter(rec -> rec.equal(unique)).count();
            assertEquals(1, matches);
        }

        int i = 0;
        for (EnumRecord unique : recordsWasStored) {
            assertTrue(records.get(i++).equal(unique));
        }
    }

    @Test
    void testCheckIfWrittenIsEqual() {
        makeGeneratedFileFromSourceExample();
        ClassContainer container = new ClassContainer();

        container.addStoredEnums(
                getCompilationUnit(new File(TEST_FILES_DEPENDENT_PATH + GENERATED_JAVA_FILENAME)));

        removeGenerated();

        assertEquals(generatedTree.getEnums().size(), container.getEnums().size());

        generatedTree
                .getEnums()
                .forEach(
                        e ->
                                container.getEnums().stream()
                                        .filter(e::equal)
                                        .findFirst()
                                        .ifPresent(
                                                en -> {
                                                    int i = 0;
                                                    for (EnumRecord r : e.getRecordsList()) {
                                                        assertTrue(
                                                                en.getRecordsList()
                                                                        .get(i++)
                                                                        .equal(r));
                                                    }
                                                }));
    }

    @Test
    void testEnumIndex() {
        makeGeneratedFileFromSourceExample();
        ClassContainer storedValues = new ClassContainer();

        storedValues.addStoredEnums(
                getCompilationUnit(new File(TEST_FILES_DEPENDENT_PATH + GENERATED_JAVA_FILENAME)));

        removeGenerated();

        addNewMethodsToUnit();
        ClassContainer updated = new ClassContainer();
        updated.addGeneratedEnums(mUnit);
        updated.addGeneratedEnums(
                getCompilationUnit(
                        new File(TEST_FILES_DEPENDENT_PATH + "AnotherSourceExample.java")));

        storedValues.updateWithContainer(updated);

        List<EnumClass> list = storedValues.getEnums();
        int j = 1;
        for (EnumClass ec : list) {
            assertEquals(j, ec.getShift());
            j += ID_RANGE_FOR_CLASS * VAR_RECORDS_VAL;
        }
    }

    private void makeUnit() {
        mFile = new File(TEST_FILES_DEPENDENT_PATH + "SourceExample.java");
        mUnit = getCompilationUnit(mFile);
    }

    private void makeGeneratedFileFromSourceExample() {
        makeUnit();

        JavaReader jr = new JavaReader();
        List<File> files = new ArrayList<>();
        files.add(mFile);

        generatedTree = jr.makeGeneratedTree(files);
        ClassContainer storedTree = new ClassContainer();
        storedTree.updateWithContainer(generatedTree);

        storedTree.writeJavaFile(TEST_FILES_DEPENDENT_PATH + GENERATED_JAVA_FILENAME);
        storedTree.writeInterfaceFile(TEST_FILES_DEPENDENT_PATH + GENERATED_INTERFACE_FILENAME);
    }

    private void removeGenerated() {
        try {
            Files.delete(Paths.get(TEST_FILES_DEPENDENT_PATH + GENERATED_JAVA_FILENAME));
            Files.delete(Paths.get(TEST_FILES_DEPENDENT_PATH + GENERATED_INTERFACE_FILENAME));
        } catch (IOException ex) {
            System.out.print(ex.getMessage());
        }
    }

    private void addNewMethodsToUnit() {
        NodeList<Parameter> p0 = new NodeList<>();
        NodeList<Parameter> p1 = new NodeList<>();

        mUnit.findFirst(ClassOrInterfaceDeclaration.class)
                .ifPresent(
                        cl -> {
                            p0.add(new Parameter().setName("name").setType(String.class));
                            cl.addMethod("getString")
                                    .setPublic(true)
                                    .setType(String.class)
                                    .setParameters(p0)
                                    .setBody(new BlockStmt().addStatement("return \"  \";"));

                            p1.add(new Parameter().setName("id").setType(int.class));
                            cl.addMethod("getString")
                                    .setPublic(true)
                                    .setType(String.class)
                                    .setParameters(p1)
                                    .setBody(new BlockStmt().addStatement("return \"  \";"));
                        });
    }

    @Test
    void testRecordsPerItem() {
        ClassContainer updated = new ClassContainer();
        assertEquals(VAR_RECORDS_VAL, updated.getRecordsPerItem());
    }

    @Test
    void testCreateGeneratedSupportFiles() {
        ClassContainer test = new ClassContainer();
        test.writeLogParameterClass(TEST_FILES_DEPENDENT_PATH + "LogParameterTest.test");

        File f = new File(TEST_FILES_DEPENDENT_PATH + "LogParameterTest.test");
        assertTrue(f.exists());
        CompilationUnit unit = getCompilationUnit(f);
        try {
            Files.delete(Paths.get(TEST_FILES_DEPENDENT_PATH + "LogParameterTest.test"));
        } catch (IOException ex) {
            System.out.print(ex.getMessage());
        }

        assertTrue(unit.getPackageDeclaration().isPresent());
        unit.getPackageDeclaration()
                .ifPresent(pd -> assertEquals("package " + PACKAGE_NAME + ";\n\n", pd.toString()));

        assertTrue(unit.findFirst(ClassOrInterfaceDeclaration.class).isPresent());
        unit.findFirst(ClassOrInterfaceDeclaration.class)
                .ifPresent(
                        cl -> {
                            assertEquals(PARAMETER_CLASS_NAME, cl.getNameAsString());
                            assertEquals(0, cl.getMethods().size());
                            assertEquals(1, cl.getConstructors().size());
                            assertEquals(3, cl.getFields().size());
                        });
    }

    @Test
    void testIfCSVFileGenerated() {
        ClassContainer test = new ClassContainer();
        test.writeCSVFile(TEST_FILES_DEPENDENT_PATH + "CSVTest.test");
        File f = new File(TEST_FILES_DEPENDENT_PATH + "CSVTest.test");
        assertTrue(f.exists());
        try {
            Files.delete(Paths.get(TEST_FILES_DEPENDENT_PATH + "CSVTest.test"));
        } catch (IOException ex) {
            System.out.print(ex.getMessage());
        }
    }

    @Test
    void testMakeKnownTree() {
        JavaReader jr = new JavaReader();
        ClassContainer known = jr.makeKnownTree(TEST_FILES_DEPENDENT_PATH + "java.file");
        assertNotNull(known);
    }

    @Test
    void testMakeEmpty() {
        JavaReader jr = new JavaReader();
        ClassContainer known = jr.makeKnownTree(TEST_FILES_DEPENDENT_PATH + "file.non.xsist");
        assertNotNull(known);
        File f = new File(TEST_FILES_DEPENDENT_PATH + "file.non.xsist");
        assertTrue(f.exists());

        try {
            Files.delete(Paths.get(TEST_FILES_DEPENDENT_PATH + "file.non.xsist"));
        } catch (IOException ex) {
            System.out.print(ex.getMessage());
        }
    }
}

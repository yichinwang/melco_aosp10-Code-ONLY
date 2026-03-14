package com.mitsubishielectric.ahu.logdoggenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumConstantDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import java.io.File;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EnumRecordTest extends GeneralGeneratorTest {
    protected List<MethodDeclaration> mMethodList;
    protected List<EnumConstantDeclaration> mEnumRecordsList;
    ClassContainer mClassContainer = new ClassContainer();

    @Test
    void testMethodDeclarationConstructor() {

        MethodDeclaration getString =
                mMethodList.stream()
                        .filter(m -> m.getNameAsString().equals("getString"))
                        .findAny()
                        .orElse(null);

        assertNotNull(getString);

        EnumRecord test = new EnumRecord(getString);
        assertEquals("getString(Set<String> value)", test.getComment());
        assertEquals("GET_STRING", test.getName());
        assertEquals("__SZ11", test.getSuffix());
    }

    @Test
    void testEnumConstantDeclarationConstructor() {
        EnumConstantDeclaration e =
                mEnumRecordsList.stream()
                        .filter(
                                er ->
                                        er.getNameAsString()
                                                .equals("GET_WIRELESS_PROJECTION_CAPABILITIES"))
                        .findFirst()
                        .orElse(null);

        assertNotNull(e);

        EnumRecord test = new EnumRecord(e);
        assertEquals("getWirelessProjectionCapabilities()", test.getComment());
        assertEquals("GET_WIRELESS_PROJECTION_CAPABILITIES", test.getName());
        assertEquals("", test.getSuffix());
    }

    @Test
    void testValidEmptySuffixValue() {
        EnumRecord test = new EnumRecord(mMethodList.get(2));

        assertEquals("__", test.getSuffix());
    }

    @Test
    void testConstructorWithInvalidValue() {
        MethodDeclaration md = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    EnumRecord test = new EnumRecord(md);
                });
    }

    @Test
    void testConstructorWithInvalidEnumConstantDeclaration() {
        EnumConstantDeclaration ec = null;

        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    EnumRecord test = new EnumRecord(ec);
                });
    }

    @Test
    void testaddParameterParsing() {
        EnumConstantDeclaration e =
                mEnumRecordsList.stream()
                        .filter(er -> er.getNameAsString().equals("SET_CAPABILITY_STATE"))
                        .findFirst()
                        .orElse(null);

        assertNotNull(e);

        EnumRecord test = new EnumRecord(e);
        List<RecordParameter> parameters = test.getRecordParameters();
        assertEquals(2, parameters.size());
        assertEquals("cap", parameters.get(0).getName());
        assertEquals(7, parameters.get(0).getType());
        assertEquals(127, parameters.get(0).getSize());

        assertEquals("state", parameters.get(1).getName());
        assertEquals(3, parameters.get(1).getType());
        assertEquals(4, parameters.get(1).getSize());
    }

    @Test
    void testCheckParameter() {
        assertEquals(1, mClassContainer.getEnums().size());
        List<EnumRecord> recordsList = mClassContainer.getEnums().get(0).getRecordsList();
        CompilationUnit unit =
                getCompilationUnit(new File(TEST_FILES_DEPENDENT_PATH + "source.file.example"));
        unit.findFirst(ClassOrInterfaceDeclaration.class)
                .ifPresent(
                        cl -> {
                            for (EnumRecord r : recordsList) {
                                cl.getMethods().stream()
                                        .filter(m -> m.getNameAsString().equals(r.getName()))
                                        .findFirst()
                                        .ifPresent(
                                                method -> {
                                                    List<RecordParameter> parameters =
                                                            r.getRecordParameters();
                                                    assertEquals(
                                                            method.getParameters().size(),
                                                            parameters.size());

                                                    for (Parameter p : method.getParameters()) {
                                                        assertTrue(
                                                                parameters.stream()
                                                                        .anyMatch(
                                                                                parameter ->
                                                                                        parameter
                                                                                                .getName()
                                                                                                .equals(
                                                                                                        p
                                                                                                                .getNameAsString())));
                                                    }
                                                });
                            }
                        });
    }

    @Test
    void testCheckEqual() {
        CompilationUnit unit =
                getCompilationUnit(new File(TEST_FILES_DEPENDENT_PATH + "source.file.example"));
        unit.findFirst(ClassOrInterfaceDeclaration.class)
                .ifPresent(
                        cl ->
                                cl.getMethods().stream()
                                        .findFirst()
                                        .ifPresent(
                                                m -> {
                                                    EnumRecord enumRecord = new EnumRecord(m);
                                                    EnumRecord sameRecord = new EnumRecord(m);
                                                    assertTrue(enumRecord.equal(sameRecord));
                                                }));
    }

    @Test
    void testToConstEnumConverter() {
        CompilationUnit unit =
                getCompilationUnit(new File(TEST_FILES_DEPENDENT_PATH + "source.file.example"));
        unit.findFirst(ClassOrInterfaceDeclaration.class)
                .ifPresent(
                        cl ->
                                cl.getMethods()
                                        .forEach(
                                                m -> {
                                                    EnumRecord enumRecord = new EnumRecord(m);
                                                    EnumConstantDeclaration ked =
                                                            enumRecord.toEnumConstantDeclaration();
                                                    assertNotNull(ked);
                                                    if (m.getParameters().isEmpty()) {
                                                        assertTrue(ked.getArguments().isEmpty());
                                                    } else {
                                                        assertEquals(1, ked.getArguments().size());
                                                    }
                                                }));
    }

    @Test
    void testConstructorExceptions() {
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    MethodDeclaration md = null;
                    new EnumRecord(md);
                });
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    EnumConstantDeclaration ecd = null;
                    new EnumRecord(ecd);
                });
    }

    @Test
    void testEnumFileInvalidRead() {
        assertThrows(
                InvalidParameterException.class,
                () -> {
                    CompilationUnit unit =
                            getCompilationUnit(
                                    new File(TEST_FILES_DEPENDENT_PATH + "source.file.example"));
                    CompilationUnit unitCorrupted =
                            getCompilationUnit(
                                    new File(TEST_FILES_DEPENDENT_PATH + "invalid.type.file"));
                    ClassContainer corruptContainer = new ClassContainer();
                    corruptContainer.addStoredEnums(unitCorrupted);

                    corruptContainer.getEnums().get(0).getRecordsList().stream()
                            .filter(r -> r.getName().equals("TO_STRING__IT3"))
                            .findFirst()
                            .ifPresent(
                                    i ->
                                            unit.findFirst(ClassOrInterfaceDeclaration.class)
                                                    .ifPresent(
                                                            cl ->
                                                                    cl.getMethods().stream()
                                                                            .findFirst()
                                                                            .ifPresent(
                                                                                    m -> {
                                                                                        EnumRecord
                                                                                                enumRecord =
                                                                                                        new EnumRecord(
                                                                                                                m);
                                                                                        enumRecord
                                                                                                .updateArgumentsAndParameters(
                                                                                                        i);
                                                                                    })));
                });
    }

    @Test
    void testEnumFileInvalidReadToMuchParamsCase() {
        assertThrows(
                InvalidParameterException.class,
                () -> {
                    CompilationUnit unit =
                            getCompilationUnit(
                                    new File(TEST_FILES_DEPENDENT_PATH + "source.file.example"));
                    CompilationUnit unitCorrupted =
                            getCompilationUnit(
                                    new File(TEST_FILES_DEPENDENT_PATH + "invalid.type2.file"));
                    ClassContainer corruptContainer = new ClassContainer();
                    corruptContainer.addStoredEnums(unitCorrupted);

                    corruptContainer.getEnums().get(0).getRecordsList().stream()
                            .filter(r -> r.getName().equals("TO_STRING__IT3"))
                            .findFirst()
                            .ifPresent(
                                    i ->
                                            unit.findFirst(ClassOrInterfaceDeclaration.class)
                                                    .ifPresent(
                                                            cl ->
                                                                    cl.getMethods().stream()
                                                                            .findFirst()
                                                                            .ifPresent(
                                                                                    m -> {
                                                                                        EnumRecord
                                                                                                enumRecord =
                                                                                                        new EnumRecord(
                                                                                                                m);
                                                                                        enumRecord
                                                                                                .updateArgumentsAndParameters(
                                                                                                        i);
                                                                                    })));
                });
    }

    @Test
    void testConvertArgumentsToParameterList() {
        EnumConstantDeclaration ced = new EnumConstantDeclaration().setName("TO_STRING");
        EnumRecord er = new EnumRecord(ced);

        NodeList<Parameter> list = new NodeList<>();
        list.add(new Parameter().setName("rows").setType(int.class));
        list.add(new Parameter().setName("random").setType(String.class));
        MethodDeclaration md =
                new MethodDeclaration()
                        .setBody(null)
                        .setType(String.class)
                        .setName("toString")
                        .setParameters(list);
        EnumRecord erGenerated = new EnumRecord(md);

        er.updateArgumentsAndParameters(erGenerated);
        assertEquals(2, er.getRecordParameters().size());
        assertEquals(4, er.getRecordParameters().get(0).getSize());
        assertEquals(3, er.getRecordParameters().get(0).getType());
        assertEquals("rows", er.getRecordParameters().get(0).getName());
    }

    @Test
    void testToCSVRecordConversion() {

        NodeList<Parameter> list = new NodeList<>();
        list.add(new Parameter().setName("rows").setType(int.class));
        list.add(new Parameter().setName("random").setType(String.class));
        MethodDeclaration md =
                new MethodDeclaration()
                        .setBody(null)
                        .setType(String.class)
                        .setName("writeAPoem")
                        .setParameters(list);

        EnumRecord er = new EnumRecord(md);
        String csv = er.toCSVRecord(1);
        List<String> rows = Arrays.asList(csv.split("\n"));
        assertEquals(6, rows.size());
        List<String> stringList =
                Arrays.asList(
                        "0x1,writeAPoem(int rows; String random),2,0",
                        "4,rows,3,1",
                        "128,random,7,1",
                        "0x2,writeAPoem(int rows; String random),2,0",
                        "128,,7,1",
                        "128,,7,1");
        for (int i = 0; i < 6; i++) {
            assertEquals(stringList.get(i), rows.get(i));
        }

        MethodDeclaration projection =
                new MethodDeclaration().setBody(null).setType(String.class).setName("projection");
        EnumRecord erProjection = new EnumRecord(projection);
        rows = Arrays.asList(erProjection.toCSVRecord(1).split("\n"));
        assertEquals(5, rows.size());
        stringList =
                Arrays.asList(
                        "0x1,projection(),1,0",
                        "128,,7,1",
                        "0x2,projection(),2,0",
                        "128,,7,1",
                        "128,,7,1");
        for (int i = 0; i < 5; i++) {
            assertEquals(stringList.get(i), rows.get(i));
        }
    }

    @BeforeEach
    protected void setUp() {
        super.setUp();
        mMethodList = new ArrayList<>(mFileUnit.findAll(MethodDeclaration.class));
        mEnumRecordsList = new ArrayList<>();
        mCreatedUnit
                .findAll(EnumDeclaration.class)
                .forEach(ed -> mEnumRecordsList.addAll(ed.getEntries()));

        mClassContainer.addGeneratedEnums(
                getCompilationUnit(new File(TEST_FILES_DEPENDENT_PATH + "source.file.example")));
    }
}

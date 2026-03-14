package com.mitsubishielectric.ahu.logdoggenerator;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EnumClassTest extends GeneralGeneratorTest {

    @Test
    void testCheckUniqueMethodsNames() {
        mFileUnit
                .findAll(ClassOrInterfaceDeclaration.class)
                .forEach(
                        cl -> {
                            EnumClass enumClass = new EnumClass(cl);
                            List<EnumRecord> records = enumClass.getRecordsList();
                            for (EnumRecord r : records) {
                                long szMatches =
                                        records.stream()
                                                .filter(rec -> rec.getName().equals(r.getName()))
                                                .count();
                                Assertions.assertEquals(1, szMatches);
                            }
                        });
    }

    @Test
    void testCheckAvaliableName() {
        mFileUnit
                .findAll(ClassOrInterfaceDeclaration.class)
                .forEach(
                        cl -> {
                            EnumClass enumClass = new EnumClass(cl);
                            assertTrue(enumClass.checkAvaliableName("SomeRandomName"));
                        });
    }

    @BeforeEach
    protected void setUp() {
        super.setUp();
    }
}

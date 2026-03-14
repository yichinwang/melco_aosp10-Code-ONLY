package com.mitsubishielectric.ahu.logdoggenerator;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseProblemException;
import com.github.javaparser.ast.CompilationUnit;
import java.io.File;
import java.io.FileNotFoundException;

public abstract class GeneralGeneratorTest {
    static final String TEST_FILES_DEPENDENT_PATH =
            "./test/com/mitsubishielectric/ahu/fw/logdoggenerator/testsources/";
    private File mFile = new File(TEST_FILES_DEPENDENT_PATH + "SourceExample.java");
    private File mFileCreated = new File(TEST_FILES_DEPENDENT_PATH + "CreatedClassExample.java");

    CompilationUnit mFileUnit;
    CompilationUnit mCreatedUnit;

    protected void setUp() {
        mFileUnit = getCompilationUnit(mFile);
        mCreatedUnit = getCompilationUnit(mFileCreated);
    }

    protected CompilationUnit getCompilationUnit(File file) {
        CompilationUnit compilationUnit = null;
        try {
            compilationUnit = JavaParser.parse(file);
        } catch (ParseProblemException e) {
            System.err.println("JavaParser : Cannot parse java file! File: " + file.getName());
        } catch (FileNotFoundException e) {
            System.err.println("JavaParser : File is not found! File: " + file.getName());
        }
        return compilationUnit;
    }
}

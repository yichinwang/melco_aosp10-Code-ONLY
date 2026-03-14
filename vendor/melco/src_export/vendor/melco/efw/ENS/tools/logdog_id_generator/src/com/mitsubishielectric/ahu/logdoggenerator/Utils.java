package com.mitsubishielectric.ahu.logdoggenerator;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseProblemException;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.expr.Expression;
import generator.Constants;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for this project
 *
 * @author Kyrylo ZHarenkov (kyrylo.zharenkov@globallogic.com)
 */
public final class Utils {

    /**
     * Find all .java files in receiving directory path
     *
     * @param path - path for finding
     * @return - list of files that found
     * @throws IOException
     */
    public static List<File> getJavaFiles(String path) throws IOException {
        return Files.walk(Paths.get(path))
                .filter(Files::isRegularFile)
                .map(Path::toFile)
                .filter(
                        (file -> {
                            String strPath = file.getPath();
                            int index = strPath.lastIndexOf(".");
                            return (index > 0)
                                    && strPath.substring(index)
                                            .equals(Constants.JAVA_FILE_EXTENSION)
                                    && !file.getName().equals(Constants.LOG_DOG_ENUMS);
                        }))
                .collect(Collectors.toList());
    }

    /**
     * Write data after generating to files
     *
     * @param path - path to file
     * @param info - info for writing
     */
    public static void writeToFile(String path, String info) {
        File newJavaFile = new File(path);
        try {
            if ((newJavaFile.exists() || newJavaFile.createNewFile())) {
                FileWriter writer = new FileWriter(newJavaFile);
                writer.write(info);
                writer.close();
            }
        } catch (IOException e) {
            System.out.println("Cannot create file for writing! Path: " + path);
            e.printStackTrace();
        }
    }

    /**
     * Predicate for inserting delimiter in converting camelcase to snakecase
     *
     * @param builder - string for converting
     * @param index - current character index
     * @return true or false
     */
    static boolean isUpperCase(StringBuilder builder, int index) {
        return !Character.isUpperCase(builder.charAt(index - 1))
                        && Character.isUpperCase(builder.charAt(index))
                || Character.isDigit(builder.charAt(index));
    }

    static int findInt(EnumDeclaration enumDeclaration, String name) {
        int ret = -1;
        FieldDeclaration fieldTotal =
                enumDeclaration.findAll(FieldDeclaration.class).stream()
                        .filter(
                                fd -> {
                                    return fd.getVariables()
                                            .get(0)
                                            .getName()
                                            .asString()
                                            .equals(name);
                                })
                        .findFirst()
                        .orElse(null);
        if (fieldTotal != null) {
            Expression exp = fieldTotal.getVariable(0).getInitializer().orElse(null);
            if (exp != null) {
                ret = Integer.parseInt(exp.toString());
            }
        }
        return ret;
    }

    static CompilationUnit getCompilationUnit(File file) {
        CompilationUnit compilationUnit = null;
        try {
            compilationUnit = JavaParser.parse(file);
        } catch (ParseProblemException e) {
            System.err.println("JavaParser : File is not found! File: " + file.getName());
            e.printStackTrace();
        } catch (FileNotFoundException e) {
            System.err.println("JavaParser : Cannot parse java file! File: " + file.getName());
            e.printStackTrace();
        }
        return compilationUnit;
    }

    private Utils() {}
}

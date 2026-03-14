package com.mitsubishielectric.ahu.logdoggenerator;

import com.github.javaparser.ast.CompilationUnit;
import java.io.File;
import java.util.List;

public class JavaReader {

    public ClassContainer makeKnownTree(String filePath) {
        ClassContainer result = new ClassContainer();
        File file = new File(filePath);

        if (file.exists()) {
            CompilationUnit unit = Utils.getCompilationUnit(file);

            result.addStoredEnums(unit);
        } else {
            Utils.writeToFile(filePath, "");
        }
        return result;
    }

    public ClassContainer makeGeneratedTree(List<File> fileList) {
        ClassContainer result = new ClassContainer();

        fileList.stream()
                .filter(File::exists)
                .forEach(f -> result.addGeneratedEnums(Utils.getCompilationUnit(f)));

        return result;
    }
}

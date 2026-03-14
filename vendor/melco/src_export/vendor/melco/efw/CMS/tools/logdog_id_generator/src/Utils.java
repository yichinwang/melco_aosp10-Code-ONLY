
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import generator.Constants;

/**
 * Utility class for this project
 *
 * @author Kyrylo ZHarenkov (kyrylo.zharenkov@globallogic.com)
 */
final class Utils {

    /**
     * Get number in hexadecimal format
     *
     * @param digit - digit in decimal format
     * @return digit in hexadecimal format
     */
    static String getDigitInHexFormat(int digit) {
        return String.format("0x%04X", digit);
    }

    /**
     * Get generic line for creation csv file
     *
     * @param digit
     * @param name
     * @param size
     * @return - generated line
     */
    static String getGenericLine(int digit, String name, int size) {
        return new StringBuilder()
                .append(getDigitInHexFormat(digit))
                .append(Constants.COMMA)
                .append(name)
                .append(Constants.COMMA)
                .append(size)
                .append(Constants.COMMA)
                .append(1).append("\n").toString();
    }

    /**
     * Find all .java files in receiving directory path
     *
     * @param path - path for finding
     * @return - list of files that found
     * @throws IOException
     */
    static List<File> getJavaFiles(String path) throws IOException {
        return Files.walk(Paths.get(path))
                .filter(Files::isRegularFile)
                .map(Path::toFile)
                .filter((file -> {
                    String strPath = file.getPath();
                    int index = strPath.lastIndexOf(".");
                    return (index > 0) &&
                            strPath.substring(index).equals(Constants.JAVA_FILE_EXTENSION)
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
    static void writeToFile(String path, String info) {
        File newJavaFile =
                new File(path);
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
     *
     * @return true or false
     */
    static boolean isUpperCase(StringBuilder builder, int index) {
       return   !Character.isUpperCase(builder.charAt(index - 1))
                && Character.isUpperCase(builder.charAt(index))
                || Character.isDigit(builder.charAt(index));
    }

    private Utils() {
    }
}

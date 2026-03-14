
import static generator.Constants.CSV_FILE_NAME;
import static generator.Constants.JAVA_FILE_EXTENSION;
import static generator.Constants.LOG_DOG_ENUMS;
import static generator.Constants.PACKAGE_AS_PATH;
import static generator.Constants.PROGRAM_INVALID_EXIT;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Utility for auto-generating data from source for logDog library in CMS
 *
 * @author Kyrylo Zharenkov (kyrylo.zharenkov@globallogic.com)
 */

public class Main {
    private static String CMS_LIBRARY;
    private static String CMS_SERVICE;
    private static String OUTPUT_DIRECTORY;

    private static void initialize(final String cmsPath) {
        System.out.println("CMS_PATH: " + cmsPath);
        CMS_LIBRARY = cmsPath + "/cmsservice/library/" + PACKAGE_AS_PATH;
        System.out.println("CMS_LIBRARY: " + CMS_LIBRARY);

        CMS_SERVICE = cmsPath + "/cmsservice/service/" + PACKAGE_AS_PATH;
        System.out.println("CMS_SERVICE: " + CMS_SERVICE);
        OUTPUT_DIRECTORY = CMS_SERVICE + "/logdog/";
        System.out.println("OUTPUT_DIR: " + OUTPUT_DIRECTORY);
    }

    public static void main(String[] args) throws IOException {
        final String CMS_PATH = (args.length > 0)
                ? args[0]
                : null;
        if (CMS_PATH == null) {
            System.exit(PROGRAM_INVALID_EXIT);
        }

        initialize(CMS_PATH);

        List<File> javaFiles = Utils.getJavaFiles(CMS_SERVICE);
        String logDogCsv = OUTPUT_DIRECTORY + CSV_FILE_NAME;

        CsvParser csvParser = new CsvParser();
        csvParser.parseCvs(logDogCsv);

        Generator generator = new Generator(javaFiles,
                csvParser.getClassDescriptors(),
                csvParser.getEnumDescriptors());

        new File(OUTPUT_DIRECTORY).mkdir();

        System.out.println("\n\nStarting generation.");

        Utils.writeToFile(OUTPUT_DIRECTORY + LOG_DOG_ENUMS + JAVA_FILE_EXTENSION,
                generator.generateEnums());

        Utils.writeToFile(logDogCsv, generator.generateCSV());

        System.out.println("Generation finished successfully\n\n");
    }
}

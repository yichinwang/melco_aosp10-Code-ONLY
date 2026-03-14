package generator;

/** generator constants used in this solution */
public final class Constants {
    // Path constants
    public static final String CSV_EV_FILE_NAME = "ENS.csv";
    public static final String CSV_EV_FILE_ENUM_NAME = "LogDogEvEnums.java";
    public static final String CSV_EV_FILE_INTERFACE_NAME = "LogDogEvEnumInterface.java";
    public static final String CSV_EV_FILE_LOGPARAMETER_NAME = "LogParameter.java";
    public static final String LOG_DOG_ENUMS = "LogDogEnums";
    public static final String JAVA_FILE_EXTENSION = ".java";

    // Delimiters
    public static final String DELIMITER = "_";
    public static final String SPACE = " ";
    public static final String LEFT_BRACKET = "(";
    public static final String RIGHT_BRACKET = ")";
    public static final String COMMA = ",";

    public static final String M_SHIFT = "mShift";
    public static final String M_PARAMETERS = "mParameters";
    public static final String GET_SHIFT = "getShift";
    public static final String ORDINAL = "ordinal";
    public static final String GET_PARAMETERS = "getParameters";
    public static final String GET_SHIFT_BODY = "return mShift;";
    public static final String GET_PARAMETERS_BODY = "return mParameters;";
    public static final String ENUM_CONSTRUCTOR_BODY = "mParameters = value;";
    public static final String ENUM_DEFAULT_CONSTRUCTOR_BODY =
            "mParameters =  new LogParameter[]" + " { new LogParameter(\"text\", 7, 127) };";
    public static final String LOGDOG_EV_ENUM_INTERFACE = "LogDogEvEnumInterface";
    public static final String RECORDS = "RECORDS_PER_ITEM";
    public static final String GENERATED_CLASS_NAME = "LogDogEvEnums";
    public static final int VAR_RECORDS_VAL = 2;
    public static final int ID_RANGE_FOR_CLASS = 0x1000;
    public static final String PACKAGE_NAME = "com.mitsubishielectric.ahu.efw.extnetservice.logdog";
    public static final String PARAMETER_CLASS_NAME = "LogParameter";
    public static final String FILE_CAPRTION_COMMENT =
            "/*\n"
                    + " * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION\n"
                    + " * ALL RIGHTS RESERVED\n"
                    + " */\n";

    private Constants() {}
}

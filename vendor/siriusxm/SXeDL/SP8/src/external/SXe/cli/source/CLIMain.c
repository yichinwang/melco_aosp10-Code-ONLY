/************************************************************************
 *                                                                      *
 *            SXM MAIN.C                                                *
 *            ============                                              *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Test Program for the SXM SDKs                                     *
 *                                                                      *
 ************************************************************************/

#ifdef _MSC_VER
    #define _CRTDBG_MAP_ALLOC
    #include <stdlib.h>
    #include <crtdbg.h>
#endif

#if SXM_USE_HAL_DYNO
#   include <sxm_hal.h>
#   include <sxm_hal_dyno.h>
#endif

#include <sxm_build.h>
#include <sxm_sdk_cli.h>
#if !SXM_USE_GEN8
#   include <sxm_link.h>
#endif
#include <util/sxm_file_internal.h>
#include <sys/stat.h>

#define CLI_DIR "cli"

/* The SXECLI_DEFAULT_PATH can be defined outside via
   compilation options. If not - the SXe default one
   will be used. */
#ifndef SXECLI_DEFAULT_PATH
    #ifdef WIN32
        #ifndef SXM_USE_SMS
            #define SXECLI_DEFAULT_PATH "D:\\sirius-xm"
        #else
            #define SXECLI_DEFAULT_PATH "C:\\sirius-xm"
        #endif
    #else
        #define SXECLI_DEFAULT_PATH "/sirius-xm"
    #endif
#endif

/* The SXECLI_BASELINE_DEFAULT_PATH can be defined outside via
   compilation options. If not - the SXe default one will be used. */
#ifndef SXECLI_BASELINE_DEFAULT_PATH
    #ifdef WIN32
        #ifndef SXM_USE_SMS
            #define SXECLI_BASELINE_DEFAULT_PATH "D:\\sirius-xm\\baseline"
        #else
            #define SXECLI_BASELINE_DEFAULT_PATH "C:\\sirius-xm\\baseline"
        #endif
    #else
        #define SXECLI_BASELINE_DEFAULT_PATH "/sirius-xm/baseline"
    #endif
#endif

/** Port path. A global variable (e.g. "/dev/ser2", "\\.\COM6", etc) */
char port_path[CLI_MAX_PATH] =
#ifndef SXM_USE_SMS
    DRIVER_SERIAL_PORT
#else
    ""
#endif
    ;

/** Working directory path where SXe files are to be stored. */
static char working_directory[CLI_MAX_PATH] = SXECLI_DEFAULT_PATH;
/** Baseline directory path where default SXe files are to be stored. */
static char baseline_directory[CLI_MAX_PATH] = SXECLI_BASELINE_DEFAULT_PATH;

#ifndef SXM_USE_SMS
/** CLI script file params */
static const char *spScriptFileName = NULL;
static char file_script_command[CLI_MAX_PATH] = "";
#endif

/* Declaration of internal functions
   =================================*/
/* From sxm_time_internal.h */
extern SXESDK_INTERNAL_API void sxm_sxe_time_set_epoch_bias(ushort epochBias);

/*******************************************************************************
*
* Function    : cli_get_system_time
*
* Description : Retrieves current system UTC time.
*
* Parameters  :
*          1  :  pEncodedTime = pointer to encoded UNIX time.
*          2  :  pDecodedTime = pointer to decoded UTC time.
*
********************************************************************************/
#ifdef WIN32
#include <Windows.h>
void cli_get_system_time(SXMTime_t *pEncodedTime, SXMTime *pDecodedTime) {

    SYSTEMTIME ts;
    SXMTime tmpTime;

    GetSystemTime(&ts);

    if (NULL == pDecodedTime) {
        pDecodedTime = &tmpTime;
    }

    pDecodedTime->year = (ushort)ts.wYear;
    pDecodedTime->mon = (byte) ts.wMonth;
    pDecodedTime->day = (byte) ts.wDay;
    pDecodedTime->hour = (byte) ts.wHour;
    pDecodedTime->min = (byte) ts.wMinute;
    pDecodedTime->sec = (byte) ts.wSecond;

    if (NULL != pEncodedTime) {
        *pEncodedTime = sxm_time_encode(pDecodedTime);
    }

    return;
}
#else /* #ifdef WIN32 */
#include <time.h>
void cli_get_system_time(SXMTime_t *pEncodedTime, SXMTime *pDecodedTime) {

    SXMTime_t tmpTime;

    if (NULL == pEncodedTime) {
        pEncodedTime = &tmpTime;
    }

    *pEncodedTime = (SXMTime_t)time(NULL);
    if (NULL != pDecodedTime) {
        sxm_time_decode(*pEncodedTime, pDecodedTime);
    }

    return;
}
#endif /* #ifdef WIN32 ... #else ... */

/*******************************************************************************
 *
 * Function    :  cli_get_working_dir
 *
 * Description :  Provides currently configured working directory path
 *
 * Parameters  :  Nothing
 *
 * Returns     :  Address of the string which contains the path
 *
 * Note        :
 *
 ********************************************************************************/
const char *cli_get_working_dir(void)
{
    return working_directory;
}

/*******************************************************************************
 *
 * Function    :  cli_set_working_dir
 *
 * Description :  Modifies working directory path
 *
 * Parameters  :
 *          1  :  s = string with a new working path  
 *
 * Returns     :  update result
 *
 * Note        :
 *
 ********************************************************************************/
int cli_set_working_dir(const char* s)
{
    int rc;
    rc = sxm_snprintf(working_directory, sizeof(working_directory), "%s", s);
    if ((rc <= 0) || ((size_t) rc >= sizeof(working_directory))) {
        cli_printf("arg to %s is too long", s);
        rc = EXIT_FAILURE;
    } else {
        rc = EXIT_SUCCESS;
    }
    return rc;
}

/*******************************************************************************
 *
 * Function    : cli_get_file_path
 *
 * Description : Creates the string that represents a file system path.
 *               If fulle path is provided, function returns pointer to pFileName.
 *               If filenamebuil is provided only, function builds full path as
 *               <working directory>/cli/pFileName written into pOutBuf and
 *               returns pointer to pOutBuf.
 *
 * Parameters  :
 *          1  :  pOutBuf = pointer to character that will receive the file path
 *          2  :  bufSize = the size in bytes of the memory addressed by pOutBuf
 *          3  :  pFileName = name of file or full file path
 *
 * Returns     : pointer to the string that represents a file system path
 *               NULL if provided buffer not enough for successfully created path
 *
 ********************************************************************************/
extern const char * cli_get_file_path(char *pOutBuf,
                                      uint bufSize,
                                      const char *pFileName)
{
    const char *pFullPath = NULL;

    if ((NULL != pOutBuf) && (0 != bufSize) && (NULL != pFileName))
    {
        /* Check if we have a full file path or just a file name */
        if (NULL != strrchr(pFileName, '/') ||
            NULL != strrchr(pFileName, '\\'))
        {
            /* Use provided path */
            pFullPath = pFileName;
        }
        else
        {
            int res = sxm_snprintf(pOutBuf, bufSize, "%s/"CLI_DIR"/%s",
                               working_directory, pFileName);
            pFullPath = ((res > 0) && (res < (int)bufSize)) ? pOutBuf : NULL;
        }
    }

    return pFullPath;
}

/***************************************************************************//**
 * Creates the string that represents a file system path and file
 * for use by the data service.
 * \b Note, this function assumed very trivial folders structure where
 * each component is combined into the full path by adding slash between them 
 * and concatenated with the currently set working directory. For example,
 * the path to Ev service DB requested as type 'W', module 'ev' and file 'evdb'
 * along with working directory /path/to/wd is provided to the caller as
 * \verbatim
 * /path/to/wd/W/ev/evdb
 * \endverbatim
 * For the CLI application convenience the function tracks sub-folders existence
 * per each request starting from the working directory and creates missed ones
 * in case of compatible file types such as 'F', 'T' and 'O'.
 * \warning This is a trivial example which fit for SXe team needs and correlated
 *          to the resources, baselines and intermediate files layout. Thus, the
 *          application shall use own naming schema in accordance to its needs
 *          and, which is more important, correlates to the output of the sdkfiles
 *          baselines generators.
 *
 * \param[in, out] out pointer to character that will receive the file path
 * \param[in]      size the size in bytes of the memory addressed by *out*
 * \param[in]      type = file type (e.g. "T" file)
 * \param[in]      module = the name of the data service (e.g. "wxagw", "pix", etc)
 * \param[in]      file = name of file
 *
 * \return pointer to "out" - the descriptor or \c NULL if provided buffer not
 *         enough for successfully created path
 ********************************************************************************/
char *cli_makepath(char *out, uint size, char type,
                   const char *module, const char *file)
{
    if ((NULL != out) && (NULL != module) && (NULL != file)) {
        int res, res_out = -1;
        switch (type) {
            case 'W': case 'w':
            case 'F': case 'f':
            case 'O': case 'o':
            case 'T': case 't': {
                res = sxm_snprintf(out, size, "%s/%c", working_directory, type);
                if ((res < 0) && (res >= (int)size)) {
                    break;
                }
                if (sxm_mkdir(out) == 0) {
                    uint rem = size - (uint)res;
                    char *pout = out + res;
                    res = sxm_snprintf(pout, rem, "/%s", module);
                    if ((res < 0) || (res >= (int)rem)) {
                        break;
                    }
                    if (sxm_mkdir(out) == 0) {
                        rem -= (uint)res;
                        pout += res;
                        /* there is a special case for the apogee service
                        * which is working with huge set of small files
                        * and in order to optimize the way of keeping them
                        * on certain file systems we decided to put them into
                        * separate folders per table, but this is an example,
                        * and if your target platform's file system can easily
                        * handle thousands files in the single folder,
                        * e.g. ext2/ext3/.., ntfs, etc., this process may become
                        * pointless.
                        */
                        if ((type == 'F') && (strcmp(module, "apogee") == 0)) {
                            int table, bsa;
                            uint pat;
                            if (sscanf(file, "T%03dB%03dP%03u.bin", &table, &bsa, &pat) == 3) {
                                /* create sub-folder per table */
                                res = sxm_snprintf(pout, rem, "/Table%03d", table);
                                if ((res < 0) || (res >= (int)rem)) {
                                    break;
                                }
                                if (sxm_mkdir(out) != 0) {
                                    break;
                                }
                                /* add file name */
                                rem -= (uint)res;
                                pout += res;
                                res = sxm_snprintf(pout, rem, "/B%03dP%03u.bin", bsa, pat);
                                if ((res < 0) || (res >= (int)rem)) {
                                    break;
                                }
                                res_out = 0;
                            }
                            else {
                                /* not the file we're expecting, just return
                                 * the path as-is
                                 */
                                res = sxm_snprintf(pout, rem, "/%s", file);
                                if ((res > 0) && (res < (int)size)) {
                                    res_out = 0;
                                }
                            }
                        }
                        else {
                            res = sxm_snprintf(pout, rem, "/%s", file);
                            if ((res > 0) && (res < (int)size)) {
                                res_out = 0;
                            }
                        }
                    }
                }
            }
            break;
            default: {
                res = sxm_snprintf(out, size, "%s/%c/%s/%s",
                    working_directory, type, module, file);
                if ((res > 0) && (res < (int)size)) {
                    res_out = 0;
                }
            }
            break;
        }

        return  (res_out == 0) ? out : NULL;
    }
    return NULL;
}

/*******************************************************************************
 *
 * Function    :  cli_baseline_makepath
 *
 * Description :  Creates the string that represents a file system path and file
 *                for default settings of data service
 *
 * Parameters  :
 *          1  :  out = pointer to character that will receive the file path
 *          2  :  size = the size in bytes of the memory addressed by *out*
 *          3  :  type = file type (e.g. "T" file)
 *          4  :  module = the name of the data service (e.g. "wxagw", "pix", etc)
 *          5  :  file = name of file
 *
 * Returns     :  pointer to "out" - the descriptor or
 *                NULL if provided buffer not enough for successfully created path
 *
 * Note        :
 *
 ********************************************************************************/
char *cli_baseline_makepath(char *out, uint size, char type,
                            const char *module, const char *file)
{
    if ((NULL != out) && (NULL != module) && (NULL != file))
    {
        int res;
        res = sxm_snprintf(out, size, "%s/%c/%s/%s",
                       baseline_directory, type, module, file);
        return ((res > 0) && (res < (int)size)) ? out : NULL;
    }
    return NULL;
}

#ifndef SXM_USE_SMS
/*******************************************************************************/
/**
 * Determine if the SDK is already started.
 * 
 * @returns a non-zero value if the SDK has been started, 0 if the
 *          SDK has not been started or there was an error trying
 *          to determine if it started.
 *
 * \see sxm_sdk_start()
 * \see sxm_sdk_stop()
 ********************************************************************************/
int sdk_started(void) {
    SXMStatus sdk_status;
    int rc = sxm_sdk_status(&sdk_status);
    return (rc == SXM_E_OK) && (sdk_status.service == SXM_SERVICE_OK) ? 1 : 0;
}

/*******************************************************************************
 *
 * Function    :  cli_process_command_line
 *
 * Description :  Process and parses all command line arguments
 *
 * Parameters  :
 *          1  :  argc = number of command line arguments
 *          2  :  argv = command line argument values
 *
 * Returns     :  EXIT_SUCCESS - in case of success and
 *                EXIT_FAILURE in case of error
 *
 ********************************************************************************/
static int cli_process_command_line(int argc, char **argv)
{
    int idx, rc = EXIT_SUCCESS;

    for (idx = 1; (idx < argc) && (rc == EXIT_SUCCESS); ++idx)
    {
        if (*argv[idx] == '-')
        {
            if ((0 == strcmp(argv[idx], "-p")) ||
                (0 == strcmp(argv[idx], "--port")))
            {
                if (idx >= (argc - 1))
                {
                    cli_printf("missing arg to %s", argv[idx]);
                    rc = EXIT_FAILURE;
                }
                else
                {
                    rc = sxm_snprintf(port_path, sizeof(port_path), "%s", argv[idx + 1]);
                    if ((rc <= 0) || ((size_t)rc >= sizeof(port_path)))
                    {
                        cli_printf("arg to %s is too long", argv[idx]);
                        rc = EXIT_FAILURE;
                    }
                    else
                    {
                        rc = EXIT_SUCCESS;
                    }
                    ++idx;
                }
            }
            else if ((0 == strcmp(argv[idx], "-d")) ||
                     (0 == strcmp(argv[idx], "--working-dir")))
            {
                if (idx == (argc - 1))
                {
                    cli_printf("missing arg to %s", argv[idx]);
                    rc = EXIT_FAILURE;
                }
                else
                {
                    rc = cli_set_working_dir(argv[++idx]);
                }
            }
            else if ((0 == strcmp(argv[idx], "-s")) ||
                     (0 == strcmp(argv[idx], "--script")))
            {
                if (idx == (argc - 1))
                {
                    cli_printf("missing arg to %s", argv[idx]);
                    rc = EXIT_FAILURE;
                }
                else
                {
                    spScriptFileName = argv[idx + 1];

                    rc = sxm_snprintf(file_script_command,
                                  sizeof(file_script_command),
                                  "script %s", spScriptFileName);
                    if ((rc <= 0) || ((size_t)rc >= sizeof(file_script_command)))
                    {
                        cli_printf("arg to %s is too long", argv[idx]);
                        rc = EXIT_FAILURE;
                    }
                    else
                    {
                        rc = EXIT_SUCCESS;
                    }
                    ++idx;
                }
            }
            else if ((0 == strcmp(argv[idx], "-h")) ||
                     (0 == strcmp(argv[idx], "--help")))
            {
                rc = EXIT_FAILURE; /* just print args and exit the app */
            }
            else
            {
                cli_printf("Unknown command \"%s\"", argv[idx]);
                rc = EXIT_FAILURE;
            }
        }
    }

    if (rc == EXIT_FAILURE)
    {
        cli_printf("COMMAND LINE OPTIONS:\n"
                   "\t--help       |-h                          -- print this message\n"
                   "\t--port       |-p [port path]              -- set the serial port path\n"
                   "\t--working-dir|-d [directory path]         -- set the working directory\n"
                   "\t--script     |-s [log file name/path]     -- specify the script file to run\n");
    }

    return rc;
}

/* The following code provides an example how HAL implementations can be registered into via
 * DYNO API. Since this is an example we do know where and that is defined, thus, we
 * can declare function prototypes to perform registration. Depending on the implementation
 * any HAL can be registered using DYNO API directly and even from the application code
 * using application's own implementation.
 */
#ifdef SXM_USE_HAL_DYNO
#ifdef SXM_USE_HAL_UART
SXESDK_API DynoResultCode DYNO_Init_UART(DynoInitCallbackFunc callback, void *arg);
#endif
#ifdef SXM_USE_HAL_IP
SXESDK_API DynoResultCode DYNO_Init_IP(DynoInitCallbackFunc callback, void *arg);
#endif
#ifdef SXM_USE_HAL_UARTIP
SXESDK_API DynoResultCode DYNO_Init_UARTIP(DynoInitCallbackFunc callback, void *arg);
#endif
#ifdef SXM_USE_HAL_UARTGPIO
SXESDK_API DynoResultCode DYNO_Init_UARTGPIO(DynoInitCallbackFunc callback, void *arg);
#endif
#ifdef SXM_USE_HAL_I2C
SXESDK_API DynoResultCode DYNO_Init_I2C(DynoInitCallbackFunc callback, void *arg);
#endif
#ifdef SXM_USE_HAL_STD
SXESDK_API DynoResultCode DYNO_Init_STD(DynoInitCallbackFunc callback, void *arg);
#endif

/** Registration callback argument */
typedef struct {
    DynoInitFunc pInitFunc; //!< Init function
    DynoModule handle; //!< Interface handle
} CliDynoHalRegArg;

/** Keep list of active HALs */
static CliDynoHalRegArg gaHalInitializers[] = {
#if SXM_USE_HAL_UART
    { &DYNO_Init_UART, NULL },
#endif
#if SXM_USE_HAL_UARTIP
    { &DYNO_Init_UARTIP, NULL },
#endif
#if SXM_USE_HAL_IP
    { &DYNO_Init_IP, NULL },
#endif
#ifdef SXM_USE_HAL_UARTGPIO
    { &DYNO_Init_UARTGPIO, NULL },
#endif
#ifdef SXM_USE_HAL_I2C
    { &DYNO_Init_I2C, NULL },
#endif
#ifdef SXM_USE_HAL_STD
    { &DYNO_Init_STD, NULL },
#endif
    { NULL, NULL}
};

/** Dyno HAL registration callback function */
static DynoResultCode DYNO_RegCallback(const char *schema, const DynoHALInterface *intf, void *arg) {
    CliDynoHalRegArg *pArg = (CliDynoHalRegArg*)arg;
    return sxm_dyno_reg(schema, intf, &pArg->handle);
}
/** This function provides an example how all existing HAL implementations
* can be registered in the application side if the application do need to
* support easy switching between them
*/
static void hal_init(void) {
    CliDynoHalRegArg *itr = &gaHalInitializers[0];
    while (itr->pInitFunc != NULL) {
        DynoResultCode rc;
        rc = itr->pInitFunc(&DYNO_RegCallback, itr);
        if (rc != DYNO_OK) {
            cli_printf("Failed to register HAL, rc=%d", rc);
        }
        ++itr;
    }
    return;
}
#endif

/************************************************************************
 *                                                                      *
 *            Main Code for Pure-SDK CLI                                *
 *            ==========================                                *
 *                                                                      *
 ************************************************************************/
int main(int argc, char *argv[])
{
    int rc;
    SXMSxeVerNum sxe_ver_num;

#if defined(WIN32) && defined (_MSC_VER)
    char cliTitle[80];
    _CrtSetDbgFlag ( _CRTDBG_ALLOC_MEM_DF | _CRTDBG_LEAK_CHECK_DF );
#endif

    /* start the parser, create the initial variable stack, and start the SDK */
    cli_parser_init();
    rc = cli_process_command_line(argc, argv);
    while (rc == EXIT_SUCCESS)
    {

        sxm_sdk_get_version(&sxe_ver_num);

#if defined(WIN32) && defined (_MSC_VER)
        sxm_snprintf(&cliTitle[0], sizeof(cliTitle),
            "title SXM SDK CLI "SXM_CLI_PLATFORM_NAME" Version %d.%d.%d",
            sxe_ver_num.major_ver, sxe_ver_num.minor_ver, sxe_ver_num.inc_ver);
        system(&cliTitle[0]);
#endif

        cli_puts("Welcome to the SXM SDK CLI ("SXM_CLI_PLATFORM_NAME" Version)");

        /* Displaying a copyright notice is a legal requirement. */
        cli_printf("Copyright 2014-%d SiriusXM Satellite Radio.", sxe_ver_num.year);
        cli_puts("All Rights Reserved.");
        cli_puts("Licensed Materials -- Property of SiriusXM Satellite Radio Inc.");

        /* Displaying SDK version number */
        cli_printf("Running demonstration with SDK version");
        cli_printf("SXe Version Number (Major.Minor.Inc): %d.%d.%d",
            sxe_ver_num.major_ver, sxe_ver_num.minor_ver, sxe_ver_num.inc_ver);
        cli_printf("SXe Release Date:                     %d/%d/%d",
            sxe_ver_num.month, sxe_ver_num.day, sxe_ver_num.year);
        cli_printf("SXe Finger-Print: %s", sxm_sdk_get_fingerprint());
        cli_printf("SXe Configuration:");
#if defined(SXM_DEBUG_PRODUCTION)
        cli_puts("\tSXe PRODUCTION BUILD");
#else 
        cli_puts("\tSXe DEBUG BUILD");
#endif
        cli_printf("\tMath "
#if SXM_USE_FIX
            "Fixed"
#else
            "Float"
#endif
            "");

#if SXM_USE_GEN8
        cli_printf("\tSXM_LNK_BAUD_INDEX=(unused) (%u)\n", 460800U);
#else
        cli_printf("\tSXM_LNK_BAUD_INDEX=%d (%u)\n",
            SXM_LNK_BAUD_INDEX, 57600U * (1U << SXM_LNK_BAUD_INDEX));
#endif

#ifdef SXM_USE_HAL_DYNO
        /* initialize HAL */
        hal_init();
#endif

        cli_printf("Serial port set to %s\n"
                   "Working directory set to %s\n"
                   "Type 'help' if you need it.",
                   port_path, working_directory);

        if (file_script_command[0] != '\0')
        {
            sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
            cli_process_console_line(NULL, file_script_command);
        }

        cli_run_console_script();

        break;
    }

    sxm_sdk_stop();
    cli_parser_term();
    cli_log_close();

    return rc;
}

static Value *port_set_command(CliParserDesc parserDesc, int si);
static Value *port_get_command(CliParserDesc parserDesc, int si);
static Value *port_help_command(CliParserDesc parserDesc, int i);

static Prefix port_commands[] = {
    {"get", port_get_command, "Print the serial port path."},
    {"help", port_help_command, "Print this text"},
    {"set", port_set_command, "[\"path\"]  Set port path. Quotes required! e.g. \"\\\\.\\COM10\""},
    {NULL, NULL, NULL}
};

static Value *port_set_command(CliParserDesc parserDesc, int si) {
    int isChanged = 0;
    Value *arg = cli_parser_get(parserDesc, si);
    if (arg == NULL) {
        cli_printf("No Arg, setting port to default...");
        if (strcmp(port_path, DRIVER_SERIAL_PORT) != 0) {
            isChanged = 1;
            strncpy(port_path, DRIVER_SERIAL_PORT, CLI_ARRAY_SIZE(port_path)-1);
        }
    } else {
        if (arg->type != VALUE_QSTRING) {
            cli_printf("ERROR: Arg is not a quoted string");
        } else if (strlen(arg->v.s) > CLI_ARRAY_SIZE(port_path)-1) {
            cli_printf("ERROR: Arg is too long");
        } else if (strcmp(port_path, arg->v.s) != 0) {
            isChanged = 1;
            strncpy(port_path, arg->v.s, CLI_ARRAY_SIZE(port_path)-1);
        }
    }

    if (isChanged && sdk_started()) {
        cli_printf("WARNING: You must stop and re-start the sdk for the change to take affect.");
    }
    cli_printf("Serial port set to %s", port_path);
    return NULL;
}

static Value *port_get_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_printf("Serial port set to %s", port_path);
    return NULL;
}

static Value *port_help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(port_commands);
    return NULL;
}

Value *cli_port_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "port", si, port_commands);
}

#endif

static Value *dir_set_command(CliParserDesc parserDesc, int si);
static Value *dir_get_command(CliParserDesc parserDesc, int si);
static Value *dir_help_command(CliParserDesc parserDesc, int i);

static Prefix dir_commands[] =
{
    {"get", dir_get_command,
        "Print the working dir port path."},
    {"help", dir_help_command,
        "Print this text"},
    {"set", dir_set_command,
        "[\"path\"]  Set working dir path in quotes, e.g. \"/sirius-xm/\""},
    {NULL, NULL, NULL}
};

static Value *dir_set_command(CliParserDesc parserDesc, int si)
{
    Value *arg = cli_parser_get(parserDesc, si);
    if (NULL == arg)
    {
        cli_printf("No Arg, setting working directory to default...");
        strncpy(working_directory,
                SXECLI_DEFAULT_PATH, CLI_ARRAY_SIZE(working_directory) - 1);
    }
    else if (arg->type == VALUE_QSTRING)
    {
        strncpy(working_directory,
                arg->v.s, CLI_ARRAY_SIZE(working_directory) - 1);
    }
    else
    {
        cli_printf("ERROR: Arg is not a quoted string");
    }

    cli_printf("Working directory set to %s", working_directory);
    return NULL;
}

static Value *dir_get_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_printf("Working directory set to %s", working_directory);
    return NULL;
}

static Value *dir_help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(dir_commands);
    return NULL;
}

Value *cli_dir_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "dir", si, dir_commands);
}

Value *cli_epoch_bias_command(CliParserDesc parserDesc, int si)
{
    int epochBias;

    ARG_INT(0, cli_epoch_bias, epochBias);

    if ((epochBias < 0) || (epochBias > 65535))
    {
        cli_parser_error("Invalid argument range [0 ... 65535]");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    sxm_sxe_time_set_epoch_bias((ushort)epochBias);

    return NULL;
}

static Value *baseline_dir_set_command(CliParserDesc parserDesc, int si);
static Value *baseline_dir_get_command(CliParserDesc parserDesc, int si);
static Value *baseline_dir_help_command(CliParserDesc parserDesc, int i);

static Prefix baseline_dir_commands[] =
{
    {"get", baseline_dir_get_command,
        "Print the baseline dir path."},
    {"help", baseline_dir_help_command,
        "Print this text"},
    {"set", baseline_dir_set_command,
        "[\"path\"]  Set baseline dir path in quotes, e.g. \"/sirius-xm/\""},
    {NULL, NULL, NULL}
};

static Value *baseline_dir_set_command(CliParserDesc parserDesc, int si)
{
    Value *arg = cli_parser_get(parserDesc, si);
    if (NULL == arg)
    {
        cli_printf("No Arg, setting baseline directory to default...");
        strncpy(baseline_directory,
                SXECLI_DEFAULT_PATH, CLI_ARRAY_SIZE(baseline_directory) - 1);
    }
    else if (arg->type == VALUE_QSTRING)
    {
        strncpy(baseline_directory,
                arg->v.s, CLI_ARRAY_SIZE(baseline_directory) - 1);
    }
    else
    {
        cli_printf("ERROR: Arg is not a quoted string");
    }

    cli_printf("Baseline directory set to %s", baseline_directory);
    return NULL;
}

static Value *baseline_dir_get_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_printf("Baseline directory set to %s", baseline_directory);
    return NULL;
}

static Value *baseline_dir_help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(baseline_dir_commands);
    return NULL;
}

Value *cli_baseline_dir_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "baseline_dir", si, baseline_dir_commands);
}

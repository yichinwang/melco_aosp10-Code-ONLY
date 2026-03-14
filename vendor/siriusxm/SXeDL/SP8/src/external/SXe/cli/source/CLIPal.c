/************************************************************************
 *                                                                      *
 *            CLI_PAL.C                                                 *
 *            ============                                              *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Test Program for the SXe PAL                                      *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>
#include <sxm_sdk_cli.h>
#include <sxm_pal.h>

/* Forward declaration */
static Value* pal_mkdir_command(CliParserDesc parserDesc, int si);
static Value* pal_nftw_command(CliParserDesc parserDesc, int si);
static Value* pal_rmdir_command(CliParserDesc parserDesc, int si);
static Value* pal_time_command(CliParserDesc parserDesc, int si);
static Value* pal_help_command(CliParserDesc parserDesc, int si);

/* Utility data types */
/** Defines the \ref sxm_nftw call */
typedef struct {
    size_t files; //!< Amount of found files
    size_t folder; //!< Amount of found folders
} CliPalNftwCallbackArg;

/** Declares supported command */
static Prefix commands[] = {
    {"mkdir", &pal_mkdir_command, "[path]. create an empty folder"},
    {"nftw", &pal_nftw_command, "[path] <rev>. walk through the folder, option rev -- stands for the reverse order"},
    {"rmdir", &pal_rmdir_command, "[path]. remove folder"},
    {"time", &pal_time_command, "[mono|rt]. shows current time"},
    {"help", &pal_help_command, "print this text"},
    {NULL, NULL, NULL}
};

/************************************************************************
 *                                                                      *
 *            Commands                                                  *
 *            ========                                                  *
 *                                                                      *
 ************************************************************************/
 /** Create folder via SXe PAL
  * \param[in] parserDesc the parser parameter
  * \param[in] si index for the command parameters
  * \return Value indicating success or failure of the request command.
  */
static Value* pal_mkdir_command(CliParserDesc parserDesc, int si) {
    int rc;
    char* dirPath;

    ARG_QSTRING(0, dir_path, dirPath);
    rc = sxm_mkdir(dirPath);
    if (rc != 0) {
        cli_error("Failed to create folder %s", dirPath);
    }

    CLI_RET_INT(rc);
}

/** The callback function declaration to be called for each file
 * \param[in] path the file system object path
 * \param[in] type the file system object type
 * \param[in] arg the callback argument provided alongside with the callback
 * \retval SXM_PAL_NFTW_CBR_CONTINUE Keep going
 */
static SXMPalNftwCallbackResult_t pal_nftw_command_callback(const char* path,
                                                            SXMPalNftwType_t type,
                                                            void* arg)
{
    CliPalNftwCallbackArg* parg = (CliPalNftwCallbackArg*)arg;
    cli_printf("(%c) %s", (type == SXM_PAL_NFTW_D) ? 'D' : 'F', path);
    if (type == SXM_PAL_NFTW_D) {
        parg->folder++;
    }
    else {
        parg->files++;
    }
    return SXM_PAL_NFTW_CBR_CONTINUE;
}

/** Walk through the folder via SXe PAL
 * \param[in] parserDesc the parser parameter
 * \param[in] si index for the command parameters
 * \return Value indicating success or failure of the request command.
 */
static Value* pal_nftw_command(CliParserDesc parserDesc, int si) {
    int rc;
    char* dirPath;
    char* reverse;
    unsigned int flags = SXM_PAL_NFTW_F_NONE;
    CliPalNftwCallbackArg arg = { 0U, 0U };

    ARG_QSTRING(0, dir_path, dirPath);
    ARG_WORD_OPT(1, reverse, reverse, "");

    if (strcmp("rev", reverse) == 0) {
        flags |= SXM_PAL_NFTW_F_REVERSE;
    }

    rc = sxm_nftw(dirPath, flags, &pal_nftw_command_callback, &arg);
    if (rc != 0) {
        cli_error("Failed to nftw folder %s", dirPath);
    }
    else {
        cli_printf("Found %u folder(s) and %u file(s)", (uint)arg.folder, (uint)arg.files);
    }
    CLI_RET_INT(rc);
}

/** Remove folder via SXe PAL
 * \param[in] parserDesc the parser parameter
 * \param[in] si index for the command parameters
 * \return Value indicating success or failure of the request command.
 */
static Value * pal_rmdir_command(CliParserDesc parserDesc, int si) {
    int rc;
    char *dirPath;

    ARG_QSTRING(0, dir_path, dirPath);
    rc = sxm_rmdir(dirPath, SXM_PAL_RMDIR_F_RECURSIVE);
    if (rc != 0) {
        cli_error("Failed to remove folder %s", dirPath);
    }

    CLI_RET_INT(rc);
}

/** Shows time SXe PAL
 * \param[in] parserDesc the parser parameter
 * \param[in] si index for the command parameters
 * \return Value indicating success or failure of the request command.
 */
static Value* pal_time_command(CliParserDesc parserDesc, int si) {
    SXMResultCode rc = SXM_E_OK;
    char* type;
    SXMPALClockType clockType = SXM_PAL_CLOCK_MONO;

    ARG_WORD(0, type, type);
    if (strcmp(type, "mono") == 0) {
        clockType = SXM_PAL_CLOCK_MONO;
    }
    else if (strcmp(type, "rt") == 0) {
        clockType = SXM_PAL_CLOCK_REAL;
    }
    else {
        rc = SXM_E_INVAL;
    }

    if (rc == SXM_E_OK) {
        SXMTimeSpec ts = { 0, 0 };
        sxm_clock_gettime(clockType, &ts);
        cli_printf("%u.%09lu", ts.tv_sec, ts.tv_nsec);
    }
    else {
        cli_error("Unknown clock type %s", type);
    }

    CLI_RET_INT((int)rc);
}

/** Display help info for movies command.
 * \param[in] parserDesc the parser parameter
 * \param[in] si index for the command parameters
 * \return Value indicating success or failure of the request command.
 */
static Value* pal_help_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

/** The CLI registration function
 * \param[in] parserDesc the parser parameter
 * \param[in] si index for the command parameters
  * \return Value indicating success or failure of the request command.
 */
Value* cli_pal_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "pal", si, commands);
}
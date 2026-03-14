/************************************************************************
 *                                                                      *
 *            Build and Analyse the various SDK files                   *
 *            =======================================                   *
 *                                                                      *
 *  Copyright 2013 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 *    Create and dump tfiles; analyse cfiles                            *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "sdkfiles"

#ifdef SDKFILES_STANDALONE_BUILD

#ifdef _MSC_VER
    #define _CRTDBG_MAP_ALLOC
    #include <stdlib.h>
    #include <crtdbg.h>
#endif

#include <ctype.h>

#include "sdkfiles.h"
#include "sdk_re.h"

/** \name Compiler vs Code compatibility on data types level
 * @{
 */

enum {
    /** \name Command line input options
     * @{
     */
    SDKFILES_CMD_OPT_NONE          = (0x00),
    SDKFILES_CMD_OPT_FEATURE       = (0x01),
    SDKFILES_CMD_OPT_INPUT         = (0x02),
    SDKFILES_CMD_OPT_OUTPUT        = (0x04),
    SDKFILES_CMD_OPT_TFILE         = (0x08),
    SDKFILES_CMD_OPT_CFILE         = (0x10),
    /** @} */

    /** \name Command line options combinations
     * @{
     */
    SDKFILES_CMD_OPTS_BUILD_TFILE  = (SDKFILES_CMD_OPT_FEATURE |
                                      SDKFILES_CMD_OPT_INPUT |
                                      SDKFILES_CMD_OPT_OUTPUT),
    SDKFILES_CMD_OPTS_CHECK_TFILE  = (SDKFILES_CMD_OPT_FEATURE |
                                      SDKFILES_CMD_OPT_TFILE),
    SDKFILES_CMD_OPTS_CHECK_CFILE  = (SDKFILES_CMD_OPT_FEATURE |
                                      SDKFILES_CMD_OPT_CFILE),
    /** @} */

    /** Defines the optimal size of the single string while printing
     * the list of supported formats
     */
    SDKFILES_OUTPUT_DESIRED_LINE_LENGTH = 40,
    /** Defines the start of the filter section */
    SDKFILES_FEATURE_FILTER_SIGN = ':',
    /** Defines the filter items separator */
    SDKFILES_FEATURE_FILTER_SEP  = ',',
    /** Defines the options items separator */
    SDKFILES_FEATURE_PARAM_SEP  = ',',
    /** Defines the option key=value separator */
    SDKFILES_FEATURE_PARAM_KEY_VAL  = '=',
};
/** @} */

/** Defines option description structure */
typedef struct sdkfiles_usage_struct {
    char opt;                   //!< Option name
    const char* argument;       //!< Option argument
    const char* description;    //!< Option description
} SdkfilesUsage;

/** Defines callback argument for \ref usage_intf_lookup() */
typedef struct sdkfiles_usage_lookup_arg_struct {
    size_t idx; //!< The index of currently iterating interface  
    size_t tWritten; //!< Total number of written bytes on the current line
    BOOL isIndented; //!< Indent output to usage format
    SXM_FILE* pOut; //!< Output file
} SdkfilesUsageLookupArg;

typedef struct sdkfiles_make_path {
    const char *path;
    const char *pathBase;
    size_t pathSize;
    BOOL logErrorDetected;
    SXMMutex_t mtx;
} SdkfilesLocalData;

static SdkfilesLocalData gpLocalData = { NULL, NULL, 0U, FALSE, SXM_PAL_MUTEX_INVALID };

/** Defines option description table */
static const SdkfilesUsage gUsageTable[] = {
    { 'd',  "base directory (optional)",
            "        Path to the directory common for all files\n" \
            "        listed in input file(s) parameter. If this\n" \
            "        parameter is not set, input file(s) must\n" \
            "        include full absolute file path.\n" \
            "        This parameter is not applied to file path(s)\n" \
            "        specified within PSV file.\n"
    },
    { 'i',  "semicolon delimited input files(s)",
            "        If base directory parameter is not empty,\n" \
            "        this parameter must include file names\n" \
            "        relative to the base directory.\n" 
    },
    { 'o',  "output file path and template",
            "        Template format: ...*T...*M...*F...\n\n" \
            "        Example: C:/Folder/*T/*M/*F)\n"
    },
    { 'v',  "version",
            "        Force baseline version.\n"
    },
    { 't',  "transaction file path or template",
            "        Analyse a transaction/baseline file.\n"
    },
    { 'c',  "cycle file path or template",
            "        Analyse an engine-cycle file.\n"
    },
    { 'q',  "tql query",
            "        Filter output based on tql.\n"
    },
    { 'p',  "Various options in a comma-separated list",
            "        img-check      -- Enables deep image validation\n"
            "        silence        -- Disable output except warnings and errors [reserved]\n"
            "        warningaserror -- Consider all warn/error as the reason for the tool failure result\n"
            "        jobs=<number>  -- Number of parallel executors allowed where it's supported [reserved]\n"
    },
    { 'h',  "Print description for all options and exit.\n",
            ""
    }
};

/* Forward declarations */
void sdkfiles_log(void *ctx,
                  SxmDebugArea debugArea,
                  SxmDebugType debugType,
                  const char *logTag,
                  const char *extTag,
                  const char *prefix,
                  const char *function,
                  const char *logMessage);
static void print_copyright(void);
static BOOL usage_intf_lookup(const SdkfilesInterface* pIntf, void* pArg);
static void print_supported_formats(SXM_FILE* pFile, BOOL isIndented);
static void usage(char opt, const char* err, ...);
static const SdkfilesInterface* parse_feature(const char* pFeature, SXMSdkfilesServicesFilter* ptFilters);
static void parse_params(const char *pParams, SdkfilesAppParams *pAppParams);
static const char * check_replacement_format(const char *pFormatStr,
                                             const char *pOriginalStr,
                                             size_t *pStrLen,
                                             size_t *pFmtStrLen,
                                             char *pTmpBuff,
                                             size_t tmpBuffSize);
static char *sdkfiles_makepath(char *path,
                               uint pathSize,
                               char type,
                               const char *module,
                               const char *file);

void sdkfiles_log(void *ctx,
                  SxmDebugArea debugArea,
                  SxmDebugType debugType,
                  const char *logTag,
                  const char *extTag,
                  const char *prefix,
                  const char *function,
                  const char *logMessage) {

    SdkfilesLocalData* pLocalData = (SdkfilesLocalData*)ctx;
    UNUSED_VAR(prefix);
    UNUSED_VAR(function);
    UNUSED_VAR(debugArea);

    if ((SXM_DBG_TYPE_WARN == debugType) ||
        (SXM_DBG_TYPE_PLOG == debugType)) {
        sxm_fprintf(sxm_stderr(), "%s|%s|%s|%s\n", logTag, extTag,
                    sxm_sdk_debug_type_text(debugType), logMessage);
        if (sxm_mutex_lock(&pLocalData->mtx) == SXM_EPAL_OK) {
            pLocalData->logErrorDetected = TRUE;
            (void)sxm_mutex_unlock(&pLocalData->mtx);
        }
    }
    else {
        sxm_puts(logMessage);
    }

    return;
}

/** Prints copyright and running version */
static void print_copyright( void ) {
    static BOOL isPrinted = FALSE;
    if (isPrinted == FALSE) {
        sxm_fprintf(sxm_stdout(), "Copyright 2014-%d SiriusXM Satellite Radio.\n", SXE_SW_VER_YEAR);
        sxm_fprintf(sxm_stdout(), "SDKFILES Utility (Major.Minor.Inc): %d.%d.%d\n",
            SXE_SW_VER_MAJOR, SXE_SW_VER_MINOR, SXE_SW_VER_INC);
        sxm_fputs("All Rights Reserved.", sxm_stdout());
        sxm_fputs("Licensed Materials -- Property of SiriusXM Satellite Radio Inc.\n", sxm_stdout());
        sxm_fprintf(sxm_stdout(), "((Fingerprint: %s))\n\n", sxm_sdk_get_fingerprint());

        isPrinted = TRUE;
    }
}

/** Simple lookup callback to print out the whole list of supported interfaces */
static BOOL usage_intf_lookup(const SdkfilesInterface *pIntf, void *pArg) {
    SdkfilesUsageLookupArg *psArg = (SdkfilesUsageLookupArg*)pArg;
    if ((psArg->tWritten == 0) ||
        ((psArg->isIndented) && (psArg->tWritten >= SDKFILES_OUTPUT_DESIRED_LINE_LENGTH))) {
            psArg->tWritten = (size_t)sxm_fprintf(psArg->pOut, "%s%s",
                                                  (psArg->isIndented) ? "\n        " : "",
                                                  pIntf->moduleName);
    }
    else {
        psArg->tWritten += (size_t)sxm_fprintf(psArg->pOut, " | %s", pIntf->moduleName);
    }
    
    ++psArg->idx;
    return TRUE;
}

/* Prints supported formats */
static void print_supported_formats(SXM_FILE *pFile, BOOL isIndented) {
    SdkfilesUsageLookupArg sArg;
    sArg.idx = 0;
    sArg.tWritten = 0U;
    sArg.isIndented = isIndented;
    sArg.pOut = pFile;
    sdkfiles_query_intf_lookup(&usage_intf_lookup, &sArg);
}

/** Print out the usage guidance */
static void usage(char opt, const char *err, ...) {
    va_list va;
    char errs[256];

    print_copyright();

    if (err != NULL) {
        va_start(va, err);
        sxm_vsnprintf(errs, sizeof(errs), err, va);
        errs[255] = '\0';
        va_end(va);
        sxm_fprintf(sxm_stderr(), "ERROR: %s\n\n", errs);
    }

    if (opt == '-') {
        sxm_fputs("Try 'sdkfiles -h' for more information.\n", sxm_stderr());
    }
    else {
        sxm_fputs("usage:  sdkfiles <options>\n", sxm_stderr());
        sxm_fputs("  <options> are:\n", sxm_stderr());
        switch (opt) {
            case 'f':
            case '*': {
                sxm_fputs("    -f  file format\n", sxm_stderr());
                sxm_fputs("        List of allowed file formats:", sxm_stderr());
                print_supported_formats(sxm_stderr(), TRUE);
                sxm_fputs("\n", sxm_stderr());
                sxm_fputs("        or\n", sxm_stderr());
                sxm_fputs("        all:format1[,format2]...[,formatN] \n", sxm_stderr());
            }
            /* no break since '-h' option should be printed */
            default: {
                const SdkfilesUsage *pDescrItr = NULL;
                const SdkfilesUsage * const pDescrEnd = &gUsageTable[ARRAY_SIZE(gUsageTable)];
                for (pDescrItr = &gUsageTable[0]; pDescrItr < pDescrEnd; ++pDescrItr) {
                    if ((opt == '*') || (opt == pDescrItr->opt) || (pDescrItr->opt == 'h')) {
                        sxm_fprintf(sxm_stderr(), "    -%c  %s\n\n", pDescrItr->opt, pDescrItr->argument);
                        if (pDescrItr->description[0] != 0) {
                            sxm_fprintf(sxm_stderr(), "%s\n", pDescrItr->description);
                        }
                    }
                }
            }
        }
    }
    exit(0);
}

/***************************************************************************//**
 * Parses the provided string as the feature command line argument.
 * \note In the case of absent generator in accordance with the filter the function
 *       ignores it and keep processing further.
 * \param[in] pFeature the whole feature-related string to process
 * \param[in] ptFilters the input string to parse
 * \return corresponding feature interface or \c NULL if it's absent
 ******************************************************************************/
static const SdkfilesInterface* parse_feature(const char *pFeature, SXMSdkfilesServicesFilter *ptFilters) {
    const SdkfilesInterface *pIntf = NULL;
    const SdkfilesInterface *pIntfFilter;
    /* check the filters existence */
    char * pSep = strchr(pFeature, SDKFILES_FEATURE_FILTER_SIGN);
    if (pSep == NULL) {
        /* find the interface based on the whole name */
        pIntf = sdkfiles_query_intf_by_name(pFeature);
        /* init the filters by ALL since the filtration was not applied */
        *ptFilters = SXM_SDKFILES_SERVICES_FILTER_ALL;
    }
    else {
        char * pDupFeature = sxm_strdup(pFeature);
        if (pDupFeature != NULL) {
            /* init the filters by NONE since is being applied */
             *ptFilters = SXM_SDKFILES_SERVICES_FILTER_NONE;
            /* find the interface */
            pSep = pDupFeature + (pSep - pFeature);
            *pSep = '\0';
            pIntf = sdkfiles_query_intf_by_name(pDupFeature);
            if (pIntf != NULL) {
                char * pFilters = pSep + 1;
                /* the whole string is a */
                while (pFilters != NULL) {
                    pSep = strchr(pFilters, SDKFILES_FEATURE_FILTER_SEP);
                    if (pSep != NULL) {
                        *pSep = '\0';
                    }
                    pIntfFilter = sdkfiles_query_intf_by_name(pFilters);
                    if (pIntfFilter != NULL) {
                        /* Add the service to the filter */
                        SXM_SDKFILES_SERVICES_FILTER_ADD(*ptFilters, pIntfFilter->serviceType);
                    }
                    else {
                        DEBUG_SDK("There is no type for %s, skip...", pFilters);
                    }
                    pFilters = (pSep != NULL) ? (pSep + 1) : NULL;
                }
            }
            sxe_free(pDupFeature);
        }
        else {
            WARN_SDK("Failed to dup the feature string for tokenizing");
            pIntf = NULL;
        }
    }
    return pIntf;
}

/***************************************************************************//**
 * Parses the provided string as the set of params
 * \param[in] pParams the whole options string to process
 * \param[in,out] pAppParams the application params instance to update
 ******************************************************************************/
static void parse_params(const char * pParams, SdkfilesAppParams *pAppParams) {
    char *params = sxm_strdup(pParams);
    char *tok, *last_tok = params;
    char *value = NULL;
    if (params == NULL) {
        WARN_SDK("Failed to dup the param string for tokenizing");
        return;
    }
    do {
        tok = strchr(last_tok, SDKFILES_FEATURE_PARAM_SEP);
        if (tok != NULL) {
            *tok = '\0';
        }
        /* check if the value exists */
        value = strchr(last_tok, SDKFILES_FEATURE_PARAM_KEY_VAL);
        if (value != NULL) {
            *value++ = '\0';
        }
        /** PROCESS PARAMS **/
        if (strcmp(last_tok, "silent") == 0) {
            pAppParams->is_silent = TRUE;
        }
        else if (strcmp(last_tok, "img-check") == 0) {
            pAppParams->img_check = TRUE;
        }
        else if (strcmp(last_tok, "warningaserror") == 0) {
            pAppParams->warn_as_error = TRUE;
        }
        else if (strcmp(last_tok, "jobs") == 0) {
            if (value == NULL) {
                WARN_SDK("Option 'jobs' required an argument");
            }
            else {
                char *endptr = NULL;
                const long int val = strtol(value, &endptr, 10);
                if (!((val == 0L) && (value == endptr))) {
                    pAppParams->jobs = (uint)val;
                }
            }
        }
        else {
            WARN_SDK("Unknown option '%s'", last_tok);
        }
        last_tok = tok + 1;
    } while (tok != NULL);
    sxm_free(params);
    return;
}

/************************************************************************
 *                                                                      *
 *            SXe File Emulation                                        *
 *            ==================                                        *
 *                                                                      *
 ************************************************************************/
/* The function parses pFormatStr in format :<original>:<replacement>:...
   compares pOriginalStr parameter with <original>.
   The function returns pointer to pOriginalStr
   if it does not match <original> or if pFormatStr format does not correspond
   to the format described above.
   The function returns pointer to <replacement> if pOriginalStr matches <original>.
   pStrLen is populated with the length of the returned string.
   pFmtStrLen is populated with format length counting from the
   opening ':' to the closing ':'. */
static const char * check_replacement_format(const char *pFormatStr,
                                             const char *pOriginalStr,
                                             size_t *pStrLen,
                                             size_t *pFmtStrLen,
                                             char *pTmpBuff,
                                             size_t tmpBuffSize)
{
    *pStrLen = strlen(pOriginalStr);
    *pFmtStrLen = 0;

    /* 1 - seeking for original string */
    if (':' == *pFormatStr) {
        int result;
        SXMRegExpOutput reout;
        /* 1a  - determining start and finish in our search string */
        const char *closing_column;
        const char *start = pFormatStr + 1;

        const char *finish = strchr(pFormatStr, SDKFILES_MAKEPATH_TEMPLATE_SPECIFIER);
        if (finish == NULL) {
            finish = start + strlen(pFormatStr);
        }

        while ((finish > pFormatStr) && (*finish != ':')) {
            --finish;
        }

        *pFmtStrLen = (size_t)(finish - pFormatStr + 1);

        if (finish == pFormatStr) {
            /* looks like no replacement here */
            return pOriginalStr;
        }
        
        result = 0;
        do {
            /* 1a - looking for closing column */
            closing_column = strchr(start, ':');
            if ((closing_column == NULL) || (closing_column > finish)) {
                /* if closing column is farer than finish of format specifier or even does not
                   exist, returning original string pointer */
                return pOriginalStr;
            }

            /* 1b - comparing string between columns to find out original string */
            if (strncmp(start, pOriginalStr, (size_t)(closing_column - start)) == 0) {
                result = 1;
                break;
            }

            /* 1b.1 - since the regular comparison hasn't match anything - let's check via re */
            if (sxm_re_match(start, (size_t)(closing_column - start), pOriginalStr, &reout) == SXM_E_OK) {
                result = -1;
                break;
            }

            /* 1c - moving to next search position. it should be after the replacement string */
            start = strchr(closing_column + 1, ':');
            if (start == NULL) {
                return pOriginalStr;
            }
            ++start;
        } while (start < finish);

        if (result != 0) {
            /* 2 - filling replacement string */
            start = closing_column + 1;
            closing_column = strchr(start, ':');
            if ((closing_column != NULL) && (closing_column <= finish)) {
                if (result > 0) {
                    *pStrLen = (size_t)(closing_column - start);
                    return start;
                }
                if (sxm_re_subst(start, (size_t)(closing_column - start),
                                 pTmpBuff, tmpBuffSize, &reout) == SXM_E_OK) {
                    *pStrLen = strlen(pTmpBuff);
                    return pTmpBuff;
                }
            }
        }
    }

    return pOriginalStr;
}

/***************************************************************************//**
 * The function builds destination path based on function parameters.
 *
 * \note gMakePathParam variable points to direct file path
 * or to the destination path template with following specifiers:
 * ...*T...*M...*F...
 * where *T will be replaced with the type parameter value
 *       *M will be replaced with the module parameter value
 *       *F will be replaced with the file parameter value
 * for example:
 * template "C:\sirius-xm\*T\*M\*F"
 * will result following path for ev DB file:
 * C:\sirius-xm\W\ev\evdb
 *
 * \param[in,out] path buffer used to build the destination path
 * \param[in] pathSize path buffer size in bytes
 * \param[in] type file type
 * \param[in] module module name
 * \param[in] file file name
 *
 * \return destination path pointer
 *
 ******************************************************************************/
static char *sdkfiles_makepath(char *path,
                               uint pathSize,
                               char type,
                               const char *module,
                               const char *file) {
    if ((NULL != module) && (NULL != file)) {
        const char *pInputPtr = gpLocalData.path;
        const char *pSpecifierPtr = NULL;
        char *pNextSlash;
        size_t numPrinted = 0;
        size_t formatPartLen = 0;
        
        char type_str[2] = { '\0', '\0' };
        type_str[0] = type;

        while ('\0' != *pInputPtr) {
            size_t formatLen = 0;
            const char *input = NULL;
            char tmpBuff[SXE_FILE_PATH_MAX_SIZE];
            pSpecifierPtr = strchr(pInputPtr,
                                   SDKFILES_MAKEPATH_TEMPLATE_SPECIFIER);
            if (NULL == pSpecifierPtr) {
                /* No more specifiers found */
                break;
            }

            formatPartLen = (size_t)(pSpecifierPtr - pInputPtr);
            if (formatPartLen >= (pathSize - numPrinted)) {
                WARN_SDK("Insufficient makepath buffer size");
                return NULL;
            }

            /* Print next part */
            strncpy(&path[numPrinted], pInputPtr, formatPartLen);
            numPrinted += formatPartLen;

            /* Move input pointer to the position right after found specifier */
            pInputPtr = pSpecifierPtr + 2;

            /* Print next specifier */
            switch (pSpecifierPtr[1]) {
                case 't':
                case 'T': {
                    input = &type_str[0];
                }
                break;
                
                case 'm':
                case 'M': {
                    input = module;
                }
                break;

                case 'f':
                case 'F': {
                    input = file;
                }
                break;

                default: {
                    WARN_SDK("Invalid path template specifier: '%c'",
                        pSpecifierPtr[1]);
                }
                break;
            }
            if (input == NULL) {
                return NULL;
            }
            pSpecifierPtr = check_replacement_format(&pSpecifierPtr[2],
                                                     input, &formatPartLen,
                                                     &formatLen,
                                                     tmpBuff, sizeof(tmpBuff));
            pInputPtr += formatLen;

            if (formatPartLen >= (pathSize - numPrinted)) {
                WARN_SDK("Insufficient makepath buffer size");
                return NULL;
            }

            /* Print appropriate specifier */
            strncpy(&path[numPrinted], pSpecifierPtr, formatPartLen);
            numPrinted += formatPartLen;
        }

        /* Print the tail if required */
        if ('\0' != *pInputPtr) {
            if (formatPartLen >= (pathSize - numPrinted)) {
                WARN_SDK("Insufficient makepath buffer size");
                return NULL;
            }

            formatPartLen = (size_t)(&gpLocalData.path[gpLocalData.pathSize] - pInputPtr);

            strncpy(&path[numPrinted], pInputPtr, formatPartLen);
            numPrinted += formatPartLen;
        }

        path[numPrinted] = '\0';

        if (gpLocalData.pathBase != NULL) {
            char *pPath = &path[0] + (gpLocalData.pathBase - gpLocalData.path);
            /* At this point let's create the folder structure starting
            * from the first pattern's folder if needed
            */
            pNextSlash = strpbrk(pPath, "/\\");
            while (pNextSlash != NULL) {
                int res;
                const char dil = *pNextSlash;
                *pNextSlash = '\0';
                res = sxm_mkdir(&path[0]);
                *pNextSlash = dil; /* restore */
                if (res != 0) {
                    return NULL;
                }
                pNextSlash = strpbrk(pNextSlash + 1, "/\\");
            };
        }
        return &path[0];
    }

    return NULL;
}

/***************************************************************************//**
*
* SDKFILES Entry Point Function
*
********************************************************************************/
int main(int argc, char *argv[]) {
    int rc = SXM_E_OK;
    uint inputOptions = SDKFILES_CMD_OPT_NONE;
    int ix;
    const SdkfilesInterface *pIntf = NULL;
    SXMSdkfilesServicesFilter tFeatureFilter = SXM_SDKFILES_SERVICES_FILTER_NONE;

    const char *pBuildInput = NULL;
    const char *pBuildOutput = NULL;
    const char *pInputTfile = NULL;
    const char *pInputCfile = NULL;
    const char *pQuery = NULL;
    const char *pBaseDir = NULL;
    int version = -1;

#if defined(_MSC_VER) && defined(_DEBUG)
    /* Get current flag */
    const int tmpFlag = _CrtSetDbgFlag(_CRTDBG_REPORT_FLAG) | _CRTDBG_ALLOC_MEM_DF | _CRTDBG_LEAK_CHECK_DF;
    _CrtSetDbgFlag(tmpFlag);
#endif

    if (argc == 1) {
        usage('-', "Options expected");
    }

    (void)sxm_mutex_init(&gpLocalData.mtx, SXM_MUTEX_TYPE_REGULAR);
    sxm_file_log_init(&sdkfiles_log, &gpLocalData);

    ix = 1;
    while (ix < argc) {
        const char *opt = argv[ix];

        if (*opt != '-') {
            usage('-', "Option expected at '%s'", opt);
        }

        ++opt;
        switch (*opt) {
            case 'f': {
                const char *pFeature;
                if ('\0' != opt[1]) {
                    pFeature = opt + 1;
                } else if ((ix + 1) < argc) {
                    pFeature = argv[++ix];
                } else {
                    pFeature = NULL;
                    usage(*opt, "Value expected after '-f' option");
                }
                pIntf = parse_feature(pFeature, &tFeatureFilter);
                if (pIntf == NULL) {
                    usage(*opt, "Unknown format: %s", pFeature);
                }
                inputOptions |= SDKFILES_CMD_OPT_FEATURE;
            }
            break;

            case 'i': {
                if ('\0' != opt[1]) {
                    pBuildInput = opt + 1;
                } else if ((ix + 1) < argc) {
                    pBuildInput = argv[++ix];
                } else {
                    usage(*opt, "Value expected after '-i' option");
                }
                inputOptions |= SDKFILES_CMD_OPT_INPUT;
            }
            break;

            case 'o': {
                if ('\0' != opt[1]) {
                    pBuildOutput = opt + 1;
                } else if ((ix + 1) < argc) {
                    pBuildOutput = argv[++ix];
                } else {
                    usage(*opt, "Value expected after '-o' option");
                }
                inputOptions |= SDKFILES_CMD_OPT_OUTPUT;
            }
            break;

            case 't': {
                if ('\0' != opt[1]) {
                    pInputTfile = opt + 1;
                } else if ((ix + 1) < argc) {
                    pInputTfile = argv[++ix];
                } else {
                    usage(*opt, "Value expected after '-t' option");
                }
                inputOptions |= SDKFILES_CMD_OPT_TFILE;
            }
            break;

            case 'c': {
                if ('\0' != opt[1]) {
                    pInputCfile = opt + 1;
                } else if ((ix + 1) < argc) {
                    pInputCfile = argv[++ix];
                } else {
                    usage(*opt, "Value expected after '-c' option");
                }
                inputOptions |= SDKFILES_CMD_OPT_CFILE;
            }
            break;

            case 'q': {
                if ('\0' != opt[1]) {
                    pQuery = opt + 1;
                } else if ((ix + 1) < argc) {
                    pQuery = argv[++ix];
                } else {
                    usage(*opt, "Value expected after '-q' option");
                }
            }
            break;

            case 'v': {
                if ('\0' != opt[1]) {
                    version = atoi(opt + 1);
                } else if ((ix + 1) < argc) {
                    version = atoi(argv[++ix]);
                } else {
                    usage(*opt, "Value expected after '-v' option");
                }
            }
            break;

            case 'd': {
                if ('\0' != opt[1]) {
                    pBaseDir = opt + 1;
                } else if ((ix + 1) < argc) {
                    pBaseDir = argv[++ix];
                } else {
                    usage(*opt, "Value expected after '-d' option");
                }
            }
            break;

            case 'p': {
                const char* pParams = NULL;
                if ('\0' != opt[1]) {
                    pParams = opt + 1;
                } else if ((ix + 1) < argc) {
                    pParams = argv[++ix];
                } else {
                    usage(*opt, "Value expected after '-p' option");
                }
                parse_params(pParams, &sdkfiles_instance()->params);
            }
            break;

            case 'h': {
                if (((ix + 1) < argc) && 
                    (!strcmp(argv[ix + 1], "format"))) {
                    print_supported_formats(sxm_stdout(), FALSE);
                    sxm_fprintf(sxm_stdout(), "\n");
                    exit(0);
                }
                else {
                    usage('*', NULL);
                }
            }
            break;

            default: {
                usage('-', "Unknown option '%s'", opt);
            }
            break;
        }

        ix++;
    }

    print_copyright();

    if (0 == (inputOptions & SDKFILES_CMD_OPT_FEATURE)) {
        usage('-', "Missing file format");
    }

    /* Valid inputOptions combinations:
       SDKFILES_CMD_OPTS_BUILD_TFILE
       SDKFILES_CMD_OPTS_CHECK_TFILE
       SDKFILES_CMD_OPTS_CHECK_CFILE */

    sdkfiles_init();

    if (SDKFILES_CMD_OPTS_BUILD_TFILE == inputOptions) {
        const char *pMakePathBase;
        const char *pMakePathBaseClosest;

        gpLocalData.path = gpLocalData.pathBase = NULL;
        gpLocalData.pathSize = 0U;

        /* verifying ouput path - it should contain *T, *M and *F */
        pMakePathBaseClosest = pMakePathBase = strstr(pBuildOutput, "*T");
        if (pMakePathBase != NULL) {
            pMakePathBase = strstr(pBuildOutput, "*M");
            if (pMakePathBase != NULL) {
                if (pMakePathBaseClosest > pMakePathBase) {
                    pMakePathBaseClosest = pMakePathBase;
                }
                pMakePathBase = strstr(pBuildOutput, "*F");
                if (pMakePathBase != NULL) {
                    if (pMakePathBaseClosest > pMakePathBase) {
                        pMakePathBaseClosest = pMakePathBase;
                    }
                    gpLocalData.pathBase = pMakePathBaseClosest;
                }
            }
        }
        if (gpLocalData.pathBase == NULL) {
            usage('-', "Template in output path %s is wrong: it "
                       "should contain *T, *M and *F combinations", pBuildOutput);
        }
        gpLocalData.path = pBuildOutput;
        gpLocalData.pathSize = strlen(gpLocalData.path);

        rc = sdkfiles_build_tfile(pIntf, tFeatureFilter, &sdkfiles_makepath,
                                  pBuildInput, pBuildOutput, pBaseDir, version);
    }
    else if ((SDKFILES_CMD_OPTS_CHECK_TFILE == inputOptions) &&
                (NULL != pIntf->tfileCheckFunc)) {
        sxm_printf("Checking DB File: %s\n", pInputTfile);
        gpLocalData.path = pInputTfile;
        gpLocalData.pathSize = strlen(gpLocalData.path);
        pIntf->tfileCheckFunc(pQuery, sdkfiles_makepath);
    }
    else if ((SDKFILES_CMD_OPTS_CHECK_CFILE == inputOptions) &&
                (NULL != pIntf->cfileCheckFunc)) {
        sxm_printf("Checking Cycle File: %s\n", pInputCfile);
        gpLocalData.path = pInputCfile;
        gpLocalData.pathSize = strlen(gpLocalData.path);
        pIntf->cfileCheckFunc(sdkfiles_makepath);
    }
    else {
        usage('-', "Invalid options for '%s' format.",
              pIntf ? pIntf->moduleName : "(unknown)");
    }

    sdkfiles_uninit();
    (void) sxm_mutex_destroy(&gpLocalData.mtx);

    return ((SXM_E_OK != rc) ||
            ((TRUE == gpLocalData.logErrorDetected) &&
             (TRUE == sdkfiles_params()->warn_as_error))) ? EXIT_FAILURE : EXIT_SUCCESS;
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

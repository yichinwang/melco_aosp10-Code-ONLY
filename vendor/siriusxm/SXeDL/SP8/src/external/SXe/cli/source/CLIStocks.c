/************************************************************************
 *                                                                      *
 *            CLI STOCKS.C                                              *
 *            ============                                              *
*                                                                       *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
*                                                                       *
 *    Test Program for the SXM Stocks SDK                               *
*                                                                       *
 ************************************************************************/

#include "sxm_build.h"

#if SXM_USE_STOCKS
#include "sxm_stocks.h"
#include "sxm_sdk_cli.h"

#define CLISTOCKS_MONITOR_SIZE (20)

typedef struct
{
    int since_last_extraction;
    int total;
} CLIStocksDataNotifyCounter;

typedef struct
{
    ushort index;
    CLIStocksDataNotifyCounter notifier;
    SXMStockObject obj;
} CLIStockObject;

typedef struct
{
    int total;
    SXM_FILE *file;
} CLIStockSymbolsLoop;

typedef struct
{
    CLIStockObject quotes[CLISTOCKS_MONITOR_SIZE];
    int quotesSize;
    int quotesIter;

    CLIStocksDataNotifyCounter tables;
    CLIStocksDataNotifyCounter data_provider;
} CLIStocksService;

static CLIStocksService cliService;


static Value *stocks_begin_command(CliParserDesc parserDesc, int si);
static Value *stocks_debug_command(CliParserDesc parserDesc, int si);
static Value *stocks_end_command(CliParserDesc parserDesc, int si);
static Value *stocks_extract_command(CliParserDesc parserDesc, int si);
static Value *stocks_help_command(CliParserDesc parserDesc, int);
static Value *stocks_get_provider_info_command(CliParserDesc parserDesc, int si);
static Value *stocks_get_index_command(CliParserDesc parserDesc, int si);
static Value *stocks_modify_command(CliParserDesc parserDesc, int si);
static Value *stocks_remove_command(CliParserDesc parserDesc, int si);
static Value *stocks_request_command(CliParserDesc parserDesc, int si);
static Value *stocks_restore_command(CliParserDesc parserDesc, int si);
static Value *stocks_start_command(CliParserDesc parserDesc, int si);
static Value *stocks_status_command(CliParserDesc parserDesc, int si);
static Value *stocks_stop_command(CliParserDesc parserDesc, int si);
static Value *stocks_get_symbol_command(CliParserDesc parserDesc, int si);
static Value *stocks_get_symbols_command(CliParserDesc parserDesc, int si);
static Value *stocks_get_symbols_version_command(CliParserDesc parserDesc, int si);

static Prefix commands[] = {
    {"begin", stocks_begin_command, "start extraction"},
    {"debug", stocks_debug_command, "[N]. set debug level"},
    {"end", stocks_end_command, "end extraction"},
    {"extract", stocks_extract_command, "[index] extract message"},
    {"help", stocks_help_command, "print this text"},
    {"index", stocks_get_index_command,"[name] maps symbol stock to index"},
    {"info", stocks_get_provider_info_command, "shows data provider info"},
    {"modify", stocks_modify_command, "[id1, id2, ...] modify current request"},
    {"remove", stocks_remove_command, "remove currently active request"},
    {"request", stocks_request_command, "[id1, id2, ...] submit a request"},
    {"restore", stocks_restore_command, "Restore Default Images and Database."},
    {"start", stocks_start_command, "[debug].  start the SXM stocks service"},
    {"status", stocks_status_command, "show the status of the SXM stocks module"},
    {"stop", stocks_stop_command, "stop the SXM stocks service"},
    {"symbol", stocks_get_symbol_command, "[index] maps stock index to symbol"},
    {"symbols", stocks_get_symbols_command, "[-p=prefix] [-f=path] gives list of symbols"},
    {"version", stocks_get_symbols_version_command, "gives version of the symbol tables set"},
    {NULL, NULL, NULL}
};

static void callback_stocks(int type, int param)
{
    if (type == SXM_CALLBACK_STOCKS)
    {
        if (param == SXM_STOCKS_DATA_PROVIDER)
        {
            cli_printf("STOCKS: data provider information is changed");
            ++cliService.data_provider.since_last_extraction;
            ++cliService.data_provider.total;
        }
        else if (param == SXM_STOCKS_SYMBOLS_TABLE)
        {
            cli_printf("STOCKS: stock symbol tables are changed");
            ++cliService.tables.since_last_extraction;
            ++cliService.tables.total;
        }
    }
    else
    {
        cli_print_status("SXMStocks", type, param);
    }
}

static void notify_stocks(ptr handle, ushort index, ptr ctx)
{
    int iter;
    CLIStocksService *cliSvc = (CLIStocksService*)ctx;
    CLIStockObject *quote = &cliSvc->quotes[0];

    cli_printf("STOCKS [%p]: price for #%d is changed", handle, (int)index);

    for(iter = 0; iter < cliSvc->quotesSize; ++iter, ++quote)
    {
        if (quote->index == index)
        {
            ++quote->notifier.since_last_extraction;
            ++quote->notifier.total;
            break;
        }
    }
}

static BOOL symbols_callback(ushort index, const char *name, byte s, ptr ctx)
{
    char name_out[9];
    CLIStockSymbolsLoop *loop = (CLIStockSymbolsLoop *)ctx;

    ++loop->total;

    memcpy(name_out, name, s);
    name_out[s] = '\0';

    if (loop->file)
    {
        sxm_fprintf(loop->file, "%d,%s\n", index, name_out);
    }
    else
    {
        cli_printf("%5d -> %8s", index, name_out);
    }

    return TRUE;
}

static Value *stocks_begin_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, stocks_begin, VALUE_HANDLE_STOCKS_REQ, handle);

    if ((rc = sxm_stocks_begin(handle)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_begin", rc);
    }
    else
    {
        cliService.quotesIter = 0;
    }
    CLI_RET_INT(rc);
}

static Value *stocks_debug_command(CliParserDesc parserDesc, int si)
{
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_stocks_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_stocks_set_debug", rc);

    CLI_RET_INT(rc);
}

static Value *stocks_end_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, stocks_end, VALUE_HANDLE_STOCKS_REQ, handle);

    if ((rc = sxm_stocks_end(handle)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_end", rc);
    }
    else
    {
        cliService.quotesIter = 0;
    }

    CLI_RET_INT(rc);
}

static Value *stocks_extract_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int index;
    CLIStockObject tmpObj;
    CLIStockObject *quote = &tmpObj;
    ptr handle;

    ARG_HANDLE(0, stocks_extract, VALUE_HANDLE_STOCKS_REQ, handle);

    memset(&tmpObj, 0, sizeof(tmpObj));

    // Do the check whether the command has been called with argument
    rc = cli_parser_get_int(parserDesc, si + 1, &index);
    if (!rc)
    {
        if (cliService.quotesIter >= cliService.quotesSize)
        {
            cli_printf("No more symbols to extract");
            rc = SXM_E_NOENT;
        }
        else
        {
            quote = &cliService.quotes[cliService.quotesIter++];
        }
    }
    else
    {
        quote->index = (ushort)index;
    }

    if (rc == SXM_E_OK)
    {
        rc = sxm_stocks_extract(handle, quote->index, &quote->obj);
        if (rc == SXM_E_OK)
        {
            if (!quote->obj.valid)
            {
                cli_printf("(%s) %8s (#%5d) => %8s (%s)\t[%d of %d hit(s)]",
                    (quote->notifier.since_last_extraction ? "*" : " "),
                    &quote->obj.symbol[0], quote->obj.index,
                    "N/A", "N/A",
                    quote->notifier.since_last_extraction,
                    quote->notifier.total);
            }
            else
            {
                cli_printf("(%s) %8s (#%5d) => %5d.%02d (%c%d.%02d)\t[%d of %d hit(s)]",
                    (quote->notifier.since_last_extraction ? "*" : " "),
                    &quote->obj.symbol[0], quote->obj.index,
                    quote->obj.price / 100, quote->obj.price % 100,
                    (quote->obj.change < 0 ? '-' : (quote->obj.change > 0 ? '+' : '=')),
                    abs(quote->obj.change) / 100, abs(quote->obj.change) % 100,
                    quote->notifier.since_last_extraction,
                    quote->notifier.total);
            }

            // Just in case if the user's value exists in the app's set
            // we may want to update it
            if (quote == &tmpObj)
            {
                ushort iter;
                for (quote = &cliService.quotes[0], iter = 0;
                    iter < cliService.quotesSize; ++iter, ++quote)
                {
                    if (quote->index == tmpObj.index)
                    {
                        *quote = tmpObj;
                        break;
                    }
                }
            }

            quote->notifier.since_last_extraction = 0;
        }
        else if (rc == SXM_E_NOENT)
        {
            cli_printf("Symbol #%d is not a part of the collection", quote->index);
        }
        else
        {
            cli_sdk_error("sxm_stocks_extract", rc);
        }
    }

    CLI_RET_INT(rc);
}

static Value *stocks_get_provider_info_command(CliParserDesc parserDesc, int si)
{
    int rc;
    char out[128];

    UNUSED_VAR(si);

    rc = sxm_stocks_get_provider_info(out, sizeof(out));
    if (rc == SXM_E_OK)
    {
        cli_printf("Data provide: \'%s\' [%d of %d hit(s)]",
            out,
            cliService.data_provider.since_last_extraction,
            cliService.data_provider.total);
        cliService.data_provider.since_last_extraction = 0;
    }
    else if (rc == SXM_E_NOENT)
    {
        cli_printf("There is no provider's data");
    }
    else
    {
        cli_sdk_error("sxm_stocks_get_provider_info", rc);
    }

    CLI_RET_INT(rc);
}

static Value *stocks_get_index_command(CliParserDesc parserDesc, int si)
{
    int rc;
    ushort index;
    const char *name;

    name = cli_parser_get_qstring(parserDesc, si);
    rc = sxm_stocks_get_index(name, &index);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_get_index", rc);
    }
    else
    {
        cli_printf("Symbol \"%s\" has index %d", name, index);
    }

    CLI_RET_INT(rc);
}

static Value *stocks_modify_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int index;
    ushort ids[CLISTOCKS_MONITOR_SIZE];
    ptr handle;

    ARG_HANDLE(0, stocks_modify, VALUE_HANDLE_STOCKS_REQ, handle);

    memset(cliService.quotes, 0, sizeof(cliService.quotes));
    cliService.quotesSize = 0;

    while (cli_parser_get_int(parserDesc, ++si, &index) &&
           (cliService.quotesSize <
                   (int)(sizeof(cliService.quotes) / sizeof(cliService.quotes[0]))))
    {
        cliService.quotes[cliService.quotesSize].index = (ushort)index;
        ids[cliService.quotesSize++] = (ushort)index;
    }

    if ((rc = sxm_stocks_modify(handle, ids, (ushort)cliService.quotesSize)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_modify", rc);
    }
    CLI_RET_INT(rc);
}

static Value *stocks_request_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int index;
    ptr req;
    ushort ids[CLISTOCKS_MONITOR_SIZE];

    memset(&cliService, 0, sizeof(cliService));

    while (cli_parser_get_int(parserDesc, si++, &index) &&
        (cliService.quotesSize <
                (int)(sizeof(cliService.quotes) / sizeof(cliService.quotes[0]))))
    {
        cliService.quotes[cliService.quotesSize].index = (ushort)index;
        ids[cliService.quotesSize++] = (ushort)index;
    }

    rc = sxm_stocks_request(ids, (ushort)cliService.quotesSize,
                            notify_stocks, &cliService, &req);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_request", rc);
        req = NULL;
    }

    CLI_RET_HANDLE(VALUE_HANDLE_STOCKS_REQ, req);
}

static Value *stocks_restore_command(CliParserDesc parserDesc, int si)
{
    int rc = SXM_E_OK;
    SXMStatus status;
    UNUSED_VAR(si);
    
    // Check SDK status since the service will use makepath to gather the file
    // path and it's better to use the same method for file deletion.
    sxm_sdk_status(&status);
    if (status.service != SXM_SERVICE_OK)
    {
        cli_printf("SDK has not been initialized, thus cannot "
                   "proceed with restore operation");
        rc = SXM_E_ERROR;
    }
    else
    {
        int debug_level = 0;

        // Check the status to re-run service is needed
        sxm_stocks_status(&status);
        if (status.service != SXM_SERVICE_STOPPED)
        {
            cli_printf("Stopping the Stocks service");
            sxm_stocks_get_debug(&debug_level);
            rc = sxm_stocks_stop();
            if (rc)
            {
                cli_stoplist_remove(sxm_stocks_stop);
            }
        }

        if (rc == SXM_E_OK)
        {
            char toDirectory[MAX_FILENAME_SIZE] = "";
            cli_makepath(toDirectory, MAX_FILENAME_SIZE, 'W', "stocks", "");
            rc = sxm_rmdir(toDirectory, SXM_PAL_RMDIR_F_RECURSIVE);
            if (rc != 0)
            {
                cli_printf("Cannot remove Stocks DB file");
                rc = SXM_E_ERROR;
            }
            else
            {
                // Copy new DB back
                char fromDirectory[MAX_FILENAME_SIZE] = "";
                cli_baseline_makepath(fromDirectory, MAX_FILENAME_SIZE, 'W', "stocks", "");
                rc = copydir(toDirectory, fromDirectory);
                if (rc != SXM_E_OK)
                {
                    cli_sdk_error("Failed to restore default db", rc);
                }
            }
            if ((rc == SXM_E_OK) && (status.service == SXM_SERVICE_OK))
            {
                cli_printf("Starting the service");
                rc = sxm_stocks_start(callback_stocks, debug_level);
                if (rc != SXM_E_OK)
                {
                    cli_sdk_error("Failed to re-start service", rc);
                }
                else
                {
                    cli_stoplist_push(sxm_stocks_stop);
                }
            }
        }
        else
        {
            cli_sdk_error("Factory Default restore failed", rc);
        }
    }
    
    CLI_RET_INT(rc);
}

static Value *stocks_remove_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, stocks_remove, VALUE_HANDLE_STOCKS_REQ, handle);

    if ((rc = sxm_stocks_remove(handle)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_remove", rc);
    }
    else
    {
        memset(&cliService, 0, sizeof(cliService));
    }
    CLI_RET_INT(rc);
}

static Value *stocks_start_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);
    if ((rc = sxm_stocks_start(callback_stocks, level)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_start", rc);
    }
    else
    {
        cli_stoplist_push(sxm_stocks_stop);
    }
    CLI_RET_INT(rc);
}

static Value *stocks_status_command(CliParserDesc parserDesc, int si)
{
    SXMStatus status;
    int rc = sxm_stocks_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *stocks_stop_command(CliParserDesc parserDesc, int si)
{
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_stocks_stop()) != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_stop", rc);
    }
    else
    {
        cli_stoplist_remove(sxm_stocks_stop);
        memset(&cliService, 0, sizeof(cliService));
    }
    CLI_RET_INT(rc);
}

static Value *stocks_get_symbol_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int index;

    rc = cli_parser_get_int(parserDesc, si, &index);
    if (!rc)
    {
        cli_parser_error("not enough arguments");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
    else
    {
        char out[9];

        rc = sxm_stocks_get_symbol((ushort)index, out, sizeof(out));
        if (rc != SXM_E_OK)
        {
            cli_sdk_error("sxm_stocks_get_symbol", rc);
        }
        else
        {
            cli_printf("Index %d has name \"%s\"", index, out);
        }
    }

    CLI_RET_INT(rc);
}

static Value *stocks_get_symbols_command(CliParserDesc parserDesc, int si)
{
    int rc = SXM_E_INVAL;
    char *arg;
    char prefix[SXM_STOCK_SYMBOL_NAME_LEN_MAX + 1];
    CLIStockSymbolsLoop loop;

    memset(&loop, 0, sizeof(loop));
    memset(prefix, 0, sizeof(prefix));

    while ((arg = cli_parser_get_qstring(parserDesc, si++)) != NULL)
    {
        if (memcmp(arg, "-p=", 3) == 0)
        {
            strncpy(prefix, arg + 3, sizeof(prefix) - 1);
        }
        if (memcmp(arg, "-f=", 3) == 0)
        {
            if (loop.file)
            {
                cli_sdk_error("invalid argument", rc);
                break;
            }
            else
            {
                loop.file = sxm_fopen(arg + 3, "wb");
            }
        }
    }

    rc = sxm_stocks_get_symbols((prefix[0] ? prefix : NULL),
                                symbols_callback, &loop);

    if (loop.file)
    {
        sxm_fclose(loop.file);
    }

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_get_symbols", rc);
    }
    else
    {
        cli_printf("Found %d symbol(s)\n", loop.total);
    }

    CLI_RET_INT(rc);
}

static Value *stocks_get_symbols_version_command(CliParserDesc parserDesc, int si)
{
    int rc;
    uint version;

    UNUSED_VAR(si);

    if ((rc = sxm_stocks_get_symbols_version(&version)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_stocks_get_symbols_version", rc);
    }
    else
    {
        cli_printf("Version is %d", version);
    }
    CLI_RET_INT(rc);
}

static Value *stocks_help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_stocks_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "stocks", si, commands);
}

#endif

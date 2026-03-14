/************************************************************************
 *                                                                      *
 *            CLI_EPG.C                                                 *
 *            =========                                                 *
 *                                                                      *
 *  Copyright 2013 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 *    Test Program for the SXM Epg SDK                                  *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>
#if SXM_USE_EPG
#include <sxm_epg.h>
#include <sxm_sdk_cli.h>

static void callback_epg(int type, int param)
{
    cli_print_status("Epg", type, param);
}

static void update_epg(ptr dummy, byte day)
{
    UNUSED_VAR(dummy);

    cli_printf("\n===== EPG UPDATE FOR DAY %u =====\n", day);
}

void show_epg(SXMEPGProgram *pProg)
{
    SXMTime decodedTime;

    sxm_time_decode(pProg->start_time, &decodedTime);

    cli_printf("----------------------------------------------");

    cli_printf("Program Name:   %s", pProg->spname);

    cli_printf("DATE (EPOCH):   %02u/%02u/%04u (%u)",
        decodedTime.mon, decodedTime.day, decodedTime.year,
        sxm_time_epoch_from_time(pProg->start_time));

    cli_printf("START (UTC):    %02u/%02u/%04u %02u:%02u:%02u",
        decodedTime.mon, decodedTime.day, decodedTime.year,
        decodedTime.hour, decodedTime.min, decodedTime.sec);

    sxm_time_decode((pProg->start_time + pProg->duration), &decodedTime);
    cli_printf("END (UTC):      %02u/%02u/%04u %02u:%02u:%02u",
        decodedTime.mon, decodedTime.day, decodedTime.year,
        decodedTime.hour, decodedTime.min, decodedTime.sec);

    cli_printf("Channel SID:    %u", pProg->sid);

    cli_printf("Series ID:      %u", pProg->series_id);

    cli_printf("Program ID:     %u", pProg->program_id);

    cli_printf("Flags:          0x%04X", pProg->flags);

    cli_printf("Recording:      %d", pProg->eRecordingOption);

    cli_printf("Long Name:      %s", pProg->lpname);

    cli_printf("Series Desc:    %s", pProg->sdesc);

    cli_printf("Program Desc:   %s", pProg->pdesc);

    if (pProg->original_air_date != (uint)-1)
    cli_printf("Original Epoch: %u", pProg->original_air_date);
    else
    cli_printf("Original Epoch: N/A");

    cli_printf("Num Topics:     %u", pProg->tcnt);
}

static Value *help_command(CliParserDesc, int);

static Value *epg_begin_command(CliParserDesc parserDesc, int si)
{
    int sid, day, rc;

    ARG_INT(0, epg begin, sid);
    ARG_INT(1, epg begin, day);

    rc = sxm_epg_begin((byte)day, (ushort)sid);
    if (rc != SXM_E_OK)
    {
        if (rc == SXM_E_NOENT)
        {
            cli_printf("NO EPG DATA AVAILABLE");
        }
        else
        {
            cli_sdk_error("sxm_epg_begin", rc);
        }
    }

    CLI_RET_INT(rc);
}

static Value *epg_debug_command(CliParserDesc parserDesc, int si)
{
    int rc, level = 0;

    ARG_DEBUG_LEVEL(0, epg debug, level);

    rc = sxm_epg_set_debug(level);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_epg_set_debug", rc);
    }

    CLI_RET_INT(rc);
}

static Value *epg_end_command(CliParserDesc parserDesc, int si)
{
    int rc = sxm_epg_end();

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_epg_end", rc);
    }

    CLI_RET_INT(rc);
}

static Value *epg_extract_command(CliParserDesc parserDesc, int si)
{
    int rc;
    SXMEPGProgram ret;

    UNUSED_VAR(si);

    rc = sxm_epg_extract_program(&ret);
    if (rc == SXM_E_OK)
    {
        show_epg(&ret);
    }
    else if (rc == SXM_E_NOENT)
    {
        cli_printf("NO MORE EPG DATA AVAILABLE");
    }
    else
    {
        cli_sdk_error("sxm_epg_extract_program", rc);
    }

    CLI_RET_INT(rc);
}

static Value *epg_get_command(CliParserDesc parserDesc, int si)
{
    int sid, day, rc;
    uint time;
    SXMEPGProgram ret;

    ARG_INT(0, epg get, sid);
    ARG_INT(1, epg get, day);
    ARG_UINT(2, epg get, time);

    rc = sxm_epg_get_program((byte)day, (ushort)sid, time, &ret);
    if (rc == SXM_E_OK)
    {
        show_epg(&ret);
    }
    else if (rc == SXM_E_NOENT)
    {
        cli_printf("NO EPG DATA AVAILABLE");
    }
    else
    {
        cli_sdk_error("sxm_epg_get_program", rc);
    }

    CLI_RET_INT(rc);
}

static Value *epg_now_command(CliParserDesc parserDesc, int si)
{
    int sid;
    SXMTime_t timeSeconds;
    SXMTime decodedTime;
    int rc;
    SXMEPGProgram ret;

    ARG_INT(0, epg now, sid);

    // Get current time UTC
    timeSeconds = (uint) sxm_time_now_utc();
    if (0 == timeSeconds)
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("sxm_time_now_utc", rc);
        CLI_RET_INT(rc);
    }

    sxm_time_decode(timeSeconds, &decodedTime);

    cli_printf("CURRENT DATE & TIME (UTC): %02u/%02u/%04u %02u:%02u:%02u",
        decodedTime.mon, decodedTime.day, decodedTime.year,
        decodedTime.hour, decodedTime.min, decodedTime.sec);

    // Calculate number of seconds from the beginning of the day
    timeSeconds -=
        sxm_time_epoch_to_time(sxm_time_epoch_from_time(timeSeconds));

    rc = sxm_epg_get_program(0, (ushort)sid, (uint)timeSeconds, &ret);
    if (rc == SXM_E_OK)
    {
        show_epg(&ret);
    }
    else if (rc == SXM_E_NOENT)
    {
        cli_printf("NO EPG DATA AVAILABLE");
    }
    else
    {
        cli_sdk_error("sxm_epg_get_program", rc);
    }

    CLI_RET_INT(rc);
}

static Value *epg_request_command(CliParserDesc parserDesc, int si)
{
    int rc = sxm_epg_request(update_epg, NULL);

    UNUSED_VAR(si);

    if (rc!= SXM_E_OK)
    {
        cli_sdk_error("sxm_epg_request", rc);
    }

    CLI_RET_INT(rc);
}

static Value *epg_start_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int numDays = 0;
    int level = 0;

    ARG_INT(0, epg start, numDays);
    cli_parser_get_debug_level(parserDesc, si + 1, &level);

    rc = sxm_epg_start((byte)numDays, callback_epg, level);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_epg_start", rc);
    }
    else 
    {
        cli_stoplist_push(sxm_epg_stop);
    }
    CLI_RET_INT(rc);
}

static Value *epg_schedule_command(CliParserDesc parserDesc, int si)
{
    int day, sid, rc;
    SXMEPGProgram ret;

    ARG_INT(0, epg schedule, day);
    ARG_INT(1, epg schedule, sid);

    rc = sxm_epg_begin((byte)day, (ushort)sid);
    if (rc != SXM_E_OK)
    {
        if (rc == SXM_E_NOENT)
        {
            cli_printf("NO EPG DATA AVAILABLE");
        }
        else
        {
            cli_sdk_error("sxm_epg_begin", rc);
        }

        CLI_RET_INT(rc);
    }

    while ((rc = sxm_epg_extract_program(&ret)) == SXM_E_OK)
    {
        show_epg(&ret);
    }

    if (SXM_E_NOENT != rc)
    {
        cli_sdk_error("sxm_epg_extract_program", rc);
    }

    if ((rc = sxm_epg_end()) != SXM_E_OK)
    {
        cli_sdk_error("sxm_epg_end", rc);
    }

    CLI_RET_INT(rc);
}

static Value *epg_status_command(CliParserDesc parserDesc, int si)
{
    SXMStatus status;
    int rc = sxm_epg_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_epg_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *epg_stop_command(CliParserDesc parserDesc, int si)
{
    int rc = sxm_epg_stop();

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_epg_stop", rc);
    }
    else
    {
        cli_stoplist_remove(sxm_epg_stop);
    }

    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"help",        help_command,               "                       print this text"},
    {"start",       epg_start_command,          "[numDays] <debug>      start the EPG service"},
    {"status",      epg_status_command,         "                       show the status of the EPG module"},
    {"stop",        epg_stop_command,           "                       stop the EPG service"},
    {"request",     epg_request_command,        "                       submit a request"},
    {"begin",       epg_begin_command,          "[sid] [day]            start an extraction"},
    {"extract",     epg_extract_command,        "                       extract the next record"},
    {"end",         epg_end_command,            "                       end the extraction"},
    {"get",         epg_get_command,            "[sid] [day] [time]     extract a single record"},
    {"now",         epg_now_command,            "[sid]                  show what's on now"},
    {"schedule",    epg_schedule_command,       "[day] [sid]            show the schedule for day and sid"},
    {"debug",       epg_debug_command,          "[debug]                change the debug level on the EPG module"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_epg_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "epg", si, commands);
}

#endif // SXM_USE_EPG

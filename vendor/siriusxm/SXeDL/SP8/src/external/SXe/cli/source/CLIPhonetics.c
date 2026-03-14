/************************************************************************
*                                                                      *
*            CLI_PHONETICS.C                                           *
*            =========                                                 *
*                                                                      *
*                                 Copyright 2013 Sirius XM Radio, Inc. *
*                                                 All Rights Reserved. *
*               Licensed Materials - Property of Sirius XM Radio, Inc. *
*                                                                      *
*    Test Program for the SXM Phonetics SDK                            *
*                                                                      *
************************************************************************/
#include <sxm_build.h>
#if SXM_USE_PHONETICS
#include <sxm_phonetics.h>
#include <sxm_sdk_cli.h>

static SXMPhnObject phn;

// these table must be kept in order
static const char *lang[3] = {"English", "Spanish", "French"};
static const char *table[SXM_PHN_TABLE_COUNT] = {
    "Channel", "Category", "Traffic", "Teams", "Leagues", "IChannel", "ICategory"};

    static void request_phonetics(SXM_PHN_TABLES tid, uint ver) {
        cli_printf("Phonetics: Table ID: %d Version: %d",
            tid, ver);
    }

    static void callback_phonetics(int type, int param) {
        cli_print_status("Phonetics", type, param);
    }

    static void display(SXMPhnObject *pPhn, size_t cap) {
        int i;

        cli_printf("Phonetics %s TABLE, version %d, (capacity %d)",
            table[pPhn->tid], pPhn->version, cap);
        cli_printf("id:%d", pPhn->id);
        if ((strcmp(table[pPhn->tid], "Teams")) == 0)
            cli_printf("League List: %s ", pPhn->lgl);
        if ((strcmp(table[pPhn->tid], "ICategory")) == 0)
            cli_printf("ICategory Type: %s ",
            pPhn->type == SXM_PHN_ICAT_TYPE_CATEGORY ? "Category" : "Super Category");
        cli_printf("SAMPA primary:      %s (%s) ",
            pPhn->sampa, lang[pPhn->lang]);

        for(i=0; i<7; i++) { 
            if (pPhn->other[i].sampa[0])
                cli_printf("SAMPA alternate(%d): %s (%s) ",
                i+1, pPhn->other[i].sampa, lang[pPhn->other[i].lang]);
            else
                cli_printf("SAMPA alternate(%d): %s", i+1, "NONE");
        }
    }

    static Value *help_command(CliParserDesc, int);

    static Value *phonetics_set_debug_command(CliParserDesc parserDesc, int si) {
        int level = 0;
        int rc;

        cli_parser_get_debug_level(parserDesc, si, &level);

        if ((rc = sxm_phn_set_debug(level)) != SXM_E_OK)
            cli_sdk_error("sxm_phn_set_debug", rc);

        CLI_RET_INT(rc);
    }

    static Value *phonetics_get_debug_command(CliParserDesc parserDesc, int si) {
        int level;
        int rc;

        cli_parser_get_int(parserDesc, si, &level);

        if ((rc = sxm_phn_get_debug(&level)) != SXM_E_OK)
            cli_sdk_error("sxm_phn_get_debug", rc);
        else
            cli_printf("phn debug level:(0x%08x)", level);

        CLI_RET_INT(rc);
    }

    static Value *phonetics_tables_command(CliParserDesc parserDesc, int si) {
        SXMPhnTables tables;
        int rc, i;

        cli_parser_get_int(parserDesc, si, (int *)&tables);

        if ((rc = sxm_phn_tables(&tables)) != SXM_E_OK)
            cli_sdk_error("sxm_phn_tables", rc);
        else {
            cli_printf(" <<<<<<<<<< TABLE DEFINITIONS >>>>>>>>>>");
            for (i = SXM_PHN_TABLE_FIRST; i < SXM_PHN_TABLE_COUNT; i++) {
                if (tables.td.labels[i] == 0)
                    cli_printf("%s Table Definition: NONE", table[i]);
                else
                    cli_printf("%s Table Definition (version=%d) (%d labels)",
                    table[i], tables.td.version[i],
                    tables.td.labels[i]);
            }
            cli_printf(" <<<<<<<<<< DATABASE TABLES >>>>>>>>>>");
            for (i = SXM_PHN_TABLE_FIRST; i < SXM_PHN_TABLE_COUNT; i++) {
                if (tables.td.autrack[i] == 0)
                    cli_printf("%s Table Database (active version=%d)",
                    table[i], tables.tbl.curver[i]);
                else
                    cli_printf("%s Table Database (active version=%d)"
                    " (updating to version %d (0x%x/0x%x))",
                    table[i], tables.tbl.curver[i],
                    tables.tbl.newver[i],
                    tables.td.autrack[i], tables.td.aumask[i]);
            }
        }
        CLI_RET_INT(rc);
    }

    static Value *phonetics_start_command(CliParserDesc parserDesc, int si) {
        int rc;
        int level = 0;

        cli_parser_get_debug_level(parserDesc, si, &level);

        if ((rc = sxm_phn_start(callback_phonetics, level)) != 0)
            cli_sdk_error("sxm_phn_start", rc);
        else
            cli_stoplist_push(sxm_phn_stop);

        CLI_RET_INT(rc);
    }

    static Value *phonetics_status_command(CliParserDesc parserDesc, int si) {

        SXMStatus status;
        int rc = sxm_phn_status(&status);

        UNUSED_VAR(si);

        if (rc != SXM_E_OK)
        {
            cli_sdk_error("sxm_phn_status", rc);
        }
        else
        {
            show_status(&status);
        }

        CLI_RET_INT(rc);
    }

    static Value *phonetics_stop_command(CliParserDesc parserDesc, int si) {
        int rc;

        UNUSED_VAR(si);

        if ((rc = sxm_phn_stop()) != SXM_E_OK)
            cli_sdk_error("sxm_phn_stop", rc);
        else
            cli_stoplist_remove(sxm_phn_stop);

        CLI_RET_INT(rc);
    }

    static Value *phonetics_remove_command(CliParserDesc parserDesc, int si) {
        int rc;

        UNUSED_VAR(si);

        if ((rc = sxm_phn_request(NULL)) != SXM_E_OK)
            cli_sdk_error("sxm_phn_request", rc);

        CLI_RET_INT(rc);
    }

    static Value *phonetics_request_command(CliParserDesc parserDesc, int si) {
        int rc;

        UNUSED_VAR(si);

        if ((rc = sxm_phn_request(request_phonetics)) != SXM_E_OK)
            cli_sdk_error("sxm_phn_request", rc);

        CLI_RET_INT(rc);
    }

    static Value *phonetics_reset_command(CliParserDesc parserDesc, int si) {
        int rc;

        UNUSED_VAR(si);

        if ((rc = sxm_phn_cfile_clean()) != SXM_E_OK)
            cli_sdk_error("sxm_phn_cfile_clean", rc);

        CLI_RET_INT(rc);

    }

    static Value *phonetics_table_command(CliParserDesc parserDesc, int si) {
        int rc;
        uint i,j;
        SXM_PHN_TABLES tid;
        char *name;
        size_t n;
        size_t a;

        SXMPhnObject *pPhn, *p;

        ARG_QSTRING(0, table, name);
        if ((strcmp(name, table[0])) == 0)
            tid = SXM_PHN_CHANNEL;
        else if ((strcmp(name, table[1])) == 0)
            tid = SXM_PHN_CATEGORY;
        else if ((strcmp(name, table[2])) == 0)
            tid = SXM_PHN_TRAFFIC;
        else if ((strcmp(name, table[3])) == 0)
            tid = SXM_PHN_TEAMS;
        else if ((strcmp(name, table[4])) == 0)
            tid = SXM_PHN_LEAGUES;
        else if ((strcmp(name, table[5])) == 0)
            tid = SXM_PHN_ICHANNEL;
        else if ((strcmp(name, table[6])) == 0)
            tid = SXM_PHN_ICATEGORY;
        else
        {
            cli_parser_error("Unknown table name '%s'", name);
            CLI_RET_ERROR(PARSE_E_ARG);
        }

        rc = sxm_phn_begin(tid, &n);
        if (rc != SXM_E_OK)
        {
            cli_sdk_error("sxm_phn_begin", rc);
        }
        else
        {
            pPhn = (SXMPhnObject *)sxe_calloc(n, sizeof(SXMPhnObject));
            if (pPhn == NULL)
            {
                rc = SXM_E_NOMEM;
                cli_sdk_error("Failed to allocate memory for SXMPhnObject", rc);
            }
            else
            {
                for (j = 0, p = pPhn; j < n; j++, p++) {
                    p->sampa = (char *)sxe_calloc(1, 80);
                    for (i=0; i<7; i++) 
                        p->other[i].sampa = (char *)sxe_calloc(1,80);
                }

                rc = sxm_phn_extract_table(tid, n, &a, 80, pPhn);
                if (rc != SXM_E_OK)
                {
                    cli_sdk_error("sxm_phn_extract_table", rc);
                }
                else
                {
                    cli_printf("extracted %d phonetics objects", a);
                    for (i = 0, p = pPhn; i < a; i++, p++)
                        display(p, a);
                }

                sxm_phn_end(tid);

                for (j = 0, p = pPhn; j < n; j++, p++) {
                    sxe_free(p->sampa); 
                    for (i=0; i<7; i++) 
                        sxe_free(p->other[i].sampa);
                }
                sxe_free(pPhn);
            }
        }

        CLI_RET_INT(rc);
    }


    static Value *phonetics_version_command(CliParserDesc parserDesc, int si) {
        int rc;
        int count;
        uint TableVersion[SXM_PHN_TABLE_COUNT];
        char *TableDesc[SXM_PHN_TABLE_COUNT] = {
            "CHANNEL",
            "CATEGORY",
            "TRAFFIC",
            "TEAMS",
            "LEAGUES",
            "ICHANNEL",
            "ICATEGORY",
        };
        UNUSED_VAR(si);

        rc = sxm_phn_get_versions(TableVersion);
        if (rc == SXM_E_OK)
        {
            for (count = SXM_PHN_TABLE_FIRST; count < SXM_PHN_TABLE_COUNT; count++)
            {
                cli_printf("The %s Table Version is: %d", TableDesc[count], TableVersion[count]);
            }
        }
        else
        {
            cli_sdk_error("phn Table extract error ", rc);
        }

        CLI_RET_INT(rc);
    }


    static Value *phonetics_channel_command(CliParserDesc parserDesc, int si) {
        int rc;
        int sid;
        int i;
        size_t n;

        ARG_INT(0, channel, sid);

        phn.sampa = (char *)sxe_calloc(1,80);
        for (i=0; i<7; i++) {
            phn.other[i].sampa = (char *)sxe_calloc(1,80);
        }

        sxm_phn_begin(SXM_PHN_CHANNEL, &n);
        rc = sxm_phn_extract_strings(SXM_PHN_CHANNEL,
            SXM_PHN_ALL,
            (ushort)sid, 0, 80, &phn);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_phn_extract_strings", rc);
        else
            display(&phn, n);
        sxm_phn_end(SXM_PHN_CHANNEL);

        sxe_free(phn.sampa);
        for (i=0; i<7; i++) {
            sxe_free(phn.other[i].sampa);
        }

        CLI_RET_INT(rc);
    }

    static Value *phonetics_category_command(CliParserDesc parserDesc, int si) {
        int rc;
        int catid;
        int i;
        size_t n;

        ARG_INT(0, category, catid);

        phn.sampa = (char *)sxe_calloc(1,80);
        for (i=0; i<7; i++) {
            phn.other[i].sampa = (char *)sxe_calloc(1,80);
        }

        sxm_phn_begin(SXM_PHN_CATEGORY, &n);
        rc = sxm_phn_extract_strings(SXM_PHN_CATEGORY,
            SXM_PHN_ALL,
            (ushort)catid, 0, 80, &phn);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_phn_extract_strings", rc);
        else
            display(&phn, n);
        sxm_phn_end(SXM_PHN_CATEGORY);

        sxe_free(phn.sampa);
        for (i=0; i<7; i++) {
            sxe_free(phn.other[i].sampa);
        }

        CLI_RET_INT(rc);
    }

    static Value *phonetics_traffic_command(CliParserDesc parserDesc, int si) {
        int rc;
        int mktid;
        int i;
        size_t n;

        ARG_INT(0, traffic, mktid);

        phn.sampa = (char *)sxe_calloc(1,80);
        for (i=0; i<7; i++) {
            phn.other[i].sampa = (char *)sxe_calloc(1,80);
        }

        sxm_phn_begin(SXM_PHN_TRAFFIC, &n);
        rc = sxm_phn_extract_strings(SXM_PHN_TRAFFIC,
            SXM_PHN_ALL,
            (ushort)mktid, 0, 80, &phn);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_phn_extract_strings", rc);
        else
            display(&phn, n);
        sxm_phn_end(SXM_PHN_TRAFFIC);

        sxe_free(phn.sampa);
        for (i=0; i<7; i++) {
            sxe_free(phn.other[i].sampa);
        }

        CLI_RET_INT(rc);
    }

    static Value *phonetics_teams_command(CliParserDesc parserDesc, int si) {
        int rc;
        int tid;
        int lid;
        int i;
        size_t n;

        ARG_INT(0, teams, tid);
        ARG_INT(1, leagues, lid);

        phn.sampa = (char *)sxe_calloc(1, 80);
        for (i=0; i<7; i++) {
            phn.other[i].sampa = (char *)sxe_calloc(1, 80);
        }

        sxm_phn_begin(SXM_PHN_TEAMS, &n);
        rc = sxm_phn_extract_strings(SXM_PHN_TEAMS,
            SXM_PHN_ALL,
            (SXM_PHN_TABLES)tid, (ushort)lid, 80, &phn);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_phn_extract_strings", rc);
        else
            display(&phn, n);
        sxm_phn_end(SXM_PHN_TEAMS);

        sxe_free(phn.sampa);
        for (i=0; i<7; i++) {
            sxe_free(phn.other[i].sampa);
        }

        CLI_RET_INT(rc);
    }

    static Value *phonetics_leagues_command(CliParserDesc parserDesc, int si) {
        int rc;
        int lid;
        int i;
        size_t n;

        ARG_INT(0, leagues, lid);

        phn.sampa = (char *)sxe_calloc(1, 80);
        for (i=0; i<7; i++) {
            phn.other[i].sampa = (char *)sxe_calloc(1,80);
        }

        sxm_phn_begin(SXM_PHN_LEAGUES, &n);
        rc = sxm_phn_extract_strings(SXM_PHN_LEAGUES,
            SXM_PHN_ALL,
            (ushort)lid, 0, 80, &phn);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_phn_extract_strings", rc);
        else
            display(&phn, n);
        sxm_phn_end(SXM_PHN_LEAGUES);

        sxe_free(phn.sampa);
        for (i=0; i<7; i++) {
            sxe_free(phn.other[i].sampa);
        }

        CLI_RET_INT(rc);
    }

    static Value *phonetics_ichannel_command(CliParserDesc parserDesc, int si) {
        int rc;
        int sid;
        int i;
        size_t n;

        ARG_INT(0, ichannel, sid);

        phn.sampa = (char *)sxe_calloc(1,80);
        for (i=0; i<7; i++) {
            phn.other[i].sampa = (char *)sxe_calloc(1,80);
        }

        sxm_phn_begin(SXM_PHN_ICHANNEL, &n);
        rc = sxm_phn_extract_strings(SXM_PHN_ICHANNEL,
            SXM_PHN_ALL,
            (ushort)sid, 0, 80, &phn);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_phn_extract_strings", rc);
        else
            display(&phn, n);
        sxm_phn_end(SXM_PHN_ICHANNEL);

        sxe_free(phn.sampa);
        for (i=0; i<7; i++) {
            sxe_free(phn.other[i].sampa);
        }

        CLI_RET_INT(rc);
    }

    static Value *phonetics_icategory_command(CliParserDesc parserDesc, int si) {
        int rc;
        int catid;
        char *typestring;
        SXM_PHN_ICATEGORY_TYPES type;
        int i;
        size_t n;

        ARG_INT(0, icategory, catid);
        ARG_QSTRING(1, icategory, typestring);

        phn.sampa = (char *)sxe_calloc(1,80);
        for (i=0; i<7; i++) {
            phn.other[i].sampa = (char *)sxe_calloc(1,80);
        }

        if (strcmp(typestring, "C") == 0)
        {
            type = SXM_PHN_ICAT_TYPE_CATEGORY;
        }
        else
        {
            type = SXM_PHN_ICAT_TYPE_SUPERCATEGORY;
        }

        sxm_phn_begin(SXM_PHN_ICATEGORY, &n);
        rc = sxm_phn_extract_strings(SXM_PHN_ICATEGORY,
            SXM_PHN_ALL,
            (ushort)catid, (ushort)type, 80, &phn);
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_phn_extract_strings", rc);
        else
            display(&phn, n);
        sxm_phn_end(SXM_PHN_ICATEGORY);

        sxe_free(phn.sampa);
        for (i=0; i<7; i++) {
            sxe_free(phn.other[i].sampa);
        }

        CLI_RET_INT(rc);
    }

    static Prefix commands[] = {
        {"help", help_command, "print this text"},
        {"setbug", phonetics_set_debug_command, "[debug].  change the debug level on the phonetics module"},
        {"getbug", phonetics_get_debug_command, "print the current debug level of the phonetics module"},
        {"reset", phonetics_reset_command, "remove the engine-cycle file" },
        {"start", phonetics_start_command, "[debug].  start the phonetics service"},
        {"status", phonetics_status_command, "show the status of the phonetics module"},
        {"stop", phonetics_stop_command, "stop the phonetics service"},
        {"request", phonetics_request_command, "request a service callback" },
        {"remove", phonetics_remove_command, "disable service callback" },
        {"table", phonetics_table_command, "name. Channel, Category, Traffic, Teams, Leagues, IChannel, ICategory" },
        {"channel", phonetics_channel_command, "sid.  SAMPA String for channel" },
        {"category", phonetics_category_command, "catid.  SAMPA String for category" },
        {"ichannel", phonetics_ichannel_command, "sid.  SAMPA String for ichannel" },
        {"icategory", phonetics_icategory_command, "catid, type (\"C\"=CATEGORY, \"S\"=SUPER CATEGORY) SAMPA String for icategory" },
        {"traffic", phonetics_traffic_command, "mktid.  SAMPA String for traffic" },
        {"teams", phonetics_teams_command, "teamid, leagueid.  SAMPA String for teams" },
        {"leagues", phonetics_leagues_command, "leagueid.  SAMPA String for leagues" },
        {"tables", phonetics_tables_command, "print the current table versions of the phonetics module"},
        {"version", phonetics_version_command, "print the current versions of the Phonetics tables"},
        {NULL, NULL, NULL}
    };

    static Value *help_command(CliParserDesc parserDesc, int si) {

        UNUSED_VAR(parserDesc);
        UNUSED_VAR(si);

        cli_print_help(commands);
        return NULL;
    }

    Value *cli_phonetics_command(CliParserDesc parserDesc, int si) {
        return cli_parser_dispatch(parserDesc, "phonetics", si, commands);
    }
#endif

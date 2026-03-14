/************************************************************************
 *
 *            CLI_SPORTSEXAMPLE.C
 *            ===================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc.
 *                                                 All Rights Reserved.
 *               Licensed Materials - Property of Sirius XM Radio, Inc.
 *
 *    Example Program for the SXM Sports SDK
 *
 ************************************************************************/

#include <sxm_build.h>
#if SXM_USE_SPORTS

#include <sxm_sports.h>
#if (!SXM_USE_GEN8)
#include <sxm_gz_defs.h>
#endif
#include "sxm_sdk_cli.h"
#include <stdarg.h>

#define TABLE_TYPE_GOLF 0
#define TABLE_TYPE_AUTO 1
#define TABLE_TYPE_H2H  2

#define INVALID_GDREF (0xffff)

#define UITEXT_SIZE         256
#define UITEXT_COUNT         32
#define UITEXT_HEADER_COUNT   1

typedef struct
{
    int key;                  // SPORTS_ key symbol
    int width;                // print width for format
}UIFmt;

typedef struct
{
    char s[UITEXT_SIZE];      //  single formatted value
}UITxt;

typedef struct _Request
{
    struct _Request *link;    // next in list
    char league[32];          // top-level league
    int param;
    int tableType;
    ptr ext;
    ptr handle;
    ushort fav[32];            // list of favorite teams
    uint favCount;
    uint favLastExtTime;
    ushort gdref;
}UIRequest;

#if !defined(SXM_USE_SMS)
static SXMAudioCallbacks acbs;
#endif

// If this is the empty choice tables can be displayed broken due to thread preemption.
// This will exercise the API more rigorous since multiple threads can perform extraction concurrently.
// They will block then it comes time to share the global renderer resources.
#if 1
// mutex to display tables as an atomically
static SXMMutex_t display_mutex = SXM_PAL_MUTEX_INITIALIZER;
#define LOCK_DISPLAY() CLI_LOCK(display_mutex)
#define UNLOCK_DISPLAY() CLI_UNLOCK(display_mutex)
#else
#define LOCK_DISPLAY()
#define UNLOCK_DISPLAY()
#endif

// mutex to protect usage of global variables for rendering
static SXMMutex_t render_mutex = SXM_PAL_MUTEX_INITIALIZER;
#define LOCK_RENDERER() CLI_LOCK(render_mutex)
#define UNLOCK_RENDERER() CLI_UNLOCK(render_mutex)


static UIRequest* uiRequestList = NULL;
static UITxt ui_txt[UITEXT_COUNT];
static UITxt ui_header_txt[UITEXT_HEADER_COUNT];
static char UITimeBuf[32];
static BOOL sports_ready = FALSE;
static int demo_active = 0;
static int process_callback = 0;
static int audioServiceHasTime = 0;

//  printable version of table index
static char *day_map[] =
{
    "8 days ago",
    "7 days ago",
    "6 days ago",
    "5 days ago",
    "4 days ago",
    "3 days ago",
    "2 days ago",
    "yesterday ",
    "today     ",
    "tomorrow  ",
    "in 2 days ",
    "in 3 days ",
    "in 4 days ",
    "in 5 days ",
    "in 6 days ",
    "in 7 days ",
    "in 8 days ",
};

//  printable version of game state
static char *state_map[] =
{
    "Scheduled              ",
    "Pre-game               ",
    "In Progress            ",
    "Final                  ",
    "Delayed, (not started) ",
    "Suspened (started)     ",
    "Abandoned for day      ",
    "Cancelled (rescheduled)"
};

//  printable version of game outcome
static const char* result_map[] =
{
    "Event result was a Tie (Draw)",
    "Home team won",
    "Visiting team won",
    "Reserved"
};

//
//  a few readability macros
//
#define KEY_ISSET(_key)     (row->present & (1u << (uint)_key))

#define SHOW(_f, _k)        if (KEY_ISSET(_k)) display(_f, ui_txt[_k].s, NULL);

#define SEP cli_printf("+------------------------------------------------------------------------+")
#define BAR cli_printf("|                                                                        |")

// forward function declarations
static void addRequests(void);
static void removeRequests(void);

// forward declaration of a global function
int sports_demo_stop(void);
int sports_demo_start(int debugLevel);

#if !defined(SXM_USE_SMS)
//  callback to determine that we have the current SXi time available
static void sports_callback_time(int type, int param) {

    UNUSED_VAR(type);

    if (param & SXM_AUDIO_RADIO_TIME) {
        audioServiceHasTime = 1;
    }
}

//  callback from the Audio Service (usually an error)
static void sports_callback_audio(int type, int param) {
    cli_printf("Audio service callback. Type %d. Parameter %d", type, param);
}
#endif
//  convert current time to string
static SXE_INLINE char *make_time_now(char *dest)
{
    SXMTime t;

    sxm_time_decode(sxm_time_now(), &t);
    sxm_sprintf(dest, "%02d/%02d - %02d:%02d:%02d", t.mon, t.day, t.hour, t.min, t.sec);
    return dest;
}

//  convert event start time to string
static SXE_INLINE void make_start_time(uint epoch, char *dest, int width)
{
    char buf[16];

    epoch = epoch % 86400;
    sxm_sprintf(buf, "%02d:%02d", epoch / 3600, (epoch % 3600) / 60);
    sxm_sprintf(dest, "%-*s", width, buf);
}

// number of days in 4 years
#define UNIX_DAYS_CYCLE (366 + 365*3)

// number of days starting from 1970 (1970 - 1971 = 0, 1971 - 1970 = 366 and etc)
static uint unix_dsf[] = { 0, 0 + 365, 0 + 365 + 366, 0 + 365 + 366 + 365 };

// number of days in months incremented in a sequence
// 31 28 31 30 31 30 31 31 30 31 30 31
static uint unix_msf[] =
{
    0, 31, 59, 90,
    120, 151, 181, 212,
    243, 273, 304, 334
};

// The following function adjust day_map index
static uint make_day_map_index(uint tix)
{
    SXMTime t;

    sxm_time_decode(sxm_time_now(), &t);

    /* need to correct for table offset between 10PM and midnight */
    if ((t.hour >= 22) && (tix < 16))
        tix = tix + 1;

    return tix;
}

static SXE_INLINE void make_date_from_epoch(uint epoch,
    char *dest, int width)
{

    char buf[16];

    uint lc = epoch / UNIX_DAYS_CYCLE;
    uint rest = epoch % UNIX_DAYS_CYCLE;
    uint yy = 0;
    byte mm = 0;
    byte day;

    while (yy < 3) {
        if (rest > unix_dsf[yy + 1])
            yy++;
        else
            break;
    }

    rest -= unix_dsf[yy];

    while (mm < 11) {
        if (rest >= (unix_msf[mm + 1] + (yy == 0 && mm > 0)))
            mm++;
        else
            break;
    }

    rest -= (unix_msf[mm] + ((yy == 0 && mm > 1) ? 1 : 0));

    yy = (ushort)(1970 + lc * 4 + yy);
    mm = (byte)(mm + 1);
    day = (byte)(rest + 1);

    sxm_sprintf(buf, "%02d/%02d/%04d", mm, day, yy);
    sxm_sprintf(dest, "%-*s", width, buf);
}


//  convert game-clock to minutes and seconds
static SXE_INLINE char *make_clock(SXMSportsRow *row, int key)
{
    char *val = ui_txt[key].s;

    if (KEY_ISSET(key))
        sxm_sprintf(val, "%02d:%02d", row->value[key] / 60, row->value[key] % 60);
    else
        val[0] = '\0';
    return val;
}

//  convert polymorphic (int/string) objects to formatted strings
static void row_get(SXMSportsRow *row, UIFmt *fmt, int size)
{
    char tfmt[20];
    int i;

    memset(ui_txt, ' ', sizeof(ui_txt));

    for (i = 0; i < size; i++)
    {
        char *val = ui_txt[fmt[i].key].s;

        if (KEY_ISSET(fmt[i].key))
        {
            if (!(row->types & (1u << (uint)fmt[i].key))) {            // int
                if (fmt[i].width)
                    sxm_sprintf(tfmt, "%%%dd", fmt[i].width);
                else
                    strcpy(tfmt, "%d");
                sxm_snprintf(val, UITEXT_SIZE, tfmt, row->value[fmt[i].key]);
            }
            else
            {                            // str
                if (fmt[i].width)
                    sxm_sprintf(tfmt, "%%%ds", fmt[i].width);
                else
                    strcpy(tfmt, "%s");
                sxm_snprintf(val, UITEXT_SIZE, tfmt, &row->buffer[row->value[fmt[i].key]]);
            }
        }
        else
        {
            val[abs(fmt[i].width)] = '\0';
        }
    }
}

//  generate a single fixed-width display line from multiple strings
static void display(char *one, ...)
{
    char *output;
    va_list ap;
    char *two;
    size_t len, tot;

    output = sxe_calloc(1, CLI_PBUFFER_SIZE);
    if (output == NULL) {
        cli_error("No memory for output string");
    }
    else {
        va_start(ap, one);

        strcpy(output, "| ");
        strncat(output, one, CLI_PBUFFER_SIZE - 3);

        tot = strlen(output);

        while ((two = va_arg(ap, char *)) != NULL)
        {
            len = strlen(two);
            tot += len;
            if (tot >= (CLI_PBUFFER_SIZE - 1))
            {
                cli_printf("string too big: len=%d tot=%d two=%s", len, tot, two);
                break;
            }
            strcat(output, two);
        }

        while (tot <= 72)
        {
            strcat(output, " ");
            tot++;
        }

        if (tot < CLI_PBUFFER_SIZE - 1)
        {
            strcat(output, "|");
        }
        cli_printf(output);
        va_end(ap);
        sxe_free(output);
    }

    return;
}

/************************************************************************
*                                    *
*            Table Renderers                        *
*            ===============                        *
*                                    *
************************************************************************/
static void render_sports_list(UIRequest*r, SXMSportsRow *row,
    SXMSportsRow *header, int idx, int extindex)
{
    UIFmt fmt[] =
    {
        { SXM_SPORTS_LIST_SPID,         -4 },
        { SXM_SPORTS_LIST_SPNAME,     32 }
    };

    UNUSED_VAR(r);
    UNUSED_VAR(header);
    UNUSED_VAR(extindex);

    //  header
    if (idx == 0)
    {
        cli_printf("");
        cli_printf("+------------+");
        cli_printf("| Sport List |   %s", make_time_now(UITimeBuf));
        cli_printf("+-------------------------------------+");
        cli_printf("|ID  |Name                            |");
        cli_printf("+-------------------------------------+");
    }

    //  contents
    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));
        cli_printf("|%s|%s|", ui_txt[SXM_SPORTS_LIST_SPID].s, ui_txt[SXM_SPORTS_LIST_SPNAME].s);
    }

    //  trailer
    if (idx < 0)
        cli_printf("+-------------------------------------+");
}

static void render_sports_leagues(UIRequest*r, SXMSportsRow *row,
    SXMSportsRow *header, int idx, int extindex)
{
    UIFmt fmt[] =
    {
        { SXM_SPORTS_LEAGUE_SPID,    -40 },
        { SXM_SPORTS_LEAGUE_SPNAME,    -40 },
        { SXM_SPORTS_LEAGUE_AFID,    -40 },
        { SXM_SPORTS_LEAGUE_AFNAME,    -16 },
        { SXM_SPORTS_LEAGUE_GDREF,    -40 },
        { SXM_SPORTS_LEAGUE_SEASON,    -40 },
        { SXM_SPORTS_LEAGUE_AFLNAME,    -40 },
        { SXM_SPORTS_LEAGUE_AFSNAME,    -3 }
    };

    UNUSED_VAR(r);
    UNUSED_VAR(header);
    UNUSED_VAR(extindex);

    //  header
    if (idx == 0)
    {
        cli_printf("");
        cli_printf("+-------------+");
        cli_printf("| League List |   %s", make_time_now(UITimeBuf));
        SEP;
    }

    //  contents
    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));

        cli_printf("+---------------------- %s---------------------------------+", ui_txt[SXM_SPORTS_LEAGUE_AFNAME].s);

        SHOW("ID:                    ", SXM_SPORTS_LEAGUE_AFID);
        SHOW("InSeason:              ", SXM_SPORTS_LEAGUE_SEASON);
        SHOW("Global:                ", SXM_SPORTS_LEAGUE_GDREF);
        SHOW("LongName:              ", SXM_SPORTS_LEAGUE_AFLNAME);
        SHOW("ShortName:             ", SXM_SPORTS_LEAGUE_AFSNAME);
        SHOW("SportID:               ", SXM_SPORTS_LEAGUE_SPID);
        SHOW("SportName:             ", SXM_SPORTS_LEAGUE_SPNAME);
    }

    // trailer
    if (idx < 0)
        SEP;
}

static void render_sports_tree(UIRequest *r, SXMSportsRow *row,
    SXMSportsRow *header, int idx, int extindex)
{
    UIFmt fmt[] =
    {
        { SXM_SPORTS_TREE_SPID,        -40 },
        { SXM_SPORTS_TREE_SPNAME,    -40 },
        { SXM_SPORTS_TREE_AFID,        -40 },
        { SXM_SPORTS_TREE_AFNAME,    64 },
        { SXM_SPORTS_TREE_GDREF,        -40 },
        { SXM_SPORTS_TREE_SEASON,    -40 },
        { SXM_SPORTS_TREE_AFLNAME,    -40 },
        { SXM_SPORTS_TREE_AFSNAME,    -40 }
    };

    UNUSED_VAR(r);
    UNUSED_VAR(header);
    UNUSED_VAR(extindex);

    // header
    if (idx == 0)
    {
        cli_printf("");
        cli_printf("+-------------+");
        cli_printf("| League Tree |  %s", make_time_now(UITimeBuf));
        SEP;
        if (KEY_ISSET(SXM_SPORTS_LEAGUE_GDREF))
            r->gdref = (ushort)row->value[SXM_SPORTS_TREE_GDREF];
    }

    // contents
    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));

        cli_printf("+--- %48s----+", ui_txt[SXM_SPORTS_TREE_AFNAME].s);
        SHOW("ID:         ", SXM_SPORTS_TREE_AFID);
        SHOW("InSeason:   ", SXM_SPORTS_TREE_SEASON);
        SHOW("Global:     ", SXM_SPORTS_TREE_GDREF);
        SHOW("LongName:   ", SXM_SPORTS_TREE_AFLNAME);
        SHOW("ShortName:  ", SXM_SPORTS_TREE_AFSNAME);
        SHOW("SportID:    ", SXM_SPORTS_TREE_SPID);
        SHOW("SportName:  ", SXM_SPORTS_TREE_SPNAME);
    }

    // trailer
    if (idx < 0)
        SEP;
}

static void render_sports_news(UIRequest *r, SXMSportsRow *row, SXMSportsRow *header, int idx)
{
    UIFmt fmt[] =
    {
        { SXM_SPORTS_NEWS_ITEM,    0 }
    };

    // header
    if (idx == 0)
    {
        cli_printf("");
        cli_printf("+-----------------------+");
        cli_printf("| News:%-16s\n|%s (%dmin)\n| Season: %2i", r->league, make_time_now(UITimeBuf),
            header->value[SXM_SPORTS_TABLE_AGE], header->value[SXM_SPORTS_TABLE_SEASON]);
        SEP;
    }

    //  contents
    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));
        SHOW("", SXM_SPORTS_NEWS_ITEM);
    }

    // trailer
    if (idx < 0)
        SEP;
}

static void render_sports_golf_rank(UIRequest *r, SXMSportsRow *row, int idx)
{
    UIFmt fmt[] =
    {
        { SXM_SPORTS_GOLF_RANK_RANK,    -4 },
        { SXM_SPORTS_GOLF_RANK_PLAYER,    -40 },
        { SXM_SPORTS_GOLF_RANK_SCORE,    -12 }
    };

    UNUSED_VAR(r);

    if (idx == 0)
    {
        BAR;
        display("Player                                  Score       Rank", NULL);
        display("------                                  -----       ----", NULL);
    }

    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));
        display(ui_txt[SXM_SPORTS_GOLF_RANK_PLAYER].s,
            ui_txt[SXM_SPORTS_GOLF_RANK_SCORE].s,
            ui_txt[SXM_SPORTS_GOLF_RANK_RANK].s,
            NULL);
    }
}

static void render_sports_golf(UIRequest*r, SXMSportsRow *row, SXMSportsRow *header, int idx)
{
    int rc, i;
    ptr ext;
    SXMSportsRow row2;
    UIFmt fmt[] =
    {
        { SXM_SPORTS_GOLF_STATE,        0 },
        { SXM_SPORTS_GOLF_RANK,        0 },
        { SXM_SPORTS_GOLF_TOURNEY,    -32 },
        { SXM_SPORTS_GOLF_COURSE,    -32 },
        { SXM_SPORTS_GOLF_YARDS,        -10 },
        { SXM_SPORTS_GOLF_PURSE,            -9 },
        { SXM_SPORTS_GOLF_NATION_CHAN,    -4 },
    };

    // header
    if (idx == 0)
    {
        i = SPORTS_TABLE_IX(r->param) % 17;
        cli_printf("");
        cli_printf("+------------------------------------------+");
        cli_printf("| Schedules: %-16s %-12s\n|%s (%dmin)\n| Season: %2i", r->league,
            day_map[make_day_map_index((uint)i)],
            make_time_now(UITimeBuf),
            header->value[SXM_SPORTS_TABLE_AGE],
            header->value[SXM_SPORTS_TABLE_SEASON]);
        SEP;
        make_date_from_epoch((uint)header->value[SXM_SPORTS_TABLE_EPOCH], ui_header_txt[0].s, 12);
        cli_printf("| Table date: %s                                               |", ui_header_txt[0].s);
        SEP;

        // Tourney Start Time
        if (KEY_ISSET(SXM_SPORTS_GOLF_START_TIME))
        {
            make_start_time((uint)row->value[SXM_SPORTS_GOLF_START_TIME], ui_txt[SXM_SPORTS_GOLF_START_TIME].s, 12);
            display("Start: ", ui_txt[SXM_SPORTS_GOLF_START_TIME].s, NULL);
        }
    }

    //  contents, including ranking table
    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));
        SEP;
        display("Tourney: ", ui_txt[SXM_SPORTS_GOLF_TOURNEY].s,
            "Purse: $", ui_txt[SXM_SPORTS_GOLF_PURSE].s,
            NULL);
        display("Course:  ", ui_txt[SXM_SPORTS_GOLF_COURSE].s,
            "Yards: ", ui_txt[SXM_SPORTS_GOLF_YARDS].s,
            NULL);
        if (KEY_ISSET(SXM_SPORTS_GOLF_STATE))
            display("State:   ", state_map[row->value[SXM_SPORTS_GOLF_STATE]], NULL);
        SHOW("Nchan: ", SXM_SPORTS_GOLF_NATION_CHAN);

        // Render the ranking table.

        if (row->present & (1 << SXM_SPORTS_GOLF_RANK))
        {
            if ((rc = sxm_sports_begin_nested(r->ext, SXM_SPORTS_TABLE, row->value[SXM_SPORTS_GOLF_RANK], &ext, &row2)) != SXM_E_OK)
            {
                cli_printf("Failed to open golf schedule sub-table %d", row->value[SXM_SPORTS_GOLF_RANK]);
                cli_sdk_error("sxm_sports_begin_nested", rc);
                return;
            }

            for (i = 0; ; i++)
            {
                if ((rc = sxm_sports_extract_row(ext, &row2)) != SXM_E_OK)
                    break;

                render_sports_golf_rank(r, &row2, i);
            }
            if (rc == SXM_E_NOENT)
                render_sports_golf_rank(r, &row2, -1);
            else
                cli_sdk_error("sxm_sports_extract_row error", rc);

            if ((rc = sxm_sports_end(ext)) != SXM_E_OK)
                cli_sdk_error("sxm_sports_end", rc);
        }
        BAR;
    }

    // trailer
    if (idx < 0)
        SEP;
}

static void render_sports_auto_rank(UIRequest*r, SXMSportsRow *row, int idx)
{
    UIFmt fmt[] =
    {
        { SXM_SPORTS_AUTO_RANK_RANK,    4 },
        { SXM_SPORTS_AUTO_RANK_DRIVER,    -32 },
        { SXM_SPORTS_AUTO_RANK_LAPS,    4 },
        { SXM_SPORTS_AUTO_RANK_NUMBER,    -6 },
        { SXM_SPORTS_AUTO_RANK_MAKE,    -12 },
    };

    UNUSED_VAR(r);

    if (idx == 0)
    {
        SEP;
        display("Driver                          Number Make        Laps Rank", NULL);
        display("------                          ------ ----        ---- ----", NULL);
    }

    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));
        display(ui_txt[SXM_SPORTS_AUTO_RANK_DRIVER].s,
            ui_txt[SXM_SPORTS_AUTO_RANK_NUMBER].s,
            ui_txt[SXM_SPORTS_AUTO_RANK_MAKE].s,
            ui_txt[SXM_SPORTS_AUTO_RANK_LAPS].s,
            ui_txt[SXM_SPORTS_AUTO_RANK_RANK].s,
            NULL);
    }
}

static void render_sports_auto(UIRequest*r, SXMSportsRow *row, SXMSportsRow *header, int idx) {
    int rc, i;
    ptr ext;
    SXMSportsRow row2;

    UIFmt fmt[] =
    {
        { SXM_SPORTS_AUTO_STATE,        0 },
        { SXM_SPORTS_AUTO_START_TIME,    -12 },
        { SXM_SPORTS_AUTO_RANK,        0 },
        { SXM_SPORTS_AUTO_RACE,        -36 },
        { SXM_SPORTS_AUTO_TRACK,        -36 },
        { SXM_SPORTS_AUTO_LAPS,        -12 },
        { SXM_SPORTS_AUTO_WINNER,    -36 },
        { SXM_SPORTS_AUTO_NATION_CHAN,    -12 }
    };

    //  header
    if (idx == 0)
    {
        i = SPORTS_TABLE_IX(r->param) % 17;
        cli_printf("");
        cli_printf("+------------------------------------------+");
        cli_printf("| Schedules: %-16s %-12s\n| %s (%dmin)\n| Season: %2i", r->league,
            day_map[make_day_map_index((uint)i)],
            make_time_now(UITimeBuf), header->value[SXM_SPORTS_TABLE_AGE],
            header->value[SXM_SPORTS_TABLE_SEASON]);
        SEP;
    }

    //  contents, including ranking table
    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));

        if (KEY_ISSET(SXM_SPORTS_AUTO_START_TIME))
            make_start_time((uint)row->value[SXM_SPORTS_AUTO_START_TIME], ui_txt[SXM_SPORTS_AUTO_START_TIME].s, 12);
        display("Race:   ", ui_txt[SXM_SPORTS_AUTO_RACE].s,
            "Start: ", ui_txt[SXM_SPORTS_AUTO_START_TIME].s,
            NULL);
        display("Track:  ", ui_txt[SXM_SPORTS_AUTO_TRACK].s,
            "Laps: ", ui_txt[SXM_SPORTS_AUTO_LAPS].s,
            NULL);
        SHOW("Winner: ", SXM_SPORTS_AUTO_WINNER);
        if (KEY_ISSET(SXM_SPORTS_AUTO_STATE))
            display("State:  ", state_map[row->value[SXM_SPORTS_AUTO_STATE]], NULL);
        SHOW("Channel: ", SXM_SPORTS_AUTO_NATION_CHAN);

        // Render the ranking table.
        if (KEY_ISSET(SXM_SPORTS_AUTO_RANK))
        {
            if ((rc = sxm_sports_begin_nested(r->ext, SXM_SPORTS_TABLE, row->value[SXM_SPORTS_AUTO_RANK], &ext, &row2)) != SXM_E_OK)
            {
                cli_sdk_error("sxm_sports_begin_nested", rc);
                return;
            }

            for (i = 0; ; i++)
            {
                if ((rc = sxm_sports_extract_row(ext, &row2)) != SXM_E_OK)
                    break;

                render_sports_auto_rank(r, &row2, i);
            }

            if (rc == SXM_E_NOENT)
                render_sports_auto_rank(r, &row2, -1);
            else
                cli_sdk_error("sxm_sports_extract_row error", rc);

            if ((rc = sxm_sports_end(ext)) != SXM_E_OK)
                cli_sdk_error("sxm_sports_end", rc);

            BAR;
        }
    }

    //  trailer 
    if (idx < 0)
        SEP;
}

static void render_sports_h2h(UIRequest*r, SXMSportsRow *row,
    SXMSportsRow *header, int idx)
{
    UIFmt fmt[] =
    {
        { SXM_SPORTS_H2H_HOME_ID,     0 },
        { SXM_SPORTS_H2H_HOME_ABBR,    -6 },
        { SXM_SPORTS_H2H_HOME_NICK,    -16 },
        { SXM_SPORTS_H2H_HOME_FULL,    -26 },
        { SXM_SPORTS_H2H_VISIT_ID,     0 },
        { SXM_SPORTS_H2H_VISIT_ABBR,    6 },
        { SXM_SPORTS_H2H_VISIT_NICK,    16 },
        { SXM_SPORTS_H2H_VISIT_FULL,    26 },
        { SXM_SPORTS_H2H_STATE,        0 },
        { SXM_SPORTS_H2H_DIVISION,    -8 },
        { SXM_SPORTS_H2H_START_TIME,    -12 },
        { SXM_SPORTS_H2H_HOME_SCORE,    -6 },
        { SXM_SPORTS_H2H_VISIT_SCORE,    6 },
        { SXM_SPORTS_H2H_RESULT,        -12 },
        { SXM_SPORTS_H2H_HOME_CHAN,    -4 },
        { SXM_SPORTS_H2H_VISIT_CHAN,    -4 },
        { SXM_SPORTS_H2H_NATION_CHAN,    -4 },
        { SXM_SPORTS_H2H_CLOCK,            -12 },
    };

    // header
    if (idx == 0)
    {
        cli_printf("");
        cli_printf("+-------------------------------------------+");
        cli_printf("| Schedules: %-16s %-13s\n| %s (%dmin)\n| Season: %2i\n| Affiliation: (%3i) %s",
            r->league, day_map[make_day_map_index((uint)SPORTS_TABLE_IX(r->param) % 17)],
            make_time_now(UITimeBuf), header->value[SXM_SPORTS_TABLE_AGE],
            header->value[SXM_SPORTS_TABLE_SEASON], header->value[SXM_SPORTS_TABLE_AFID],
            &(header->buffer[header->value[SXM_SPORTS_TABLE_AFNAME]]));
        SEP;
        make_date_from_epoch((uint)header->value[SXM_SPORTS_TABLE_EPOCH], ui_header_txt[0].s, 12);
        cli_printf("| Table date: %s                                               |", ui_header_txt[0].s);
        SEP;
    }

    //  contents
    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));

        if (KEY_ISSET(SXM_SPORTS_H2H_START_TIME))
        {
            make_start_time((uint)row->value[SXM_SPORTS_H2H_START_TIME], ui_txt[SXM_SPORTS_H2H_START_TIME].s, 12);
            display("Start: ",
                ui_txt[SXM_SPORTS_H2H_START_TIME].s,
                state_map[row->value[SXM_SPORTS_H2H_STATE]],
                ui_txt[SXM_SPORTS_H2H_DIVISION].s,
                make_clock(row, SXM_SPORTS_H2H_CLOCK),
                NULL);
        }

        display(ui_txt[SXM_SPORTS_H2H_VISIT_FULL].s,
            ui_txt[SXM_SPORTS_H2H_VISIT_SCORE].s,
            " @ ",
            ui_txt[SXM_SPORTS_H2H_HOME_SCORE].s,
            ui_txt[SXM_SPORTS_H2H_HOME_FULL].s,
            NULL);

        if (KEY_ISSET(SXM_SPORTS_H2H_RESULT))
            display("Result: ",
                result_map[row->value[SXM_SPORTS_H2H_RESULT]],
                NULL);
        SHOW("Hchan: ", SXM_SPORTS_H2H_HOME_CHAN);
        SHOW("Vchan: ", SXM_SPORTS_H2H_VISIT_CHAN);
        SHOW("Nchan: ", SXM_SPORTS_H2H_NATION_CHAN);
        BAR;
    }

    // trailer
    if (idx < 0)
        SEP;
}

//
//  event list for a single team, so the table may span multiple days
//
static void render_sports_team_events(UIRequest *r, SXMSportsRow *row,
    SXMSportsRow *header, int idx, int tid)
{
#if (!SXM_USE_GEN8)
    int rc;
    SXMTeam tm;
    uint stbid;
    UIFmt fmt[] =
    {
        { SXM_SPORTS_H2H_HOME_ID,     0 },
        { SXM_SPORTS_H2H_HOME_ABBR,    -6 },
        { SXM_SPORTS_H2H_HOME_NICK,    -16 },
        { SXM_SPORTS_H2H_HOME_FULL,    -26 },
        { SXM_SPORTS_H2H_VISIT_ID,     0 },
        { SXM_SPORTS_H2H_VISIT_ABBR,    6 },
        { SXM_SPORTS_H2H_VISIT_NICK,    16 },
        { SXM_SPORTS_H2H_VISIT_FULL,    26 },
        { SXM_SPORTS_H2H_STATE,        0 },
        { SXM_SPORTS_H2H_DIVISION,    -8 },
        { SXM_SPORTS_H2H_START_TIME,    -12 },
        { SXM_SPORTS_H2H_HOME_SCORE,    -6 },
        { SXM_SPORTS_H2H_VISIT_SCORE,    6 },
        { SXM_SPORTS_H2H_RESULT,        -12 },
        { SXM_SPORTS_H2H_HOME_CHAN,    -4 },
        { SXM_SPORTS_H2H_VISIT_CHAN,    -4 },
        { SXM_SPORTS_H2H_NATION_CHAN,    -4 },
        { SXM_SPORTS_H2H_CLOCK,        -12 },
        { SXM_SPORTS_H2H_TABLE_INDEX,    -12 },
        { SXM_SPORTS_H2H_TABLE_AGE,    0 }
    };

    UNUSED_VAR(header);

    // header
    if (idx == 0)
    {
        memset(&tm, 0, sizeof(tm));
        strcpy(tm.ln, "Unknown");

        stbid = CREATE_BCAST_TEAM_ID(r->gdref, tid);
        if ((rc = sxm_gz_extract_team_info(stbid, &tm)) != SXM_E_OK)
            cli_sdk_error("sxm_gz_extract_team_info", rc);

        cli_printf("");
        cli_printf("+---------------------------------------------+");
        cli_printf("| Favorite: %-8s %-8s %-12s |   %s", r->league, tm.ln, tm.mn, make_time_now(UITimeBuf));
        SEP;
    }

    // contents
    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));
        if (KEY_ISSET(SXM_SPORTS_H2H_START_TIME) && KEY_ISSET(SXM_SPORTS_H2H_TABLE_INDEX))
        {
            make_start_time((uint)row->value[SXM_SPORTS_H2H_START_TIME], ui_txt[SXM_SPORTS_H2H_START_TIME].s, 12);
            display(day_map[make_day_map_index((uint)row->value[SXM_SPORTS_H2H_TABLE_INDEX] % 17)],
                " Start: ", ui_txt[SXM_SPORTS_H2H_START_TIME].s,
                "    (age ", ui_txt[SXM_SPORTS_H2H_TABLE_AGE].s, ")",
                NULL);
        }
        display(state_map[row->value[SXM_SPORTS_H2H_STATE]],
            ui_txt[SXM_SPORTS_H2H_DIVISION].s,
            make_clock(row, SXM_SPORTS_H2H_CLOCK),
            NULL);
        display(ui_txt[SXM_SPORTS_H2H_VISIT_FULL].s,
            ui_txt[SXM_SPORTS_H2H_VISIT_SCORE].s,
            " @ ",
            ui_txt[SXM_SPORTS_H2H_HOME_SCORE].s,
            ui_txt[SXM_SPORTS_H2H_HOME_FULL].s,
            NULL);
        if (KEY_ISSET(SXM_SPORTS_H2H_RESULT))
            display("Result: ", result_map[row->value[SXM_SPORTS_H2H_RESULT]], NULL);
        SHOW("Hchan: ", SXM_SPORTS_H2H_HOME_CHAN);
        SHOW("Vchan: ", SXM_SPORTS_H2H_VISIT_CHAN);
        SHOW("Nchan: ", SXM_SPORTS_H2H_NATION_CHAN);
        BAR;
    }

    // trailer
    if (idx < 0)
        SEP;
#else
    UNUSED_VAR(r);
    UNUSED_VAR(row);
    UNUSED_VAR(header);
    UNUSED_VAR(idx);
    UNUSED_VAR(tid);
#endif
}

static void render_sports_teams(UIRequest*r, SXMSportsRow *row,
    SXMSportsRow *header, int idx, int extindex)
{
    UIFmt fmt[] =
    {
        { SXM_SPORTS_TEAM_TEAMID,     -4 },
        { SXM_SPORTS_TEAM_ABBR,         -7 },
        { SXM_SPORTS_TEAM_NAME,         -36 },
        { SXM_SPORTS_TEAM_NICK,         -16 }
    };

    UNUSED_VAR(r);
    UNUSED_VAR(header);
    UNUSED_VAR(extindex);

    // header
    if (idx == 0)
    {
        cli_printf("");
        cli_printf("+-----------+");
        cli_printf("| Team List |   %s", make_time_now(UITimeBuf));
        SEP;
        cli_printf("|ID   | abbr   | nick             | name                                 |");
        SEP;
    }

    // contents
    if (idx >= 0)
    {
        row_get(row, fmt, CLI_ARRAY_SIZE(fmt));
        display(ui_txt[SXM_SPORTS_TEAM_TEAMID].s, " | ",
            ui_txt[SXM_SPORTS_TEAM_ABBR].s, " | ",
            ui_txt[SXM_SPORTS_TEAM_NICK].s, " | ",
            ui_txt[SXM_SPORTS_TEAM_NAME].s, NULL);
    }

    // trailer
    if (idx < 0)
        SEP;
}

/************************************************************************
*                                                                      *
*            Extract and display table                                 *
*            =========================                                 *
*                                                                      *
*    Extract all the rows from a table, and call the appropriate       *
*    display routine to format the results                             *
*                                                                      *
************************************************************************/
static int display_table(UIRequest *r, int exttype, int extindex)
{
    int rc, i, found, tix;
    ptr ext, handle = NULL;
    SXMSportsRow row1, row2;

    LOCK_DISPLAY();

    //  NULL handles are used for global data not related to a specific sport
    if (r)
    {
        r->param = extindex;
        handle = r->handle;
    }
    else if (exttype != SXM_SPORTS_LIST && exttype != SXM_SPORTS_LEAGUES)
    {
        // Do not accept NULL handle for anything else

        UNLOCK_DISPLAY();
        return SXM_E_FAULT;
    }

    // begin extraction
    if ((rc = sxm_sports_begin(handle, exttype, extindex, &ext, &row2)) != SXM_E_OK)
    {
        if ((exttype == SXM_SPORTS_TEAMS) && (rc == SXM_E_NOENT))
        {
            cli_printf("No team list in meta-data for: %s", r->league);
        }
        else
        {
            cli_sdk_error("sxm_sports_begin", rc);
        }
        UNLOCK_DISPLAY();
        return rc;
    }

    //  loop over all the rows calling the right display routine

    for (i = 0, found = 0, rc = SXM_E_OK; rc == SXM_E_OK; i++)
    {
        if ((rc = sxm_sports_extract_row(ext, &row1)) != SXM_E_OK)
        {
            found = i;
            i = -1;
        }

        if (r)
            r->ext = ext;

        LOCK_RENDERER();
        switch (exttype)
        {
        case SXM_SPORTS_TREE:
            render_sports_tree(r, &row1, &row2, i, extindex);
            break;

        case SXM_SPORTS_TABLE:
            tix = SPORTS_TABLE_IX(extindex);
            // Only known tables.
            if (tix > 17)
                break;

            // Either a News table (17), or a schedule table (0..16)
            if (tix == 17)
                render_sports_news(r, &row1, &row2, i);
            else if (r->tableType == TABLE_TYPE_GOLF)
                render_sports_golf(r, &row1, &row2, i);
            else if (r->tableType == TABLE_TYPE_AUTO)
                render_sports_auto(r, &row1, &row2, i);
            else if (r->tableType == TABLE_TYPE_H2H)
                render_sports_h2h(r, &row1, &row2, i);
            break;

        case SXM_SPORTS_LIST:
            render_sports_list(r, &row1, &row2, i, extindex);
            break;

        case SXM_SPORTS_LEAGUES:
            render_sports_leagues(r, &row1, &row2, i, extindex);
            break;

        case SXM_SPORTS_TEAM_EVENTS:
            render_sports_team_events(r, &row1, &row2, i, extindex);
            break;

        case SXM_SPORTS_TEAMS:
            render_sports_teams(r, &row1, &row2, i, extindex);
            break;

        default:
            UNLOCK_RENDERER();
            UNLOCK_DISPLAY();
            sxm_sports_end(ext);
            return SXM_E_UNSUPPORTED;
        }
        UNLOCK_RENDERER();
    }

    if (rc == SXM_E_NOENT)
    {
        if (found == 0)
        {
            if (exttype != SXM_SPORTS_TEAM_EVENTS && r)
                cli_printf("No rows for %s. Type %d. Index %d", r->league, exttype, extindex);
        }
        else
            cli_printf("Rows Found:%d", found);
    }
    else
    {
        cli_sdk_error("sxm_sports_extract_row error", rc);
    }

    rc = sxm_sports_end(ext);
    UNLOCK_DISPLAY();
    return rc;
}

//
//  service-level callback for sports
//  need to handle the broad-scope change indications here
//
//  The sports service is ready for use when we have received the
//  'updated' notification and both the Affiliate Tree and Team Lists
//  are valid.
//
//  The 'updating' notification signals that the sports service is
//  undergoing a broad-scope-change and will be unavailable until the
//  'updated' notification is received.
//
static void callback_sports(int type, int param) {
    if (type == SXM_CALLBACK_SPORTS_UPDATED)
    {
        cli_printf("SXM_CALLBACK_SPORTS_UPDATED");
        addRequests();
        sports_ready = TRUE;
    }
    else if (type == SXM_CALLBACK_SPORTS_UPDATING)
    {
        cli_printf("SXM_CALLBACK_SPORTS_UPDATING");
        removeRequests();
        sports_ready = FALSE;
    }
    else
    {
        cli_printf("callback_sports() type=%d param=%d", type, param);
    }
}

/**************************************************************************//**
 *
 * Private function request level callback.  This is the request-level
 * notification function that is specified when a request (sxm_sport_request)
 * is made and is invoked whenever a change in data being requested occurs.
 *
 * \param[in] handle the handle of the original collection request
 * \param[in] type the data type of interest
 * \param[in] tableParam (meaningful only if type == SXM_SPORTS_TABLE)
 * \param[in] userData pointer to user context
 *
 * \return NONE
 *
 * \note runs in service thread context with service mutex held
 *
 *****************************************************************************/
static void callback_request(ptr handle, int type, int tableParam, ptr userData) {

    // userData is pointer to UIRequest
    UIRequest *r = (UIRequest *)userData;
    uint i, timeNow;

    // original request handle not used
    UNUSED_VAR(handle);

    // not time to process the callback
    if (!process_callback)
        return;

    // check for a NULL UIRequest
    if (!r) {
        cli_printf("Could not find request handle(%p).  Callback ignored.", r);
        return;
    }

    // process by type
    switch (type)
    {

    case SXM_SPORTS_UPDATED:

        // The request is ready for usage.  Display the league team list and its tree.
        display_table(r, SXM_SPORTS_TREE, 0);
        display_table(r, SXM_SPORTS_TEAMS, 0);
        break;

    case SXM_SPORTS_TABLE:

        // A table update. Display the table.
        display_table(r, SXM_SPORTS_TABLE, tableParam);

        // Display favorites for the request.
        timeNow = (uint)sxm_time_now();
        if ((r->favLastExtTime + SECONDS_IN_MINUTE) < timeNow)
        {
            for (i = 0; i < r->favCount; i++)
                display_table(r, SXM_SPORTS_TEAM_EVENTS, r->fav[i]);

            r->favLastExtTime = timeNow;
        }
        break;

    default:
        cli_printf("Unhandled type in request callback: %08x", type);
    };
}

static void AddFavorite(UIRequest *r, ushort teamId)
{
    if (r->favCount < CLI_ARRAY_SIZE(r->fav))
        r->fav[r->favCount++] = teamId;
}

//
//  create an interest in a particular league
//  and add to the linked-list of known requests
//
static UIRequest *MakeRequest(char *league, int tableType)
{
    int rc;
    UIRequest *r;

    cli_printf("Request: %s", league);

    // allocate a UIRequest struct
    if ((r = (UIRequest*)sxe_malloc(sizeof(UIRequest))) == NULL)
    {
        cli_parser_error("Could not allocate request for league: %s", league);
        return NULL;
    }

    // initialize the request fields
    r->gdref = INVALID_GDREF;
    r->favCount = 0;
    strncpy(r->league, league, sizeof(r->league) - 1);
    r->tableType = tableType;
    r->favLastExtTime = 0;

    // make service request, specify notifiation callback
    rc = sxm_sports_request(league, callback_request, r, &r->handle);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_sports_request", rc);
        sxe_free(r);
        return NULL;
    }

    // link it into the global UIRequest list
    r->link = uiRequestList;
    uiRequestList = r;

    return r;
}

static void removeRequests(void)
{
    UIRequest *r;
    int rc;

    while (uiRequestList)
    {
        cli_printf("Remove: %s", uiRequestList->league);
        r = uiRequestList->link;
        if ((rc = sxm_sports_remove(uiRequestList->handle)) != SXM_E_OK)
            cli_sdk_error("sxm_sports_remove", rc);
        else
            sxe_free(uiRequestList);
        uiRequestList = r;
    }
}

static void addRequests()
{
    UIRequest *r;

    // request interest in all sports
    //MakeRequest("cbk", TABLE_TYPE_H2H);
    //MakeRequest("mlb", TABLE_TYPE_H2H);
#if 1
    if ((r = MakeRequest("cfb", TABLE_TYPE_H2H)) != NULL)
    {
        AddFavorite(r, 244);    // Rutgers
        AddFavorite(r, 226);    // Penn State
        AddFavorite(r, 215);    // Notre Dame
    }

    MakeRequest("cfl", TABLE_TYPE_H2H);
    if ((r = MakeRequest("mlb", TABLE_TYPE_H2H)) != NULL)
    {
        AddFavorite(r, 4);    // Boston
        AddFavorite(r, 10);   // Detroit
        AddFavorite(r, 27);   // Tampa
        AddFavorite(r, 29);   // Toronto
    }

    MakeRequest("mls", TABLE_TYPE_H2H);
    MakeRequest("nba", TABLE_TYPE_H2H);
    MakeRequest("nfl", TABLE_TYPE_H2H);
    MakeRequest("nhl", TABLE_TYPE_H2H);
    MakeRequest("wcbk", TABLE_TYPE_H2H);
    MakeRequest("wnba", TABLE_TYPE_H2H);

    MakeRequest("pga", TABLE_TYPE_GOLF);
    MakeRequest("lpga", TABLE_TYPE_GOLF);
    MakeRequest("indy", TABLE_TYPE_AUTO);
    MakeRequest("nascar", TABLE_TYPE_AUTO);
#endif
}

/************************************************************************
*                                    *
*            Start/Stop Sports Demo                    *
*            ======================                    *
*                                    *
************************************************************************/
int sports_demo_stop(void)
{
    int rc;

    if (!demo_active)
    {
        cli_printf("Sports demo is not running.");
        return 0;
    }
    cli_printf("Sports demo stop.");

    process_callback = 0;
    removeRequests();

    // Stop the service.
    cli_printf("Stop service.");
    if ((rc = sxm_sports_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_sports_stop", rc);

#if (!SXM_USE_SMS)
#if (!SXM_USE_GEN8)
    rc = sxm_audio_stop(SXI_PWR_MODE_DOWN);
#endif
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_audio_stop", rc);
#endif
    demo_active = 0;
    return rc;
}

#if ((SXM_USE_WBMD_AUDIO) && (!SXM_USE_GEN8))
static void callback_dummy(int type, int param) {
    UNUSED_VAR(type);
    UNUSED_VAR(param);
}
#endif

int sports_demo_start(int debugLevel)
{
    int rc;
    SXMStatus status;
#if ((SXM_USE_WBMD_AUDIO) && (!SXM_USE_GEN8))
    SXMAudioStartParam sStartup;
#endif

    if (demo_active)
    {
        cli_printf("Sports Demo is already running");
        return 0;
    }

    uiRequestList = NULL;
    sports_ready = FALSE;
    audioServiceHasTime = 0;

    cli_printf("Sports demo start.");

    /*  start the SDK */
    sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);

#if !defined(SXM_USE_SMS)

    // is audio service already running?
    rc = sxm_audio_status(&status);
    if (status.service != SXM_SERVICE_STOPPED)
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("Error - audio service is already started.  Please restart cli and module.", rc);
        return rc;
    }

    //  start the SXi and Audio paths
    memset(&acbs, 0, sizeof(acbs));
    // We will synchronize our start up with broadcast time.  Set interest in time updates.
    acbs.radio = sports_callback_time;
    acbs.content = hla_content;
#if ((SXM_USE_WBMD_AUDIO) && (!SXM_USE_GEN8))
    acbs.wbmd = callback_dummy;
    acbs.gmd = callback_dummy;

    /* Set startup tuning parameters */
    memset(&sStartup, 0, sizeof(sStartup));
    sStartup.sid = 1;
    sStartup.overrides = SXI_OVERRIDE_MATURE_ENABLED;
#endif

#if ((SXM_USE_WBMD_AUDIO) && (!SXM_USE_GEN8))
    if ((rc = sxm_audio_start_wbmd(sports_callback_audio, &acbs, &sStartup, 0)) == SXM_E_OK)
#else
    if ((rc = sxm_audio_start(sports_callback_audio, &acbs, 0)) == SXM_E_OK)
#endif
    {
#if ((!SXM_USE_WBMD_AUDIO) && (!SXM_USE_GEN8))
        rc = (ATU_REQ_SUCCESS == sxm_audio_tune_sid(1, SXI_OVERRIDE_MATURE_ENABLED)) ? SXM_E_OK : SXM_E_ERROR;
#endif
        if (rc == SXM_E_OK) {
            rc = sxm_time_set_utc_offset(-5 * MINUTES_IN_HOUR);
        }
    }

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("audio-start", rc);
        return rc;
    }

    // We are using sxm_time_now() as our clock for this demo.  
    // It uses time derived from the satellite feed, so we must wait until it is valid.
    rc = 60 * 5;
    while (rc > 0)
    {
        if (audioServiceHasTime)
            break;

        cli_printf("Waiting for audio service to lock onto stream time...");
        sxm_sleep(1);
        rc--;
    }

    // Clear interest in time updates.
    acbs.radio = NULL;
#endif

    cli_printf("Start service.");
    process_callback = 1;

    if ((rc = sxm_sports_start(callback_sports, debugLevel)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_sports_start", rc);
        return rc;
    }

    rc = sxm_time_set_utc_offset(-5 * MINUTES_IN_HOUR);
    if (rc != SXM_E_OK)
    {
        sxm_sports_stop();
        cli_sdk_error("sxm_time_set_utc_offset", rc);
        return rc;
    }

    cli_printf("Waiting for sports service...");
    while (!sports_ready)
        sxm_sleep(1);

    cli_printf("\nSports service ready.");

    demo_active = 1;
    return rc;
}
#endif

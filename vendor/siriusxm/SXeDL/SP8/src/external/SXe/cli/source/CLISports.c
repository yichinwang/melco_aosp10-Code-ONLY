/************************************************************************
 *
 *            CLI_SPORTS.C
 *            ============
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc.
 *                                                 All Rights Reserved.
 *               Licensed Materials - Property of Sirius XM Radio, Inc.
 *
 *    Test Program for the SXM Sports SDK
 *
 ************************************************************************/
#include <sxm_build.h>
#if SXM_USE_SPORTS
#include <sxm_sports.h>
#include "sxm_sdk_cli.h"

// Bit checking macro
#define BITSET(_field,_bit) ((uint)(_field) & (1u << (byte)(_bit)))

/* the application-level request structure */
typedef struct
{
	ptr handle;
	char* league;
	SXMSportsRow* srow;
	SXMSportsRaw* sraw;
}TRequest;

SXMSportsRow gRow[15];
SXMSportsRaw gRaw[15];

static TRequest gNulRequest = {NULL, "nul", &gRow[0], &gRaw[0]};

/* requests for full list of well-know leagues */
#if 1
static TRequest gRequest[14] =
{
    {NULL, "cbk", 		&gRow[1], 	&gRaw[1]},
    {NULL, "cfb", 		&gRow[2], 	&gRaw[2]},
    {NULL, "cfl", 		&gRow[3], 	&gRaw[3]},
    {NULL, "indy",		&gRow[4], 	&gRaw[4]},
    {NULL, "lpga", 	    &gRow[5], 	&gRaw[5]},
    {NULL, "mlb", 		&gRow[6], 	&gRaw[6]},
    {NULL, "mls", 		&gRow[7], 	&gRaw[7]},
    {NULL, "nascar", 	&gRow[8], 	&gRaw[8]},
    {NULL, "nba", 		&gRow[9], 	&gRaw[9]},
    {NULL, "nfl", 		&gRow[10], 	&gRaw[10]},
    {NULL, "nhl", 		&gRow[11], 	&gRaw[11]},
    {NULL, "pga", 		&gRow[12], 	&gRaw[12]},
    {NULL, "wcbk", 	    &gRow[13], 	&gRaw[13]},
    {NULL, "wnba", 	    &gRow[14], 	&gRaw[14]},
};
#else
/* requests for abbreviated list of well-know leagues */
static TRequest gRequest[4] =
{
    {NULL, "indy",		&gRow[4], 	&gRaw[4]},
    {NULL, "lpga", 	&gRow[5], 	&gRaw[5]},
    {NULL, "nascar", 	&gRow[8], 	&gRaw[8]},
    {NULL, "pga", 		&gRow[12], 	&gRaw[12]},
};
#endif

extern int sports_demo_start(int);
extern int sports_demo_stop(void);
static void get(TRequest* r, uint type, int tableParam);
static int get_leagues(void);

static Value *help_command(CliParserDesc, int);
static Value *monitor_add_command(CliParserDesc parserDesc, int si);
static void callback_sports(int type, int param);
static void show_sports_row(SXMSportsRow *r);
static void show_sports_raw(SXMSportsRaw *r);
static Value *show_variable_command(CliParserDesc parserDesc, int ci);
static void callback_dead(ptr handle, int type, int tableParam, ptr userData);
static int get_leagues(void);
static void get_nested(ptr parentExt, uint type, int tableRef, int mode);

/**************************************************************************//**
*
* The service-level callback registered at service start.  Need to handle
* the broad-scope change indications here.
*
* \param[in] type type of callback
* \param[in] param callback parameter
*
* \note
* The receipt of the SXM_CALLBACK_SPORTS_UPDATING type indicates
* a Broad-Scope-Change (bsc) is in progress and will not be completed
* until the receipt of the SXM_CALLBACK_UPDATED callback type.
*
* \par
* These callbacks are significant for applications implementing
* the 'Extended' Sports Service where Sports and Leagues can be
* 'discovered' during service operation, as opposed to the 'Standard'
* service where Sports and Leagues are fixed.
*
*****************************************************************************/
static void callback_sports(int type, int param)
{

    // Broad-Scope-Change is in progress
    if (type == SXM_CALLBACK_SPORTS_UPDATING)
    {
		cli_printf("SXM_CALLBACK_SPORTS_UPDATING");
    }

    // Broad-Scope-Change completed
    else if (type == SXM_CALLBACK_SPORTS_UPDATED)
    {
    	cli_printf("SXM_CALLBACK_SPORTS_UPDATED");

        // request for the Sports and Leagues
        get(&gNulRequest, SXM_SPORTS_LIST, 0);
        get(&gNulRequest, SXM_SPORTS_LEAGUES, 0);

        // now discover the leagues
    	get_leagues();
    }
    else
    {
        // Other type of callback
    	cli_print_status("callback_sports()", type, param);
    }
}

/**************************************************************************//**
*
* Function to print all the active columns of an extracted Row Service Object.
*
* \param[in] r pointer to the SXMSportsRow to be printed
*
* \return NONE 
*
*****************************************************************************/
static void show_sports_row(SXMSportsRow *r)
{
    uint i;

    // walk through all the columns for this row
    for (i = 0; i < CLI_ARRAY_SIZE(r->value); i++) {
        if (BITSET(r->present, i)) {
            if (BITSET(r->types, i)){
                cli_printf("%d: %-64s", i, r->buffer + r->value[i]);
            } else {
	    	cli_printf("%d: %i", i, r->value[i]);
	    }
	}
}
}

/**************************************************************************//**
*
* Function to print all the active labels of an extracted Raw Service Object.
*
* \param[in] r pointer to the SXMSportsRaw to be printed
*
* \return NONE 
*
*****************************************************************************/
static void show_sports_raw(SXMSportsRaw *r)
{
    uint i;

    // the table defintion reference
    cli_printf("tref: id %d ver %d", SPORTS_TDEF_ID(r->tableref), SPORTS_TDEF_VER(r->tableref));
    cli_printf("cnt : %d", r->count);
    cli_printf("hw  : %d", r->highwater);

    // for each label
    for (i=0; i<r->count; i++){
		if (CLI_BITP(r->types, i)){

            // string value
			cli_printf("%4d:%s", r->lbid[i], r->buffer+r->value[i]);
		}
		else{

            // integer value
			cli_printf("%4d:%d", r->lbid[i],  r->value[i]);
		}
	}
}

static Value *show_variable_command(CliParserDesc parserDesc, int ci)
{
    Value *v;

    v = cli_parser_get(parserDesc, ci);
    if (!v)
    {
        cli_parser_error("Failed to get object");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (v->type == VALUE_INT)
    {
        cli_printf("Int={%d}", v->v.i);
    }
    else if (v->type == VALUE_HANDLE)
    {
        cli_printf("Handle={%08x}", v->v.p);
    }
    else if (v->type == VALUE_OBJECT)
    {
        switch (v->subtype)
        {
        case VALUE_OBJECT_SPORTS_ROW:
            show_sports_row((SXMSportsRow*)v->v.p);
            break;

        case VALUE_OBJECT_SPORTS_RAW:
            show_sports_raw((SXMSportsRaw*)v->v.p);
            break;

        default:
            cli_parser_error("Unknown sports variable type: type=%d", v->subtype);
            CLI_RET_ERROR(PARSE_E_ARG);
            break;
        }
    }

    return NULL;
}

static void callback_dead(ptr handle, int type, int tableParam, ptr userData)
{
    UNUSED_VAR(handle);
    UNUSED_VAR(type);
    UNUSED_VAR(tableParam);
    UNUSED_VAR(userData);
};

static int get_leagues(void)
{
    int rc = SXM_E_OK;
    ptr ext;
    TRequest* r = NULL;
    SXMSportsRow* rows = NULL;
    SXMSportsRow* lr;
    char s[32];
    
    cli_printf("get_leagues(); Start");

    switch(rc) {
    default:
        // We need two request structures: one for the league and one for its tree
	r = (TRequest*)sxe_calloc(2, sizeof(TRequest));
        if  (!r)
        {
	    cli_printf("Failed to allocate request structures");
            rc = SXM_E_NOMEM;
            break;
        }

        // We need two row structures: one for the league and one for its tree
	rows = (SXMSportsRow *)sxe_calloc(2, sizeof(SXMSportsRow));
        if (!rows)
        {
	    cli_printf("Failed to allocate row structures");
            rc = SXM_E_NOMEM;
	    break;
	}

	r[0].srow = &rows[0];
	r[1].srow = &rows[1];

        /* set up for leagues extration */
        if ((rc = sxm_sports_begin(NULL, SXM_SPORTS_LEAGUES, 0, &ext, rows)) != SXM_E_OK)
        {
	    cli_sdk_error("sxm_sports_begin", rc);
	    break;
	}

	lr = r[0].srow;
        for (;;)
        {
	    // Get the root affiliate.
            if ((rc = sxm_sports_extract_row(ext, lr)) != SXM_E_OK)
            {
		if (rc != SXM_E_NOENT)
		    cli_sdk_error("sxm_sports_extract_row", rc);
		break;
	    }

	    cli_printf("League");
	    show_sports_row(lr);

            if (lr->present & SXM_SPORTS_LEAGUE_AFID)
            {
                if (lr->types & (1 << SXM_SPORTS_LEAGUE_AFID))
                {
		    cli_printf("Invalid SXM_SPORTS_LEAGUE_AFID type.  Must be integer it is text");
		    continue;
		} else
		    sxm_sprintf(s, "#%u", lr->value[SXM_SPORTS_LEAGUE_AFID]);
            }
            else
            {
		cli_printf("Failed to find league afid");
		continue;
	    }
	    
	    // Create a request for the league.
            if ((rc = sxm_sports_request(s, callback_dead, NULL, &(r[1].handle))) == SXM_E_OK)
            {
		cli_printf("League Tree");
		get(&r[1], SXM_SPORTS_TREE, 0);

		if ((rc = sxm_sports_remove(r[1].handle)) != SXM_E_OK)
		    cli_sdk_error("sxm_sports_remove", rc);
            }
            else
            {
                cli_sdk_error("sxm_sports_request", rc);
            }
	}

	if (rc != SXM_E_NOENT)
	    cli_sdk_error("sxm_sports_extract_row error", rc);

	if ((rc = sxm_sports_end(ext)) != SXM_E_OK)
	    cli_sdk_error("sxm_sports_end", rc);
    }

    if (r) 
	sxe_free(r);
    if  (rows)
	sxe_free(rows);
    
    cli_printf("get_leagues(); End");

    return rc;
}

static void get_nested(ptr parentExt, uint type, int tableRef, int mode)
{
	int rc, i;
	ptr ext;
	SXMSportsRow row;
	SXMSportsRaw raw;

    if ((rc = sxm_sports_begin_nested(parentExt, (int)type, tableRef, &ext, &row)) != SXM_E_OK) {
		cli_sdk_error("sxm_sports_begin_nested", rc);
		return;
	}

	if(type & SXM_SPORTS_TABLE) {
		cli_printf("Nested Header:");
		show_sports_row(&row);

        if(mode == 1) {
            for (i=0;;i++) {
				if ((rc = sxm_sports_extract_row(ext, &row)) != SXM_E_OK)
					break;

				cli_printf("Row %d:", i);
				show_sports_row(&row);
			}
		}
        else if (mode == 2) {
            for (i=0;;i++) {
                if ((i+1)%2) {
                    if ((rc = sxm_sports_extract_row(ext, &row)) != SXM_E_OK)
                        break;

                    cli_printf("Row %d:", i);
                    show_sports_row(&row);
                }
                else {
                    if ((rc = sxm_sports_extract_raw(ext, &raw)) != SXM_E_OK)
                        break;

                    cli_printf("Raw %d:", i);
                    show_sports_raw(&raw);
                }
            }
        }
        else {
            for (i=0;;i++) {
				if ((rc = sxm_sports_extract_raw(ext, &raw)) != SXM_E_OK)
					break;

				cli_printf("Raw %d:", i);
				show_sports_raw(&raw);
			}
		}
	}

    if (rc != SXM_E_NOENT)
	    cli_sdk_error("sxm_sports_extract_rxw error", rc);

    if ((rc = sxm_sports_end(ext)) != SXM_E_OK)
	    cli_sdk_error("sxm_sports_end", rc);
}

/**************************************************************************//**
*
* Private function to extract and render a Sports Database or Table.
*
* \param[in] TRequest request structure
* \param[in] type the extraction type
* \param[in] tableParam the table
*
* \return NONE
*
*****************************************************************************/
static void get(TRequest *r, uint type, int tableParam)
{
    int rc;
    uint i, j, refid = 0xffffffff;
    ptr ext;

	cli_printf("Get type=%d", type);

    // extraction for NON-TABLE type
    if( (type & SXM_SPORTS_TABLE) == 0 )
    {

        // set up the extraction for this type
        if ((rc = sxm_sports_begin(r->handle, (int)type, tableParam, &ext, r->srow)) != SXM_E_OK)
        {
            cli_sdk_error("sxm_sports_begin", rc);
            return;
        }

        // keep extracting rows until we run out (SXM_E_NOENT) or error
        for (i=0;;i++)
        {
            if ((rc = sxm_sports_extract_row(ext, r->srow)) != SXM_E_OK)
                break;

            cli_printf("Row %d:", i);

            // render the row
            show_sports_row(r->srow);
        }

        // check for extraction error
        if (rc != SXM_E_NOENT)
            cli_sdk_error("sxm_sports_extract_row error", rc);

        // done,..end the extraction
	    if ((rc = sxm_sports_end(ext)) != SXM_E_OK)
		    cli_sdk_error("sxm_sports_end", rc);

	    return;
    }

	//
	// Get table raw.
	//

    cli_printf("SXM_SPORTS_TABLE : raw");

    // begin the extraction
    if ((rc = sxm_sports_begin(r->handle, (int)type, tableParam, &ext, r->srow)) != SXM_E_OK)
    {
	    cli_sdk_error("sxm_sports_begin", rc);
	    return;
	}

    /* the header */
	cli_printf("Header:");
	show_sports_row(r->srow);

    for (i=0;;i++)
    {
		if ((rc = sxm_sports_extract_raw(ext, r->sraw)) != SXM_E_OK)
			break;

        if(i==0)
        {
			cli_printf("Table def");
			get(r, SXM_SPORTS_TDEF, r->sraw->tableref);
		}
		cli_printf("Raw %d:", i);
		show_sports_raw(r->sraw);
	}

	if (rc != SXM_E_NOENT)
	    cli_sdk_error("sxm_sports_extract_raw error", rc);

	if ((rc = sxm_sports_end(ext)) != SXM_E_OK)
	    cli_sdk_error("sxm_sports_end", rc);

	//
	// Get row with nested
	//

	cli_printf("SXM_SPORTS_TABLE : row");

    if ((rc = sxm_sports_begin(r->handle, (int)type, tableParam, &ext, r->srow)) != SXM_E_OK)
    {
	    cli_sdk_error("sxm_sports_begin", rc);
	    return;
	}

    for (i=0;;i++)
    {
		if ((rc = sxm_sports_extract_row(ext, r->srow)) != SXM_E_OK)
			break;

		cli_printf("Row %d:", i);
		show_sports_row(r->srow);

		// Look for referenced tables.
        if(!strcmp(r->league, "pga") || !strcmp(r->league, "lpga"))
        {
			refid = SXM_SPORTS_GOLF_RANK;
		}
        else if(!strcmp(r->league, "nascar") || !strcmp(r->league, "indy"))
        {
			refid = SXM_SPORTS_AUTO_RANK;
		}

		if (refid != 0xffffffff) {
			for (j = 0; j < CLI_ARRAY_SIZE(r->srow->value); j++) {
				if (j == refid) {
					if (BITSET(r->srow->present, j)) {
						// Major issue if tref is not int type.
						if (BITSET(r->srow->types, j)) {
							cli_printf("Rank table reference wrong type.");
						}
						else {
							get_nested(ext, SXM_SPORTS_TABLE, r->srow->value[j], 0);
						}
					}
				}
			}
		}
	}

	if (rc != SXM_E_NOENT)
		cli_sdk_error("sxm_sports_extract_raw error", rc);

	if ((rc = sxm_sports_end(ext)) != SXM_E_OK)
		cli_sdk_error("sxm_sports_end", rc);
}

/**************************************************************************//**
*
* Private function - request-level callback.  Invoked by the service-thread
* whenever data for the requested league has changed.
*
* Multiple requests may be outstanding concurrently and are maintained in a
* global array of application-level request structures.
*
* The callbacks for these requests are invoked serially and randomly,
* whenever data for one of the leagues in one of the requests has changed.
* The global array of requests are then searched to determine which one of
* the requests is being notified, by matching the request handle provided
* by the callback to the appropriate request handle from the global list.
*
* \param[in] handle the handle from the original request
* \param[in] type the extraction type
* \param[in] tableParam table ID 
* \param[in] userData pointer to user context
*
* \return NONE
*
* \note
* Runs in service-thread context.
*
*****************************************************************************/
static void callback_monitor(ptr handle, int type, int tableParam, ptr userData)
{
    uint i;
    TRequest *r = NULL;

    // not using the user context
    UNUSED_VAR(userData);

    // find the global request structure containing this handle 
    for (i=0; i < CLI_ARRAY_SIZE(gRequest); i++)
    {
        if (gRequest[i].handle == handle)
        {
            r = &gRequest[i];
            break;
        }
    }

    // something wrong, handle not in the request list
    if (!r)
    {
        cli_printf("Could not find handle: %p", handle);
        return;
    }

    // log which league got notified
    cli_printf("Request notified: %s", r->league);

    // process this callback based on the type
    switch(type)
    {

    case SXM_SPORTS_UPDATED:
        cli_printf("SXM_SPORTS_UPDATED:");
        cli_printf("Sports:");
        get(r, SXM_SPORTS_LIST, tableParam);
        cli_printf("Leagues:");
        get(r, SXM_SPORTS_LEAGUES, tableParam);
        cli_printf("Tree:");
        get(r, SXM_SPORTS_TREE, tableParam);

        //	for(i=0; i<24;i++){
        //		cli_printf("TDEF: id=%u ver=1", i);
        //		get(r, SXM_SPORTS_TDEF, SPORTS_TDEF_PARAM(i, 1));
        //	}
        break;

    case SXM_SPORTS_TABLE:
        cli_printf("Table: %d(%d,%d)", tableParam, SPORTS_TABLE_AF(tableParam),
            SPORTS_TABLE_IX(tableParam));
        get(r, SXM_SPORTS_TABLE, tableParam);
        break;

    default:
        cli_printf("Unhandled type in request callback: %08x", type);
    };
}

/**************************************************************************//**
*
* Private function - add league requests.
*
* Multiple requests may be outstanding concurrently and are maintained in a
* global array - gRequest - of application-level request structures.
*
* A request is issued for each of the leagues in the global request list
* with a common callback handler.
*
* \param[in] parserDesc
* \param[in] si
*
* \return SXE return code from sxm_sports_request() API.
*
* \note
* Runs in application-thread context.
*
*****************************************************************************/
static Value *monitor_add_command(CliParserDesc parserDesc, int si)
{
    uint i;
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    /* Iterate the static list of league requests */
    for (i = 0; i < CLI_ARRAY_SIZE(gRequest); i++)
    {
        cli_printf("Add request: %s", gRequest[i].league);

        /* issue the request for this league */
        rc = sxm_sports_request(gRequest[i].league,
                                callback_monitor,
                                NULL, &(gRequest[i].handle));
        if (rc != SXM_E_OK)
            cli_sdk_error("sxm_sports_request", rc);
    }

    CLI_RET_INT(rc);
}

/**************************************************************************//**
*
* Private function - remove league requests.
*
* Multiple requests may be outstanding concurrently and are maintained in a
* global array - gRequest - of application-level request structures.
*
* Requests are removed for each of the leagues in the global request list.
*
* \param[in] parserDesc
* \param[in] si
*
* \return SXE return code from sxm_sports_remove() API.
*
* \note
* Runs in application-thread context.
*
*****************************************************************************/
static Value *monitor_remove_command(CliParserDesc parserDesc, int si)
{
    uint i;
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    /* walk through the array of requests */
    for (i = 0; i < CLI_ARRAY_SIZE(gRequest); i++)
    {
        cli_printf("Remove request: %s", gRequest[i].league);

        /* remove the request via the handle */
        if ((rc = sxm_sports_remove(gRequest[i].handle)) != SXM_E_OK)
            cli_sdk_error("sxm_sports_remove", rc);
    }

    CLI_RET_INT(rc);
}

static Value *leagues_command(CliParserDesc parserDesc, int si)
{

    int rc = SXM_E_OK;

    UNUSED_VAR(si);
    UNUSED_VAR(parserDesc);

    get(&gNulRequest, SXM_SPORTS_LEAGUES, 0);

    CLI_RET_INT(rc);
}

static Value *sports_command(CliParserDesc parserDesc, int si)
{

    int rc = SXM_E_OK;

    UNUSED_VAR(si);
    UNUSED_VAR(parserDesc);

    get(&gNulRequest, SXM_SPORTS_LIST, 0);

    CLI_RET_INT(rc);
}

static Value *sports_debug_command(CliParserDesc parserDesc, int si)
{
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_sports_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_sports_set_debug", rc);

    CLI_RET_INT(rc);
}

/***************************************************************************//**
*
* This function starts the sports service
*
*
******************************************************************************/
static Value *sports_start_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int level = 0;

    // get the debug level
    cli_parser_get_debug_level(parserDesc, si, &level);

    // start the sports service
    if ((rc = sxm_sports_start(callback_sports, level)) != SXM_E_OK)
        cli_sdk_error("sxm_sports_start", rc);
    else
        cli_stoplist_push(sxm_sports_stop);

    CLI_RET_INT(rc);
}

static Value *sports_status_command(CliParserDesc parserDesc, int si)
{

    SXMStatus status;
    int rc = sxm_sports_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_sports_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *sports_stop_command(CliParserDesc parserDesc, int si)
{
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_sports_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_sports_stop", rc);
    else
        cli_stoplist_remove(sxm_sports_stop);
    CLI_RET_INT(rc);
}

static void callback_request(ptr handle, int type, int tableParam, ptr userData)
{
    cli_printf("Sports Req Callback: handle=%p type=%08x table=%d(%d,%d) userData=%p",
	       handle, type, tableParam, SPORTS_TABLE_AF(tableParam), SPORTS_TABLE_IX(tableParam), userData);
}

static Value *sports_request_command(CliParserDesc parserDesc, int ci)
{
    Value *pRetHandle;
    char* league;
    int rc;

    // Get the league variable.
    league = cli_parser_get_qstring(parserDesc, ci);
    if (!league)
    {
        cli_parser_error("Failed to get league.");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    pRetHandle = cli_parser_get_handle(parserDesc, ci+1);
    if (pRetHandle == NULL)
    {
        cli_printf("second argument must be handle");
        CLI_RET_INT(PARSE_E_ARG);
    }

    rc = sxm_sports_request(league, callback_request, NULL, &pRetHandle->v.p);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_sports_request", rc);

    CLI_RET_INT(rc);
}

static Value *sports_remove_command(CliParserDesc parserDesc, int si)
{
    ptr handle = NULL;
    int rc;

    ARG_HANDLE(0, sports_remove, VALUE_OBJECT_UNDEFINED, handle);

    if ((rc = sxm_sports_remove(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_sports_remove", rc);

    CLI_RET_INT(rc);
}

static Value *sports_begin_command(CliParserDesc parserDesc, int si)
{
    SXMSportsRow* row = NULL;
    ptr req = NULL;
    Value *ext = NULL;
    int type, p1;
    int rc;

    ARG_HANDLE(0, sports_begin, VALUE_OBJECT_UNDEFINED, req);

    ARG_INT(1, sports_begin, type);
    ARG_INT(2, sports_begin, p1);

    ext = cli_parser_get_handle(parserDesc, si + 3);
    if (ext == NULL)
    {
        cli_parser_error("fourth argument must be handle");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    row = (SXMSportsRow*)cli_parser_get_object_subtype(parserDesc, si + 4,
                                                       VALUE_OBJECT_SPORTS_ROW);

    rc = sxm_sports_begin(req, type, p1, &ext->v.p, row);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_sports_begin", rc);

    CLI_RET_INT(rc);
}

static Value *sports_row_command(CliParserDesc parserDesc, int si)
{
    ptr handle = NULL;
    SXMSportsRow* row = NULL;
    int rc;

    ARG_HANDLE(0, sports_row, VALUE_OBJECT_UNDEFINED, handle);

    row = (SXMSportsRow*)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                       VALUE_OBJECT_SPORTS_ROW);

    cli_printf("Row command: handle %08x row %08x", handle, row);

    rc = sxm_sports_extract_row(handle, row);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_sports_extract_row", rc);

    CLI_RET_INT(rc);
}

static Value *sports_end_command(CliParserDesc parserDesc, int si)
{
    ptr handle = NULL;
    int rc;

    ARG_HANDLE(0, sports_end, VALUE_OBJECT_UNDEFINED, handle);

    if ((rc = sxm_sports_end(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_sports_end", rc);

    CLI_RET_INT(rc);
}

static Value *demo_start_command(CliParserDesc parserDesc, int ci)
{
    int rc;
    int level = 0;

    cli_parser_get_int(parserDesc, ci, &level);
    
    rc = sports_demo_start(level);
    CLI_RET_INT(rc);
}

static void callback_monitor_drive(ptr handle, int type, int tableParam, ptr userData)
{
    TRequest *r = (TRequest *)userData;

    if (!r) {
        cli_printf("Could not find handle: %p", handle);
        return;
    }

    cli_printf("Request notified: %s", r->league);

    switch(type) {
    case SXM_SPORTS_UPDATED:
        {
            cli_printf("SXM_SPORTS_UPDATED:");
            cli_printf("Sports:");
            get(r, SXM_SPORTS_LIST, tableParam);
            cli_printf("Leagues:");
            get(r, SXM_SPORTS_LEAGUES, tableParam);
            cli_printf("Tree:");
            get(r, SXM_SPORTS_TREE, tableParam);
            break;
        }
    case SXM_SPORTS_TABLE: 
        {
            cli_printf("Table: %d(%d,%d)", tableParam, SPORTS_TABLE_AF(tableParam),
                SPORTS_TABLE_IX(tableParam));
            get(r, SXM_SPORTS_TABLE, tableParam);
            break;
        }
    default:
        cli_printf("Unhandled type in request callback: %08x", type);
    };
}


static Value *drive_test_command(CliParserDesc parserDesc, int ci)
{
    int time = 60;    // mins
    int period = 60;  // secs
    int rc;
    int debugLevel = 0;
    int i = 0;
    char *league_name;

    if (cli_parser_get_int(parserDesc, ci, &time) == 0)
    {
        cli_printf("Time parameter is not specified or incorrect. %d mins is used by default", time);
    }

    if (time <= 15)
    {
        period = 30;
    }

    time *= 60; //secs

    league_name = cli_parser_get_word(parserDesc, ci+1);
    if ( league_name == NULL)
    {
        cli_printf("League name is not specified or incorrect. MLB is used by default");
        league_name = "mlb";
    }

    // Getting debug level (if provided)
    cli_parser_get_int(parserDesc, ci+2, &debugLevel);

    if ((rc = sxm_sports_start(callback_sports, debugLevel)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_sports_start", rc);
        CLI_RET_INT(rc);
    }

    cli_printf("Waiting for sports service...");

    sxm_sleep(20);

    cli_printf("===================== SPORTS DRIVE TEST IS STARTED ==================");

    // Looking for league name in a global table
    while ( !strequ(league_name, gRequest[i].league) )
    {
        ++i;
        if (i == sizeof(gRequest)/sizeof(gRequest[0]))
        {
            // League is not found. Use "MLB" (i = 5)
            i = 5;
            break;
        }
    }

    cli_printf("Add request: %s", gRequest[i].league);
    if ((rc = sxm_sports_request(gRequest[i].league, callback_monitor_drive,
        &gRequest[i], &(gRequest[i].handle))) != SXM_E_OK)
    {
        cli_sdk_error("sxm_sports_request", rc);
        CLI_RET_INT(rc);
    }
    while (time > 0) 
    {
        cli_printf("\n========================================================");
        cli_printf("Time remaining:      %d: ===",  time);
        cli_printf("========================================================\n");
      
        sxm_sleep((uint)period);
        time = time-period;
    }


    if ((rc = sxm_sports_remove(gRequest[i].handle)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_sports_remove", rc);
        CLI_RET_INT(rc);
    }

    // Stop the service.
    cli_printf("Stop service.");
    if ((rc = sxm_sports_stop()) != SXM_E_OK)
    {
        cli_sdk_error("sxm_sports_stop", rc);
        CLI_RET_INT(rc);
    }

    cli_printf("===================== SPORTS DRIVE TEST IS FINISHED SUCCESSFULLY ==================");
    CLI_RET_INT(SXM_E_OK);
}

static Value *demo_stop_command(CliParserDesc parserDesc, int si)
{
    int rc;
    UNUSED_VAR(si);

    rc = sports_demo_stop();
    CLI_RET_INT(rc);
}

static Value *vrow_command(CliParserDesc parserDesc, int si)
{
    SXMSportsRow* p = HEAPNEW(SXMSportsRow);

    UNUSED_VAR(si);

    CLI_RET_OBJECT(VALUE_OBJECT_SPORTS_ROW, p);
}

static Value *vraw_command(CliParserDesc parserDesc, int si)
{
    SXMSportsRaw* p = HEAPNEW(SXMSportsRaw);

    UNUSED_VAR(si);

    CLI_RET_OBJECT(VALUE_OBJECT_SPORTS_RAW, p);
}

static Value *sports_version_command(CliParserDesc parserDesc, int si)
{
    int ret;
    uint ver;

    UNUSED_VAR(si);

    ret = sxm_sports_get_version(&ver);
    if (ret == SXM_E_OK)
        cli_printf("Version is %d", ver);
    else
        cli_sdk_error("sxm_sports_get_version", ret);

    CLI_RET_INT(ret);
}

static Prefix commands[] = {
    {"debug", sports_debug_command, "[debug].  change the debug level on the sports module"},
    {"demo_start", demo_start_command, "[debug]"},
    {"demo_stop", demo_stop_command, ""},
    {"drive", drive_test_command, "[time] [league] [debug]. Start the sports drive test"},
    {"help", help_command, "print this text"},

    {"req_add", sports_request_command, "req_add \"league\" $req_handle $row"},
    {"req_remove", sports_remove_command, "req_remove $req_handle"},
    
    {"ext_begin", sports_begin_command, "ext_begin $req_handle type p1 $ext_handle $row"},
    {"ext_row", sports_row_command, "ext_row $ext_handle $row"},
    {"ext_end", sports_end_command, "ext_end $ext_handle"},
    
    {"vrow", vrow_command, "$row = vrow"},
    {"vraw", vraw_command, "$raw = vraw"},

    {"mon_add", monitor_add_command, "mon_add"},
    {"mon_rem", monitor_remove_command, "mon_rem"},
    
    {"leagues", leagues_command, "leagues"},
    {"sports", sports_command, "sports"},

    {"show", show_variable_command, "show $var"},

    {"start", sports_start_command, "[debug].  start the sports service"},
    {"status", sports_status_command, "show the status of the sports module"},
    {"stop", sports_stop_command, "stop the sports service"},
    {"version", sports_version_command, "show baseline version"},

    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si)
{

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_sports_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "sports", si, commands);
}
#endif

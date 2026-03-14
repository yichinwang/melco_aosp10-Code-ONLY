/************************************************************************
 *
 *            CLIApogeeShow.c
 *            ===============
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Display various apogee data structures
 *
 ************************************************************************/

#include "sxm_build.h"

#if SXM_USE_APOGEE

#include "CLIApogeeInternal.h"
#include "sxm_sdk_cli.h"

static char ctemp[1024*16];

/*******************************************************************************
 *
 * Function    :  print_bsa_filter
 *
 * Description :  This function displays BSA Filter information.
 *
 * Parameters  :
 *          1  :  ix - Filter ID.
 *          2  :  count - Number of Linears in the filter.
 *          3  :  bits - Pointer to set of flags indicating filter status of each Linear.
 *
 * Returns     :  Nothing
 *
 * Note        : 
 *
 ********************************************************************************/
static void print_bsa_filter(uint ix, uint count, uint *bits) {
    uint i;

    cli_printf("    BSA Filter %d. %4d Linears", ix, count);

    ctemp[0] = '\0';
    cli_prints(ctemp, "        ");
    for (i = 0; i < count; i++) {
        if  (i && !(i % 100)) {
            cli_puts(ctemp);
            ctemp[0] = '\0';
            cli_prints(ctemp, "        ");
        } else  if (i && !(i % 10))
            cli_prints(ctemp, " ");
    
        cli_prints(ctemp, "%d", (CLI_BITP(bits, i)) ? 1 : 0);
    }
    cli_puts(ctemp);
}

/*******************************************************************************
 *
 * Function    :  show_apogee_request
 *
 * Description :  This function displays Request information.
 *
 * Parameters  :
 *          1  :  req - Pointer to Request data to display.
 *
 * Returns     :  Nothing
 *
 * Note        : 
 *
 ********************************************************************************/
void show_apogee_request(SXMApogeeRequest *req) {
    int i, bsaCount;

    bsaCount = CLI_MIN(req->bsac, SXM_APOGEE_MAX_REQ_BSAREF_COUNT);
    ctemp[0] = '\0';
    cli_printf("Request Handle 0x%08x.  BSAs %2d,", req, bsaCount);

    ctemp[0] = '\0';
    cli_prints(ctemp,"     ");
    for(i = 0; i < bsaCount; i++) {
        if (i && !(i%10)) {
            cli_puts(ctemp);
            ctemp[0] = '\0';
            cli_prints(ctemp,"     ");
        }
        cli_prints(ctemp, "(%2d,%2d) ", BSAREF_TABLE(req->bsaref[i]), BSAREF_INDEX(req->bsaref[i]));
    }
    cli_puts(ctemp);
}

/*******************************************************************************
 *
 * Function    :  show_apogee_bsa_filter
 *
 * Description :  This function displays BSA Filter information.
 *
 * Parameters  :
 *          1  :  f - Pointer to Filter data to display.
 *
 * Returns     :  Nothing
 *
 * Note        : 
 *
 ********************************************************************************/
void show_apogee_bsa_filter(SXMApogeeBSAFilter *f) {
    uint bitCount = CLI_MIN(f->lc, SXM_APOGEE_MAX_BSA_LINEAR_COUNT);
    
    print_bsa_filter(0, bitCount, f->lf);
}

/*******************************************************************************
 *
 * Function    :  show_apogee_filter
 *
 * Description :  This function displays Filter information.
 *
 * Parameters  :
 *          1  :  filter - Pointer to Filter data to display.
 *
 * Returns     :  Nothing
 *
 * Note        : 
 *
 ********************************************************************************/
void show_apogee_filter(SXMApogeeFilter *filter) {
    uint i, bsaCount, bitCount;

    bsaCount = CLI_MIN(filter->bsac, SXM_APOGEE_MAX_REQ_BSAREF_COUNT);
    cli_printf("Filter Handle 0x%08x BSA count %4d {", filter, bsaCount);
    
    for (i = 0; i < bsaCount; i++) {
        bitCount = CLI_MIN(filter->f[i].lc, SXM_APOGEE_MAX_BSA_LINEAR_COUNT);
        print_bsa_filter(i, bitCount, filter->f[i].lf);
    }
    cli_printf("}");
}

/*******************************************************************************
 *
 * Function    :  show_apogee_flow_vector
 *
 * Description :  This function displays Flow Vector information.
 *
 * Parameters  :
 *          1  :  vec - Pointer to Flow data to display.
 *
 * Returns     :  Nothing
 *
 * Note        : 
 *
 ********************************************************************************/
void show_apogee_flow_vector(SXMApogeeFlowVector* vec) {
    int i, j;

    cli_printf("Flow Vector (TMC start:%5d TMC end:%5d count:%4d)\n", vec->tmc_start, vec->tmc_end, vec->count);

    for (i = 0; i < vec->count; i += 8) {
        ctemp[0] = '\0';
        cli_prints(ctemp, "      |+ ");
        for  (j = 0; j < 8; j++)
            cli_prints(ctemp, "%2d:%d ", vec->speed[i+j][0], vec->flow[i+j][0]);
        cli_prints(ctemp, " |   |- ");
        for  (j = 0; j < 8; j++)
            cli_prints(ctemp, "%2d:%d ", vec->speed[i+j][1], vec->flow[i+j][1]);
        cli_prints(ctemp, " |");
        cli_puts(ctemp);
    }
}

/*******************************************************************************
 *
 * Function    :  show_apogee_ramp_vector
 *
 * Description :  This function displays Ramp Vector information.
 *
 * Parameters  :
 *          1  :  vec - Pointer to Ramp data to display.
 *
 * Returns     :  Nothing
 *
 * Note        : 
 *
 ********************************************************************************/
void show_apogee_ramp_vector(SXMApogeeRampVector *vec) {
    int i;
    
    ctemp[0] = '\0';
    cli_printf("Ramp Vector(%d)", vec->count);

    for (i = 0; i < vec->count; i++) {
        if (i && !(i%10))
            cli_prints(ctemp, "| ");
        cli_prints(ctemp, "%1d: %d:%1d ", vec->flow[i], vec->tmc[i], vec->type[i]);
    }
    cli_puts(ctemp);
}

/*******************************************************************************
 *
 * Function    :  show_apogee_ci_message
 *
 * Description :  This function displays Construction and Incident information.
 *
 * Parameters  :
 *          1  :  msg - Pointer to C & I data to display.
 *
 * Returns     :  Nothing
 *
 * Note        : 
 *
 ********************************************************************************/
void show_apogee_ci_message(SXMApogeeCIMessage* msg) {
#if SXM_USE_FIX
    char sLat[SXM_FIXED_DISPLAY_BUFFER_SIZE], sLon[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif

    if (msg->etype == 1)
        cli_printf( "CI Message(Geo) %08x.%d", msg->id, msg->sequence);
    else
        cli_printf( "CI Message(TMC) %08x.%d", msg->id, msg->sequence);
    
    cli_printf("      etype: %d", msg->etype);
    cli_printf("      event: %d", msg->event);
    cli_printf("   severity: %d", msg->severity);
    cli_printf("       text: %s", msg->text);

    if (msg->etype == 1) {
#if SXM_USE_FIX
        cli_printf("    lon,lat: %s,%s", sxm_fix_sprint(sLon, msg->loc.ll.geo.lon) ,
                   sxm_fix_sprint(sLat, msg->loc.ll.geo.lat));
#else
        cli_printf("    lon,lat: %f,%f", msg->loc.ll.geo.lon,
           msg->loc.ll.geo.lat);
#endif
        cli_printf("       desc: %s", msg->loc.ll.desc);
    } else {
        cli_printf("            tmc: %d%c%d", msg->loc.tmc.tmc,
               msg->loc.tmc.direction == 0 ? '+' : '-',
               msg->loc.tmc.offset);
        cli_printf("         extent: %d", msg->loc.tmc.extent);
        cli_printf("      start_tmc: %d.%d", msg->loc.tmc.start_tmc, msg->loc.tmc.start_offset);
    }
}
#endif

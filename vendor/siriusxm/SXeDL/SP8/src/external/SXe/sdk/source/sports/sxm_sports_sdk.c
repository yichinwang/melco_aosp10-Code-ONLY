/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_sports_sdk.c
 * \author Leslie French, Sergey Kotov
 * \date 8/20/2013
 *
 * Sports interface when using the SDK for low-level I/O
 *
 ******************************************************************************/

#include "sxm_sports_internal.h"

static SportsService *service = NULL;

int sxm_sports_lli_start(SportsService *ids) {
    service = ids;
    return sxm_lli_start(&service->ds, &service->lli, NULL, NULL);
}

int sxm_sports_lli_stop() {
    return sxm_lli_stop(service->lli);
}


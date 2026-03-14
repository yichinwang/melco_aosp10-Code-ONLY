/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_fishmap.c
 * \author Gromazin Oleg
 * \date 01/10/2018
 *
 * Implementation of the SXM SDK for Fishmapping Service
 *
 ******************************************************************************/
#include <sxm_build.h>

#if SXM_USE_FISHMAP
#include "sxm_fishmap.h"
#ifdef SDKFILES_STANDALONE_BUILD
#define SDKFILES_BUILDER
#include "sxm_fishmap_internal.h"
#undef SDKFILES_BUILDER
#else
#include "sxm_fishmap_internal.h"
#endif // !SDKFILES_STANDALONE_BUILD


static PTSDescription fishmap_service = {   //Description of Fishmaping PTS service
    FISHMAP,                                //Service id.
    SXM_FISHMAP_SERVICE_NAME,               //Service name
    SXM_FISHMAP_CFILE_FORMAT,               //CFile format
    SXM_FISHMAP_CFILE_PREFIX,               //PTS CFile prefix
    SXM_FISHMAP_CFILE_VERSION,              //CFile schema version
    { 
        SXM_FISHMAP_DSI_1,
        SXM_FISHMAP_DSI_2, 
        SXM_FISHMAP_DSI_3, 
        SXM_FISHMAP_DSI_4, 
        SXM_FISHMAP_DSI_5,
        SXM_FISHMAP_DSI_6 
    },                                      //DSI
    SXM_FISHMAP_MAX_COUNT_DAU,              //Max count of description AU
    SXM_FISHMAP_MAX_COUNT_UAU,              //Max count of update AU
    SXM_FISHMAP_MAX_SIZE_DAU,               //Max size of description AU
    SXM_FISHMAP_MAX_SIZE_UAU,               //Max size of update AU
    SXM_FISHMAP_MAX_COUNT_AU_PER_SAU,       //Max count AU in one SAU
    SXM_FISHMAP_MAX_PRODUCT_COUNT,          //MAX Product count
    SXM_FISHMAP_MAX_PD_CAROUSEL_SIZE,       //Description carousel size
    SXM_FISHMAP_MAX_PU_CAROUSEL_SIZE        //Update carousel size
};
#ifndef SDKFILES_STANDALONE_BUILD
//Generate PTS proxy methods
PTS_SERVICE_GENERATE(fishmap)
#endif

#ifdef SDKFILES_STANDALONE_BUILD
PTSDescription* sxm_fishmap_description(void) {
    return &fishmap_service;
}
#endif // SDKFILES_STANDALONE_BUILD

#endif
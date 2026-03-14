/************************************************************************
 *                                                                      *
 *            SXM_GRAPHWX_HEADERS.C                                     *
 *            =====================                                     *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Common Headers for Graphical Weather Products                     *
 *                                                                      *
 ************************************************************************/

#include "sxm_graphwx_internal.h"
#include <sxm_sdk.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>

/*******************************************************************************
 *
 * Function    :  get_time
 *
 * Description :  Validates and extracts the time from a received product 
 *             :  header.  This includes the valid and issue time of a generic 
 *             :  header.
 *
 * Parameters  :  
 *          1  :  pkt = pointer to received data
 *          2  :  ret = pointer that will receive the time

 *
 * Returns     :  SXM_E_OK = validated and extracted the time/date
 *             :  SXM_E_INVAL = received time/date is invalid
 *
 * Note        :  
 *
 ********************************************************************************/

static int get_time(SXMBitBuff *pkt, UINT16 base_year, uint *ret)
{
    byte mm, dd, h, m;
    int rc;
    SXMTime now, then;

    if ((rc = sxm_sxi_extract_time(&now)) != 0)
    {
        return rc;
    }

    NEXT_TO(byte, mm, 4);
    NEXT_TO(byte, dd, 5);
    NEXT_TO(byte, h, 5);
    NEXT_TO(byte, m, 6);

    //validate date and time
    if  (mm < 1 || mm > 12 || dd < 1 || dd > 31 || h > 23 || m > 59)
    {
        return SXM_E_INVAL;
    }
    if (base_year == NOW_YEAR) {
        if (mm == 1 && now.mon == 12)
        {
            then.year = (ushort)(now.year + 1);
        }
        else if (mm == 12 && now.mon == 1)
        {
            then.year = (ushort)(now.year - 1);
        }
        else
        {
            then.year = now.year;
        }
    }
    else {
        then.year = base_year;
    }
    then.mon = mm;
    then.day = dd;
    then.hour = h;
    then.min = m;
    then.sec = 0;
    *ret = (uint)sxm_time_encode(&then);

    if  (pkt->err)
    {
        return SXM_E_INVAL;
    }
    return 0;
}

/*******************************************************************************
 *
 * Function    :  get_mbr
 *
 * Description :  Validates and extracts the mbr from a received product header.
 *
 * Parameters  :  
 *          1  :  pkt = pointer to received data
 *          2  :  ret = pointer that will receive the mbr

 *
 * Returns     :  SXM_E_OK = validated and extracted the mbr
 *             :  SXM_E_INVAL = received mbr is invalid
 *
 * Note        :  
 *
 ********************************************************************************/

static int get_mbr(SXMBitBuff *pkt, SXMIGraphwxMBR *ret)
{
    NEXT_TO(short, ret->ur_lat, 15);
    if  (ret->ur_lat & 0x4000)
    {
        ret->ur_lat = (short)(ret->ur_lat | 0x8000);
    }
    NEXT_TO(short, ret->ll_lon, 16);
    NEXT_TO(short, ret->ll_lat, 15);
    if  (ret->ll_lat & 0x4000)
    {
        ret->ll_lat = (short)(ret->ll_lat | 0x8000);
    }
    NEXT_TO(short, ret->ur_lon, 16);

    if  (pkt->err)
    {
        return SXM_E_INVAL;
    }

    //  check we are in the top-left quadrant

    if  (ret->ll_lat < 0 || ret->ur_lon > 0)
    {
        return SXM_E_INVAL;
    }

    //  check the mbr is correctly oriented

    if  (ret->ll_lat >= ret->ur_lat ||
         ret->ll_lon >= ret->ur_lon)
    {
        return SXM_E_INVAL;
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_get_header
 *
 * Description :  extracts the header from a received product packet.
 *
 * Parameters  :  
 *          1  :  pkt = pointer to received data
 *          2  :  hdr = pointer that will receive the hdr

 *
 * Returns     :  SXM_E_OK = validated and extracted the header
 *             :  SXM_E_INVAL = received header is invalid
 *
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_get_header(SXMBitBuff *pkt, SXMIGraphwxHeader *hdr)
{
    int rc;

    NEXT_TO(byte, hdr->type, 1);
    NEXT_TO(ushort, hdr->id, 9);

    if  ((rc = get_time(pkt, hdr->base_year, &hdr->issue)) != 0)
    {
        return rc;
    }
    if  ((rc = get_time(pkt, hdr->base_year, &hdr->valid)) != 0)
    {
        return rc;
    }
    return get_mbr(pkt, &hdr->mbr);
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_get_raster
 *
 * Description :  extracts raster information from a received product header.
 *
 * Parameters  :  
 *          1  :  pkt = pointer to received data
 *          2  :  ras = pointer that will receive the raster information

 *
 * Returns     :  SXM_E_OK = validated and extracted the header
 *             :  SXM_E_INVAL = received header is invalid
 *
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_get_raster(SXMBitBuff *pkt, SXMIGraphwxRaster *ras)
{
    int i;

    NEXT_TO(ushort, ras->nrows, 13);
    NEXT_TO(ushort, ras->ncols, 13);
    NEXT_TO_ADD(byte, ras->depth, 3, 1);
    NEXT_TO_ADD(byte, ras->planes, 3, 1);

    for  (i = 0; i < 8 && i < ras->planes; i++)
    {
        NEXT_TO(byte, ras->prec[i], 8);
        NEXT_TO(char, ras->off[i], 8);
    }
    if  (pkt->err)
    {
        return SXM_E_INVAL;
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_get_lohi
 *
 * Description :  extracts station information from a received 
 *                station list product header.  This returns a 16 bit value
 *                based on an existing pointer into the received header
 *
 * Parameters  :  
 *          1  :  pkt = pointer to received data
 *
 *
 * Returns     :  16 bit value from data packet
 *
 * Note        :  
 *
 ********************************************************************************/

uint sxm_graphwx_get_lohi(SXMBitBuff *pkt)
{
    uint res, b;

    NEXT(res, 8);
    NEXT(b, 8);
    res |= (b << 8);
    NEXT(b, 8);
    res |= (b << 16);
    NEXT(b, 8);
    res |= (b << 24);
    return res;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_get_section
 *
 * Description :  extracts section information from a received 
 *                station list or stats product header.  
 *
 * Parameters  :  
 *          1  :  pkt = pointer to received data
 *          2  :  icf = pointer that will receive the input compression format
 *          3  :  ocf = pointer that will receive the output compression format
 *          4  :  section = pointer that will receive the section size
 *
 *
 * Returns     :  SXM_E_INVAL = invalid packet
 *             :  SXM_E_OK = retrieved information about the section
 *
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_get_section(SXMBitBuff *pkt, byte *icf, byte *ocf, uint *section)
{
    NEXT_TO(byte, *icf, 4);
    NEXT_TO(byte, *ocf, 4);
    *section = sxm_graphwx_get_lohi(pkt);

    if  (pkt->err)
    {
        return SXM_E_INVAL;
    }

    //  icf and ocf in the range 0..5
    if  (*icf > 5 || *ocf > 5)
    {
        return SXM_E_INVAL;
    }

    //  maximum section size is 65535 bytes
    if  (*section > 65535)
    {
        return SXM_E_INVAL;
    }
    return SXM_E_OK;
}



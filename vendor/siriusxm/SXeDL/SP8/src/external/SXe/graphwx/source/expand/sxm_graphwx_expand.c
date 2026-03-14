/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_graphwx_expand.c
 * \author Leslie French
 * \date 8/20/2013
 *
 * De-compress WSI compressed sections.
 *
 ******************************************************************************/

#include <sxm_build.h>
#if !SXM_USE_FIX

#include <util/sxm_parallel_malloc.h>
#include <sxm_graphwx_expand_internal.h>
#include <util/sxm_deflate.h>
#include <util/sxm_memory_internal.h>

#ifdef DEBUG_VAR
#undef DEBUG_VAR
#endif
#define DEBUG_VAR   debugLevel

#ifdef DEBUG_TAG
#undef DEBUG_TAG
#endif
#define DEBUG_TAG   "WXGEXP"

static int debugLevel = 0;
#define EXPAND_BUF_SIZE (8 << 21)

/*****************************************************************************//**
 *
 * The function sxm_graphwx_expand_set_debug set debug Lvl for extract method logging
 *
 * \param[in] debug_lvl    Level of debugging desired.
 *
 ********************************************************************************/
void sxm_graphwx_expand_set_debug(int debug_lvl) {
    debugLevel = debug_lvl;
}

/*******************************************************************************
 *
 * Function    :  get_lohi
 *
 * Description :  Construct a uint from byte pointer
 *
 * Parameters  :
 *          1  :  b = pointer to memory containing data to be converted.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static uint get_lohi(byte *b)
{
    return ((uint)b[3] << 24) | ((uint)b[2] << 16) | 
        ((uint)b[1] << 8) | b[0];
}

/*******************************************************************************
 *
 * Function    :  deflate_section
 *
 * Description :  Deflates a zlib compressed block of data
 *
 * Parameters  :
 *          1  :  pkt = pointer to zlib compressed data.
 *          2  :  out = pointer to memory where the uncompressed data will be
 *             :  placed
 *          3  :  out_size = the out buffer size in bytes
 *
 * Returns     :  -1 = deflate failed or
 *             :  the size of the decompressed data placed into "out"
 *
 * Note        :  
 *
 ********************************************************************************/
static int deflate_section(SXMBitBuff *pkt, byte *out, size_t out_size)
{
    byte b1, b2;
    int dl = -1;

    NEXT_TO(byte, b1, 8);
    NEXT_TO(byte, b2, 8);
    DEBUG_PKT("Deflate %02x %02x", b1, b2);
    //check for zlib header
    if  (b1 != 0x78 || b2 != 0xda)
    {
        //zlib header not found
        return -1;
    }
    else
    {
        //dl contains the size of the decompressed block 
        dl = sxm_deflate(pkt, out, out_size);
    }

    return (pkt->err ? -1 : dl);
}

/*******************************************************************************
 *
 * Function    :  runlength_decode
 *
 * Description :  Decompresses a run length encoded(rle)data packet
 *
 * Parameters  :
 *          1  :  in = pointer to rle encoded data.
 *          2  :  inl = size of the rle encoded data packet
 *          3  :  out = pointer to memory where the uncompressed data will be
 *             :  placed
 *
 * Returns     :  the size of the decompressed data placed into "out"
 *
 * Note        :  
 *
 ********************************************************************************/

static int runlength_decode(byte *in, uint inl, byte *out)
{
    byte *end = in + inl;
    byte *start = out;
    byte high = 0;
    byte t, h, value;
    int rl;

    DEBUG_PKT(": RunLength Decode %08x .. %08x", in, end);
    while (in < end)
    {
        t = *in++;

        h = t >> 4;
        rl = 0;
        value = (byte)(high | (t & 15));

        if  (h <= 12)
        {
            rl = h+1;
        }
        else if (h == 13)
        {
            rl = (((int)in[1] << 8) | in[0]) + 1;
            in += 2;
        }
        else if (h == 14)
        {
            rl = in[0] + 1;
            in++;
        }
        else if  (h == 15)
        {
            high = (byte)(t << 4);
        }

        while (rl-- > 0)
        {
            *out++ = value;
        }
    }
    return (int)(out-start);
}

/*******************************************************************************
 *
 * Function    :  downsampled_decode
 *
 * Description :  Decompresses a downsampled, run length encoded(rle), and
 *                zlib deflated data packet
 *
 * Parameters  :
 *          1  :  thisp = pointer to information about the received weather
 *             :  product
 *          2  :  pkt = pointer to the compressed data.
 *             :  out = pointer to memory where the uncompressed data will be
 *             :  placed
 *
 * Returns     :  -1 = decode failed or
 *             :  the number of rows * number of columns of the decompressed data
 *
 * Note        :  
 *
 ********************************************************************************/

static int downsampled_decode(SXMWxmaProduct *thisp, SXMBitBuff *pkt, byte *temp, byte *temp1, byte *out)
{
    byte b1, b2;
    ushort dr, dc;
    int dl, rl;
    byte wh;

    NEXT_TO(byte, b1, 8);
    NEXT_TO(byte, b2, 8);
    dr = (ushort)((b2 << 8) | b1);
    NEXT_TO(byte,b1, 8);
    NEXT_TO(byte,b2, 8);
    dc = (ushort)((b2 << 8) | b1);
    NEXT_TO(byte, wh, 8);

    DEBUG_PKT("(rows %d, cols %d, wd %d)", dr, dc, wh);
    if  (pkt->err)
    {
        return -1;
    }

    if  ((dl = deflate_section(pkt, temp, EXPAND_BUF_SIZE)) <= 0)
    {
        return dl;
    }
    DEBUG_PKT(": Deflated Length %d bytes", dl);

    if ((rl = runlength_decode(temp, (uint)dl, temp1)) <= 0)
    {
        return rl;
    }

    DEBUG_PKT(": Runlength Decoded %d bytes", rl);
    return sxm_graphwx_upsample_smooth(temp1, dc, dr, thisp->raster.ncols, thisp->raster.nrows, out);
}

/***************************************************************************//**
 *
 * Retrieve 1 or more sections from a Tile of a received weather product.
 *
 * \param[in] thisp A pointer to an initialized SXMWxmaProduct structure.
 * \param[out] out  An array of at least maxs SXMGraphwxSection structures.
 * \param[in] maxs  Maximum number of sections to fill in.
 * \param[out] pIx  Pointer to the number of sections in the Tile.
 *
 * \retval SXM_E_OK        The extraction was successful.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 *
 * \note An application using the wxagw module interface can cast the
 *       (identical) structure as needed. The returned value may be larger
 *       than maxs, indicating there are additional Sections in the Tile
 *       that were not enumerated.
 *
 ******************************************************************************/
int sxm_graphwx_extract_sections(SXMWxmaProduct *thisp,
                                 SXMGraphwxSection *out, int maxs, int *pIx)
{
    byte *b;
    uint sofar = 0;
    uint slen = 0;

    //error checking for null pointers
    if ((thisp == NULL) || (out == NULL) || (pIx == NULL))
    {
        DEBUG_PKT("Error: NULL argument SXMWxmaProduct: %p, SXMGraphwxSection: %p, number pointer: %p\n",
            thisp, out, pIx);
        return SXM_E_FAULT;
    }

     b = thisp->packed;

    //  5-byte section header = icfocf/1 + section-length/4
    *pIx = 0;
    while (sofar < thisp->datalength)
    {
        slen = get_lohi(b+1);

        if  (slen > (thisp->datalength - sofar))
        {
            DEBUG_PKT("Error in Section length (%u bytes)\n", slen);
            return SXM_E_INVAL;
        }
        if  (*pIx < maxs)
        {
            out[*pIx].start = sofar+5;
            out[*pIx].length = slen;
            out[*pIx].icf = *b >> 4;
            out[*pIx].ocf = *b & 15;
        }

        b += slen+5;
        sofar += slen+5;
        (*pIx)++;
    }

    if (sofar > thisp->datalength) {
        DEBUG_PKT("Error in Section length (%u bytes) more then packet length (%u bytes)", slen, thisp->datalength);
        return SXM_E_INVAL;
    }

    return SXM_E_OK;
}

uint temp_sizes[2] = { EXPAND_BUF_SIZE, EXPAND_BUF_SIZE };

/***************************************************************************//**
 *
 * Expands (decompresses) an individual Section, according to the icf
 * value in the Section description.
 *
 * \param[in] thisp   A pointer to the SXMWxmaProduct object to be expanded.
 * \param[in] section A pointer to the SXMGraphwxSection object
 *                    with the product to be expanded.
 * \param[out] out    A pointer to a buffer to receive the expanded data.
 * \param[in] out_size the \p out buffer size
 * \param[out] pDl    A pointer to the number of valid bytes in the out array.
 *
 * \retval SXM_E_OK        The extraction was successful.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 * \retval SXM_E_NOMEM     Memory allocation failure.
 *
 * \note The section structure must have been previously initialized by a call
 *       to sxm_graphwx_expand_sections, using the same thisp object supplied
 *       on this call. The out array must be large enough to contain all the
 *       expanded bytes from any section presented to the routine.
 *       The current maximum expanded Section size is almost 4Mbytes,
 *       so an 8Mbyte array is recommended.
 *
 ******************************************************************************/
int sxm_graphwx_expand_section(SXMWxmaProduct *thisp,
                               SXMGraphwxSection *section,
                               byte *out, size_t out_size, int *pDl)
{
    SXMBitBuff apkt;
    SXMBitBuff *pkt = &apkt;
    int rc;

    //error checking for null pointers
    if ((thisp == NULL) || (section == NULL) || (out == NULL) || (pDl == NULL))
    {
        DEBUG_PKT("Error: NULL argument SXMWxmaProduct: %p, SXMGraphwxSection: %p,"
            "buffer pointer: %p, lenght pointer: %p\n",
            thisp, section, out, pDl);
        return SXM_E_FAULT;
    }

    *pDl = 0;
    DEBUG_PKT("(length %d.  ICF %d)", section->length, section->icf);
    if  (section->length == 0)
    {
        return SXM_E_OK;
    }

    // special cases
    if  (thisp->header.id == SXM_WX_STATION_LIST)
    {
        memcpy(out, thisp->packed+section->start, 12);
        sxm_bitbuff_setup(pkt, thisp->packed+section->start+12, section->length-12);
        *pDl = deflate_section(pkt, out+12, out_size-12) + 12;
    }
    else if  (thisp->header.id == SXM_WX_WINDS_ALOFT || 
        thisp->header.id == SXM_WX_TEMPS_ALOFT)
    {
        if  (section->icf == COMPRESSION_NONE)
        {
            memcpy(out, thisp->packed+section->start, section->length);
            *pDl = (int)section->length;
        }
        else
        {
            sxm_bitbuff_setup(pkt, thisp->packed+section->start, section->length);
            *pDl = deflate_section(pkt, out, out_size);
        }
    }
    else
    {
        byte* temp[2] = { NULL, NULL };
        if ((section->icf == COMPRESSION_RLE_ZLIB)) {
            if ((rc = sxm_parallel_malloc(temp_sizes, 1, (void**)temp)) != SXM_E_OK) {
                return rc;
            }
        }
        else if ((section->icf == COMPRESSION_DS_RLE_ZLIB) ||
            (section->icf == COMPRESSION_WEATHER_HUFFMAN && section->ocf != COMPRESSION_WEATHER_HUFFMAN)) {
            if ((rc = sxm_parallel_malloc(temp_sizes, 2, (void**)temp)) != SXM_E_OK) {
                return rc;
            }
        }

        //  constrain the decoder to the section
        sxm_bitbuff_setup(pkt, thisp->packed+section->start, section->length);

        //  then interpret the input compression format
        switch (section->icf)
        {
        case COMPRESSION_NONE:
            memcpy(out, thisp->packed+section->start, section->length);
            *pDl = (int)section->length;
            break;

        case COMPRESSION_ZLIB_DEFLATE:
            if  (thisp->header.id == SXM_WX_PIREP)
            //  PIREP has an extra 16 bits before the deflate
            {
              SKIP(16);
            }
            *pDl = deflate_section(pkt, out, out_size);
            break;

        case COMPRESSION_WEATHER_HUFFMAN:
            //  handle Aloft-deflate specially
            if  (section->ocf == COMPRESSION_WEATHER_HUFFMAN)
            {
                *pDl = deflate_section(pkt, out, out_size);
            }
            else
            {
                *pDl = sxm_graphwx_wxhuffman(thisp, pkt, temp[0], temp[1], out);
            }
            break;

        case COMPRESSION_RLE:
            *pDl = runlength_decode(pkt->b, section->length, out);
            break;

        case COMPRESSION_RLE_ZLIB:
            if ((*pDl = deflate_section(pkt, temp[0], EXPAND_BUF_SIZE)) > 0)
            {
                *pDl = runlength_decode(temp[0], (uint)*pDl, out);
            }
            break;

        case COMPRESSION_DS_RLE_ZLIB:
            *pDl = downsampled_decode(thisp, pkt, temp[0], temp[1], out);
            break;

        default:
            *pDl = -1;
            DEBUG_PKT("Unknown input compression %d", section->icf);
        }
        if (temp[0] != NULL) {
            sxm_parallel_free(temp[0]);
        }
        if (temp[1] != NULL) {
            sxm_parallel_free(temp[1]);
        }
    }

    (*pDl != -1) ? (rc = SXM_E_OK) : (rc = SXM_E_INVAL);
    return rc;
}

#endif

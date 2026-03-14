/************************************************************************
 *                                                                      *
 *            SXM_GRAPHWX_HUFFMAN.C                                     *
 *            =====================                                     *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Decoder for the WSI flavor of Weather Huffman                     *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>

#if !SXM_USE_FIX

#include <sxm_graphwx_expand_internal.h>

typedef struct
{
    uint bytesinblock;
    uint eab;
    ushort ds_width;
    ushort ds_height;
    ushort maxpixel;
    byte smooth_up;
    byte num_tables;
    byte num_maps;
} WXHuffmanHeader;

/* In left to right, top to bottom scanline order */
static byte qscore[4][9] =
{
    {4, 3, 2, 3, 0, 1, 2, 1, 1},    // UL
    {2, 3, 4, 1, 0, 3, 1, 1, 2},    // UR
    {2, 1, 1, 3, 0, 1, 4, 3, 2},    // LL
    {1, 1, 2, 1, 0, 3, 2, 3, 4}     // LR
};

/*******************************************************************************
 *
 * Function    :  eba
 *
 * Description :  Execute the Huffman extra bit algorithm
 *
 * Parameters  :
 *          1  :  pkt = pointer to compressed data
 *          2  :  iw = width
 *          3  :  ih = height
 *          4  :  fw = number of columns in raster
 *          5  :  fh = number of rows in raster
 *          6  :  mpl = max pixel
 *          7  :  temp = old data (input) working space
 *          8  :  temp1 = new data (output) working space
 *
 * Returns     :  nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void eba(SXMBitBuff *pkt, uint iw, uint ih, uint fw, uint fh, uint mpl, byte *temp, byte *temp1)
{
    int mscore;
    uint climit = 0;
    short window[9];
    short quad;
    int hh;
    uint or;
    uint scc = 0;
    uint updated = 0;

    NEXT_TO(int, mscore, 5);
    if  (mscore == 31)
    {
        return;
    }

    if  (FLAG())
    {
        NEXT(climit, 9);
    }

    //  we have to process the output in order to get the right limit

    for  (or = 0; or < fh; or++)
    {
        uint i, oc, ir;

        ir = or/2;
        i = ir*iw;

        //  set the initial window for this row

        if  (ir == 0)
        {
            window[0] = window[1] = window[2] = -2;
        }
        else
        {
            window[0] = -2;
            window[1] = temp[i-iw];
            window[2] = temp[i-iw+1];
        }
        window[3] = -2;
        window[4] = temp[i];
        window[5] = temp[i+1];

        if ((ir+1) == ih)
        {
            window[6] = window[7] = window[8] = -2;
        }
        else
        {
            window[6] = -2;
            window[7] = temp[i+iw];
            window[8] = temp[i+iw+1];
        }

        for  (oc = 0; oc < fw; oc++)
        {
            uint ic;
            int score;

            score = 0;
            quad = temp1[or*fw+oc];
            ic = oc/2;

            if  (window[4] >= (short)mpl)
            {
                score = 0;

                quad = temp1[or*fw+oc];

                for  (hh = 0; hh < 9; hh++)
                    if  (window[hh] >= quad)
                    {
                        score += qscore[(or&1)*2 + (oc&1)][hh];
                    }

                if  (score < mscore ||
                    (score == mscore &&
                    (climit == 0 || scc < climit)))
                {
                    int dir;

                    if  (score == mscore)
                    {
                        scc++;
                    }
                    NEXT_TO(int, dir, 1);
                    if  (dir != 0)
                    {
                        if  (quad < window[4])
                        {
                            temp1[or*fw+oc]++;
                        }
                    }
                    else
                    {
                        if  (quad >= window[4])
                        {
                            temp1[or*fw+oc]--;
                        }
                    }
                    updated++;
                }
            }

            if  (oc & 1)
            {
                uint k;

                //  advance the window.  Note ic still points to the current index
                //  so the new data are at ic+2
                for  (k = 0; k < 8; k++)
                {
                    window[k] = window[k+1];
                }
                if  (ic == (iw-2))
                {
                    window[2] = window[5] = window[8] = -2;
                }
                else
                {
                    window[2] = (ir == 0 ? -2 : temp[i-iw+ic+2]);
                    window[5] = temp[i+ic+2];
                    window[8] = (ir == (ih-1) ? -2 : temp[i+iw+ic+2]);
                }
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_upsample_smooth
 *
 * Description :  upsample from[initial width x initial height] -> 
 *                to[final width x final height]
 *
 * Parameters  :
 *          1  :  temp = pointer to uncompressed data
 *          2  :  iw = width
 *          3  :  ih = height
 *          4  :  fw = number of columns in raster
 *          5  :  fh = number of rows in raster
 *          6  :  to = pointer where output is placed
 *
 * Returns     :  final width * final height
 *
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_upsample_smooth(byte *from, uint iw, uint ih, uint fw, uint fh, byte *to)
{
    ushort window[9];
    ushort quad[4];
    uint ir;
    uint flag;

    memset(to, 0xff, fw*fh);
    for  (ir = 0; ir < ih; ir++)
    {
        uint i, ic, or;

        i = ir*iw;
        or = 2*ir;

        //  set the initial window
        window[0] = window[3] = window[6] = 256;
        window[1] = (ir == 0 ? 256 : from[i-iw]);
        window[4] = from[i];
        window[7] = (ir == (ih-1) ? 256 : from[i+iw]);
        window[2] = (ir == 0 ? 256 : from[i-iw+1]);
        window[5] = from[i+1];
        window[8] = (ir == (ih-1) ? 256 : from[i+iw+1]);

        for  (ic = 0; ic < iw; ic++)
        {
            uint k, oc;

            //  compute max3 values -- need to follow the (broken?) WSI algorithm here
            quad[0] = quad[1] = quad[2] = quad[3] = window[4];

            if  (window[3] < window[4] && window[1] < window[4] && window[0] < window[4])
            {
                quad[0] = window[3];
                if (window[1] > quad[0])
                {
                    quad[0] = window[1];
                }
                else if  (window[0] > quad[0])
                {
                    quad[0] = window[0];
                }
            }

            if  (window[5] < window[4] && window[1] < window[4] && window[2] < window[4])
            {
                quad[1] = window[5];
                if  (window[1] > quad[1])
                {
                    quad[1] = window[1];
                }
                else if  (window[2] > quad[1])
                {
                    quad[1] = window[2];
                }
            }

            if  (window[5] < window[4] && window[7] < window[4] && window[8] < window[4])
            {
                quad[2] = window[5];
                if (window[7] > quad[2])
                {
                    quad[2] = window[7];
                }
                else if  (window[8] > quad[2])
                {
                    quad[2] = window[8];
                }
            }

            if  (window[3] < window[4] && window[7] < window[4] && window[6] < window[4])
            {
                quad[3] = window[3];
                if  (window[7] > quad[3])
                {
                    quad[3] = window[7];
                }
                else if  (window[6] > quad[3])
                {
                    quad[3] = window[6];
                }
            }

            //  compare to center

            flag = 0;
            if  (quad[0] < window[4])
            {
                flag |= 1;
            }
            if  (quad[1] < window[4])
            {
                flag |= 2;
            }
            if  (quad[2] < window[4])
            {
                flag |= 4;
            }
            if  (quad[3] < window[4])
            {
                flag |= 8;
            }

            //  compute cancellations

            if  (!(flag & 1) || (flag & 0x0a))
            {
                quad[0] = window[4];
            }
            if  (!(flag & 2) || (flag & 0x05))
            {
                quad[1] = window[4];
            }
            if  (!(flag & 4) || (flag & 0x0a))
            {
                quad[2] = window[4];
            }
            if  (!(flag & 8) || (flag & 0x05))
            {
                quad[3] = window[4];
            }

            //  copy quad to output

            oc = 2 * ic;

            if (oc < fw)
            {
                to[or * fw + oc] = (byte)quad[0];
            }
            if (oc + 1 < fw)
            {
                to[or * fw + oc + 1] = (byte)quad[1];
            }
            if (or + 1 < fh)
            {
                to[or * fw + fw + oc] = (byte)quad[3];
                if (oc + 1 < fw)
                {
                    to[or * fw + fw + oc + 1] = (byte)quad[2];
                }
            }

            //  advance the window.  Note ic still points to the current index
            //  so the new data are at ic+2
            for  (k = 0; k < 8; k++)
            {
                window[k] = window[k+1];
            }
            if  (ic == (iw-2))
            {
                window[2] = window[5] = window[8] = 256;
            }
            else
            {
                window[2] = (ir == 0 ? 256 : from[i-iw+ic+2]);
                window[5] = from[i+ic+2];
                window[8] = (ir == (ih-1) ? 256 : from[i+iw+ic+2]);
            }
        }
    }
    return (int)(fw*fh);
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_wxhuffman
 *
 * Description :  Decode a weather product encoded with weather huffman.
 *
 * Parameters  :
 *          1  :  thisp = pointer to information about a received weather 
 *                product
 *          2  :  pkt = pointer to input (compressed) data
 *          3  :  temp = pointer to decompression working space
 *          4  :  temp1 = pointer to decompression working space
 *          5  :  out = pointer to location where output is placed
 *
 * Returns     :  -1 = failed to decode or
               :  final width * final height
 *
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_wxhuffman(SXMWxmaProduct *thisp, SXMBitBuff *pkt, byte *temp, byte *temp1, byte *out)
{
    WXHuffmanHeader lh, *h;
    int delta = 1, level = 0, rl;
    int i, k;
    uint hilsize, hil2 = 0;
    int sofar = 0;
    uint iw, ih, fw, fh;
    byte *pixmap = NULL, *fmt;
    uint upsampling_level, upsample_num;

    // Populate weather huffman header from received data.
    fmt = ALIGN();
    lh.bytesinblock = (*fmt);
    fmt++;
    lh.bytesinblock += (uint)(*fmt) << 8;
    fmt++;
    lh.bytesinblock += (uint)(*fmt) << 16;
    fmt++;
    lh.bytesinblock += (uint)(*fmt) << 24;
    fmt++;
    lh.eab = (*fmt);
    fmt++;
    lh.eab += (uint)(*fmt) << 8;
    fmt++;
    lh.eab += (uint)(*fmt) << 16;
    fmt++;
    lh.eab += (uint)(*fmt) << 24;
    fmt++;
    lh.ds_width = (*fmt);
    fmt++;
    lh.ds_width = (ushort)(lh.ds_width + ((*fmt) << 8));
    fmt++;
    lh.ds_height = (*fmt);
    fmt++;
    lh.ds_height = (ushort)(lh.ds_height + ((*fmt) << 8));
    fmt++;
    lh.maxpixel = (*fmt);
    fmt++;
    lh.maxpixel = (ushort)(lh.maxpixel + ((*fmt) << 8));
    fmt++;
    lh.smooth_up = (*fmt);
    fmt++;
    lh.num_tables = (*fmt);
    fmt++;
    lh.num_maps = (*fmt);
    fmt++;

    // Set weather huffman structure pointer to populated structure.
    h = &lh;    
    // Skip over header area in received data.
    pkt->b += 17;

    if ((int)h->bytesinblock > (pkt->e - pkt->b + 4096))
    {
        return -1;
    }
    if (h->ds_width > 4096 || h->ds_height > 4096)
    {
        return -1;
    }
    if (h->maxpixel > 255)
    {
        return -1;
    }

    //  hil2 = log2(hilsize = max(width, height))
    hilsize = h->ds_width;
    if (h->ds_height > hilsize)
    {
        hilsize = h->ds_height;
    }
    while (hilsize)
    {
        hil2++;
        hilsize >>= 1;
    }

    sxm_graphwx_hilbert_init((short)h->ds_width, (short)h->ds_height, (short)hil2);

    //  skip over the pixmap, if present
    if (h->num_maps)
    {
        pixmap = pkt->b;
        pkt->b += h->num_maps;
    }

    sxm_graphwx_table_builder(pkt, h->num_tables);

    //  expand the Hilbert walk into temp

    while (sofar < h->ds_width*h->ds_height)
    {
        int t;

        if ((rl = sxm_graphwx_table_runlength(pkt, level)) == -1)
        {
            sxm_graphwx_table_cleanup();
            return -1;
        }

        sofar += rl;

        for (k = 0; k < rl; k++)
        {
            sxm_graphwx_hilbert_next(temp, (byte)level);
        }
        while (rl == 0)
        {
            level += delta;

            if ((rl = sxm_graphwx_table_runlength(pkt, level)) == -1)
            {
                sxm_graphwx_table_cleanup();
                return -1;
            }
            for (k = 0; k < rl; k++)
            {
                sxm_graphwx_hilbert_next(temp, (byte)level);
            }
            sofar += rl;
        }

        if (level == 0)
        {
            delta = 1;
        }
        else if (level == h->maxpixel)
        {
            delta = -1;
        }
        else
        {
            NEXT_TO(int, t, 1);
            if (t == 0)
            {
                delta = 1;
            }
            else
            {
                delta = -1;
            }
        }
        level += delta;
    }

    //  do the upsampling and apply the EBA

    iw = h->ds_width;
    ih = h->ds_height;
    fw = thisp->raster.ncols;
    fh = thisp->raster.nrows;
    upsampling_level = 0;
    while ((iw < fw) || (ih < fh)) {
        iw = iw << 1;
        ih = ih << 1;
        upsampling_level++;
    }

    iw = h->ds_width;
    ih = h->ds_height;

    
    for (upsample_num = 0; upsample_num < upsampling_level; upsample_num++)
    {
        uint t = fw;
        uint u = fh;
        uint lpc = (uint)((h->maxpixel + 1) / h->num_tables);   // levels per category
        uint highc;                 // levels in highest category
        uint mpl;                   // minimum pixel level (this pass)
        uint di;

        for (di = upsample_num; di < (upsampling_level - 1); di++) {
            uint tempUpsampledWidth, tempUpsampledHeight;

            tempUpsampledWidth = fw / 2;
            if ((tempUpsampledWidth * 2) < fw) {
                t = tempUpsampledWidth + 1;
            }
            else {
                t = tempUpsampledWidth;
            }

            tempUpsampledHeight = fh / 2;
            if ((tempUpsampledHeight * 2) < fh) {
                u = tempUpsampledHeight + 1;
            }
            else {
                u = tempUpsampledHeight;
            }

        }

        if (h->smooth_up)
        {
            sxm_graphwx_upsample_smooth(temp, iw, ih, t, u, temp1);
        }

        if ((highc = (uint)(h->maxpixel + 1) % lpc) == 0)
        {
            highc = lpc;
        }

        for (mpl = h->maxpixel - highc; mpl > 0; mpl -= lpc)
        {
            eba(pkt, iw, ih, t, u, mpl, temp, temp1);
        }

        iw = t;
        ih = u;
        memcpy(temp, temp1, fw * fh);
    }

    //  apply the pixel map to 'temp'

    if (pixmap) {
        for (i = 0; i < thisp->raster.ncols*thisp->raster.nrows; i++)
        {
            out[i] = pixmap[temp[i]];
        }
    }

    sxm_graphwx_table_cleanup();

    return (int)(fw * fh);
}

#endif
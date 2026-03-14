/************************************************************************
 *                                                                      *
 *            DISPLAY_BUFR.C                                            *
 *            ==============                                            *
 *                                                                      *
 *    Display BUFR-encoded data                                         *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>

#if !SXM_USE_FIX
#include <sxm_graphwx_display.h>
#include <util/sxm_bitbuff.h>
#include <math.h>

#define NEXT(_v, _n)            _v = sxm_bitbuff_read(pkt, _n)
#define NEXT_TO(_t, _v, _n)     _v = (_t)sxm_bitbuff_read(pkt, _n)

#define TRACE(_f, ...) // sxm_printf(_f "\n", ##__VA_ARGS__)

#define MISSING ((int)0x80000000)

#define MAX_PLINES  256

typedef struct
{
    int rcounts[128];
    int maxloop;
    int ecount;
    int istart;
    int pass;
    byte *bstart;
} Dup;

static Dup dupl;
static int dupc = 0;

static int width_delta = 0;
static int width_change = 0;
static int local_width = 0;

static PLine program[MAX_PLINES];
static int psp = 0;

//  up to 128 groups of 1024 results

static int result[128][1024];
static int indexr[128];
static char stack[65536];
static int csp;

static char *infile;

/*******************************************************************************
 *
 * Function    :  bvalue0
 *
 * Description :  Retrieve a bufr row from a received, complete, data packet
 *
 * Parameters  :
 *          1  :  pkt = received raw data
 *          2  :  row = bufr row information 
 *          3  :  ret = retrieved data
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void bvalue0(SXMBitBuff *pkt, BRow *row, BValue *ret)
{
    int i;
    int len = row->len_seq;
    int missing;

    if  (len == 0 && local_width)
    {
        len = local_width;
    }
    else if (width_change)
    {
        if  (row->format == 'C')
        {
            len += width_delta/8;
        }
        else
        {
            len += width_delta;
        }
    }

    if  (row->format == 'B' || row->format == 'L')
    {
        missing = (1 << len) - 1;
        NEXT_TO(int, ret->i, (uint)len);
        if  (ret->i == missing)
        {
            ret->i = MISSING;
        }
        else
        {
            ret->i += row->zero_point;
        }
    }
    else
    {
        for  (i = 0; i < len; i++)
        {
            NEXT_TO(char, ret->s[i], 8);
        }
        ret->s[i] = '\0';
    }
}

/*******************************************************************************
 *
 * Function    :  ctable
 *
 * Description :  Retrieve text from predefined bufr table
 *
 * Parameters  :
 *          1  :  row = bufr table row information
 *          2  :  v = bufr code to search for
 *          3  :  v1 = retrieved text - value 1
 *          4  :  v2 = retrieved text - value 2
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void ctable(BRow *row, int v, char **v1, char **v2)
{
    int i;
    static char temp[32];

    for  (i = 0; code_table[i].value; i++)
    {
        if  (code_table[i].fxy == row->fxy && code_table[i].code == v)
        {
            *v1 = code_table[i].value;
            *v2 = code_table[i].value1;
            return;
        }
    }
    sxm_sprintf(temp, "(Unknown code %04x:%d)", row->fxy, v);
    sxm_printf("%s\n", temp);
    *v1 = temp;
    *v2 = NULL;
}

/*******************************************************************************
 *
 * Function    :  show_value
 *
 * Description :  Write a value from received bufr information to file
 *
 * Parameters  :
 *          1  :  out = output file handle
 *          2  :  row = bufr row information
 *          3  :  iv = value to write - Direct write if it is a numeric field 
 *             :  or used as index to retrieve text if it is a code or used
 *             :  as an index if it is text
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void show_value(SXM_FILE *out, BRow *row, int iv)
{
    if  (row->format == 'C')
    {
        sxm_fprintf(out, "'%s'\n", stack + iv);
    }
    else if  (iv == MISSING)
    {
        sxm_fputs("'missing'", out);
    }
    else if  (row->format == 'L')
    {
        char *v1, *v2;
        ctable(row, iv, &v1, &v2);
        sxm_fprintf(out, "%s\n", v1);
        if  (v2)
        {
            sxm_fprintf(out, "%60s  %s\n", " ", v2);
        }
    }
    else if ((row->f == 'F') || (row->f == 'I'))
    {
        if (row->scale_factor != 0) {
            double d = (double)iv * pow(10.0, -row->scale_factor);

            sxm_fprintf(out, "%0.*f %s\n",
                ((row->scale_factor > 0) ? row->scale_factor : (-row->scale_factor)), 
                d, row->units);
        }
        else {
            sxm_fprintf(out, "%d %s\n", iv, row->units);
        }
    }
    else if  (row->f == 'B')
    {
        int i;
        char *v1, *v2;

        //  bitfields count from the MSB to the LSB
        for  (i = 0; i < row->len_seq; i++)
        {
            if  (iv & (1 << (row->len_seq - i - 1)))
            {
                ctable(row, i, &v1, &v2);
                sxm_fprintf(out, "%s ", v1);
            }
        }
        sxm_fputs("", out);
    }
    else
    {
        sxm_fprintf(out, "%d %s\n", iv, row->units);
    }
}

/*******************************************************************************
 *
 * Function    :  emit1
 *
 * Description :  Write a entry from received bufr information to file
 *
 * Parameters  :
 *          1  :  out = output file handle
 *          2  :  pc = index into received bufr entries
 *          3  :  k  = bufr entry number
 *          4  :  index = count of number of entries printed
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static int emit1(SXM_FILE *out, int pc, int k, int *index)
{
    int ix = *index;
    ushort f = program[pc].fxy >> 14;
    ushort y = program[pc].fxy & 0xff;

    if  (f == 0)
    {
        sxm_fprintf(out, "%60s: ", program[pc].row->title);
        TRACE("    [%d][%d]  pc %d emit1 %d %d %d", k, ix, pc, f, x, y);
        show_value(out, program[pc].row, result[k][ix]);
        *index = ix+1;
        return pc+1;
    }

    if  (f == 1)
    {
        int loopc = result[k][ix++];
        int i, j;
        int opc;
        int end = program[pc].end;

        if  (y == 0)
            //  skip the counter value
        {
            pc++;
        }

        opc = pc+1;

        if  (loopc < 0 || loopc > 128)
        {
            sxm_fprintf(sxm_stderr(), "%s: ***Loop counter %d is not reasonable\n", infile, loopc);
        }
        else if (loopc)
        {
            TRACE("    [%d][%d]: Looping %d times", k, ix-1, loopc);
            for  (i = 0; i < loopc; i++)
            {
                for  (j = opc; j <= end;)
                {
                    TRACE("        Loop[%d] at [%d].  Emit index %d", i, j, ix);
                    j = emit1(out, j, k, &ix);
                }
            }
        }
        *index = ix;
        TRACE("    [%d]: Continuing at %d", pc, end);
        return end+1;
    }

    if  (f == 2)
    {
        return pc+1;
    }

    sxm_fprintf(out, "%40s: (Aggregate)\n", program[pc].row->title);
    return pc+1;
}

/*******************************************************************************
 *
 * Function    :  display
 *
 * Description :  Write bufr data to a file
 *
 * Parameters  :
 *          1  :  out = output file handle
 *          2  :  i = bufr entry index to print
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void display(SXM_FILE *out, int i)
{
    int ix = 0;
    int pc = 0;

    for  (pc = 0; pc < psp && pc < MAX_PLINES;)
    {
        if  (program[pc].fxy == 0)
        {
            sxm_fputs("", out);
            break;
        }

        pc = emit1(out, pc, i, &ix);
    }
}

/*******************************************************************************
 *
 * Function    :  execute_compressed
 *
 * Description :  Interpret the BUFR program
 *
 * Parameters  :
 *          1  :  thisp = information and content of received weather bufr product
 *
 * Returns     :  0 = OK
 *             :  -1 = error
 *
 * Note        :  Each program line gets a value in the result array
 *
 ********************************************************************************/

static int execute_compressed(MyWx *thisp)
{
    SXMWxBufr *m = &thisp->ext->m->b;
    SXM_FILE *out = thisp->out;
    SXMBitBuff apkt, *pkt;
    BValue ret, ret1;
    int i, k;
    uint delsize, delta;

    pkt = &apkt;
    sxm_bitbuff_setup(pkt, m->sections[4].section, m->sections[4].length);

    sxm_fprintf(out, "      Executing %d program Steps for %d groups\n", psp, m->nds);
    memset(indexr, 0, sizeof(indexr));
    csp = 0;

    for  (i = 0; i < psp; i++)
    {
        ushort f = program[i].fxy >> 14;
        ushort x = (program[i].fxy >> 8) & 0x3f;
        ushort y = program[i].fxy & 0xff;

        TRACE("[%d]: Execute %d %d %d", i, f, x, y);

        if  (program[i].fxy == 0)
        {
            break;
        }

        if  (pkt->err)
        {
            sxm_fprintf(sxm_stderr(), "%s: Packet error detected after %d steps\n", thisp->outfn, i);
            return -1;
        }

        //  check for start of a replication

        if  (f == 1)
        {
            dupl.ecount = program[i].end;
            dupl.maxloop = 0;
            i++;

            //  load replication counter once only

            bvalue0(pkt, program[i].row, &ret);
            NEXT(delsize, 6);

            if  (ret.i != 0 || delsize != 0)
            {
                for  (k = 0; k < m->nds; k++)
                {
                    NEXT(delta, delsize);
                    dupl.rcounts[k] = ret.i + (int)delta;
                    TRACE("    [%d][%d][%d] dup %d", i, k, indexr[k], dupl.rcounts[k]);
                    result[k][indexr[k]++] = dupl.rcounts[k];
                    if  (dupl.rcounts[k] > dupl.maxloop)
                    {
                        dupl.maxloop = dupl.rcounts[k];
                    }
                }
                dupc = 1;
                dupl.pass = 0;
                dupl.istart = i;
            }
            else
            {
                TRACE("    [%d] All-Skip");
                for  (k = 0; k < m->nds; k++)
                {
                    result[k][indexr[k]++] = 0;
                }
                //  skip all entries
                i = dupl.ecount;
                dupc = 0;
            }
            continue;
        }

        //  aggregation entries cannot be the end of a loop, skip over them

        if  (f == 3)
        {
            continue;
        }

        //  operation codes -- only affect execution not display

        if  (f == 2)
        {
            if  (x == 1)
            {
                if  (y == 0)
                {
                    width_change = 0;
                }
                else
                {
                    width_delta = y - 128;
                    width_change = 1;
                }
            }
            else if (x == 6)
            {
                local_width = y;
            }
        }
        else
        {
            uint missing;
            // process this simple line

            bvalue0(pkt, program[i].row, &ret);
            NEXT(delsize, 6);
            missing = (1U << delsize) - 1U;

            if (delsize > 0)
            {
                for (k = 0; k < m->nds; k++)
                {
                    //  ignore if not within the count
                    if (dupc && dupl.pass >= dupl.rcounts[k])
                    {
                        continue;
                    }

                    if  (program[i].row->format == 'C')
                    {
                        int l;
                        int len = program[i].row->len_seq;

                        if (width_change)
                        {
                            len += width_delta/8;
                        }

                        for (l = 0; l < len; l++)
                        {
                            NEXT(delta, delsize);
                            ret1.s[l] = (char)((uint)ret.s[l] + delta);
                        }
                        ret1.s[l] = '\0';

                        TRACE("      [%d][%d][%d] = '%s'", i, k, indexr[k], ret1.s);
                        result[k][indexr[k]++] = csp;
                        strcpy(stack+csp, ret1.s);
                        csp += (int)strlen(stack+csp)+1;
                    }
                    else
                    {
                        NEXT(delta, delsize);
                        if (delta == missing)
                        {
                            ret1.i = MISSING;
                        }
                        else
                        {
                            ret1.i = ret.i + (int)delta;
                        }
                        TRACE("      [%d][%d][%d] = %d", i, k, indexr[k], ret1.i);
                        result[k][indexr[k]++] = ret1.i;
                    }
                }
            }
            else
            {
                for  (k = 0; k < m->nds; k++)
                {
                    if  (dupc == 0 || (dupc && dupl.pass < dupl.rcounts[k]))
                    {
                        if  (program[i].row->format == 'C')
                        {
                            TRACE("      [%d][%d][%d] = '%s'", i, k, indexr[k], ret.s);
                            result[k][indexr[k]++] = csp;
                            strcpy(stack+csp, ret.s);
                            csp += (int)strlen(stack+csp)+1;
                        }
                        else
                        {
                            TRACE("      [%d][%d][%d] = %d", i, k, indexr[k], ret.i);
                            result[k][indexr[k]++] = ret.i;
                        }
                    }
                }
            }
        }

        //  check for looping

        if  (dupc)
        {
            if  (dupl.ecount == i)
            {
                if  (++dupl.pass == dupl.maxloop)
                {
                    dupc = 0;
                }
                else
                {
                    i = dupl.istart;
                }
            }
        }
    }

    TRACE("Completed Execution");
    return 0;
}
/*******************************************************************************
 *
 * Function    :  execute_uncompressed
 *
 * Description :  Interpret the BUFR program
 *
 * Parameters  :
 *          1  :  thisp = information and content of received weather bufr product
 *
 * Returns     :  1 = OK 
 *
 * Note        :  Received information is already uncompressed
 *
 ********************************************************************************/

static int execute_uncompressed(MyWx *thisp)
{
    /* Removing compiler warning */
    (void)thisp;

    return 1;
}

/*******************************************************************************
 *
 * Function    :  compile
 *
 * Description :  Expand the BUFR program.  D values get expanded to their 
 *             :  contents.  "*" values get their endpoints calculated.
 *
 * Parameters  :
 *          1  :  out = output file handle
 *          2  :  b = ptr to raw data
 *          3  :  fxy = index used to retrieve a row of bufr data
 *
 * Returns     :  1 = OK 
 *
 * Note        :  Received information is already uncompressed
 *
 ********************************************************************************/

static byte *compile(SXM_FILE *out, byte *b, ushort fxy, int level)
{
    byte f = (byte)(fxy >> 14);
    byte x = (byte)((fxy >> 8) & 0x3f);
    byte y = (byte)(fxy & 0xff);
    int i, found = 0;
    static char *fcodes = "B*CD";

    program[psp].fxy = fxy;
    program[psp].row = NULL;
    program[psp].end = 0;

    sxm_fprintf(out, "          [%3d]: ", psp);
    for (i = 0; i < level; i++)
    {
        sxm_fprintf(out, "    ");
    }
    sxm_fprintf(out, "%c %2d %3d", fcodes[f], x, y);

    if  (fxy == 0)
    {
        sxm_fprintf(out, "%48s\n", "End of Descriptor Program");
        psp++;
    }
    else if  (f == 0)
    {
        for  (i = 0; bufr_table[i].format; i++)
        {
            if  (bufr_table[i].fxy == fxy)
            {
                program[psp].row = &bufr_table[i];
                sxm_fprintf(out, "%48s\n", bufr_table[i].title);
                psp++;
                return b+2;
            }
        }

        sxm_fprintf(out, "  ***Error: Unknown B code %d %d\n", x, y);
        sxm_fprintf(sxm_stderr(), "***Error: Unknown B code %d %d\n", x, y);
        psp++;
    }
    else if  (f == 1)
    {
        int opsp = psp;
        sxm_fputs("", out);
        psp++;
        if  (y == 0)
        {
            b += 2;
            b = compile(out, b, (ushort)((b[0] << 8) | b[1]), level+1);
        }
        for  (i = 0; i < x; i++)
        {
            b = compile(out, b, (ushort)((b[0] << 8) | b[1]), level+1);
        }
        program[opsp].end = (ushort)(psp-1);
        return b;
    }
    else if  (f == 2)
    {
        sxm_fputs("", out);
        psp++;
    }
    else if  (f == 3)
    {
        for  (i = 0; bufr_table[i].format; i++)
        {
            if  (bufr_table[i].fxy == fxy)
            {
                program[psp].row = &bufr_table[i];
                if  (bufr_table[i].len_seq == 0)
                {
                    sxm_fprintf(out, "%32s\n", bufr_table[i].title);
                    psp++;
                }
                compile(out, NULL, bufr_table[i].code, level+1);
                found = 1;
            }
        }
        if  (!found)
        {
            sxm_fprintf(out, "  ***Error: Unknown D code %d %d\n", x, y);
            sxm_printf("***Error: Unknown D code %d %d\n", x, y);
            psp++;
        }
    }
    return b+2;
}

/*******************************************************************************
 *
 * Function    :  display_bufr
 *
 * Description :  Writes a received bufr based weather product to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *             :  SXM_E_ERROR = too many bufr's
 *
 * Note        :  
 *
 ********************************************************************************/

int display_bufr(ptr thisp)
{
    MyWx *this_wp;
    SXMWxBufr *m;
    SXM_FILE *out;
    byte *b;
    byte *e;
    int i, rc;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }
    this_wp = (MyWx *)thisp;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }
    m = &this_wp->ext->m->b;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (m == NULL)
    {
        return SXM_E_FAULT;
    }
    b = m->sections[0].section;

    infile = this_wp->outfn;

    sxm_fprintf(out, "BUFR: %c%c%c%c length %d edition %d\n", b[0], b[1], b[2], b[3], m->length, m->edition);
    for (i = 0; i < 6; i++)
    {
        sxm_fprintf(out, "Section[%d] at %p length %d\n",
                i, m->sections[i].section, m->sections[i].length);
    }
    sxm_fprintf(out, "End Marker: %c%c%c%c\n", m->sections[5].section[0],
            m->sections[5].section[1], m->sections[5].section[2], m->sections[5].section[3]);

    sxm_fprintf(out, "      Table=%d Origin=%d.sub=%d Sequence=%d Category=%d.sub=%d\n",
            m->table, m->center, m->sub_center, m->sequence, m->category, m->sub_category);
    sxm_fprintf(out, "      Version=%d.loc=%d Date %04d-%02d-%02dT%02d:%02d\n",
            m->master_version, m->local_version, m->date.year, m->date.mon, m->date.day, m->date.hour, m->date.min);
    sxm_fputs("      Section 3:  Descriptors", out);
    sxm_fprintf(out, "          Format %s %s\n", (m->fmt & 0x40) ? "Compressed" : "Uncompressed", (m->fmt & 0x80) ? "Observations" : "Raw Data");

    b = m->sections[3].section+7;
    e = m->sections[3].section+m->sections[3].length;

    psp = dupc = width_change = width_delta = local_width = 0;

    while  ((b+1) < e)
    {
        b = compile(out, b, (ushort)((b[0] << 8) | b[1]), 0);
    }

    sxm_fputs("      Section 4:  Data", out);
    sxm_fprintf(out, "          Data Section has %d subsets\n\n", m->nds);

    if  (m->nds > 128)
    {
        sxm_fputs("Too many BUFR subsets in dataset", sxm_stderr());
        return SXM_E_ERROR;
    }

    if  (m->fmt & 0x40)
    {
        rc = execute_compressed(this_wp);
    }
    else
    {
        rc = execute_uncompressed(this_wp);
    }

    if  (rc == 0)
    {
        for  (i = 0; i < m->nds; i++)
        {
            TRACE("Displaying entry %d of %d", i+1, m->nds);
            sxm_fprintf(out, "Displaying entry %d of %d\n", i+1, m->nds);
            display(out, i);
        }
    }

    return SXM_E_OK;
}

#endif

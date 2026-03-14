/************************************************************************
 *                                                                      *
 *            SXM_GRAPHWX_TABLES.C                                      *
 *            ====================                                      *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    The weather huffman decoder tables                                *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>

#if !SXM_USE_FIX

#ifdef WIN32
#include <windows.h>
#endif
#if SXM_USE_WXMA
#include <sxm_wxma.h>
#else
#include <sxm_wxagw.h>
#endif
#include <sxm_graphwx_expand_internal.h>
#include <util/sxm_memory_internal.h>

#define S1 -1
#define S2 -2
#define NOMATCH -3

typedef struct
{
    byte len;
    byte value;
    INT8 run;
} Row;

typedef struct
{
    byte len;
    byte scode;
    byte lcode;
} ORLOption;

static Row t00[] =
{
    {1, 0, S2},
    {4, 8, S1},
    {4, 9, 1},
    {4, 10, 2},
    {4, 11, 3},
    {4, 12, 4},
    {4, 13, 5},
    {4, 14, 6},
    {4, 15, 7},
    {0, 0, 0}
};

static Row t01[] =
{
    {3, 0, S1},
    {3, 1, S2},
    {3, 2, 0},
    {3, 3, 1},
    {3, 4, 2},
    {3, 5, 3},
    {3, 6, 4},
    {3, 7, 5},
    {0, 0, 0}
};

static Row t02[] =
{
    {2, 0, 0},
    {2, 1, 1},
    {2, 2, 2},
    {3, 6, S1},
    {3, 7, S2},
    {0, 0, 0}
};

static Row t03[] =
{
    {2, 0, 1},
    {2, 1, 2},
    {2, 2, 3},
    {3, 6, S1},
    {3, 7, S2},
    {0, 0, 0}
};

static Row t10[] =
{
    {1, 0, S1},
    {1, 1, S2},
    {0, 0, 0}
};

static Row t12[] =
{
    {1, 0, S1},
    {3, 4, 0},
    {3, 5, 1},
    {3, 6, 2},
    {3, 7, S2},
    {0, 0, 0}
};

static Row t13[] =
{
    {1, 0, S1},
    {3, 4, 1},
    {3, 5, 2},
    {3, 6, 3},
    {3, 7, S2},
    {0, 0, 0}
};

static Row t20[] =
{
    {2, 0, S2},
    {2, 1, S1},
    {4, 8, 1},
    {4, 9, 2},
    {4, 10, 3},
    {4, 11, 4},
    {4, 12, 5},
    {4, 13, 6},
    {4, 14, 7},
    {4, 15, 8},
    {0, 0, 0}
};

static Row t21[] =
{
    {2, 0, S1},
    {2, 1, S2},
    {4, 8, 0},
    {4, 9, 1},
    {4, 10, 2},
    {4, 11, 3},
    {4, 12, 4},
    {4, 13, 5},
    {4, 14, 6},
    {4, 15, 7},
    {0, 0, 0}
};

static Row t22[] =
{
    {2, 0, S1},
    {3, 2, S2},
    {3, 3, 0},
    {3, 4, 1},
    {3, 5, 2},
    {3, 6, 3},
    {3, 7, 4},
    {0, 0, 0}
};

static Row t23[] =
{
    {2, 0, S1},
    {3, 2, S2},
    {3, 3, 1},
    {3, 4, 2},
    {3, 5, 3},
    {3, 6, 4},
    {3, 7, 5},
    {0, 0, 0}
};

static Row *table0[] =
{
    t00, t01, t01, t02, t02, t02, t02, t03
};

static Row *table1[] =
{
    t10, t10, t10, t12, t12, t12, t12, t13
};

static Row *table2[] =
{
    t20, t21, t21, t22, t22, t22, t22, t23
};

//  indexed by level

static Row *tables[256];
static byte orl[256];
static byte dynamic[256];

static ORLOption orlopts[] =
{
    {0, 0, 6},
    {1, 3, 6},
    {1, 2, 6},
    {0, 0, 5},
    {1, 2, 5},
    {0, 0, 4},
    {0, 0, 3},
    {0, 0, 2}
};

/*******************************************************************************
 *
 * Function    :  table_match
 *
 * Description :  match a value in a Huffman table
 *
 * Parameters  :
 *          1  :  pkt = compressed input data
 *          2  :  level = table index
 *
 * Returns     :  -1 and -2 are or NOMATCH(-3) if no match
 *
 * Note        :   
 *
 ********************************************************************************/

static int table_match(SXMBitBuff *pkt, int level)
{
    Row *row = tables[level];
    int len = 0, value = 0, t;
    int i;

    for  (i = 0; row[i].len; i++)
    {
        while (len < row[i].len)
        {
            NEXT_TO(int, t, 1);
            value = (value << 1) | t;
            len++;
        }

        if  (value == row[i].value)
        {
            return row[i].run;
        }
    }

    return NOMATCH;
}

/*******************************************************************************
 *
 * Function    :  buildType3
 *
 * Description :  build a dynamic Huffman Table
 *
 * Parameters  :
 *          1  :  pkt = compressed input data
 *
 * Returns     :  pointer to constructed table or NULL in case of error
 *
 * Note        :  
 *
 ********************************************************************************/

static Row *buildType3(SXMBitBuff *pkt)
{
    Row *ret = (Row *)sxe_calloc(257, sizeof(Row));
    int cont, codel;
    int max = 0, i;
    int value = -1;

    if  (ret == NULL)
    {
        return NULL;
    }

    SKIP(3);
    NEXT_TO(int, cont, 1);
    while (cont == 1)
    {
        NEXT_TO(int, codel, 3);

        //  insert the codes in length order
        if  (codel > 0)
        {
            for  (i = max-1; i >= 0; i--)
            {
                if  (ret[i].len <= codel)
                {
                    break;
                }
                else
                {
                    ret[i+1].len = ret[i].len;
                    ret[i+1].run = ret[i].run;
                }
            }
            ret[i+1].len = (byte)codel;
            ret[i+1].run = (INT8)value;
            max++;
        }

        if  (value == -1)
        {
            value = -2;
        }
        else if (value == -2)
        {
            value = 0;
        }
        else
        {
            value++;
        }

        NEXT_TO(int, cont, 1);
    }

    value = 0;
    codel = 1;
    for (i = 0; i < max; i++)
    {
        if  (ret[i].len == codel)
        {
            ret[i].value = (byte)value++;
        }
        else
        {
            while (codel < ret[i].len)
            {
                value <<= 1;
                codel++;
            }
            ret[i].value = (byte)value++;
        }
    }

    if  (pkt->err)
    {
        sxe_free(ret);
        return NULL;
    }
    return ret;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_table_runlength
 *
 * Description :  decode a bitstream into a run-length
 *
 * Parameters  :
 *          1  :  pkt = compressed input data
 *          2  :  level = table index
 *
 * Returns     :  -1 = failure or
 *             :  length of decoded data
 *
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_table_runlength(SXMBitBuff *pkt, int level)
{
    int rl = table_match(pkt, level);
    int l, s;

    if  (rl == NOMATCH)
    {
        return -1;
    }

    if  (rl == S1)
    {
        l = orl[level];

        if  (orlopts[l].len)
        {
            if ((NEXT_TO(int, s, 1)) == 0)
            {
                NEXT_TO(int, rl, orlopts[l].scode);
            }
            else
            {
                NEXT_TO(int, rl, orlopts[l].lcode);
            }
        }
        else
        {
            NEXT_TO(int, rl, orlopts[l].lcode);
        }
    }
    else if (rl == S2)
    {
        int n64;

        NEXT_TO(int, n64, 8)+1;
        rl = n64*64 + sxm_graphwx_table_runlength(pkt, level);
    }

    if  (pkt->err)
    {
        return -1;
    }
    return rl;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_table_builder
 *
 * Description :  set up the table structures
 *
 * Parameters  :
 *          1  :  pkt = compressed input data
 *          2  :  tc = number of tables
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

void sxm_graphwx_table_builder(SXMBitBuff *pkt, byte tc)
{
    int i, s1, id;

    memset(dynamic, 0, sizeof(dynamic));

    //  assume tables == pixels for now

    for  (i = 0; i < tc; i++)
    {
        NEXT_TO(int, id, 2);

        if  (id == 0)
        {
            tables[i] = table0[i > 7 ? 7 : i];
        }
        else if  (id == 1)
        {
            tables[i] = table1[i > 7 ? 7 : i];
        }
        else if  (id == 2)
        {
            tables[i] = table2[i > 7 ? 7 : i];
        }
        else if  (id == 3)
        {
            if ((tables[i] = buildType3(pkt)) == NULL)
            {
                pkt->err = 1;
                break;
            }
            else
            {
                dynamic[i] = 1;
            }
        }
        NEXT_TO(int, s1, 3);
        orl[i] = (byte)s1;
    }

    return;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_table_cleanup
 *
 * Description :  clean up any dynamically-allocated tables
 *
 * Parameters  :
 *          1  :  None
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

void sxm_graphwx_table_cleanup(void)
{
    int i;

    for (i = 0; i < 256; i++)
    {
        if  (dynamic[i])
        {
            sxe_free(tables[i]);
            dynamic[i] = 0;
        }
    }

    return;
}

#endif

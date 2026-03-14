/************************************************************************
 *									                                    *
 *            SXM_GRAPHWX_HILBERT.C                                     *
 *            =====================                                     *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Generate a Hilbert-scan walk                                      *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>

#if !SXM_USE_FIX

#include <sxm_graphwx_expand_internal.h>

typedef struct {
    byte move[4];
    ushort state;
}Level;

typedef struct {
    Level stack[20];
    short sp, max;
    short x, y;
    short dx, dy;
}Hilbert;

static Hilbert h;
static short dxa[] = {0, 1, 0, -1};
static short dya[] = {1, 0, -1, 0};

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_hilbert_init
 *
 * Description :  initialization for Hilbert decoding
 *
 * Parameters  :
 *          1  :  dx = width
 *          2  :  dy = height
 *          3  :  max = Hilbert size
 *
 * Returns     :  nothing
 *
 * Note        :  
 *
 ********************************************************************************/

void sxm_graphwx_hilbert_init(short dx, short dy, short max)
{
    memset(&h, 0, sizeof(Hilbert));

    h.sp = h.max = max;
    h.dx = dx;
    h.dy = dy;

    //  start in upper-left corner
    h.x = 0;
    h.y = 0;

    // initial seed is n, e, s, w

    h.stack[max].move[0] = 0;
    h.stack[max].move[1] = 1;
    h.stack[max].move[2] = 2;
    h.stack[max].move[3] = 3;
}

#define M(_x) h.stack[h.sp].move[_x]

/*******************************************************************************
 *
 * Function    :  push
 *
 * Description :  
 *
 * Parameters  :
 *          1  :  d0
 *          2  :  d1
 *          3  :  d2
 *          4  :  d3
 *
 * Returns     :  nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void push(byte d0, byte d1, byte d2, byte d3) 
{
    h.stack[h.sp--].state++;

    M(0) = d0;
    M(1) = d1;
    M(2) = d2;
    M(3) = d3;

    h.stack[h.sp].state = 0;
}

/*******************************************************************************
 *
 * Function    :  next1
 *
 * Description :  Executes 1 step of Hilbert decoding
 *
 * Parameters  :
 *          1  :  none
 *
 * Returns     :  1 = decoding ok
 *             :  0 = decoding error
 *
 * Note        :  
 *
 ********************************************************************************/

static int next1(void)
{
    int going = 1;

    while (going) 
    {
        if  (h.sp == 0)
        {
            h.sp++;
        }
        else
        {
            //  input is R U L D
            switch (h.stack[h.sp].state)
            {
                case 0:
                    push(M(1), M(0), M(3), M(2));
                break;
                case 1: // move 'r' / 'u'
                    h.stack[h.sp].state++;
                    h.x = (short)(h.x + dxa[M(1)]);
                    h.y = (short)(h.y + dya[M(1)]);
                    return 1;
                break;
                case 2:
                    push(M(0), M(1), M(2), M(3));
                break;
                case 3: // move 'u' / 'r'
                    h.stack[h.sp].state++;
                    h.x = (short)(h.x + dxa[M(0)]);
                    h.y = (short)(h.y + dya[M(0)]);
                    return 1;
                break;
                case 4:
                    push(M(0), M(1), M(2), M(3));
                break;
                case 5: // move 'l' / 'd'
                    h.stack[h.sp].state++;
                    h.x = (short)(h.x + dxa[M(3)]);
                    h.y = (short)(h.y + dya[M(3)]);
                    return 1;
                    break;
                case 6:
                    push(M(3), M(2), M(1), M(0));
                break;
                case 7:
                    h.sp++;
                    if  (h.sp > h.max)
                    return 0;
                break;
            }
        }
    }
    return 0;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_hilbert_next
 *
 * Description :  Executes Hilbert decoding
 *
 * Parameters  :
 *          1  :  data = pointer to data to be decoded
 *          2  :  level
 *
 * Returns     :  1 = decoding complete
 *             :  0 = decoding error
 *
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_hilbert_next(byte *data, byte level) 
{
    data[h.y*h.dx + h.x] = level;
    do 
    {
        if  (next1() == 0)
        {
            return 0;
        }
    } while (h.x < 0 || h.x >= h.dx || h.y < 0 || h.y >= h.dy);

    return 1;
}

#endif

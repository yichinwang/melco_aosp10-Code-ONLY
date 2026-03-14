/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file bitbuff.c
 * \author Frank Falcone
 * \date 10/15/2015
 * 
 * Bit Buffer utilities
 *
 ******************************************************************************/

#define DEBUG_TAG "bitbuff"

#include "sdkfiles.h"

/***************************************************************************//**
 * Creates a bit buffer structure and storage.
 * \param[in] size Maximum number of bytes in bit buffer.
 * \return Pointer to bit buffer structure or NULL
 ******************************************************************************/
BIT_BUFFER *bitbuff_create(size_t size)
{
    BIT_BUFFER *pBuff;

    pBuff = (BIT_BUFFER *)sxe_calloc(1, sizeof(BIT_BUFFER) + size);
    if (pBuff != NULL) {
        pBuff->_buff = (byte*)(pBuff + 1);
        pBuff->_size = size;
        bitbuff_clear(pBuff);
    }

    return pBuff;
}


/***************************************************************************//**
 * Frees up a previously created bit buffer.
 * \param[in] pBuff Pointer to a BIT_BUFF structure to free.
 ******************************************************************************/
void bitbuff_destroy(BIT_BUFFER *pBuff)
{
    if (pBuff != NULL)
    {
        sxe_free (pBuff);
    }
    return;
}

/***************************************************************************//**
 * Empties the bit buffer.
 * \param[in] pBuff Pointer to a \ref BIT_BUFF structure to free.
 ******************************************************************************/
void bitbuff_clear(BIT_BUFFER *pBuff)
{
    pBuff->_buff[0] = 0U;
    pBuff->_w_bit_pos = 8;
    pBuff->_w_byte_pos = 0;
    pBuff->_r_bit_pos = 8;
    pBuff->_r_byte_pos = 0;
    pBuff->_err = 0;
    return;
}

/***************************************************************************//**
 * Adds bits to a bit buffer.
 * \param[in] pBuff Pointer to a \ref BIT_BUFF structure to add bits to.
 * \param[in] val Value to append to bit buffer.
 * \param[in] bits Number of bits to add (32 max).
 * \retval SXM_E_OK The value has been added
 * \retval SXM_E_ERROR The error happens
 ******************************************************************************/
int bitbuff_add(BIT_BUFFER *pBuff, uint val, int bits)
{
    SXMResultCode rc = SXM_E_OK;
    uint mask;

    /* Check value to number of bits specified */
    mask = ((1U << bits) - 1U);
    if ((val & mask) != val)
    {
        pBuff->_err = 1;
        PLOG_SDK("Value %u can not fit into field (Bits:%d).\n", val, bits);
        rc = SXM_E_ERROR;
    }
    else {
        int bits_remaining = bits;
        while (0 != bits_remaining)
        {
            const int bits_towrite = MIN(pBuff->_w_bit_pos, bits_remaining);
            uint val_towrite;
            mask = (1U << bits_towrite) - 1U;
            val_towrite = (val >> (bits_remaining - bits_towrite)) & mask;
            val_towrite <<= (pBuff->_w_bit_pos - bits_towrite);
            pBuff->_buff[pBuff->_w_byte_pos] = (byte)((byte)val_towrite |
                pBuff->_buff[pBuff->_w_byte_pos]);

            bits_remaining -= bits_towrite;
            pBuff->_w_bit_pos -= bits_towrite;
            if (pBuff->_w_bit_pos <= 0)
            {
                pBuff->_w_bit_pos = 8U;
                pBuff->_w_byte_pos++;
                pBuff->_buff[pBuff->_w_byte_pos] = 0U;

                if (pBuff->_w_byte_pos >= pBuff->_size)
                {
                    pBuff->_err = 1;
                    PLOG_SDK("Bit buffer size exceeded");
                    rc = SXM_E_ERROR;
                    break;
                }
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * Reads bits from the bit buffer.
 * \note  Assumes aligned buffer 
 * \param[in] pBuff Pointer to a \ref BIT_BUFF structure to add bits to.
 * \param[in] bits Number of bits to read (32 max).
 * \return Read value
 ******************************************************************************/
uint bitbuff_next(BIT_BUFFER *pBuff, int bits)
{
    int bits_remaining = bits;
    uint ret = 0U;

    while (bits_remaining > 0) 
    { 
        const int bits_toread = MIN( pBuff->_r_bit_pos, bits_remaining);
        uint mask;

        if (pBuff->_r_byte_pos > pBuff->_w_byte_pos)
        {
            pBuff->_err = 1;
            ret = 0U;
            break;
        }
        
        mask = (1U << bits_toread) - 1U;
        ret <<= bits_toread;
        ret |= (((uint)pBuff->_buff[pBuff->_r_byte_pos]) >> (pBuff->_r_bit_pos - bits_toread)) & mask;

        bits_remaining -= bits_toread;        
        pBuff->_r_bit_pos -= bits_toread;

        if (pBuff->_r_bit_pos <= 0)
        {
            pBuff->_r_bit_pos = 8;
            pBuff->_r_byte_pos++;
        }
    }

    return ret;
}

/***************************************************************************//**
 * Pads the current write position to the byte boundary.
 * \param[in] pBuff Pointer to a \ref BIT_BUFF structure to add bits to.
 ******************************************************************************/
void bitbuff_align_w(BIT_BUFFER *pBuff)
{
    if (pBuff->_w_bit_pos != 8) 
    {
        pBuff->_w_byte_pos++;
        pBuff->_buff[pBuff->_w_byte_pos] = 0;
        pBuff->_w_bit_pos=8;
    }
    return;
}

/***************************************************************************//**
 * Pads the current read position to the byte boundary.
 * \param[in] pBuff Pointer to a \ref BIT_BUFF structure to add bits to.
 ******************************************************************************/
void bitbuff_align_r(BIT_BUFFER *pBuff)
{
    if (pBuff->_r_bit_pos != 8) 
    {
        pBuff->_r_byte_pos++;
        pBuff->_r_bit_pos=8;
    }
    return;
}

/***************************************************************************//**
 * Returns the current byte length of the bit buffer.
 * \param[in] pBuff Pointer to a BIT_BUFF structure to add bits to.
 * \return length of the bit buffer in bytes
 ******************************************************************************/
size_t bitbuff_length(BIT_BUFFER *pBuff)
{
    return pBuff->_w_byte_pos + ((pBuff->_w_bit_pos != 8) ? 1U : 0U);
}

/***************************************************************************//**
 * Returns the pointer to the internal byte buffer.
 * \param[in] pBuff Pointer to a \ref BIT_BUFF structure to add bits to.
 * \param[in] offset Offset from the start of the buffer.
 * \return the pointer to the internal byte buffer in accordance with offset
 ******************************************************************************/
const void * bitbuff_get(const BIT_BUFFER *pBuff, int offset)
{
    return &pBuff->_buff[offset];
}

/***************************************************************************//**
 * Writes a number of bytes directly to the internal buffer.
 * \note Write always starts at byte boundary
 * \param[in] pBuff Pointer to a BIT_BUFF structure to add bits to.
 * \param[in] offset Offset from the start of the buffer.
 * \param[in] size Number of bytes to write.
 * \param[in] pData Pointer to data to write.
 ******************************************************************************/
void bitbuff_write(BIT_BUFFER *pBuff, size_t offset, size_t size, const void *pData)
{
    if ((offset + size) > pBuff->_w_byte_pos)
    {
        pBuff->_w_byte_pos = offset + size;
        pBuff->_buff[pBuff->_w_byte_pos] = 0U;
        pBuff->_w_bit_pos = 8;
    }
        
    memcpy(&pBuff->_buff[offset], pData, (size_t)size);
    return;
}

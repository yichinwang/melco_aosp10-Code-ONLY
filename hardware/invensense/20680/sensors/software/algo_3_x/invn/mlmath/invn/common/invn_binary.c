//----------------------------------------------------------------------------- 
/*
    Copyright © 2014-2015 InvenSense Inc. Portions Copyright © 2014-2015 Movea. All rights reserved.

    This software, related documentation and any modifications thereto (collectively “Software”) is subject
    to InvenSense and its licensors' intellectual property rights under U.S. and international copyright
    and other intellectual property rights laws.

    InvenSense and its licensors retain all intellectual property and proprietary rights in and to the Software
    and any use, reproduction, disclosure or distribution of the Software without an express license agreement
    from InvenSense is strictly prohibited.
*/
//-----------------------------------------------------------------------------
#include "invn_binary.h"

uint8_t *invn_int32_to_big8(int32_t x, uint8_t *big8)
{
    big8[0] = (uint8_t)((x >> 24) & 0xff);
    big8[1] = (uint8_t)((x >> 16) & 0xff);
    big8[2] = (uint8_t)((x >> 8) & 0xff);
    big8[3] = (uint8_t)(x & 0xff);
    return big8;
}

int32_t invn_big8_to_int32(const uint8_t *big8)
{
    int32_t x;
    x = ((int32_t)big8[0] << 24) | ((int32_t)big8[1] << 16) | ((int32_t)big8[2] << 8)
        | ((int32_t)big8[3]);
    return x;
}

int16_t invn_big8_to_int16(const uint8_t *big8)
{
    int16_t x;
    x = ((int16_t)big8[0] << 8) | ((int16_t)big8[1]);
    return x;
}

int16_t invn_little8_to_int16(const uint8_t *little8)
{
    int16_t x;
    x = ((int16_t)little8[1] << 8) | ((int16_t)little8[0]);
    return x;
}

uint8_t *invn_int16_to_big8(int16_t x, uint8_t *big8)
{
    big8[0] = (uint8_t)((x >> 8) & 0xff);
    big8[1] = (uint8_t)(x & 0xff);
    return big8;
}

uint32_t invn_checksum(const uint8_t *str, int16_t len)
{
    uint32_t hash = 5381;
    int16_t i, c;

    for (i = 0; i < len; i++) {
        c = *(str + i);
        hash = ((hash << 5) + hash) + c; /* hash * 33 + c */
    }

    return hash;
}

int16_t invn_get_highest_bit_position(uint32_t *value)
{
    int16_t position;
    position = 0;
    if (*value == 0) return 0;

    if ((*value & 0xFFFF0000) == 0) {
        position += 16;
        *value=*value<<16;
    }
    if ((*value & 0xFF000000) == 0) {
        position += 8;
        *value=*value<<8;
    }
    if ((*value & 0xF0000000) == 0) {
        position += 4;
        *value=*value<<4;
    }
    if ((*value & 0xC0000000) == 0) {
        position += 2;
        *value=*value<<2;
    }

    // If we got too far into sign bit, shift back. Note we are using an
    // uint32_t here, so right shift is going to shift all the bits.
    if ((*value & 0x80000000)) { 
        position -= 1;
        *value=*value>>1;
    }
    return position;
	
/* can use this one as well (less conditions but more operation) : 
 
uint32_t v;	         // 32-bit value to find the log2 of 
register uint32_t r; // result of log2(v) will go here
register uint32_t shift;

r =     (v > 0xFFFF) << 4; v >>= r;
shift = (v > 0xFF  ) << 3; v >>= shift; r |= shift;
shift = (v > 0xF   ) << 2; v >>= shift; r |= shift;
shift = (v > 0x3   ) << 1; v >>= shift; r |= shift;
                                        r |= (v >> 1);

return r; 
*/										
	
	
}
